package net.minecraft.world.item;

import javax.annotation.Nullable;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BucketPickup;
import net.minecraft.world.level.block.LiquidBlockContainer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

public class BucketItem extends Item implements DispensibleContainerItem {
   private final Fluid content;

   protected void playEmptySound(@Nullable Player arg0_ma9afdd5b066c19d7, LevelAccessor arg1_ma9afdd5b066c19d7, BlockPos arg2_ma9afdd5b066c19d7) {
      SoundEvent local4_3_ma9afdd5b066c19d7 = this.content.is(FluidTags.LAVA) ? SoundEvents.BUCKET_EMPTY_LAVA : SoundEvents.BUCKET_EMPTY;
      arg1_ma9afdd5b066c19d7.playSound(arg0_ma9afdd5b066c19d7, arg2_ma9afdd5b066c19d7, local4_3_ma9afdd5b066c19d7, SoundSource.BLOCKS, 1.0F, 1.0F);
      arg1_ma9afdd5b066c19d7.gameEvent(arg0_ma9afdd5b066c19d7, GameEvent.FLUID_PLACE, arg2_ma9afdd5b066c19d7);
   }

   @Override
   public boolean emptyContents(
      @Nullable Player arg0_m5ed5104d72218c58, Level arg1_m5ed5104d72218c58, BlockPos arg2_m5ed5104d72218c58, @Nullable BlockHitResult arg3_m5ed5104d72218c58
   ) {
      if (!(this.content instanceof FlowingFluid local5_1_m5ed5104d72218c58)) {
         return false;
      } else {
         BlockState local8_4_m5ed5104d72218c58 = arg1_m5ed5104d72218c58.getBlockState(arg2_m5ed5104d72218c58);
         Block var15 = local8_4_m5ed5104d72218c58.getBlock();
         boolean local7_6_m5ed5104d72218c58 = local8_4_m5ed5104d72218c58.canBeReplaced(this.content);
         boolean local9_11_m5ed5104d72218c58;
         if (local8_4_m5ed5104d72218c58.isAir()
            || local7_6_m5ed5104d72218c58
            || var15 instanceof LiquidBlockContainer local10_7_m5ed5104d72218c58
               && local10_7_m5ed5104d72218c58.canPlaceLiquid(
                  arg0_m5ed5104d72218c58, arg1_m5ed5104d72218c58, arg2_m5ed5104d72218c58, local8_4_m5ed5104d72218c58, this.content
               )) {
            local9_11_m5ed5104d72218c58 = true;
         } else {
            local9_11_m5ed5104d72218c58 = false;
         }

         boolean local10_12_m5ed5104d72218c58 = local9_11_m5ed5104d72218c58;
         if (!local10_12_m5ed5104d72218c58) {
            return arg3_m5ed5104d72218c58 != null
               && this.emptyContents(
                  arg0_m5ed5104d72218c58, arg1_m5ed5104d72218c58, arg3_m5ed5104d72218c58.getBlockPos().relative(arg3_m5ed5104d72218c58.getDirection()), null
               );
         }

         if (arg1_m5ed5104d72218c58.dimensionType().ultraWarm() && this.content.is(FluidTags.WATER)) {
            int local11_16_m5ed5104d72218c58 = arg2_m5ed5104d72218c58.getX();
            int local12_17_m5ed5104d72218c58 = arg2_m5ed5104d72218c58.getY();
            int local13_18_m5ed5104d72218c58 = arg2_m5ed5104d72218c58.getZ();
            arg1_m5ed5104d72218c58.playSound(
               arg0_m5ed5104d72218c58,
               arg2_m5ed5104d72218c58,
               SoundEvents.FIRE_EXTINGUISH,
               SoundSource.BLOCKS,
               0.5F,
               2.6F + (arg1_m5ed5104d72218c58.random.nextFloat() - arg1_m5ed5104d72218c58.random.nextFloat()) * 0.8F
            );

            for (int local14_19_m5ed5104d72218c58 = 0; local14_19_m5ed5104d72218c58 < 8; local14_19_m5ed5104d72218c58++) {
               arg1_m5ed5104d72218c58.addParticle(
                  ParticleTypes.LARGE_SMOKE,
                  local11_16_m5ed5104d72218c58 + Math.random(),
                  local12_17_m5ed5104d72218c58 + Math.random(),
                  local13_18_m5ed5104d72218c58 + Math.random(),
                  0.0,
                  0.0,
                  0.0
               );
            }

            return true;
         } else if (var15 instanceof LiquidBlockContainer local11_22_m5ed5104d72218c58 && this.content == Fluids.WATER) {
            local11_22_m5ed5104d72218c58.placeLiquid(
               arg1_m5ed5104d72218c58, arg2_m5ed5104d72218c58, local8_4_m5ed5104d72218c58, local5_1_m5ed5104d72218c58.getSource(false)
            );
            this.playEmptySound(arg0_m5ed5104d72218c58, arg1_m5ed5104d72218c58, arg2_m5ed5104d72218c58);
            return true;
         } else {
            if (!arg1_m5ed5104d72218c58.isClientSide && local7_6_m5ed5104d72218c58 && !local8_4_m5ed5104d72218c58.liquid()) {
               arg1_m5ed5104d72218c58.destroyBlock(arg2_m5ed5104d72218c58, true);
            }

            if (!arg1_m5ed5104d72218c58.setBlock(arg2_m5ed5104d72218c58, this.content.defaultFluidState().createLegacyBlock(), 11)
               && !local8_4_m5ed5104d72218c58.getFluidState().isSource()) {
               return false;
            }

            this.playEmptySound(arg0_m5ed5104d72218c58, arg1_m5ed5104d72218c58, arg2_m5ed5104d72218c58);
            return true;
         }
      }
   }

