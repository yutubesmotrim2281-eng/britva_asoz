package net.minecraft.world.item;

import java.util.List;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.decoration.LeashFenceKnotEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;

public class LeadItem extends Item {
   public static InteractionResult bindPlayerMobs(Player arg0_m965fb4d50770f9d7, Level arg1_m965fb4d50770f9d7, BlockPos arg2_m965fb4d50770f9d7) {
      LeashFenceKnotEntity local3_1_m965fb4d50770f9d7 = null;
      List<Leashable> local4_2_m965fb4d50770f9d7 = leashableInArea(
         arg1_m965fb4d50770f9d7, arg2_m965fb4d50770f9d7, arg1_mde3c68fe857825af -> arg1_mde3c68fe857825af.getLeashHolder() == arg0_m965fb4d50770f9d7
      );

      for (Leashable local6_4_m965fb4d50770f9d7 : local4_2_m965fb4d50770f9d7) {
         if (local3_1_m965fb4d50770f9d7 == null) {
            local3_1_m965fb4d50770f9d7 = LeashFenceKnotEntity.getOrCreateKnot(arg1_m965fb4d50770f9d7, arg2_m965fb4d50770f9d7);
            local3_1_m965fb4d50770f9d7.playPlacementSound();
         }

         local6_4_m965fb4d50770f9d7.setLeashedTo(local3_1_m965fb4d50770f9d7, true);
      }

      if (!local4_2_m965fb4d50770f9d7.isEmpty()) {
         arg1_m965fb4d50770f9d7.gameEvent(GameEvent.BLOCK_ATTACH, arg2_m965fb4d50770f9d7, GameEvent.Context.of(arg0_m965fb4d50770f9d7));
         return InteractionResult.SUCCESS_SERVER;
      } else {
         return InteractionResult.PASS;
      }
   }

   public LeadItem(Item.Properties arg0_m004efb7394663b02) {
      super(arg0_m004efb7394663b02);
   }

   @Override
   public InteractionResult useOn(UseOnContext arg0_m16424ef151fc9b26) {
      Level local2_1_m16424ef151fc9b26 = arg0_m16424ef151fc9b26.getLevel();
      BlockPos local3_2_m16424ef151fc9b26 = arg0_m16424ef151fc9b26.getClickedPos();
      BlockState local4_3_m16424ef151fc9b26 = local2_1_m16424ef151fc9b26.getBlockState(local3_2_m16424ef151fc9b26);
      if (local4_3_m16424ef151fc9b26.is(BlockTags.FENCES)) {
         Player local5_4_m16424ef151fc9b26 = arg0_m16424ef151fc9b26.getPlayer();
         if (!local2_1_m16424ef151fc9b26.isClientSide && local5_4_m16424ef151fc9b26 != null) {
            return bindPlayerMobs(local5_4_m16424ef151fc9b26, local2_1_m16424ef151fc9b26, local3_2_m16424ef151fc9b26);
         }
      }

      return InteractionResult.PASS;
   }

   public static List<Leashable> leashableInArea(Level arg0_ma04142b477ea03c0, BlockPos arg1_ma04142b477ea03c0, Predicate<Leashable> arg2_ma04142b477ea03c0) {
      double local3_1_ma04142b477ea03c0 = 7.0;
      int local5_2_ma04142b477ea03c0 = arg1_ma04142b477ea03c0.getX();
      int local6_3_ma04142b477ea03c0 = arg1_ma04142b477ea03c0.getY();
      int local7_4_ma04142b477ea03c0 = arg1_ma04142b477ea03c0.getZ();
      AABB local8_5_ma04142b477ea03c0 = new AABB(
         local5_2_ma04142b477ea03c0 - 7.0,
         local6_3_ma04142b477ea03c0 - 7.0,
         local7_4_ma04142b477ea03c0 - 7.0,
         local5_2_ma04142b477ea03c0 + 7.0,
         local6_3_ma04142b477ea03c0 + 7.0,
         local7_4_ma04142b477ea03c0 + 7.0
      );
      return arg0_ma04142b477ea03c0.getEntitiesOfClass(
            Entity.class,
            local8_5_ma04142b477ea03c0,
            arg1_ma54bc3f39b66ba1d -> arg1_ma54bc3f39b66ba1d instanceof Leashable local2_1_ma54bc3f39b66ba1d
               && arg2_ma04142b477ea03c0.test(local2_1_ma54bc3f39b66ba1d)
         )
         .stream()
         .map(Leashable.class::cast)
         .toList();
   }
}
