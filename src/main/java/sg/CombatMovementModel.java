package sg;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.BufferedReader;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.TreeSet;
import net.minecraft.client.Minecraft;

public final class CombatMovementModel {
   private static final int Ьп = 1297045061;
   public static final int ЬР = 17;
   public static final int ЬМ = 9;
   private static final int Ьб = 11;
   private static final int ЬГ = 64;
   private static final double Д = 0.02;
   private static final int ЬЕ = 50;
   private static final int Ью = 256;
   private static final double 弟 = 0.003;
   private static final double т = 0.9;
   private static final double doubleValue36 = 0.999;
   private static final double щ = 50.0;
   private static final int ЬТ = 800;
   private static final int ЬН = 400;
   private final double[][] inputHiddenWeights = new double[17][64];
   private final double[] firstHiddenBiases = new double[64];
   private final double[][] hiddenHiddenWeights = new double[64][64];
   private final double[] secondHiddenBiases = new double[64];
   private final double[][] hiddenOutputWeights = new double[64][11];
   private final double[] outputBiases = new double[11];
   private final double[] featureMeans = new double[17];
   private final double[] featureStdDevs = new double[17];
   private static final double Ж = 0.001;
   private static final double DIRECTION_VECTOR_PI = Math.PI;
   private static final double DIRECTION_VECTOR_SECTORS_PER_PI = 4.0;
   private static final long TRAIN_TEST_SPLIT_SEED = 7L;
   private static final String TRAIN_TEST_SPLIT_FAILURE_MESSAGE = "не удалось разделить на обучение и проверку";
   private static final double LABELED_ATTACK_THRESHOLD = 0.5;
   private static final double LABELED_JUMP_THRESHOLD = 0.5;
   private static final String LABEL_DISTRIBUTION_FORMAT = "в разметке ударов %d (%.2f%%), прыжков %d (%.2f%%)";
   private static final double ATTACK_PERCENT_SCALE = 100.0;
   private static final double JUMP_PERCENT_SCALE = 100.0;
   private static final String DISTANCE_COLUMN = "dist";
   private static final String BEARING_COLUMN = "bearing";
   private static final String YAW_DELTA_COLUMN = "dyaw";
   private static final String OPPONENT_FORWARD_COLUMN = "oFwd";
   private static final String OPPONENT_STRAFE_COLUMN = "oStrafe";
   private static final String HEIGHT_DELTA_COLUMN = "dy";
   private static final String GROUND_COLUMN = "ground";
   private static final String SPRINT_COLUMN = "sprint";
   private static final String HELD_COLUMN = "held";
   private static final String OPPONENT_HURT_COLUMN = "oHurt";
   private static final String HURTS_COLUMN = "hurts";
   private static final String SINCE_HURT_COLUMN = "sinceHurt";
   private static final String SINCE_SWING_COLUMN = "sinceSwing";
   private static final String SINCE_OPPONENT_SWING_COLUMN = "sinceOSwing";
   private static final String SINCE_HIT_COLUMN = "sinceHit";
   private static final String HEADER_CSV_SEPARATOR = ",";
   private static final String FIGHT_COLUMN = "fight";
   private static final String FORWARD_COLUMN = "fwd";
   private static final String STRAFE_COLUMN = "strafe";
   private static final String P_FORWARD_COLUMN = "pFwd";
   private static final String P_STRAFE_COLUMN = "pStrafe";
   private static final int INITIAL_FIGHT_ID = Integer.MIN_VALUE;
   private static final String ROW_CSV_SEPARATOR = ",";
   private static final String JUMP_COLUMN = "jump";
   private static final String ATTACK_COLUMN = "attack";
   private static final double MOVEMENT_IDLE_THRESHOLD = 0.02;
   private static final double DIRECTION_ROUNDING_ANGLE = Math.PI / 8;
   private static final double FULL_DIRECTION_CIRCLE = Math.PI * 2;
   private static final double DIRECTION_SECTOR_ANGLE = Math.PI / 4;
   private static final double MIN_FEATURE_STDDEV = 0.001;
   private static final double ADAM_FIRST_MOMENT_CORRECTION_DECAY = 0.9;
   private static final double ADAM_SECOND_MOMENT_CORRECTION_DECAY = 0.999;
   private static final double POSITIVE_JUMP_TARGET_THRESHOLD = 0.5;
   private static final double POSITIVE_JUMP_LOSS_WEIGHT = 50.0;
   private static final double ADAM_FIRST_MOMENT_DECAY = 0.9;
   private static final double ADAM_FIRST_MOMENT_GRADIENT_WEIGHT = 0.09999999999999998;
   private static final double ADAM_SECOND_MOMENT_DECAY = 0.999;
   private static final double ADAM_SECOND_MOMENT_GRADIENT_WEIGHT = 0.0010000000000000009;
   private static final double ADAM_LEARNING_RATE = 0.003;
   private static final double ADAM_EPSILON = 1.0E-8;
   private static final double WEIGHT_INITIALIZATION_VARIANCE_FACTOR = 2.0;
   private static final double PREDICTED_JUMP_COUNT_THRESHOLD = 0.5;
   private static final double LABELED_JUMP_COUNT_THRESHOLD = 0.5;
   private static final double PREDICTED_JUMP_TRUE_POSITIVE_THRESHOLD = 0.5;
   private static final double LABELED_JUMP_TRUE_POSITIVE_THRESHOLD = 0.5;
   private static final double PREDICTED_ATTACK_COUNT_THRESHOLD = 0.5;
   private static final double LABELED_ATTACK_COUNT_THRESHOLD = 0.5;
   private static final double PREDICTED_ATTACK_TRUE_POSITIVE_THRESHOLD = 0.5;
   private static final double LABELED_ATTACK_TRUE_POSITIVE_THRESHOLD = 0.5;
   private static final String DIRECTION_METRICS_FORMAT = "направление %.1f%% (топ-2 %.1f%%), база %.1f%%";
   private static final double DIRECTION_ACCURACY_PERCENT_SCALE = 100.0;
   private static final double TOP_TWO_DIRECTION_ACCURACY_PERCENT_SCALE = 100.0;
   private static final double MAJORITY_DIRECTION_PERCENT_SCALE = 100.0;
   private static final String JUMP_METRIC_LABEL = "прыжок";
   private static final String ATTACK_METRIC_LABEL = "удар";
   private static final String BINARY_METRICS_FORMAT = "%s: точность %.0f%%, полнота %.0f%% (в данных %d)";
   private static final double PRECISION_PERCENT_SCALE = 100.0;
   private static final double RECALL_PERCENT_SCALE = 100.0;
   private static final String MODEL_RELATIVE_PATH = "britva/move_weights.bin";
   private static final int MODEL_WRITE_MAGIC = 1297045061;
   private static final int MODEL_READ_MAGIC = 1297045061;

