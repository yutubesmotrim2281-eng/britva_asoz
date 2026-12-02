package net.minecraft.world.entity.projectile;

import it.unimi.dsi.fastutil.doubles.DoubleDoubleImmutablePair;
import java.util.List;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractCandleBlock;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

public class ThrownPotion extends ThrowableItemProjectile {
   public static final double SPLASH_RANGE = 4.0;
   private static final double SPLASH_RANGE_SQ = 16.0;
   public static final Predicate<LivingEntity> WATER_SENSITIVE_OR_ON_FIRE = arg0_m2ac0d650b37d2a3d -> arg0_m2ac0d650b37d2a3d.isSensitiveToWater()
      || arg0_m2ac0d650b37d2a3d.isOnFire();

   @Override
   protected double getDefaultGravity() {
      return 0.05;
   }

   @Override
   protected void onHit(HitResult arg0_m52c69f3af58b997d) {
      super.onHit(arg0_m52c69f3af58b997d);
      if (this.level() instanceof ServerLevel local2_1_m52c69f3af58b997d) {
         ItemStack local3_2_m52c69f3af58b997d = this.getItem();
         PotionContents local4_3_m52c69f3af58b997d = local3_2_m52c69f3af58b997d.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
         if (local4_3_m52c69f3af58b997d.is(Potions.WATER)) {
            this.applyWater(local2_1_m52c69f3af58b997d);
         } else if (local4_3_m52c69f3af58b997d.hasEffects()) {
            if (this.isLingering()) {
               this.makeAreaOfEffectCloud(local4_3_m52c69f3af58b997d);
            } else {
               this.applySplash(
                  local2_1_m52c69f3af58b997d,
                  local4_3_m52c69f3af58b997d.getAllEffects(),
                  arg0_m52c69f3af58b997d.getType() == HitResult.Type.ENTITY ? ((EntityHitResult)arg0_m52c69f3af58b997d).getEntity() : null
               );
            }
         }

         int local5_11_m52c69f3af58b997d = local4_3_m52c69f3af58b997d.potion().isPresent()
               && local4_3_m52c69f3af58b997d.potion().get().value().hasInstantEffects()
            ? 2007
            : 2002;
         local2_1_m52c69f3af58b997d.levelEvent(local5_11_m52c69f3af58b997d, this.blockPosition(), local4_3_m52c69f3af58b997d.getColor());
         this.discard();
      }
   }

   public ThrownPotion(Level arg0_m0d0b180ff11cee99, LivingEntity arg1_m0d0b180ff11cee99, ItemStack arg2_m0d0b180ff11cee99) {
      super(EntityType.POTION, arg1_m0d0b180ff11cee99, arg0_m0d0b180ff11cee99, arg2_m0d0b180ff11cee99);
   }

   @Override
   protected Item getDefaultItem() {
      return Items.SPLASH_POTION;
   }

   public ThrownPotion(
      Level arg0_mcceccfb83c818a45,
      double arg1_mcceccfb83c818a45,
      double arg2_mcceccfb83c818a45,
      double arg3_mcceccfb83c818a45,
      ItemStack arg4_mcceccfb83c818a45
   ) {
      super(EntityType.POTION, arg1_mcceccfb83c818a45, arg2_mcceccfb83c818a45, arg3_mcceccfb83c818a45, arg0_mcceccfb83c818a45, arg4_mcceccfb83c818a45);
   }

