package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChiseledBookShelfBlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;

public class ChiseledBookShelfBlock extends BaseEntityBlock {
   public static final MapCodec<ChiseledBookShelfBlock> CODEC = simpleCodec(ChiseledBookShelfBlock::new);
   private static final int MAX_BOOKS_IN_STORAGE = 6;
   public static final int BOOKS_PER_ROW = 3;
   public static final List<BooleanProperty> SLOT_OCCUPIED_PROPERTIES = List.of(
      BlockStateProperties.CHISELED_BOOKSHELF_SLOT_0_OCCUPIED,
      BlockStateProperties.CHISELED_BOOKSHELF_SLOT_1_OCCUPIED,
      BlockStateProperties.CHISELED_BOOKSHELF_SLOT_2_OCCUPIED,
      BlockStateProperties.CHISELED_BOOKSHELF_SLOT_3_OCCUPIED,
      BlockStateProperties.CHISELED_BOOKSHELF_SLOT_4_OCCUPIED,
      BlockStateProperties.CHISELED_BOOKSHELF_SLOT_5_OCCUPIED
   );

   @Override
   protected boolean hasAnalogOutputSignal(BlockState arg0_m637bb868a1e00833) {
      return true;
   }

   private static int getSection(float arg0_m9026096b340289ba) {
      float local1_1_m9026096b340289ba = 0.0625F;
      float local2_2_m9026096b340289ba = 0.375F;
      if (arg0_m9026096b340289ba < 0.375F) {
         return 0;
      }

      float local3_4_m9026096b340289ba = 0.6875F;
      return arg0_m9026096b340289ba < 0.6875F ? 1 : 2;
   }

   @Override
   protected void onRemove(
      BlockState arg0_mc10639245a74993a,
      Level arg1_mc10639245a74993a,
      BlockPos arg2_mc10639245a74993a,
      BlockState arg3_mc10639245a74993a,
      boolean arg4_mc10639245a74993a
   ) {
      if (!arg0_mc10639245a74993a.is(arg3_mc10639245a74993a.getBlock())) {
         boolean local6_6_mc10639245a74993a;
         if (arg1_mc10639245a74993a.getBlockEntity(arg2_mc10639245a74993a) instanceof ChiseledBookShelfBlockEntity local7_1_mc10639245a74993a
            && !local7_1_mc10639245a74993a.isEmpty()) {
            for (int local8_2_mc10639245a74993a = 0; local8_2_mc10639245a74993a < 6; local8_2_mc10639245a74993a++) {
               ItemStack local9_3_mc10639245a74993a = local7_1_mc10639245a74993a.getItem(local8_2_mc10639245a74993a);
               if (!local9_3_mc10639245a74993a.isEmpty()) {
                  Containers.dropItemStack(
                     arg1_mc10639245a74993a,
                     arg2_mc10639245a74993a.getX(),
                     arg2_mc10639245a74993a.getY(),
                     arg2_mc10639245a74993a.getZ(),
                     local9_3_mc10639245a74993a
                  );
               }
            }

            local7_1_mc10639245a74993a.clearContent();
            local6_6_mc10639245a74993a = true;
         } else {
            local6_6_mc10639245a74993a = false;
         }

         super.onRemove(arg0_mc10639245a74993a, arg1_mc10639245a74993a, arg2_mc10639245a74993a, arg3_mc10639245a74993a, arg4_mc10639245a74993a);
         if (local6_6_mc10639245a74993a) {
            arg1_mc10639245a74993a.updateNeighbourForOutputSignal(arg2_mc10639245a74993a, this);
         }
      }
   }

   @Override
   public BlockState mirror(BlockState arg0_mf3b0ccfca4022d1e, Mirror arg1_mf3b0ccfca4022d1e) {
      return arg0_mf3b0ccfca4022d1e.rotate(arg1_mf3b0ccfca4022d1e.getRotation(arg0_mf3b0ccfca4022d1e.getValue(HorizontalDirectionalBlock.FACING)));
   }