   public static double[] getDirectionVector(int directionIndex) {
      if (directionIndex <= 0) {
         return new double[]{0.0, 0.0};
      }

      double angleRadians = (directionIndex - 1) * DIRECTION_VECTOR_PI / DIRECTION_VECTOR_SECTORS_PER_PI;
      return new double[]{Math.cos(angleRadians), Math.sin(angleRadians)};
   }

   public static sg.CombatMovementModel trainFromCsv(File samplesFile, List<String> trainingReport) throws IOException {
      List<sg.CombatMovementModel.TrainingSample> allSamples = readTrainingSamples(samplesFile);
      if (allSamples.size() < 2000) {
         trainingReport.add("мало кадров: " + allSamples.size() + " из 2000");
         return null;
      }

      List<Integer> fightGroups = new ArrayList<>(
         new TreeSet<>(allSamples.stream().map(sg.CombatMovementModel.TrainingSample::fight).toList())
      );
      Collections.shuffle(fightGroups, new Random(TRAIN_TEST_SPLIT_SEED));
      Set<Integer> validationFightGroups = new HashSet<>(fightGroups.subList(0, Math.max(1, fightGroups.size() / 5)));
      List<sg.CombatMovementModel.TrainingSample> trainingSamples = new ArrayList<>();
      List<sg.CombatMovementModel.TrainingSample> validationSamples = new ArrayList<>();

      for (sg.CombatMovementModel.TrainingSample sample : allSamples) {
         (validationFightGroups.contains(sample.fight) ? validationSamples : trainingSamples)
            .add(sample);
      }

      if (!trainingSamples.isEmpty() && !validationSamples.isEmpty()) {
         sg.CombatMovementModel trainedModel = new sg.CombatMovementModel();
         trainedModel.fitNormalization(trainingSamples);
         trainedModel.trainNetwork(trainingSamples);
         trainingReport.add(
            "кадров "
               + allSamples.size()
               + ", боёв "
               + fightGroups.size()
               + " (проверка "
               + validationFightGroups.size()
               + ")"
         );
         int attackSampleCount = 0;
         int jumpSampleCount = 0;

         for (sg.CombatMovementModel.TrainingSample labeledSample : allSamples) {
            if (labeledSample.attack > LABELED_ATTACK_THRESHOLD) {
               attackSampleCount++;
            }

            if (labeledSample.jump > LABELED_JUMP_THRESHOLD) {
               jumpSampleCount++;
            }
         }

         trainingReport.add(
            String.format(
               Locale.ROOT,
               LABEL_DISTRIBUTION_FORMAT,
               attackSampleCount,
               ATTACK_PERCENT_SCALE * attackSampleCount / allSamples.size(),
               jumpSampleCount,
               JUMP_PERCENT_SCALE * jumpSampleCount / allSamples.size()
            )
         );
         trainedModel.appendValidationMetrics(validationSamples, trainingReport);
         return trainedModel;
      } else {
         trainingReport.add(TRAIN_TEST_SPLIT_FAILURE_MESSAGE);
         return null;
      }
   }

