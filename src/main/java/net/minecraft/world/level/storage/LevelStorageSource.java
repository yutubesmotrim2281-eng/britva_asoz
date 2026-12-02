package net.minecraft.world.level.storage;

import com.google.common.collect.Maps;
import com.mojang.datafixers.DataFixer;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.Lifecycle;
import java.io.BufferedOutputStream;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.PathMatcher;
import java.nio.file.Paths;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import javax.annotation.Nullable;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.FileUtil;
import net.minecraft.ReportedException;
import net.minecraft.Util;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.visitors.FieldSelector;
import net.minecraft.nbt.visitors.SkipFields;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.WorldLoader;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.util.DirectoryLock;
import net.minecraft.util.MemoryReserve;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.util.datafix.DataFixers;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.WorldDimensions;
import net.minecraft.world.level.levelgen.WorldGenSettings;
import net.minecraft.world.level.validation.ContentValidationException;
import net.minecraft.world.level.validation.DirectoryValidator;
import net.minecraft.world.level.validation.ForbiddenSymlinkInfo;
import net.minecraft.world.level.validation.PathAllowList;
import org.slf4j.Logger;
import net.minecraft.nbt.NbtFormatException;

public class LevelStorageSource {
   static final Logger LOGGER = LogUtils.getLogger();
   static final DateTimeFormatter FORMATTER = FileNameDateFormatter.create();
   public static final String TAG_DATA = "Data";
   private static final PathMatcher NO_SYMLINKS_ALLOWED = arg0_m230e9227847fd06c -> false;
   public static final String ALLOWED_SYMLINKS_CONFIG_NAME = "allowed_symlinks.txt";
   private static final int UNCOMPRESSED_NBT_QUOTA = 104857600;
   private static final int DISK_SPACE_WARNING_THRESHOLD = 67108864;
   private final Path baseDir;
   private final Path backupDir;
   final DataFixer fixerUpper;
   private final DirectoryValidator worldDirValidator;

   public static WorldDataConfiguration readDataConfig(Dynamic<?> arg0_m9c50848444bd3bb9) {
      return WorldDataConfiguration.CODEC.parse(arg0_m9c50848444bd3bb9).resultOrPartial(LOGGER::error).orElse(WorldDataConfiguration.DEFAULT);
   }

   public Path getBackupPath() {
      return this.backupDir;
   }

   public static LevelStorageSource createDefault(Path arg0_md8788f9295a31abc) {
      DirectoryValidator local1_1_md8788f9295a31abc = parseValidator(arg0_md8788f9295a31abc.resolve("allowed_symlinks.txt"));
      return new LevelStorageSource(arg0_md8788f9295a31abc, arg0_md8788f9295a31abc.resolve("../backups"), local1_1_md8788f9295a31abc, DataFixers.getDataFixer());
   }

   public Path getLevelPath(String arg0_m234d1f44c7760db4) {
      return this.baseDir.resolve(arg0_m234d1f44c7760db4);
   }

   private LevelSummary readLevelSummary(LevelStorageSource.LevelDirectory arg0_m2ab4cd0e01757b1b, boolean arg1_m2ab4cd0e01757b1b) {
      Path local3_1_m2ab4cd0e01757b1b = arg0_m2ab4cd0e01757b1b.dataFile();
      if (Files.exists(local3_1_m2ab4cd0e01757b1b)) {
         try {
            if (Files.isSymbolicLink(local3_1_m2ab4cd0e01757b1b)) {
               List<ForbiddenSymlinkInfo> local4_3_m2ab4cd0e01757b1b = this.worldDirValidator.validateSymlink(local3_1_m2ab4cd0e01757b1b);
               if (!local4_3_m2ab4cd0e01757b1b.isEmpty()) {
                  LOGGER.warn("{}", ContentValidationException.getMessage(local3_1_m2ab4cd0e01757b1b, local4_3_m2ab4cd0e01757b1b));
                  return new LevelSummary.SymlinkLevelSummary(arg0_m2ab4cd0e01757b1b.directoryName(), arg0_m2ab4cd0e01757b1b.iconFile());
               }
            }

            if (readLightweightData(local3_1_m2ab4cd0e01757b1b) instanceof CompoundTag local4_6_m2ab4cd0e01757b1b) {
               CompoundTag local5_7_m2ab4cd0e01757b1b = local4_6_m2ab4cd0e01757b1b.getCompound("Data");
               int local6_8_m2ab4cd0e01757b1b = NbtUtils.getDataVersion(local5_7_m2ab4cd0e01757b1b, -1);
               Dynamic<?> local7_9_m2ab4cd0e01757b1b = DataFixTypes.LEVEL
                  .updateToCurrentVersion(this.fixerUpper, new Dynamic<>(NbtOps.INSTANCE, local5_7_m2ab4cd0e01757b1b), local6_8_m2ab4cd0e01757b1b);
               return this.makeLevelSummary(local7_9_m2ab4cd0e01757b1b, arg0_m2ab4cd0e01757b1b, arg1_m2ab4cd0e01757b1b);
            }

            LOGGER.warn("Invalid root tag in {}", local3_1_m2ab4cd0e01757b1b);
         } catch (Exception local4_14_m2ab4cd0e01757b1b) {
            LOGGER.error("Exception reading {}", local3_1_m2ab4cd0e01757b1b, local4_14_m2ab4cd0e01757b1b);
         }
      }

      return new LevelSummary.CorruptedLevelSummary(
         arg0_m2ab4cd0e01757b1b.directoryName(), arg0_m2ab4cd0e01757b1b.iconFile(), getFileModificationTime(arg0_m2ab4cd0e01757b1b)
      );
   }

