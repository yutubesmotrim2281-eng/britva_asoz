package net.minecraft.world.level.levelgen.structure.structures;

import com.google.common.collect.ImmutableList;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

public class RuinedPortalStructure extends Structure {
   private static final String[] STRUCTURE_LOCATION_PORTALS = new String[]{
      "ruined_portal/portal_1",
      "ruined_portal/portal_2",
      "ruined_portal/portal_3",
      "ruined_portal/portal_4",
      "ruined_portal/portal_5",
      "ruined_portal/portal_6",
      "ruined_portal/portal_7",
      "ruined_portal/portal_8",
      "ruined_portal/portal_9",
      "ruined_portal/portal_10"
   };
   private static final String[] STRUCTURE_LOCATION_GIANT_PORTALS = new String[]{
      "ruined_portal/giant_portal_1", "ruined_portal/giant_portal_2", "ruined_portal/giant_portal_3"
   };
   private static final float PROBABILITY_OF_GIANT_PORTAL = 0.05F;
   private static final int MIN_Y_INDEX = 15;
   private final List<RuinedPortalStructure.Setup> setups;
   public static final MapCodec<RuinedPortalStructure> CODEC = RecordCodecBuilder.mapCodec(
      arg0_mef7e4534c4f53d67 -> arg0_mef7e4534c4f53d67.group(
            settingsCodec(arg0_mef7e4534c4f53d67),
            ExtraCodecs.nonEmptyList(RuinedPortalStructure.Setup.CODEC.listOf())
               .fieldOf("setups")
               .forGetter(arg0_md8e071228eb4e68a -> arg0_md8e071228eb4e68a.setups)
         )
         .apply(arg0_mef7e4534c4f53d67, RuinedPortalStructure::new)
   );

   public RuinedPortalStructure(Structure.StructureSettings arg0_mdb21e921c97e7395, RuinedPortalStructure.Setup arg1_mdb21e921c97e7395) {
      this(arg0_mdb21e921c97e7395, List.of(arg1_mdb21e921c97e7395));
   }

