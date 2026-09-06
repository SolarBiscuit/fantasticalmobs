package com.solarbiscuit.client.thief;

import com.solarbiscuit.entity.thief.ThiefEntity;
import com.solarbiscuit.ratlib.client.skin.HumanoidSkinTextures;
import com.solarbiscuit.ratlib.client.skin.PlayerModelRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

public class ThiefRenderer extends PlayerModelRenderer<ThiefEntity> {
    private static final HumanoidSkinTextures SKINS = new HumanoidSkinTextures("thief");

    public ThiefRenderer(EntityRendererProvider.Context context) {
        super(context, true, entity -> SKINS.pick(entity.getSkinIndex()));
    }
}
