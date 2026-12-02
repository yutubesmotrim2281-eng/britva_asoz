package net.minecraft.world.entity.ai.village.poi;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Maps;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;

public class PoiTypes {
   public static final ResourceKey<PoiType> ARMORER = createKey("armorer");
   public static final ResourceKey<PoiType> BUTCHER = createKey("butcher");
   public static final ResourceKey<PoiType> CARTOGRAPHER = createKey("cartographer");
   public static final ResourceKey<PoiType> CLERIC = createKey("cleric");
   public static final ResourceKey<PoiType> FARMER = createKey("farmer");
   public static final ResourceKey<PoiType> FISHERMAN = createKey("fisherman");
   public static final ResourceKey<PoiType> FLETCHER = createKey("fletcher");
   public static final ResourceKey<PoiType> LEATHERWORKER = createKey("leatherworker");
   public static final ResourceKey<PoiType> LIBRARIAN = createKey("librarian");
   public static final ResourceKey<PoiType> MASON = createKey("mason");
   public static final ResourceKey<PoiType> SHEPHERD = createKey("shepherd");
   public static final ResourceKey<PoiType> TOOLSMITH = createKey("toolsmith");
   public static final ResourceKey<PoiType> WEAPONSMITH = createKey("weaponsmith");
   public static final ResourceKey<PoiType> HOME = createKey("home");
   public static final ResourceKey<PoiType> MEETING = createKey("meeting");
   public static final ResourceKey<PoiType> BEEHIVE = createKey("beehive");
   public static final ResourceKey<PoiType> BEE_NEST = createKey("bee_nest");
   public static final ResourceKey<PoiType> NETHER_PORTAL = createKey("nether_portal");
   public static final ResourceKey<PoiType> LODESTONE = createKey("lodestone");
   public static final ResourceKey<PoiType> LIGHTNING_ROD = createKey("lightning_rod");
   private static final Set<BlockState> BEDS = ImmutableList.of(
         Blocks.RED_BED,
         Blocks.BLACK_BED,
         Blocks.BLUE_BED,
         Blocks.BROWN_BED,
         Blocks.CYAN_BED,
         Blocks.GRAY_BED,
         Blocks.GREEN_BED,
         Blocks.LIGHT_BLUE_BED,
         Blocks.LIGHT_GRAY_BED,
         Blocks.LIME_BED,
         Blocks.MAGENTA_BED,
         Blocks.ORANGE_BED,
         Blocks.PINK_BED,
         Blocks.PURPLE_BED,
         Blocks.WHITE_BED,
         Blocks.YELLOW_BED
      )
      .stream()
      .flatMap(arg0_m53e66c3c694c2ffe -> arg0_m53e66c3c694c2ffe.getStateDefinition().getPossibleStates().stream())
      .filter(arg0_m61a759011172870b -> arg0_m61a759011172870b.getValue(BedBlock.PART) == BedPart.HEAD)
      .collect(ImmutableSet.toImmutableSet());
   private static final Set<BlockState> CAULDRONS = ImmutableList.of(Blocks.CAULDRON, Blocks.LAVA_CAULDRON, Blocks.WATER_CAULDRON, Blocks.POWDER_SNOW_CAULDRON)
      .stream()
      .flatMap(arg0_m38a7034339b9c16c -> arg0_m38a7034339b9c16c.getStateDefinition().getPossibleStates().stream())
      .collect(ImmutableSet.toImmutableSet());
   private static final Map<BlockState, Holder<PoiType>> TYPE_BY_STATE = Maps.newHashMap();

   public static boolean hasPoi(BlockState arg0_m3a131a10826aea8c) {
      return TYPE_BY_STATE.containsKey(arg0_m3a131a10826aea8c);
   }

   public static Optional<Holder<PoiType>> forState(BlockState arg0_mca80fd2c4c204b4e) {
      return Optional.ofNullable(TYPE_BY_STATE.get(arg0_mca80fd2c4c204b4e));
   }

   private static PoiType register(
      Registry<PoiType> arg0_m565c16ebc3470c1d,
      ResourceKey<PoiType> arg1_m565c16ebc3470c1d,
      Set<BlockState> arg2_m565c16ebc3470c1d,
      int arg3_m565c16ebc3470c1d,
      int arg4_m565c16ebc3470c1d
   ) {
      PoiType local5_1_m565c16ebc3470c1d = new PoiType(arg2_m565c16ebc3470c1d, arg3_m565c16ebc3470c1d, arg4_m565c16ebc3470c1d);
      Registry.register(arg0_m565c16ebc3470c1d, arg1_m565c16ebc3470c1d, local5_1_m565c16ebc3470c1d);
      registerBlockStates(arg0_m565c16ebc3470c1d.getOrThrow(arg1_m565c16ebc3470c1d), arg2_m565c16ebc3470c1d);
      return local5_1_m565c16ebc3470c1d;
   }

