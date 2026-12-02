package net.minecraft.client.renderer.item.properties.numeric;

import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class CrossbowPull implements RangeSelectItemModelProperty {
   public static final MapCodec<CrossbowPull> MAP_CODEC = MapCodec.unit(new CrossbowPull());

   @Override
   public MapCodec<CrossbowPull> type() {
      return MAP_CODEC;
   }

   @Override
   public float get(
      ItemStack arg0_m2b38c9d15d0acbc5, @Nullable ClientLevel arg1_m2b38c9d15d0acbc5, @Nullable LivingEntity arg2_m2b38c9d15d0acbc5, int arg3_m2b38c9d15d0acbc5
   ) {
      if (arg2_m2b38c9d15d0acbc5 == null) {
         return 0.0F;
      }

      if (CrossbowItem.isCharged(arg0_m2b38c9d15d0acbc5)) {
         return 0.0F;
      }

      int local5_3_m2b38c9d15d0acbc5 = CrossbowItem.getChargeDuration(arg0_m2b38c9d15d0acbc5, arg2_m2b38c9d15d0acbc5);
      return (float)UseDuration.useDuration(arg0_m2b38c9d15d0acbc5, arg2_m2b38c9d15d0acbc5) / local5_3_m2b38c9d15d0acbc5;
   }
}
