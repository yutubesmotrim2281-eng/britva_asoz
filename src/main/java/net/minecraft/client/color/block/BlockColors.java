package net.minecraft.client.color.block;

import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Maps;
import java.util.Map;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.core.BlockPos;
import net.minecraft.core.IdMapper;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.ARGB;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.GrassColor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.RedStoneWireBlock;
import net.minecraft.world.level.block.StemBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class BlockColors {
   private static final int DEFAULT = -1;
   public static final int LILY_PAD_IN_WORLD = -14647248;
   public static final int LILY_PAD_DEFAULT = -9321636;
   private final IdMapper<BlockColor> blockColors = new IdMapper<>(32);
   private final Map<Block, Set<Property<?>>> coloringStates = Maps.newHashMap();

   private void addColoringStates(Set<Property<?>> arg0_mc988a5ff1be28c6e, Block... arg1_mc988a5ff1be28c6e) {
      for (Block local6_2_mc988a5ff1be28c6e : arg1_mc988a5ff1be28c6e) {
         this.coloringStates.put(local6_2_mc988a5ff1be28c6e, arg0_mc988a5ff1be28c6e);
      }
   }

   public Set<Property<?>> getColoringProperties(Block arg0_m5539e9a5b5346201) {
      return this.coloringStates.getOrDefault(arg0_m5539e9a5b5346201, ImmutableSet.of());
   }

   private void addColoringState(Property<?> arg0_ma86a569755f3f19f, Block... arg1_ma86a569755f3f19f) {
      this.addColoringStates(ImmutableSet.of(arg0_ma86a569755f3f19f), arg1_ma86a569755f3f19f);
   }

   public int getColor(BlockState arg0_m8a1f3e8a64be5e12, Level arg1_m8a1f3e8a64be5e12, BlockPos arg2_m8a1f3e8a64be5e12) {
      BlockColor local4_1_m8a1f3e8a64be5e12 = this.blockColors.byId(BuiltInRegistries.BLOCK.getId(arg0_m8a1f3e8a64be5e12.getBlock()));
      if (local4_1_m8a1f3e8a64be5e12 != null) {
         return local4_1_m8a1f3e8a64be5e12.getColor(arg0_m8a1f3e8a64be5e12, null, null, 0);
      }

      MapColor local5_3_m8a1f3e8a64be5e12 = arg0_m8a1f3e8a64be5e12.getMapColor(arg1_m8a1f3e8a64be5e12, arg2_m8a1f3e8a64be5e12);
      return local5_3_m8a1f3e8a64be5e12 != null ? local5_3_m8a1f3e8a64be5e12.col : -1;
   }

   public static BlockColors createDefault() {
      BlockColors local0_0_mc4b8c0b7eb7c0f7b = new BlockColors();
      local0_0_mc4b8c0b7eb7c0f7b.register(
         (arg0_m35405fcdf7654252, arg1_m35405fcdf7654252, arg2_m35405fcdf7654252, arg3_m35405fcdf7654252) -> arg1_m35405fcdf7654252 != null
               && arg2_m35405fcdf7654252 != null
            ? BiomeColors.getAverageGrassColor(
               arg1_m35405fcdf7654252,
               arg0_m35405fcdf7654252.getValue(DoublePlantBlock.HALF) == DoubleBlockHalf.UPPER ? arg2_m35405fcdf7654252.below() : arg2_m35405fcdf7654252
            )
            : GrassColor.getDefaultColor(),
         Blocks.LARGE_FERN,
         Blocks.TALL_GRASS
      );
      local0_0_mc4b8c0b7eb7c0f7b.addColoringState(DoublePlantBlock.HALF, Blocks.LARGE_FERN, Blocks.TALL_GRASS);
      local0_0_mc4b8c0b7eb7c0f7b.register(
         (arg0_m8da550379724533f, arg1_m8da550379724533f, arg2_m8da550379724533f, arg3_m8da550379724533f) -> arg1_m8da550379724533f != null
               && arg2_m8da550379724533f != null
            ? BiomeColors.getAverageGrassColor(arg1_m8da550379724533f, arg2_m8da550379724533f)
            : GrassColor.getDefaultColor(),
         Blocks.GRASS_BLOCK,
         Blocks.FERN,
         Blocks.SHORT_GRASS,
         Blocks.POTTED_FERN
      );
      local0_0_mc4b8c0b7eb7c0f7b.register(
         (arg0_mc0061841e95de591, arg1_mc0061841e95de591, arg2_mc0061841e95de591, arg3_mc0061841e95de591) -> {
            if (arg3_mc0061841e95de591 == 0) {
               return -1;
            } else {
               return arg1_mc0061841e95de591 != null && arg2_mc0061841e95de591 != null
                  ? BiomeColors.getAverageGrassColor(arg1_mc0061841e95de591, arg2_mc0061841e95de591)
                  : GrassColor.getDefaultColor();
            }
         },
         Blocks.PINK_PETALS
      );
      local0_0_mc4b8c0b7eb7c0f7b.register(
         (arg0_m5a8d40d608d0984c, arg1_m5a8d40d608d0984c, arg2_m5a8d40d608d0984c, arg3_m5a8d40d608d0984c) -> -10380959, Blocks.SPRUCE_LEAVES
      );
      local0_0_mc4b8c0b7eb7c0f7b.register(
         (arg0_md9d2c7e7107dfe9e, arg1_md9d2c7e7107dfe9e, arg2_md9d2c7e7107dfe9e, arg3_md9d2c7e7107dfe9e) -> -8345771, Blocks.BIRCH_LEAVES
      );
      local0_0_mc4b8c0b7eb7c0f7b.register(
         (arg0_m532ed0f6c75b2aa6, arg1_m532ed0f6c75b2aa6, arg2_m532ed0f6c75b2aa6, arg3_m532ed0f6c75b2aa6) -> arg1_m532ed0f6c75b2aa6 != null
               && arg2_m532ed0f6c75b2aa6 != null
            ? BiomeColors.getAverageFoliageColor(arg1_m532ed0f6c75b2aa6, arg2_m532ed0f6c75b2aa6)
            : -12012264,
         Blocks.OAK_LEAVES,
         Blocks.JUNGLE_LEAVES,
         Blocks.ACACIA_LEAVES,
         Blocks.DARK_OAK_LEAVES,
         Blocks.VINE,
         Blocks.MANGROVE_LEAVES
      );
      local0_0_mc4b8c0b7eb7c0f7b.register(
         (arg0_m69bdd36d3a1831a6, arg1_m69bdd36d3a1831a6, arg2_m69bdd36d3a1831a6, arg3_m69bdd36d3a1831a6) -> arg1_m69bdd36d3a1831a6 != null
               && arg2_m69bdd36d3a1831a6 != null
            ? BiomeColors.getAverageWaterColor(arg1_m69bdd36d3a1831a6, arg2_m69bdd36d3a1831a6)
            : -1,
         Blocks.WATER,
         Blocks.BUBBLE_COLUMN,
         Blocks.WATER_CAULDRON
      );
      local0_0_mc4b8c0b7eb7c0f7b.register(
         (arg0_m1f28192ea45dcf9d, arg1_m1f28192ea45dcf9d, arg2_m1f28192ea45dcf9d, arg3_m1f28192ea45dcf9d) -> RedStoneWireBlock.getColorForPower(
            arg0_m1f28192ea45dcf9d.getValue(RedStoneWireBlock.POWER)
         ),
         Blocks.REDSTONE_WIRE
      );
      local0_0_mc4b8c0b7eb7c0f7b.addColoringState(RedStoneWireBlock.POWER, Blocks.REDSTONE_WIRE);
      local0_0_mc4b8c0b7eb7c0f7b.register(
         (arg0_m0f573667aae1569e, arg1_m0f573667aae1569e, arg2_m0f573667aae1569e, arg3_m0f573667aae1569e) -> arg1_m0f573667aae1569e != null
               && arg2_m0f573667aae1569e != null
            ? BiomeColors.getAverageGrassColor(arg1_m0f573667aae1569e, arg2_m0f573667aae1569e)
            : -1,
         Blocks.SUGAR_CANE
      );
      local0_0_mc4b8c0b7eb7c0f7b.register(
         (arg0_md915e6d444a0ced8, arg1_md915e6d444a0ced8, arg2_md915e6d444a0ced8, arg3_md915e6d444a0ced8) -> -2046180,
         Blocks.ATTACHED_MELON_STEM,
         Blocks.ATTACHED_PUMPKIN_STEM
      );
      local0_0_mc4b8c0b7eb7c0f7b.register((arg0_mb5a85c05957d5bc3, arg1_mb5a85c05957d5bc3, arg2_mb5a85c05957d5bc3, arg3_mb5a85c05957d5bc3) -> {
         int local4_1_mb5a85c05957d5bc3 = arg0_mb5a85c05957d5bc3.getValue(StemBlock.AGE);
         return ARGB.color(local4_1_mb5a85c05957d5bc3 * 32, 255 - local4_1_mb5a85c05957d5bc3 * 8, local4_1_mb5a85c05957d5bc3 * 4);
      }, Blocks.MELON_STEM, Blocks.PUMPKIN_STEM);
      local0_0_mc4b8c0b7eb7c0f7b.addColoringState(StemBlock.AGE, Blocks.MELON_STEM, Blocks.PUMPKIN_STEM);
      local0_0_mc4b8c0b7eb7c0f7b.register(
         (arg0_m2429d433c7c0cffc, arg1_m2429d433c7c0cffc, arg2_m2429d433c7c0cffc, arg3_m2429d433c7c0cffc) -> arg1_m2429d433c7c0cffc != null
               && arg2_m2429d433c7c0cffc != null
            ? -14647248
            : -9321636,
         Blocks.LILY_PAD
      );
      return local0_0_mc4b8c0b7eb7c0f7b;
   }

   public int getColor(
      BlockState arg0_m204e205f0b519f6d,
      @Nullable BlockAndTintGetter arg1_m204e205f0b519f6d,
      @Nullable BlockPos arg2_m204e205f0b519f6d,
      int arg3_m204e205f0b519f6d
   ) {
      BlockColor local5_1_m204e205f0b519f6d = this.blockColors.byId(BuiltInRegistries.BLOCK.getId(arg0_m204e205f0b519f6d.getBlock()));
      return local5_1_m204e205f0b519f6d == null
         ? -1
         : local5_1_m204e205f0b519f6d.getColor(arg0_m204e205f0b519f6d, arg1_m204e205f0b519f6d, arg2_m204e205f0b519f6d, arg3_m204e205f0b519f6d);
   }

   public void register(BlockColor arg0_mb574204008a078e1, Block... arg1_mb574204008a078e1) {
      for (Block local6_2_mb574204008a078e1 : arg1_mb574204008a078e1) {
         this.blockColors.addMapping(arg0_mb574204008a078e1, BuiltInRegistries.BLOCK.getId(local6_2_mb574204008a078e1));
      }
   }
}
