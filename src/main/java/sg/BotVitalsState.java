package sg;

import java.util.function.LongSupplier;

public final class BotVitalsState {
   public static final float цв = 20.0F;
   public static final float цФ = 8.0F;
   public static final long вД = 120000L;
   public static final float цш = 4.0F;
   public static final long в弟 = 5000L;
   public static final long вт = 1250L;
   public static final long в7 = 30000L;
   public static final int 诶弟 = 18;
   public static final int 诶т = 6;
   public static final long вщ = 4000L;
   public static final long вЖ = 2000L;
   public static final long вЩ = 2500L;
   public static final long вl = 12000L;
   public static final long вВ = 1200L;
   public static final int 诶7 = 2;
   public static final long в9 = 2000L;
   public static final long вх = 180000L;
   static LongSupplier clock = System::currentTimeMillis;
   private float health;
   private float absorption;
   private int foodLevel;
   private int goldenApples;
   private int potions;
   private int pearls;
   private int recentPearlUses;
   private long lastGoldenAppleMillis;
   private long lastPotionMillis;
   private long lastPearlMillis;
   private long lastTacticChangeMillis;
   private long lastDamageMillis;
   private long lastNaturalHealMillis;
   private long lastHungerDrainMillis;
   private long speedUntilMillis;
   private long lastUseInterruptionMillis;
   private long absorptionUntilMillis;
   private long regenerationUntilMillis;
   private long lastRegenerationPulseMillis;
   private final long createdAtMillis;
   private static final float INITIAL_HEALTH = 20.0F;
   private static final float HEALTH_FRACTION_DIVISOR = 20.0F;
   private static final long APPLE_REUSE_DELAY_MILLIS = 2000L;
   private static final long APPLE_INTERRUPTION_DELAY_MILLIS = 2000L;
   private static final long POTION_REUSE_DELAY_MILLIS = 2500L;
   private static final long POTION_INTERRUPTION_DELAY_MILLIS = 2000L;
   private static final long PEARL_NORMAL_DELAY_MILLIS = 12000L;
   private static final long PEARL_BURST_DELAY_MILLIS = 1200L;
   private static final long TACTIC_CHANGE_DELAY_MILLIS = 2000L;
   private static final long UNSET_ELAPSED_MILLIS = Long.MAX_VALUE;
   private static final long HUNGER_DRAIN_INTERVAL_MILLIS = 30000L;
   private static final long REGENERATION_PULSE_INTERVAL_MILLIS = 1250L;
   private static final float REGENERATION_HEALTH_CHECK_MAXIMUM = 20.0F;
   private static final float REGENERATION_HEALTH_CLAMP = 20.0F;
   private static final float NATURAL_HEAL_HEALTH_CHECK_MAXIMUM = 20.0F;
   private static final long NATURAL_HEAL_DAMAGE_DELAY_MILLIS = 4000L;
   private static final long NATURAL_HEAL_INTERVAL_MILLIS = 4000L;
   private static final float NATURAL_HEAL_HEALTH_CLAMP = 20.0F;
   private static final long APPLE_REGENERATION_DURATION_MILLIS = 5000L;
   private static final float ABSORPTION_MAXIMUM = 8.0F;
   private static final float APPLE_ABSORPTION = 4.0F;
   private static final long APPLE_ABSORPTION_DURATION_MILLIS = 120000L;
   private static final float POTION_HEALTH_CLAMP = 20.0F;
   private static final long POTION_SPEED_DURATION_MILLIS = 180000L;
   private static final long PEARL_BURST_WINDOW_MILLIS = 12000L;
   private static final float RESET_HEALTH = 20.0F;

   public long ageMillis() {
      return elapsedMillis(this.createdAtMillis);
   }

   public float healthFraction() {
      return this.health / HEALTH_FRACTION_DIVISOR;
   }

