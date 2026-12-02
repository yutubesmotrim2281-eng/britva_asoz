package net.minecraft.client.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class PiglinHeadModel extends SkullModelBase {
   private final ModelPart head;
   private final ModelPart leftEar;
   private final ModelPart rightEar;

   @Override
   public void setupAnim(float arg0_m171398b5e61bc285, float arg1_m171398b5e61bc285, float arg2_m171398b5e61bc285) {
      this.head.yRot = arg1_m171398b5e61bc285 * (float) (Math.PI / 180.0);
      this.head.xRot = arg2_m171398b5e61bc285 * (float) (Math.PI / 180.0);
      float local4_1_m171398b5e61bc285 = 1.2F;
      this.leftEar.zRot = (float)(-(Math.cos(arg0_m171398b5e61bc285 * (float) Math.PI * 0.2F * 1.2F) + 2.5)) * 0.2F;
      this.rightEar.zRot = (float)(Math.cos(arg0_m171398b5e61bc285 * (float) Math.PI * 0.2F) + 2.5) * 0.2F;
   }

   public PiglinHeadModel(ModelPart arg0_mfeee7f6ffcc009fe) {
      super(arg0_mfeee7f6ffcc009fe);
      this.head = arg0_mfeee7f6ffcc009fe.getChild("head");
      this.leftEar = this.head.getChild("left_ear");
      this.rightEar = this.head.getChild("right_ear");
   }

   public static MeshDefinition createHeadModel() {
      MeshDefinition local0_0_m71816810e351ad4d = new MeshDefinition();
      PiglinModel.addHead(CubeDeformation.NONE, local0_0_m71816810e351ad4d);
      return local0_0_m71816810e351ad4d;
   }
}
