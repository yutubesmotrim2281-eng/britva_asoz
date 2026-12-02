package britva.client.util.rotation.neural;

import java.io.BufferedOutputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import net.minecraft.client.Minecraft;

public final class SpecRotModelStore {
   private static final String WEIGHTS_PATH = "britva/specrot_weights.bin";
   private static final int TRAILER_MAGIC = 1397769030;
   public static final int MIN_COMBAT_SAMPLES = 2000;
   private static volatile RotationNeuralNetwork model;
   private static volatile boolean loaded;
   private static volatile int trainingSampleCount;
   private static final String MODEL_FILE_PATH = "britva/specrot_weights.bin";
   private static final long MIN_TRAILER_BYTES = 8L;
   private static final String READ_FILE_MODE = "r";
   private static final long TRAILER_BYTES_FROM_END = 8L;
   private static final int READ_TRAILER_MAGIC = 1397769030;
   private static final int WRITE_TRAILER_MAGIC = 1397769030;

   public static boolean isReadyForCombat() {
      return getModel() != null && getTrainingSampleCount() >= 2000;
   }

   public static RotationNeuralNetwork getModel() {
      loadOnce();
      return model;
   }

   private static void loadOnce() {
      if (!loaded) {
         loaded = true;
         File file = getFile();
         model = RotationNeuralNetwork.load(file);
         trainingSampleCount = model == null ? 0 : readTrainingSampleCount(file);
      }
   }

   public static boolean hasModel() {
      return getModel() != null;
   }

   private SpecRotModelStore() {
   }

   public static void save(RotationNeuralNetwork network, int sampleCount) throws IOException {
      File file = getFile();
      File directory = file.getParentFile();
      if (directory != null && !directory.exists() && !directory.mkdirs()) {
         throw new IOException("не удалось создать " + directory);
      }

      File temporaryFile = new File(directory, file.getName() + ".tmp");
      network.save(temporaryFile);

      try (DataOutputStream trailerOutput = new DataOutputStream(new BufferedOutputStream(new FileOutputStream(temporaryFile, true)))) {
         trailerOutput.writeInt(WRITE_TRAILER_MAGIC);
         trailerOutput.writeInt(Math.max(0, sampleCount));
      }

      try {
         Files.move(
            temporaryFile.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE
         );
      } catch (AtomicMoveNotSupportedException atomicMoveUnavailable) {
         Files.move(temporaryFile.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING);
      }

      model = network;
      trainingSampleCount = Math.max(0, sampleCount);
      loaded = true;
   }

   public static int getTrainingSampleCount() {
      loadOnce();
      return trainingSampleCount;
   }

   private static int readTrainingSampleCount(File file) {
      if (file != null && file.isFile() && file.length() >= MIN_TRAILER_BYTES) {
         try (RandomAccessFile input = new RandomAccessFile(file, READ_FILE_MODE)) {
            input.seek(file.length() - TRAILER_BYTES_FROM_END);
            if (input.readInt() != READ_TRAILER_MAGIC) {
               return 0;
            }

            int sampleCount = input.readInt();
            return Math.max(0, sampleCount);
         } catch (IOException readFailure) {
            return 0;
         }
      } else {
         return 0;
      }
   }

   public static File getFile() {
      return new File(Minecraft.getInstance().gameDirectory, MODEL_FILE_PATH);
   }
}
