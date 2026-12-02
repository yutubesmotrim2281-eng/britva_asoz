package sg;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrownEnderpearl;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.item.SplashPotionItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.ThrowablePotionItem;
import net.minecraft.world.phys.Vec3;

public final class CombatFollowRecorder {
   private static final String чг = "fight,dist,bearing,dyaw,fwd,strafe,oFwd,oStrafe,dy,ground,jump,attack,use,useKind,pearl,hurts,sinceHurt,sinceSwing,sinceOSwing,hit,sprint,held,oHurt,sinceHit,pFwd,pStrafe";
   private static final double п = 6.0;
   private static final double Р = 26.0;
   private static final double М = 12.0;
   private static final int Б4 = 40;
   private static final double б = 0.8;
   private static final int Бц = 60;
   private static final float Ь2 = 35.0F;
   private static final float Ь西 = 28.0F;
   private static final double Г = 5.0;
   private static final int Ба = 8;
   private static final int Бо = 12;
   private static BufferedWriter recordingWriter;
   private static String statusMessage = "";
   private static int lastFightId;
   private static int tickIndex;
   private static final List<sg.CombatFollowRecorder.PlayerTrack> playerTracks = new ArrayList<>();
   private static final String PLAYER_NAME_SEPARATOR = ", ";
   private static final String RECORDING_PATH = "britva/follow_moves.csv";
   private static final String CSV_DELIMITER = ",";
   private static final double PLAYER_MOVEMENT_THRESHOLD = 0.01;
   private static final double OPPONENT_MOVEMENT_THRESHOLD = 0.01;
   private static final String ZERO_JUMP_FLAG = "0";
   private static final String ZERO_ATTACK_FLAG = "0";
   private static final String ZERO_USE_FLAG = "0";
   private static final String ZERO_PEARL_FLAG = "0";
   private static final String ZERO_HURT_COUNT = "0";
   private static final String ZERO_HIT_FLAG = "0";
   private static final String ZERO_SPRINT_FLAG = "0";
   private static final String NO_FRAMES_MESSAGE = "кадров нет: цель не была в бою или ник не совпал";
   private static final String AVERAGE_DISTANCE_FORMAT = "%.2f";
   private static final String NO_HITS_WARNING = "§cударов много, а попаданий ноль: столбец сломан";
   private static final String NO_SPRINT_WARNING = "§cспринта нет вовсе, для PvP это невозможно";
   private static final String IMMOBILE_OPPONENT_WARNING = "§cпротивник почти всегда стоит, данные подозрительные";
   private static final String NO_ATTACKS_WARNING = "§cударов не записано вовсе: проверь, тот ли ник";
   private static final String NO_HEALING_WARNING = "§eлечения нет: возможно, кидают сплеши, а их мы пока не ловим";
   private static final float PERCENT_SCALE = 100.0F;
   private static final String RECORDING_READ_MODE = "r";
   private static final long TAIL_READ_BYTES = 4096L;
   private static final String LINE_BREAK_REGEX = "\\R";
   private static final double PEARL_SCAN_DISTANCE_SQUARED = 9.0;
   private static final double MAX_OPPONENT_DISTANCE_SQUARED = 676.0;
   private static final String DIRECTORY_FAILURE_MESSAGE = "не удалось создать britva/";
   private static final String CSV_HEADER = "fight,dist,bearing,dyaw,fwd,strafe,oFwd,oStrafe,dy,ground,jump,attack,use,useKind,pearl,hurts,sinceHurt,sinceSwing,sinceOSwing,hit,sprint,held,oHurt,sinceHit,pFwd,pStrafe";

