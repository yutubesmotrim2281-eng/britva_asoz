package net.minecraft.client.renderer.item.properties.numeric;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import javax.annotation.Nullable;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public record Count(boolean normalize) implements RangeSelectItemModelProperty {
   public static final MapCodec<net.minecraft.client.renderer.item.properties.numeric.Count> MAP_CODEC = RecordCodecBuilder.mapCodec(
      arg0_mbea08285d63031c8 -> arg0_mbea08285d63031c8.group(Codec.BOOL.optionalFieldOf("normalize", true).forGetter(net.minecraft.client.renderer.item.properties.numeric.Count::normalize))
         .apply(arg0_mbea08285d63031c8, net.minecraft.client.renderer.item.properties.numeric.Count::new)
   );

   @Override
   public float get(
      ItemStack arg0_m66c1113f604f0242, @Nullable ClientLevel arg1_m66c1113f604f0242, @Nullable LivingEntity arg2_m66c1113f604f0242, int arg3_m66c1113f604f0242
   ) {
      float local5_1_m66c1113f604f0242 = arg0_m66c1113f604f0242.getCount();
      float local6_2_m66c1113f604f0242 = arg0_m66c1113f604f0242.getMaxStackSize();
      return this.normalize
         ? Mth.clamp(local5_1_m66c1113f604f0242 / local6_2_m66c1113f604f0242, 0.0F, 1.0F)
         : Mth.clamp(local5_1_m66c1113f604f0242, 0.0F, local6_2_m66c1113f604f0242);
   }

   @Override
   public MapCodec<net.minecraft.client.renderer.item.properties.numeric.Count> type() {
      return MAP_CODEC;
   }
}
