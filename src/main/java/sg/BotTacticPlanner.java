package sg;

import java.util.Random;

public final class BotTacticPlanner {
   public static final float цт = 0.8F;
   public static final float ц7 = 0.5F;
   public static final float цщ = 0.35F;
   public static final double Й5 = 1.8;
   public static final double Й衣 = 2.7;
   public static final double ЙЪ = 5.0;
   public static final double ЙЧ = 1.5;
   public static final double Йп = 7.0;
   public static final double ЙР = 3.0;
   public static final double ЙМ = 9.0;
   public static final long вэ = 1500L;
   public static final double Йб = 12.0;
   public static final float цЖ = 0.15F;
   public static final double ЙГ = 0.17;
   public static final int 诶Ю = 32;
   public static final double ЙЕ = 2.0;
   public static final double Йю = 11.0;
   public static final double ЙТ = 30.0;
   private final Random random;
   private sg.BotTacticPlanner.Tactic currentTactic = sg.BotTacticPlanner.Tactic.NEUTRAL;
   private sg.BotCombatDifficulty difficulty = sg.BotCombatDifficulty.NORMAL;
   private static final double RAGE_WALL_DISTANCE_THRESHOLD = 3.0;
   private static final double RAGE_NEAR_WALL_DISTANCE = 1.5;
   private static final double RAGE_DISTANCE = 1.8;
   private static final double NEUTRAL_DISTANCE = 2.7;
   private static final float DEFENSIVE_LOW_HEALTH_RATIO = 0.35F;
   private static final double DEFENSIVE_NEAR_DISTANCE = 3.5;
   private static final double DEFENSIVE_LOW_HEALTH_DISTANCE = 7.0;
   private static final double DEFENSIVE_DISTANCE = 5.0;
   private static final double HEAL_ESCAPE_DISTANCE = 5.0;
   private static final float URGENT_HEAL_HEALTH_RATIO = 0.35F;
   private static final double IMMEDIATE_HEAL_DISTANCE = 5.0;
   private static final float TOTAL_HEALTH_NORMALIZATION = 20.0F;
   private static final long ESCAPE_RECENT_HIT_MILLIS = 2500L;
   private static final float ESCAPE_MAX_HEALTH_RATIO = 0.5F;
   private static final double ESCAPE_MAX_FOE_DISTANCE = 6.0;
   private static final float HEAL_MAX_HEALTH = 17.0F;
   private static final long HEAL_MIN_HIT_AGE_MILLIS = 1500L;
   private static final float CONSUMABLE_HEAL_MAX_HEALTH_RATIO = 0.75F;
   private static final float ALTERNATE_HEAL_MAX_HEALTH_RATIO = 0.5F;
   private static final double EATING_FOE_ATTACK_DISTANCE = 8.0;
   private static final float EATING_FOE_HEALTH_TOLERANCE = 0.1F;
   private static final float DEFENSIVE_MAX_HEALTH_RATIO = 0.5F;
   private static final float CRIT_TRADE_HEALTH_DISADVANTAGE = 0.15F;
   private static final float FOE_ABSORPTION_THRESHOLD = 0.5F;
   private static final double WALL_ATTACK_DISTANCE_THRESHOLD = 3.0;
   private static final float WALL_ATTACK_HEALTH_ADVANTAGE = 0.1F;
   private static final float RAGE_MIN_HEALTH_RATIO = 0.8F;
   private static final double SAFE_HEAL_MIN_DISTANCE = 9.0;
   private static final long SAFE_HEAL_MIN_HIT_AGE_MILLIS = 1500L;
   private static final float LONG_ESCAPE_HEALTH_RATIO = 0.35F;
   private static final double LONG_ESCAPE_DISTANCE = 30.0;
   private static final double MILLIS_PER_ESCAPE_TICK = 50.0;
   private static final double BASE_ESCAPE_TICKS = 32.0;
   private static final double ESCAPE_SPEED_FACTOR = 2.0;
   private static final double MIN_ESCAPE_DISTANCE = 11.0;
   private static final double MAX_ESCAPE_DISTANCE = 30.0;
   private static final double FAST_FOE_SPEED = 0.272;
   private static final double NORMAL_FOE_SPEED = 0.17;
   private static final long RECENT_ACTION_WINDOW_MILLIS = 2000L;
   private static final long RECENT_ACTION_REMAINDER_MILLIS = 2000L;
   private static final double MIN_PEARL_CHASE_DISTANCE = 12.0;
   private static final float MAX_CHASE_FOE_HEALTH_RATIO = 0.9F;
   private static final float CHASE_HEALTH_NORMALIZATION = 20.0F;
   private static final float LOW_HEALTH_CHASE_FOE_RATIO = 0.5F;
   private static final float LOW_HEALTH_CHASE_ADVANTAGE = 0.1F;
   private static final float NORMAL_CHASE_HEALTH_ADVANTAGE = 0.35F;
   private static final float MIN_CHASE_OWN_HEALTH_RATIO = 0.5F;