   private static int readLastFightId(File file) {
      if (file.isFile() && file.length() != 0L) {
         try (RandomAccessFile recordingFile = new RandomAccessFile(file, RECORDING_READ_MODE)) {
            long fileLength = recordingFile.length();
            int tailLength = (int)Math.min(fileLength, TAIL_READ_BYTES);
            recordingFile.seek(fileLength - tailLength);
            byte[] tailBytes = new byte[tailLength];
            recordingFile.readFully(tailBytes);
            String[] tailLines = new String(tailBytes, StandardCharsets.UTF_8).split(LINE_BREAK_REGEX);

            for (int lineIndex = tailLines.length - 1; lineIndex >= 0; lineIndex--) {
               String line = tailLines[lineIndex].trim();
               int delimiterIndex = line.indexOf(44);
               if (delimiterIndex > 0) {
                  try {
                     return Integer.parseInt(line.substring(0, delimiterIndex));
                  } catch (NumberFormatException invalidFightId) {
                  }
               }
            }
         } catch (IOException readFailure) {
         }

         return 0;
      } else {
         return 0;
      }
   }

   public static String getTrackedPlayerNames() {
      StringBuilder playerNames = new StringBuilder();

      for (sg.CombatFollowRecorder.PlayerTrack track : playerTracks) {
         if (playerNames.length() > 0) {
            playerNames.append(PLAYER_NAME_SEPARATOR);
         }

         playerNames.append(track.playerName);
      }

      return playerNames.toString();
   }

   public static boolean isRecording() {
      return recordingWriter != null;
   }

   public static File getRecordingFile() {
      return new File(Minecraft.getInstance().gameDirectory, RECORDING_PATH);
   }

   public static int getRecordedFrames() {
      int recordedFrames = 0;

      for (sg.CombatFollowRecorder.PlayerTrack track : playerTracks) {
         recordedFrames += track.recordedFrames;
      }

      return recordedFrames;
   }

   private static String formatCountPercentage(int count, int total) {
      return count + " (" + Math.round(count * PERCENT_SCALE / total) + "%)";
   }

   private static int classifyHeldItem(Player player) {
      ItemStack heldStack = player.getMainHandItem();
      if (heldStack.isEmpty()) {
         return 0;
      } else {
         Item heldItem = heldStack.getItem();
         if (heldItem instanceof SwordItem) {
            return 1;
         } else if (heldItem instanceof AxeItem) {
            return 2;
         } else if (heldItem == Items.ENDER_PEARL) {
            return 3;
         } else if (heldStack.getUseAnimation() == ItemUseAnimation.EAT) {
            return 4;
         } else if (heldItem == Items.SHIELD) {
            return 5;
         } else {
            return !(heldItem instanceof PotionItem)
                  && !(heldItem instanceof SplashPotionItem)
                  && !(heldItem instanceof ThrowablePotionItem)
               ? 7
               : 6;
         }
      }
   }

