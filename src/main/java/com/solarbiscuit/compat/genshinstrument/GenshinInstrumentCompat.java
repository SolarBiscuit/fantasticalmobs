package com.solarbiscuit.compat.genshinstrument;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public final class GenshinInstrumentCompat {
    public static final String GI_ID = "genshinstrument";
    public static final String EMI_ID = "evenmoreinstruments";

    private static final Set<String> GI_ITEMS = Set.of(
            "windsong_lyre", "vintage_lyre", "floral_zither", "glorious_drum",
            "ukulele", "djem_djem_drum", "nightwind_horn"
    );
    private static final Set<String> EMI_ITEMS = Set.of(
            "violin", "guitar", "trombone", "saxophone", "pipa", "shamisen"
    );

    private static Method playNoteWorld;
    private static Method getSounds;
    private static Class<?> noteSoundClass;
    private static boolean resolved;

    private GenshinInstrumentCompat() {}

    public static boolean genshinLoaded() {
        return ModList.get().isLoaded(GI_ID);
    }

    public static boolean evenMoreLoaded() {
        return ModList.get().isLoaded(EMI_ID);
    }

    public static boolean anyLoaded() {
        return genshinLoaded();
    }

    public static boolean isWhitelisted(ResourceLocation id) {
        if (id == null) {
            return false;
        }
        String path = id.getPath().toLowerCase(Locale.ROOT);
        if (isNoteBlockItem(path) || isMobLike(path)) {
            return false;
        }
        String ns = id.getNamespace();
        if (GI_ID.equals(ns)) {
            return GI_ITEMS.contains(path);
        }
        if (EMI_ID.equals(ns)) {
            return EMI_ITEMS.contains(path);
        }
        return false;
    }

    public static List<InstrumentChoice> instrumentPool() {
        List<InstrumentChoice> pool = new ArrayList<>();
        if (genshinLoaded()) {
            addIfPresent(pool, GI_ID, "windsong_lyre", "windsong_lyre", null);
            addIfPresent(pool, GI_ID, "vintage_lyre", "vintage_lyre", null);
            addIfPresent(pool, GI_ID, "floral_zither", "floral_zither_new", null);
            addIfPresent(pool, GI_ID, "glorious_drum", "glorious_drum", null);
            addIfPresent(pool, GI_ID, "ukulele", "ukulele", null);
            addIfPresent(pool, GI_ID, "djem_djem_drum", "djem_djem_drum", null);
            addIfPresent(pool, GI_ID, "nightwind_horn", "nightwind_horn", null);
        }
        if (evenMoreLoaded() && genshinLoaded()) {
            addIfPresent(pool, EMI_ID, "violin", "violin_full", EMI_ID + ":violin_bow");
            addIfPresent(pool, EMI_ID, "guitar", "guitar", null);
            addIfPresent(pool, EMI_ID, "trombone", "trombone", null);
            addIfPresent(pool, EMI_ID, "saxophone", "saxophone", null);
            addIfPresent(pool, EMI_ID, "pipa", "pipa", null);
            addIfPresent(pool, EMI_ID, "shamisen", "shamisen", EMI_ID + ":bachi");
        }
        return pool;
    }

    public static boolean playNote(Entity bard, ResourceLocation instrumentId, ResourceLocation soundKey, int midiNote) {
        if (!resolve() || getSounds == null || noteSoundClass == null || playNoteWorld == null) {
            return false;
        }
        if (!isWhitelisted(instrumentId)) {
            return false;
        }
        try {
            Object[] sounds = lookupSounds(soundKey);
            if (sounds == null) {
                sounds = lookupSounds(instrumentId);
            }
            if (sounds == null) {
                return false;
            }
            sounds = filterMobSounds(sounds);
            if (sounds.length == 0) {
                return false;
            }
            int index = Mth.clamp(midiNote - 48, 0, sounds.length - 1);
            Object sound = sounds[index];
            if (isMobLike(String.valueOf(sound))) {
                return false;
            }
            playNoteWorld.invoke(null, bard.level(), bard.blockPosition(), sound, instrumentId, 0, 80);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static Object[] lookupSounds(ResourceLocation key) throws Exception {
        Object soundsObj = getSounds.invoke(null, key);
        if (soundsObj instanceof Object[] array && array.length > 0) {
            return array;
        }
        return null;
    }

    private static Object[] filterMobSounds(Object[] sounds) {
        List<Object> kept = new ArrayList<>(sounds.length);
        for (Object sound : sounds) {
            if (!isMobLike(String.valueOf(sound))) {
                kept.add(sound);
            }
        }
        return kept.toArray();
    }

    private static boolean isNoteBlockItem(String path) {
        return path.contains("note_block") || path.contains("noteblock");
    }

    private static boolean isMobLike(String text) {
        String path = text.toLowerCase(Locale.ROOT);
        return path.contains("zombie") || path.contains("dragon") || path.contains("skeleton")
                || path.contains("wither") || path.contains("creeper") || path.contains("piglin")
                || path.contains("ender") || path.contains("ghast") || path.contains("warden")
                || path.contains("imitate") || path.contains("skull") || path.contains("head");
    }

    @SuppressWarnings("removal")
    private static void addIfPresent(List<InstrumentChoice> pool, String namespace, String itemPath, String soundPath,
                                    String offhandId) {
        Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(namespace, itemPath));
        if (item == null || item == Items.AIR) {
            return;
        }
        Item offhand = Items.AIR;
        if (offhandId != null) {
            ResourceLocation offLoc = ResourceLocation.tryParse(offhandId);
            if (offLoc != null) {
                Item found = ForgeRegistries.ITEMS.getValue(offLoc);
                if (found != null) {
                    offhand = found;
                }
            }
        }
        pool.add(new InstrumentChoice(
                new ResourceLocation(namespace, itemPath),
                new ResourceLocation(namespace, soundPath),
                new ItemStack(item),
                offhand == Items.AIR ? ItemStack.EMPTY : new ItemStack(offhand)
        ));
    }

    private static boolean resolve() {
        if (resolved) {
            return playNoteWorld != null;
        }
        resolved = true;
        if (!genshinLoaded()) {
            return false;
        }
        try {
            noteSoundClass = Class.forName("com.cstav.genshinstrument.sound.NoteSound");
            Class<?> registrar = Class.forName("com.cstav.genshinstrument.sound.registrar.NoteSoundRegistrar");
            getSounds = registrar.getMethod("getSounds", ResourceLocation.class);
            Class<?> util = Class.forName("com.cstav.genshinstrument.networking.packet.instrument.util.NoteSoundPacketUtil");
            playNoteWorld = util.getMethod("sendPlayNotePackets", Level.class, BlockPos.class,
                    noteSoundClass, ResourceLocation.class, int.class, int.class);
            return true;
        } catch (Throwable ignored) {
            playNoteWorld = null;
            return false;
        }
    }

    public record InstrumentChoice(ResourceLocation instrumentId, ResourceLocation soundKey, ItemStack held, ItemStack offhand) {}
}
