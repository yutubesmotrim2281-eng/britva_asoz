package net.minecraft.client.renderer.item.properties.numeric;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import javax.annotation.Nullable;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public record UseCycle(float period) implements RangeSelectItemModelProperty {
   public static final MapCodec<UseCycle> MAP_CODEC = RecordCodecBuilder.mapCodec(
      arg0_me9e9a85349079e52 -> arg0_me9e9a85349079e52.group(ExtraCodecs.POSITIVE_FLOAT.optionalFieldOf("period", 1.0F).forGetter(UseCycle::period))
         .apply(arg0_me9e9a85349079e52, UseCycle::new)
   );

   @Override
   public float get(
      ItemStack arg0_m1509c7a63d968aad, @Nullable ClientLevel arg1_m1509c7a63d968aad, @Nullable LivingEntity arg2_m1509c7a63d968aad, int arg3_m1509c7a63d968aad
   ) {
      return arg2_m1509c7a63d968aad != null && arg2_m1509c7a63d968aad.getUseItem() == arg0_m1509c7a63d968aad
         ? arg2_m1509c7a63d968aad.getUseItemRemainingTicks() % this.period
         : 0.0F;
   }

   @Override
   public MapCodec<UseCycle> type() {
      return MAP_CODEC;
   }
}
