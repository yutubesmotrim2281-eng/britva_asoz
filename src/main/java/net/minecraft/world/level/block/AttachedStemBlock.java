package net.minecraft.world.level.block;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class AttachedStemBlock extends BushBlock {
   public static final MapCodec<AttachedStemBlock> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m0243b459345b55b4 -> arg0_m0243b459345b55b4.group(
            ResourceKey.codec(Registries.BLOCK).fieldOf("fruit").forGetter(arg0_m7d4959177e2f55b6 -> arg0_m7d4959177e2f55b6.fruit),
            ResourceKey.codec(Registries.BLOCK).fieldOf("stem").forGetter(arg0_mb4a4b8ac3625914c -> arg0_mb4a4b8ac3625914c.stem),
            ResourceKey.codec(Registries.ITEM).fieldOf("seed").forGetter(arg0_m5b00e699624476ba -> arg0_m5b00e699624476ba.seed),
            propertiesCodec()
         )
         .apply(arg0_m0243b459345b55b4, AttachedStemBlock::new)
   );
   public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
   protected static final float AABB_OFFSET = 2.0F;
   private static final Map<Direction, VoxelShape> AABBS = Maps.newEnumMap(
      ImmutableMap.of(
         Direction.SOUTH,
         Block.box(6.0, 0.0, 6.0, 10.0, 10.0, 16.0),
         Direction.WEST,
         Block.box(0.0, 0.0, 6.0, 10.0, 10.0, 10.0),
         Direction.NORTH,
         Block.box(6.0, 0.0, 0.0, 10.0, 10.0, 10.0),
         Direction.EAST,
         Block.box(6.0, 0.0, 6.0, 16.0, 10.0, 10.0)
      )
   );
   private final ResourceKey<Block> fruit;
   private final ResourceKey<Block> stem;
   private final ResourceKey<Item> seed;

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_mb87a168429053fca) {
      arg0_mb87a168429053fca.add(FACING);
   }

   @Override
   protected BlockState rotate(BlockState arg0_mc56b758aaddcca4b, Rotation arg1_mc56b758aaddcca4b) {
      return arg0_mc56b758aaddcca4b.setValue(FACING, arg1_mc56b758aaddcca4b.rotate(arg0_mc56b758aaddcca4b.getValue(FACING)));
   }

   @Override
   protected ItemStack getCloneItemStack(
      LevelReader arg0_mc956fdd0b5eb5b85, BlockPos arg1_mc956fdd0b5eb5b85, BlockState arg2_mc956fdd0b5eb5b85, boolean arg3_mc956fdd0b5eb5b85
   ) {
      return new ItemStack(DataFixUtils.orElse(arg0_mc956fdd0b5eb5b85.registryAccess().lookupOrThrow(Registries.ITEM).getOptional(this.seed), this));
   }

   @Override
   protected BlockState updateShape(
      BlockState arg0_m3b291bbd2c58c4e1,
      LevelReader arg1_m3b291bbd2c58c4e1,
      ScheduledTickAccess arg2_m3b291bbd2c58c4e1,
      BlockPos arg3_m3b291bbd2c58c4e1,
      Direction arg4_m3b291bbd2c58c4e1,
      BlockPos arg5_m3b291bbd2c58c4e1,
      BlockState arg6_m3b291bbd2c58c4e1,
      RandomSource arg7_m3b291bbd2c58c4e1
   ) {
      if (!arg6_m3b291bbd2c58c4e1.is(this.fruit) && arg4_m3b291bbd2c58c4e1 == arg0_m3b291bbd2c58c4e1.getValue(FACING)) {
         Optional<Block> local9_1_m3b291bbd2c58c4e1 = arg1_m3b291bbd2c58c4e1.registryAccess().lookupOrThrow(Registries.BLOCK).getOptional(this.stem);
         if (local9_1_m3b291bbd2c58c4e1.isPresent()) {
            return local9_1_m3b291bbd2c58c4e1.get().defaultBlockState().trySetValue(StemBlock.AGE, 7);
         }
      }

      return super.updateShape(
         arg0_m3b291bbd2c58c4e1,
         arg1_m3b291bbd2c58c4e1,
         arg2_m3b291bbd2c58c4e1,
         arg3_m3b291bbd2c58c4e1,
         arg4_m3b291bbd2c58c4e1,
         arg5_m3b291bbd2c58c4e1,
         arg6_m3b291bbd2c58c4e1,
         arg7_m3b291bbd2c58c4e1
      );
   }

   @Override
   protected BlockState mirror(BlockState arg0_m64e4468966737ec6, Mirror arg1_m64e4468966737ec6) {
      return arg0_m64e4468966737ec6.rotate(arg1_m64e4468966737ec6.getRotation(arg0_m64e4468966737ec6.getValue(FACING)));
   }

   @Override
   protected boolean mayPlaceOn(BlockState arg0_ma101b0a611df645a, BlockGetter arg1_ma101b0a611df645a, BlockPos arg2_ma101b0a611df645a) {
      return arg0_ma101b0a611df645a.is(Blocks.FARMLAND);
   }

   @Override
   protected VoxelShape getShape(
      BlockState arg0_ma42dc29a15864d2c, BlockGetter arg1_ma42dc29a15864d2c, BlockPos arg2_ma42dc29a15864d2c, CollisionContext arg3_ma42dc29a15864d2c
   ) {
      return AABBS.get(arg0_ma42dc29a15864d2c.getValue(FACING));
   }

   @Override
   public MapCodec<AttachedStemBlock> codec() {
      return CODEC;
   }

   protected AttachedStemBlock(
      ResourceKey<Block> arg0_md79c5760b89ed803,
      ResourceKey<Block> arg1_md79c5760b89ed803,
      ResourceKey<Item> arg2_md79c5760b89ed803,
      BlockBehaviour.Properties arg3_md79c5760b89ed803
   ) {
      super(arg3_md79c5760b89ed803);
      this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
      this.stem = arg0_md79c5760b89ed803;
      this.fruit = arg1_md79c5760b89ed803;
      this.seed = arg2_md79c5760b89ed803;
   }
}
