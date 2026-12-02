package net.minecraft.client.renderer;

import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import net.minecraft.Util;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.level.dimension.BuiltinDimensionTypes;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public abstract class DimensionSpecialEffects {
   private static final Object2ObjectMap<ResourceLocation, DimensionSpecialEffects> EFFECTS = Util.make(
      new Object2ObjectArrayMap<>(), arg0_m5689ac64a654bcd0 -> {
         DimensionSpecialEffects.OverworldEffects local1_1_m5689ac64a654bcd0 = new DimensionSpecialEffects.OverworldEffects();
         arg0_m5689ac64a654bcd0.defaultReturnValue(local1_1_m5689ac64a654bcd0);
         arg0_m5689ac64a654bcd0.put(BuiltinDimensionTypes.OVERWORLD_EFFECTS, local1_1_m5689ac64a654bcd0);
         arg0_m5689ac64a654bcd0.put(BuiltinDimensionTypes.NETHER_EFFECTS, new DimensionSpecialEffects.NetherEffects());
         arg0_m5689ac64a654bcd0.put(BuiltinDimensionTypes.END_EFFECTS, new DimensionSpecialEffects.EndEffects());
      }
   );
   private final float cloudLevel;
   private final boolean hasGround;
   private final DimensionSpecialEffects.SkyType skyType;
   private final boolean forceBrightLightmap;
   private final boolean constantAmbientLight;

   public DimensionSpecialEffects.SkyType skyType() {
      return this.skyType;
   }

   public abstract boolean isFoggyAt(int var1, int var2);

   public boolean forceBrightLightmap() {
      return this.forceBrightLightmap;
   }

   public boolean isSunriseOrSunset(float arg0_mdb6b9c1696fb205e) {
      return false;
   }

   public DimensionSpecialEffects(
      float arg0_m7ce0ddb4dadc5d43,
      boolean arg1_m7ce0ddb4dadc5d43,
      DimensionSpecialEffects.SkyType arg2_m7ce0ddb4dadc5d43,
      boolean arg3_m7ce0ddb4dadc5d43,
      boolean arg4_m7ce0ddb4dadc5d43
   ) {
      this.cloudLevel = arg0_m7ce0ddb4dadc5d43;
      this.hasGround = arg1_m7ce0ddb4dadc5d43;
      this.skyType = arg2_m7ce0ddb4dadc5d43;
      this.forceBrightLightmap = arg3_m7ce0ddb4dadc5d43;
      this.constantAmbientLight = arg4_m7ce0ddb4dadc5d43;
   }

   public int getSunriseOrSunsetColor(float arg0_m7c83fb5c13d40d54) {
      return 0;
   }

   public abstract Vec3 getBrightnessDependentFogColor(Vec3 var1, float var2);

   public boolean constantAmbientLight() {
      return this.constantAmbientLight;
   }

   public boolean hasGround() {
      return this.hasGround;
   }

   public float getCloudHeight() {
      return this.cloudLevel;
   }

   public static DimensionSpecialEffects forType(DimensionType arg0_mfee1ab80c3d95b66) {
      return EFFECTS.get(arg0_mfee1ab80c3d95b66.effectsLocation());
   }

   @OnlyIn(Dist.CLIENT)
   public static class EndEffects extends DimensionSpecialEffects {
      @Override
      public Vec3 getBrightnessDependentFogColor(Vec3 arg0_m1f346344e938782b, float arg1_m1f346344e938782b) {
         return arg0_m1f346344e938782b.scale(0.15F);
      }

      public EndEffects() {
         super(Float.NaN, false, DimensionSpecialEffects.SkyType.END, true, false);
      }

      @Override
      public boolean isFoggyAt(int arg0_m8a55569d36431df7, int arg1_m8a55569d36431df7) {
         return false;
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static class NetherEffects extends DimensionSpecialEffects {
      @Override
      public boolean isFoggyAt(int arg0_m8bf0d64493cd8225, int arg1_m8bf0d64493cd8225) {
         return true;
      }

      public NetherEffects() {
         super(Float.NaN, true, DimensionSpecialEffects.SkyType.NONE, false, true);
      }

      @Override
      public Vec3 getBrightnessDependentFogColor(Vec3 arg0_m0a5d8c311d839446, float arg1_m0a5d8c311d839446) {
         return arg0_m0a5d8c311d839446;
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static class OverworldEffects extends DimensionSpecialEffects {
      public static final int CLOUD_LEVEL = 192;
      private static final float SUNRISE_AND_SUNSET_TIMESPAN = 0.4F;

      @Override
      public int getSunriseOrSunsetColor(float arg0_mc8e7368bdbcf18ed) {
         float local2_1_mc8e7368bdbcf18ed = Mth.cos(arg0_mc8e7368bdbcf18ed * (float) (Math.PI * 2));
         float local3_2_mc8e7368bdbcf18ed = local2_1_mc8e7368bdbcf18ed / 0.4F * 0.5F + 0.5F;
         float local4_3_mc8e7368bdbcf18ed = Mth.square(1.0F - (1.0F - Mth.sin(local3_2_mc8e7368bdbcf18ed * (float) Math.PI)) * 0.99F);
         return ARGB.colorFromFloat(
            local4_3_mc8e7368bdbcf18ed, local3_2_mc8e7368bdbcf18ed * 0.3F + 0.7F, local3_2_mc8e7368bdbcf18ed * local3_2_mc8e7368bdbcf18ed * 0.7F + 0.2F, 0.2F
         );
      }

      @Override
      public boolean isFoggyAt(int arg0_m1d36ee89e5ecbba5, int arg1_m1d36ee89e5ecbba5) {
         return false;
      }

      public OverworldEffects() {
         super(192.0F, true, DimensionSpecialEffects.SkyType.OVERWORLD, false, false);
      }

      @Override
      public Vec3 getBrightnessDependentFogColor(Vec3 arg0_mec15e9fc50abdcaa, float arg1_mec15e9fc50abdcaa) {
         return arg0_mec15e9fc50abdcaa.multiply(
            arg1_mec15e9fc50abdcaa * 0.94F + 0.06F, arg1_mec15e9fc50abdcaa * 0.94F + 0.06F, arg1_mec15e9fc50abdcaa * 0.91F + 0.09F
         );
      }

      @Override
      public boolean isSunriseOrSunset(float arg0_md8a1293a9f332e9c) {
         float local2_1_md8a1293a9f332e9c = Mth.cos(arg0_md8a1293a9f332e9c * (float) (Math.PI * 2));
         return local2_1_md8a1293a9f332e9c >= -0.4F && local2_1_md8a1293a9f332e9c <= 0.4F;
      }
   }

   @OnlyIn(Dist.CLIENT)
   public enum SkyType {
      NONE,
      OVERWORLD,
      END;
   }
}
