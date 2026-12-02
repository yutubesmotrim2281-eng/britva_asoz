package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import java.util.List;
import java.util.Objects;
import java.util.function.BiConsumer;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.WitherSkull;
import net.minecraft.world.entity.vehicle.MinecartTNT;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.entity.BeehiveBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.VoxelShape;

public class BeehiveBlock extends BaseEntityBlock {
   public static final MapCodec<BeehiveBlock> CODEC = simpleCodec(BeehiveBlock::new);
   public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
   public static final IntegerProperty HONEY_LEVEL = BlockStateProperties.LEVEL_HONEY;
   public static final int MAX_HONEY_LEVELS = 5;
   private static final int SHEARED_HONEYCOMB_COUNT = 3;

   @Override
   protected InteractionResult useItemOn(
      ItemStack arg0_mcad093457335b790,
      BlockState arg1_mcad093457335b790,
      Level arg2_mcad093457335b790,
      BlockPos arg3_mcad093457335b790,
      Player arg4_mcad093457335b790,
      InteractionHand arg5_mcad093457335b790,
      BlockHitResult arg6_mcad093457335b790
   ) {
      int local8_1_mcad093457335b790 = arg1_mcad093457335b790.getValue(HONEY_LEVEL);
      boolean local9_2_mcad093457335b790 = false;
      if (local8_1_mcad093457335b790 >= 5) {
         Item local10_3_mcad093457335b790 = arg0_mcad093457335b790.getItem();
         if (arg0_mcad093457335b790.is(Items.SHEARS)) {
            arg2_mcad093457335b790.playSound(
               arg4_mcad093457335b790,
               arg4_mcad093457335b790.getX(),
               arg4_mcad093457335b790.getY(),
               arg4_mcad093457335b790.getZ(),
               SoundEvents.BEEHIVE_SHEAR,
               SoundSource.BLOCKS,
               1.0F,
               1.0F
            );
            dropHoneycomb(arg2_mcad093457335b790, arg3_mcad093457335b790);
            arg0_mcad093457335b790.hurtAndBreak(1, arg4_mcad093457335b790, LivingEntity.getSlotForHand(arg5_mcad093457335b790));
            local9_2_mcad093457335b790 = true;
            arg2_mcad093457335b790.gameEvent(arg4_mcad093457335b790, GameEvent.SHEAR, arg3_mcad093457335b790);
         } else if (arg0_mcad093457335b790.is(Items.GLASS_BOTTLE)) {
            arg0_mcad093457335b790.shrink(1);
            arg2_mcad093457335b790.playSound(
               arg4_mcad093457335b790,
               arg4_mcad093457335b790.getX(),
               arg4_mcad093457335b790.getY(),
               arg4_mcad093457335b790.getZ(),
               SoundEvents.BOTTLE_FILL,
               SoundSource.BLOCKS,
               1.0F,
               1.0F
            );
            if (arg0_mcad093457335b790.isEmpty()) {
               arg4_mcad093457335b790.setItemInHand(arg5_mcad093457335b790, new ItemStack(Items.HONEY_BOTTLE));
            } else if (!arg4_mcad093457335b790.getInventory().add(new ItemStack(Items.HONEY_BOTTLE))) {
               arg4_mcad093457335b790.drop(new ItemStack(Items.HONEY_BOTTLE), false);
            }

            local9_2_mcad093457335b790 = true;
            arg2_mcad093457335b790.gameEvent(arg4_mcad093457335b790, GameEvent.FLUID_PICKUP, arg3_mcad093457335b790);
         }

         if (!arg2_mcad093457335b790.isClientSide() && local9_2_mcad093457335b790) {
            arg4_mcad093457335b790.awardStat(Stats.ITEM_USED.get(local10_3_mcad093457335b790));
         }
      }

      if (local9_2_mcad093457335b790) {
         if (!CampfireBlock.isSmokeyPos(arg2_mcad093457335b790, arg3_mcad093457335b790)) {
            if (this.hiveContainsBees(arg2_mcad093457335b790, arg3_mcad093457335b790)) {
               this.angerNearbyBees(arg2_mcad093457335b790, arg3_mcad093457335b790);
            }

            this.releaseBeesAndResetHoneyLevel(
               arg2_mcad093457335b790, arg1_mcad093457335b790, arg3_mcad093457335b790, arg4_mcad093457335b790, BeehiveBlockEntity.BeeReleaseStatus.EMERGENCY
            );
         } else {
            this.resetHoneyLevel(arg2_mcad093457335b790, arg1_mcad093457335b790, arg3_mcad093457335b790);
         }

         return InteractionResult.SUCCESS;
      } else {
         return super.useItemOn(
            arg0_mcad093457335b790,
            arg1_mcad093457335b790,
            arg2_mcad093457335b790,
            arg3_mcad093457335b790,
            arg4_mcad093457335b790,
            arg5_mcad093457335b790,
            arg6_mcad093457335b790
         );
      }
   }