   public LevelStorageSource.LevelStorageAccess createAccess(String arg0_md255291628d928ea) throws IOException {
      Path local2_1_md255291628d928ea = this.getLevelPath(arg0_md255291628d928ea);
      return new LevelStorageSource.LevelStorageAccess(arg0_md255291628d928ea, local2_1_md255291628d928ea);
   }

   static CompoundTag readLevelDataTagRaw(Path arg0_mf073ddda616cd5ce) throws IOException {
      return NbtIo.readCompressed(arg0_mf073ddda616cd5ce, NbtAccounter.create(104857600L));
   }

   public LevelStorageSource(
      Path arg0_m671dbb1786abeabc, Path arg1_m671dbb1786abeabc, DirectoryValidator arg2_m671dbb1786abeabc, DataFixer arg3_m671dbb1786abeabc
   ) {
      this.fixerUpper = arg3_m671dbb1786abeabc;

      try {
         FileUtil.createDirectoriesSafe(arg0_m671dbb1786abeabc);
      } catch (IOException local5_4_m671dbb1786abeabc) {
         throw new UncheckedIOException(local5_4_m671dbb1786abeabc);
      }

      this.baseDir = arg0_m671dbb1786abeabc;
      this.backupDir = arg1_m671dbb1786abeabc;
      this.worldDirValidator = arg2_m671dbb1786abeabc;
   }

   public static LevelDataAndDimensions getLevelDataAndDimensions(
      Dynamic<?> arg0_m3a2a76ca0069135c,
      WorldDataConfiguration arg1_m3a2a76ca0069135c,
      Registry<LevelStem> arg2_m3a2a76ca0069135c,
      HolderLookup.Provider arg3_m3a2a76ca0069135c
   ) {
      Dynamic<?> local4_1_m3a2a76ca0069135c = RegistryOps.injectRegistryContext(arg0_m3a2a76ca0069135c, arg3_m3a2a76ca0069135c);
      Dynamic<?> local5_2_m3a2a76ca0069135c = local4_1_m3a2a76ca0069135c.get("WorldGenSettings").orElseEmptyMap();
      WorldGenSettings local6_3_m3a2a76ca0069135c = WorldGenSettings.CODEC.parse(local5_2_m3a2a76ca0069135c).getOrThrow();
      LevelSettings local7_4_m3a2a76ca0069135c = LevelSettings.parse(local4_1_m3a2a76ca0069135c, arg1_m3a2a76ca0069135c);
      WorldDimensions.Complete local8_5_m3a2a76ca0069135c = local6_3_m3a2a76ca0069135c.dimensions().bake(arg2_m3a2a76ca0069135c);
      Lifecycle local9_6_m3a2a76ca0069135c = local8_5_m3a2a76ca0069135c.lifecycle().add(arg3_m3a2a76ca0069135c.allRegistriesLifecycle());
      PrimaryLevelData local10_7_m3a2a76ca0069135c = PrimaryLevelData.parse(
         local4_1_m3a2a76ca0069135c,
         local7_4_m3a2a76ca0069135c,
         local8_5_m3a2a76ca0069135c.specialWorldProperty(),
         local6_3_m3a2a76ca0069135c.options(),
         local9_6_m3a2a76ca0069135c
      );
      return new LevelDataAndDimensions(local10_7_m3a2a76ca0069135c, local8_5_m3a2a76ca0069135c);
   }