   private static void shuffleIndices(int[] sampleOrder, Random random) {
      for (int remainingIndex = sampleOrder.length - 1; remainingIndex > 0; remainingIndex--) {
         int selectedIndex = random.nextInt(remainingIndex + 1);
         int swappedValue = sampleOrder[remainingIndex];
         sampleOrder[remainingIndex] = sampleOrder[selectedIndex];
         sampleOrder[selectedIndex] = swappedValue;
      }
   }

   private static String formatBinaryMetrics(String label, int truePositives, int predictedPositives, int actualPositives) {
      return String.format(
         Locale.ROOT,
         BINARY_METRICS_FORMAT,
         label,
         predictedPositives == 0 ? 0.0 : PRECISION_PERCENT_SCALE * truePositives / predictedPositives,
         actualPositives == 0 ? 0.0 : RECALL_PERCENT_SCALE * truePositives / actualPositives,
         actualPositives
      );
   }

   public void saveModel(File modelFile) throws IOException {
      File parentDirectory = modelFile.getParentFile();
      if (parentDirectory != null && !parentDirectory.exists() && !parentDirectory.mkdirs()) {
         throw new IOException("нет " + parentDirectory);
      }

      try (DataOutputStream modelOutput = new DataOutputStream(new BufferedOutputStream(new FileOutputStream(modelFile)))) {
         modelOutput.writeInt(MODEL_WRITE_MAGIC);
         modelOutput.writeInt(17);
         modelOutput.writeInt(64);
         modelOutput.writeInt(11);

         for (double[] inputWeightRow : this.inputHiddenWeights) {
            for (double inputWeight : inputWeightRow) {
               modelOutput.writeDouble(inputWeight);
            }
         }

         for (double hidden1Bias : this.firstHiddenBiases) {
            modelOutput.writeDouble(hidden1Bias);
         }

         for (double[] hiddenWeightRow : this.hiddenHiddenWeights) {
            for (double hiddenWeight : hiddenWeightRow) {
               modelOutput.writeDouble(hiddenWeight);
            }
         }

         for (double hidden2Bias : this.secondHiddenBiases) {
            modelOutput.writeDouble(hidden2Bias);
         }

         for (double[] outputWeightRow : this.hiddenOutputWeights) {
            for (double outputWeight : outputWeightRow) {
               modelOutput.writeDouble(outputWeight);
            }
         }

         for (double outputBias : this.outputBiases) {
            modelOutput.writeDouble(outputBias);
         }

         for (double featureMean : this.featureMeans) {
            modelOutput.writeDouble(featureMean);
         }

         for (double featureStdDev : this.featureStdDevs) {
            modelOutput.writeDouble(featureStdDev);
         }
      }
   }

   private void appendValidationMetrics(List<sg.CombatMovementModel.TrainingSample> validationSamples, List<String> validationReport) {
      int correctDirections = 0;
      int correctTopTwoDirections = 0;
      int[] directionCounts = new int[9];

      for (sg.CombatMovementModel.TrainingSample labeledSample : validationSamples) {
         directionCounts[labeledSample.dir]++;
      }

      int mostCommonDirection = 0;

      for (int directionIndex = 1; directionIndex < 9; directionIndex++) {
         if (directionCounts[directionIndex] > directionCounts[mostCommonDirection]) {
            mostCommonDirection = directionIndex;
         }
      }

      int jumpTruePositives = 0;
      int predictedJumps = 0;
      int actualJumps = 0;
      int attackTruePositives = 0;
      int predictedAttacks = 0;
      int actualAttacks = 0;

      for (sg.CombatMovementModel.TrainingSample sample : validationSamples) {
         sg.CombatMovementModel.MovementPrediction prediction = this.predict(sample.x);
         int bestDirection = -1;
         int secondBestDirection = -1;

         for (int candidateDirection = 0; candidateDirection < 9; candidateDirection++) {
            if (bestDirection < 0
               || prediction.dirs[candidateDirection] > prediction.dirs[bestDirection]) {
               secondBestDirection = bestDirection;
               bestDirection = candidateDirection;
            } else if (secondBestDirection < 0
               || prediction.dirs[candidateDirection] > prediction.dirs[secondBestDirection]) {
               secondBestDirection = candidateDirection;
            }
         }

         if (bestDirection == sample.dir) {
            correctDirections++;
         }

         if (bestDirection == sample.dir || secondBestDirection == sample.dir) {
            correctTopTwoDirections++;
         }

         if (prediction.jump > PREDICTED_JUMP_COUNT_THRESHOLD) {
            predictedJumps++;
         }

         if (sample.jump > LABELED_JUMP_COUNT_THRESHOLD) {
            actualJumps++;
         }

         if (prediction.jump > PREDICTED_JUMP_TRUE_POSITIVE_THRESHOLD && sample.jump > LABELED_JUMP_TRUE_POSITIVE_THRESHOLD) {
            jumpTruePositives++;
         }

         if (prediction.attack > PREDICTED_ATTACK_COUNT_THRESHOLD) {
            predictedAttacks++;
         }

         if (sample.attack > LABELED_ATTACK_COUNT_THRESHOLD) {
            actualAttacks++;
         }

         if (prediction.attack > PREDICTED_ATTACK_TRUE_POSITIVE_THRESHOLD && sample.attack > LABELED_ATTACK_TRUE_POSITIVE_THRESHOLD) {
            attackTruePositives++;
         }
      }

      int validationSize = validationSamples.size();
      validationReport.add(
         String.format(
            Locale.ROOT,
            DIRECTION_METRICS_FORMAT,
            DIRECTION_ACCURACY_PERCENT_SCALE * correctDirections / validationSize,
            TOP_TWO_DIRECTION_ACCURACY_PERCENT_SCALE * correctTopTwoDirections / validationSize,
            MAJORITY_DIRECTION_PERCENT_SCALE * directionCounts[mostCommonDirection] / validationSize
         )
      );
      validationReport.add(formatBinaryMetrics(JUMP_METRIC_LABEL, jumpTruePositives, predictedJumps, actualJumps));
      validationReport.add(formatBinaryMetrics(ATTACK_METRIC_LABEL, attackTruePositives, predictedAttacks, actualAttacks));
   }

