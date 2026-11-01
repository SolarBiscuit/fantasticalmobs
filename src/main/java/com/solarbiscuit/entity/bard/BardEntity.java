package com.solarbiscuit.entity.bard;

import com.solarbiscuit.compat.EconomyCompat;
import com.solarbiscuit.compat.genshinstrument.GenshinInstrumentCompat;
import com.solarbiscuit.config.SolarsMobsEntityConfig;
import com.solarbiscuit.item.GuitarPickItem;
import com.solarbiscuit.ratlib.economy.CoinServices;
import com.solarbiscuit.ratlib.entity.DelegatingNeutralMob;
import com.solarbiscuit.ratlib.entity.PersistentAngerStore;
import com.solarbiscuit.ratlib.entity.SkinIndex;
import com.solarbiscuit.ratlib.entity.crowd.CrowdAwareStrollGoal;
import com.solarbiscuit.ratlib.entity.crowd.CrowdPathing;
import com.solarbiscuit.ratlib.entity.EquipmentDrops;
import com.solarbiscuit.compat.ratrep.RatRepCompat;
import com.solarbiscuit.faction.FactionIds;
import com.solarbiscuit.faction.FactionRelations;
import com.solarbiscuit.network.ModNetwork;
import com.solarbiscuit.network.OpenBardCatalogPacket;
import com.solarbiscuit.ratlib.faction.Factioned;
import com.solarbiscuit.ratlib.util.Dimensions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.InstrumentTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Instrument;
import net.minecraft.world.item.InstrumentItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

public class BardEntity extends PathfinderMob implements DelegatingNeutralMob, Factioned {
    public static final int MAX_SKINS = 3;
    private static final int AUDIENCE_SAMPLE_INTERVAL = 20;
    private static final EntityDataAccessor<Integer> DATA_SKIN = SkinIndex.define(BardEntity.class);
    private static final EntityDataAccessor<Boolean> DATA_AETHER =
            SynchedEntityData.defineId(BardEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_PLAYING =
            SynchedEntityData.defineId(BardEntity.class, EntityDataSerializers.BOOLEAN);

    private final PersistentAngerStore anger = new PersistentAngerStore();
    @Nullable
    private GenshinInstrumentCompat.InstrumentChoice instrument;
    private BardSongs.Song currentSong;
    private int songTick;
    private int noteIndex;
    private int musicCooldown;
    private int audienceSampleTick = -100;
    private boolean cachedAudience;
    private boolean cachedOtherBard;
    private final List<String> repertoire = new ArrayList<>();
    private int songLoopsLeft = 1;

    public BardEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.musicCooldown = 4000 + this.random.nextInt(4000);
    }

    @Override
    public PersistentAngerStore ratlibAnger() {
        return this.anger;
    }

    @Override
    public ResourceLocation getFactionId() {
        return FactionIds.NEUTRAL;
    }

    public int getSkinIndex() {
        return SkinIndex.get(this.entityData, DATA_SKIN);
    }

    public boolean spawnedInAether() {
        return this.entityData.get(DATA_AETHER);
    }

