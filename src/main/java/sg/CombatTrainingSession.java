package sg;

import britva.client.util.rotation.neural.RotationRecorder;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientChunkCache;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class CombatTrainingSession {
   private static final double кл = 50.0;
   private static final double кХ = 97.0;
   private static final double кЦ = 3.0;
   private static final double къ = 11.0;
   private static final double кя = 4.0;
   private static final double кЭ = 5.0;
   private static final double кД = 3.0;
   public static final int яl = 10;
   private static final double к弟 = 100.0;
   private static final float е9 = 20.0F;
   private static final sg.CombatTrainingSession.Kit[] KITS = new sg.CombatTrainingSession.Kit[]{
      new sg.CombatTrainingSession.Kit(
         sg.CombatTrainingSession.NETHERITE_KIT_LABEL,
         Items.NETHERITE_SWORD,
         Items.NETHERITE_HELMET,
         Items.NETHERITE_CHESTPLATE,
         Items.NETHERITE_LEGGINGS,
         Items.NETHERITE_BOOTS,
         sg.CombatTrainingSession.NETHERITE_KIT_DAMAGE_MULTIPLIER
      ),
      new sg.CombatTrainingSession.Kit(
         sg.CombatTrainingSession.DIAMOND_KIT_LABEL,
         Items.DIAMOND_SWORD,
         Items.DIAMOND_HELMET,
         Items.DIAMOND_CHESTPLATE,
         Items.DIAMOND_LEGGINGS,
         Items.DIAMOND_BOOTS,
         sg.CombatTrainingSession.DIAMOND_KIT_DAMAGE_MULTIPLIER
      )
   };
   private static final int яВ = 80;
   private static final double кт = 12.0;
   private static final String[] DIFFICULTY_LABELS = new String[]{sg.CombatTrainingSession.CALM_DIFFICULTY_LABEL, sg.CombatTrainingSession.NORMAL_DIFFICULTY_LABEL, sg.CombatTrainingSession.HARD_DIFFICULTY_LABEL};
   private final Random random = new Random();
   private final List<sg.CombatTrainingSession.Panel> panels = new ArrayList<>();
   private final sg.CombatTrainingSession.Stats stats = new sg.CombatTrainingSession.Stats();
   private final RotationRecorder rotationRecorder = new RotationRecorder();
   private final sg.BotTrainingInventory trainingInventory = new sg.BotTrainingInventory();
   private boolean active;
   private boolean running;
   private int difficultyIndex = 1;
   private int kitIndex;
   private int ageTicks;
   private int exitTicks;
   private int botRespawnTicks;
   private int flashTicks;
   private int outsideRoomTicks;
   private sg.TrainingArenaBuilder room;
   private sg.TrainingArenaBuilder restoringRoom;
   private sg.CombatTrainingBot bot;
   private LocalPlayer player;
   private ClientLevel level;
   private float savedHealth;
   private int savedFoodLevel;
   private float savedSaturation;
   private boolean returnPositionSaved;
   private final sg.BotCombatPhysics.Wounds playerWounds = new sg.BotCombatPhysics.Wounds();
   private float lastAttackStrength;
   private static final Holder<MobEffect>[] RESTORABLE_EFFECTS = new Holder[]{MobEffects.MOVEMENT_SPEED, MobEffects.REGENERATION, MobEffects.ABSORPTION};
   private final MobEffectInstance[] savedEffects = new MobEffectInstance[RESTORABLE_EFFECTS.length];
   private boolean savedFlying;
   private int attackCooldownTicks = 999;
   private Vec3 origin = Vec3.ZERO;
   private Vec3 returnPosition = Vec3.ZERO;
   private Vec3 forwardDirection = new Vec3(1.0, 0.0, 0.0);
   private Vec3 rightDirection = new Vec3(0.0, 0.0, 1.0);
   private float playerHealth;
   private int ticksSincePlayerHit;
   private int lastNaturalHealTick;
   private int speedEffectExpiryTick;
   private float previousYaw;
   private float previousPitch;
   private final float[] recordingInputs;
   private int recordingInputTick;
   private float previousTargetYaw;
   private float previousTargetPitch;
   private int targetRotationTick;
   private static final double к7 = 3.0;
   private static final float INITIAL_PLAYER_HEALTH = 20.0F;
   private static final float PLAYER_MAXIMUM_HEALTH = 20.0F;
   private static final float INVALID_CRITICAL_DAMAGE_HIT_COUNT = 99.0F;
   private static final String NO_BOT_VITALS_LABEL = "-";
   private static final float BOT_ABSORPTION_LABEL_THRESHOLD = 0.5F;
   private static final String NO_BOT_TACTIC_LABEL = "-";
   private static final String RAGE_TACTIC_LABEL = "напор";
   private static final String NEUTRAL_TACTIC_LABEL = "размен";
   private static final String DEFENSIVE_TACTIC_LABEL = "оборона";
   private static final String HEAL_TACTIC_LABEL = "ест";
   private static final String ESCAPE_TACTIC_LABEL = "уходит";
   private static final String NO_BOT_SUPPLIES_LABEL = "-";
   private static final String NO_BOT_ATTACK_STYLE_LABEL = "-";
   private static final String CRITICAL_ATTACK_STYLE_LABEL = "крит";
   private static final String SPRINT_ATTACK_STYLE_LABEL = "спринт";
   private static final String TRADE_ATTACK_STYLE_LABEL = "размен";
   private static final String BOT_AIRBORNE_LABEL = "  ЛЕТИТ";
   private static final float TRANSITION_DURATION_TICKS = 10.0F;
   private static final double ROOM_HEIGHT_ABOVE_PLAYER = 100.0;
   private static final double ROOM_CEILING_MARGIN = 11.0;
   private static final double ROOM_FLOOR_MARGIN = 4.0;
   private static final double ORIGIN_X_CENTER = 0.5;
   private static final double ORIGIN_Z_CENTER = 0.5;
   private static final double ROOM_ORIGIN_FORWARD_OFFSET = 47.0;
   private static final double ROOM_HALF_WIDTH = 50.0;
   private static final double ROOM_LENGTH = 97.0;
   private static final double ROOM_FLOOR_DEPTH = 3.0;
   private static final double ROOM_HEIGHT = 11.0;
   private static final double ROOM_SIDE_MARGIN = 4.0;
   private static final double ROOM_LOBBY_DEPTH = 5.0;
   private static final double ROOM_WALL_THICKNESS = 3.0;
   private static final float START_PLAYER_HEALTH = 20.0F;
   private static final double RUN_PANEL_RIGHT_OFFSET = -2.55;
   private static final double DIFFICULTY_PANEL_RIGHT_OFFSET = -0.85;
   private static final double KIT_PANEL_RIGHT_OFFSET = 0.85;
   private static final double RECORDING_PANEL_RIGHT_OFFSET = 2.55;
   private static final double PANEL_FORWARD_OFFSET = -6.92;
   private static final double PANEL_HEIGHT = 1.5;
   private static final double PANEL_HALF_WIDTH = 0.56;
   private static final double PANEL_HALF_HEIGHT = 0.4;
   private static final double PANEL_HALF_DEPTH = 0.06;
   private static final double BUILDING_FALL_RECOVERY_OFFSET = 0.5;
   private static final double ROOM_CONTAINS_Y_OFFSET = 0.1;
   private static final float REGENERATION_HEALTH_CAP = 20.0F;
   private static final float REGENERATION_HEAL_CAP = 20.0F;
   private static final float NATURAL_HEALTH_CAP = 20.0F;
   private static final float NATURAL_HEAL_CAP = 20.0F;
   private static final float MINIMUM_DISPLAY_HEALTH = 0.5F;
   private static final String ROOM_BUILD_MILLIS_FORMAT = "%.1f";
   private static final double TARGET_YAW_QUARTER_TURN = 90.0;
   private static final double MAXIMUM_RECORDING_DISTANCE = 12.0;
   private static final float RECORDING_ATTACK_PARTIAL_TICK = 0.5F;
   private static final float ATTACK_INPUT_PARTIAL_TICK = 0.5F;
   private static final double MAXIMUM_PANEL_INTERACTION_DISTANCE = 5.0;
   private static final double NO_PANEL_INTERACTION_HIT = -1.0;
   private static final double ATTACK_ENTITY_BOUNDS_EXPANSION = 0.1;
   private static final double NO_ENTITY_ATTACK_HIT = -1.0;
   private static final double MAXIMUM_ATTACK_DISTANCE = 3.0;
   private static final double BASE_KNOCKBACK_STRENGTH = 0.4;
   private static final double SPRINT_KNOCKBACK_STRENGTH = 0.5;
   private static final float RESPAWN_PLAYER_HEALTH = 20.0F;
   private static final float SWEEP_DIRECTION_X_RADIANS = (float) (Math.PI / 180.0);
   private static final float SWEEP_DIRECTION_Z_RADIANS = (float) (Math.PI / 180.0);
   private static final double SWEEP_PARTICLE_HEIGHT = 0.5;
   private static final String TRAINING_PANEL_ACTIVE_LABEL = "Учусь";
   private static final String TRAINING_PANEL_IDLE_LABEL = "Учить";
   private static final String PAUSE_PANEL_LABEL = "Пауза";
   private static final String START_PANEL_LABEL = "Старт";
   private static final String NETHERITE_KIT_LABEL = "Незерка";
   private static final float NETHERITE_KIT_DAMAGE_MULTIPLIER = 2.11F;
   private static final String DIAMOND_KIT_LABEL = "Алмазка";
   private static final float DIAMOND_KIT_DAMAGE_MULTIPLIER = 1.89F;
   private static final String CALM_DIFFICULTY_LABEL = "Спокойно";
   private static final String NORMAL_DIFFICULTY_LABEL = "Норма";
   private static final String HARD_DIFFICULTY_LABEL = "Жёстко";

   public List<sg.CombatTrainingSession.Panel> getPanels() {
      return this.panels;
   }

   private void recordRotationFrame(LocalPlayer player, Vec3 eyePosition) {
      float yaw = player.getYRot();
      float pitch = player.getXRot();
      float yawDelta = Mth.wrapDegrees(yaw - this.previousYaw);
      float pitchDelta = pitch - this.previousPitch;
      this.previousYaw = yaw;
      this.previousPitch = pitch;
      if (this.recordingInputTick >= 0 && this.recordingInputTick == this.ageTicks - 1) {
         this.rotationRecorder
            .recordFrame(
               this.recordingInputTick,
               this.recordingInputs[0],
               this.recordingInputs[1],
               this.recordingInputs[2],
               this.recordingInputs[3],
               this.recordingInputs[4],
               this.recordingInputs[5],
               this.recordingInputs[6] != 0.0F,
               this.recordingInputs[7],
               this.recordingInputs[8],
               this.recordingInputs[9],
               yawDelta,
               pitchDelta
            );
      }

      this.recordingInputTick = -1;
      if (this.running && this.bot != null && !this.bot.isDead() && !this.isPlayerInLobby()) {
         Vec3 targetPosition = this.bot.getBoundingBoxCenter();
         double deltaX = targetPosition.x - eyePosition.x;
         double deltaY = targetPosition.y - eyePosition.y;
         double deltaZ = targetPosition.z - eyePosition.z;
         double horizontalDistance = Math.sqrt(
            deltaX * deltaX + deltaZ * deltaZ
         );
         double distance = Math.sqrt(
            deltaX * deltaX
               + deltaY * deltaY
               + deltaZ * deltaZ
         );
         float targetYaw = (float)(Math.toDegrees(Math.atan2(deltaZ, deltaX)) - TARGET_YAW_QUARTER_TURN);
         float targetPitch = (float)(-Math.toDegrees(Math.atan2(deltaY, horizontalDistance)));
         boolean consecutiveFrame = this.targetRotationTick == this.ageTicks - 1;
         float targetYawDelta = consecutiveFrame ? Mth.wrapDegrees(targetYaw - this.previousTargetYaw) : 0.0F;
         float targetPitchDelta = consecutiveFrame ? targetPitch - this.previousTargetPitch : 0.0F;
         this.previousTargetYaw = targetYaw;
         this.previousTargetPitch = targetPitch;
         this.targetRotationTick = this.ageTicks;
         if (!(distance > MAXIMUM_RECORDING_DISTANCE)) {
            this.recordingInputs[0] = Mth.wrapDegrees(targetYaw - yaw);
            this.recordingInputs[1] = targetPitch - pitch;
            this.recordingInputs[2] = (float)distance;
            this.recordingInputs[3] = (float)this.bot.getMovementDistance();
            this.recordingInputs[4] = targetYawDelta;
            this.recordingInputs[5] = targetPitchDelta;
            this.recordingInputs[6] = !player.onGround() && player.getDeltaMovement().y < 0.0 ? 1.0F : 0.0F;
            this.recordingInputs[7] = player.fallDistance;
            this.recordingInputs[8] = this.bot.getEffectiveHealth();
            this.recordingInputs[9] = player.getAttackStrengthScale(RECORDING_ATTACK_PARTIAL_TICK);
            this.recordingInputTick = this.ageTicks;
         }
      }
   }

   sg.BotCombatPhysics.Hit applyBotAttack(
      sg.CombatTrainingBot bot,
      LocalPlayer player,
      float attackStrength,
      boolean critical,
      boolean sprinting
   ) {
      double[] horizontalDelta = sg.BotCombatPhysics.horizontalDelta(
         player.getX(), player.getZ(), bot.getPosition().x, bot.getPosition().z
      );
      double deltaX = horizontalDelta[0];
      double deltaZ = horizontalDelta[1];
      boolean sprintKnockback = sg.BotCombatPhysics.isSprintKnockback(attackStrength, sprinting);
      if (sprintKnockback) {
         playPlayerSound(player, SoundEvents.PLAYER_ATTACK_KNOCKBACK);
      }

      boolean sweep = sg.BotCombatPhysics.isSweepHit(
         attackStrength,
         critical,
         sprintKnockback,
         bot.getEntity().onGround(),
         bot.getEntity().getDeltaMovement().horizontalDistanceSqr(),
         bot.getEntity().getSpeed(),
         bot.getEntity().getMainHandItem().is(ItemTags.SWORDS)
      );
      float damage = sg.BotCombatPhysics.attackDamage(this.getKit().hit(), attackStrength, 1.0F, critical);
      sg.BotCombatPhysics.Hit hit = this.playerWounds.applyDamage(damage);
      if (hit.landed()) {
         sg.BotCombatPhysics.Split absorptionSplit = sg.BotCombatPhysics.splitAbsorption(
            hit.damage(), player.getAbsorptionAmount()
         );
         player.setAbsorptionAmount(absorptionSplit.absorb());
         this.playerHealth = Math.max(0.0F, this.playerHealth - absorptionSplit.toHealth());
         this.ticksSincePlayerHit = 0;
         this.stats.recordPlayerHit();
      }

      Vec3 velocity = player.getDeltaMovement();
      boolean knockbackApplied = false;
      double knockbackResistance = player.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE);
      if (hit.full()) {
         double[] baseKnockback = sg.BotCombatPhysics.knockback(
            velocity.x,
            velocity.y,
            velocity.z,
            player.onGround(),
            BASE_KNOCKBACK_STRENGTH,
            knockbackResistance,
            deltaX,
            deltaZ
         );
         player.setDeltaMovement(baseKnockback[0], baseKnockback[1], baseKnockback[2]);
         player.animateHurt(sg.BotCombatPhysics.hurtDirection(deltaX, deltaZ, player.getYRot()));
         this.playerWounds.hurtDirection = player.getHurtDir();
         knockbackApplied = true;
         playPlayerSound(player, SoundEvents.PLAYER_HURT);
      }

      if (sprintKnockback && hit.landed()) {
         Vec3 sprintVelocity = player.getDeltaMovement();
         double[] sprintDirection = sg.BotCombatPhysics.knockbackDirection(bot.getYaw());
         double[] sprintImpulse = sg.BotCombatPhysics.knockback(
            sprintVelocity.x,
            sprintVelocity.y,
            sprintVelocity.z,
            player.onGround(),
            SPRINT_KNOCKBACK_STRENGTH,
            knockbackResistance,
            sprintDirection[0],
            sprintDirection[1]
         );
         player.setDeltaMovement(sprintImpulse[0], sprintImpulse[1], sprintImpulse[2]);
         knockbackApplied = true;
      }

      if (knockbackApplied) {
         player.hurtMarked = true;
      }

      switch (sg.BotCombatPhysics.classifyBlow(attackStrength, critical, sweep, hit.landed())) {
         case CRIT:
            playPlayerSound(player, SoundEvents.PLAYER_ATTACK_CRIT);
            break;
         case SWEEP:
            playPlayerSound(player, SoundEvents.PLAYER_ATTACK_SWEEP);
            spawnSweepParticle(bot.getEntity());
            break;
         case STRONG:
            playPlayerSound(player, SoundEvents.PLAYER_ATTACK_STRONG);
            break;
         case WEAK:
            playPlayerSound(player, SoundEvents.PLAYER_ATTACK_WEAK);
            break;
         case NODAMAGE:
            playPlayerSound(player, SoundEvents.PLAYER_ATTACK_NODAMAGE);
      }

      if (this.playerHealth <= 0.0F) {
         this.playerHealth = RESPAWN_PLAYER_HEALTH;
         this.playerWounds.reset();
         player.setAbsorptionAmount(0.0F);
         player.removeEffect(MobEffects.ABSORPTION);
         player.removeEffect(MobEffects.REGENERATION);
         this.stats.recordPlayerDefeated();
         this.removeBot();
         this.botRespawnTicks = 25;
      }

      return hit;
   }

   public RotationRecorder getRotationRecorder() {
      return this.rotationRecorder;
   }

   void scheduleSpeedEffectExpiry() {
      this.speedEffectExpiryTick = this.ageTicks + 3600;
   }

   public void attackOrActivatePanel() {
      if (this.active && this.exitTicks <= 0) {
         LocalPlayer player = this.player;
         if (player != null) {
            this.lastAttackStrength = player.getAttackStrengthScale(ATTACK_INPUT_PARTIAL_TICK);
            player.resetAttackStrengthTicker();
            this.attackCooldownTicks = 0;
            Vec3 eyePosition = player.getEyePosition();
            Vec3 lookDirection = player.getLookAngle();
            if (this.room.containsLobby(player.position())) {
               sg.CombatTrainingSession.Panel selectedPanel = null;
               double nearestDistance = MAXIMUM_PANEL_INTERACTION_DISTANCE;

               for (sg.CombatTrainingSession.Panel panel : this.panels) {
                  double hitDistance = sg.RayIntersections.intersectAabb(eyePosition, lookDirection, panel.bounds);
                  if (hitDistance != NO_PANEL_INTERACTION_HIT && !(hitDistance >= nearestDistance)) {
                     nearestDistance = hitDistance;
                     selectedPanel = panel;
                  }
               }

               if (selectedPanel != null) {
                  selectedPanel.activate();
               }
            } else if (this.bot != null && !this.bot.isDead()) {
               this.stats.recordAttackAttempt();
               double botHitDistance = sg.RayIntersections.intersectAabb(
                  eyePosition,
                  lookDirection,
                  this.bot.getEntity().getBoundingBox().inflate(ATTACK_ENTITY_BOUNDS_EXPANSION)
               );
               if (botHitDistance != NO_ENTITY_ATTACK_HIT && !(botHitDistance > MAXIMUM_ATTACK_DISTANCE)) {
                  if (!this.isAttackBlockedByWorld(player, eyePosition, lookDirection, botHitDistance)) {
                     boolean sprinting = player.isSprinting();
                     boolean critical = sg.BotCombatPhysics.isCriticalHit(
                        this.lastAttackStrength,
                        player.onGround(),
                        player.fallDistance,
                        player.onClimbable(),
                        player.isInWater(),
                        player.hasEffect(MobEffects.BLINDNESS),
                        player.isPassenger(),
                        sprinting
                     );
                     boolean sprintKnockback = sg.BotCombatPhysics.isSprintKnockback(this.lastAttackStrength, sprinting);
                     if (sprintKnockback) {
                        playPlayerSound(player, SoundEvents.PLAYER_ATTACK_KNOCKBACK);
                     }

                     boolean sweep = sg.BotCombatPhysics.isSweepHit(
                        this.lastAttackStrength,
                        critical,
                        sprintKnockback,
                        player.onGround(),
                        player.getKnownMovement().horizontalDistanceSqr(),
                        player.getSpeed(),
                        player.getMainHandItem().is(ItemTags.SWORDS)
                     );
                     float damage = sg.BotCombatPhysics.attackDamage(
                        this.getKit().hit(), this.lastAttackStrength, getHeldWeapon(player).damageScale(), critical
                     );
                     sg.BotCombatPhysics.Hit hit = this.bot
                        .takeDamage(damage, player.getYRot(), sprintKnockback, critical);
                     if (sprintKnockback && hit.landed()) {
                        Vec3 velocity = player.getDeltaMovement();
                        double[] dampedVelocity = sg.BotCombatPhysics.dampSprintMomentum(
                           velocity.x, velocity.y, velocity.z
                        );
                        player.setDeltaMovement(
                           dampedVelocity[0], dampedVelocity[1], dampedVelocity[2]
                        );
                        player.setSprinting(false);
                     }

                     switch (sg.BotCombatPhysics.classifyBlow(this.lastAttackStrength, critical, sweep, hit.landed())) {
                        case CRIT:
                           playPlayerSound(player, SoundEvents.PLAYER_ATTACK_CRIT);
                           break;
                        case SWEEP:
                           playPlayerSound(player, SoundEvents.PLAYER_ATTACK_SWEEP);
                           spawnSweepParticle(player);
                           break;
                        case STRONG:
                           playPlayerSound(player, SoundEvents.PLAYER_ATTACK_STRONG);
                           break;
                        case WEAK:
                           playPlayerSound(player, SoundEvents.PLAYER_ATTACK_WEAK);
                           break;
                        case NODAMAGE:
                           playPlayerSound(player, SoundEvents.PLAYER_ATTACK_NODAMAGE);
                     }

                     if (hit.landed()) {
                        this.stats.recordLandedAttack(this.difficultyIndex);
                        if (this.bot.isDead()) {
                           this.stats.recordBotDefeated();
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private void removeBot() {
      if (this.bot != null) {
         this.bot.remove();
         this.bot = null;
      }
   }

   static void removeEffectAndModifiers(LivingEntity entity, Holder<MobEffect> effect) {
      entity.removeEffect(effect);
      effect.value().removeAttributeModifiers(entity.getAttributes());
   }

   private boolean isAttackBlockedByWorld(LocalPlayer player, Vec3 rayStart, Vec3 rayDirection, double hitDistance) {
      if (player.level() == null) {
         return false;
      }

      Vec3 rayEnd = rayStart.add(rayDirection.scale(hitDistance));
      BlockHitResult hit = player.level()
         .clip(new ClipContext(rayStart, rayEnd, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
      return hit.getType() != HitResult.Type.MISS;
   }

   private void createPanels() {
      this.panels.clear();
      this.panels.add(this.createPanel(RUN_PANEL_RIGHT_OFFSET, () -> this.running ? PAUSE_PANEL_LABEL : START_PANEL_LABEL, () -> {
         this.running = !this.running;
         if (this.running) {
            this.botRespawnTicks = 8;
         } else {
            this.removeBot();
         }
      }));
      this.panels.add(this.createPanel(DIFFICULTY_PANEL_RIGHT_OFFSET, () -> DIFFICULTY_LABELS[this.difficultyIndex], () -> this.difficultyIndex = (this.difficultyIndex + 1) % DIFFICULTY_LABELS.length));
      this.panels.add(this.createPanel(KIT_PANEL_RIGHT_OFFSET, () -> KITS[this.kitIndex].name(), () -> {
         this.kitIndex = (this.kitIndex + 1) % KITS.length;
         this.removeBot();
         this.botRespawnTicks = 10;
         if (this.player != null) {
            this.trainingInventory.installKit(this.player, KITS[this.kitIndex]);
         }
      }));
      this.panels.add(this.createPanel(RECORDING_PANEL_RIGHT_OFFSET, () -> this.rotationRecorder.isTraining() ? TRAINING_PANEL_ACTIVE_LABEL : TRAINING_PANEL_IDLE_LABEL, this.rotationRecorder::trainAsync));
   }

   private static sg.BotCombatPhysics.Weapon getHeldWeapon(LocalPlayer player) {
      if (player.getMainHandItem().isEmpty()) {
         return sg.BotCombatPhysics.Weapon.FIST;
      } else {
         Item item = player.getMainHandItem().getItem();
         if (item instanceof SwordItem) {
            return sg.BotCombatPhysics.Weapon.SWORD;
         } else {
            return item instanceof AxeItem ? sg.BotCombatPhysics.Weapon.AXE : sg.BotCombatPhysics.Weapon.OTHER;
         }
      }
   }

   public String getBotTacticLabel() {
      if (this.bot != null && !this.bot.isDead()) {
         return switch (this.bot.getCurrentTactic()) {
            case RAGE -> RAGE_TACTIC_LABEL;
            case NEUTRAL -> NEUTRAL_TACTIC_LABEL;
            case DEFENSIVE -> DEFENSIVE_TACTIC_LABEL;
            case HEAL -> HEAL_TACTIC_LABEL;
            case ESCAPE -> ESCAPE_TACTIC_LABEL;
         };
      } else {
         return NO_BOT_TACTIC_LABEL;
      }
   }

   static void replaceEffectAndModifiers(
      LivingEntity entity, Holder<MobEffect> effect, int durationTicks, int amplifier
   ) {
      removeEffectAndModifiers(entity, effect);
      applyEffectAndModifiers(entity, effect, durationTicks, amplifier);
   }

   static void applyEffectAndModifiers(LivingEntity entity, Holder<MobEffect> effect, int durationTicks, int amplifier) {
      entity.addEffect(new MobEffectInstance(effect, durationTicks, amplifier));
      effect.value().removeAttributeModifiers(entity.getAttributes());
      effect.value().addAttributeModifiers(entity.getAttributes(), amplifier);
   }

   public String getBotVitalsLabel() {
      if (this.bot != null && !this.bot.isDead()) {
         sg.BotVitalsState vitals = this.bot.getVitals();
         String absorptionText = vitals.absorption() > BOT_ABSORPTION_LABEL_THRESHOLD ? " +" + (int)Math.ceil(vitals.absorption()) : "";
         return (int)Math.ceil(vitals.health()) + absorptionText + "  еда " + vitals.foodLevel();
      } else {
         return NO_BOT_VITALS_LABEL;
      }
   }

   private static void updateFallDistance(LocalPlayer player) {
      if (!player.onGround() && !player.getAbilities().flying) {
         double verticalDelta = player.getY() - player.yOld;
         if (verticalDelta < 0.0) {
            player.fallDistance -= (float)verticalDelta;
         }
      } else {
         player.fallDistance = 0.0F;
      }
   }

   public String getBotAttackStyleLabel() {
      if (this.bot != null && !this.bot.isDead()) {
         String styleLabel = switch (this.bot.getCurrentTrick()) {
            case CRIT -> CRITICAL_ATTACK_STYLE_LABEL;
            case SPRINT -> SPRINT_ATTACK_STYLE_LABEL;
            case TRADE -> TRADE_ATTACK_STYLE_LABEL;
         };
         String speedEffectText = this.bot.getSpeedEffectSeconds() > 0 ? "  ск " + this.bot.getSpeedEffectSeconds() + "с" : "";
         return styleLabel + "  р" + this.bot.getReactionTicks() + (this.bot.isKnockbackStaggered() ? BOT_AIRBORNE_LABEL : "") + speedEffectText;
      } else {
         return NO_BOT_ATTACK_STYLE_LABEL;
      }
   }

   public CombatTrainingSession() {
      this.playerHealth = INITIAL_PLAYER_HEALTH;
      this.recordingInputs = new float[10];
      this.recordingInputTick = -1;
      this.targetRotationTick = -1;
   }

   void savePlayerVitals(float health, int foodLevel, float saturation) {
      this.savedHealth = health;
      this.savedFoodLevel = foodLevel;
      this.savedSaturation = saturation;
   }

   public String getBotSuppliesLabel() {
      if (this.bot != null && !this.bot.isDead()) {
         sg.BotVitalsState vitals = this.bot.getVitals();
         return "жем " + vitals.pearls() + "  ябл " + vitals.goldenApples() + "  зел " + vitals.potions();
      } else {
         return NO_BOT_SUPPLIES_LABEL;
      }
   }

   public boolean isRunning() {
      return this.running;
   }

   public float getPlayerHealth() {
      return this.playerHealth;
   }

   public sg.TrainingArenaBuilder getRoom() {
      return this.room;
   }

   public String getDifficultyLabel() {
      return DIFFICULTY_LABELS[this.difficultyIndex];
   }

   public boolean isTrainingBot(Entity entity) {
      return this.bot != null && entity == this.bot.getEntity();
   }

   public boolean isPlayerInLobby() {
      return this.active && this.room != null && this.player != null && this.room.containsLobby(this.player.position());
   }

   public sg.CombatTrainingSession.Kit getKit() {
      return KITS[this.kitIndex];
   }

   private static void spawnSweepParticle(LivingEntity entity) {
      double directionX = -Mth.sin(entity.getYRot() * SWEEP_DIRECTION_X_RADIANS);
      double directionZ = Mth.cos(entity.getYRot() * SWEEP_DIRECTION_Z_RADIANS);
      if (entity.level() != null) {
         entity.level()
            .addParticle(
               ParticleTypes.SWEEP_ATTACK,
               entity.getX() + directionX,
               entity.getY(SWEEP_PARTICLE_HEIGHT),
               entity.getZ() + directionZ,
               directionX,
               0.0,
               directionZ
            );
      }
   }

   Vec3 getPredictedPearlLanding() {
      return this.trainingInventory.predictedPearlLanding();
   }

   public boolean isTrainingPlayer(Entity entity) {
      return this.active && entity != null && entity == this.player;
   }

   public float getTransitionProgress(float partialTick) {
      if (!this.active) {
         return 0.0F;
      }

      float transitionTicks = this.exitTicks > 0 ? this.exitTicks - partialTick : this.ageTicks + partialTick;
      return Mth.clamp(transitionTicks / TRANSITION_DURATION_TICKS, 0.0F, 1.0F);
   }

   float getRemainingCriticalHits() {
      float criticalDamage = sg.BotCombatPhysics.attackDamage(this.getKit().hit(), 1.0F, 1.0F, true);
      if (criticalDamage <= 0.0F) {
         return INVALID_CRITICAL_DAMAGE_HIT_COUNT;
      }

      float totalHealth = this.playerHealth + (this.player == null ? 0.0F : this.player.getAbsorptionAmount());
      return totalHealth / criticalDamage;
   }

   public void stop() {
      if (this.restoringRoom != null && this.room != null) {
         Minecraft minecraft = Minecraft.getInstance();
         if (this.restoringRoom.level() == minecraft.level && minecraft.level != null) {
            while (!this.restoringRoom.restoreBatch(minecraft.level)) {
            }
         }

         this.restoringRoom = null;
      }

      if (this.room != null) {
         this.restoringRoom = this.room;
      }

      if (this.active && this.player != null) {
         this.trainingInventory.restoreInventory(this.player);
         this.player.setHealth(this.savedHealth);
         this.player.getFoodData().setFoodLevel(this.savedFoodLevel);
         this.player.getFoodData().setSaturation(this.savedSaturation);

         for (int effectIndex = 0; effectIndex < RESTORABLE_EFFECTS.length; effectIndex++) {
            removeEffectAndModifiers(this.player, RESTORABLE_EFFECTS[effectIndex]);
            if (this.savedEffects[effectIndex] != null) {
               int remainingDuration = this.savedEffects[effectIndex].getDuration() - this.ageTicks;
               if (remainingDuration > 0) {
                  applyEffectAndModifiers(
                     this.player,
                     RESTORABLE_EFFECTS[effectIndex],
                     remainingDuration,
                     this.savedEffects[effectIndex].getAmplifier()
                  );
               }
            }

            this.savedEffects[effectIndex] = null;
         }

         this.player.setAbsorptionAmount(0.0F);
         this.player.getAbilities().flying = this.savedFlying;
         if (this.returnPositionSaved) {
            this.teleportPlayer(this.player, this.returnPosition);
         }
      }

      this.room = null;
      this.level = null;
      this.player = null;
      this.returnPositionSaved = false;
      this.speedEffectExpiryTick = 0;
      this.active = false;
      this.running = false;
      this.exitTicks = 0;
      this.panels.clear();
      this.playerWounds.reset();
      this.removeBot();
      this.rotationRecorder.stopRecording();
   }

   public int getAttackCooldownTicks() {
      return this.attackCooldownTicks;
   }

   public float getPlayerMaximumHealth() {
      return PLAYER_MAXIMUM_HEALTH;
   }

   int getRemainingPearlTicks() {
      return this.trainingInventory.remainingPearlTicks();
   }

   public boolean isActive() {
      return this.active;
   }

   public void tick() {
      if (this.restoringRoom != null) {
         Minecraft restoreMinecraft = Minecraft.getInstance();
         if (restoreMinecraft.level == null || this.restoringRoom.level() != restoreMinecraft.level) {
            this.restoringRoom = null;
         } else if (this.restoringRoom.restoreBatch(restoreMinecraft.level)) {
            this.restoringRoom = null;
         }
      }

      if (this.active) {
         Minecraft minecraft = Minecraft.getInstance();
         LocalPlayer player = minecraft.player;
         if (player != null
            && minecraft.level != null
            && player == this.player
            && minecraft.level == this.level) {
            this.ageTicks++;
            this.attackCooldownTicks = Math.min(999, this.attackCooldownTicks + 1);
            this.playerWounds.tick();
            player.hurtTime = this.playerWounds.hurtTime;
            player.hurtDuration = this.playerWounds.hurtDuration;
            if (this.speedEffectExpiryTick > 0 && this.ageTicks >= this.speedEffectExpiryTick) {
               this.speedEffectExpiryTick = 0;
               removeEffectAndModifiers(player, MobEffects.MOVEMENT_SPEED);
            }

            if (this.room != null && !this.room.isBuildComplete()) {
               this.room.buildBatch(minecraft.level);
               if (this.room.isBuildComplete()) {
                  this.logRoomBuild(minecraft.level);
               }
            }

            if (this.exitTicks > 0 && --this.exitTicks <= 0) {
               this.stop();
            } else {
               if (!this.room.isBuildComplete()) {
                  this.outsideRoomTicks = 0;
                  player.fallDistance = 0.0F;
                  if (player.getY() < this.origin.y - BUILDING_FALL_RECOVERY_OFFSET) {
                     this.teleportPlayer(player, this.origin);
                  }
               } else {
                  this.outsideRoomTicks = this.room.containsActiveArea(player.position().add(0.0, ROOM_CONTAINS_Y_OFFSET, 0.0)) ? 0 : this.outsideRoomTicks + 1;
                  if (this.outsideRoomTicks > 10) {
                     this.stop();
                     return;
                  }

                  updateFallDistance(player);
               }

               if (this.flashTicks > 0) {
                  this.flashTicks--;
               }

               Vec3 eyePosition = player.getEyePosition();
               Vec3 lookDirection = player.getLookAngle();
               boolean inLobby = this.room.containsLobby(player.position());

               for (sg.CombatTrainingSession.Panel panel : this.panels) {
                  panel.tickHover(eyePosition, lookDirection, inLobby);
               }

               this.recordRotationFrame(player, eyePosition);
               this.trainingInventory.tick(this, player);
               if (player.hasEffect(MobEffects.REGENERATION) && this.playerHealth < REGENERATION_HEALTH_CAP && this.ageTicks % 25 == 0) {
                  this.playerHealth = Math.min(REGENERATION_HEAL_CAP, this.playerHealth + 1.0F);
               }

               if (++this.ticksSincePlayerHit > 80 && this.playerHealth < NATURAL_HEALTH_CAP && this.ageTicks - this.lastNaturalHealTick >= 80 && player.getFoodData().getFoodLevel() >= 18) {
                  this.lastNaturalHealTick = this.ageTicks;
                  this.playerHealth = Math.min(NATURAL_HEAL_CAP, this.playerHealth + 1.0F);
               }

               player.setHealth(Math.max(MINIMUM_DISPLAY_HEALTH, this.playerHealth));
               if (this.ageTicks % 600 == 0 && player.getFoodData().getFoodLevel() > 0) {
                  player.getFoodData().setFoodLevel(player.getFoodData().getFoodLevel() - 1);
               }

               if (this.running && !inLobby) {
                  sg.BotCombatDifficulty difficulty = sg.BotCombatDifficulty.of(this.difficultyIndex);
                  if (this.bot == null && --this.botRespawnTicks <= 0) {
                     this.bot = new sg.CombatTrainingBot(
                        this, minecraft.level, player, this.random, difficulty, KITS[this.kitIndex]
                     );
                  }

                  if (this.bot != null && !this.bot.tick(this, player, difficulty)) {
                     this.removeBot();
                     this.botRespawnTicks = 22;
                  }
               } else if (this.bot != null) {
                  this.bot.stopMovement();
               }
            }
         } else {
            this.stop();
         }
      }
   }

   private void logRoomBuild(ClientLevel level) {
      if (this.room != null) {
         int chunkRadius = -1;
         if (level.getChunkSource() instanceof ClientChunkCache chunkCache) {
            chunkRadius = chunkCache.britvaChunkRadius() - 3;
         }

         System.out
            .println(
               "[НейроБуст] комната: план "
                  + this.room.queuedBlockCount()
                  + ", поставлено "
                  + this.room.placedBlockCount()
                  + ", потеряно "
                  + this.room.skippedBlockCount()
                  + ", за "
                  + String.format(Locale.ROOT, ROOM_BUILD_MILLIS_FORMAT, this.room.buildTimeMillis())
                  + " мс, серверный радиус чанков "
                  + chunkRadius
            );
         if (!this.room.isReady()) {
            System.out
               .println(
                  "[НейроБуст] комната встала НЕ ЦЕЛИКОМ: "
                     + this.room.skippedBlockCount()
                     + " блоков пришлись на неподгруженные чанки. Радиуса "
                     + chunkRadius
                     + " не хватает, нужно минимум 4."
               );
         }
      }
   }

   public boolean usePearl() {
      return this.active && this.player != null ? this.trainingInventory.usePearl(this, this.player) : false;
   }

   public boolean usesTacticalCombatPlanner() {
      return true;
   }

   public void start() {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.player != null && minecraft.level != null) {
         if (this.restoringRoom != null) {
            if (this.restoringRoom.level() == minecraft.level) {
               while (!this.restoringRoom.restoreBatch(minecraft.level)) {
               }
            }

            this.restoringRoom = null;
         }

         this.returnPosition = minecraft.player.position();
         this.returnPositionSaved = true;
         double originY = Math.floor(Math.min(this.returnPosition.y + ROOM_HEIGHT_ABOVE_PLAYER, minecraft.level.getMaxY() - ROOM_CEILING_MARGIN - ROOM_FLOOR_MARGIN));
         Direction direction = Direction.fromYRot(minecraft.player.getYRot());
         this.forwardDirection = direction.getUnitVec3();
         this.rightDirection = direction.getClockWise().getUnitVec3();
         double originX = Math.floor(this.returnPosition.x) + ORIGIN_X_CENTER;
         double originZ = Math.floor(this.returnPosition.z) + ORIGIN_Z_CENTER;
         this.origin = new Vec3(originX, originY, originZ).subtract(this.forwardDirection.scale(ROOM_ORIGIN_FORWARD_OFFSET));
         this.room = new sg.TrainingArenaBuilder(this.origin, this.forwardDirection, this.rightDirection, ROOM_HALF_WIDTH, ROOM_LENGTH, ROOM_FLOOR_DEPTH, ROOM_HEIGHT, ROOM_SIDE_MARGIN, ROOM_LOBBY_DEPTH, ROOM_WALL_THICKNESS);
         this.room.start(minecraft.level);
         this.teleportPlayer(minecraft.player, this.origin);
         this.createPanels();
         this.stats.reset();
         this.removeBot();
         this.running = false;
         this.botRespawnTicks = 0;
         this.ageTicks = 0;
         this.exitTicks = 0;
         this.playerHealth = START_PLAYER_HEALTH;
         this.ticksSincePlayerHit = 0;
         this.speedEffectExpiryTick = 0;
         this.previousYaw = minecraft.player.getYRot();
         this.previousPitch = minecraft.player.getXRot();
         this.recordingInputTick = -1;
         this.targetRotationTick = -1;
         this.savedHealth = minecraft.player.getHealth();
         this.savedFoodLevel = minecraft.player.getFoodData().getFoodLevel();
         this.savedSaturation = minecraft.player.getFoodData().getSaturationLevel();

         for (int effectIndex = 0; effectIndex < RESTORABLE_EFFECTS.length; effectIndex++) {
            MobEffectInstance effect = minecraft.player.getEffect(RESTORABLE_EFFECTS[effectIndex]);
            this.savedEffects[effectIndex] = effect == null
               ? null
               : new MobEffectInstance(effect);
         }

         this.savedFlying = minecraft.player.getAbilities().flying;
         this.trainingInventory.installKit(minecraft.player, KITS[this.kitIndex]);
         this.rotationRecorder.startRecording();
         this.player = minecraft.player;
         this.level = minecraft.level;
         this.playerWounds.reset();
         this.active = true;
      }
   }

   float getRecentDamageRatio() {
      if (this.playerWounds.invulnerableTicks <= 10) {
         return 0.0F;
      }

      float criticalDamage = sg.BotCombatPhysics.attackDamage(this.getKit().hit(), 1.0F, 1.0F, true);
      return criticalDamage <= 0.0F ? 0.0F : Math.min(1.0F, this.playerWounds.lastDamage / criticalDamage);
   }

   public sg.CombatTrainingSession.Stats getStats() {
      return this.stats;
   }

   private void teleportPlayer(LocalPlayer player, Vec3 position) {
      player.setDeltaMovement(Vec3.ZERO);
      player.setPos(position.x, position.y, position.z);
      player.xOld = position.x;
      player.yOld = position.y;
      player.zOld = position.z;
      player.xo = position.x;
      player.yo = position.y;
      player.zo = position.z;
      player.fallDistance = 0.0F;
   }

   private static void playPlayerSound(LocalPlayer player, SoundEvent sound) {
      player.level()
         .playLocalSound(
            player.getX(),
            player.getY(),
            player.getZ(),
            sound,
            SoundSource.PLAYERS,
            1.0F,
            1.0F,
            false
         );
   }

   private sg.CombatTrainingSession.Panel createPanel(double rightOffset, Supplier<String> labelSupplier, Runnable action) {
      double forwardOffset = PANEL_FORWARD_OFFSET;
      Vec3 center = this.origin.add(this.forwardDirection.scale(forwardOffset)).add(this.rightDirection.scale(rightOffset)).add(0.0, PANEL_HEIGHT, 0.0);
      double halfWidth = PANEL_HALF_WIDTH;
      double halfHeight = PANEL_HALF_HEIGHT;
      double halfDepth = PANEL_HALF_DEPTH;
      double halfExtentX = Math.abs(this.rightDirection.x) * halfWidth + Math.abs(this.forwardDirection.x) * halfDepth;
      double halfExtentZ = Math.abs(this.rightDirection.z) * halfWidth + Math.abs(this.forwardDirection.z) * halfDepth;
      return new sg.CombatTrainingSession.Panel(
         labelSupplier,
         action,
         new AABB(
            center.x - halfExtentX,
            center.y - halfHeight,
            center.z - halfExtentZ,
            center.x + halfExtentX,
            center.y + halfHeight,
            center.z + halfExtentZ
         ),
         center
      );
   }

   public float getBotAttackStrength() {
      return this.bot != null && !this.bot.isDead() ? this.bot.getEffectiveHealth() : 0.0F;
   }

   public void requestExit() {
      if (this.active && this.exitTicks <= 0) {
         this.exitTicks = 10;
         this.running = false;
         this.removeBot();
      }
   }

   public record Kit(String name, Item sword, Item helmet, Item chest, Item legs, Item boots, float hit) {
   }

   public static final class Panel {
      private final Supplier<String> labelSupplier;
      private final Runnable action;
      public final AABB bounds;
      public final Vec3 center;
      public float hoverProgress;
      public float previousHoverProgress;
      public float clickProgress;
      public float previousClickProgress;
      public float screenX = Float.NaN;
      public float screenY;
      private static final double NO_HOVER_RAY_HIT = -1.0;
      private static final float HOVER_PROGRESS_INCREMENT = 0.25F;
      private static final float HOVER_PROGRESS_DECREMENT = -0.18F;
      private static final float CLICK_PROGRESS_DECAY = 0.12F;

      private Panel(Supplier<String> labelSupplier, Runnable action, AABB bounds, Vec3 center) {
         this.labelSupplier = labelSupplier;
         this.action = action;
         this.bounds = bounds;
         this.center = center;
      }

      public String getLabel() {
         return this.labelSupplier.get();
      }

      private void activate() {
         this.clickProgress = 1.0F;
         this.previousClickProgress = 1.0F;
         this.action.run();
      }

      private void tickHover(Vec3 eyePosition, Vec3 lookDirection, boolean inLobby) {
         this.previousHoverProgress = this.hoverProgress;
         this.previousClickProgress = this.clickProgress;
         boolean hovered = inLobby && sg.RayIntersections.intersectAabb(eyePosition, lookDirection, this.bounds) != NO_HOVER_RAY_HIT;
         this.hoverProgress = Mth.clamp(this.hoverProgress + (hovered ? HOVER_PROGRESS_INCREMENT : HOVER_PROGRESS_DECREMENT), 0.0F, 1.0F);
         this.clickProgress = Math.max(0.0F, this.clickProgress - CLICK_PROGRESS_DECAY);
      }
   }

   public static final class Stats {
      public int score;
      public int landedAttacks;
      public int attackAttempts;
      public int botsDefeated;
      public int playerHits;
      public int playerDefeats;
      public int hitStreak;
      public int bestHitStreak;
      private static final float HIT_ACCURACY_PERCENT_SCALE = 100.0F;

      private void recordBotDefeated() {
         this.botsDefeated++;
      }

      private void recordLandedAttack(int difficultyIndex) {
         this.landedAttacks++;
         this.score += 10 * (difficultyIndex + 1);
         this.hitStreak++;
         this.bestHitStreak = Math.max(this.bestHitStreak, this.hitStreak);
      }

      private void recordPlayerHit() {
         this.playerHits++;
         this.hitStreak = 0;
      }

      public int getHitAccuracyPercent() {
         return this.attackAttempts == 0 ? 0 : Math.round(this.landedAttacks * HIT_ACCURACY_PERCENT_SCALE / this.attackAttempts);
      }

      private void recordPlayerDefeated() {
         this.playerDefeats++;
      }

      private void recordAttackAttempt() {
         this.attackAttempts++;
      }

      private void reset() {
         this.score = this.landedAttacks = this.attackAttempts = this.botsDefeated = this.playerHits = this.playerDefeats = this.hitStreak = this.bestHitStreak = 0;
      }
   }
}
