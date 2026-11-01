package com.solarbiscuit.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.solarbiscuit.entity.NeutralHumanoidEntity;
import com.solarbiscuit.ratlib.client.skin.HumanoidSkinTextures;
import com.solarbiscuit.ratlib.client.skin.SkinArms;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.ResourceLocation;

/**
 * Renderer for {@link NeutralHumanoidEntity} mobs. Skins come from
 * {@code textures/entity/<folder>/}; the model switches between slim and standard arms per skin.
 */
public class NeutralHumanoidRenderer<T extends NeutralHumanoidEntity> extends HumanoidMobRenderer<T, HumanoidModel<T>> {
    private final HumanoidSkinTextures skins;
    private final HumanoidModel<T> wideModel;
    private final HumanoidModel<T> slimModel;

    public NeutralHumanoidRenderer(EntityRendererProvider.Context context, HumanoidSkinTextures skins) {
        super(context, new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER)), 0.5F);
        this.skins = skins;
        this.wideModel = this.model;
        this.slimModel = new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER_SLIM));
        this.addLayer(new ItemInHandLayer<>(this, context.getItemInHandRenderer()));
        this.addLayer(new HumanoidArmorLayer<>(this,
                new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER_INNER_ARMOR)),
                new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR)),
                context.getModelManager()));
    }

    @Override
    public void render(T entity, float entityYaw, float partialTicks, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight) {
        // Skins may be 3px (slim) or 4px (standard) armed; match the model to the chosen skin.
        this.model = SkinArms.isSlim(getTextureLocation(entity)) ? this.slimModel : this.wideModel;
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        return this.skins.pick(entity.getSkinIndex());
    }
}
