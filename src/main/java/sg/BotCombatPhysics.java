package sg;

import java.util.Random;

public final class BotCombatPhysics {
   public static final int Бм = 20;
   public static final int БШ = 10;
   public static final double Я = 0.4;
   public static final double O = 0.5;
   public static final double ф = 0.4;
   public static final float Ьб = 0.9F;
   public static final float ЬГ = 12.5F;
   public static final int Бд = 3600;
   public static final int intValue = 2;
   public static final float ЬЕ = 1.5F;
   public static final double ы = 4.5;
   public static final sg.BotCombatPhysics.Hit NO_HIT = new sg.BotCombatPhysics.Hit(0.0F, false);
   public static final double ь = 1.5;
   public static final double 必 = 0.99;
   public static final double doubleValue = 0.03;
   public static final double с = 53.0;
   private static final float BASE_CHARGE_DAMAGE_SCALE = 0.2F;
   private static final float CHARGE_DAMAGE_SCALE_RANGE = 0.8F;
   private static final float FULL_CHARGE_THRESHOLD = 0.9F;
   private static final float CHARGE_TICK_OFFSET = 0.5F;
   private static final float CHARGE_TICK_DIVISOR = 12.5F;
   private static final float CRITICAL_DAMAGE_MULTIPLIER = 1.5F;
   private static final double ATTACK_RETRY_REACH_SCALE = 0.8;
   private static final double SWEEP_SPEED_MULTIPLIER = 2.5;
   private static final double MIN_KNOCKBACK_DIRECTION_LENGTH_SQUARED = 1.0E-5;
   private static final double KNOCKBACK_X_DAMPING_DIVISOR = 2.0;
   private static final double MAX_GROUND_KNOCKBACK_Y = 0.4;
   private static final double KNOCKBACK_Y_DAMPING_DIVISOR = 2.0;
   private static final double KNOCKBACK_Z_DAMPING_DIVISOR = 2.0;
   private static final double SPRINT_MOMENTUM_X_SCALE = 0.6;
   private static final double SPRINT_MOMENTUM_Z_SCALE = 0.6;
   private static final double TOSS_INITIAL_HORIZONTAL_SPEED = 1.5;
   private static final double TOSS_INITIAL_VERTICAL_SPEED = 1.5;
   private static final double TOSS_HORIZONTAL_DRAG = 0.99;
   private static final double TOSS_GRAVITY = 0.03;
   private static final double TOSS_VERTICAL_DRAG = 0.99;
   private static final double MIN_TOSS_ANGLE_DEGREES = -35.0;
   private static final double TOSS_ANGLE_STEP_DEGREES = 0.25;

   public static sg.BotCombatPhysics.Split splitAbsorption(float damage, float absorption) {
      if (!(damage > 0.0F)) {
         return new sg.BotCombatPhysics.Split(0.0F, absorption);
      }

      float healthDamage = Math.max(damage - absorption, 0.0F);
      float absorbedDamage = damage - healthDamage;
      return new sg.BotCombatPhysics.Split(healthDamage, Math.max(0.0F, absorption - absorbedDamage));
   }

   public static float attackDamage(float baseDamage, float charge, float weaponScale, boolean critical) {
      float scaledDamage = baseDamage * chargeDamageScale(charge) * weaponScale;
      return critical ? scaledDamage * CRITICAL_DAMAGE_MULTIPLIER : scaledDamage;
   }

   private static float clamp01(float value) {
      if (Float.isNaN(value)) {
         return 0.0F;
      } else {
         return value < 0.0F ? 0.0F : (value > 1.0F ? 1.0F : value);
      }
   }

   public static double[] projectMovementOffNormal(
      double forward, double strafe, float yaw, double normalX, double normalZ
   ) {
      double[] worldMovement = toWorldMovement(forward, strafe, yaw);
      double normalProjection = worldMovement[0] * normalX + worldMovement[1] * normalZ;
      return normalProjection >= 0.0
         ? new double[]{forward, strafe}
         : toLocalMovement(
            worldMovement[0] - normalProjection * normalX,
            worldMovement[1] - normalProjection * normalZ,
            yaw
         );
   }

   public static int consecutiveTicks(int ticks, boolean condition) {
      return condition ? Math.min(ticks + 1, 20) : 0;
   }

   public static sg.BotCombatPhysics.Toss chooseToss(double requiredRange, double targetHeight, double maxPeak) {
      sg.BotCombatPhysics.Toss firstReachingToss = null;
      sg.BotCombatPhysics.Toss longestToss = null;

      for (int angleIndex = 0; angleIndex <= 320; angleIndex++) {
         double angleDegrees = MIN_TOSS_ANGLE_DEGREES + angleIndex * TOSS_ANGLE_STEP_DEGREES;
         sg.BotCombatPhysics.Toss toss = simulateToss(angleDegrees, targetHeight);
         if (!(toss.peak() > maxPeak)) {
            if (longestToss == null || toss.range() > longestToss.range()) {
               longestToss = toss;
            }

            if (firstReachingToss == null && toss.range() >= requiredRange) {
               firstReachingToss = toss;
            }
         }
      }

      if (firstReachingToss != null) {
         return firstReachingToss;
      } else {
         return longestToss != null ? longestToss : simulateToss(0.0, targetHeight);
      }
   }

