package net.minecraft.client.color.item;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import javax.annotation.Nullable;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.ARGB;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.MapItemColor;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public record MapColor(int defaultColor) implements ItemTintSource {
   public static final MapCodec<net.minecraft.client.color.item.MapColor> MAP_CODEC = RecordCodecBuilder.mapCodec(
      arg0_m7ff245882f75064e -> arg0_m7ff245882f75064e.group(ExtraCodecs.RGB_COLOR_CODEC.fieldOf("default").forGetter(net.minecraft.client.color.item.MapColor::defaultColor))
         .apply(arg0_m7ff245882f75064e, net.minecraft.client.color.item.MapColor::new)
   );

   public MapColor() {
      this(MapItemColor.DEFAULT.rgb());
   }

   @Override
   public int calculate(ItemStack arg0_me46ec61fb2e2995b, @Nullable ClientLevel arg1_me46ec61fb2e2995b, @Nullable LivingEntity arg2_me46ec61fb2e2995b) {
      MapItemColor local4_1_me46ec61fb2e2995b = arg0_me46ec61fb2e2995b.get(DataComponents.MAP_COLOR);
      return local4_1_me46ec61fb2e2995b != null ? ARGB.opaque(local4_1_me46ec61fb2e2995b.rgb()) : ARGB.opaque(this.defaultColor);
   }

   @Override
   public MapCodec<net.minecraft.client.color.item.MapColor> type() {
      return MAP_CODEC;
   }
}
