package net.minecraft.world.item;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.dimension.end.EndDragonFight;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;

public class EndCrystalItem extends Item {
   @Override
   public InteractionResult useOn(UseOnContext arg0_m0cac95e8e201d90a) {
      Level local2_1_m0cac95e8e201d90a = arg0_m0cac95e8e201d90a.getLevel();
      BlockPos local3_2_m0cac95e8e201d90a = arg0_m0cac95e8e201d90a.getClickedPos();
      BlockState local4_3_m0cac95e8e201d90a = local2_1_m0cac95e8e201d90a.getBlockState(local3_2_m0cac95e8e201d90a);
      if (!local4_3_m0cac95e8e201d90a.is(Blocks.OBSIDIAN) && !local4_3_m0cac95e8e201d90a.is(Blocks.BEDROCK)) {
         return InteractionResult.FAIL;
      }

      BlockPos local5_5_m0cac95e8e201d90a = local3_2_m0cac95e8e201d90a.above();
      if (!local2_1_m0cac95e8e201d90a.isEmptyBlock(local5_5_m0cac95e8e201d90a)) {
         return InteractionResult.FAIL;
      }

      double local6_7_m0cac95e8e201d90a = local5_5_m0cac95e8e201d90a.getX();
      double local8_8_m0cac95e8e201d90a = local5_5_m0cac95e8e201d90a.getY();
      double local10_9_m0cac95e8e201d90a = local5_5_m0cac95e8e201d90a.getZ();
      List<Entity> local12_10_m0cac95e8e201d90a = local2_1_m0cac95e8e201d90a.getEntities(
         null,
         new AABB(
            local6_7_m0cac95e8e201d90a,
            local8_8_m0cac95e8e201d90a,
            local10_9_m0cac95e8e201d90a,
            local6_7_m0cac95e8e201d90a + 1.0,
            local8_8_m0cac95e8e201d90a + 2.0,
            local10_9_m0cac95e8e201d90a + 1.0
         )
      );
      if (!local12_10_m0cac95e8e201d90a.isEmpty()) {
         return InteractionResult.FAIL;
      }

      if (local2_1_m0cac95e8e201d90a instanceof ServerLevel) {
         EndCrystal local13_12_m0cac95e8e201d90a = new EndCrystal(
            local2_1_m0cac95e8e201d90a, local6_7_m0cac95e8e201d90a + 0.5, local8_8_m0cac95e8e201d90a, local10_9_m0cac95e8e201d90a + 0.5
         );
         local13_12_m0cac95e8e201d90a.setShowBottom(false);
         local2_1_m0cac95e8e201d90a.addFreshEntity(local13_12_m0cac95e8e201d90a);
         local2_1_m0cac95e8e201d90a.gameEvent(arg0_m0cac95e8e201d90a.getPlayer(), GameEvent.ENTITY_PLACE, local5_5_m0cac95e8e201d90a);
         EndDragonFight local14_13_m0cac95e8e201d90a = ((ServerLevel)local2_1_m0cac95e8e201d90a).getDragonFight();
         if (local14_13_m0cac95e8e201d90a != null) {
            local14_13_m0cac95e8e201d90a.tryRespawn();
         }
      }

      arg0_m0cac95e8e201d90a.getItemInHand().shrink(1);
      return InteractionResult.SUCCESS;
   }

   public EndCrystalItem(Item.Properties arg0_md3c764b9cdc33067) {
      super(arg0_md3c764b9cdc33067);
   }
}
