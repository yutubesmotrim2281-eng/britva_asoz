package net.minecraft.world.entity.projectile;

import javax.annotation.Nullable;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

public class SpectralArrow extends AbstractArrow {
   private int duration = 200;

   @Override
   public void readAdditionalSaveData(CompoundTag arg0_mbea2bf8e450a7c23) {
      super.readAdditionalSaveData(arg0_mbea2bf8e450a7c23);
      if (arg0_mbea2bf8e450a7c23.contains("Duration")) {
         this.duration = arg0_mbea2bf8e450a7c23.getInt("Duration");
      }
   }

   public SpectralArrow(EntityType<? extends SpectralArrow> arg0_m564a0bfe30d5c1a5, Level arg1_m564a0bfe30d5c1a5) {
      super(arg0_m564a0bfe30d5c1a5, arg1_m564a0bfe30d5c1a5);
   }

   public SpectralArrow(
      Level arg0_m39fe4433e27b1739,
      double arg1_m39fe4433e27b1739,
      double arg2_m39fe4433e27b1739,
      double arg3_m39fe4433e27b1739,
      ItemStack arg4_m39fe4433e27b1739,
      @Nullable ItemStack arg5_m39fe4433e27b1739
   ) {
      super(
         EntityType.SPECTRAL_ARROW,
         arg1_m39fe4433e27b1739,
         arg2_m39fe4433e27b1739,
         arg3_m39fe4433e27b1739,
         arg0_m39fe4433e27b1739,
         arg4_m39fe4433e27b1739,
         arg5_m39fe4433e27b1739
      );
   }

   public SpectralArrow(
      Level arg0_maf88f367598a5f8b, LivingEntity arg1_maf88f367598a5f8b, ItemStack arg2_maf88f367598a5f8b, @Nullable ItemStack arg3_maf88f367598a5f8b
   ) {
      super(EntityType.SPECTRAL_ARROW, arg1_maf88f367598a5f8b, arg0_maf88f367598a5f8b, arg2_maf88f367598a5f8b, arg3_maf88f367598a5f8b);
   }

   @Override
   public void tick() {
      super.tick();
      if (this.level().isClientSide && !this.isInGround()) {
         this.level().addParticle(ParticleTypes.INSTANT_EFFECT, this.getX(), this.getY(), this.getZ(), 0.0, 0.0, 0.0);
      }
   }

   @Override
   protected void doPostHurtEffects(LivingEntity arg0_m561501726c5b8e8c) {
      super.doPostHurtEffects(arg0_m561501726c5b8e8c);
      MobEffectInstance local2_1_m561501726c5b8e8c = new MobEffectInstance(MobEffects.GLOWING, this.duration, 0);
      arg0_m561501726c5b8e8c.addEffect(local2_1_m561501726c5b8e8c, this.getEffectSource());
   }

   @Override
   public void addAdditionalSaveData(CompoundTag arg0_mee4e747419b87d68) {
      super.addAdditionalSaveData(arg0_mee4e747419b87d68);
      arg0_mee4e747419b87d68.putInt("Duration", this.duration);
   }

   @Override
   protected ItemStack getDefaultPickupItem() {
      return new ItemStack(Items.SPECTRAL_ARROW);
   }
}
