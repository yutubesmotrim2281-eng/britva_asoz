package net.minecraft.client.renderer;

import com.google.common.collect.ImmutableList;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.function.Supplier;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.TriState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;

@OnlyIn(Dist.CLIENT)
public abstract class RenderStateShard {
   public static final double MAX_ENCHANTMENT_GLINT_SPEED_MILLIS = 8.0;
   protected final String name;
   private final Runnable setupState;
   private final Runnable clearState;
   private static RenderTarget outputTarget;
   protected static final RenderStateShard.TransparencyStateShard NO_TRANSPARENCY = new RenderStateShard.TransparencyStateShard(
      "no_transparency", () -> RenderSystem.disableBlend(), () -> {}
   );
   protected static final RenderStateShard.TransparencyStateShard ADDITIVE_TRANSPARENCY = new RenderStateShard.TransparencyStateShard(
      "additive_transparency", () -> {
         RenderSystem.enableBlend();
         RenderSystem.blendFunc(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE);
      }, () -> {
         RenderSystem.disableBlend();
         RenderSystem.defaultBlendFunc();
      }
   );
   protected static final RenderStateShard.TransparencyStateShard LIGHTNING_TRANSPARENCY = new RenderStateShard.TransparencyStateShard(
      "lightning_transparency", () -> {
         RenderSystem.enableBlend();
         RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
      }, () -> {
         RenderSystem.disableBlend();
         RenderSystem.defaultBlendFunc();
      }
   );
   protected static final RenderStateShard.TransparencyStateShard GLINT_TRANSPARENCY = new RenderStateShard.TransparencyStateShard(
      "glint_transparency",
      () -> {
         RenderSystem.enableBlend();
         RenderSystem.blendFuncSeparate(
            GlStateManager.SourceFactor.SRC_COLOR, GlStateManager.DestFactor.ONE, GlStateManager.SourceFactor.ZERO, GlStateManager.DestFactor.ONE
         );
      },
      () -> {
         RenderSystem.disableBlend();
         RenderSystem.defaultBlendFunc();
      }
   );
   protected static final RenderStateShard.TransparencyStateShard CRUMBLING_TRANSPARENCY = new RenderStateShard.TransparencyStateShard(
      "crumbling_transparency",
      () -> {
         RenderSystem.enableBlend();
         RenderSystem.blendFuncSeparate(
            GlStateManager.SourceFactor.DST_COLOR, GlStateManager.DestFactor.SRC_COLOR, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO
         );
      },
      () -> {
         RenderSystem.disableBlend();
         RenderSystem.defaultBlendFunc();
      }
   );
   protected static final RenderStateShard.TransparencyStateShard OVERLAY_TRANSPARENCY = new RenderStateShard.TransparencyStateShard(
      "overlay_transparency",
      () -> {
         RenderSystem.enableBlend();
         RenderSystem.blendFuncSeparate(
            GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO
         );
      },
      () -> {
         RenderSystem.disableBlend();
         RenderSystem.defaultBlendFunc();
      }
   );
   public static final RenderStateShard.TransparencyStateShard TRANSLUCENT_TRANSPARENCY = new RenderStateShard.TransparencyStateShard(
      "translucent_transparency",
      () -> {
         RenderSystem.enableBlend();
         RenderSystem.blendFuncSeparate(
            GlStateManager.SourceFactor.SRC_ALPHA,
            GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
            GlStateManager.SourceFactor.ONE,
            GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA
         );
      },
      () -> {
         RenderSystem.disableBlend();
         RenderSystem.defaultBlendFunc();
      }
   );
   protected static final RenderStateShard.TransparencyStateShard VIGNETTE_TRANSPARENCY = new RenderStateShard.TransparencyStateShard(
      "vignette_transparency", () -> {
         RenderSystem.enableBlend();
         RenderSystem.blendFunc(GlStateManager.SourceFactor.ZERO, GlStateManager.DestFactor.ONE_MINUS_SRC_COLOR);
      }, () -> {
         RenderSystem.disableBlend();
         RenderSystem.defaultBlendFunc();
      }
   );
   protected static final RenderStateShard.TransparencyStateShard CROSSHAIR_TRANSPARENCY = new RenderStateShard.TransparencyStateShard(
      "crosshair_transparency",
      () -> {
         RenderSystem.enableBlend();
         RenderSystem.blendFuncSeparate(
            GlStateManager.SourceFactor.ONE_MINUS_DST_COLOR,
            GlStateManager.DestFactor.ONE_MINUS_SRC_COLOR,
            GlStateManager.SourceFactor.ONE,
            GlStateManager.DestFactor.ZERO
         );
      },
      () -> {
         RenderSystem.disableBlend();
         RenderSystem.defaultBlendFunc();
      }
   );
   protected static final RenderStateShard.TransparencyStateShard MOJANG_LOGO_TRANSPARENCY = new RenderStateShard.TransparencyStateShard(
      "mojang_logo_transparency", () -> {
         RenderSystem.enableBlend();
         RenderSystem.blendFunc(770, 1);
      }, () -> {
         RenderSystem.disableBlend();
         RenderSystem.defaultBlendFunc();
      }
   );
   protected static final RenderStateShard.TransparencyStateShard NAUSEA_OVERLAY_TRANSPARENCY = new RenderStateShard.TransparencyStateShard(
      "nausea_overlay_transparency",
      () -> {
         RenderSystem.enableBlend();
         RenderSystem.blendFuncSeparate(
            GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE
         );
      },
      () -> {
         RenderSystem.disableBlend();
         RenderSystem.defaultBlendFunc();
      }
   );
   protected static final RenderStateShard.ShaderStateShard NO_SHADER = new RenderStateShard.ShaderStateShard();
   protected static final RenderStateShard.ShaderStateShard POSITION_COLOR_LIGHTMAP_SHADER = new RenderStateShard.ShaderStateShard(
      CoreShaders.POSITION_COLOR_LIGHTMAP
   );
   protected static final RenderStateShard.ShaderStateShard POSITION_SHADER = new RenderStateShard.ShaderStateShard(CoreShaders.POSITION);
   protected static final RenderStateShard.ShaderStateShard POSITION_TEX_SHADER = new RenderStateShard.ShaderStateShard(CoreShaders.POSITION_TEX);
   protected static final RenderStateShard.ShaderStateShard POSITION_COLOR_TEX_LIGHTMAP_SHADER = new RenderStateShard.ShaderStateShard(
      CoreShaders.POSITION_COLOR_TEX_LIGHTMAP
   );
   protected static final RenderStateShard.ShaderStateShard POSITION_COLOR_SHADER = new RenderStateShard.ShaderStateShard(CoreShaders.POSITION_COLOR);
   protected static final RenderStateShard.ShaderStateShard POSITION_TEXTURE_COLOR_SHADER = new RenderStateShard.ShaderStateShard(
      CoreShaders.POSITION_TEX_COLOR
   );
   protected static final RenderStateShard.ShaderStateShard PARTICLE_SHADER = new RenderStateShard.ShaderStateShard(CoreShaders.PARTICLE);
   protected static final RenderStateShard.ShaderStateShard RENDERTYPE_SOLID_SHADER = new RenderStateShard.ShaderStateShard(CoreShaders.RENDERTYPE_SOLID);
   protected static final RenderStateShard.ShaderStateShard RENDERTYPE_CUTOUT_MIPPED_SHADER = new RenderStateShard.ShaderStateShard(
      CoreShaders.RENDERTYPE_CUTOUT_MIPPED
   );
   protected static final RenderStateShard.ShaderStateShard RENDERTYPE_CUTOUT_SHADER = new RenderStateShard.ShaderStateShard(CoreShaders.RENDERTYPE_CUTOUT);
   protected static final RenderStateShard.ShaderStateShard RENDERTYPE_TRANSLUCENT_SHADER = new RenderStateShard.ShaderStateShard(
      CoreShaders.RENDERTYPE_TRANSLUCENT
   );
   protected static final RenderStateShard.ShaderStateShard RENDERTYPE_TRANSLUCENT_MOVING_BLOCK_SHADER = new RenderStateShard.ShaderStateShard(
      CoreShaders.RENDERTYPE_TRANSLUCENT_MOVING_BLOCK
   );
   protected static final RenderStateShard.ShaderStateShard RENDERTYPE_ARMOR_CUTOUT_NO_CULL_SHADER = new RenderStateShard.ShaderStateShard(
      CoreShaders.RENDERTYPE_ARMOR_CUTOUT_NO_CULL
   );
   protected static final RenderStateShard.ShaderStateShard RENDERTYPE_ARMOR_TRANSLUCENT_SHADER = new RenderStateShard.ShaderStateShard(
      CoreShaders.RENDERTYPE_ARMOR_TRANSLUCENT
   );
   protected static final RenderStateShard.ShaderStateShard RENDERTYPE_ENTITY_SOLID_SHADER = new RenderStateShard.ShaderStateShard(
      CoreShaders.RENDERTYPE_ENTITY_SOLID
   );
   protected static final RenderStateShard.ShaderStateShard RENDERTYPE_ENTITY_CUTOUT_SHADER = new RenderStateShard.ShaderStateShard(
      CoreShaders.RENDERTYPE_ENTITY_CUTOUT
   );
   protected static final RenderStateShard.ShaderStateShard RENDERTYPE_ENTITY_CUTOUT_NO_CULL_SHADER = new RenderStateShard.ShaderStateShard(
      CoreShaders.RENDERTYPE_ENTITY_CUTOUT_NO_CULL
   );
   protected static final RenderStateShard.ShaderStateShard RENDERTYPE_ENTITY_CUTOUT_NO_CULL_Z_OFFSET_SHADER = new RenderStateShard.ShaderStateShard(
      CoreShaders.RENDERTYPE_ENTITY_CUTOUT_NO_CULL_Z_OFFSET
   );
   protected static final RenderStateShard.ShaderStateShard RENDERTYPE_ITEM_ENTITY_TRANSLUCENT_CULL_SHADER = new RenderStateShard.ShaderStateShard(
      CoreShaders.RENDERTYPE_ITEM_ENTITY_TRANSLUCENT_CULL
   );
   protected static final RenderStateShard.ShaderStateShard RENDERTYPE_ENTITY_TRANSLUCENT_SHADER = new RenderStateShard.ShaderStateShard(
      CoreShaders.RENDERTYPE_ENTITY_TRANSLUCENT
   );
   protected static final RenderStateShard.ShaderStateShard RENDERTYPE_ENTITY_TRANSLUCENT_EMISSIVE_SHADER = new RenderStateShard.ShaderStateShard(
      CoreShaders.RENDERTYPE_ENTITY_TRANSLUCENT_EMISSIVE
   );
   protected static final RenderStateShard.ShaderStateShard RENDERTYPE_ENTITY_SMOOTH_CUTOUT_SHADER = new RenderStateShard.ShaderStateShard(
      CoreShaders.RENDERTYPE_ENTITY_SMOOTH_CUTOUT
   );
   protected static final RenderStateShard.ShaderStateShard RENDERTYPE_BEACON_BEAM_SHADER = new RenderStateShard.ShaderStateShard(
      CoreShaders.RENDERTYPE_BEACON_BEAM
   );
   protected static final RenderStateShard.ShaderStateShard RENDERTYPE_ENTITY_DECAL_SHADER = new RenderStateShard.ShaderStateShard(
      CoreShaders.RENDERTYPE_ENTITY_DECAL
   );
   protected static final RenderStateShard.ShaderStateShard RENDERTYPE_ENTITY_NO_OUTLINE_SHADER = new RenderStateShard.ShaderStateShard(
      CoreShaders.RENDERTYPE_ENTITY_NO_OUTLINE
   );
   protected static final RenderStateShard.ShaderStateShard RENDERTYPE_ENTITY_SHADOW_SHADER = new RenderStateShard.ShaderStateShard(
      CoreShaders.RENDERTYPE_ENTITY_SHADOW
   );
   protected static final RenderStateShard.ShaderStateShard RENDERTYPE_ENTITY_ALPHA_SHADER = new RenderStateShard.ShaderStateShard(
      CoreShaders.RENDERTYPE_ENTITY_ALPHA
   );
   protected static final RenderStateShard.ShaderStateShard RENDERTYPE_EYES_SHADER = new RenderStateShard.ShaderStateShard(CoreShaders.RENDERTYPE_EYES);
   protected static final RenderStateShard.ShaderStateShard RENDERTYPE_ENERGY_SWIRL_SHADER = new RenderStateShard.ShaderStateShard(
      CoreShaders.RENDERTYPE_ENERGY_SWIRL
   );
   protected static final RenderStateShard.ShaderStateShard RENDERTYPE_LEASH_SHADER = new RenderStateShard.ShaderStateShard(CoreShaders.RENDERTYPE_LEASH);
   protected static final RenderStateShard.ShaderStateShard RENDERTYPE_WATER_MASK_SHADER = new RenderStateShard.ShaderStateShard(
      CoreShaders.RENDERTYPE_WATER_MASK
   );
   protected static final RenderStateShard.ShaderStateShard RENDERTYPE_OUTLINE_SHADER = new RenderStateShard.ShaderStateShard(CoreShaders.RENDERTYPE_OUTLINE);
   protected static final RenderStateShard.ShaderStateShard RENDERTYPE_ARMOR_ENTITY_GLINT_SHADER = new RenderStateShard.ShaderStateShard(
      CoreShaders.RENDERTYPE_ARMOR_ENTITY_GLINT
   );
   protected static final RenderStateShard.ShaderStateShard RENDERTYPE_GLINT_TRANSLUCENT_SHADER = new RenderStateShard.ShaderStateShard(
      CoreShaders.RENDERTYPE_GLINT_TRANSLUCENT
   );
   protected static final RenderStateShard.ShaderStateShard RENDERTYPE_GLINT_SHADER = new RenderStateShard.ShaderStateShard(CoreShaders.RENDERTYPE_GLINT);
   protected static final RenderStateShard.ShaderStateShard RENDERTYPE_ENTITY_GLINT_SHADER = new RenderStateShard.ShaderStateShard(
      CoreShaders.RENDERTYPE_ENTITY_GLINT
   );
   protected static final RenderStateShard.ShaderStateShard RENDERTYPE_CRUMBLING_SHADER = new RenderStateShard.ShaderStateShard(
      CoreShaders.RENDERTYPE_CRUMBLING
   );
   protected static final RenderStateShard.ShaderStateShard RENDERTYPE_TEXT_SHADER = new RenderStateShard.ShaderStateShard(CoreShaders.RENDERTYPE_TEXT);
   protected static final RenderStateShard.ShaderStateShard RENDERTYPE_TEXT_BACKGROUND_SHADER = new RenderStateShard.ShaderStateShard(
      CoreShaders.RENDERTYPE_TEXT_BACKGROUND
   );
   protected static final RenderStateShard.ShaderStateShard RENDERTYPE_TEXT_INTENSITY_SHADER = new RenderStateShard.ShaderStateShard(
      CoreShaders.RENDERTYPE_TEXT_INTENSITY
   );
   protected static final RenderStateShard.ShaderStateShard RENDERTYPE_TEXT_SEE_THROUGH_SHADER = new RenderStateShard.ShaderStateShard(
      CoreShaders.RENDERTYPE_TEXT_SEE_THROUGH
   );
   protected static final RenderStateShard.ShaderStateShard RENDERTYPE_TEXT_BACKGROUND_SEE_THROUGH_SHADER = new RenderStateShard.ShaderStateShard(
      CoreShaders.RENDERTYPE_TEXT_BACKGROUND_SEE_THROUGH
   );
   protected static final RenderStateShard.ShaderStateShard RENDERTYPE_TEXT_INTENSITY_SEE_THROUGH_SHADER = new RenderStateShard.ShaderStateShard(
      CoreShaders.RENDERTYPE_TEXT_INTENSITY_SEE_THROUGH
   );
   protected static final RenderStateShard.ShaderStateShard RENDERTYPE_LIGHTNING_SHADER = new RenderStateShard.ShaderStateShard(
      CoreShaders.RENDERTYPE_LIGHTNING
   );
   protected static final RenderStateShard.ShaderStateShard RENDERTYPE_TRIPWIRE_SHADER = new RenderStateShard.ShaderStateShard(CoreShaders.RENDERTYPE_TRIPWIRE);
   protected static final RenderStateShard.ShaderStateShard RENDERTYPE_END_PORTAL_SHADER = new RenderStateShard.ShaderStateShard(
      CoreShaders.RENDERTYPE_END_PORTAL
   );
   protected static final RenderStateShard.ShaderStateShard RENDERTYPE_END_GATEWAY_SHADER = new RenderStateShard.ShaderStateShard(
      CoreShaders.RENDERTYPE_END_GATEWAY
   );
   protected static final RenderStateShard.ShaderStateShard RENDERTYPE_CLOUDS_SHADER = new RenderStateShard.ShaderStateShard(CoreShaders.RENDERTYPE_CLOUDS);
   protected static final RenderStateShard.ShaderStateShard RENDERTYPE_LINES_SHADER = new RenderStateShard.ShaderStateShard(CoreShaders.RENDERTYPE_LINES);
   protected static final RenderStateShard.ShaderStateShard RENDERTYPE_GUI_SHADER = new RenderStateShard.ShaderStateShard(CoreShaders.RENDERTYPE_GUI);
   protected static final RenderStateShard.ShaderStateShard RENDERTYPE_GUI_OVERLAY_SHADER = new RenderStateShard.ShaderStateShard(
      CoreShaders.RENDERTYPE_GUI_OVERLAY
   );
   protected static final RenderStateShard.ShaderStateShard RENDERTYPE_GUI_TEXT_HIGHLIGHT_SHADER = new RenderStateShard.ShaderStateShard(
      CoreShaders.RENDERTYPE_GUI_TEXT_HIGHLIGHT
   );
   protected static final RenderStateShard.ShaderStateShard RENDERTYPE_GUI_GHOST_RECIPE_OVERLAY_SHADER = new RenderStateShard.ShaderStateShard(
      CoreShaders.RENDERTYPE_GUI_GHOST_RECIPE_OVERLAY
   );
   protected static final RenderStateShard.ShaderStateShard RENDERTYPE_BREEZE_WIND_SHADER = new RenderStateShard.ShaderStateShard(
      CoreShaders.RENDERTYPE_BREEZE_WIND
   );
   protected static final RenderStateShard.TextureStateShard BLOCK_SHEET_MIPPED = new RenderStateShard.TextureStateShard(
      TextureAtlas.LOCATION_BLOCKS, TriState.FALSE, true
   );
   protected static final RenderStateShard.TextureStateShard BLOCK_SHEET = new RenderStateShard.TextureStateShard(
      TextureAtlas.LOCATION_BLOCKS, TriState.FALSE, false
   );
   protected static final RenderStateShard.EmptyTextureStateShard NO_TEXTURE = new RenderStateShard.EmptyTextureStateShard();
   protected static final RenderStateShard.TexturingStateShard DEFAULT_TEXTURING = new RenderStateShard.TexturingStateShard(
      "default_texturing", () -> {}, () -> {}
   );
   protected static final RenderStateShard.TexturingStateShard GLINT_TEXTURING = new RenderStateShard.TexturingStateShard(
      "glint_texturing", () -> setupGlintTexturing(8.0F), () -> RenderSystem.resetTextureMatrix()
   );
   protected static final RenderStateShard.TexturingStateShard ENTITY_GLINT_TEXTURING = new RenderStateShard.TexturingStateShard(
      "entity_glint_texturing", () -> setupGlintTexturing(0.16F), () -> RenderSystem.resetTextureMatrix()
   );
   protected static final RenderStateShard.LightmapStateShard LIGHTMAP = new RenderStateShard.LightmapStateShard(true);
   protected static final RenderStateShard.LightmapStateShard NO_LIGHTMAP = new RenderStateShard.LightmapStateShard(false);
   protected static final RenderStateShard.OverlayStateShard OVERLAY = new RenderStateShard.OverlayStateShard(true);
   protected static final RenderStateShard.OverlayStateShard NO_OVERLAY = new RenderStateShard.OverlayStateShard(false);
   protected static final RenderStateShard.CullStateShard CULL = new RenderStateShard.CullStateShard(true);
   public static final RenderStateShard.CullStateShard NO_CULL = new RenderStateShard.CullStateShard(false);
   protected static final RenderStateShard.DepthTestStateShard NO_DEPTH_TEST = new RenderStateShard.DepthTestStateShard("always", 519);
   protected static final RenderStateShard.DepthTestStateShard EQUAL_DEPTH_TEST = new RenderStateShard.DepthTestStateShard("==", 514);
   public static final RenderStateShard.DepthTestStateShard LEQUAL_DEPTH_TEST = new RenderStateShard.DepthTestStateShard("<=", 515);
   protected static final RenderStateShard.DepthTestStateShard GREATER_DEPTH_TEST = new RenderStateShard.DepthTestStateShard(">", 516);
   protected static final RenderStateShard.WriteMaskStateShard COLOR_DEPTH_WRITE = new RenderStateShard.WriteMaskStateShard(true, true);
   public static final RenderStateShard.WriteMaskStateShard COLOR_WRITE = new RenderStateShard.WriteMaskStateShard(true, false);
   protected static final RenderStateShard.WriteMaskStateShard DEPTH_WRITE = new RenderStateShard.WriteMaskStateShard(false, true);
   protected static final RenderStateShard.LayeringStateShard NO_LAYERING = new RenderStateShard.LayeringStateShard("no_layering", () -> {}, () -> {});
   protected static final RenderStateShard.LayeringStateShard POLYGON_OFFSET_LAYERING = new RenderStateShard.LayeringStateShard(
      "polygon_offset_layering", () -> {
         RenderSystem.polygonOffset(-1.0F, -10.0F);
         RenderSystem.enablePolygonOffset();
      }, () -> {
         RenderSystem.polygonOffset(0.0F, 0.0F);
         RenderSystem.disablePolygonOffset();
      }
   );
   public static final RenderStateShard.LayeringStateShard VIEW_OFFSET_Z_LAYERING = new RenderStateShard.LayeringStateShard("view_offset_z_layering", () -> {
      Matrix4fStack local0_0_m0dfe6f4c70345599 = RenderSystem.getModelViewStack();
      local0_0_m0dfe6f4c70345599.pushMatrix();
      RenderSystem.getProjectionType().applyLayeringTransform(local0_0_m0dfe6f4c70345599, 1.0F);
   }, () -> {
      Matrix4fStack local0_0_m16b9cbf313fdc70e = RenderSystem.getModelViewStack();
      local0_0_m16b9cbf313fdc70e.popMatrix();
   });
   protected static final RenderStateShard.LayeringStateShard VIEW_OFFSET_Z_LAYERING_FORWARD = new RenderStateShard.LayeringStateShard(
      "view_offset_z_layering_forward", () -> {
         Matrix4fStack local0_0_m91e7a5ae0a6175f4 = RenderSystem.getModelViewStack();
         local0_0_m91e7a5ae0a6175f4.pushMatrix();
         RenderSystem.getProjectionType().applyLayeringTransform(local0_0_m91e7a5ae0a6175f4, -1.0F);
      }, () -> {
         Matrix4fStack local0_0_m0666add3ca2615dc = RenderSystem.getModelViewStack();
         local0_0_m0666add3ca2615dc.popMatrix();
      }
   );
   protected static final RenderStateShard.LayeringStateShard WORLD_BORDER_LAYERING = new RenderStateShard.LayeringStateShard("world_border_layering", () -> {
      RenderSystem.polygonOffset(-3.0F, -3.0F);
      RenderSystem.enablePolygonOffset();
   }, () -> {
      RenderSystem.polygonOffset(0.0F, 0.0F);
      RenderSystem.disablePolygonOffset();
   });
   protected static final RenderStateShard.OutputStateShard MAIN_TARGET = new RenderStateShard.OutputStateShard(
      "main_target", () -> mainTarget().bindWrite(false), () -> {}
   );
   protected static final RenderStateShard.OutputStateShard OUTLINE_TARGET = new RenderStateShard.OutputStateShard("outline_target", () -> {
      RenderTarget local0_0_mc1ed399ad4e2c6d5 = Minecraft.getInstance().levelRenderer.entityOutlineTarget();
      if (outputTarget != null) {
         outputTarget.bindWrite(false);
      } else if (local0_0_mc1ed399ad4e2c6d5 != null) {
         local0_0_mc1ed399ad4e2c6d5.bindWrite(false);
      } else {
         mainTarget().bindWrite(false);
      }
   }, () -> mainTarget().bindWrite(false));
   protected static final RenderStateShard.OutputStateShard TRANSLUCENT_TARGET = new RenderStateShard.OutputStateShard("translucent_target", () -> {
      RenderTarget local0_0_mdf1ac237c2644568 = Minecraft.getInstance().levelRenderer.getTranslucentTarget();
      if (outputTarget != null) {
         outputTarget.bindWrite(false);
      } else if (local0_0_mdf1ac237c2644568 != null) {
         local0_0_mdf1ac237c2644568.bindWrite(false);
      } else {
         mainTarget().bindWrite(false);
      }
   }, () -> mainTarget().bindWrite(false));
   protected static final RenderStateShard.OutputStateShard PARTICLES_TARGET = new RenderStateShard.OutputStateShard("particles_target", () -> {
      RenderTarget local0_0_m66f4a13e8c78171e = Minecraft.getInstance().levelRenderer.getParticlesTarget();
      if (local0_0_m66f4a13e8c78171e != null) {
         local0_0_m66f4a13e8c78171e.bindWrite(false);
      } else {
         mainTarget().bindWrite(false);
      }
   }, () -> mainTarget().bindWrite(false));
   protected static final RenderStateShard.OutputStateShard WEATHER_TARGET = new RenderStateShard.OutputStateShard("weather_target", () -> {
      RenderTarget local0_0_m83061b90e0c87218 = Minecraft.getInstance().levelRenderer.getWeatherTarget();
      if (local0_0_m83061b90e0c87218 != null) {
         local0_0_m83061b90e0c87218.bindWrite(false);
      } else {
         mainTarget().bindWrite(false);
      }
   }, () -> mainTarget().bindWrite(false));
   protected static final RenderStateShard.OutputStateShard CLOUDS_TARGET = new RenderStateShard.OutputStateShard("clouds_target", () -> {
      RenderTarget local0_0_mfcfdc96cfe810a02 = Minecraft.getInstance().levelRenderer.getCloudsTarget();
      if (local0_0_mfcfdc96cfe810a02 != null) {
         local0_0_mfcfdc96cfe810a02.bindWrite(false);
      } else {
         mainTarget().bindWrite(false);
      }
   }, () -> mainTarget().bindWrite(false));
   protected static final RenderStateShard.OutputStateShard ITEM_ENTITY_TARGET = new RenderStateShard.OutputStateShard("item_entity_target", () -> {
      RenderTarget local0_0_m6e49bdcb9770ad11 = Minecraft.getInstance().levelRenderer.getItemEntityTarget();
      if (outputTarget != null) {
         outputTarget.bindWrite(false);
      } else if (local0_0_m6e49bdcb9770ad11 != null) {
         local0_0_m6e49bdcb9770ad11.bindWrite(false);
      } else {
         mainTarget().bindWrite(false);
      }
   }, () -> mainTarget().bindWrite(false));
   protected static final RenderStateShard.LineStateShard DEFAULT_LINE = new RenderStateShard.LineStateShard(OptionalDouble.of(1.0));
   protected static final RenderStateShard.ColorLogicStateShard NO_COLOR_LOGIC = new RenderStateShard.ColorLogicStateShard(
      "no_color_logic", () -> RenderSystem.disableColorLogicOp(), () -> {}
   );
   protected static final RenderStateShard.ColorLogicStateShard OR_REVERSE_COLOR_LOGIC = new RenderStateShard.ColorLogicStateShard("or_reverse", () -> {
      RenderSystem.enableColorLogicOp();
      RenderSystem.logicOp(GlStateManager.LogicOp.OR_REVERSE);
   }, () -> RenderSystem.disableColorLogicOp());

