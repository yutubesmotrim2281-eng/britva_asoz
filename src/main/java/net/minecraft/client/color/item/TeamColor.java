package net.minecraft.client.color.item;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.ARGB;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.scores.Team;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public record TeamColor(int defaultColor) implements ItemTintSource {
   public static final MapCodec<net.minecraft.client.color.item.TeamColor> MAP_CODEC = RecordCodecBuilder.mapCodec(
      arg0_m1bcefa7f5d75c823 -> arg0_m1bcefa7f5d75c823.group(ExtraCodecs.RGB_COLOR_CODEC.fieldOf("default").forGetter(net.minecraft.client.color.item.TeamColor::defaultColor))
         .apply(arg0_m1bcefa7f5d75c823, net.minecraft.client.color.item.TeamColor::new)
   );

   @Override
   public MapCodec<net.minecraft.client.color.item.TeamColor> type() {
      return MAP_CODEC;
   }

   @Override
   public int calculate(ItemStack arg0_m6e16f850bc58452e, @Nullable ClientLevel arg1_m6e16f850bc58452e, @Nullable LivingEntity arg2_m6e16f850bc58452e) {
      if (arg2_m6e16f850bc58452e != null) {
         Team local4_1_m6e16f850bc58452e = arg2_m6e16f850bc58452e.getTeam();
         if (local4_1_m6e16f850bc58452e != null) {
            ChatFormatting local5_2_m6e16f850bc58452e = local4_1_m6e16f850bc58452e.getColor();
            if (local5_2_m6e16f850bc58452e.getColor() != null) {
               return ARGB.opaque(local5_2_m6e16f850bc58452e.getColor());
            }
         }
      }

      return ARGB.opaque(this.defaultColor);
   }
}
