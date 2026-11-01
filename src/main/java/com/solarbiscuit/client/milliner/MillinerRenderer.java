package com.solarbiscuit.client.milliner;

import com.solarbiscuit.entity.milliner.MillinerEntity;
import com.solarbiscuit.ratlib.client.skin.HumanoidSkinTextures;
import com.solarbiscuit.ratlib.client.skin.PlayerModelRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

public class MillinerRenderer extends PlayerModelRenderer<MillinerEntity> {
    private static final HumanoidSkinTextures SKINS = new HumanoidSkinTextures("milliner");

    public MillinerRenderer(EntityRendererProvider.Context context) {
        // Armor layer on: without Simple Hats the worn "hat" can be a vanilla helmet.
        super(context, true, entity -> SKINS.pick(entity.getSkinIndex()));
    }
}