   @Override
   public String toString() {
      return this.name;
   }

   private static void setupGlintTexturing(float arg0_m16a95895c4665255) {
      long local1_1_m16a95895c4665255 = (long)(Util.getMillis() * Minecraft.getInstance().options.glintSpeed().get() * 8.0);
      float local3_2_m16a95895c4665255 = (float)(local1_1_m16a95895c4665255 % 110000L) / 110000.0F;
      float local4_3_m16a95895c4665255 = (float)(local1_1_m16a95895c4665255 % 30000L) / 30000.0F;
      Matrix4f local5_4_m16a95895c4665255 = new Matrix4f().translation(-local3_2_m16a95895c4665255, local4_3_m16a95895c4665255, 0.0F);
      local5_4_m16a95895c4665255.rotateZ((float) (Math.PI / 18)).scale(arg0_m16a95895c4665255);
      RenderSystem.setTextureMatrix(local5_4_m16a95895c4665255);
   }

   public void clearRenderState() {
      this.clearState.run();
   }

   public static void setOutputTarget(RenderTarget arg0_m60e5871adcb21db1) {
      outputTarget = arg0_m60e5871adcb21db1;
   }

   public void setupRenderState() {
      this.setupState.run();
   }

   public RenderStateShard(String arg0_mba74248a45114692, Runnable arg1_mba74248a45114692, Runnable arg2_mba74248a45114692) {
      this.name = arg0_mba74248a45114692;
      this.setupState = arg1_mba74248a45114692;
      this.clearState = arg2_mba74248a45114692;
   }

