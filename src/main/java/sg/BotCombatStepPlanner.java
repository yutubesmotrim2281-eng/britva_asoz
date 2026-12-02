package sg;

import java.util.Random;

public final class BotCombatStepPlanner {
   public static final int intValue18 = 2;
   public static final int intValue3 = 2;
   public static final int intValue13 = 12;
   public static final int intValue12 = 8;
   public static final double П = 2.6;
   public static final double э = 1.2;
   public static final double doubleValue = 3.0;
   public static final double О = 70.0;
   public static final int intValue15 = 3;
   public static final int intValue11 = 20;
   public static final int intValue7 = 10;
   public static final float Ьз = 0.4F;
   public static final float ЬС = 0.9F;
   public static final int intValue5 = 10;
   private final Random random;
   private sg.BotCombatDifficulty difficulty = sg.BotCombatDifficulty.NORMAL;
   private int tapTicks;
   private int comboStrafeTicks;
   private int comboStrafeDirection = 1;
   private int consecutiveHits;
   private int strafeDirection = 1;
   private int directionTicks;
   private sg.BotCombatStepPlanner.Trick trick = sg.BotCombatStepPlanner.Trick.TRADE;
   private boolean trickLocked;
   private int criticalWaitTicks;
   private int absorptionWaitTicks;
   private int dodgeTicks;
   private int dodgeCooldownTicks;
   private double previousDistance;
   private static final double DISTANCE_INCREASE_EPSILON = 1.0E-6;
   private static final double HEAL_BACKWARD_INPUT = -0.6;
   private static final double MIN_FORWARD_INPUT = -1.0;
   private static final double DISTANCE_FORWARD_GAIN = 0.9;
   private static final double NORMAL_STRAFE_INPUT = 0.75;
   private static final double COMBO_FORWARD_SCALE = 0.3;
   private static final float PUNISH_FOE_CHARGE_THRESHOLD = 0.4F;
   private static final double PUNISH_DISTANCE = 4.0;
   private static final double SPRINT_MIN_DISTANCE = 1.2;
   private static final double SPRINT_MIN_FORWARD_INPUT = 0.9;
   private static final double TAP_BACKWARD_INPUT = -0.35;
   private static final double TAP_DISTANCE = 3.4;
   private static final double FLANK_STRAFE_SCALE = 1.5;
   private static final double FLANK_FORWARD_SCALE = 0.6;
   private static final double RUSH_FOE_FACING_THRESHOLD = 40.0;
   private static final double RUSH_DISTANCE = 4.5;
   private static final double RUSH_STRAFE_SCALE = 1.6;
   private static final double BLOCKED_STRAFE_SCALE = 1.6;
   private static final double ACTIVE_DODGE_BACKWARD_INPUT = -0.5;
   private static final float DODGE_FOE_CHARGE_THRESHOLD = 0.9F;
   private static final double DODGE_DISTANCE = 3.2;
   private static final double START_DODGE_BACKWARD_INPUT = -0.5;
   private static final double CRIT_JUMP_DISTANCE = 3.6;
   private static final double SPRINT_DISTANCE_ERROR = 0.6;
   private static final double ATTACK_DISTANCE = 3.0;
   private static final double MIN_STRAFE_INPUT = -1.5;
   private static final double MAX_STRAFE_INPUT = 1.5;
   private static final float CRITICAL_DAMAGE_MULTIPLIER = 1.5F;
   private static final float ABSORPTION_DAMAGE_DIVISOR = 1.5F;
   private static final float ABSORPTION_DAMAGE_EPSILON = 1.0E-4F;
   private static final double TRICK_FOE_FACING_THRESHOLD = 70.0;
   private static final double TRICK_SPRINT_DISTANCE = 2.6;

   public sg.BotCombatDifficulty difficulty() {
      return this.difficulty;
   }

   public int directionTicks() {
      return this.directionTicks;
   }

   public void recordSuccessfulHit() {
      if (++this.consecutiveHits >= 2) {
         this.consecutiveHits = 0;
         this.comboStrafeTicks = 12;
         this.comboStrafeDirection = this.random.nextBoolean() ? 1 : -1;
      }
   }

   public int strafeDirection() {
      return this.strafeDirection;
   }

   public int consecutiveHits() {
      return this.consecutiveHits;
   }

   public void resetHitStreak() {
      this.consecutiveHits = 0;
   }

   public int absorptionWaitTicks() {
      return this.absorptionWaitTicks;
   }

