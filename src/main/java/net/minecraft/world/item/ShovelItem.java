package net.minecraft.world.item;

import com.google.common.collect.Maps;
import com.google.common.collect.ImmutableMap.Builder;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;

public class ShovelItem extends DiggerItem {
   protected static final Map<Block, BlockState> FLATTENABLES = Maps.newHashMap(
      new Builder()
         .put(Blocks.GRASS_BLOCK, Blocks.DIRT_PATH.defaultBlockState())
         .put(Blocks.DIRT, Blocks.DIRT_PATH.defaultBlockState())
         .put(Blocks.PODZOL, Blocks.DIRT_PATH.defaultBlockState())
         .put(Blocks.COARSE_DIRT, Blocks.DIRT_PATH.defaultBlockState())
         .put(Blocks.MYCELIUM, Blocks.DIRT_PATH.defaultBlockState())
         .put(Blocks.ROOTED_DIRT, Blocks.DIRT_PATH.defaultBlockState())
         .build()
   );

   @Override
   public InteractionResult useOn(UseOnContext arg0_m3a61985911c33477) {
      Level local2_1_m3a61985911c33477 = arg0_m3a61985911c33477.getLevel();
      BlockPos local3_2_m3a61985911c33477 = arg0_m3a61985911c33477.getClickedPos();
      BlockState local4_3_m3a61985911c33477 = local2_1_m3a61985911c33477.getBlockState(local3_2_m3a61985911c33477);
      if (arg0_m3a61985911c33477.getClickedFace() == Direction.DOWN) {
         return InteractionResult.PASS;
      }

      Player local5_5_m3a61985911c33477 = arg0_m3a61985911c33477.getPlayer();
      BlockState local6_6_m3a61985911c33477 = FLATTENABLES.get(local4_3_m3a61985911c33477.getBlock());
      BlockState local7_7_m3a61985911c33477 = null;
      if (local6_6_m3a61985911c33477 != null && local2_1_m3a61985911c33477.getBlockState(local3_2_m3a61985911c33477.above()).isAir()) {
         local2_1_m3a61985911c33477.playSound(
            local5_5_m3a61985911c33477, local3_2_m3a61985911c33477, SoundEvents.SHOVEL_FLATTEN, SoundSource.BLOCKS, 1.0F, 1.0F
         );
         local7_7_m3a61985911c33477 = local6_6_m3a61985911c33477;
      } else if (local4_3_m3a61985911c33477.getBlock() instanceof CampfireBlock && local4_3_m3a61985911c33477.getValue(CampfireBlock.LIT)) {
         if (!local2_1_m3a61985911c33477.isClientSide()) {
            local2_1_m3a61985911c33477.levelEvent(null, 1009, local3_2_m3a61985911c33477, 0);
         }

         CampfireBlock.dowse(arg0_m3a61985911c33477.getPlayer(), local2_1_m3a61985911c33477, local3_2_m3a61985911c33477, local4_3_m3a61985911c33477);
         local7_7_m3a61985911c33477 = local4_3_m3a61985911c33477.setValue(CampfireBlock.LIT, false);
      }

      if (local7_7_m3a61985911c33477 != null) {
         if (!local2_1_m3a61985911c33477.isClientSide) {
            local2_1_m3a61985911c33477.setBlock(local3_2_m3a61985911c33477, local7_7_m3a61985911c33477, 11);
            local2_1_m3a61985911c33477.gameEvent(
               GameEvent.BLOCK_CHANGE, local3_2_m3a61985911c33477, GameEvent.Context.of(local5_5_m3a61985911c33477, local7_7_m3a61985911c33477)
            );
            if (local5_5_m3a61985911c33477 != null) {
               arg0_m3a61985911c33477.getItemInHand()
                  .hurtAndBreak(1, local5_5_m3a61985911c33477, LivingEntity.getSlotForHand(arg0_m3a61985911c33477.getHand()));
            }
         }

         return InteractionResult.SUCCESS;
      } else {
         return InteractionResult.PASS;
      }
   }

   public ShovelItem(ToolMaterial arg0_m1425fd48ca81c37e, float arg1_m1425fd48ca81c37e, float arg2_m1425fd48ca81c37e, Item.Properties arg3_m1425fd48ca81c37e) {
      super(arg0_m1425fd48ca81c37e, BlockTags.MINEABLE_WITH_SHOVEL, arg1_m1425fd48ca81c37e, arg2_m1425fd48ca81c37e, arg3_m1425fd48ca81c37e);
   }
}
