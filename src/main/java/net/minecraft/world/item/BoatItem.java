package net.minecraft.world.item;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.AbstractBoat;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class BoatItem extends Item {
   private final EntityType<? extends AbstractBoat> entityType;

   public BoatItem(EntityType<? extends AbstractBoat> arg0_mc6b4dd7fbe94309b, Item.Properties arg1_mc6b4dd7fbe94309b) {
      super(arg1_mc6b4dd7fbe94309b);
      this.entityType = arg0_mc6b4dd7fbe94309b;
   }

   @Override
   public InteractionResult use(Level arg0_m84fe4704fcce62e4, Player arg1_m84fe4704fcce62e4, InteractionHand arg2_m84fe4704fcce62e4) {
      ItemStack local4_1_m84fe4704fcce62e4 = arg1_m84fe4704fcce62e4.getItemInHand(arg2_m84fe4704fcce62e4);
      HitResult local5_2_m84fe4704fcce62e4 = getPlayerPOVHitResult(arg0_m84fe4704fcce62e4, arg1_m84fe4704fcce62e4, ClipContext.Fluid.ANY);
      if (local5_2_m84fe4704fcce62e4.getType() == HitResult.Type.MISS) {
         return InteractionResult.PASS;
      }

      Vec3 local6_4_m84fe4704fcce62e4 = arg1_m84fe4704fcce62e4.getViewVector(1.0F);
      double local7_5_m84fe4704fcce62e4 = 5.0;
      List<Entity> local9_6_m84fe4704fcce62e4 = arg0_m84fe4704fcce62e4.getEntities(
         arg1_m84fe4704fcce62e4,
         arg1_m84fe4704fcce62e4.getBoundingBox().expandTowards(local6_4_m84fe4704fcce62e4.scale(5.0)).inflate(1.0),
         EntitySelector.CAN_BE_PICKED
      );
      if (!local9_6_m84fe4704fcce62e4.isEmpty()) {
         Vec3 local10_7_m84fe4704fcce62e4 = arg1_m84fe4704fcce62e4.getEyePosition();

         for (Entity local12_9_m84fe4704fcce62e4 : local9_6_m84fe4704fcce62e4) {
            AABB local13_10_m84fe4704fcce62e4 = local12_9_m84fe4704fcce62e4.getBoundingBox().inflate(local12_9_m84fe4704fcce62e4.getPickRadius());
            if (local13_10_m84fe4704fcce62e4.contains(local10_7_m84fe4704fcce62e4)) {
               return InteractionResult.PASS;
            }
         }
      }

      if (local5_2_m84fe4704fcce62e4.getType() == HitResult.Type.BLOCK) {
         AbstractBoat local10_13_m84fe4704fcce62e4 = this.getBoat(
            arg0_m84fe4704fcce62e4, local5_2_m84fe4704fcce62e4, local4_1_m84fe4704fcce62e4, arg1_m84fe4704fcce62e4
         );
         if (local10_13_m84fe4704fcce62e4 == null) {
            return InteractionResult.FAIL;
         }

         local10_13_m84fe4704fcce62e4.setYRot(arg1_m84fe4704fcce62e4.getYRot());
         if (!arg0_m84fe4704fcce62e4.noCollision(local10_13_m84fe4704fcce62e4, local10_13_m84fe4704fcce62e4.getBoundingBox())) {
            return InteractionResult.FAIL;
         }

         if (!arg0_m84fe4704fcce62e4.isClientSide) {
            arg0_m84fe4704fcce62e4.addFreshEntity(local10_13_m84fe4704fcce62e4);
            arg0_m84fe4704fcce62e4.gameEvent(arg1_m84fe4704fcce62e4, GameEvent.ENTITY_PLACE, local5_2_m84fe4704fcce62e4.getLocation());
            local4_1_m84fe4704fcce62e4.consume(1, arg1_m84fe4704fcce62e4);
         }

         arg1_m84fe4704fcce62e4.awardStat(Stats.ITEM_USED.get(this));
         return InteractionResult.SUCCESS;
      } else {
         return InteractionResult.PASS;
      }
   }

   @Nullable
   private AbstractBoat getBoat(Level arg0_m2aa28571b5c9e35c, HitResult arg1_m2aa28571b5c9e35c, ItemStack arg2_m2aa28571b5c9e35c, Player arg3_m2aa28571b5c9e35c) {
      AbstractBoat local5_1_m2aa28571b5c9e35c = this.entityType.create(arg0_m2aa28571b5c9e35c, EntitySpawnReason.SPAWN_ITEM_USE);
      if (local5_1_m2aa28571b5c9e35c != null) {
         Vec3 local6_2_m2aa28571b5c9e35c = arg1_m2aa28571b5c9e35c.getLocation();
         local5_1_m2aa28571b5c9e35c.setInitialPos(local6_2_m2aa28571b5c9e35c.x, local6_2_m2aa28571b5c9e35c.y, local6_2_m2aa28571b5c9e35c.z);
         if (arg0_m2aa28571b5c9e35c instanceof ServerLevel local7_3_m2aa28571b5c9e35c) {
            EntityType.<AbstractBoat>createDefaultStackConfig(local7_3_m2aa28571b5c9e35c, arg2_m2aa28571b5c9e35c, arg3_m2aa28571b5c9e35c)
               .accept(local5_1_m2aa28571b5c9e35c);
         }
      }

      return local5_1_m2aa28571b5c9e35c;
   }
}