   private static ResourceKey<PoiType> createKey(String arg0_m6d5399ae619975c9) {
      return ResourceKey.create(Registries.POINT_OF_INTEREST_TYPE, ResourceLocation.withDefaultNamespace(arg0_m6d5399ae619975c9));
   }

   private static void registerBlockStates(Holder<PoiType> arg0_m44cf1447a2b3e68d, Set<BlockState> arg1_m44cf1447a2b3e68d) {
      arg1_m44cf1447a2b3e68d.forEach(
         arg1_m327b0eea1023d41b -> {
            Holder<PoiType> local2_1_m327b0eea1023d41b = TYPE_BY_STATE.put(arg1_m327b0eea1023d41b, arg0_m44cf1447a2b3e68d);
            if (local2_1_m327b0eea1023d41b != null) {
               throw (IllegalStateException)Util.pauseInIde(
                  new IllegalStateException(String.format(Locale.ROOT, "%s is defined in more than one PoI type", arg1_m327b0eea1023d41b))
               );
            }
         }
      );
   }

   private static Set<BlockState> getBlockStates(Block arg0_m8c144a9e2d81674f) {
      return ImmutableSet.copyOf(arg0_m8c144a9e2d81674f.getStateDefinition().getPossibleStates());
   }

   public static PoiType bootstrap(Registry<PoiType> arg0_m88d8b8c96d14d611) {
      register(arg0_m88d8b8c96d14d611, ARMORER, getBlockStates(Blocks.BLAST_FURNACE), 1, 1);
      register(arg0_m88d8b8c96d14d611, BUTCHER, getBlockStates(Blocks.SMOKER), 1, 1);
      register(arg0_m88d8b8c96d14d611, CARTOGRAPHER, getBlockStates(Blocks.CARTOGRAPHY_TABLE), 1, 1);
      register(arg0_m88d8b8c96d14d611, CLERIC, getBlockStates(Blocks.BREWING_STAND), 1, 1);
      register(arg0_m88d8b8c96d14d611, FARMER, getBlockStates(Blocks.COMPOSTER), 1, 1);
      register(arg0_m88d8b8c96d14d611, FISHERMAN, getBlockStates(Blocks.BARREL), 1, 1);
      register(arg0_m88d8b8c96d14d611, FLETCHER, getBlockStates(Blocks.FLETCHING_TABLE), 1, 1);
      register(arg0_m88d8b8c96d14d611, LEATHERWORKER, CAULDRONS, 1, 1);
      register(arg0_m88d8b8c96d14d611, LIBRARIAN, getBlockStates(Blocks.LECTERN), 1, 1);
      register(arg0_m88d8b8c96d14d611, MASON, getBlockStates(Blocks.STONECUTTER), 1, 1);
      register(arg0_m88d8b8c96d14d611, SHEPHERD, getBlockStates(Blocks.LOOM), 1, 1);
      register(arg0_m88d8b8c96d14d611, TOOLSMITH, getBlockStates(Blocks.SMITHING_TABLE), 1, 1);
      register(arg0_m88d8b8c96d14d611, WEAPONSMITH, getBlockStates(Blocks.GRINDSTONE), 1, 1);
      register(arg0_m88d8b8c96d14d611, HOME, BEDS, 1, 1);
      register(arg0_m88d8b8c96d14d611, MEETING, getBlockStates(Blocks.BELL), 32, 6);
      register(arg0_m88d8b8c96d14d611, BEEHIVE, getBlockStates(Blocks.BEEHIVE), 0, 1);
      register(arg0_m88d8b8c96d14d611, BEE_NEST, getBlockStates(Blocks.BEE_NEST), 0, 1);
      register(arg0_m88d8b8c96d14d611, NETHER_PORTAL, getBlockStates(Blocks.NETHER_PORTAL), 0, 1);
      register(arg0_m88d8b8c96d14d611, LODESTONE, getBlockStates(Blocks.LODESTONE), 0, 1);
      return register(arg0_m88d8b8c96d14d611, LIGHTNING_ROD, getBlockStates(Blocks.LIGHTNING_ROD), 0, 1);
   }
}
