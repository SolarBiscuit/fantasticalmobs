package com.solarbiscuit.entity.forgottenknight;

import com.solarbiscuit.compat.fantasyarmor.FantasyArmorCompat;
import com.solarbiscuit.compat.fantasyweapons.FantasyWeaponsCompat;
import com.solarbiscuit.compat.touhou.TouhouLittleMaidCompat;
import com.solarbiscuit.config.SolarsMobsEntityConfig;
import com.solarbiscuit.entity.NeutralHumanoidEntity;
import com.solarbiscuit.faction.FactionIds;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/**
 * Neutral knight haunting Moog's Voyager Structures castle ruins. Wears Fantasy Armor's Chess Board
 * Knight set when available. Only fights players who hit it, but hunts zombies and skeletons.
 */
public class ForgottenKnightEntity extends NeutralHumanoidEntity {
    public static final int MAX_SKINS = 8;
    private static final float CHESS_BOARD_CHANCE = 0.10F;

    public ForgottenKnightEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
    }

    @Override
    public ResourceLocation getFactionId() {
        return FactionIds.NEUTRAL;
    }

    @Override
    protected int maxSkins() {
        return MAX_SKINS;
    }

    @Override
    protected boolean huntsUndead() {
        return true;
    }

    /** Player health; protection comes from the chess armor when Fantasy Armor is installed. */
    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0D)
                .add(Attributes.ARMOR, 4.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.28D)
                .add(Attributes.ATTACK_DAMAGE, 1.0D)
                .add(Attributes.FOLLOW_RANGE, 24.0D);
    }

    @Override
    protected void equip(RandomSource random) {
        FantasyArmorCompat.equipChessKnight(this);
        ItemStack polearm = FantasyWeaponsCompat.weapon("weapon_chess_board_knight_polearm");
        this.setItemSlot(EquipmentSlot.MAINHAND, polearm.isEmpty() ? new ItemStack(Items.IRON_SWORD) : polearm);
    }

    @Override
    protected void dropCustomDeathLoot(DamageSource source, int looting, boolean recentlyHit) {
        super.dropCustomDeathLoot(source, looting, recentlyHit);
        // Optional-mod item, so it can't live in the loot table JSON (unknown ids break the table).
        if (this.random.nextFloat() < CHESS_BOARD_CHANCE * SolarsMobsEntityConfig.dropMultiplier(this)) {
            ItemStack board = TouhouLittleMaidCompat.chessBoard();
            if (!board.isEmpty()) {
                this.spawnAtLocation(board);
            }
        }
    }
}
