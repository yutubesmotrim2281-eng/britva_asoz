package net.minecraft.client.model;

import java.util.Set;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.MeshTransformer;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.ChickenRenderState;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ChickenModel extends EntityModel<ChickenRenderState> {
   public static final String RED_THING = "red_thing";
   public static final MeshTransformer BABY_TRANSFORMER = new BabyModelTransform(Set.of("head", "beak", "red_thing"));
   private final ModelPart head;
   private final ModelPart rightLeg;
   private final ModelPart leftLeg;
   private final ModelPart rightWing;
   private final ModelPart leftWing;

   public void setupAnim(ChickenRenderState arg0_mdf42feaa5a6a68e3) {
      super.setupAnim(arg0_mdf42feaa5a6a68e3);
      float local2_1_mdf42feaa5a6a68e3 = (Mth.sin(arg0_mdf42feaa5a6a68e3.flap) + 1.0F) * arg0_mdf42feaa5a6a68e3.flapSpeed;
      this.head.xRot = arg0_mdf42feaa5a6a68e3.xRot * (float) (Math.PI / 180.0);
      this.head.yRot = arg0_mdf42feaa5a6a68e3.yRot * (float) (Math.PI / 180.0);
      float local3_2_mdf42feaa5a6a68e3 = arg0_mdf42feaa5a6a68e3.walkAnimationSpeed;
      float local4_3_mdf42feaa5a6a68e3 = arg0_mdf42feaa5a6a68e3.walkAnimationPos;
      this.rightLeg.xRot = Mth.cos(local4_3_mdf42feaa5a6a68e3 * 0.6662F) * 1.4F * local3_2_mdf42feaa5a6a68e3;
      this.leftLeg.xRot = Mth.cos(local4_3_mdf42feaa5a6a68e3 * 0.6662F + (float) Math.PI) * 1.4F * local3_2_mdf42feaa5a6a68e3;
      this.rightWing.zRot = local2_1_mdf42feaa5a6a68e3;
      this.leftWing.zRot = -local2_1_mdf42feaa5a6a68e3;
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition local0_0_mcb4c0a2fbb00d699 = new MeshDefinition();
      PartDefinition local1_1_mcb4c0a2fbb00d699 = local0_0_mcb4c0a2fbb00d699.getRoot();
      int local2_2_mcb4c0a2fbb00d699 = 16;
      PartDefinition local3_3_mcb4c0a2fbb00d699 = local1_1_mcb4c0a2fbb00d699.addOrReplaceChild(
         "head", CubeListBuilder.create().texOffs(0, 0).addBox(-2.0F, -6.0F, -2.0F, 4.0F, 6.0F, 3.0F), PartPose.offset(0.0F, 15.0F, -4.0F)
      );
      local3_3_mcb4c0a2fbb00d699.addOrReplaceChild("beak", CubeListBuilder.create().texOffs(14, 0).addBox(-2.0F, -4.0F, -4.0F, 4.0F, 2.0F, 2.0F), PartPose.ZERO);
      local3_3_mcb4c0a2fbb00d699.addOrReplaceChild(
         "red_thing", CubeListBuilder.create().texOffs(14, 4).addBox(-1.0F, -2.0F, -3.0F, 2.0F, 2.0F, 2.0F), PartPose.ZERO
      );
      local1_1_mcb4c0a2fbb00d699.addOrReplaceChild(
         "body",
         CubeListBuilder.create().texOffs(0, 9).addBox(-3.0F, -4.0F, -3.0F, 6.0F, 8.0F, 6.0F),
         PartPose.offsetAndRotation(0.0F, 16.0F, 0.0F, (float) (Math.PI / 2), 0.0F, 0.0F)
      );
      CubeListBuilder local4_4_mcb4c0a2fbb00d699 = CubeListBuilder.create().texOffs(26, 0).addBox(-1.0F, 0.0F, -3.0F, 3.0F, 5.0F, 3.0F);
      local1_1_mcb4c0a2fbb00d699.addOrReplaceChild("right_leg", local4_4_mcb4c0a2fbb00d699, PartPose.offset(-2.0F, 19.0F, 1.0F));
      local1_1_mcb4c0a2fbb00d699.addOrReplaceChild("left_leg", local4_4_mcb4c0a2fbb00d699, PartPose.offset(1.0F, 19.0F, 1.0F));
      local1_1_mcb4c0a2fbb00d699.addOrReplaceChild(
         "right_wing", CubeListBuilder.create().texOffs(24, 13).addBox(0.0F, 0.0F, -3.0F, 1.0F, 4.0F, 6.0F), PartPose.offset(-4.0F, 13.0F, 0.0F)
      );
      local1_1_mcb4c0a2fbb00d699.addOrReplaceChild(
         "left_wing", CubeListBuilder.create().texOffs(24, 13).addBox(-1.0F, 0.0F, -3.0F, 1.0F, 4.0F, 6.0F), PartPose.offset(4.0F, 13.0F, 0.0F)
      );
      return LayerDefinition.create(local0_0_mcb4c0a2fbb00d699, 64, 32);
   }

   public ChickenModel(ModelPart arg0_m1e1492fd05b8dd8f) {
      super(arg0_m1e1492fd05b8dd8f);
      this.head = arg0_m1e1492fd05b8dd8f.getChild("head");
      this.rightLeg = arg0_m1e1492fd05b8dd8f.getChild("right_leg");
      this.leftLeg = arg0_m1e1492fd05b8dd8f.getChild("left_leg");
      this.rightWing = arg0_m1e1492fd05b8dd8f.getChild("right_wing");
      this.leftWing = arg0_m1e1492fd05b8dd8f.getChild("left_wing");
   }
}
