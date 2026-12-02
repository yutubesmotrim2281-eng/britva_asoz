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
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public record Potion(int defaultColor) implements ItemTintSource {
   public static final MapCodec<net.minecraft.client.color.item.Potion> MAP_CODEC = RecordCodecBuilder.mapCodec(
      arg0_mcb7a4d10436bfdbf -> arg0_mcb7a4d10436bfdbf.group(ExtraCodecs.RGB_COLOR_CODEC.fieldOf("default").forGetter(net.minecraft.client.color.item.Potion::defaultColor))
         .apply(arg0_mcb7a4d10436bfdbf, net.minecraft.client.color.item.Potion::new)
   );

   @Override
   public MapCodec<net.minecraft.client.color.item.Potion> type() {
      return MAP_CODEC;
   }

   @Override
   public int calculate(ItemStack arg0_m74a0a40643b7ba36, @Nullable ClientLevel arg1_m74a0a40643b7ba36, @Nullable LivingEntity arg2_m74a0a40643b7ba36) {
      PotionContents local4_1_m74a0a40643b7ba36 = arg0_m74a0a40643b7ba36.get(DataComponents.POTION_CONTENTS);
      return local4_1_m74a0a40643b7ba36 != null ? ARGB.opaque(local4_1_m74a0a40643b7ba36.getColorOr(this.defaultColor)) : ARGB.opaque(this.defaultColor);
   }

   public Potion() {
      this(-13083194);
   }
}
