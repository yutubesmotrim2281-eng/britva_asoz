package net.minecraft.client.model;

import java.util.Set;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.MeshTransformer;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.EquineRenderState;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public abstract class AbstractEquineModel<T extends EquineRenderState> extends EntityModel<T> {
   private static final float DEG_125 = 2.1816616F;
   private static final float DEG_60 = (float) (Math.PI / 3);
   private static final float DEG_45 = (float) (Math.PI / 4);
   private static final float DEG_30 = (float) (Math.PI / 6);
   private static final float DEG_15 = (float) (Math.PI / 12);
   protected static final String HEAD_PARTS = "head_parts";
   private static final String SADDLE = "saddle";
   private static final String LEFT_SADDLE_MOUTH = "left_saddle_mouth";
   private static final String LEFT_SADDLE_LINE = "left_saddle_line";
   private static final String RIGHT_SADDLE_MOUTH = "right_saddle_mouth";
   private static final String RIGHT_SADDLE_LINE = "right_saddle_line";
   private static final String HEAD_SADDLE = "head_saddle";
   private static final String MOUTH_SADDLE_WRAP = "mouth_saddle_wrap";
   protected static final MeshTransformer BABY_TRANSFORMER = new BabyModelTransform(true, 16.2F, 1.36F, 2.7272F, 2.0F, 20.0F, Set.of("head_parts"));
   protected final ModelPart body;
   protected final ModelPart headParts;
   private final ModelPart rightHindLeg;
   private final ModelPart leftHindLeg;
   private final ModelPart rightFrontLeg;
   private final ModelPart leftFrontLeg;
   private final ModelPart tail;
   private final ModelPart[] saddleParts;
   private final ModelPart[] ridingParts;

   public static MeshDefinition createBodyMesh(CubeDeformation arg0_m5ae634b16e2eee4e) {
      MeshDefinition local1_1_m5ae634b16e2eee4e = new MeshDefinition();
      PartDefinition local2_2_m5ae634b16e2eee4e = local1_1_m5ae634b16e2eee4e.getRoot();
      PartDefinition local3_3_m5ae634b16e2eee4e = local2_2_m5ae634b16e2eee4e.addOrReplaceChild(
         "body",
         CubeListBuilder.create().texOffs(0, 32).addBox(-5.0F, -8.0F, -17.0F, 10.0F, 10.0F, 22.0F, new CubeDeformation(0.05F)),
         PartPose.offset(0.0F, 11.0F, 5.0F)
      );
      PartDefinition local4_4_m5ae634b16e2eee4e = local2_2_m5ae634b16e2eee4e.addOrReplaceChild(
         "head_parts",
         CubeListBuilder.create().texOffs(0, 35).addBox(-2.05F, -6.0F, -2.0F, 4.0F, 12.0F, 7.0F),
         PartPose.offsetAndRotation(0.0F, 4.0F, -12.0F, (float) (Math.PI / 6), 0.0F, 0.0F)
      );
      PartDefinition local5_5_m5ae634b16e2eee4e = local4_4_m5ae634b16e2eee4e.addOrReplaceChild(
         "head", CubeListBuilder.create().texOffs(0, 13).addBox(-3.0F, -11.0F, -2.0F, 6.0F, 5.0F, 7.0F, arg0_m5ae634b16e2eee4e), PartPose.ZERO
      );
      local4_4_m5ae634b16e2eee4e.addOrReplaceChild(
         "mane", CubeListBuilder.create().texOffs(56, 36).addBox(-1.0F, -11.0F, 5.01F, 2.0F, 16.0F, 2.0F, arg0_m5ae634b16e2eee4e), PartPose.ZERO
      );
      local4_4_m5ae634b16e2eee4e.addOrReplaceChild(
         "upper_mouth", CubeListBuilder.create().texOffs(0, 25).addBox(-2.0F, -11.0F, -7.0F, 4.0F, 5.0F, 5.0F, arg0_m5ae634b16e2eee4e), PartPose.ZERO
      );
      local2_2_m5ae634b16e2eee4e.addOrReplaceChild(
         "left_hind_leg",
         CubeListBuilder.create().texOffs(48, 21).mirror().addBox(-3.0F, -1.01F, -1.0F, 4.0F, 11.0F, 4.0F, arg0_m5ae634b16e2eee4e),
         PartPose.offset(4.0F, 14.0F, 7.0F)
      );
      local2_2_m5ae634b16e2eee4e.addOrReplaceChild(
         "right_hind_leg",
         CubeListBuilder.create().texOffs(48, 21).addBox(-1.0F, -1.01F, -1.0F, 4.0F, 11.0F, 4.0F, arg0_m5ae634b16e2eee4e),
         PartPose.offset(-4.0F, 14.0F, 7.0F)
      );
      local2_2_m5ae634b16e2eee4e.addOrReplaceChild(
         "left_front_leg",
         CubeListBuilder.create().texOffs(48, 21).mirror().addBox(-3.0F, -1.01F, -1.9F, 4.0F, 11.0F, 4.0F, arg0_m5ae634b16e2eee4e),
         PartPose.offset(4.0F, 14.0F, -10.0F)
      );
      local2_2_m5ae634b16e2eee4e.addOrReplaceChild(
         "right_front_leg",
         CubeListBuilder.create().texOffs(48, 21).addBox(-1.0F, -1.01F, -1.9F, 4.0F, 11.0F, 4.0F, arg0_m5ae634b16e2eee4e),
         PartPose.offset(-4.0F, 14.0F, -10.0F)
      );
      local3_3_m5ae634b16e2eee4e.addOrReplaceChild(
         "tail",
         CubeListBuilder.create().texOffs(42, 36).addBox(-1.5F, 0.0F, 0.0F, 3.0F, 14.0F, 4.0F, arg0_m5ae634b16e2eee4e),
         PartPose.offsetAndRotation(0.0F, -5.0F, 2.0F, (float) (Math.PI / 6), 0.0F, 0.0F)
      );
      local3_3_m5ae634b16e2eee4e.addOrReplaceChild(
         "saddle", CubeListBuilder.create().texOffs(26, 0).addBox(-5.0F, -8.0F, -9.0F, 10.0F, 9.0F, 9.0F, new CubeDeformation(0.5F)), PartPose.ZERO
      );
      local4_4_m5ae634b16e2eee4e.addOrReplaceChild(
         "left_saddle_mouth", CubeListBuilder.create().texOffs(29, 5).addBox(2.0F, -9.0F, -6.0F, 1.0F, 2.0F, 2.0F, arg0_m5ae634b16e2eee4e), PartPose.ZERO
      );
      local4_4_m5ae634b16e2eee4e.addOrReplaceChild(
         "right_saddle_mouth", CubeListBuilder.create().texOffs(29, 5).addBox(-3.0F, -9.0F, -6.0F, 1.0F, 2.0F, 2.0F, arg0_m5ae634b16e2eee4e), PartPose.ZERO
      );
      local4_4_m5ae634b16e2eee4e.addOrReplaceChild(
         "left_saddle_line",
         CubeListBuilder.create().texOffs(32, 2).addBox(3.1F, -6.0F, -8.0F, 0.0F, 3.0F, 16.0F),
         PartPose.rotation((float) (-Math.PI / 6), 0.0F, 0.0F)
      );
      local4_4_m5ae634b16e2eee4e.addOrReplaceChild(
         "right_saddle_line",
         CubeListBuilder.create().texOffs(32, 2).addBox(-3.1F, -6.0F, -8.0F, 0.0F, 3.0F, 16.0F),
         PartPose.rotation((float) (-Math.PI / 6), 0.0F, 0.0F)
      );
      local4_4_m5ae634b16e2eee4e.addOrReplaceChild(
         "head_saddle", CubeListBuilder.create().texOffs(1, 1).addBox(-3.0F, -11.0F, -1.9F, 6.0F, 5.0F, 6.0F, new CubeDeformation(0.22F)), PartPose.ZERO
      );
      local4_4_m5ae634b16e2eee4e.addOrReplaceChild(
         "mouth_saddle_wrap", CubeListBuilder.create().texOffs(19, 0).addBox(-2.0F, -11.0F, -4.0F, 4.0F, 5.0F, 2.0F, new CubeDeformation(0.2F)), PartPose.ZERO
      );
      local5_5_m5ae634b16e2eee4e.addOrReplaceChild(
         "left_ear", CubeListBuilder.create().texOffs(19, 16).addBox(0.55F, -13.0F, 4.0F, 2.0F, 3.0F, 1.0F, new CubeDeformation(-0.001F)), PartPose.ZERO
      );
      local5_5_m5ae634b16e2eee4e.addOrReplaceChild(
         "right_ear", CubeListBuilder.create().texOffs(19, 16).addBox(-2.55F, -13.0F, 4.0F, 2.0F, 3.0F, 1.0F, new CubeDeformation(-0.001F)), PartPose.ZERO
      );
      return local1_1_m5ae634b16e2eee4e;
   }

   public static MeshDefinition createBabyMesh(CubeDeformation arg0_mc0ee8c7e1aada4b4) {
      return BABY_TRANSFORMER.apply(createFullScaleBabyMesh(arg0_mc0ee8c7e1aada4b4));
   }

   public void setupAnim(T arg0_mdf58ec020844b99d) {
      super.setupAnim(arg0_mdf58ec020844b99d);

      for (ModelPart local5_2_mdf58ec020844b99d : this.saddleParts) {
         local5_2_mdf58ec020844b99d.visible = arg0_mdf58ec020844b99d.isSaddled;
      }

      for (ModelPart local5_6_mdf58ec020844b99d : this.ridingParts) {
         local5_6_mdf58ec020844b99d.visible = arg0_mdf58ec020844b99d.isRidden && arg0_mdf58ec020844b99d.isSaddled;
      }

      float local2_11_mdf58ec020844b99d = Mth.clamp(arg0_mdf58ec020844b99d.yRot, -20.0F, 20.0F);
      float local3_12_mdf58ec020844b99d = arg0_mdf58ec020844b99d.xRot * (float) (Math.PI / 180.0);
      float local4_13_mdf58ec020844b99d = arg0_mdf58ec020844b99d.walkAnimationSpeed;
      float local5_14_mdf58ec020844b99d = arg0_mdf58ec020844b99d.walkAnimationPos;
      if (local4_13_mdf58ec020844b99d > 0.2F) {
         local3_12_mdf58ec020844b99d += Mth.cos(local5_14_mdf58ec020844b99d * 0.8F) * 0.15F * local4_13_mdf58ec020844b99d;
      }

      float local6_16_mdf58ec020844b99d = arg0_mdf58ec020844b99d.eatAnimation;
      float local7_17_mdf58ec020844b99d = arg0_mdf58ec020844b99d.standAnimation;
      float local8_18_mdf58ec020844b99d = 1.0F - local7_17_mdf58ec020844b99d;
      float local9_19_mdf58ec020844b99d = arg0_mdf58ec020844b99d.feedingAnimation;
      boolean local10_20_mdf58ec020844b99d = arg0_mdf58ec020844b99d.animateTail;
      this.headParts.xRot = (float) (Math.PI / 6) + local3_12_mdf58ec020844b99d;
      this.headParts.yRot = local2_11_mdf58ec020844b99d * (float) (Math.PI / 180.0);
      float local11_23_mdf58ec020844b99d = arg0_mdf58ec020844b99d.isInWater ? 0.2F : 1.0F;
      float local12_24_mdf58ec020844b99d = Mth.cos(local11_23_mdf58ec020844b99d * local5_14_mdf58ec020844b99d * 0.6662F + (float) Math.PI);
      float local13_25_mdf58ec020844b99d = local12_24_mdf58ec020844b99d * 0.8F * local4_13_mdf58ec020844b99d;
      float local14_26_mdf58ec020844b99d = (1.0F - Math.max(local7_17_mdf58ec020844b99d, local6_16_mdf58ec020844b99d))
         * ((float) (Math.PI / 6) + local3_12_mdf58ec020844b99d + local9_19_mdf58ec020844b99d * Mth.sin(arg0_mdf58ec020844b99d.ageInTicks) * 0.05F);
      this.headParts.xRot = local7_17_mdf58ec020844b99d * ((float) (Math.PI / 12) + local3_12_mdf58ec020844b99d)
         + local6_16_mdf58ec020844b99d * (2.1816616F + Mth.sin(arg0_mdf58ec020844b99d.ageInTicks) * 0.05F)
         + local14_26_mdf58ec020844b99d;
      this.headParts.yRot = local7_17_mdf58ec020844b99d * local2_11_mdf58ec020844b99d * (float) (Math.PI / 180.0)
         + (1.0F - Math.max(local7_17_mdf58ec020844b99d, local6_16_mdf58ec020844b99d)) * this.headParts.yRot;
      float local15_27_mdf58ec020844b99d = arg0_mdf58ec020844b99d.ageScale;
      this.headParts.y = this.headParts.y
         + Mth.lerp(
            local6_16_mdf58ec020844b99d, Mth.lerp(local7_17_mdf58ec020844b99d, 0.0F, -8.0F * local15_27_mdf58ec020844b99d), 7.0F * local15_27_mdf58ec020844b99d
         );
      this.headParts.z = Mth.lerp(local7_17_mdf58ec020844b99d, this.headParts.z, -4.0F * local15_27_mdf58ec020844b99d);
      this.body.xRot = local7_17_mdf58ec020844b99d * (float) (-Math.PI / 4) + local8_18_mdf58ec020844b99d * this.body.xRot;
      float local16_28_mdf58ec020844b99d = (float) (Math.PI / 12) * local7_17_mdf58ec020844b99d;
      float local17_29_mdf58ec020844b99d = Mth.cos(arg0_mdf58ec020844b99d.ageInTicks * 0.6F + (float) Math.PI);
      this.leftFrontLeg.y -= 12.0F * local15_27_mdf58ec020844b99d * local7_17_mdf58ec020844b99d;
      this.leftFrontLeg.z += 4.0F * local15_27_mdf58ec020844b99d * local7_17_mdf58ec020844b99d;
      this.rightFrontLeg.y = this.leftFrontLeg.y;
      this.rightFrontLeg.z = this.leftFrontLeg.z;
      float local18_30_mdf58ec020844b99d = ((float) (-Math.PI / 3) + local17_29_mdf58ec020844b99d) * local7_17_mdf58ec020844b99d
         + local13_25_mdf58ec020844b99d * local8_18_mdf58ec020844b99d;
      float local19_31_mdf58ec020844b99d = ((float) (-Math.PI / 3) - local17_29_mdf58ec020844b99d) * local7_17_mdf58ec020844b99d
         - local13_25_mdf58ec020844b99d * local8_18_mdf58ec020844b99d;
      this.leftHindLeg.xRot = local16_28_mdf58ec020844b99d - local12_24_mdf58ec020844b99d * 0.5F * local4_13_mdf58ec020844b99d * local8_18_mdf58ec020844b99d;
      this.rightHindLeg.xRot = local16_28_mdf58ec020844b99d + local12_24_mdf58ec020844b99d * 0.5F * local4_13_mdf58ec020844b99d * local8_18_mdf58ec020844b99d;
      this.leftFrontLeg.xRot = local18_30_mdf58ec020844b99d;
      this.rightFrontLeg.xRot = local19_31_mdf58ec020844b99d;
      this.tail.xRot = (float) (Math.PI / 6) + local4_13_mdf58ec020844b99d * 0.75F;
      this.tail.y += local4_13_mdf58ec020844b99d * local15_27_mdf58ec020844b99d;
      this.tail.z += local4_13_mdf58ec020844b99d * 2.0F * local15_27_mdf58ec020844b99d;
      if (local10_20_mdf58ec020844b99d) {
         this.tail.yRot = Mth.cos(arg0_mdf58ec020844b99d.ageInTicks * 0.7F);
      } else {
         this.tail.yRot = 0.0F;
      }
   }

   public AbstractEquineModel(ModelPart arg0_m3e067f5443ad66d0) {
      super(arg0_m3e067f5443ad66d0);
      this.body = arg0_m3e067f5443ad66d0.getChild("body");
      this.headParts = arg0_m3e067f5443ad66d0.getChild("head_parts");
      this.rightHindLeg = arg0_m3e067f5443ad66d0.getChild("right_hind_leg");
      this.leftHindLeg = arg0_m3e067f5443ad66d0.getChild("left_hind_leg");
      this.rightFrontLeg = arg0_m3e067f5443ad66d0.getChild("right_front_leg");
      this.leftFrontLeg = arg0_m3e067f5443ad66d0.getChild("left_front_leg");
      this.tail = this.body.getChild("tail");
      ModelPart local2_1_m3e067f5443ad66d0 = this.body.getChild("saddle");
      ModelPart local3_2_m3e067f5443ad66d0 = this.headParts.getChild("left_saddle_mouth");
      ModelPart local4_3_m3e067f5443ad66d0 = this.headParts.getChild("right_saddle_mouth");
      ModelPart local5_4_m3e067f5443ad66d0 = this.headParts.getChild("left_saddle_line");
      ModelPart local6_5_m3e067f5443ad66d0 = this.headParts.getChild("right_saddle_line");
      ModelPart local7_6_m3e067f5443ad66d0 = this.headParts.getChild("head_saddle");
      ModelPart local8_7_m3e067f5443ad66d0 = this.headParts.getChild("mouth_saddle_wrap");
      this.saddleParts = new ModelPart[]{
         local2_1_m3e067f5443ad66d0, local3_2_m3e067f5443ad66d0, local4_3_m3e067f5443ad66d0, local7_6_m3e067f5443ad66d0, local8_7_m3e067f5443ad66d0
      };
      this.ridingParts = new ModelPart[]{local5_4_m3e067f5443ad66d0, local6_5_m3e067f5443ad66d0};
   }

   protected static MeshDefinition createFullScaleBabyMesh(CubeDeformation arg0_m8227373a41f85513) {
      MeshDefinition local1_1_m8227373a41f85513 = createBodyMesh(arg0_m8227373a41f85513);
      PartDefinition local2_2_m8227373a41f85513 = local1_1_m8227373a41f85513.getRoot();
      CubeDeformation local3_3_m8227373a41f85513 = arg0_m8227373a41f85513.extend(0.0F, 5.5F, 0.0F);
      local2_2_m8227373a41f85513.addOrReplaceChild(
         "left_hind_leg",
         CubeListBuilder.create().texOffs(48, 21).mirror().addBox(-3.0F, -1.01F, -1.0F, 4.0F, 11.0F, 4.0F, local3_3_m8227373a41f85513),
         PartPose.offset(4.0F, 14.0F, 7.0F)
      );
      local2_2_m8227373a41f85513.addOrReplaceChild(
         "right_hind_leg",
         CubeListBuilder.create().texOffs(48, 21).addBox(-1.0F, -1.01F, -1.0F, 4.0F, 11.0F, 4.0F, local3_3_m8227373a41f85513),
         PartPose.offset(-4.0F, 14.0F, 7.0F)
      );
      local2_2_m8227373a41f85513.addOrReplaceChild(
         "left_front_leg",
         CubeListBuilder.create().texOffs(48, 21).mirror().addBox(-3.0F, -1.01F, -1.9F, 4.0F, 11.0F, 4.0F, local3_3_m8227373a41f85513),
         PartPose.offset(4.0F, 14.0F, -10.0F)
      );
      local2_2_m8227373a41f85513.addOrReplaceChild(
         "right_front_leg",
         CubeListBuilder.create().texOffs(48, 21).addBox(-1.0F, -1.01F, -1.9F, 4.0F, 11.0F, 4.0F, local3_3_m8227373a41f85513),
         PartPose.offset(-4.0F, 14.0F, -10.0F)
      );
      return local1_1_m8227373a41f85513;
   }
}
