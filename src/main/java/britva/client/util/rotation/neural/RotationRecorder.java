package britva.client.util.rotation.neural;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;

public final class RotationRecorder {
   private static final String CSV_HEADER = "tick,errYaw,errPitch,distance,targetSpeed,targetYawSpeed,targetPitchSpeed,critical,fallDistance,targetHealth,attackCooldown,stepYaw,stepPitch";
   private static final float MAX_ANGLE_ERROR = 45.0F;
   private static final int TRAINING_EPOCHS = 40;
   private static final double LEARNING_RATE = 5.0E-4;
   private static final long TRAINING_SEED = 1234L;
   private BufferedWriter writer;
   private int recordedFrameCount;
   private String status = "";
   private volatile boolean training;
   private static final String RECORDING_FILE_PATH = "britva/neuro_record.csv";
   private static final String DIRECTORY_CREATION_FAILURE = "не удалось создать britva/";
   private static final String EXPECTED_RECORDING_HEADER = "tick,errYaw,errPitch,distance,targetSpeed,targetYawSpeed,targetPitchSpeed,critical,fallDistance,targetHealth,attackCooldown,stepYaw,stepPitch";
   private static final String ARCHIVE_FAILURE_MESSAGE = "запись прежнего формата не отложить, не пишу: смешаются";
   private static final String WRITTEN_RECORDING_HEADER = "tick,errYaw,errPitch,distance,targetSpeed,targetYawSpeed,targetPitchSpeed,critical,fallDistance,targetHealth,attackCooldown,stepYaw,stepPitch";
   private static final int HEADER_BOM = 65279;
   private static final String UNREADABLE_HEADER_SENTINEL = "?";
   private static final float MAX_YAW_ERROR = 45.0F;
   private static final float MAX_PITCH_ERROR = 45.0F;
   private static final String FRAME_CSV_FORMAT = "%d,%.4f,%.4f,%.4f,%.4f,%.4f,%.4f,%d,%.4f,%.4f,%.4f,%.4f,%.4f";
   private static final String READING_STATUS = "читаю записи...";
   private static final String TRAINING_THREAD_NAME = "NeuroBoost-Train";
   private static final String NO_RECORDINGS_MESSAGE = "записей нет, сначала постреляй";
   private static final double TRAINING_LEARNING_RATE = 5.0E-4;
   private static final long MODEL_TRAINING_SEED = 1234L;
   private static final String TRAINING_FAILED_MESSAGE = "обучение не сошлось";

   public boolean recordFrame(
      int tick,
      float yawError,
      float pitchError,
      float distance,
      float targetSpeed,
      float targetYawSpeed,
      float targetPitchSpeed,
      boolean critical,
      float fallDistance,
      float targetHealth,
      float attackCooldown,
      float yawStep,
      float pitchStep
   ) {
      if (this.writer == null) {
         return false;
      }

      if (!(Math.abs(yawError) > MAX_YAW_ERROR) && !(Math.abs(pitchError) > MAX_PITCH_ERROR)) {
         try {
            this.writer
               .write(
                  String.format(
                     Locale.ROOT,
                     FRAME_CSV_FORMAT,
                     tick,
                     yawError,
                     pitchError,
                     distance,
                     targetSpeed,
                     targetYawSpeed,
                     targetPitchSpeed,
                     critical ? 1 : 0,
                     fallDistance,
                     targetHealth,
                     attackCooldown,
                     yawStep,
                     pitchStep
                  )
               );
            this.writer.newLine();
            this.recordedFrameCount++;
            if ((this.recordedFrameCount & 127) == 0) {
               this.writer.flush();
            }

            return true;
         } catch (IOException writeFailure) {
            this.status = "ошибка записи: " + writeFailure.getMessage();
            this.stopRecording();
            return false;
         }
      } else {
         return false;
      }
   }

   private static String readHeader(File file) {
      if (file.isFile() && file.length() != 0L) {
         try (BufferedReader reader = Files.newBufferedReader(file.toPath(), StandardCharsets.UTF_8)) {
            String header = reader.readLine();
            if (header == null) {
               return null;
            }

            if (!header.isEmpty() && header.charAt(0) == HEADER_BOM) {
               header = header.substring(1);
            }

            return header.trim();
         } catch (IOException readFailure) {
            return UNREADABLE_HEADER_SENTINEL;
         }
      } else {
         return null;
      }
   }

   public void trainAsync() {
      if (!this.training) {
         File recordingFile = this.getRecordingFile();
         if (this.writer != null) {
            try {
               this.writer.flush();
            } catch (IOException flushFailure) {
            }
         }

         this.training = true;
         this.status = READING_STATUS;
         Thread trainingThread = new Thread(() -> this.trainFromFile(recordingFile), TRAINING_THREAD_NAME);
         trainingThread.setDaemon(true);
         trainingThread.start();
      }
   }