   private static RenderTarget mainTarget() {
      return outputTarget != null ? outputTarget : Minecraft.getInstance().getMainRenderTarget();
   }

   @OnlyIn(Dist.CLIENT)
   static class BooleanStateShard extends RenderStateShard {
      private final boolean enabled;

      @Override
      public String toString() {
         return this.name + "[" + this.enabled + "]";
      }

      public BooleanStateShard(String arg0_mdd7b5d71f59bf9db, Runnable arg1_mdd7b5d71f59bf9db, Runnable arg2_mdd7b5d71f59bf9db, boolean arg3_mdd7b5d71f59bf9db) {
         super(arg0_mdd7b5d71f59bf9db, arg1_mdd7b5d71f59bf9db, arg2_mdd7b5d71f59bf9db);
         this.enabled = arg3_mdd7b5d71f59bf9db;
      }
   }

   @OnlyIn(Dist.CLIENT)
   protected static class ColorLogicStateShard extends RenderStateShard {
      public ColorLogicStateShard(String var1, Runnable var2, Runnable var3) {
         super(var1, var2, var3);
      }
   }

   @OnlyIn(Dist.CLIENT)
   protected static class CullStateShard extends RenderStateShard.BooleanStateShard {
      public CullStateShard(boolean arg0_m7e5ed9989d0d15aa) {
         super("cull", () -> {
            if (!arg0_m7e5ed9989d0d15aa) {
               RenderSystem.disableCull();
            }
         }, () -> {
            if (!arg0_m7e5ed9989d0d15aa) {
               RenderSystem.enableCull();
            }
         }, arg0_m7e5ed9989d0d15aa);
      }
   }

