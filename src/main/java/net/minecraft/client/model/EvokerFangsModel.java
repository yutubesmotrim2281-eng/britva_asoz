package net.minecraft.client.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.EvokerFangsRenderState;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class EvokerFangsModel extends EntityModel<EvokerFangsRenderState> {
   private static final String BASE = "base";
   private static final String UPPER_JAW = "upper_jaw";
   private static final String LOWER_JAW = "lower_jaw";
   private final ModelPart base;
   private final ModelPart upperJaw;
   private final ModelPart lowerJaw;

   public EvokerFangsModel(ModelPart arg0_m4de05344b5fa6996) {
      super(arg0_m4de05344b5fa6996);
      this.base = arg0_m4de05344b5fa6996.getChild("base");
      this.upperJaw = this.base.getChild("upper_jaw");
      this.lowerJaw = this.base.getChild("lower_jaw");
   }

   public void setupAnim(EvokerFangsRenderState arg0_mef2990acdb7755ec) {
      super.setupAnim(arg0_mef2990acdb7755ec);
      float local2_1_mef2990acdb7755ec = arg0_mef2990acdb7755ec.biteProgress;
      float local3_2_mef2990acdb7755ec = Math.min(local2_1_mef2990acdb7755ec * 2.0F, 1.0F);
      local3_2_mef2990acdb7755ec = 1.0F - local3_2_mef2990acdb7755ec * local3_2_mef2990acdb7755ec * local3_2_mef2990acdb7755ec;
      this.upperJaw.zRot = (float) Math.PI - local3_2_mef2990acdb7755ec * 0.35F * (float) Math.PI;
      this.lowerJaw.zRot = (float) Math.PI + local3_2_mef2990acdb7755ec * 0.35F * (float) Math.PI;
      this.base.y = this.base.y - (local2_1_mef2990acdb7755ec + Mth.sin(local2_1_mef2990acdb7755ec * 2.7F)) * 7.2F;
      float local4_3_mef2990acdb7755ec = 1.0F;
      if (local2_1_mef2990acdb7755ec > 0.9F) {
         local4_3_mef2990acdb7755ec *= (1.0F - local2_1_mef2990acdb7755ec) / 0.1F;
      }

      this.root.y = 24.0F - 20.0F * local4_3_mef2990acdb7755ec;
      this.root.xScale = local4_3_mef2990acdb7755ec;
      this.root.yScale = local4_3_mef2990acdb7755ec;
      this.root.zScale = local4_3_mef2990acdb7755ec;
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition local0_0_m05c71a0d0913e86f = new MeshDefinition();
      PartDefinition local1_1_m05c71a0d0913e86f = local0_0_m05c71a0d0913e86f.getRoot();
      PartDefinition local2_2_m05c71a0d0913e86f = local1_1_m05c71a0d0913e86f.addOrReplaceChild(
         "base", CubeListBuilder.create().texOffs(0, 0).addBox(0.0F, 0.0F, 0.0F, 10.0F, 12.0F, 10.0F), PartPose.offset(-5.0F, 24.0F, -5.0F)
      );
      CubeListBuilder local3_3_m05c71a0d0913e86f = CubeListBuilder.create().texOffs(40, 0).addBox(0.0F, 0.0F, 0.0F, 4.0F, 14.0F, 8.0F);
      local2_2_m05c71a0d0913e86f.addOrReplaceChild("upper_jaw", local3_3_m05c71a0d0913e86f, PartPose.offsetAndRotation(6.5F, 0.0F, 1.0F, 0.0F, 0.0F, 2.042035F));
      local2_2_m05c71a0d0913e86f.addOrReplaceChild(
         "lower_jaw", local3_3_m05c71a0d0913e86f, PartPose.offsetAndRotation(3.5F, 0.0F, 9.0F, 0.0F, (float) Math.PI, 4.2411504F)
      );
      return LayerDefinition.create(local0_0_m05c71a0d0913e86f, 64, 32);
   }
}
