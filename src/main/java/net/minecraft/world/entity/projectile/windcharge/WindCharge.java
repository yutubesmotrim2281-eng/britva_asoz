package net.minecraft.world.entity.projectile.windcharge;

import java.util.Optional;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileDeflection;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.SimpleExplosionDamageCalculator;
import net.minecraft.world.phys.Vec3;

public class WindCharge extends AbstractWindCharge {
   private static final ExplosionDamageCalculator EXPLOSION_DAMAGE_CALCULATOR = new SimpleExplosionDamageCalculator(
      true, false, Optional.of(1.22F), BuiltInRegistries.BLOCK.get(BlockTags.BLOCKS_WIND_CHARGE_EXPLOSIONS).map(Function.identity())
   );
   private static final float RADIUS = 1.2F;
   private static final float MIN_CAMERA_DISTANCE_SQUARED = Mth.square(3.5F);
   private int noDeflectTicks = 5;

   @Override
   public boolean deflect(
      ProjectileDeflection arg0_m041d6e20d43de03d,
      @Nullable Entity arg1_m041d6e20d43de03d,
      @Nullable Entity arg2_m041d6e20d43de03d,
      boolean arg3_m041d6e20d43de03d
   ) {
      return this.noDeflectTicks > 0 ? false : super.deflect(arg0_m041d6e20d43de03d, arg1_m041d6e20d43de03d, arg2_m041d6e20d43de03d, arg3_m041d6e20d43de03d);
   }

   public WindCharge(
      Level arg0_m2f4673539c76be5f, double arg1_m2f4673539c76be5f, double arg2_m2f4673539c76be5f, double arg3_m2f4673539c76be5f, Vec3 arg4_m2f4673539c76be5f
   ) {
      super(EntityType.WIND_CHARGE, arg1_m2f4673539c76be5f, arg2_m2f4673539c76be5f, arg3_m2f4673539c76be5f, arg4_m2f4673539c76be5f, arg0_m2f4673539c76be5f);
   }

   public WindCharge(EntityType<? extends AbstractWindCharge> arg0_m1fe7e0d2bac3b69c, Level arg1_m1fe7e0d2bac3b69c) {
      super(arg0_m1fe7e0d2bac3b69c, arg1_m1fe7e0d2bac3b69c);
   }

   @Override
   public void tick() {
      super.tick();
      if (this.noDeflectTicks > 0) {
         this.noDeflectTicks--;
      }
   }

   @Override
   public boolean shouldRenderAtSqrDistance(double arg0_m75a2891e07c84e17) {
      return this.tickCount < 2 && arg0_m75a2891e07c84e17 < MIN_CAMERA_DISTANCE_SQUARED ? false : super.shouldRenderAtSqrDistance(arg0_m75a2891e07c84e17);
   }

   public WindCharge(
      Player arg0_m295a2683bfa6fdb9, Level arg1_m295a2683bfa6fdb9, double arg2_m295a2683bfa6fdb9, double arg3_m295a2683bfa6fdb9, double arg4_m295a2683bfa6fdb9
   ) {
      super(EntityType.WIND_CHARGE, arg1_m295a2683bfa6fdb9, arg0_m295a2683bfa6fdb9, arg2_m295a2683bfa6fdb9, arg3_m295a2683bfa6fdb9, arg4_m295a2683bfa6fdb9);
   }

   @Override
   protected void explode(Vec3 arg0_me97a941d1be9b71d) {
      this.level()
         .explode(
            this,
            null,
            EXPLOSION_DAMAGE_CALCULATOR,
            arg0_me97a941d1be9b71d.x(),
            arg0_me97a941d1be9b71d.y(),
            arg0_me97a941d1be9b71d.z(),
            1.2F,
            false,
            Level.ExplosionInteraction.TRIGGER,
            ParticleTypes.GUST_EMITTER_SMALL,
            ParticleTypes.GUST_EMITTER_LARGE,
            SoundEvents.WIND_CHARGE_BURST
         );
   }
}
