package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.SkeletonModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.state.SkeletonRenderState;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.item.Items;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public abstract class AbstractSkeletonRenderer<T extends AbstractSkeleton, S extends SkeletonRenderState> extends HumanoidMobRenderer<T, S, SkeletonModel<S>> {
   public void extractRenderState(T arg0_m30d32da3a57f6245, S arg1_m30d32da3a57f6245, float arg2_m30d32da3a57f6245) {
      super.extractRenderState(arg0_m30d32da3a57f6245, arg1_m30d32da3a57f6245, arg2_m30d32da3a57f6245);
      arg1_m30d32da3a57f6245.isAggressive = arg0_m30d32da3a57f6245.isAggressive();
      arg1_m30d32da3a57f6245.isShaking = arg0_m30d32da3a57f6245.isShaking();
      arg1_m30d32da3a57f6245.isHoldingBow = arg0_m30d32da3a57f6245.getMainHandItem().is(Items.BOW);
   }

   protected boolean isShaking(S arg0_m9381eacea9823626) {
      return arg0_m9381eacea9823626.isShaking;
   }

   public AbstractSkeletonRenderer(
      EntityRendererProvider.Context arg0_m9e9a6f9c201181d6,
      ModelLayerLocation arg1_m9e9a6f9c201181d6,
      ModelLayerLocation arg2_m9e9a6f9c201181d6,
      SkeletonModel<S> arg3_m9e9a6f9c201181d6
   ) {
      super(arg0_m9e9a6f9c201181d6, arg3_m9e9a6f9c201181d6, 0.5F);
      this.addLayer(
         new HumanoidArmorLayer<>(
            this,
            new SkeletonModel(arg0_m9e9a6f9c201181d6.bakeLayer(arg1_m9e9a6f9c201181d6)),
            new SkeletonModel(arg0_m9e9a6f9c201181d6.bakeLayer(arg2_m9e9a6f9c201181d6)),
            arg0_m9e9a6f9c201181d6.getEquipmentRenderer()
         )
      );
   }

   protected HumanoidModel.ArmPose getArmPose(AbstractSkeleton arg0_md26db9bed1fdaeb7, HumanoidArm arg1_md26db9bed1fdaeb7) {
      return arg0_md26db9bed1fdaeb7.getMainArm() == arg1_md26db9bed1fdaeb7
            && arg0_md26db9bed1fdaeb7.isAggressive()
            && arg0_md26db9bed1fdaeb7.getMainHandItem().is(Items.BOW)
         ? HumanoidModel.ArmPose.BOW_AND_ARROW
         : HumanoidModel.ArmPose.EMPTY;
   }

   public AbstractSkeletonRenderer(
      EntityRendererProvider.Context arg0_m28230208dea830a0,
      ModelLayerLocation arg1_m28230208dea830a0,
      ModelLayerLocation arg2_m28230208dea830a0,
      ModelLayerLocation arg3_m28230208dea830a0
   ) {
      this(
         arg0_m28230208dea830a0, arg2_m28230208dea830a0, arg3_m28230208dea830a0, new SkeletonModel<>(arg0_m28230208dea830a0.bakeLayer(arg1_m28230208dea830a0))
      );
   }
}
