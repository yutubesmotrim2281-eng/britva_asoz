package net.minecraft.client.renderer.item.properties.numeric;

import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.BundleItem;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public record BundleFullness() implements RangeSelectItemModelProperty {
   public static final MapCodec<BundleFullness> MAP_CODEC = MapCodec.unit(new BundleFullness());

   @Override
   public float get(
      ItemStack arg0_m4be5235cb896c466, @Nullable ClientLevel arg1_m4be5235cb896c466, @Nullable LivingEntity arg2_m4be5235cb896c466, int arg3_m4be5235cb896c466
   ) {
      return BundleItem.getFullnessDisplay(arg0_m4be5235cb896c466);
   }

   @Override
   public MapCodec<BundleFullness> type() {
      return MAP_CODEC;
   }
}