   public sg.BotTacticPlanner.Tactic previewTactic(sg.BotVitalsState actor, sg.BotCombatSnapshot snapshot) {
      return this.chooseTactic(actor, snapshot);
   }

   public double desiredCombatDistance(sg.BotVitalsState actor, sg.BotCombatSnapshot snapshot) {
      return switch (this.currentTactic) {
         case RAGE -> snapshot.foeToWall() < RAGE_WALL_DISTANCE_THRESHOLD ? RAGE_NEAR_WALL_DISTANCE : RAGE_DISTANCE;
         case NEUTRAL -> NEUTRAL_DISTANCE;
         case DEFENSIVE -> actor.healthFraction() < DEFENSIVE_LOW_HEALTH_RATIO && !actor.canUsePearl() && snapshot.dist() < DEFENSIVE_NEAR_DISTANCE ? DEFENSIVE_LOW_HEALTH_DISTANCE : DEFENSIVE_DISTANCE;
         case HEAL, ESCAPE -> HEAL_ESCAPE_DISTANCE;
      };
   }

   private sg.BotTacticPlanner.Tactic chooseTactic(sg.BotVitalsState actor, sg.BotCombatSnapshot snapshot) {
      float totalHealthRatio = actor.effectiveHealth() / TOTAL_HEALTH_NORMALIZATION;
      boolean hasHealingResources = actor.goldenApples() > 0 || actor.potions() > 0;
      boolean recentlyThreatened = actor.sinceDamageMillis() < ESCAPE_RECENT_HIT_MILLIS || snapshot.foeRush();
      if (totalHealthRatio < ESCAPE_MAX_HEALTH_RATIO
         && snapshot.dist() < ESCAPE_MAX_FOE_DISTANCE
         && actor.canUsePearl()
         && hasHealingResources
         && recentlyThreatened) {
         return sg.BotTacticPlanner.Tactic.ESCAPE;
      } else {
         boolean needsHealthOrAbsorption = actor.health() < HEAL_MAX_HEALTH || actor.absorption() <= 0.0F;
         boolean hitWindowPassed = actor.sinceDamageMillis() > HEAL_MIN_HIT_AGE_MILLIS;
         if (totalHealthRatio < CONSUMABLE_HEAL_MAX_HEALTH_RATIO
            && actor.canConsumeGoldenApple()
            && needsHealthOrAbsorption
            && !actor.isRegenerating()
            && !snapshot.close()
            && hitWindowPassed) {
            return sg.BotTacticPlanner.Tactic.HEAL;
         } else if (totalHealthRatio < ALTERNATE_HEAL_MAX_HEALTH_RATIO && actor.canConsumePotion() && !snapshot.close() && hitWindowPassed) {
            return sg.BotTacticPlanner.Tactic.HEAL;
         } else if (this.canHealSafely(actor, snapshot)) {
            return sg.BotTacticPlanner.Tactic.HEAL;
         } else if (snapshot.foeEating()
            && snapshot.dist() < EATING_FOE_ATTACK_DISTANCE
            && totalHealthRatio > snapshot.foeLife() - EATING_FOE_HEALTH_TOLERANCE) {
            return sg.BotTacticPlanner.Tactic.RAGE;
         } else if (totalHealthRatio < DEFENSIVE_MAX_HEALTH_RATIO) {
            return sg.BotTacticPlanner.Tactic.DEFENSIVE;
         } else if (snapshot.foeCritTrade() && totalHealthRatio < snapshot.foeLife() - CRIT_TRADE_HEALTH_DISADVANTAGE) {
            return sg.BotTacticPlanner.Tactic.DEFENSIVE;
         } else if (snapshot.foeAbsorb() > FOE_ABSORPTION_THRESHOLD) {
            return sg.BotTacticPlanner.Tactic.NEUTRAL;
         } else if (snapshot.foeToWall() < WALL_ATTACK_DISTANCE_THRESHOLD && totalHealthRatio > snapshot.foeLife() + WALL_ATTACK_HEALTH_ADVANTAGE) {
            return sg.BotTacticPlanner.Tactic.RAGE;
         } else {
            return totalHealthRatio > RAGE_MIN_HEALTH_RATIO ? sg.BotTacticPlanner.Tactic.RAGE : sg.BotTacticPlanner.Tactic.NEUTRAL;
         }
      }
   }

   private static double estimateFoeSpeed(sg.BotCombatSnapshot snapshot) {
      return snapshot.foeHaste() ? FAST_FOE_SPEED : NORMAL_FOE_SPEED;
   }

