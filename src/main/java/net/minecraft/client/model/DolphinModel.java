package net.minecraft.client.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.MeshTransformer;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.DolphinRenderState;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class DolphinModel extends EntityModel<DolphinRenderState> {
   public static final MeshTransformer BABY_TRANSFORMER = MeshTransformer.scaling(0.5F);
   private final ModelPart body;
   private final ModelPart tail;
   private final ModelPart tailFin;

   public static LayerDefinition createBodyLayer() {
      MeshDefinition local0_0_m0a79b2478ca84bb0 = new MeshDefinition();
      PartDefinition local1_1_m0a79b2478ca84bb0 = local0_0_m0a79b2478ca84bb0.getRoot();
      float local2_2_m0a79b2478ca84bb0 = 18.0F;
      float local3_3_m0a79b2478ca84bb0 = -8.0F;
      PartDefinition local4_4_m0a79b2478ca84bb0 = local1_1_m0a79b2478ca84bb0.addOrReplaceChild(
         "body", CubeListBuilder.create().texOffs(22, 0).addBox(-4.0F, -7.0F, 0.0F, 8.0F, 7.0F, 13.0F), PartPose.offset(0.0F, 22.0F, -5.0F)
      );
      local4_4_m0a79b2478ca84bb0.addOrReplaceChild(
         "back_fin", CubeListBuilder.create().texOffs(51, 0).addBox(-0.5F, 0.0F, 8.0F, 1.0F, 4.0F, 5.0F), PartPose.rotation((float) (Math.PI / 3), 0.0F, 0.0F)
      );
      local4_4_m0a79b2478ca84bb0.addOrReplaceChild(
         "left_fin",
         CubeListBuilder.create().texOffs(48, 20).mirror().addBox(-0.5F, -4.0F, 0.0F, 1.0F, 4.0F, 7.0F),
         PartPose.offsetAndRotation(2.0F, -2.0F, 4.0F, (float) (Math.PI / 3), 0.0F, (float) (Math.PI * 2.0 / 3.0))
      );
      local4_4_m0a79b2478ca84bb0.addOrReplaceChild(
         "right_fin",
         CubeListBuilder.create().texOffs(48, 20).addBox(-0.5F, -4.0F, 0.0F, 1.0F, 4.0F, 7.0F),
         PartPose.offsetAndRotation(-2.0F, -2.0F, 4.0F, (float) (Math.PI / 3), 0.0F, (float) (-Math.PI * 2.0 / 3.0))
      );
      PartDefinition local5_5_m0a79b2478ca84bb0 = local4_4_m0a79b2478ca84bb0.addOrReplaceChild(
         "tail",
         CubeListBuilder.create().texOffs(0, 19).addBox(-2.0F, -2.5F, 0.0F, 4.0F, 5.0F, 11.0F),
         PartPose.offsetAndRotation(0.0F, -2.5F, 11.0F, -0.10471976F, 0.0F, 0.0F)
      );
      local5_5_m0a79b2478ca84bb0.addOrReplaceChild(
         "tail_fin", CubeListBuilder.create().texOffs(19, 20).addBox(-5.0F, -0.5F, 0.0F, 10.0F, 1.0F, 6.0F), PartPose.offset(0.0F, 0.0F, 9.0F)
      );
      PartDefinition local6_6_m0a79b2478ca84bb0 = local4_4_m0a79b2478ca84bb0.addOrReplaceChild(
         "head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -3.0F, -3.0F, 8.0F, 7.0F, 6.0F), PartPose.offset(0.0F, -4.0F, -3.0F)
      );
      local6_6_m0a79b2478ca84bb0.addOrReplaceChild("nose", CubeListBuilder.create().texOffs(0, 13).addBox(-1.0F, 2.0F, -7.0F, 2.0F, 2.0F, 4.0F), PartPose.ZERO);
      return LayerDefinition.create(local0_0_m0a79b2478ca84bb0, 64, 64);
   }

   public void setupAnim(DolphinRenderState arg0_m973f931724db36cb) {
      super.setupAnim(arg0_m973f931724db36cb);
      this.body.xRot = arg0_m973f931724db36cb.xRot * (float) (Math.PI / 180.0);
      this.body.yRot = arg0_m973f931724db36cb.yRot * (float) (Math.PI / 180.0);
      if (arg0_m973f931724db36cb.isMoving) {
         this.body.xRot = this.body.xRot + (-0.05F - 0.05F * Mth.cos(arg0_m973f931724db36cb.ageInTicks * 0.3F));
         this.tail.xRot = -0.1F * Mth.cos(arg0_m973f931724db36cb.ageInTicks * 0.3F);
         this.tailFin.xRot = -0.2F * Mth.cos(arg0_m973f931724db36cb.ageInTicks * 0.3F);
      }
   }

   public DolphinModel(ModelPart arg0_md413c0fc5d765866) {
      super(arg0_md413c0fc5d765866);
      this.body = arg0_md413c0fc5d765866.getChild("body");
      this.tail = this.body.getChild("tail");
      this.tailFin = this.tail.getChild("tail_fin");
   }
}