   public void consumeGoldenApple() {
      long now = nowMillis();
      this.lastGoldenAppleMillis = now;
      this.goldenApples--;
      this.foodLevel = Math.min(20, this.foodLevel + 4);
      this.regenerationUntilMillis = now + APPLE_REGENERATION_DURATION_MILLIS;
      this.lastRegenerationPulseMillis = now;
      if (this.absorptionUntilMillis == 0L || now >= this.absorptionUntilMillis) {
         this.absorption = Math.min(ABSORPTION_MAXIMUM, APPLE_ABSORPTION);
      }

      this.absorptionUntilMillis = now + APPLE_ABSORPTION_DURATION_MILLIS;
   }

   public long sincePotionMillis() {
      return elapsedMillis(this.lastPotionMillis);
   }

   public void tick() {
      long now = nowMillis();
      if (this.absorption > 0.0F && now > this.absorptionUntilMillis) {
         this.absorption = 0.0F;
      }

      if (this.lastHungerDrainMillis == 0L) {
         this.lastHungerDrainMillis = now;
      }

      if (now - this.lastHungerDrainMillis > HUNGER_DRAIN_INTERVAL_MILLIS) {
         this.lastHungerDrainMillis = now;
         this.foodLevel = Math.max(0, this.foodLevel - 1);
      }

      if (now < this.regenerationUntilMillis && now - this.lastRegenerationPulseMillis > REGENERATION_PULSE_INTERVAL_MILLIS && this.health < REGENERATION_HEALTH_CHECK_MAXIMUM) {
         this.lastRegenerationPulseMillis = now;
         this.health = Math.min(REGENERATION_HEALTH_CLAMP, this.health + 1.0F);
      }

      if (this.canNaturallyHeal() && this.health < NATURAL_HEAL_HEALTH_CHECK_MAXIMUM && this.sinceDamageMillis() > NATURAL_HEAL_DAMAGE_DELAY_MILLIS && now - this.lastNaturalHealMillis > NATURAL_HEAL_INTERVAL_MILLIS) {
         this.lastNaturalHealMillis = now;
         this.health = Math.min(NATURAL_HEAL_HEALTH_CLAMP, this.health + 1.0F);
      }
   }

   public boolean canConsumeGoldenApple() {
      return this.goldenApples > 0 && elapsedMillis(this.lastGoldenAppleMillis) > APPLE_REUSE_DELAY_MILLIS && elapsedMillis(this.lastUseInterruptionMillis) > APPLE_INTERRUPTION_DELAY_MILLIS;
   }

   public long speedRemainingMillis() {
      long remaining = this.speedUntilMillis - nowMillis();
      return this.speedUntilMillis != 0L && remaining >= 0L ? remaining : 0L;
   }

   public int pearls() {
      return this.pearls;
   }

   public long sinceNaturalHealMillis() {
      return elapsedMillis(this.lastNaturalHealMillis);
   }

   public long absorptionRemainingMillis() {
      long remaining = this.absorptionUntilMillis - nowMillis();
      return this.absorptionUntilMillis != 0L && remaining >= 0L ? remaining : 0L;
   }

   public long sinceTacticChangeMillis() {
      return elapsedMillis(this.lastTacticChangeMillis);
   }

   public int foodLevel() {
      return this.foodLevel;
   }

   private static long nowMillis() {
      return clock.getAsLong();
   }

   public boolean canNaturallyHeal() {
      return this.foodLevel >= 18;
   }

   public long sinceGoldenAppleMillis() {
      return elapsedMillis(this.lastGoldenAppleMillis);
   }

   public boolean canUsePearl() {
      if (this.pearls <= 0) {
         return false;
      }

      long sincePearl = elapsedMillis(this.lastPearlMillis);
      return sincePearl > PEARL_NORMAL_DELAY_MILLIS ? true : this.recentPearlUses < 2 && sincePearl > PEARL_BURST_DELAY_MILLIS;
   }

   public long sinceDamageMillis() {
      return elapsedMillis(this.lastDamageMillis);
   }

