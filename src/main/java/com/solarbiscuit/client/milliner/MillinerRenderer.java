package com.solarbiscuit.client.milliner;

import com.solarbiscuit.client.skin.HumanoidSkinTextures;
import com.solarbiscuit.entity.milliner.MillinerEntity;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.ResourceLocation;

public class MillinerRenderer extends HumanoidMobRenderer<MillinerEntity, HumanoidModel<MillinerEntity>> {
    private static final HumanoidSkinTextures SKINS = new HumanoidSkinTextures("milliner");

    public MillinerRenderer(EntityRendererProvider.Context context) {
        super(context, new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER)), 0.5F);
        this.addLayer(new ItemInHandLayer<>(this, context.getItemInHandRenderer()));
    }

    @Override
    public ResourceLocation getTextureLocation(MillinerEntity entity) {
        return SKINS.pick(entity.getSkinIndex());
    }
}
