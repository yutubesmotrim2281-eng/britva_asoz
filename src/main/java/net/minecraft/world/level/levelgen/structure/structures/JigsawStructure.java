package net.minecraft.world.level.levelgen.structure.structures;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.WorldGenerationContext;
import net.minecraft.world.level.levelgen.heightproviders.HeightProvider;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pools.DimensionPadding;
import net.minecraft.world.level.levelgen.structure.pools.JigsawPlacement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.pools.alias.PoolAliasBinding;
import net.minecraft.world.level.levelgen.structure.pools.alias.PoolAliasLookup;
import net.minecraft.world.level.levelgen.structure.templatesystem.LiquidSettings;

public final class JigsawStructure extends Structure {
   public static final DimensionPadding DEFAULT_DIMENSION_PADDING = DimensionPadding.ZERO;
   public static final LiquidSettings DEFAULT_LIQUID_SETTINGS = LiquidSettings.APPLY_WATERLOGGING;
   public static final int MAX_TOTAL_STRUCTURE_RANGE = 128;
   public static final int MIN_DEPTH = 0;
   public static final int MAX_DEPTH = 20;
   public static final MapCodec<JigsawStructure> CODEC = RecordCodecBuilder.<JigsawStructure>mapCodec(
         arg0_m9580e753016a3646 -> arg0_m9580e753016a3646.group(
               settingsCodec(arg0_m9580e753016a3646),
               StructureTemplatePool.CODEC.fieldOf("start_pool").forGetter(arg0_mc2c175bcd531ad7b -> arg0_mc2c175bcd531ad7b.startPool),
               ResourceLocation.CODEC.optionalFieldOf("start_jigsaw_name").forGetter(arg0_m79ec531758b37ef2 -> arg0_m79ec531758b37ef2.startJigsawName),
               Codec.intRange(0, 20).fieldOf("size").forGetter(arg0_m922abfbbf4156251 -> arg0_m922abfbbf4156251.maxDepth),
               HeightProvider.CODEC.fieldOf("start_height").forGetter(arg0_m6a05ad084ffb51cb -> arg0_m6a05ad084ffb51cb.startHeight),
               Codec.BOOL.fieldOf("use_expansion_hack").forGetter(arg0_mf9f9bed3130114a9 -> arg0_mf9f9bed3130114a9.useExpansionHack),
               Heightmap.Types.CODEC
                  .optionalFieldOf("project_start_to_heightmap")
                  .forGetter(arg0_m56dfc3ea7b7b3a9b -> arg0_m56dfc3ea7b7b3a9b.projectStartToHeightmap),
               Codec.intRange(1, 128).fieldOf("max_distance_from_center").forGetter(arg0_m6642c82066c203eb -> arg0_m6642c82066c203eb.maxDistanceFromCenter),
               Codec.list(PoolAliasBinding.CODEC)
                  .optionalFieldOf("pool_aliases", List.of())
                  .forGetter(arg0_m6a5fa8774ad4ba64 -> arg0_m6a5fa8774ad4ba64.poolAliases),
               DimensionPadding.CODEC
                  .optionalFieldOf("dimension_padding", DEFAULT_DIMENSION_PADDING)
                  .forGetter(arg0_m04cceffd403b33c0 -> arg0_m04cceffd403b33c0.dimensionPadding),
               LiquidSettings.CODEC
                  .optionalFieldOf("liquid_settings", DEFAULT_LIQUID_SETTINGS)
                  .forGetter(arg0_mfd4df1f7e02e7564 -> arg0_mfd4df1f7e02e7564.liquidSettings)
            )
            .apply(arg0_m9580e753016a3646, JigsawStructure::new)
      )
      .validate(JigsawStructure::verifyRange);
   private final Holder<StructureTemplatePool> startPool;
   private final Optional<ResourceLocation> startJigsawName;
   private final int maxDepth;
   private final HeightProvider startHeight;
   private final boolean useExpansionHack;
   private final Optional<Heightmap.Types> projectStartToHeightmap;
   private final int maxDistanceFromCenter;
   private final List<PoolAliasBinding> poolAliases;
   private final DimensionPadding dimensionPadding;
   private final LiquidSettings liquidSettings;

   private static DataResult<JigsawStructure> verifyRange(JigsawStructure arg0_m3f3c154018f84399) {
      int local1_5_m3f3c154018f84399 = switch (arg0_m3f3c154018f84399.terrainAdaptation()) {
         case NONE -> 0;
         case BURY, BEARD_THIN, BEARD_BOX, ENCAPSULATE -> 12;
      };
      return arg0_m3f3c154018f84399.maxDistanceFromCenter + local1_5_m3f3c154018f84399 > 128
         ? DataResult.error(() -> "Structure size including terrain adaptation must not exceed 128")
         : DataResult.success(arg0_m3f3c154018f84399);
   }

