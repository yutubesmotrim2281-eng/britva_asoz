package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import java.util.List;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.DecoratedPotBlockEntity;
import net.minecraft.world.level.block.entity.PotDecorations;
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
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class DecoratedPotBlock extends BaseEntityBlock implements SimpleWaterloggedBlock {
   public static final MapCodec<DecoratedPotBlock> CODEC = simpleCodec(DecoratedPotBlock::new);
   public static final ResourceLocation SHERDS_DYNAMIC_DROP_ID = ResourceLocation.withDefaultNamespace("sherds");
   private static final VoxelShape BOUNDING_BOX = Block.box(1.0, 0.0, 1.0, 15.0, 16.0, 15.0);
   private static final EnumProperty<Direction> HORIZONTAL_FACING = BlockStateProperties.HORIZONTAL_FACING;
   public static final BooleanProperty CRACKED = BlockStateProperties.CRACKED;
   private static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

   @Nullable
   @Override
   public BlockEntity newBlockEntity(BlockPos arg0_m284e522a140ff524, BlockState arg1_m284e522a140ff524) {
      return new DecoratedPotBlockEntity(arg0_m284e522a140ff524, arg1_m284e522a140ff524);
   }

   @Override
   protected VoxelShape getShape(
      BlockState arg0_m9564769f6e824783, BlockGetter arg1_m9564769f6e824783, BlockPos arg2_m9564769f6e824783, CollisionContext arg3_m9564769f6e824783
   ) {
      return BOUNDING_BOX;
   }

   @Override
   protected SoundType getSoundType(BlockState arg0_m300b18149fcedaa9) {
      return arg0_m300b18149fcedaa9.getValue(CRACKED) ? SoundType.DECORATED_POT_CRACKED : SoundType.DECORATED_POT;
   }

   @Override
   protected BlockState rotate(BlockState arg0_m7af9b41e436c02be, Rotation arg1_m7af9b41e436c02be) {
      return arg0_m7af9b41e436c02be.setValue(HORIZONTAL_FACING, arg1_m7af9b41e436c02be.rotate(arg0_m7af9b41e436c02be.getValue(HORIZONTAL_FACING)));
   }

   protected DecoratedPotBlock(BlockBehaviour.Properties arg0_mb6eb333e9fccdc57) {
      super(arg0_mb6eb333e9fccdc57);
      this.registerDefaultState(this.stateDefinition.any().setValue(HORIZONTAL_FACING, Direction.NORTH).setValue(WATERLOGGED, false).setValue(CRACKED, false));
   }

   @Override
   protected InteractionResult useItemOn(
      ItemStack arg0_mab5d8b4ad591e504,
      BlockState arg1_mab5d8b4ad591e504,
      Level arg2_mab5d8b4ad591e504,
      BlockPos arg3_mab5d8b4ad591e504,
      Player arg4_mab5d8b4ad591e504,
      InteractionHand arg5_mab5d8b4ad591e504,
      BlockHitResult arg6_mab5d8b4ad591e504
   ) {
      if (arg2_mab5d8b4ad591e504.getBlockEntity(arg3_mab5d8b4ad591e504) instanceof DecoratedPotBlockEntity local8_1_mab5d8b4ad591e504) {
         if (arg2_mab5d8b4ad591e504.isClientSide) {
            return InteractionResult.SUCCESS;
         }

         ItemStack local9_3_mab5d8b4ad591e504 = local8_1_mab5d8b4ad591e504.getTheItem();
         if (!arg0_mab5d8b4ad591e504.isEmpty()
            && (
               local9_3_mab5d8b4ad591e504.isEmpty()
                  || ItemStack.isSameItemSameComponents(local9_3_mab5d8b4ad591e504, arg0_mab5d8b4ad591e504)
                     && local9_3_mab5d8b4ad591e504.getCount() < local9_3_mab5d8b4ad591e504.getMaxStackSize()
            )) {
            local8_1_mab5d8b4ad591e504.wobble(DecoratedPotBlockEntity.WobbleStyle.POSITIVE);
            arg4_mab5d8b4ad591e504.awardStat(Stats.ITEM_USED.get(arg0_mab5d8b4ad591e504.getItem()));
            ItemStack local10_5_mab5d8b4ad591e504 = arg0_mab5d8b4ad591e504.consumeAndReturn(1, arg4_mab5d8b4ad591e504);
            float local11_6_mab5d8b4ad591e504;
            if (local8_1_mab5d8b4ad591e504.isEmpty()) {
               local8_1_mab5d8b4ad591e504.setTheItem(local10_5_mab5d8b4ad591e504);
               local11_6_mab5d8b4ad591e504 = (float)local10_5_mab5d8b4ad591e504.getCount() / local10_5_mab5d8b4ad591e504.getMaxStackSize();
            } else {
               local9_3_mab5d8b4ad591e504.grow(1);
               local11_6_mab5d8b4ad591e504 = (float)local9_3_mab5d8b4ad591e504.getCount() / local9_3_mab5d8b4ad591e504.getMaxStackSize();
            }

            arg2_mab5d8b4ad591e504.playSound(
               (Player)null, arg3_mab5d8b4ad591e504, SoundEvents.DECORATED_POT_INSERT, SoundSource.BLOCKS, 1.0F, 0.7F + 0.5F * local11_6_mab5d8b4ad591e504
            );
            if (arg2_mab5d8b4ad591e504 instanceof ServerLevel local12_9_mab5d8b4ad591e504) {
               local12_9_mab5d8b4ad591e504.sendParticles(
                  ParticleTypes.DUST_PLUME,
                  arg3_mab5d8b4ad591e504.getX() + 0.5,
                  arg3_mab5d8b4ad591e504.getY() + 1.2,
                  arg3_mab5d8b4ad591e504.getZ() + 0.5,
                  7,
                  0.0,
                  0.0,
                  0.0,
                  0.0
               );
            }

            local8_1_mab5d8b4ad591e504.setChanged();
            arg2_mab5d8b4ad591e504.gameEvent(arg4_mab5d8b4ad591e504, GameEvent.BLOCK_CHANGE, arg3_mab5d8b4ad591e504);
            return InteractionResult.SUCCESS;
         } else {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
         }
      } else {
         return InteractionResult.PASS;
      }
   }

   @Override
   protected int getAnalogOutputSignal(BlockState arg0_m3ded67bd0b337108, Level arg1_m3ded67bd0b337108, BlockPos arg2_m3ded67bd0b337108) {
      return AbstractContainerMenu.getRedstoneSignalFromBlockEntity(arg1_m3ded67bd0b337108.getBlockEntity(arg2_m3ded67bd0b337108));
   }

   @Override
   protected void onRemove(
      BlockState arg0_md237b32d492c7987,
      Level arg1_md237b32d492c7987,
      BlockPos arg2_md237b32d492c7987,
      BlockState arg3_md237b32d492c7987,
      boolean arg4_md237b32d492c7987
   ) {
      Containers.dropContentsOnDestroy(arg0_md237b32d492c7987, arg3_md237b32d492c7987, arg1_md237b32d492c7987, arg2_md237b32d492c7987);
      super.onRemove(arg0_md237b32d492c7987, arg1_md237b32d492c7987, arg2_md237b32d492c7987, arg3_md237b32d492c7987, arg4_md237b32d492c7987);
   }

   @Override
   protected ItemStack getCloneItemStack(
      LevelReader arg0_mf608bbb5de06540c, BlockPos arg1_mf608bbb5de06540c, BlockState arg2_mf608bbb5de06540c, boolean arg3_mf608bbb5de06540c
   ) {
      if (arg0_mf608bbb5de06540c.getBlockEntity(arg1_mf608bbb5de06540c) instanceof DecoratedPotBlockEntity local5_1_mf608bbb5de06540c) {
         PotDecorations local6_2_mf608bbb5de06540c = local5_1_mf608bbb5de06540c.getDecorations();
         return DecoratedPotBlockEntity.createDecoratedPotItem(local6_2_mf608bbb5de06540c);
      } else {
         return super.getCloneItemStack(arg0_mf608bbb5de06540c, arg1_mf608bbb5de06540c, arg2_mf608bbb5de06540c, arg3_mf608bbb5de06540c);
      }
   }

   @Override
   protected List<ItemStack> getDrops(BlockState arg0_m7764274ec65d62a6, LootParams.Builder arg1_m7764274ec65d62a6) {
      BlockEntity local3_1_m7764274ec65d62a6 = arg1_m7764274ec65d62a6.getOptionalParameter(LootContextParams.BLOCK_ENTITY);
      if (local3_1_m7764274ec65d62a6 instanceof DecoratedPotBlockEntity local4_2_m7764274ec65d62a6) {
         arg1_m7764274ec65d62a6.withDynamicDrop(SHERDS_DYNAMIC_DROP_ID, arg1_m609814c5b3f314fd -> {
            for (Item local3_2_m609814c5b3f314fd : local4_2_m7764274ec65d62a6.getDecorations().ordered()) {
               arg1_m609814c5b3f314fd.accept(local3_2_m609814c5b3f314fd.getDefaultInstance());
            }
         });
      }

      return super.getDrops(arg0_m7764274ec65d62a6, arg1_m7764274ec65d62a6);
   }

   @Override
   public BlockState getStateForPlacement(BlockPlaceContext arg0_m8408fe08b134070c) {
      FluidState local2_1_m8408fe08b134070c = arg0_m8408fe08b134070c.getLevel().getFluidState(arg0_m8408fe08b134070c.getClickedPos());
      return this.defaultBlockState()
         .setValue(HORIZONTAL_FACING, arg0_m8408fe08b134070c.getHorizontalDirection())
         .setValue(WATERLOGGED, local2_1_m8408fe08b134070c.getType() == Fluids.WATER)
         .setValue(CRACKED, false);
   }

   @Override
   protected BlockState mirror(BlockState arg0_mc021f2a335d2d42c, Mirror arg1_mc021f2a335d2d42c) {
      return arg0_mc021f2a335d2d42c.rotate(arg1_mc021f2a335d2d42c.getRotation(arg0_mc021f2a335d2d42c.getValue(HORIZONTAL_FACING)));
   }

   @Override
   public void appendHoverText(
      ItemStack arg0_mb50a1726481e8481, Item.TooltipContext arg1_mb50a1726481e8481, List<Component> arg2_mb50a1726481e8481, TooltipFlag arg3_mb50a1726481e8481
   ) {
      super.appendHoverText(arg0_mb50a1726481e8481, arg1_mb50a1726481e8481, arg2_mb50a1726481e8481, arg3_mb50a1726481e8481);
      PotDecorations local5_1_mb50a1726481e8481 = arg0_mb50a1726481e8481.getOrDefault(DataComponents.POT_DECORATIONS, PotDecorations.EMPTY);
      if (!local5_1_mb50a1726481e8481.equals(PotDecorations.EMPTY)) {
         arg2_mb50a1726481e8481.add(CommonComponents.EMPTY);
         Stream.of(local5_1_mb50a1726481e8481.front(), local5_1_mb50a1726481e8481.left(), local5_1_mb50a1726481e8481.right(), local5_1_mb50a1726481e8481.back())
            .forEach(
               arg1_md8195be4cb74be70 -> arg2_mb50a1726481e8481.add(
                  new ItemStack(arg1_md8195be4cb74be70.orElse(Items.BRICK), 1).getHoverName().plainCopy().withStyle(ChatFormatting.GRAY)
               )
            );
      }
   }

   @Override
   protected boolean hasAnalogOutputSignal(BlockState arg0_m3ba00666b49c8da8) {
      return true;
   }

   @Override
   protected FluidState getFluidState(BlockState arg0_m7cfc902315f627b5) {
      return arg0_m7cfc902315f627b5.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(arg0_m7cfc902315f627b5);
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_md36d5d5fe87cba93) {
      arg0_md36d5d5fe87cba93.add(HORIZONTAL_FACING, WATERLOGGED, CRACKED);
   }

   @Override
   public BlockState playerWillDestroy(
      Level arg0_m1c8e020772aee982, BlockPos arg1_m1c8e020772aee982, BlockState arg2_m1c8e020772aee982, Player arg3_m1c8e020772aee982
   ) {
      ItemStack local5_1_m1c8e020772aee982 = arg3_m1c8e020772aee982.getMainHandItem();
      BlockState local6_2_m1c8e020772aee982 = arg2_m1c8e020772aee982;
      if (local5_1_m1c8e020772aee982.is(ItemTags.BREAKS_DECORATED_POTS)
         && !EnchantmentHelper.hasTag(local5_1_m1c8e020772aee982, EnchantmentTags.PREVENTS_DECORATED_POT_SHATTERING)) {
         local6_2_m1c8e020772aee982 = arg2_m1c8e020772aee982.setValue(CRACKED, true);
         arg0_m1c8e020772aee982.setBlock(arg1_m1c8e020772aee982, local6_2_m1c8e020772aee982, 4);
      }

      return super.playerWillDestroy(arg0_m1c8e020772aee982, arg1_m1c8e020772aee982, local6_2_m1c8e020772aee982, arg3_m1c8e020772aee982);
   }

   @Override
   public MapCodec<DecoratedPotBlock> codec() {
      return CODEC;
   }

   @Override
   protected BlockState updateShape(
      BlockState arg0_mccc6b25d9e7ab198,
      LevelReader arg1_mccc6b25d9e7ab198,
      ScheduledTickAccess arg2_mccc6b25d9e7ab198,
      BlockPos arg3_mccc6b25d9e7ab198,
      Direction arg4_mccc6b25d9e7ab198,
      BlockPos arg5_mccc6b25d9e7ab198,
      BlockState arg6_mccc6b25d9e7ab198,
      RandomSource arg7_mccc6b25d9e7ab198
   ) {
      if (arg0_mccc6b25d9e7ab198.getValue(WATERLOGGED)) {
         arg2_mccc6b25d9e7ab198.scheduleTick(arg3_mccc6b25d9e7ab198, Fluids.WATER, Fluids.WATER.getTickDelay(arg1_mccc6b25d9e7ab198));
      }

      return super.updateShape(
         arg0_mccc6b25d9e7ab198,
         arg1_mccc6b25d9e7ab198,
         arg2_mccc6b25d9e7ab198,
         arg3_mccc6b25d9e7ab198,
         arg4_mccc6b25d9e7ab198,
         arg5_mccc6b25d9e7ab198,
         arg6_mccc6b25d9e7ab198,
         arg7_mccc6b25d9e7ab198
      );
   }

   @Override
   protected boolean isPathfindable(BlockState arg0_mac6a051c40cb9884, PathComputationType arg1_mac6a051c40cb9884) {
      return false;
   }

   @Override
   protected InteractionResult useWithoutItem(
      BlockState arg0_m645cf958b143aeab,
      Level arg1_m645cf958b143aeab,
      BlockPos arg2_m645cf958b143aeab,
      Player arg3_m645cf958b143aeab,
      BlockHitResult arg4_m645cf958b143aeab
   ) {
      if (arg1_m645cf958b143aeab.getBlockEntity(arg2_m645cf958b143aeab) instanceof DecoratedPotBlockEntity local6_1_m645cf958b143aeab) {
         arg1_m645cf958b143aeab.playSound((Player)null, arg2_m645cf958b143aeab, SoundEvents.DECORATED_POT_INSERT_FAIL, SoundSource.BLOCKS, 1.0F, 1.0F);
         local6_1_m645cf958b143aeab.wobble(DecoratedPotBlockEntity.WobbleStyle.NEGATIVE);
         arg1_m645cf958b143aeab.gameEvent(arg3_m645cf958b143aeab, GameEvent.BLOCK_CHANGE, arg2_m645cf958b143aeab);
         return InteractionResult.SUCCESS;
      } else {
         return InteractionResult.PASS;
      }
   }

   @Override
   protected void onProjectileHit(
      Level arg0_m5f4d086f20d045a7, BlockState arg1_m5f4d086f20d045a7, BlockHitResult arg2_m5f4d086f20d045a7, Projectile arg3_m5f4d086f20d045a7
   ) {
      BlockPos local5_1_m5f4d086f20d045a7 = arg2_m5f4d086f20d045a7.getBlockPos();
      if (arg0_m5f4d086f20d045a7 instanceof ServerLevel local6_2_m5f4d086f20d045a7
         && arg3_m5f4d086f20d045a7.mayInteract(local6_2_m5f4d086f20d045a7, local5_1_m5f4d086f20d045a7)
         && arg3_m5f4d086f20d045a7.mayBreak(local6_2_m5f4d086f20d045a7)) {
         arg0_m5f4d086f20d045a7.setBlock(local5_1_m5f4d086f20d045a7, arg1_m5f4d086f20d045a7.setValue(CRACKED, true), 4);
         arg0_m5f4d086f20d045a7.destroyBlock(local5_1_m5f4d086f20d045a7, true, arg3_m5f4d086f20d045a7);
      }
   }
}
