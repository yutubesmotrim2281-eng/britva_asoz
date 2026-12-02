package sg;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.StringTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.chunk.DataLayer;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.chunk.storage.RegionFileVersion;
import net.minecraft.world.level.chunk.storage.SerializableChunkData;
import net.minecraft.world.level.levelgen.Heightmap;

final class MenuWorldResourceLoader {
   private static final String ЙП = "/britva/menuworld/";
   private static final String Йэ = "scene.json";
   private static final int еЦ = 4096;
   private static final int еъ = 8192;
   private static final int ея = 128;
   private static final long йЬ = 6000L;
   private static final String Й1 = "minecraft:air";
   private static final String ЙО = "minecraft:plains";
   private final Map<String, byte[]> regionBytesByFilename = new HashMap<>();
   private static final String SCENE_RESOURCE_PATH = "/britva/menuworld/scene.json";
   private static final String DIMENSION_PRESENT_KEY = "dimension";
   private static final String DIMENSION_KEY = "dimension";
   private static final String PLAYER_PRESENT_KEY = "player";
   private static final String PLAYER_KEY = "player";
   private static final String PLAYER_X_KEY = "x";
   private static final String PLAYER_Z_KEY = "z";
   private static final String SCENE_X_KEY = "x";
   private static final String SCENE_Y_KEY = "y";
   private static final String SCENE_Z_KEY = "z";
   private static final String YAW_PRESENT_KEY = "yaw";
   private static final String YAW_KEY = "yaw";
   private static final String PITCH_PRESENT_KEY = "pitch";
   private static final String PITCH_KEY = "pitch";
   private static final String TIME_OF_DAY_PRESENT_KEY = "timeOfDay";
   private static final String TIME_OF_DAY_KEY = "timeOfDay";
   private static final long DEFAULT_TIME_OF_DAY_TICKS = 6000L;
   private static final String SECTIONS_KEY = "sections";
   private static final String BLOCK_STATES_PRESENT_KEY = "block_states";
   private static final String BLOCK_STATES_KEY = "block_states";
   private static final String BLOCK_PALETTE_KEY = "palette";
   private static final String BIOMES_PRESENT_KEY = "biomes";
   private static final String BIOMES_KEY = "biomes";
   private static final String BIOME_PALETTE_KEY = "palette";
   private static final String FALLBACK_BIOME_ID = "minecraft:plains";
   private static final String BLOCK_NAME_KEY = "Name";
   private static final String BLOCK_PROPERTIES_PRESENT_KEY = "Properties";
   private static final String BLOCK_PROPERTIES_KEY = "Properties";
   private static final String FALLBACK_BLOCK_NAME_KEY = "Name";
   private static final String FALLBACK_BLOCK_ID = "minecraft:air";
   private static final String INVALID_BLOCK_PROPERTIES_KEY = "Properties";

   private static void sanitizeBlockPaletteEntry(CompoundTag paletteEntry) {
      ResourceLocation blockId = ResourceLocation.tryParse(paletteEntry.getString(BLOCK_NAME_KEY));
      if (blockId == null || !BuiltInRegistries.BLOCK.containsKey(blockId)) {
         paletteEntry.putString(FALLBACK_BLOCK_NAME_KEY, FALLBACK_BLOCK_ID);
         paletteEntry.remove(INVALID_BLOCK_PROPERTIES_KEY);
      } else if (paletteEntry.contains(BLOCK_PROPERTIES_PRESENT_KEY, 10)) {
         Block block = BuiltInRegistries.BLOCK.getValue(blockId);
         CompoundTag properties = paletteEntry.getCompound(BLOCK_PROPERTIES_KEY);

         for (String propertyName : List.copyOf(properties.getAllKeys())) {
            Property<?> property = block.getStateDefinition().getProperty(propertyName);
            if (property == null
               || property.getValue(properties.getString(propertyName)).isEmpty()) {
               properties.remove(propertyName);
            }
         }
      }
   }