   public float effectiveHealth() {
      return this.health + this.absorption;
   }

   public void consumePotion(float healing) {
      long now = nowMillis();
      this.lastPotionMillis = now;
      this.potions--;
      this.health = Math.min(POTION_HEALTH_CLAMP, this.health + healing);
      this.speedUntilMillis = now + POTION_SPEED_DURATION_MILLIS;
   }

   public float absorption() {
      return this.absorption;
   }

   private static long elapsedMillis(long timestamp) {
      return timestamp == 0L ? UNSET_ELAPSED_MILLIS : nowMillis() - timestamp;
   }

   public void recordUseInterruption() {
      this.lastUseInterruptionMillis = nowMillis();
   }

   public boolean hasSpeedEffect() {
      return this.speedUntilMillis != 0L && nowMillis() < this.speedUntilMillis;
   }

   public void consumePearl() {
      long now = nowMillis();
      this.recentPearlUses = elapsedMillis(this.lastPearlMillis) <= PEARL_BURST_WINDOW_MILLIS ? this.recentPearlUses + 1 : 1;
      this.lastPearlMillis = now;
      this.pearls--;
   }

   public void recordTacticChange() {
      this.lastTacticChangeMillis = nowMillis();
   }

   public long sincePearlMillis() {
      return elapsedMillis(this.lastPearlMillis);
   }

   public boolean isDead() {
      return this.effectiveHealth() <= 0.0F;
   }

   public boolean canChangeTactic() {
      return elapsedMillis(this.lastTacticChangeMillis) > TACTIC_CHANGE_DELAY_MILLIS;
   }

   public void takeDamage(float damage) {
      this.lastDamageMillis = nowMillis();
      sg.BotCombatPhysics.Split split = sg.BotCombatPhysics.splitAbsorption(damage, this.absorption);
      this.absorption = split.absorb();
      this.health = Math.max(0.0F, this.health - split.toHealth());
   }

   public boolean canConsumePotion() {
      return this.potions > 0 && elapsedMillis(this.lastPotionMillis) > POTION_REUSE_DELAY_MILLIS && elapsedMillis(this.lastUseInterruptionMillis) > POTION_INTERRUPTION_DELAY_MILLIS;
   }

   public boolean canSprint() {
      return this.foodLevel > 6;
   }

   public boolean isRegenerating() {
      return nowMillis() < this.regenerationUntilMillis;
   }

   public int goldenApples() {
      return this.goldenApples;
   }

   public long regenerationRemainingMillis() {
      long remaining = this.regenerationUntilMillis - nowMillis();
      return remaining < 0L ? 0L : remaining;
   }

   public int recentPearlUses() {
      return this.recentPearlUses;
   }

   public void reset() {
      this.health = RESET_HEALTH;
      this.absorption = 0.0F;
      this.foodLevel = 20;
      this.goldenApples = 8;
      this.potions = 3;
      this.pearls = 4;
      this.recentPearlUses = 0;
      this.lastGoldenAppleMillis = this.lastPotionMillis = this.lastPearlMillis = this.lastTacticChangeMillis = this.lastDamageMillis = this.lastNaturalHealMillis = this.lastHungerDrainMillis = 0L;
      this.lastUseInterruptionMillis = 0L;
      this.absorptionUntilMillis = this.regenerationUntilMillis = this.lastRegenerationPulseMillis = 0L;
      this.speedUntilMillis = 0L;
   }

   public float health() {
      return this.health;
   }

   public long sinceUseInterruptionMillis() {
      return elapsedMillis(this.lastUseInterruptionMillis);
   }

   public BotVitalsState() {
      this.health = INITIAL_HEALTH;
      this.foodLevel = 20;
      this.goldenApples = 8;
      this.potions = 3;
      this.pearls = 4;
      this.createdAtMillis = nowMillis();
   }

   public int potions() {
      return this.potions;
   }
}
