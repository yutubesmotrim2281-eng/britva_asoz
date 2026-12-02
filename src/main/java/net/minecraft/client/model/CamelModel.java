package net.minecraft.client.model;

import net.minecraft.client.animation.definitions.CamelAnimation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.MeshTransformer;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.CamelRenderState;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class CamelModel extends EntityModel<CamelRenderState> {
   private static final float MAX_WALK_ANIMATION_SPEED = 2.0F;
   private static final float WALK_ANIMATION_SCALE_FACTOR = 2.5F;
   public static final MeshTransformer BABY_TRANSFORMER = MeshTransformer.scaling(0.45F);
   private static final String SADDLE = "saddle";
   private static final String BRIDLE = "bridle";
   private static final String REINS = "reins";
   private final ModelPart head;
   private final ModelPart[] saddleParts;
   private final ModelPart[] ridingParts;

   public CamelModel(ModelPart arg0_mab3af13499998bab) {
      super(arg0_mab3af13499998bab);
      ModelPart local2_1_mab3af13499998bab = arg0_mab3af13499998bab.getChild("body");
      this.head = local2_1_mab3af13499998bab.getChild("head");
      this.saddleParts = new ModelPart[]{local2_1_mab3af13499998bab.getChild("saddle"), this.head.getChild("bridle")};
      this.ridingParts = new ModelPart[]{this.head.getChild("reins")};
   }

   private void toggleInvisibleParts(CamelRenderState arg0_m877cb55a7ae8deaa) {
      boolean local2_1_m877cb55a7ae8deaa = arg0_m877cb55a7ae8deaa.isSaddled;
      boolean local3_2_m877cb55a7ae8deaa = arg0_m877cb55a7ae8deaa.isRidden;

      for (ModelPart local7_4_m877cb55a7ae8deaa : this.saddleParts) {
         local7_4_m877cb55a7ae8deaa.visible = local2_1_m877cb55a7ae8deaa;
      }

      for (ModelPart local7_8_m877cb55a7ae8deaa : this.ridingParts) {
         local7_8_m877cb55a7ae8deaa.visible = local3_2_m877cb55a7ae8deaa && local2_1_m877cb55a7ae8deaa;
      }
   }

   private void applyHeadRotation(CamelRenderState arg0_m8125a5a556ca276f, float arg1_m8125a5a556ca276f, float arg2_m8125a5a556ca276f) {
      arg1_m8125a5a556ca276f = Mth.clamp(arg1_m8125a5a556ca276f, -30.0F, 30.0F);
      arg2_m8125a5a556ca276f = Mth.clamp(arg2_m8125a5a556ca276f, -25.0F, 45.0F);
      if (arg0_m8125a5a556ca276f.jumpCooldown > 0.0F) {
         float local4_1_m8125a5a556ca276f = 45.0F * arg0_m8125a5a556ca276f.jumpCooldown / 55.0F;
         arg2_m8125a5a556ca276f = Mth.clamp(arg2_m8125a5a556ca276f + local4_1_m8125a5a556ca276f, -25.0F, 70.0F);
      }

      this.head.yRot = arg1_m8125a5a556ca276f * (float) (Math.PI / 180.0);
      this.head.xRot = arg2_m8125a5a556ca276f * (float) (Math.PI / 180.0);
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition local0_0_mb4b1893db3bd9215 = new MeshDefinition();
      PartDefinition local1_1_mb4b1893db3bd9215 = local0_0_mb4b1893db3bd9215.getRoot();
      CubeDeformation local2_2_mb4b1893db3bd9215 = new CubeDeformation(0.05F);
      PartDefinition local3_3_mb4b1893db3bd9215 = local1_1_mb4b1893db3bd9215.addOrReplaceChild(
         "body", CubeListBuilder.create().texOffs(0, 25).addBox(-7.5F, -12.0F, -23.5F, 15.0F, 12.0F, 27.0F), PartPose.offset(0.0F, 4.0F, 9.5F)
      );
      local3_3_mb4b1893db3bd9215.addOrReplaceChild(
         "hump", CubeListBuilder.create().texOffs(74, 0).addBox(-4.5F, -5.0F, -5.5F, 9.0F, 5.0F, 11.0F), PartPose.offset(0.0F, -12.0F, -10.0F)
      );
      local3_3_mb4b1893db3bd9215.addOrReplaceChild(
         "tail", CubeListBuilder.create().texOffs(122, 0).addBox(-1.5F, 0.0F, 0.0F, 3.0F, 14.0F, 0.0F), PartPose.offset(0.0F, -9.0F, 3.5F)
      );
      PartDefinition local4_4_mb4b1893db3bd9215 = local3_3_mb4b1893db3bd9215.addOrReplaceChild(
         "head",
         CubeListBuilder.create()
            .texOffs(60, 24)
            .addBox(-3.5F, -7.0F, -15.0F, 7.0F, 8.0F, 19.0F)
            .texOffs(21, 0)
            .addBox(-3.5F, -21.0F, -15.0F, 7.0F, 14.0F, 7.0F)
            .texOffs(50, 0)
            .addBox(-2.5F, -21.0F, -21.0F, 5.0F, 5.0F, 6.0F),
         PartPose.offset(0.0F, -3.0F, -19.5F)
      );
      local4_4_mb4b1893db3bd9215.addOrReplaceChild(
         "left_ear", CubeListBuilder.create().texOffs(45, 0).addBox(-0.5F, 0.5F, -1.0F, 3.0F, 1.0F, 2.0F), PartPose.offset(2.5F, -21.0F, -9.5F)
      );
      local4_4_mb4b1893db3bd9215.addOrReplaceChild(
         "right_ear", CubeListBuilder.create().texOffs(67, 0).addBox(-2.5F, 0.5F, -1.0F, 3.0F, 1.0F, 2.0F), PartPose.offset(-2.5F, -21.0F, -9.5F)
      );
      local1_1_mb4b1893db3bd9215.addOrReplaceChild(
         "left_hind_leg", CubeListBuilder.create().texOffs(58, 16).addBox(-2.5F, 2.0F, -2.5F, 5.0F, 21.0F, 5.0F), PartPose.offset(4.9F, 1.0F, 9.5F)
      );
      local1_1_mb4b1893db3bd9215.addOrReplaceChild(
         "right_hind_leg", CubeListBuilder.create().texOffs(94, 16).addBox(-2.5F, 2.0F, -2.5F, 5.0F, 21.0F, 5.0F), PartPose.offset(-4.9F, 1.0F, 9.5F)
      );
      local1_1_mb4b1893db3bd9215.addOrReplaceChild(
         "left_front_leg", CubeListBuilder.create().texOffs(0, 0).addBox(-2.5F, 2.0F, -2.5F, 5.0F, 21.0F, 5.0F), PartPose.offset(4.9F, 1.0F, -10.5F)
      );
      local1_1_mb4b1893db3bd9215.addOrReplaceChild(
         "right_front_leg", CubeListBuilder.create().texOffs(0, 26).addBox(-2.5F, 2.0F, -2.5F, 5.0F, 21.0F, 5.0F), PartPose.offset(-4.9F, 1.0F, -10.5F)
      );
      local3_3_mb4b1893db3bd9215.addOrReplaceChild(
         "saddle",
         CubeListBuilder.create()
            .texOffs(74, 64)
            .addBox(-4.5F, -17.0F, -15.5F, 9.0F, 5.0F, 11.0F, local2_2_mb4b1893db3bd9215)
            .texOffs(92, 114)
            .addBox(-3.5F, -20.0F, -15.5F, 7.0F, 3.0F, 11.0F, local2_2_mb4b1893db3bd9215)
            .texOffs(0, 89)
            .addBox(-7.5F, -12.0F, -23.5F, 15.0F, 12.0F, 27.0F, local2_2_mb4b1893db3bd9215),
         PartPose.offset(0.0F, 0.0F, 0.0F)
      );
      local4_4_mb4b1893db3bd9215.addOrReplaceChild(
         "reins",
         CubeListBuilder.create()
            .texOffs(98, 42)
            .addBox(3.51F, -18.0F, -17.0F, 0.0F, 7.0F, 15.0F)
            .texOffs(84, 57)
            .addBox(-3.5F, -18.0F, -2.0F, 7.0F, 7.0F, 0.0F)
            .texOffs(98, 42)
            .addBox(-3.51F, -18.0F, -17.0F, 0.0F, 7.0F, 15.0F),
         PartPose.offset(0.0F, 0.0F, 0.0F)
      );
      local4_4_mb4b1893db3bd9215.addOrReplaceChild(
         "bridle",
         CubeListBuilder.create()
            .texOffs(60, 87)
            .addBox(-3.5F, -7.0F, -15.0F, 7.0F, 8.0F, 19.0F, local2_2_mb4b1893db3bd9215)
            .texOffs(21, 64)
            .addBox(-3.5F, -21.0F, -15.0F, 7.0F, 14.0F, 7.0F, local2_2_mb4b1893db3bd9215)
            .texOffs(50, 64)
            .addBox(-2.5F, -21.0F, -21.0F, 5.0F, 5.0F, 6.0F, local2_2_mb4b1893db3bd9215)
            .texOffs(74, 70)
            .addBox(2.5F, -19.0F, -18.0F, 1.0F, 2.0F, 2.0F)
            .texOffs(74, 70)
            .mirror()
            .addBox(-3.5F, -19.0F, -18.0F, 1.0F, 2.0F, 2.0F),
         PartPose.offset(0.0F, 0.0F, 0.0F)
      );
      return LayerDefinition.create(local0_0_mb4b1893db3bd9215, 128, 128);
   }

   public void setupAnim(CamelRenderState arg0_m378ccdc02a159d61) {
      super.setupAnim(arg0_m378ccdc02a159d61);
      this.applyHeadRotation(arg0_m378ccdc02a159d61, arg0_m378ccdc02a159d61.yRot, arg0_m378ccdc02a159d61.xRot);
      this.toggleInvisibleParts(arg0_m378ccdc02a159d61);
      this.animateWalk(CamelAnimation.CAMEL_WALK, arg0_m378ccdc02a159d61.walkAnimationPos, arg0_m378ccdc02a159d61.walkAnimationSpeed, 2.0F, 2.5F);
      this.animate(arg0_m378ccdc02a159d61.sitAnimationState, CamelAnimation.CAMEL_SIT, arg0_m378ccdc02a159d61.ageInTicks, 1.0F);
      this.animate(arg0_m378ccdc02a159d61.sitPoseAnimationState, CamelAnimation.CAMEL_SIT_POSE, arg0_m378ccdc02a159d61.ageInTicks, 1.0F);
      this.animate(arg0_m378ccdc02a159d61.sitUpAnimationState, CamelAnimation.CAMEL_STANDUP, arg0_m378ccdc02a159d61.ageInTicks, 1.0F);
      this.animate(arg0_m378ccdc02a159d61.idleAnimationState, CamelAnimation.CAMEL_IDLE, arg0_m378ccdc02a159d61.ageInTicks, 1.0F);
      this.animate(arg0_m378ccdc02a159d61.dashAnimationState, CamelAnimation.CAMEL_DASH, arg0_m378ccdc02a159d61.ageInTicks, 1.0F);
   }
}