   @Override
   public Optional<Structure.GenerationStub> findGenerationPoint(Structure.GenerationContext arg0_m1e8accbf007e6ad9) {
      RuinedPortalPiece.Properties local2_1_m1e8accbf007e6ad9 = new RuinedPortalPiece.Properties();
      WorldgenRandom local3_2_m1e8accbf007e6ad9 = arg0_m1e8accbf007e6ad9.random();
      RuinedPortalStructure.Setup local4_3_m1e8accbf007e6ad9 = null;
      if (this.setups.size() > 1) {
         float local5_4_m1e8accbf007e6ad9 = 0.0F;

         for (RuinedPortalStructure.Setup local7_6_m1e8accbf007e6ad9 : this.setups) {
            local5_4_m1e8accbf007e6ad9 += local7_6_m1e8accbf007e6ad9.weight();
         }

         float local6_9_m1e8accbf007e6ad9 = local3_2_m1e8accbf007e6ad9.nextFloat();

         for (RuinedPortalStructure.Setup local8_11_m1e8accbf007e6ad9 : this.setups) {
            local6_9_m1e8accbf007e6ad9 -= local8_11_m1e8accbf007e6ad9.weight() / local5_4_m1e8accbf007e6ad9;
            if (local6_9_m1e8accbf007e6ad9 < 0.0F) {
               local4_3_m1e8accbf007e6ad9 = local8_11_m1e8accbf007e6ad9;
               break;
            }
         }
      } else {
         local4_3_m1e8accbf007e6ad9 = this.setups.get(0);
      }

      if (local4_3_m1e8accbf007e6ad9 == null) {
         throw new IllegalStateException();
      }

      RuinedPortalStructure.Setup local5_17_m1e8accbf007e6ad9 = local4_3_m1e8accbf007e6ad9;
      local2_1_m1e8accbf007e6ad9.airPocket = sample(local3_2_m1e8accbf007e6ad9, local5_17_m1e8accbf007e6ad9.airPocketProbability());
      local2_1_m1e8accbf007e6ad9.mossiness = local5_17_m1e8accbf007e6ad9.mossiness();
      local2_1_m1e8accbf007e6ad9.overgrown = local5_17_m1e8accbf007e6ad9.overgrown();
      local2_1_m1e8accbf007e6ad9.vines = local5_17_m1e8accbf007e6ad9.vines();
      local2_1_m1e8accbf007e6ad9.replaceWithBlackstone = local5_17_m1e8accbf007e6ad9.replaceWithBlackstone();
      ResourceLocation local6_18_m1e8accbf007e6ad9;
      if (local3_2_m1e8accbf007e6ad9.nextFloat() < 0.05F) {
         local6_18_m1e8accbf007e6ad9 = ResourceLocation.withDefaultNamespace(
            STRUCTURE_LOCATION_GIANT_PORTALS[local3_2_m1e8accbf007e6ad9.nextInt(STRUCTURE_LOCATION_GIANT_PORTALS.length)]
         );
      } else {
         local6_18_m1e8accbf007e6ad9 = ResourceLocation.withDefaultNamespace(
            STRUCTURE_LOCATION_PORTALS[local3_2_m1e8accbf007e6ad9.nextInt(STRUCTURE_LOCATION_PORTALS.length)]
         );
      }

      StructureTemplate local7_21_m1e8accbf007e6ad9 = arg0_m1e8accbf007e6ad9.structureTemplateManager().getOrCreate(local6_18_m1e8accbf007e6ad9);
      Rotation local8_22_m1e8accbf007e6ad9 = Util.getRandom(Rotation.values(), local3_2_m1e8accbf007e6ad9);
      Mirror local9_25_m1e8accbf007e6ad9 = local3_2_m1e8accbf007e6ad9.nextFloat() < 0.5F ? Mirror.NONE : Mirror.FRONT_BACK;
      BlockPos local10_26_m1e8accbf007e6ad9 = new BlockPos(
         local7_21_m1e8accbf007e6ad9.getSize().getX() / 2, 0, local7_21_m1e8accbf007e6ad9.getSize().getZ() / 2
      );
      ChunkGenerator local11_27_m1e8accbf007e6ad9 = arg0_m1e8accbf007e6ad9.chunkGenerator();
      LevelHeightAccessor local12_28_m1e8accbf007e6ad9 = arg0_m1e8accbf007e6ad9.heightAccessor();
      RandomState local13_29_m1e8accbf007e6ad9 = arg0_m1e8accbf007e6ad9.randomState();
      BlockPos local14_30_m1e8accbf007e6ad9 = arg0_m1e8accbf007e6ad9.chunkPos().getWorldPosition();
      BoundingBox local15_31_m1e8accbf007e6ad9 = local7_21_m1e8accbf007e6ad9.getBoundingBox(
         local14_30_m1e8accbf007e6ad9, local8_22_m1e8accbf007e6ad9, local10_26_m1e8accbf007e6ad9, local9_25_m1e8accbf007e6ad9
      );
      BlockPos local16_32_m1e8accbf007e6ad9 = local15_31_m1e8accbf007e6ad9.getCenter();
      int local17_33_m1e8accbf007e6ad9 = local11_27_m1e8accbf007e6ad9.getBaseHeight(
            local16_32_m1e8accbf007e6ad9.getX(),
            local16_32_m1e8accbf007e6ad9.getZ(),
            RuinedPortalPiece.getHeightMapType(local5_17_m1e8accbf007e6ad9.placement()),
            local12_28_m1e8accbf007e6ad9,
            local13_29_m1e8accbf007e6ad9
         )
         - 1;
      int local18_34_m1e8accbf007e6ad9 = findSuitableY(
         local3_2_m1e8accbf007e6ad9,
         local11_27_m1e8accbf007e6ad9,
         local5_17_m1e8accbf007e6ad9.placement(),
         local2_1_m1e8accbf007e6ad9.airPocket,
         local17_33_m1e8accbf007e6ad9,
         local15_31_m1e8accbf007e6ad9.getYSpan(),
         local15_31_m1e8accbf007e6ad9,
         local12_28_m1e8accbf007e6ad9,
         local13_29_m1e8accbf007e6ad9
      );
      BlockPos local19_35_m1e8accbf007e6ad9 = new BlockPos(
         local14_30_m1e8accbf007e6ad9.getX(), local18_34_m1e8accbf007e6ad9, local14_30_m1e8accbf007e6ad9.getZ()
      );
      return Optional.of(
         new Structure.GenerationStub(
            local19_35_m1e8accbf007e6ad9,
            arg11_m273d5a16d223a3f7 -> {
               if (local5_17_m1e8accbf007e6ad9.canBeCold()) {
                  local2_1_m1e8accbf007e6ad9.cold = isCold(
                     local19_35_m1e8accbf007e6ad9,
                     arg0_m1e8accbf007e6ad9.chunkGenerator()
                        .getBiomeSource()
                        .getNoiseBiome(
                           QuartPos.fromBlock(local19_35_m1e8accbf007e6ad9.getX()),
                           QuartPos.fromBlock(local19_35_m1e8accbf007e6ad9.getY()),
                           QuartPos.fromBlock(local19_35_m1e8accbf007e6ad9.getZ()),
                           local13_29_m1e8accbf007e6ad9.sampler()
                        ),
                     local11_27_m1e8accbf007e6ad9.getSeaLevel()
                  );
               }

               arg11_m273d5a16d223a3f7.addPiece(
                  new RuinedPortalPiece(
                     arg0_m1e8accbf007e6ad9.structureTemplateManager(),
                     local19_35_m1e8accbf007e6ad9,
                     local5_17_m1e8accbf007e6ad9.placement(),
                     local2_1_m1e8accbf007e6ad9,
                     local6_18_m1e8accbf007e6ad9,
                     local7_21_m1e8accbf007e6ad9,
                     local8_22_m1e8accbf007e6ad9,
                     local9_25_m1e8accbf007e6ad9,
                     local10_26_m1e8accbf007e6ad9
                  )
               );
            }
         )
      );
   }

