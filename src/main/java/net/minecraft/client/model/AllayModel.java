package net.minecraft.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.state.AllayRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.mojang.math.Axis;

@OnlyIn(Dist.CLIENT)
public class AllayModel extends EntityModel<AllayRenderState> implements ArmedModel {
   private final ModelPart head = this.root.getChild("head");
   private final ModelPart body = this.root.getChild("body");
   private final ModelPart right_arm = this.body.getChild("right_arm");
   private final ModelPart left_arm = this.body.getChild("left_arm");
   private final ModelPart right_wing = this.body.getChild("right_wing");
   private final ModelPart left_wing = this.body.getChild("left_wing");
   private static final float FLYING_ANIMATION_X_ROT = (float) (Math.PI / 4);
   private static final float MAX_HAND_HOLDING_ITEM_X_ROT_RAD = -1.134464F;
   private static final float MIN_HAND_HOLDING_ITEM_X_ROT_RAD = (float) (-Math.PI / 3);

   public static LayerDefinition createBodyLayer() {
      MeshDefinition local0_0_m985b67751c2e4d48 = new MeshDefinition();
      PartDefinition local1_1_m985b67751c2e4d48 = local0_0_m985b67751c2e4d48.getRoot();
      PartDefinition local2_2_m985b67751c2e4d48 = local1_1_m985b67751c2e4d48.addOrReplaceChild(
         "root", CubeListBuilder.create(), PartPose.offset(0.0F, 23.5F, 0.0F)
      );
      local2_2_m985b67751c2e4d48.addOrReplaceChild(
         "head",
         CubeListBuilder.create().texOffs(0, 0).addBox(-2.5F, -5.0F, -2.5F, 5.0F, 5.0F, 5.0F, new CubeDeformation(0.0F)),
         PartPose.offset(0.0F, -3.99F, 0.0F)
      );
      PartDefinition local3_3_m985b67751c2e4d48 = local2_2_m985b67751c2e4d48.addOrReplaceChild(
         "body",
         CubeListBuilder.create()
            .texOffs(0, 10)
            .addBox(-1.5F, 0.0F, -1.0F, 3.0F, 4.0F, 2.0F, new CubeDeformation(0.0F))
            .texOffs(0, 16)
            .addBox(-1.5F, 0.0F, -1.0F, 3.0F, 5.0F, 2.0F, new CubeDeformation(-0.2F)),
         PartPose.offset(0.0F, -4.0F, 0.0F)
      );
      local3_3_m985b67751c2e4d48.addOrReplaceChild(
         "right_arm",
         CubeListBuilder.create().texOffs(23, 0).addBox(-0.75F, -0.5F, -1.0F, 1.0F, 4.0F, 2.0F, new CubeDeformation(-0.01F)),
         PartPose.offset(-1.75F, 0.5F, 0.0F)
      );
      local3_3_m985b67751c2e4d48.addOrReplaceChild(
         "left_arm",
         CubeListBuilder.create().texOffs(23, 6).addBox(-0.25F, -0.5F, -1.0F, 1.0F, 4.0F, 2.0F, new CubeDeformation(-0.01F)),
         PartPose.offset(1.75F, 0.5F, 0.0F)
      );
      local3_3_m985b67751c2e4d48.addOrReplaceChild(
         "right_wing",
         CubeListBuilder.create().texOffs(16, 14).addBox(0.0F, 1.0F, 0.0F, 0.0F, 5.0F, 8.0F, new CubeDeformation(0.0F)),
         PartPose.offset(-0.5F, 0.0F, 0.6F)
      );
      local3_3_m985b67751c2e4d48.addOrReplaceChild(
         "left_wing",
         CubeListBuilder.create().texOffs(16, 14).addBox(0.0F, 1.0F, 0.0F, 0.0F, 5.0F, 8.0F, new CubeDeformation(0.0F)),
         PartPose.offset(0.5F, 0.0F, 0.6F)
      );
      return LayerDefinition.create(local0_0_m985b67751c2e4d48, 32, 32);
   }