   public static double[] dampSprintMomentum(double velocityX, double velocityY, double velocityZ) {
      return new double[]{velocityX * SPRINT_MOMENTUM_X_SCALE, velocityY, velocityZ * SPRINT_MOMENTUM_Z_SCALE};
   }

   public static sg.BotCombatPhysics.Blow classifyBlow(
      float charge, boolean critical, boolean sweep, boolean landed
   ) {
      if (!landed) {
         return sg.BotCombatPhysics.Blow.NODAMAGE;
      } else if (critical) {
         return sg.BotCombatPhysics.Blow.CRIT;
      } else if (sweep) {
         return sg.BotCombatPhysics.Blow.SWEEP;
      } else {
         return isFullyCharged(charge) ? sg.BotCombatPhysics.Blow.STRONG : sg.BotCombatPhysics.Blow.WEAK;
      }
   }

   public static boolean reactionAttackReady(int cooldown, int inRangeTicks, int reactionTicks) {
      return cooldown <= 0 && inRangeTicks >= reactionTicks + 2;
   }

   private static double clamp01(double value) {
      if (Double.isNaN(value)) {
         return 0.0;
      } else {
         return value < 0.0 ? 0.0 : (value > 1.0 ? 1.0 : value);
      }
   }

   public static float attackCharge(int ticks) {
      return clamp01((ticks + CHARGE_TICK_OFFSET) / CHARGE_TICK_DIVISOR);
   }

   public static float hurtDirection(double deltaX, double deltaZ, float yaw) {
      return (float)(Math.toDegrees(Math.atan2(deltaZ, deltaX)) - yaw);
   }

   private BotCombatPhysics() {
   }

   public static double[] normalizeMovement(double forward, double strafe) {
      double lengthSquared = forward * forward + strafe * strafe;
      if (!(lengthSquared > 1.0)) {
         return new double[]{forward, strafe};
      }

      double length = Math.sqrt(lengthSquared);
      return new double[]{forward / length, strafe / length};
   }

   public static boolean isSprintKnockback(float charge, boolean sprinting) {
      return sprinting && isFullyCharged(charge);
   }

   public static double[] horizontalDelta(double fromX, double fromZ, double toX, double toZ) {
      return new double[]{toX - fromX, toZ - fromZ};
   }

   public static double[] knockback(
      double velocityX,
      double velocityY,
      double velocityZ,
      boolean onGround,
      double strength,
      double resistance,
      double deltaX,
      double deltaZ
   ) {
      strength *= 1.0 - clamp01(resistance);
      if (!(strength > 0.0)) {
         return new double[]{velocityX, velocityY, velocityZ};
      }

      double directionLengthSquared = deltaX * deltaX + deltaZ * deltaZ;
      if (directionLengthSquared < MIN_KNOCKBACK_DIRECTION_LENGTH_SQUARED) {
         deltaX = 1.0;
         deltaZ = 0.0;
         directionLengthSquared = 1.0;
      }

      double directionLength = Math.sqrt(directionLengthSquared);
      double knockbackX = deltaX / directionLength * strength;
      double knockbackZ = deltaZ / directionLength * strength;
      return new double[]{
         velocityX / KNOCKBACK_X_DAMPING_DIVISOR - knockbackX,
         onGround ? Math.min(MAX_GROUND_KNOCKBACK_Y, velocityY / KNOCKBACK_Y_DAMPING_DIVISOR + strength) : velocityY,
         velocityZ / KNOCKBACK_Z_DAMPING_DIVISOR - knockbackZ
      };
   }

   public static boolean isSweepHit(
      float charge,
      boolean critical,
      boolean sprintKnockback,
      boolean onGround,
      double horizontalSpeedSquared,
      double movementSpeed,
      boolean sword
   ) {
      if (isFullyCharged(charge) && !critical && !sprintKnockback && onGround && sword) {
         double maximumSweepSpeed = movementSpeed * SWEEP_SPEED_MULTIPLIER;
         return horizontalSpeedSquared < maximumSweepSpeed * maximumSweepSpeed;
      } else {
         return false;
      }
   }

   public static double[] toWorldMovement(double forward, double strafe, float yaw) {
      double yawRadians = Math.toRadians(yaw);
      double yawSine = Math.sin(yawRadians);
      double yawCosine = Math.cos(yawRadians);
      return new double[]{
         strafe * yawCosine - forward * yawSine,
         forward * yawCosine + strafe * yawSine
      };
   }

   public static double[] knockbackDirection(float yaw) {
      double yawRadians = Math.toRadians(yaw);
      return new double[]{Math.sin(yawRadians), -Math.cos(yawRadians)};
   }

