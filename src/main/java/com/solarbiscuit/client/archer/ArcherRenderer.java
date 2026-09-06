package com.solarbiscuit.client.archer;

import com.solarbiscuit.entity.archer.ArcherEntity;
import com.solarbiscuit.ratlib.client.skin.HumanoidSkinTextures;
import com.solarbiscuit.ratlib.client.skin.PlayerModelRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

public class ArcherRenderer extends PlayerModelRenderer<ArcherEntity> {
    private static final HumanoidSkinTextures SKINS = new HumanoidSkinTextures("archer");

    public ArcherRenderer(EntityRendererProvider.Context context) {
        super(context, true, entity -> SKINS.pick(entity.getSkinIndex()));
    }
}
