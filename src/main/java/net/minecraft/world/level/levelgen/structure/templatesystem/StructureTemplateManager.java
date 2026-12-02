package net.minecraft.world.level.levelgen.structure.templatesystem;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Maps;
import com.google.common.collect.ImmutableList.Builder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.datafixers.DataFixer;
import com.mojang.logging.LogUtils;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Stream;
import net.minecraft.FileUtil;
import net.minecraft.SharedConstants;
import net.minecraft.core.HolderGetter;
import net.minecraft.gametest.framework.StructureUtils;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.FastBufferedInputStream;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.level.storage.LevelStorageSource;
import org.apache.commons.io.IOUtils;
import org.slf4j.Logger;
import net.minecraft.ResourceLocationException;

public class StructureTemplateManager {
   private static final Logger LOGGER = LogUtils.getLogger();
   public static final String STRUCTURE_RESOURCE_DIRECTORY_NAME = "structure";
   private static final String STRUCTURE_GENERATED_DIRECTORY_NAME = "structures";
   private static final String STRUCTURE_FILE_EXTENSION = ".nbt";
   private static final String STRUCTURE_TEXT_FILE_EXTENSION = ".snbt";
   private final Map<ResourceLocation, Optional<StructureTemplate>> structureRepository = Maps.newConcurrentMap();
   private final DataFixer fixerUpper;
   private ResourceManager resourceManager;
   private final Path generatedDir;
   private final List<StructureTemplateManager.Source> sources;
   private final HolderGetter<Block> blockLookup;
   private static final FileToIdConverter RESOURCE_LISTER = new FileToIdConverter("structure", ".nbt");

   private Optional<StructureTemplate> tryLoad(ResourceLocation arg0_m7b119c6e597b8fc5) {
      for (StructureTemplateManager.Source local3_2_m7b119c6e597b8fc5 : this.sources) {
         try {
            Optional<StructureTemplate> local4_3_m7b119c6e597b8fc5 = local3_2_m7b119c6e597b8fc5.loader().apply(arg0_m7b119c6e597b8fc5);
            if (local4_3_m7b119c6e597b8fc5.isPresent()) {
               return local4_3_m7b119c6e597b8fc5;
            }
         } catch (Exception var5) {
         }
      }

      return Optional.empty();
   }

   private Stream<ResourceLocation> listTestStructures() {
      Path local1_1_m7f52428a2cfff51e = Paths.get(StructureUtils.testStructuresDir);
      if (!Files.isDirectory(local1_1_m7f52428a2cfff51e)) {
         return Stream.empty();
      }

      List<ResourceLocation> local2_3_m7f52428a2cfff51e = new ArrayList<>();
      this.listFolderContents(local1_1_m7f52428a2cfff51e, "minecraft", ".snbt", local2_3_m7f52428a2cfff51e::add);
      return local2_3_m7f52428a2cfff51e.stream();
   }

   private Optional<StructureTemplate> load(StructureTemplateManager.InputStreamOpener arg0_m3016c589a261d967, Consumer<Throwable> arg1_m3016c589a261d967) {
      try (
         InputStream local4_1_m3016c589a261d967 = arg0_m3016c589a261d967.open();
         InputStream local5_2_m3016c589a261d967 = new FastBufferedInputStream(local4_1_m3016c589a261d967);
      ) {
         return Optional.of(this.readStructure(local5_2_m3016c589a261d967));
      } catch (FileNotFoundException local3_18_m3016c589a261d967) {
         return Optional.empty();
      } catch (Throwable local3_20_m3016c589a261d967) {
         arg1_m3016c589a261d967.accept(local3_20_m3016c589a261d967);
         return Optional.empty();
      }
   }

   public Stream<ResourceLocation> listTemplates() {
      return this.sources.stream().flatMap(arg0_m1c194efadd338656 -> arg0_m1c194efadd338656.lister().get()).distinct();
   }

   public StructureTemplate getOrCreate(ResourceLocation arg0_m89bc33441c826157) {
      Optional<StructureTemplate> local2_1_m89bc33441c826157 = this.get(arg0_m89bc33441c826157);
      if (local2_1_m89bc33441c826157.isPresent()) {
         return local2_1_m89bc33441c826157.get();
      }

      StructureTemplate local3_3_m89bc33441c826157 = new StructureTemplate();
      this.structureRepository.put(arg0_m89bc33441c826157, Optional.of(local3_3_m89bc33441c826157));
      return local3_3_m89bc33441c826157;
   }

