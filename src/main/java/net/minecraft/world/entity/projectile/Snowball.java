package net.minecraft.world.entity.projectile;

import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

public class Snowball extends ThrowableItemProjectile {
   @Override
   public void handleEntityEvent(byte arg0_m85e8d6dd374a6fff) {
      if (arg0_m85e8d6dd374a6fff == 3) {
         ParticleOptions local2_1_m85e8d6dd374a6fff = this.getParticle();

         for (int local3_2_m85e8d6dd374a6fff = 0; local3_2_m85e8d6dd374a6fff < 8; local3_2_m85e8d6dd374a6fff++) {
            this.level().addParticle(local2_1_m85e8d6dd374a6fff, this.getX(), this.getY(), this.getZ(), 0.0, 0.0, 0.0);
         }
      }
   }

   public Snowball(EntityType<? extends Snowball> arg0_m6c63cb9527a4af85, Level arg1_m6c63cb9527a4af85) {
      super(arg0_m6c63cb9527a4af85, arg1_m6c63cb9527a4af85);
   }

   public Snowball(
      Level arg0_m2902223c2d302f30,
      double arg1_m2902223c2d302f30,
      double arg2_m2902223c2d302f30,
      double arg3_m2902223c2d302f30,
      ItemStack arg4_m2902223c2d302f30
   ) {
      super(EntityType.SNOWBALL, arg1_m2902223c2d302f30, arg2_m2902223c2d302f30, arg3_m2902223c2d302f30, arg0_m2902223c2d302f30, arg4_m2902223c2d302f30);
   }

   @Override
   protected void onHit(HitResult arg0_m712493cc5ca54052) {
      super.onHit(arg0_m712493cc5ca54052);
      if (!this.level().isClientSide) {
         this.level().broadcastEntityEvent(this, (byte)3);
         this.discard();
      }
   }

   public Snowball(Level arg0_m926eb835267f8406, LivingEntity arg1_m926eb835267f8406, ItemStack arg2_m926eb835267f8406) {
      super(EntityType.SNOWBALL, arg1_m926eb835267f8406, arg0_m926eb835267f8406, arg2_m926eb835267f8406);
   }

   @Override
   protected Item getDefaultItem() {
      return Items.SNOWBALL;
   }

   @Override
   protected void onHitEntity(EntityHitResult arg0_m5a2bc1d957e7c52e) {
      super.onHitEntity(arg0_m5a2bc1d957e7c52e);
      Entity local2_1_m5a2bc1d957e7c52e = arg0_m5a2bc1d957e7c52e.getEntity();
      int local3_4_m5a2bc1d957e7c52e = local2_1_m5a2bc1d957e7c52e instanceof Blaze ? 3 : 0;
      local2_1_m5a2bc1d957e7c52e.hurt(this.damageSources().thrown(this, this.getOwner()), local3_4_m5a2bc1d957e7c52e);
   }

   private ParticleOptions getParticle() {
      ItemStack local1_1_m9c1a554d27e63351 = this.getItem();
      return local1_1_m9c1a554d27e63351.isEmpty() ? ParticleTypes.ITEM_SNOWBALL : new ItemParticleOption(ParticleTypes.ITEM, local1_1_m9c1a554d27e63351);
   }
}
