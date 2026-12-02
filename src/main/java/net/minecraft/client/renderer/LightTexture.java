package net.minecraft.client.renderer;

import britva.client.module.impl.render.FullBright;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.Objects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Vector3f;
import com.mojang.blaze3d.pipeline.TextureTarget;
import sg.ShaderPackManager;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.BufferUploader;

@OnlyIn(Dist.CLIENT)
public class LightTexture implements AutoCloseable {
   public static final int FULL_BRIGHT = 15728880;
   public static final int FULL_SKY = 15728640;
   public static final int FULL_BLOCK = 240;
   private static final int TEXTURE_SIZE = 16;
   private final com.mojang.blaze3d.pipeline.TextureTarget target;
   private boolean updateLightTexture;
   private float blockLightRedFlicker;
   private final GameRenderer renderer;
   private final Minecraft minecraft;

   public LightTexture(GameRenderer arg0_m71560d70a56ee150, Minecraft arg1_m71560d70a56ee150) {
      this.renderer = arg0_m71560d70a56ee150;
      this.minecraft = arg1_m71560d70a56ee150;
      this.target = new com.mojang.blaze3d.pipeline.TextureTarget(16, 16, false);
      this.target.setFilterMode(9729);
      this.target.setClearColor(1.0F, 1.0F, 1.0F, 1.0F);
      this.target.clear();
   }

   public static int sky(int arg0_me06dff7831f33480) {
      return arg0_me06dff7831f33480 >>> 20 & 15;
   }

   private float calculateDarknessScale(LivingEntity arg0_md71c9eeebb1c2a5e, float arg1_md71c9eeebb1c2a5e, float arg2_md71c9eeebb1c2a5e) {
      float local4_1_md71c9eeebb1c2a5e = 0.45F * arg1_md71c9eeebb1c2a5e;
      return Math.max(0.0F, Mth.cos((arg0_md71c9eeebb1c2a5e.tickCount - arg2_md71c9eeebb1c2a5e) * (float) Math.PI * 0.025F) * local4_1_md71c9eeebb1c2a5e);
   }

   public static float getBrightness(float arg0_m9fd7f5280ae1fadd, int arg1_m9fd7f5280ae1fadd) {
      float local2_1_m9fd7f5280ae1fadd = arg1_m9fd7f5280ae1fadd / 15.0F;
      float local3_2_m9fd7f5280ae1fadd = local2_1_m9fd7f5280ae1fadd / (4.0F - 3.0F * local2_1_m9fd7f5280ae1fadd);
      return Mth.lerp(arg0_m9fd7f5280ae1fadd, local3_2_m9fd7f5280ae1fadd, 1.0F);
   }

   public void turnOnLightLayer() {
      RenderSystem.setShaderTexture(2, this.target.getColorTextureId());
   }

   public void turnOffLightLayer() {
      RenderSystem.setShaderTexture(2, 0);
   }

