package net.minecraft.world.entity.boss.enderdragon.phases;

import java.lang.reflect.Constructor;
import java.util.Arrays;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;

public class EnderDragonPhase<T extends DragonPhaseInstance> {
   private static EnderDragonPhase<?>[] phases = new EnderDragonPhase[0];
   public static final EnderDragonPhase<DragonHoldingPatternPhase> HOLDING_PATTERN = create(DragonHoldingPatternPhase.class, "HoldingPattern");
   public static final EnderDragonPhase<DragonStrafePlayerPhase> STRAFE_PLAYER = create(DragonStrafePlayerPhase.class, "StrafePlayer");
   public static final EnderDragonPhase<DragonLandingApproachPhase> LANDING_APPROACH = create(DragonLandingApproachPhase.class, "LandingApproach");
   public static final EnderDragonPhase<DragonLandingPhase> LANDING = create(DragonLandingPhase.class, "Landing");
   public static final EnderDragonPhase<DragonTakeoffPhase> TAKEOFF = create(DragonTakeoffPhase.class, "Takeoff");
   public static final EnderDragonPhase<DragonSittingFlamingPhase> SITTING_FLAMING = create(DragonSittingFlamingPhase.class, "SittingFlaming");
   public static final EnderDragonPhase<DragonSittingScanningPhase> SITTING_SCANNING = create(DragonSittingScanningPhase.class, "SittingScanning");
   public static final EnderDragonPhase<DragonSittingAttackingPhase> SITTING_ATTACKING = create(DragonSittingAttackingPhase.class, "SittingAttacking");
   public static final EnderDragonPhase<DragonChargePlayerPhase> CHARGING_PLAYER = create(DragonChargePlayerPhase.class, "ChargingPlayer");
   public static final EnderDragonPhase<DragonDeathPhase> DYING = create(DragonDeathPhase.class, "Dying");
   public static final EnderDragonPhase<DragonHoverPhase> HOVERING = create(DragonHoverPhase.class, "Hover");
   private final Class<? extends DragonPhaseInstance> instanceClass;
   private final int id;
   private final String name;

   protected Constructor<? extends DragonPhaseInstance> getConstructor() throws NoSuchMethodException {
      return this.instanceClass.getConstructor(EnderDragon.class);
   }

   public int getId() {
      return this.id;
   }

   public static EnderDragonPhase<?> getById(int arg0_m44e93d3c1c8c9542) {
      return arg0_m44e93d3c1c8c9542 >= 0 && arg0_m44e93d3c1c8c9542 < phases.length ? phases[arg0_m44e93d3c1c8c9542] : HOLDING_PATTERN;
   }

   public DragonPhaseInstance createInstance(EnderDragon arg0_mb07de8cfbbc7f30f) {
      try {
         Constructor<? extends DragonPhaseInstance> local2_1_mb07de8cfbbc7f30f = this.getConstructor();
         return local2_1_mb07de8cfbbc7f30f.newInstance(arg0_mb07de8cfbbc7f30f);
      } catch (Exception local2_4_mb07de8cfbbc7f30f) {
         throw new Error(local2_4_mb07de8cfbbc7f30f);
      }
   }

   public static int getCount() {
      return phases.length;
   }

   private EnderDragonPhase(int arg0_me811d4fbc2bf73c1, Class<? extends DragonPhaseInstance> arg1_me811d4fbc2bf73c1, String arg2_me811d4fbc2bf73c1) {
      this.id = arg0_me811d4fbc2bf73c1;
      this.instanceClass = arg1_me811d4fbc2bf73c1;
      this.name = arg2_me811d4fbc2bf73c1;
   }

   @Override
   public String toString() {
      return this.name + " (#" + this.id + ")";
   }

   private static <T extends DragonPhaseInstance> EnderDragonPhase<T> create(Class<T> arg0_m2ace7e5dd4083f2d, String arg1_m2ace7e5dd4083f2d) {
      EnderDragonPhase<T> local2_1_m2ace7e5dd4083f2d = new EnderDragonPhase<>(phases.length, arg0_m2ace7e5dd4083f2d, arg1_m2ace7e5dd4083f2d);
      phases = Arrays.copyOf(phases, phases.length + 1);
      phases[local2_1_m2ace7e5dd4083f2d.getId()] = local2_1_m2ace7e5dd4083f2d;
      return local2_1_m2ace7e5dd4083f2d;
   }
}
