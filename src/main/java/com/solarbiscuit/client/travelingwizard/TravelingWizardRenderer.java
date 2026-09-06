package com.solarbiscuit.client.travelingwizard;

import com.solarbiscuit.entity.travelingwizard.TravelingWizardEntity;
import com.solarbiscuit.ratlib.client.skin.HumanoidSkinTextures;
import com.solarbiscuit.ratlib.client.skin.PlayerModelRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

public class TravelingWizardRenderer extends PlayerModelRenderer<TravelingWizardEntity> {
    private static final HumanoidSkinTextures SKINS = new HumanoidSkinTextures("traveling_wizard");

    public TravelingWizardRenderer(EntityRendererProvider.Context context) {
        super(context, true, entity -> SKINS.pick(0));
    }
}
