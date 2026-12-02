package net.minecraft.data.structures;

import com.google.common.hash.Hashing;
import com.google.common.hash.HashingOutputStream;
import com.mojang.logging.LogUtils;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.util.FastBufferedInputStream;
import org.slf4j.Logger;

public class NbtToSnbt implements DataProvider {
   private static final Logger LOGGER = LogUtils.getLogger();
   private final Iterable<Path> inputFolders;
   private final PackOutput output;

   @Override
   public CompletableFuture<?> run(CachedOutput arg0_m467dc4a29c05ff5a) {
      Path local2_1_m467dc4a29c05ff5a = this.output.getOutputFolder();
      List<CompletableFuture<?>> local3_2_m467dc4a29c05ff5a = new ArrayList<>();

      for (Path local5_4_m467dc4a29c05ff5a : this.inputFolders) {
         local3_2_m467dc4a29c05ff5a.add(
            CompletableFuture.<CompletableFuture<Void>>supplyAsync(
                  () -> {
                     try (Stream<Path> local4_1_m518620745bc4347c = Files.walk(local5_4_m467dc4a29c05ff5a)) {
                        return CompletableFuture.allOf(
                           local4_1_m518620745bc4347c.filter(arg0_me8c7332ea141b827 -> arg0_me8c7332ea141b827.toString().endsWith(".nbt"))
                              .map(
                                 arg3_mf7403295e3ddbc63 -> CompletableFuture.runAsync(
                                    () -> convertStructure(
                                       arg0_m467dc4a29c05ff5a,
                                       arg3_mf7403295e3ddbc63,
                                       getName(local5_4_m467dc4a29c05ff5a, arg3_mf7403295e3ddbc63),
                                       local2_1_m467dc4a29c05ff5a
                                    ),
                                    Util.ioPool()
                                 )
                              )
                              .toArray(CompletableFuture[]::new)
                        );
                     } catch (IOException local3_11_m518620745bc4347c) {
                        LOGGER.error("Failed to read structure input directory", local3_11_m518620745bc4347c);
                        return CompletableFuture.completedFuture(null);
                     }
                  },
                  Util.backgroundExecutor().forName("NbtToSnbt")
               )
               .thenCompose(arg0_m3040f3b619396146 -> (CompletionStage<Void>)arg0_m3040f3b619396146)
         );
      }

      return CompletableFuture.allOf(local3_2_m467dc4a29c05ff5a.toArray(CompletableFuture[]::new));
   }

   public static void writeSnbt(CachedOutput arg0_m2b016442cc2a57db, Path arg1_m2b016442cc2a57db, String arg2_m2b016442cc2a57db) throws IOException {
      ByteArrayOutputStream local3_1_m2b016442cc2a57db = new ByteArrayOutputStream();
      HashingOutputStream local4_2_m2b016442cc2a57db = new HashingOutputStream(Hashing.sha1(), local3_1_m2b016442cc2a57db);
      local4_2_m2b016442cc2a57db.write(arg2_m2b016442cc2a57db.getBytes(StandardCharsets.UTF_8));
      local4_2_m2b016442cc2a57db.write(10);
      arg0_m2b016442cc2a57db.writeIfNeeded(arg1_m2b016442cc2a57db, local3_1_m2b016442cc2a57db.toByteArray(), local4_2_m2b016442cc2a57db.hash());
   }

   @Override
   public final String getName() {
      return "NBT -> SNBT";
   }

   public NbtToSnbt(PackOutput arg0_m0544ce89c1ed7ddf, Collection<Path> arg1_m0544ce89c1ed7ddf) {
      this.inputFolders = arg1_m0544ce89c1ed7ddf;
      this.output = arg0_m0544ce89c1ed7ddf;
   }

   @Nullable
   public static Path convertStructure(
      CachedOutput arg0_mca400d6166d04133, Path arg1_mca400d6166d04133, String arg2_mca400d6166d04133, Path arg3_mca400d6166d04133
   ) {
      try (
         InputStream local5_1_mca400d6166d04133 = Files.newInputStream(arg1_mca400d6166d04133);
         InputStream local6_2_mca400d6166d04133 = new FastBufferedInputStream(local5_1_mca400d6166d04133);
      ) {
         Path local7_3_mca400d6166d04133 = arg3_mca400d6166d04133.resolve(arg2_mca400d6166d04133 + ".snbt");
         writeSnbt(
            arg0_mca400d6166d04133,
            local7_3_mca400d6166d04133,
            NbtUtils.structureToSnbt(NbtIo.readCompressed(local6_2_mca400d6166d04133, NbtAccounter.unlimitedHeap()))
         );
         LOGGER.info("Converted {} from NBT to SNBT", arg2_mca400d6166d04133);
         return local7_3_mca400d6166d04133;
      } catch (IOException local4_19_mca400d6166d04133) {
         LOGGER.error("Couldn't convert {} from NBT to SNBT at {}", arg2_mca400d6166d04133, arg1_mca400d6166d04133, local4_19_mca400d6166d04133);
         return null;
      }
   }

   private static String getName(Path arg0_mb8339104362f5a39, Path arg1_mb8339104362f5a39) {
      String local2_1_mb8339104362f5a39 = arg0_mb8339104362f5a39.relativize(arg1_mb8339104362f5a39).toString().replaceAll("\\\\", "/");
      return local2_1_mb8339104362f5a39.substring(0, local2_1_mb8339104362f5a39.length() - ".nbt".length());
   }
}
