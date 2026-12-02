package sg;

import com.mojang.authlib.GameProfile;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.ThrownEnderpearl;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class CombatTrainingBot {
   private static final float floatValue = 20.0F;
   private static final double 西с = 3.0;
   private static final double 西у = 1.5;
   private static final double 西3 = 3.1;
   private static final double 西П = 0.9;
   private static final int ий = 3600;
   private static final int ив = 2;
   private static final double 西э = 8.5;
   private static final int иФ = 6;
   private static final int иш = 12;
   private static final int иж = 9;
   private final sg.SimulatedBotPlayer entity;
   private final Random random;
   private double orbitAngle;
   private double orbitAngularVelocity;
   private double orbitRadius;
   private int orbitUpdateTicks;
   private int attackCooldownTicks;
   private int orbitPauseTicks;
   private boolean dead;
   private int deathTicks;
   private double previousForwardMovement;
   private double previousStrafeMovement;
   private Vec3 previousPlayerPosition = Vec3.ZERO;
   private boolean hasPreviousPlayerPosition;
   private final sg.BotCombatPhysics.Wounds wounds = new sg.BotCombatPhysics.Wounds();
   private int attackAgeTicks = 40;
   private boolean sprinting;
   private double knockbackNormalX;
   private double knockbackNormalZ;
   private boolean knockbackStaggered;
   private int knockbackStaggerTicks;
   private double forwardInput;
   private double strafeInput;
   private boolean jumpInput;
   private int pearlWindupDurationTicks = 12;
   private final Vec3[] playerPositionHistory = new Vec3[8];
   private int playerPositionHistoryIndex;
   private int reactionTicks = 4;
   private int consecutiveCombatRangeTicks;
   private final sg.BotVitalsState vitals = new sg.BotVitalsState();
   private final sg.BotTacticPlanner tacticPlanner;
   private final sg.BotCombatStepPlanner stepPlanner;
   private int consumptionTicks;
   private Item consumedItem;
   private int pearlWindupTicks;
   private Vec3 pearlTarget = Vec3.ZERO;
   private Vec3 pearlPosition;
   private Vec3 pearlVelocity;
   private ThrownEnderpearl visualPearl;
   private Item heldWeapon = Items.DIAMOND_SWORD;
   private float previousFeatureYaw;
   private int ticksSinceHit = 40;
   private int ticksSinceAttack = 14;
   private int ticksSincePlayerAttack = 20;
   private int ticksSinceAttackReset = 40;
   private int previousHurtTime;
   private final int[] hitTickHistory = new int[16];
   private int hitTickCount;
   private int ageTicks;
   private final sg.QuantizedRotationController rotationController;
   private boolean speedEffectApplied;
   private sg.BotCombatDifficulty difficulty = sg.BotCombatDifficulty.NORMAL;
   private boolean speedPotionUse;
   private final EnumMap<EquipmentSlot, List<sg.CombatTrainingBot.Worn>> equipmentModifiers = new EnumMap<>(EquipmentSlot.class);
   private final Vec3[] playerMovementHistory = new Vec3[48];
   private int playerMovementHistoryIndex;
   private final int[] playerJumpTickHistory = new int[16];
   private int playerJumpTickCount;
   private boolean previousPlayerOnGround = true;
   private int lastPlayerCriticalHitTick = -9999;
   private final sg.CombatTrainingBot.Look[] playerLookHistory = new sg.CombatTrainingBot.Look[8];
   private static final int иЖ = 16;
   private Vec3 observedPearlLanding;
   private int pearlObservationGraceTicks;
   private int observedPearlFlightTicks;
   private static sg.CombatMovementModel learnedMovementModel;
   private static boolean learnedMovementModelLoaded;
   private static final double 西Ш = 0.85;
   private static final double 西д = 0.5;
   private static final double Йч = 1.5;
   private static final int иВ = 60;
   private static final double ЙЬ = 2.5;
   private static final double ЙБ = 6.0;
   private static final double Й2 = 5.0;
   private static final String BOT_PROFILE_UUID_SEED = "brutva-sparring";
   private static final String BOT_PROFILE_NAME = "Спарринг";
   private static final int BOT_ENTITY_ID = 2147479405;
   private static final float INITIAL_BOT_HEALTH = 20.0F;
   private static final double INITIAL_ORBIT_PI = Math.PI;
   private static final double INITIAL_ORBIT_PI_MULTIPLIER = 2.0;
   private static final double INITIAL_ORBIT_RADIUS = 1.5;
   private static final double INITIAL_ORBIT_RADIUS_RANGE = 1.6;
   private static final double INITIAL_ORBIT_ANGULAR_SPEED = 0.02;
   private static final double INITIAL_ORBIT_ANGULAR_SPEED_RANGE = 0.035;
   private static final long MILLIS_PER_SECOND = 1000L;
   private static final double ORBIT_ANGULAR_SPEED = 0.02;
   private static final double ORBIT_ANGULAR_SPEED_RANGE = 0.035;
   private static final double ORBIT_RADIUS = 1.5;
   private static final double ORBIT_RADIUS_RANGE = 1.6;
   private static final double ORBIT_SPRINT_FORWARD_THRESHOLD = 0.35;
   private static final double ORBIT_SPRINT_DISTANCE_THRESHOLD = 1.2;
   private static final double ATTACK_REACH = 3.0;
   private static final double YAW_TO_BOT_QUARTER_TURN = 90.0;
   private static final float PLAYER_ATTACK_SAMPLE_PARTIAL_TICK = 0.5F;
   private static final double NO_ROOM_WALL_DISTANCE = 99.0;
   private static final double TRADE_MOVEMENT_SPAN_THRESHOLD = 2.5;
   private static final double INSUFFICIENT_MOVEMENT_HISTORY_SPAN = Double.MAX_VALUE;
   private static final double INITIAL_MIN_PLAYER_X = Double.MAX_VALUE;
   private static final double INITIAL_MAX_PLAYER_X = -Double.MAX_VALUE;
   private static final double INITIAL_MIN_PLAYER_Z = Double.MAX_VALUE;
   private static final double INITIAL_MAX_PLAYER_Z = -Double.MAX_VALUE;
   private static final double UNKNOWN_PLAYER_WALL_DISTANCE = 99.0;
   private static final float UNKNOWN_PLAYER_DAMAGE_RATIO = 99.0F;
   private static final double PEARL_ESCAPE_DISTANCE_THRESHOLD = 6.0;
   private static final double PEARL_CLOSE_DISTANCE_THRESHOLD = 6.0;
   private static final double LEARNED_SPRINT_FORWARD_THRESHOLD = 0.35;
   private static final double LEARNED_SPRINT_DISTANCE_THRESHOLD = 1.2;
   private static final double LEARNED_JUMP_THRESHOLD = 0.85;
   private static final double LEARNED_RETRY_ATTACK_DISTANCE = 3.0;
   private static final double LEARNED_ATTACK_THRESHOLD = 0.5;
   private static final float PEARL_WINDUP_ALIGNMENT_DEGREES = 6.0F;
   private static final double TACTICAL_COMBAT_RANGE = 4.5;
   private static final double CONSUMPTION_RETREAT_SPEED_FACTOR = 0.55;
   private static final double HEAL_RETREAT_SPEED_FACTOR = 0.55;
   private static final double REACTION_COMBAT_RANGE = 4.5;
   private static final double DEFENSIVE_MOVEMENT_EPSILON = 0.01;
   private static final double HIT_STREAK_RESET_DISTANCE = 4.0;
   private static final float POTION_HEAL_AMOUNT = 6.0F;
   private static final float BURP_SOUND_VOLUME = 0.7F;
   private static final double RETREAT_DIRECTION_EPSILON = 0.01;
   private static final double MAXIMUM_COVER_DISTANCE_SQUARED = 324.0;
   private static final double COVER_DIRECTION_EPSILON = 0.01;
   private static final double COVER_AWAY_OFFSET_X = 2.0;
   private static final double COVER_AWAY_OFFSET_Z = 2.0;
   private static final double ESCAPE_PEARL_DIRECTION_EPSILON = 0.01;
   private static final double FAST_ESCAPE_PEARL_RANGE = 6.0;
   private static final double CHASE_PEARL_DIRECTION_EPSILON = 0.01;
   private static final double SPEED_PLAYER_MOVEMENT_PER_TICK = 0.272;
   private static final double NORMAL_PLAYER_MOVEMENT_PER_TICK = 0.17;
   private static final double MAXIMUM_CHASE_PREDICTION_DISTANCE = 5.0;
   private static final double PEARL_DIRECTION_EPSILON = 0.01;
   private static final double PEARL_TOSS_TARGET_DISTANCE = 8.5;
   private static final double PEARL_HORIZONTAL_LAUNCH_SPEED = 1.5;
   private static final double PEARL_VERTICAL_LAUNCH_SPEED = 1.5;
   private static final int VISUAL_PEARL_ENTITY_ID = 2147479404;
   private static final double PEARL_HORIZONTAL_X_DRAG = 0.99;
   private static final double PEARL_GRAVITY = 0.03;
   private static final double PEARL_VERTICAL_DRAG = 0.99;
   private static final double PEARL_HORIZONTAL_Z_DRAG = 0.99;
   private static final double MAXIMUM_PEARL_FLIGHT_DISTANCE = 58.0;
   private static final double PEARL_LANDING_Y_OFFSET = 0.6;
   private static final double POSITION_AIM_QUARTER_TURN = 90.0;
   private static final double POSITION_AIM_EYE_HEIGHT = 0.9;
   private static final double SPAWN_MIN_X_MARGIN = 2.0;
   private static final double SPAWN_MAX_X_MARGIN = 2.0;
   private static final double SPAWN_MIN_Z_MARGIN = 2.0;
   private static final double SPAWN_MAX_Z_MARGIN = 2.0;
   private static final double SPAWN_FORBIDDEN_X_MARGIN = 1.5;
   private static final double SPAWN_FORBIDDEN_Y_MARGIN = 2.0;
   private static final double SPAWN_FORBIDDEN_Z_MARGIN = 1.5;
   private static final double SPAWN_CENTER_DIRECTION_EPSILON = 0.01;
   private static final double SPAWN_CENTER_OFFSET_X = 6.0;
   private static final double SPAWN_CENTER_OFFSET_Z = 6.0;
   private static final double NO_LEVEL_GROUND_Y_OFFSET = 0.5;
   private static final double FEATURE_MOVEMENT_THRESHOLD_SQUARED = 0.02;
   private static final double MOVEMENT_DIRECTION_BIAS_WEIGHT = 1.5;
   private static final double PEARL_BOUNDS_INSET = 0.6;
   private static final double RELATIVE_YAW_QUARTER_TURN = 90.0;
   private static final double ARENA_BOUNDS_X_MARGIN = 0.5;
   private static final double ARENA_BOUNDS_Z_MARGIN = 0.5;
   private static final double ARENA_FORBIDDEN_Y_MARGIN = 1.5;
   private static final double PLAYER_AIM_QUARTER_TURN = 90.0;
   private static final double PLAYER_AIM_EYE_HEIGHT = 0.9;
   private static final double ROTATION_CLOSE_DISTANCE = 3.5;
   private static final double TELEPORT_SNAP_DISTANCE_SQUARED = 16.0;
   private static final double TELEPORT_AIM_QUARTER_TURN = 90.0;
   private static final double TELEPORT_AIM_EYE_HEIGHT = 0.9;
   private static final double BASE_KNOCKBACK_STRENGTH = 0.4;
   private static final double SPRINT_KNOCKBACK_STRENGTH = 0.5;
   private static final double KNOCKBACK_NORMAL_EPSILON = 1.0E-6;
   private static final float MINIMUM_ENTITY_HEALTH = 0.001F;
   private static final float MAXIMUM_ENTITY_HEALTH = 20.0F;

   private void applyKnockback(boolean fullDamage, float attackerYaw, boolean sprintKnockback) {
      LocalPlayer player = Minecraft.getInstance().player;
      if (player != null) {
         Vec3 velocity = this.entity.getDeltaMovement();
         if (fullDamage) {
            double[] horizontalDelta = sg.BotCombatPhysics.horizontalDelta(
               this.entity.getX(), this.entity.getZ(), player.getX(), player.getZ()
            );
            double[] baseKnockbackVelocity = sg.BotCombatPhysics.knockback(
               velocity.x,
               velocity.y,
               velocity.z,
               this.entity.onGround(),
               BASE_KNOCKBACK_STRENGTH,
               this.getKnockbackResistance(),
               horizontalDelta[0],
               horizontalDelta[1]
            );
            velocity = new Vec3(baseKnockbackVelocity[0], baseKnockbackVelocity[1], baseKnockbackVelocity[2]);
         }

         if (sprintKnockback) {
            double[] sprintDirection = sg.BotCombatPhysics.knockbackDirection(attackerYaw);
            double[] sprintKnockbackVelocity = sg.BotCombatPhysics.knockback(
               velocity.x,
               velocity.y,
               velocity.z,
               this.entity.onGround(),
               SPRINT_KNOCKBACK_STRENGTH,
               this.getKnockbackResistance(),
               sprintDirection[0],
               sprintDirection[1]
            );
            velocity = new Vec3(sprintKnockbackVelocity[0], sprintKnockbackVelocity[1], sprintKnockbackVelocity[2]);
         }

         this.beginKnockbackStagger(velocity);
         this.entity.setDeltaMovement(velocity);
      }
   }

   private void beginPearlWindup(sg.CombatTrainingSession session, LocalPlayer player, double escapeDistance, Vec3 targetPosition) {
      Vec3 target;
      if (targetPosition != null) {
         target = targetPosition;
      } else {
         Vec3 botPosition = this.entity.position();
         double awayX = botPosition.x - player.getX();
         double awayZ = botPosition.z - player.getZ();
         double awayDistance = Math.sqrt(
            awayX * awayX + awayZ * awayZ
         );
         if (awayDistance < ESCAPE_PEARL_DIRECTION_EPSILON) {
            awayX = 1.0;
            awayZ = 0.0;
            awayDistance = 1.0;
         }

         target = new Vec3(
            botPosition.x + awayX / awayDistance * escapeDistance,
            botPosition.y,
            botPosition.z + awayZ / awayDistance * escapeDistance
         );
      }

      this.pearlTarget = this.clampSpawnPosition(session, target);
      this.pearlWindupDurationTicks = targetPosition == null && horizontalDistance(player.position(), this.entity.position()) < FAST_ESCAPE_PEARL_RANGE ? 9 : 12;
      this.pearlWindupTicks = this.pearlWindupDurationTicks;
   }

   private void aimAtPosition(Vec3 position) {
      double deltaX = position.x - this.entity.getX();
      double deltaZ = position.z - this.entity.getZ();
      double horizontalDistance = Math.sqrt(
         deltaX * deltaX + deltaZ * deltaZ
      );
      float yaw = (float)(Math.toDegrees(Math.atan2(deltaZ, deltaX)) - POSITION_AIM_QUARTER_TURN);
      float pitch = (float)(
         -Math.toDegrees(Math.atan2(position.y - (this.entity.getY() + POSITION_AIM_EYE_HEIGHT), horizontalDistance))
      );
      this.updateRotation(yaw, pitch, horizontalDistance);
   }

   private double getKnockbackResistance() {
      return this.entity.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE);
   }

   private double findGroundY(sg.CombatTrainingSession session, double x, double z) {
      AABB roomBounds = session.getRoom().arenaBounds();
      double floorY = roomBounds.minY;
      if (this.entity.level() == null) {
         return floorY + NO_LEVEL_GROUND_Y_OFFSET;
      }

      int topBlockY = (int)Math.floor(roomBounds.maxY) - 1;
      int bottomBlockY = (int)Math.floor(floorY);

      for (int blockY = topBlockY;
         blockY >= bottomBlockY;
         blockY--
      ) {
         BlockPos blockPosition = BlockPos.containing(x, blockY, z);
         if (!this.entity.level().getBlockState(blockPosition).isAir()) {
            return blockY + 1.0;
         }
      }

      return floorY;
   }

   private static sg.CombatMovementModel getLearnedMovementModel() {
      if (!learnedMovementModelLoaded) {
         learnedMovementModelLoaded = true;
         learnedMovementModel = sg.CombatMovementModel.loadModel(sg.CombatMovementModel.getModelFile());
      }

      return learnedMovementModel;
   }

   private void applyMovementInput() {
      double forward = this.forwardInput;
      double strafe = this.strafeInput;
      if (this.knockbackStaggered) {
         double[] projectedMovement = sg.BotCombatPhysics.projectMovementOffNormal(
            forward, strafe, this.entity.getYRot(), this.knockbackNormalX, this.knockbackNormalZ
         );
         forward = projectedMovement[0];
         strafe = projectedMovement[1];
      }

      this.entity.setMovementInput(forward, strafe, this.jumpInput, this.sprinting);
   }

   public float getYaw() {
      return this.entity.getYRot();
   }

   private static double wrapDegrees(float angle) {
      return Mth.wrapDegrees(angle);
   }

   private void setDifficulty(sg.BotCombatDifficulty difficulty) {
      if (this.difficulty == difficulty) {
         this.tacticPlanner.setDifficulty(difficulty);
         this.stepPlanner.setDifficulty(difficulty);
      } else {
         this.difficulty = difficulty;
         this.tacticPlanner.setDifficulty(difficulty);
         this.stepPlanner.setDifficulty(difficulty);
         this.setReactionTicks(difficulty.reactBy());
         this.rotationController.setResponseMultiplier(difficulty.press());
      }
   }

   private void keepInsideArena(sg.CombatTrainingSession session) {
      sg.TrainingArenaBuilder room = session.getRoom();
      if (room != null) {
         AABB bounds = room.arenaBounds();
         Vec3 position = this.entity.position();
         boolean outsideArena = !bounds.inflate(ARENA_BOUNDS_X_MARGIN, 1.0, ARENA_BOUNDS_Z_MARGIN).contains(position)
            || room.containsLobby(position)
            || room.doorwayBounds().inflate(1.0, ARENA_FORBIDDEN_Y_MARGIN, 1.0).contains(position);
         if (outsideArena) {
            this.teleport(this.clampSpawnPosition(session, position));
         }
      }
   }

   private Vec3 findDefensivePosition(sg.CombatTrainingSession session, LocalPlayer player, Vec3 position) {
      if (session.getRoom() == null) {
         return null;
      }

      Vec3 nearestCover = null;
      double nearestDistanceSquared = MAXIMUM_COVER_DISTANCE_SQUARED;

      for (Vec3 cover : session.getRoom().pillarBasePositions()) {
         double distanceSquared = cover.distanceToSqr(position);
         if (!(distanceSquared >= nearestDistanceSquared)) {
            nearestDistanceSquared = distanceSquared;
            nearestCover = cover;
         }
      }

      if (nearestCover == null) {
         return null;
      }

      double awayX = nearestCover.x - player.getX();
      double awayZ = nearestCover.z - player.getZ();
      double awayDistance = Math.sqrt(
         awayX * awayX + awayZ * awayZ
      );
      return awayDistance < COVER_DIRECTION_EPSILON
         ? null
         : new Vec3(
            nearestCover.x + awayX / awayDistance * COVER_AWAY_OFFSET_X,
            position.y,
            nearestCover.z + awayZ / awayDistance * COVER_AWAY_OFFSET_Z
         );
   }

   private Vec3 clampSpawnPosition(sg.CombatTrainingSession session, Vec3 position) {
      sg.TrainingArenaBuilder room = session.getRoom();
      if (room == null) {
         return position;
      }

      AABB bounds = room.arenaBounds();
      double x = Math.max(
         bounds.minX + SPAWN_MIN_X_MARGIN, Math.min(bounds.maxX - SPAWN_MAX_X_MARGIN, position.x)
      );
      double z = Math.max(
         bounds.minZ + SPAWN_MIN_Z_MARGIN, Math.min(bounds.maxZ - SPAWN_MAX_Z_MARGIN, position.z)
      );
      Vec3 clampedPosition = new Vec3(
         x, this.findGroundY(session, x, z), z
      );
      if (room.containsLobby(clampedPosition)
         || room.doorwayBounds().inflate(SPAWN_FORBIDDEN_X_MARGIN, SPAWN_FORBIDDEN_Y_MARGIN, SPAWN_FORBIDDEN_Z_MARGIN).contains(clampedPosition)) {
         Vec3 roomCenter = bounds.getCenter();
         double towardCenterX = roomCenter.x - x;
         double towardCenterZ = roomCenter.z - z;
         double centerDistance = Math.sqrt(
            towardCenterX * towardCenterX + towardCenterZ * towardCenterZ
         );
         if (centerDistance > SPAWN_CENTER_DIRECTION_EPSILON) {
            x += towardCenterX / centerDistance * SPAWN_CENTER_OFFSET_X;
            z += towardCenterZ / centerDistance * SPAWN_CENTER_OFFSET_Z;
            clampedPosition = new Vec3(
               x, this.findGroundY(session, x, z), z
            );
         }
      }

      return clampedPosition;
   }

   private void teleport(Vec3 position) {
      Vec3 previousPosition = this.entity.position();
      this.entity.setPos(position.x, position.y, position.z);
      this.entity.setDeltaMovement(Vec3.ZERO);
      this.entity.resetFallDistance();
      boolean snapInterpolation = previousPosition.distanceToSqr(position) > TELEPORT_SNAP_DISTANCE_SQUARED;
      this.entity.xOld = snapInterpolation ? position.x : previousPosition.x;
      this.entity.yOld = snapInterpolation ? position.y : previousPosition.y;
      this.entity.zOld = snapInterpolation ? position.z : previousPosition.z;
      this.entity.xo = this.entity.xOld;
      this.entity.yo = this.entity.yOld;
      this.entity.zo = this.entity.zOld;
      LocalPlayer player = Minecraft.getInstance().player;
      if (player != null) {
         if (snapInterpolation) {
            double deltaX = player.getX() - position.x;
            double deltaZ = player.getZ() - position.z;
            float yaw = (float)(Math.toDegrees(Math.atan2(deltaZ, deltaX)) - TELEPORT_AIM_QUARTER_TURN);
            float pitch = (float)(
               -Math.toDegrees(
                  Math.atan2(
                     player.getEyeY() - (position.y + TELEPORT_AIM_EYE_HEIGHT),
                     Math.sqrt(deltaX * deltaX + deltaZ * deltaZ)
                  )
               )
            );
            this.entity.setYRot(yaw);
            this.entity.setXRot(pitch);
            this.entity.setYHeadRot(yaw);
            this.entity.yRotO = yaw;
            this.entity.xRotO = pitch;
            this.entity.yHeadRotO = yaw;
            this.entity.yBodyRot = yaw;
            this.entity.yBodyRotO = yaw;
            this.rotationController.reset();
         }
      }
   }

   public void remove() {
      if (this.visualPearl != null) {
         this.visualPearl.discard();
         this.visualPearl = null;
      }

      this.pearlPosition = null;
      this.pearlVelocity = null;
      this.entity.discard();
   }

   private static double getPlayerWallDistance(sg.CombatTrainingSession session, LocalPlayer player) {
      sg.TrainingArenaBuilder room = session.getRoom();
      if (room == null) {
         return NO_ROOM_WALL_DISTANCE;
      }

      AABB bounds = room.arenaBounds();
      double x = player.getX();
      double z = player.getZ();
      return Math.min(
         Math.min(x - bounds.minX, bounds.maxX - x),
         Math.min(z - bounds.minZ, bounds.maxZ - z)
      );
   }

   private static double horizontalDistance(Vec3 first, Vec3 second) {
      double deltaX = first.x - second.x;
      double deltaZ = first.z - second.z;
      return Math.sqrt(deltaX * deltaX + deltaZ * deltaZ);
   }

   public static void resetLearnedMovementModel() {
      learnedMovementModelLoaded = false;
      learnedMovementModel = null;
   }

   static Entity.RemovalReason getDiscardRemovalReason() {
      return Entity.RemovalReason.DISCARDED;
   }

   private boolean canAttackPlayer(LocalPlayer player) {
      Vec3 eyePosition = this.entity.getEyePosition();
      Vec3 targetCenter = player.getBoundingBox().getCenter();
      if (eyePosition.distanceTo(targetCenter) > ATTACK_REACH) {
         return false;
      }

      if (this.entity.level() == null) {
         return true;
      }

      BlockHitResult blockHit = this.entity
         .level()
         .clip(
            new ClipContext(eyePosition, targetCenter, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this.entity)
         );
      return blockHit.getType() == HitResult.Type.MISS;
   }

   private void observePlayer(sg.CombatTrainingSession session, LocalPlayer player) {
      this.playerMovementHistory[this.playerMovementHistoryIndex % this.playerMovementHistory.length] = player.position();
      this.playerMovementHistoryIndex++;
      boolean onGround = player.onGround();
      if (this.previousPlayerOnGround && !onGround) {
         if (this.playerJumpTickCount < this.playerJumpTickHistory.length) {
            this.playerJumpTickHistory[this.playerJumpTickCount++] = this.ageTicks;
         } else {
            System.arraycopy(this.playerJumpTickHistory, 1, this.playerJumpTickHistory, 0, this.playerJumpTickHistory.length - 1);
            this.playerJumpTickHistory[this.playerJumpTickHistory.length - 1] = this.ageTicks;
         }
      }

      this.previousPlayerOnGround = onGround;
      Vec3 predictedPearlLanding = session.getPredictedPearlLanding();
      if (predictedPearlLanding != null) {
         this.observedPearlLanding = predictedPearlLanding;
         this.pearlObservationGraceTicks = 16;
         this.observedPearlFlightTicks = session.getRemainingPearlTicks();
      } else {
         if (this.pearlObservationGraceTicks > 0) {
            this.pearlObservationGraceTicks--;
         }

         this.observedPearlFlightTicks = 0;
      }

      Vec3 position = this.entity.position();
      Vec3 rememberedPearlLanding = this.pearlObservationGraceTicks > 0 ? this.observedPearlLanding : null;
      double pearlDistance = rememberedPearlLanding == null ? 0.0 : horizontalDistance(rememberedPearlLanding, position);
      double deltaX = position.x - player.getX();
      double deltaZ = position.z - player.getZ();
      float yawToBot = (float)(Math.toDegrees(Math.atan2(deltaZ, deltaX)) - YAW_TO_BOT_QUARTER_TURN);
      float facingError = Math.abs(Mth.wrapDegrees(yawToBot - player.getYRot()));
      this.playerLookHistory[this.ageTicks % this.playerLookHistory.length] = new sg.CombatTrainingBot.Look(
         this.isPlayerTradingCriticalHits(),
         rememberedPearlLanding,
         pearlDistance,
         this.observedPearlFlightTicks,
         player.getAttackStrengthScale(PLAYER_ATTACK_SAMPLE_PARTIAL_TICK),
         session.getAttackCooldownTicks(),
         player.isSprinting(),
         facingError,
         player.isUsingItem(),
         player.getAbsorptionAmount(),
         this.isPlayerOccluded(player),
         getPlayerWallDistance(session, player),
         hasSpeedEffect(player)
      );
   }

   private Vec3 clampPearlLanding(sg.CombatTrainingSession session, Vec3 position) {
      if (session.getRoom() == null) {
         return position;
      }

      AABB bounds = session.getRoom().arenaBounds().deflate(PEARL_BOUNDS_INSET);
      return new Vec3(
         Math.max(bounds.minX, Math.min(bounds.maxX, position.x)),
         position.y,
         Math.max(bounds.minZ, Math.min(bounds.maxZ, position.z))
      );
   }

   private void tickTacticalCombat(sg.CombatTrainingSession session, LocalPlayer player, double movementSpeed, int swingCooldown) {
      this.vitals.tick();
      this.syncEntityVitals();
      if (this.pearlPosition != null) {
         this.tickPearlFlight(session, player);
         this.aimAtPlayer(player);
         this.setMovement(0.0, 0.0, false);
         this.keepInsideArena(session);
      } else if (this.pearlWindupTicks > 0) {
         this.pearlWindupTicks--;
         this.aimAtPosition(this.pearlTarget);
         this.setMovement(0.0, 0.0, false);
         this.keepInsideArena(session);
         if (this.pearlWindupTicks <= 0 || this.pearlWindupTicks <= this.pearlWindupDurationTicks - 6 && this.rotationController.isYawAligned(PEARL_WINDUP_ALIGNMENT_DEGREES)) {
            this.pearlWindupTicks = 0;
            this.launchPearl(session);
         }
      } else {
         Vec3 position = this.entity.position();
         Vec3 delayedPlayerPosition = this.getDelayedPlayerPosition();
         double deltaX = delayedPlayerPosition.x - position.x;
         double deltaZ = delayedPlayerPosition.z - position.z;
         double distance = Math.sqrt(
            deltaX * deltaX + deltaZ * deltaZ
         );
         boolean inCombatRange = distance < TACTICAL_COMBAT_RANGE;
         sg.BotCombatSnapshot snapshot = this.createCombatSnapshot(session, distance, inCombatRange, this.attackCooldownTicks - 1);
         if (this.consumptionTicks > 0) {
            boolean escapeWhileConsuming = this.vitals.canUsePearl()
               && this.tacticPlanner.previewTactic(this.vitals, snapshot) == sg.BotTacticPlanner.Tactic.ESCAPE;
            if (!escapeWhileConsuming) {
               this.consumptionTicks--;
               if (!this.entity.isUsingItem()) {
                  this.entity.startUsingItem(InteractionHand.MAIN_HAND);
               }

               if (this.consumptionTicks == 0) {
                  this.finishConsumption();
               }

               this.retreat(session, player, movementSpeed * CONSUMPTION_RETREAT_SPEED_FACTOR);
               return;
            }

            this.cancelConsumption();
         }

         sg.BotTacticPlanner.Tactic tactic = this.tacticPlanner.updateTactic(this.vitals, snapshot);
         sg.CombatTrainingBot.Look look = this.getDelayedPlayerLook();
         if (look != null
            && look.pearlAt() != null
            && this.tacticPlanner.shouldChaseWithPearl(this.vitals, snapshot)) {
            this.beginPearlWindup(
               session,
               player,
               0.0,
               predictChasePearlLanding(look.pearlAt(), player, snapshot)
            );
            this.vitals.consumePearl();
            this.setMovement(0.0, 0.0, false);
            this.keepInsideArena(session);
         } else if (tactic == sg.BotTacticPlanner.Tactic.ESCAPE && this.vitals.canUsePearl()) {
            this.beginPearlWindup(session, player, this.tacticPlanner.escapePearlDistance(this.vitals, snapshot), null);
            this.vitals.consumePearl();
            this.setMovement(0.0, 0.0, false);
            this.keepInsideArena(session);
         } else if (tactic == sg.BotTacticPlanner.Tactic.HEAL
            && this.beginConsumption(this.tacticPlanner.canHealSafely(this.vitals, snapshot))) {
            this.retreat(session, player, movementSpeed * HEAL_RETREAT_SPEED_FACTOR);
         } else {
            this.attackCooldownTicks--;
            this.consecutiveCombatRangeTicks = sg.BotCombatPhysics.consecutiveTicks(this.consecutiveCombatRangeTicks, distance < REACTION_COMBAT_RANGE);
            boolean attackReady = sg.BotCombatPhysics.reactionAttackReady(this.attackCooldownTicks, this.consecutiveCombatRangeTicks, this.reactionTicks);
            sg.BotCombatStepPlanner.Step step = this.stepPlanner
               .planStep(
                  tactic,
                  snapshot,
                  this.tacticPlanner.desiredCombatDistance(this.vitals, snapshot),
                  attackReady,
                  this.attackCooldownTicks,
                  this.tacticPlanner.shouldFlank()
               );
            Vec3 defensivePosition = this.tacticPlanner.needsDefensivePosition()
               ? this.findDefensivePosition(session, player, position)
               : null;
            this.aimAtPlayer(player);
            double forward = step.fwd() * movementSpeed;
            double strafe = step.strafe() * movementSpeed;
            if (defensivePosition != null) {
               double coverDeltaX = defensivePosition.x - position.x;
               double coverDeltaZ = defensivePosition.z - position.z;
               double coverDistance = Math.sqrt(
                  coverDeltaX * coverDeltaX + coverDeltaZ * coverDeltaZ
               );
               if (coverDistance > DEFENSIVE_MOVEMENT_EPSILON) {
                  double[] coverMovement = sg.BotCombatPhysics.toLocalMovement(
                     coverDeltaX / coverDistance * movementSpeed,
                     coverDeltaZ / coverDistance * movementSpeed,
                     this.entity.getYRot()
                  );
                  forward += coverMovement[0];
                  strafe += coverMovement[1];
               }
            }

            this.sprinting = step.sprint() && this.vitals.canSprint();
            this.setMovement(forward, strafe, step.jump());
            this.keepInsideArena(session);
            if (step.attack() && attackReady) {
               if (this.attackPlayer(session, player, swingCooldown)) {
                  this.stepPlanner.recordSuccessfulHit();
               } else {
                  this.stepPlanner.resetHitStreak();
               }
            } else if (attackReady && distance > HIT_STREAK_RESET_DISTANCE) {
               this.stepPlanner.resetHitStreak();
            }
         }
      }
   }

   private void launchPearl(sg.CombatTrainingSession session) {
      Vec3 eyePosition = this.entity.getEyePosition();
      Vec3 target = this.pearlTarget;
      double deltaX = target.x - eyePosition.x;
      double deltaZ = target.z - eyePosition.z;
      double horizontalDistance = Math.sqrt(
         deltaX * deltaX + deltaZ * deltaZ
      );
      if (horizontalDistance < PEARL_DIRECTION_EPSILON) {
         deltaX = 1.0;
         deltaZ = 0.0;
         horizontalDistance = 1.0;
      }

      sg.BotCombatPhysics.Toss toss = sg.BotCombatPhysics.chooseToss(
         horizontalDistance, target.y - eyePosition.y, PEARL_TOSS_TARGET_DISTANCE
      );
      double angleRadians = Math.toRadians(toss.angle());
      double horizontalSpeed = Math.cos(angleRadians) * PEARL_HORIZONTAL_LAUNCH_SPEED;
      this.pearlPosition = eyePosition;
      this.pearlVelocity = new Vec3(
         deltaX / horizontalDistance * horizontalSpeed,
         Math.sin(angleRadians) * PEARL_VERTICAL_LAUNCH_SPEED,
         deltaZ / horizontalDistance * horizontalSpeed
      );

      try {
         this.visualPearl = new ThrownEnderpearl(this.entity.level(), this.entity, new ItemStack(Items.ENDER_PEARL));
         this.visualPearl.setId(VISUAL_PEARL_ENTITY_ID);
         this.visualPearl.setPos(eyePosition.x, eyePosition.y, eyePosition.z);
         this.visualPearl.setNoGravity(true);
         ((ClientLevel)this.entity.level()).addEntity(this.visualPearl);
      } catch (Throwable visualPearlFailure) {
         this.visualPearl = null;
      }

      this.entity.swing(InteractionHand.MAIN_HAND);
      this.entity
         .level()
         .playLocalSound(
            eyePosition.x,
            eyePosition.y,
            eyePosition.z,
            SoundEvents.ENDER_PEARL_THROW,
            SoundSource.PLAYERS,
            1.0F,
            1.0F,
            false
         );
   }

   private void aimAtPlayer(LocalPlayer player) {
      double deltaX = player.getX() - this.entity.getX();
      double deltaZ = player.getZ() - this.entity.getZ();
      double horizontalDistance = Math.sqrt(
         deltaX * deltaX + deltaZ * deltaZ
      );
      float yaw = (float)(Math.toDegrees(Math.atan2(deltaZ, deltaX)) - PLAYER_AIM_QUARTER_TURN);
      float pitch = (float)(
         -Math.toDegrees(Math.atan2(player.getEyeY() - (this.entity.getY() + PLAYER_AIM_EYE_HEIGHT), horizontalDistance))
      );
      this.updateRotation(yaw, pitch, horizontalDistance);
   }

   private sg.BotCombatSnapshot createCombatSnapshot(
      sg.CombatTrainingSession session, double distance, boolean inCombatRange, int additionalChargeTicks
   ) {
      boolean falling = !this.entity.onGround() && this.entity.fallDistance > 0.0F;
      float playerHealthRatio = session.getPlayerMaximumHealth() <= 0.0F ? 1.0F : session.getPlayerHealth() / session.getPlayerMaximumHealth();
      float attackCharge = sg.BotCombatPhysics.attackCharge(this.attackAgeTicks + Math.max(0, additionalChargeTicks));
      sg.CombatTrainingBot.Look look = this.getDelayedPlayerLook();
      if (look == null) {
         return new sg.BotCombatSnapshot(
            distance,
            inCombatRange,
            this.entity.onGround(),
            falling,
            attackCharge,
            playerHealthRatio,
            false,
            false,
            false,
            0.0,
            0,
            1.0F,
            99,
            false,
            0.0F,
            false,
            0.0F,
            false,
            UNKNOWN_PLAYER_WALL_DISTANCE,
            false,
            0.0F,
            UNKNOWN_PLAYER_DAMAGE_RATIO
         );
      }

      boolean playerHasPearlTarget = look.pearlAt() != null;
      return new sg.BotCombatSnapshot(
         distance,
         inCombatRange,
         this.entity.onGround(),
         falling,
         attackCharge,
         playerHealthRatio,
         look.trade(),
         playerHasPearlTarget && look.pearlAway() >= PEARL_ESCAPE_DISTANCE_THRESHOLD,
         playerHasPearlTarget && look.pearlAway() < PEARL_CLOSE_DISTANCE_THRESHOLD,
         look.pearlAway(),
         look.flightLeft(),
         look.charge(),
         look.swingAge(),
         look.sprinting(),
         look.facing(),
         look.eating(),
         look.absorb(),
         look.blocked(),
         look.toWall(),
         look.haste(),
         session.getRecentDamageRatio(),
         session.getRemainingCriticalHits()
      );
   }

   public int getReactionTicks() {
      return this.reactionTicks;
   }

   public Vec3 getBoundingBoxCenter() {
      return this.entity.getBoundingBox().getCenter();
   }

   public boolean isDead() {
      return this.dead;
   }

   private double[] extractMovementFeatures(
      LocalPlayer player,
      Vec3 position,
      double distance,
      float yaw,
      double yawSine,
      double yawCosine,
      Vec3 playerVelocity
   ) {
      double deltaX = player.getX() - position.x;
      double deltaZ = player.getZ() - position.z;
      double[] features = new double[17];
      features[0] = distance;
      features[1] = relativeYaw(deltaX, deltaZ, yaw);
      features[2] = wrapDegrees(yaw - this.previousFeatureYaw);
      features[3] = -playerVelocity.x * yawSine + playerVelocity.z * yawCosine;
      features[4] = playerVelocity.x * yawCosine + playerVelocity.z * yawSine;
      features[5] = player.getY() - position.y;
      features[6] = this.entity.onGround() ? 1.0 : 0.0;
      features[7] = this.previousForwardMovement * this.previousForwardMovement + this.previousStrafeMovement * this.previousStrafeMovement > FEATURE_MOVEMENT_THRESHOLD_SQUARED ? 1.0 : 0.0;
      features[8] = 1.0;
      features[9] = player.hurtTime > 0 ? 1.0 : 0.0;
      int recentHitCount = 0;

      for (int hitIndex = 0; hitIndex < this.hitTickCount; hitIndex++) {
         if (this.ageTicks - this.hitTickHistory[hitIndex] <= 40) {
            recentHitCount++;
         }
      }

      features[10] = recentHitCount;
      features[11] = Math.min(this.ticksSinceHit, 200);
      features[12] = Math.min(this.ticksSinceAttack, 200);
      features[13] = Math.min(this.ticksSincePlayerAttack, 200);
      features[14] = Math.min(this.ticksSinceAttackReset, 200);
      features[15] = this.previousForwardMovement;
      features[16] = this.previousStrafeMovement;
      this.previousFeatureYaw = yaw;
      return features;
   }

   private static boolean hasSpeedEffect(LocalPlayer player) {
      MobEffectInstance speedEffect = player.getEffect(MobEffects.MOVEMENT_SPEED);
      return speedEffect != null && speedEffect.getDuration() > 0;
   }

   private void beginKnockbackStagger(Vec3 velocity) {
      double horizontalSpeed = Math.sqrt(velocity.x * velocity.x + velocity.z * velocity.z);
      if (!(horizontalSpeed < KNOCKBACK_NORMAL_EPSILON)) {
         this.knockbackNormalX = velocity.x / horizontalSpeed;
         this.knockbackNormalZ = velocity.z / horizontalSpeed;
         this.knockbackStaggered = true;
         this.knockbackStaggerTicks = this.reactionTicks;
         this.applyMovementInput();
      }
   }

   private void setMovement(double forward, double strafe, boolean jump) {
      double[] normalizedMovement = sg.BotCombatPhysics.normalizeMovement(forward, strafe);
      boolean collisionJump = this.entity.horizontalCollision
         && this.entity.onGround()
         && (normalizedMovement[0] != 0.0 || normalizedMovement[1] != 0.0);
      this.forwardInput = normalizedMovement[0];
      this.strafeInput = normalizedMovement[1];
      this.jumpInput = jump || collisionJump;
      this.applyMovementInput();
   }

   private void tickPearlFlight(sg.CombatTrainingSession session, LocalPlayer player) {
      Vec3 previousPosition = this.pearlPosition;
      this.pearlVelocity = new Vec3(this.pearlVelocity.x * PEARL_HORIZONTAL_X_DRAG, (this.pearlVelocity.y - PEARL_GRAVITY) * PEARL_VERTICAL_DRAG, this.pearlVelocity.z * PEARL_HORIZONTAL_Z_DRAG);
      Vec3 nextPosition = this.pearlPosition.add(this.pearlVelocity);
      BlockHitResult blockHit = this.entity
         .level()
         .clip(new ClipContext(this.pearlPosition, nextPosition, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this.entity));
      boolean collided = blockHit.getType() != HitResult.Type.MISS;
      this.pearlPosition = collided ? blockHit.getLocation() : nextPosition;
      if (this.visualPearl != null) {
         this.visualPearl.setPos(this.pearlPosition.x, this.pearlPosition.y, this.pearlPosition.z);
         this.visualPearl.xOld = previousPosition.x;
         this.visualPearl.yOld = previousPosition.y;
         this.visualPearl.zOld = previousPosition.z;
         this.visualPearl.xo = previousPosition.x;
         this.visualPearl.yo = previousPosition.y;
         this.visualPearl.zo = previousPosition.z;
         this.visualPearl.setDeltaMovement(Vec3.ZERO);
      }

      if (collided || !(this.pearlPosition.distanceTo(this.entity.position()) < MAXIMUM_PEARL_FLIGHT_DISTANCE)) {
         Vec3 landingPosition = this.clampSpawnPosition(session, this.pearlPosition.add(0.0, PEARL_LANDING_Y_OFFSET, 0.0));
         this.teleport(landingPosition);
         this.pearlPosition = null;
         this.pearlVelocity = null;
         if (this.visualPearl != null) {
            this.visualPearl.discard();
            this.visualPearl = null;
         }

         this.entity
            .level()
            .playLocalSound(
               landingPosition.x,
               landingPosition.y,
               landingPosition.z,
               SoundEvents.ENDERMAN_TELEPORT,
               SoundSource.PLAYERS,
               1.0F,
               1.0F,
               false
            );
      }
   }

   public int getSpeedEffectSeconds() {
      return (int)(this.vitals.speedRemainingMillis() / MILLIS_PER_SECOND);
   }

   private Vec3 getDelayedPlayerPosition() {
      int delay = Math.min(this.reactionTicks, Math.min(this.playerPositionHistory.length - 1, this.playerPositionHistoryIndex - 1));
      Vec3 position = delay < 0
         ? null
         : this.playerPositionHistory[Math.floorMod(this.playerPositionHistoryIndex - 1 - delay, this.playerPositionHistory.length)];
      return position == null ? this.entity.position() : position;
   }

   private boolean attackPlayer(sg.CombatTrainingSession session, LocalPlayer player, int swingCooldown) {
      if (!this.canAttackPlayer(player)) {
         return false;
      }

      float attackCharge = sg.BotCombatPhysics.attackCharge(this.attackAgeTicks);
      boolean critical = sg.BotCombatPhysics.isCriticalHit(
         attackCharge,
         this.entity.onGround(),
         this.entity.fallDistance,
         this.entity.onClimbable(),
         this.entity.isInWater(),
         false,
         this.entity.isPassenger(),
         this.sprinting
      );
      this.entity.swing(InteractionHand.MAIN_HAND);
      sg.BotCombatPhysics.Hit hit = session.applyBotAttack(
         this, player, attackCharge, critical, this.sprinting
      );
      if (this.sprinting && sg.BotCombatPhysics.isFullyCharged(attackCharge)) {
         Vec3 velocity = this.entity.getDeltaMovement();
         double[] dampedVelocity = sg.BotCombatPhysics.dampSprintMomentum(
            velocity.x, velocity.y, velocity.z
         );
         this.entity.setDeltaMovement(dampedVelocity[0], dampedVelocity[1], dampedVelocity[2]);
         this.entity.setSprinting(false);
         this.sprinting = false;
         this.applyMovementInput();
      }

      this.attackAgeTicks = 0;
      this.attackCooldownTicks = sg.BotCombatPhysics.jitterCooldown(swingCooldown, this.random);
      this.ticksSinceAttack = 0;
      this.ticksSinceAttackReset = 0;
      return hit.landed();
   }

   public boolean isKnockbackStaggered() {
      return this.knockbackStaggered;
   }

   public double getMovementDistance() {
      double deltaX = this.entity.getX() - this.entity.xOld;
      double deltaY = this.entity.getY() - this.entity.yOld;
      double deltaZ = this.entity.getZ() - this.entity.zOld;
      return Math.sqrt(
         deltaX * deltaX
            + deltaY * deltaY
            + deltaZ * deltaZ
      );
   }

   private void equipKit(sg.CombatTrainingSession.Kit kit) {
      this.heldWeapon = kit.sword();
      this.equipItem(EquipmentSlot.MAINHAND, kit.sword());
      this.equipItem(EquipmentSlot.HEAD, kit.helmet());
      this.equipItem(EquipmentSlot.CHEST, kit.chest());
      this.equipItem(EquipmentSlot.LEGS, kit.legs());
      this.equipItem(EquipmentSlot.FEET, kit.boots());
   }

   private void interruptConsumption() {
      if (this.consumptionTicks > 0) {
         this.vitals.recordUseInterruption();
      }

      this.cancelConsumption();
   }

   private void applyEquipmentModifiers(EquipmentSlot slot, ItemStack stack) {
      List<sg.CombatTrainingBot.Worn> removedModifiers = this.equipmentModifiers.remove(slot);
      if (removedModifiers != null) {
         for (sg.CombatTrainingBot.Worn modifier : removedModifiers) {
            AttributeInstance attributeInstance = this.entity.getAttributes().getInstance(modifier.attribute());
            if (attributeInstance != null) {
               attributeInstance.removeModifier(modifier.id());
            }
         }
      }

      List<sg.CombatTrainingBot.Worn> addedModifiers = new ArrayList<>();
      stack.forEachModifier(slot, (attribute, attributeModifier) -> {
         AttributeInstance addedAttributeInstance = this.entity.getAttributes().getInstance(attribute);
         if (addedAttributeInstance != null) {
            addedAttributeInstance.removeModifier(attributeModifier.id());
            addedAttributeInstance.addTransientModifier(attributeModifier);
            addedModifiers.add(new sg.CombatTrainingBot.Worn(attribute, attributeModifier.id()));
         }
      });
      if (!addedModifiers.isEmpty()) {
         this.equipmentModifiers.put(slot, addedModifiers);
      }
   }

   sg.BotCombatPhysics.Hit takeDamage(float damage, float attackerYaw, boolean sprintKnockback, boolean critical) {
      if (this.dead) {
         return sg.BotCombatPhysics.NO_HIT;
      }

      sg.BotCombatPhysics.Hit hit = this.wounds.applyDamage(damage);
      if (!hit.landed()) {
         return hit;
      }

      if (critical) {
         this.lastPlayerCriticalHitTick = this.ageTicks;
      }

      this.vitals.takeDamage(hit.damage());
      this.applyKnockback(hit.full(), attackerYaw, sprintKnockback);
      this.interruptConsumption();
      this.entity.hurtTime = this.wounds.hurtTime;
      this.entity.hurtDuration = this.wounds.hurtDuration;
      this.syncEntityVitals();
      if (this.vitals.isDead()) {
         this.dead = true;
         this.entity.deathTime = 1;
      }

      return hit;
   }

   public float getEffectiveHealth() {
      return this.vitals.effectiveHealth();
   }

   public sg.BotCombatStepPlanner.Trick getCurrentTrick() {
      return this.stepPlanner.trick();
   }

   private boolean isPlayerOccluded(LocalPlayer player) {
      if (this.entity.level() == null) {
         return false;
      }

      BlockHitResult blockHit = this.entity
         .level()
         .clip(
            new ClipContext(
               this.entity.getEyePosition(),
               player.getBoundingBox().getCenter(),
               ClipContext.Block.COLLIDER,
               ClipContext.Fluid.NONE,
               this.entity
            )
         );
      return blockHit.getType() != HitResult.Type.MISS;
   }

   public sg.BotTacticPlanner.Tactic getCurrentTactic() {
      return this.tacticPlanner.currentTactic();
   }

   private sg.CombatTrainingBot.Look getDelayedPlayerLook() {
      int delay = Math.min(this.reactionTicks, Math.min(this.playerLookHistory.length - 1, this.ageTicks - 1));
      return delay < 0 ? null : this.playerLookHistory[Math.floorMod(this.ageTicks - delay, this.playerLookHistory.length)];
   }

   void stopMovement() {
      this.sprinting = false;
      this.forwardInput = 0.0;
      this.strafeInput = 0.0;
      this.jumpInput = false;
      this.entity.setMovementInput(0.0, 0.0, false, false);
      this.entity.setSprinting(false);
   }

   private void finishConsumption() {
      if (this.consumedItem == Items.POTION) {
         this.vitals.consumePotion(this.speedPotionUse ? 0.0F : POTION_HEAL_AMOUNT);
         this.speedEffectApplied = true;
         this.speedPotionUse = false;
         sg.CombatTrainingSession.replaceEffectAndModifiers(this.entity, MobEffects.MOVEMENT_SPEED, 3600, 2);
      } else {
         this.vitals.consumeGoldenApple();
      }

      this.consumedItem = null;
      this.equipItem(EquipmentSlot.MAINHAND, this.heldWeapon);
      if (this.entity.isUsingItem()) {
         this.entity.stopUsingItem();
      }

      this.syncEntityVitals();
      this.entity
         .level()
         .playLocalSound(
            this.entity.getX(),
            this.entity.getY(),
            this.entity.getZ(),
            SoundEvents.PLAYER_BURP,
            SoundSource.PLAYERS,
            BURP_SOUND_VOLUME,
            1.0F,
            false
         );
   }

   void setReactionTicks(int reactionTicks) {
      this.reactionTicks = Math.max(0, Math.min(this.playerPositionHistory.length - 1, reactionTicks));
   }

   private void retreat(sg.CombatTrainingSession session, LocalPlayer player, double movementSpeed) {
      Vec3 position = this.entity.position();
      double awayX = position.x - player.getX();
      double awayZ = position.z - player.getZ();
      double awayDistance = Math.sqrt(
         awayX * awayX + awayZ * awayZ
      );
      if (awayDistance < RETREAT_DIRECTION_EPSILON) {
         awayX = 1.0;
         awayDistance = 1.0;
      }

      this.aimAtPlayer(player);
      double[] movement = sg.BotCombatPhysics.toLocalMovement(
         awayX / awayDistance * movementSpeed,
         awayZ / awayDistance * movementSpeed,
         this.entity.getYRot()
      );
      this.setMovement(movement[0], movement[1], false);
      this.keepInsideArena(session);
   }

   private void equipItem(EquipmentSlot slot, Item item) {
      ItemStack stack = new ItemStack(item);
      stack.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
      if (item == Items.POTION) {
         stack.set(
            DataComponents.POTION_CONTENTS,
            new PotionContents(Optional.empty(), Optional.empty(), List.of(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 3600, 2)), Optional.empty())
         );
      }

      this.entity.setItemSlot(slot, stack);
      this.applyEquipmentModifiers(slot, stack);
   }

   private boolean beginConsumption(boolean preferSpeedPotion) {
      if (preferSpeedPotion && this.vitals.canConsumePotion()) {
         this.consumedItem = Items.POTION;
      } else if (this.vitals.canConsumeGoldenApple()) {
         this.consumedItem = Items.GOLDEN_APPLE;
      } else {
         if (!this.vitals.canConsumePotion()) {
            return false;
         }

         this.consumedItem = Items.POTION;
      }

      this.speedPotionUse = preferSpeedPotion && this.consumedItem == Items.POTION;
      this.equipItem(EquipmentSlot.MAINHAND, this.consumedItem);
      this.entity.startUsingItem(InteractionHand.MAIN_HAND);
      this.consumptionTicks = 32;
      return true;
   }

   private void cancelConsumption() {
      this.consumptionTicks = 0;
      this.consumedItem = null;
      this.speedPotionUse = false;
      this.equipItem(EquipmentSlot.MAINHAND, this.heldWeapon);
      if (this.entity.isUsingItem()) {
         this.entity.stopUsingItem();
      }
   }

   private void updateCombatAges(sg.CombatTrainingSession session, LocalPlayer player) {
      boolean receivedHit = this.entity.hurtTime > this.previousHurtTime;
      this.previousHurtTime = this.entity.hurtTime;
      if (receivedHit) {
         this.ticksSinceHit = 0;
         if (this.hitTickCount < this.hitTickHistory.length) {
            this.hitTickHistory[this.hitTickCount++] = this.ageTicks;
         } else {
            System.arraycopy(this.hitTickHistory, 1, this.hitTickHistory, 0, this.hitTickHistory.length - 1);
            this.hitTickHistory[this.hitTickHistory.length - 1] = this.ageTicks;
         }
      } else {
         this.ticksSinceHit = Math.min(999, this.ticksSinceHit + 1);
      }

      this.ticksSincePlayerAttack = Math.min(999, session.getAttackCooldownTicks());
      this.ticksSinceAttack = Math.min(999, this.ticksSinceAttack + 1);
      this.ticksSinceAttackReset = Math.min(999, this.ticksSinceAttackReset + 1);
   }

   private void updateRotation(float yaw, float pitch, double distance) {
      this.rotationController
         .update(yaw, pitch, this.entity.getYRot(), this.entity.getXRot(), distance <= ROTATION_CLOSE_DISTANCE);
      this.entity.setYRot(this.rotationController.getYaw());
      this.entity.setXRot(this.rotationController.getPitch());
      this.entity.setYHeadRot(this.rotationController.getYaw());
   }

   public sg.BotVitalsState getVitals() {
      return this.vitals;
   }

   private boolean isPlayerTradingCriticalHits() {
      int recentJumpCount = 0;

      for (int jumpIndex = 0; jumpIndex < this.playerJumpTickCount; jumpIndex++) {
         if (this.ageTicks - this.playerJumpTickHistory[jumpIndex] <= 60) {
            recentJumpCount++;
         }
      }

      if (recentJumpCount < 2) {
         return false;
      } else {
         return this.ageTicks - this.lastPlayerCriticalHitTick > 60 ? false : this.getPlayerMovementSpan() <= TRADE_MOVEMENT_SPAN_THRESHOLD;
      }
   }

   boolean isRemoved() {
      return this.entity.isRemoved() || this.entity.getRemovalReason() != null;
   }

   public sg.SimulatedBotPlayer getEntity() {
      return this.entity;
   }

   public Vec3 getPosition() {
      return this.entity.position();
   }

   CombatTrainingBot(
      sg.CombatTrainingSession session,
      ClientLevel level,
      LocalPlayer player,
      Random random,
      sg.BotCombatDifficulty difficulty,
      sg.CombatTrainingSession.Kit kit
   ) {
      this.random = random;
      this.tacticPlanner = new sg.BotTacticPlanner(random);
      this.stepPlanner = new sg.BotCombatStepPlanner(random);
      this.difficulty = difficulty;
      this.rotationController = new sg.QuantizedRotationController(random.nextLong());
      this.setDifficulty(difficulty);
      this.entity = new sg.SimulatedBotPlayer(level, new GameProfile(UUID.nameUUIDFromBytes(BOT_PROFILE_UUID_SEED.getBytes()), BOT_PROFILE_NAME));
      this.entity.setId(BOT_ENTITY_ID);
      this.entity.setHealth(INITIAL_BOT_HEALTH);
      this.equipKit(kit);
      this.orbitAngle = random.nextDouble() * INITIAL_ORBIT_PI * INITIAL_ORBIT_PI_MULTIPLIER;
      this.orbitRadius = INITIAL_ORBIT_RADIUS + random.nextDouble() * INITIAL_ORBIT_RADIUS_RANGE;
      this.orbitAngularVelocity = (random.nextBoolean() ? 1 : -1) * (INITIAL_ORBIT_ANGULAR_SPEED + random.nextDouble() * INITIAL_ORBIT_ANGULAR_SPEED_RANGE);
      this.orbitUpdateTicks = 12 + random.nextInt(24);
      this.attackCooldownTicks = difficulty.swing();
      this.teleport(this.clampSpawnPosition(session, player.position().add(Math.cos(this.orbitAngle) * this.orbitRadius, 0.0, Math.sin(this.orbitAngle) * this.orbitRadius)));
      level.addEntity(this.entity);
   }

   boolean tick(sg.CombatTrainingSession session, LocalPlayer player, sg.BotCombatDifficulty difficulty) {
      this.setDifficulty(difficulty);
      double movementSpeed = this.difficulty.press();
      int swingCooldown = this.difficulty.swing();
      this.playerPositionHistory[this.playerPositionHistoryIndex % this.playerPositionHistory.length] = player.position();
      this.playerPositionHistoryIndex++;
      if (this.dead) {
         this.entity.setMovementInput(0.0, 0.0, false, false);
         this.entity.setSprinting(false);
         this.entity.deathTime = Math.min(20, this.entity.deathTime + 1);
         return ++this.deathTicks < 24;
      }

      this.wounds.tick();
      this.entity.hurtTime = this.wounds.hurtTime;
      this.entity.hurtDuration = this.wounds.hurtDuration;
      this.attackAgeTicks = Math.min(999, this.attackAgeTicks + 1);
      this.sprinting = false;
      this.ageTicks++;
      if (this.knockbackStaggered) {
         if (!this.entity.onGround()) {
            this.knockbackStaggerTicks = this.reactionTicks;
         } else if (--this.knockbackStaggerTicks <= 0) {
            this.knockbackStaggered = false;
         }
      }

      this.updateCombatAges(session, player);
      this.observePlayer(session, player);
      if (this.speedEffectApplied && !this.vitals.hasSpeedEffect()) {
         this.speedEffectApplied = false;
         sg.CombatTrainingSession.removeEffectAndModifiers(this.entity, MobEffects.MOVEMENT_SPEED);
      }

      if (session.usesTacticalCombatPlanner()) {
         this.tickTacticalCombat(session, player, movementSpeed, swingCooldown);
         return true;
      }

      sg.CombatMovementModel learnedModel = getLearnedMovementModel();
      if (learnedModel != null
         && this.tickLearnedMovement(session, player, learnedModel, movementSpeed, swingCooldown)) {
         return true;
      }

      if (--this.orbitUpdateTicks <= 0) {
         this.orbitAngularVelocity = -Math.signum(this.orbitAngularVelocity) * (ORBIT_ANGULAR_SPEED + this.random.nextDouble() * ORBIT_ANGULAR_SPEED_RANGE);
         this.orbitRadius = ORBIT_RADIUS + this.random.nextDouble() * ORBIT_RADIUS_RANGE;
         this.orbitUpdateTicks = 10 + this.random.nextInt(26);
         if (this.random.nextInt(100) < 38) {
            this.orbitPauseTicks = 6 + this.random.nextInt(16);
         }
      }

      if (this.orbitPauseTicks > 0) {
         this.orbitPauseTicks--;
      } else {
         this.orbitAngle = this.orbitAngle + this.orbitAngularVelocity;
      }

      Vec3 orbitTarget = player.position().add(Math.cos(this.orbitAngle) * this.orbitRadius, 0.0, Math.sin(this.orbitAngle) * this.orbitRadius);
      Vec3 orbitDelta = orbitTarget.subtract(this.entity.position());
      double orbitDistance = Math.sqrt(
         orbitDelta.x * orbitDelta.x + orbitDelta.z * orbitDelta.z
      );
      double orbitSpeed = this.orbitPauseTicks > 0 ? 0.0 : movementSpeed;
      double movementX = orbitDistance > orbitSpeed
         ? orbitDelta.x * orbitSpeed / orbitDistance
         : orbitDelta.x;
      double movementZ = orbitDistance > orbitSpeed
         ? orbitDelta.z * orbitSpeed / orbitDistance
         : orbitDelta.z;
      this.aimAtPlayer(player);
      double[] localMovement = sg.BotCombatPhysics.toLocalMovement(movementX, movementZ, this.entity.getYRot());
      this.sprinting = localMovement[0] > ORBIT_SPRINT_FORWARD_THRESHOLD && orbitDistance > ORBIT_SPRINT_DISTANCE_THRESHOLD;
      this.setMovement(localMovement[0], localMovement[1], this.random.nextInt(55) == 0);
      this.keepInsideArena(session);
      if (--this.attackCooldownTicks <= 0) {
         this.attackPlayer(session, player, swingCooldown);
      }

      return true;
   }

   private double[] sampleBiasedMovement(sg.CombatMovementModel.MovementPrediction prediction, double forwardBias, double strafeBias) {
      double[] weights = new double[9];
      double totalWeight = 0.0;

      for (int directionIndex = 0; directionIndex < 9; directionIndex++) {
         double[] direction = sg.CombatMovementModel.getDirectionVector(directionIndex);
         double directionalBias = directionIndex == 0
            ? 0.0
            : direction[0] * forwardBias + direction[1] * strafeBias;
         weights[directionIndex] = prediction.dirs()[directionIndex]
            * Math.exp(MOVEMENT_DIRECTION_BIAS_WEIGHT * directionalBias);
         totalWeight += weights[directionIndex];
      }

      if (totalWeight <= 0.0) {
         return new double[]{forwardBias, strafeBias};
      }

      double sample = this.random.nextDouble() * totalWeight;

      for (int selectedIndex = 0; selectedIndex < 9; selectedIndex++) {
         sample -= weights[selectedIndex];
         if (sample <= 0.0) {
            return sg.CombatMovementModel.getDirectionVector(selectedIndex);
         }
      }

      return new double[]{0.0, 0.0};
   }

   private double getPlayerMovementSpan() {
      int sampleCount = Math.min(this.playerMovementHistoryIndex, this.playerMovementHistory.length);
      if (sampleCount < 8) {
         return INSUFFICIENT_MOVEMENT_HISTORY_SPAN;
      }

      double minX = INITIAL_MIN_PLAYER_X;
      double maxX = INITIAL_MAX_PLAYER_X;
      double minZ = INITIAL_MIN_PLAYER_Z;
      double maxZ = INITIAL_MAX_PLAYER_Z;

      for (int sampleIndex = 0; sampleIndex < sampleCount; sampleIndex++) {
         Vec3 position = this.playerMovementHistory[sampleIndex];
         if (position != null) {
            minX = Math.min(minX, position.x);
            maxX = Math.max(maxX, position.x);
            minZ = Math.min(minZ, position.z);
            maxZ = Math.max(maxZ, position.z);
         }
      }

      return Math.max(maxX - minX, maxZ - minZ);
   }

   private boolean tickLearnedMovement(
      sg.CombatTrainingSession session,
      LocalPlayer player,
      sg.CombatMovementModel model,
      double movementSpeed,
      int swingCooldown
   ) {
      Vec3 position = this.entity.position();
      double deltaX = player.getX() - position.x;
      double deltaZ = player.getZ() - position.z;
      double distance = Math.sqrt(
         deltaX * deltaX + deltaZ * deltaZ
      );
      float yaw = this.entity.getYRot();
      double yawSine = Math.sin(Math.toRadians(yaw));
      double yawCosine = Math.cos(Math.toRadians(yaw));
      Vec3 playerVelocity = this.hasPreviousPlayerPosition ? player.position().subtract(this.previousPlayerPosition) : Vec3.ZERO;
      this.previousPlayerPosition = player.position();
      this.hasPreviousPlayerPosition = true;
      sg.CombatMovementModel.MovementPrediction prediction = model.predict(
         this.extractMovementFeatures(
            player,
            position,
            distance,
            yaw,
            yawSine,
            yawCosine,
            playerVelocity
         )
      );
      double[] direction = sg.CombatMovementModel.getDirectionVector(prediction.pick(this.random));
      double forward = direction[0] * movementSpeed;
      double strafe = direction[1] * movementSpeed;
      this.sprinting = this.vitals.canSprint() && direction[0] > LEARNED_SPRINT_FORWARD_THRESHOLD && distance > LEARNED_SPRINT_DISTANCE_THRESHOLD;
      this.aimAtPlayer(player);
      this.setMovement(forward, strafe, prediction.jump() > LEARNED_JUMP_THRESHOLD);
      this.keepInsideArena(session);
      double[] actualMovement = sg.BotCombatPhysics.toLocalMovement(
         this.entity.getX() - this.entity.xOld, this.entity.getZ() - this.entity.zOld, this.entity.getYRot()
      );
      this.previousForwardMovement = actualMovement[0];
      this.previousStrafeMovement = actualMovement[1];
      this.attackCooldownTicks--;
      boolean retryAttack = sg.BotCombatPhysics.shouldRetryAttackAfterDelay(this.ticksSinceAttack, distance, LEARNED_RETRY_ATTACK_DISTANCE);
      if ((prediction.attack() > LEARNED_ATTACK_THRESHOLD || retryAttack) && this.attackCooldownTicks <= 0) {
         this.attackPlayer(session, player, swingCooldown);
      }

      return true;
   }

   private static double relativeYaw(double deltaX, double deltaZ, float yaw) {
      double targetYaw = Math.toDegrees(Math.atan2(deltaZ, deltaX)) - RELATIVE_YAW_QUARTER_TURN;
      return wrapDegrees((float)targetYaw - yaw);
   }

   private void syncEntityVitals() {
      this.entity.setHealth(Math.max(MINIMUM_ENTITY_HEALTH, Math.min(MAXIMUM_ENTITY_HEALTH, this.vitals.health())));
      this.entity.setAbsorptionAmount(this.vitals.absorption());
   }

   private static Vec3 predictChasePearlLanding(Vec3 landingPosition, LocalPlayer player, sg.BotCombatSnapshot snapshot) {
      double awayX = landingPosition.x - player.getX();
      double awayZ = landingPosition.z - player.getZ();
      double awayDistance = Math.sqrt(
         awayX * awayX + awayZ * awayZ
      );
      if (awayDistance < CHASE_PEARL_DIRECTION_EPSILON) {
         return landingPosition;
      }

      double playerSpeed = snapshot.foeHaste() ? SPEED_PLAYER_MOVEMENT_PER_TICK : NORMAL_PLAYER_MOVEMENT_PER_TICK;
      double predictionDistance = Math.min(MAXIMUM_CHASE_PREDICTION_DISTANCE, playerSpeed * (12 + snapshot.foeFlightLeft() + 20));
      return new Vec3(
         landingPosition.x + awayX / awayDistance * predictionDistance,
         landingPosition.y,
         landingPosition.z + awayZ / awayDistance * predictionDistance
      );
   }

   private record Look(
      boolean trade,
      Vec3 pearlAt,
      double pearlAway,
      int flightLeft,
      float charge,
      int swingAge,
      boolean sprinting,
      float facing,
      boolean eating,
      float absorb,
      boolean blocked,
      double toWall,
      boolean haste
   ) {
   }

   private record Worn(Holder<Attribute> attribute, ResourceLocation id) {
   }
}