   public void updateLightTexture(float arg0_m9d30a3e76331e9f5) {
      if (this.updateLightTexture) {
         this.updateLightTexture = false;
         ProfilerFiller local2_1_m9d30a3e76331e9f5 = Profiler.get();
         local2_1_m9d30a3e76331e9f5.push("lightTex");
         ClientLevel local3_2_m9d30a3e76331e9f5 = this.minecraft.level;
         if (local3_2_m9d30a3e76331e9f5 != null) {
            float local4_3_m9d30a3e76331e9f5 = local3_2_m9d30a3e76331e9f5.getSkyDarken(1.0F);
            float local5_4_m9d30a3e76331e9f5;
            if (local3_2_m9d30a3e76331e9f5.getSkyFlashTime() > 0) {
               local5_4_m9d30a3e76331e9f5 = 1.0F;
            } else {
               local5_4_m9d30a3e76331e9f5 = local4_3_m9d30a3e76331e9f5 * 0.95F + 0.05F;
            }

            float local6_7_m9d30a3e76331e9f5 = this.minecraft.options.darknessEffectScale().get().floatValue();
            float local7_8_m9d30a3e76331e9f5 = this.getDarknessGamma(arg0_m9d30a3e76331e9f5) * local6_7_m9d30a3e76331e9f5;
            float local8_9_m9d30a3e76331e9f5 = this.calculateDarknessScale(this.minecraft.player, local7_8_m9d30a3e76331e9f5, arg0_m9d30a3e76331e9f5)
               * local6_7_m9d30a3e76331e9f5;
            sg.ShaderPackManager.setDarknessFactors(local7_8_m9d30a3e76331e9f5, local8_9_m9d30a3e76331e9f5);
            float local9_10_m9d30a3e76331e9f5 = this.minecraft.player.getWaterVision();
            float local10_11_m9d30a3e76331e9f5;
            if (this.minecraft.player.hasEffect(MobEffects.NIGHT_VISION)) {
               local10_11_m9d30a3e76331e9f5 = GameRenderer.getNightVisionScale(this.minecraft.player, arg0_m9d30a3e76331e9f5);
            } else if (local9_10_m9d30a3e76331e9f5 > 0.0F && this.minecraft.player.hasEffect(MobEffects.CONDUIT_POWER)) {
               local10_11_m9d30a3e76331e9f5 = local9_10_m9d30a3e76331e9f5;
            } else {
               local10_11_m9d30a3e76331e9f5 = 0.0F;
            }

            Vector3f local11_16_m9d30a3e76331e9f5 = new Vector3f(local4_3_m9d30a3e76331e9f5, local4_3_m9d30a3e76331e9f5, 1.0F)
               .lerp(new Vector3f(1.0F, 1.0F, 1.0F), 0.35F);
            float local12_17_m9d30a3e76331e9f5 = this.blockLightRedFlicker + 1.5F;
            float local13_18_m9d30a3e76331e9f5 = local3_2_m9d30a3e76331e9f5.dimensionType().ambientLight();
            boolean local14_19_m9d30a3e76331e9f5 = local3_2_m9d30a3e76331e9f5.effects().forceBrightLightmap();
            FullBright local15_20_m9d30a3e76331e9f5 = FullBright.INSTANCE.get();
            boolean local16_24_m9d30a3e76331e9f5 = local15_20_m9d30a3e76331e9f5.isEnabled()
               && (local15_20_m9d30a3e76331e9f5.mode.isSelected("Гамма") || local15_20_m9d30a3e76331e9f5.mode.isSelected("Автомат"));
            float local17_27_m9d30a3e76331e9f5 = local16_24_m9d30a3e76331e9f5
               ? (float)local15_20_m9d30a3e76331e9f5.getEffectiveGamma()
               : this.minecraft.options.gamma().get().floatValue();
            CompiledShaderProgram local18_28_m9d30a3e76331e9f5 = Objects.requireNonNull(
               RenderSystem.setShader(CoreShaders.LIGHTMAP), "Lightmap shader not loaded"
            );
            local18_28_m9d30a3e76331e9f5.safeGetUniform("AmbientLightFactor").set(local13_18_m9d30a3e76331e9f5);
            local18_28_m9d30a3e76331e9f5.safeGetUniform("SkyFactor").set(local5_4_m9d30a3e76331e9f5);
            local18_28_m9d30a3e76331e9f5.safeGetUniform("BlockFactor").set(local12_17_m9d30a3e76331e9f5);
            local18_28_m9d30a3e76331e9f5.safeGetUniform("UseBrightLightmap").set(local14_19_m9d30a3e76331e9f5 ? 1 : 0);
            local18_28_m9d30a3e76331e9f5.safeGetUniform("SkyLightColor").set(local11_16_m9d30a3e76331e9f5);
            local18_28_m9d30a3e76331e9f5.safeGetUniform("NightVisionFactor").set(local10_11_m9d30a3e76331e9f5);
            local18_28_m9d30a3e76331e9f5.safeGetUniform("DarknessScale").set(local8_9_m9d30a3e76331e9f5);
            local18_28_m9d30a3e76331e9f5.safeGetUniform("DarkenWorldFactor").set(this.renderer.getDarkenWorldAmount(arg0_m9d30a3e76331e9f5));
            local18_28_m9d30a3e76331e9f5.safeGetUniform("BrightnessFactor").set(Math.max(0.0F, local17_27_m9d30a3e76331e9f5 - local7_8_m9d30a3e76331e9f5));
            this.target.bindWrite(true);
            BufferBuilder local19_31_m9d30a3e76331e9f5 = RenderSystem.renderThreadTesselator().begin(VertexFormat.Mode.QUADS, com.mojang.blaze3d.vertex.DefaultVertexFormat.BLIT_SCREEN);
            local19_31_m9d30a3e76331e9f5.addVertex(0.0F, 0.0F, 0.0F);
            local19_31_m9d30a3e76331e9f5.addVertex(1.0F, 0.0F, 0.0F);
            local19_31_m9d30a3e76331e9f5.addVertex(1.0F, 1.0F, 0.0F);
            local19_31_m9d30a3e76331e9f5.addVertex(0.0F, 1.0F, 0.0F);
            com.mojang.blaze3d.vertex.BufferUploader.drawWithShader(local19_31_m9d30a3e76331e9f5.buildOrThrow());
            this.target.unbindWrite();
            local2_1_m9d30a3e76331e9f5.pop();
         }
      }
   }

   @Override
   public void close() {
      this.target.destroyBuffers();
   }

   public static float getBrightness(DimensionType arg0_med635c69aed49db4, int arg1_med635c69aed49db4) {
      return getBrightness(arg0_med635c69aed49db4.ambientLight(), arg1_med635c69aed49db4);
   }

   public int britvaTexture() {
      return this.target.getColorTextureId();
   }

   public static int block(int arg0_mc66709fa67f9a4ad) {
      return arg0_mc66709fa67f9a4ad >>> 4 & 15;
   }

   public static int pack(int arg0_m5b39428a4454092b, int arg1_m5b39428a4454092b) {
      return arg0_m5b39428a4454092b << 4 | arg1_m5b39428a4454092b << 20;
   }

   public void tick() {
      this.blockLightRedFlicker = this.blockLightRedFlicker + (float)((Math.random() - Math.random()) * Math.random() * Math.random() * 0.1);
      this.blockLightRedFlicker *= 0.9F;
      this.updateLightTexture = true;
   }

   public static int lightCoordsWithEmission(int arg0_m2dd2330dc339c3d4, int arg1_m2dd2330dc339c3d4) {
      if (arg1_m2dd2330dc339c3d4 == 0) {
         return arg0_m2dd2330dc339c3d4;
      }

      int local2_2_m2dd2330dc339c3d4 = Math.max(sky(arg0_m2dd2330dc339c3d4), arg1_m2dd2330dc339c3d4);
      int local3_3_m2dd2330dc339c3d4 = Math.max(block(arg0_m2dd2330dc339c3d4), arg1_m2dd2330dc339c3d4);
      return pack(local3_3_m2dd2330dc339c3d4, local2_2_m2dd2330dc339c3d4);
   }

   private float getDarknessGamma(float arg0_m142e1536b642e462) {
      MobEffectInstance local2_1_m142e1536b642e462 = this.minecraft.player.getEffect(MobEffects.DARKNESS);
      return local2_1_m142e1536b642e462 != null ? local2_1_m142e1536b642e462.getBlendFactor(this.minecraft.player, arg0_m142e1536b642e462) : 0.0F;
   }
}
