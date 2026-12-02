package net.minecraft.client.renderer;

import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ParticleStatus;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import sg.ShaderPackManager;

@OnlyIn(Dist.CLIENT)
public class WeatherEffectRenderer {
   private static final int RAIN_RADIUS = 10;
   private static final int RAIN_DIAMETER = 21;
   private static final ResourceLocation RAIN_LOCATION = ResourceLocation.withDefaultNamespace("textures/environment/rain.png");
   private static final ResourceLocation SNOW_LOCATION = ResourceLocation.withDefaultNamespace("textures/environment/snow.png");
   private static final int RAIN_TABLE_SIZE = 32;
   private static final int HALF_RAIN_TABLE_SIZE = 16;
   private int rainSoundTime;
   private final float[] columnSizeX = new float[1024];
   private final float[] columnSizeZ = new float[1024];

   private void collectColumnInstances(
      Level arg0_mcc551fa748978f09,
      int arg1_mcc551fa748978f09,
      float arg2_mcc551fa748978f09,
      Vec3 arg3_mcc551fa748978f09,
      int arg4_mcc551fa748978f09,
      List<WeatherEffectRenderer.ColumnInstance> arg5_mcc551fa748978f09,
      List<WeatherEffectRenderer.ColumnInstance> arg6_mcc551fa748978f09
   ) {
      int local8_1_mcc551fa748978f09 = Mth.floor(arg3_mcc551fa748978f09.x);
      int local9_2_mcc551fa748978f09 = Mth.floor(arg3_mcc551fa748978f09.y);
      int local10_3_mcc551fa748978f09 = Mth.floor(arg3_mcc551fa748978f09.z);
      BlockPos.MutableBlockPos local11_4_mcc551fa748978f09 = new BlockPos.MutableBlockPos();
      RandomSource local12_5_mcc551fa748978f09 = RandomSource.create();

      for (int local13_6_mcc551fa748978f09 = local10_3_mcc551fa748978f09 - arg4_mcc551fa748978f09;
         local13_6_mcc551fa748978f09 <= local10_3_mcc551fa748978f09 + arg4_mcc551fa748978f09;
         local13_6_mcc551fa748978f09++
      ) {
         for (int local14_7_mcc551fa748978f09 = local8_1_mcc551fa748978f09 - arg4_mcc551fa748978f09;
            local14_7_mcc551fa748978f09 <= local8_1_mcc551fa748978f09 + arg4_mcc551fa748978f09;
            local14_7_mcc551fa748978f09++
         ) {
            int local15_8_mcc551fa748978f09 = arg0_mcc551fa748978f09.getHeight(
               Heightmap.Types.MOTION_BLOCKING, local14_7_mcc551fa748978f09, local13_6_mcc551fa748978f09
            );
            int local16_9_mcc551fa748978f09 = Math.max(local9_2_mcc551fa748978f09 - arg4_mcc551fa748978f09, local15_8_mcc551fa748978f09);
            int local17_10_mcc551fa748978f09 = Math.max(local9_2_mcc551fa748978f09 + arg4_mcc551fa748978f09, local15_8_mcc551fa748978f09);
            if (local17_10_mcc551fa748978f09 - local16_9_mcc551fa748978f09 != 0) {
               Biome.Precipitation local18_11_mcc551fa748978f09 = this.getPrecipitationAt(
                  arg0_mcc551fa748978f09, local11_4_mcc551fa748978f09.set(local14_7_mcc551fa748978f09, local9_2_mcc551fa748978f09, local13_6_mcc551fa748978f09)
               );
               if (local18_11_mcc551fa748978f09 != Biome.Precipitation.NONE) {
                  int local19_12_mcc551fa748978f09 = local14_7_mcc551fa748978f09 * local14_7_mcc551fa748978f09 * 3121 + local14_7_mcc551fa748978f09 * 45238971
                     ^ local13_6_mcc551fa748978f09 * local13_6_mcc551fa748978f09 * 418711 + local13_6_mcc551fa748978f09 * 13761;
                  local12_5_mcc551fa748978f09.setSeed(local19_12_mcc551fa748978f09);
                  int local20_13_mcc551fa748978f09 = Math.max(local9_2_mcc551fa748978f09, local15_8_mcc551fa748978f09);
                  int local21_14_mcc551fa748978f09 = LevelRenderer.getLightColor(
                     arg0_mcc551fa748978f09,
                     local11_4_mcc551fa748978f09.set(local14_7_mcc551fa748978f09, local20_13_mcc551fa748978f09, local13_6_mcc551fa748978f09)
                  );
                  if (local18_11_mcc551fa748978f09 == Biome.Precipitation.RAIN) {
                     arg5_mcc551fa748978f09.add(
                        this.createRainColumnInstance(
                           local12_5_mcc551fa748978f09,
                           arg1_mcc551fa748978f09,
                           local14_7_mcc551fa748978f09,
                           local16_9_mcc551fa748978f09,
                           local17_10_mcc551fa748978f09,
                           local13_6_mcc551fa748978f09,
                           local21_14_mcc551fa748978f09,
                           arg2_mcc551fa748978f09
                        )
                     );
                  } else if (local18_11_mcc551fa748978f09 == Biome.Precipitation.SNOW) {
                     arg6_mcc551fa748978f09.add(
                        this.createSnowColumnInstance(
                           local12_5_mcc551fa748978f09,
                           arg1_mcc551fa748978f09,
                           local14_7_mcc551fa748978f09,
                           local16_9_mcc551fa748978f09,
                           local17_10_mcc551fa748978f09,
                           local13_6_mcc551fa748978f09,
                           local21_14_mcc551fa748978f09,
                           arg2_mcc551fa748978f09
                        )
                     );
                  }
               }
            }
         }
      }
   }

