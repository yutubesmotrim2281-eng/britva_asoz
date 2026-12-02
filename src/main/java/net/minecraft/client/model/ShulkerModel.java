package net.minecraft.client.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.state.ShulkerRenderState;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ShulkerModel extends EntityModel<ShulkerRenderState> {
   public static final String LID = "lid";
   private static final String BASE = "base";
   private final ModelPart lid;
   private final ModelPart head;

   public static LayerDefinition createBodyLayer() {
      MeshDefinition local0_0_mda17b5bc3edc2924 = createShellMesh();
      local0_0_mda17b5bc3edc2924.getRoot()
         .addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 52).addBox(-3.0F, 0.0F, -3.0F, 6.0F, 6.0F, 6.0F), PartPose.offset(0.0F, 12.0F, 0.0F));
      return LayerDefinition.create(local0_0_mda17b5bc3edc2924, 64, 64);
   }

   public void setupAnim(ShulkerRenderState arg0_m3d26bb0afebd32d0) {
      super.setupAnim(arg0_m3d26bb0afebd32d0);
      float local2_1_m3d26bb0afebd32d0 = (0.5F + arg0_m3d26bb0afebd32d0.peekAmount) * (float) Math.PI;
      float local3_2_m3d26bb0afebd32d0 = -1.0F + Mth.sin(local2_1_m3d26bb0afebd32d0);
      float local4_3_m3d26bb0afebd32d0 = 0.0F;
      if (local2_1_m3d26bb0afebd32d0 > (float) Math.PI) {
         local4_3_m3d26bb0afebd32d0 = Mth.sin(arg0_m3d26bb0afebd32d0.ageInTicks * 0.1F) * 0.7F;
      }

      this.lid.setPos(0.0F, 16.0F + Mth.sin(local2_1_m3d26bb0afebd32d0) * 8.0F + local4_3_m3d26bb0afebd32d0, 0.0F);
      if (arg0_m3d26bb0afebd32d0.peekAmount > 0.3F) {
         this.lid.yRot = local3_2_m3d26bb0afebd32d0
            * local3_2_m3d26bb0afebd32d0
            * local3_2_m3d26bb0afebd32d0
            * local3_2_m3d26bb0afebd32d0
            * (float) Math.PI
            * 0.125F;
      } else {
         this.lid.yRot = 0.0F;
      }

      this.head.xRot = arg0_m3d26bb0afebd32d0.xRot * (float) (Math.PI / 180.0);
      this.head.yRot = (arg0_m3d26bb0afebd32d0.yHeadRot - 180.0F - arg0_m3d26bb0afebd32d0.yBodyRot) * (float) (Math.PI / 180.0);
   }

   public static LayerDefinition createBoxLayer() {
      MeshDefinition local0_0_md90fdb53d3e306b8 = createShellMesh();
      return LayerDefinition.create(local0_0_md90fdb53d3e306b8, 64, 64);
   }

   private static MeshDefinition createShellMesh() {
      MeshDefinition local0_0_m3ac8890c8891a317 = new MeshDefinition();
      PartDefinition local1_1_m3ac8890c8891a317 = local0_0_m3ac8890c8891a317.getRoot();
      local1_1_m3ac8890c8891a317.addOrReplaceChild(
         "lid", CubeListBuilder.create().texOffs(0, 0).addBox(-8.0F, -16.0F, -8.0F, 16.0F, 12.0F, 16.0F), PartPose.offset(0.0F, 24.0F, 0.0F)
      );
      local1_1_m3ac8890c8891a317.addOrReplaceChild(
         "base", CubeListBuilder.create().texOffs(0, 28).addBox(-8.0F, -8.0F, -8.0F, 16.0F, 8.0F, 16.0F), PartPose.offset(0.0F, 24.0F, 0.0F)
      );
      return local0_0_m3ac8890c8891a317;
   }

   public ShulkerModel(ModelPart arg0_m0e60d53b48515da6) {
      super(arg0_m0e60d53b48515da6, RenderType::entityCutoutNoCullZOffset);
      this.lid = arg0_m0e60d53b48515da6.getChild("lid");
      this.head = arg0_m0e60d53b48515da6.getChild("head");
   }
}
