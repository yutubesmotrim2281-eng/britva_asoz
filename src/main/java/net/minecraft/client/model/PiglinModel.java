package net.minecraft.client.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.PiglinRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.monster.piglin.PiglinArmPose;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class PiglinModel extends AbstractPiglinModel<PiglinRenderState> {
   protected void setupAttackAnimation(PiglinRenderState arg0_m14bf8f4956818d78, float arg1_m14bf8f4956818d78) {
      float local3_1_m14bf8f4956818d78 = arg0_m14bf8f4956818d78.attackTime;
      if (local3_1_m14bf8f4956818d78 > 0.0F && arg0_m14bf8f4956818d78.armPose == PiglinArmPose.ATTACKING_WITH_MELEE_WEAPON) {
         AnimationUtils.swingWeaponDown(
            this.rightArm, this.leftArm, arg0_m14bf8f4956818d78.mainArm, local3_1_m14bf8f4956818d78, arg0_m14bf8f4956818d78.ageInTicks
         );
      } else {
         super.setupAttackAnimation(arg0_m14bf8f4956818d78, arg1_m14bf8f4956818d78);
      }
   }

   private void holdWeaponHigh(PiglinRenderState arg0_m1fc23b06aceaa202) {
      if (arg0_m1fc23b06aceaa202.mainArm == HumanoidArm.LEFT) {
         this.leftArm.xRot = -1.8F;
      } else {
         this.rightArm.xRot = -1.8F;
      }
   }

   public PiglinModel(ModelPart arg0_m26f42c9f6c77cc0b) {
      super(arg0_m26f42c9f6c77cc0b);
   }

   public void setupAnim(PiglinRenderState arg0_mfd2a9e6d1980fe49) {
      super.setupAnim(arg0_mfd2a9e6d1980fe49);
      float local2_1_mfd2a9e6d1980fe49 = (float) (Math.PI / 6);
      float local3_2_mfd2a9e6d1980fe49 = arg0_mfd2a9e6d1980fe49.attackTime;
      PiglinArmPose local4_3_mfd2a9e6d1980fe49 = arg0_mfd2a9e6d1980fe49.armPose;
      if (local4_3_mfd2a9e6d1980fe49 == PiglinArmPose.DANCING) {
         float local5_4_mfd2a9e6d1980fe49 = arg0_mfd2a9e6d1980fe49.ageInTicks / 60.0F;
         this.rightEar.zRot = (float) (Math.PI / 6) + (float) (Math.PI / 180.0) * Mth.sin(local5_4_mfd2a9e6d1980fe49 * 30.0F) * 10.0F;
         this.leftEar.zRot = (float) (-Math.PI / 6) - (float) (Math.PI / 180.0) * Mth.cos(local5_4_mfd2a9e6d1980fe49 * 30.0F) * 10.0F;
         this.head.x = this.head.x + Mth.sin(local5_4_mfd2a9e6d1980fe49 * 10.0F);
         this.head.y = this.head.y + Mth.sin(local5_4_mfd2a9e6d1980fe49 * 40.0F) + 0.4F;
         this.rightArm.zRot = (float) (Math.PI / 180.0) * (70.0F + Mth.cos(local5_4_mfd2a9e6d1980fe49 * 40.0F) * 10.0F);
         this.leftArm.zRot = this.rightArm.zRot * -1.0F;
         this.rightArm.y = this.rightArm.y + (Mth.sin(local5_4_mfd2a9e6d1980fe49 * 40.0F) * 0.5F - 0.5F);
         this.leftArm.y = this.leftArm.y + Mth.sin(local5_4_mfd2a9e6d1980fe49 * 40.0F) * 0.5F + 0.5F;
         this.body.y = this.body.y + Mth.sin(local5_4_mfd2a9e6d1980fe49 * 40.0F) * 0.35F;
      } else if (local4_3_mfd2a9e6d1980fe49 == PiglinArmPose.ATTACKING_WITH_MELEE_WEAPON && local3_2_mfd2a9e6d1980fe49 == 0.0F) {
         this.holdWeaponHigh(arg0_mfd2a9e6d1980fe49);
      } else if (local4_3_mfd2a9e6d1980fe49 == PiglinArmPose.CROSSBOW_HOLD) {
         AnimationUtils.animateCrossbowHold(this.rightArm, this.leftArm, this.head, arg0_mfd2a9e6d1980fe49.mainArm == HumanoidArm.RIGHT);
      } else if (local4_3_mfd2a9e6d1980fe49 == PiglinArmPose.CROSSBOW_CHARGE) {
         AnimationUtils.animateCrossbowCharge(
            this.rightArm,
            this.leftArm,
            arg0_mfd2a9e6d1980fe49.maxCrossbowChageDuration,
            arg0_mfd2a9e6d1980fe49.ticksUsingItem,
            arg0_mfd2a9e6d1980fe49.mainArm == HumanoidArm.RIGHT
         );
      } else if (local4_3_mfd2a9e6d1980fe49 == PiglinArmPose.ADMIRING_ITEM) {
         this.head.xRot = 0.5F;
         this.head.yRot = 0.0F;
         if (arg0_mfd2a9e6d1980fe49.mainArm == HumanoidArm.LEFT) {
            this.rightArm.yRot = -0.5F;
            this.rightArm.xRot = -0.9F;
         } else {
            this.leftArm.yRot = 0.5F;
            this.leftArm.xRot = -0.9F;
         }
      }
   }

   @Override
   public void setAllVisible(boolean arg0_m1626b21c125edeaf) {
      super.setAllVisible(arg0_m1626b21c125edeaf);
      this.leftSleeve.visible = arg0_m1626b21c125edeaf;
      this.rightSleeve.visible = arg0_m1626b21c125edeaf;
      this.leftPants.visible = arg0_m1626b21c125edeaf;
      this.rightPants.visible = arg0_m1626b21c125edeaf;
      this.jacket.visible = arg0_m1626b21c125edeaf;
   }
}
