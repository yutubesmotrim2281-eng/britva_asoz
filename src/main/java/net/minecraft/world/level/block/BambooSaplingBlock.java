package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BambooLeaves;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class BambooSaplingBlock extends Block implements BonemealableBlock {
   public static final MapCodec<BambooSaplingBlock> CODEC = simpleCodec(BambooSaplingBlock::new);
   protected static final float SAPLING_AABB_OFFSET = 4.0F;
   protected static final VoxelShape SAPLING_SHAPE = Block.box(4.0, 0.0, 4.0, 12.0, 12.0, 12.0);

   @Override
   protected ItemStack getCloneItemStack(
      LevelReader arg0_m35e0cdb9853ab38b, BlockPos arg1_m35e0cdb9853ab38b, BlockState arg2_m35e0cdb9853ab38b, boolean arg3_m35e0cdb9853ab38b
   ) {
      return new ItemStack(Items.BAMBOO);
   }

   @Override
   public MapCodec<BambooSaplingBlock> codec() {
      return CODEC;
   }

   @Override
   protected boolean canSurvive(BlockState arg0_m5fe6f36bebb80990, LevelReader arg1_m5fe6f36bebb80990, BlockPos arg2_m5fe6f36bebb80990) {
      return arg1_m5fe6f36bebb80990.getBlockState(arg2_m5fe6f36bebb80990.below()).is(BlockTags.BAMBOO_PLANTABLE_ON);
   }

   @Override
   public boolean isValidBonemealTarget(LevelReader arg0_m3df66bc8b9906866, BlockPos arg1_m3df66bc8b9906866, BlockState arg2_m3df66bc8b9906866) {
      return arg0_m3df66bc8b9906866.getBlockState(arg1_m3df66bc8b9906866.above()).isAir();
   }

   protected void growBamboo(Level arg0_mbfe3b89749e6e4a2, BlockPos arg1_mbfe3b89749e6e4a2) {
      arg0_mbfe3b89749e6e4a2.setBlock(
         arg1_mbfe3b89749e6e4a2.above(), Blocks.BAMBOO.defaultBlockState().setValue(BambooStalkBlock.LEAVES, BambooLeaves.SMALL), 3
      );
   }

   @Override
   protected VoxelShape getShape(
      BlockState arg0_m2b800dfff220a49a, BlockGetter arg1_m2b800dfff220a49a, BlockPos arg2_m2b800dfff220a49a, CollisionContext arg3_m2b800dfff220a49a
   ) {
      Vec3 local5_1_m2b800dfff220a49a = arg0_m2b800dfff220a49a.getOffset(arg2_m2b800dfff220a49a);
      return SAPLING_SHAPE.move(local5_1_m2b800dfff220a49a.x, local5_1_m2b800dfff220a49a.y, local5_1_m2b800dfff220a49a.z);
   }

   public BambooSaplingBlock(BlockBehaviour.Properties arg0_m4ddb620f1907eca4) {
      super(arg0_m4ddb620f1907eca4);
   }

   @Override
   public boolean isBonemealSuccess(
      Level arg0_mc4842f3bff44249e, RandomSource arg1_mc4842f3bff44249e, BlockPos arg2_mc4842f3bff44249e, BlockState arg3_mc4842f3bff44249e
   ) {
      return true;
   }

   @Override
   protected float getDestroyProgress(
      BlockState arg0_m7a794333a49239ed, Player arg1_m7a794333a49239ed, BlockGetter arg2_m7a794333a49239ed, BlockPos arg3_m7a794333a49239ed
   ) {
      return arg1_m7a794333a49239ed.getMainHandItem().getItem() instanceof SwordItem
         ? 1.0F
         : super.getDestroyProgress(arg0_m7a794333a49239ed, arg1_m7a794333a49239ed, arg2_m7a794333a49239ed, arg3_m7a794333a49239ed);
   }

   @Override
   protected void randomTick(
      BlockState arg0_ma95553dd11e7d607, ServerLevel arg1_ma95553dd11e7d607, BlockPos arg2_ma95553dd11e7d607, RandomSource arg3_ma95553dd11e7d607
   ) {
      if (arg3_ma95553dd11e7d607.nextInt(3) == 0
         && arg1_ma95553dd11e7d607.isEmptyBlock(arg2_ma95553dd11e7d607.above())
         && arg1_ma95553dd11e7d607.getRawBrightness(arg2_ma95553dd11e7d607.above(), 0) >= 9) {
         this.growBamboo(arg1_ma95553dd11e7d607, arg2_ma95553dd11e7d607);
      }
   }

   @Override
   public void performBonemeal(
      ServerLevel arg0_mf085b4beb93e4901, RandomSource arg1_mf085b4beb93e4901, BlockPos arg2_mf085b4beb93e4901, BlockState arg3_mf085b4beb93e4901
   ) {
      this.growBamboo(arg0_mf085b4beb93e4901, arg2_mf085b4beb93e4901);
   }

   @Override
   protected BlockState updateShape(
      BlockState arg0_m5a8a9e73ea285877,
      LevelReader arg1_m5a8a9e73ea285877,
      ScheduledTickAccess arg2_m5a8a9e73ea285877,
      BlockPos arg3_m5a8a9e73ea285877,
      Direction arg4_m5a8a9e73ea285877,
      BlockPos arg5_m5a8a9e73ea285877,
      BlockState arg6_m5a8a9e73ea285877,
      RandomSource arg7_m5a8a9e73ea285877
   ) {
      if (!arg0_m5a8a9e73ea285877.canSurvive(arg1_m5a8a9e73ea285877, arg3_m5a8a9e73ea285877)) {
         return Blocks.AIR.defaultBlockState();
      } else {
         return arg4_m5a8a9e73ea285877 == Direction.UP && arg6_m5a8a9e73ea285877.is(Blocks.BAMBOO)
            ? Blocks.BAMBOO.defaultBlockState()
            : super.updateShape(
               arg0_m5a8a9e73ea285877,
               arg1_m5a8a9e73ea285877,
               arg2_m5a8a9e73ea285877,
               arg3_m5a8a9e73ea285877,
               arg4_m5a8a9e73ea285877,
               arg5_m5a8a9e73ea285877,
               arg6_m5a8a9e73ea285877,
               arg7_m5a8a9e73ea285877
            );
      }
   }
}