   private void applySplash(ServerLevel arg0_m9435027db012e086, Iterable<MobEffectInstance> arg1_m9435027db012e086, @Nullable Entity arg2_m9435027db012e086) {
      AABB local4_1_m9435027db012e086 = this.getBoundingBox().inflate(4.0, 2.0, 4.0);
      List<LivingEntity> local5_2_m9435027db012e086 = arg0_m9435027db012e086.getEntitiesOfClass(LivingEntity.class, local4_1_m9435027db012e086);
      if (!local5_2_m9435027db012e086.isEmpty()) {
         Entity local6_3_m9435027db012e086 = this.getEffectSource();

         for (LivingEntity local8_5_m9435027db012e086 : local5_2_m9435027db012e086) {
            if (local8_5_m9435027db012e086.isAffectedByPotions()) {
               double local9_6_m9435027db012e086 = this.distanceToSqr(local8_5_m9435027db012e086);
               if (local9_6_m9435027db012e086 < 16.0) {
                  double local11_7_m9435027db012e086;
                  if (local8_5_m9435027db012e086 == arg2_m9435027db012e086) {
                     local11_7_m9435027db012e086 = 1.0;
                  } else {
                     local11_7_m9435027db012e086 = 1.0 - Math.sqrt(local9_6_m9435027db012e086) / 4.0;
                  }

                  for (MobEffectInstance local14_11_m9435027db012e086 : arg1_m9435027db012e086) {
                     Holder<MobEffect> local15_12_m9435027db012e086 = local14_11_m9435027db012e086.getEffect();
                     if (local15_12_m9435027db012e086.value().isInstantenous()) {
                        local15_12_m9435027db012e086.value()
                           .applyInstantenousEffect(
                              arg0_m9435027db012e086,
                              this,
                              this.getOwner(),
                              local8_5_m9435027db012e086,
                              local14_11_m9435027db012e086.getAmplifier(),
                              local11_7_m9435027db012e086
                           );
                     } else {
                        int local16_14_m9435027db012e086 = local14_11_m9435027db012e086.mapDuration(
                           arg1_m3875095f8bd3ee2d -> (int)(local11_7_m9435027db012e086 * arg1_m3875095f8bd3ee2d + 0.5)
                        );
                        MobEffectInstance local17_15_m9435027db012e086 = new MobEffectInstance(
                           local15_12_m9435027db012e086,
                           local16_14_m9435027db012e086,
                           local14_11_m9435027db012e086.getAmplifier(),
                           local14_11_m9435027db012e086.isAmbient(),
                           local14_11_m9435027db012e086.isVisible()
                        );
                        if (!local17_15_m9435027db012e086.endsWithin(20)) {
                           local8_5_m9435027db012e086.addEffect(local17_15_m9435027db012e086, local6_3_m9435027db012e086);
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private boolean isLingering() {
      return this.getItem().is(Items.LINGERING_POTION);
   }

   public ThrownPotion(EntityType<? extends ThrownPotion> arg0_m6d31cc9fee4cfe6b, Level arg1_m6d31cc9fee4cfe6b) {
      super(arg0_m6d31cc9fee4cfe6b, arg1_m6d31cc9fee4cfe6b);
   }

   @Override
   protected void onHitBlock(BlockHitResult arg0_mf1bd0306d7e2a5fd) {
      super.onHitBlock(arg0_mf1bd0306d7e2a5fd);
      if (!this.level().isClientSide) {
         ItemStack local2_1_mf1bd0306d7e2a5fd = this.getItem();
         Direction local3_2_mf1bd0306d7e2a5fd = arg0_mf1bd0306d7e2a5fd.getDirection();
         BlockPos local4_3_mf1bd0306d7e2a5fd = arg0_mf1bd0306d7e2a5fd.getBlockPos();
         BlockPos local5_4_mf1bd0306d7e2a5fd = local4_3_mf1bd0306d7e2a5fd.relative(local3_2_mf1bd0306d7e2a5fd);
         PotionContents local6_5_mf1bd0306d7e2a5fd = local2_1_mf1bd0306d7e2a5fd.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
         if (local6_5_mf1bd0306d7e2a5fd.is(Potions.WATER)) {
            this.dowseFire(local5_4_mf1bd0306d7e2a5fd);
            this.dowseFire(local5_4_mf1bd0306d7e2a5fd.relative(local3_2_mf1bd0306d7e2a5fd.getOpposite()));

            for (Direction local8_7_mf1bd0306d7e2a5fd : Direction.Plane.HORIZONTAL) {
               this.dowseFire(local5_4_mf1bd0306d7e2a5fd.relative(local8_7_mf1bd0306d7e2a5fd));
            }
         }
      }
   }

   private void dowseFire(BlockPos arg0_mc889cc86c7931fa4) {
      BlockState local2_1_mc889cc86c7931fa4 = this.level().getBlockState(arg0_mc889cc86c7931fa4);
      if (local2_1_mc889cc86c7931fa4.is(BlockTags.FIRE)) {
         this.level().destroyBlock(arg0_mc889cc86c7931fa4, false, this);
      } else if (AbstractCandleBlock.isLit(local2_1_mc889cc86c7931fa4)) {
         AbstractCandleBlock.extinguish(null, local2_1_mc889cc86c7931fa4, this.level(), arg0_mc889cc86c7931fa4);
      } else if (CampfireBlock.isLitCampfire(local2_1_mc889cc86c7931fa4)) {
         this.level().levelEvent(null, 1009, arg0_mc889cc86c7931fa4, 0);
         CampfireBlock.dowse(this.getOwner(), this.level(), arg0_mc889cc86c7931fa4, local2_1_mc889cc86c7931fa4);
         this.level().setBlockAndUpdate(arg0_mc889cc86c7931fa4, local2_1_mc889cc86c7931fa4.setValue(CampfireBlock.LIT, false));
      }
   }

   private void applyWater(ServerLevel arg0_md30821350a4d4e17) {
      AABB local2_1_md30821350a4d4e17 = this.getBoundingBox().inflate(4.0, 2.0, 4.0);

      for (LivingEntity local4_3_md30821350a4d4e17 : this.level()
         .getEntitiesOfClass(LivingEntity.class, local2_1_md30821350a4d4e17, WATER_SENSITIVE_OR_ON_FIRE)) {
         double local5_4_md30821350a4d4e17 = this.distanceToSqr(local4_3_md30821350a4d4e17);
         if (local5_4_md30821350a4d4e17 < 16.0) {
            if (local4_3_md30821350a4d4e17.isSensitiveToWater()) {
               local4_3_md30821350a4d4e17.hurtServer(arg0_md30821350a4d4e17, this.damageSources().indirectMagic(this, this.getOwner()), 1.0F);
            }

            if (local4_3_md30821350a4d4e17.isOnFire() && local4_3_md30821350a4d4e17.isAlive()) {
               local4_3_md30821350a4d4e17.extinguishFire();
            }
         }
      }

      for (Axolotl local4_9_md30821350a4d4e17 : this.level().getEntitiesOfClass(Axolotl.class, local2_1_md30821350a4d4e17)) {
         local4_9_md30821350a4d4e17.rehydrate();
      }
   }

   private void makeAreaOfEffectCloud(PotionContents arg0_m1f5e093a38fcddf3) {
      AreaEffectCloud local2_1_m1f5e093a38fcddf3 = new AreaEffectCloud(this.level(), this.getX(), this.getY(), this.getZ());
      if (this.getOwner() instanceof LivingEntity local3_2_m1f5e093a38fcddf3) {
         local2_1_m1f5e093a38fcddf3.setOwner(local3_2_m1f5e093a38fcddf3);
      }

      local2_1_m1f5e093a38fcddf3.setRadius(3.0F);
      local2_1_m1f5e093a38fcddf3.setRadiusOnUse(-0.5F);
      local2_1_m1f5e093a38fcddf3.setWaitTime(10);
      local2_1_m1f5e093a38fcddf3.setRadiusPerTick(-local2_1_m1f5e093a38fcddf3.getRadius() / local2_1_m1f5e093a38fcddf3.getDuration());
      local2_1_m1f5e093a38fcddf3.setPotionContents(arg0_m1f5e093a38fcddf3);
      this.level().addFreshEntity(local2_1_m1f5e093a38fcddf3);
   }

   @Override
   public DoubleDoubleImmutablePair calculateHorizontalHurtKnockbackDirection(LivingEntity arg0_mca37ea08632a2cff, DamageSource arg1_mca37ea08632a2cff) {
      double local3_1_mca37ea08632a2cff = arg0_mca37ea08632a2cff.position().x - this.position().x;
      double local5_2_mca37ea08632a2cff = arg0_mca37ea08632a2cff.position().z - this.position().z;
      return DoubleDoubleImmutablePair.of(local3_1_mca37ea08632a2cff, local5_2_mca37ea08632a2cff);
   }
}
