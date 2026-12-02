package net.minecraft.client.renderer.item.properties.numeric;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import javax.annotation.Nullable;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public record UseDuration(boolean remaining) implements RangeSelectItemModelProperty {
   public static final MapCodec<UseDuration> MAP_CODEC = RecordCodecBuilder.mapCodec(
      arg0_mc9e5e921dc3b0a44 -> arg0_mc9e5e921dc3b0a44.group(Codec.BOOL.optionalFieldOf("remaining", false).forGetter(UseDuration::remaining))
         .apply(arg0_mc9e5e921dc3b0a44, UseDuration::new)
   );

   @Override
   public MapCodec<UseDuration> type() {
      return MAP_CODEC;
   }

   public static int useDuration(ItemStack arg0_mb4864d8b53412d40, LivingEntity arg1_mb4864d8b53412d40) {
      return arg0_mb4864d8b53412d40.getUseDuration(arg1_mb4864d8b53412d40) - arg1_mb4864d8b53412d40.getUseItemRemainingTicks();
   }

   @Override
   public float get(
      ItemStack arg0_md3898db918424e30, @Nullable ClientLevel arg1_md3898db918424e30, @Nullable LivingEntity arg2_md3898db918424e30, int arg3_md3898db918424e30
   ) {
      if (arg2_md3898db918424e30 != null && arg2_md3898db918424e30.getUseItem() == arg0_md3898db918424e30) {
         return this.remaining ? arg2_md3898db918424e30.getUseItemRemainingTicks() : useDuration(arg0_md3898db918424e30, arg2_md3898db918424e30);
      } else {
         return 0.0F;
      }
   }
}
