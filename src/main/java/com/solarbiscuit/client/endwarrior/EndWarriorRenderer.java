package com.solarbiscuit.client.endwarrior;

import com.solarbiscuit.entity.endwarrior.EndWarriorEntity;
import com.solarbiscuit.ratlib.client.skin.HumanoidSkinTextures;
import com.solarbiscuit.ratlib.client.skin.PlayerModelRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

public class EndWarriorRenderer extends PlayerModelRenderer<EndWarriorEntity> {
    private static final HumanoidSkinTextures SKINS = new HumanoidSkinTextures("end_warrior");

    public EndWarriorRenderer(EntityRendererProvider.Context context) {
        super(context, true, entity -> SKINS.pick(0));
    }
}
