package net.minecraft.world.level.chunk.storage;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.shorts.ShortArrayList;
import it.unimi.dsi.fastutil.shorts.ShortList;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Map.Entry;
import javax.annotation.Nullable;
import net.minecraft.Optionull;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.LongArrayTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.ShortTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.CarvingMask;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkSource;
import net.minecraft.world.level.chunk.DataLayer;
import net.minecraft.world.level.chunk.ImposterProtoChunk;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.chunk.PalettedContainerRO;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.chunk.UpgradeData;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.chunk.status.ChunkType;
import net.minecraft.world.level.levelgen.BelowZeroRetrogen;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.blending.BlendingData;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.ticks.LevelChunkTicks;
import net.minecraft.world.ticks.ProtoChunkTicks;
import net.minecraft.world.ticks.SavedTick;
import org.slf4j.Logger;
import net.minecraft.nbt.NbtException;

public record SerializableChunkData(
   Registry<Biome> biomeRegistry,
   ChunkPos chunkPos,
   int minSectionY,
   long lastUpdateTime,
   long inhabitedTime,
   ChunkStatus chunkStatus,
   @Nullable BlendingData.Packed blendingData,
   @Nullable BelowZeroRetrogen belowZeroRetrogen,
   UpgradeData upgradeData,
   @Nullable long[] carvingMask,
   Map<Heightmap.Types, long[]> heightmaps,
   ChunkAccess.PackedTicks packedTicks,
   ShortList[] postProcessingSections,
   boolean lightCorrect,
   List<SerializableChunkData.SectionData> sectionData,
   List<CompoundTag> entities,
   List<CompoundTag> blockEntities,
   CompoundTag structureData
) {
   private static final Codec<PalettedContainer<BlockState>> BLOCK_STATE_CODEC = PalettedContainer.codecRW(
      Block.BLOCK_STATE_REGISTRY, BlockState.CODEC, PalettedContainer.Strategy.SECTION_STATES, Blocks.AIR.defaultBlockState()
   );
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final String TAG_UPGRADE_DATA = "UpgradeData";
   private static final String BLOCK_TICKS_TAG = "block_ticks";
   private static final String FLUID_TICKS_TAG = "fluid_ticks";
   public static final String X_POS_TAG = "xPos";
   public static final String Z_POS_TAG = "zPos";
   public static final String HEIGHTMAPS_TAG = "Heightmaps";
   public static final String IS_LIGHT_ON_TAG = "isLightOn";
   public static final String SECTIONS_TAG = "sections";
   public static final String BLOCK_LIGHT_TAG = "BlockLight";
   public static final String SKY_LIGHT_TAG = "SkyLight";

   public CompoundTag write() {
      CompoundTag local1_1_m7a00ac382cf35c2c = NbtUtils.addCurrentDataVersion(new CompoundTag());
      local1_1_m7a00ac382cf35c2c.putInt("xPos", this.chunkPos.x);
      local1_1_m7a00ac382cf35c2c.putInt("yPos", this.minSectionY);
      local1_1_m7a00ac382cf35c2c.putInt("zPos", this.chunkPos.z);
      local1_1_m7a00ac382cf35c2c.putLong("LastUpdate", this.lastUpdateTime);
      local1_1_m7a00ac382cf35c2c.putLong("InhabitedTime", this.inhabitedTime);
      local1_1_m7a00ac382cf35c2c.putString("Status", BuiltInRegistries.CHUNK_STATUS.getKey(this.chunkStatus).toString());
      if (this.blendingData != null) {
         BlendingData.Packed.CODEC
            .encodeStart(NbtOps.INSTANCE, this.blendingData)
            .resultOrPartial(LOGGER::error)
            .ifPresent(arg1_m965f99a639e6c397 -> local1_1_m7a00ac382cf35c2c.put("blending_data", arg1_m965f99a639e6c397));
      }

      if (this.belowZeroRetrogen != null) {
         BelowZeroRetrogen.CODEC
            .encodeStart(NbtOps.INSTANCE, this.belowZeroRetrogen)
            .resultOrPartial(LOGGER::error)
            .ifPresent(arg1_mbea53c578548c21a -> local1_1_m7a00ac382cf35c2c.put("below_zero_retrogen", arg1_mbea53c578548c21a));
      }

      if (!this.upgradeData.isEmpty()) {
         local1_1_m7a00ac382cf35c2c.put("UpgradeData", this.upgradeData.write());
      }

      ListTag local2_5_m7a00ac382cf35c2c = new ListTag();
      Codec<PalettedContainerRO<Holder<Biome>>> local3_6_m7a00ac382cf35c2c = makeBiomeCodec(this.biomeRegistry);

      for (SerializableChunkData.SectionData local5_8_m7a00ac382cf35c2c : this.sectionData) {
         CompoundTag local6_9_m7a00ac382cf35c2c = new CompoundTag();
         LevelChunkSection local7_10_m7a00ac382cf35c2c = local5_8_m7a00ac382cf35c2c.chunkSection;
         if (local7_10_m7a00ac382cf35c2c != null) {
            local6_9_m7a00ac382cf35c2c.put("block_states", BLOCK_STATE_CODEC.encodeStart(NbtOps.INSTANCE, local7_10_m7a00ac382cf35c2c.getStates()).getOrThrow());
            local6_9_m7a00ac382cf35c2c.put(
               "biomes", local3_6_m7a00ac382cf35c2c.encodeStart(NbtOps.INSTANCE, local7_10_m7a00ac382cf35c2c.getBiomes()).getOrThrow()
            );
         }

         if (local5_8_m7a00ac382cf35c2c.blockLight != null) {
            local6_9_m7a00ac382cf35c2c.putByteArray("BlockLight", local5_8_m7a00ac382cf35c2c.blockLight.getData());
         }

         if (local5_8_m7a00ac382cf35c2c.skyLight != null) {
            local6_9_m7a00ac382cf35c2c.putByteArray("SkyLight", local5_8_m7a00ac382cf35c2c.skyLight.getData());
         }

         if (!local6_9_m7a00ac382cf35c2c.isEmpty()) {
            local6_9_m7a00ac382cf35c2c.putByte("Y", (byte)local5_8_m7a00ac382cf35c2c.y);
            local2_5_m7a00ac382cf35c2c.add(local6_9_m7a00ac382cf35c2c);
         }
      }

      local1_1_m7a00ac382cf35c2c.put("sections", local2_5_m7a00ac382cf35c2c);
      if (this.lightCorrect) {
         local1_1_m7a00ac382cf35c2c.putBoolean("isLightOn", true);
      }

      ListTag local4_17_m7a00ac382cf35c2c = new ListTag();
      local4_17_m7a00ac382cf35c2c.addAll(this.blockEntities);
      local1_1_m7a00ac382cf35c2c.put("block_entities", local4_17_m7a00ac382cf35c2c);
      if (this.chunkStatus.getChunkType() == ChunkType.PROTOCHUNK) {
         ListTag local5_18_m7a00ac382cf35c2c = new ListTag();
         local5_18_m7a00ac382cf35c2c.addAll(this.entities);
         local1_1_m7a00ac382cf35c2c.put("entities", local5_18_m7a00ac382cf35c2c);
         if (this.carvingMask != null) {
            local1_1_m7a00ac382cf35c2c.putLongArray("carving_mask", this.carvingMask);
         }
      }

      saveTicks(local1_1_m7a00ac382cf35c2c, this.packedTicks);
      local1_1_m7a00ac382cf35c2c.put("PostProcessing", packOffsets(this.postProcessingSections));
      CompoundTag local5_20_m7a00ac382cf35c2c = new CompoundTag();
      this.heightmaps
         .forEach(
            (arg1_m9b7c795d067760a9, arg2_m9b7c795d067760a9) -> local5_20_m7a00ac382cf35c2c.put(
               arg1_m9b7c795d067760a9.getSerializationKey(), new LongArrayTag(arg2_m9b7c795d067760a9)
            )
         );
      local1_1_m7a00ac382cf35c2c.put("Heightmaps", local5_20_m7a00ac382cf35c2c);
      local1_1_m7a00ac382cf35c2c.put("structures", this.structureData);
      return local1_1_m7a00ac382cf35c2c;
   }

   private static Map<Structure, LongSet> unpackStructureReferences(
      RegistryAccess arg0_m4c3a1a9d6878bfd6, ChunkPos arg1_m4c3a1a9d6878bfd6, CompoundTag arg2_m4c3a1a9d6878bfd6
   ) {
      Map<Structure, LongSet> local3_1_m4c3a1a9d6878bfd6 = Maps.newHashMap();
      Registry<Structure> local4_2_m4c3a1a9d6878bfd6 = arg0_m4c3a1a9d6878bfd6.lookupOrThrow(Registries.STRUCTURE);
      CompoundTag local5_3_m4c3a1a9d6878bfd6 = arg2_m4c3a1a9d6878bfd6.getCompound("References");

      for (String local7_5_m4c3a1a9d6878bfd6 : local5_3_m4c3a1a9d6878bfd6.getAllKeys()) {
         ResourceLocation local8_6_m4c3a1a9d6878bfd6 = ResourceLocation.tryParse(local7_5_m4c3a1a9d6878bfd6);
         Structure local9_7_m4c3a1a9d6878bfd6 = local4_2_m4c3a1a9d6878bfd6.getValue(local8_6_m4c3a1a9d6878bfd6);
         if (local9_7_m4c3a1a9d6878bfd6 == null) {
            LOGGER.warn("Found reference to unknown structure '{}' in chunk {}, discarding", local8_6_m4c3a1a9d6878bfd6, arg1_m4c3a1a9d6878bfd6);
         } else {
            long[] local10_9_m4c3a1a9d6878bfd6 = local5_3_m4c3a1a9d6878bfd6.getLongArray(local7_5_m4c3a1a9d6878bfd6);
            if (local10_9_m4c3a1a9d6878bfd6.length != 0) {
               local3_1_m4c3a1a9d6878bfd6.put(
                  local9_7_m4c3a1a9d6878bfd6,
                  new LongOpenHashSet(
                     Arrays.stream(local10_9_m4c3a1a9d6878bfd6)
                        .filter(
                           arg2_maf82d1475cab3b2f -> {
                              ChunkPos local4_1_maf82d1475cab3b2f = new ChunkPos(arg2_maf82d1475cab3b2f);
                              if (local4_1_maf82d1475cab3b2f.getChessboardDistance(arg1_m4c3a1a9d6878bfd6) > 8) {
                                 LOGGER.warn(
                                    "Found invalid structure reference [ {} @ {} ] for chunk {}.",
                                    local8_6_m4c3a1a9d6878bfd6,
                                    local4_1_maf82d1475cab3b2f,
                                    arg1_m4c3a1a9d6878bfd6
                                 );
                                 return false;
                              } else {
                                 return true;
                              }
                           }
                        )
                        .toArray()
                  )
               );
            }
         }
      }

      return local3_1_m4c3a1a9d6878bfd6;
   }

   private static void saveTicks(CompoundTag arg0_m357f0f1eb0ed8a3d, ChunkAccess.PackedTicks arg1_m357f0f1eb0ed8a3d) {
      ListTag local2_1_m357f0f1eb0ed8a3d = new ListTag();

      for (SavedTick<Block> local4_3_m357f0f1eb0ed8a3d : arg1_m357f0f1eb0ed8a3d.blocks()) {
         local2_1_m357f0f1eb0ed8a3d.add(
            local4_3_m357f0f1eb0ed8a3d.save(arg0_mbfdb5103e187be80 -> BuiltInRegistries.BLOCK.getKey(arg0_mbfdb5103e187be80).toString())
         );
      }

      arg0_m357f0f1eb0ed8a3d.put("block_ticks", local2_1_m357f0f1eb0ed8a3d);
      ListTag local3_6_m357f0f1eb0ed8a3d = new ListTag();

      for (SavedTick<Fluid> local5_8_m357f0f1eb0ed8a3d : arg1_m357f0f1eb0ed8a3d.fluids()) {
         local3_6_m357f0f1eb0ed8a3d.add(
            local5_8_m357f0f1eb0ed8a3d.save(arg0_mc226090213be8222 -> BuiltInRegistries.FLUID.getKey(arg0_mc226090213be8222).toString())
         );
      }

      arg0_m357f0f1eb0ed8a3d.put("fluid_ticks", local3_6_m357f0f1eb0ed8a3d);
   }

   private static void logErrors(ChunkPos arg0_mc258a9ca683bf1d6, int arg1_mc258a9ca683bf1d6, String arg2_mc258a9ca683bf1d6) {
      LOGGER.error(
         "Recoverable errors when loading section [{}, {}, {}]: {}",
         arg0_mc258a9ca683bf1d6.x,
         arg1_mc258a9ca683bf1d6,
         arg0_mc258a9ca683bf1d6.z,
         arg2_mc258a9ca683bf1d6
      );
   }

   private static ListTag packOffsets(ShortList[] arg0_ma4858b06b40aa51d) {
      ListTag local1_1_ma4858b06b40aa51d = new ListTag();

      for (ShortList local5_3_ma4858b06b40aa51d : arg0_ma4858b06b40aa51d) {
         ListTag local6_4_ma4858b06b40aa51d = new ListTag();
         if (local5_3_ma4858b06b40aa51d != null) {
            for (int local7_5_ma4858b06b40aa51d = 0; local7_5_ma4858b06b40aa51d < local5_3_ma4858b06b40aa51d.size(); local7_5_ma4858b06b40aa51d++) {
               local6_4_ma4858b06b40aa51d.add(ShortTag.valueOf(local5_3_ma4858b06b40aa51d.getShort(local7_5_ma4858b06b40aa51d)));
            }
         }

         local1_1_ma4858b06b40aa51d.add(local6_4_ma4858b06b40aa51d);
      }

      return local1_1_ma4858b06b40aa51d;
   }

   public static ChunkType getChunkTypeFromTag(@Nullable CompoundTag arg0_me04877384e7a31b0) {
      return arg0_me04877384e7a31b0 != null ? ChunkStatus.byName(arg0_me04877384e7a31b0.getString("Status")).getChunkType() : ChunkType.PROTOCHUNK;
   }

   @Nullable
   private static LevelChunk.PostLoadProcessor postLoadChunk(
      ServerLevel arg0_md9cac762a840286b, List<CompoundTag> arg1_md9cac762a840286b, List<CompoundTag> arg2_md9cac762a840286b
   ) {
      return arg1_md9cac762a840286b.isEmpty() && arg2_md9cac762a840286b.isEmpty()
         ? null
         : arg3_m81a6f44eca8cc530 -> {
            if (!arg1_md9cac762a840286b.isEmpty()) {
               arg0_md9cac762a840286b.addLegacyChunkEntities(
                  EntityType.loadEntitiesRecursive(arg1_md9cac762a840286b, arg0_md9cac762a840286b, EntitySpawnReason.LOAD)
               );
            }

            for (CompoundTag local5_3_m81a6f44eca8cc530 : arg2_md9cac762a840286b) {
               boolean local6_4_m81a6f44eca8cc530 = local5_3_m81a6f44eca8cc530.getBoolean("keepPacked");
               if (local6_4_m81a6f44eca8cc530) {
                  arg3_m81a6f44eca8cc530.setBlockEntityNbt(local5_3_m81a6f44eca8cc530);
               } else {
                  BlockPos local7_6_m81a6f44eca8cc530 = BlockEntity.getPosFromTag(local5_3_m81a6f44eca8cc530);
                  BlockEntity local8_7_m81a6f44eca8cc530 = BlockEntity.loadStatic(
                     local7_6_m81a6f44eca8cc530,
                     arg3_m81a6f44eca8cc530.getBlockState(local7_6_m81a6f44eca8cc530),
                     local5_3_m81a6f44eca8cc530,
                     arg0_md9cac762a840286b.registryAccess()
                  );
                  if (local8_7_m81a6f44eca8cc530 != null) {
                     arg3_m81a6f44eca8cc530.setBlockEntity(local8_7_m81a6f44eca8cc530);
                  }
               }
            }
         };
   }

   private static Codec<PalettedContainerRO<Holder<Biome>>> makeBiomeCodec(Registry<Biome> arg0_mbaab13d54a288f56) {
      return PalettedContainer.codecRO(
         arg0_mbaab13d54a288f56.asHolderIdMap(),
         arg0_mbaab13d54a288f56.holderByNameCodec(),
         PalettedContainer.Strategy.SECTION_BIOMES,
         arg0_mbaab13d54a288f56.getOrThrow(Biomes.PLAINS)
      );
   }

   private static Map<Structure, StructureStart> unpackStructureStart(
      StructurePieceSerializationContext arg0_m71f5d067c55d448f, CompoundTag arg1_m71f5d067c55d448f, long arg2_m71f5d067c55d448f
   ) {
      Map<Structure, StructureStart> local4_1_m71f5d067c55d448f = Maps.newHashMap();
      Registry<Structure> local5_2_m71f5d067c55d448f = arg0_m71f5d067c55d448f.registryAccess().lookupOrThrow(Registries.STRUCTURE);
      CompoundTag local6_3_m71f5d067c55d448f = arg1_m71f5d067c55d448f.getCompound("starts");

      for (String local8_5_m71f5d067c55d448f : local6_3_m71f5d067c55d448f.getAllKeys()) {
         ResourceLocation local9_6_m71f5d067c55d448f = ResourceLocation.tryParse(local8_5_m71f5d067c55d448f);
         Structure local10_7_m71f5d067c55d448f = local5_2_m71f5d067c55d448f.getValue(local9_6_m71f5d067c55d448f);
         if (local10_7_m71f5d067c55d448f == null) {
            LOGGER.error("Unknown structure start: {}", local9_6_m71f5d067c55d448f);
         } else {
            StructureStart local11_9_m71f5d067c55d448f = StructureStart.loadStaticStart(
               arg0_m71f5d067c55d448f, local6_3_m71f5d067c55d448f.getCompound(local8_5_m71f5d067c55d448f), arg2_m71f5d067c55d448f
            );
            if (local11_9_m71f5d067c55d448f != null) {
               local4_1_m71f5d067c55d448f.put(local10_7_m71f5d067c55d448f, local11_9_m71f5d067c55d448f);
            }
         }
      }

      return local4_1_m71f5d067c55d448f;
   }

   public static SerializableChunkData copyOf(ServerLevel arg0_me5345ade58b94e6f, ChunkAccess arg1_me5345ade58b94e6f) {
      if (!arg1_me5345ade58b94e6f.canBeSerialized()) {
         throw new IllegalArgumentException("Chunk can't be serialized: " + arg1_me5345ade58b94e6f);
      }

      ChunkPos local2_2_me5345ade58b94e6f = arg1_me5345ade58b94e6f.getPos();
      List<SerializableChunkData.SectionData> local3_3_me5345ade58b94e6f = new ArrayList<>();
      LevelChunkSection[] local4_4_me5345ade58b94e6f = arg1_me5345ade58b94e6f.getSections();
      LevelLightEngine local5_5_me5345ade58b94e6f = arg0_me5345ade58b94e6f.getChunkSource().getLightEngine();

      for (int local6_6_me5345ade58b94e6f = local5_5_me5345ade58b94e6f.getMinLightSection();
         local6_6_me5345ade58b94e6f < local5_5_me5345ade58b94e6f.getMaxLightSection();
         local6_6_me5345ade58b94e6f++
      ) {
         int local7_7_me5345ade58b94e6f = arg1_me5345ade58b94e6f.getSectionIndexFromSectionY(local6_6_me5345ade58b94e6f);
         boolean local8_10_me5345ade58b94e6f = local7_7_me5345ade58b94e6f >= 0 && local7_7_me5345ade58b94e6f < local4_4_me5345ade58b94e6f.length;
         DataLayer local9_11_me5345ade58b94e6f = local5_5_me5345ade58b94e6f.getLayerListener(LightLayer.BLOCK)
            .getDataLayerData(SectionPos.of(local2_2_me5345ade58b94e6f, local6_6_me5345ade58b94e6f));
         DataLayer local10_12_me5345ade58b94e6f = local5_5_me5345ade58b94e6f.getLayerListener(LightLayer.SKY)
            .getDataLayerData(SectionPos.of(local2_2_me5345ade58b94e6f, local6_6_me5345ade58b94e6f));
         DataLayer local11_15_me5345ade58b94e6f = local9_11_me5345ade58b94e6f != null && !local9_11_me5345ade58b94e6f.isEmpty()
            ? local9_11_me5345ade58b94e6f.copy()
            : null;
         DataLayer local12_18_me5345ade58b94e6f = local10_12_me5345ade58b94e6f != null && !local10_12_me5345ade58b94e6f.isEmpty()
            ? local10_12_me5345ade58b94e6f.copy()
            : null;
         if (local8_10_me5345ade58b94e6f || local11_15_me5345ade58b94e6f != null || local12_18_me5345ade58b94e6f != null) {
            LevelChunkSection local13_22_me5345ade58b94e6f = local8_10_me5345ade58b94e6f ? local4_4_me5345ade58b94e6f[local7_7_me5345ade58b94e6f].copy() : null;
            local3_3_me5345ade58b94e6f.add(
               new SerializableChunkData.SectionData(
                  local6_6_me5345ade58b94e6f, local13_22_me5345ade58b94e6f, local11_15_me5345ade58b94e6f, local12_18_me5345ade58b94e6f
               )
            );
         }
      }

      List<CompoundTag> local6_25_me5345ade58b94e6f = new ArrayList<>(arg1_me5345ade58b94e6f.getBlockEntitiesPos().size());

      for (BlockPos local8_27_me5345ade58b94e6f : arg1_me5345ade58b94e6f.getBlockEntitiesPos()) {
         CompoundTag local9_28_me5345ade58b94e6f = arg1_me5345ade58b94e6f.getBlockEntityNbtForSaving(
            local8_27_me5345ade58b94e6f, arg0_me5345ade58b94e6f.registryAccess()
         );
         if (local9_28_me5345ade58b94e6f != null) {
            local6_25_me5345ade58b94e6f.add(local9_28_me5345ade58b94e6f);
         }
      }

      List<CompoundTag> local7_31_me5345ade58b94e6f = new ArrayList<>();
      long[] local8_32_me5345ade58b94e6f = null;
      if (arg1_me5345ade58b94e6f.getPersistedStatus().getChunkType() == ChunkType.PROTOCHUNK) {
         ProtoChunk local9_33_me5345ade58b94e6f = (ProtoChunk)arg1_me5345ade58b94e6f;
         local7_31_me5345ade58b94e6f.addAll(local9_33_me5345ade58b94e6f.getEntities());
         CarvingMask local10_34_me5345ade58b94e6f = local9_33_me5345ade58b94e6f.getCarvingMask();
         if (local10_34_me5345ade58b94e6f != null) {
            local8_32_me5345ade58b94e6f = local10_34_me5345ade58b94e6f.toArray();
         }
      }

      Map<Heightmap.Types, long[]> local9_36_me5345ade58b94e6f = new EnumMap<>(Heightmap.Types.class);

      for (Entry<Heightmap.Types, Heightmap> local11_38_me5345ade58b94e6f : arg1_me5345ade58b94e6f.getHeightmaps()) {
         if (arg1_me5345ade58b94e6f.getPersistedStatus().heightmapsAfter().contains(local11_38_me5345ade58b94e6f.getKey())) {
            long[] local12_39_me5345ade58b94e6f = local11_38_me5345ade58b94e6f.getValue().getRawData();
            local9_36_me5345ade58b94e6f.put(local11_38_me5345ade58b94e6f.getKey(), (long[])local12_39_me5345ade58b94e6f.clone());
         }
      }

      ChunkAccess.PackedTicks local10_42_me5345ade58b94e6f = arg1_me5345ade58b94e6f.getTicksForSerialization(arg0_me5345ade58b94e6f.getGameTime());
      ShortList[] local11_43_me5345ade58b94e6f = Arrays.stream(arg1_me5345ade58b94e6f.getPostProcessing())
         .map(arg0_m540211d8660baa26 -> arg0_m540211d8660baa26 != null ? new ShortArrayList(arg0_m540211d8660baa26) : null)
         .toArray(ShortList[]::new);
      CompoundTag local12_44_me5345ade58b94e6f = packStructureData(
         StructurePieceSerializationContext.fromLevel(arg0_me5345ade58b94e6f),
         local2_2_me5345ade58b94e6f,
         arg1_me5345ade58b94e6f.getAllStarts(),
         arg1_me5345ade58b94e6f.getAllReferences()
      );
      return new SerializableChunkData(
         arg0_me5345ade58b94e6f.registryAccess().lookupOrThrow(Registries.BIOME),
         local2_2_me5345ade58b94e6f,
         arg1_me5345ade58b94e6f.getMinSectionY(),
         arg0_me5345ade58b94e6f.getGameTime(),
         arg1_me5345ade58b94e6f.getInhabitedTime(),
         arg1_me5345ade58b94e6f.getPersistedStatus(),
         Optionull.map(arg1_me5345ade58b94e6f.getBlendingData(), BlendingData::pack),
         arg1_me5345ade58b94e6f.getBelowZeroRetrogen(),
         arg1_me5345ade58b94e6f.getUpgradeData().copy(),
         local8_32_me5345ade58b94e6f,
         local9_36_me5345ade58b94e6f,
         local10_42_me5345ade58b94e6f,
         local11_43_me5345ade58b94e6f,
         arg1_me5345ade58b94e6f.isLightCorrect(),
         local3_3_me5345ade58b94e6f,
         local7_31_me5345ade58b94e6f,
         local6_25_me5345ade58b94e6f,
         local12_44_me5345ade58b94e6f
      );
   }

   private static CompoundTag packStructureData(
      StructurePieceSerializationContext arg0_m20a6a7d300dcf498,
      ChunkPos arg1_m20a6a7d300dcf498,
      Map<Structure, StructureStart> arg2_m20a6a7d300dcf498,
      Map<Structure, LongSet> arg3_m20a6a7d300dcf498
   ) {
      CompoundTag local4_1_m20a6a7d300dcf498 = new CompoundTag();
      CompoundTag local5_2_m20a6a7d300dcf498 = new CompoundTag();
      Registry<Structure> local6_3_m20a6a7d300dcf498 = arg0_m20a6a7d300dcf498.registryAccess().lookupOrThrow(Registries.STRUCTURE);

      for (Entry<Structure, StructureStart> local8_5_m20a6a7d300dcf498 : arg2_m20a6a7d300dcf498.entrySet()) {
         ResourceLocation local9_6_m20a6a7d300dcf498 = local6_3_m20a6a7d300dcf498.getKey(local8_5_m20a6a7d300dcf498.getKey());
         local5_2_m20a6a7d300dcf498.put(
            local9_6_m20a6a7d300dcf498.toString(), local8_5_m20a6a7d300dcf498.getValue().createTag(arg0_m20a6a7d300dcf498, arg1_m20a6a7d300dcf498)
         );
      }

      local4_1_m20a6a7d300dcf498.put("starts", local5_2_m20a6a7d300dcf498);
      CompoundTag local7_9_m20a6a7d300dcf498 = new CompoundTag();

      for (Entry<Structure, LongSet> local9_11_m20a6a7d300dcf498 : arg3_m20a6a7d300dcf498.entrySet()) {
         if (!local9_11_m20a6a7d300dcf498.getValue().isEmpty()) {
            ResourceLocation local10_12_m20a6a7d300dcf498 = local6_3_m20a6a7d300dcf498.getKey(local9_11_m20a6a7d300dcf498.getKey());
            local7_9_m20a6a7d300dcf498.put(local10_12_m20a6a7d300dcf498.toString(), new LongArrayTag(local9_11_m20a6a7d300dcf498.getValue()));
         }
      }

      local4_1_m20a6a7d300dcf498.put("References", local7_9_m20a6a7d300dcf498);
      return local4_1_m20a6a7d300dcf498;
   }

   public ProtoChunk read(
      ServerLevel arg0_m8bb967ca327201c0, PoiManager arg1_m8bb967ca327201c0, RegionStorageInfo arg2_m8bb967ca327201c0, ChunkPos arg3_m8bb967ca327201c0
   ) {
      if (!Objects.equals(arg3_m8bb967ca327201c0, this.chunkPos)) {
         LOGGER.error(
            "Chunk file at {} is in the wrong location; relocating. (Expected {}, got {})", arg3_m8bb967ca327201c0, arg3_m8bb967ca327201c0, this.chunkPos
         );
         arg0_m8bb967ca327201c0.getServer().reportMisplacedChunk(this.chunkPos, arg3_m8bb967ca327201c0, arg2_m8bb967ca327201c0);
      }

      int local5_2_m8bb967ca327201c0 = arg0_m8bb967ca327201c0.getSectionsCount();
      LevelChunkSection[] local6_3_m8bb967ca327201c0 = new LevelChunkSection[local5_2_m8bb967ca327201c0];
      boolean local7_4_m8bb967ca327201c0 = arg0_m8bb967ca327201c0.dimensionType().hasSkyLight();
      ChunkSource local8_5_m8bb967ca327201c0 = arg0_m8bb967ca327201c0.getChunkSource();
      LevelLightEngine local9_6_m8bb967ca327201c0 = local8_5_m8bb967ca327201c0.getLightEngine();
      Registry<Biome> local10_7_m8bb967ca327201c0 = arg0_m8bb967ca327201c0.registryAccess().lookupOrThrow(Registries.BIOME);
      boolean local11_8_m8bb967ca327201c0 = false;

      for (SerializableChunkData.SectionData local13_10_m8bb967ca327201c0 : this.sectionData) {
         SectionPos local14_11_m8bb967ca327201c0 = SectionPos.of(arg3_m8bb967ca327201c0, local13_10_m8bb967ca327201c0.y);
         if (local13_10_m8bb967ca327201c0.chunkSection != null) {
            local6_3_m8bb967ca327201c0[arg0_m8bb967ca327201c0.getSectionIndexFromSectionY(local13_10_m8bb967ca327201c0.y)] = local13_10_m8bb967ca327201c0.chunkSection;
            arg1_m8bb967ca327201c0.checkConsistencyWithBlocks(local14_11_m8bb967ca327201c0, local13_10_m8bb967ca327201c0.chunkSection);
         }

         boolean local15_15_m8bb967ca327201c0 = local13_10_m8bb967ca327201c0.blockLight != null;
         boolean local16_18_m8bb967ca327201c0 = local7_4_m8bb967ca327201c0 && local13_10_m8bb967ca327201c0.skyLight != null;
         if (local15_15_m8bb967ca327201c0 || local16_18_m8bb967ca327201c0) {
            if (!local11_8_m8bb967ca327201c0) {
               local9_6_m8bb967ca327201c0.retainData(arg3_m8bb967ca327201c0, true);
               local11_8_m8bb967ca327201c0 = true;
            }

            if (local15_15_m8bb967ca327201c0) {
               local9_6_m8bb967ca327201c0.queueSectionData(LightLayer.BLOCK, local14_11_m8bb967ca327201c0, local13_10_m8bb967ca327201c0.blockLight);
            }

            if (local16_18_m8bb967ca327201c0) {
               local9_6_m8bb967ca327201c0.queueSectionData(LightLayer.SKY, local14_11_m8bb967ca327201c0, local13_10_m8bb967ca327201c0.skyLight);
            }
         }
      }

      ChunkType local12_24_m8bb967ca327201c0 = this.chunkStatus.getChunkType();
      ChunkAccess local13_27_m8bb967ca327201c0;
      if (local12_24_m8bb967ca327201c0 == ChunkType.LEVELCHUNK) {
         LevelChunkTicks<Block> local14_25_m8bb967ca327201c0 = new LevelChunkTicks<>(this.packedTicks.blocks());
         LevelChunkTicks<Fluid> local15_26_m8bb967ca327201c0 = new LevelChunkTicks<>(this.packedTicks.fluids());
         local13_27_m8bb967ca327201c0 = new LevelChunk(
            arg0_m8bb967ca327201c0.getLevel(),
            arg3_m8bb967ca327201c0,
            this.upgradeData,
            local14_25_m8bb967ca327201c0,
            local15_26_m8bb967ca327201c0,
            this.inhabitedTime,
            local6_3_m8bb967ca327201c0,
            postLoadChunk(arg0_m8bb967ca327201c0, this.entities, this.blockEntities),
            BlendingData.unpack(this.blendingData)
         );
      } else {
         ProtoChunkTicks<Block> local14_29_m8bb967ca327201c0 = ProtoChunkTicks.load(this.packedTicks.blocks());
         ProtoChunkTicks<Fluid> local15_30_m8bb967ca327201c0 = ProtoChunkTicks.load(this.packedTicks.fluids());
         ProtoChunk local16_31_m8bb967ca327201c0 = new ProtoChunk(
            arg3_m8bb967ca327201c0,
            this.upgradeData,
            local6_3_m8bb967ca327201c0,
            local14_29_m8bb967ca327201c0,
            local15_30_m8bb967ca327201c0,
            arg0_m8bb967ca327201c0,
            local10_7_m8bb967ca327201c0,
            BlendingData.unpack(this.blendingData)
         );
         local13_27_m8bb967ca327201c0 = local16_31_m8bb967ca327201c0;
         local16_31_m8bb967ca327201c0.setInhabitedTime(this.inhabitedTime);
         if (this.belowZeroRetrogen != null) {
            local16_31_m8bb967ca327201c0.setBelowZeroRetrogen(this.belowZeroRetrogen);
         }

         local16_31_m8bb967ca327201c0.setPersistedStatus(this.chunkStatus);
         if (this.chunkStatus.isOrAfter(ChunkStatus.INITIALIZE_LIGHT)) {
            local16_31_m8bb967ca327201c0.setLightEngine(local9_6_m8bb967ca327201c0);
         }
      }

      local13_27_m8bb967ca327201c0.setLightCorrect(this.lightCorrect);
      EnumSet<Heightmap.Types> local14_35_m8bb967ca327201c0 = EnumSet.noneOf(Heightmap.Types.class);

      for (Heightmap.Types local16_37_m8bb967ca327201c0 : local13_27_m8bb967ca327201c0.getPersistedStatus().heightmapsAfter()) {
         long[] local17_38_m8bb967ca327201c0 = this.heightmaps.get(local16_37_m8bb967ca327201c0);
         if (local17_38_m8bb967ca327201c0 != null) {
            local13_27_m8bb967ca327201c0.setHeightmap(local16_37_m8bb967ca327201c0, local17_38_m8bb967ca327201c0);
         } else {
            local14_35_m8bb967ca327201c0.add(local16_37_m8bb967ca327201c0);
         }
      }

      Heightmap.primeHeightmaps(local13_27_m8bb967ca327201c0, local14_35_m8bb967ca327201c0);
      local13_27_m8bb967ca327201c0.setAllStarts(
         unpackStructureStart(StructurePieceSerializationContext.fromLevel(arg0_m8bb967ca327201c0), this.structureData, arg0_m8bb967ca327201c0.getSeed())
      );
      local13_27_m8bb967ca327201c0.setAllReferences(
         unpackStructureReferences(arg0_m8bb967ca327201c0.registryAccess(), arg3_m8bb967ca327201c0, this.structureData)
      );

      for (int local15_42_m8bb967ca327201c0 = 0; local15_42_m8bb967ca327201c0 < this.postProcessingSections.length; local15_42_m8bb967ca327201c0++) {
         local13_27_m8bb967ca327201c0.addPackedPostProcess(this.postProcessingSections[local15_42_m8bb967ca327201c0], local15_42_m8bb967ca327201c0);
      }

      if (local12_24_m8bb967ca327201c0 == ChunkType.LEVELCHUNK) {
         return new ImposterProtoChunk((LevelChunk)local13_27_m8bb967ca327201c0, false);
      }

      ProtoChunk local15_45_m8bb967ca327201c0 = (ProtoChunk)local13_27_m8bb967ca327201c0;

      for (CompoundTag local17_47_m8bb967ca327201c0 : this.entities) {
         local15_45_m8bb967ca327201c0.addEntity(local17_47_m8bb967ca327201c0);
      }

      for (CompoundTag local17_51_m8bb967ca327201c0 : this.blockEntities) {
         local15_45_m8bb967ca327201c0.setBlockEntityNbt(local17_51_m8bb967ca327201c0);
      }

      if (this.carvingMask != null) {
         local15_45_m8bb967ca327201c0.setCarvingMask(new CarvingMask(this.carvingMask, local13_27_m8bb967ca327201c0.getMinY()));
      }

      return local15_45_m8bb967ca327201c0;
   }

   @Nullable
   public static SerializableChunkData parse(
      LevelHeightAccessor arg0_m56862fbba621e77a, RegistryAccess arg1_m56862fbba621e77a, CompoundTag arg2_m56862fbba621e77a
   ) {
      if (!arg2_m56862fbba621e77a.contains("Status", 8)) {
         return null;
      }

      ChunkPos local3_2_m56862fbba621e77a = new ChunkPos(arg2_m56862fbba621e77a.getInt("xPos"), arg2_m56862fbba621e77a.getInt("zPos"));
      long local4_3_m56862fbba621e77a = arg2_m56862fbba621e77a.getLong("LastUpdate");
      long local6_4_m56862fbba621e77a = arg2_m56862fbba621e77a.getLong("InhabitedTime");
      ChunkStatus local8_5_m56862fbba621e77a = ChunkStatus.byName(arg2_m56862fbba621e77a.getString("Status"));
      UpgradeData local9_8_m56862fbba621e77a = arg2_m56862fbba621e77a.contains("UpgradeData", 10)
         ? new UpgradeData(arg2_m56862fbba621e77a.getCompound("UpgradeData"), arg0_m56862fbba621e77a)
         : UpgradeData.EMPTY;
      boolean local10_9_m56862fbba621e77a = arg2_m56862fbba621e77a.getBoolean("isLightOn");
      BlendingData.Packed local11_10_m56862fbba621e77a;
      if (arg2_m56862fbba621e77a.contains("blending_data", 10)) {
         local11_10_m56862fbba621e77a = BlendingData.Packed.CODEC
            .parse(NbtOps.INSTANCE, arg2_m56862fbba621e77a.getCompound("blending_data"))
            .resultOrPartial(LOGGER::error)
            .orElse(null);
      } else {
         local11_10_m56862fbba621e77a = null;
      }

      BelowZeroRetrogen local12_13_m56862fbba621e77a;
      if (arg2_m56862fbba621e77a.contains("below_zero_retrogen", 10)) {
         local12_13_m56862fbba621e77a = BelowZeroRetrogen.CODEC
            .parse(NbtOps.INSTANCE, arg2_m56862fbba621e77a.getCompound("below_zero_retrogen"))
            .resultOrPartial(LOGGER::error)
            .orElse(null);
      } else {
         local12_13_m56862fbba621e77a = null;
      }

      long[] local13_16_m56862fbba621e77a;
      if (arg2_m56862fbba621e77a.contains("carving_mask", 12)) {
         local13_16_m56862fbba621e77a = arg2_m56862fbba621e77a.getLongArray("carving_mask");
      } else {
         local13_16_m56862fbba621e77a = null;
      }

      CompoundTag local14_19_m56862fbba621e77a = arg2_m56862fbba621e77a.getCompound("Heightmaps");
      Map<Heightmap.Types, long[]> local15_20_m56862fbba621e77a = new EnumMap<>(Heightmap.Types.class);

      for (Heightmap.Types local17_22_m56862fbba621e77a : local8_5_m56862fbba621e77a.heightmapsAfter()) {
         String local18_23_m56862fbba621e77a = local17_22_m56862fbba621e77a.getSerializationKey();
         if (local14_19_m56862fbba621e77a.contains(local18_23_m56862fbba621e77a, 12)) {
            local15_20_m56862fbba621e77a.put(local17_22_m56862fbba621e77a, local14_19_m56862fbba621e77a.getLongArray(local18_23_m56862fbba621e77a));
         }
      }

      List<SavedTick<Block>> local16_26_m56862fbba621e77a = SavedTick.loadTickList(
         arg2_m56862fbba621e77a.getList("block_ticks", 10),
         arg0_mfbb1615d3331854c -> BuiltInRegistries.BLOCK.getOptional(ResourceLocation.tryParse(arg0_mfbb1615d3331854c)),
         local3_2_m56862fbba621e77a
      );
      List<SavedTick<Fluid>> local17_27_m56862fbba621e77a = SavedTick.loadTickList(
         arg2_m56862fbba621e77a.getList("fluid_ticks", 10),
         arg0_m436314d5c02fd6fa -> BuiltInRegistries.FLUID.getOptional(ResourceLocation.tryParse(arg0_m436314d5c02fd6fa)),
         local3_2_m56862fbba621e77a
      );
      ChunkAccess.PackedTicks local18_28_m56862fbba621e77a = new ChunkAccess.PackedTicks(local16_26_m56862fbba621e77a, local17_27_m56862fbba621e77a);
      ListTag local19_29_m56862fbba621e77a = arg2_m56862fbba621e77a.getList("PostProcessing", 9);
      ShortList[] local20_30_m56862fbba621e77a = new ShortList[local19_29_m56862fbba621e77a.size()];

      for (int local21_31_m56862fbba621e77a = 0; local21_31_m56862fbba621e77a < local19_29_m56862fbba621e77a.size(); local21_31_m56862fbba621e77a++) {
         ListTag local22_32_m56862fbba621e77a = local19_29_m56862fbba621e77a.getList(local21_31_m56862fbba621e77a);
         ShortList local23_33_m56862fbba621e77a = new ShortArrayList(local22_32_m56862fbba621e77a.size());

         for (int local24_34_m56862fbba621e77a = 0; local24_34_m56862fbba621e77a < local22_32_m56862fbba621e77a.size(); local24_34_m56862fbba621e77a++) {
            local23_33_m56862fbba621e77a.add(local22_32_m56862fbba621e77a.getShort(local24_34_m56862fbba621e77a));
         }

         local20_30_m56862fbba621e77a[local21_31_m56862fbba621e77a] = local23_33_m56862fbba621e77a;
      }

      List<CompoundTag> local21_38_m56862fbba621e77a = Lists.transform(
         arg2_m56862fbba621e77a.getList("entities", 10), arg0_mf44f1751f58704b9 -> (CompoundTag)arg0_mf44f1751f58704b9
      );
      List<CompoundTag> local22_39_m56862fbba621e77a = Lists.transform(
         arg2_m56862fbba621e77a.getList("block_entities", 10), arg0_m8b11cda7f23b9845 -> (CompoundTag)arg0_m8b11cda7f23b9845
      );
      CompoundTag local23_40_m56862fbba621e77a = arg2_m56862fbba621e77a.getCompound("structures");
      ListTag local24_41_m56862fbba621e77a = arg2_m56862fbba621e77a.getList("sections", 10);
      List<SerializableChunkData.SectionData> local25_42_m56862fbba621e77a = new ArrayList<>(local24_41_m56862fbba621e77a.size());
      Registry<Biome> local26_43_m56862fbba621e77a = arg1_m56862fbba621e77a.lookupOrThrow(Registries.BIOME);
      Codec<PalettedContainerRO<Holder<Biome>>> local27_44_m56862fbba621e77a = makeBiomeCodec(local26_43_m56862fbba621e77a);

      for (int local28_45_m56862fbba621e77a = 0; local28_45_m56862fbba621e77a < local24_41_m56862fbba621e77a.size(); local28_45_m56862fbba621e77a++) {
         CompoundTag local29_46_m56862fbba621e77a = local24_41_m56862fbba621e77a.getCompound(local28_45_m56862fbba621e77a);
         int local30_47_m56862fbba621e77a = local29_46_m56862fbba621e77a.getByte("Y");
         LevelChunkSection local31_54_m56862fbba621e77a;
         if (local30_47_m56862fbba621e77a >= arg0_m56862fbba621e77a.getMinSectionY() && local30_47_m56862fbba621e77a <= arg0_m56862fbba621e77a.getMaxSectionY()
            )
          {
            PalettedContainer<BlockState> local32_48_m56862fbba621e77a;
            if (local29_46_m56862fbba621e77a.contains("block_states", 10)) {
               local32_48_m56862fbba621e77a = BLOCK_STATE_CODEC.parse(NbtOps.INSTANCE, local29_46_m56862fbba621e77a.getCompound("block_states"))
                  .promotePartial(arg2_m8f94cb148b7e8a07 -> logErrors(local3_2_m56862fbba621e77a, local30_47_m56862fbba621e77a, arg2_m8f94cb148b7e8a07))
                  .getOrThrow(SerializableChunkData.ChunkReadException::new);
            } else {
               local32_48_m56862fbba621e77a = new PalettedContainer<>(
                  Block.BLOCK_STATE_REGISTRY, Blocks.AIR.defaultBlockState(), PalettedContainer.Strategy.SECTION_STATES
               );
            }

            PalettedContainerRO<Holder<Biome>> local33_51_m56862fbba621e77a;
            if (local29_46_m56862fbba621e77a.contains("biomes", 10)) {
               local33_51_m56862fbba621e77a = local27_44_m56862fbba621e77a.parse(NbtOps.INSTANCE, local29_46_m56862fbba621e77a.getCompound("biomes"))
                  .promotePartial(arg2_m2880ba6fd14bc6e6 -> logErrors(local3_2_m56862fbba621e77a, local30_47_m56862fbba621e77a, arg2_m2880ba6fd14bc6e6))
                  .getOrThrow(SerializableChunkData.ChunkReadException::new);
            } else {
               local33_51_m56862fbba621e77a = new PalettedContainer<>(
                  local26_43_m56862fbba621e77a.asHolderIdMap(),
                  local26_43_m56862fbba621e77a.getOrThrow(Biomes.PLAINS),
                  PalettedContainer.Strategy.SECTION_BIOMES
               );
            }

            local31_54_m56862fbba621e77a = new LevelChunkSection(local32_48_m56862fbba621e77a, local33_51_m56862fbba621e77a);
         } else {
            local31_54_m56862fbba621e77a = null;
         }

         DataLayer local32_59_m56862fbba621e77a = local29_46_m56862fbba621e77a.contains("BlockLight", 7)
            ? new DataLayer(local29_46_m56862fbba621e77a.getByteArray("BlockLight"))
            : null;
         DataLayer local33_62_m56862fbba621e77a = local29_46_m56862fbba621e77a.contains("SkyLight", 7)
            ? new DataLayer(local29_46_m56862fbba621e77a.getByteArray("SkyLight"))
            : null;
         local25_42_m56862fbba621e77a.add(
            new SerializableChunkData.SectionData(
               local30_47_m56862fbba621e77a, local31_54_m56862fbba621e77a, local32_59_m56862fbba621e77a, local33_62_m56862fbba621e77a
            )
         );
      }

      return new SerializableChunkData(
         local26_43_m56862fbba621e77a,
         local3_2_m56862fbba621e77a,
         arg0_m56862fbba621e77a.getMinSectionY(),
         local4_3_m56862fbba621e77a,
         local6_4_m56862fbba621e77a,
         local8_5_m56862fbba621e77a,
         local11_10_m56862fbba621e77a,
         local12_13_m56862fbba621e77a,
         local9_8_m56862fbba621e77a,
         local13_16_m56862fbba621e77a,
         local15_20_m56862fbba621e77a,
         local18_28_m56862fbba621e77a,
         local20_30_m56862fbba621e77a,
         local10_9_m56862fbba621e77a,
         local25_42_m56862fbba621e77a,
         local21_38_m56862fbba621e77a,
         local22_39_m56862fbba621e77a,
         local23_40_m56862fbba621e77a
      );
   }

   public static class ChunkReadException extends net.minecraft.nbt.NbtException {
      public ChunkReadException(String var1) {
         super(var1);
      }
   }

   public record SectionData(int y, @Nullable LevelChunkSection chunkSection, @Nullable DataLayer blockLight, @Nullable DataLayer skyLight) {
   }
}