   public static List<String> summarizeRecording() {
      List<String> summary = new ArrayList<>();
      File file = getRecordingFile();
      if (!file.isFile()) {
         summary.add("файла нет: " + file.getName());
         return summary;
      }

      int frameCount = 0;
      int jumpFrames = 0;
      int attackFrames = 0;
      int useFrames = 0;
      int movingFrames = 0;
      int opponentMovingFrames = 0;
      int hurtFrames = 0;
      int pearlFrames = 0;
      int hitFrames = 0;
      int sprintFrames = 0;
      int lastFightId = 0;
      double distanceTotal = 0.0;

      try (BufferedReader recordingReader = Files.newBufferedReader(file.toPath(), StandardCharsets.UTF_8)) {
         String line = recordingReader.readLine();

         while ((line = recordingReader.readLine()) != null) {
            String[] columns = line.split(CSV_DELIMITER);
            if (columns.length >= 24) {
               frameCount++;

               try {
                  lastFightId = Math.max(lastFightId, Integer.parseInt(columns[0]));
                  distanceTotal += Double.parseDouble(columns[1]);
                  if (Math.abs(Double.parseDouble(columns[4])) + Math.abs(Double.parseDouble(columns[5])) > PLAYER_MOVEMENT_THRESHOLD) {
                     movingFrames++;
                  }

                  if (Math.abs(Double.parseDouble(columns[6])) + Math.abs(Double.parseDouble(columns[7])) > OPPONENT_MOVEMENT_THRESHOLD) {
                     opponentMovingFrames++;
                  }

                  if (!ZERO_JUMP_FLAG.equals(columns[10])) {
                     jumpFrames++;
                  }

                  if (!ZERO_ATTACK_FLAG.equals(columns[11])) {
                     attackFrames++;
                  }

                  if (!ZERO_USE_FLAG.equals(columns[12])) {
                     useFrames++;
                  }

                  if (!ZERO_PEARL_FLAG.equals(columns[14])) {
                     pearlFrames++;
                  }

                  if (!ZERO_HURT_COUNT.equals(columns[15])) {
                     hurtFrames++;
                  }

                  if (!ZERO_HIT_FLAG.equals(columns[19])) {
                     hitFrames++;
                  }

                  if (!ZERO_SPRINT_FLAG.equals(columns[20])) {
                     sprintFrames++;
                  }
               } catch (NumberFormatException invalidFrame) {
               }
            }
         }
      } catch (IOException readFailure) {
         summary.add("не прочитать: " + readFailure.getMessage());
         return summary;
      }

      if (frameCount == 0) {
         summary.add(NO_FRAMES_MESSAGE);
         return summary;
      }

      summary.add(
         "кадров "
            + frameCount
            + ", боёв "
            + lastFightId
            + ", дистанция в среднем "
            + String.format(Locale.ROOT, AVERAGE_DISTANCE_FORMAT, distanceTotal / frameCount)
      );
      summary.add(
         "двигался "
            + formatCountPercentage(movingFrames, frameCount)
            + ", противник двигался "
            + formatCountPercentage(opponentMovingFrames, frameCount)
      );
      summary.add(
         "прыжки "
            + formatCountPercentage(jumpFrames, frameCount)
            + ", удары "
            + formatCountPercentage(attackFrames, frameCount)
            + ", лечение "
            + formatCountPercentage(useFrames, frameCount)
            + ", под уроном "
            + formatCountPercentage(hurtFrames, frameCount)
      );
      summary.add("бросков жемчуга: " + pearlFrames);
      summary.add(
         "попаданий "
            + formatCountPercentage(hitFrames, frameCount)
            + " из ударов, бежал "
            + formatCountPercentage(sprintFrames, frameCount)
      );
      if (hitFrames == 0 && attackFrames > 0) {
         summary.add(NO_HITS_WARNING);
      }

      if (sprintFrames == 0) {
         summary.add(NO_SPRINT_WARNING);
      }

      if (opponentMovingFrames * 20 < frameCount) {
         summary.add(IMMOBILE_OPPONENT_WARNING);
      }

      if (attackFrames == 0) {
         summary.add(NO_ATTACKS_WARNING);
      }

      if (useFrames == 0) {
         summary.add(NO_HEALING_WARNING);
      }

      return summary;
   }

   public static String getStatus() {
      return statusMessage;
   }

   private CombatFollowRecorder() {
   }

   private static boolean detectNewNearbyPearl(Minecraft minecraft, Player player, Set<Integer> observedIds) {
      boolean foundNewPearl = false;

      for (Entity entity : minecraft.level.entitiesForRendering()) {
         if (entity instanceof ThrownEnderpearl
            && observedIds.add(entity.getId())
            && entity.position().distanceToSqr(player.getEyePosition()) < PEARL_SCAN_DISTANCE_SQUARED) {
            foundNewPearl = true;
         }
      }

      if (observedIds.size() > 256) {
         observedIds.clear();
      }

      return foundNewPearl;
   }

   public static void stopRecording() {
      playerTracks.clear();
      if (recordingWriter != null) {
         try {
            recordingWriter.flush();
            recordingWriter.close();
         } catch (IOException closeFailure) {
         }

         recordingWriter = null;
      }
   }