   public static WorldLoader.PackConfig getPackConfig(Dynamic<?> arg0_m0eeca1d7d883715f, PackRepository arg1_m0eeca1d7d883715f, boolean arg2_m0eeca1d7d883715f) {
      return new WorldLoader.PackConfig(arg1_m0eeca1d7d883715f, readDataConfig(arg0_m0eeca1d7d883715f), arg2_m0eeca1d7d883715f, false);
   }

   public LevelStorageSource.LevelStorageAccess validateAndCreateAccess(String arg0_m07b35caec833fba2) throws ContentValidationException, IOException {
      Path local2_1_m07b35caec833fba2 = this.getLevelPath(arg0_m07b35caec833fba2);
      List<ForbiddenSymlinkInfo> local3_2_m07b35caec833fba2 = this.worldDirValidator.validateDirectory(local2_1_m07b35caec833fba2, true);
      if (!local3_2_m07b35caec833fba2.isEmpty()) {
         throw new ContentValidationException(local2_1_m07b35caec833fba2, local3_2_m07b35caec833fba2);
      } else {
         return new LevelStorageSource.LevelStorageAccess(arg0_m07b35caec833fba2, local2_1_m07b35caec833fba2);
      }
   }

   public boolean isNewLevelIdAcceptable(String arg0_m51d79d667537cef7) {
      try {
         Path local2_1_m51d79d667537cef7 = this.getLevelPath(arg0_m51d79d667537cef7);
         Files.createDirectory(local2_1_m51d79d667537cef7);
         Files.deleteIfExists(local2_1_m51d79d667537cef7);
         return true;
      } catch (IOException local2_4_m51d79d667537cef7) {
         return false;
      }
   }

   public String getName() {
      return "Anvil";
   }

   private static FeatureFlagSet parseFeatureFlagsFromSummary(Dynamic<?> arg0_m48c74f389d2cedbd) {
      Set<ResourceLocation> local1_1_m48c74f389d2cedbd = arg0_m48c74f389d2cedbd.get("enabled_features")
         .asStream()
         .flatMap(arg0_mb86bb3dc627c6ebb -> arg0_mb86bb3dc627c6ebb.asString().result().map(ResourceLocation::tryParse).stream())
         .collect(Collectors.toSet());
      return FeatureFlags.REGISTRY.fromNames(local1_1_m48c74f389d2cedbd, arg0_m859f757939325705 -> {});
   }

   public DirectoryValidator getWorldDirValidator() {
      return this.worldDirValidator;
   }

   @Nullable
   static Instant getFileModificationTime(Path arg0_m1e56308890ed1c3f) {
      try {
         return Files.getLastModifiedTime(arg0_m1e56308890ed1c3f).toInstant();
      } catch (IOException local1_3_m1e56308890ed1c3f) {
         return null;
      }
   }

   public static DirectoryValidator parseValidator(Path arg0_m20060795c89c6c10) {
      if (Files.exists(arg0_m20060795c89c6c10)) {
         try (BufferedReader local2_2_m20060795c89c6c10 = Files.newBufferedReader(arg0_m20060795c89c6c10)) {
            return new DirectoryValidator(PathAllowList.readPlain(local2_2_m20060795c89c6c10));
         } catch (Exception local1_12_m20060795c89c6c10) {
            LOGGER.error("Failed to parse {}, disallowing all symbolic links", "allowed_symlinks.txt", local1_12_m20060795c89c6c10);
         }
      }

      return new DirectoryValidator(NO_SYMLINKS_ALLOWED);
   }

   public boolean levelExists(String arg0_mbf3dce58b6398f16) {
      try {
         return Files.isDirectory(this.getLevelPath(arg0_mbf3dce58b6398f16));
      } catch (InvalidPathException local2_3_mbf3dce58b6398f16) {
         return false;
      }
   }

