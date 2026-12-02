package net.minecraft.client.color.item;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.ints.IntList;
import javax.annotation.Nullable;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.ARGB;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.FireworkExplosion;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public record Firework(int defaultColor) implements ItemTintSource {
   public static final MapCodec<net.minecraft.client.color.item.Firework> MAP_CODEC = RecordCodecBuilder.mapCodec(
      arg0_m9d848a1f79914f52 -> arg0_m9d848a1f79914f52.group(ExtraCodecs.RGB_COLOR_CODEC.fieldOf("default").forGetter(net.minecraft.client.color.item.Firework::defaultColor))
         .apply(arg0_m9d848a1f79914f52, net.minecraft.client.color.item.Firework::new)
   );

   @Override
   public MapCodec<net.minecraft.client.color.item.Firework> type() {
      return MAP_CODEC;
   }

   @Override
   public int calculate(ItemStack arg0_md837d55b6a699751, @Nullable ClientLevel arg1_md837d55b6a699751, @Nullable LivingEntity arg2_md837d55b6a699751) {
      FireworkExplosion local4_1_md837d55b6a699751 = arg0_md837d55b6a699751.get(DataComponents.FIREWORK_EXPLOSION);
      IntList local5_4_md837d55b6a699751 = local4_1_md837d55b6a699751 != null ? local4_1_md837d55b6a699751.colors() : IntList.of();
      int local6_5_md837d55b6a699751 = local5_4_md837d55b6a699751.size();
      if (local6_5_md837d55b6a699751 == 0) {
         return this.defaultColor;
      }

      if (local6_5_md837d55b6a699751 == 1) {
         return ARGB.opaque(local5_4_md837d55b6a699751.getInt(0));
      }

      int local7_8_md837d55b6a699751 = 0;
      int local8_9_md837d55b6a699751 = 0;
      int local9_10_md837d55b6a699751 = 0;

      for (int local10_11_md837d55b6a699751 = 0; local10_11_md837d55b6a699751 < local6_5_md837d55b6a699751; local10_11_md837d55b6a699751++) {
         int local11_12_md837d55b6a699751 = local5_4_md837d55b6a699751.getInt(local10_11_md837d55b6a699751);
         local7_8_md837d55b6a699751 += ARGB.red(local11_12_md837d55b6a699751);
         local8_9_md837d55b6a699751 += ARGB.green(local11_12_md837d55b6a699751);
         local9_10_md837d55b6a699751 += ARGB.blue(local11_12_md837d55b6a699751);
      }

      return ARGB.color(
         local7_8_md837d55b6a699751 / local6_5_md837d55b6a699751,
         local8_9_md837d55b6a699751 / local6_5_md837d55b6a699751,
         local9_10_md837d55b6a699751 / local6_5_md837d55b6a699751
      );
   }

   public Firework() {
      this(-7697782);
   }
}