   public RuinedPortalStructure(Structure.StructureSettings arg0_mc2c396e929a71bd3, List<RuinedPortalStructure.Setup> arg1_mc2c396e929a71bd3) {
      super(arg0_mc2c396e929a71bd3);
      this.setups = arg1_mc2c396e929a71bd3;
   }

   @Override
   public StructureType<?> type() {
      return StructureType.RUINED_PORTAL;
   }

   private static boolean isCold(BlockPos arg0_mc676916eb3945f5f, Holder<Biome> arg1_mc676916eb3945f5f, int arg2_mc676916eb3945f5f) {
      return arg1_mc676916eb3945f5f.value().coldEnoughToSnow(arg0_mc676916eb3945f5f, arg2_mc676916eb3945f5f);
   }

   private static int getRandomWithinInterval(RandomSource arg0_mc2c20f80ed2c14c8, int arg1_mc2c20f80ed2c14c8, int arg2_mc2c20f80ed2c14c8) {
      return arg1_mc2c20f80ed2c14c8 < arg2_mc2c20f80ed2c14c8
         ? Mth.randomBetweenInclusive(arg0_mc2c20f80ed2c14c8, arg1_mc2c20f80ed2c14c8, arg2_mc2c20f80ed2c14c8)
         : arg2_mc2c20f80ed2c14c8;
   }

   private static int findSuitableY(
      RandomSource arg0_mf76e04fd4bf32aed,
      ChunkGenerator arg1_mf76e04fd4bf32aed,
      RuinedPortalPiece.VerticalPlacement arg2_mf76e04fd4bf32aed,
      boolean arg3_mf76e04fd4bf32aed,
      int arg4_mf76e04fd4bf32aed,
      int arg5_mf76e04fd4bf32aed,
      BoundingBox arg6_mf76e04fd4bf32aed,
      LevelHeightAccessor arg7_mf76e04fd4bf32aed,
      RandomState arg8_mf76e04fd4bf32aed
   ) {
      int local9_1_mf76e04fd4bf32aed = arg7_mf76e04fd4bf32aed.getMinY() + 15;
      int local10_2_mf76e04fd4bf32aed;
      if (arg2_mf76e04fd4bf32aed == RuinedPortalPiece.VerticalPlacement.IN_NETHER) {
         if (arg3_mf76e04fd4bf32aed) {
            local10_2_mf76e04fd4bf32aed = Mth.randomBetweenInclusive(arg0_mf76e04fd4bf32aed, 32, 100);
         } else if (arg0_mf76e04fd4bf32aed.nextFloat() < 0.5F) {
            local10_2_mf76e04fd4bf32aed = Mth.randomBetweenInclusive(arg0_mf76e04fd4bf32aed, 27, 29);
         } else {
            local10_2_mf76e04fd4bf32aed = Mth.randomBetweenInclusive(arg0_mf76e04fd4bf32aed, 29, 100);
         }
      } else if (arg2_mf76e04fd4bf32aed == RuinedPortalPiece.VerticalPlacement.IN_MOUNTAIN) {
         int local11_8_mf76e04fd4bf32aed = arg4_mf76e04fd4bf32aed - arg5_mf76e04fd4bf32aed;
         local10_2_mf76e04fd4bf32aed = getRandomWithinInterval(arg0_mf76e04fd4bf32aed, 70, local11_8_mf76e04fd4bf32aed);
      } else if (arg2_mf76e04fd4bf32aed == RuinedPortalPiece.VerticalPlacement.UNDERGROUND) {
         int local11_11_mf76e04fd4bf32aed = arg4_mf76e04fd4bf32aed - arg5_mf76e04fd4bf32aed;
         local10_2_mf76e04fd4bf32aed = getRandomWithinInterval(arg0_mf76e04fd4bf32aed, local9_1_mf76e04fd4bf32aed, local11_11_mf76e04fd4bf32aed);
      } else if (arg2_mf76e04fd4bf32aed == RuinedPortalPiece.VerticalPlacement.PARTLY_BURIED) {
         local10_2_mf76e04fd4bf32aed = arg4_mf76e04fd4bf32aed - arg5_mf76e04fd4bf32aed + Mth.randomBetweenInclusive(arg0_mf76e04fd4bf32aed, 2, 8);
      } else {
         local10_2_mf76e04fd4bf32aed = arg4_mf76e04fd4bf32aed;
      }

      List<BlockPos> local11_17_mf76e04fd4bf32aed = ImmutableList.of(
         new BlockPos(arg6_mf76e04fd4bf32aed.minX(), 0, arg6_mf76e04fd4bf32aed.minZ()),
         new BlockPos(arg6_mf76e04fd4bf32aed.maxX(), 0, arg6_mf76e04fd4bf32aed.minZ()),
         new BlockPos(arg6_mf76e04fd4bf32aed.minX(), 0, arg6_mf76e04fd4bf32aed.maxZ()),
         new BlockPos(arg6_mf76e04fd4bf32aed.maxX(), 0, arg6_mf76e04fd4bf32aed.maxZ())
      );
      List<NoiseColumn> local12_18_mf76e04fd4bf32aed = local11_17_mf76e04fd4bf32aed.stream()
         .map(
            arg3_mad5365c9cfe6d696 -> arg1_mf76e04fd4bf32aed.getBaseColumn(
               arg3_mad5365c9cfe6d696.getX(), arg3_mad5365c9cfe6d696.getZ(), arg7_mf76e04fd4bf32aed, arg8_mf76e04fd4bf32aed
            )
         )
         .collect(Collectors.toList());
      Heightmap.Types local13_21_mf76e04fd4bf32aed = arg2_mf76e04fd4bf32aed == RuinedPortalPiece.VerticalPlacement.ON_OCEAN_FLOOR
         ? Heightmap.Types.OCEAN_FLOOR_WG
         : Heightmap.Types.WORLD_SURFACE_WG;

      int local14_22_mf76e04fd4bf32aed;
      for (local14_22_mf76e04fd4bf32aed = local10_2_mf76e04fd4bf32aed;
         local14_22_mf76e04fd4bf32aed > local9_1_mf76e04fd4bf32aed;
         local14_22_mf76e04fd4bf32aed--
      ) {
         int local15_23_mf76e04fd4bf32aed = 0;

         for (NoiseColumn local17_25_mf76e04fd4bf32aed : local12_18_mf76e04fd4bf32aed) {
            BlockState local18_26_mf76e04fd4bf32aed = local17_25_mf76e04fd4bf32aed.getBlock(local14_22_mf76e04fd4bf32aed);
            if (local13_21_mf76e04fd4bf32aed.isOpaque().test(local18_26_mf76e04fd4bf32aed)) {
               if (++local15_23_mf76e04fd4bf32aed == 3) {
                  return local14_22_mf76e04fd4bf32aed;
               }
            }
         }
      }

      return local14_22_mf76e04fd4bf32aed;
   }