   private void spawnFluidParticle(
      Level arg0_m93537f27944b0889,
      double arg1_m93537f27944b0889,
      double arg2_m93537f27944b0889,
      double arg3_m93537f27944b0889,
      double arg4_m93537f27944b0889,
      double arg5_m93537f27944b0889
   ) {
      arg0_m93537f27944b0889.addParticle(
         ParticleTypes.DRIPPING_HONEY,
         Mth.lerp(arg0_m93537f27944b0889.random.nextDouble(), arg1_m93537f27944b0889, arg2_m93537f27944b0889),
         arg5_m93537f27944b0889,
         Mth.lerp(arg0_m93537f27944b0889.random.nextDouble(), arg3_m93537f27944b0889, arg4_m93537f27944b0889),
         0.0,
         0.0,
         0.0
      );
   }

   @Override
   public void playerDestroy(
      Level arg0_m61377a5dbf9ec349,
      Player arg1_m61377a5dbf9ec349,
      BlockPos arg2_m61377a5dbf9ec349,
      BlockState arg3_m61377a5dbf9ec349,
      @Nullable BlockEntity arg4_m61377a5dbf9ec349,
      ItemStack arg5_m61377a5dbf9ec349
   ) {
      super.playerDestroy(
         arg0_m61377a5dbf9ec349, arg1_m61377a5dbf9ec349, arg2_m61377a5dbf9ec349, arg3_m61377a5dbf9ec349, arg4_m61377a5dbf9ec349, arg5_m61377a5dbf9ec349
      );
      if (!arg0_m61377a5dbf9ec349.isClientSide && arg4_m61377a5dbf9ec349 instanceof BeehiveBlockEntity local7_1_m61377a5dbf9ec349) {
         if (!EnchantmentHelper.hasTag(arg5_m61377a5dbf9ec349, EnchantmentTags.PREVENTS_BEE_SPAWNS_WHEN_MINING)) {
            local7_1_m61377a5dbf9ec349.emptyAllLivingFromHive(arg1_m61377a5dbf9ec349, arg3_m61377a5dbf9ec349, BeehiveBlockEntity.BeeReleaseStatus.EMERGENCY);
            arg0_m61377a5dbf9ec349.updateNeighbourForOutputSignal(arg2_m61377a5dbf9ec349, this);
            this.angerNearbyBees(arg0_m61377a5dbf9ec349, arg2_m61377a5dbf9ec349);
         }

         CriteriaTriggers.BEE_NEST_DESTROYED
            .trigger((ServerPlayer)arg1_m61377a5dbf9ec349, arg3_m61377a5dbf9ec349, arg5_m61377a5dbf9ec349, local7_1_m61377a5dbf9ec349.getOccupantCount());
      }
   }

