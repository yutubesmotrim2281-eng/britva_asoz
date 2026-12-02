package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.entity.animal.Turtle;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class TurtleEggBlock extends Block {
   public static final MapCodec<TurtleEggBlock> CODEC = simpleCodec(TurtleEggBlock::new);
   public static final int MAX_HATCH_LEVEL = 2;
   public static final int MIN_EGGS = 1;
   public static final int MAX_EGGS = 4;
   private static final VoxelShape ONE_EGG_AABB = Block.box(3.0, 0.0, 3.0, 12.0, 7.0, 12.0);
   private static final VoxelShape MULTIPLE_EGGS_AABB = Block.box(1.0, 0.0, 1.0, 15.0, 7.0, 15.0);
   public static final IntegerProperty HATCH = BlockStateProperties.HATCH;
   public static final IntegerProperty EGGS = BlockStateProperties.EGGS;

   public static boolean onSand(BlockGetter arg0_mb10c04c40621248a, BlockPos arg1_mb10c04c40621248a) {
      return isSand(arg0_mb10c04c40621248a, arg1_mb10c04c40621248a.below());
   }

   @Override
   protected void randomTick(
      BlockState arg0_mcba60173990460f4, ServerLevel arg1_mcba60173990460f4, BlockPos arg2_mcba60173990460f4, RandomSource arg3_mcba60173990460f4
   ) {
      if (this.shouldUpdateHatchLevel(arg1_mcba60173990460f4) && onSand(arg1_mcba60173990460f4, arg2_mcba60173990460f4)) {
         int local5_1_mcba60173990460f4 = arg0_mcba60173990460f4.getValue(HATCH);
         if (local5_1_mcba60173990460f4 < 2) {
            arg1_mcba60173990460f4.playSound(
               (Player)null, arg2_mcba60173990460f4, SoundEvents.TURTLE_EGG_CRACK, SoundSource.BLOCKS, 0.7F, 0.9F + arg3_mcba60173990460f4.nextFloat() * 0.2F
            );
            arg1_mcba60173990460f4.setBlock(arg2_mcba60173990460f4, arg0_mcba60173990460f4.setValue(HATCH, local5_1_mcba60173990460f4 + 1), 2);
            arg1_mcba60173990460f4.gameEvent(GameEvent.BLOCK_CHANGE, arg2_mcba60173990460f4, GameEvent.Context.of(arg0_mcba60173990460f4));
         } else {
            arg1_mcba60173990460f4.playSound(
               (Player)null, arg2_mcba60173990460f4, SoundEvents.TURTLE_EGG_HATCH, SoundSource.BLOCKS, 0.7F, 0.9F + arg3_mcba60173990460f4.nextFloat() * 0.2F
            );
            arg1_mcba60173990460f4.removeBlock(arg2_mcba60173990460f4, false);
            arg1_mcba60173990460f4.gameEvent(GameEvent.BLOCK_DESTROY, arg2_mcba60173990460f4, GameEvent.Context.of(arg0_mcba60173990460f4));

            for (int local6_3_mcba60173990460f4 = 0; local6_3_mcba60173990460f4 < arg0_mcba60173990460f4.getValue(EGGS); local6_3_mcba60173990460f4++) {
               arg1_mcba60173990460f4.levelEvent(2001, arg2_mcba60173990460f4, Block.getId(arg0_mcba60173990460f4));
               Turtle local7_4_mcba60173990460f4 = EntityType.TURTLE.create(arg1_mcba60173990460f4, EntitySpawnReason.BREEDING);
               if (local7_4_mcba60173990460f4 != null) {
                  local7_4_mcba60173990460f4.setAge(-24000);
                  local7_4_mcba60173990460f4.setHomePos(arg2_mcba60173990460f4);
                  local7_4_mcba60173990460f4.moveTo(
                     arg2_mcba60173990460f4.getX() + 0.3 + local6_3_mcba60173990460f4 * 0.2,
                     arg2_mcba60173990460f4.getY(),
                     arg2_mcba60173990460f4.getZ() + 0.3,
                     0.0F,
                     0.0F
                  );
                  arg1_mcba60173990460f4.addFreshEntity(local7_4_mcba60173990460f4);
               }
            }
         }
      }
   }

   private boolean canDestroyEgg(ServerLevel arg0_mdcda8842e11b8482, Entity arg1_mdcda8842e11b8482) {
      if (!(arg1_mdcda8842e11b8482 instanceof Turtle) && !(arg1_mdcda8842e11b8482 instanceof Bat)) {
         return !(arg1_mdcda8842e11b8482 instanceof LivingEntity)
            ? false
            : arg1_mdcda8842e11b8482 instanceof Player || arg0_mdcda8842e11b8482.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING);
      } else {
         return false;
      }
   }

   @Override
   public void playerDestroy(
      Level arg0_mf0c9f2b9aed8b8fd,
      Player arg1_mf0c9f2b9aed8b8fd,
      BlockPos arg2_mf0c9f2b9aed8b8fd,
      BlockState arg3_mf0c9f2b9aed8b8fd,
      @Nullable BlockEntity arg4_mf0c9f2b9aed8b8fd,
      ItemStack arg5_mf0c9f2b9aed8b8fd
   ) {
      super.playerDestroy(
         arg0_mf0c9f2b9aed8b8fd, arg1_mf0c9f2b9aed8b8fd, arg2_mf0c9f2b9aed8b8fd, arg3_mf0c9f2b9aed8b8fd, arg4_mf0c9f2b9aed8b8fd, arg5_mf0c9f2b9aed8b8fd
      );
      this.decreaseEggs(arg0_mf0c9f2b9aed8b8fd, arg2_mf0c9f2b9aed8b8fd, arg3_mf0c9f2b9aed8b8fd);
   }

   private void decreaseEggs(Level arg0_m3342d98649e6171e, BlockPos arg1_m3342d98649e6171e, BlockState arg2_m3342d98649e6171e) {
      arg0_m3342d98649e6171e.playSound(
         (Player)null, arg1_m3342d98649e6171e, SoundEvents.TURTLE_EGG_BREAK, SoundSource.BLOCKS, 0.7F, 0.9F + arg0_m3342d98649e6171e.random.nextFloat() * 0.2F
      );
      int local4_1_m3342d98649e6171e = arg2_m3342d98649e6171e.getValue(EGGS);
      if (local4_1_m3342d98649e6171e <= 1) {
         arg0_m3342d98649e6171e.destroyBlock(arg1_m3342d98649e6171e, false);
      } else {
         arg0_m3342d98649e6171e.setBlock(arg1_m3342d98649e6171e, arg2_m3342d98649e6171e.setValue(EGGS, local4_1_m3342d98649e6171e - 1), 2);
         arg0_m3342d98649e6171e.gameEvent(GameEvent.BLOCK_DESTROY, arg1_m3342d98649e6171e, GameEvent.Context.of(arg2_m3342d98649e6171e));
         arg0_m3342d98649e6171e.levelEvent(2001, arg1_m3342d98649e6171e, Block.getId(arg2_m3342d98649e6171e));
      }
   }

   @Override
   protected boolean canBeReplaced(BlockState arg0_m02bc8761b7dd6e1f, BlockPlaceContext arg1_m02bc8761b7dd6e1f) {
      return !arg1_m02bc8761b7dd6e1f.isSecondaryUseActive()
            && arg1_m02bc8761b7dd6e1f.getItemInHand().is(this.asItem())
            && arg0_m02bc8761b7dd6e1f.getValue(EGGS) < 4
         ? true
         : super.canBeReplaced(arg0_m02bc8761b7dd6e1f, arg1_m02bc8761b7dd6e1f);
   }

   private boolean shouldUpdateHatchLevel(Level arg0_m556f6d6b3070eefb) {
      float local2_1_m556f6d6b3070eefb = arg0_m556f6d6b3070eefb.getTimeOfDay(1.0F);
      return local2_1_m556f6d6b3070eefb < 0.69 && local2_1_m556f6d6b3070eefb > 0.65 ? true : arg0_m556f6d6b3070eefb.random.nextInt(500) == 0;
   }

   @Override
   public void stepOn(Level arg0_m47268d6b85bcd535, BlockPos arg1_m47268d6b85bcd535, BlockState arg2_m47268d6b85bcd535, Entity arg3_m47268d6b85bcd535) {
      if (!arg3_m47268d6b85bcd535.isSteppingCarefully()) {
         this.destroyEgg(arg0_m47268d6b85bcd535, arg2_m47268d6b85bcd535, arg1_m47268d6b85bcd535, arg3_m47268d6b85bcd535, 100);
      }

      super.stepOn(arg0_m47268d6b85bcd535, arg1_m47268d6b85bcd535, arg2_m47268d6b85bcd535, arg3_m47268d6b85bcd535);
   }

   @Override
   protected void onPlace(
      BlockState arg0_mcd6f1273e16c3107,
      Level arg1_mcd6f1273e16c3107,
      BlockPos arg2_mcd6f1273e16c3107,
      BlockState arg3_mcd6f1273e16c3107,
      boolean arg4_mcd6f1273e16c3107
   ) {
      if (onSand(arg1_mcd6f1273e16c3107, arg2_mcd6f1273e16c3107) && !arg1_mcd6f1273e16c3107.isClientSide) {
         arg1_mcd6f1273e16c3107.levelEvent(2012, arg2_mcd6f1273e16c3107, 15);
      }
   }

   @Override
   public void fallOn(
      Level arg0_mdd48afac7d14333c,
      BlockState arg1_mdd48afac7d14333c,
      BlockPos arg2_mdd48afac7d14333c,
      Entity arg3_mdd48afac7d14333c,
      float arg4_mdd48afac7d14333c
   ) {
      if (!(arg3_mdd48afac7d14333c instanceof Zombie)) {
         this.destroyEgg(arg0_mdd48afac7d14333c, arg1_mdd48afac7d14333c, arg2_mdd48afac7d14333c, arg3_mdd48afac7d14333c, 3);
      }

      super.fallOn(arg0_mdd48afac7d14333c, arg1_mdd48afac7d14333c, arg2_mdd48afac7d14333c, arg3_mdd48afac7d14333c, arg4_mdd48afac7d14333c);
   }

   @Override
   protected VoxelShape getShape(
      BlockState arg0_ma5e3dd2a1040e6d5, BlockGetter arg1_ma5e3dd2a1040e6d5, BlockPos arg2_ma5e3dd2a1040e6d5, CollisionContext arg3_ma5e3dd2a1040e6d5
   ) {
      return arg0_ma5e3dd2a1040e6d5.getValue(EGGS) > 1 ? MULTIPLE_EGGS_AABB : ONE_EGG_AABB;
   }

   @Nullable
   @Override
   public BlockState getStateForPlacement(BlockPlaceContext arg0_mb10ca024481f3fbb) {
      BlockState local2_1_mb10ca024481f3fbb = arg0_mb10ca024481f3fbb.getLevel().getBlockState(arg0_mb10ca024481f3fbb.getClickedPos());
      return local2_1_mb10ca024481f3fbb.is(this)
         ? local2_1_mb10ca024481f3fbb.setValue(EGGS, Math.min(4, local2_1_mb10ca024481f3fbb.getValue(EGGS) + 1))
         : super.getStateForPlacement(arg0_mb10ca024481f3fbb);
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_m4e1f09b79d32aa68) {
      arg0_m4e1f09b79d32aa68.add(HATCH, EGGS);
   }

   private void destroyEgg(
      Level arg0_m0622e9122471177c,
      BlockState arg1_m0622e9122471177c,
      BlockPos arg2_m0622e9122471177c,
      Entity arg3_m0622e9122471177c,
      int arg4_m0622e9122471177c
   ) {
      if (arg1_m0622e9122471177c.is(Blocks.TURTLE_EGG)
         && arg0_m0622e9122471177c instanceof ServerLevel local6_1_m0622e9122471177c
         && this.canDestroyEgg(local6_1_m0622e9122471177c, arg3_m0622e9122471177c)
         && arg0_m0622e9122471177c.random.nextInt(arg4_m0622e9122471177c) == 0) {
         this.decreaseEggs(local6_1_m0622e9122471177c, arg2_m0622e9122471177c, arg1_m0622e9122471177c);
      }
   }

   public TurtleEggBlock(BlockBehaviour.Properties arg0_m46a9f6194277a472) {
      super(arg0_m46a9f6194277a472);
      this.registerDefaultState(this.stateDefinition.any().setValue(HATCH, 0).setValue(EGGS, 1));
   }

   @Override
   public MapCodec<TurtleEggBlock> codec() {
      return CODEC;
   }

   public static boolean isSand(BlockGetter arg0_m66ea654b58c341dc, BlockPos arg1_m66ea654b58c341dc) {
      return arg0_m66ea654b58c341dc.getBlockState(arg1_m66ea654b58c341dc).is(BlockTags.SAND);
   }
}
