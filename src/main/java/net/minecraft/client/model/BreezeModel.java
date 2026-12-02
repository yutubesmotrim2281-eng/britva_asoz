package net.minecraft.client.model;

import net.minecraft.client.animation.definitions.BreezeAnimation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.state.BreezeRenderState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class BreezeModel extends EntityModel<BreezeRenderState> {
   private static final float WIND_TOP_SPEED = 0.6F;
   private static final float WIND_MIDDLE_SPEED = 0.8F;
   private static final float WIND_BOTTOM_SPEED = 1.0F;
   private final ModelPart head;
   private final ModelPart eyes;
   private final ModelPart wind;
   private final ModelPart windTop;
   private final ModelPart windMid;
   private final ModelPart windBottom;
   private final ModelPart rods;

   public ModelPart rods() {
      return this.rods;
   }

   public static LayerDefinition createBodyLayer(int arg0_medb0f2e19f7f6336, int arg1_medb0f2e19f7f6336) {
      MeshDefinition local2_1_medb0f2e19f7f6336 = new MeshDefinition();
      PartDefinition local3_2_medb0f2e19f7f6336 = local2_1_medb0f2e19f7f6336.getRoot();
      PartDefinition local4_3_medb0f2e19f7f6336 = local3_2_medb0f2e19f7f6336.addOrReplaceChild(
         "body", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F)
      );
      PartDefinition local5_4_medb0f2e19f7f6336 = local4_3_medb0f2e19f7f6336.addOrReplaceChild(
         "rods", CubeListBuilder.create(), PartPose.offset(0.0F, 8.0F, 0.0F)
      );
      local5_4_medb0f2e19f7f6336.addOrReplaceChild(
         "rod_1",
         CubeListBuilder.create().texOffs(0, 17).addBox(-1.0F, 0.0F, -3.0F, 2.0F, 8.0F, 2.0F, new CubeDeformation(0.0F)),
         PartPose.offsetAndRotation(2.5981F, -3.0F, 1.5F, -2.7489F, -1.0472F, 3.1416F)
      );
      local5_4_medb0f2e19f7f6336.addOrReplaceChild(
         "rod_2",
         CubeListBuilder.create().texOffs(0, 17).addBox(-1.0F, 0.0F, -3.0F, 2.0F, 8.0F, 2.0F, new CubeDeformation(0.0F)),
         PartPose.offsetAndRotation(-2.5981F, -3.0F, 1.5F, -2.7489F, 1.0472F, 3.1416F)
      );
      local5_4_medb0f2e19f7f6336.addOrReplaceChild(
         "rod_3",
         CubeListBuilder.create().texOffs(0, 17).addBox(-1.0F, 0.0F, -3.0F, 2.0F, 8.0F, 2.0F, new CubeDeformation(0.0F)),
         PartPose.offsetAndRotation(0.0F, -3.0F, -3.0F, 0.3927F, 0.0F, 0.0F)
      );
      PartDefinition local6_5_medb0f2e19f7f6336 = local4_3_medb0f2e19f7f6336.addOrReplaceChild(
         "head",
         CubeListBuilder.create()
            .texOffs(4, 24)
            .addBox(-5.0F, -5.0F, -4.2F, 10.0F, 3.0F, 4.0F, new CubeDeformation(0.0F))
            .texOffs(0, 0)
            .addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.0F)),
         PartPose.offset(0.0F, 4.0F, 0.0F)
      );
      local6_5_medb0f2e19f7f6336.addOrReplaceChild(
         "eyes",
         CubeListBuilder.create()
            .texOffs(4, 24)
            .addBox(-5.0F, -5.0F, -4.2F, 10.0F, 3.0F, 4.0F, new CubeDeformation(0.0F))
            .texOffs(0, 0)
            .addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.0F)),
         PartPose.offset(0.0F, 0.0F, 0.0F)
      );
      PartDefinition local7_6_medb0f2e19f7f6336 = local3_2_medb0f2e19f7f6336.addOrReplaceChild(
         "wind_body", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F)
      );
      PartDefinition local8_7_medb0f2e19f7f6336 = local7_6_medb0f2e19f7f6336.addOrReplaceChild(
         "wind_bottom",
         CubeListBuilder.create().texOffs(1, 83).addBox(-2.5F, -7.0F, -2.5F, 5.0F, 7.0F, 5.0F, new CubeDeformation(0.0F)),
         PartPose.offset(0.0F, 24.0F, 0.0F)
      );
      PartDefinition local9_8_medb0f2e19f7f6336 = local8_7_medb0f2e19f7f6336.addOrReplaceChild(
         "wind_mid",
         CubeListBuilder.create()
            .texOffs(74, 28)
            .addBox(-6.0F, -6.0F, -6.0F, 12.0F, 6.0F, 12.0F, new CubeDeformation(0.0F))
            .texOffs(78, 32)
            .addBox(-4.0F, -6.0F, -4.0F, 8.0F, 6.0F, 8.0F, new CubeDeformation(0.0F))
            .texOffs(49, 71)
            .addBox(-2.5F, -6.0F, -2.5F, 5.0F, 6.0F, 5.0F, new CubeDeformation(0.0F)),
         PartPose.offset(0.0F, -7.0F, 0.0F)
      );
      local9_8_medb0f2e19f7f6336.addOrReplaceChild(
         "wind_top",
         CubeListBuilder.create()
            .texOffs(0, 0)
            .addBox(-9.0F, -8.0F, -9.0F, 18.0F, 8.0F, 18.0F, new CubeDeformation(0.0F))
            .texOffs(6, 6)
            .addBox(-6.0F, -8.0F, -6.0F, 12.0F, 8.0F, 12.0F, new CubeDeformation(0.0F))
            .texOffs(105, 57)
            .addBox(-2.5F, -8.0F, -2.5F, 5.0F, 8.0F, 5.0F, new CubeDeformation(0.0F)),
         PartPose.offset(0.0F, -6.0F, 0.0F)
      );
      return LayerDefinition.create(local2_1_medb0f2e19f7f6336, arg0_medb0f2e19f7f6336, arg1_medb0f2e19f7f6336);
   }

   public void setupAnim(BreezeRenderState arg0_m668902dbf52feaf3) {
      super.setupAnim(arg0_m668902dbf52feaf3);
      this.animate(arg0_m668902dbf52feaf3.idle, BreezeAnimation.IDLE, arg0_m668902dbf52feaf3.ageInTicks);
      this.animate(arg0_m668902dbf52feaf3.shoot, BreezeAnimation.SHOOT, arg0_m668902dbf52feaf3.ageInTicks);
      this.animate(arg0_m668902dbf52feaf3.slide, BreezeAnimation.SLIDE, arg0_m668902dbf52feaf3.ageInTicks);
      this.animate(arg0_m668902dbf52feaf3.slideBack, BreezeAnimation.SLIDE_BACK, arg0_m668902dbf52feaf3.ageInTicks);
      this.animate(arg0_m668902dbf52feaf3.inhale, BreezeAnimation.INHALE, arg0_m668902dbf52feaf3.ageInTicks);
      this.animate(arg0_m668902dbf52feaf3.longJump, BreezeAnimation.JUMP, arg0_m668902dbf52feaf3.ageInTicks);
   }

   public ModelPart wind() {
      return this.wind;
   }

   public ModelPart eyes() {
      return this.eyes;
   }

   public BreezeModel(ModelPart arg0_m4467853fa5adaef3) {
      super(arg0_m4467853fa5adaef3, RenderType::entityTranslucent);
      this.wind = arg0_m4467853fa5adaef3.getChild("wind_body");
      this.windBottom = this.wind.getChild("wind_bottom");
      this.windMid = this.windBottom.getChild("wind_mid");
      this.windTop = this.windMid.getChild("wind_top");
      this.head = arg0_m4467853fa5adaef3.getChild("body").getChild("head");
      this.eyes = this.head.getChild("eyes");
      this.rods = arg0_m4467853fa5adaef3.getChild("body").getChild("rods");
   }

   public ModelPart head() {
      return this.head;
   }
}
