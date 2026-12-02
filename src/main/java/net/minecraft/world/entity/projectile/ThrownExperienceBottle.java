package net.minecraft.world.entity.projectile;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;

public class ThrownExperienceBottle extends ThrowableItemProjectile {
   @Override
   protected double getDefaultGravity() {
      return 0.07;
   }

   public ThrownExperienceBottle(EntityType<? extends ThrownExperienceBottle> arg0_mbbe6f215c75ca066, Level arg1_mbbe6f215c75ca066) {
      super(arg0_mbbe6f215c75ca066, arg1_mbbe6f215c75ca066);
   }

   public ThrownExperienceBottle(
      Level arg0_mf3237d54c5ac38ba,
      double arg1_mf3237d54c5ac38ba,
      double arg2_mf3237d54c5ac38ba,
      double arg3_mf3237d54c5ac38ba,
      ItemStack arg4_mf3237d54c5ac38ba
   ) {
      super(
         EntityType.EXPERIENCE_BOTTLE, arg1_mf3237d54c5ac38ba, arg2_mf3237d54c5ac38ba, arg3_mf3237d54c5ac38ba, arg0_mf3237d54c5ac38ba, arg4_mf3237d54c5ac38ba
      );
   }

   @Override
   protected Item getDefaultItem() {
      return Items.EXPERIENCE_BOTTLE;
   }

   public ThrownExperienceBottle(Level arg0_m19029593fb382165, LivingEntity arg1_m19029593fb382165, ItemStack arg2_m19029593fb382165) {
      super(EntityType.EXPERIENCE_BOTTLE, arg1_m19029593fb382165, arg0_m19029593fb382165, arg2_m19029593fb382165);
   }

   @Override
   protected void onHit(HitResult arg0_m6c94da4edc14ab16) {
      super.onHit(arg0_m6c94da4edc14ab16);
      if (this.level() instanceof ServerLevel) {
         this.level().levelEvent(2002, this.blockPosition(), -13083194);
         int local2_1_m6c94da4edc14ab16 = 3 + this.level().random.nextInt(5) + this.level().random.nextInt(5);
         ExperienceOrb.award((ServerLevel)this.level(), this.position(), local2_1_m6c94da4edc14ab16);
         this.discard();
      }
   }
}
