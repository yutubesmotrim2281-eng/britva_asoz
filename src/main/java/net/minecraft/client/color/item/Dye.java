package net.minecraft.client.color.item;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import javax.annotation.Nullable;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public record Dye(int defaultColor) implements ItemTintSource {
   public static final MapCodec<net.minecraft.client.color.item.Dye> MAP_CODEC = RecordCodecBuilder.mapCodec(
      arg0_m6a3feab4bf4407e1 -> arg0_m6a3feab4bf4407e1.group(ExtraCodecs.RGB_COLOR_CODEC.fieldOf("default").forGetter(net.minecraft.client.color.item.Dye::defaultColor))
         .apply(arg0_m6a3feab4bf4407e1, net.minecraft.client.color.item.Dye::new)
   );

   @Override
   public MapCodec<net.minecraft.client.color.item.Dye> type() {
      return MAP_CODEC;
   }

   @Override
   public int calculate(ItemStack arg0_m329bf1b82658afea, @Nullable ClientLevel arg1_m329bf1b82658afea, @Nullable LivingEntity arg2_m329bf1b82658afea) {
      return DyedItemColor.getOrDefault(arg0_m329bf1b82658afea, this.defaultColor);
   }
}