   public static boolean startRecording(String... playerNames) {
      stopRecording();

      try {
         File file = getRecordingFile();
         File parentDirectory = file.getParentFile();
         if (parentDirectory != null && !parentDirectory.exists() && !parentDirectory.mkdirs()) {
            statusMessage = DIRECTORY_FAILURE_MESSAGE;
            return false;
         }

         boolean writeHeader = !file.exists() || file.length() == 0L;
         recordingWriter = Files.newBufferedWriter(file.toPath(), StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
         if (writeHeader) {
            recordingWriter.write(CSV_HEADER);
            recordingWriter.newLine();
         }

         if (lastFightId == 0) {
            lastFightId = readLastFightId(file);
         }

         playerTracks.clear();

         for (String playerName : playerNames) {
            if (playerName != null && !playerName.isEmpty()) {
               playerTracks.add(new sg.CombatFollowRecorder.PlayerTrack(playerName));
            }
         }

         statusMessage = "пишу за " + getTrackedPlayerNames();
         return !playerTracks.isEmpty();
      } catch (IOException startFailure) {
         recordingWriter = null;
         statusMessage = "запись недоступна: " + startFailure.getMessage();
         return false;
      }
   }

   private static Player findNearestOpponent(Minecraft minecraft, Player player) {
      Player nearestOpponent = null;
      double nearestDistanceSquared = MAX_OPPONENT_DISTANCE_SQUARED;

      for (Player candidate : minecraft.level.players()) {
         if (candidate != player && !candidate.isSpectator()) {
            double distanceSquared = candidate.distanceToSqr(player);
            if (!(distanceSquared >= nearestDistanceSquared)) {
               nearestDistanceSquared = distanceSquared;
               nearestOpponent = candidate;
            }
         }
      }

      return nearestOpponent;
   }

   public static void tick() {
      if (recordingWriter != null) {
         Minecraft minecraft = Minecraft.getInstance();
         if (minecraft.level != null && minecraft.player != null) {
            tickIndex++;

            for (sg.CombatFollowRecorder.PlayerTrack track : new ArrayList<>(playerTracks)) {
               track.tick(minecraft);
            }
         } else {
            stopRecording();
         }
      }
   }

   private static final class PlayerTrack {
      private String playerName = "";
      private int fightId;
      private int recordedFrames;
      private int idleTicks;
      private boolean sampleInitialized;
      private Vec3 previousPosition = Vec3.ZERO;
      private float previousYaw;
      private boolean previousOnGround;
      private double previousVerticalMotion;
      private boolean previousSwinging;
      private int previousSwingTime;
      private int previousOpponentSwingTime;
      private boolean previousOpponentSwinging;
      private double previousForwardMotion;
      private double previousStrafeMotion;
      private int previousHurtTime;
      private int ticksSinceHurt = 999;
      private int ticksSinceSwing = 999;
      private int ticksSinceOpponentSwing = 999;
      private int previousOpponentHurtTime;
      private int ticksSinceHit = 999;
      private int recentHurtCount;
      private final int[] hurtTicks = new int[16];
      private int hurtTickCount;
      private Vec3 previousOpponentPosition = Vec3.ZERO;
      private int previousOpponentId = -1;
      private final ArrayDeque<String> pendingFrames = new ArrayDeque<>();
      private final Set<Integer> observedPearlIds = new HashSet<>();
      private static final double MAX_IDLE_OPPONENT_DISTANCE_SQUARED = 36.0;
      private static final double MAX_HORIZONTAL_SAMPLE_STEP = 0.8;
      private static final double MAX_VERTICAL_SAMPLE_STEP = 0.8;
      private static final double BEARING_OFFSET_DEGREES = 90.0;
      private static final double GROUND_VERTICAL_EPSILON = 0.03;
      private static final double JUMP_VERTICAL_THRESHOLD = 0.12;
      private static final double MAX_SAMPLE_DISTANCE = 26.0;
      private static final String CSV_ROW_FORMAT = "%d,%.4f,%.3f,%.3f,%.5f,%.5f,%.5f,%.5f,%.4f,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d,%.5f,%.5f";
      private static final float MAX_BUFFERED_BEARING = 35.0F;
      private static final float MAX_BUFFERED_YAW_DELTA = 28.0F;
      private static final double MAX_BUFFERED_DISTANCE = 5.0;

      private void advanceEventTimers() {
         this.ticksSinceHurt = Math.min(999, this.ticksSinceHurt + 1);
         this.ticksSinceSwing = Math.min(999, this.ticksSinceSwing + 1);
         this.ticksSinceOpponentSwing = Math.min(999, this.ticksSinceOpponentSwing + 1);
         this.ticksSinceHit = Math.min(999, this.ticksSinceHit + 1);
      }

      private void updatePreviousSample(
         Vec3 position,
         float yaw,
         boolean onGround,
         boolean swinging,
         int hurtTime,
         double verticalMotion
      ) {
         this.previousVerticalMotion = verticalMotion;
         this.previousPosition = position;
         this.previousYaw = yaw;
         this.previousOnGround = onGround;
         this.previousSwinging = swinging;
         this.previousHurtTime = hurtTime;
         this.sampleInitialized = true;
      }

      private void bufferFrame(
         double distance,
         float bearing,
         float yawDelta,
         double forwardMotion,
         double strafeMotion,
         double opponentForwardMotion,
         double opponentStrafeMotion,
         double verticalSeparation,
         boolean onGround,
         boolean jumped,
         boolean attacked,
         boolean usedItem,
         int useKind,
         boolean threwPearl,
         boolean hitOpponent,
         boolean sprinting,
         int heldItemKind,
         boolean opponentHurt,
         int ticksBeforeSwing
      ) {
         String csvRow = String.format(
            Locale.ROOT,
            CSV_ROW_FORMAT,
            this.fightId,
            distance,
            bearing,
            yawDelta,
            forwardMotion,
            strafeMotion,
            opponentForwardMotion,
            opponentStrafeMotion,
            verticalSeparation,
            onGround ? 1 : 0,
            jumped ? 1 : 0,
            attacked ? 1 : 0,
            usedItem ? 1 : 0,
            useKind,
            threwPearl ? 1 : 0,
            this.recentHurtCount,
            Math.min(this.ticksSinceHurt, 200),
            Math.min(this.ticksSinceSwing, 200),
            Math.min(this.ticksSinceOpponentSwing, 200),
            hitOpponent ? 1 : 0,
            sprinting ? 1 : 0,
            heldItemKind,
            opponentHurt ? 1 : 0,
            Math.min(this.ticksSinceHit, 200),
            this.previousForwardMotion,
            this.previousStrafeMotion
         );
         if (Math.abs(bearing) <= MAX_BUFFERED_BEARING
            && Math.abs(yawDelta) <= MAX_BUFFERED_YAW_DELTA
            && distance <= MAX_BUFFERED_DISTANCE
            && ticksBeforeSwing >= 8) {
            this.pendingFrames.addLast(csvRow);

            while (this.pendingFrames.size() > 12) {
               this.pendingFrames.removeFirst();
            }
         }

         if (hitOpponent || threwPearl || usedItem) {
            this.flushPendingFrames();
         }
      }

      private void flushPendingFrames() {
         if (sg.CombatFollowRecorder.recordingWriter != null && !this.pendingFrames.isEmpty()) {
            try {
               for (String csvRow : this.pendingFrames) {
                  sg.CombatFollowRecorder.recordingWriter.write(csvRow);
                  sg.CombatFollowRecorder.recordingWriter.newLine();
                  this.recordedFrames++;
               }

               this.pendingFrames.clear();
               sg.CombatFollowRecorder.recordingWriter.flush();
            } catch (IOException writeFailure) {
               sg.CombatFollowRecorder.statusMessage = "ошибка записи: " + writeFailure.getMessage();
               sg.CombatFollowRecorder.stopRecording();
            }
         }
      }

      private void tick(Minecraft minecraft) {
         Player player = this.findTrackedPlayer(minecraft);
         if (player == null) {
            this.pendingFrames.clear();
            this.sampleInitialized = false;
            this.idleTicks++;
            this.advanceEventTimers();
         } else {
            Player opponent = sg.CombatFollowRecorder.findNearestOpponent(minecraft, player);
            if (opponent != null
               && this.idleTicks >= 60
               && opponent.position().distanceToSqr(player.position()) > MAX_IDLE_OPPONENT_DISTANCE_SQUARED) {
               opponent = null;
            }

            if (opponent == null) {
               this.pendingFrames.clear();
               this.sampleInitialized = false;
               this.idleTicks++;
               this.advanceEventTimers();
            } else {
               if (this.idleTicks >= 60) {
                  this.fightId = ++sg.CombatFollowRecorder.lastFightId;
                  this.previousForwardMotion = this.previousStrafeMotion = 0.0;
               }

               this.idleTicks = 0;
               Vec3 position = player.position();
               float yaw = player.getYRot();
               boolean onGround = player.onGround();
               boolean swinging = player.swinging;
               boolean startedSwing = swinging && (!this.previousSwinging || player.swingTime < this.previousSwingTime);
               int ticksBeforeSwing = Math.min(999, this.ticksSinceSwing + 1);
               if (startedSwing) {
                  this.ticksSinceSwing = 0;
               } else {
                  this.ticksSinceSwing = ticksBeforeSwing;
               }

               boolean sameOpponent = opponent.getId() == this.previousOpponentId;
               boolean opponentStartedSwing = sameOpponent
                  && opponent.swinging
                  && (!this.previousOpponentSwinging || opponent.swingTime < this.previousOpponentSwingTime);
               if (opponentStartedSwing) {
                  this.ticksSinceOpponentSwing = 0;
               } else {
                  this.ticksSinceOpponentSwing = Math.min(999, this.ticksSinceOpponentSwing + 1);
               }

               this.previousSwingTime = player.swingTime;
               this.previousOpponentSwingTime = opponent.swingTime;
               this.previousOpponentSwinging = opponent.swinging;
               boolean hurtIncreased = player.hurtTime > this.previousHurtTime;
               if (hurtIncreased) {
                  this.ticksSinceHurt = 0;
                  if (this.hurtTickCount < this.hurtTicks.length) {
                     this.hurtTicks[this.hurtTickCount++] = sg.CombatFollowRecorder.tickIndex;
                  } else {
                     System.arraycopy(this.hurtTicks, 1, this.hurtTicks, 0, this.hurtTicks.length - 1);
                     this.hurtTicks[this.hurtTicks.length - 1] = sg.CombatFollowRecorder.tickIndex;
                  }
               } else {
                  this.ticksSinceHurt = Math.min(999, this.ticksSinceHurt + 1);
               }

               this.recentHurtCount = 0;

               for (int hurtIndex = 0; hurtIndex < this.hurtTickCount; hurtIndex++) {
                  if (sg.CombatFollowRecorder.tickIndex - this.hurtTicks[hurtIndex] <= 40) {
                     this.recentHurtCount++;
                  }
               }

               if (!this.sampleInitialized) {
                  this.updatePreviousSample(
                     position,
                     yaw,
                     onGround,
                     swinging,
                     player.hurtTime,
                     0.0
                  );
               } else {
                  Vec3 movement = position.subtract(this.previousPosition);
                  if (!player.isFallFlying() && !player.isPassenger() && !opponent.isFallFlying()) {
                     if (!(movement.horizontalDistance() > MAX_HORIZONTAL_SAMPLE_STEP) && !(Math.abs(movement.y) > MAX_VERTICAL_SAMPLE_STEP)) {
                        double yawSin = Math.sin(Math.toRadians(yaw));
                        double yawCos = Math.cos(Math.toRadians(yaw));
                        double forwardMotion = -movement.x * yawSin
                           + movement.z * yawCos;
                        double strafeMotion = movement.x * yawCos
                           + movement.z * yawSin;
                        double opponentForwardMotion = 0.0;
                        double opponentStrafeMotion = 0.0;
                        boolean opponentSampleAvailable = opponent.getId() == this.previousOpponentId;
                        if (opponentSampleAvailable) {
                           Vec3 opponentMovement = opponent.position().subtract(this.previousOpponentPosition);
                           opponentForwardMotion = -opponentMovement.x * yawSin
                              + opponentMovement.z * yawCos;
                           opponentStrafeMotion = opponentMovement.x * yawCos
                              + opponentMovement.z * yawSin;
                        }

                        this.previousOpponentId = opponent.getId();
                        this.previousOpponentPosition = opponent.position();
                        Vec3 opponentOffset = opponent.position().subtract(position);
                        double horizontalDistance = Math.sqrt(
                           opponentOffset.x * opponentOffset.x + opponentOffset.z * opponentOffset.z
                        );
                        double opponentYaw = Math.toDegrees(Math.atan2(opponentOffset.z, opponentOffset.x)) - BEARING_OFFSET_DEGREES;
                        float bearing = Mth.wrapDegrees((float)opponentYaw - yaw);
                        float yawDelta = Mth.wrapDegrees(yaw - this.previousYaw);
                        boolean previouslyVerticallyStill = Math.abs(this.previousVerticalMotion) < GROUND_VERTICAL_EPSILON;
                        boolean jumped = previouslyVerticallyStill && movement.y > JUMP_VERTICAL_THRESHOLD;
                        boolean hitOpponent = opponentSampleAvailable && opponent.hurtTime > this.previousOpponentHurtTime && this.ticksSinceSwing <= 3;
                        this.previousOpponentHurtTime = opponent.hurtTime;
                        this.ticksSinceHit = hitOpponent ? 0 : Math.min(999, this.ticksSinceHit + 1);
                        ItemStack usedStack = player.isUsingItem()
                           ? player.getUseItem()
                           : ItemStack.EMPTY;
                        int useKind = 0;
                        if (!usedStack.isEmpty()) {
                           if (usedStack.getItem() instanceof ThrowablePotionItem
                              || usedStack.getItem() instanceof SplashPotionItem) {
                              useKind = 3;
                           } else if (usedStack.getItem() instanceof PotionItem) {
                              useKind = 2;
                           } else if (usedStack.getUseAnimation() == ItemUseAnimation.EAT) {
                              useKind = 1;
                           } else {
                              useKind = 4;
                           }
                        }

                        if (horizontalDistance <= MAX_SAMPLE_DISTANCE && opponentSampleAvailable) {
                           this.bufferFrame(
                              horizontalDistance,
                              bearing,
                              yawDelta,
                              forwardMotion,
                              strafeMotion,
                              opponentForwardMotion,
                              opponentStrafeMotion,
                              opponentOffset.y,
                              onGround,
                              jumped,
                              startedSwing,
                              !usedStack.isEmpty(),
                              useKind,
                              sg.CombatFollowRecorder.detectNewNearbyPearl(minecraft, player, this.observedPearlIds),
                              hitOpponent,
                              player.isSprinting(),
                              sg.CombatFollowRecorder.classifyHeldItem(player),
                              opponent.hurtTime > 0,
                              ticksBeforeSwing
                           );
                        }

                        this.previousForwardMotion = forwardMotion;
                        this.previousStrafeMotion = strafeMotion;
                        this.updatePreviousSample(
                           position,
                           yaw,
                           onGround,
                           swinging,
                           player.hurtTime,
                           movement.y
                        );
                     } else {
                        this.updatePreviousSample(
                           position,
                           yaw,
                           onGround,
                           swinging,
                           player.hurtTime,
                           0.0
                        );
                        this.previousOpponentId = -1;
                        this.previousForwardMotion = this.previousStrafeMotion = 0.0;
                     }
                  } else {
                     this.pendingFrames.clear();
                     this.sampleInitialized = false;
                     this.idleTicks = 60;
                  }
               }
            }
         }
      }

      private PlayerTrack(String playerName) {
         this.playerName = playerName;
         this.idleTicks = 60;
         this.previousOpponentId = -1;
      }

      private Player findTrackedPlayer(Minecraft minecraft) {
         for (Player player : minecraft.level.players()) {
            if (player != minecraft.player && player.getGameProfile().getName().equalsIgnoreCase(this.playerName)) {
               return player;
            }
         }

         return null;
      }
   }
}