   private CompoundTag readChunkTag(ChunkPos chunkPos) throws IOException {
      byte[] regionBytes = this.getCachedRegionBytes("r." + chunkPos.getRegionX() + "." + chunkPos.getRegionZ() + ".mca");
      if (regionBytes != null && regionBytes.length >= 8192) {
         ByteBuffer regionBuffer = ByteBuffer.wrap(regionBytes);
         int locationEntry = regionBuffer.getInt(((chunkPos.x & 31) + (chunkPos.z & 31) * 32) * 4);
         int sectorOffset = locationEntry >>> 8;
         int sectorCount = locationEntry & 0xFF;
         int byteOffset = sectorOffset * 4096;
         if (sectorOffset >= 2 && sectorCount != 0 && byteOffset + 5 <= regionBytes.length) {
            int recordLength = regionBuffer.getInt(byteOffset);
            int compressionId = regionBytes[byteOffset + 4] & 255;
            if (recordLength > 1) {
               InputStream compressedInput = null;
               if ((compressionId & 128) != 0) {
                  byte[] externalChunkBytes = readRegionResource("c." + chunkPos.x + "." + chunkPos.z + ".mcc");
                  if (externalChunkBytes != null) {
                     compressedInput = new ByteArrayInputStream(externalChunkBytes);
                  }

                  compressionId &= -129;
               } else if (byteOffset + 4 + recordLength <= regionBytes.length) {
                  compressedInput = new ByteArrayInputStream(
                     regionBytes, byteOffset + 5, recordLength - 1
                  );
               }

               RegionFileVersion compressionVersion = RegionFileVersion.fromId(compressionId);
               if (compressedInput != null && compressionVersion != null) {
                  try (DataInputStream chunkInput = new DataInputStream(compressionVersion.wrap(compressedInput))) {
                     return NbtIo.read(chunkInput, NbtAccounter.unlimitedHeap());
                  }
               }
            }
         }
      }

      return null;
   }

   private byte[] getCachedRegionBytes(String regionFilename) throws IOException {
      if (this.regionBytesByFilename.containsKey(regionFilename)) {
         return this.regionBytesByFilename.get(regionFilename);
      }

      byte[] regionBytes = readRegionResource(regionFilename);
      this.regionBytesByFilename.put(regionFilename, regionBytes);
      return regionBytes;
   }

   sg.MenuWorldResourceLoader.LoadedChunk loadChunk(ClientLevel level, ChunkPos chunkPos) throws IOException {
      CompoundTag chunkTag = this.readChunkTag(chunkPos);
      if (chunkTag == null) {
         return null;
      }

      sanitizeChunkPalettes(level.registryAccess(), chunkTag);
      SerializableChunkData chunkData = SerializableChunkData.parse(
         level, level.registryAccess(), chunkTag
      );
      if (chunkData != null && chunkData.chunkStatus().isOrAfter(ChunkStatus.FULL)) {
         LevelChunk chunk = new LevelChunk(level, chunkPos);
         LevelChunkSection[] sections = chunk.getSections();
         List<sg.MenuWorldResourceLoader.LightSection> lightSections = new ArrayList<>();

         for (SerializableChunkData.SectionData sectionData : chunkData.sectionData()) {
            int sectionIndex = level.getSectionIndexFromSectionY(sectionData.y());
            if (sectionData.chunkSection() != null
               && sectionIndex >= 0
               && sectionIndex < sections.length) {
               sections[sectionIndex] = sectionData.chunkSection();
            }

            if (sectionData.skyLight() != null || sectionData.blockLight() != null) {
               lightSections.add(
                  new sg.MenuWorldResourceLoader.LightSection(
                     sectionData.y(), sectionData.skyLight(), sectionData.blockLight()
                  )
               );
            }
         }

         chunkData.heightmaps().forEach(chunk::setHeightmap);
         EnumSet<Heightmap.Types> missingHeightmaps = EnumSet.of(
            Heightmap.Types.WORLD_SURFACE, Heightmap.Types.MOTION_BLOCKING, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Heightmap.Types.OCEAN_FLOOR
         );
         missingHeightmaps.removeAll(chunkData.heightmaps().keySet());
         if (!missingHeightmaps.isEmpty()) {
            Heightmap.primeHeightmaps(chunk, missingHeightmaps);
         }

         for (CompoundTag blockEntityTag : chunkData.blockEntities()) {
            BlockPos blockEntityPos = BlockEntity.getPosFromTag(blockEntityTag);
            BlockState blockState = chunk.getBlockState(blockEntityPos);
            if (blockState.hasBlockEntity()) {
               BlockEntity blockEntity = BlockEntity.loadStatic(
                  blockEntityPos, blockState, blockEntityTag, level.registryAccess()
               );
               if (blockEntity != null) {
                  chunk.setBlockEntity(blockEntity);
               }
            }
         }

         return new sg.MenuWorldResourceLoader.LoadedChunk(chunk, chunkData.lightCorrect() ? lightSections : null);
      } else {
         return null;
      }
   }

