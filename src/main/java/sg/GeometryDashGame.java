package sg;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class GeometryDashGame {
   private static final double ны = 4.0;
   private static final double нь = 26.0;
   private static final double н必 = 2.0;
   private static final double н0 = 6.0;
   private static final double нс = 24.0;
   private static final double ну = 100.0;
   private static final double н3 = 1.6;
   private static final double нП = 3.0;
   private static final double нэ = 0.02;
   private static final BlockState LOW_OBSTACLE_BLOCK = Blocks.SEA_LANTERN.defaultBlockState();
   private static final BlockState HIGH_OBSTACLE_BLOCK = Blocks.SHROOMLIGHT.defaultBlockState();
   private static final BlockState WALL_OBSTACLE_BLOCK = Blocks.REDSTONE_BLOCK.defaultBlockState();
   private static final int ъ4 = 2146883647;
   private static final int ъц = 6;
   private static final sg.GeometryDashGame.Pace[] PACES = new sg.GeometryDashGame.Pace[]{
      new sg.GeometryDashGame.Pace(sg.GeometryDashGame.EASY_PACE_LABEL, sg.GeometryDashGame.EASY_PACE_SPEED, 4),
      new sg.GeometryDashGame.Pace(sg.GeometryDashGame.HARD_PACE_LABEL, sg.GeometryDashGame.HARD_PACE_SPEED, 3),
      new sg.GeometryDashGame.Pace(sg.GeometryDashGame.INSANE_PACE_LABEL, sg.GeometryDashGame.INSANE_PACE_SPEED, 2)
   };
   public static final int TRANSITION_TICKS = 10;
   private static final int ъо = 26;
   private static final int ъе = 60;
   private final List<sg.GeometryDashGame.Panel> panels = new ArrayList<>();
   private final List<sg.GeometryDashGame.Wave> waves = new ArrayList<>();
   private final sg.NoteBlockGroovePlayer groovePlayer = new sg.NoteBlockGroovePlayer();
   private int nextDisplaySerial;
   private boolean active;
   private boolean running;
   private int levelIndex;
   private int paceIndex;
   private int ageTicks;
   private int exitTicks;
   private int outsideCorridorTicks;
   private int spawnedWaveCount;
   private int passedWaveCount;
   private int waveCountdownTicks;
   private int attemptCount;
   private int hitFlashTicks;
   private int successFlashTicks;
   private final float[][] bestProgressByLevelAndPace = new float[sg.FiveLaneTrainingLevels.LEVELS.length][PACES.length];
   private sg.TrainingCorridorBuilder corridor;
   private sg.TrainingCorridorBuilder restoringCorridor;
   private LocalPlayer player;
   private ClientLevel level;
   private Vec3 origin = Vec3.ZERO;
   private Vec3 returnPosition = Vec3.ZERO;
   private boolean returnPositionSaved;
   private Vec3 forwardDirection = new Vec3(1.0, 0.0, 0.0);
   private Vec3 rightDirection = new Vec3(0.0, 0.0, 1.0);
   private static final float HIT_FLASH_DURATION_TICKS = 26.0F;
   private static final float TRANSITION_DURATION_TICKS = 10.0F;
   private static final double CORRIDOR_HEIGHT_ABOVE_PLAYER = 100.0;
   private static final double CEILING_HEIGHT_MARGIN = 6.0;
   private static final double FLOOR_HEIGHT_MARGIN = 4.0;
   private static final double ORIGIN_X_CENTER = 0.5;
   private static final double ORIGIN_Z_CENTER = 0.5;
   private static final double CORRIDOR_HALF_WIDTH = 4.0;
   private static final double CORRIDOR_LENGTH = 26.0;
   private static final double CORRIDOR_FLOOR_DEPTH = 2.0;
   private static final double CORRIDOR_HEIGHT = 6.0;
   private static final double LEVEL_PANEL_ROW_WIDTH = 4.0;
   private static final double LEVEL_PANEL_ROW_CENTER_DIVISOR = 2.0;
   private static final double LEVEL_PANEL_HEIGHT = 1.2;
   private static final double LEVEL_PANEL_HALF_WIDTH_SCALE = 0.45;
   private static final double START_PANEL_HEIGHT = 2.5;
   private static final double START_PANEL_HALF_WIDTH = 0.95;
   private static final double PACE_PANEL_HEIGHT = 3.6;
   private static final double PACE_PANEL_HALF_WIDTH = 0.85;
   private static final double PANEL_FORWARD_OFFSET = -4.4;
   private static final double PANEL_HALF_HEIGHT = 0.34;
   private static final double PANEL_HALF_DEPTH = 0.07;
   private static final double MAXIMUM_PANEL_HIT_DISTANCE = 6.0;
   private static final double NO_PANEL_HIT_DISTANCE = -1.0;
   private static final double FALL_RECOVERY_HEIGHT_OFFSET = 0.5;
   private static final double CORRIDOR_CONTAINS_Y_OFFSET = 0.1;
   private static final double WAVE_SPAWN_DISTANCE = 24.0;
   private static final double DISPLAY_SPAWN_DISTANCE = 24.0;
   private static final int FIRST_DISPLAY_ENTITY_ID = 2146883647;
   private static final int DISPLAY_ENTITY_SERIAL_MASK = 65535;
   private static final double WAVE_REMOVAL_DISTANCE = -3.0;
   private static final double SWEPT_OBSTACLE_BACK_HALF_DEPTH = 0.5;
   private static final double PLAYER_FORWARD_HALF_DEPTH = 0.3;
   private static final double SWEPT_OBSTACLE_FRONT_HALF_DEPTH = 0.5;
   private static final double PLAYER_BACK_HALF_DEPTH = 0.3;
   private static final double SUPPORT_PREVIOUS_Y_TOLERANCE = 0.02;
   private static final double SUPPORT_CURRENT_Y_TOLERANCE = 0.02;
   private static final float FEEDBACK_SOUND_VOLUME = 0.7F;
   private static final double CENTER_LANE_INDEX = 2.0;
   private static final double HIGH_OBSTACLE_MIN_Y = 1.6;
   private static final double WALL_OBSTACLE_HEIGHT = 3.0;
   private static final double OBSTACLE_MIN_X_OFFSET = 0.5;
   private static final double OBSTACLE_MIN_Z_OFFSET = 0.5;
   private static final double OBSTACLE_MAX_X_OFFSET = 0.5;
   private static final double OBSTACLE_MAX_Z_OFFSET = 0.5;
   private static final String STOP_PANEL_LABEL = "Стоп";
   private static final String START_PANEL_LABEL = "Старт";
   private static final String EASY_PACE_LABEL = "Легко";
   private static final double EASY_PACE_SPEED = 0.5;
   private static final String HARD_PACE_LABEL = "Жёстко";
   private static final double HARD_PACE_SPEED = 0.66;
   private static final String INSANE_PACE_LABEL = "Безумно";
   private static final double INSANE_PACE_SPEED = 0.98;

   public int getSuccessFlashTicks() {
      return this.successFlashTicks;
   }

   private void selectLevel(int levelIndex) {
      if (this.levelIndex != levelIndex) {
         this.levelIndex = levelIndex;
         this.resetAttempt(false);
         this.running = false;
      }
   }

   private int getWaveIntervalTicks() {
      return PACES[this.paceIndex].gap();
   }

   public void stop() {
      if (this.restoringCorridor != null && this.corridor != null) {
         Minecraft minecraft = Minecraft.getInstance();
         if (this.restoringCorridor.level() == minecraft.level && minecraft.level != null) {
            while (!this.restoringCorridor.restoreBatch(minecraft.level)) {
            }
         }

         this.restoringCorridor = null;
      }

      if (this.corridor != null) {
         this.restoringCorridor = this.corridor;
      }

      if (this.active && this.player != null && this.returnPositionSaved) {
         this.player.fallDistance = 0.0F;
         this.teleportPlayer(this.player, this.returnPosition);
      }

      this.corridor = null;
      this.level = null;
      this.player = null;
      this.returnPositionSaved = false;
      this.active = false;
      this.running = false;
      this.exitTicks = 0;
      this.removeWaves();
      this.panels.clear();
   }

   private void playFeedbackSound(LocalPlayer player, SoundEvent sound) {
      player.level()
         .playLocalSound(
            player.getX(),
            player.getY(),
            player.getZ(),
            sound,
            SoundSource.PLAYERS,
            FEEDBACK_SOUND_VOLUME,
            1.0F,
            false
         );
   }

   public Vec3 getRightDirection() {
      return this.rightDirection;
   }

   private void toggleRunning() {
      this.running = !this.running;
      if (this.running) {
         this.resetAttempt(false);
         this.attemptCount = 1;
         if (this.player != null) {
            this.teleportPlayer(this.player, this.origin);
         }
      }
   }

   private void resetAttempt(boolean preserveAttemptCount) {
      this.removeWaves();
      this.spawnedWaveCount = 0;
      this.passedWaveCount = 0;
      this.waveCountdownTicks = 0;
      this.successFlashTicks = 0;
      this.groovePlayer.reset();
      if (!preserveAttemptCount) {
         this.attemptCount = 0;
      }
   }

   public boolean isActive() {
      return this.active;
   }

   public void clickAimedPanel() {
      if (this.active && this.exitTicks <= 0 && this.player != null && this.corridor != null) {
         if (this.corridor.isNearEntrance(this.player.position())) {
            Vec3 eyePosition = this.player.getEyePosition();
            Vec3 lookDirection = this.player.getLookAngle();
            sg.GeometryDashGame.Panel selectedPanel = null;
            double nearestHitDistance = MAXIMUM_PANEL_HIT_DISTANCE;

            for (sg.GeometryDashGame.Panel panel : this.panels) {
               double hitDistance = sg.RayIntersections.intersectAabb(eyePosition, lookDirection, panel.bounds);
               if (hitDistance != NO_PANEL_HIT_DISTANCE && !(hitDistance >= nearestHitDistance)) {
                  nearestHitDistance = hitDistance;
                  selectedPanel = panel;
               }
            }

            if (selectedPanel != null) {
               selectedPanel.activate();
            }
         }
      }
   }

   public void requestExit() {
      if (this.active && this.exitTicks <= 0) {
         this.exitTicks = 10;
         this.running = false;
      }
   }

   public List<sg.GeometryDashGame.Panel> getPanels() {
      return this.panels;
   }

   public AABB getObstacleBounds(double distance, int laneIndex, char obstacleType) {
      double laneOffset = laneIndex - CENTER_LANE_INDEX;
      double centerX = this.origin.x + this.forwardDirection.x * distance + this.rightDirection.x * laneOffset;
      double centerZ = this.origin.z + this.forwardDirection.z * distance + this.rightDirection.z * laneOffset;
      double minY = this.origin.y + (obstacleType == '^' ? HIGH_OBSTACLE_MIN_Y : 0.0);
      double maxY = minY + (obstacleType == 'X' ? WALL_OBSTACLE_HEIGHT : 1.0);
      return new AABB(
         centerX - OBSTACLE_MIN_X_OFFSET,
         minY,
         centerZ - OBSTACLE_MIN_Z_OFFSET,
         centerX + OBSTACLE_MAX_X_OFFSET,
         maxY,
         centerZ + OBSTACLE_MAX_Z_OFFSET
      );
   }

   private void tickWavesAndCollisions(LocalPlayer player) {
      double waveSpeed = this.getWaveSpeed();
      AABB playerBounds = player.getBoundingBox();
      double verticalVelocity = player.getDeltaMovement().y;
      double forwardDistance = player.position().subtract(this.origin).dot(this.forwardDirection);
      boolean collided = false;
      double highestSupportY = Double.NEGATIVE_INFINITY;

      for (int waveIndex = this.waves.size() - 1; waveIndex >= 0; waveIndex--) {
         sg.GeometryDashGame.Wave wave = this.waves.get(waveIndex);
         wave.previousDistance = wave.distance;
         wave.distance -= waveSpeed;
         if (wave.distance < WAVE_REMOVAL_DISTANCE) {
            wave.removeDisplays();
            this.waves.remove(waveIndex);
            this.passedWaveCount++;
         } else {
            boolean crossesPlayer = Math.min(wave.distance, wave.previousDistance) - SWEPT_OBSTACLE_BACK_HALF_DEPTH
                  < forwardDistance + PLAYER_FORWARD_HALF_DEPTH
               && Math.max(wave.distance, wave.previousDistance) + SWEPT_OBSTACLE_FRONT_HALF_DEPTH > forwardDistance - PLAYER_BACK_HALF_DEPTH;

            for (int laneIndex = 0; laneIndex < 5; laneIndex++) {
               char obstacleType = wave.getObstacleType(laneIndex);
               if (obstacleType != '.') {
                  AABB obstacleBounds = this.getObstacleBounds(wave.distance, laneIndex, obstacleType);
                  Display.BlockDisplay[] displays = wave.displays[laneIndex];
                  if (displays != null) {
                     for (int blockIndex = 0;
                        blockIndex < displays.length;
                        blockIndex++
                     ) {
                        Display.BlockDisplay display = displays[blockIndex];
                        if (display != null) {
                           display.xOld = display.getX();
                           display.yOld = display.getY();
                           display.zOld = display.getZ();
                           display.setPos(
                              obstacleBounds.minX,
                              obstacleBounds.minY + blockIndex,
                              obstacleBounds.minZ
                           );
                        }
                     }
                  }

                  AABB sweptBounds = obstacleBounds.minmax(
                     this.getObstacleBounds(wave.previousDistance, laneIndex, obstacleType)
                  );
                  boolean horizontalOverlap = playerBounds.minX < sweptBounds.maxX
                     && playerBounds.maxX > sweptBounds.minX
                     && playerBounds.minZ < sweptBounds.maxZ
                     && playerBounds.maxZ > sweptBounds.minZ;
                  if (horizontalOverlap) {
                     double obstacleTopY = sweptBounds.maxY;
                     if (verticalVelocity <= 0.0
                        && player.yOld >= obstacleTopY - SUPPORT_PREVIOUS_Y_TOLERANCE
                        && playerBounds.minY <= obstacleTopY + SUPPORT_CURRENT_Y_TOLERANCE) {
                        highestSupportY = Math.max(highestSupportY, obstacleTopY);
                     } else if (!wave.passedPlayer
                        && !collided
                        && playerBounds.minY < obstacleTopY
                        && playerBounds.maxY > sweptBounds.minY) {
                        collided = true;
                     }
                  }
               }
            }

            if (crossesPlayer) {
               wave.passedPlayer = true;
            }
         }
      }

      if (collided) {
         this.onCollision(player);
      } else {
         if (highestSupportY > Double.NEGATIVE_INFINITY) {
            player.setPos(player.getX(), highestSupportY, player.getZ());
            Vec3 velocity = player.getDeltaMovement();
            player.setDeltaMovement(velocity.x, 0.0, velocity.z);
            player.setOnGround(true);
            player.fallDistance = 0.0F;
         }

         if (this.spawnedWaveCount >= this.getLevel().waves().length && this.waves.isEmpty()) {
            this.bestProgressByLevelAndPace[this.levelIndex][this.paceIndex] = 1.0F;
            this.successFlashTicks = 60;
            this.running = false;
            this.groovePlayer.playResult(player, true);
            this.playFeedbackSound(player, SoundEvents.PLAYER_LEVELUP);
         }
      }
   }

   public Vec3 getForwardDirection() {
      return this.forwardDirection;
   }

   public int getHitFlashTicks() {
      return this.hitFlashTicks;
   }

   public float getProgress() {
      int levelLength = this.getLevel().length();
      return levelLength <= 0 ? 0.0F : Mth.clamp((float)this.passedWaveCount / levelLength, 0.0F, 1.0F);
   }

   private sg.GeometryDashGame.Panel createPanel(
      double rightOffset,
      double height,
      double halfWidth,
      Supplier<String> labelSupplier,
      BooleanSupplier selectedSupplier,
      Runnable action
   ) {
      double forwardOffset = PANEL_FORWARD_OFFSET;
      Vec3 center = this.origin
         .add(this.forwardDirection.scale(forwardOffset))
         .add(this.rightDirection.scale(rightOffset))
         .add(0.0, height, 0.0);
      double halfHeight = PANEL_HALF_HEIGHT;
      double halfDepth = PANEL_HALF_DEPTH;
      double halfExtentX = Math.abs(this.rightDirection.x) * halfWidth + Math.abs(this.forwardDirection.x) * halfDepth;
      double halfExtentZ = Math.abs(this.rightDirection.z) * halfWidth + Math.abs(this.forwardDirection.z) * halfDepth;
      return new sg.GeometryDashGame.Panel(
         labelSupplier,
         selectedSupplier,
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

   private void createPanels() {
      this.panels.clear();
      double panelSpacing = LEVEL_PANEL_ROW_WIDTH / sg.FiveLaneTrainingLevels.LEVELS.length;
      double firstPanelOffset = -(panelSpacing * (sg.FiveLaneTrainingLevels.LEVELS.length - 1)) / LEVEL_PANEL_ROW_CENTER_DIVISOR;

      for (int levelIndex = 0; levelIndex < sg.FiveLaneTrainingLevels.LEVELS.length; levelIndex++) {
         int selectedLevelIndex = levelIndex;
         this.panels
            .add(
               this.createPanel(
                  firstPanelOffset + panelSpacing * levelIndex,
                  LEVEL_PANEL_HEIGHT,
                  panelSpacing * LEVEL_PANEL_HALF_WIDTH_SCALE,
                  () -> sg.FiveLaneTrainingLevels.LEVELS[selectedLevelIndex].name(),
                  () -> this.levelIndex == selectedLevelIndex,
                  () -> this.selectLevel(selectedLevelIndex)
               )
            );
      }

      this.panels.add(this.createPanel(0.0, START_PANEL_HEIGHT, START_PANEL_HALF_WIDTH, () -> this.running ? STOP_PANEL_LABEL : START_PANEL_LABEL, () -> this.running, this::toggleRunning));
      this.panels.add(this.createPanel(0.0, PACE_PANEL_HEIGHT, PACE_PANEL_HALF_WIDTH, this::getPaceName, () -> this.paceIndex > 0, this::cyclePace));
   }

   public sg.FiveLaneTrainingLevels.Level getLevel() {
      return sg.FiveLaneTrainingLevels.LEVELS[this.levelIndex];
   }

   public float getHitFlashProgress() {
      return this.hitFlashTicks / HIT_FLASH_DURATION_TICKS;
   }

   private void cyclePace() {
      this.paceIndex = (this.paceIndex + 1) % PACES.length;
      this.resetAttempt(false);
      this.running = false;
   }

   private void onCollision(LocalPlayer player) {
      this.bestProgressByLevelAndPace[this.levelIndex][this.paceIndex] = Math.max(this.bestProgressByLevelAndPace[this.levelIndex][this.paceIndex], this.getProgress());
      this.hitFlashTicks = 26;
      this.attemptCount++;
      this.removeWaves();
      this.groovePlayer.playResult(player, false);
      this.playFeedbackSound(player, SoundEvents.GENERIC_EXPLODE.value());
      this.teleportPlayer(player, this.origin);
   }

   public float getTransitionProgress(float partialTick) {
      if (!this.active) {
         return 0.0F;
      }

      float transitionTicks = this.exitTicks > 0 ? this.exitTicks - partialTick : this.ageTicks + partialTick;
      return Mth.clamp(transitionTicks / TRANSITION_DURATION_TICKS, 0.0F, 1.0F);
   }

   private void spawnNextWave() {
      sg.FiveLaneTrainingLevels.Level level = this.getLevel();
      if (this.spawnedWaveCount < level.waves().length) {
         if (this.waveCountdownTicks > 0) {
            this.waveCountdownTicks--;
         } else {
            String pattern = level.waves()[this.spawnedWaveCount++];
            this.waveCountdownTicks = this.getWaveIntervalTicks() - 1;
            sg.GeometryDashGame.Wave wave = new sg.GeometryDashGame.Wave(pattern, WAVE_SPAWN_DISTANCE);

            for (int laneIndex = 0; laneIndex < 5; laneIndex++) {
               char obstacleType = wave.getObstacleType(laneIndex);
               if (obstacleType != '.') {
                  wave.displays[laneIndex] = this.createObstacleDisplays(
                     obstacleType, this.getObstacleBounds(DISPLAY_SPAWN_DISTANCE, laneIndex, obstacleType)
                  );
               }
            }

            this.waves.add(wave);
         }
      }
   }

   public int getLevelIndex() {
      return this.levelIndex;
   }

   private double getWaveSpeed() {
      return PACES[this.paceIndex].speed();
   }

   public boolean isRunning() {
      return this.running;
   }

   public int getAttemptCount() {
      return this.attemptCount;
   }

   public Vec3 getOrigin() {
      return this.origin;
   }

   private Display.BlockDisplay[] createObstacleDisplays(char obstacleType, AABB bounds) {
      int blockCount = (int)Math.round(bounds.maxY - bounds.minY);

      BlockState blockState = switch (obstacleType) {
         case 'X' -> WALL_OBSTACLE_BLOCK;
         case '^' -> HIGH_OBSTACLE_BLOCK;
         default -> LOW_OBSTACLE_BLOCK;
      };
      Display.BlockDisplay[] displays = new Display.BlockDisplay[blockCount];

      for (int blockIndex = 0; blockIndex < blockCount; blockIndex++) {
         Display.BlockDisplay display = new Display.BlockDisplay(EntityType.BLOCK_DISPLAY, this.level);
         display.setId(FIRST_DISPLAY_ENTITY_ID + (this.nextDisplaySerial++ & DISPLAY_ENTITY_SERIAL_MASK));
         display.setBlockState(blockState);
         display.setPos(bounds.minX, bounds.minY + blockIndex, bounds.minZ);
         display.setOldPosAndRot();
         this.level.addEntity(display);
         displays[blockIndex] = display;
      }

      return displays;
   }

   public float getBestProgress() {
      return this.bestProgressByLevelAndPace[this.levelIndex][this.paceIndex];
   }

   private void removeWaves() {
      for (sg.GeometryDashGame.Wave wave : this.waves) {
         wave.removeDisplays();
      }

      this.waves.clear();
   }

   public void tick() {
      if (this.restoringCorridor != null) {
         Minecraft restoreMinecraft = Minecraft.getInstance();
         if (restoreMinecraft.level == null || this.restoringCorridor.level() != restoreMinecraft.level) {
            this.restoringCorridor = null;
         } else if (this.restoringCorridor.restoreBatch(restoreMinecraft.level)) {
            this.restoringCorridor = null;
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
            if (this.corridor != null && !this.corridor.isComplete()) {
               this.corridor.applyBatch(minecraft.level);
            }

            if (this.exitTicks > 0 && --this.exitTicks <= 0) {
               this.stop();
            } else {
               if (this.corridor != null && this.corridor.isComplete()) {
                  this.outsideCorridorTicks = this.corridor.contains(player.position().add(0.0, CORRIDOR_CONTAINS_Y_OFFSET, 0.0)) ? 0 : this.outsideCorridorTicks + 1;
                  if (this.outsideCorridorTicks > 10) {
                     this.stop();
                     return;
                  }

                  player.fallDistance = 0.0F;
               } else {
                  this.outsideCorridorTicks = 0;
                  player.fallDistance = 0.0F;
                  if (player.getY() < this.origin.y - FALL_RECOVERY_HEIGHT_OFFSET) {
                     this.teleportPlayer(player, this.origin);
                  }
               }

               Vec3 eyePosition = player.getEyePosition();
               Vec3 lookDirection = player.getLookAngle();
               boolean nearEntrance = this.corridor != null && this.corridor.isNearEntrance(player.position());

               for (sg.GeometryDashGame.Panel panel : this.panels) {
                  panel.tickHover(eyePosition, lookDirection, nearEntrance);
               }

               if (this.successFlashTicks > 0) {
                  this.successFlashTicks--;
               }

               if (this.hitFlashTicks > 0) {
                  this.hitFlashTicks--;
                  if (this.hitFlashTicks == 0) {
                     this.resetAttempt(true);
                  }
               } else if (this.running && this.exitTicks <= 0) {
                  if (minecraft.screen == null) {
                     this.groovePlayer.tick(player, this.levelIndex, 6);
                     this.spawnNextWave();
                     this.tickWavesAndCollisions(player);
                  }
               }
            }
         } else {
            this.stop();
         }
      }
   }

   public String getPaceName() {
      return PACES[this.paceIndex].name();
   }

   public List<sg.GeometryDashGame.Wave> getWaves() {
      return this.waves;
   }

   public sg.TrainingCorridorBuilder getCorridor() {
      return this.corridor;
   }

   public void start() {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.player != null && minecraft.level != null) {
         if (this.restoringCorridor != null) {
            if (this.restoringCorridor.level() == minecraft.level) {
               while (!this.restoringCorridor.restoreBatch(minecraft.level)) {
               }
            }

            this.restoringCorridor = null;
         }

         this.returnPosition = minecraft.player.position();
         this.returnPositionSaved = true;
         Direction direction = Direction.fromYRot(minecraft.player.getYRot());
         this.forwardDirection = direction.getUnitVec3();
         this.rightDirection = direction.getClockWise().getUnitVec3();
         double originY = Math.floor(Math.min(this.returnPosition.y + CORRIDOR_HEIGHT_ABOVE_PLAYER, minecraft.level.getMaxY() - CEILING_HEIGHT_MARGIN - FLOOR_HEIGHT_MARGIN));
         this.origin = new Vec3(Math.floor(this.returnPosition.x) + ORIGIN_X_CENTER, originY, Math.floor(this.returnPosition.z) + ORIGIN_Z_CENTER);
         this.corridor = new sg.TrainingCorridorBuilder(this.origin, this.forwardDirection, this.rightDirection, CORRIDOR_HALF_WIDTH, CORRIDOR_LENGTH, CORRIDOR_FLOOR_DEPTH, CORRIDOR_HEIGHT);
         this.corridor.start(minecraft.level);
         this.teleportPlayer(minecraft.player, this.origin);
         this.createPanels();
         this.removeWaves();
         this.running = false;
         this.spawnedWaveCount = 0;
         this.passedWaveCount = 0;
         this.waveCountdownTicks = 0;
         this.attemptCount = 0;
         this.hitFlashTicks = 0;
         this.successFlashTicks = 0;
         this.ageTicks = 0;
         this.exitTicks = 0;
         this.outsideCorridorTicks = 0;
         this.player = minecraft.player;
         this.level = minecraft.level;
         this.active = true;
      }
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

   public boolean isTrainingPlayer(Entity entity) {
      return this.active && entity != null && entity == this.player;
   }

   public record Pace(String name, double speed, int beats) {
      public int gap() {
         return this.beats * 6;
      }
   }

   public static final class Panel {
      private final Supplier<String> labelSupplier;
      private final BooleanSupplier selectedSupplier;
      private final Runnable action;
      public final AABB bounds;
      public final Vec3 center;
      public float hoverProgress;
      public float previousHoverProgress;
      public float clickProgress;
      public float previousClickProgress;
      public float screenX = Float.NaN;
      public float screenY;
      private static final double NO_HOVER_RAY_DISTANCE = -1.0;
      private static final float HOVER_PROGRESS_INCREMENT = 0.25F;
      private static final float HOVER_PROGRESS_DECREMENT = -0.18F;
      private static final float CLICK_PROGRESS_DECAY = 0.12F;

      private void activate() {
         this.clickProgress = 1.0F;
         this.previousClickProgress = 1.0F;
         this.action.run();
      }

      private Panel(
         Supplier<String> labelSupplier,
         BooleanSupplier selectedSupplier,
         Runnable action,
         AABB bounds,
         Vec3 center
      ) {
         this.labelSupplier = labelSupplier;
         this.selectedSupplier = selectedSupplier;
         this.action = action;
         this.bounds = bounds;
         this.center = center;
      }

      public boolean isSelected() {
         return this.selectedSupplier.getAsBoolean();
      }

      private void tickHover(Vec3 eyePosition, Vec3 lookDirection, boolean nearEntrance) {
         this.previousHoverProgress = this.hoverProgress;
         this.previousClickProgress = this.clickProgress;
         boolean hovered = nearEntrance && sg.RayIntersections.intersectAabb(eyePosition, lookDirection, this.bounds) != NO_HOVER_RAY_DISTANCE;
         this.hoverProgress = Mth.clamp(this.hoverProgress + (hovered ? HOVER_PROGRESS_INCREMENT : HOVER_PROGRESS_DECREMENT), 0.0F, 1.0F);
         this.clickProgress = Math.max(0.0F, this.clickProgress - CLICK_PROGRESS_DECAY);
      }

      public String getLabel() {
         return this.labelSupplier.get();
      }
   }

   public static final class Wave {
      private final String pattern;
      private final Display.BlockDisplay[][] displays = new Display.BlockDisplay[5][];
      private double distance;
      private double previousDistance;
      private boolean passedPlayer;

      public double getInterpolatedDistance(float partialTick) {
         return Mth.lerp(partialTick, this.previousDistance, this.distance);
      }

      public char getObstacleType(int laneIndex) {
         return laneIndex < this.pattern.length() ? this.pattern.charAt(laneIndex) : '.';
      }

      private Wave(String pattern, double distance) {
         this.pattern = pattern;
         this.distance = distance;
         this.previousDistance = distance;
      }

      public double getDistance() {
         return this.distance;
      }

      private void removeDisplays() {
         for (int laneIndex = 0; laneIndex < this.displays.length; laneIndex++) {
            if (this.displays[laneIndex] != null) {
               for (Display.BlockDisplay display : this.displays[laneIndex]) {
                  if (display != null) {
                     display.discard();
                  }
               }

               this.displays[laneIndex] = null;
            }
         }
      }
   }
}