    public boolean isPlayingMusic() {
        return this.entityData.get(DATA_PLAYING);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.3D)
                .add(Attributes.ATTACK_DAMAGE, 2.0D)
                .add(Attributes.FOLLOW_RANGE, 16.0D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        SkinIndex.register(this.entityData, DATA_SKIN);
        this.entityData.define(DATA_AETHER, false);
        this.entityData.define(DATA_PLAYING, false);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.1D, false));
        this.goalSelector.addGoal(2, new PlayMusicGoal(this));
        this.goalSelector.addGoal(5, new CrowdAwareStrollGoal(this, 0.6D) {
            @Override
            public boolean canUse() {
                return !BardEntity.this.isPlayingMusic() && super.canUse();
            }
        });
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
    }

    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason,
                                        @Nullable SpawnGroupData spawnData, @Nullable CompoundTag dataTag) {
        SpawnGroupData data = super.finalizeSpawn(level, difficulty, reason, spawnData, dataTag);
        this.entityData.set(DATA_SKIN, this.random.nextInt(MAX_SKINS));
        boolean aether = Dimensions.isAether(level);
        this.entityData.set(DATA_AETHER, aether);
        equipInstrument();
        rollRepertoire();
        EquipmentDrops.disableAll(this);
        return data;
    }

    private void equipInstrument() {
        List<GenshinInstrumentCompat.InstrumentChoice> pool = GenshinInstrumentCompat.instrumentPool();
        if (!pool.isEmpty()) {
            this.instrument = pool.get(this.random.nextInt(pool.size()));
            this.setItemSlot(EquipmentSlot.MAINHAND, this.instrument.held().copy());
            if (!this.instrument.offhand().isEmpty()) {
                this.setItemSlot(EquipmentSlot.OFFHAND, this.instrument.offhand().copy());
            }
            return;
        }
        this.instrument = null;
        ItemStack horn = new ItemStack(Items.GOAT_HORN);
        InstrumentItem.setRandom(horn, InstrumentTags.GOAT_HORNS, this.random);
        this.setItemSlot(EquipmentSlot.MAINHAND, horn);
        this.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
    }

    public void startSong() {
        ensureRepertoire();
        if (this.repertoire.isEmpty()) {
            return;
        }
        BardSongs.Song song = BardSongs.byId(this.repertoire.get(this.random.nextInt(this.repertoire.size())));
        if (song == null) {
            return;
        }
        beginSong(song, 1);
    }

    public boolean startSong(String id) {
        BardSongs.Song song = BardSongs.byId(id);
        if (song == null || song.notes().isEmpty()) {
            return false;
        }
        beginSong(song, 1);
        return true;
    }

    private void beginSong(BardSongs.Song song, int loops) {
        this.currentSong = song;
        this.songTick = 0;
        this.noteIndex = 0;
        this.songLoopsLeft = Math.max(1, loops);
        this.entityData.set(DATA_PLAYING, true);
        this.getNavigation().stop();
    }

    public void stopSong() {
        this.currentSong = null;
        this.entityData.set(DATA_PLAYING, false);
        this.musicCooldown = 4000 + this.random.nextInt(4000);
    }

    public void tickSong() {
        if (this.currentSong == null) {
            return;
        }
        this.songTick++;
        if (!GenshinInstrumentCompat.anyLoaded()) {
            if (this.songTick == 1 || (this.songTick == 40 && this.random.nextBoolean())) {
                playGoatHorn();
            }
            int goatEnd = 80 * Math.max(1, this.songLoopsLeft);
            if (this.songTick > goatEnd) {
                stopSong();
            }
            return;
        }
        while (this.noteIndex < this.currentSong.notes().size()) {
            BardSongs.Note note = this.currentSong.notes().get(this.noteIndex);
            if (note.tick() > this.songTick) {
                break;
            }
            playNote(note.midi());
            this.noteIndex++;
        }
        if (this.noteIndex >= this.currentSong.notes().size() && this.songTick >= this.currentSong.cycleTicks()) {
            this.songLoopsLeft--;
            if (this.songLoopsLeft > 0) {
                this.songTick = 0;
                this.noteIndex = 0;
                return;
            }
            if (this.songTick >= this.currentSong.lengthTicks()) {
                stopSong();
            }
        }
    }

    private void playNote(int midi) {
        if (this.instrument != null && GenshinInstrumentCompat.anyLoaded()) {
            GenshinInstrumentCompat.playNote(this, this.instrument.instrumentId(), this.instrument.soundKey(), midi);
            return;
        }
        playGoatHorn();
    }

    private void playGoatHorn() {
        ItemStack stack = this.getMainHandItem();
        if (!stack.is(Items.GOAT_HORN)) {
            return;
        }
        CompoundTag tag = stack.getTag();
        if (tag == null || !tag.contains("instrument", 8)) {
            return;
        }
        ResourceLocation id = ResourceLocation.tryParse(tag.getString("instrument"));
        if (id == null) {
            return;
        }
        Instrument instrument = BuiltInRegistries.INSTRUMENT.get(id);
        if (instrument != null) {
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                    instrument.soundEvent().value(), SoundSource.RECORDS, 3.0F, 1.0F);
        }
    }

    public boolean hasNearbyAudience() {
        refreshAudienceCache();
        return this.cachedAudience;
    }

    public boolean anotherBardPlaying() {
        refreshAudienceCache();
        return this.cachedOtherBard;
    }

    private void refreshAudienceCache() {
        if (this.tickCount - this.audienceSampleTick < AUDIENCE_SAMPLE_INTERVAL && this.audienceSampleTick >= 0) {
            return;
        }
        this.audienceSampleTick = this.tickCount;
        AABB audienceBox = this.getBoundingBox().inflate(24.0D);
        this.cachedAudience = !this.level().getEntitiesOfClass(Player.class, audienceBox,
                player -> !player.isSpectator()).isEmpty();
        AABB bardBox = this.getBoundingBox().inflate(32.0D);
        this.cachedOtherBard = false;
        for (BardEntity other : this.level().getEntitiesOfClass(BardEntity.class, bardBox,
                bard -> bard != this && bard.isPlayingMusic())) {
            this.cachedOtherBard = true;
            break;
        }
    }

    public boolean tryPlayCatalogSong(ServerPlayer player, String songId) {
        if (player.distanceTo(this) > 8.0D) {
            return false;
        }
        ensureRepertoire();
        int index = this.repertoire.indexOf(songId);
        if (index < 0) {
            return false;
        }
        boolean unlocked = index < BardSongs.UNLOCKED_DEFAULT || GuitarPickItem.hasForDiscount(player)
                || player.getAbilities().instabuild;
        if (!unlocked) {
            player.displayClientMessage(Component.translatable("solarsmobs.bard.catalog.locked"), true);
            return false;
        }
        BardSongs.Song song = BardSongs.byId(songId);
        if (song == null) {
            return false;
        }
        if (!player.getAbilities().instabuild) {
            if (BardFees.isOnCooldown(player)) {
                player.displayClientMessage(Component.translatable("solarsmobs.bard.catalog.rest"), true);
                return false;
            }
            if (!BardFees.takePayment(player)) {
                player.displayClientMessage(Component.translatable("solarsmobs.bard.cannot_afford"), true);
                return false;
            }
        }
        if (!player.getAbilities().instabuild) {
            BardFees.recordSuccessfulRequest(player);
            if (GuitarPickItem.isCuriosEquipped(player)) {
                RatRepCompat.adjust(player, FactionIds.VIRTUE, 1);
            }
        }
        beginSong(song, 3);
        return true;
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND) {
            return InteractionResult.PASS;
        }
        if (player instanceof ServerPlayer serverPlayer) {
            ensureRepertoire();
            ModNetwork.sendTo(serverPlayer, new OpenBardCatalogPacket(
                    this.getId(),
                    BardFees.cooldownRemaining(serverPlayer),
                    BardFees.feeStacks(serverPlayer),
                    GuitarPickItem.hasForDiscount(serverPlayer),
                    List.copyOf(this.repertoire),
                    this.repertoire.stream()
                            .map(id -> {
                                BardSongs.Song song = BardSongs.byId(id);
                                return song != null ? song.displayName() : id;
                            })
                            .toList()));
        }
        return InteractionResult.sidedSuccess(this.level().isClientSide);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!this.level().isClientSide) {
            if (isPlayingMusic()) {
                tickSong();
            }
            if (this.level() instanceof ServerLevel serverLevel) {
                this.updatePersistentAnger(serverLevel, true);
            }
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        this.addPersistentAngerSaveData(tag);
        tag.putInt("SkinIndex", getSkinIndex());
        tag.putBoolean("SpawnedInAether", spawnedInAether());
        if (this.instrument != null) {
            tag.putString("InstrumentId", this.instrument.instrumentId().toString());
            tag.putString("SoundKey", this.instrument.soundKey().toString());
        }
        ListTag songs = new ListTag();
        for (String id : this.repertoire) {
            songs.add(StringTag.valueOf(id));
        }
        tag.put("Songs", songs);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.readPersistentAngerSaveData(this.level(), tag);
        this.entityData.set(DATA_SKIN, tag.getInt("SkinIndex"));
        this.entityData.set(DATA_AETHER, tag.getBoolean("SpawnedInAether"));
        ResourceLocation id = tag.contains("InstrumentId")
                ? ResourceLocation.tryParse(tag.getString("InstrumentId")) : null;
        ResourceLocation sound = tag.contains("SoundKey")
                ? ResourceLocation.tryParse(tag.getString("SoundKey")) : null;
        if (id != null && sound != null && GenshinInstrumentCompat.isWhitelisted(id)) {
            this.instrument = new GenshinInstrumentCompat.InstrumentChoice(id, sound,
                    this.getMainHandItem(), this.getOffhandItem());
        } else {
            equipInstrument();
        }
        this.repertoire.clear();
        if (tag.contains("Songs", Tag.TAG_LIST)) {
            ListTag songs = tag.getList("Songs", Tag.TAG_STRING);
            for (int i = 0; i < songs.size() && this.repertoire.size() < BardSongs.REPERTOIRE_SIZE; i++) {
                this.repertoire.add(songs.getString(i));
            }
        }
        ensureRepertoire();
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return !this.hasCustomName();
    }

    @Override
    public boolean canAttack(LivingEntity target) {
        if (FactionRelations.cannotAttackPlayer(this, target)) {
            return false;
        }
        return super.canAttack(target);
    }

    private void rollRepertoire() {
        String instrumentPath = this.instrument != null ? this.instrument.instrumentId().getPath() : "";
        this.repertoire.clear();
        this.repertoire.addAll(BardSongs.rollRepertoire(this.random, instrumentPath));
    }

    private void ensureRepertoire() {
        this.repertoire.removeIf(id -> BardSongs.byId(id) == null);
        if (this.repertoire.size() < BardSongs.REPERTOIRE_SIZE) {
            rollRepertoire();
        }
    }

    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
        return null;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.GENERIC_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.GENERIC_DEATH;
    }

    @Override
    protected void dropCustomDeathLoot(DamageSource source, int looting, boolean recentlyHit) {
        super.dropCustomDeathLoot(source, looting, recentlyHit);
        if (!EconomyCompat.coinsEnabled()) {
            return;
        }
        float chance = 0.25F * SolarsMobsEntityConfig.dropMultiplier(this);
        if (this.random.nextFloat() >= chance) {
            return;
        }
        for (ItemStack stack : CoinServices.get().randomPurse(this.random, 25)) {
            this.spawnAtLocation(stack);
        }
    }

    private static class PlayMusicGoal extends Goal {
        private final BardEntity bard;

        PlayMusicGoal(BardEntity bard) {
            this.bard = bard;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (this.bard.isPlayingMusic()) {
                return false;
            }
            if (this.bard.musicCooldown > 0) {
                this.bard.musicCooldown--;
                return false;
            }
            if (this.bard.getTarget() != null || CrowdPathing.isCrowded(this.bard)) {
                return false;
            }
            return this.bard.hasNearbyAudience() && !this.bard.anotherBardPlaying();
        }

        @Override
        public boolean canContinueToUse() {
            return this.bard.isPlayingMusic();
        }

        @Override
        public void start() {
            if (GenshinInstrumentCompat.anyLoaded()) {
                this.bard.startSong();
            } else {
                this.bard.beginSong(new BardSongs.Song("goat_horn", "", "Goat Horn", List.of(), List.of()), 1);
            }
        }

        @Override
        public void stop() {
            if (this.bard.isPlayingMusic()) {
                this.bard.stopSong();
            }
        }
    }
}