   LevelSummary makeLevelSummary(Dynamic<?> arg0_mf7c77585d2ccce04, LevelStorageSource.LevelDirectory arg1_mf7c77585d2ccce04, boolean arg2_mf7c77585d2ccce04) {
      LevelVersion local4_1_mf7c77585d2ccce04 = LevelVersion.parse(arg0_mf7c77585d2ccce04);
      int local5_2_mf7c77585d2ccce04 = local4_1_mf7c77585d2ccce04.levelDataVersion();
      if (local5_2_mf7c77585d2ccce04 != 19132 && local5_2_mf7c77585d2ccce04 != 19133) {
         throw new net.minecraft.nbt.NbtFormatException("Unknown data version: " + Integer.toHexString(local5_2_mf7c77585d2ccce04));
      }

      boolean local6_6_mf7c77585d2ccce04 = local5_2_mf7c77585d2ccce04 != this.getStorageVersion();
      Path local7_7_mf7c77585d2ccce04 = arg1_mf7c77585d2ccce04.iconFile();
      WorldDataConfiguration local8_8_mf7c77585d2ccce04 = readDataConfig(arg0_mf7c77585d2ccce04);
      LevelSettings local9_9_mf7c77585d2ccce04 = LevelSettings.parse(arg0_mf7c77585d2ccce04, local8_8_mf7c77585d2ccce04);
      FeatureFlagSet local10_10_mf7c77585d2ccce04 = parseFeatureFlagsFromSummary(arg0_mf7c77585d2ccce04);
      boolean local11_11_mf7c77585d2ccce04 = FeatureFlags.isExperimental(local10_10_mf7c77585d2ccce04);
      return new LevelSummary(
         local9_9_mf7c77585d2ccce04,
         local4_1_mf7c77585d2ccce04,
         arg1_mf7c77585d2ccce04.directoryName(),
         local6_6_mf7c77585d2ccce04,
         arg2_mf7c77585d2ccce04,
         local11_11_mf7c77585d2ccce04,
         local7_7_mf7c77585d2ccce04
      );
   }

   public LevelStorageSource.LevelCandidates findLevelCandidates() throws LevelStorageException {
      if (!Files.isDirectory(this.baseDir)) {
         throw new LevelStorageException(Component.translatable("selectWorld.load_folder_access"));
      }

      try (Stream<Path> local2_2_mc0f4aa1b8e8a3ce7 = Files.list(this.baseDir)) {
         List<LevelStorageSource.LevelDirectory> local3_3_mc0f4aa1b8e8a3ce7 = local2_2_mc0f4aa1b8e8a3ce7.filter(
               arg0_mb14afa47c50e1875 -> Files.isDirectory(arg0_mb14afa47c50e1875)
            )
            .map(LevelStorageSource.LevelDirectory::new)
            .filter(
               arg0_m61696cf555aa4033 -> Files.isRegularFile(arg0_m61696cf555aa4033.dataFile()) || Files.isRegularFile(arg0_m61696cf555aa4033.oldDataFile())
            )
            .toList();
         return new LevelStorageSource.LevelCandidates(local3_3_mc0f4aa1b8e8a3ce7);
      } catch (IOException local1_13_mc0f4aa1b8e8a3ce7) {
         throw new LevelStorageException(Component.translatable("selectWorld.load_folder_access"));
      }
   }

   @Nullable
   private static Tag readLightweightData(Path arg0_md9892fe3231def19) throws IOException {
      SkipFields local1_1_md9892fe3231def19 = new SkipFields(
         new FieldSelector("Data", CompoundTag.TYPE, "Player"), new FieldSelector("Data", CompoundTag.TYPE, "WorldGenSettings")
      );
      NbtIo.parseCompressed(arg0_md9892fe3231def19, local1_1_md9892fe3231def19, NbtAccounter.create(104857600L));
      return local1_1_md9892fe3231def19.getResult();
   }