   @Nullable
   @Override
   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
      Level arg0_m4dc6de494457d224, BlockState arg1_m4dc6de494457d224, BlockEntityType<T> arg2_m4dc6de494457d224
   ) {
      return arg0_m4dc6de494457d224.isClientSide ? null : createTickerHelper(arg2_m4dc6de494457d224, BlockEntityType.BEEHIVE, BeehiveBlockEntity::serverTick);
   }

   @Override
   public BlockState mirror(BlockState arg0_mc51e6c2f25518361, Mirror arg1_mc51e6c2f25518361) {
      return arg0_mc51e6c2f25518361.rotate(arg1_mc51e6c2f25518361.getRotation(arg0_mc51e6c2f25518361.getValue(FACING)));
   }

   @Nullable
   @Override
   public BlockEntity newBlockEntity(BlockPos arg0_m10a1a10b812916b4, BlockState arg1_m10a1a10b812916b4) {
      return new BeehiveBlockEntity(arg0_m10a1a10b812916b4, arg1_m10a1a10b812916b4);
   }

   @Override
   protected boolean hasAnalogOutputSignal(BlockState arg0_me66452d5df388dbd) {
      return true;
   }

   public static void dropHoneycomb(Level arg0_m759f01f2c4e9ba93, BlockPos arg1_m759f01f2c4e9ba93) {
      popResource(arg0_m759f01f2c4e9ba93, arg1_m759f01f2c4e9ba93, new ItemStack(Items.HONEYCOMB, 3));
   }

   @Override
   public BlockState rotate(BlockState arg0_mcfc35796c07ca571, Rotation arg1_mcfc35796c07ca571) {
      return arg0_mcfc35796c07ca571.setValue(FACING, arg1_mcfc35796c07ca571.rotate(arg0_mcfc35796c07ca571.getValue(FACING)));
   }

   @Override
   public MapCodec<BeehiveBlock> codec() {
      return CODEC;
   }

   @Override
   protected void onExplosionHit(
      BlockState arg0_m7e916f3dfd0fb002,
      ServerLevel arg1_m7e916f3dfd0fb002,
      BlockPos arg2_m7e916f3dfd0fb002,
      Explosion arg3_m7e916f3dfd0fb002,
      BiConsumer<ItemStack, BlockPos> arg4_m7e916f3dfd0fb002
   ) {
      super.onExplosionHit(arg0_m7e916f3dfd0fb002, arg1_m7e916f3dfd0fb002, arg2_m7e916f3dfd0fb002, arg3_m7e916f3dfd0fb002, arg4_m7e916f3dfd0fb002);
      this.angerNearbyBees(arg1_m7e916f3dfd0fb002, arg2_m7e916f3dfd0fb002);
   }

   public void releaseBeesAndResetHoneyLevel(
      Level arg0_ma01a0d6b70a04b94,
      BlockState arg1_ma01a0d6b70a04b94,
      BlockPos arg2_ma01a0d6b70a04b94,
      @Nullable Player arg3_ma01a0d6b70a04b94,
      BeehiveBlockEntity.BeeReleaseStatus arg4_ma01a0d6b70a04b94
   ) {
      this.resetHoneyLevel(arg0_ma01a0d6b70a04b94, arg1_ma01a0d6b70a04b94, arg2_ma01a0d6b70a04b94);
      if (arg0_ma01a0d6b70a04b94.getBlockEntity(arg2_ma01a0d6b70a04b94) instanceof BeehiveBlockEntity local6_1_ma01a0d6b70a04b94) {
         local6_1_ma01a0d6b70a04b94.emptyAllLivingFromHive(arg3_ma01a0d6b70a04b94, arg1_ma01a0d6b70a04b94, arg4_ma01a0d6b70a04b94);
      }
   }

   private void trySpawnDripParticles(Level arg0_m148c2e1192d69fc4, BlockPos arg1_m148c2e1192d69fc4, BlockState arg2_m148c2e1192d69fc4) {
      if (arg2_m148c2e1192d69fc4.getFluidState().isEmpty() && !(arg0_m148c2e1192d69fc4.random.nextFloat() < 0.3F)) {
         VoxelShape local4_1_m148c2e1192d69fc4 = arg2_m148c2e1192d69fc4.getCollisionShape(arg0_m148c2e1192d69fc4, arg1_m148c2e1192d69fc4);
         double local5_2_m148c2e1192d69fc4 = local4_1_m148c2e1192d69fc4.max(Direction.Axis.Y);
         if (local5_2_m148c2e1192d69fc4 >= 1.0 && !arg2_m148c2e1192d69fc4.is(BlockTags.IMPERMEABLE)) {
            double local7_3_m148c2e1192d69fc4 = local4_1_m148c2e1192d69fc4.min(Direction.Axis.Y);
            if (local7_3_m148c2e1192d69fc4 > 0.0) {
               this.spawnParticle(
                  arg0_m148c2e1192d69fc4, arg1_m148c2e1192d69fc4, local4_1_m148c2e1192d69fc4, arg1_m148c2e1192d69fc4.getY() + local7_3_m148c2e1192d69fc4 - 0.05
               );
            } else {
               BlockPos local9_5_m148c2e1192d69fc4 = arg1_m148c2e1192d69fc4.below();
               BlockState local10_6_m148c2e1192d69fc4 = arg0_m148c2e1192d69fc4.getBlockState(local9_5_m148c2e1192d69fc4);
               VoxelShape local11_7_m148c2e1192d69fc4 = local10_6_m148c2e1192d69fc4.getCollisionShape(arg0_m148c2e1192d69fc4, local9_5_m148c2e1192d69fc4);
               double local12_8_m148c2e1192d69fc4 = local11_7_m148c2e1192d69fc4.max(Direction.Axis.Y);
               if ((
                     local12_8_m148c2e1192d69fc4 < 1.0
                        || !local10_6_m148c2e1192d69fc4.isCollisionShapeFullBlock(arg0_m148c2e1192d69fc4, local9_5_m148c2e1192d69fc4)
                  )
                  && local10_6_m148c2e1192d69fc4.getFluidState().isEmpty()) {
                  this.spawnParticle(arg0_m148c2e1192d69fc4, arg1_m148c2e1192d69fc4, local4_1_m148c2e1192d69fc4, arg1_m148c2e1192d69fc4.getY() - 0.05);
               }
            }
         }
      }
   }

   @Override
   protected List<ItemStack> getDrops(BlockState arg0_m14c825e31e370949, LootParams.Builder arg1_m14c825e31e370949) {
      Entity local3_1_m14c825e31e370949 = arg1_m14c825e31e370949.getOptionalParameter(LootContextParams.THIS_ENTITY);
      if (local3_1_m14c825e31e370949 instanceof PrimedTnt
         || local3_1_m14c825e31e370949 instanceof Creeper
         || local3_1_m14c825e31e370949 instanceof WitherSkull
         || local3_1_m14c825e31e370949 instanceof WitherBoss
         || local3_1_m14c825e31e370949 instanceof MinecartTNT) {
         BlockEntity local4_3_m14c825e31e370949 = arg1_m14c825e31e370949.getOptionalParameter(LootContextParams.BLOCK_ENTITY);
         if (local4_3_m14c825e31e370949 instanceof BeehiveBlockEntity local5_4_m14c825e31e370949) {
            local5_4_m14c825e31e370949.emptyAllLivingFromHive(null, arg0_m14c825e31e370949, BeehiveBlockEntity.BeeReleaseStatus.EMERGENCY);
         }
      }

      return super.getDrops(arg0_m14c825e31e370949, arg1_m14c825e31e370949);
   }

   public BeehiveBlock(BlockBehaviour.Properties arg0_m34b9857dfbdb8b62) {
      super(arg0_m34b9857dfbdb8b62);
      this.registerDefaultState(this.stateDefinition.any().setValue(HONEY_LEVEL, 0).setValue(FACING, Direction.NORTH));
   }

   @Override
   protected BlockState updateShape(
      BlockState arg0_m0f699a901cc358b4,
      LevelReader arg1_m0f699a901cc358b4,
      ScheduledTickAccess arg2_m0f699a901cc358b4,
      BlockPos arg3_m0f699a901cc358b4,
      Direction arg4_m0f699a901cc358b4,
      BlockPos arg5_m0f699a901cc358b4,
      BlockState arg6_m0f699a901cc358b4,
      RandomSource arg7_m0f699a901cc358b4
   ) {
      if (arg1_m0f699a901cc358b4.getBlockState(arg5_m0f699a901cc358b4).getBlock() instanceof FireBlock
         && arg1_m0f699a901cc358b4.getBlockEntity(arg3_m0f699a901cc358b4) instanceof BeehiveBlockEntity local9_1_m0f699a901cc358b4) {
         local9_1_m0f699a901cc358b4.emptyAllLivingFromHive(null, arg0_m0f699a901cc358b4, BeehiveBlockEntity.BeeReleaseStatus.EMERGENCY);
      }

      return super.updateShape(
         arg0_m0f699a901cc358b4,
         arg1_m0f699a901cc358b4,
         arg2_m0f699a901cc358b4,
         arg3_m0f699a901cc358b4,
         arg4_m0f699a901cc358b4,
         arg5_m0f699a901cc358b4,
         arg6_m0f699a901cc358b4,
         arg7_m0f699a901cc358b4
      );
   }

   private void angerNearbyBees(Level arg0_m919759f87e208dbc, BlockPos arg1_m919759f87e208dbc) {
      AABB local3_1_m919759f87e208dbc = new AABB(arg1_m919759f87e208dbc).inflate(8.0, 6.0, 8.0);
      List<Bee> local4_2_m919759f87e208dbc = arg0_m919759f87e208dbc.getEntitiesOfClass(Bee.class, local3_1_m919759f87e208dbc);
      if (!local4_2_m919759f87e208dbc.isEmpty()) {
         List<Player> local5_3_m919759f87e208dbc = arg0_m919759f87e208dbc.getEntitiesOfClass(Player.class, local3_1_m919759f87e208dbc);
         if (local5_3_m919759f87e208dbc.isEmpty()) {
            return;
         }

         for (Bee local7_6_m919759f87e208dbc : local4_2_m919759f87e208dbc) {
            if (local7_6_m919759f87e208dbc.getTarget() == null) {
               Player local8_7_m919759f87e208dbc = Util.getRandom(local5_3_m919759f87e208dbc, arg0_m919759f87e208dbc.random);
               local7_6_m919759f87e208dbc.setTarget(local8_7_m919759f87e208dbc);
            }
         }
      }
   }

   @Override
   public BlockState getStateForPlacement(BlockPlaceContext arg0_m9558bd54ff175d10) {
      return this.defaultBlockState().setValue(FACING, arg0_m9558bd54ff175d10.getHorizontalDirection().getOpposite());
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_m01f6ac58f67426bf) {
      arg0_m01f6ac58f67426bf.add(HONEY_LEVEL, FACING);
   }

   private void spawnParticle(Level arg0_m5b79fb5312db6f0a, BlockPos arg1_m5b79fb5312db6f0a, VoxelShape arg2_m5b79fb5312db6f0a, double arg3_m5b79fb5312db6f0a) {
      this.spawnFluidParticle(
         arg0_m5b79fb5312db6f0a,
         arg1_m5b79fb5312db6f0a.getX() + arg2_m5b79fb5312db6f0a.min(Direction.Axis.X),
         arg1_m5b79fb5312db6f0a.getX() + arg2_m5b79fb5312db6f0a.max(Direction.Axis.X),
         arg1_m5b79fb5312db6f0a.getZ() + arg2_m5b79fb5312db6f0a.min(Direction.Axis.Z),
         arg1_m5b79fb5312db6f0a.getZ() + arg2_m5b79fb5312db6f0a.max(Direction.Axis.Z),
         arg3_m5b79fb5312db6f0a
      );
   }

   @Override
   public void animateTick(
      BlockState arg0_me3e5cf27ec33ec0a, Level arg1_me3e5cf27ec33ec0a, BlockPos arg2_me3e5cf27ec33ec0a, RandomSource arg3_me3e5cf27ec33ec0a
   ) {
      if (arg0_me3e5cf27ec33ec0a.getValue(HONEY_LEVEL) >= 5) {
         for (int local5_1_me3e5cf27ec33ec0a = 0; local5_1_me3e5cf27ec33ec0a < arg3_me3e5cf27ec33ec0a.nextInt(1) + 1; local5_1_me3e5cf27ec33ec0a++) {
            this.trySpawnDripParticles(arg1_me3e5cf27ec33ec0a, arg2_me3e5cf27ec33ec0a, arg0_me3e5cf27ec33ec0a);
         }
      }
   }

   public void resetHoneyLevel(Level arg0_m2a511a8c0a008ec9, BlockState arg1_m2a511a8c0a008ec9, BlockPos arg2_m2a511a8c0a008ec9) {
      arg0_m2a511a8c0a008ec9.setBlock(arg2_m2a511a8c0a008ec9, arg1_m2a511a8c0a008ec9.setValue(HONEY_LEVEL, 0), 3);
   }

   @Override
   public void appendHoverText(
      ItemStack arg0_m3d526949ac4753e7, Item.TooltipContext arg1_m3d526949ac4753e7, List<Component> arg2_m3d526949ac4753e7, TooltipFlag arg3_m3d526949ac4753e7
   ) {
      super.appendHoverText(arg0_m3d526949ac4753e7, arg1_m3d526949ac4753e7, arg2_m3d526949ac4753e7, arg3_m3d526949ac4753e7);
      BlockItemStateProperties local5_1_m3d526949ac4753e7 = arg0_m3d526949ac4753e7.getOrDefault(DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY);
      int local6_2_m3d526949ac4753e7 = Objects.requireNonNullElse(local5_1_m3d526949ac4753e7.get(HONEY_LEVEL), 0);
      int local7_3_m3d526949ac4753e7 = arg0_m3d526949ac4753e7.getOrDefault(DataComponents.BEES, List.of()).size();
      arg2_m3d526949ac4753e7.add(Component.translatable("container.beehive.bees", local7_3_m3d526949ac4753e7, 3).withStyle(ChatFormatting.GRAY));
      arg2_m3d526949ac4753e7.add(Component.translatable("container.beehive.honey", local6_2_m3d526949ac4753e7, 5).withStyle(ChatFormatting.GRAY));
   }

   @Override
   protected int getAnalogOutputSignal(BlockState arg0_mbb84ae993c55817a, Level arg1_mbb84ae993c55817a, BlockPos arg2_mbb84ae993c55817a) {
      return arg0_mbb84ae993c55817a.getValue(HONEY_LEVEL);
   }

   @Override
   protected ItemStack getCloneItemStack(
      LevelReader arg0_m8e1525b043fe49ec, BlockPos arg1_m8e1525b043fe49ec, BlockState arg2_m8e1525b043fe49ec, boolean arg3_m8e1525b043fe49ec
   ) {
      ItemStack local5_1_m8e1525b043fe49ec = super.getCloneItemStack(
         arg0_m8e1525b043fe49ec, arg1_m8e1525b043fe49ec, arg2_m8e1525b043fe49ec, arg3_m8e1525b043fe49ec
      );
      if (arg3_m8e1525b043fe49ec) {
         local5_1_m8e1525b043fe49ec.set(
            DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY.with(HONEY_LEVEL, arg2_m8e1525b043fe49ec.getValue(HONEY_LEVEL))
         );
      }

      return local5_1_m8e1525b043fe49ec;
   }

   private boolean hiveContainsBees(Level arg0_m647c5e1d8e365c56, BlockPos arg1_m647c5e1d8e365c56) {
      return arg0_m647c5e1d8e365c56.getBlockEntity(arg1_m647c5e1d8e365c56) instanceof BeehiveBlockEntity local3_1_m647c5e1d8e365c56
         ? !local3_1_m647c5e1d8e365c56.isEmpty()
         : false;
   }

   @Override
   public BlockState playerWillDestroy(
      Level arg0_m333383471c69d582, BlockPos arg1_m333383471c69d582, BlockState arg2_m333383471c69d582, Player arg3_m333383471c69d582
   ) {
      if (arg0_m333383471c69d582 instanceof ServerLevel local5_1_m333383471c69d582
         && arg3_m333383471c69d582.isCreative()
         && local5_1_m333383471c69d582.getGameRules().getBoolean(GameRules.RULE_DOBLOCKDROPS)
         && arg0_m333383471c69d582.getBlockEntity(arg1_m333383471c69d582) instanceof BeehiveBlockEntity local6_2_m333383471c69d582) {
         int local7_3_m333383471c69d582 = arg2_m333383471c69d582.getValue(HONEY_LEVEL);
         boolean local8_6_m333383471c69d582 = !local6_2_m333383471c69d582.isEmpty();
         if (local8_6_m333383471c69d582 || local7_3_m333383471c69d582 > 0) {
            ItemStack local9_8_m333383471c69d582 = new ItemStack(this);
            local9_8_m333383471c69d582.applyComponents(local6_2_m333383471c69d582.collectComponents());
            local9_8_m333383471c69d582.set(DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY.with(HONEY_LEVEL, local7_3_m333383471c69d582));
            ItemEntity local10_9_m333383471c69d582 = new ItemEntity(
               arg0_m333383471c69d582, arg1_m333383471c69d582.getX(), arg1_m333383471c69d582.getY(), arg1_m333383471c69d582.getZ(), local9_8_m333383471c69d582
            );
            local10_9_m333383471c69d582.setDefaultPickUpDelay();
            arg0_m333383471c69d582.addFreshEntity(local10_9_m333383471c69d582);
         }
      }

      return super.playerWillDestroy(arg0_m333383471c69d582, arg1_m333383471c69d582, arg2_m333383471c69d582, arg3_m333383471c69d582);
   }
}
