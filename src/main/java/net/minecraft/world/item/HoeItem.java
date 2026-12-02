package net.minecraft.world.item;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import com.mojang.datafixers.util.Pair;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;

public class HoeItem extends DiggerItem {
   protected static final Map<Block, Pair<Predicate<UseOnContext>, Consumer<UseOnContext>>> TILLABLES = Maps.newHashMap(
      ImmutableMap.of(
         Blocks.GRASS_BLOCK,
         Pair.of(HoeItem::onlyIfAirAbove, changeIntoState(Blocks.FARMLAND.defaultBlockState())),
         Blocks.DIRT_PATH,
         Pair.of(HoeItem::onlyIfAirAbove, changeIntoState(Blocks.FARMLAND.defaultBlockState())),
         Blocks.DIRT,
         Pair.of(HoeItem::onlyIfAirAbove, changeIntoState(Blocks.FARMLAND.defaultBlockState())),
         Blocks.COARSE_DIRT,
         Pair.of(HoeItem::onlyIfAirAbove, changeIntoState(Blocks.DIRT.defaultBlockState())),
         Blocks.ROOTED_DIRT,
         Pair.of(arg0_m052785553a3059fe -> true, changeIntoStateAndDropItem(Blocks.DIRT.defaultBlockState(), Items.HANGING_ROOTS))
      )
   );

   public static boolean onlyIfAirAbove(UseOnContext arg0_m3d7aee7db2792c88) {
      return arg0_m3d7aee7db2792c88.getClickedFace() != Direction.DOWN
         && arg0_m3d7aee7db2792c88.getLevel().getBlockState(arg0_m3d7aee7db2792c88.getClickedPos().above()).isAir();
   }

   public static Consumer<UseOnContext> changeIntoStateAndDropItem(BlockState arg0_mff264ea8b853f436, ItemLike arg1_mff264ea8b853f436) {
      return arg2_m59b3a7978368635b -> {
         arg2_m59b3a7978368635b.getLevel().setBlock(arg2_m59b3a7978368635b.getClickedPos(), arg0_mff264ea8b853f436, 11);
         arg2_m59b3a7978368635b.getLevel()
            .gameEvent(
               GameEvent.BLOCK_CHANGE, arg2_m59b3a7978368635b.getClickedPos(), GameEvent.Context.of(arg2_m59b3a7978368635b.getPlayer(), arg0_mff264ea8b853f436)
            );
         Block.popResourceFromFace(
            arg2_m59b3a7978368635b.getLevel(),
            arg2_m59b3a7978368635b.getClickedPos(),
            arg2_m59b3a7978368635b.getClickedFace(),
            new ItemStack(arg1_mff264ea8b853f436)
         );
      };
   }

   @Override
   public InteractionResult useOn(UseOnContext arg0_m099c7543c9964a1e) {
      Level local2_1_m099c7543c9964a1e = arg0_m099c7543c9964a1e.getLevel();
      BlockPos local3_2_m099c7543c9964a1e = arg0_m099c7543c9964a1e.getClickedPos();
      Pair<Predicate<UseOnContext>, Consumer<UseOnContext>> local4_3_m099c7543c9964a1e = TILLABLES.get(
         local2_1_m099c7543c9964a1e.getBlockState(local3_2_m099c7543c9964a1e).getBlock()
      );
      if (local4_3_m099c7543c9964a1e == null) {
         return InteractionResult.PASS;
      }

      Predicate<UseOnContext> local5_5_m099c7543c9964a1e = local4_3_m099c7543c9964a1e.getFirst();
      Consumer<UseOnContext> local6_6_m099c7543c9964a1e = local4_3_m099c7543c9964a1e.getSecond();
      if (local5_5_m099c7543c9964a1e.test(arg0_m099c7543c9964a1e)) {
         Player local7_7_m099c7543c9964a1e = arg0_m099c7543c9964a1e.getPlayer();
         local2_1_m099c7543c9964a1e.playSound(local7_7_m099c7543c9964a1e, local3_2_m099c7543c9964a1e, SoundEvents.HOE_TILL, SoundSource.BLOCKS, 1.0F, 1.0F);
         if (!local2_1_m099c7543c9964a1e.isClientSide) {
            local6_6_m099c7543c9964a1e.accept(arg0_m099c7543c9964a1e);
            if (local7_7_m099c7543c9964a1e != null) {
               arg0_m099c7543c9964a1e.getItemInHand()
                  .hurtAndBreak(1, local7_7_m099c7543c9964a1e, LivingEntity.getSlotForHand(arg0_m099c7543c9964a1e.getHand()));
            }
         }

         return InteractionResult.SUCCESS;
      } else {
         return InteractionResult.PASS;
      }
   }

   public static Consumer<UseOnContext> changeIntoState(BlockState arg0_mfac7636615835a56) {
      return arg1_m3ba70e2a8ba3a60b -> {
         arg1_m3ba70e2a8ba3a60b.getLevel().setBlock(arg1_m3ba70e2a8ba3a60b.getClickedPos(), arg0_mfac7636615835a56, 11);
         arg1_m3ba70e2a8ba3a60b.getLevel()
            .gameEvent(
               GameEvent.BLOCK_CHANGE, arg1_m3ba70e2a8ba3a60b.getClickedPos(), GameEvent.Context.of(arg1_m3ba70e2a8ba3a60b.getPlayer(), arg0_mfac7636615835a56)
            );
      };
   }

   public HoeItem(ToolMaterial arg0_mdd4ad60ad7ddba6b, float arg1_mdd4ad60ad7ddba6b, float arg2_mdd4ad60ad7ddba6b, Item.Properties arg3_mdd4ad60ad7ddba6b) {
      super(arg0_mdd4ad60ad7ddba6b, BlockTags.MINEABLE_WITH_HOE, arg1_mdd4ad60ad7ddba6b, arg2_mdd4ad60ad7ddba6b, arg3_mdd4ad60ad7ddba6b);
   }
}
