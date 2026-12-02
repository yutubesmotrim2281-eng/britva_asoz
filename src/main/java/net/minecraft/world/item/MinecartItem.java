package net.minecraft.world.item;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;

public class MinecartItem extends Item {
   private final EntityType<? extends AbstractMinecart> type;

   @Override
   public InteractionResult useOn(UseOnContext arg0_md57c5716992aaacd) {
      Level local2_1_md57c5716992aaacd = arg0_md57c5716992aaacd.getLevel();
      BlockPos local3_2_md57c5716992aaacd = arg0_md57c5716992aaacd.getClickedPos();
      BlockState local4_3_md57c5716992aaacd = local2_1_md57c5716992aaacd.getBlockState(local3_2_md57c5716992aaacd);
      if (!local4_3_md57c5716992aaacd.is(BlockTags.RAILS)) {
         return InteractionResult.FAIL;
      }

      ItemStack local5_5_md57c5716992aaacd = arg0_md57c5716992aaacd.getItemInHand();
      RailShape local6_8_md57c5716992aaacd = local4_3_md57c5716992aaacd.getBlock() instanceof BaseRailBlock
         ? local4_3_md57c5716992aaacd.getValue(((BaseRailBlock)local4_3_md57c5716992aaacd.getBlock()).getShapeProperty())
         : RailShape.NORTH_SOUTH;
      double local7_9_md57c5716992aaacd = 0.0;
      if (local6_8_md57c5716992aaacd.isSlope()) {
         local7_9_md57c5716992aaacd = 0.5;
      }

      Vec3 local9_11_md57c5716992aaacd = new Vec3(
         local3_2_md57c5716992aaacd.getX() + 0.5,
         local3_2_md57c5716992aaacd.getY() + 0.0625 + local7_9_md57c5716992aaacd,
         local3_2_md57c5716992aaacd.getZ() + 0.5
      );
      AbstractMinecart local10_12_md57c5716992aaacd = AbstractMinecart.createMinecart(
         local2_1_md57c5716992aaacd,
         local9_11_md57c5716992aaacd.x,
         local9_11_md57c5716992aaacd.y,
         local9_11_md57c5716992aaacd.z,
         this.type,
         EntitySpawnReason.DISPENSER,
         local5_5_md57c5716992aaacd,
         arg0_md57c5716992aaacd.getPlayer()
      );
      if (local10_12_md57c5716992aaacd == null) {
         return InteractionResult.FAIL;
      }

      if (AbstractMinecart.useExperimentalMovement(local2_1_md57c5716992aaacd)) {
         for (Entity local12_15_md57c5716992aaacd : local2_1_md57c5716992aaacd.getEntities(null, local10_12_md57c5716992aaacd.getBoundingBox())) {
            if (local12_15_md57c5716992aaacd instanceof AbstractMinecart) {
               return InteractionResult.FAIL;
            }
         }
      }

      if (local2_1_md57c5716992aaacd instanceof ServerLevel local11_18_md57c5716992aaacd) {
         local11_18_md57c5716992aaacd.addFreshEntity(local10_12_md57c5716992aaacd);
         local11_18_md57c5716992aaacd.gameEvent(
            GameEvent.ENTITY_PLACE,
            local3_2_md57c5716992aaacd,
            GameEvent.Context.of(arg0_md57c5716992aaacd.getPlayer(), local11_18_md57c5716992aaacd.getBlockState(local3_2_md57c5716992aaacd.below()))
         );
      }

      local5_5_md57c5716992aaacd.shrink(1);
      return InteractionResult.SUCCESS;
   }

   public MinecartItem(EntityType<? extends AbstractMinecart> arg0_mef5a056c5f090dfe, Item.Properties arg1_mef5a056c5f090dfe) {
      super(arg1_mef5a056c5f090dfe);
      this.type = arg0_mef5a056c5f090dfe;
   }
}