   private static List<sg.CombatMovementModel.TrainingSample> readTrainingSamples(File samplesFile) throws IOException {
      List<sg.CombatMovementModel.TrainingSample> samples = new ArrayList<>();
      Map<Integer, Integer> sampleCountsByFight = new HashMap<>();
      String[] featureColumns = new String[]{
         DISTANCE_COLUMN, BEARING_COLUMN, YAW_DELTA_COLUMN, OPPONENT_FORWARD_COLUMN, OPPONENT_STRAFE_COLUMN, HEIGHT_DELTA_COLUMN, GROUND_COLUMN, SPRINT_COLUMN, HELD_COLUMN, OPPONENT_HURT_COLUMN, HURTS_COLUMN, SINCE_HURT_COLUMN, SINCE_SWING_COLUMN, SINCE_OPPONENT_SWING_COLUMN, SINCE_HIT_COLUMN
      };

      try (BufferedReader sampleReader = Files.newBufferedReader(samplesFile.toPath(), StandardCharsets.UTF_8)) {
         String rowLine = sampleReader.readLine();
         if (rowLine == null) {
            return samples;
         }

         String[] headerColumns = rowLine.split(HEADER_CSV_SEPARATOR);
         Map<String, Integer> columnIndices = new HashMap<>();

         for (int columnIndex = 0; columnIndex < headerColumns.length; columnIndex++) {
            columnIndices.put(headerColumns[columnIndex].trim(), columnIndex);
         }

         for (String requiredColumn : featureColumns) {
            if (!columnIndices.containsKey(requiredColumn)) {
               throw new IOException("нет столбца " + requiredColumn);
            }
         }

         int fightColumn = columnIndices.get(FIGHT_COLUMN);
         int forwardColumn = columnIndices.get(FORWARD_COLUMN);
         int strafeColumn = columnIndices.get(STRAFE_COLUMN);
         Integer previousForwardColumn = columnIndices.get(P_FORWARD_COLUMN);
         Integer previousStrafeColumn = columnIndices.get(P_STRAFE_COLUMN);
         boolean hasPreviousMovementColumns = previousForwardColumn != null && previousStrafeColumn != null;
         double[] previousRow = null;
         int previousFight = INITIAL_FIGHT_ID;

         while ((rowLine = sampleReader.readLine()) != null) {
            String[] rowCells = rowLine.split(ROW_CSV_SEPARATOR);
            if (rowCells.length >= headerColumns.length) {
               double[] rowValues;
               try {
                  rowValues = new double[rowCells.length];

                  for (int valueIndex = 0; valueIndex < rowCells.length; valueIndex++) {
                     rowValues[valueIndex] = Double.parseDouble(rowCells[valueIndex]);
                  }
               } catch (NumberFormatException parseFailure) {
                  continue;
               }

               int fightId = (int)rowValues[fightColumn];
               int fightFrameCount = sampleCountsByFight.merge(fightId, 1, Integer::sum);
               int trainingGroup = fightFrameCount <= 800
                  ? fightId
                  : fightId * 1000 + (fightFrameCount - 800) / 400 + 1;
               if (hasPreviousMovementColumns || previousRow != null && fightId == previousFight) {
                  double[] features = new double[17];

                  for (int featureIndex = 0; featureIndex < featureColumns.length; featureIndex++) {
                     features[featureIndex] = rowValues[columnIndices.get(
                        featureColumns[featureIndex]
                     )];
                  }

                  features[featureColumns.length] = hasPreviousMovementColumns
                     ? rowValues[previousForwardColumn]
                     : previousRow[forwardColumn];
                  features[featureColumns.length + 1] = hasPreviousMovementColumns
                     ? rowValues[previousStrafeColumn]
                     : previousRow[strafeColumn];
                  samples.add(
                     new sg.CombatMovementModel.TrainingSample(
                        features,
                        directionFromMovement(rowValues[forwardColumn], rowValues[strafeColumn]),
                        rowValues[columnIndices.get(JUMP_COLUMN)],
                        rowValues[columnIndices.get(ATTACK_COLUMN)],
                        trainingGroup
                     )
                  );
               }

               previousRow = rowValues;
               previousFight = fightId;
            }
         }
      }

      return samples;
   }

