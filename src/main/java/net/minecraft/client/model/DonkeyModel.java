package net.minecraft.client.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.MeshTransformer;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.DonkeyRenderState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class DonkeyModel extends AbstractEquineModel<DonkeyRenderState> {
   public static final float DONKEY_SCALE = 0.87F;
   public static final float MULE_SCALE = 0.92F;
   private final ModelPart leftChest = this.body.getChild("left_chest");
   private final ModelPart rightChest = this.body.getChild("right_chest");

   public static LayerDefinition createBodyLayer(float arg0_m1840c0f5a16522bd) {
      MeshDefinition local1_1_m1840c0f5a16522bd = AbstractEquineModel.createBodyMesh(CubeDeformation.NONE);
      modifyMesh(local1_1_m1840c0f5a16522bd.getRoot());
      return LayerDefinition.create(local1_1_m1840c0f5a16522bd, 64, 64).apply(MeshTransformer.scaling(arg0_m1840c0f5a16522bd));
   }

   public void setupAnim(DonkeyRenderState arg0_mbdb89528e9046cb2) {
      super.setupAnim(arg0_mbdb89528e9046cb2);
      this.leftChest.visible = arg0_mbdb89528e9046cb2.hasChest;
      this.rightChest.visible = arg0_mbdb89528e9046cb2.hasChest;
   }

   public DonkeyModel(ModelPart arg0_m7536fa7c5c6ee41e) {
      super(arg0_m7536fa7c5c6ee41e);
   }

   private static void modifyMesh(PartDefinition arg0_me07fd2a0c95e4d27) {
      PartDefinition local1_1_me07fd2a0c95e4d27 = arg0_me07fd2a0c95e4d27.getChild("body");
      CubeListBuilder local2_2_me07fd2a0c95e4d27 = CubeListBuilder.create().texOffs(26, 21).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 8.0F, 3.0F);
      local1_1_me07fd2a0c95e4d27.addOrReplaceChild(
         "left_chest", local2_2_me07fd2a0c95e4d27, PartPose.offsetAndRotation(6.0F, -8.0F, 0.0F, 0.0F, (float) (-Math.PI / 2), 0.0F)
      );
      local1_1_me07fd2a0c95e4d27.addOrReplaceChild(
         "right_chest", local2_2_me07fd2a0c95e4d27, PartPose.offsetAndRotation(-6.0F, -8.0F, 0.0F, 0.0F, (float) (Math.PI / 2), 0.0F)
      );
      PartDefinition local3_3_me07fd2a0c95e4d27 = arg0_me07fd2a0c95e4d27.getChild("head_parts").getChild("head");
      CubeListBuilder local4_4_me07fd2a0c95e4d27 = CubeListBuilder.create().texOffs(0, 12).addBox(-1.0F, -7.0F, 0.0F, 2.0F, 7.0F, 1.0F);
      local3_3_me07fd2a0c95e4d27.addOrReplaceChild(
         "left_ear", local4_4_me07fd2a0c95e4d27, PartPose.offsetAndRotation(1.25F, -10.0F, 4.0F, (float) (Math.PI / 12), 0.0F, (float) (Math.PI / 12))
      );
      local3_3_me07fd2a0c95e4d27.addOrReplaceChild(
         "right_ear", local4_4_me07fd2a0c95e4d27, PartPose.offsetAndRotation(-1.25F, -10.0F, 4.0F, (float) (Math.PI / 12), 0.0F, (float) (-Math.PI / 12))
      );
   }

   public static LayerDefinition createBabyLayer(float arg0_m9ac13ddd47ef3e4d) {
      MeshDefinition local1_1_m9ac13ddd47ef3e4d = AbstractEquineModel.createFullScaleBabyMesh(CubeDeformation.NONE);
      modifyMesh(local1_1_m9ac13ddd47ef3e4d.getRoot());
      return LayerDefinition.create(AbstractEquineModel.BABY_TRANSFORMER.apply(local1_1_m9ac13ddd47ef3e4d), 64, 64)
         .apply(MeshTransformer.scaling(arg0_m9ac13ddd47ef3e4d));
   }
}
