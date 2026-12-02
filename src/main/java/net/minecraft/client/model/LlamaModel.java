package net.minecraft.client.model;

import java.util.Map.Entry;
import java.util.function.UnaryOperator;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.MeshTransformer;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LlamaRenderState;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class LlamaModel extends EntityModel<LlamaRenderState> {
   public static final MeshTransformer BABY_TRANSFORMER = LlamaModel::transformToBaby;
   private final ModelPart head;
   private final ModelPart rightHindLeg;
   private final ModelPart leftHindLeg;
   private final ModelPart rightFrontLeg;
   private final ModelPart leftFrontLeg;
   private final ModelPart rightChest;
   private final ModelPart leftChest;

   public LlamaModel(ModelPart arg0_mbedb231335d4abf6) {
      super(arg0_mbedb231335d4abf6);
      this.head = arg0_mbedb231335d4abf6.getChild("head");
      this.rightChest = arg0_mbedb231335d4abf6.getChild("right_chest");
      this.leftChest = arg0_mbedb231335d4abf6.getChild("left_chest");
      this.rightHindLeg = arg0_mbedb231335d4abf6.getChild("right_hind_leg");
      this.leftHindLeg = arg0_mbedb231335d4abf6.getChild("left_hind_leg");
      this.rightFrontLeg = arg0_mbedb231335d4abf6.getChild("right_front_leg");
      this.leftFrontLeg = arg0_mbedb231335d4abf6.getChild("left_front_leg");
   }

   public static LayerDefinition createBodyLayer(CubeDeformation arg0_m0f37205c7fc85011) {
      MeshDefinition local1_1_m0f37205c7fc85011 = new MeshDefinition();
      PartDefinition local2_2_m0f37205c7fc85011 = local1_1_m0f37205c7fc85011.getRoot();
      local2_2_m0f37205c7fc85011.addOrReplaceChild(
         "head",
         CubeListBuilder.create()
            .texOffs(0, 0)
            .addBox(-2.0F, -14.0F, -10.0F, 4.0F, 4.0F, 9.0F, arg0_m0f37205c7fc85011)
            .texOffs(0, 14)
            .addBox("neck", -4.0F, -16.0F, -6.0F, 8.0F, 18.0F, 6.0F, arg0_m0f37205c7fc85011)
            .texOffs(17, 0)
            .addBox("ear", -4.0F, -19.0F, -4.0F, 3.0F, 3.0F, 2.0F, arg0_m0f37205c7fc85011)
            .texOffs(17, 0)
            .addBox("ear", 1.0F, -19.0F, -4.0F, 3.0F, 3.0F, 2.0F, arg0_m0f37205c7fc85011),
         PartPose.offset(0.0F, 7.0F, -6.0F)
      );
      local2_2_m0f37205c7fc85011.addOrReplaceChild(
         "body",
         CubeListBuilder.create().texOffs(29, 0).addBox(-6.0F, -10.0F, -7.0F, 12.0F, 18.0F, 10.0F, arg0_m0f37205c7fc85011),
         PartPose.offsetAndRotation(0.0F, 5.0F, 2.0F, (float) (Math.PI / 2), 0.0F, 0.0F)
      );
      local2_2_m0f37205c7fc85011.addOrReplaceChild(
         "right_chest",
         CubeListBuilder.create().texOffs(45, 28).addBox(-3.0F, 0.0F, 0.0F, 8.0F, 8.0F, 3.0F, arg0_m0f37205c7fc85011),
         PartPose.offsetAndRotation(-8.5F, 3.0F, 3.0F, 0.0F, (float) (Math.PI / 2), 0.0F)
      );
      local2_2_m0f37205c7fc85011.addOrReplaceChild(
         "left_chest",
         CubeListBuilder.create().texOffs(45, 41).addBox(-3.0F, 0.0F, 0.0F, 8.0F, 8.0F, 3.0F, arg0_m0f37205c7fc85011),
         PartPose.offsetAndRotation(5.5F, 3.0F, 3.0F, 0.0F, (float) (Math.PI / 2), 0.0F)
      );
      int local3_3_m0f37205c7fc85011 = 4;
      int local4_4_m0f37205c7fc85011 = 14;
      CubeListBuilder local5_5_m0f37205c7fc85011 = CubeListBuilder.create()
         .texOffs(29, 29)
         .addBox(-2.0F, 0.0F, -2.0F, 4.0F, 14.0F, 4.0F, arg0_m0f37205c7fc85011);
      local2_2_m0f37205c7fc85011.addOrReplaceChild("right_hind_leg", local5_5_m0f37205c7fc85011, PartPose.offset(-3.5F, 10.0F, 6.0F));
      local2_2_m0f37205c7fc85011.addOrReplaceChild("left_hind_leg", local5_5_m0f37205c7fc85011, PartPose.offset(3.5F, 10.0F, 6.0F));
      local2_2_m0f37205c7fc85011.addOrReplaceChild("right_front_leg", local5_5_m0f37205c7fc85011, PartPose.offset(-3.5F, 10.0F, -5.0F));
      local2_2_m0f37205c7fc85011.addOrReplaceChild("left_front_leg", local5_5_m0f37205c7fc85011, PartPose.offset(3.5F, 10.0F, -5.0F));
      return LayerDefinition.create(local1_1_m0f37205c7fc85011, 128, 64);
   }

   public void setupAnim(LlamaRenderState arg0_mef5d2b0367fe5f6b) {
      super.setupAnim(arg0_mef5d2b0367fe5f6b);
      this.head.xRot = arg0_mef5d2b0367fe5f6b.xRot * (float) (Math.PI / 180.0);
      this.head.yRot = arg0_mef5d2b0367fe5f6b.yRot * (float) (Math.PI / 180.0);
      float local2_1_mef5d2b0367fe5f6b = arg0_mef5d2b0367fe5f6b.walkAnimationSpeed;
      float local3_2_mef5d2b0367fe5f6b = arg0_mef5d2b0367fe5f6b.walkAnimationPos;
      this.rightHindLeg.xRot = Mth.cos(local3_2_mef5d2b0367fe5f6b * 0.6662F) * 1.4F * local2_1_mef5d2b0367fe5f6b;
      this.leftHindLeg.xRot = Mth.cos(local3_2_mef5d2b0367fe5f6b * 0.6662F + (float) Math.PI) * 1.4F * local2_1_mef5d2b0367fe5f6b;
      this.rightFrontLeg.xRot = Mth.cos(local3_2_mef5d2b0367fe5f6b * 0.6662F + (float) Math.PI) * 1.4F * local2_1_mef5d2b0367fe5f6b;
      this.leftFrontLeg.xRot = Mth.cos(local3_2_mef5d2b0367fe5f6b * 0.6662F) * 1.4F * local2_1_mef5d2b0367fe5f6b;
      this.rightChest.visible = arg0_mef5d2b0367fe5f6b.hasChest;
      this.leftChest.visible = arg0_mef5d2b0367fe5f6b.hasChest;
   }

   private static MeshDefinition transformToBaby(MeshDefinition arg0_mf2a4d37e3c0cb97a) {
      float local1_1_mf2a4d37e3c0cb97a = 2.0F;
      float local2_2_mf2a4d37e3c0cb97a = 0.7F;
      float local3_3_mf2a4d37e3c0cb97a = 1.1F;
      UnaryOperator<PartPose> local4_4_mf2a4d37e3c0cb97a = arg0_m07eda38ad68c1778 -> arg0_m07eda38ad68c1778.translated(0.0F, 21.0F, 3.52F)
         .scaled(0.71428573F, 0.64935064F, 0.7936508F);
      UnaryOperator<PartPose> local5_5_mf2a4d37e3c0cb97a = arg0_mde576f57572f2455 -> arg0_mde576f57572f2455.translated(0.0F, 33.0F, 0.0F)
         .scaled(0.625F, 0.45454544F, 0.45454544F);
      UnaryOperator<PartPose> local6_6_mf2a4d37e3c0cb97a = arg0_m10850741100a695c -> arg0_m10850741100a695c.translated(0.0F, 33.0F, 0.0F)
         .scaled(0.45454544F, 0.41322312F, 0.45454544F);
      MeshDefinition local7_7_mf2a4d37e3c0cb97a = new MeshDefinition();

      for (Entry<String, PartDefinition> local9_9_mf2a4d37e3c0cb97a : arg0_mf2a4d37e3c0cb97a.getRoot().getChildren()) {
         String local10_10_mf2a4d37e3c0cb97a = local9_9_mf2a4d37e3c0cb97a.getKey();
         PartDefinition local11_11_mf2a4d37e3c0cb97a = local9_9_mf2a4d37e3c0cb97a.getValue();

         UnaryOperator<PartPose> local12_19_mf2a4d37e3c0cb97a = switch (local10_10_mf2a4d37e3c0cb97a) {
            case "head" -> local4_4_mf2a4d37e3c0cb97a;
            case "body" -> local5_5_mf2a4d37e3c0cb97a;
            default -> local6_6_mf2a4d37e3c0cb97a;
         };
         local7_7_mf2a4d37e3c0cb97a.getRoot()
            .addOrReplaceChild(local10_10_mf2a4d37e3c0cb97a, local11_11_mf2a4d37e3c0cb97a.transformed(local12_19_mf2a4d37e3c0cb97a));
      }

      return local7_7_mf2a4d37e3c0cb97a;
   }
}
