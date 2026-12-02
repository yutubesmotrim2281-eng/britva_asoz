package net.minecraft.data.worldgen;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableList.Builder;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Noises;
import net.minecraft.world.level.levelgen.SurfaceRules;
import net.minecraft.world.level.levelgen.VerticalAnchor;

public class SurfaceRuleData {
   private static final SurfaceRules.RuleSource AIR = makeStateRule(Blocks.AIR);
   private static final SurfaceRules.RuleSource BEDROCK = makeStateRule(Blocks.BEDROCK);
   private static final SurfaceRules.RuleSource WHITE_TERRACOTTA = makeStateRule(Blocks.WHITE_TERRACOTTA);
   private static final SurfaceRules.RuleSource ORANGE_TERRACOTTA = makeStateRule(Blocks.ORANGE_TERRACOTTA);
   private static final SurfaceRules.RuleSource TERRACOTTA = makeStateRule(Blocks.TERRACOTTA);
   private static final SurfaceRules.RuleSource RED_SAND = makeStateRule(Blocks.RED_SAND);
   private static final SurfaceRules.RuleSource RED_SANDSTONE = makeStateRule(Blocks.RED_SANDSTONE);
   private static final SurfaceRules.RuleSource STONE = makeStateRule(Blocks.STONE);
   private static final SurfaceRules.RuleSource DEEPSLATE = makeStateRule(Blocks.DEEPSLATE);
   private static final SurfaceRules.RuleSource DIRT = makeStateRule(Blocks.DIRT);
   private static final SurfaceRules.RuleSource PODZOL = makeStateRule(Blocks.PODZOL);
   private static final SurfaceRules.RuleSource COARSE_DIRT = makeStateRule(Blocks.COARSE_DIRT);
   private static final SurfaceRules.RuleSource MYCELIUM = makeStateRule(Blocks.MYCELIUM);
   private static final SurfaceRules.RuleSource GRASS_BLOCK = makeStateRule(Blocks.GRASS_BLOCK);
   private static final SurfaceRules.RuleSource CALCITE = makeStateRule(Blocks.CALCITE);
   private static final SurfaceRules.RuleSource GRAVEL = makeStateRule(Blocks.GRAVEL);
   private static final SurfaceRules.RuleSource SAND = makeStateRule(Blocks.SAND);
   private static final SurfaceRules.RuleSource SANDSTONE = makeStateRule(Blocks.SANDSTONE);
   private static final SurfaceRules.RuleSource PACKED_ICE = makeStateRule(Blocks.PACKED_ICE);
   private static final SurfaceRules.RuleSource SNOW_BLOCK = makeStateRule(Blocks.SNOW_BLOCK);
   private static final SurfaceRules.RuleSource MUD = makeStateRule(Blocks.MUD);
   private static final SurfaceRules.RuleSource POWDER_SNOW = makeStateRule(Blocks.POWDER_SNOW);
   private static final SurfaceRules.RuleSource ICE = makeStateRule(Blocks.ICE);
   private static final SurfaceRules.RuleSource WATER = makeStateRule(Blocks.WATER);
   private static final SurfaceRules.RuleSource LAVA = makeStateRule(Blocks.LAVA);
   private static final SurfaceRules.RuleSource NETHERRACK = makeStateRule(Blocks.NETHERRACK);
   private static final SurfaceRules.RuleSource SOUL_SAND = makeStateRule(Blocks.SOUL_SAND);
   private static final SurfaceRules.RuleSource SOUL_SOIL = makeStateRule(Blocks.SOUL_SOIL);
   private static final SurfaceRules.RuleSource BASALT = makeStateRule(Blocks.BASALT);
   private static final SurfaceRules.RuleSource BLACKSTONE = makeStateRule(Blocks.BLACKSTONE);
   private static final SurfaceRules.RuleSource WARPED_WART_BLOCK = makeStateRule(Blocks.WARPED_WART_BLOCK);
   private static final SurfaceRules.RuleSource WARPED_NYLIUM = makeStateRule(Blocks.WARPED_NYLIUM);
   private static final SurfaceRules.RuleSource NETHER_WART_BLOCK = makeStateRule(Blocks.NETHER_WART_BLOCK);
   private static final SurfaceRules.RuleSource CRIMSON_NYLIUM = makeStateRule(Blocks.CRIMSON_NYLIUM);
   private static final SurfaceRules.RuleSource ENDSTONE = makeStateRule(Blocks.END_STONE);

