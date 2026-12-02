package net.minecraft.world.entity.projectile.windcharge;

import java.util.Optional;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.core.Vec3i;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractHurtingProjectile;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.SimpleExplosionDamageCalculator;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public abstract class AbstractWindCharge extends AbstractHurtingProjectile implements ItemSupplier {
   public static final ExplosionDamageCalculator EXPLOSION_DAMAGE_CALCULATOR = new SimpleExplosionDamageCalculator(
      true, false, Optional.empty(), BuiltInRegistries.BLOCK.get(BlockTags.BLOCKS_WIND_CHARGE_EXPLOSIONS).map(Function.identity())
   );
   public static final double JUMP_SCALE = 0.25;

   @Override
   protected void onHitBlock(BlockHitResult arg0_m884b31e575554c9f) {
      super.onHitBlock(arg0_m884b31e575554c9f);
      if (!this.level().isClientSide) {
         Vec3i local2_1_m884b31e575554c9f = arg0_m884b31e575554c9f.getDirection().getUnitVec3i();
         Vec3 local3_2_m884b31e575554c9f = Vec3.atLowerCornerOf(local2_1_m884b31e575554c9f).multiply(0.25, 0.25, 0.25);
         Vec3 local4_3_m884b31e575554c9f = arg0_m884b31e575554c9f.getLocation().add(local3_2_m884b31e575554c9f);
         this.explode(local4_3_m884b31e575554c9f);
         this.discard();
      }
   }

   @Override
   protected float getInertia() {
      return 1.0F;
   }

   @Override
   public ItemStack getItem() {
      return ItemStack.EMPTY;
   }

   @Override
   protected boolean shouldBurn() {
      return false;
   }

   @Nullable
   @Override
   protected ParticleOptions getTrailParticle() {
      return null;
   }

   @Override
   protected boolean canHitEntity(Entity arg0_m97602fad1de29f4c) {
      if (arg0_m97602fad1de29f4c instanceof AbstractWindCharge) {
         return false;
      } else {
         return arg0_m97602fad1de29f4c.getType() == EntityType.END_CRYSTAL ? false : super.canHitEntity(arg0_m97602fad1de29f4c);
      }
   }

   @Override
   protected void onHit(HitResult arg0_mf3b05963c8cbac4d) {
      super.onHit(arg0_mf3b05963c8cbac4d);
      if (!this.level().isClientSide) {
         this.discard();
      }
   }

   @Override
   public boolean canCollideWith(Entity arg0_m0ec97c358100dd93) {
      return arg0_m0ec97c358100dd93 instanceof AbstractWindCharge ? false : super.canCollideWith(arg0_m0ec97c358100dd93);
   }

   public AbstractWindCharge(
      EntityType<? extends AbstractWindCharge> arg0_m03bd58324ee19b66,
      Level arg1_m03bd58324ee19b66,
      Entity arg2_m03bd58324ee19b66,
      double arg3_m03bd58324ee19b66,
      double arg4_m03bd58324ee19b66,
      double arg5_m03bd58324ee19b66
   ) {
      super(arg0_m03bd58324ee19b66, arg3_m03bd58324ee19b66, arg4_m03bd58324ee19b66, arg5_m03bd58324ee19b66, arg1_m03bd58324ee19b66);
      this.setOwner(arg2_m03bd58324ee19b66);
      this.accelerationPower = 0.0;
   }

   @Override
   protected void onHitEntity(EntityHitResult arg0_md411a8f93a57961a) {
      super.onHitEntity(arg0_md411a8f93a57961a);
      if (this.level() instanceof ServerLevel local2_1_md411a8f93a57961a) {
         LivingEntity local3_5_md411a8f93a57961a = this.getOwner() instanceof LivingEntity local4_2_md411a8f93a57961a ? local4_2_md411a8f93a57961a : null;
         Entity local4_6_md411a8f93a57961a = arg0_md411a8f93a57961a.getEntity();
         if (local3_5_md411a8f93a57961a != null) {
            local3_5_md411a8f93a57961a.setLastHurtMob(local4_6_md411a8f93a57961a);
         }

         DamageSource local5_8_md411a8f93a57961a = this.damageSources().windCharge(this, local3_5_md411a8f93a57961a);
         if (local4_6_md411a8f93a57961a.hurtServer(local2_1_md411a8f93a57961a, local5_8_md411a8f93a57961a, 1.0F)
            && local4_6_md411a8f93a57961a instanceof LivingEntity local6_9_md411a8f93a57961a) {
            EnchantmentHelper.doPostAttackEffects(local2_1_md411a8f93a57961a, local6_9_md411a8f93a57961a, local5_8_md411a8f93a57961a);
         }

         this.explode(this.position());
      }
   }

   public AbstractWindCharge(EntityType<? extends AbstractWindCharge> arg0_mb5d4b8928166a9e3, Level arg1_mb5d4b8928166a9e3) {
      super(arg0_mb5d4b8928166a9e3, arg1_mb5d4b8928166a9e3);
      this.accelerationPower = 0.0;
   }

   AbstractWindCharge(
      EntityType<? extends AbstractWindCharge> arg0_mbeebcd4b4624c3d6,
      double arg1_mbeebcd4b4624c3d6,
      double arg2_mbeebcd4b4624c3d6,
      double arg3_mbeebcd4b4624c3d6,
      Vec3 arg4_mbeebcd4b4624c3d6,
      Level arg5_mbeebcd4b4624c3d6
   ) {
      super(arg0_mbeebcd4b4624c3d6, arg1_mbeebcd4b4624c3d6, arg2_mbeebcd4b4624c3d6, arg3_mbeebcd4b4624c3d6, arg4_mbeebcd4b4624c3d6, arg5_mbeebcd4b4624c3d6);
      this.accelerationPower = 0.0;
   }

   @Override
   public void tick() {
      if (!this.level().isClientSide && this.getBlockY() > this.level().getMaxY() + 30) {
         this.explode(this.position());
         this.discard();
      } else {
         super.tick();
      }
   }

   @Override
   protected AABB makeBoundingBox(Vec3 arg0_m1c2028044e20f4b0) {
      float local2_1_m1c2028044e20f4b0 = this.getType().getDimensions().width() / 2.0F;
      float local3_2_m1c2028044e20f4b0 = this.getType().getDimensions().height();
      float local4_3_m1c2028044e20f4b0 = 0.15F;
      return new AABB(
         arg0_m1c2028044e20f4b0.x - local2_1_m1c2028044e20f4b0,
         arg0_m1c2028044e20f4b0.y - 0.15F,
         arg0_m1c2028044e20f4b0.z - local2_1_m1c2028044e20f4b0,
         arg0_m1c2028044e20f4b0.x + local2_1_m1c2028044e20f4b0,
         arg0_m1c2028044e20f4b0.y - 0.15F + local3_2_m1c2028044e20f4b0,
         arg0_m1c2028044e20f4b0.z + local2_1_m1c2028044e20f4b0
      );
   }

   protected abstract void explode(Vec3 var1);

   @Override
   protected float getLiquidInertia() {
      return this.getInertia();
   }

   @Override
   public void push(double arg0_m90b326b674b128d8, double arg1_m90b326b674b128d8, double arg2_m90b326b674b128d8) {
   }
}
