package net.minecraft.world.entity.ai.sensing;

import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BiPredicate;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;

public abstract class Sensor<E extends LivingEntity> {
   private static final RandomSource RANDOM = RandomSource.createThreadSafe();
   private static final int DEFAULT_SCAN_RATE = 20;
   private static final int DEFAULT_TARGETING_RANGE = 16;
   private static final TargetingConditions TARGET_CONDITIONS = TargetingConditions.forNonCombat().range(16.0);
   private static final TargetingConditions TARGET_CONDITIONS_IGNORE_INVISIBILITY_TESTING = TargetingConditions.forNonCombat()
      .range(16.0)
      .ignoreInvisibilityTesting();
   private static final TargetingConditions ATTACK_TARGET_CONDITIONS = TargetingConditions.forCombat().range(16.0);
   private static final TargetingConditions ATTACK_TARGET_CONDITIONS_IGNORE_INVISIBILITY_TESTING = TargetingConditions.forCombat()
      .range(16.0)
      .ignoreInvisibilityTesting();
   private static final TargetingConditions ATTACK_TARGET_CONDITIONS_IGNORE_LINE_OF_SIGHT = TargetingConditions.forCombat().range(16.0).ignoreLineOfSight();
   private static final TargetingConditions ATTACK_TARGET_CONDITIONS_IGNORE_INVISIBILITY_AND_LINE_OF_SIGHT = TargetingConditions.forCombat()
      .range(16.0)
      .ignoreLineOfSight()
      .ignoreInvisibilityTesting();
   private final int scanRate;
   private long timeToTick;

   public Sensor(int arg0_m243cca508901264f) {
      this.scanRate = arg0_m243cca508901264f;
      this.timeToTick = RANDOM.nextInt(arg0_m243cca508901264f);
   }

   public Sensor() {
      this(20);
   }

   public abstract Set<MemoryModuleType<?>> requires();

   public static BiPredicate<ServerLevel, LivingEntity> wasEntityAttackableLastNTicks(LivingEntity arg0_m89ad063c408358cc, int arg1_m89ad063c408358cc) {
      return rememberPositives(
         arg1_m89ad063c408358cc,
         (arg1_m905e4a9a2d4205be, arg2_m905e4a9a2d4205be) -> isEntityAttackable(arg1_m905e4a9a2d4205be, arg0_m89ad063c408358cc, arg2_m905e4a9a2d4205be)
      );
   }

   public final void tick(ServerLevel arg0_maf305b013278882d, E arg1_maf305b013278882d) {
      if (--this.timeToTick <= 0L) {
         this.timeToTick = this.scanRate;
         this.updateTargetingConditionRanges(arg1_maf305b013278882d);
         this.doTick(arg0_maf305b013278882d, arg1_maf305b013278882d);
      }
   }

   public static boolean isEntityAttackableIgnoringLineOfSight(
      ServerLevel arg0_m549bb51f0568db52, LivingEntity arg1_m549bb51f0568db52, LivingEntity arg2_m549bb51f0568db52
   ) {
      return arg1_m549bb51f0568db52.getBrain().isMemoryValue(MemoryModuleType.ATTACK_TARGET, arg2_m549bb51f0568db52)
         ? ATTACK_TARGET_CONDITIONS_IGNORE_INVISIBILITY_AND_LINE_OF_SIGHT.test(arg0_m549bb51f0568db52, arg1_m549bb51f0568db52, arg2_m549bb51f0568db52)
         : ATTACK_TARGET_CONDITIONS_IGNORE_LINE_OF_SIGHT.test(arg0_m549bb51f0568db52, arg1_m549bb51f0568db52, arg2_m549bb51f0568db52);
   }

   public static boolean isEntityTargetable(ServerLevel arg0_m985592cbcf147368, LivingEntity arg1_m985592cbcf147368, LivingEntity arg2_m985592cbcf147368) {
      return arg1_m985592cbcf147368.getBrain().isMemoryValue(MemoryModuleType.ATTACK_TARGET, arg2_m985592cbcf147368)
         ? TARGET_CONDITIONS_IGNORE_INVISIBILITY_TESTING.test(arg0_m985592cbcf147368, arg1_m985592cbcf147368, arg2_m985592cbcf147368)
         : TARGET_CONDITIONS.test(arg0_m985592cbcf147368, arg1_m985592cbcf147368, arg2_m985592cbcf147368);
   }

   public static boolean isEntityAttackable(ServerLevel arg0_m2e736f0a978f98d2, LivingEntity arg1_m2e736f0a978f98d2, LivingEntity arg2_m2e736f0a978f98d2) {
      return arg1_m2e736f0a978f98d2.getBrain().isMemoryValue(MemoryModuleType.ATTACK_TARGET, arg2_m2e736f0a978f98d2)
         ? ATTACK_TARGET_CONDITIONS_IGNORE_INVISIBILITY_TESTING.test(arg0_m2e736f0a978f98d2, arg1_m2e736f0a978f98d2, arg2_m2e736f0a978f98d2)
         : ATTACK_TARGET_CONDITIONS.test(arg0_m2e736f0a978f98d2, arg1_m2e736f0a978f98d2, arg2_m2e736f0a978f98d2);
   }

   protected abstract void doTick(ServerLevel var1, E var2);

   private void updateTargetingConditionRanges(E arg0_m02647563310541ab) {
      double local2_1_m02647563310541ab = arg0_m02647563310541ab.getAttributeValue(Attributes.FOLLOW_RANGE);
      TARGET_CONDITIONS.range(local2_1_m02647563310541ab);
      TARGET_CONDITIONS_IGNORE_INVISIBILITY_TESTING.range(local2_1_m02647563310541ab);
      ATTACK_TARGET_CONDITIONS.range(local2_1_m02647563310541ab);
      ATTACK_TARGET_CONDITIONS_IGNORE_INVISIBILITY_TESTING.range(local2_1_m02647563310541ab);
      ATTACK_TARGET_CONDITIONS_IGNORE_LINE_OF_SIGHT.range(local2_1_m02647563310541ab);
      ATTACK_TARGET_CONDITIONS_IGNORE_INVISIBILITY_AND_LINE_OF_SIGHT.range(local2_1_m02647563310541ab);
   }

   static <T, U> BiPredicate<T, U> rememberPositives(int arg0_ma79e477f7b8b52f1, BiPredicate<T, U> arg1_ma79e477f7b8b52f1) {
      AtomicInteger local2_1_ma79e477f7b8b52f1 = new AtomicInteger(0);
      return (arg3_mb38b20c783b1693e, arg4_mb38b20c783b1693e) -> {
         if (arg1_ma79e477f7b8b52f1.test(arg3_mb38b20c783b1693e, arg4_mb38b20c783b1693e)) {
            local2_1_ma79e477f7b8b52f1.set(arg0_ma79e477f7b8b52f1);
            return true;
         } else {
            return local2_1_ma79e477f7b8b52f1.decrementAndGet() >= 0;
         }
      };
   }
}
