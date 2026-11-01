package com.solarbiscuit.entity.bard;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.solarbiscuit.SolarsMobs;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.util.RandomSource;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Mod.EventBusSubscriber(modid = SolarsMobs.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class BardSongs {
    public static final int REPERTOIRE_SIZE = 10;
    public static final int UNLOCKED_DEFAULT = 5;

    private static final List<Song> FALLBACK = List.of(
            melody("ember_keg_waltz", "Ember Keg Waltz", List.of("ukulele", "vintage_lyre"), 0,
                    60, 64, 67, 64, 60, 67, 72, 67, 64, 60, 62, 64),
            melody("hearthside_reel", "Hearthside Reel", List.of("ukulele", "violin"), 0,
                    62, 64, 67, 69, 67, 64, 62, 60, 62, 64, 67, 62));

    /**
     * Server data only (bard_songs/ is a datapack folder). Each reload publishes a new immutable
     * snapshot, so readers never see a half-cleared map. Clients don't read this: the catalog
     * packet carries the song names.
     */
    private static volatile Snapshot songs = Snapshot.of(FALLBACK);

    private BardSongs() {}

    @SubscribeEvent
    public static void onReload(AddReloadListenerEvent event) {
        event.addListener(new SimplePreparableReloadListener<Snapshot>() {
            @Override
            protected Snapshot prepare(ResourceManager manager, ProfilerFiller profiler) {
                return load(manager);
            }

            @Override
            protected void apply(Snapshot loaded, ResourceManager manager, ProfilerFiller profiler) {
                songs = loaded;
            }
        });
    }

    public static List<Song> all() {
        return songs.all();
    }

    public static Song byId(String id) {
        if (id == null || id.isEmpty()) {
            return null;
        }
        return songs.byId().get(id);
    }

    public static List<String> rollRepertoire(RandomSource random, String instrumentPath) {
        List<Song> pool = new ArrayList<>(all());
        if (pool.isEmpty()) {
            return List.of();
        }
        String path = instrumentPath == null ? "" : instrumentPath.toLowerCase(Locale.ROOT);
        List<Song> preferred = new ArrayList<>();
        List<Song> rest = new ArrayList<>();
        for (Song song : pool) {
            if (!path.isEmpty() && song.matchesInstrument(path)) {
                preferred.add(song);
            } else {
                rest.add(song);
            }
        }
        Collections.shuffle(preferred, rng(random));
        Collections.shuffle(rest, rng(random));
        List<String> ids = new ArrayList<>(REPERTOIRE_SIZE);
        for (Song song : preferred) {
            if (ids.size() >= REPERTOIRE_SIZE) {
                break;
            }
            ids.add(song.id());
        }
        for (Song song : rest) {
            if (ids.size() >= REPERTOIRE_SIZE) {
                break;
            }
            ids.add(song.id());
        }
        return ids;
    }

    private static java.util.Random rng(RandomSource random) {
        return new java.util.Random(random.nextLong());
    }

    /** Parses on the reload worker thread; {@code apply} swaps it in on the main thread. */
    private static Snapshot load(ResourceManager manager) {
        List<Song> loaded = new ArrayList<>();
        Map<ResourceLocation, Resource> resources = manager.listResources("bard_songs",
                loc -> loc.getPath().endsWith(".json"));
        for (Map.Entry<ResourceLocation, Resource> entry : resources.entrySet()) {
            try (InputStreamReader reader = new InputStreamReader(entry.getValue().open(), StandardCharsets.UTF_8)) {
                JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
                loaded.add(parse(entry.getKey(), json));
            } catch (Exception ignored) {
            }
        }
        return Snapshot.of(loaded.isEmpty() ? FALLBACK : loaded);
    }

    private record Snapshot(List<Song> all, Map<String, Song> byId) {
        static Snapshot of(List<Song> songs) {
            Map<String, Song> byId = new HashMap<>();
            for (Song song : songs) {
                byId.putIfAbsent(song.id(), song);
            }
            return new Snapshot(List.copyOf(songs), Map.copyOf(byId));
        }
    }

    private static Song parse(ResourceLocation location, JsonObject json) {
        JsonArray notes = json.getAsJsonArray("notes");
        List<Note> parsed = new ArrayList<>();
        if (notes != null) {
            for (JsonElement element : notes) {
                JsonObject obj = element.getAsJsonObject();
                parsed.add(new Note(obj.get("t").getAsInt(), obj.get("n").getAsInt(),
                        obj.has("d") ? obj.get("d").getAsInt() : 6));
            }
        }
        String path = location.getPath();
        int slash = path.lastIndexOf('/');
        int dot = path.lastIndexOf('.');
        String fileId = path.substring(slash + 1, dot > slash ? dot : path.length());
        String id = json.has("id") ? json.get("id").getAsString() : fileId;
        String artist = json.has("artist") ? json.get("artist").getAsString() : "";
        String title = json.has("title") ? json.get("title").getAsString() : id;
        List<String> instruments = new ArrayList<>();
        if (json.has("instruments") && json.get("instruments").isJsonArray()) {
            for (JsonElement element : json.getAsJsonArray("instruments")) {
                instruments.add(element.getAsString().toLowerCase(Locale.ROOT));
            }
        }
        return new Song(id, artist, title, instruments, parsed);
    }

    private static Song melody(String id, String title, List<String> instruments, int start, int... notes) {
        List<Note> list = new ArrayList<>();
        int t = start;
        for (int note : notes) {
            list.add(new Note(t, note, 8));
            t += 8;
        }
        return new Song(id, "", title, instruments, list);
    }

    /** {@code cycleTicks} is derived from the notes once at construction; it is read every tick while playing. */
    public record Song(String id, String artist, String title, List<String> instruments, List<Note> notes,
                       int cycleTicks) {
        public Song(String id, String artist, String title, List<String> instruments, List<Note> notes) {
            this(id, artist, title, List.copyOf(instruments), List.copyOf(notes), cycleTicksOf(notes));
        }

        private static int cycleTicksOf(List<Note> notes) {
            int max = 40;
            for (Note note : notes) {
                max = Math.max(max, note.tick() + note.duration());
            }
            return max;
        }

        public int lengthTicks() {
            return cycleTicks() + 20;
        }

        public boolean matchesInstrument(String path) {
            if (path == null || path.isEmpty() || instruments == null || instruments.isEmpty()) {
                return false;
            }
            String lower = path.toLowerCase(Locale.ROOT);
            for (String instrument : instruments) {
                if (lower.contains(instrument) || instrument.contains(lower)) {
                    return true;
                }
            }
            return false;
        }

        public String displayName() {
            if (artist != null && !artist.isEmpty() && title != null && !title.isEmpty()) {
                return artist + " - " + title;
            }
            if (title != null && !title.isEmpty()) {
                return title;
            }
            return id;
        }
    }

    public record Note(int tick, int midi, int duration) {}
}