   private WeatherEffectRenderer.ColumnInstance createRainColumnInstance(
      RandomSource arg0_m01d88011efaee6c9,
      int arg1_m01d88011efaee6c9,
      int arg2_m01d88011efaee6c9,
      int arg3_m01d88011efaee6c9,
      int arg4_m01d88011efaee6c9,
      int arg5_m01d88011efaee6c9,
      int arg6_m01d88011efaee6c9,
      float arg7_m01d88011efaee6c9
   ) {
      int local9_1_m01d88011efaee6c9 = arg1_m01d88011efaee6c9 & 131071;
      int local10_2_m01d88011efaee6c9 = arg2_m01d88011efaee6c9 * arg2_m01d88011efaee6c9 * 3121
            + arg2_m01d88011efaee6c9 * 45238971
            + arg5_m01d88011efaee6c9 * arg5_m01d88011efaee6c9 * 418711
            + arg5_m01d88011efaee6c9 * 13761
         & 0xFF;
      float local11_3_m01d88011efaee6c9 = 3.0F + arg0_m01d88011efaee6c9.nextFloat();
      float local12_4_m01d88011efaee6c9 = -(local9_1_m01d88011efaee6c9 + local10_2_m01d88011efaee6c9 + arg7_m01d88011efaee6c9)
         / 32.0F
         * local11_3_m01d88011efaee6c9;
      float local13_5_m01d88011efaee6c9 = local12_4_m01d88011efaee6c9 % 32.0F;
      return new WeatherEffectRenderer.ColumnInstance(
         arg2_m01d88011efaee6c9,
         arg5_m01d88011efaee6c9,
         arg3_m01d88011efaee6c9,
         arg4_m01d88011efaee6c9,
         0.0F,
         local13_5_m01d88011efaee6c9,
         arg6_m01d88011efaee6c9
      );
   }

