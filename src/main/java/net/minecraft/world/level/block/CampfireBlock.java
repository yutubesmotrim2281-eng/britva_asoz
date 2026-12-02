package net.minecraft.world.level.block;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipePropertySet;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.CampfireBlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.item.crafting.CampfireCookingRecipe;

public class CampfireBlock extends BaseEntityBlock implements SimpleWaterloggedBlock {
   public static final MapCodec<CampfireBlock> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m3c1e589612602515 -> arg0_m3c1e589612602515.group(
            Codec.BOOL.fieldOf("spawn_particles").forGetter(arg0_m31124d72337e4554 -> arg0_m31124d72337e4554.spawnParticles),
            Codec.intRange(0, 1000).fieldOf("fire_damage").forGetter(arg0_mea7a878262536b53 -> arg0_mea7a878262536b53.fireDamage),
            propertiesCodec()
         )
         .apply(arg0_m3c1e589612602515, CampfireBlock::new)
   );
   protected static final VoxelShape SHAPE = Block.box(0.0, 0.0, 0.0, 16.0, 7.0, 16.0);
   public static final BooleanProperty LIT = BlockStateProperties.LIT;
   public static final BooleanProperty SIGNAL_FIRE = BlockStateProperties.SIGNAL_FIRE;
   public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
   public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
   private static final VoxelShape VIRTUAL_FENCE_POST = Block.box(6.0, 0.0, 6.0, 10.0, 16.0, 10.0);
   private static final int SMOKE_DISTANCE = 5;
   private final boolean spawnParticles;
   private final int fireDamage;

   @Nullable
   @Override
   public BlockState getStateForPlacement(BlockPlaceContext arg0_m65f19739aefebe9c) {
      LevelAccessor local2_1_m65f19739aefebe9c = arg0_m65f19739aefebe9c.getLevel();
      BlockPos local3_2_m65f19739aefebe9c = arg0_m65f19739aefebe9c.getClickedPos();
      boolean local4_5_m65f19739aefebe9c = local2_1_m65f19739aefebe9c.getFluidState(local3_2_m65f19739aefebe9c).getType() == Fluids.WATER;
      return this.defaultBlockState()
         .setValue(WATERLOGGED, local4_5_m65f19739aefebe9c)
         .setValue(SIGNAL_FIRE, this.isSmokeSource(local2_1_m65f19739aefebe9c.getBlockState(local3_2_m65f19739aefebe9c.below())))
         .setValue(LIT, !local4_5_m65f19739aefebe9c)
         .setValue(FACING, arg0_m65f19739aefebe9c.getHorizontalDirection());
   }

   @Override
   protected InteractionResult useItemOn(
      ItemStack arg0_m412bb52ba9a8ddbb,
      BlockState arg1_m412bb52ba9a8ddbb,
      Level arg2_m412bb52ba9a8ddbb,
      BlockPos arg3_m412bb52ba9a8ddbb,
      Player arg4_m412bb52ba9a8ddbb,
      InteractionHand arg5_m412bb52ba9a8ddbb,
      BlockHitResult arg6_m412bb52ba9a8ddbb
   ) {
      if (arg2_m412bb52ba9a8ddbb.getBlockEntity(arg3_m412bb52ba9a8ddbb) instanceof CampfireBlockEntity local8_1_m412bb52ba9a8ddbb) {
         ItemStack local9_2_m412bb52ba9a8ddbb = arg4_m412bb52ba9a8ddbb.getItemInHand(arg5_m412bb52ba9a8ddbb);
         if (arg2_m412bb52ba9a8ddbb.recipeAccess().propertySet(RecipePropertySet.CAMPFIRE_INPUT).test(local9_2_m412bb52ba9a8ddbb)) {
            if (arg2_m412bb52ba9a8ddbb instanceof ServerLevel local10_3_m412bb52ba9a8ddbb
               && local8_1_m412bb52ba9a8ddbb.placeFood(local10_3_m412bb52ba9a8ddbb, arg4_m412bb52ba9a8ddbb, local9_2_m412bb52ba9a8ddbb)) {
               arg4_m412bb52ba9a8ddbb.awardStat(Stats.INTERACT_WITH_CAMPFIRE);
               return InteractionResult.SUCCESS_SERVER;
            }

            return InteractionResult.CONSUME;
         }
      }

      return InteractionResult.TRY_WITH_EMPTY_HAND;
   }

   @Override
   public MapCodec<CampfireBlock> codec() {
      return CODEC;
   }

   @Override
   protected BlockState rotate(BlockState arg0_m7ac530a82918282b, Rotation arg1_m7ac530a82918282b) {
      return arg0_m7ac530a82918282b.setValue(FACING, arg1_m7ac530a82918282b.rotate(arg0_m7ac530a82918282b.getValue(FACING)));
   }

   public static boolean isLitCampfire(BlockState arg0_md56c3a7011c02099) {
      return arg0_md56c3a7011c02099.hasProperty(LIT) && arg0_md56c3a7011c02099.is(BlockTags.CAMPFIRES) && arg0_md56c3a7011c02099.getValue(LIT);
   }

   public CampfireBlock(boolean arg0_m6398a6ee1ab065cc, int arg1_m6398a6ee1ab065cc, BlockBehaviour.Properties arg2_m6398a6ee1ab065cc) {
      super(arg2_m6398a6ee1ab065cc);
      this.spawnParticles = arg0_m6398a6ee1ab065cc;
      this.fireDamage = arg1_m6398a6ee1ab065cc;
      this.registerDefaultState(
         this.stateDefinition.any().setValue(LIT, true).setValue(SIGNAL_FIRE, false).setValue(WATERLOGGED, false).setValue(FACING, Direction.NORTH)
      );
   }

   @Override
   public BlockEntity newBlockEntity(BlockPos arg0_m74b1d409d326f6ec, BlockState arg1_m74b1d409d326f6ec) {
      return new CampfireBlockEntity(arg0_m74b1d409d326f6ec, arg1_m74b1d409d326f6ec);
   }

   @Override
   protected void onRemove(
      BlockState arg0_md26f459448a115c7,
      Level arg1_md26f459448a115c7,
      BlockPos arg2_md26f459448a115c7,
      BlockState arg3_md26f459448a115c7,
      boolean arg4_md26f459448a115c7
   ) {
      if (!arg0_md26f459448a115c7.is(arg3_md26f459448a115c7.getBlock())) {
         BlockEntity local6_1_md26f459448a115c7 = arg1_md26f459448a115c7.getBlockEntity(arg2_md26f459448a115c7);
         if (local6_1_md26f459448a115c7 instanceof CampfireBlockEntity) {
            Containers.dropContents(arg1_md26f459448a115c7, arg2_md26f459448a115c7, ((CampfireBlockEntity)local6_1_md26f459448a115c7).getItems());
         }

         super.onRemove(arg0_md26f459448a115c7, arg1_md26f459448a115c7, arg2_md26f459448a115c7, arg3_md26f459448a115c7, arg4_md26f459448a115c7);
      }
   }

   @Override
   protected FluidState getFluidState(BlockState arg0_ma600888aecd35c3c) {
      return arg0_ma600888aecd35c3c.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(arg0_ma600888aecd35c3c);
   }

   @Override
   public void animateTick(
      BlockState arg0_md541ac2eb91e25b3, Level arg1_md541ac2eb91e25b3, BlockPos arg2_md541ac2eb91e25b3, RandomSource arg3_md541ac2eb91e25b3
   ) {
      if (arg0_md541ac2eb91e25b3.getValue(LIT)) {
         if (arg3_md541ac2eb91e25b3.nextInt(10) == 0) {
            arg1_md541ac2eb91e25b3.playLocalSound(
               arg2_md541ac2eb91e25b3.getX() + 0.5,
               arg2_md541ac2eb91e25b3.getY() + 0.5,
               arg2_md541ac2eb91e25b3.getZ() + 0.5,
               SoundEvents.CAMPFIRE_CRACKLE,
               SoundSource.BLOCKS,
               0.5F + arg3_md541ac2eb91e25b3.nextFloat(),
               arg3_md541ac2eb91e25b3.nextFloat() * 0.7F + 0.6F,
               false
            );
         }

         if (this.spawnParticles && arg3_md541ac2eb91e25b3.nextInt(5) == 0) {
            for (int local5_2_md541ac2eb91e25b3 = 0; local5_2_md541ac2eb91e25b3 < arg3_md541ac2eb91e25b3.nextInt(1) + 1; local5_2_md541ac2eb91e25b3++) {
               arg1_md541ac2eb91e25b3.addParticle(
                  ParticleTypes.LAVA,
                  arg2_md541ac2eb91e25b3.getX() + 0.5,
                  arg2_md541ac2eb91e25b3.getY() + 0.5,
                  arg2_md541ac2eb91e25b3.getZ() + 0.5,
                  arg3_md541ac2eb91e25b3.nextFloat() / 2.0F,
                  5.0E-5,
                  arg3_md541ac2eb91e25b3.nextFloat() / 2.0F
               );
            }
         }
      }
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_m13808f19a81c9ede) {
      arg0_m13808f19a81c9ede.add(LIT, SIGNAL_FIRE, WATERLOGGED, FACING);
   }

   private boolean isSmokeSource(BlockState arg0_m89a98327bfb55dd4) {
      return arg0_m89a98327bfb55dd4.is(Blocks.HAY_BLOCK);
   }

   @Override
   protected BlockState mirror(BlockState arg0_m9f929d4ee5df9f45, Mirror arg1_m9f929d4ee5df9f45) {
      return arg0_m9f929d4ee5df9f45.rotate(arg1_m9f929d4ee5df9f45.getRotation(arg0_m9f929d4ee5df9f45.getValue(FACING)));
   }

   public static boolean canLight(BlockState arg0_mc531e015e57dafad) {
      return arg0_mc531e015e57dafad.is(
            BlockTags.CAMPFIRES, arg0_m50c8afd4c7e762af -> arg0_m50c8afd4c7e762af.hasProperty(WATERLOGGED) && arg0_m50c8afd4c7e762af.hasProperty(LIT)
         )
         && !arg0_mc531e015e57dafad.getValue(WATERLOGGED)
         && !arg0_mc531e015e57dafad.getValue(LIT);
   }

   @Override
   protected void entityInside(BlockState arg0_m45bea1d5c587942d, Level arg1_m45bea1d5c587942d, BlockPos arg2_m45bea1d5c587942d, Entity arg3_m45bea1d5c587942d) {
      if (arg0_m45bea1d5c587942d.getValue(LIT) && arg3_m45bea1d5c587942d instanceof LivingEntity) {
         arg3_m45bea1d5c587942d.hurt(arg1_m45bea1d5c587942d.damageSources().campfire(), this.fireDamage);
      }

      super.entityInside(arg0_m45bea1d5c587942d, arg1_m45bea1d5c587942d, arg2_m45bea1d5c587942d, arg3_m45bea1d5c587942d);
   }

   public static boolean isSmokeyPos(Level arg0_mac5989e88eecc764, BlockPos arg1_mac5989e88eecc764) {
      for (int local2_1_mac5989e88eecc764 = 1; local2_1_mac5989e88eecc764 <= 5; local2_1_mac5989e88eecc764++) {
         BlockPos local3_2_mac5989e88eecc764 = arg1_mac5989e88eecc764.below(local2_1_mac5989e88eecc764);
         BlockState local4_3_mac5989e88eecc764 = arg0_mac5989e88eecc764.getBlockState(local3_2_mac5989e88eecc764);
         if (isLitCampfire(local4_3_mac5989e88eecc764)) {
            return true;
         }

         boolean local5_5_mac5989e88eecc764 = Shapes.joinIsNotEmpty(
            VIRTUAL_FENCE_POST,
            local4_3_mac5989e88eecc764.getCollisionShape(arg0_mac5989e88eecc764, arg1_mac5989e88eecc764, CollisionContext.empty()),
            BooleanOp.AND
         );
         if (local5_5_mac5989e88eecc764) {
            BlockState local6_6_mac5989e88eecc764 = arg0_mac5989e88eecc764.getBlockState(local3_2_mac5989e88eecc764.below());
            return isLitCampfire(local6_6_mac5989e88eecc764);
         }
      }

      return false;
   }

   @Override
   protected boolean isPathfindable(BlockState arg0_md924ed8c052a388c, PathComputationType arg1_md924ed8c052a388c) {
      return false;
   }

   @Nullable
   @Override
   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
      Level arg0_m6a12bad5aabd987d, BlockState arg1_m6a12bad5aabd987d, BlockEntityType<T> arg2_m6a12bad5aabd987d
   ) {
      if (arg0_m6a12bad5aabd987d instanceof ServerLevel local4_1_m6a12bad5aabd987d) {
         if (arg1_m6a12bad5aabd987d.getValue(LIT)) {
            RecipeManager.CachedCheck<SingleRecipeInput, net.minecraft.world.item.crafting.CampfireCookingRecipe> local5_2_m6a12bad5aabd987d = RecipeManager.createCheck(RecipeType.CAMPFIRE_COOKING);
            return createTickerHelper(
               arg2_m6a12bad5aabd987d,
               BlockEntityType.CAMPFIRE,
               (arg2_mc088cad8063cac81, arg3_mc088cad8063cac81, arg4_mc088cad8063cac81, arg5_mc088cad8063cac81) -> CampfireBlockEntity.cookTick(
                  local4_1_m6a12bad5aabd987d, arg3_mc088cad8063cac81, arg4_mc088cad8063cac81, arg5_mc088cad8063cac81, local5_2_m6a12bad5aabd987d
               )
            );
         } else {
            return createTickerHelper(arg2_m6a12bad5aabd987d, BlockEntityType.CAMPFIRE, CampfireBlockEntity::cooldownTick);
         }
      } else {
         return arg1_m6a12bad5aabd987d.getValue(LIT)
            ? createTickerHelper(arg2_m6a12bad5aabd987d, BlockEntityType.CAMPFIRE, CampfireBlockEntity::particleTick)
            : null;
      }
   }

   public static void dowse(
      @Nullable Entity arg0_mf5ce948e8ad205c3, LevelAccessor arg1_mf5ce948e8ad205c3, BlockPos arg2_mf5ce948e8ad205c3, BlockState arg3_mf5ce948e8ad205c3
   ) {
      if (arg1_mf5ce948e8ad205c3.isClientSide()) {
         for (int local4_1_mf5ce948e8ad205c3 = 0; local4_1_mf5ce948e8ad205c3 < 20; local4_1_mf5ce948e8ad205c3++) {
            makeParticles((Level)arg1_mf5ce948e8ad205c3, arg2_mf5ce948e8ad205c3, arg3_mf5ce948e8ad205c3.getValue(SIGNAL_FIRE), true);
         }
      }

      BlockEntity local4_3_mf5ce948e8ad205c3 = arg1_mf5ce948e8ad205c3.getBlockEntity(arg2_mf5ce948e8ad205c3);
      if (local4_3_mf5ce948e8ad205c3 instanceof CampfireBlockEntity) {
         ((CampfireBlockEntity)local4_3_mf5ce948e8ad205c3).dowse();
      }

      arg1_mf5ce948e8ad205c3.gameEvent(arg0_mf5ce948e8ad205c3, GameEvent.BLOCK_CHANGE, arg2_mf5ce948e8ad205c3);
   }

   @Override
   public boolean placeLiquid(
      LevelAccessor arg0_mcbc3e2d21eb64b7f, BlockPos arg1_mcbc3e2d21eb64b7f, BlockState arg2_mcbc3e2d21eb64b7f, FluidState arg3_mcbc3e2d21eb64b7f
   ) {
      if (!arg2_mcbc3e2d21eb64b7f.getValue(BlockStateProperties.WATERLOGGED) && arg3_mcbc3e2d21eb64b7f.getType() == Fluids.WATER) {
         boolean local5_1_mcbc3e2d21eb64b7f = arg2_mcbc3e2d21eb64b7f.getValue(LIT);
         if (local5_1_mcbc3e2d21eb64b7f) {
            if (!arg0_mcbc3e2d21eb64b7f.isClientSide()) {
               arg0_mcbc3e2d21eb64b7f.playSound(null, arg1_mcbc3e2d21eb64b7f, SoundEvents.GENERIC_EXTINGUISH_FIRE, SoundSource.BLOCKS, 1.0F, 1.0F);
            }

            dowse(null, arg0_mcbc3e2d21eb64b7f, arg1_mcbc3e2d21eb64b7f, arg2_mcbc3e2d21eb64b7f);
         }

         arg0_mcbc3e2d21eb64b7f.setBlock(arg1_mcbc3e2d21eb64b7f, arg2_mcbc3e2d21eb64b7f.setValue(WATERLOGGED, true).setValue(LIT, false), 3);
         arg0_mcbc3e2d21eb64b7f.scheduleTick(
            arg1_mcbc3e2d21eb64b7f, arg3_mcbc3e2d21eb64b7f.getType(), arg3_mcbc3e2d21eb64b7f.getType().getTickDelay(arg0_mcbc3e2d21eb64b7f)
         );
         return true;
      } else {
         return false;
      }
   }

   @Override
   protected VoxelShape getShape(
      BlockState arg0_m69ac3d1cbffa09ab, BlockGetter arg1_m69ac3d1cbffa09ab, BlockPos arg2_m69ac3d1cbffa09ab, CollisionContext arg3_m69ac3d1cbffa09ab
   ) {
      return SHAPE;
   }

   @Override
   protected BlockState updateShape(
      BlockState arg0_mb11f40c68a899957,
      LevelReader arg1_mb11f40c68a899957,
      ScheduledTickAccess arg2_mb11f40c68a899957,
      BlockPos arg3_mb11f40c68a899957,
      Direction arg4_mb11f40c68a899957,
      BlockPos arg5_mb11f40c68a899957,
      BlockState arg6_mb11f40c68a899957,
      RandomSource arg7_mb11f40c68a899957
   ) {
      if (arg0_mb11f40c68a899957.getValue(WATERLOGGED)) {
         arg2_mb11f40c68a899957.scheduleTick(arg3_mb11f40c68a899957, Fluids.WATER, Fluids.WATER.getTickDelay(arg1_mb11f40c68a899957));
      }

      return arg4_mb11f40c68a899957 == Direction.DOWN
         ? arg0_mb11f40c68a899957.setValue(SIGNAL_FIRE, this.isSmokeSource(arg6_mb11f40c68a899957))
         : super.updateShape(
            arg0_mb11f40c68a899957,
            arg1_mb11f40c68a899957,
            arg2_mb11f40c68a899957,
            arg3_mb11f40c68a899957,
            arg4_mb11f40c68a899957,
            arg5_mb11f40c68a899957,
            arg6_mb11f40c68a899957,
            arg7_mb11f40c68a899957
         );
   }

   @Override
   protected void onProjectileHit(
      Level arg0_m50578e0cadb5da34, BlockState arg1_m50578e0cadb5da34, BlockHitResult arg2_m50578e0cadb5da34, Projectile arg3_m50578e0cadb5da34
   ) {
      BlockPos local5_1_m50578e0cadb5da34 = arg2_m50578e0cadb5da34.getBlockPos();
      if (arg0_m50578e0cadb5da34 instanceof ServerLevel local6_2_m50578e0cadb5da34
         && arg3_m50578e0cadb5da34.isOnFire()
         && arg3_m50578e0cadb5da34.mayInteract(local6_2_m50578e0cadb5da34, local5_1_m50578e0cadb5da34)
         && !arg1_m50578e0cadb5da34.getValue(LIT)
         && !arg1_m50578e0cadb5da34.getValue(WATERLOGGED)) {
         arg0_m50578e0cadb5da34.setBlock(local5_1_m50578e0cadb5da34, arg1_m50578e0cadb5da34.setValue(BlockStateProperties.LIT, true), 11);
      }
   }

   public static void makeParticles(
      Level arg0_m0da583b789ab48e5, BlockPos arg1_m0da583b789ab48e5, boolean arg2_m0da583b789ab48e5, boolean arg3_m0da583b789ab48e5
   ) {
      RandomSource local4_1_m0da583b789ab48e5 = arg0_m0da583b789ab48e5.getRandom();
      SimpleParticleType local5_4_m0da583b789ab48e5 = arg2_m0da583b789ab48e5 ? ParticleTypes.CAMPFIRE_SIGNAL_SMOKE : ParticleTypes.CAMPFIRE_COSY_SMOKE;
      arg0_m0da583b789ab48e5.addAlwaysVisibleParticle(
         local5_4_m0da583b789ab48e5,
         true,
         arg1_m0da583b789ab48e5.getX() + 0.5 + local4_1_m0da583b789ab48e5.nextDouble() / 3.0 * (local4_1_m0da583b789ab48e5.nextBoolean() ? 1 : -1),
         arg1_m0da583b789ab48e5.getY() + local4_1_m0da583b789ab48e5.nextDouble() + local4_1_m0da583b789ab48e5.nextDouble(),
         arg1_m0da583b789ab48e5.getZ() + 0.5 + local4_1_m0da583b789ab48e5.nextDouble() / 3.0 * (local4_1_m0da583b789ab48e5.nextBoolean() ? 1 : -1),
         0.0,
         0.07,
         0.0
      );
      if (arg3_m0da583b789ab48e5) {
         arg0_m0da583b789ab48e5.addParticle(
            ParticleTypes.SMOKE,
            arg1_m0da583b789ab48e5.getX() + 0.5 + local4_1_m0da583b789ab48e5.nextDouble() / 4.0 * (local4_1_m0da583b789ab48e5.nextBoolean() ? 1 : -1),
            arg1_m0da583b789ab48e5.getY() + 0.4,
            arg1_m0da583b789ab48e5.getZ() + 0.5 + local4_1_m0da583b789ab48e5.nextDouble() / 4.0 * (local4_1_m0da583b789ab48e5.nextBoolean() ? 1 : -1),
            0.0,
            0.005,
            0.0
         );
      }
   }
}