   public CompletableFuture<List<LevelSummary>> loadLevelSummaries(LevelStorageSource.LevelCandidates arg0_maa296a37d7d725c6) {
      List<CompletableFuture<LevelSummary>> local2_1_maa296a37d7d725c6 = new ArrayList<>(arg0_maa296a37d7d725c6.levels.size());

      for (LevelStorageSource.LevelDirectory local4_3_maa296a37d7d725c6 : arg0_maa296a37d7d725c6.levels) {
         local2_1_maa296a37d7d725c6.add(
            CompletableFuture.supplyAsync(
               () -> {
                  boolean local2_1_ma01fbc734838040a;
                  try {
                     local2_1_ma01fbc734838040a = DirectoryLock.isLocked(local4_3_maa296a37d7d725c6.path());
                  } catch (Exception local3_3_ma01fbc734838040a) {
                     LOGGER.warn("Failed to read {} lock", local4_3_maa296a37d7d725c6.path(), local3_3_ma01fbc734838040a);
                     return null;
                  }

                  try {
                     return this.readLevelSummary(local4_3_maa296a37d7d725c6, local2_1_ma01fbc734838040a);
                  } catch (OutOfMemoryError local3_7_ma01fbc734838040a) {
                     MemoryReserve.release();
                     String local4_8_ma01fbc734838040a = "Ran out of memory trying to read summary of world folder \""
                        + local4_3_maa296a37d7d725c6.directoryName()
                        + "\"";
                     LOGGER.error(LogUtils.FATAL_MARKER, local4_8_ma01fbc734838040a);
                     OutOfMemoryError local5_9_ma01fbc734838040a = new OutOfMemoryError("Ran out of memory reading level data");
                     local5_9_ma01fbc734838040a.initCause(local3_7_ma01fbc734838040a);
                     CrashReport local6_10_ma01fbc734838040a = CrashReport.forThrowable(local5_9_ma01fbc734838040a, local4_8_ma01fbc734838040a);
                     CrashReportCategory local7_11_ma01fbc734838040a = local6_10_ma01fbc734838040a.addCategory("World details");
                     local7_11_ma01fbc734838040a.setDetail("Folder Name", local4_3_maa296a37d7d725c6.directoryName());

                     try {
                        long local8_13_ma01fbc734838040a = Files.size(local4_3_maa296a37d7d725c6.dataFile());
                        local7_11_ma01fbc734838040a.setDetail("level.dat size", local8_13_ma01fbc734838040a);
                     } catch (IOException local8_16_ma01fbc734838040a) {
                        local7_11_ma01fbc734838040a.setDetailError("level.dat size", local8_16_ma01fbc734838040a);
                     }

                     throw new ReportedException(local6_10_ma01fbc734838040a);
                  }
               },
               Util.backgroundExecutor().forName("loadLevelSummaries")
            )
         );
      }

      return Util.sequenceFailFastAndCancel(local2_1_maa296a37d7d725c6)
         .thenApply(arg0_m0bb7302392e603b8 -> arg0_m0bb7302392e603b8.stream().filter(Objects::nonNull).sorted().toList());
   }

   private int getStorageVersion() {
      return 19133;
   }

   private static long getFileModificationTime(LevelStorageSource.LevelDirectory arg0_m8005a00c724ba155) {
      Instant local1_1_m8005a00c724ba155 = getFileModificationTime(arg0_m8005a00c724ba155.dataFile());
      if (local1_1_m8005a00c724ba155 == null) {
         local1_1_m8005a00c724ba155 = getFileModificationTime(arg0_m8005a00c724ba155.oldDataFile());
      }

      return local1_1_m8005a00c724ba155 == null ? -1L : local1_1_m8005a00c724ba155.toEpochMilli();
   }

   public Path getBaseDir() {
      return this.baseDir;
   }

   static Dynamic<?> readLevelDataTagFixed(Path arg0_mce980db1cbb83b0f, DataFixer arg1_mce980db1cbb83b0f) throws IOException {
      CompoundTag local2_1_mce980db1cbb83b0f = readLevelDataTagRaw(arg0_mce980db1cbb83b0f);
      CompoundTag local3_2_mce980db1cbb83b0f = local2_1_mce980db1cbb83b0f.getCompound("Data");
      int local4_3_mce980db1cbb83b0f = NbtUtils.getDataVersion(local3_2_mce980db1cbb83b0f, -1);
      Dynamic<?> local5_4_mce980db1cbb83b0f = DataFixTypes.LEVEL
         .updateToCurrentVersion(arg1_mce980db1cbb83b0f, new Dynamic<>(NbtOps.INSTANCE, local3_2_mce980db1cbb83b0f), local4_3_mce980db1cbb83b0f);
      local5_4_mce980db1cbb83b0f = local5_4_mce980db1cbb83b0f.update(
         "Player",
         arg2_mb14ce890ca2c56ec -> DataFixTypes.PLAYER.updateToCurrentVersion(arg1_mce980db1cbb83b0f, arg2_mb14ce890ca2c56ec, local4_3_mce980db1cbb83b0f)
      );
      return local5_4_mce980db1cbb83b0f.update(
         "WorldGenSettings",
         arg2_m9bd57ea79d8dff1f -> DataFixTypes.WORLD_GEN_SETTINGS
            .updateToCurrentVersion(arg1_mce980db1cbb83b0f, arg2_m9bd57ea79d8dff1f, local4_3_mce980db1cbb83b0f)
      );
   }

