package com.solarbiscuit.client.dragonknight;

import com.solarbiscuit.compat.curios.CuriosCompat;
import com.solarbiscuit.ratlib.compat.curios.client.CuriosRenderLayers;
import com.mojang.blaze3d.vertex.PoseStack;
import com.solarbiscuit.entity.dragonknight.DragonKnightEntity;
import com.solarbiscuit.ratlib.client.skin.HumanoidSkinTextures;
import com.solarbiscuit.ratlib.client.skin.PlayerModelRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

public class DragonKnightRenderer extends PlayerModelRenderer<DragonKnightEntity> {
    private static final HumanoidSkinTextures SKINS = new HumanoidSkinTextures("dragon_knight");

    public DragonKnightRenderer(EntityRendererProvider.Context context) {
        super(context, true, entity -> SKINS.pick(entity.getSkinIndex()));
        // Curios (e.g. Feur Elytra Wings on the back slot) only render on players by default.
        if (CuriosCompat.isLoaded()) {
            CuriosRenderLayers.add(this);
        }
    }

    @Override
    protected void scale(DragonKnightEntity entity, PoseStack poseStack, float partialTick) {
        poseStack.scale(1.2F, 1.2F, 1.2F);
    }
}
