package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.layers.WingsLayer;
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public abstract class HumanoidMobRenderer<T extends Mob, S extends HumanoidRenderState, M extends HumanoidModel<S>> extends AgeableMobRenderer<T, S, M> {
   public HumanoidMobRenderer(
      EntityRendererProvider.Context arg0_m919e77abf5eba7ed,
      M arg1_m919e77abf5eba7ed,
      M arg2_m919e77abf5eba7ed,
      float arg3_m919e77abf5eba7ed,
      CustomHeadLayer.Transforms arg4_m919e77abf5eba7ed
   ) {
      super(arg0_m919e77abf5eba7ed, arg1_m919e77abf5eba7ed, arg2_m919e77abf5eba7ed, arg3_m919e77abf5eba7ed);
      this.addLayer(new CustomHeadLayer<>(this, arg0_m919e77abf5eba7ed.getModelSet(), arg4_m919e77abf5eba7ed));
      this.addLayer(new WingsLayer<>(this, arg0_m919e77abf5eba7ed.getModelSet(), arg0_m919e77abf5eba7ed.getEquipmentRenderer()));
      this.addLayer(new ItemInHandLayer<>(this));
   }

   private static ItemStack getEquipmentIfRenderable(LivingEntity arg0_m4f9a3432e9039436, EquipmentSlot arg1_m4f9a3432e9039436) {
      ItemStack local2_1_m4f9a3432e9039436 = arg0_m4f9a3432e9039436.getItemBySlot(arg1_m4f9a3432e9039436);
      return HumanoidArmorLayer.shouldRender(local2_1_m4f9a3432e9039436, arg1_m4f9a3432e9039436) ? local2_1_m4f9a3432e9039436.copy() : ItemStack.EMPTY;
   }

   public static void extractHumanoidRenderState(
      LivingEntity arg0_mb8f35075f6a45b59, HumanoidRenderState arg1_mb8f35075f6a45b59, float arg2_mb8f35075f6a45b59, ItemModelResolver arg3_mb8f35075f6a45b59
   ) {
      ArmedEntityRenderState.extractArmedEntityRenderState(arg0_mb8f35075f6a45b59, arg1_mb8f35075f6a45b59, arg3_mb8f35075f6a45b59);
      arg1_mb8f35075f6a45b59.isCrouching = arg0_mb8f35075f6a45b59.isCrouching();
      arg1_mb8f35075f6a45b59.isFallFlying = arg0_mb8f35075f6a45b59.isFallFlying();
      arg1_mb8f35075f6a45b59.isVisuallySwimming = arg0_mb8f35075f6a45b59.isVisuallySwimming();
      arg1_mb8f35075f6a45b59.isPassenger = arg0_mb8f35075f6a45b59.isPassenger();
      arg1_mb8f35075f6a45b59.speedValue = 1.0F;
      if (arg1_mb8f35075f6a45b59.isFallFlying) {
         arg1_mb8f35075f6a45b59.speedValue = (float)arg0_mb8f35075f6a45b59.getDeltaMovement().lengthSqr();
         arg1_mb8f35075f6a45b59.speedValue /= 0.2F;
         arg1_mb8f35075f6a45b59.speedValue = arg1_mb8f35075f6a45b59.speedValue * arg1_mb8f35075f6a45b59.speedValue * arg1_mb8f35075f6a45b59.speedValue;
      }

      if (arg1_mb8f35075f6a45b59.speedValue < 1.0F) {
         arg1_mb8f35075f6a45b59.speedValue = 1.0F;
      }

      arg1_mb8f35075f6a45b59.attackTime = arg0_mb8f35075f6a45b59.getAttackAnim(arg2_mb8f35075f6a45b59);
      arg1_mb8f35075f6a45b59.swimAmount = arg0_mb8f35075f6a45b59.getSwimAmount(arg2_mb8f35075f6a45b59);
      arg1_mb8f35075f6a45b59.attackArm = getAttackArm(arg0_mb8f35075f6a45b59);
      arg1_mb8f35075f6a45b59.useItemHand = arg0_mb8f35075f6a45b59.getUsedItemHand();
      arg1_mb8f35075f6a45b59.maxCrossbowChargeDuration = CrossbowItem.getChargeDuration(arg0_mb8f35075f6a45b59.getUseItem(), arg0_mb8f35075f6a45b59);
      arg1_mb8f35075f6a45b59.ticksUsingItem = arg0_mb8f35075f6a45b59.getTicksUsingItem();
      arg1_mb8f35075f6a45b59.isUsingItem = arg0_mb8f35075f6a45b59.isUsingItem();
      arg1_mb8f35075f6a45b59.elytraRotX = arg0_mb8f35075f6a45b59.elytraAnimationState.getRotX(arg2_mb8f35075f6a45b59);
      arg1_mb8f35075f6a45b59.elytraRotY = arg0_mb8f35075f6a45b59.elytraAnimationState.getRotY(arg2_mb8f35075f6a45b59);
      arg1_mb8f35075f6a45b59.elytraRotZ = arg0_mb8f35075f6a45b59.elytraAnimationState.getRotZ(arg2_mb8f35075f6a45b59);
      arg1_mb8f35075f6a45b59.headEquipment = getEquipmentIfRenderable(arg0_mb8f35075f6a45b59, EquipmentSlot.HEAD);
      arg1_mb8f35075f6a45b59.chestEquipment = getEquipmentIfRenderable(arg0_mb8f35075f6a45b59, EquipmentSlot.CHEST);
      arg1_mb8f35075f6a45b59.legsEquipment = getEquipmentIfRenderable(arg0_mb8f35075f6a45b59, EquipmentSlot.LEGS);
      arg1_mb8f35075f6a45b59.feetEquipment = getEquipmentIfRenderable(arg0_mb8f35075f6a45b59, EquipmentSlot.FEET);
   }

   protected HumanoidModel.ArmPose getArmPose(T arg0_mbc389847edf70e7b, HumanoidArm arg1_mbc389847edf70e7b) {
      return HumanoidModel.ArmPose.EMPTY;
   }

   private static HumanoidArm getAttackArm(LivingEntity arg0_ma2c7a7eae69313d2) {
      HumanoidArm local1_1_ma2c7a7eae69313d2 = arg0_ma2c7a7eae69313d2.getMainArm();
      return arg0_ma2c7a7eae69313d2.swingingArm == InteractionHand.MAIN_HAND ? local1_1_ma2c7a7eae69313d2 : local1_1_ma2c7a7eae69313d2.getOpposite();
   }

   public HumanoidMobRenderer(EntityRendererProvider.Context arg0_m29bb9db91e53056e, M arg1_m29bb9db91e53056e, float arg2_m29bb9db91e53056e) {
      this(arg0_m29bb9db91e53056e, arg1_m29bb9db91e53056e, arg1_m29bb9db91e53056e, arg2_m29bb9db91e53056e);
   }

   public HumanoidMobRenderer(
      EntityRendererProvider.Context arg0_m9e99c1262cbdaac5, M arg1_m9e99c1262cbdaac5, M arg2_m9e99c1262cbdaac5, float arg3_m9e99c1262cbdaac5
   ) {
      this(arg0_m9e99c1262cbdaac5, arg1_m9e99c1262cbdaac5, arg2_m9e99c1262cbdaac5, arg3_m9e99c1262cbdaac5, CustomHeadLayer.Transforms.DEFAULT);
   }

   public void extractRenderState(T arg0_m6edb1a8c71de12f2, S arg1_m6edb1a8c71de12f2, float arg2_m6edb1a8c71de12f2) {
      super.extractRenderState(arg0_m6edb1a8c71de12f2, arg1_m6edb1a8c71de12f2, arg2_m6edb1a8c71de12f2);
      extractHumanoidRenderState(arg0_m6edb1a8c71de12f2, arg1_m6edb1a8c71de12f2, arg2_m6edb1a8c71de12f2, this.itemModelResolver);
      arg1_m6edb1a8c71de12f2.leftArmPose = this.getArmPose(arg0_m6edb1a8c71de12f2, HumanoidArm.LEFT);
      arg1_m6edb1a8c71de12f2.rightArmPose = this.getArmPose(arg0_m6edb1a8c71de12f2, HumanoidArm.RIGHT);
   }
}