   @Override
   public BlockState getStateForPlacement(BlockPlaceContext arg0_mf287e97aeee04ef7) {
      return this.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, arg0_mf287e97aeee04ef7.getHorizontalDirection().getOpposite());
   }

   private OptionalInt getHitSlot(BlockHitResult arg0_mf56eadbde50be9e5, BlockState arg1_mf56eadbde50be9e5) {
      return getRelativeHitCoordinatesForBlockFace(arg0_mf56eadbde50be9e5, arg1_mf56eadbde50be9e5.getValue(HorizontalDirectionalBlock.FACING))
         .map(arg0_m9b1895633521e8c0 -> {
            int local1_3_m9b1895633521e8c0 = arg0_m9b1895633521e8c0.y >= 0.5F ? 0 : 1;
            int local2_4_m9b1895633521e8c0 = getSection(arg0_m9b1895633521e8c0.x);
            return OptionalInt.of(local2_4_m9b1895633521e8c0 + local1_3_m9b1895633521e8c0 * 3);
         })
         .orElseGet(OptionalInt::empty);
   }

   @Override
   protected InteractionResult useItemOn(
      ItemStack arg0_mf66ae03dee2a71cb,
      BlockState arg1_mf66ae03dee2a71cb,
      Level arg2_mf66ae03dee2a71cb,
      BlockPos arg3_mf66ae03dee2a71cb,
      Player arg4_mf66ae03dee2a71cb,
      InteractionHand arg5_mf66ae03dee2a71cb,
      BlockHitResult arg6_mf66ae03dee2a71cb
   ) {
      if (arg2_mf66ae03dee2a71cb.getBlockEntity(arg3_mf66ae03dee2a71cb) instanceof ChiseledBookShelfBlockEntity local8_1_mf66ae03dee2a71cb) {
         if (!arg0_mf66ae03dee2a71cb.is(ItemTags.BOOKSHELF_BOOKS)) {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
         }

         OptionalInt local9_3_mf66ae03dee2a71cb = this.getHitSlot(arg6_mf66ae03dee2a71cb, arg1_mf66ae03dee2a71cb);
         if (local9_3_mf66ae03dee2a71cb.isEmpty()) {
            return InteractionResult.PASS;
         }

         if (arg1_mf66ae03dee2a71cb.getValue(SLOT_OCCUPIED_PROPERTIES.get(local9_3_mf66ae03dee2a71cb.getAsInt()))) {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
         }

         addBook(
            arg2_mf66ae03dee2a71cb,
            arg3_mf66ae03dee2a71cb,
            arg4_mf66ae03dee2a71cb,
            local8_1_mf66ae03dee2a71cb,
            arg0_mf66ae03dee2a71cb,
            local9_3_mf66ae03dee2a71cb.getAsInt()
         );
         return InteractionResult.SUCCESS;
      } else {
         return InteractionResult.PASS;
      }
   }

   public ChiseledBookShelfBlock(BlockBehaviour.Properties arg0_mde8ef638e1b296e3) {
      super(arg0_mde8ef638e1b296e3);
      BlockState local2_1_mde8ef638e1b296e3 = this.stateDefinition.any().setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH);

      for (BooleanProperty local4_3_mde8ef638e1b296e3 : SLOT_OCCUPIED_PROPERTIES) {
         local2_1_mde8ef638e1b296e3 = local2_1_mde8ef638e1b296e3.setValue(local4_3_mde8ef638e1b296e3, false);
      }

      this.registerDefaultState(local2_1_mde8ef638e1b296e3);
   }

   private static void removeBook(
      Level arg0_md15ed77e2e589aa4,
      BlockPos arg1_md15ed77e2e589aa4,
      Player arg2_md15ed77e2e589aa4,
      ChiseledBookShelfBlockEntity arg3_md15ed77e2e589aa4,
      int arg4_md15ed77e2e589aa4
   ) {
      if (!arg0_md15ed77e2e589aa4.isClientSide) {
         ItemStack local5_1_md15ed77e2e589aa4 = arg3_md15ed77e2e589aa4.removeItem(arg4_md15ed77e2e589aa4, 1);
         SoundEvent local6_4_md15ed77e2e589aa4 = local5_1_md15ed77e2e589aa4.is(Items.ENCHANTED_BOOK)
            ? SoundEvents.CHISELED_BOOKSHELF_PICKUP_ENCHANTED
            : SoundEvents.CHISELED_BOOKSHELF_PICKUP;
         arg0_md15ed77e2e589aa4.playSound((Player)null, arg1_md15ed77e2e589aa4, local6_4_md15ed77e2e589aa4, SoundSource.BLOCKS, 1.0F, 1.0F);
         if (!arg2_md15ed77e2e589aa4.getInventory().add(local5_1_md15ed77e2e589aa4)) {
            arg2_md15ed77e2e589aa4.drop(local5_1_md15ed77e2e589aa4, false);
         }

         arg0_md15ed77e2e589aa4.gameEvent(arg2_md15ed77e2e589aa4, GameEvent.BLOCK_CHANGE, arg1_md15ed77e2e589aa4);
      }
   }

   @Override
   protected InteractionResult useWithoutItem(
      BlockState arg0_mad9d7bff54c83e3e,
      Level arg1_mad9d7bff54c83e3e,
      BlockPos arg2_mad9d7bff54c83e3e,
      Player arg3_mad9d7bff54c83e3e,
      BlockHitResult arg4_mad9d7bff54c83e3e
   ) {
      if (arg1_mad9d7bff54c83e3e.getBlockEntity(arg2_mad9d7bff54c83e3e) instanceof ChiseledBookShelfBlockEntity local6_1_mad9d7bff54c83e3e) {
         OptionalInt local7_2_mad9d7bff54c83e3e = this.getHitSlot(arg4_mad9d7bff54c83e3e, arg0_mad9d7bff54c83e3e);
         if (local7_2_mad9d7bff54c83e3e.isEmpty()) {
            return InteractionResult.PASS;
         }

         if (!arg0_mad9d7bff54c83e3e.getValue(SLOT_OCCUPIED_PROPERTIES.get(local7_2_mad9d7bff54c83e3e.getAsInt()))) {
            return InteractionResult.CONSUME;
         }

         removeBook(arg1_mad9d7bff54c83e3e, arg2_mad9d7bff54c83e3e, arg3_mad9d7bff54c83e3e, local6_1_mad9d7bff54c83e3e, local7_2_mad9d7bff54c83e3e.getAsInt());
         return InteractionResult.SUCCESS;
      } else {
         return InteractionResult.PASS;
      }
   }

   private static Optional<Vec2> getRelativeHitCoordinatesForBlockFace(BlockHitResult arg0_m49bbaa69617365eb, Direction arg1_m49bbaa69617365eb) {
      Direction local2_1_m49bbaa69617365eb = arg0_m49bbaa69617365eb.getDirection();
      if (arg1_m49bbaa69617365eb != local2_1_m49bbaa69617365eb) {
         return Optional.empty();
      }

      BlockPos local3_3_m49bbaa69617365eb = arg0_m49bbaa69617365eb.getBlockPos().relative(local2_1_m49bbaa69617365eb);
      Vec3 local4_4_m49bbaa69617365eb = arg0_m49bbaa69617365eb.getLocation()
         .subtract(local3_3_m49bbaa69617365eb.getX(), local3_3_m49bbaa69617365eb.getY(), local3_3_m49bbaa69617365eb.getZ());
      double local5_5_m49bbaa69617365eb = local4_4_m49bbaa69617365eb.x();
      double local7_6_m49bbaa69617365eb = local4_4_m49bbaa69617365eb.y();
      double local9_7_m49bbaa69617365eb = local4_4_m49bbaa69617365eb.z();

      return switch (local2_1_m49bbaa69617365eb) {
         case NORTH -> Optional.of(new Vec2((float)(1.0 - local5_5_m49bbaa69617365eb), (float)local7_6_m49bbaa69617365eb));
         case SOUTH -> Optional.of(new Vec2((float)local5_5_m49bbaa69617365eb, (float)local7_6_m49bbaa69617365eb));
         case WEST -> Optional.of(new Vec2((float)local9_7_m49bbaa69617365eb, (float)local7_6_m49bbaa69617365eb));
         case EAST -> Optional.of(new Vec2((float)(1.0 - local9_7_m49bbaa69617365eb), (float)local7_6_m49bbaa69617365eb));
         case DOWN, UP -> Optional.empty();
      };
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_mc2c6652a80f72599) {
      arg0_mc2c6652a80f72599.add(HorizontalDirectionalBlock.FACING);
      SLOT_OCCUPIED_PROPERTIES.forEach(arg1_m823064700e7c6767 -> arg0_mc2c6652a80f72599.add(arg1_m823064700e7c6767));
   }

   @Override
   public BlockState rotate(BlockState arg0_m52ccab68b1fab554, Rotation arg1_m52ccab68b1fab554) {
      return arg0_m52ccab68b1fab554.setValue(
         HorizontalDirectionalBlock.FACING, arg1_m52ccab68b1fab554.rotate(arg0_m52ccab68b1fab554.getValue(HorizontalDirectionalBlock.FACING))
      );
   }

   @Override
   protected int getAnalogOutputSignal(BlockState arg0_m857ec8c108045f2b, Level arg1_m857ec8c108045f2b, BlockPos arg2_m857ec8c108045f2b) {
      if (arg1_m857ec8c108045f2b.isClientSide()) {
         return 0;
      } else {
         return arg1_m857ec8c108045f2b.getBlockEntity(arg2_m857ec8c108045f2b) instanceof ChiseledBookShelfBlockEntity local4_2_m857ec8c108045f2b
            ? local4_2_m857ec8c108045f2b.getLastInteractedSlot() + 1
            : 0;
      }
   }

   @Override
   public MapCodec<ChiseledBookShelfBlock> codec() {
      return CODEC;
   }

   private static void addBook(
      Level arg0_m1cc6d82603f149f9,
      BlockPos arg1_m1cc6d82603f149f9,
      Player arg2_m1cc6d82603f149f9,
      ChiseledBookShelfBlockEntity arg3_m1cc6d82603f149f9,
      ItemStack arg4_m1cc6d82603f149f9,
      int arg5_m1cc6d82603f149f9
   ) {
      if (!arg0_m1cc6d82603f149f9.isClientSide) {
         arg2_m1cc6d82603f149f9.awardStat(Stats.ITEM_USED.get(arg4_m1cc6d82603f149f9.getItem()));
         SoundEvent local6_3_m1cc6d82603f149f9 = arg4_m1cc6d82603f149f9.is(Items.ENCHANTED_BOOK)
            ? SoundEvents.CHISELED_BOOKSHELF_INSERT_ENCHANTED
            : SoundEvents.CHISELED_BOOKSHELF_INSERT;
         arg3_m1cc6d82603f149f9.setItem(arg5_m1cc6d82603f149f9, arg4_m1cc6d82603f149f9.consumeAndReturn(1, arg2_m1cc6d82603f149f9));
         arg0_m1cc6d82603f149f9.playSound((Player)null, arg1_m1cc6d82603f149f9, local6_3_m1cc6d82603f149f9, SoundSource.BLOCKS, 1.0F, 1.0F);
      }
   }

   @Nullable
   @Override
   public BlockEntity newBlockEntity(BlockPos arg0_mfd346b143703c0cd, BlockState arg1_mfd346b143703c0cd) {
      return new ChiseledBookShelfBlockEntity(arg0_mfd346b143703c0cd, arg1_mfd346b143703c0cd);
   }
}
