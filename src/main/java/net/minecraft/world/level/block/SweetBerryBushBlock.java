package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class SweetBerryBushBlock extends BushBlock implements BonemealableBlock {
   public static final MapCodec<SweetBerryBushBlock> CODEC = simpleCodec(SweetBerryBushBlock::new);
   private static final float HURT_SPEED_THRESHOLD = 0.003F;
   public static final int MAX_AGE = 3;
   public static final IntegerProperty AGE = BlockStateProperties.AGE_3;
   private static final VoxelShape SAPLING_SHAPE = Block.box(3.0, 0.0, 3.0, 13.0, 8.0, 13.0);
   private static final VoxelShape MID_GROWTH_SHAPE = Block.box(1.0, 0.0, 1.0, 15.0, 16.0, 15.0);

   @Override
   public void performBonemeal(
      ServerLevel arg0_m616c96a1353657d3, RandomSource arg1_m616c96a1353657d3, BlockPos arg2_m616c96a1353657d3, BlockState arg3_m616c96a1353657d3
   ) {
      int local5_1_m616c96a1353657d3 = Math.min(3, arg3_m616c96a1353657d3.getValue(AGE) + 1);
      arg0_m616c96a1353657d3.setBlock(arg2_m616c96a1353657d3, arg3_m616c96a1353657d3.setValue(AGE, local5_1_m616c96a1353657d3), 2);
   }

   @Override
   public boolean isBonemealSuccess(
      Level arg0_mb46674f98b0e3a0c, RandomSource arg1_mb46674f98b0e3a0c, BlockPos arg2_mb46674f98b0e3a0c, BlockState arg3_mb46674f98b0e3a0c
   ) {
      return true;
   }

   @Override
   protected VoxelShape getShape(
      BlockState arg0_m2451fad048009fed, BlockGetter arg1_m2451fad048009fed, BlockPos arg2_m2451fad048009fed, CollisionContext arg3_m2451fad048009fed
   ) {
      if (arg0_m2451fad048009fed.getValue(AGE) == 0) {
         return SAPLING_SHAPE;
      } else {
         return arg0_m2451fad048009fed.getValue(AGE) < 3
            ? MID_GROWTH_SHAPE
            : super.getShape(arg0_m2451fad048009fed, arg1_m2451fad048009fed, arg2_m2451fad048009fed, arg3_m2451fad048009fed);
      }
   }

   @Override
   protected boolean isRandomlyTicking(BlockState arg0_ma893f46dbe67c0e9) {
      return arg0_ma893f46dbe67c0e9.getValue(AGE) < 3;
   }

   public SweetBerryBushBlock(BlockBehaviour.Properties arg0_mc2ae2e2bf072fb6e) {
      super(arg0_mc2ae2e2bf072fb6e);
      this.registerDefaultState(this.stateDefinition.any().setValue(AGE, 0));
   }

   @Override
   public boolean isValidBonemealTarget(LevelReader arg0_mdd82d6c40d097ba2, BlockPos arg1_mdd82d6c40d097ba2, BlockState arg2_mdd82d6c40d097ba2) {
      return arg2_mdd82d6c40d097ba2.getValue(AGE) < 3;
   }

   @Override
   protected ItemStack getCloneItemStack(
      LevelReader arg0_mcd7241565c62e1fb, BlockPos arg1_mcd7241565c62e1fb, BlockState arg2_mcd7241565c62e1fb, boolean arg3_mcd7241565c62e1fb
   ) {
      return new ItemStack(Items.SWEET_BERRIES);
   }

   @Override
   protected InteractionResult useItemOn(
      ItemStack arg0_me1f8dc468aea67c6,
      BlockState arg1_me1f8dc468aea67c6,
      Level arg2_me1f8dc468aea67c6,
      BlockPos arg3_me1f8dc468aea67c6,
      Player arg4_me1f8dc468aea67c6,
      InteractionHand arg5_me1f8dc468aea67c6,
      BlockHitResult arg6_me1f8dc468aea67c6
   ) {
      int local8_1_me1f8dc468aea67c6 = arg1_me1f8dc468aea67c6.getValue(AGE);
      boolean local9_4_me1f8dc468aea67c6 = local8_1_me1f8dc468aea67c6 == 3;
      return !local9_4_me1f8dc468aea67c6 && arg0_me1f8dc468aea67c6.is(Items.BONE_MEAL)
         ? InteractionResult.PASS
         : super.useItemOn(
            arg0_me1f8dc468aea67c6,
            arg1_me1f8dc468aea67c6,
            arg2_me1f8dc468aea67c6,
            arg3_me1f8dc468aea67c6,
            arg4_me1f8dc468aea67c6,
            arg5_me1f8dc468aea67c6,
            arg6_me1f8dc468aea67c6
         );
   }

   @Override
   protected InteractionResult useWithoutItem(
      BlockState arg0_m890fbc7c88dab88f,
      Level arg1_m890fbc7c88dab88f,
      BlockPos arg2_m890fbc7c88dab88f,
      Player arg3_m890fbc7c88dab88f,
      BlockHitResult arg4_m890fbc7c88dab88f
   ) {
      int local6_1_m890fbc7c88dab88f = arg0_m890fbc7c88dab88f.getValue(AGE);
      boolean local7_4_m890fbc7c88dab88f = local6_1_m890fbc7c88dab88f == 3;
      if (local6_1_m890fbc7c88dab88f > 1) {
         int local8_5_m890fbc7c88dab88f = 1 + arg1_m890fbc7c88dab88f.random.nextInt(2);
         popResource(
            arg1_m890fbc7c88dab88f,
            arg2_m890fbc7c88dab88f,
            new ItemStack(Items.SWEET_BERRIES, local8_5_m890fbc7c88dab88f + (local7_4_m890fbc7c88dab88f ? 1 : 0))
         );
         arg1_m890fbc7c88dab88f.playSound(
            (Player)null,
            arg2_m890fbc7c88dab88f,
            SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES,
            SoundSource.BLOCKS,
            1.0F,
            0.8F + arg1_m890fbc7c88dab88f.random.nextFloat() * 0.4F
         );
         BlockState local9_9_m890fbc7c88dab88f = arg0_m890fbc7c88dab88f.setValue(AGE, 1);
         arg1_m890fbc7c88dab88f.setBlock(arg2_m890fbc7c88dab88f, local9_9_m890fbc7c88dab88f, 2);
         arg1_m890fbc7c88dab88f.gameEvent(
            GameEvent.BLOCK_CHANGE, arg2_m890fbc7c88dab88f, GameEvent.Context.of(arg3_m890fbc7c88dab88f, local9_9_m890fbc7c88dab88f)
         );
         return InteractionResult.SUCCESS;
      } else {
         return super.useWithoutItem(arg0_m890fbc7c88dab88f, arg1_m890fbc7c88dab88f, arg2_m890fbc7c88dab88f, arg3_m890fbc7c88dab88f, arg4_m890fbc7c88dab88f);
      }
   }

   @Override
   protected void randomTick(
      BlockState arg0_m92532e0126c7e95f, ServerLevel arg1_m92532e0126c7e95f, BlockPos arg2_m92532e0126c7e95f, RandomSource arg3_m92532e0126c7e95f
   ) {
      int local5_1_m92532e0126c7e95f = arg0_m92532e0126c7e95f.getValue(AGE);
      if (local5_1_m92532e0126c7e95f < 3
         && arg3_m92532e0126c7e95f.nextInt(5) == 0
         && arg1_m92532e0126c7e95f.getRawBrightness(arg2_m92532e0126c7e95f.above(), 0) >= 9) {
         BlockState local6_2_m92532e0126c7e95f = arg0_m92532e0126c7e95f.setValue(AGE, local5_1_m92532e0126c7e95f + 1);
         arg1_m92532e0126c7e95f.setBlock(arg2_m92532e0126c7e95f, local6_2_m92532e0126c7e95f, 2);
         arg1_m92532e0126c7e95f.gameEvent(GameEvent.BLOCK_CHANGE, arg2_m92532e0126c7e95f, GameEvent.Context.of(local6_2_m92532e0126c7e95f));
      }
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_m4ef8cee444479470) {
      arg0_m4ef8cee444479470.add(AGE);
   }

   @Override
   protected void entityInside(BlockState arg0_m448950e4567a24a0, Level arg1_m448950e4567a24a0, BlockPos arg2_m448950e4567a24a0, Entity arg3_m448950e4567a24a0) {
      if (arg3_m448950e4567a24a0 instanceof LivingEntity
         && arg3_m448950e4567a24a0.getType() != EntityType.FOX
         && arg3_m448950e4567a24a0.getType() != EntityType.BEE) {
         arg3_m448950e4567a24a0.makeStuckInBlock(arg0_m448950e4567a24a0, new Vec3(0.8F, 0.75, 0.8F));
         if (arg1_m448950e4567a24a0 instanceof ServerLevel local5_1_m448950e4567a24a0 && arg0_m448950e4567a24a0.getValue(AGE) != 0) {
            Vec3 local6_4_m448950e4567a24a0 = arg3_m448950e4567a24a0.isControlledByClient()
               ? arg3_m448950e4567a24a0.getKnownMovement()
               : arg3_m448950e4567a24a0.oldPosition().subtract(arg3_m448950e4567a24a0.position());
            if (local6_4_m448950e4567a24a0.horizontalDistanceSqr() > 0.0) {
               double local7_5_m448950e4567a24a0 = Math.abs(local6_4_m448950e4567a24a0.x());
               double local9_6_m448950e4567a24a0 = Math.abs(local6_4_m448950e4567a24a0.z());
               if (local7_5_m448950e4567a24a0 >= 0.003F || local9_6_m448950e4567a24a0 >= 0.003F) {
                  arg3_m448950e4567a24a0.hurtServer(local5_1_m448950e4567a24a0, arg1_m448950e4567a24a0.damageSources().sweetBerryBush(), 1.0F);
               }
            }

            return;
         }
      }
   }

   @Override
   public MapCodec<SweetBerryBushBlock> codec() {
      return CODEC;
   }
}