   public static File getModelFile() {
      return new File(Minecraft.getInstance().gameDirectory, MODEL_RELATIVE_PATH);
   }

   private void forwardNormalized(double[] normalizedFeatures, double[] hidden1Activations, double[] hidden2Activations, double[] logits) {
      for (int hidden1Index = 0; hidden1Index < 64; hidden1Index++) {
         double hidden1Sum = this.firstHiddenBiases[hidden1Index];

         for (int featureIndex = 0; featureIndex < 17; featureIndex++) {
            hidden1Sum += normalizedFeatures[featureIndex] * this.inputHiddenWeights[featureIndex][hidden1Index];
         }

         hidden1Activations[hidden1Index] = Math.tanh(hidden1Sum);
      }

      for (int hidden2Index = 0; hidden2Index < 64; hidden2Index++) {
         double hidden2Sum = this.secondHiddenBiases[hidden2Index];

         for (int hidden1InputIndex = 0; hidden1InputIndex < 64; hidden1InputIndex++) {
            hidden2Sum += hidden1Activations[hidden1InputIndex] * this.hiddenHiddenWeights[hidden1InputIndex][hidden2Index];
         }

         hidden2Activations[hidden2Index] = Math.tanh(hidden2Sum);
      }

      for (int outputIndex = 0; outputIndex < 11; outputIndex++) {
         double outputSum = this.outputBiases[outputIndex];

         for (int hidden2InputIndex = 0; hidden2InputIndex < 64; hidden2InputIndex++) {
            outputSum += hidden2Activations[hidden2InputIndex]
               * this.hiddenOutputWeights[hidden2InputIndex][outputIndex];
         }

         logits[outputIndex] = outputSum;
      }
   }

   private static void updateAdamVector(
      double[] weights,
      double[] gradients,
      double[] firstMoments,
      double[] secondMoments,
      double firstMomentCorrection,
      double secondMomentCorrection
   ) {
      for (int weightIndex = 0; weightIndex < weights.length; weightIndex++) {
         firstMoments[weightIndex] = ADAM_FIRST_MOMENT_DECAY * firstMoments[weightIndex]
            + ADAM_FIRST_MOMENT_GRADIENT_WEIGHT * gradients[weightIndex];
         secondMoments[weightIndex] = ADAM_SECOND_MOMENT_DECAY * secondMoments[weightIndex]
            + ADAM_SECOND_MOMENT_GRADIENT_WEIGHT * gradients[weightIndex] * gradients[weightIndex];
         weights[weightIndex] -= ADAM_LEARNING_RATE
            * (firstMoments[weightIndex] / firstMomentCorrection)
            / (Math.sqrt(secondMoments[weightIndex] / secondMomentCorrection) + ADAM_EPSILON);
      }
   }

   public static sg.CombatMovementModel loadModel(File modelFile) {
      if (modelFile != null && modelFile.isFile()) {
         try (DataInputStream modelInput = new DataInputStream(new BufferedInputStream(new FileInputStream(modelFile)))) {
            if (modelInput.readInt() != MODEL_READ_MAGIC
               || modelInput.readInt() != 17
               || modelInput.readInt() != 64
               || modelInput.readInt() != 11) {
               return null;
            }

            sg.CombatMovementModel model = new sg.CombatMovementModel();

            for (double[] inputWeightRow : model.inputHiddenWeights) {
               for (int hidden1Index = 0; hidden1Index < inputWeightRow.length; hidden1Index++) {
                  inputWeightRow[hidden1Index] = modelInput.readDouble();
               }
            }

            for (int hidden1BiasIndex = 0; hidden1BiasIndex < model.firstHiddenBiases.length; hidden1BiasIndex++) {
               model.firstHiddenBiases[hidden1BiasIndex] = modelInput.readDouble();
            }

            for (double[] hiddenWeightRow : model.hiddenHiddenWeights) {
               for (int hidden2Index = 0; hidden2Index < hiddenWeightRow.length; hidden2Index++) {
                  hiddenWeightRow[hidden2Index] = modelInput.readDouble();
               }
            }

            for (int hidden2BiasIndex = 0; hidden2BiasIndex < model.secondHiddenBiases.length; hidden2BiasIndex++) {
               model.secondHiddenBiases[hidden2BiasIndex] = modelInput.readDouble();
            }

            for (double[] outputWeightRow : model.hiddenOutputWeights) {
               for (int outputIndex = 0; outputIndex < outputWeightRow.length; outputIndex++) {
                  outputWeightRow[outputIndex] = modelInput.readDouble();
               }
            }

            for (int outputBiasIndex = 0; outputBiasIndex < model.outputBiases.length; outputBiasIndex++) {
               model.outputBiases[outputBiasIndex] = modelInput.readDouble();
            }

            for (int featureMeanIndex = 0; featureMeanIndex < model.featureMeans.length; featureMeanIndex++) {
               model.featureMeans[featureMeanIndex] = modelInput.readDouble();
            }

            for (int featureStdDevIndex = 0; featureStdDevIndex < model.featureStdDevs.length; featureStdDevIndex++) {
               model.featureStdDevs[featureStdDevIndex] = modelInput.readDouble();
            }

            return model;
         } catch (IOException readFailure) {
            return null;
         }
      } else {
         return null;
      }
   }