   public static int jitterCooldown(int cooldown, Random random) {
      return cooldown + random.nextInt(7) - 3;
   }

   public static boolean isFullyCharged(float charge) {
      return charge > FULL_CHARGE_THRESHOLD;
   }

   public static boolean shouldRetryAttackAfterDelay(int ticksSinceAttack, double distance, double reach) {
      return ticksSinceAttack > 60 && distance < reach * ATTACK_RETRY_REACH_SCALE;
   }

   public static boolean isCriticalHit(
      float charge,
      boolean onGround,
      float fallDistance,
      boolean onClimbable,
      boolean inWater,
      boolean blind,
      boolean passenger,
      boolean sprinting
   ) {
      return isFullyCharged(charge)
         && fallDistance > 0.0F
         && !onGround
         && !onClimbable
         && !inWater
         && !blind
         && !passenger
         && !sprinting;
   }

   public static float chargeDamageScale(float charge) {
      float clampedCharge = clamp01(charge);
      return BASE_CHARGE_DAMAGE_SCALE + clampedCharge * clampedCharge * CHARGE_DAMAGE_SCALE_RANGE;
   }

   public static double[] toLocalMovement(double worldX, double worldZ, float yaw) {
      double yawRadians = Math.toRadians(yaw);
      double yawSine = Math.sin(yawRadians);
      double yawCosine = Math.cos(yawRadians);
      return new double[]{
         worldZ * yawCosine - worldX * yawSine,
         worldX * yawCosine + worldZ * yawSine
      };
   }

   public static sg.BotCombatPhysics.Toss simulateToss(double angleDegrees, double targetHeight) {
      double angleRadians = Math.toRadians(angleDegrees);
      double horizontalVelocity = Math.cos(angleRadians) * TOSS_INITIAL_HORIZONTAL_SPEED;
      double verticalVelocity = Math.sin(angleRadians) * TOSS_INITIAL_VERTICAL_SPEED;
      double horizontalPosition = 0.0;
      double height = 0.0;
      double peak = 0.0;

      for (int tick = 1; tick <= 400; tick++) {
         double previousHorizontalPosition = horizontalPosition;
         double previousHeight = height;
         horizontalVelocity *= TOSS_HORIZONTAL_DRAG;
         verticalVelocity = (verticalVelocity - TOSS_GRAVITY) * TOSS_VERTICAL_DRAG;
         horizontalPosition += horizontalVelocity;
         height += verticalVelocity;
         if (height > peak) {
            peak = height;
         }

         if (height <= targetHeight) {
            double landingFraction = (previousHeight - targetHeight)
               / (previousHeight - height);
            return new sg.BotCombatPhysics.Toss(
               angleDegrees,
               previousHorizontalPosition + (horizontalPosition - previousHorizontalPosition) * landingFraction,
               peak,
               tick
            );
         }
      }

      return new sg.BotCombatPhysics.Toss(angleDegrees, horizontalPosition, peak, 400);
   }

   public enum Blow {
      CRIT,
      SWEEP,
      STRONG,
      WEAK,
      NODAMAGE;
   }

   public record Hit(float damage, boolean full) {
      public boolean landed() {
         return this.damage > 0.0F;
      }
   }

   public record Split(float toHealth, float absorb) {
   }

   public record Toss(double angle, double range, double peak, int ticks) {
   }

   public enum Weapon {
      SWORD(1.0F),
      AXE(0.85F),
      FIST(0.25F),
      OTHER(0.4F);

      private final float damageScale;

      Weapon(float damageScale) {
         this.damageScale = damageScale;
      }

      public float damageScale() {
         return this.damageScale;
      }
   }

   public static final class Wounds {
      public int invulnerableTicks;
      public int hurtTime;
      public int hurtDuration;
      public float lastDamage;
      public float hurtDirection;

      public sg.BotCombatPhysics.Hit applyDamage(float damage) {
         if (Float.isNaN(damage) || damage < 0.0F) {
            return sg.BotCombatPhysics.NO_HIT;
         }

         if (this.invulnerableTicks <= 10) {
            this.lastDamage = damage;
            this.invulnerableTicks = 20;
            this.hurtDuration = 10;
            this.hurtTime = 10;
            return new sg.BotCombatPhysics.Hit(damage, true);
         }

         if (damage <= this.lastDamage) {
            return sg.BotCombatPhysics.NO_HIT;
         }

         float additionalDamage = damage - this.lastDamage;
         this.lastDamage = damage;
         return new sg.BotCombatPhysics.Hit(additionalDamage, false);
      }

      public void reset() {
         this.invulnerableTicks = 0;
         this.hurtTime = 0;
         this.hurtDuration = 0;
         this.lastDamage = 0.0F;
         this.hurtDirection = 0.0F;
      }

      public void tick() {
         if (this.invulnerableTicks > 0) {
            this.invulnerableTicks--;
         }

         if (this.hurtTime > 0) {
            this.hurtTime--;
         }
      }
   }
}
