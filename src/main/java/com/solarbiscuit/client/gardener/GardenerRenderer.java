package com.solarbiscuit.client.gardener;

import com.solarbiscuit.entity.gardener.GardenerEntity;
import com.solarbiscuit.ratlib.client.skin.HumanoidSkinTextures;
import com.solarbiscuit.ratlib.client.skin.PlayerModelRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

public class GardenerRenderer extends PlayerModelRenderer<GardenerEntity> {
    private static final HumanoidSkinTextures SKINS = new HumanoidSkinTextures("gardener");

    public GardenerRenderer(EntityRendererProvider.Context context) {
        super(context, false, entity -> SKINS.pick(0));
    }
}