   public static SurfaceRules.RuleSource air() {
      return AIR;
   }

   public static SurfaceRules.RuleSource nether() {
      SurfaceRules.ConditionSource local0_0_m3e1f23e78b1e5592 = SurfaceRules.yBlockCheck(VerticalAnchor.absolute(31), 0);
      SurfaceRules.ConditionSource local1_1_m3e1f23e78b1e5592 = SurfaceRules.yBlockCheck(VerticalAnchor.absolute(32), 0);
      SurfaceRules.ConditionSource local2_2_m3e1f23e78b1e5592 = SurfaceRules.yStartCheck(VerticalAnchor.absolute(30), 0);
      SurfaceRules.ConditionSource local3_3_m3e1f23e78b1e5592 = SurfaceRules.not(SurfaceRules.yStartCheck(VerticalAnchor.absolute(35), 0));
      SurfaceRules.ConditionSource local4_4_m3e1f23e78b1e5592 = SurfaceRules.yBlockCheck(VerticalAnchor.belowTop(5), 0);
      SurfaceRules.ConditionSource local5_5_m3e1f23e78b1e5592 = SurfaceRules.hole();
      SurfaceRules.ConditionSource local6_6_m3e1f23e78b1e5592 = SurfaceRules.noiseCondition(Noises.SOUL_SAND_LAYER, -0.012);
      SurfaceRules.ConditionSource local7_7_m3e1f23e78b1e5592 = SurfaceRules.noiseCondition(Noises.GRAVEL_LAYER, -0.012);
      SurfaceRules.ConditionSource local8_8_m3e1f23e78b1e5592 = SurfaceRules.noiseCondition(Noises.PATCH, -0.012);
      SurfaceRules.ConditionSource local9_9_m3e1f23e78b1e5592 = SurfaceRules.noiseCondition(Noises.NETHERRACK, 0.54);
      SurfaceRules.ConditionSource local10_10_m3e1f23e78b1e5592 = SurfaceRules.noiseCondition(Noises.NETHER_WART, 1.17);
      SurfaceRules.ConditionSource local11_11_m3e1f23e78b1e5592 = SurfaceRules.noiseCondition(Noises.NETHER_STATE_SELECTOR, 0.0);
      SurfaceRules.RuleSource local12_12_m3e1f23e78b1e5592 = SurfaceRules.ifTrue(
         local8_8_m3e1f23e78b1e5592, SurfaceRules.ifTrue(local2_2_m3e1f23e78b1e5592, SurfaceRules.ifTrue(local3_3_m3e1f23e78b1e5592, GRAVEL))
      );
      return SurfaceRules.sequence(
         SurfaceRules.ifTrue(SurfaceRules.verticalGradient("bedrock_floor", VerticalAnchor.bottom(), VerticalAnchor.aboveBottom(5)), BEDROCK),
         SurfaceRules.ifTrue(SurfaceRules.not(SurfaceRules.verticalGradient("bedrock_roof", VerticalAnchor.belowTop(5), VerticalAnchor.top())), BEDROCK),
         SurfaceRules.ifTrue(local4_4_m3e1f23e78b1e5592, NETHERRACK),
         SurfaceRules.ifTrue(
            SurfaceRules.isBiome(Biomes.BASALT_DELTAS),
            SurfaceRules.sequence(
               SurfaceRules.ifTrue(SurfaceRules.UNDER_CEILING, BASALT),
               SurfaceRules.ifTrue(
                  SurfaceRules.UNDER_FLOOR,
                  SurfaceRules.sequence(local12_12_m3e1f23e78b1e5592, SurfaceRules.ifTrue(local11_11_m3e1f23e78b1e5592, BASALT), BLACKSTONE)
               )
            )
         ),
         SurfaceRules.ifTrue(
            SurfaceRules.isBiome(Biomes.SOUL_SAND_VALLEY),
            SurfaceRules.sequence(
               SurfaceRules.ifTrue(SurfaceRules.UNDER_CEILING, SurfaceRules.sequence(SurfaceRules.ifTrue(local11_11_m3e1f23e78b1e5592, SOUL_SAND), SOUL_SOIL)),
               SurfaceRules.ifTrue(
                  SurfaceRules.UNDER_FLOOR,
                  SurfaceRules.sequence(local12_12_m3e1f23e78b1e5592, SurfaceRules.ifTrue(local11_11_m3e1f23e78b1e5592, SOUL_SAND), SOUL_SOIL)
               )
            )
         ),
         SurfaceRules.ifTrue(
            SurfaceRules.ON_FLOOR,
            SurfaceRules.sequence(
               SurfaceRules.ifTrue(SurfaceRules.not(local1_1_m3e1f23e78b1e5592), SurfaceRules.ifTrue(local5_5_m3e1f23e78b1e5592, LAVA)),
               SurfaceRules.ifTrue(
                  SurfaceRules.isBiome(Biomes.WARPED_FOREST),
                  SurfaceRules.ifTrue(
                     SurfaceRules.not(local9_9_m3e1f23e78b1e5592),
                     SurfaceRules.ifTrue(
                        local0_0_m3e1f23e78b1e5592, SurfaceRules.sequence(SurfaceRules.ifTrue(local10_10_m3e1f23e78b1e5592, WARPED_WART_BLOCK), WARPED_NYLIUM)
                     )
                  )
               ),
               SurfaceRules.ifTrue(
                  SurfaceRules.isBiome(Biomes.CRIMSON_FOREST),
                  SurfaceRules.ifTrue(
                     SurfaceRules.not(local9_9_m3e1f23e78b1e5592),
                     SurfaceRules.ifTrue(
                        local0_0_m3e1f23e78b1e5592, SurfaceRules.sequence(SurfaceRules.ifTrue(local10_10_m3e1f23e78b1e5592, NETHER_WART_BLOCK), CRIMSON_NYLIUM)
                     )
                  )
               )
            )
         ),
         SurfaceRules.ifTrue(
            SurfaceRules.isBiome(Biomes.NETHER_WASTES),
            SurfaceRules.sequence(
               SurfaceRules.ifTrue(
                  SurfaceRules.UNDER_FLOOR,
                  SurfaceRules.ifTrue(
                     local6_6_m3e1f23e78b1e5592,
                     SurfaceRules.sequence(
                        SurfaceRules.ifTrue(
                           SurfaceRules.not(local5_5_m3e1f23e78b1e5592),
                           SurfaceRules.ifTrue(local2_2_m3e1f23e78b1e5592, SurfaceRules.ifTrue(local3_3_m3e1f23e78b1e5592, SOUL_SAND))
                        ),
                        NETHERRACK
                     )
                  )
               ),
               SurfaceRules.ifTrue(
                  SurfaceRules.ON_FLOOR,
                  SurfaceRules.ifTrue(
                     local0_0_m3e1f23e78b1e5592,
                     SurfaceRules.ifTrue(
                        local3_3_m3e1f23e78b1e5592,
                        SurfaceRules.ifTrue(
                           local7_7_m3e1f23e78b1e5592,
                           SurfaceRules.sequence(
                              SurfaceRules.ifTrue(local1_1_m3e1f23e78b1e5592, GRAVEL),
                              SurfaceRules.ifTrue(SurfaceRules.not(local5_5_m3e1f23e78b1e5592), GRAVEL)
                           )
                        )
                     )
                  )
               )
            )
         ),
         NETHERRACK
      );
   }

