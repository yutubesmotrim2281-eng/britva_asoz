package net.minecraft.world.phys;

import net.minecraft.world.entity.Entity;

public abstract class HitResult {
   protected final Vec3 location;

   public double distanceTo(Entity arg0_m69f172bc155fabd9) {
      double local2_1_m69f172bc155fabd9 = this.location.x - arg0_m69f172bc155fabd9.getX();
      double local4_2_m69f172bc155fabd9 = this.location.y - arg0_m69f172bc155fabd9.getY();
      double local6_3_m69f172bc155fabd9 = this.location.z - arg0_m69f172bc155fabd9.getZ();
      return local2_1_m69f172bc155fabd9 * local2_1_m69f172bc155fabd9
         + local4_2_m69f172bc155fabd9 * local4_2_m69f172bc155fabd9
         + local6_3_m69f172bc155fabd9 * local6_3_m69f172bc155fabd9;
   }

   protected HitResult(Vec3 arg0_ma9644b211e5eda83) {
      this.location = arg0_ma9644b211e5eda83;
   }

   public abstract HitResult.Type getType();

   public Vec3 getLocation() {
      return this.location;
   }

   public enum Type {
      MISS,
      BLOCK,
      ENTITY;
   }
}
