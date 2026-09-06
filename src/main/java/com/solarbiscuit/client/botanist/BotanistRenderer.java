package com.solarbiscuit.client.botanist;

import com.solarbiscuit.entity.botanist.BotanistEntity;
import com.solarbiscuit.ratlib.client.skin.HumanoidSkinTextures;
import com.solarbiscuit.ratlib.client.skin.PlayerModelRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

public class BotanistRenderer extends PlayerModelRenderer<BotanistEntity> {
    private static final HumanoidSkinTextures SKINS = new HumanoidSkinTextures("botanist");

    public BotanistRenderer(EntityRendererProvider.Context context) {
        super(context, false, entity -> SKINS.pick(0));
    }
}
