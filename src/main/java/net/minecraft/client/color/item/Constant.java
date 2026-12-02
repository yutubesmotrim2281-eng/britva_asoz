package net.minecraft.client.color.item;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import javax.annotation.Nullable;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.ARGB;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public record Constant(int value) implements ItemTintSource {
   public static final MapCodec<Constant> MAP_CODEC = RecordCodecBuilder.mapCodec(
      arg0_mf6dab11ec90d3bd4 -> arg0_mf6dab11ec90d3bd4.group(ExtraCodecs.RGB_COLOR_CODEC.fieldOf("value").forGetter(Constant::value))
         .apply(arg0_mf6dab11ec90d3bd4, Constant::new)
   );

   @Override
   public int calculate(ItemStack arg0_m051c870a0ecc1704, @Nullable ClientLevel arg1_m051c870a0ecc1704, @Nullable LivingEntity arg2_m051c870a0ecc1704) {
      return this.value;
   }

   @Override
   public MapCodec<Constant> type() {
      return MAP_CODEC;
   }

   public Constant {
      value = ARGB.opaque(value);
   }
}