   private static byte[] readRegionResource(String resourceFilename) throws IOException {
      try (InputStream regionStream = sg.MenuWorldResourceLoader.class.getResourceAsStream("/britva/menuworld/region/" + resourceFilename)) {
         return regionStream == null ? null : regionStream.readAllBytes();
      }
   }

   private static void sanitizeChunkPalettes(RegistryAccess registries, CompoundTag chunkTag) {
      Registry<Biome> biomes = registries.lookupOrThrow(Registries.BIOME);
      ListTag sections = chunkTag.getList(SECTIONS_KEY, 10);

      for (int sectionIndex = 0; sectionIndex < sections.size(); sectionIndex++) {
         CompoundTag sectionTag = sections.getCompound(sectionIndex);
         if (sectionTag.contains(BLOCK_STATES_PRESENT_KEY, 10)) {
            ListTag blockPalette = sectionTag.getCompound(BLOCK_STATES_KEY).getList(BLOCK_PALETTE_KEY, 10);

            for (int blockPaletteIndex = 0; blockPaletteIndex < blockPalette.size(); blockPaletteIndex++) {
               sanitizeBlockPaletteEntry(blockPalette.getCompound(blockPaletteIndex));
            }
         }

         if (sectionTag.contains(BIOMES_PRESENT_KEY, 10)) {
            ListTag biomePalette = sectionTag.getCompound(BIOMES_KEY).getList(BIOME_PALETTE_KEY, 8);

            for (int biomePaletteIndex = 0; biomePaletteIndex < biomePalette.size(); biomePaletteIndex++) {
               ResourceLocation biomeId = ResourceLocation.tryParse(biomePalette.getString(biomePaletteIndex));
               if (biomeId == null || !biomes.containsKey(biomeId)) {
                  biomePalette.set(biomePaletteIndex, StringTag.valueOf(FALLBACK_BIOME_ID));
               }
            }
         }
      }
   }

   static sg.MenuWorldSceneParameters loadSceneParameters() {
      try (InputStream metadataStream = sg.MenuWorldResourceLoader.class.getResourceAsStream(SCENE_RESOURCE_PATH)) {
         if (metadataStream == null) {
            return null;
         }

         JsonObject sceneMetadata = JsonParser.parseReader(new InputStreamReader(metadataStream, StandardCharsets.UTF_8))
            .getAsJsonObject();
         String dimensionId = sceneMetadata.has(DIMENSION_PRESENT_KEY)
            ? sceneMetadata.get(DIMENSION_KEY).getAsString()
            : Level.OVERWORLD.location().toString();
         if (!Level.OVERWORLD.location().equals(ResourceLocation.tryParse(dimensionId))) {
            return null;
         }

         sg.MenuWorldSceneParameters.PlayerSpot playerSpot = null;
         if (sceneMetadata.has(PLAYER_PRESENT_KEY)) {
            JsonObject playerMetadata = sceneMetadata.getAsJsonObject(PLAYER_KEY);
            playerSpot = new sg.MenuWorldSceneParameters.PlayerSpot(
               playerMetadata.get(PLAYER_X_KEY).getAsDouble(), playerMetadata.get(PLAYER_Z_KEY).getAsDouble()
            );
         }

         return new sg.MenuWorldSceneParameters(
            sceneMetadata.get(SCENE_X_KEY).getAsDouble(),
            sceneMetadata.get(SCENE_Y_KEY).getAsDouble(),
            sceneMetadata.get(SCENE_Z_KEY).getAsDouble(),
            sceneMetadata.has(YAW_PRESENT_KEY) ? sceneMetadata.get(YAW_KEY).getAsFloat() : 0.0F,
            sceneMetadata.has(PITCH_PRESENT_KEY) ? sceneMetadata.get(PITCH_KEY).getAsFloat() : 0.0F,
            sceneMetadata.has(TIME_OF_DAY_PRESENT_KEY) ? sceneMetadata.get(TIME_OF_DAY_KEY).getAsLong() : DEFAULT_TIME_OF_DAY_TICKS,
            playerSpot
         );
      } catch (IOException | RuntimeException metadataFailure) {
         return null;
      }
   }

   record LightSection(int y, DataLayer sky, DataLayer block) {
   }

   record LoadedChunk(LevelChunk chunk, List<sg.MenuWorldResourceLoader.LightSection> light) {
   }
}