   private sg.BotCombatStepPlanner.Trick chooseTrick(sg.BotTacticPlanner.Tactic tactic, sg.BotCombatSnapshot snapshot, boolean punish) {
      if (tactic == sg.BotTacticPlanner.Tactic.DEFENSIVE
         || tactic == sg.BotTacticPlanner.Tactic.ESCAPE
         || tactic == sg.BotTacticPlanner.Tactic.HEAL) {
         return sg.BotCombatStepPlanner.Trick.TRADE;
      } else if (!sg.BotCombatPhysics.isFullyCharged(snapshot.charge())) {
         return sg.BotCombatStepPlanner.Trick.SPRINT;
      } else if (snapshot.foeCritTrade()) {
         return sg.BotCombatStepPlanner.Trick.CRIT;
      } else if (snapshot.foeHits() <= 1.0F) {
         return sg.BotCombatStepPlanner.Trick.CRIT;
      } else if (punish) {
         return sg.BotCombatStepPlanner.Trick.SPRINT;
      } else if (snapshot.foeFacing() > TRICK_FOE_FACING_THRESHOLD) {
         return sg.BotCombatStepPlanner.Trick.SPRINT;
      } else if (snapshot.foeSwingAge() >= 11) {
         return sg.BotCombatStepPlanner.Trick.SPRINT;
      } else if (snapshot.dist() > TRICK_SPRINT_DISTANCE) {
         return sg.BotCombatStepPlanner.Trick.SPRINT;
      } else {
         return this.random.nextInt(100) < this.difficulty.critShare() ? sg.BotCombatStepPlanner.Trick.CRIT : sg.BotCombatStepPlanner.Trick.TRADE;
      }
   }

   public int tapTicks() {
      return this.tapTicks;
   }

   public int dodgeTicks() {
      return this.dodgeTicks;
   }

   public void setDifficulty(sg.BotCombatDifficulty difficulty) {
      this.difficulty = difficulty;
   }

   private boolean shouldDelayForAbsorption(sg.BotCombatSnapshot snapshot) {
      if (!sg.BotCombatPhysics.isFullyCharged(snapshot.charge())) {
         return true;
      }

      if (!(snapshot.foeSoak() > 0.0F)) {
         return false;
      }

      float absorbedDamage = sg.BotCombatPhysics.chargeDamageScale(snapshot.charge())
         * (this.trick == sg.BotCombatStepPlanner.Trick.CRIT ? CRITICAL_DAMAGE_MULTIPLIER : 1.0F)
         / ABSORPTION_DAMAGE_DIVISOR;
      return absorbedDamage <= snapshot.foeSoak() + ABSORPTION_DAMAGE_EPSILON;
   }

   public int comboStrafeTicks() {
      return this.comboStrafeTicks;
   }

   public boolean isCriticalTrick() {
      return this.trick == sg.BotCombatStepPlanner.Trick.CRIT;
   }

   public int criticalWaitTicks() {
      return this.criticalWaitTicks;
   }

