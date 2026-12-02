package net.minecraft.client.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.WitherRenderState;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class WitherBossModel extends EntityModel<WitherRenderState> {
   private static final String RIBCAGE = "ribcage";
   private static final String CENTER_HEAD = "center_head";
   private static final String RIGHT_HEAD = "right_head";
   private static final String LEFT_HEAD = "left_head";
   private static final float RIBCAGE_X_ROT_OFFSET = 0.065F;
   private static final float TAIL_X_ROT_OFFSET = 0.265F;
   private final ModelPart centerHead;
   private final ModelPart rightHead;
   private final ModelPart leftHead;
   private final ModelPart ribcage;
   private final ModelPart tail;

   public WitherBossModel(ModelPart arg0_m65bd98b7f368c569) {
      super(arg0_m65bd98b7f368c569);
      this.ribcage = arg0_m65bd98b7f368c569.getChild("ribcage");
      this.tail = arg0_m65bd98b7f368c569.getChild("tail");
      this.centerHead = arg0_m65bd98b7f368c569.getChild("center_head");
      this.rightHead = arg0_m65bd98b7f368c569.getChild("right_head");
      this.leftHead = arg0_m65bd98b7f368c569.getChild("left_head");
   }

   private static void setupHeadRotation(WitherRenderState arg0_m2b5985dade4c633a, ModelPart arg1_m2b5985dade4c633a, int arg2_m2b5985dade4c633a) {
      arg1_m2b5985dade4c633a.yRot = (arg0_m2b5985dade4c633a.yHeadRots[arg2_m2b5985dade4c633a] - arg0_m2b5985dade4c633a.bodyRot) * (float) (Math.PI / 180.0);
      arg1_m2b5985dade4c633a.xRot = arg0_m2b5985dade4c633a.xHeadRots[arg2_m2b5985dade4c633a] * (float) (Math.PI / 180.0);
   }

   public void setupAnim(WitherRenderState arg0_mdfbf05ca3c0f2826) {
      super.setupAnim(arg0_mdfbf05ca3c0f2826);
      setupHeadRotation(arg0_mdfbf05ca3c0f2826, this.rightHead, 0);
      setupHeadRotation(arg0_mdfbf05ca3c0f2826, this.leftHead, 1);
      float local2_1_mdfbf05ca3c0f2826 = Mth.cos(arg0_mdfbf05ca3c0f2826.ageInTicks * 0.1F);
      this.ribcage.xRot = (0.065F + 0.05F * local2_1_mdfbf05ca3c0f2826) * (float) Math.PI;
      this.tail.setPos(-2.0F, 6.9F + Mth.cos(this.ribcage.xRot) * 10.0F, -0.5F + Mth.sin(this.ribcage.xRot) * 10.0F);
      this.tail.xRot = (0.265F + 0.1F * local2_1_mdfbf05ca3c0f2826) * (float) Math.PI;
      this.centerHead.yRot = arg0_mdfbf05ca3c0f2826.yRot * (float) (Math.PI / 180.0);
      this.centerHead.xRot = arg0_mdfbf05ca3c0f2826.xRot * (float) (Math.PI / 180.0);
   }

   public static LayerDefinition createBodyLayer(CubeDeformation arg0_m83277f58a00a2a1c) {
      MeshDefinition local1_1_m83277f58a00a2a1c = new MeshDefinition();
      PartDefinition local2_2_m83277f58a00a2a1c = local1_1_m83277f58a00a2a1c.getRoot();
      local2_2_m83277f58a00a2a1c.addOrReplaceChild(
         "shoulders", CubeListBuilder.create().texOffs(0, 16).addBox(-10.0F, 3.9F, -0.5F, 20.0F, 3.0F, 3.0F, arg0_m83277f58a00a2a1c), PartPose.ZERO
      );
      float local3_3_m83277f58a00a2a1c = 0.20420352F;
      local2_2_m83277f58a00a2a1c.addOrReplaceChild(
         "ribcage",
         CubeListBuilder.create()
            .texOffs(0, 22)
            .addBox(0.0F, 0.0F, 0.0F, 3.0F, 10.0F, 3.0F, arg0_m83277f58a00a2a1c)
            .texOffs(24, 22)
            .addBox(-4.0F, 1.5F, 0.5F, 11.0F, 2.0F, 2.0F, arg0_m83277f58a00a2a1c)
            .texOffs(24, 22)
            .addBox(-4.0F, 4.0F, 0.5F, 11.0F, 2.0F, 2.0F, arg0_m83277f58a00a2a1c)
            .texOffs(24, 22)
            .addBox(-4.0F, 6.5F, 0.5F, 11.0F, 2.0F, 2.0F, arg0_m83277f58a00a2a1c),
         PartPose.offsetAndRotation(-2.0F, 6.9F, -0.5F, 0.20420352F, 0.0F, 0.0F)
      );
      local2_2_m83277f58a00a2a1c.addOrReplaceChild(
         "tail",
         CubeListBuilder.create().texOffs(12, 22).addBox(0.0F, 0.0F, 0.0F, 3.0F, 6.0F, 3.0F, arg0_m83277f58a00a2a1c),
         PartPose.offsetAndRotation(-2.0F, 6.9F + Mth.cos(0.20420352F) * 10.0F, -0.5F + Mth.sin(0.20420352F) * 10.0F, 0.83252203F, 0.0F, 0.0F)
      );
      local2_2_m83277f58a00a2a1c.addOrReplaceChild(
         "center_head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F, arg0_m83277f58a00a2a1c), PartPose.ZERO
      );
      CubeListBuilder local4_4_m83277f58a00a2a1c = CubeListBuilder.create()
         .texOffs(32, 0)
         .addBox(-4.0F, -4.0F, -4.0F, 6.0F, 6.0F, 6.0F, arg0_m83277f58a00a2a1c);
      local2_2_m83277f58a00a2a1c.addOrReplaceChild("right_head", local4_4_m83277f58a00a2a1c, PartPose.offset(-8.0F, 4.0F, 0.0F));
      local2_2_m83277f58a00a2a1c.addOrReplaceChild("left_head", local4_4_m83277f58a00a2a1c, PartPose.offset(10.0F, 4.0F, 0.0F));
      return LayerDefinition.create(local1_1_m83277f58a00a2a1c, 64, 64);
   }
}
