package com.solarbiscuit.client.bard;

import com.solarbiscuit.ratlib.client.skin.HumanoidSkinTextures;
import com.solarbiscuit.entity.bard.BardEntity;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.ResourceLocation;

public class BardRenderer extends HumanoidMobRenderer<BardEntity, BardModel> {
    private static final HumanoidSkinTextures SKINS = new HumanoidSkinTextures("bard");

    public BardRenderer(EntityRendererProvider.Context context) {
        super(context, new BardModel(context.bakeLayer(ModelLayers.PLAYER_SLIM)), 0.5F);
        this.addLayer(new ItemInHandLayer<>(this, context.getItemInHandRenderer()));
    }

    @Override
    public ResourceLocation getTextureLocation(BardEntity entity) {
        if (entity.spawnedInAether()) {
            return SKINS.pickAether(0);
        }
        return SKINS.pick(entity.getSkinIndex());
    }
}