   public StructureTemplateManager(
      ResourceManager arg0_m3d349593e3b404da,
      LevelStorageSource.LevelStorageAccess arg1_m3d349593e3b404da,
      DataFixer arg2_m3d349593e3b404da,
      HolderGetter<Block> arg3_m3d349593e3b404da
   ) {
      this.resourceManager = arg0_m3d349593e3b404da;
      this.fixerUpper = arg2_m3d349593e3b404da;
      this.generatedDir = arg1_m3d349593e3b404da.getLevelPath(LevelResource.GENERATED_DIR).normalize();
      this.blockLookup = arg3_m3d349593e3b404da;
      Builder<StructureTemplateManager.Source> local5_1_m3d349593e3b404da = ImmutableList.builder();
      local5_1_m3d349593e3b404da.add(new StructureTemplateManager.Source(this::loadFromGenerated, this::listGenerated));
      if (SharedConstants.IS_RUNNING_IN_IDE) {
         local5_1_m3d349593e3b404da.add(new StructureTemplateManager.Source(this::loadFromTestStructures, this::listTestStructures));
      }

      local5_1_m3d349593e3b404da.add(new StructureTemplateManager.Source(this::loadFromResource, this::listResources));
      this.sources = local5_1_m3d349593e3b404da.build();
   }

   private Optional<StructureTemplate> loadFromTestStructures(ResourceLocation arg0_m40ebdc7d2840bcb2) {
      return this.loadFromSnbt(arg0_m40ebdc7d2840bcb2, Paths.get(StructureUtils.testStructuresDir));
   }

   private Optional<StructureTemplate> loadFromSnbt(ResourceLocation arg0_m7a21870bb4b65fa9, Path arg1_m7a21870bb4b65fa9) {
      if (!Files.isDirectory(arg1_m7a21870bb4b65fa9)) {
         return Optional.empty();
      }

      Path local3_2_m7a21870bb4b65fa9 = FileUtil.createPathToResource(arg1_m7a21870bb4b65fa9, arg0_m7a21870bb4b65fa9.getPath(), ".snbt");

      try (BufferedReader local5_3_m7a21870bb4b65fa9 = Files.newBufferedReader(local3_2_m7a21870bb4b65fa9)) {
         String local6_4_m7a21870bb4b65fa9 = IOUtils.toString(local5_3_m7a21870bb4b65fa9);
         return Optional.of(this.readStructure(NbtUtils.snbtToStructure(local6_4_m7a21870bb4b65fa9)));
      } catch (NoSuchFileException local4_14_m7a21870bb4b65fa9) {
         return Optional.empty();
      } catch (CommandSyntaxException | IOException local4_16_m7a21870bb4b65fa9) {
         LOGGER.error("Couldn't load structure from {}", local3_2_m7a21870bb4b65fa9, local4_16_m7a21870bb4b65fa9);
         return Optional.empty();
      }
   }

   private StructureTemplate readStructure(InputStream arg0_m35dc13b2539513bf) throws IOException {
      CompoundTag local2_1_m35dc13b2539513bf = NbtIo.readCompressed(arg0_m35dc13b2539513bf, NbtAccounter.unlimitedHeap());
      return this.readStructure(local2_1_m35dc13b2539513bf);
   }

   public boolean save(ResourceLocation arg0_m19846782e99abd1f) {
      Optional<StructureTemplate> local2_1_m19846782e99abd1f = this.structureRepository.get(arg0_m19846782e99abd1f);
      if (local2_1_m19846782e99abd1f.isEmpty()) {
         return false;
      }

      StructureTemplate local3_3_m19846782e99abd1f = local2_1_m19846782e99abd1f.get();
      Path local4_4_m19846782e99abd1f = this.createAndValidatePathToGeneratedStructure(arg0_m19846782e99abd1f, ".nbt");
      Path local5_5_m19846782e99abd1f = local4_4_m19846782e99abd1f.getParent();
      if (local5_5_m19846782e99abd1f == null) {
         return false;
      }

      try {
         Files.createDirectories(Files.exists(local5_5_m19846782e99abd1f) ? local5_5_m19846782e99abd1f.toRealPath() : local5_5_m19846782e99abd1f);
      } catch (IOException local6_11_m19846782e99abd1f) {
         LOGGER.error("Failed to create parent directory: {}", local5_5_m19846782e99abd1f);
         return false;
      }

      CompoundTag local6_13_m19846782e99abd1f = local3_3_m19846782e99abd1f.save(new CompoundTag());

      try (OutputStream local7_14_m19846782e99abd1f = new FileOutputStream(local4_4_m19846782e99abd1f.toFile())) {
         NbtIo.writeCompressed(local6_13_m19846782e99abd1f, local7_14_m19846782e99abd1f);
         return true;
      } catch (Throwable local7_24_m19846782e99abd1f) {
         return false;
      }
   }

