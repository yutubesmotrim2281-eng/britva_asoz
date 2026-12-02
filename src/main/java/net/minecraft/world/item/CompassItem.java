package net.minecraft.world.item;

import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.component.LodestoneTracker;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

public class CompassItem extends Item {
   private static final Component LODESTONE_COMPASS_NAME = Component.translatable("item.minecraft.lodestone_compass");

   @Override
   public boolean isFoil(ItemStack arg0_m5cb245771126be3f) {
      return arg0_m5cb245771126be3f.has(DataComponents.LODESTONE_TRACKER) || super.isFoil(arg0_m5cb245771126be3f);
   }

   @Override
   public InteractionResult useOn(UseOnContext arg0_m906d79228846881b) {
      BlockPos local2_1_m906d79228846881b = arg0_m906d79228846881b.getClickedPos();
      Level local3_2_m906d79228846881b = arg0_m906d79228846881b.getLevel();
      if (!local3_2_m906d79228846881b.getBlockState(local2_1_m906d79228846881b).is(Blocks.LODESTONE)) {
         return super.useOn(arg0_m906d79228846881b);
      }

      local3_2_m906d79228846881b.playSound((Player)null, local2_1_m906d79228846881b, SoundEvents.LODESTONE_COMPASS_LOCK, SoundSource.PLAYERS, 1.0F, 1.0F);
      Player local4_4_m906d79228846881b = arg0_m906d79228846881b.getPlayer();
      ItemStack local5_5_m906d79228846881b = arg0_m906d79228846881b.getItemInHand();
      boolean local6_8_m906d79228846881b = !local4_4_m906d79228846881b.hasInfiniteMaterials() && local5_5_m906d79228846881b.getCount() == 1;
      LodestoneTracker local7_9_m906d79228846881b = new LodestoneTracker(
         Optional.of(GlobalPos.of(local3_2_m906d79228846881b.dimension(), local2_1_m906d79228846881b)), true
      );
      if (local6_8_m906d79228846881b) {
         local5_5_m906d79228846881b.set(DataComponents.LODESTONE_TRACKER, local7_9_m906d79228846881b);
      } else {
         ItemStack local8_11_m906d79228846881b = local5_5_m906d79228846881b.transmuteCopy(Items.COMPASS, 1);
         local5_5_m906d79228846881b.consume(1, local4_4_m906d79228846881b);
         local8_11_m906d79228846881b.set(DataComponents.LODESTONE_TRACKER, local7_9_m906d79228846881b);
         if (!local4_4_m906d79228846881b.getInventory().add(local8_11_m906d79228846881b)) {
            local4_4_m906d79228846881b.drop(local8_11_m906d79228846881b, false);
         }
      }

      return InteractionResult.SUCCESS;
   }

   @Override
   public void inventoryTick(
      ItemStack arg0_m71d465784857a6c0, Level arg1_m71d465784857a6c0, Entity arg2_m71d465784857a6c0, int arg3_m71d465784857a6c0, boolean arg4_m71d465784857a6c0
   ) {
      if (arg1_m71d465784857a6c0 instanceof ServerLevel local6_1_m71d465784857a6c0) {
         LodestoneTracker local7_2_m71d465784857a6c0 = arg0_m71d465784857a6c0.get(DataComponents.LODESTONE_TRACKER);
         if (local7_2_m71d465784857a6c0 != null) {
            LodestoneTracker local8_3_m71d465784857a6c0 = local7_2_m71d465784857a6c0.tick(local6_1_m71d465784857a6c0);
            if (local8_3_m71d465784857a6c0 != local7_2_m71d465784857a6c0) {
               arg0_m71d465784857a6c0.set(DataComponents.LODESTONE_TRACKER, local8_3_m71d465784857a6c0);
            }
         }
      }
   }

   public CompassItem(Item.Properties arg0_m87bba23046726628) {
      super(arg0_m87bba23046726628);
   }

   @Override
   public Component getName(ItemStack arg0_mb7a44b94964af568) {
      return arg0_mb7a44b94964af568.has(DataComponents.LODESTONE_TRACKER) ? LODESTONE_COMPASS_NAME : super.getName(arg0_mb7a44b94964af568);
   }
}