   public sg.BotCombatStepPlanner.Step planStep(
      sg.BotTacticPlanner.Tactic tactic,
      sg.BotCombatSnapshot snapshot,
      double preferredDistance,
      boolean attackReady,
      int attackCooldownTicks,
      boolean flank
   ) {
      double distance = snapshot.dist();
      boolean distanceIncreasing = distance > this.previousDistance + DISTANCE_INCREASE_EPSILON;
      this.previousDistance = distance;
      if (this.dodgeCooldownTicks > 0) {
         this.dodgeCooldownTicks--;
      }

      if (tactic == sg.BotTacticPlanner.Tactic.HEAL) {
         this.trickLocked = false;
         this.criticalWaitTicks = 0;
         this.absorptionWaitTicks = 0;
         this.dodgeTicks = 0;
         return new sg.BotCombatStepPlanner.Step(HEAL_BACKWARD_INPUT, 0.0, false, false, false);
      }

      if (--this.directionTicks <= 0) {
         this.strafeDirection = -this.strafeDirection;
         this.directionTicks = 14 + this.random.nextInt(24);
      }

      double targetDistance = preferredDistance + (attackCooldownTicks > 8 ? this.difficulty.recoverGap() : 0.0);
      double distanceError = distance - targetDistance;
      double forward = Math.max(MIN_FORWARD_INPUT, Math.min(1.0, distanceError * DISTANCE_FORWARD_GAIN));
      double strafe = this.strafeDirection * NORMAL_STRAFE_INPUT;
      if (this.comboStrafeTicks > 0) {
         this.comboStrafeTicks--;
         strafe = this.comboStrafeDirection * 1.0;
         forward *= COMBO_FORWARD_SCALE;
      }

      boolean punish = this.difficulty.punish()
         && snapshot.foeSwingAge() <= 10
         && snapshot.foeCharge() < PUNISH_FOE_CHARGE_THRESHOLD
         && distance < PUNISH_DISTANCE;
      if (attackCooldownTicks > 8) {
         this.trickLocked = false;
      } else if (!this.trickLocked) {
         this.trick = this.chooseTrick(tactic, snapshot, punish);
         this.trickLocked = true;
      }

      boolean attackWindow = attackCooldownTicks <= 8;
      boolean sprintAttack = (attackWindow && this.trick == sg.BotCombatStepPlanner.Trick.SPRINT || punish)
         && snapshot.onGround()
         && distance > SPRINT_MIN_DISTANCE
         && tactic != sg.BotTacticPlanner.Tactic.DEFENSIVE
         && tactic != sg.BotTacticPlanner.Tactic.ESCAPE;
      if (sprintAttack) {
         forward = Math.max(forward, SPRINT_MIN_FORWARD_INPUT);
      }

      boolean tapping = this.tapTicks > 0;
      if (tapping) {
         this.tapTicks--;
         forward = TAP_BACKWARD_INPUT;
      } else if (attackReady
         && distance < TAP_DISTANCE
         && !sprintAttack
         && this.random.nextInt(100) < this.difficulty.tapChance()) {
         this.tapTicks = 2;
      }

      if (flank) {
         strafe *= FLANK_STRAFE_SCALE;
         forward *= FLANK_FORWARD_SCALE;
      }

      boolean foeRush = snapshot.foeSprinting()
         && snapshot.foeFacing() < RUSH_FOE_FACING_THRESHOLD
         && distance < RUSH_DISTANCE;
      if (foeRush) {
         forward = Math.min(forward, 0.0);
         strafe *= RUSH_STRAFE_SCALE;
      }

      if (snapshot.foeBlocked()) {
         strafe *= BLOCKED_STRAFE_SCALE;
      }

      if (this.dodgeTicks > 0) {
         this.dodgeTicks--;
         forward = ACTIVE_DODGE_BACKWARD_INPUT;
         strafe = this.strafeDirection;
      } else if (this.difficulty.dodge()
         && this.dodgeCooldownTicks <= 0
         && snapshot.foeCharge() > DODGE_FOE_CHARGE_THRESHOLD
         && snapshot.foeSwingAge() >= 12
         && snapshot.foeSwingAge() <= 20
         && distance < DODGE_DISTANCE) {
         this.dodgeTicks = 3;
         this.dodgeCooldownTicks = 20;
         forward = START_DODGE_BACKWARD_INPUT;
         strafe = this.strafeDirection;
      }

      boolean jump = snapshot.onGround()
         && distance < CRIT_JUMP_DISTANCE
         && this.trick == sg.BotCombatStepPlanner.Trick.CRIT
         && attackWindow
         && tactic != sg.BotTacticPlanner.Tactic.DEFENSIVE;
      boolean sprint = !tapping
         && this.dodgeTicks <= 0
         && !foeRush
         && this.trick != sg.BotCombatStepPlanner.Trick.CRIT
         && (distanceError > SPRINT_DISTANCE_ERROR || sprintAttack);
      boolean attack = attackReady
         && distance < ATTACK_DISTANCE
         && !snapshot.foeBlocked()
         && this.dodgeTicks <= 0;
      if (!attack) {
         this.criticalWaitTicks = 0;
         this.absorptionWaitTicks = 0;
      } else if (this.trick == sg.BotCombatStepPlanner.Trick.CRIT && !snapshot.falling() && this.criticalWaitTicks < 10) {
         this.criticalWaitTicks++;
         attack = false;
      } else if (this.absorptionWaitTicks < 10 && !distanceIncreasing && this.shouldDelayForAbsorption(snapshot)) {
         this.absorptionWaitTicks++;
         attack = false;
      } else {
         this.criticalWaitTicks = 0;
         this.absorptionWaitTicks = 0;
      }

      strafe = Math.max(MIN_STRAFE_INPUT, Math.min(MAX_STRAFE_INPUT, strafe));
      return new sg.BotCombatStepPlanner.Step(
         forward, strafe, jump, attack, sprint
      );
   }

   public int comboStrafeDirection() {
      return this.comboStrafeDirection;
   }

   public sg.BotCombatStepPlanner.Trick trick() {
      return this.trick;
   }

   public BotCombatStepPlanner(Random random) {
      this.random = random;
      this.strafeDirection = random.nextBoolean() ? 1 : -1;
   }

   public record Step(double fwd, double strafe, boolean jump, boolean attack, boolean sprint) {
   }

   public enum Trick {
      CRIT,
      SPRINT,
      TRADE;
   }
}