   private Optional<StructureTemplate> loadFromResource(ResourceLocation arg0_m01a3aec3e50b9506) {
      ResourceLocation local2_1_m01a3aec3e50b9506 = RESOURCE_LISTER.idToFile(arg0_m01a3aec3e50b9506);
      return this.load(
         () -> this.resourceManager.open(local2_1_m01a3aec3e50b9506),
         arg1_m120aadb4919e92f5 -> LOGGER.error("Couldn't load structure {}", arg0_m01a3aec3e50b9506, arg1_m120aadb4919e92f5)
      );
   }

   public StructureTemplate readStructure(CompoundTag arg0_m376efad7863fb8f5) {
      StructureTemplate local2_1_m376efad7863fb8f5 = new StructureTemplate();
      int local3_2_m376efad7863fb8f5 = NbtUtils.getDataVersion(arg0_m376efad7863fb8f5, 500);
      local2_1_m376efad7863fb8f5.load(
         this.blockLookup, DataFixTypes.STRUCTURE.updateToCurrentVersion(this.fixerUpper, arg0_m376efad7863fb8f5, local3_2_m376efad7863fb8f5)
      );
      return local2_1_m376efad7863fb8f5;
   }

   private void listFolderContents(
      Path arg0_m9d22ad3d95614d47, String arg1_m9d22ad3d95614d47, String arg2_m9d22ad3d95614d47, Consumer<ResourceLocation> arg3_m9d22ad3d95614d47
   ) {
      int local5_1_m9d22ad3d95614d47 = arg2_m9d22ad3d95614d47.length();
      Function<String, String> local6_2_m9d22ad3d95614d47 = arg1_m8519e9f899449f30 -> arg1_m8519e9f899449f30.substring(
         0, arg1_m8519e9f899449f30.length() - local5_1_m9d22ad3d95614d47
      );

      try (Stream<Path> local7_3_m9d22ad3d95614d47 = Files.find(
            arg0_m9d22ad3d95614d47,
            Integer.MAX_VALUE,
            (arg1_ma6bdeccc2b08158d, arg2_ma6bdeccc2b08158d) -> arg2_ma6bdeccc2b08158d.isRegularFile()
               && arg1_ma6bdeccc2b08158d.toString().endsWith(arg2_m9d22ad3d95614d47)
         )) {
         local7_3_m9d22ad3d95614d47.forEach(
            arg4_mc805abe4a93b00cd -> {
               try {
                  arg3_m9d22ad3d95614d47.accept(
                     ResourceLocation.fromNamespaceAndPath(
                        arg1_m9d22ad3d95614d47, local6_2_m9d22ad3d95614d47.apply(this.relativize(arg0_m9d22ad3d95614d47, arg4_mc805abe4a93b00cd))
                     )
                  );
               } catch (net.minecraft.ResourceLocationException local6_3_mc805abe4a93b00cd) {
                  LOGGER.error("Invalid location while listing folder {} contents", arg0_m9d22ad3d95614d47, local6_3_mc805abe4a93b00cd);
               }
            }
         );
      } catch (IOException local7_12_m9d22ad3d95614d47) {
         LOGGER.error("Failed to list folder {} contents", arg0_m9d22ad3d95614d47, local7_12_m9d22ad3d95614d47);
      }
   }

