package sg;

import baritone.api.BaritoneAPI;
import baritone.api.IBaritone;
import baritone.api.pathing.goals.Goal;
import baritone.api.utils.interfaces.IGoalRenderPos;
import britva.client.profile.ProfileRoleChecks;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Input;

public final class MovementTraceRecorder {
   private static final String кЯ = "tick,x,y,z,yaw,pitch,sprint,onGround,pathing,sprintKey,keys,hcol,proc,calc,goal,state,mark,pkt,tyaw,tpitch,tsrc,gyaw,gmode";
   private static BufferedWriter recordingWriter;
   private static LocalPlayer trackedPlayer;
   private static String trackedPlayerName = "";
   private static String recordingLabel = "";
   private static File recordingFile;
   private static int recordedFrames;
   private static int tickIndex;
   private static String statusMessage = "";
   private static final StringBuilder pendingMarks = new StringBuilder();
   private static String currentState = "";
   private static volatile String targetYawText = "";
   private static volatile String targetPitchText = "";
   private static volatile String targetRotationSource = "";
   private static volatile String guidanceYawText = "";
   private static volatile String guidanceModeText = "";
   private static final String ADMIN_ONLY_MESSAGE = "запись движения доступна только администратору";
   private static final String MISSING_PLAYER_MESSAGE = "игрока нет";
   private static final String DEFAULT_RECORDING_LABEL = "trace";
   private static final String UNSAFE_FILENAME_CHARACTERS = "[^A-Za-z0-9А-Яа-яЁё_-]";
   private static final String FILENAME_REPLACEMENT = "_";
   private static final String DIRECTORY_FAILURE_MESSAGE = "не удалось создать britva/";
   private static final String ARCHIVE_FAILURE_MESSAGE = "прежняя запись не откладывается, не пишу";
   private static final String CSV_HEADER = "tick,x,y,z,yaw,pitch,sprint,onGround,pathing,sprintKey,keys,hcol,proc,calc,goal,state,mark,pkt,tyaw,tpitch,tsrc,gyaw,gmode";
   private static final String RECORDING_STATUS = "пишу";
   private static final String STOPPED_STATUS = "остановлено";
   private static final String GUIDANCE_YAW_FORMAT = "%.1f";
   private static final String TARGET_YAW_FORMAT = "%.1f";
   private static final String TARGET_PITCH_FORMAT = "%.1f";
   private static final String NEW_PLAYER_MARK = "new-player";
   private static final String CSV_ROW_FORMAT = "%d,%.4f,%.4f,%.4f,%.3f,%.3f,%d,%d,%d,%d,%s,%d,%s,%d,%s,%s,%s,%c,%s,%s,%s,%s,%s";
   private static final String MISSING_INPUT_KEYS = "-";
   private static final String EMPTY_INPUT_KEYS = "-";

   private static String sanitizeCsvText(String text) {
      StringBuilder sanitized = new StringBuilder(text.length());

      for (int index = 0; index < text.length(); index++) {
         char character = text.charAt(index);
         sanitized.append(
            character != ',' && character != ';' && character != '\n' && character != '\r'
               ? character
               : ' '
         );
      }

      return sanitized.toString();
   }

