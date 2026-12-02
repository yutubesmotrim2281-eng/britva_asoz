package net.minecraft.client.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class SnowGolemModel extends EntityModel<LivingEntityRenderState> {
   private static final String UPPER_BODY = "upper_body";
   private final ModelPart upperBody;
   private final ModelPart head;
   private final ModelPart leftArm;
   private final ModelPart rightArm;

   public static LayerDefinition createBodyLayer() {
      MeshDefinition local0_0_md7b10105bd0a6944 = new MeshDefinition();
      PartDefinition local1_1_md7b10105bd0a6944 = local0_0_md7b10105bd0a6944.getRoot();
      float local2_2_md7b10105bd0a6944 = 4.0F;
      CubeDeformation local3_3_md7b10105bd0a6944 = new CubeDeformation(-0.5F);
      local1_1_md7b10105bd0a6944.addOrReplaceChild(
         "head",
         CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, local3_3_md7b10105bd0a6944),
         PartPose.offset(0.0F, 4.0F, 0.0F)
      );
      CubeListBuilder local4_4_md7b10105bd0a6944 = CubeListBuilder.create()
         .texOffs(32, 0)
         .addBox(-1.0F, 0.0F, -1.0F, 12.0F, 2.0F, 2.0F, local3_3_md7b10105bd0a6944);
      local1_1_md7b10105bd0a6944.addOrReplaceChild("left_arm", local4_4_md7b10105bd0a6944, PartPose.offsetAndRotation(5.0F, 6.0F, 1.0F, 0.0F, 0.0F, 1.0F));
      local1_1_md7b10105bd0a6944.addOrReplaceChild(
         "right_arm", local4_4_md7b10105bd0a6944, PartPose.offsetAndRotation(-5.0F, 6.0F, -1.0F, 0.0F, (float) Math.PI, -1.0F)
      );
      local1_1_md7b10105bd0a6944.addOrReplaceChild(
         "upper_body",
         CubeListBuilder.create().texOffs(0, 16).addBox(-5.0F, -10.0F, -5.0F, 10.0F, 10.0F, 10.0F, local3_3_md7b10105bd0a6944),
         PartPose.offset(0.0F, 13.0F, 0.0F)
      );
      local1_1_md7b10105bd0a6944.addOrReplaceChild(
         "lower_body",
         CubeListBuilder.create().texOffs(0, 36).addBox(-6.0F, -12.0F, -6.0F, 12.0F, 12.0F, 12.0F, local3_3_md7b10105bd0a6944),
         PartPose.offset(0.0F, 24.0F, 0.0F)
      );
      return LayerDefinition.create(local0_0_md7b10105bd0a6944, 64, 64);
   }

   public void setupAnim(LivingEntityRenderState arg0_md5228f6ab8121544) {
      super.setupAnim(arg0_md5228f6ab8121544);
      this.head.yRot = arg0_md5228f6ab8121544.yRot * (float) (Math.PI / 180.0);
      this.head.xRot = arg0_md5228f6ab8121544.xRot * (float) (Math.PI / 180.0);
      this.upperBody.yRot = arg0_md5228f6ab8121544.yRot * (float) (Math.PI / 180.0) * 0.25F;
      float local2_1_md5228f6ab8121544 = Mth.sin(this.upperBody.yRot);
      float local3_2_md5228f6ab8121544 = Mth.cos(this.upperBody.yRot);
      this.leftArm.yRot = this.upperBody.yRot;
      this.rightArm.yRot = this.upperBody.yRot + (float) Math.PI;
      this.leftArm.x = local3_2_md5228f6ab8121544 * 5.0F;
      this.leftArm.z = -local2_1_md5228f6ab8121544 * 5.0F;
      this.rightArm.x = -local3_2_md5228f6ab8121544 * 5.0F;
      this.rightArm.z = local2_1_md5228f6ab8121544 * 5.0F;
   }

   public SnowGolemModel(ModelPart arg0_me58ad2a4f0f08ef5) {
      super(arg0_me58ad2a4f0f08ef5);
      this.head = arg0_me58ad2a4f0f08ef5.getChild("head");
      this.leftArm = arg0_me58ad2a4f0f08ef5.getChild("left_arm");
      this.rightArm = arg0_me58ad2a4f0f08ef5.getChild("right_arm");
      this.upperBody = arg0_me58ad2a4f0f08ef5.getChild("upper_body");
   }

   public ModelPart getHead() {
      return this.head;
   }
}