   private void render(
      MultiBufferSource arg0_m900f7d05dc226fd4,
      Vec3 arg1_m900f7d05dc226fd4,
      int arg2_m900f7d05dc226fd4,
      float arg3_m900f7d05dc226fd4,
      List<WeatherEffectRenderer.ColumnInstance> arg4_m900f7d05dc226fd4,
      List<WeatherEffectRenderer.ColumnInstance> arg5_m900f7d05dc226fd4
   ) {
      if (!arg4_m900f7d05dc226fd4.isEmpty()) {
         RenderType local7_1_m900f7d05dc226fd4 = RenderType.weather(RAIN_LOCATION, sg.ShaderPackManager.usesShaderTransparency());
         this.renderInstances(
            arg0_m900f7d05dc226fd4.getBuffer(local7_1_m900f7d05dc226fd4),
            arg4_m900f7d05dc226fd4,
            arg1_m900f7d05dc226fd4,
            1.0F,
            arg2_m900f7d05dc226fd4,
            arg3_m900f7d05dc226fd4
         );
      }

      if (!arg5_m900f7d05dc226fd4.isEmpty()) {
         RenderType local7_3_m900f7d05dc226fd4 = RenderType.weather(SNOW_LOCATION, sg.ShaderPackManager.usesShaderTransparency());
         this.renderInstances(
            arg0_m900f7d05dc226fd4.getBuffer(local7_3_m900f7d05dc226fd4),
            arg5_m900f7d05dc226fd4,
            arg1_m900f7d05dc226fd4,
            0.8F,
            arg2_m900f7d05dc226fd4,
            arg3_m900f7d05dc226fd4
         );
      }
   }

   public void render(
      Level arg0_md9c75741dc4d5144,
      MultiBufferSource arg1_md9c75741dc4d5144,
      int arg2_md9c75741dc4d5144,
      float arg3_md9c75741dc4d5144,
      Vec3 arg4_md9c75741dc4d5144
   ) {
      float local6_1_md9c75741dc4d5144 = arg0_md9c75741dc4d5144.getRainLevel(arg3_md9c75741dc4d5144);
      if (!(local6_1_md9c75741dc4d5144 <= 0.0F)) {
         int local7_4_md9c75741dc4d5144 = Minecraft.useFancyGraphics() ? 10 : 5;
         List<WeatherEffectRenderer.ColumnInstance> local8_5_md9c75741dc4d5144 = new ArrayList<>();
         List<WeatherEffectRenderer.ColumnInstance> local9_6_md9c75741dc4d5144 = new ArrayList<>();
         this.collectColumnInstances(
            arg0_md9c75741dc4d5144,
            arg2_md9c75741dc4d5144,
            arg3_md9c75741dc4d5144,
            arg4_md9c75741dc4d5144,
            local7_4_md9c75741dc4d5144,
            local8_5_md9c75741dc4d5144,
            local9_6_md9c75741dc4d5144
         );
         if (!local8_5_md9c75741dc4d5144.isEmpty() || !local9_6_md9c75741dc4d5144.isEmpty()) {
            this.render(
               arg1_md9c75741dc4d5144,
               arg4_md9c75741dc4d5144,
               local7_4_md9c75741dc4d5144,
               local6_1_md9c75741dc4d5144,
               local8_5_md9c75741dc4d5144,
               local9_6_md9c75741dc4d5144
            );
         }
      }
   }

