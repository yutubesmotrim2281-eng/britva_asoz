package net.minecraft.world.item;

import java.util.OptionalInt;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.phys.Vec3;

public interface ProjectileItem {
   Projectile asProjectile(Level var1, Position var2, ItemStack var3, Direction var4);

   default void shoot(
      Projectile arg0_mee04615bf8ceb07f,
      double arg1_mee04615bf8ceb07f,
      double arg2_mee04615bf8ceb07f,
      double arg3_mee04615bf8ceb07f,
      float arg4_mee04615bf8ceb07f,
      float arg5_mee04615bf8ceb07f
   ) {
      arg0_mee04615bf8ceb07f.shoot(arg1_mee04615bf8ceb07f, arg2_mee04615bf8ceb07f, arg3_mee04615bf8ceb07f, arg4_mee04615bf8ceb07f, arg5_mee04615bf8ceb07f);
   }

   default ProjectileItem.DispenseConfig createDispenseConfig() {
      return ProjectileItem.DispenseConfig.DEFAULT;
   }

   record DispenseConfig(ProjectileItem.PositionFunction positionFunction, float uncertainty, float power, OptionalInt overrideDispenseEvent) {
      public static final ProjectileItem.DispenseConfig DEFAULT = builder().build();

      public static ProjectileItem.DispenseConfig.Builder builder() {
         return new ProjectileItem.DispenseConfig.Builder();
      }

      public static class Builder {
         private ProjectileItem.PositionFunction positionFunction = (arg0_mf8159785053a92ff, arg1_mf8159785053a92ff) -> DispenserBlock.getDispensePosition(
            arg0_mf8159785053a92ff, 0.7, new Vec3(0.0, 0.1, 0.0)
         );
         private float uncertainty = 6.0F;
         private float power = 1.1F;
         private OptionalInt overrideDispenseEvent = OptionalInt.empty();

         public ProjectileItem.DispenseConfig.Builder uncertainty(float arg0_m8743dcce353f5dbd) {
            this.uncertainty = arg0_m8743dcce353f5dbd;
            return this;
         }

         public ProjectileItem.DispenseConfig.Builder positionFunction(ProjectileItem.PositionFunction arg0_m6bf3c74dc4c1f68d) {
            this.positionFunction = arg0_m6bf3c74dc4c1f68d;
            return this;
         }

         public ProjectileItem.DispenseConfig.Builder power(float arg0_me3fb712588942a7a) {
            this.power = arg0_me3fb712588942a7a;
            return this;
         }

         public ProjectileItem.DispenseConfig build() {
            return new ProjectileItem.DispenseConfig(this.positionFunction, this.uncertainty, this.power, this.overrideDispenseEvent);
         }

         public ProjectileItem.DispenseConfig.Builder overrideDispenseEvent(int arg0_m60e2863e91a3184e) {
            this.overrideDispenseEvent = OptionalInt.of(arg0_m60e2863e91a3184e);
            return this;
         }
      }
   }

   @FunctionalInterface
   interface PositionFunction {
      Position getDispensePosition(BlockSource var1, Direction var2);
   }
}
