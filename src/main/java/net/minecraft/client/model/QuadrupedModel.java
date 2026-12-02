package net.minecraft.client.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class QuadrupedModel<T extends LivingEntityRenderState> extends EntityModel<T> {
   protected final ModelPart head;
   protected final ModelPart body;
   protected final ModelPart rightHindLeg;
   protected final ModelPart leftHindLeg;
   protected final ModelPart rightFrontLeg;
   protected final ModelPart leftFrontLeg;

   public void setupAnim(T arg0_m9629866eee400fcb) {
      super.setupAnim(arg0_m9629866eee400fcb);
      this.head.xRot = arg0_m9629866eee400fcb.xRot * (float) (Math.PI / 180.0);
      this.head.yRot = arg0_m9629866eee400fcb.yRot * (float) (Math.PI / 180.0);
      float local2_1_m9629866eee400fcb = arg0_m9629866eee400fcb.walkAnimationPos;
      float local3_2_m9629866eee400fcb = arg0_m9629866eee400fcb.walkAnimationSpeed;
      this.rightHindLeg.xRot = Mth.cos(local2_1_m9629866eee400fcb * 0.6662F) * 1.4F * local3_2_m9629866eee400fcb;
      this.leftHindLeg.xRot = Mth.cos(local2_1_m9629866eee400fcb * 0.6662F + (float) Math.PI) * 1.4F * local3_2_m9629866eee400fcb;
      this.rightFrontLeg.xRot = Mth.cos(local2_1_m9629866eee400fcb * 0.6662F + (float) Math.PI) * 1.4F * local3_2_m9629866eee400fcb;
      this.leftFrontLeg.xRot = Mth.cos(local2_1_m9629866eee400fcb * 0.6662F) * 1.4F * local3_2_m9629866eee400fcb;
   }

   protected QuadrupedModel(ModelPart arg0_m77fd567922ff65d0) {
      super(arg0_m77fd567922ff65d0);
      this.head = arg0_m77fd567922ff65d0.getChild("head");
      this.body = arg0_m77fd567922ff65d0.getChild("body");
      this.rightHindLeg = arg0_m77fd567922ff65d0.getChild("right_hind_leg");
      this.leftHindLeg = arg0_m77fd567922ff65d0.getChild("left_hind_leg");
      this.rightFrontLeg = arg0_m77fd567922ff65d0.getChild("right_front_leg");
      this.leftFrontLeg = arg0_m77fd567922ff65d0.getChild("left_front_leg");
   }

   public static MeshDefinition createBodyMesh(int arg0_me0389104305c8cea, CubeDeformation arg1_me0389104305c8cea) {
      MeshDefinition local2_1_me0389104305c8cea = new MeshDefinition();
      PartDefinition local3_2_me0389104305c8cea = local2_1_me0389104305c8cea.getRoot();
      local3_2_me0389104305c8cea.addOrReplaceChild(
         "head",
         CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -4.0F, -8.0F, 8.0F, 8.0F, 8.0F, arg1_me0389104305c8cea),
         PartPose.offset(0.0F, 18 - arg0_me0389104305c8cea, -6.0F)
      );
      local3_2_me0389104305c8cea.addOrReplaceChild(
         "body",
         CubeListBuilder.create().texOffs(28, 8).addBox(-5.0F, -10.0F, -7.0F, 10.0F, 16.0F, 8.0F, arg1_me0389104305c8cea),
         PartPose.offsetAndRotation(0.0F, 17 - arg0_me0389104305c8cea, 2.0F, (float) (Math.PI / 2), 0.0F, 0.0F)
      );
      CubeListBuilder local4_3_me0389104305c8cea = CubeListBuilder.create()
         .texOffs(0, 16)
         .addBox(-2.0F, 0.0F, -2.0F, 4.0F, arg0_me0389104305c8cea, 4.0F, arg1_me0389104305c8cea);
      local3_2_me0389104305c8cea.addOrReplaceChild("right_hind_leg", local4_3_me0389104305c8cea, PartPose.offset(-3.0F, 24 - arg0_me0389104305c8cea, 7.0F));
      local3_2_me0389104305c8cea.addOrReplaceChild("left_hind_leg", local4_3_me0389104305c8cea, PartPose.offset(3.0F, 24 - arg0_me0389104305c8cea, 7.0F));
      local3_2_me0389104305c8cea.addOrReplaceChild("right_front_leg", local4_3_me0389104305c8cea, PartPose.offset(-3.0F, 24 - arg0_me0389104305c8cea, -5.0F));
      local3_2_me0389104305c8cea.addOrReplaceChild("left_front_leg", local4_3_me0389104305c8cea, PartPose.offset(3.0F, 24 - arg0_me0389104305c8cea, -5.0F));
      return local2_1_me0389104305c8cea;
   }
}