   public sg.BotTacticPlanner.Tactic updateTactic(sg.BotVitalsState actor, sg.BotCombatSnapshot snapshot) {
      sg.BotTacticPlanner.Tactic candidate = this.chooseTactic(actor, snapshot);
      if (candidate == this.currentTactic) {
         return this.currentTactic;
      }

      boolean immediateTransition = candidate == sg.BotTacticPlanner.Tactic.ESCAPE
         || candidate == sg.BotTacticPlanner.Tactic.HEAL && actor.healthFraction() < URGENT_HEAL_HEALTH_RATIO
         || this.currentTactic == sg.BotTacticPlanner.Tactic.ESCAPE
         || candidate == sg.BotTacticPlanner.Tactic.HEAL && snapshot.dist() > IMMEDIATE_HEAL_DISTANCE
         || candidate == sg.BotTacticPlanner.Tactic.RAGE && snapshot.foeEating();
      if (!immediateTransition && !actor.canChangeTactic()) {
         return this.currentTactic;
      }

      this.currentTactic = candidate;
      actor.recordTacticChange();
      return this.currentTactic;
   }

   public double escapePearlDistance(sg.BotVitalsState actor, sg.BotCombatSnapshot snapshot) {
      if (actor.healthFraction() < LONG_ESCAPE_HEALTH_RATIO) {
         return LONG_ESCAPE_DISTANCE;
      }

      long recentActionMillis = Math.max(recentActionRemaining(actor.sinceUseInterruptionMillis()), recentActionRemaining(actor.sinceGoldenAppleMillis()));
      double escapeTicks = recentActionMillis / MILLIS_PER_ESCAPE_TICK + BASE_ESCAPE_TICKS;
      double distance = escapeTicks * estimateFoeSpeed(snapshot) * ESCAPE_SPEED_FACTOR;
      return Math.max(MIN_ESCAPE_DISTANCE, Math.min(MAX_ESCAPE_DISTANCE, distance));
   }

   public sg.BotTacticPlanner.Tactic currentTactic() {
      return this.currentTactic;
   }

   private static long recentActionRemaining(long elapsedMillis) {
      return elapsedMillis >= RECENT_ACTION_WINDOW_MILLIS ? 0L : RECENT_ACTION_REMAINDER_MILLIS - elapsedMillis;
   }

   public void setDifficulty(sg.BotCombatDifficulty difficulty) {
      this.difficulty = difficulty;
   }

   public boolean shouldChaseWithPearl(sg.BotVitalsState actor, sg.BotCombatSnapshot snapshot) {
      if (snapshot.foeEscaping() && actor.canUsePearl()) {
         if (snapshot.foePearlAway() < MIN_PEARL_CHASE_DISTANCE) {
            return false;
         }

         if (snapshot.foeLife() > MAX_CHASE_FOE_HEALTH_RATIO) {
            return false;
         }

         float ownHealthRatio = actor.effectiveHealth() / CHASE_HEALTH_NORMALIZATION;
         float healthAdvantage = ownHealthRatio - snapshot.foeLife();
         boolean favorableHealth = snapshot.foeLife() < LOW_HEALTH_CHASE_FOE_RATIO ? healthAdvantage > LOW_HEALTH_CHASE_ADVANTAGE : healthAdvantage > NORMAL_CHASE_HEALTH_ADVANTAGE;
         if (!favorableHealth) {
            return false;
         }

         boolean hasHealingResources = actor.goldenApples() > 0 || actor.potions() > 0;
         return actor.pearls() > 1 || actor.healthFraction() >= MIN_CHASE_OWN_HEALTH_RATIO || !hasHealingResources;
      } else {
         return false;
      }
   }

   public BotTacticPlanner(Random random) {
      this.random = random;
   }

   public boolean needsDefensivePosition() {
      return this.currentTactic == sg.BotTacticPlanner.Tactic.DEFENSIVE || this.currentTactic == sg.BotTacticPlanner.Tactic.HEAL;
   }

   public boolean shouldFlank() {
      return this.currentTactic == sg.BotTacticPlanner.Tactic.RAGE && this.random.nextInt(100) < this.difficulty.flankChance();
   }

   public sg.BotCombatDifficulty difficulty() {
      return this.difficulty;
   }

   public boolean canHealSafely(sg.BotVitalsState actor, sg.BotCombatSnapshot snapshot) {
      return !actor.hasSpeedEffect()
         && actor.canConsumePotion()
         && !snapshot.foeCritTrade()
         && snapshot.dist() >= SAFE_HEAL_MIN_DISTANCE
         && actor.sinceDamageMillis() > SAFE_HEAL_MIN_HIT_AGE_MILLIS;
   }

   public enum Tactic {
      RAGE,
      NEUTRAL,
      DEFENSIVE,
      HEAL,
      ESCAPE;
   }
}