   public static synchronized boolean startRecording(String label, LocalPlayer player) {
      stopRecording();
      if (!ProfileRoleChecks.isAdmin()) {
         statusMessage = ADMIN_ONLY_MESSAGE;
         return false;
      }

      if (player == null) {
         statusMessage = MISSING_PLAYER_MESSAGE;
         return false;
      }

      String sanitizedLabel = label != null && !label.isBlank()
         ? label.replaceAll(UNSAFE_FILENAME_CHARACTERS, FILENAME_REPLACEMENT)
         : DEFAULT_RECORDING_LABEL;
      File targetFile = new File(Minecraft.getInstance().gameDirectory, "britva/move_trace_" + sanitizedLabel + ".csv");

      try {
         File parentDirectory = targetFile.getParentFile();
         if (parentDirectory != null && !parentDirectory.exists() && !parentDirectory.mkdirs()) {
            statusMessage = DIRECTORY_FAILURE_MESSAGE;
            return false;
         }

         if (targetFile.isFile() && targetFile.length() > 0L) {
            File archivedFile = archivePreviousRecording(targetFile);
            if (archivedFile == null) {
               statusMessage = ARCHIVE_FAILURE_MESSAGE;
               return false;
            }
         }

         recordingWriter = Files.newBufferedWriter(
            targetFile.toPath(), StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING
         );
         recordingWriter.write(CSV_HEADER);
         recordingWriter.newLine();
         trackedPlayer = player;
         trackedPlayerName = player.getGameProfile().getName();
         recordingLabel = sanitizedLabel;
         recordingFile = targetFile;
         recordedFrames = 0;
         tickIndex = 0;
         pendingMarks.setLength(0);
         currentState = "";
         statusMessage = RECORDING_STATUS;
         return true;
      } catch (IOException startFailure) {
         recordingWriter = null;
         trackedPlayer = null;
         statusMessage = "запись недоступна: " + startFailure.getMessage();
         return false;
      }
   }

   public static void recordTargetRotation(float yaw, float pitch, String source) {
      targetYawText = String.format(Locale.ROOT, TARGET_YAW_FORMAT, yaw);
      targetPitchText = String.format(Locale.ROOT, TARGET_PITCH_FORMAT, pitch);
      targetRotationSource = source == null ? "" : source;
   }

   public static synchronized boolean isRecording() {
      return recordingWriter != null;
   }

   public static String getStatus() {
      return statusMessage;
   }

   public static void recordPacketPosition(
      LocalPlayer player,
      double x,
      double y,
      double z,
      float yaw,
      float pitch,
      boolean onGround,
      char packetKind
   ) {
      BufferedWriter writerSnapshot = recordingWriter;
      if (writerSnapshot != null && player != null && isTrackedPlayer(player)) {
         if (player != trackedPlayer) {
            trackedPlayer = player;
            appendMark(NEW_PLAYER_MARK);
         }

         boolean pathing = false;
         boolean calculating = false;
         String controllerName = "";
         String goalDescription = "";

         try {
            IBaritone baritone = BaritoneAPI.getProvider().getBaritoneForPlayer(player);
            if (baritone != null) {
               pathing = baritone.getPathingBehavior().isPathing();
               calculating = baritone.getPathingBehavior().getInProgress().isPresent();
               controllerName = baritone.getPathingControlManager()
                  .mostRecentInControl()
                  .map(controller -> controller.getClass().getSimpleName())
                  .orElse("");
               Goal goal = baritone.getPathingBehavior().getGoal();
               if (goal instanceof IGoalRenderPos renderGoal) {
                  BlockPos goalPosition = renderGoal.getGoalPos();
                  goalDescription = goalPosition.getX()
                     + " "
                     + goalPosition.getY()
                     + " "
                     + goalPosition.getZ();
               } else if (goal != null) {
                  goalDescription = goal.getClass().getSimpleName();
               }
            }
         } catch (Throwable pathingSnapshotFailure) {
         }

         Input input = player.input != null ? player.input.keyPresses : null;
         boolean sprintKey = input != null && input.sprint();
         String inputKeys = formatInputKeys(input);
         synchronized (sg.MovementTraceRecorder.class) {
            if (recordingWriter != null) {
               try {
                  tickIndex++;
                  recordingWriter.write(
                     String.format(
                        Locale.ROOT,
                        CSV_ROW_FORMAT,
                        tickIndex,
                        x,
                        y,
                        z,
                        yaw,
                        pitch,
                        player.isSprinting() ? 1 : 0,
                        onGround ? 1 : 0,
                        pathing ? 1 : 0,
                        sprintKey ? 1 : 0,
                        inputKeys,
                        player.horizontalCollision ? 1 : 0,
                        controllerName,
                        calculating ? 1 : 0,
                        goalDescription,
                        currentState,
                        pendingMarks,
                        packetKind,
                        targetYawText,
                        targetPitchText,
                        targetRotationSource,
                        guidanceYawText,
                        guidanceModeText
                     )
                  );
                  guidanceModeText = "";
                  guidanceYawText = "";
                  targetRotationSource = "";
                  targetPitchText = "";
                  targetYawText = "";
                  recordingWriter.newLine();
                  pendingMarks.setLength(0);
                  recordedFrames++;
                  if ((recordedFrames & 63) == 0) {
                     recordingWriter.flush();
                  }
               } catch (IOException writeFailure) {
                  statusMessage = "ошибка записи: " + writeFailure.getMessage();
                  stopRecording();
               }
            }
         }
      }
   }

