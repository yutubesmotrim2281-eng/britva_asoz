package net.minecraft.world.item;

import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class ArmorStandItem extends Item {
   @Override
   public InteractionResult useOn(UseOnContext arg0_m6353b8bd8da8945c) {
      Direction local2_1_m6353b8bd8da8945c = arg0_m6353b8bd8da8945c.getClickedFace();
      if (local2_1_m6353b8bd8da8945c == Direction.DOWN) {
         return InteractionResult.FAIL;
      }

      Level local3_3_m6353b8bd8da8945c = arg0_m6353b8bd8da8945c.getLevel();
      BlockPlaceContext local4_4_m6353b8bd8da8945c = new BlockPlaceContext(arg0_m6353b8bd8da8945c);
      BlockPos local5_5_m6353b8bd8da8945c = local4_4_m6353b8bd8da8945c.getClickedPos();
      ItemStack local6_6_m6353b8bd8da8945c = arg0_m6353b8bd8da8945c.getItemInHand();
      Vec3 local7_7_m6353b8bd8da8945c = Vec3.atBottomCenterOf(local5_5_m6353b8bd8da8945c);
      AABB local8_8_m6353b8bd8da8945c = EntityType.ARMOR_STAND
         .getDimensions()
         .makeBoundingBox(local7_7_m6353b8bd8da8945c.x(), local7_7_m6353b8bd8da8945c.y(), local7_7_m6353b8bd8da8945c.z());
      if (local3_3_m6353b8bd8da8945c.noCollision(null, local8_8_m6353b8bd8da8945c)
         && local3_3_m6353b8bd8da8945c.getEntities(null, local8_8_m6353b8bd8da8945c).isEmpty()) {
         if (local3_3_m6353b8bd8da8945c instanceof ServerLevel local9_9_m6353b8bd8da8945c) {
            Consumer<ArmorStand> local10_10_m6353b8bd8da8945c = EntityType.createDefaultStackConfig(
               local9_9_m6353b8bd8da8945c, local6_6_m6353b8bd8da8945c, arg0_m6353b8bd8da8945c.getPlayer()
            );
            ArmorStand local11_11_m6353b8bd8da8945c = EntityType.ARMOR_STAND
               .create(local9_9_m6353b8bd8da8945c, local10_10_m6353b8bd8da8945c, local5_5_m6353b8bd8da8945c, EntitySpawnReason.SPAWN_ITEM_USE, true, true);
            if (local11_11_m6353b8bd8da8945c == null) {
               return InteractionResult.FAIL;
            }

            float local12_13_m6353b8bd8da8945c = Mth.floor((Mth.wrapDegrees(arg0_m6353b8bd8da8945c.getRotation() - 180.0F) + 22.5F) / 45.0F) * 45.0F;
            local11_11_m6353b8bd8da8945c.moveTo(
               local11_11_m6353b8bd8da8945c.getX(),
               local11_11_m6353b8bd8da8945c.getY(),
               local11_11_m6353b8bd8da8945c.getZ(),
               local12_13_m6353b8bd8da8945c,
               0.0F
            );
            local9_9_m6353b8bd8da8945c.addFreshEntityWithPassengers(local11_11_m6353b8bd8da8945c);
            local3_3_m6353b8bd8da8945c.playSound(
               null,
               local11_11_m6353b8bd8da8945c.getX(),
               local11_11_m6353b8bd8da8945c.getY(),
               local11_11_m6353b8bd8da8945c.getZ(),
               SoundEvents.ARMOR_STAND_PLACE,
               SoundSource.BLOCKS,
               0.75F,
               0.8F
            );
            local11_11_m6353b8bd8da8945c.gameEvent(GameEvent.ENTITY_PLACE, arg0_m6353b8bd8da8945c.getPlayer());
         }

         local6_6_m6353b8bd8da8945c.shrink(1);
         return InteractionResult.SUCCESS;
      } else {
         return InteractionResult.FAIL;
      }
   }

   public ArmorStandItem(Item.Properties arg0_m93d458dbb377199c) {
      super(arg0_m93d458dbb377199c);
   }
}
