package com.solarbiscuit.entity.bard;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.solarbiscuit.SolarsMobs;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Mod.EventBusSubscriber(modid = SolarsMobs.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class BardSongs {
    private static final List<Song> OVERWORLD = new ArrayList<>();
    private static final List<Song> AETHER = new ArrayList<>();
    private static final List<Song> CATALOG = new ArrayList<>();
    private static final Map<String, Song> BY_ID = new HashMap<>();

    private BardSongs() {}

    @SubscribeEvent
    public static void onReload(AddReloadListenerEvent event) {
        event.addListener((ResourceManagerReloadListener) BardSongs::reload);
    }

    public static List<Song> overworld() {
        return OVERWORLD.isEmpty() ? fallback(false) : OVERWORLD;
    }

    public static List<Song> aether() {
        return AETHER.isEmpty() ? fallback(true) : AETHER;
    }

    public static List<Song> catalog() {
        return CATALOG;
    }

    public static Song byId(String id) {
        if (id == null || id.isEmpty()) {
            return null;
        }
        Song song = BY_ID.get(id);
        if (song != null) {
            return song;
        }
        for (Song fallback : fallback(false)) {
            if (id.equals(fallback.id())) {
                return fallback;
            }
        }
        for (Song fallback : fallback(true)) {
            if (id.equals(fallback.id())) {
                return fallback;
            }
        }
        return null;
    }

    private static void reload(ResourceManager manager) {
        OVERWORLD.clear();
        AETHER.clear();
        CATALOG.clear();
        BY_ID.clear();
        Map<ResourceLocation, Resource> resources = manager.listResources("bard_songs",
                loc -> loc.getPath().endsWith(".json"));
        for (Map.Entry<ResourceLocation, Resource> entry : resources.entrySet()) {
            try (InputStreamReader reader = new InputStreamReader(entry.getValue().open(), StandardCharsets.UTF_8)) {
                JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
                Song song = parse(entry.getKey(), json);
                BY_ID.put(song.id(), song);
                if (song.catalog()) {
                    CATALOG.add(song);
                } else if (json.has("aether") && json.get("aether").getAsBoolean()) {
                    AETHER.add(song);
                } else {
                    OVERWORLD.add(song);
                }
            } catch (Exception ignored) {
            }
        }
        if (OVERWORLD.isEmpty()) {
            for (Song song : fallback(false)) {
                OVERWORLD.add(song);
                BY_ID.putIfAbsent(song.id(), song);
            }
        }
        if (AETHER.isEmpty()) {
            for (Song song : fallback(true)) {
                AETHER.add(song);
                BY_ID.putIfAbsent(song.id(), song);
            }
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
        boolean catalog = json.has("catalog") && json.get("catalog").getAsBoolean();
        String artist = json.has("artist") ? json.get("artist").getAsString() : "";
        String title = json.has("title") ? json.get("title").getAsString() : id;
        return new Song(id, artist, title, catalog, parsed);
    }

    private static List<Song> fallback(boolean aether) {
        if (aether) {
            return List.of(
                    melody("aether_hymn", 0, 64, 67, 71, 72, 71, 67, 64),
                    melody("aether_drift", 4, 60, 64, 67, 72, 67, 64),
                    melody("aether_veil", 8, 62, 65, 69, 72, 69, 65, 62)
            );
        }
        return List.of(
                melody("twinkle", 0, 60, 60, 67, 67, 69, 69, 67, 65, 65, 64, 64, 62, 62, 60),
                melody("ode_to_joy", 0, 64, 64, 65, 67, 67, 65, 64, 62, 60, 60, 62, 64, 64, 62, 62),
                melody("mary", 0, 64, 62, 60, 62, 64, 64, 64, 62, 62, 62, 64, 67, 67),
                melody("scale", 0, 60, 62, 64, 65, 67, 69, 71, 72, 71, 69, 67, 65, 64, 62, 60),
                melody("fanfare", 0, 67, 64, 60, 64, 67, 72, 67, 64, 60),
                melody("arp", 0, 60, 64, 67, 64, 60, 64, 67, 72),
                melody("walk", 2, 62, 64, 65, 67, 69, 67, 65, 64, 62),
                melody("descent", 0, 72, 71, 69, 67, 65, 64, 62, 60),
                melody("climb", 0, 60, 67, 64, 67, 60, 67, 64, 60),
                melody("lull", 0, 65, 64, 62, 60, 62, 64, 65, 67),
                melody("rise", 4, 69, 67, 65, 64, 62, 60, 62, 64),
                melody("drone", 0, 60, 62, 64, 60, 64, 62, 60)
        );
    }

    private static Song melody(String id, int start, int... notes) {
        List<Note> list = new ArrayList<>();
        int t = start;
        for (int note : notes) {
            list.add(new Note(t, note, 8));
            t += 8;
        }
        return new Song(id, "", id, false, list);
    }

    public record Song(String id, String artist, String title, boolean catalog, List<Note> notes) {
        public int lengthTicks() {
            int max = 40;
            for (Note note : notes) {
                max = Math.max(max, note.tick() + note.duration());
            }
            return max + 20;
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