   public Path createAndValidatePathToGeneratedStructure(ResourceLocation arg0_m5de867c715b84376, String arg1_m5de867c715b84376) {
      if (arg0_m5de867c715b84376.getPath().contains("//")) {
         throw new net.minecraft.ResourceLocationException("Invalid resource path: " + arg0_m5de867c715b84376);
      }

      try {
         Path local3_2_m5de867c715b84376 = this.generatedDir.resolve(arg0_m5de867c715b84376.getNamespace());
         Path local4_3_m5de867c715b84376 = local3_2_m5de867c715b84376.resolve("structures");
         Path local5_4_m5de867c715b84376 = FileUtil.createPathToResource(local4_3_m5de867c715b84376, arg0_m5de867c715b84376.getPath(), arg1_m5de867c715b84376);
         if (local5_4_m5de867c715b84376.startsWith(this.generatedDir)
            && FileUtil.isPathNormalized(local5_4_m5de867c715b84376)
            && FileUtil.isPathPortable(local5_4_m5de867c715b84376)) {
            return local5_4_m5de867c715b84376;
         } else {
            throw new net.minecraft.ResourceLocationException("Invalid resource path: " + local5_4_m5de867c715b84376);
         }
      } catch (InvalidPathException local3_8_m5de867c715b84376) {
         throw new net.minecraft.ResourceLocationException("Invalid resource path: " + arg0_m5de867c715b84376, local3_8_m5de867c715b84376);
      }
   }

   private Optional<StructureTemplate> loadFromGenerated(ResourceLocation arg0_m750a4464806ffdd2) {
      if (!Files.isDirectory(this.generatedDir)) {
         return Optional.empty();
      }

      Path local2_2_m750a4464806ffdd2 = this.createAndValidatePathToGeneratedStructure(arg0_m750a4464806ffdd2, ".nbt");
      return this.load(
         () -> new FileInputStream(local2_2_m750a4464806ffdd2.toFile()),
         arg1_m5c8a5be55c3dcc28 -> LOGGER.error("Couldn't load structure from {}", local2_2_m750a4464806ffdd2, arg1_m5c8a5be55c3dcc28)
      );
   }

   private String relativize(Path arg0_m8659d6482cc9335b, Path arg1_m8659d6482cc9335b) {
      return arg0_m8659d6482cc9335b.relativize(arg1_m8659d6482cc9335b).toString().replace(File.separator, "/");
   }

   public void onResourceManagerReload(ResourceManager arg0_m9ca951d82ed4f9b3) {
      this.resourceManager = arg0_m9ca951d82ed4f9b3;
      this.structureRepository.clear();
   }

   private Stream<ResourceLocation> listGenerated() {
      if (!Files.isDirectory(this.generatedDir)) {
         return Stream.empty();
      }

      try {
         List<ResourceLocation> local1_2_m7d17b54ecdf8260d = new ArrayList<>();

         try (DirectoryStream<Path> local2_3_m7d17b54ecdf8260d = Files.newDirectoryStream(
               this.generatedDir, arg0_m65caa74b33720e3b -> Files.isDirectory(arg0_m65caa74b33720e3b)
            )) {
            for (Path local4_5_m7d17b54ecdf8260d : local2_3_m7d17b54ecdf8260d) {
               String local5_6_m7d17b54ecdf8260d = local4_5_m7d17b54ecdf8260d.getFileName().toString();
               Path local6_7_m7d17b54ecdf8260d = local4_5_m7d17b54ecdf8260d.resolve("structures");
               this.listFolderContents(local6_7_m7d17b54ecdf8260d, local5_6_m7d17b54ecdf8260d, ".nbt", local1_2_m7d17b54ecdf8260d::add);
            }
         }

         return local1_2_m7d17b54ecdf8260d.stream();
      } catch (IOException local1_18_m7d17b54ecdf8260d) {
         return Stream.empty();
      }
   }

   private Stream<ResourceLocation> listResources() {
      return RESOURCE_LISTER.listMatchingResources(this.resourceManager).keySet().stream().map(RESOURCE_LISTER::fileToId);
   }

   public void remove(ResourceLocation arg0_m96aa184048b9fdec) {
      this.structureRepository.remove(arg0_m96aa184048b9fdec);
   }

   public Optional<StructureTemplate> get(ResourceLocation arg0_mabe81244653bd9b2) {
      return this.structureRepository.computeIfAbsent(arg0_mabe81244653bd9b2, this::tryLoad);
   }

   @FunctionalInterface
   interface InputStreamOpener {
      InputStream open() throws IOException;
   }

   record Source(Function<ResourceLocation, Optional<StructureTemplate>> loader, Supplier<Stream<ResourceLocation>> lister) {
   }
}