   private static boolean isTrackedPlayer(LocalPlayer player) {
      if (player == trackedPlayer) {
         return true;
      }

      String expectedName = trackedPlayerName;
      if (expectedName.isEmpty()) {
         return false;
      }

      try {
         return expectedName.equals(player.getGameProfile().getName());
      } catch (Throwable profileFailure) {
         return false;
      }
   }

   public static File getRecordingFile() {
      return recordingFile;
   }

   public static void markForPlayer(LocalPlayer player, String mark) {
      if (player != null && isTrackedPlayer(player)) {
         appendMark(mark);
      }
   }

   private static File archivePreviousRecording(File file) {
      String fileName = file.getName();
      int extensionIndex = fileName.lastIndexOf(46);
      String baseName = extensionIndex < 0
         ? fileName
         : fileName.substring(0, extensionIndex);
      String extension = extensionIndex < 0 ? "" : fileName.substring(extensionIndex);

      for (int backupIndex = 1; backupIndex < 1000; backupIndex++) {
         File backupFile = new File(
            file.getParentFile(), baseName + ".old" + backupIndex + extension
         );
         if (!backupFile.exists()) {
            try {
               Files.move(file.toPath(), backupFile.toPath());
               return backupFile;
            } catch (IOException archiveFailure) {
               return null;
            }
         }
      }

      return null;
   }

   public static void recordGuidanceRotation(float yaw, char mode) {
      guidanceYawText = String.format(Locale.ROOT, GUIDANCE_YAW_FORMAT, yaw);
      guidanceModeText = String.valueOf(mode);
   }

   private MovementTraceRecorder() {
   }

   public static String getTrackedPlayerName() {
      return trackedPlayerName;
   }

   public static int getRecordedFrames() {
      return recordedFrames;
   }

   private static String formatInputKeys(Input input) {
      if (input == null) {
         return MISSING_INPUT_KEYS;
      }

      StringBuilder keys = new StringBuilder(6);
      if (input.forward()) {
         keys.append('W');
      }

      if (input.backward()) {
         keys.append('S');
      }

      if (input.left()) {
         keys.append('A');
      }

      if (input.right()) {
         keys.append('D');
      }

      if (input.jump()) {
         keys.append('J');
      }

      if (input.shift()) {
         keys.append('C');
      }

      return keys.length() == 0 ? EMPTY_INPUT_KEYS : keys.toString();
   }

   public static synchronized void stopRecording() {
      if (recordingWriter == null) {
         trackedPlayer = null;
      } else {
         try {
            recordingWriter.flush();
            recordingWriter.close();
         } catch (IOException closeFailure) {
         }

         recordingWriter = null;
         trackedPlayer = null;
         trackedPlayerName = "";
         statusMessage = STOPPED_STATUS;
      }
   }

   public static void setState(String state) {
      if (recordingWriter != null) {
         currentState = state == null ? "" : sanitizeCsvText(state);
      }
   }

   public static void appendMark(String mark) {
      if (recordingWriter != null && mark != null) {
         synchronized (sg.MovementTraceRecorder.class) {
            if (recordingWriter != null) {
               if (pendingMarks.length() > 0) {
                  pendingMarks.append(';');
               }

               pendingMarks.append(sanitizeCsvText(mark));
            }
         }
      }
   }

   public static String getRecordingLabel() {
      return recordingLabel;
   }
}
