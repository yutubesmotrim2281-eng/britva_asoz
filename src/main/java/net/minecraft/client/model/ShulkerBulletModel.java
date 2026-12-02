package net.minecraft.client.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.client.renderer.entity.state.ShulkerBulletRenderState;

@OnlyIn(Dist.CLIENT)
public class ShulkerBulletModel extends EntityModel<net.minecraft.client.renderer.entity.state.ShulkerBulletRenderState> {
   private static final String MAIN = "main";
   private final ModelPart main;

   public static LayerDefinition createBodyLayer() {
      MeshDefinition var0 = new MeshDefinition();
      PartDefinition var1 = var0.getRoot();
      var1.addOrReplaceChild(
         "main",
         CubeListBuilder.create()
            .texOffs(0, 0)
            .addBox(-4.0F, -4.0F, -1.0F, 8.0F, 8.0F, 2.0F)
            .texOffs(0, 10)
            .addBox(-1.0F, -4.0F, -4.0F, 2.0F, 8.0F, 8.0F)
            .texOffs(20, 0)
            .addBox(-4.0F, -1.0F, -4.0F, 8.0F, 2.0F, 8.0F),
         PartPose.ZERO
      );
      return LayerDefinition.create(var0, 64, 32);
   }

   public ShulkerBulletModel(ModelPart var1) {
      super(var1);
      this.main = var1.getChild("main");
   }

   public void setupAnim(net.minecraft.client.renderer.entity.state.ShulkerBulletRenderState var1) {
      super.setupAnim(var1);
      this.main.yRot = var1.yRot * (float) (Math.PI / 180.0);
      this.main.xRot = var1.xRot * (float) (Math.PI / 180.0);
   }
}