   @OnlyIn(Dist.CLIENT)
   protected static class DepthTestStateShard extends RenderStateShard {
      private final String functionName;

      public DepthTestStateShard(String arg0_m6a0704dc715a47a7, int arg1_m6a0704dc715a47a7) {
         super("depth_test", () -> {
            if (arg1_m6a0704dc715a47a7 != 519) {
               RenderSystem.enableDepthTest();
               RenderSystem.depthFunc(arg1_m6a0704dc715a47a7);
            }
         }, () -> {
            if (arg1_m6a0704dc715a47a7 != 519) {
               RenderSystem.disableDepthTest();
               RenderSystem.depthFunc(515);
            }
         });
         this.functionName = arg0_m6a0704dc715a47a7;
      }

      @Override
      public String toString() {
         return this.name + "[" + this.functionName + "]";
      }
   }

   @OnlyIn(Dist.CLIENT)
   protected static class EmptyTextureStateShard extends RenderStateShard {
      public EmptyTextureStateShard(Runnable var1, Runnable var2) {
         super("texture", var1, var2);
      }

      protected Optional<ResourceLocation> cutoutTexture() {
         return Optional.empty();
      }

      EmptyTextureStateShard() {
         super("texture", () -> {}, () -> {});
      }
   }

   @OnlyIn(Dist.CLIENT)
   protected static class LayeringStateShard extends RenderStateShard {
      public LayeringStateShard(String var1, Runnable var2, Runnable var3) {
         super(var1, var2, var3);
      }
   }

