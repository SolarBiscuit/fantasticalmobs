package com.solarbiscuit.client.templar;

import com.solarbiscuit.entity.templar.TemplarEntity;
import com.solarbiscuit.ratlib.client.skin.HumanoidSkinTextures;
import com.solarbiscuit.ratlib.client.skin.PlayerModelRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

public class TemplarRenderer extends PlayerModelRenderer<TemplarEntity> {
    private static final HumanoidSkinTextures SKINS = new HumanoidSkinTextures("templar");

    public TemplarRenderer(EntityRendererProvider.Context context) {
        super(context, true, entity -> SKINS.pick(0));
    }
}