   public record LevelCandidates(List<LevelStorageSource.LevelDirectory> levels) implements Iterable<LevelStorageSource.LevelDirectory> {
      @Override
      public Iterator<LevelStorageSource.LevelDirectory> iterator() {
         return this.levels.iterator();
      }

      public boolean isEmpty() {
         return this.levels.isEmpty();
      }
   }

   public record LevelDirectory(Path path) {
      public Path oldDataFile() {
         return this.resourcePath(LevelResource.OLD_LEVEL_DATA_FILE);
      }

      public Path rawDataFile(LocalDateTime var1) {
         return this.path.resolve(LevelResource.LEVEL_DATA_FILE.getId() + "_raw_" + var1.format(LevelStorageSource.FORMATTER));
      }

      public Path iconFile() {
         return this.resourcePath(LevelResource.ICON_FILE);
      }

      public Path corruptedDataFile(LocalDateTime var1) {
         return this.path.resolve(LevelResource.LEVEL_DATA_FILE.getId() + "_corrupted_" + var1.format(LevelStorageSource.FORMATTER));
      }

      public Path resourcePath(LevelResource var1) {
         return this.path.resolve(var1.getId());
      }

      public Path lockFile() {
         return this.resourcePath(LevelResource.LOCK_FILE);
      }

      public Path dataFile() {
         return this.resourcePath(LevelResource.LEVEL_DATA_FILE);
      }

      public String directoryName() {
         return this.path.getFileName().toString();
      }
   }

   public class LevelStorageAccess implements AutoCloseable {
      final DirectoryLock lock;
      final LevelStorageSource.LevelDirectory levelDirectory;
      private final String levelId;
      private final Map<LevelResource, Path> resources = Maps.newHashMap();

      public long makeWorldBackup() throws IOException {
         this.checkLock();
         String local1_1_m3c7d7c36b0342756 = LocalDateTime.now().format(LevelStorageSource.FORMATTER) + "_" + this.levelId;
         Path local2_2_m3c7d7c36b0342756 = LevelStorageSource.this.getBackupPath();

         try {
            FileUtil.createDirectoriesSafe(local2_2_m3c7d7c36b0342756);
         } catch (IOException local3_5_m3c7d7c36b0342756) {
            throw new RuntimeException(local3_5_m3c7d7c36b0342756);
         }

         Path local3_7_m3c7d7c36b0342756 = local2_2_m3c7d7c36b0342756.resolve(
            FileUtil.findAvailableName(local2_2_m3c7d7c36b0342756, local1_1_m3c7d7c36b0342756, ".zip")
         );

         try (final ZipOutputStream local4_8_m3c7d7c36b0342756 = new ZipOutputStream(
               new BufferedOutputStream(Files.newOutputStream(local3_7_m3c7d7c36b0342756))
            )) {
            final Path local5_9_m3c7d7c36b0342756 = Paths.get(this.levelId);
            Files.walkFileTree(
               this.levelDirectory.path(),
               new SimpleFileVisitor<Path>() {
                  public FileVisitResult visitFile(Path var1, BasicFileAttributes var2) throws IOException {
                     if (var1.endsWith("session.lock")) {
                        return FileVisitResult.CONTINUE;
                     }

                     String var3 = local5_9_m3c7d7c36b0342756.resolve(LevelStorageAccess.this.levelDirectory.path().relativize(var1))
                        .toString()
                        .replace('\\', '/');
                     ZipEntry var4 = new ZipEntry(var3);
                     local4_8_m3c7d7c36b0342756.putNextEntry(var4);
                     com.google.common.io.Files.asByteSource(var1.toFile()).copyTo(local4_8_m3c7d7c36b0342756);
                     local4_8_m3c7d7c36b0342756.closeEntry();
                     return FileVisitResult.CONTINUE;
                  }
               }
            );
         }

         return Files.size(local3_7_m3c7d7c36b0342756);
      }

      @Nullable
      public Instant getFileModificationTime(boolean arg0_m820ae68e28783936) {
         return LevelStorageSource.getFileModificationTime(arg0_m820ae68e28783936 ? this.levelDirectory.oldDataFile() : this.levelDirectory.dataFile());
      }

