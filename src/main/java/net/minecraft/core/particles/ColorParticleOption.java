package net.minecraft.core.particles;

import com.mojang.serialization.MapCodec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ARGB;
import net.minecraft.util.ExtraCodecs;

public class ColorParticleOption implements ParticleOptions {
   private final ParticleType<ColorParticleOption> type;
   private final int color;

   public float getGreen() {
      return ARGB.green(this.color) / 255.0F;
   }

   private ColorParticleOption(ParticleType<ColorParticleOption> arg0_m17c7267cdf425fa7, int arg1_m17c7267cdf425fa7) {
      this.type = arg0_m17c7267cdf425fa7;
      this.color = arg1_m17c7267cdf425fa7;
   }

   public static ColorParticleOption create(
      ParticleType<ColorParticleOption> arg0_m98f468c680901499, float arg1_m98f468c680901499, float arg2_m98f468c680901499, float arg3_m98f468c680901499
   ) {
      return create(arg0_m98f468c680901499, ARGB.colorFromFloat(1.0F, arg1_m98f468c680901499, arg2_m98f468c680901499, arg3_m98f468c680901499));
   }

   public float getRed() {
      return ARGB.red(this.color) / 255.0F;
   }

   public static ColorParticleOption create(ParticleType<ColorParticleOption> arg0_mc42d6e346f91e20d, int arg1_mc42d6e346f91e20d) {
      return new ColorParticleOption(arg0_mc42d6e346f91e20d, arg1_mc42d6e346f91e20d);
   }

   @Override
   public ParticleType<ColorParticleOption> getType() {
      return this.type;
   }

   public float getAlpha() {
      return ARGB.alpha(this.color) / 255.0F;
   }

   public static MapCodec<ColorParticleOption> codec(ParticleType<ColorParticleOption> arg0_mea0ffbd7dbfe45cd) {
      return ExtraCodecs.ARGB_COLOR_CODEC
         .xmap(
            arg1_mc6a180eb578c1271 -> new ColorParticleOption(arg0_mea0ffbd7dbfe45cd, arg1_mc6a180eb578c1271),
            arg0_m397df05633af5dc0 -> arg0_m397df05633af5dc0.color
         )
         .fieldOf("color");
   }

   public float getBlue() {
      return ARGB.blue(this.color) / 255.0F;
   }

   public static StreamCodec<? super ByteBuf, ColorParticleOption> streamCodec(ParticleType<ColorParticleOption> arg0_m075fd6da5f1179a8) {
      return ByteBufCodecs.INT
         .map(
            arg1_mb02b39110159e901 -> new ColorParticleOption(arg0_m075fd6da5f1179a8, arg1_mb02b39110159e901),
            arg0_m5152b75bf13b7394 -> arg0_m5152b75bf13b7394.color
         );
   }
}