   public void tickRainParticles(
      ClientLevel arg0_mfed9afc7ec1d6331, Camera arg1_mfed9afc7ec1d6331, int arg2_mfed9afc7ec1d6331, ParticleStatus arg3_mfed9afc7ec1d6331
   ) {
      float local5_3_mfed9afc7ec1d6331 = arg0_mfed9afc7ec1d6331.getRainLevel(1.0F) / (Minecraft.useFancyGraphics() ? 1.0F : 2.0F);
      if (!(local5_3_mfed9afc7ec1d6331 <= 0.0F)) {
         RandomSource local6_4_mfed9afc7ec1d6331 = RandomSource.create(arg2_mfed9afc7ec1d6331 * 312987231L);
         BlockPos local7_5_mfed9afc7ec1d6331 = BlockPos.containing(arg1_mfed9afc7ec1d6331.getPosition());
         BlockPos local8_6_mfed9afc7ec1d6331 = null;
         int local9_9_mfed9afc7ec1d6331 = (int)(100.0F * local5_3_mfed9afc7ec1d6331 * local5_3_mfed9afc7ec1d6331)
            / (arg3_mfed9afc7ec1d6331 == ParticleStatus.DECREASED ? 2 : 1);

         for (int local10_10_mfed9afc7ec1d6331 = 0; local10_10_mfed9afc7ec1d6331 < local9_9_mfed9afc7ec1d6331; local10_10_mfed9afc7ec1d6331++) {
            int local11_11_mfed9afc7ec1d6331 = local6_4_mfed9afc7ec1d6331.nextInt(21) - 10;
            int local12_12_mfed9afc7ec1d6331 = local6_4_mfed9afc7ec1d6331.nextInt(21) - 10;
            BlockPos local13_13_mfed9afc7ec1d6331 = arg0_mfed9afc7ec1d6331.getHeightmapPos(
               Heightmap.Types.MOTION_BLOCKING, local7_5_mfed9afc7ec1d6331.offset(local11_11_mfed9afc7ec1d6331, 0, local12_12_mfed9afc7ec1d6331)
            );
            if (local13_13_mfed9afc7ec1d6331.getY() > arg0_mfed9afc7ec1d6331.getMinY()
               && local13_13_mfed9afc7ec1d6331.getY() <= local7_5_mfed9afc7ec1d6331.getY() + 10
               && local13_13_mfed9afc7ec1d6331.getY() >= local7_5_mfed9afc7ec1d6331.getY() - 10
               && this.getPrecipitationAt(arg0_mfed9afc7ec1d6331, local13_13_mfed9afc7ec1d6331) == Biome.Precipitation.RAIN) {
               local8_6_mfed9afc7ec1d6331 = local13_13_mfed9afc7ec1d6331.below();
               if (arg3_mfed9afc7ec1d6331 == ParticleStatus.MINIMAL) {
                  break;
               }

               double local14_15_mfed9afc7ec1d6331 = local6_4_mfed9afc7ec1d6331.nextDouble();
               double local16_16_mfed9afc7ec1d6331 = local6_4_mfed9afc7ec1d6331.nextDouble();
               BlockState local18_17_mfed9afc7ec1d6331 = arg0_mfed9afc7ec1d6331.getBlockState(local8_6_mfed9afc7ec1d6331);
               FluidState local19_18_mfed9afc7ec1d6331 = arg0_mfed9afc7ec1d6331.getFluidState(local8_6_mfed9afc7ec1d6331);
               VoxelShape local20_19_mfed9afc7ec1d6331 = local18_17_mfed9afc7ec1d6331.getCollisionShape(arg0_mfed9afc7ec1d6331, local8_6_mfed9afc7ec1d6331);
               double local21_20_mfed9afc7ec1d6331 = local20_19_mfed9afc7ec1d6331.max(
                  Direction.Axis.Y, local14_15_mfed9afc7ec1d6331, local16_16_mfed9afc7ec1d6331
               );
               double local23_21_mfed9afc7ec1d6331 = local19_18_mfed9afc7ec1d6331.getHeight(arg0_mfed9afc7ec1d6331, local8_6_mfed9afc7ec1d6331);
               double local25_22_mfed9afc7ec1d6331 = Math.max(local21_20_mfed9afc7ec1d6331, local23_21_mfed9afc7ec1d6331);
               ParticleOptions local27_25_mfed9afc7ec1d6331 = !local19_18_mfed9afc7ec1d6331.is(FluidTags.LAVA)
                     && !local18_17_mfed9afc7ec1d6331.is(Blocks.MAGMA_BLOCK)
                     && !CampfireBlock.isLitCampfire(local18_17_mfed9afc7ec1d6331)
                  ? ParticleTypes.RAIN
                  : ParticleTypes.SMOKE;
               arg0_mfed9afc7ec1d6331.addParticle(
                  local27_25_mfed9afc7ec1d6331,
                  local8_6_mfed9afc7ec1d6331.getX() + local14_15_mfed9afc7ec1d6331,
                  local8_6_mfed9afc7ec1d6331.getY() + local25_22_mfed9afc7ec1d6331,
                  local8_6_mfed9afc7ec1d6331.getZ() + local16_16_mfed9afc7ec1d6331,
                  0.0,
                  0.0,
                  0.0
               );
            }
         }

         if (local8_6_mfed9afc7ec1d6331 != null && local6_4_mfed9afc7ec1d6331.nextInt(3) < this.rainSoundTime++) {
            this.rainSoundTime = 0;
            if (local8_6_mfed9afc7ec1d6331.getY() > local7_5_mfed9afc7ec1d6331.getY() + 1
               && arg0_mfed9afc7ec1d6331.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, local7_5_mfed9afc7ec1d6331).getY()
                  > Mth.floor(local7_5_mfed9afc7ec1d6331.getY())) {
               arg0_mfed9afc7ec1d6331.playLocalSound(local8_6_mfed9afc7ec1d6331, SoundEvents.WEATHER_RAIN_ABOVE, SoundSource.WEATHER, 0.1F, 0.5F, false);
            } else {
               arg0_mfed9afc7ec1d6331.playLocalSound(local8_6_mfed9afc7ec1d6331, SoundEvents.WEATHER_RAIN, SoundSource.WEATHER, 0.2F, 1.0F, false);
            }
         }
      }
   }

   private WeatherEffectRenderer.ColumnInstance createSnowColumnInstance(
      RandomSource arg0_m31e57b8d909c34f2,
      int arg1_m31e57b8d909c34f2,
      int arg2_m31e57b8d909c34f2,
      int arg3_m31e57b8d909c34f2,
      int arg4_m31e57b8d909c34f2,
      int arg5_m31e57b8d909c34f2,
      int arg6_m31e57b8d909c34f2,
      float arg7_m31e57b8d909c34f2
   ) {
      float local9_1_m31e57b8d909c34f2 = arg1_m31e57b8d909c34f2 + arg7_m31e57b8d909c34f2;
      float local10_2_m31e57b8d909c34f2 = (float)(
         arg0_m31e57b8d909c34f2.nextDouble() + local9_1_m31e57b8d909c34f2 * 0.01F * (float)arg0_m31e57b8d909c34f2.nextGaussian()
      );
      float local11_3_m31e57b8d909c34f2 = (float)(
         arg0_m31e57b8d909c34f2.nextDouble() + local9_1_m31e57b8d909c34f2 * (float)arg0_m31e57b8d909c34f2.nextGaussian() * 0.001F
      );
      float local12_4_m31e57b8d909c34f2 = -((arg1_m31e57b8d909c34f2 & 511) + arg7_m31e57b8d909c34f2) / 512.0F;
      int local13_5_m31e57b8d909c34f2 = LightTexture.pack(
         (LightTexture.block(arg6_m31e57b8d909c34f2) * 3 + 15) / 4, (LightTexture.sky(arg6_m31e57b8d909c34f2) * 3 + 15) / 4
      );
      return new WeatherEffectRenderer.ColumnInstance(
         arg2_m31e57b8d909c34f2,
         arg5_m31e57b8d909c34f2,
         arg3_m31e57b8d909c34f2,
         arg4_m31e57b8d909c34f2,
         local10_2_m31e57b8d909c34f2,
         local12_4_m31e57b8d909c34f2 + local11_3_m31e57b8d909c34f2,
         local13_5_m31e57b8d909c34f2
      );
   }

   public WeatherEffectRenderer() {
      for (int local1_1_mc7e718f25dd907bd = 0; local1_1_mc7e718f25dd907bd < 32; local1_1_mc7e718f25dd907bd++) {
         for (int local2_2_mc7e718f25dd907bd = 0; local2_2_mc7e718f25dd907bd < 32; local2_2_mc7e718f25dd907bd++) {
            float local3_3_mc7e718f25dd907bd = local2_2_mc7e718f25dd907bd - 16;
            float local4_4_mc7e718f25dd907bd = local1_1_mc7e718f25dd907bd - 16;
            float local5_5_mc7e718f25dd907bd = Mth.length(local3_3_mc7e718f25dd907bd, local4_4_mc7e718f25dd907bd);
            this.columnSizeX[local1_1_mc7e718f25dd907bd * 32 + local2_2_mc7e718f25dd907bd] = -local4_4_mc7e718f25dd907bd / local5_5_mc7e718f25dd907bd;
            this.columnSizeZ[local1_1_mc7e718f25dd907bd * 32 + local2_2_mc7e718f25dd907bd] = local3_3_mc7e718f25dd907bd / local5_5_mc7e718f25dd907bd;
         }
      }
   }

   private void renderInstances(
      VertexConsumer arg0_ma0d6a8d8fe4f510a,
      List<WeatherEffectRenderer.ColumnInstance> arg1_ma0d6a8d8fe4f510a,
      Vec3 arg2_ma0d6a8d8fe4f510a,
      float arg3_ma0d6a8d8fe4f510a,
      int arg4_ma0d6a8d8fe4f510a,
      float arg5_ma0d6a8d8fe4f510a
   ) {
      for (WeatherEffectRenderer.ColumnInstance local8_2_ma0d6a8d8fe4f510a : arg1_ma0d6a8d8fe4f510a) {
         float local9_3_ma0d6a8d8fe4f510a = (float)(local8_2_ma0d6a8d8fe4f510a.x + 0.5 - arg2_ma0d6a8d8fe4f510a.x);
         float local10_4_ma0d6a8d8fe4f510a = (float)(local8_2_ma0d6a8d8fe4f510a.z + 0.5 - arg2_ma0d6a8d8fe4f510a.z);
         float local11_5_ma0d6a8d8fe4f510a = (float)Mth.lengthSquared(local9_3_ma0d6a8d8fe4f510a, local10_4_ma0d6a8d8fe4f510a);
         float local12_6_ma0d6a8d8fe4f510a = Mth.lerp(
               local11_5_ma0d6a8d8fe4f510a / (arg4_ma0d6a8d8fe4f510a * arg4_ma0d6a8d8fe4f510a), arg3_ma0d6a8d8fe4f510a, 0.5F
            )
            * arg5_ma0d6a8d8fe4f510a;
         int local13_7_ma0d6a8d8fe4f510a = ARGB.white(local12_6_ma0d6a8d8fe4f510a);
         int local14_8_ma0d6a8d8fe4f510a = (local8_2_ma0d6a8d8fe4f510a.z - Mth.floor(arg2_ma0d6a8d8fe4f510a.z) + 16) * 32
            + local8_2_ma0d6a8d8fe4f510a.x
            - Mth.floor(arg2_ma0d6a8d8fe4f510a.x)
            + 16;
         float local15_9_ma0d6a8d8fe4f510a = this.columnSizeX[local14_8_ma0d6a8d8fe4f510a] / 2.0F;
         float local16_10_ma0d6a8d8fe4f510a = this.columnSizeZ[local14_8_ma0d6a8d8fe4f510a] / 2.0F;
         float local17_11_ma0d6a8d8fe4f510a = local9_3_ma0d6a8d8fe4f510a - local15_9_ma0d6a8d8fe4f510a;
         float local18_12_ma0d6a8d8fe4f510a = local9_3_ma0d6a8d8fe4f510a + local15_9_ma0d6a8d8fe4f510a;
         float local19_13_ma0d6a8d8fe4f510a = (float)(local8_2_ma0d6a8d8fe4f510a.topY - arg2_ma0d6a8d8fe4f510a.y);
         float local20_14_ma0d6a8d8fe4f510a = (float)(local8_2_ma0d6a8d8fe4f510a.bottomY - arg2_ma0d6a8d8fe4f510a.y);
         float local21_15_ma0d6a8d8fe4f510a = local10_4_ma0d6a8d8fe4f510a - local16_10_ma0d6a8d8fe4f510a;
         float local22_16_ma0d6a8d8fe4f510a = local10_4_ma0d6a8d8fe4f510a + local16_10_ma0d6a8d8fe4f510a;
         float local23_17_ma0d6a8d8fe4f510a = local8_2_ma0d6a8d8fe4f510a.uOffset + 0.0F;
         float local24_18_ma0d6a8d8fe4f510a = local8_2_ma0d6a8d8fe4f510a.uOffset + 1.0F;
         float local25_19_ma0d6a8d8fe4f510a = local8_2_ma0d6a8d8fe4f510a.bottomY * 0.25F + local8_2_ma0d6a8d8fe4f510a.vOffset;
         float local26_20_ma0d6a8d8fe4f510a = local8_2_ma0d6a8d8fe4f510a.topY * 0.25F + local8_2_ma0d6a8d8fe4f510a.vOffset;
         arg0_ma0d6a8d8fe4f510a.addVertex(local17_11_ma0d6a8d8fe4f510a, local19_13_ma0d6a8d8fe4f510a, local21_15_ma0d6a8d8fe4f510a)
            .setUv(local23_17_ma0d6a8d8fe4f510a, local25_19_ma0d6a8d8fe4f510a)
            .setColor(local13_7_ma0d6a8d8fe4f510a)
            .setLight(local8_2_ma0d6a8d8fe4f510a.lightCoords);
         arg0_ma0d6a8d8fe4f510a.addVertex(local18_12_ma0d6a8d8fe4f510a, local19_13_ma0d6a8d8fe4f510a, local22_16_ma0d6a8d8fe4f510a)
            .setUv(local24_18_ma0d6a8d8fe4f510a, local25_19_ma0d6a8d8fe4f510a)
            .setColor(local13_7_ma0d6a8d8fe4f510a)
            .setLight(local8_2_ma0d6a8d8fe4f510a.lightCoords);
         arg0_ma0d6a8d8fe4f510a.addVertex(local18_12_ma0d6a8d8fe4f510a, local20_14_ma0d6a8d8fe4f510a, local22_16_ma0d6a8d8fe4f510a)
            .setUv(local24_18_ma0d6a8d8fe4f510a, local26_20_ma0d6a8d8fe4f510a)
            .setColor(local13_7_ma0d6a8d8fe4f510a)
            .setLight(local8_2_ma0d6a8d8fe4f510a.lightCoords);
         arg0_ma0d6a8d8fe4f510a.addVertex(local17_11_ma0d6a8d8fe4f510a, local20_14_ma0d6a8d8fe4f510a, local21_15_ma0d6a8d8fe4f510a)
            .setUv(local23_17_ma0d6a8d8fe4f510a, local26_20_ma0d6a8d8fe4f510a)
            .setColor(local13_7_ma0d6a8d8fe4f510a)
            .setLight(local8_2_ma0d6a8d8fe4f510a.lightCoords);
      }
   }

   private Biome.Precipitation getPrecipitationAt(Level arg0_m0bdaa6d51318d714, BlockPos arg1_m0bdaa6d51318d714) {
      if (!arg0_m0bdaa6d51318d714.getChunkSource()
         .hasChunk(SectionPos.blockToSectionCoord(arg1_m0bdaa6d51318d714.getX()), SectionPos.blockToSectionCoord(arg1_m0bdaa6d51318d714.getZ()))) {
         return Biome.Precipitation.NONE;
      }

      Biome local3_2_m0bdaa6d51318d714 = arg0_m0bdaa6d51318d714.getBiome(arg1_m0bdaa6d51318d714).value();
      return local3_2_m0bdaa6d51318d714.getPrecipitationAt(arg1_m0bdaa6d51318d714, arg0_m0bdaa6d51318d714.getSeaLevel());
   }

   @OnlyIn(Dist.CLIENT)
   record ColumnInstance(int x, int z, int bottomY, int topY, float uOffset, float vOffset, int lightCoords) {
   }
}