      private void saveLevelData(CompoundTag arg0_m0e5fdecadbacc71e) {
         Path local2_1_m0e5fdecadbacc71e = this.levelDirectory.path();

         try {
            Path local3_2_m0e5fdecadbacc71e = Files.createTempFile(local2_1_m0e5fdecadbacc71e, "level", ".dat");
            NbtIo.writeCompressed(arg0_m0e5fdecadbacc71e, local3_2_m0e5fdecadbacc71e);
            Path local4_3_m0e5fdecadbacc71e = this.levelDirectory.oldDataFile();
            Path local5_4_m0e5fdecadbacc71e = this.levelDirectory.dataFile();
            Util.safeReplaceFile(local5_4_m0e5fdecadbacc71e, local3_2_m0e5fdecadbacc71e, local4_3_m0e5fdecadbacc71e);
         } catch (Exception local3_7_m0e5fdecadbacc71e) {
            LevelStorageSource.LOGGER.error("Failed to save level {}", local2_1_m0e5fdecadbacc71e, local3_7_m0e5fdecadbacc71e);
         }
      }

      public PlayerDataStorage createPlayerStorage() {
         this.checkLock();
         return new PlayerDataStorage(this, LevelStorageSource.this.fixerUpper);
      }

      public Path getLevelPath(LevelResource arg0_md2baf4f7a8176b8e) {
         return this.resources.computeIfAbsent(arg0_md2baf4f7a8176b8e, this.levelDirectory::resourcePath);
      }

      public Dynamic<?> getDataTag() throws IOException {
         return this.getDataTag(false);
      }

      private Dynamic<?> getDataTag(boolean arg0_m252cf12af48bdb6b) throws IOException {
         this.checkLock();
         return LevelStorageSource.readLevelDataTagFixed(
            arg0_m252cf12af48bdb6b ? this.levelDirectory.oldDataFile() : this.levelDirectory.dataFile(), LevelStorageSource.this.fixerUpper
         );
      }

      public boolean checkForLowDiskSpace() {
         return this.estimateDiskSpace() < 67108864L;
      }

      @Override
      public void close() throws IOException {
         this.lock.close();
      }

      public LevelStorageSource parent() {
         return LevelStorageSource.this;
      }

      public boolean hasWorldData() {
         return Files.exists(this.levelDirectory.dataFile()) || Files.exists(this.levelDirectory.oldDataFile());
      }

      public void renameLevel(String arg0_m6d90d8ecb55777df) throws IOException {
         this.modifyLevelDataWithoutDatafix(arg1_mc7f429fd960236ae -> arg1_mc7f429fd960236ae.putString("LevelName", arg0_m6d90d8ecb55777df.trim()));
      }

      public boolean restoreLevelDataFromOld() {
         return Util.safeReplaceOrMoveFile(
            this.levelDirectory.dataFile(), this.levelDirectory.oldDataFile(), this.levelDirectory.corruptedDataFile(LocalDateTime.now()), true
         );
      }

      public Optional<Path> getIconFile() {
         return !this.lock.isValid() ? Optional.empty() : Optional.of(this.levelDirectory.iconFile());
      }

      public void saveDataTag(RegistryAccess arg0_me16f0ab8a968a561, WorldData arg1_me16f0ab8a968a561) {
         this.saveDataTag(arg0_me16f0ab8a968a561, arg1_me16f0ab8a968a561, null);
      }

      public void saveDataTag(RegistryAccess arg0_mf3a362353ac8b801, WorldData arg1_mf3a362353ac8b801, @Nullable CompoundTag arg2_mf3a362353ac8b801) {
         CompoundTag local4_1_mf3a362353ac8b801 = arg1_mf3a362353ac8b801.createTag(arg0_mf3a362353ac8b801, arg2_mf3a362353ac8b801);
         CompoundTag local5_2_mf3a362353ac8b801 = new CompoundTag();
         local5_2_mf3a362353ac8b801.put("Data", local4_1_mf3a362353ac8b801);
         this.saveLevelData(local5_2_mf3a362353ac8b801);
      }

      public LevelStorageSource.LevelDirectory getLevelDirectory() {
         return this.levelDirectory;
      }

      public String getLevelId() {
         return this.levelId;
      }

      public LevelSummary getSummary(Dynamic<?> arg0_m06c00f20f692e9cc) {
         this.checkLock();
         return LevelStorageSource.this.makeLevelSummary(arg0_m06c00f20f692e9cc, this.levelDirectory, false);
      }

