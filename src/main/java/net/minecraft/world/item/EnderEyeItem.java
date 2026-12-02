package net.minecraft.world.item;

import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.StructureTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.EyeOfEnder;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EndPortalFrameBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.pattern.BlockPattern;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

public class EnderEyeItem extends Item {
   public EnderEyeItem(Item.Properties arg0_m02c965d082397a9c) {
      super(arg0_m02c965d082397a9c);
   }

   @Override
   public InteractionResult use(Level arg0_m845aa6b564efe040, Player arg1_m845aa6b564efe040, InteractionHand arg2_m845aa6b564efe040) {
      ItemStack local4_1_m845aa6b564efe040 = arg1_m845aa6b564efe040.getItemInHand(arg2_m845aa6b564efe040);
      BlockHitResult local5_2_m845aa6b564efe040 = getPlayerPOVHitResult(arg0_m845aa6b564efe040, arg1_m845aa6b564efe040, ClipContext.Fluid.NONE);
      if (local5_2_m845aa6b564efe040.getType() == HitResult.Type.BLOCK
         && arg0_m845aa6b564efe040.getBlockState(local5_2_m845aa6b564efe040.getBlockPos()).is(Blocks.END_PORTAL_FRAME)) {
         return InteractionResult.PASS;
      }

      arg1_m845aa6b564efe040.startUsingItem(arg2_m845aa6b564efe040);
      if (arg0_m845aa6b564efe040 instanceof ServerLevel local6_4_m845aa6b564efe040) {
         BlockPos local7_5_m845aa6b564efe040 = local6_4_m845aa6b564efe040.findNearestMapStructure(
            StructureTags.EYE_OF_ENDER_LOCATED, arg1_m845aa6b564efe040.blockPosition(), 100, false
         );
         if (local7_5_m845aa6b564efe040 == null) {
            return InteractionResult.CONSUME;
         }

         EyeOfEnder local8_7_m845aa6b564efe040 = new EyeOfEnder(
            arg0_m845aa6b564efe040, arg1_m845aa6b564efe040.getX(), arg1_m845aa6b564efe040.getY(0.5), arg1_m845aa6b564efe040.getZ()
         );
         local8_7_m845aa6b564efe040.setItem(local4_1_m845aa6b564efe040);
         local8_7_m845aa6b564efe040.signalTo(local7_5_m845aa6b564efe040);
         arg0_m845aa6b564efe040.gameEvent(GameEvent.PROJECTILE_SHOOT, local8_7_m845aa6b564efe040.position(), GameEvent.Context.of(arg1_m845aa6b564efe040));
         arg0_m845aa6b564efe040.addFreshEntity(local8_7_m845aa6b564efe040);
         if (arg1_m845aa6b564efe040 instanceof ServerPlayer local9_8_m845aa6b564efe040) {
            CriteriaTriggers.USED_ENDER_EYE.trigger(local9_8_m845aa6b564efe040, local7_5_m845aa6b564efe040);
         }

         float local9_10_m845aa6b564efe040 = Mth.lerp(arg0_m845aa6b564efe040.random.nextFloat(), 0.33F, 0.5F);
         arg0_m845aa6b564efe040.playSound(
            null,
            arg1_m845aa6b564efe040.getX(),
            arg1_m845aa6b564efe040.getY(),
            arg1_m845aa6b564efe040.getZ(),
            SoundEvents.ENDER_EYE_LAUNCH,
            SoundSource.NEUTRAL,
            1.0F,
            local9_10_m845aa6b564efe040
         );
         local4_1_m845aa6b564efe040.consume(1, arg1_m845aa6b564efe040);
         arg1_m845aa6b564efe040.awardStat(Stats.ITEM_USED.get(this));
      }

      return InteractionResult.SUCCESS_SERVER;
   }

   @Override
   public int getUseDuration(ItemStack arg0_m9c5cd9aa42ad11a6, LivingEntity arg1_m9c5cd9aa42ad11a6) {
      return 0;
   }

   @Override
   public InteractionResult useOn(UseOnContext arg0_m08eaee927d27098d) {
      Level local2_1_m08eaee927d27098d = arg0_m08eaee927d27098d.getLevel();
      BlockPos local3_2_m08eaee927d27098d = arg0_m08eaee927d27098d.getClickedPos();
      BlockState local4_3_m08eaee927d27098d = local2_1_m08eaee927d27098d.getBlockState(local3_2_m08eaee927d27098d);
      if (!local4_3_m08eaee927d27098d.is(Blocks.END_PORTAL_FRAME) || local4_3_m08eaee927d27098d.getValue(EndPortalFrameBlock.HAS_EYE)) {
         return InteractionResult.PASS;
      }

      if (local2_1_m08eaee927d27098d.isClientSide) {
         return InteractionResult.SUCCESS;
      }

      BlockState local5_7_m08eaee927d27098d = local4_3_m08eaee927d27098d.setValue(EndPortalFrameBlock.HAS_EYE, true);
      Block.pushEntitiesUp(local4_3_m08eaee927d27098d, local5_7_m08eaee927d27098d, local2_1_m08eaee927d27098d, local3_2_m08eaee927d27098d);
      local2_1_m08eaee927d27098d.setBlock(local3_2_m08eaee927d27098d, local5_7_m08eaee927d27098d, 2);
      local2_1_m08eaee927d27098d.updateNeighbourForOutputSignal(local3_2_m08eaee927d27098d, Blocks.END_PORTAL_FRAME);
      arg0_m08eaee927d27098d.getItemInHand().shrink(1);
      local2_1_m08eaee927d27098d.levelEvent(1503, local3_2_m08eaee927d27098d, 0);
      BlockPattern.BlockPatternMatch local6_8_m08eaee927d27098d = EndPortalFrameBlock.getOrCreatePortalShape()
         .find(local2_1_m08eaee927d27098d, local3_2_m08eaee927d27098d);
      if (local6_8_m08eaee927d27098d != null) {
         BlockPos local7_9_m08eaee927d27098d = local6_8_m08eaee927d27098d.getFrontTopLeft().offset(-3, 0, -3);

         for (int local8_10_m08eaee927d27098d = 0; local8_10_m08eaee927d27098d < 3; local8_10_m08eaee927d27098d++) {
            for (int local9_11_m08eaee927d27098d = 0; local9_11_m08eaee927d27098d < 3; local9_11_m08eaee927d27098d++) {
               local2_1_m08eaee927d27098d.setBlock(
                  local7_9_m08eaee927d27098d.offset(local8_10_m08eaee927d27098d, 0, local9_11_m08eaee927d27098d), Blocks.END_PORTAL.defaultBlockState(), 2
               );
            }
         }

         local2_1_m08eaee927d27098d.globalLevelEvent(1038, local7_9_m08eaee927d27098d.offset(1, 0, 1), 0);
      }

      return InteractionResult.SUCCESS;
   }
}
