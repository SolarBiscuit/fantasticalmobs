package com.solarbiscuit.client.arborist;

import com.solarbiscuit.entity.arborist.ArboristEntity;
import com.solarbiscuit.ratlib.client.skin.HumanoidSkinTextures;
import com.solarbiscuit.ratlib.client.skin.PlayerModelRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public class ArboristRenderer extends PlayerModelRenderer<ArboristEntity> {
    private static final HumanoidSkinTextures SKINS = new HumanoidSkinTextures("arborist");

    public ArboristRenderer(EntityRendererProvider.Context context) {
        super(context, false, ArboristRenderer::texture);
    }

    private static ResourceLocation texture(ArboristEntity entity) {
        if ("aether".equals(entity.level().dimension().location().getNamespace())) {
            return SKINS.pickAether(0);
        }
        return SKINS.pick(0);
    }
}
