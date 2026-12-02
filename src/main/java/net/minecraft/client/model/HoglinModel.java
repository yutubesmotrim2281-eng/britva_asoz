package net.minecraft.client.model;

import java.util.Set;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.MeshTransformer;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.HoglinRenderState;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class HoglinModel extends EntityModel<HoglinRenderState> {
   public static final MeshTransformer BABY_TRANSFORMER = new BabyModelTransform(true, 8.0F, 6.0F, 1.9F, 2.0F, 24.0F, Set.of("head"));
   private static final float DEFAULT_HEAD_X_ROT = 0.87266463F;
   private static final float ATTACK_HEAD_X_ROT_END = (float) (-Math.PI / 9);
   private final ModelPart head;
   private final ModelPart rightEar;
   private final ModelPart leftEar;
   private final ModelPart body;
   private final ModelPart rightFrontLeg;
   private final ModelPart leftFrontLeg;
   private final ModelPart rightHindLeg;
   private final ModelPart leftHindLeg;
   private final ModelPart mane;

   public static LayerDefinition createBodyLayer() {
      MeshDefinition local0_0_m248dae0feaae4b9e = createMesh();
      return LayerDefinition.create(local0_0_m248dae0feaae4b9e, 128, 64);
   }

   public HoglinModel(ModelPart arg0_ma33de5d70c0c7d30) {
      super(arg0_ma33de5d70c0c7d30);
      this.body = arg0_ma33de5d70c0c7d30.getChild("body");
      this.mane = this.body.getChild("mane");
      this.head = arg0_ma33de5d70c0c7d30.getChild("head");
      this.rightEar = this.head.getChild("right_ear");
      this.leftEar = this.head.getChild("left_ear");
      this.rightFrontLeg = arg0_ma33de5d70c0c7d30.getChild("right_front_leg");
      this.leftFrontLeg = arg0_ma33de5d70c0c7d30.getChild("left_front_leg");
      this.rightHindLeg = arg0_ma33de5d70c0c7d30.getChild("right_hind_leg");
      this.leftHindLeg = arg0_ma33de5d70c0c7d30.getChild("left_hind_leg");
   }

   public static LayerDefinition createBabyLayer() {
      MeshDefinition local0_0_m9e7caf4dba06dd4b = createMesh();
      PartDefinition local1_1_m9e7caf4dba06dd4b = local0_0_m9e7caf4dba06dd4b.getRoot().getChild("body");
      local1_1_m9e7caf4dba06dd4b.addOrReplaceChild(
         "mane",
         CubeListBuilder.create().texOffs(90, 33).addBox(0.0F, 0.0F, -9.0F, 0.0F, 10.0F, 19.0F, new CubeDeformation(0.001F)),
         PartPose.offset(0.0F, -14.0F, -3.0F)
      );
      return LayerDefinition.create(local0_0_m9e7caf4dba06dd4b, 128, 64).apply(BABY_TRANSFORMER);
   }

   public void setupAnim(HoglinRenderState arg0_m5cde7d5146e9881d) {
      super.setupAnim(arg0_m5cde7d5146e9881d);
      float local2_1_m5cde7d5146e9881d = arg0_m5cde7d5146e9881d.walkAnimationSpeed;
      float local3_2_m5cde7d5146e9881d = arg0_m5cde7d5146e9881d.walkAnimationPos;
      this.rightEar.zRot = (float) (-Math.PI * 2.0 / 9.0) - local2_1_m5cde7d5146e9881d * Mth.sin(local3_2_m5cde7d5146e9881d);
      this.leftEar.zRot = (float) (Math.PI * 2.0 / 9.0) + local2_1_m5cde7d5146e9881d * Mth.sin(local3_2_m5cde7d5146e9881d);
      this.head.yRot = arg0_m5cde7d5146e9881d.yRot * (float) (Math.PI / 180.0);
      float local4_3_m5cde7d5146e9881d = 1.0F - Mth.abs(10 - 2 * arg0_m5cde7d5146e9881d.attackAnimationRemainingTicks) / 10.0F;
      this.head.xRot = Mth.lerp(local4_3_m5cde7d5146e9881d, 0.87266463F, (float) (-Math.PI / 9));
      if (arg0_m5cde7d5146e9881d.isBaby) {
         this.head.y += local4_3_m5cde7d5146e9881d * 2.5F;
      }

      float local5_5_m5cde7d5146e9881d = 1.2F;
      this.rightFrontLeg.xRot = Mth.cos(local3_2_m5cde7d5146e9881d) * 1.2F * local2_1_m5cde7d5146e9881d;
      this.leftFrontLeg.xRot = Mth.cos(local3_2_m5cde7d5146e9881d + (float) Math.PI) * 1.2F * local2_1_m5cde7d5146e9881d;
      this.rightHindLeg.xRot = this.leftFrontLeg.xRot;
      this.leftHindLeg.xRot = this.rightFrontLeg.xRot;
   }

   private static MeshDefinition createMesh() {
      MeshDefinition local0_0_mf9286a67949f7d08 = new MeshDefinition();
      PartDefinition local1_1_mf9286a67949f7d08 = local0_0_mf9286a67949f7d08.getRoot();
      PartDefinition local2_2_mf9286a67949f7d08 = local1_1_mf9286a67949f7d08.addOrReplaceChild(
         "body", CubeListBuilder.create().texOffs(1, 1).addBox(-8.0F, -7.0F, -13.0F, 16.0F, 14.0F, 26.0F), PartPose.offset(0.0F, 7.0F, 0.0F)
      );
      local2_2_mf9286a67949f7d08.addOrReplaceChild(
         "mane",
         CubeListBuilder.create().texOffs(90, 33).addBox(0.0F, 0.0F, -9.0F, 0.0F, 10.0F, 19.0F, new CubeDeformation(0.001F)),
         PartPose.offset(0.0F, -14.0F, -7.0F)
      );
      PartDefinition local3_3_mf9286a67949f7d08 = local1_1_mf9286a67949f7d08.addOrReplaceChild(
         "head",
         CubeListBuilder.create().texOffs(61, 1).addBox(-7.0F, -3.0F, -19.0F, 14.0F, 6.0F, 19.0F),
         PartPose.offsetAndRotation(0.0F, 2.0F, -12.0F, 0.87266463F, 0.0F, 0.0F)
      );
      local3_3_mf9286a67949f7d08.addOrReplaceChild(
         "right_ear",
         CubeListBuilder.create().texOffs(1, 1).addBox(-6.0F, -1.0F, -2.0F, 6.0F, 1.0F, 4.0F),
         PartPose.offsetAndRotation(-6.0F, -2.0F, -3.0F, 0.0F, 0.0F, (float) (-Math.PI * 2.0 / 9.0))
      );
      local3_3_mf9286a67949f7d08.addOrReplaceChild(
         "left_ear",
         CubeListBuilder.create().texOffs(1, 6).addBox(0.0F, -1.0F, -2.0F, 6.0F, 1.0F, 4.0F),
         PartPose.offsetAndRotation(6.0F, -2.0F, -3.0F, 0.0F, 0.0F, (float) (Math.PI * 2.0 / 9.0))
      );
      local3_3_mf9286a67949f7d08.addOrReplaceChild(
         "right_horn", CubeListBuilder.create().texOffs(10, 13).addBox(-1.0F, -11.0F, -1.0F, 2.0F, 11.0F, 2.0F), PartPose.offset(-7.0F, 2.0F, -12.0F)
      );
      local3_3_mf9286a67949f7d08.addOrReplaceChild(
         "left_horn", CubeListBuilder.create().texOffs(1, 13).addBox(-1.0F, -11.0F, -1.0F, 2.0F, 11.0F, 2.0F), PartPose.offset(7.0F, 2.0F, -12.0F)
      );
      int local4_4_mf9286a67949f7d08 = 14;
      int local5_5_mf9286a67949f7d08 = 11;
      local1_1_mf9286a67949f7d08.addOrReplaceChild(
         "right_front_leg", CubeListBuilder.create().texOffs(66, 42).addBox(-3.0F, 0.0F, -3.0F, 6.0F, 14.0F, 6.0F), PartPose.offset(-4.0F, 10.0F, -8.5F)
      );
      local1_1_mf9286a67949f7d08.addOrReplaceChild(
         "left_front_leg", CubeListBuilder.create().texOffs(41, 42).addBox(-3.0F, 0.0F, -3.0F, 6.0F, 14.0F, 6.0F), PartPose.offset(4.0F, 10.0F, -8.5F)
      );
      local1_1_mf9286a67949f7d08.addOrReplaceChild(
         "right_hind_leg", CubeListBuilder.create().texOffs(21, 45).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 11.0F, 5.0F), PartPose.offset(-5.0F, 13.0F, 10.0F)
      );
      local1_1_mf9286a67949f7d08.addOrReplaceChild(
         "left_hind_leg", CubeListBuilder.create().texOffs(0, 45).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 11.0F, 5.0F), PartPose.offset(5.0F, 13.0F, 10.0F)
      );
      return local0_0_mf9286a67949f7d08;
   }
}
