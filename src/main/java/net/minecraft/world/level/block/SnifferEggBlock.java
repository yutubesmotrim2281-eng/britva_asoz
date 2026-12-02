package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.sniffer.Sniffer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class SnifferEggBlock extends Block {
   public static final MapCodec<SnifferEggBlock> CODEC = simpleCodec(SnifferEggBlock::new);
   public static final int MAX_HATCH_LEVEL = 2;
   public static final IntegerProperty HATCH = BlockStateProperties.HATCH;
   private static final int REGULAR_HATCH_TIME_TICKS = 24000;
   private static final int BOOSTED_HATCH_TIME_TICKS = 12000;
   private static final int RANDOM_HATCH_OFFSET_TICKS = 300;
   private static final VoxelShape SHAPE = Block.box(1.0, 0.0, 2.0, 15.0, 16.0, 14.0);

   @Override
   public boolean isPathfindable(BlockState arg0_maef5e68c75a6fcca, PathComputationType arg1_maef5e68c75a6fcca) {
      return false;
   }

   @Override
   public MapCodec<SnifferEggBlock> codec() {
      return CODEC;
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_mceda36ac8f3eeac9) {
      arg0_mceda36ac8f3eeac9.add(HATCH);
   }

   private boolean isReadyToHatch(BlockState arg0_m45c603dc7e44fe7d) {
      return this.getHatchLevel(arg0_m45c603dc7e44fe7d) == 2;
   }

   public static boolean hatchBoost(BlockGetter arg0_m9853f435c10ec9b9, BlockPos arg1_m9853f435c10ec9b9) {
      return arg0_m9853f435c10ec9b9.getBlockState(arg1_m9853f435c10ec9b9.below()).is(BlockTags.SNIFFER_EGG_HATCH_BOOST);
   }

   @Override
   public void tick(BlockState arg0_mc1d8f569db8c3056, ServerLevel arg1_mc1d8f569db8c3056, BlockPos arg2_mc1d8f569db8c3056, RandomSource arg3_mc1d8f569db8c3056) {
      if (!this.isReadyToHatch(arg0_mc1d8f569db8c3056)) {
         arg1_mc1d8f569db8c3056.playSound(
            (Player)null, arg2_mc1d8f569db8c3056, SoundEvents.SNIFFER_EGG_CRACK, SoundSource.BLOCKS, 0.7F, 0.9F + arg3_mc1d8f569db8c3056.nextFloat() * 0.2F
         );
         arg1_mc1d8f569db8c3056.setBlock(arg2_mc1d8f569db8c3056, arg0_mc1d8f569db8c3056.setValue(HATCH, this.getHatchLevel(arg0_mc1d8f569db8c3056) + 1), 2);
      } else {
         arg1_mc1d8f569db8c3056.playSound(
            (Player)null, arg2_mc1d8f569db8c3056, SoundEvents.SNIFFER_EGG_HATCH, SoundSource.BLOCKS, 0.7F, 0.9F + arg3_mc1d8f569db8c3056.nextFloat() * 0.2F
         );
         arg1_mc1d8f569db8c3056.destroyBlock(arg2_mc1d8f569db8c3056, false);
         Sniffer local5_2_mc1d8f569db8c3056 = EntityType.SNIFFER.create(arg1_mc1d8f569db8c3056, EntitySpawnReason.BREEDING);
         if (local5_2_mc1d8f569db8c3056 != null) {
            Vec3 local6_3_mc1d8f569db8c3056 = arg2_mc1d8f569db8c3056.getCenter();
            local5_2_mc1d8f569db8c3056.setBaby(true);
            local5_2_mc1d8f569db8c3056.moveTo(
               local6_3_mc1d8f569db8c3056.x(),
               local6_3_mc1d8f569db8c3056.y(),
               local6_3_mc1d8f569db8c3056.z(),
               Mth.wrapDegrees(arg1_mc1d8f569db8c3056.random.nextFloat() * 360.0F),
               0.0F
            );
            arg1_mc1d8f569db8c3056.addFreshEntity(local5_2_mc1d8f569db8c3056);
         }
      }
   }

   public int getHatchLevel(BlockState arg0_mbaeded8e4d536e04) {
      return arg0_mbaeded8e4d536e04.getValue(HATCH);
   }

   public SnifferEggBlock(BlockBehaviour.Properties arg0_m6992c53ec18d8ecf) {
      super(arg0_m6992c53ec18d8ecf);
      this.registerDefaultState(this.stateDefinition.any().setValue(HATCH, 0));
   }

   @Override
   public void onPlace(
      BlockState arg0_m0b2cc1c515c47f3b,
      Level arg1_m0b2cc1c515c47f3b,
      BlockPos arg2_m0b2cc1c515c47f3b,
      BlockState arg3_m0b2cc1c515c47f3b,
      boolean arg4_m0b2cc1c515c47f3b
   ) {
      boolean local6_1_m0b2cc1c515c47f3b = hatchBoost(arg1_m0b2cc1c515c47f3b, arg2_m0b2cc1c515c47f3b);
      if (!arg1_m0b2cc1c515c47f3b.isClientSide() && local6_1_m0b2cc1c515c47f3b) {
         arg1_m0b2cc1c515c47f3b.levelEvent(3009, arg2_m0b2cc1c515c47f3b, 0);
      }

      int local7_5_m0b2cc1c515c47f3b = local6_1_m0b2cc1c515c47f3b ? 12000 : 24000;
      int local8_6_m0b2cc1c515c47f3b = local7_5_m0b2cc1c515c47f3b / 3;
      arg1_m0b2cc1c515c47f3b.gameEvent(GameEvent.BLOCK_PLACE, arg2_m0b2cc1c515c47f3b, GameEvent.Context.of(arg0_m0b2cc1c515c47f3b));
      arg1_m0b2cc1c515c47f3b.scheduleTick(arg2_m0b2cc1c515c47f3b, this, local8_6_m0b2cc1c515c47f3b + arg1_m0b2cc1c515c47f3b.random.nextInt(300));
   }

   @Override
   public VoxelShape getShape(
      BlockState arg0_m73cc24e14d9f08b1, BlockGetter arg1_m73cc24e14d9f08b1, BlockPos arg2_m73cc24e14d9f08b1, CollisionContext arg3_m73cc24e14d9f08b1
   ) {
      return SHAPE;
   }
}