      public void deleteLevel() throws IOException {
         this.checkLock();
         final Path local1_1_m10c3c88bbd2e7cdb = this.levelDirectory.lockFile();
         LevelStorageSource.LOGGER.info("Deleting level {}", this.levelId);

         for (int local2_2_m10c3c88bbd2e7cdb = 1; local2_2_m10c3c88bbd2e7cdb <= 5; local2_2_m10c3c88bbd2e7cdb++) {
            LevelStorageSource.LOGGER.info("Attempt {}...", local2_2_m10c3c88bbd2e7cdb);

            try {
               Files.walkFileTree(this.levelDirectory.path(), new SimpleFileVisitor<Path>() {
                  public FileVisitResult visitFile(Path var1, BasicFileAttributes var2) throws IOException {
                     if (!var1.equals(local1_1_m10c3c88bbd2e7cdb)) {
                        LevelStorageSource.LOGGER.debug("Deleting {}", var1);
                        Files.delete(var1);
                     }

                     return FileVisitResult.CONTINUE;
                  }

                  public FileVisitResult postVisitDirectory(Path var1, @Nullable IOException var2) throws IOException {
                     if (var2 != null) {
                        throw var2;
                     }

                     if (var1.equals(LevelStorageAccess.this.levelDirectory.path())) {
                        LevelStorageAccess.this.lock.close();
                        Files.deleteIfExists(local1_1_m10c3c88bbd2e7cdb);
                     }

                     Files.delete(var1);
                     return FileVisitResult.CONTINUE;
                  }
               });
               break;
            } catch (IOException local3_6_m10c3c88bbd2e7cdb) {
               if (local2_2_m10c3c88bbd2e7cdb >= 5) {
                  throw local3_6_m10c3c88bbd2e7cdb;
               }

               LevelStorageSource.LOGGER.warn("Failed to delete {}", this.levelDirectory.path(), local3_6_m10c3c88bbd2e7cdb);

               try {
                  Thread.sleep(500L);
               } catch (InterruptedException var5) {
               }
            }
         }
      }

      public Dynamic<?> getDataTagFallback() throws IOException {
         return this.getDataTag(true);
      }

      public long estimateDiskSpace() {
         try {
            return Files.getFileStore(this.levelDirectory.path).getUsableSpace();
         } catch (Exception local1_3_m0c51bcc34c3a05fa) {
            return Long.MAX_VALUE;
         }
      }

      LevelStorageAccess(String arg1_m9c8bd5d024c5d6f5, Path arg2_m9c8bd5d024c5d6f5) throws IOException {
         this.levelId = arg1_m9c8bd5d024c5d6f5;
         this.levelDirectory = new LevelStorageSource.LevelDirectory(arg2_m9c8bd5d024c5d6f5);
         this.lock = DirectoryLock.create(arg2_m9c8bd5d024c5d6f5);
      }

      private void checkLock() {
         if (!this.lock.isValid()) {
            throw new IllegalStateException("Lock is no longer valid");
         }
      }

      private void modifyLevelDataWithoutDatafix(Consumer<CompoundTag> arg0_m73a50bfe4f00f346) throws IOException {
         this.checkLock();
         CompoundTag local2_1_m73a50bfe4f00f346 = LevelStorageSource.readLevelDataTagRaw(this.levelDirectory.dataFile());
         arg0_m73a50bfe4f00f346.accept(local2_1_m73a50bfe4f00f346.getCompound("Data"));
         this.saveLevelData(local2_1_m73a50bfe4f00f346);
      }

      public void renameAndDropPlayer(String arg0_m16b6507113810fd1) throws IOException {
         this.modifyLevelDataWithoutDatafix(arg1_m88b6c4320a114667 -> {
            arg1_m88b6c4320a114667.putString("LevelName", arg0_m16b6507113810fd1.trim());
            arg1_m88b6c4320a114667.remove("Player");
         });
      }

      public void safeClose() {
         try {
            this.close();
         } catch (IOException local1_3_mdaca8a24a35b2968) {
            LevelStorageSource.LOGGER.warn("Failed to unlock access to level {}", this.getLevelId(), local1_3_mdaca8a24a35b2968);
         }
      }

      public Path getDimensionPath(ResourceKey<Level> arg0_mec07ac5b7cc05a1d) {
         return DimensionType.getStorageFolder(arg0_mec07ac5b7cc05a1d, this.levelDirectory.path());
      }
   }
}
