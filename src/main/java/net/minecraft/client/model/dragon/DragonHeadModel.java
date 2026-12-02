package net.minecraft.client.model.dragon;

import net.minecraft.client.model.SkullModelBase;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class DragonHeadModel extends SkullModelBase {
   private final ModelPart head;
   private final ModelPart jaw;

   public DragonHeadModel(ModelPart arg0_mee556c08090b943b) {
      super(arg0_mee556c08090b943b);
      this.head = arg0_mee556c08090b943b.getChild("head");
      this.jaw = this.head.getChild("jaw");
   }

   public static LayerDefinition createHeadLayer() {
      MeshDefinition local0_0_m71dd04d533c9c6f8 = new MeshDefinition();
      PartDefinition local1_1_m71dd04d533c9c6f8 = local0_0_m71dd04d533c9c6f8.getRoot();
      float local2_2_m71dd04d533c9c6f8 = -16.0F;
      PartDefinition local3_3_m71dd04d533c9c6f8 = local1_1_m71dd04d533c9c6f8.addOrReplaceChild(
         "head",
         CubeListBuilder.create()
            .addBox("upper_lip", -6.0F, -1.0F, -24.0F, 12, 5, 16, 176, 44)
            .addBox("upper_head", -8.0F, -8.0F, -10.0F, 16, 16, 16, 112, 30)
            .mirror(true)
            .addBox("scale", -5.0F, -12.0F, -4.0F, 2, 4, 6, 0, 0)
            .addBox("nostril", -5.0F, -3.0F, -22.0F, 2, 2, 4, 112, 0)
            .mirror(false)
            .addBox("scale", 3.0F, -12.0F, -4.0F, 2, 4, 6, 0, 0)
            .addBox("nostril", 3.0F, -3.0F, -22.0F, 2, 2, 4, 112, 0),
         PartPose.offset(0.0F, -7.986666F, 0.0F).scaled(0.75F)
      );
      local3_3_m71dd04d533c9c6f8.addOrReplaceChild(
         "jaw", CubeListBuilder.create().texOffs(176, 65).addBox("jaw", -6.0F, 0.0F, -16.0F, 12.0F, 4.0F, 16.0F), PartPose.offset(0.0F, 4.0F, -8.0F)
      );
      return LayerDefinition.create(local0_0_m71dd04d533c9c6f8, 256, 256);
   }

   @Override
   public void setupAnim(float arg0_mffcad9033a50659a, float arg1_mffcad9033a50659a, float arg2_mffcad9033a50659a) {
      this.jaw.xRot = (float)(Math.sin(arg0_mffcad9033a50659a * (float) Math.PI * 0.2F) + 1.0) * 0.2F;
      this.head.yRot = arg1_mffcad9033a50659a * (float) (Math.PI / 180.0);
      this.head.xRot = arg2_mffcad9033a50659a * (float) (Math.PI / 180.0);
   }
}