   public static SurfaceRules.RuleSource overworldLike(boolean arg0_me030769aedb31515, boolean arg1_me030769aedb31515, boolean arg2_me030769aedb31515) {
      SurfaceRules.ConditionSource local3_1_me030769aedb31515 = SurfaceRules.yBlockCheck(VerticalAnchor.absolute(97), 2);
      SurfaceRules.ConditionSource local4_2_me030769aedb31515 = SurfaceRules.yBlockCheck(VerticalAnchor.absolute(256), 0);
      SurfaceRules.ConditionSource local5_3_me030769aedb31515 = SurfaceRules.yStartCheck(VerticalAnchor.absolute(63), -1);
      SurfaceRules.ConditionSource local6_4_me030769aedb31515 = SurfaceRules.yStartCheck(VerticalAnchor.absolute(74), 1);
      SurfaceRules.ConditionSource local7_5_me030769aedb31515 = SurfaceRules.yBlockCheck(VerticalAnchor.absolute(60), 0);
      SurfaceRules.ConditionSource local8_6_me030769aedb31515 = SurfaceRules.yBlockCheck(VerticalAnchor.absolute(62), 0);
      SurfaceRules.ConditionSource local9_7_me030769aedb31515 = SurfaceRules.yBlockCheck(VerticalAnchor.absolute(63), 0);
      SurfaceRules.ConditionSource local10_8_me030769aedb31515 = SurfaceRules.waterBlockCheck(-1, 0);
      SurfaceRules.ConditionSource local11_9_me030769aedb31515 = SurfaceRules.waterBlockCheck(0, 0);
      SurfaceRules.ConditionSource local12_10_me030769aedb31515 = SurfaceRules.waterStartCheck(-6, -1);
      SurfaceRules.ConditionSource local13_11_me030769aedb31515 = SurfaceRules.hole();
      SurfaceRules.ConditionSource local14_12_me030769aedb31515 = SurfaceRules.isBiome(Biomes.FROZEN_OCEAN, Biomes.DEEP_FROZEN_OCEAN);
      SurfaceRules.ConditionSource local15_13_me030769aedb31515 = SurfaceRules.steep();
      SurfaceRules.RuleSource local16_14_me030769aedb31515 = SurfaceRules.sequence(SurfaceRules.ifTrue(local11_9_me030769aedb31515, GRASS_BLOCK), DIRT);
      SurfaceRules.RuleSource local17_15_me030769aedb31515 = SurfaceRules.sequence(SurfaceRules.ifTrue(SurfaceRules.ON_CEILING, SANDSTONE), SAND);
      SurfaceRules.RuleSource local18_16_me030769aedb31515 = SurfaceRules.sequence(SurfaceRules.ifTrue(SurfaceRules.ON_CEILING, STONE), GRAVEL);
      SurfaceRules.ConditionSource local19_17_me030769aedb31515 = SurfaceRules.isBiome(Biomes.WARM_OCEAN, Biomes.BEACH, Biomes.SNOWY_BEACH);
      SurfaceRules.ConditionSource local20_18_me030769aedb31515 = SurfaceRules.isBiome(Biomes.DESERT);
      SurfaceRules.RuleSource local21_19_me030769aedb31515 = SurfaceRules.sequence(
         SurfaceRules.ifTrue(
            SurfaceRules.isBiome(Biomes.STONY_PEAKS),
            SurfaceRules.sequence(SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.CALCITE, -0.0125, 0.0125), CALCITE), STONE)
         ),
         SurfaceRules.ifTrue(
            SurfaceRules.isBiome(Biomes.STONY_SHORE),
            SurfaceRules.sequence(SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.GRAVEL, -0.05, 0.05), local18_16_me030769aedb31515), STONE)
         ),
         SurfaceRules.ifTrue(SurfaceRules.isBiome(Biomes.WINDSWEPT_HILLS), SurfaceRules.ifTrue(surfaceNoiseAbove(1.0), STONE)),
         SurfaceRules.ifTrue(local19_17_me030769aedb31515, local17_15_me030769aedb31515),
         SurfaceRules.ifTrue(local20_18_me030769aedb31515, local17_15_me030769aedb31515),
         SurfaceRules.ifTrue(SurfaceRules.isBiome(Biomes.DRIPSTONE_CAVES), STONE)
      );
      SurfaceRules.RuleSource local22_20_me030769aedb31515 = SurfaceRules.ifTrue(
         SurfaceRules.noiseCondition(Noises.POWDER_SNOW, 0.45, 0.58), SurfaceRules.ifTrue(local11_9_me030769aedb31515, POWDER_SNOW)
      );
      SurfaceRules.RuleSource local23_21_me030769aedb31515 = SurfaceRules.ifTrue(
         SurfaceRules.noiseCondition(Noises.POWDER_SNOW, 0.35, 0.6), SurfaceRules.ifTrue(local11_9_me030769aedb31515, POWDER_SNOW)
      );
      SurfaceRules.RuleSource local24_22_me030769aedb31515 = SurfaceRules.sequence(
         SurfaceRules.ifTrue(
            SurfaceRules.isBiome(Biomes.FROZEN_PEAKS),
            SurfaceRules.sequence(
               SurfaceRules.ifTrue(local15_13_me030769aedb31515, PACKED_ICE),
               SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.PACKED_ICE, -0.5, 0.2), PACKED_ICE),
               SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.ICE, -0.0625, 0.025), ICE),
               SurfaceRules.ifTrue(local11_9_me030769aedb31515, SNOW_BLOCK)
            )
         ),
         SurfaceRules.ifTrue(
            SurfaceRules.isBiome(Biomes.SNOWY_SLOPES),
            SurfaceRules.sequence(
               SurfaceRules.ifTrue(local15_13_me030769aedb31515, STONE),
               local22_20_me030769aedb31515,
               SurfaceRules.ifTrue(local11_9_me030769aedb31515, SNOW_BLOCK)
            )
         ),
         SurfaceRules.ifTrue(SurfaceRules.isBiome(Biomes.JAGGED_PEAKS), STONE),
         SurfaceRules.ifTrue(SurfaceRules.isBiome(Biomes.GROVE), SurfaceRules.sequence(local22_20_me030769aedb31515, DIRT)),
         local21_19_me030769aedb31515,
         SurfaceRules.ifTrue(SurfaceRules.isBiome(Biomes.WINDSWEPT_SAVANNA), SurfaceRules.ifTrue(surfaceNoiseAbove(1.75), STONE)),
         SurfaceRules.ifTrue(
            SurfaceRules.isBiome(Biomes.WINDSWEPT_GRAVELLY_HILLS),
            SurfaceRules.sequence(
               SurfaceRules.ifTrue(surfaceNoiseAbove(2.0), local18_16_me030769aedb31515),
               SurfaceRules.ifTrue(surfaceNoiseAbove(1.0), STONE),
               SurfaceRules.ifTrue(surfaceNoiseAbove(-1.0), DIRT),
               local18_16_me030769aedb31515
            )
         ),
         SurfaceRules.ifTrue(SurfaceRules.isBiome(Biomes.MANGROVE_SWAMP), MUD),
         DIRT
      );
      SurfaceRules.RuleSource local25_23_me030769aedb31515 = SurfaceRules.sequence(
         SurfaceRules.ifTrue(
            SurfaceRules.isBiome(Biomes.FROZEN_PEAKS),
            SurfaceRules.sequence(
               SurfaceRules.ifTrue(local15_13_me030769aedb31515, PACKED_ICE),
               SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.PACKED_ICE, 0.0, 0.2), PACKED_ICE),
               SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.ICE, 0.0, 0.025), ICE),
               SurfaceRules.ifTrue(local11_9_me030769aedb31515, SNOW_BLOCK)
            )
         ),
         SurfaceRules.ifTrue(
            SurfaceRules.isBiome(Biomes.SNOWY_SLOPES),
            SurfaceRules.sequence(
               SurfaceRules.ifTrue(local15_13_me030769aedb31515, STONE),
               local23_21_me030769aedb31515,
               SurfaceRules.ifTrue(local11_9_me030769aedb31515, SNOW_BLOCK)
            )
         ),
         SurfaceRules.ifTrue(
            SurfaceRules.isBiome(Biomes.JAGGED_PEAKS),
            SurfaceRules.sequence(SurfaceRules.ifTrue(local15_13_me030769aedb31515, STONE), SurfaceRules.ifTrue(local11_9_me030769aedb31515, SNOW_BLOCK))
         ),
         SurfaceRules.ifTrue(
            SurfaceRules.isBiome(Biomes.GROVE),
            SurfaceRules.sequence(local23_21_me030769aedb31515, SurfaceRules.ifTrue(local11_9_me030769aedb31515, SNOW_BLOCK))
         ),
         local21_19_me030769aedb31515,
         SurfaceRules.ifTrue(
            SurfaceRules.isBiome(Biomes.WINDSWEPT_SAVANNA),
            SurfaceRules.sequence(SurfaceRules.ifTrue(surfaceNoiseAbove(1.75), STONE), SurfaceRules.ifTrue(surfaceNoiseAbove(-0.5), COARSE_DIRT))
         ),
         SurfaceRules.ifTrue(
            SurfaceRules.isBiome(Biomes.WINDSWEPT_GRAVELLY_HILLS),
            SurfaceRules.sequence(
               SurfaceRules.ifTrue(surfaceNoiseAbove(2.0), local18_16_me030769aedb31515),
               SurfaceRules.ifTrue(surfaceNoiseAbove(1.0), STONE),
               SurfaceRules.ifTrue(surfaceNoiseAbove(-1.0), local16_14_me030769aedb31515),
               local18_16_me030769aedb31515
            )
         ),
         SurfaceRules.ifTrue(
            SurfaceRules.isBiome(Biomes.OLD_GROWTH_PINE_TAIGA, Biomes.OLD_GROWTH_SPRUCE_TAIGA),
            SurfaceRules.sequence(SurfaceRules.ifTrue(surfaceNoiseAbove(1.75), COARSE_DIRT), SurfaceRules.ifTrue(surfaceNoiseAbove(-0.95), PODZOL))
         ),
         SurfaceRules.ifTrue(SurfaceRules.isBiome(Biomes.ICE_SPIKES), SurfaceRules.ifTrue(local11_9_me030769aedb31515, SNOW_BLOCK)),
         SurfaceRules.ifTrue(SurfaceRules.isBiome(Biomes.MANGROVE_SWAMP), MUD),
         SurfaceRules.ifTrue(SurfaceRules.isBiome(Biomes.MUSHROOM_FIELDS), MYCELIUM),
         local16_14_me030769aedb31515
      );
      SurfaceRules.ConditionSource local26_24_me030769aedb31515 = SurfaceRules.noiseCondition(Noises.SURFACE, -0.909, -0.5454);
      SurfaceRules.ConditionSource local27_25_me030769aedb31515 = SurfaceRules.noiseCondition(Noises.SURFACE, -0.1818, 0.1818);
      SurfaceRules.ConditionSource local28_26_me030769aedb31515 = SurfaceRules.noiseCondition(Noises.SURFACE, 0.5454, 0.909);
      SurfaceRules.RuleSource local29_27_me030769aedb31515 = SurfaceRules.sequence(
         SurfaceRules.ifTrue(
            SurfaceRules.ON_FLOOR,
            SurfaceRules.sequence(
               SurfaceRules.ifTrue(
                  SurfaceRules.isBiome(Biomes.WOODED_BADLANDS),
                  SurfaceRules.ifTrue(
                     local3_1_me030769aedb31515,
                     SurfaceRules.sequence(
                        SurfaceRules.ifTrue(local26_24_me030769aedb31515, COARSE_DIRT),
                        SurfaceRules.ifTrue(local27_25_me030769aedb31515, COARSE_DIRT),
                        SurfaceRules.ifTrue(local28_26_me030769aedb31515, COARSE_DIRT),
                        local16_14_me030769aedb31515
                     )
                  )
               ),
               SurfaceRules.ifTrue(
                  SurfaceRules.isBiome(Biomes.SWAMP),
                  SurfaceRules.ifTrue(
                     local8_6_me030769aedb31515,
                     SurfaceRules.ifTrue(
                        SurfaceRules.not(local9_7_me030769aedb31515), SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.SWAMP, 0.0), WATER)
                     )
                  )
               ),
               SurfaceRules.ifTrue(
                  SurfaceRules.isBiome(Biomes.MANGROVE_SWAMP),
                  SurfaceRules.ifTrue(
                     local7_5_me030769aedb31515,
                     SurfaceRules.ifTrue(
                        SurfaceRules.not(local9_7_me030769aedb31515), SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.SWAMP, 0.0), WATER)
                     )
                  )
               )
            )
         ),
         SurfaceRules.ifTrue(
            SurfaceRules.isBiome(Biomes.BADLANDS, Biomes.ERODED_BADLANDS, Biomes.WOODED_BADLANDS),
            SurfaceRules.sequence(
               SurfaceRules.ifTrue(
                  SurfaceRules.ON_FLOOR,
                  SurfaceRules.sequence(
                     SurfaceRules.ifTrue(local4_2_me030769aedb31515, ORANGE_TERRACOTTA),
                     SurfaceRules.ifTrue(
                        local6_4_me030769aedb31515,
                        SurfaceRules.sequence(
                           SurfaceRules.ifTrue(local26_24_me030769aedb31515, TERRACOTTA),
                           SurfaceRules.ifTrue(local27_25_me030769aedb31515, TERRACOTTA),
                           SurfaceRules.ifTrue(local28_26_me030769aedb31515, TERRACOTTA),
                           SurfaceRules.bandlands()
                        )
                     ),
                     SurfaceRules.ifTrue(
                        local10_8_me030769aedb31515, SurfaceRules.sequence(SurfaceRules.ifTrue(SurfaceRules.ON_CEILING, RED_SANDSTONE), RED_SAND)
                     ),
                     SurfaceRules.ifTrue(SurfaceRules.not(local13_11_me030769aedb31515), ORANGE_TERRACOTTA),
                     SurfaceRules.ifTrue(local12_10_me030769aedb31515, WHITE_TERRACOTTA),
                     local18_16_me030769aedb31515
                  )
               ),
               SurfaceRules.ifTrue(
                  local5_3_me030769aedb31515,
                  SurfaceRules.sequence(
                     SurfaceRules.ifTrue(local9_7_me030769aedb31515, SurfaceRules.ifTrue(SurfaceRules.not(local6_4_me030769aedb31515), ORANGE_TERRACOTTA)),
                     SurfaceRules.bandlands()
                  )
               ),
               SurfaceRules.ifTrue(SurfaceRules.UNDER_FLOOR, SurfaceRules.ifTrue(local12_10_me030769aedb31515, WHITE_TERRACOTTA))
            )
         ),
         SurfaceRules.ifTrue(
            SurfaceRules.ON_FLOOR,
            SurfaceRules.ifTrue(
               local10_8_me030769aedb31515,
               SurfaceRules.sequence(
                  SurfaceRules.ifTrue(
                     local14_12_me030769aedb31515,
                     SurfaceRules.ifTrue(
                        local13_11_me030769aedb31515,
                        SurfaceRules.sequence(
                           SurfaceRules.ifTrue(local11_9_me030769aedb31515, AIR), SurfaceRules.ifTrue(SurfaceRules.temperature(), ICE), WATER
                        )
                     )
                  ),
                  local25_23_me030769aedb31515
               )
            )
         ),
         SurfaceRules.ifTrue(
            local12_10_me030769aedb31515,
            SurfaceRules.sequence(
               SurfaceRules.ifTrue(
                  SurfaceRules.ON_FLOOR, SurfaceRules.ifTrue(local14_12_me030769aedb31515, SurfaceRules.ifTrue(local13_11_me030769aedb31515, WATER))
               ),
               SurfaceRules.ifTrue(SurfaceRules.UNDER_FLOOR, local24_22_me030769aedb31515),
               SurfaceRules.ifTrue(local19_17_me030769aedb31515, SurfaceRules.ifTrue(SurfaceRules.DEEP_UNDER_FLOOR, SANDSTONE)),
               SurfaceRules.ifTrue(local20_18_me030769aedb31515, SurfaceRules.ifTrue(SurfaceRules.VERY_DEEP_UNDER_FLOOR, SANDSTONE))
            )
         ),
         SurfaceRules.ifTrue(
            SurfaceRules.ON_FLOOR,
            SurfaceRules.sequence(
               SurfaceRules.ifTrue(SurfaceRules.isBiome(Biomes.FROZEN_PEAKS, Biomes.JAGGED_PEAKS), STONE),
               SurfaceRules.ifTrue(SurfaceRules.isBiome(Biomes.WARM_OCEAN, Biomes.LUKEWARM_OCEAN, Biomes.DEEP_LUKEWARM_OCEAN), local17_15_me030769aedb31515),
               local18_16_me030769aedb31515
            )
         )
      );
      Builder<SurfaceRules.RuleSource> local30_28_me030769aedb31515 = ImmutableList.builder();
      if (arg1_me030769aedb31515) {
         local30_28_me030769aedb31515.add(
            SurfaceRules.ifTrue(SurfaceRules.not(SurfaceRules.verticalGradient("bedrock_roof", VerticalAnchor.belowTop(5), VerticalAnchor.top())), BEDROCK)
         );
      }

      if (arg2_me030769aedb31515) {
         local30_28_me030769aedb31515.add(
            SurfaceRules.ifTrue(SurfaceRules.verticalGradient("bedrock_floor", VerticalAnchor.bottom(), VerticalAnchor.aboveBottom(5)), BEDROCK)
         );
      }

      SurfaceRules.RuleSource local31_31_me030769aedb31515 = SurfaceRules.ifTrue(SurfaceRules.abovePreliminarySurface(), local29_27_me030769aedb31515);
      local30_28_me030769aedb31515.add(arg0_me030769aedb31515 ? local31_31_me030769aedb31515 : local29_27_me030769aedb31515);
      local30_28_me030769aedb31515.add(
         SurfaceRules.ifTrue(SurfaceRules.verticalGradient("deepslate", VerticalAnchor.absolute(0), VerticalAnchor.absolute(8)), DEEPSLATE)
      );
      return SurfaceRules.sequence(local30_28_me030769aedb31515.build().toArray(SurfaceRules.RuleSource[]::new));
   }

   public static SurfaceRules.RuleSource end() {
      return ENDSTONE;
   }

   private static SurfaceRules.ConditionSource surfaceNoiseAbove(double arg0_meed9eaaef1d0d253) {
      return SurfaceRules.noiseCondition(Noises.SURFACE, arg0_meed9eaaef1d0d253 / 8.25, Double.MAX_VALUE);
   }

   public static SurfaceRules.RuleSource overworld() {
      return overworldLike(true, false, true);
   }

   private static SurfaceRules.RuleSource makeStateRule(Block arg0_m21b95ea93fde988c) {
      return SurfaceRules.state(arg0_m21b95ea93fde988c.defaultBlockState());
   }
}
