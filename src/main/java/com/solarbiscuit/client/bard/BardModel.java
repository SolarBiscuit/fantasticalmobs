package com.solarbiscuit.client.bard;

import com.solarbiscuit.entity.bard.BardEntity;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.item.Items;

public class BardModel extends HumanoidModel<BardEntity> {
    public BardModel(ModelPart root) {
        super(root);
    }

    @Override
    public void setupAnim(BardEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        if (!entity.isPlayingMusic()) {
            return;
        }
        if (entity.getMainHandItem().is(Items.GOAT_HORN)) {
            this.rightArm.xRot = (float) Math.toRadians(-90);
            this.rightArm.yRot = (float) Math.toRadians(-25);
            this.rightArm.zRot = 0.0F;
            return;
        }
        this.rightArm.xRot = (float) Math.toRadians(-80);
        this.rightArm.yRot = (float) Math.toRadians(-18);
        this.rightArm.zRot = (float) Math.toRadians(8);
        this.leftArm.xRot = (float) Math.toRadians(-72);
        this.leftArm.yRot = (float) Math.toRadians(22);
        this.leftArm.zRot = (float) Math.toRadians(-10);
    }
}
