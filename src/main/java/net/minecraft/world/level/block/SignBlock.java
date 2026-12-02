package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import java.util.Arrays;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.contents.PlainTextContents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SignApplicator;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public abstract class SignBlock extends BaseEntityBlock implements SimpleWaterloggedBlock {
   public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
   protected static final float AABB_OFFSET = 4.0F;
   protected static final VoxelShape SHAPE = Block.box(4.0, 0.0, 4.0, 12.0, 16.0, 12.0);
   private final WoodType type;

   @Override
   protected abstract MapCodec<? extends SignBlock> codec();

   @Override
   protected VoxelShape getShape(
      BlockState arg0_m3407b045c6812a24, BlockGetter arg1_m3407b045c6812a24, BlockPos arg2_m3407b045c6812a24, CollisionContext arg3_m3407b045c6812a24
   ) {
      return SHAPE;
   }

   @Override
   protected InteractionResult useWithoutItem(
      BlockState arg0_m418831b0d6171e06,
      Level arg1_m418831b0d6171e06,
      BlockPos arg2_m418831b0d6171e06,
      Player arg3_m418831b0d6171e06,
      BlockHitResult arg4_m418831b0d6171e06
   ) {
      if (arg1_m418831b0d6171e06.getBlockEntity(arg2_m418831b0d6171e06) instanceof SignBlockEntity local6_1_m418831b0d6171e06) {
         if (arg1_m418831b0d6171e06.isClientSide) {
            Util.pauseInIde(new IllegalStateException("Expected to only call this on server"));
         }

         boolean local7_3_m418831b0d6171e06 = local6_1_m418831b0d6171e06.isFacingFrontText(arg3_m418831b0d6171e06);
         boolean local8_4_m418831b0d6171e06 = local6_1_m418831b0d6171e06.executeClickCommandsIfPresent(
            arg3_m418831b0d6171e06, arg1_m418831b0d6171e06, arg2_m418831b0d6171e06, local7_3_m418831b0d6171e06
         );
         if (local6_1_m418831b0d6171e06.isWaxed()) {
            arg1_m418831b0d6171e06.playSound(
               null, local6_1_m418831b0d6171e06.getBlockPos(), local6_1_m418831b0d6171e06.getSignInteractionFailedSoundEvent(), SoundSource.BLOCKS
            );
            return InteractionResult.SUCCESS_SERVER;
         } else if (local8_4_m418831b0d6171e06) {
            return InteractionResult.SUCCESS_SERVER;
         } else if (!this.otherPlayerIsEditingSign(arg3_m418831b0d6171e06, local6_1_m418831b0d6171e06)
            && arg3_m418831b0d6171e06.mayBuild()
            && this.hasEditableText(arg3_m418831b0d6171e06, local6_1_m418831b0d6171e06, local7_3_m418831b0d6171e06)) {
            this.openTextEdit(arg3_m418831b0d6171e06, local6_1_m418831b0d6171e06, local7_3_m418831b0d6171e06);
            return InteractionResult.SUCCESS_SERVER;
         } else {
            return InteractionResult.PASS;
         }
      } else {
         return InteractionResult.PASS;
      }
   }

   public static WoodType getWoodType(Block arg0_mc440ccf2d3b49dc1) {
      WoodType local1_1_mc440ccf2d3b49dc1;
      if (arg0_mc440ccf2d3b49dc1 instanceof SignBlock) {
         local1_1_mc440ccf2d3b49dc1 = ((SignBlock)arg0_mc440ccf2d3b49dc1).type();
      } else {
         local1_1_mc440ccf2d3b49dc1 = WoodType.OAK;
      }

      return local1_1_mc440ccf2d3b49dc1;
   }

   @Override
   protected BlockState updateShape(
      BlockState arg0_mefdea15e01715e8d,
      LevelReader arg1_mefdea15e01715e8d,
      ScheduledTickAccess arg2_mefdea15e01715e8d,
      BlockPos arg3_mefdea15e01715e8d,
      Direction arg4_mefdea15e01715e8d,
      BlockPos arg5_mefdea15e01715e8d,
      BlockState arg6_mefdea15e01715e8d,
      RandomSource arg7_mefdea15e01715e8d
   ) {
      if (arg0_mefdea15e01715e8d.getValue(WATERLOGGED)) {
         arg2_mefdea15e01715e8d.scheduleTick(arg3_mefdea15e01715e8d, Fluids.WATER, Fluids.WATER.getTickDelay(arg1_mefdea15e01715e8d));
      }

      return super.updateShape(
         arg0_mefdea15e01715e8d,
         arg1_mefdea15e01715e8d,
         arg2_mefdea15e01715e8d,
         arg3_mefdea15e01715e8d,
         arg4_mefdea15e01715e8d,
         arg5_mefdea15e01715e8d,
         arg6_mefdea15e01715e8d,
         arg7_mefdea15e01715e8d
      );
   }

   public abstract float getYRotationDegrees(BlockState var1);

   @Override
   public boolean isPossibleToRespawnInThis(BlockState arg0_m6d7112703725daa2) {
      return true;
   }

   @Override
   public BlockEntity newBlockEntity(BlockPos arg0_m9affc5e9697a8f01, BlockState arg1_m9affc5e9697a8f01) {
      return new SignBlockEntity(arg0_m9affc5e9697a8f01, arg1_m9affc5e9697a8f01);
   }

   public void openTextEdit(Player arg0_md6d687ba3baf922b, SignBlockEntity arg1_md6d687ba3baf922b, boolean arg2_md6d687ba3baf922b) {
      arg1_md6d687ba3baf922b.setAllowedPlayerEditor(arg0_md6d687ba3baf922b.getUUID());
      arg0_md6d687ba3baf922b.openTextEdit(arg1_md6d687ba3baf922b, arg2_md6d687ba3baf922b);
   }

   @Override
   protected FluidState getFluidState(BlockState arg0_m665563dca9ee1898) {
      return arg0_m665563dca9ee1898.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(arg0_m665563dca9ee1898);
   }

   public WoodType type() {
      return this.type;
   }

   @Override
   protected InteractionResult useItemOn(
      ItemStack arg0_mefc785ca7c8239c5,
      BlockState arg1_mefc785ca7c8239c5,
      Level arg2_mefc785ca7c8239c5,
      BlockPos arg3_mefc785ca7c8239c5,
      Player arg4_mefc785ca7c8239c5,
      InteractionHand arg5_mefc785ca7c8239c5,
      BlockHitResult arg6_mefc785ca7c8239c5
   ) {
      if (arg2_mefc785ca7c8239c5.getBlockEntity(arg3_mefc785ca7c8239c5) instanceof SignBlockEntity local8_1_mefc785ca7c8239c5) {
         SignApplicator local9_5_mefc785ca7c8239c5 = arg0_mefc785ca7c8239c5.getItem() instanceof SignApplicator local10_2_mefc785ca7c8239c5
            ? local10_2_mefc785ca7c8239c5
            : null;
         boolean local10_8_mefc785ca7c8239c5 = local9_5_mefc785ca7c8239c5 != null && arg4_mefc785ca7c8239c5.mayBuild();
         if (!arg2_mefc785ca7c8239c5.isClientSide) {
            if (local10_8_mefc785ca7c8239c5
               && !local8_1_mefc785ca7c8239c5.isWaxed()
               && !this.otherPlayerIsEditingSign(arg4_mefc785ca7c8239c5, local8_1_mefc785ca7c8239c5)) {
               boolean local11_9_mefc785ca7c8239c5 = local8_1_mefc785ca7c8239c5.isFacingFrontText(arg4_mefc785ca7c8239c5);
               if (local9_5_mefc785ca7c8239c5.canApplyToSign(local8_1_mefc785ca7c8239c5.getText(local11_9_mefc785ca7c8239c5), arg4_mefc785ca7c8239c5)
                  && local9_5_mefc785ca7c8239c5.tryApplyToSign(
                     arg2_mefc785ca7c8239c5, local8_1_mefc785ca7c8239c5, local11_9_mefc785ca7c8239c5, arg4_mefc785ca7c8239c5
                  )) {
                  local8_1_mefc785ca7c8239c5.executeClickCommandsIfPresent(
                     arg4_mefc785ca7c8239c5, arg2_mefc785ca7c8239c5, arg3_mefc785ca7c8239c5, local11_9_mefc785ca7c8239c5
                  );
                  arg4_mefc785ca7c8239c5.awardStat(Stats.ITEM_USED.get(arg0_mefc785ca7c8239c5.getItem()));
                  arg2_mefc785ca7c8239c5.gameEvent(
                     GameEvent.BLOCK_CHANGE,
                     local8_1_mefc785ca7c8239c5.getBlockPos(),
                     GameEvent.Context.of(arg4_mefc785ca7c8239c5, local8_1_mefc785ca7c8239c5.getBlockState())
                  );
                  arg0_mefc785ca7c8239c5.consume(1, arg4_mefc785ca7c8239c5);
                  return InteractionResult.SUCCESS;
               } else {
                  return InteractionResult.TRY_WITH_EMPTY_HAND;
               }
            } else {
               return InteractionResult.TRY_WITH_EMPTY_HAND;
            }
         } else {
            return !local10_8_mefc785ca7c8239c5 && !local8_1_mefc785ca7c8239c5.isWaxed() ? InteractionResult.CONSUME : InteractionResult.SUCCESS;
         }
      } else {
         return InteractionResult.PASS;
      }
   }

   private boolean hasEditableText(Player arg0_mf4b24f34d1d47f23, SignBlockEntity arg1_mf4b24f34d1d47f23, boolean arg2_mf4b24f34d1d47f23) {
      SignText local4_1_mf4b24f34d1d47f23 = arg1_mf4b24f34d1d47f23.getText(arg2_mf4b24f34d1d47f23);
      return Arrays.stream(local4_1_mf4b24f34d1d47f23.getMessages(arg0_mf4b24f34d1d47f23.isTextFilteringEnabled()))
         .allMatch(
            arg0_m818798c3c9f73b15 -> arg0_m818798c3c9f73b15.equals(CommonComponents.EMPTY)
               || arg0_m818798c3c9f73b15.getContents() instanceof PlainTextContents
         );
   }

   protected SignBlock(WoodType arg0_m266094cad6ab9f2a, BlockBehaviour.Properties arg1_m266094cad6ab9f2a) {
      super(arg1_m266094cad6ab9f2a);
      this.type = arg0_m266094cad6ab9f2a;
   }

   @Nullable
   @Override
   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
      Level arg0_maa44b66475062fa3, BlockState arg1_maa44b66475062fa3, BlockEntityType<T> arg2_maa44b66475062fa3
   ) {
      return createTickerHelper(arg2_maa44b66475062fa3, BlockEntityType.SIGN, SignBlockEntity::tick);
   }

   public Vec3 getSignHitboxCenterPosition(BlockState arg0_mbca0ef02b3cb0ab6) {
      return new Vec3(0.5, 0.5, 0.5);
   }

   private boolean otherPlayerIsEditingSign(Player arg0_meb8eff7e33a3bea0, SignBlockEntity arg1_meb8eff7e33a3bea0) {
      UUID local3_1_meb8eff7e33a3bea0 = arg1_meb8eff7e33a3bea0.getPlayerWhoMayEdit();
      return local3_1_meb8eff7e33a3bea0 != null && !local3_1_meb8eff7e33a3bea0.equals(arg0_meb8eff7e33a3bea0.getUUID());
   }
}