   private static void updateAdamMatrix(
      double[][] weights,
      double[][] gradients,
      double[][] firstMoments,
      double[][] secondMoments,
      double firstMomentCorrection,
      double secondMomentCorrection
   ) {
      for (int rowIndex = 0; rowIndex < weights.length; rowIndex++) {
         updateAdamVector(
            weights[rowIndex],
            gradients[rowIndex],
            firstMoments[rowIndex],
            secondMoments[rowIndex],
            firstMomentCorrection,
            secondMomentCorrection
         );
      }
   }

   public sg.CombatMovementModel.MovementPrediction predict(double[] features) {
      double[] hidden1Activations = new double[64];

      for (int hidden1Index = 0; hidden1Index < 64; hidden1Index++) {
         double hidden1Sum = this.firstHiddenBiases[hidden1Index];

         for (int featureIndex = 0; featureIndex < 17; featureIndex++) {
            hidden1Sum += (features[featureIndex] - this.featureMeans[featureIndex])
               / this.featureStdDevs[featureIndex]
               * this.inputHiddenWeights[featureIndex][hidden1Index];
         }

         hidden1Activations[hidden1Index] = Math.tanh(hidden1Sum);
      }

      double[] hidden2Activations = new double[64];

      for (int hidden2Index = 0; hidden2Index < 64; hidden2Index++) {
         double hidden2Sum = this.secondHiddenBiases[hidden2Index];

         for (int hidden1InputIndex = 0; hidden1InputIndex < 64; hidden1InputIndex++) {
            hidden2Sum += hidden1Activations[hidden1InputIndex]
               * this.hiddenHiddenWeights[hidden1InputIndex][hidden2Index];
         }

         hidden2Activations[hidden2Index] = Math.tanh(hidden2Sum);
      }

      double[] logits = new double[11];

      for (int outputIndex = 0; outputIndex < 11; outputIndex++) {
         double outputSum = this.outputBiases[outputIndex];

         for (int hidden2InputIndex = 0; hidden2InputIndex < 64; hidden2InputIndex++) {
            outputSum += hidden2Activations[hidden2InputIndex]
               * this.hiddenOutputWeights[hidden2InputIndex][outputIndex];
         }

         logits[outputIndex] = outputSum;
      }

      double maximumDirectionLogit = logits[0];

      for (int directionIndex = 1; directionIndex < 9; directionIndex++) {
         maximumDirectionLogit = Math.max(maximumDirectionLogit, logits[directionIndex]);
      }

      double exponentialSum = 0.0;
      double[] directionProbabilities = new double[9];

      for (int probabilityIndex = 0; probabilityIndex < 9; probabilityIndex++) {
         directionProbabilities[probabilityIndex] = Math.exp(
            logits[probabilityIndex] - maximumDirectionLogit
         );
         exponentialSum += directionProbabilities[probabilityIndex];
      }

      for (int normalizationIndex = 0; normalizationIndex < 9; normalizationIndex++) {
         directionProbabilities[normalizationIndex] /= exponentialSum;
      }

      return new sg.CombatMovementModel.MovementPrediction(directionProbabilities, sigmoid(logits[9]), sigmoid(logits[10]));
   }

   private static double sigmoid(double logit) {
      return 1.0 / (1.0 + Math.exp(-logit));
   }

   private static void initializeWeights(Random random, double[][] weights, int inputCount) {
      double initializationStdDev = Math.sqrt(WEIGHT_INITIALIZATION_VARIANCE_FACTOR / inputCount);

      for (double[] weightRow : weights) {
         for (int outputIndex = 0; outputIndex < weightRow.length; outputIndex++) {
            weightRow[outputIndex] = random.nextGaussian() * initializationStdDev;
         }
      }
   }

   private CombatMovementModel() {
   }

   private void fitNormalization(List<sg.CombatMovementModel.TrainingSample> trainingSamples) {
      for (int featureIndex = 0; featureIndex < 17; featureIndex++) {
         double featureSum = 0.0;

         for (sg.CombatMovementModel.TrainingSample sample : trainingSamples) {
            featureSum += sample.x[featureIndex];
         }

         this.featureMeans[featureIndex] = featureSum / trainingSamples.size();
         double squaredDeviationSum = 0.0;

         for (sg.CombatMovementModel.TrainingSample varianceSample : trainingSamples) {
            double deviation = varianceSample.x[featureIndex] - this.featureMeans[featureIndex];
            squaredDeviationSum += deviation * deviation;
         }

         this.featureStdDevs[featureIndex] = Math.max(MIN_FEATURE_STDDEV, Math.sqrt(squaredDeviationSum / trainingSamples.size()));
      }
   }