   private static File archiveOldFormat(File file) {
      String fileName = file.getName();
      int extensionIndex = fileName.lastIndexOf(46);
      String baseName = extensionIndex < 0
         ? fileName
         : fileName.substring(0, extensionIndex);
      String extension = extensionIndex < 0 ? "" : fileName.substring(extensionIndex);

      for (int archiveIndex = 1; archiveIndex < 1000; archiveIndex++) {
         File archiveFile = new File(
            file.getParentFile(), baseName + ".old" + archiveIndex + extension
         );
         if (!archiveFile.exists()) {
            try {
               Files.move(file.toPath(), archiveFile.toPath());
               return archiveFile;
            } catch (IOException archiveFailure) {
               return null;
            }
         }
      }

      return null;
   }

   public void startRecording() {
      this.startRecording(this.getRecordingFile());
   }

   private void trainFromFile(File file) {
      try {
         StringBuilder diagnostics = new StringBuilder();
         RotationDataset dataset = RotationDataset.load(file, diagnostics);
         if (dataset == null || dataset.size() < 200) {
            this.status = dataset == null
               ? (diagnostics.length() > 0 ? "запись не читается: " + diagnostics : NO_RECORDINGS_MESSAGE)
               : "мало кадров: " + dataset.size() + " из 200";
            return;
         }

         this.status = "учу на " + dataset.size() + " кадрах...";
         int sampleCount = dataset.size();
         List<double[]> featureRows = new ArrayList<>(sampleCount);
         List<double[]> targetRows = new ArrayList<>(sampleCount);

         for (int sampleIndex = 1; sampleIndex < sampleCount; sampleIndex++) {
            RotationSample sample = dataset.getCyclic(sampleIndex);
            RotationSample previousSample = dataset.getCyclic(sampleIndex - 1);
            if (dataset.getFormatVersion() < 2 || sample.isNextTickAfter(previousSample)) {
               featureRows.add(
                  new double[]{
                     Math.abs(sample.yawError),
                     Math.abs(sample.pitchError),
                     sample.distance,
                     sample.targetSpeed,
                     sample.critical ? 1.0 : 0.0,
                     Math.abs(previousSample.yawStep),
                     Math.abs(previousSample.pitchStep)
                  }
               );
               targetRows.add(new double[]{Math.abs(sample.yawStep), Math.abs(sample.pitchStep)});
            }
         }

         if (featureRows.size() < 200) {
            this.status = "соседних тиков мало: " + featureRows.size() + " из 200";
            return;
         }

         double[][] features = featureRows.toArray(new double[0][]);
         double[][] targets = targetRows.toArray(new double[0][]);
         RotationNeuralNetwork network = RotationNeuralNetwork.train(features, targets, 40, TRAINING_LEARNING_RATE, MODEL_TRAINING_SEED);
         if (network != null) {
            SpecRotModelStore.save(network, dataset.size());
            this.status = dataset.size() >= 2000
               ? "готово: " + dataset.size() + " кадров → SpecRot"
               : "готово: " + dataset.size() + " из 2000 кадров, для боя мало: постреляй ещё";
            return;
         }

         this.status = TRAINING_FAILED_MESSAGE;
      } catch (Throwable trainingFailure) {
         this.status = "ошибка обучения: " + trainingFailure;
         return;
      } finally {
         this.training = false;
      }
   }

   public void stopRecording() {
      if (this.writer != null) {
         try {
            this.writer.flush();
            this.writer.close();
         } catch (IOException closeFailure) {
         }

         this.writer = null;
      }
   }

   public boolean isTraining() {
      return this.training;
   }

   public File getRecordingFile() {
      return new File(Minecraft.getInstance().gameDirectory, RECORDING_FILE_PATH);
   }

   public String getStatus() {
      return this.status;
   }

   public int getRecordedFrameCount() {
      return this.recordedFrameCount;
   }

   public void startRecording(File file) {
      if (this.writer == null) {
         try {
            File parentDirectory = file.getParentFile();
            if (parentDirectory != null && !parentDirectory.exists() && !parentDirectory.mkdirs()) {
               this.status = DIRECTORY_CREATION_FAILURE;
               return;
            }

            String header = readHeader(file);
            if (header != null && !EXPECTED_RECORDING_HEADER.equals(header)) {
               File archivedFile = archiveOldFormat(file);
               if (archivedFile == null) {
                  this.status = ARCHIVE_FAILURE_MESSAGE;
                  return;
               }

               this.status = "прежняя запись другого формата отложена: " + archivedFile.getName();
            }

            boolean needsHeader = !file.exists() || file.length() == 0L;
            this.writer = Files.newBufferedWriter(file.toPath(), StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            if (needsHeader) {
               this.writer.write(WRITTEN_RECORDING_HEADER);
               this.writer.newLine();
            }

            this.recordedFrameCount = 0;
         } catch (IOException openFailure) {
            this.writer = null;
            this.status = "запись недоступна: " + openFailure.getMessage();
         }
      }
   }
}