   @Override
   public InteractionResult use(Level arg0_m065f5a1d17b18db7, Player arg1_m065f5a1d17b18db7, InteractionHand arg2_m065f5a1d17b18db7) {
      ItemStack local4_1_m065f5a1d17b18db7 = arg1_m065f5a1d17b18db7.getItemInHand(arg2_m065f5a1d17b18db7);
      BlockHitResult local5_4_m065f5a1d17b18db7 = getPlayerPOVHitResult(
         arg0_m065f5a1d17b18db7, arg1_m065f5a1d17b18db7, this.content == Fluids.EMPTY ? ClipContext.Fluid.SOURCE_ONLY : ClipContext.Fluid.NONE
      );
      if (local5_4_m065f5a1d17b18db7.getType() == HitResult.Type.MISS) {
         return InteractionResult.PASS;
      }

      if (local5_4_m065f5a1d17b18db7.getType() != HitResult.Type.BLOCK) {
         return InteractionResult.PASS;
      }

      BlockPos local6_7_m065f5a1d17b18db7 = local5_4_m065f5a1d17b18db7.getBlockPos();
      Direction local7_8_m065f5a1d17b18db7 = local5_4_m065f5a1d17b18db7.getDirection();
      BlockPos local8_9_m065f5a1d17b18db7 = local6_7_m065f5a1d17b18db7.relative(local7_8_m065f5a1d17b18db7);
      if (!arg0_m065f5a1d17b18db7.mayInteract(arg1_m065f5a1d17b18db7, local6_7_m065f5a1d17b18db7)
         || !arg1_m065f5a1d17b18db7.mayUseItemAt(local8_9_m065f5a1d17b18db7, local7_8_m065f5a1d17b18db7, local4_1_m065f5a1d17b18db7)) {
         return InteractionResult.FAIL;
      }

      if (this.content == Fluids.EMPTY) {
         BlockState local9_12_m065f5a1d17b18db7 = arg0_m065f5a1d17b18db7.getBlockState(local6_7_m065f5a1d17b18db7);
         if (local9_12_m065f5a1d17b18db7.getBlock() instanceof BucketPickup local10_13_m065f5a1d17b18db7) {
            ItemStack local11_14_m065f5a1d17b18db7 = local10_13_m065f5a1d17b18db7.pickupBlock(
               arg1_m065f5a1d17b18db7, arg0_m065f5a1d17b18db7, local6_7_m065f5a1d17b18db7, local9_12_m065f5a1d17b18db7
            );
            if (!local11_14_m065f5a1d17b18db7.isEmpty()) {
               arg1_m065f5a1d17b18db7.awardStat(Stats.ITEM_USED.get(this));
               local10_13_m065f5a1d17b18db7.getPickupSound()
                  .ifPresent(arg1_m53e611d220977169 -> arg1_m065f5a1d17b18db7.playSound(arg1_m53e611d220977169, 1.0F, 1.0F));
               arg0_m065f5a1d17b18db7.gameEvent(arg1_m065f5a1d17b18db7, GameEvent.FLUID_PICKUP, local6_7_m065f5a1d17b18db7);
               ItemStack local12_15_m065f5a1d17b18db7 = ItemUtils.createFilledResult(
                  local4_1_m065f5a1d17b18db7, arg1_m065f5a1d17b18db7, local11_14_m065f5a1d17b18db7
               );
               if (!arg0_m065f5a1d17b18db7.isClientSide) {
                  CriteriaTriggers.FILLED_BUCKET.trigger((ServerPlayer)arg1_m065f5a1d17b18db7, local11_14_m065f5a1d17b18db7);
               }

               return InteractionResult.SUCCESS.heldItemTransformedTo(local12_15_m065f5a1d17b18db7);
            }
         }

         return InteractionResult.FAIL;
      } else {
         BlockState local9_19_m065f5a1d17b18db7 = arg0_m065f5a1d17b18db7.getBlockState(local6_7_m065f5a1d17b18db7);
         BlockPos local10_22_m065f5a1d17b18db7 = local9_19_m065f5a1d17b18db7.getBlock() instanceof LiquidBlockContainer && this.content == Fluids.WATER
            ? local6_7_m065f5a1d17b18db7
            : local8_9_m065f5a1d17b18db7;
         if (this.emptyContents(arg1_m065f5a1d17b18db7, arg0_m065f5a1d17b18db7, local10_22_m065f5a1d17b18db7, local5_4_m065f5a1d17b18db7)) {
            this.checkExtraContent(arg1_m065f5a1d17b18db7, arg0_m065f5a1d17b18db7, local4_1_m065f5a1d17b18db7, local10_22_m065f5a1d17b18db7);
            if (arg1_m065f5a1d17b18db7 instanceof ServerPlayer) {
               CriteriaTriggers.PLACED_BLOCK.trigger((ServerPlayer)arg1_m065f5a1d17b18db7, local10_22_m065f5a1d17b18db7, local4_1_m065f5a1d17b18db7);
            }

            arg1_m065f5a1d17b18db7.awardStat(Stats.ITEM_USED.get(this));
            ItemStack local11_24_m065f5a1d17b18db7 = ItemUtils.createFilledResult(
               local4_1_m065f5a1d17b18db7, arg1_m065f5a1d17b18db7, getEmptySuccessItem(local4_1_m065f5a1d17b18db7, arg1_m065f5a1d17b18db7)
            );
            return InteractionResult.SUCCESS.heldItemTransformedTo(local11_24_m065f5a1d17b18db7);
         } else {
            return InteractionResult.FAIL;
         }
      }
   }

   public BucketItem(Fluid arg0_m8996e851341782b4, Item.Properties arg1_m8996e851341782b4) {
      super(arg1_m8996e851341782b4);
      this.content = arg0_m8996e851341782b4;
   }

   public static ItemStack getEmptySuccessItem(ItemStack arg0_m4404e1023d469892, Player arg1_m4404e1023d469892) {
      return !arg1_m4404e1023d469892.hasInfiniteMaterials() ? new ItemStack(Items.BUCKET) : arg0_m4404e1023d469892;
   }

   @Override
   public void checkExtraContent(
      @Nullable Player arg0_m96d961c51c69b17b, Level arg1_m96d961c51c69b17b, ItemStack arg2_m96d961c51c69b17b, BlockPos arg3_m96d961c51c69b17b
   ) {
   }
}