   private static boolean sample(WorldgenRandom arg0_mc9a5a54c942d9320, float arg1_mc9a5a54c942d9320) {
      if (arg1_mc9a5a54c942d9320 == 0.0F) {
         return false;
      } else {
         return arg1_mc9a5a54c942d9320 == 1.0F ? true : arg0_mc9a5a54c942d9320.nextFloat() < arg1_mc9a5a54c942d9320;
      }
   }

   public record Setup(
      RuinedPortalPiece.VerticalPlacement placement,
      float airPocketProbability,
      float mossiness,
      boolean overgrown,
      boolean vines,
      boolean canBeCold,
      boolean replaceWithBlackstone,
      float weight
   ) {
      public static final Codec<RuinedPortalStructure.Setup> CODEC = RecordCodecBuilder.create(
         arg0_ma95560b3009243aa -> arg0_ma95560b3009243aa.group(
               RuinedPortalPiece.VerticalPlacement.CODEC.fieldOf("placement").forGetter(RuinedPortalStructure.Setup::placement),
               Codec.floatRange(0.0F, 1.0F).fieldOf("air_pocket_probability").forGetter(RuinedPortalStructure.Setup::airPocketProbability),
               Codec.floatRange(0.0F, 1.0F).fieldOf("mossiness").forGetter(RuinedPortalStructure.Setup::mossiness),
               Codec.BOOL.fieldOf("overgrown").forGetter(RuinedPortalStructure.Setup::overgrown),
               Codec.BOOL.fieldOf("vines").forGetter(RuinedPortalStructure.Setup::vines),
               Codec.BOOL.fieldOf("can_be_cold").forGetter(RuinedPortalStructure.Setup::canBeCold),
               Codec.BOOL.fieldOf("replace_with_blackstone").forGetter(RuinedPortalStructure.Setup::replaceWithBlackstone),
               ExtraCodecs.POSITIVE_FLOAT.fieldOf("weight").forGetter(RuinedPortalStructure.Setup::weight)
            )
            .apply(arg0_ma95560b3009243aa, RuinedPortalStructure.Setup::new)
      );
   }
}
