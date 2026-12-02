package net.minecraft.client.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class SkullModel extends SkullModelBase {
   protected final ModelPart head;

   @Override
   public void setupAnim(float arg0_ma853cf6c33263263, float arg1_ma853cf6c33263263, float arg2_ma853cf6c33263263) {
      this.head.yRot = arg1_ma853cf6c33263263 * (float) (Math.PI / 180.0);
      this.head.xRot = arg2_ma853cf6c33263263 * (float) (Math.PI / 180.0);
   }

   public static MeshDefinition createHeadModel() {
      MeshDefinition local0_0_mc7a6e3ba031679dc = new MeshDefinition();
      PartDefinition local1_1_mc7a6e3ba031679dc = local0_0_mc7a6e3ba031679dc.getRoot();
      local1_1_mc7a6e3ba031679dc.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F), PartPose.ZERO);
      return local0_0_mc7a6e3ba031679dc;
   }

   public SkullModel(ModelPart arg0_m4f5146faa16dbe5a) {
      super(arg0_m4f5146faa16dbe5a);
      this.head = arg0_m4f5146faa16dbe5a.getChild("head");
   }

   public static LayerDefinition createHumanoidHeadLayer() {
      MeshDefinition local0_0_mfda8225545f91aa4 = createHeadModel();
      PartDefinition local1_1_mfda8225545f91aa4 = local0_0_mfda8225545f91aa4.getRoot();
      local1_1_mfda8225545f91aa4.getChild("head")
         .addOrReplaceChild(
            "hat", CubeListBuilder.create().texOffs(32, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.25F)), PartPose.ZERO
         );
      return LayerDefinition.create(local0_0_mfda8225545f91aa4, 64, 64);
   }

   public static LayerDefinition createMobHeadLayer() {
      MeshDefinition local0_0_m1859e629c01a5aef = createHeadModel();
      return LayerDefinition.create(local0_0_m1859e629c01a5aef, 64, 32);
   }
}