   public JigsawStructure(
      Structure.StructureSettings arg0_m499c5a75fb062cd2,
      Holder<StructureTemplatePool> arg1_m499c5a75fb062cd2,
      Optional<ResourceLocation> arg2_m499c5a75fb062cd2,
      int arg3_m499c5a75fb062cd2,
      HeightProvider arg4_m499c5a75fb062cd2,
      boolean arg5_m499c5a75fb062cd2,
      Optional<Heightmap.Types> arg6_m499c5a75fb062cd2,
      int arg7_m499c5a75fb062cd2,
      List<PoolAliasBinding> arg8_m499c5a75fb062cd2,
      DimensionPadding arg9_m499c5a75fb062cd2,
      LiquidSettings arg10_m499c5a75fb062cd2
   ) {
      super(arg0_m499c5a75fb062cd2);
      this.startPool = arg1_m499c5a75fb062cd2;
      this.startJigsawName = arg2_m499c5a75fb062cd2;
      this.maxDepth = arg3_m499c5a75fb062cd2;
      this.startHeight = arg4_m499c5a75fb062cd2;
      this.useExpansionHack = arg5_m499c5a75fb062cd2;
      this.projectStartToHeightmap = arg6_m499c5a75fb062cd2;
      this.maxDistanceFromCenter = arg7_m499c5a75fb062cd2;
      this.poolAliases = arg8_m499c5a75fb062cd2;
      this.dimensionPadding = arg9_m499c5a75fb062cd2;
      this.liquidSettings = arg10_m499c5a75fb062cd2;
   }

   @Override
   public Optional<Structure.GenerationStub> findGenerationPoint(Structure.GenerationContext arg0_m313df2fdfc446f2b) {
      ChunkPos local2_1_m313df2fdfc446f2b = arg0_m313df2fdfc446f2b.chunkPos();
      int local3_2_m313df2fdfc446f2b = this.startHeight
         .sample(arg0_m313df2fdfc446f2b.random(), new WorldGenerationContext(arg0_m313df2fdfc446f2b.chunkGenerator(), arg0_m313df2fdfc446f2b.heightAccessor()));
      BlockPos local4_3_m313df2fdfc446f2b = new BlockPos(
         local2_1_m313df2fdfc446f2b.getMinBlockX(), local3_2_m313df2fdfc446f2b, local2_1_m313df2fdfc446f2b.getMinBlockZ()
      );
      return JigsawPlacement.addPieces(
         arg0_m313df2fdfc446f2b,
         this.startPool,
         this.startJigsawName,
         this.maxDepth,
         local4_3_m313df2fdfc446f2b,
         this.useExpansionHack,
         this.projectStartToHeightmap,
         this.maxDistanceFromCenter,
         PoolAliasLookup.create(this.poolAliases, local4_3_m313df2fdfc446f2b, arg0_m313df2fdfc446f2b.seed()),
         this.dimensionPadding,
         this.liquidSettings
      );
   }

   @Override
   public StructureType<?> type() {
      return StructureType.JIGSAW;
   }

   public JigsawStructure(
      Structure.StructureSettings arg0_m911d7db2bfcc0fc1,
      Holder<StructureTemplatePool> arg1_m911d7db2bfcc0fc1,
      int arg2_m911d7db2bfcc0fc1,
      HeightProvider arg3_m911d7db2bfcc0fc1,
      boolean arg4_m911d7db2bfcc0fc1,
      Heightmap.Types arg5_m911d7db2bfcc0fc1
   ) {
      this(
         arg0_m911d7db2bfcc0fc1,
         arg1_m911d7db2bfcc0fc1,
         Optional.empty(),
         arg2_m911d7db2bfcc0fc1,
         arg3_m911d7db2bfcc0fc1,
         arg4_m911d7db2bfcc0fc1,
         Optional.of(arg5_m911d7db2bfcc0fc1),
         80,
         List.of(),
         DEFAULT_DIMENSION_PADDING,
         DEFAULT_LIQUID_SETTINGS
      );
   }

   public JigsawStructure(
      Structure.StructureSettings arg0_m9942b80008974e25,
      Holder<StructureTemplatePool> arg1_m9942b80008974e25,
      int arg2_m9942b80008974e25,
      HeightProvider arg3_m9942b80008974e25,
      boolean arg4_m9942b80008974e25
   ) {
      this(
         arg0_m9942b80008974e25,
         arg1_m9942b80008974e25,
         Optional.empty(),
         arg2_m9942b80008974e25,
         arg3_m9942b80008974e25,
         arg4_m9942b80008974e25,
         Optional.empty(),
         80,
         List.of(),
         DEFAULT_DIMENSION_PADDING,
         DEFAULT_LIQUID_SETTINGS
      );
   }
}