   @OnlyIn(Dist.CLIENT)
   protected static class LightmapStateShard extends RenderStateShard.BooleanStateShard {
      public LightmapStateShard(boolean arg0_m1b6f4b51af5b1df7) {
         super("lightmap", () -> {
            if (arg0_m1b6f4b51af5b1df7) {
               Minecraft.getInstance().gameRenderer.lightTexture().turnOnLightLayer();
            }
         }, () -> {
            if (arg0_m1b6f4b51af5b1df7) {
               Minecraft.getInstance().gameRenderer.lightTexture().turnOffLightLayer();
            }
         }, arg0_m1b6f4b51af5b1df7);
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static class LineStateShard extends RenderStateShard {
      private final OptionalDouble width;

      public LineStateShard(OptionalDouble var1) {
         super("line_width", () -> {
            if (!Objects.equals(var1, OptionalDouble.of(1.0))) {
               if (var1.isPresent()) {
                  RenderSystem.lineWidth((float)var1.getAsDouble());
               } else {
                  RenderSystem.lineWidth(Math.max(2.5F, Minecraft.getInstance().getWindow().getWidth() / 1920.0F * 2.5F));
               }
            }
         }, () -> {
            if (!Objects.equals(var1, OptionalDouble.of(1.0))) {
               RenderSystem.lineWidth(1.0F);
            }
         });
         this.width = var1;
      }

      @Override
      public String toString() {
         return this.name + "[" + (this.width.isPresent() ? this.width.getAsDouble() : "window_scale") + "]";
      }
   }

   @OnlyIn(Dist.CLIENT)
   protected static class MultiTextureStateShard extends RenderStateShard.EmptyTextureStateShard {
      private final Optional<ResourceLocation> cutoutTexture;

      MultiTextureStateShard(List<RenderStateShard.MultiTextureStateShard.Entry> arg0_mb3e290c1966780c6) {
         super(() -> {
            for (int local1_1_m930b9ee4de45734f = 0; local1_1_m930b9ee4de45734f < arg0_mb3e290c1966780c6.size(); local1_1_m930b9ee4de45734f++) {
               RenderStateShard.MultiTextureStateShard.Entry local2_2_m930b9ee4de45734f = arg0_mb3e290c1966780c6.get(local1_1_m930b9ee4de45734f);
               TextureManager local3_3_m930b9ee4de45734f = Minecraft.getInstance().getTextureManager();
               AbstractTexture local4_4_m930b9ee4de45734f = local3_3_m930b9ee4de45734f.getTexture(local2_2_m930b9ee4de45734f.id);
               local4_4_m930b9ee4de45734f.setFilter(local2_2_m930b9ee4de45734f.blur, local2_2_m930b9ee4de45734f.mipmap);
               RenderSystem.setShaderTexture(local1_1_m930b9ee4de45734f, local4_4_m930b9ee4de45734f.getId());
            }
         }, () -> {});
         this.cutoutTexture = arg0_mb3e290c1966780c6.isEmpty() ? Optional.empty() : Optional.of(arg0_mb3e290c1966780c6.getFirst().id);
      }

      public static RenderStateShard.MultiTextureStateShard.Builder builder() {
         return new RenderStateShard.MultiTextureStateShard.Builder();
      }

      @Override
      protected Optional<ResourceLocation> cutoutTexture() {
         return this.cutoutTexture;
      }

      @OnlyIn(Dist.CLIENT)
      public static final class Builder {
         private final ImmutableList.Builder<RenderStateShard.MultiTextureStateShard.Entry> builder = new ImmutableList.Builder<>();

         public RenderStateShard.MultiTextureStateShard build() {
            return new RenderStateShard.MultiTextureStateShard(this.builder.build());
         }

         public RenderStateShard.MultiTextureStateShard.Builder add(
            ResourceLocation arg0_m15a6ca4549a5d37f, boolean arg1_m15a6ca4549a5d37f, boolean arg2_m15a6ca4549a5d37f
         ) {
            this.builder.add(new RenderStateShard.MultiTextureStateShard.Entry(arg0_m15a6ca4549a5d37f, arg1_m15a6ca4549a5d37f, arg2_m15a6ca4549a5d37f));
            return this;
         }
      }

      @OnlyIn(Dist.CLIENT)
      record Entry(ResourceLocation id, boolean blur, boolean mipmap) {
      }
   }

   @OnlyIn(Dist.CLIENT)
   protected static final class OffsetTexturingStateShard extends RenderStateShard.TexturingStateShard {
      public OffsetTexturingStateShard(float arg0_m3910feabb13fa748, float arg1_m3910feabb13fa748) {
         super(
            "offset_texturing",
            () -> RenderSystem.setTextureMatrix(new Matrix4f().translation(arg0_m3910feabb13fa748, arg1_m3910feabb13fa748, 0.0F)),
            () -> RenderSystem.resetTextureMatrix()
         );
      }
   }

   @OnlyIn(Dist.CLIENT)
   protected static class OutputStateShard extends RenderStateShard {
      public OutputStateShard(String var1, Runnable var2, Runnable var3) {
         super(var1, var2, var3);
      }
   }

   @OnlyIn(Dist.CLIENT)
   protected static class OverlayStateShard extends RenderStateShard.BooleanStateShard {
      public OverlayStateShard(boolean arg0_m3c6533bb47c86348) {
         super("overlay", () -> {
            if (arg0_m3c6533bb47c86348) {
               Minecraft.getInstance().gameRenderer.overlayTexture().setupOverlayColor();
            }
         }, () -> {
            if (arg0_m3c6533bb47c86348) {
               Minecraft.getInstance().gameRenderer.overlayTexture().teardownOverlayColor();
            }
         }, arg0_m3c6533bb47c86348);
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static class ShaderStateShard extends RenderStateShard {
      private final Optional<ShaderProgram> shader;

      public ShaderStateShard() {
         super("shader", RenderSystem::clearShader, () -> {});
         this.shader = Optional.empty();
      }

      public ShaderStateShard(Supplier<CompiledShaderProgram> var1) {
         super("shader", () -> RenderSystem.setShader((CompiledShaderProgram)var1.get()), () -> {});
         this.shader = Optional.empty();
      }

      public ShaderStateShard(ShaderProgram var1) {
         super("shader", () -> RenderSystem.setShader(var1), () -> {});
         this.shader = Optional.of(var1);
      }

      @Override
      public String toString() {
         return this.name + "[" + this.shader + "]";
      }
   }

   @OnlyIn(Dist.CLIENT)
   protected static class TextureStateShard extends RenderStateShard.EmptyTextureStateShard {
      private final Optional<ResourceLocation> texture;
      private final TriState blur;
      private final boolean mipmap;

      @Override
      public String toString() {
         return this.name + "[" + this.texture + "(blur=" + this.blur + ", mipmap=" + this.mipmap + ")]";
      }

      public TextureStateShard(ResourceLocation arg0_m8060398e57d22c52, TriState arg1_m8060398e57d22c52, boolean arg2_m8060398e57d22c52) {
         super(() -> {
            TextureManager local3_1_md3154a8185cc3152 = Minecraft.getInstance().getTextureManager();
            AbstractTexture local4_2_md3154a8185cc3152 = local3_1_md3154a8185cc3152.getTexture(arg0_m8060398e57d22c52);
            local4_2_md3154a8185cc3152.setFilter(arg1_m8060398e57d22c52, arg2_m8060398e57d22c52);
            RenderSystem.setShaderTexture(0, local4_2_md3154a8185cc3152.getId());
         }, () -> {});
         this.texture = Optional.of(arg0_m8060398e57d22c52);
         this.blur = arg1_m8060398e57d22c52;
         this.mipmap = arg2_m8060398e57d22c52;
      }

      @Override
      protected Optional<ResourceLocation> cutoutTexture() {
         return this.texture;
      }
   }

   @OnlyIn(Dist.CLIENT)
   protected static class TexturingStateShard extends RenderStateShard {
      public TexturingStateShard(String var1, Runnable var2, Runnable var3) {
         super(var1, var2, var3);
      }
   }

   @OnlyIn(Dist.CLIENT)
   protected static class TransparencyStateShard extends RenderStateShard {
      public TransparencyStateShard(String var1, Runnable var2, Runnable var3) {
         super(var1, var2, var3);
      }
   }

   @OnlyIn(Dist.CLIENT)
   protected static class WriteMaskStateShard extends RenderStateShard {
      private final boolean writeColor;
      private final boolean writeDepth;

      public WriteMaskStateShard(boolean arg0_m0320549b356cd38e, boolean arg1_m0320549b356cd38e) {
         super("write_mask_state", () -> {
            if (!arg1_m0320549b356cd38e) {
               RenderSystem.depthMask(arg1_m0320549b356cd38e);
            }

            if (!arg0_m0320549b356cd38e) {
               RenderSystem.colorMask(arg0_m0320549b356cd38e, arg0_m0320549b356cd38e, arg0_m0320549b356cd38e, arg0_m0320549b356cd38e);
            }
         }, () -> {
            if (!arg1_m0320549b356cd38e) {
               RenderSystem.depthMask(true);
            }

            if (!arg0_m0320549b356cd38e) {
               RenderSystem.colorMask(true, true, true, true);
            }
         });
         this.writeColor = arg0_m0320549b356cd38e;
         this.writeDepth = arg1_m0320549b356cd38e;
      }

      @Override
      public String toString() {
         return this.name + "[writeColor=" + this.writeColor + ", writeDepth=" + this.writeDepth + "]";
      }
   }
}