   private static int directionFromMovement(double forward, double strafe) {
      if (Math.sqrt(forward * forward + strafe * strafe) < MOVEMENT_IDLE_THRESHOLD) {
         return 0;
      }

      double sectorAngleRadians = Math.atan2(strafe, forward) + DIRECTION_ROUNDING_ANGLE;
      if (sectorAngleRadians < 0.0) {
         sectorAngleRadians += FULL_DIRECTION_CIRCLE;
      }

      return Math.min(8, 1 + (int)(sectorAngleRadians / DIRECTION_SECTOR_ANGLE));
   }

   private void trainNetwork(List<sg.CombatMovementModel.TrainingSample> trainingSamples) {
      Random initializationRandom = new Random(1L);
      initializeWeights(initializationRandom, this.inputHiddenWeights, 17);
      initializeWeights(initializationRandom, this.hiddenHiddenWeights, 64);
      initializeWeights(initializationRandom, this.hiddenOutputWeights, 64);
      double[][] inputWeightFirstMoments = new double[17][64];
      double[][] inputWeightSecondMoments = new double[17][64];
      double[][] hiddenWeightFirstMoments = new double[64][64];
      double[][] hiddenWeightSecondMoments = new double[64][64];
      double[][] outputWeightFirstMoments = new double[64][11];
      double[][] outputWeightSecondMoments = new double[64][11];
      double[] hidden1BiasFirstMoments = new double[64];
      double[] hidden1BiasSecondMoments = new double[64];
      double[] hidden2BiasFirstMoments = new double[64];
      double[] hidden2BiasSecondMoments = new double[64];
      double[] outputBiasFirstMoments = new double[11];
      double[] outputBiasSecondMoments = new double[11];
      int updateStep = 0;
      int[] sampleOrder = new int[trainingSamples.size()];
      int sampleIndex = 0;

      while (sampleIndex < sampleOrder.length) {
         sampleOrder[sampleIndex] = sampleIndex++;
      }

      double[] hidden1Activations = new double[64];
      double[] hidden2Activations = new double[64];
      double[] logits = new double[11];
      double[] outputDeltas = new double[11];
      double[] hidden2Deltas = new double[64];
      double[] hidden1Deltas = new double[64];

      for (int epoch = 0; epoch < 50; epoch++) {
         shuffleIndices(sampleOrder, new Random(epoch));

         for (int batchStart = 0; batchStart < sampleOrder.length; batchStart += 256) {
            int batchEnd = Math.min(sampleOrder.length, batchStart + 256);
            double inverseBatchSize = 1.0 / (batchEnd - batchStart);
            updateStep++;
            double firstMomentCorrection = 1.0 - Math.pow(ADAM_FIRST_MOMENT_CORRECTION_DECAY, updateStep);
            double secondMomentCorrection = 1.0 - Math.pow(ADAM_SECOND_MOMENT_CORRECTION_DECAY, updateStep);
            double[][] inputWeightGradients = new double[17][64];
            double[][] hiddenWeightGradients = new double[64][64];
            double[][] outputWeightGradients = new double[64][11];
            double[] hidden1BiasGradients = new double[64];
            double[] hidden2BiasGradients = new double[64];
            double[] outputBiasGradients = new double[11];

            for (int batchSampleIndex = batchStart;
               batchSampleIndex < batchEnd;
               batchSampleIndex++
            ) {
               sg.CombatMovementModel.TrainingSample sample = trainingSamples.get(sampleOrder[batchSampleIndex]);
               double[] normalizedFeatures = new double[17];

               for (int featureIndex = 0; featureIndex < 17; featureIndex++) {
                  normalizedFeatures[featureIndex] = (
                        sample.x[featureIndex] - this.featureMeans[featureIndex]
                     )
                     / this.featureStdDevs[featureIndex];
               }

               this.forwardNormalized(normalizedFeatures, hidden1Activations, hidden2Activations, logits);
               double maximumDirectionLogit = logits[0];

               for (int maximumLogitDirection = 1; maximumLogitDirection < 9; maximumLogitDirection++) {
                  maximumDirectionLogit = Math.max(maximumDirectionLogit, logits[maximumLogitDirection]);
               }

               double exponentialSum = 0.0;

               for (int softmaxDirection = 0; softmaxDirection < 9; softmaxDirection++) {
                  outputDeltas[softmaxDirection] = Math.exp(
                     logits[softmaxDirection] - maximumDirectionLogit
                  );
                  exponentialSum += outputDeltas[softmaxDirection];
               }

               for (int directionDeltaIndex = 0; directionDeltaIndex < 9; directionDeltaIndex++) {
                  outputDeltas[directionDeltaIndex] = outputDeltas[directionDeltaIndex]
                        / exponentialSum
                     - (directionDeltaIndex == sample.dir ? 1.0 : 0.0);
                  outputDeltas[directionDeltaIndex] *= inverseBatchSize;
               }

               double jumpProbability = sigmoid(logits[9]);
               outputDeltas[9] = (jumpProbability - sample.jump)
                  * inverseBatchSize
                  * (sample.jump > POSITIVE_JUMP_TARGET_THRESHOLD ? POSITIVE_JUMP_LOSS_WEIGHT : 1.0);
               outputDeltas[10] = (sigmoid(logits[10]) - sample.attack) * inverseBatchSize;

               for (int hidden2Index = 0; hidden2Index < 64; hidden2Index++) {
                  double hidden2WeightedDelta = 0.0;

                  for (int outputIndex = 0; outputIndex < 11; outputIndex++) {
                     outputWeightGradients[hidden2Index][outputIndex] = outputWeightGradients[hidden2Index][outputIndex]
                        + hidden2Activations[hidden2Index] * outputDeltas[outputIndex];
                     hidden2WeightedDelta += this.hiddenOutputWeights[hidden2Index][outputIndex]
                        * outputDeltas[outputIndex];
                  }

                  hidden2Deltas[hidden2Index] = hidden2WeightedDelta
                     * (1.0 - hidden2Activations[hidden2Index] * hidden2Activations[hidden2Index]);
               }

               for (int outputBiasIndex = 0; outputBiasIndex < 11; outputBiasIndex++) {
                  outputBiasGradients[outputBiasIndex] += outputDeltas[outputBiasIndex];
               }

               for (int hidden1Index = 0; hidden1Index < 64; hidden1Index++) {
                  double hidden1WeightedDelta = 0.0;

                  for (int hidden2OutputIndex = 0; hidden2OutputIndex < 64; hidden2OutputIndex++) {
                     hiddenWeightGradients[hidden1Index][hidden2OutputIndex] = hiddenWeightGradients[hidden1Index][hidden2OutputIndex]
                        + hidden1Activations[hidden1Index] * hidden2Deltas[hidden2OutputIndex];
                     hidden1WeightedDelta += this.hiddenHiddenWeights[hidden1Index][hidden2OutputIndex]
                        * hidden2Deltas[hidden2OutputIndex];
                  }

                  hidden1Deltas[hidden1Index] = hidden1WeightedDelta
                     * (1.0 - hidden1Activations[hidden1Index] * hidden1Activations[hidden1Index]);
               }

               for (int hidden2BiasIndex = 0; hidden2BiasIndex < 64; hidden2BiasIndex++) {
                  hidden2BiasGradients[hidden2BiasIndex] += hidden2Deltas[hidden2BiasIndex];
               }

               for (int inputFeatureIndex = 0; inputFeatureIndex < 17; inputFeatureIndex++) {
                  for (int hidden1OutputIndex = 0; hidden1OutputIndex < 64; hidden1OutputIndex++) {
                     inputWeightGradients[inputFeatureIndex][hidden1OutputIndex] = inputWeightGradients[inputFeatureIndex][hidden1OutputIndex]
                        + normalizedFeatures[inputFeatureIndex] * hidden1Deltas[hidden1OutputIndex];
                  }
               }

               for (int hidden1BiasIndex = 0; hidden1BiasIndex < 64; hidden1BiasIndex++) {
                  hidden1BiasGradients[hidden1BiasIndex] += hidden1Deltas[hidden1BiasIndex];
               }
            }

            updateAdamMatrix(
               this.inputHiddenWeights,
               inputWeightGradients,
               inputWeightFirstMoments,
               inputWeightSecondMoments,
               firstMomentCorrection,
               secondMomentCorrection
            );
            updateAdamMatrix(
               this.hiddenHiddenWeights,
               hiddenWeightGradients,
               hiddenWeightFirstMoments,
               hiddenWeightSecondMoments,
               firstMomentCorrection,
               secondMomentCorrection
            );
            updateAdamMatrix(
               this.hiddenOutputWeights,
               outputWeightGradients,
               outputWeightFirstMoments,
               outputWeightSecondMoments,
               firstMomentCorrection,
               secondMomentCorrection
            );
            updateAdamVector(
               this.firstHiddenBiases,
               hidden1BiasGradients,
               hidden1BiasFirstMoments,
               hidden1BiasSecondMoments,
               firstMomentCorrection,
               secondMomentCorrection
            );
            updateAdamVector(
               this.secondHiddenBiases,
               hidden2BiasGradients,
               hidden2BiasFirstMoments,
               hidden2BiasSecondMoments,
               firstMomentCorrection,
               secondMomentCorrection
            );
            updateAdamVector(
               this.outputBiases,
               outputBiasGradients,
               outputBiasFirstMoments,
               outputBiasSecondMoments,
               firstMomentCorrection,
               secondMomentCorrection
            );
         }
      }
   }

   public record MovementPrediction(double[] dirs, double jump, double attack) {
      public int pick(Random random) {
         double remainingProbability = random.nextDouble();

         for (int directionIndex = 0; directionIndex < this.dirs.length; directionIndex++) {
            remainingProbability -= this.dirs[directionIndex];
            if (remainingProbability <= 0.0) {
               return directionIndex;
            }
         }

         return 0;
      }
   }

   private record TrainingSample(double[] x, int dir, double jump, double attack, int fight) {
   }
}
