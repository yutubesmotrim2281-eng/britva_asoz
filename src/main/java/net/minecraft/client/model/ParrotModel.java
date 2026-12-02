package net.minecraft.client.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.ParrotRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.Parrot;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ParrotModel extends EntityModel<ParrotRenderState> {
   private static final String FEATHER = "feather";
   private final ModelPart body;
   private final ModelPart tail;
   private final ModelPart leftWing;
   private final ModelPart rightWing;
   private final ModelPart head;
   private final ModelPart leftLeg;
   private final ModelPart rightLeg;

   public static ParrotModel.Pose getPose(Parrot arg0_mbe1e6d642b364fc9) {
      if (arg0_mbe1e6d642b364fc9.isPartyParrot()) {
         return ParrotModel.Pose.PARTY;
      } else if (arg0_mbe1e6d642b364fc9.isInSittingPose()) {
         return ParrotModel.Pose.SITTING;
      } else {
         return arg0_mbe1e6d642b364fc9.isFlying() ? ParrotModel.Pose.FLYING : ParrotModel.Pose.STANDING;
      }
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition local0_0_m1f5e538a5eb9ba36 = new MeshDefinition();
      PartDefinition local1_1_m1f5e538a5eb9ba36 = local0_0_m1f5e538a5eb9ba36.getRoot();
      local1_1_m1f5e538a5eb9ba36.addOrReplaceChild(
         "body",
         CubeListBuilder.create().texOffs(2, 8).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 6.0F, 3.0F),
         PartPose.offsetAndRotation(0.0F, 16.5F, -3.0F, 0.4937F, 0.0F, 0.0F)
      );
      local1_1_m1f5e538a5eb9ba36.addOrReplaceChild(
         "tail",
         CubeListBuilder.create().texOffs(22, 1).addBox(-1.5F, -1.0F, -1.0F, 3.0F, 4.0F, 1.0F),
         PartPose.offsetAndRotation(0.0F, 21.07F, 1.16F, 1.015F, 0.0F, 0.0F)
      );
      local1_1_m1f5e538a5eb9ba36.addOrReplaceChild(
         "left_wing",
         CubeListBuilder.create().texOffs(19, 8).addBox(-0.5F, 0.0F, -1.5F, 1.0F, 5.0F, 3.0F),
         PartPose.offsetAndRotation(1.5F, 16.94F, -2.76F, -0.6981F, (float) -Math.PI, 0.0F)
      );
      local1_1_m1f5e538a5eb9ba36.addOrReplaceChild(
         "right_wing",
         CubeListBuilder.create().texOffs(19, 8).addBox(-0.5F, 0.0F, -1.5F, 1.0F, 5.0F, 3.0F),
         PartPose.offsetAndRotation(-1.5F, 16.94F, -2.76F, -0.6981F, (float) -Math.PI, 0.0F)
      );
      PartDefinition local2_2_m1f5e538a5eb9ba36 = local1_1_m1f5e538a5eb9ba36.addOrReplaceChild(
         "head", CubeListBuilder.create().texOffs(2, 2).addBox(-1.0F, -1.5F, -1.0F, 2.0F, 3.0F, 2.0F), PartPose.offset(0.0F, 15.69F, -2.76F)
      );
      local2_2_m1f5e538a5eb9ba36.addOrReplaceChild(
         "head2", CubeListBuilder.create().texOffs(10, 0).addBox(-1.0F, -0.5F, -2.0F, 2.0F, 1.0F, 4.0F), PartPose.offset(0.0F, -2.0F, -1.0F)
      );
      local2_2_m1f5e538a5eb9ba36.addOrReplaceChild(
         "beak1", CubeListBuilder.create().texOffs(11, 7).addBox(-0.5F, -1.0F, -0.5F, 1.0F, 2.0F, 1.0F), PartPose.offset(0.0F, -0.5F, -1.5F)
      );
      local2_2_m1f5e538a5eb9ba36.addOrReplaceChild(
         "beak2", CubeListBuilder.create().texOffs(16, 7).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F), PartPose.offset(0.0F, -1.75F, -2.45F)
      );
      local2_2_m1f5e538a5eb9ba36.addOrReplaceChild(
         "feather",
         CubeListBuilder.create().texOffs(2, 18).addBox(0.0F, -4.0F, -2.0F, 0.0F, 5.0F, 4.0F),
         PartPose.offsetAndRotation(0.0F, -2.15F, 0.15F, -0.2214F, 0.0F, 0.0F)
      );
      CubeListBuilder local3_3_m1f5e538a5eb9ba36 = CubeListBuilder.create().texOffs(14, 18).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F);
      local1_1_m1f5e538a5eb9ba36.addOrReplaceChild(
         "left_leg", local3_3_m1f5e538a5eb9ba36, PartPose.offsetAndRotation(1.0F, 22.0F, -1.05F, -0.0299F, 0.0F, 0.0F)
      );
      local1_1_m1f5e538a5eb9ba36.addOrReplaceChild(
         "right_leg", local3_3_m1f5e538a5eb9ba36, PartPose.offsetAndRotation(-1.0F, 22.0F, -1.05F, -0.0299F, 0.0F, 0.0F)
      );
      return LayerDefinition.create(local0_0_m1f5e538a5eb9ba36, 32, 32);
   }

   public ParrotModel(ModelPart arg0_m01542482b7bb586f) {
      super(arg0_m01542482b7bb586f);
      this.body = arg0_m01542482b7bb586f.getChild("body");
      this.tail = arg0_m01542482b7bb586f.getChild("tail");
      this.leftWing = arg0_m01542482b7bb586f.getChild("left_wing");
      this.rightWing = arg0_m01542482b7bb586f.getChild("right_wing");
      this.head = arg0_m01542482b7bb586f.getChild("head");
      this.leftLeg = arg0_m01542482b7bb586f.getChild("left_leg");
      this.rightLeg = arg0_m01542482b7bb586f.getChild("right_leg");
   }

   private void prepare(ParrotModel.Pose arg0_m897e49cd7bf9570f) {
      switch (arg0_m897e49cd7bf9570f) {
         case FLYING:
            this.leftLeg.xRot += (float) (Math.PI * 2.0 / 9.0);
            this.rightLeg.xRot += (float) (Math.PI * 2.0 / 9.0);
         case STANDING:
         case ON_SHOULDER:
         default:
            break;
         case SITTING:
            float local2_4_m897e49cd7bf9570f = 1.9F;
            this.head.y++;
            this.tail.xRot += (float) (Math.PI / 6);
            this.tail.y++;
            this.body.y++;
            this.leftWing.zRot = -0.0873F;
            this.leftWing.y++;
            this.rightWing.zRot = 0.0873F;
            this.rightWing.y++;
            this.leftLeg.y++;
            this.rightLeg.y++;
            this.leftLeg.xRot++;
            this.rightLeg.xRot++;
            break;
         case PARTY:
            this.leftLeg.zRot = (float) (-Math.PI / 9);
            this.rightLeg.zRot = (float) (Math.PI / 9);
      }
   }

   public void setupAnim(ParrotRenderState arg0_m3bc61a01254591f1) {
      super.setupAnim(arg0_m3bc61a01254591f1);
      this.prepare(arg0_m3bc61a01254591f1.pose);
      this.head.xRot = arg0_m3bc61a01254591f1.xRot * (float) (Math.PI / 180.0);
      this.head.yRot = arg0_m3bc61a01254591f1.yRot * (float) (Math.PI / 180.0);
      switch (arg0_m3bc61a01254591f1.pose) {
         case STANDING:
            this.leftLeg.xRot = this.leftLeg.xRot
               + Mth.cos(arg0_m3bc61a01254591f1.walkAnimationPos * 0.6662F) * 1.4F * arg0_m3bc61a01254591f1.walkAnimationSpeed;
            this.rightLeg.xRot = this.rightLeg.xRot
               + Mth.cos(arg0_m3bc61a01254591f1.walkAnimationPos * 0.6662F + (float) Math.PI) * 1.4F * arg0_m3bc61a01254591f1.walkAnimationSpeed;
         case FLYING:
         case ON_SHOULDER:
         default:
            float local2_3_m3bc61a01254591f1 = arg0_m3bc61a01254591f1.flapAngle * 0.3F;
            this.head.y += local2_3_m3bc61a01254591f1;
            this.tail.xRot = this.tail.xRot + Mth.cos(arg0_m3bc61a01254591f1.walkAnimationPos * 0.6662F) * 0.3F * arg0_m3bc61a01254591f1.walkAnimationSpeed;
            this.tail.y += local2_3_m3bc61a01254591f1;
            this.body.y += local2_3_m3bc61a01254591f1;
            this.leftWing.zRot = -0.0873F - arg0_m3bc61a01254591f1.flapAngle;
            this.leftWing.y += local2_3_m3bc61a01254591f1;
            this.rightWing.zRot = 0.0873F + arg0_m3bc61a01254591f1.flapAngle;
            this.rightWing.y += local2_3_m3bc61a01254591f1;
            this.leftLeg.y += local2_3_m3bc61a01254591f1;
            this.rightLeg.y += local2_3_m3bc61a01254591f1;
         case SITTING:
            break;
         case PARTY:
            float local3_6_m3bc61a01254591f1 = Mth.cos(arg0_m3bc61a01254591f1.ageInTicks);
            float local4_7_m3bc61a01254591f1 = Mth.sin(arg0_m3bc61a01254591f1.ageInTicks);
            this.head.x += local3_6_m3bc61a01254591f1;
            this.head.y += local4_7_m3bc61a01254591f1;
            this.head.xRot = 0.0F;
            this.head.yRot = 0.0F;
            this.head.zRot = Mth.sin(arg0_m3bc61a01254591f1.ageInTicks) * 0.4F;
            this.body.x += local3_6_m3bc61a01254591f1;
            this.body.y += local4_7_m3bc61a01254591f1;
            this.leftWing.zRot = -0.0873F - arg0_m3bc61a01254591f1.flapAngle;
            this.leftWing.x += local3_6_m3bc61a01254591f1;
            this.leftWing.y += local4_7_m3bc61a01254591f1;
            this.rightWing.zRot = 0.0873F + arg0_m3bc61a01254591f1.flapAngle;
            this.rightWing.x += local3_6_m3bc61a01254591f1;
            this.rightWing.y += local4_7_m3bc61a01254591f1;
            this.tail.x += local3_6_m3bc61a01254591f1;
            this.tail.y += local4_7_m3bc61a01254591f1;
      }
   }

   @OnlyIn(Dist.CLIENT)
   public enum Pose {
      FLYING,
      STANDING,
      SITTING,
      PARTY,
      ON_SHOULDER;
   }
}
