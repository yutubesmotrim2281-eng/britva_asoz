package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import it.unimi.dsi.fastutil.objects.Object2FloatMap;
import it.unimi.dsi.fastutil.objects.Object2FloatOpenHashMap;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.WorldlyContainerHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class ComposterBlock extends Block implements WorldlyContainerHolder {
   public static final MapCodec<ComposterBlock> CODEC = simpleCodec(ComposterBlock::new);
   public static final int READY = 8;
   public static final int MIN_LEVEL = 0;
   public static final int MAX_LEVEL = 7;
   public static final IntegerProperty LEVEL = BlockStateProperties.LEVEL_COMPOSTER;
   public static final Object2FloatMap<ItemLike> COMPOSTABLES = new Object2FloatOpenHashMap<>();
   private static final int AABB_SIDE_THICKNESS = 2;
   private static final VoxelShape OUTER_SHAPE = Shapes.block();
   private static final VoxelShape[] SHAPES = Util.make(
      new VoxelShape[9],
      arg0_m0fc3f7774d5275d6 -> {
         for (int local1_1_m0fc3f7774d5275d6 = 0; local1_1_m0fc3f7774d5275d6 < 8; local1_1_m0fc3f7774d5275d6++) {
            arg0_m0fc3f7774d5275d6[local1_1_m0fc3f7774d5275d6] = Shapes.join(
               OUTER_SHAPE, Block.box(2.0, Math.max(2, 1 + local1_1_m0fc3f7774d5275d6 * 2), 2.0, 14.0, 16.0, 14.0), BooleanOp.ONLY_FIRST
            );
         }

         arg0_m0fc3f7774d5275d6[8] = arg0_m0fc3f7774d5275d6[7];
      }
   );

   @Override
   protected void onPlace(
      BlockState arg0_mc457b40582753325,
      Level arg1_mc457b40582753325,
      BlockPos arg2_mc457b40582753325,
      BlockState arg3_mc457b40582753325,
      boolean arg4_mc457b40582753325
   ) {
      if (arg0_mc457b40582753325.getValue(LEVEL) == 7) {
         arg1_mc457b40582753325.scheduleTick(arg2_mc457b40582753325, arg0_mc457b40582753325.getBlock(), 20);
      }
   }

   @Override
   public WorldlyContainer getContainer(BlockState arg0_mc3d05542d900d15c, LevelAccessor arg1_mc3d05542d900d15c, BlockPos arg2_mc3d05542d900d15c) {
      int local4_1_mc3d05542d900d15c = arg0_mc3d05542d900d15c.getValue(LEVEL);
      return local4_1_mc3d05542d900d15c == 8
         ? new ComposterBlock.OutputContainer(arg0_mc3d05542d900d15c, arg1_mc3d05542d900d15c, arg2_mc3d05542d900d15c, new ItemStack(Items.BONE_MEAL))
         : (WorldlyContainer)(
            local4_1_mc3d05542d900d15c < 7
               ? new ComposterBlock.InputContainer(arg0_mc3d05542d900d15c, arg1_mc3d05542d900d15c, arg2_mc3d05542d900d15c)
               : new ComposterBlock.EmptyContainer()
         );
   }

   static BlockState addItem(
      @Nullable Entity arg0_m2dcf18d04851569c,
      BlockState arg1_m2dcf18d04851569c,
      LevelAccessor arg2_m2dcf18d04851569c,
      BlockPos arg3_m2dcf18d04851569c,
      ItemStack arg4_m2dcf18d04851569c
   ) {
      int local5_1_m2dcf18d04851569c = arg1_m2dcf18d04851569c.getValue(LEVEL);
      float local6_2_m2dcf18d04851569c = COMPOSTABLES.getFloat(arg4_m2dcf18d04851569c.getItem());
      if ((local5_1_m2dcf18d04851569c != 0 || !(local6_2_m2dcf18d04851569c > 0.0F))
         && !(arg2_m2dcf18d04851569c.getRandom().nextDouble() < local6_2_m2dcf18d04851569c)) {
         return arg1_m2dcf18d04851569c;
      }

      int local7_5_m2dcf18d04851569c = local5_1_m2dcf18d04851569c + 1;
      BlockState local8_6_m2dcf18d04851569c = arg1_m2dcf18d04851569c.setValue(LEVEL, local7_5_m2dcf18d04851569c);
      arg2_m2dcf18d04851569c.setBlock(arg3_m2dcf18d04851569c, local8_6_m2dcf18d04851569c, 3);
      arg2_m2dcf18d04851569c.gameEvent(GameEvent.BLOCK_CHANGE, arg3_m2dcf18d04851569c, GameEvent.Context.of(arg0_m2dcf18d04851569c, local8_6_m2dcf18d04851569c));
      if (local7_5_m2dcf18d04851569c == 7) {
         arg2_m2dcf18d04851569c.scheduleTick(arg3_m2dcf18d04851569c, arg1_m2dcf18d04851569c.getBlock(), 20);
      }

      return local8_6_m2dcf18d04851569c;
   }

   @Override
   protected VoxelShape getCollisionShape(
      BlockState arg0_md9338405397d53a2, BlockGetter arg1_md9338405397d53a2, BlockPos arg2_md9338405397d53a2, CollisionContext arg3_md9338405397d53a2
   ) {
      return SHAPES[0];
   }

   public static BlockState extractProduce(
      Entity arg0_m468eb46169d8ef9f, BlockState arg1_m468eb46169d8ef9f, Level arg2_m468eb46169d8ef9f, BlockPos arg3_m468eb46169d8ef9f
   ) {
      if (!arg2_m468eb46169d8ef9f.isClientSide) {
         Vec3 local4_1_m468eb46169d8ef9f = Vec3.atLowerCornerWithOffset(arg3_m468eb46169d8ef9f, 0.5, 1.01, 0.5)
            .offsetRandom(arg2_m468eb46169d8ef9f.random, 0.7F);
         ItemEntity local5_2_m468eb46169d8ef9f = new ItemEntity(
            arg2_m468eb46169d8ef9f,
            local4_1_m468eb46169d8ef9f.x(),
            local4_1_m468eb46169d8ef9f.y(),
            local4_1_m468eb46169d8ef9f.z(),
            new ItemStack(Items.BONE_MEAL)
         );
         local5_2_m468eb46169d8ef9f.setDefaultPickUpDelay();
         arg2_m468eb46169d8ef9f.addFreshEntity(local5_2_m468eb46169d8ef9f);
      }

      BlockState local4_4_m468eb46169d8ef9f = empty(arg0_m468eb46169d8ef9f, arg1_m468eb46169d8ef9f, arg2_m468eb46169d8ef9f, arg3_m468eb46169d8ef9f);
      arg2_m468eb46169d8ef9f.playSound((Player)null, arg3_m468eb46169d8ef9f, SoundEvents.COMPOSTER_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
      return local4_4_m468eb46169d8ef9f;
   }

   @Override
   protected VoxelShape getShape(
      BlockState arg0_mf6626e9724f94c77, BlockGetter arg1_mf6626e9724f94c77, BlockPos arg2_mf6626e9724f94c77, CollisionContext arg3_mf6626e9724f94c77
   ) {
      return SHAPES[arg0_mf6626e9724f94c77.getValue(LEVEL)];
   }

   @Override
   protected boolean isPathfindable(BlockState arg0_m1294e572c9f2d0eb, PathComputationType arg1_m1294e572c9f2d0eb) {
      return false;
   }

   public static BlockState insertItem(
      Entity arg0_ma63809d7ca861708,
      BlockState arg1_ma63809d7ca861708,
      ServerLevel arg2_ma63809d7ca861708,
      ItemStack arg3_ma63809d7ca861708,
      BlockPos arg4_ma63809d7ca861708
   ) {
      int local5_1_ma63809d7ca861708 = arg1_ma63809d7ca861708.getValue(LEVEL);
      if (local5_1_ma63809d7ca861708 < 7 && COMPOSTABLES.containsKey(arg3_ma63809d7ca861708.getItem())) {
         BlockState local6_2_ma63809d7ca861708 = addItem(
            arg0_ma63809d7ca861708, arg1_ma63809d7ca861708, arg2_ma63809d7ca861708, arg4_ma63809d7ca861708, arg3_ma63809d7ca861708
         );
         arg3_ma63809d7ca861708.shrink(1);
         return local6_2_ma63809d7ca861708;
      } else {
         return arg1_ma63809d7ca861708;
      }
   }

   @Override
   public MapCodec<ComposterBlock> codec() {
      return CODEC;
   }

   static BlockState empty(
      @Nullable Entity arg0_me99d1afc9fe8d509, BlockState arg1_me99d1afc9fe8d509, LevelAccessor arg2_me99d1afc9fe8d509, BlockPos arg3_me99d1afc9fe8d509
   ) {
      BlockState local4_1_me99d1afc9fe8d509 = arg1_me99d1afc9fe8d509.setValue(LEVEL, 0);
      arg2_me99d1afc9fe8d509.setBlock(arg3_me99d1afc9fe8d509, local4_1_me99d1afc9fe8d509, 3);
      arg2_me99d1afc9fe8d509.gameEvent(GameEvent.BLOCK_CHANGE, arg3_me99d1afc9fe8d509, GameEvent.Context.of(arg0_me99d1afc9fe8d509, local4_1_me99d1afc9fe8d509));
      return local4_1_me99d1afc9fe8d509;
   }

   @Override
   protected boolean hasAnalogOutputSignal(BlockState arg0_mf336cf3540436bf8) {
      return true;
   }

   private static void add(float arg0_m22d9d1386fd0fe49, ItemLike arg1_m22d9d1386fd0fe49) {
      COMPOSTABLES.put(arg1_m22d9d1386fd0fe49.asItem(), arg0_m22d9d1386fd0fe49);
   }

   @Override
   protected int getAnalogOutputSignal(BlockState arg0_m96aa2c020a5df378, Level arg1_m96aa2c020a5df378, BlockPos arg2_m96aa2c020a5df378) {
      return arg0_m96aa2c020a5df378.getValue(LEVEL);
   }

   public static void bootStrap() {
      COMPOSTABLES.defaultReturnValue(-1.0F);
      float local0_0_m55b673222758d9c1 = 0.3F;
      float local1_1_m55b673222758d9c1 = 0.5F;
      float local2_2_m55b673222758d9c1 = 0.65F;
      float local3_3_m55b673222758d9c1 = 0.85F;
      float local4_4_m55b673222758d9c1 = 1.0F;
      add(0.3F, Items.JUNGLE_LEAVES);
      add(0.3F, Items.OAK_LEAVES);
      add(0.3F, Items.SPRUCE_LEAVES);
      add(0.3F, Items.DARK_OAK_LEAVES);
      add(0.3F, Items.PALE_OAK_LEAVES);
      add(0.3F, Items.ACACIA_LEAVES);
      add(0.3F, Items.CHERRY_LEAVES);
      add(0.3F, Items.BIRCH_LEAVES);
      add(0.3F, Items.AZALEA_LEAVES);
      add(0.3F, Items.MANGROVE_LEAVES);
      add(0.3F, Items.OAK_SAPLING);
      add(0.3F, Items.SPRUCE_SAPLING);
      add(0.3F, Items.BIRCH_SAPLING);
      add(0.3F, Items.JUNGLE_SAPLING);
      add(0.3F, Items.ACACIA_SAPLING);
      add(0.3F, Items.CHERRY_SAPLING);
      add(0.3F, Items.DARK_OAK_SAPLING);
      add(0.3F, Items.PALE_OAK_SAPLING);
      add(0.3F, Items.MANGROVE_PROPAGULE);
      add(0.3F, Items.BEETROOT_SEEDS);
      add(0.3F, Items.DRIED_KELP);
      add(0.3F, Items.SHORT_GRASS);
      add(0.3F, Items.KELP);
      add(0.3F, Items.MELON_SEEDS);
      add(0.3F, Items.PUMPKIN_SEEDS);
      add(0.3F, Items.SEAGRASS);
      add(0.3F, Items.SWEET_BERRIES);
      add(0.3F, Items.GLOW_BERRIES);
      add(0.3F, Items.WHEAT_SEEDS);
      add(0.3F, Items.MOSS_CARPET);
      add(0.3F, Items.PALE_MOSS_CARPET);
      add(0.3F, Items.PALE_HANGING_MOSS);
      add(0.3F, Items.PINK_PETALS);
      add(0.3F, Items.SMALL_DRIPLEAF);
      add(0.3F, Items.HANGING_ROOTS);
      add(0.3F, Items.MANGROVE_ROOTS);
      add(0.3F, Items.TORCHFLOWER_SEEDS);
      add(0.3F, Items.PITCHER_POD);
      add(0.5F, Items.DRIED_KELP_BLOCK);
      add(0.5F, Items.TALL_GRASS);
      add(0.5F, Items.FLOWERING_AZALEA_LEAVES);
      add(0.5F, Items.CACTUS);
      add(0.5F, Items.SUGAR_CANE);
      add(0.5F, Items.VINE);
      add(0.5F, Items.NETHER_SPROUTS);
      add(0.5F, Items.WEEPING_VINES);
      add(0.5F, Items.TWISTING_VINES);
      add(0.5F, Items.MELON_SLICE);
      add(0.5F, Items.GLOW_LICHEN);
      add(0.65F, Items.SEA_PICKLE);
      add(0.65F, Items.LILY_PAD);
      add(0.65F, Items.PUMPKIN);
      add(0.65F, Items.CARVED_PUMPKIN);
      add(0.65F, Items.MELON);
      add(0.65F, Items.APPLE);
      add(0.65F, Items.BEETROOT);
      add(0.65F, Items.CARROT);
      add(0.65F, Items.COCOA_BEANS);
      add(0.65F, Items.POTATO);
      add(0.65F, Items.WHEAT);
      add(0.65F, Items.BROWN_MUSHROOM);
      add(0.65F, Items.RED_MUSHROOM);
      add(0.65F, Items.MUSHROOM_STEM);
      add(0.65F, Items.CRIMSON_FUNGUS);
      add(0.65F, Items.WARPED_FUNGUS);
      add(0.65F, Items.NETHER_WART);
      add(0.65F, Items.CRIMSON_ROOTS);
      add(0.65F, Items.WARPED_ROOTS);
      add(0.65F, Items.SHROOMLIGHT);
      add(0.65F, Items.DANDELION);
      add(0.65F, Items.POPPY);
      add(0.65F, Items.BLUE_ORCHID);
      add(0.65F, Items.ALLIUM);
      add(0.65F, Items.AZURE_BLUET);
      add(0.65F, Items.RED_TULIP);
      add(0.65F, Items.ORANGE_TULIP);
      add(0.65F, Items.WHITE_TULIP);
      add(0.65F, Items.PINK_TULIP);
      add(0.65F, Items.OXEYE_DAISY);
      add(0.65F, Items.CORNFLOWER);
      add(0.65F, Items.LILY_OF_THE_VALLEY);
      add(0.65F, Items.WITHER_ROSE);
      add(0.65F, Items.OPEN_EYEBLOSSOM);
      add(0.65F, Items.CLOSED_EYEBLOSSOM);
      add(0.65F, Items.FERN);
      add(0.65F, Items.SUNFLOWER);
      add(0.65F, Items.LILAC);
      add(0.65F, Items.ROSE_BUSH);
      add(0.65F, Items.PEONY);
      add(0.65F, Items.LARGE_FERN);
      add(0.65F, Items.SPORE_BLOSSOM);
      add(0.65F, Items.AZALEA);
      add(0.65F, Items.MOSS_BLOCK);
      add(0.65F, Items.PALE_MOSS_BLOCK);
      add(0.65F, Items.BIG_DRIPLEAF);
      add(0.85F, Items.HAY_BLOCK);
      add(0.85F, Items.BROWN_MUSHROOM_BLOCK);
      add(0.85F, Items.RED_MUSHROOM_BLOCK);
      add(0.85F, Items.NETHER_WART_BLOCK);
      add(0.85F, Items.WARPED_WART_BLOCK);
      add(0.85F, Items.FLOWERING_AZALEA);
      add(0.85F, Items.BREAD);
      add(0.85F, Items.BAKED_POTATO);
      add(0.85F, Items.COOKIE);
      add(0.85F, Items.TORCHFLOWER);
      add(0.85F, Items.PITCHER_PLANT);
      add(1.0F, Items.CAKE);
      add(1.0F, Items.PUMPKIN_PIE);
   }

   @Override
   protected InteractionResult useWithoutItem(
      BlockState arg0_m5de66796c9bd9ba2,
      Level arg1_m5de66796c9bd9ba2,
      BlockPos arg2_m5de66796c9bd9ba2,
      Player arg3_m5de66796c9bd9ba2,
      BlockHitResult arg4_m5de66796c9bd9ba2
   ) {
      int local6_1_m5de66796c9bd9ba2 = arg0_m5de66796c9bd9ba2.getValue(LEVEL);
      if (local6_1_m5de66796c9bd9ba2 == 8) {
         extractProduce(arg3_m5de66796c9bd9ba2, arg0_m5de66796c9bd9ba2, arg1_m5de66796c9bd9ba2, arg2_m5de66796c9bd9ba2);
         return InteractionResult.SUCCESS;
      } else {
         return InteractionResult.PASS;
      }
   }

   public ComposterBlock(BlockBehaviour.Properties arg0_mfd6a5f68f2cc44cc) {
      super(arg0_mfd6a5f68f2cc44cc);
      this.registerDefaultState(this.stateDefinition.any().setValue(LEVEL, 0));
   }

   @Override
   protected VoxelShape getInteractionShape(BlockState arg0_m688674745d47117a, BlockGetter arg1_m688674745d47117a, BlockPos arg2_m688674745d47117a) {
      return OUTER_SHAPE;
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_m52fe4b353222bb90) {
      arg0_m52fe4b353222bb90.add(LEVEL);
   }

   @Override
   protected InteractionResult useItemOn(
      ItemStack arg0_m5b338111544d7064,
      BlockState arg1_m5b338111544d7064,
      Level arg2_m5b338111544d7064,
      BlockPos arg3_m5b338111544d7064,
      Player arg4_m5b338111544d7064,
      InteractionHand arg5_m5b338111544d7064,
      BlockHitResult arg6_m5b338111544d7064
   ) {
      int local8_1_m5b338111544d7064 = arg1_m5b338111544d7064.getValue(LEVEL);
      if (local8_1_m5b338111544d7064 < 8 && COMPOSTABLES.containsKey(arg0_m5b338111544d7064.getItem())) {
         if (local8_1_m5b338111544d7064 < 7 && !arg2_m5b338111544d7064.isClientSide) {
            BlockState local9_2_m5b338111544d7064 = addItem(
               arg4_m5b338111544d7064, arg1_m5b338111544d7064, arg2_m5b338111544d7064, arg3_m5b338111544d7064, arg0_m5b338111544d7064
            );
            arg2_m5b338111544d7064.levelEvent(1500, arg3_m5b338111544d7064, arg1_m5b338111544d7064 != local9_2_m5b338111544d7064 ? 1 : 0);
            arg4_m5b338111544d7064.awardStat(Stats.ITEM_USED.get(arg0_m5b338111544d7064.getItem()));
            arg0_m5b338111544d7064.consume(1, arg4_m5b338111544d7064);
         }

         return InteractionResult.SUCCESS;
      } else {
         return super.useItemOn(
            arg0_m5b338111544d7064,
            arg1_m5b338111544d7064,
            arg2_m5b338111544d7064,
            arg3_m5b338111544d7064,
            arg4_m5b338111544d7064,
            arg5_m5b338111544d7064,
            arg6_m5b338111544d7064
         );
      }
   }

   public static void handleFill(Level arg0_m33f3657291e850ab, BlockPos arg1_m33f3657291e850ab, boolean arg2_m33f3657291e850ab) {
      BlockState local3_1_m33f3657291e850ab = arg0_m33f3657291e850ab.getBlockState(arg1_m33f3657291e850ab);
      arg0_m33f3657291e850ab.playLocalSound(
         arg1_m33f3657291e850ab,
         arg2_m33f3657291e850ab ? SoundEvents.COMPOSTER_FILL_SUCCESS : SoundEvents.COMPOSTER_FILL,
         SoundSource.BLOCKS,
         1.0F,
         1.0F,
         false
      );
      double local4_4_m33f3657291e850ab = local3_1_m33f3657291e850ab.getShape(arg0_m33f3657291e850ab, arg1_m33f3657291e850ab).max(Direction.Axis.Y, 0.5, 0.5)
         + 0.03125;
      double local6_5_m33f3657291e850ab = 0.13125F;
      double local8_6_m33f3657291e850ab = 0.7375F;
      RandomSource local10_7_m33f3657291e850ab = arg0_m33f3657291e850ab.getRandom();

      for (int local11_8_m33f3657291e850ab = 0; local11_8_m33f3657291e850ab < 10; local11_8_m33f3657291e850ab++) {
         double local12_9_m33f3657291e850ab = local10_7_m33f3657291e850ab.nextGaussian() * 0.02;
         double local14_10_m33f3657291e850ab = local10_7_m33f3657291e850ab.nextGaussian() * 0.02;
         double local16_11_m33f3657291e850ab = local10_7_m33f3657291e850ab.nextGaussian() * 0.02;
         arg0_m33f3657291e850ab.addParticle(
            ParticleTypes.COMPOSTER,
            arg1_m33f3657291e850ab.getX() + 0.13125F + 0.7375F * local10_7_m33f3657291e850ab.nextFloat(),
            arg1_m33f3657291e850ab.getY() + local4_4_m33f3657291e850ab + local10_7_m33f3657291e850ab.nextFloat() * (1.0 - local4_4_m33f3657291e850ab),
            arg1_m33f3657291e850ab.getZ() + 0.13125F + 0.7375F * local10_7_m33f3657291e850ab.nextFloat(),
            local12_9_m33f3657291e850ab,
            local14_10_m33f3657291e850ab,
            local16_11_m33f3657291e850ab
         );
      }
   }

   @Override
   protected void tick(
      BlockState arg0_me7901d55a0a1ea65, ServerLevel arg1_me7901d55a0a1ea65, BlockPos arg2_me7901d55a0a1ea65, RandomSource arg3_me7901d55a0a1ea65
   ) {
      if (arg0_me7901d55a0a1ea65.getValue(LEVEL) == 7) {
         arg1_me7901d55a0a1ea65.setBlock(arg2_me7901d55a0a1ea65, arg0_me7901d55a0a1ea65.cycle(LEVEL), 3);
         arg1_me7901d55a0a1ea65.playSound((Player)null, arg2_me7901d55a0a1ea65, SoundEvents.COMPOSTER_READY, SoundSource.BLOCKS, 1.0F, 1.0F);
      }
   }

   static class EmptyContainer extends SimpleContainer implements WorldlyContainer {
      @Override
      public boolean canTakeItemThroughFace(int arg0_m4b6e24bc8a51ed0c, ItemStack arg1_m4b6e24bc8a51ed0c, Direction arg2_m4b6e24bc8a51ed0c) {
         return false;
      }

      @Override
      public int[] getSlotsForFace(Direction arg0_ma8b77903b0544fff) {
         return new int[0];
      }

      public EmptyContainer() {
         super(0);
      }

      @Override
      public boolean canPlaceItemThroughFace(int arg0_mbd84fb27b0da5a85, ItemStack arg1_mbd84fb27b0da5a85, @Nullable Direction arg2_mbd84fb27b0da5a85) {
         return false;
      }
   }

   static class InputContainer extends SimpleContainer implements WorldlyContainer {
      private final BlockState state;
      private final LevelAccessor level;
      private final BlockPos pos;
      private boolean changed;

      @Override
      public int getMaxStackSize() {
         return 1;
      }

      public InputContainer(BlockState arg0_ma1a6744b7da38dc8, LevelAccessor arg1_ma1a6744b7da38dc8, BlockPos arg2_ma1a6744b7da38dc8) {
         super(1);
         this.state = arg0_ma1a6744b7da38dc8;
         this.level = arg1_ma1a6744b7da38dc8;
         this.pos = arg2_ma1a6744b7da38dc8;
      }

      @Override
      public int[] getSlotsForFace(Direction arg0_m89a17dd7a75a3f11) {
         return arg0_m89a17dd7a75a3f11 == Direction.UP ? new int[]{0} : new int[0];
      }

      @Override
      public boolean canTakeItemThroughFace(int arg0_m9870e1345e9b6127, ItemStack arg1_m9870e1345e9b6127, Direction arg2_m9870e1345e9b6127) {
         return false;
      }

      @Override
      public boolean canPlaceItemThroughFace(int arg0_mc6b019f199f3fbce, ItemStack arg1_mc6b019f199f3fbce, @Nullable Direction arg2_mc6b019f199f3fbce) {
         return !this.changed && arg2_mc6b019f199f3fbce == Direction.UP && ComposterBlock.COMPOSTABLES.containsKey(arg1_mc6b019f199f3fbce.getItem());
      }

      @Override
      public void setChanged() {
         ItemStack local1_1_m6bce06478cc86a72 = this.getItem(0);
         if (!local1_1_m6bce06478cc86a72.isEmpty()) {
            this.changed = true;
            BlockState local2_2_m6bce06478cc86a72 = ComposterBlock.addItem(null, this.state, this.level, this.pos, local1_1_m6bce06478cc86a72);
            this.level.levelEvent(1500, this.pos, local2_2_m6bce06478cc86a72 != this.state ? 1 : 0);
            this.removeItemNoUpdate(0);
         }
      }
   }

   static class OutputContainer extends SimpleContainer implements WorldlyContainer {
      private final BlockState state;
      private final LevelAccessor level;
      private final BlockPos pos;
      private boolean changed;

      @Override
      public void setChanged() {
         ComposterBlock.empty(null, this.state, this.level, this.pos);
         this.changed = true;
      }

      @Override
      public int[] getSlotsForFace(Direction arg0_m637db5b549bec633) {
         return arg0_m637db5b549bec633 == Direction.DOWN ? new int[]{0} : new int[0];
      }

      public OutputContainer(
         BlockState arg0_m8a231ce171f430cb, LevelAccessor arg1_m8a231ce171f430cb, BlockPos arg2_m8a231ce171f430cb, ItemStack arg3_m8a231ce171f430cb
      ) {
         super(arg3_m8a231ce171f430cb);
         this.state = arg0_m8a231ce171f430cb;
         this.level = arg1_m8a231ce171f430cb;
         this.pos = arg2_m8a231ce171f430cb;
      }

      @Override
      public boolean canTakeItemThroughFace(int arg0_m0e802d9fccfab8a8, ItemStack arg1_m0e802d9fccfab8a8, Direction arg2_m0e802d9fccfab8a8) {
         return !this.changed && arg2_m0e802d9fccfab8a8 == Direction.DOWN && arg1_m0e802d9fccfab8a8.is(Items.BONE_MEAL);
      }

      @Override
      public int getMaxStackSize() {
         return 1;
      }

      @Override
      public boolean canPlaceItemThroughFace(int arg0_m130e207dbec7d806, ItemStack arg1_m130e207dbec7d806, @Nullable Direction arg2_m130e207dbec7d806) {
         return false;
      }
   }
}
