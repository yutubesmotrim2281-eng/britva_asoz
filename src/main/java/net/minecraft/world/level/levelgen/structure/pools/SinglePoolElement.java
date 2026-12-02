package net.minecraft.world.level.levelgen.structure.pools;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.Lists;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.properties.StructureMode;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockIgnoreProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.JigsawReplacementProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.LiquidSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorList;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

public class SinglePoolElement extends StructurePoolElement {
   private static final Comparator<StructureTemplate.JigsawBlockInfo> HIGHEST_SELECTION_PRIORITY_FIRST = Comparator.comparingInt(
         StructureTemplate.JigsawBlockInfo::selectionPriority
      )
      .reversed();
   private static final Codec<Either<ResourceLocation, StructureTemplate>> TEMPLATE_CODEC = Codec.of(
      SinglePoolElement::encodeTemplate, ResourceLocation.CODEC.map(Either::left)
   );
   public static final MapCodec<SinglePoolElement> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m85b99fe5d95db54a -> arg0_m85b99fe5d95db54a.group(templateCodec(), processorsCodec(), projectionCodec(), overrideLiquidSettingsCodec())
         .apply(arg0_m85b99fe5d95db54a, SinglePoolElement::new)
   );
   protected final Either<ResourceLocation, StructureTemplate> template;
   protected final Holder<StructureProcessorList> processors;
   protected final Optional<LiquidSettings> overrideLiquidSettings;

   protected StructurePlaceSettings getSettings(
      Rotation arg0_m95cd694a2511640b, BoundingBox arg1_m95cd694a2511640b, LiquidSettings arg2_m95cd694a2511640b, boolean arg3_m95cd694a2511640b
   ) {
      StructurePlaceSettings local5_1_m95cd694a2511640b = new StructurePlaceSettings();
      local5_1_m95cd694a2511640b.setBoundingBox(arg1_m95cd694a2511640b);
      local5_1_m95cd694a2511640b.setRotation(arg0_m95cd694a2511640b);
      local5_1_m95cd694a2511640b.setKnownShape(true);
      local5_1_m95cd694a2511640b.setIgnoreEntities(false);
      local5_1_m95cd694a2511640b.addProcessor(BlockIgnoreProcessor.STRUCTURE_BLOCK);
      local5_1_m95cd694a2511640b.setFinalizeEntities(true);
      local5_1_m95cd694a2511640b.setLiquidSettings(this.overrideLiquidSettings.orElse(arg2_m95cd694a2511640b));
      if (!arg3_m95cd694a2511640b) {
         local5_1_m95cd694a2511640b.addProcessor(JigsawReplacementProcessor.INSTANCE);
      }

      this.processors.value().list().forEach(local5_1_m95cd694a2511640b::addProcessor);
      this.getProjection().getProcessors().forEach(local5_1_m95cd694a2511640b::addProcessor);
      return local5_1_m95cd694a2511640b;
   }

   @Override
   public Vec3i getSize(StructureTemplateManager arg0_ma738adb27dabe50e, Rotation arg1_ma738adb27dabe50e) {
      StructureTemplate local3_1_ma738adb27dabe50e = this.getTemplate(arg0_ma738adb27dabe50e);
      return local3_1_ma738adb27dabe50e.getSize(arg1_ma738adb27dabe50e);
   }

   private StructureTemplate getTemplate(StructureTemplateManager arg0_me5731c23276f4c09) {
      return this.template.map(arg0_me5731c23276f4c09::getOrCreate, Function.identity());
   }

   protected static <E extends SinglePoolElement> RecordCodecBuilder<E, Either<ResourceLocation, StructureTemplate>> templateCodec() {
      return TEMPLATE_CODEC.fieldOf("location").forGetter(arg0_m5dfca637d118b028 -> arg0_m5dfca637d118b028.template);
   }

   @Override
   public BoundingBox getBoundingBox(StructureTemplateManager arg0_m65c3b9800d5a05dd, BlockPos arg1_m65c3b9800d5a05dd, Rotation arg2_m65c3b9800d5a05dd) {
      StructureTemplate local4_1_m65c3b9800d5a05dd = this.getTemplate(arg0_m65c3b9800d5a05dd);
      return local4_1_m65c3b9800d5a05dd.getBoundingBox(new StructurePlaceSettings().setRotation(arg2_m65c3b9800d5a05dd), arg1_m65c3b9800d5a05dd);
   }

   protected static <E extends SinglePoolElement> RecordCodecBuilder<E, Optional<LiquidSettings>> overrideLiquidSettingsCodec() {
      return LiquidSettings.CODEC
         .optionalFieldOf("override_liquid_settings")
         .forGetter(arg0_m86a253f808dfd916 -> arg0_m86a253f808dfd916.overrideLiquidSettings);
   }

   public List<StructureTemplate.StructureBlockInfo> getDataMarkers(
      StructureTemplateManager arg0_ma2983dff3f81fb9f, BlockPos arg1_ma2983dff3f81fb9f, Rotation arg2_ma2983dff3f81fb9f, boolean arg3_ma2983dff3f81fb9f
   ) {
      StructureTemplate local5_1_ma2983dff3f81fb9f = this.getTemplate(arg0_ma2983dff3f81fb9f);
      List<StructureTemplate.StructureBlockInfo> local6_2_ma2983dff3f81fb9f = local5_1_ma2983dff3f81fb9f.filterBlocks(
         arg1_ma2983dff3f81fb9f, new StructurePlaceSettings().setRotation(arg2_ma2983dff3f81fb9f), Blocks.STRUCTURE_BLOCK, arg3_ma2983dff3f81fb9f
      );
      List<StructureTemplate.StructureBlockInfo> local7_3_ma2983dff3f81fb9f = Lists.newArrayList();

      for (StructureTemplate.StructureBlockInfo local9_5_ma2983dff3f81fb9f : local6_2_ma2983dff3f81fb9f) {
         CompoundTag local10_6_ma2983dff3f81fb9f = local9_5_ma2983dff3f81fb9f.nbt();
         if (local10_6_ma2983dff3f81fb9f != null) {
            StructureMode local11_7_ma2983dff3f81fb9f = StructureMode.valueOf(local10_6_ma2983dff3f81fb9f.getString("mode"));
            if (local11_7_ma2983dff3f81fb9f == StructureMode.DATA) {
               local7_3_ma2983dff3f81fb9f.add(local9_5_ma2983dff3f81fb9f);
            }
         }
      }

      return local7_3_ma2983dff3f81fb9f;
   }

   @Override
   public String toString() {
      return "Single[" + this.template + "]";
   }

   @Override
   public boolean place(
      StructureTemplateManager arg0_mb7e0556510da3810,
      WorldGenLevel arg1_mb7e0556510da3810,
      StructureManager arg2_mb7e0556510da3810,
      ChunkGenerator arg3_mb7e0556510da3810,
      BlockPos arg4_mb7e0556510da3810,
      BlockPos arg5_mb7e0556510da3810,
      Rotation arg6_mb7e0556510da3810,
      BoundingBox arg7_mb7e0556510da3810,
      RandomSource arg8_mb7e0556510da3810,
      LiquidSettings arg9_mb7e0556510da3810,
      boolean arg10_mb7e0556510da3810
   ) {
      StructureTemplate local12_1_mb7e0556510da3810 = this.getTemplate(arg0_mb7e0556510da3810);
      StructurePlaceSettings local13_2_mb7e0556510da3810 = this.getSettings(
         arg6_mb7e0556510da3810, arg7_mb7e0556510da3810, arg9_mb7e0556510da3810, arg10_mb7e0556510da3810
      );
      if (!local12_1_mb7e0556510da3810.placeInWorld(
         arg1_mb7e0556510da3810, arg4_mb7e0556510da3810, arg5_mb7e0556510da3810, local13_2_mb7e0556510da3810, arg8_mb7e0556510da3810, 18
      )) {
         return false;
      }

      for (StructureTemplate.StructureBlockInfo local15_5_mb7e0556510da3810 : StructureTemplate.processBlockInfos(
         arg1_mb7e0556510da3810,
         arg4_mb7e0556510da3810,
         arg5_mb7e0556510da3810,
         local13_2_mb7e0556510da3810,
         this.getDataMarkers(arg0_mb7e0556510da3810, arg4_mb7e0556510da3810, arg6_mb7e0556510da3810, false)
      )) {
         this.handleDataMarker(
            arg1_mb7e0556510da3810, local15_5_mb7e0556510da3810, arg4_mb7e0556510da3810, arg6_mb7e0556510da3810, arg8_mb7e0556510da3810, arg7_mb7e0556510da3810
         );
      }

      return true;
   }

   protected SinglePoolElement(
      Either<ResourceLocation, StructureTemplate> arg0_m5cc954e308b77d19,
      Holder<StructureProcessorList> arg1_m5cc954e308b77d19,
      StructureTemplatePool.Projection arg2_m5cc954e308b77d19,
      Optional<LiquidSettings> arg3_m5cc954e308b77d19
   ) {
      super(arg2_m5cc954e308b77d19);
      this.template = arg0_m5cc954e308b77d19;
      this.processors = arg1_m5cc954e308b77d19;
      this.overrideLiquidSettings = arg3_m5cc954e308b77d19;
   }

   private static <T> DataResult<T> encodeTemplate(
      Either<ResourceLocation, StructureTemplate> arg0_m8cbdfc1311727a68, DynamicOps<T> arg1_m8cbdfc1311727a68, T arg2_m8cbdfc1311727a68
   ) {
      Optional<ResourceLocation> local3_1_m8cbdfc1311727a68 = arg0_m8cbdfc1311727a68.left();
      return local3_1_m8cbdfc1311727a68.isEmpty()
         ? DataResult.error(() -> "Can not serialize a runtime pool element")
         : ResourceLocation.CODEC.encode(local3_1_m8cbdfc1311727a68.get(), arg1_m8cbdfc1311727a68, arg2_m8cbdfc1311727a68);
   }

   @Override
   public StructurePoolElementType<?> getType() {
      return StructurePoolElementType.SINGLE;
   }

   @Override
   public List<StructureTemplate.JigsawBlockInfo> getShuffledJigsawBlocks(
      StructureTemplateManager arg0_m79f395e4f6ec44ba, BlockPos arg1_m79f395e4f6ec44ba, Rotation arg2_m79f395e4f6ec44ba, RandomSource arg3_m79f395e4f6ec44ba
   ) {
      List<StructureTemplate.JigsawBlockInfo> local5_1_m79f395e4f6ec44ba = this.getTemplate(arg0_m79f395e4f6ec44ba)
         .getJigsaws(arg1_m79f395e4f6ec44ba, arg2_m79f395e4f6ec44ba);
      Util.shuffle(local5_1_m79f395e4f6ec44ba, arg3_m79f395e4f6ec44ba);
      sortBySelectionPriority(local5_1_m79f395e4f6ec44ba);
      return local5_1_m79f395e4f6ec44ba;
   }

   @VisibleForTesting
   static void sortBySelectionPriority(List<StructureTemplate.JigsawBlockInfo> arg0_m1de80543312efd83) {
      arg0_m1de80543312efd83.sort(HIGHEST_SELECTION_PRIORITY_FIRST);
   }

   protected static <E extends SinglePoolElement> RecordCodecBuilder<E, Holder<StructureProcessorList>> processorsCodec() {
      return StructureProcessorType.LIST_CODEC.fieldOf("processors").forGetter(arg0_me7c92d03d2ebbe7b -> arg0_me7c92d03d2ebbe7b.processors);
   }
}
