package net.minecraft.world.item;

import com.google.common.collect.Maps;
import java.util.Map;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.SignBlockEntity;

public class DyeItem extends Item implements SignApplicator {
   private static final Map<DyeColor, DyeItem> ITEM_BY_COLOR = Maps.newEnumMap(DyeColor.class);
   private final DyeColor dyeColor;

   public DyeColor getDyeColor() {
      return this.dyeColor;
   }

   public DyeItem(DyeColor arg0_m65dc5800801929ad, Item.Properties arg1_m65dc5800801929ad) {
      super(arg1_m65dc5800801929ad);
      this.dyeColor = arg0_m65dc5800801929ad;
      ITEM_BY_COLOR.put(arg0_m65dc5800801929ad, this);
   }

   public static DyeItem byColor(DyeColor arg0_m7eacc4f2ec779e4e) {
      return ITEM_BY_COLOR.get(arg0_m7eacc4f2ec779e4e);
   }

   @Override
   public InteractionResult interactLivingEntity(
      ItemStack arg0_mb4a67d8f1d560009, Player arg1_mb4a67d8f1d560009, LivingEntity arg2_mb4a67d8f1d560009, InteractionHand arg3_mb4a67d8f1d560009
   ) {
      if (arg2_mb4a67d8f1d560009 instanceof Sheep local5_1_mb4a67d8f1d560009
         && local5_1_mb4a67d8f1d560009.isAlive()
         && !local5_1_mb4a67d8f1d560009.isSheared()
         && local5_1_mb4a67d8f1d560009.getColor() != this.dyeColor) {
         local5_1_mb4a67d8f1d560009.level().playSound(arg1_mb4a67d8f1d560009, local5_1_mb4a67d8f1d560009, SoundEvents.DYE_USE, SoundSource.PLAYERS, 1.0F, 1.0F);
         if (!arg1_mb4a67d8f1d560009.level().isClientSide) {
            local5_1_mb4a67d8f1d560009.setColor(this.dyeColor);
            arg0_mb4a67d8f1d560009.shrink(1);
         }

         return InteractionResult.SUCCESS;
      } else {
         return InteractionResult.PASS;
      }
   }

   @Override
   public boolean tryApplyToSign(
      Level arg0_m7b3f66eee03621d0, SignBlockEntity arg1_m7b3f66eee03621d0, boolean arg2_m7b3f66eee03621d0, Player arg3_m7b3f66eee03621d0
   ) {
      if (arg1_m7b3f66eee03621d0.updateText(arg0_m7c08210244145ed4 -> arg0_m7c08210244145ed4.setColor(this.getDyeColor()), arg2_m7b3f66eee03621d0)) {
         arg0_m7b3f66eee03621d0.playSound((Player)null, arg1_m7b3f66eee03621d0.getBlockPos(), SoundEvents.DYE_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
         return true;
      } else {
         return false;
      }
   }
}