   public void setupAnim(AllayRenderState arg0_m2e7ec51d912d67e2) {
      super.setupAnim(arg0_m2e7ec51d912d67e2);
      float local2_1_m2e7ec51d912d67e2 = arg0_m2e7ec51d912d67e2.walkAnimationSpeed;
      float local3_2_m2e7ec51d912d67e2 = arg0_m2e7ec51d912d67e2.walkAnimationPos;
      float local4_3_m2e7ec51d912d67e2 = arg0_m2e7ec51d912d67e2.ageInTicks * 20.0F * (float) (Math.PI / 180.0) + local3_2_m2e7ec51d912d67e2;
      float local5_4_m2e7ec51d912d67e2 = Mth.cos(local4_3_m2e7ec51d912d67e2) * (float) Math.PI * 0.15F + local2_1_m2e7ec51d912d67e2;
      float local6_5_m2e7ec51d912d67e2 = arg0_m2e7ec51d912d67e2.ageInTicks * 9.0F * (float) (Math.PI / 180.0);
      float local7_6_m2e7ec51d912d67e2 = Math.min(local2_1_m2e7ec51d912d67e2 / 0.3F, 1.0F);
      float local8_7_m2e7ec51d912d67e2 = 1.0F - local7_6_m2e7ec51d912d67e2;
      float local9_8_m2e7ec51d912d67e2 = arg0_m2e7ec51d912d67e2.holdingAnimationProgress;
      if (arg0_m2e7ec51d912d67e2.isDancing) {
         float local10_9_m2e7ec51d912d67e2 = arg0_m2e7ec51d912d67e2.ageInTicks * 8.0F * (float) (Math.PI / 180.0) + local2_1_m2e7ec51d912d67e2;
         float local11_10_m2e7ec51d912d67e2 = Mth.cos(local10_9_m2e7ec51d912d67e2) * 16.0F * (float) (Math.PI / 180.0);
         float local12_11_m2e7ec51d912d67e2 = arg0_m2e7ec51d912d67e2.spinningProgress;
         float local13_12_m2e7ec51d912d67e2 = Mth.cos(local10_9_m2e7ec51d912d67e2) * 14.0F * (float) (Math.PI / 180.0);
         float local14_13_m2e7ec51d912d67e2 = Mth.cos(local10_9_m2e7ec51d912d67e2) * 30.0F * (float) (Math.PI / 180.0);
         this.root.yRot = arg0_m2e7ec51d912d67e2.isSpinning ? (float) (Math.PI * 4) * local12_11_m2e7ec51d912d67e2 : this.root.yRot;
         this.root.zRot = local11_10_m2e7ec51d912d67e2 * (1.0F - local12_11_m2e7ec51d912d67e2);
         this.head.yRot = local14_13_m2e7ec51d912d67e2 * (1.0F - local12_11_m2e7ec51d912d67e2);
         this.head.zRot = local13_12_m2e7ec51d912d67e2 * (1.0F - local12_11_m2e7ec51d912d67e2);
      } else {
         this.head.xRot = arg0_m2e7ec51d912d67e2.xRot * (float) (Math.PI / 180.0);
         this.head.yRot = arg0_m2e7ec51d912d67e2.yRot * (float) (Math.PI / 180.0);
      }

      this.right_wing.xRot = 0.43633232F * (1.0F - local7_6_m2e7ec51d912d67e2);
      this.right_wing.yRot = (float) (-Math.PI / 4) + local5_4_m2e7ec51d912d67e2;
      this.left_wing.xRot = 0.43633232F * (1.0F - local7_6_m2e7ec51d912d67e2);
      this.left_wing.yRot = (float) (Math.PI / 4) - local5_4_m2e7ec51d912d67e2;
      this.body.xRot = local7_6_m2e7ec51d912d67e2 * (float) (Math.PI / 4);
      float local10_19_m2e7ec51d912d67e2 = local9_8_m2e7ec51d912d67e2 * Mth.lerp(local7_6_m2e7ec51d912d67e2, (float) (-Math.PI / 3), -1.134464F);
      this.root.y = this.root.y + (float)Math.cos(local6_5_m2e7ec51d912d67e2) * 0.25F * local8_7_m2e7ec51d912d67e2;
      this.right_arm.xRot = local10_19_m2e7ec51d912d67e2;
      this.left_arm.xRot = local10_19_m2e7ec51d912d67e2;
      float local11_20_m2e7ec51d912d67e2 = local8_7_m2e7ec51d912d67e2 * (1.0F - local9_8_m2e7ec51d912d67e2);
      float local12_21_m2e7ec51d912d67e2 = 0.43633232F
         - Mth.cos(local6_5_m2e7ec51d912d67e2 + (float) (Math.PI * 3.0 / 2.0)) * (float) Math.PI * 0.075F * local11_20_m2e7ec51d912d67e2;
      this.left_arm.zRot = -local12_21_m2e7ec51d912d67e2;
      this.right_arm.zRot = local12_21_m2e7ec51d912d67e2;
      this.right_arm.yRot = 0.27925268F * local9_8_m2e7ec51d912d67e2;
      this.left_arm.yRot = -0.27925268F * local9_8_m2e7ec51d912d67e2;
   }

   @Override
   public void translateToHand(HumanoidArm arg0_m8d6e8b606b47cf06, PoseStack arg1_m8d6e8b606b47cf06) {
      float local3_1_m8d6e8b606b47cf06 = 1.0F;
      float local4_2_m8d6e8b606b47cf06 = 3.0F;
      this.root.translateAndRotate(arg1_m8d6e8b606b47cf06);
      this.body.translateAndRotate(arg1_m8d6e8b606b47cf06);
      arg1_m8d6e8b606b47cf06.translate(0.0F, 0.0625F, 0.1875F);
      arg1_m8d6e8b606b47cf06.mulPose(com.mojang.math.Axis.XP.rotation(this.right_arm.xRot));
      arg1_m8d6e8b606b47cf06.scale(0.7F, 0.7F, 0.7F);
      arg1_m8d6e8b606b47cf06.translate(0.0625F, 0.0F, 0.0F);
   }

   public AllayModel(ModelPart arg0_m6fa42eefaa3a582f) {
      super(arg0_m6fa42eefaa3a582f.getChild("root"), RenderType::entityTranslucent);
   }
}
