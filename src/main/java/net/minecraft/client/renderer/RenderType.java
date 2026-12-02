package net.minecraft.client.renderer;

import britva.client.render.particle.HitParticleAtlas;
import com.google.common.collect.ImmutableList;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.function.BiFunction;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.screens.LoadingOverlay;
import net.minecraft.client.renderer.blockentity.TheEndPortalRenderer;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.TriState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import sg.AuroraShader;
import sg.AuroraNoiseTexture;
import sg.IceHandShader;
import sg.JumpBandShader;
import sg.HandChamsShader;
import sg.EntityChamsShader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import sg.AuroraOverlayTarget;
import com.mojang.blaze3d.vertex.BufferUploader;

@OnlyIn(Dist.CLIENT)
public abstract class RenderType extends RenderStateShard {
   private static final Map<RenderType, RenderType> FORCED_TRANSLUCENT = new IdentityHashMap<>();
   private static final int MEGABYTE = 1048576;
   public static final int BIG_BUFFER_SIZE = 4194304;
   public static final int SMALL_BUFFER_SIZE = 786432;
   public static final int TRANSIENT_BUFFER_SIZE = 1536;
   private static final RenderType SOLID = create(
      "solid",
      com.mojang.blaze3d.vertex.DefaultVertexFormat.BLOCK,
      VertexFormat.Mode.QUADS,
      4194304,
      true,
      false,
      RenderType.CompositeState.builder()
         .setLightmapState(LIGHTMAP)
         .setShaderState(RENDERTYPE_SOLID_SHADER)
         .setTextureState(BLOCK_SHEET_MIPPED)
         .createCompositeState(true)
   );
   private static final RenderType CUTOUT_MIPPED = create(
      "cutout_mipped",
      com.mojang.blaze3d.vertex.DefaultVertexFormat.BLOCK,
      VertexFormat.Mode.QUADS,
      4194304,
      true,
      false,
      RenderType.CompositeState.builder()
         .setLightmapState(LIGHTMAP)
         .setShaderState(RENDERTYPE_CUTOUT_MIPPED_SHADER)
         .setTextureState(BLOCK_SHEET_MIPPED)
         .createCompositeState(true)
   );
   private static final RenderType CUTOUT = create(
      "cutout",
      com.mojang.blaze3d.vertex.DefaultVertexFormat.BLOCK,
      VertexFormat.Mode.QUADS,
      786432,
      true,
      false,
      RenderType.CompositeState.builder()
         .setLightmapState(LIGHTMAP)
         .setShaderState(RENDERTYPE_CUTOUT_SHADER)
         .setTextureState(BLOCK_SHEET)
         .createCompositeState(true)
   );
   private static final RenderType TRANSLUCENT = create(
      "translucent", com.mojang.blaze3d.vertex.DefaultVertexFormat.BLOCK, VertexFormat.Mode.QUADS, 786432, true, true, translucentState(RENDERTYPE_TRANSLUCENT_SHADER)
   );
   private static final RenderType TRANSLUCENT_MOVING_BLOCK = create(
      "translucent_moving_block", com.mojang.blaze3d.vertex.DefaultVertexFormat.BLOCK, VertexFormat.Mode.QUADS, 786432, false, true, translucentMovingBlockState()
   );
   private static final Function<ResourceLocation, RenderType> ARMOR_CUTOUT_NO_CULL = Util.memoize(
      arg0_m73c9a7306493b6b0 -> createArmorCutoutNoCull("armor_cutout_no_cull", arg0_m73c9a7306493b6b0, false)
   );
   private static final Function<ResourceLocation, RenderType> ARMOR_TRANSLUCENT = Util.memoize(
      arg0_m04bd6d7487783e5b -> {
         RenderType.CompositeState local1_1_m04bd6d7487783e5b = RenderType.CompositeState.builder()
            .setShaderState(RENDERTYPE_ARMOR_TRANSLUCENT_SHADER)
            .setTextureState(new RenderStateShard.TextureStateShard(arg0_m04bd6d7487783e5b, TriState.FALSE, false))
            .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
            .setCullState(NO_CULL)
            .setLightmapState(LIGHTMAP)
            .setOverlayState(OVERLAY)
            .setLayeringState(VIEW_OFFSET_Z_LAYERING)
            .createCompositeState(true);
         return create("armor_translucent", com.mojang.blaze3d.vertex.DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 1536, true, true, local1_1_m04bd6d7487783e5b);
      }
   );
   private static final Function<ResourceLocation, RenderType> ENTITY_SOLID = Util.memoize(
      arg0_m184b94e2852ffd42 -> {
         RenderType.CompositeState local1_1_m184b94e2852ffd42 = RenderType.CompositeState.builder()
            .setShaderState(RENDERTYPE_ENTITY_SOLID_SHADER)
            .setTextureState(new RenderStateShard.TextureStateShard(arg0_m184b94e2852ffd42, TriState.FALSE, false))
            .setTransparencyState(NO_TRANSPARENCY)
            .setLightmapState(LIGHTMAP)
            .setOverlayState(OVERLAY)
            .createCompositeState(true);
         return create("entity_solid", com.mojang.blaze3d.vertex.DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 1536, true, false, local1_1_m184b94e2852ffd42);
      }
   );
   private static final Function<ResourceLocation, RenderType> ENTITY_SOLID_Z_OFFSET_FORWARD = Util.memoize(
      arg0_md10b44c77e7ed192 -> {
         RenderType.CompositeState local1_1_md10b44c77e7ed192 = RenderType.CompositeState.builder()
            .setShaderState(RENDERTYPE_ENTITY_SOLID_SHADER)
            .setTextureState(new RenderStateShard.TextureStateShard(arg0_md10b44c77e7ed192, TriState.FALSE, false))
            .setTransparencyState(NO_TRANSPARENCY)
            .setLightmapState(LIGHTMAP)
            .setOverlayState(OVERLAY)
            .setLayeringState(VIEW_OFFSET_Z_LAYERING_FORWARD)
            .createCompositeState(true);
         return create("entity_solid_z_offset_forward", com.mojang.blaze3d.vertex.DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 1536, true, false, local1_1_md10b44c77e7ed192);
      }
   );
   private static final Function<ResourceLocation, RenderType> ENTITY_CUTOUT = Util.memoize(
      arg0_m73d7346baa337429 -> {
         RenderType.CompositeState local1_1_m73d7346baa337429 = RenderType.CompositeState.builder()
            .setShaderState(RENDERTYPE_ENTITY_CUTOUT_SHADER)
            .setTextureState(new RenderStateShard.TextureStateShard(arg0_m73d7346baa337429, TriState.FALSE, false))
            .setTransparencyState(NO_TRANSPARENCY)
            .setLightmapState(LIGHTMAP)
            .setOverlayState(OVERLAY)
            .createCompositeState(true);
         return create("entity_cutout", com.mojang.blaze3d.vertex.DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 1536, true, false, local1_1_m73d7346baa337429);
      }
   );
   private static final BiFunction<ResourceLocation, Boolean, RenderType> ENTITY_CUTOUT_NO_CULL = Util.memoize(
      (arg0_m6f0dc6ef240acd6f, arg1_m6f0dc6ef240acd6f) -> {
         RenderType.CompositeState local2_1_m6f0dc6ef240acd6f = RenderType.CompositeState.builder()
            .setShaderState(RENDERTYPE_ENTITY_CUTOUT_NO_CULL_SHADER)
            .setTextureState(new RenderStateShard.TextureStateShard(arg0_m6f0dc6ef240acd6f, TriState.FALSE, false))
            .setTransparencyState(NO_TRANSPARENCY)
            .setCullState(NO_CULL)
            .setLightmapState(LIGHTMAP)
            .setOverlayState(OVERLAY)
            .createCompositeState(arg1_m6f0dc6ef240acd6f);
         return create("entity_cutout_no_cull", com.mojang.blaze3d.vertex.DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 1536, true, false, local2_1_m6f0dc6ef240acd6f);
      }
   );
   private static final BiFunction<ResourceLocation, Boolean, RenderType> ENTITY_CUTOUT_NO_CULL_Z_OFFSET = Util.memoize(
      (arg0_m0c3fd979b7a5a2ee, arg1_m0c3fd979b7a5a2ee) -> {
         RenderType.CompositeState local2_1_m0c3fd979b7a5a2ee = RenderType.CompositeState.builder()
            .setShaderState(RENDERTYPE_ENTITY_CUTOUT_NO_CULL_Z_OFFSET_SHADER)
            .setTextureState(new RenderStateShard.TextureStateShard(arg0_m0c3fd979b7a5a2ee, TriState.FALSE, false))
            .setTransparencyState(NO_TRANSPARENCY)
            .setCullState(NO_CULL)
            .setLightmapState(LIGHTMAP)
            .setOverlayState(OVERLAY)
            .setLayeringState(VIEW_OFFSET_Z_LAYERING)
            .createCompositeState(arg1_m0c3fd979b7a5a2ee);
         return create("entity_cutout_no_cull_z_offset", com.mojang.blaze3d.vertex.DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 1536, true, false, local2_1_m0c3fd979b7a5a2ee);
      }
   );
   private static final Function<ResourceLocation, RenderType> ITEM_ENTITY_TRANSLUCENT_CULL = Util.memoize(
      arg0_mdc69faaf4dcd43fe -> {
         RenderType.CompositeState local1_1_mdc69faaf4dcd43fe = RenderType.CompositeState.builder()
            .setShaderState(RENDERTYPE_ITEM_ENTITY_TRANSLUCENT_CULL_SHADER)
            .setTextureState(new RenderStateShard.TextureStateShard(arg0_mdc69faaf4dcd43fe, TriState.FALSE, false))
            .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
            .setOutputState(ITEM_ENTITY_TARGET)
            .setLightmapState(LIGHTMAP)
            .setOverlayState(OVERLAY)
            .setWriteMaskState(COLOR_DEPTH_WRITE)
            .createCompositeState(true);
         return create("item_entity_translucent_cull", com.mojang.blaze3d.vertex.DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 1536, true, true, local1_1_mdc69faaf4dcd43fe);
      }
   );
   private static final BiFunction<ResourceLocation, Boolean, RenderType> ENTITY_TRANSLUCENT = Util.memoize(
      (arg0_m0b4edf111cd6eeee, arg1_m0b4edf111cd6eeee) -> {
         RenderType.CompositeState local2_1_m0b4edf111cd6eeee = RenderType.CompositeState.builder()
            .setShaderState(RENDERTYPE_ENTITY_TRANSLUCENT_SHADER)
            .setTextureState(new RenderStateShard.TextureStateShard(arg0_m0b4edf111cd6eeee, TriState.FALSE, false))
            .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
            .setCullState(NO_CULL)
            .setLightmapState(LIGHTMAP)
            .setOverlayState(OVERLAY)
            .createCompositeState(arg1_m0b4edf111cd6eeee);
         return create("entity_translucent", com.mojang.blaze3d.vertex.DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 1536, true, true, local2_1_m0b4edf111cd6eeee);
      }
   );
   private static final BiFunction<ResourceLocation, Boolean, RenderType> ENTITY_TRANSLUCENT_EMISSIVE = Util.memoize(
      (arg0_m9681bfb245e1bd01, arg1_m9681bfb245e1bd01) -> {
         RenderType.CompositeState local2_1_m9681bfb245e1bd01 = RenderType.CompositeState.builder()
            .setShaderState(RENDERTYPE_ENTITY_TRANSLUCENT_EMISSIVE_SHADER)
            .setTextureState(new RenderStateShard.TextureStateShard(arg0_m9681bfb245e1bd01, TriState.FALSE, false))
            .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
            .setCullState(NO_CULL)
            .setWriteMaskState(COLOR_WRITE)
            .setOverlayState(OVERLAY)
            .createCompositeState(arg1_m9681bfb245e1bd01);
         return create("entity_translucent_emissive", com.mojang.blaze3d.vertex.DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 1536, true, true, local2_1_m9681bfb245e1bd01);
      }
   );
   private static final Function<ResourceLocation, RenderType> ENTITY_SMOOTH_CUTOUT = Util.memoize(
      arg0_m26e7e303e51f743d -> {
         RenderType.CompositeState local1_1_m26e7e303e51f743d = RenderType.CompositeState.builder()
            .setShaderState(RENDERTYPE_ENTITY_SMOOTH_CUTOUT_SHADER)
            .setTextureState(new RenderStateShard.TextureStateShard(arg0_m26e7e303e51f743d, TriState.FALSE, false))
            .setCullState(NO_CULL)
            .setLightmapState(LIGHTMAP)
            .createCompositeState(true);
         return create("entity_smooth_cutout", com.mojang.blaze3d.vertex.DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 1536, local1_1_m26e7e303e51f743d);
      }
   );
   private static final BiFunction<ResourceLocation, Boolean, RenderType> BEACON_BEAM = Util.memoize(
      (arg0_m3f47d4ca732b3a7a, arg1_m3f47d4ca732b3a7a) -> {
         RenderType.CompositeState local2_5_m3f47d4ca732b3a7a = RenderType.CompositeState.builder()
            .setShaderState(RENDERTYPE_BEACON_BEAM_SHADER)
            .setTextureState(new RenderStateShard.TextureStateShard(arg0_m3f47d4ca732b3a7a, TriState.FALSE, false))
            .setTransparencyState(arg1_m3f47d4ca732b3a7a ? TRANSLUCENT_TRANSPARENCY : NO_TRANSPARENCY)
            .setWriteMaskState(arg1_m3f47d4ca732b3a7a ? COLOR_WRITE : COLOR_DEPTH_WRITE)
            .createCompositeState(false);
         return create("beacon_beam", com.mojang.blaze3d.vertex.DefaultVertexFormat.BLOCK, VertexFormat.Mode.QUADS, 1536, false, true, local2_5_m3f47d4ca732b3a7a);
      }
   );
   private static final Function<ResourceLocation, RenderType> ENTITY_DECAL = Util.memoize(
      arg0_m03446f8fb7cb83e6 -> {
         RenderType.CompositeState local1_1_m03446f8fb7cb83e6 = RenderType.CompositeState.builder()
            .setShaderState(RENDERTYPE_ENTITY_DECAL_SHADER)
            .setTextureState(new RenderStateShard.TextureStateShard(arg0_m03446f8fb7cb83e6, TriState.FALSE, false))
            .setDepthTestState(EQUAL_DEPTH_TEST)
            .setCullState(NO_CULL)
            .setLightmapState(LIGHTMAP)
            .setOverlayState(OVERLAY)
            .createCompositeState(false);
         return create("entity_decal", com.mojang.blaze3d.vertex.DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 1536, local1_1_m03446f8fb7cb83e6);
      }
   );
   private static final Function<ResourceLocation, RenderType> ENTITY_NO_OUTLINE = Util.memoize(
      arg0_m36d2b0e93a397504 -> {
         RenderType.CompositeState local1_1_m36d2b0e93a397504 = RenderType.CompositeState.builder()
            .setShaderState(RENDERTYPE_ENTITY_NO_OUTLINE_SHADER)
            .setTextureState(new RenderStateShard.TextureStateShard(arg0_m36d2b0e93a397504, TriState.FALSE, false))
            .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
            .setCullState(NO_CULL)
            .setLightmapState(LIGHTMAP)
            .setOverlayState(OVERLAY)
            .setWriteMaskState(COLOR_WRITE)
            .createCompositeState(false);
         return create("entity_no_outline", com.mojang.blaze3d.vertex.DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 1536, false, true, local1_1_m36d2b0e93a397504);
      }
   );
   private static final Function<ResourceLocation, RenderType> ENTITY_SHADOW = Util.memoize(
      arg0_mca9b881f069fa488 -> {
         RenderType.CompositeState local1_1_mca9b881f069fa488 = RenderType.CompositeState.builder()
            .setShaderState(RENDERTYPE_ENTITY_SHADOW_SHADER)
            .setTextureState(new RenderStateShard.TextureStateShard(arg0_mca9b881f069fa488, TriState.FALSE, false))
            .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
            .setCullState(CULL)
            .setLightmapState(LIGHTMAP)
            .setOverlayState(OVERLAY)
            .setWriteMaskState(COLOR_WRITE)
            .setDepthTestState(LEQUAL_DEPTH_TEST)
            .setLayeringState(VIEW_OFFSET_Z_LAYERING)
            .createCompositeState(false);
         return create("entity_shadow", com.mojang.blaze3d.vertex.DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 1536, false, false, local1_1_mca9b881f069fa488);
      }
   );
   private static final Function<ResourceLocation, RenderType> DRAGON_EXPLOSION_ALPHA = Util.memoize(
      arg0_me68ba9fe46f817fb -> {
         RenderType.CompositeState local1_1_me68ba9fe46f817fb = RenderType.CompositeState.builder()
            .setShaderState(RENDERTYPE_ENTITY_ALPHA_SHADER)
            .setTextureState(new RenderStateShard.TextureStateShard(arg0_me68ba9fe46f817fb, TriState.FALSE, false))
            .setCullState(NO_CULL)
            .createCompositeState(true);
         return create("entity_alpha", com.mojang.blaze3d.vertex.DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 1536, local1_1_me68ba9fe46f817fb);
      }
   );
   private static final BiFunction<ResourceLocation, RenderStateShard.TransparencyStateShard, RenderType> EYES = Util.memoize(
      (arg0_mef08cf2b1edabe8d, arg1_mef08cf2b1edabe8d) -> {
         RenderStateShard.TextureStateShard local2_1_mef08cf2b1edabe8d = new RenderStateShard.TextureStateShard(arg0_mef08cf2b1edabe8d, TriState.FALSE, false);
         return create(
            "eyes",
            com.mojang.blaze3d.vertex.DefaultVertexFormat.NEW_ENTITY,
            VertexFormat.Mode.QUADS,
            1536,
            false,
            true,
            RenderType.CompositeState.builder()
               .setShaderState(RENDERTYPE_EYES_SHADER)
               .setTextureState(local2_1_mef08cf2b1edabe8d)
               .setTransparencyState(arg1_mef08cf2b1edabe8d)
               .setWriteMaskState(COLOR_WRITE)
               .createCompositeState(false)
         );
      }
   );
   private static final RenderType LEASH = create(
      "leash",
      com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR_LIGHTMAP,
      VertexFormat.Mode.TRIANGLE_STRIP,
      1536,
      RenderType.CompositeState.builder()
         .setShaderState(RENDERTYPE_LEASH_SHADER)
         .setTextureState(NO_TEXTURE)
         .setCullState(NO_CULL)
         .setLightmapState(LIGHTMAP)
         .createCompositeState(false)
   );
   private static final RenderType WATER_MASK = create(
      "water_mask",
      com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION,
      VertexFormat.Mode.QUADS,
      1536,
      RenderType.CompositeState.builder()
         .setShaderState(RENDERTYPE_WATER_MASK_SHADER)
         .setTextureState(NO_TEXTURE)
         .setWriteMaskState(DEPTH_WRITE)
         .createCompositeState(false)
   );
   private static final RenderType ARMOR_ENTITY_GLINT = create(
      "armor_entity_glint",
      com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_TEX,
      VertexFormat.Mode.QUADS,
      1536,
      RenderType.CompositeState.builder()
         .setShaderState(RENDERTYPE_ARMOR_ENTITY_GLINT_SHADER)
         .setTextureState(new RenderStateShard.TextureStateShard(ItemRenderer.ENCHANTED_GLINT_ENTITY, TriState.DEFAULT, false))
         .setWriteMaskState(COLOR_WRITE)
         .setCullState(NO_CULL)
         .setDepthTestState(EQUAL_DEPTH_TEST)
         .setTransparencyState(GLINT_TRANSPARENCY)
         .setTexturingState(ENTITY_GLINT_TEXTURING)
         .setLayeringState(VIEW_OFFSET_Z_LAYERING)
         .createCompositeState(false)
   );
   private static final RenderType GLINT_TRANSLUCENT = create(
      "glint_translucent",
      com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_TEX,
      VertexFormat.Mode.QUADS,
      1536,
      RenderType.CompositeState.builder()
         .setShaderState(RENDERTYPE_GLINT_TRANSLUCENT_SHADER)
         .setTextureState(new RenderStateShard.TextureStateShard(ItemRenderer.ENCHANTED_GLINT_ITEM, TriState.DEFAULT, false))
         .setWriteMaskState(COLOR_WRITE)
         .setCullState(NO_CULL)
         .setDepthTestState(EQUAL_DEPTH_TEST)
         .setTransparencyState(GLINT_TRANSPARENCY)
         .setTexturingState(GLINT_TEXTURING)
         .setOutputState(ITEM_ENTITY_TARGET)
         .createCompositeState(false)
   );
   private static final RenderType GLINT = create(
      "glint",
      com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_TEX,
      VertexFormat.Mode.QUADS,
      1536,
      RenderType.CompositeState.builder()
         .setShaderState(RENDERTYPE_GLINT_SHADER)
         .setTextureState(new RenderStateShard.TextureStateShard(ItemRenderer.ENCHANTED_GLINT_ITEM, TriState.DEFAULT, false))
         .setWriteMaskState(COLOR_WRITE)
         .setCullState(NO_CULL)
         .setDepthTestState(EQUAL_DEPTH_TEST)
         .setTransparencyState(GLINT_TRANSPARENCY)
         .setTexturingState(GLINT_TEXTURING)
         .createCompositeState(false)
   );
   private static final RenderType ENTITY_GLINT = create(
      "entity_glint",
      com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_TEX,
      VertexFormat.Mode.QUADS,
      1536,
      RenderType.CompositeState.builder()
         .setShaderState(RENDERTYPE_ENTITY_GLINT_SHADER)
         .setTextureState(new RenderStateShard.TextureStateShard(ItemRenderer.ENCHANTED_GLINT_ENTITY, TriState.DEFAULT, false))
         .setWriteMaskState(COLOR_WRITE)
         .setCullState(NO_CULL)
         .setDepthTestState(EQUAL_DEPTH_TEST)
         .setTransparencyState(GLINT_TRANSPARENCY)
         .setTexturingState(ENTITY_GLINT_TEXTURING)
         .createCompositeState(false)
   );
   private static final Function<ResourceLocation, RenderType> CRUMBLING = Util.memoize(
      arg0_meb250349812ca14f -> {
         RenderStateShard.TextureStateShard local1_1_meb250349812ca14f = new RenderStateShard.TextureStateShard(arg0_meb250349812ca14f, TriState.FALSE, false);
         return create(
            "crumbling",
            com.mojang.blaze3d.vertex.DefaultVertexFormat.BLOCK,
            VertexFormat.Mode.QUADS,
            1536,
            false,
            true,
            RenderType.CompositeState.builder()
               .setShaderState(RENDERTYPE_CRUMBLING_SHADER)
               .setTextureState(local1_1_meb250349812ca14f)
               .setTransparencyState(CRUMBLING_TRANSPARENCY)
               .setWriteMaskState(COLOR_WRITE)
               .setLayeringState(POLYGON_OFFSET_LAYERING)
               .createCompositeState(false)
         );
      }
   );
   private static final Function<ResourceLocation, RenderType> TEXT = Util.memoize(
      arg0_m3eaed7cb987ba0a5 -> create(
         "text",
         com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP,
         VertexFormat.Mode.QUADS,
         786432,
         false,
         false,
         RenderType.CompositeState.builder()
            .setShaderState(RENDERTYPE_TEXT_SHADER)
            .setTextureState(new RenderStateShard.TextureStateShard(arg0_m3eaed7cb987ba0a5, TriState.FALSE, false))
            .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
            .setLightmapState(LIGHTMAP)
            .createCompositeState(false)
      )
   );
   private static final RenderType TEXT_BACKGROUND = create(
      "text_background",
      com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR_LIGHTMAP,
      VertexFormat.Mode.QUADS,
      1536,
      false,
      true,
      RenderType.CompositeState.builder()
         .setShaderState(RENDERTYPE_TEXT_BACKGROUND_SHADER)
         .setTextureState(NO_TEXTURE)
         .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
         .setLightmapState(LIGHTMAP)
         .createCompositeState(false)
   );
   private static final Function<ResourceLocation, RenderType> TEXT_INTENSITY = Util.memoize(
      arg0_m49c51c70159f4001 -> create(
         "text_intensity",
         com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP,
         VertexFormat.Mode.QUADS,
         786432,
         false,
         false,
         RenderType.CompositeState.builder()
            .setShaderState(RENDERTYPE_TEXT_INTENSITY_SHADER)
            .setTextureState(new RenderStateShard.TextureStateShard(arg0_m49c51c70159f4001, TriState.FALSE, false))
            .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
            .setLightmapState(LIGHTMAP)
            .createCompositeState(false)
      )
   );
   private static final Function<ResourceLocation, RenderType> TEXT_POLYGON_OFFSET = Util.memoize(
      arg0_m595ac420b190211c -> create(
         "text_polygon_offset",
         com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP,
         VertexFormat.Mode.QUADS,
         1536,
         false,
         true,
         RenderType.CompositeState.builder()
            .setShaderState(RENDERTYPE_TEXT_SHADER)
            .setTextureState(new RenderStateShard.TextureStateShard(arg0_m595ac420b190211c, TriState.FALSE, false))
            .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
            .setLightmapState(LIGHTMAP)
            .setLayeringState(POLYGON_OFFSET_LAYERING)
            .createCompositeState(false)
      )
   );
   private static final Function<ResourceLocation, RenderType> TEXT_INTENSITY_POLYGON_OFFSET = Util.memoize(
      arg0_mc500aabd700a30c4 -> create(
         "text_intensity_polygon_offset",
         com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP,
         VertexFormat.Mode.QUADS,
         1536,
         false,
         true,
         RenderType.CompositeState.builder()
            .setShaderState(RENDERTYPE_TEXT_INTENSITY_SHADER)
            .setTextureState(new RenderStateShard.TextureStateShard(arg0_mc500aabd700a30c4, TriState.FALSE, false))
            .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
            .setLightmapState(LIGHTMAP)
            .setLayeringState(POLYGON_OFFSET_LAYERING)
            .createCompositeState(false)
      )
   );
   private static final Function<ResourceLocation, RenderType> TEXT_SEE_THROUGH = Util.memoize(
      arg0_m60add41e989dd9a5 -> create(
         "text_see_through",
         com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP,
         VertexFormat.Mode.QUADS,
         1536,
         false,
         false,
         RenderType.CompositeState.builder()
            .setShaderState(RENDERTYPE_TEXT_SEE_THROUGH_SHADER)
            .setTextureState(new RenderStateShard.TextureStateShard(arg0_m60add41e989dd9a5, TriState.FALSE, false))
            .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
            .setLightmapState(LIGHTMAP)
            .setDepthTestState(NO_DEPTH_TEST)
            .setWriteMaskState(COLOR_WRITE)
            .createCompositeState(false)
      )
   );
   private static final RenderType TEXT_BACKGROUND_SEE_THROUGH = create(
      "text_background_see_through",
      com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR_LIGHTMAP,
      VertexFormat.Mode.QUADS,
      1536,
      false,
      true,
      RenderType.CompositeState.builder()
         .setShaderState(RENDERTYPE_TEXT_BACKGROUND_SEE_THROUGH_SHADER)
         .setTextureState(NO_TEXTURE)
         .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
         .setLightmapState(LIGHTMAP)
         .setDepthTestState(NO_DEPTH_TEST)
         .setWriteMaskState(COLOR_WRITE)
         .createCompositeState(false)
   );
   private static final Function<ResourceLocation, RenderType> TEXT_INTENSITY_SEE_THROUGH = Util.memoize(
      arg0_m4e5aba65f78bbf85 -> create(
         "text_intensity_see_through",
         com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP,
         VertexFormat.Mode.QUADS,
         1536,
         false,
         true,
         RenderType.CompositeState.builder()
            .setShaderState(RENDERTYPE_TEXT_INTENSITY_SEE_THROUGH_SHADER)
            .setTextureState(new RenderStateShard.TextureStateShard(arg0_m4e5aba65f78bbf85, TriState.FALSE, false))
            .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
            .setLightmapState(LIGHTMAP)
            .setDepthTestState(NO_DEPTH_TEST)
            .setWriteMaskState(COLOR_WRITE)
            .createCompositeState(false)
      )
   );
   private static final RenderType LIGHTNING = create(
      "lightning",
      com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR,
      VertexFormat.Mode.QUADS,
      1536,
      false,
      true,
      RenderType.CompositeState.builder()
         .setShaderState(RENDERTYPE_LIGHTNING_SHADER)
         .setWriteMaskState(COLOR_DEPTH_WRITE)
         .setTransparencyState(LIGHTNING_TRANSPARENCY)
         .setOutputState(WEATHER_TARGET)
         .createCompositeState(false)
   );
   private static final RenderType DRAGON_RAYS = create(
      "dragon_rays",
      com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR,
      VertexFormat.Mode.TRIANGLES,
      1536,
      false,
      false,
      RenderType.CompositeState.builder()
         .setShaderState(RENDERTYPE_LIGHTNING_SHADER)
         .setWriteMaskState(COLOR_WRITE)
         .setTransparencyState(LIGHTNING_TRANSPARENCY)
         .createCompositeState(false)
   );
   private static final RenderType DRAGON_RAYS_DEPTH = create(
      "dragon_rays_depth",
      com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION,
      VertexFormat.Mode.TRIANGLES,
      1536,
      false,
      false,
      RenderType.CompositeState.builder().setShaderState(POSITION_SHADER).setWriteMaskState(DEPTH_WRITE).createCompositeState(false)
   );
   private static final RenderType TRIPWIRE = create("tripwire", com.mojang.blaze3d.vertex.DefaultVertexFormat.BLOCK, VertexFormat.Mode.QUADS, 1536, true, true, tripwireState());
   private static final RenderType END_PORTAL = create(
      "end_portal",
      com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION,
      VertexFormat.Mode.QUADS,
      1536,
      false,
      false,
      RenderType.CompositeState.builder()
         .setShaderState(RENDERTYPE_END_PORTAL_SHADER)
         .setTextureState(
            RenderStateShard.MultiTextureStateShard.builder()
               .add(TheEndPortalRenderer.END_SKY_LOCATION, false, false)
               .add(TheEndPortalRenderer.END_PORTAL_LOCATION, false, false)
               .build()
         )
         .createCompositeState(false)
   );
   private static final RenderType END_GATEWAY = create(
      "end_gateway",
      com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION,
      VertexFormat.Mode.QUADS,
      1536,
      false,
      false,
      RenderType.CompositeState.builder()
         .setShaderState(RENDERTYPE_END_GATEWAY_SHADER)
         .setTextureState(
            RenderStateShard.MultiTextureStateShard.builder()
               .add(TheEndPortalRenderer.END_SKY_LOCATION, false, false)
               .add(TheEndPortalRenderer.END_PORTAL_LOCATION, false, false)
               .build()
         )
         .createCompositeState(false)
   );
   private static final RenderType FLAT_CLOUDS = createClouds(false, false);
   private static final RenderType CLOUDS = createClouds(false, true);
   private static final RenderType CLOUDS_DEPTH_ONLY = createClouds(true, true);
   public static final RenderType.CompositeRenderType LINES = create(
      "lines",
      com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR_NORMAL,
      VertexFormat.Mode.LINES,
      1536,
      RenderType.CompositeState.builder()
         .setShaderState(RENDERTYPE_LINES_SHADER)
         .setLineState(new RenderStateShard.LineStateShard(OptionalDouble.empty()))
         .setLayeringState(VIEW_OFFSET_Z_LAYERING)
         .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
         .setOutputState(ITEM_ENTITY_TARGET)
         .setWriteMaskState(COLOR_DEPTH_WRITE)
         .setCullState(NO_CULL)
         .createCompositeState(false)
   );
   public static final RenderType.CompositeRenderType SECONDARY_BLOCK_OUTLINE = create(
      "secondary_block_outline",
      com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR_NORMAL,
      VertexFormat.Mode.LINES,
      1536,
      RenderType.CompositeState.builder()
         .setShaderState(RENDERTYPE_LINES_SHADER)
         .setLineState(new RenderStateShard.LineStateShard(OptionalDouble.of(7.0)))
         .setLayeringState(VIEW_OFFSET_Z_LAYERING)
         .setTransparencyState(RenderStateShard.TRANSLUCENT_TRANSPARENCY)
         .setOutputState(ITEM_ENTITY_TARGET)
         .setWriteMaskState(COLOR_WRITE)
         .setCullState(NO_CULL)
         .createCompositeState(false)
   );
   public static final RenderType.CompositeRenderType LINE_STRIP = create(
      "line_strip",
      com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR_NORMAL,
      VertexFormat.Mode.LINE_STRIP,
      1536,
      RenderType.CompositeState.builder()
         .setShaderState(RENDERTYPE_LINES_SHADER)
         .setLineState(new RenderStateShard.LineStateShard(OptionalDouble.empty()))
         .setLayeringState(VIEW_OFFSET_Z_LAYERING)
         .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
         .setOutputState(ITEM_ENTITY_TARGET)
         .setWriteMaskState(COLOR_DEPTH_WRITE)
         .setCullState(NO_CULL)
         .createCompositeState(false)
   );
   private static final Function<Double, RenderType.CompositeRenderType> DEBUG_LINE_STRIP = Util.memoize(
      arg0_m323e0641fda30cbd -> create(
         "debug_line_strip",
         com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR,
         VertexFormat.Mode.DEBUG_LINE_STRIP,
         1536,
         RenderType.CompositeState.builder()
            .setShaderState(POSITION_COLOR_SHADER)
            .setLineState(new RenderStateShard.LineStateShard(OptionalDouble.of(arg0_m323e0641fda30cbd)))
            .setTransparencyState(NO_TRANSPARENCY)
            .setCullState(NO_CULL)
            .createCompositeState(false)
      )
   );
   private static final RenderType.CompositeRenderType DEBUG_FILLED_BOX = create(
      "debug_filled_box",
      com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR,
      VertexFormat.Mode.TRIANGLE_STRIP,
      1536,
      false,
      true,
      RenderType.CompositeState.builder()
         .setShaderState(POSITION_COLOR_SHADER)
         .setLayeringState(VIEW_OFFSET_Z_LAYERING)
         .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
         .createCompositeState(false)
   );
   private static final RenderType.CompositeRenderType DEBUG_QUADS = create(
      "debug_quads",
      com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR,
      VertexFormat.Mode.QUADS,
      1536,
      false,
      true,
      RenderType.CompositeState.builder()
         .setShaderState(POSITION_COLOR_SHADER)
         .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
         .setCullState(NO_CULL)
         .createCompositeState(false)
   );
   private static final RenderType.CompositeRenderType DEBUG_TRIANGLE_FAN = create(
      "debug_triangle_fan",
      com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR,
      VertexFormat.Mode.TRIANGLE_FAN,
      1536,
      false,
      true,
      RenderType.CompositeState.builder()
         .setShaderState(POSITION_COLOR_SHADER)
         .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
         .setCullState(NO_CULL)
         .createCompositeState(false)
   );
   private static final RenderType.CompositeRenderType DEBUG_STRUCTURE_QUADS = create(
      "debug_structure_quads",
      com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR,
      VertexFormat.Mode.QUADS,
      1536,
      false,
      true,
      RenderType.CompositeState.builder()
         .setShaderState(POSITION_COLOR_SHADER)
         .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
         .setCullState(NO_CULL)
         .setDepthTestState(LEQUAL_DEPTH_TEST)
         .setWriteMaskState(COLOR_WRITE)
         .createCompositeState(false)
   );
   private static final RenderType.CompositeRenderType DEBUG_SECTION_QUADS = create(
      "debug_section_quads",
      com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR,
      VertexFormat.Mode.QUADS,
      1536,
      false,
      true,
      RenderType.CompositeState.builder()
         .setShaderState(POSITION_COLOR_SHADER)
         .setLayeringState(VIEW_OFFSET_Z_LAYERING)
         .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
         .setCullState(CULL)
         .createCompositeState(false)
   );
   private static final RenderType WORLD_BORDER_NO_DEPTH_WRITE = createWorldBorder(false);
   private static final RenderType WORLD_BORDER_DEPTH_WRITE = createWorldBorder(true);
   private static final Function<ResourceLocation, RenderType> OPAQUE_PARTICLE = Util.memoize(
      arg0_m731e574648168e68 -> create(
         "opaque_particle",
         com.mojang.blaze3d.vertex.DefaultVertexFormat.PARTICLE,
         VertexFormat.Mode.QUADS,
         1536,
         false,
         false,
         RenderType.CompositeState.builder()
            .setShaderState(PARTICLE_SHADER)
            .setTextureState(new RenderStateShard.TextureStateShard(arg0_m731e574648168e68, TriState.FALSE, false))
            .setLightmapState(LIGHTMAP)
            .setWriteMaskState(COLOR_DEPTH_WRITE)
            .createCompositeState(false)
      )
   );
   private static final Function<ResourceLocation, RenderType> TRANSLUCENT_PARTICLE = Util.memoize(
      arg0_ma21516a66f6b8e9d -> create(
         "translucent_particle",
         com.mojang.blaze3d.vertex.DefaultVertexFormat.PARTICLE,
         VertexFormat.Mode.QUADS,
         1536,
         false,
         false,
         RenderType.CompositeState.builder()
            .setShaderState(PARTICLE_SHADER)
            .setTextureState(new RenderStateShard.TextureStateShard(arg0_ma21516a66f6b8e9d, TriState.FALSE, false))
            .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
            .setOutputState(PARTICLES_TARGET)
            .setLightmapState(LIGHTMAP)
            .setWriteMaskState(COLOR_DEPTH_WRITE)
            .createCompositeState(false)
      )
   );
   private static final Function<ResourceLocation, RenderType> WEATHER_DEPTH_WRITE = createWeather(true);
   private static final Function<ResourceLocation, RenderType> WEATHER_NO_DEPTH_WRITE = createWeather(false);
   private static final RenderType SKY = create(
      "sky",
      com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION,
      VertexFormat.Mode.QUADS,
      1536,
      false,
      false,
      RenderType.CompositeState.builder().setShaderState(POSITION_SHADER).setWriteMaskState(COLOR_WRITE).createCompositeState(false)
   );
   private static final RenderType END_SKY = create(
      "end_sky",
      com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_TEX_COLOR,
      VertexFormat.Mode.QUADS,
      1536,
      false,
      false,
      RenderType.CompositeState.builder()
         .setShaderState(POSITION_TEXTURE_COLOR_SHADER)
         .setTextureState(new RenderStateShard.TextureStateShard(SkyRenderer.END_SKY_LOCATION, TriState.FALSE, false))
         .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
         .setWriteMaskState(COLOR_WRITE)
         .createCompositeState(false)
   );
   private static final RenderType SUNRISE_SUNSET = create(
      "sunrise_sunset",
      com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR,
      VertexFormat.Mode.TRIANGLE_FAN,
      1536,
      false,
      false,
      RenderType.CompositeState.builder()
         .setShaderState(POSITION_COLOR_SHADER)
         .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
         .setWriteMaskState(COLOR_WRITE)
         .createCompositeState(false)
   );
   private static final Function<ResourceLocation, RenderType> HAND_CHAMS = Util.memoize(
      arg0_m098cb05bec8ca0b4 -> create(
         "britva_hand_chams",
         com.mojang.blaze3d.vertex.DefaultVertexFormat.NEW_ENTITY,
         VertexFormat.Mode.QUADS,
         1536,
         true,
         false,
         RenderType.CompositeState.builder()
            .setShaderState(new RenderStateShard.ShaderStateShard(sg.HandChamsShader::getShader))
            .setTextureState(new RenderStateShard.TextureStateShard(arg0_m098cb05bec8ca0b4, TriState.DEFAULT, false))
            .setTransparencyState(NO_TRANSPARENCY)
            .setDepthTestState(LEQUAL_DEPTH_TEST)
            .setCullState(CULL)
            .setWriteMaskState(COLOR_DEPTH_WRITE)
            .createCompositeState(false)
      )
   );
   private static final Function<ResourceLocation, RenderType> HAND_ICE = Util.memoize(
      arg0_m6c010fe1cda7568d -> create(
         "britva_hand_ice",
         com.mojang.blaze3d.vertex.DefaultVertexFormat.NEW_ENTITY,
         VertexFormat.Mode.QUADS,
         1536,
         true,
         false,
         RenderType.CompositeState.builder()
            .setShaderState(new RenderStateShard.ShaderStateShard(sg.IceHandShader::getShader))
            .setTextureState(new RenderStateShard.TextureStateShard(arg0_m6c010fe1cda7568d, TriState.DEFAULT, false))
            .setTransparencyState(NO_TRANSPARENCY)
            .setDepthTestState(LEQUAL_DEPTH_TEST)
            .setCullState(CULL)
            .setWriteMaskState(COLOR_DEPTH_WRITE)
            .createCompositeState(false)
      )
   );
   private static final Function<ResourceLocation, RenderType> BRITVA_CHAMS = Util.memoize(
      arg0_mf881d621134ce1d3 -> create(
         "britva_chams",
         com.mojang.blaze3d.vertex.DefaultVertexFormat.NEW_ENTITY,
         VertexFormat.Mode.QUADS,
         1536,
         true,
         true,
         RenderType.CompositeState.builder()
            .setShaderState(new RenderStateShard.ShaderStateShard(sg.EntityChamsShader::getShader))
            .setTextureState(new RenderStateShard.TextureStateShard(arg0_mf881d621134ce1d3, TriState.FALSE, false))
            .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
            .setLightmapState(LIGHTMAP)
            .setOverlayState(OVERLAY)
            .setDepthTestState(NO_DEPTH_TEST)
            .setCullState(NO_CULL)
            .setWriteMaskState(COLOR_WRITE)
            .createCompositeState(false)
      )
   );
   private static final RenderType JUMP_CIRCLE = create(
      "britva_jump_circle",
      com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_TEX_COLOR,
      VertexFormat.Mode.QUADS,
      1536,
      false,
      true,
      RenderType.CompositeState.builder()
         .setShaderState(new RenderStateShard.ShaderStateShard(sg.JumpBandShader::getShader))
         .setTransparencyState(LIGHTNING_TRANSPARENCY)
         .setDepthTestState(LEQUAL_DEPTH_TEST)
         .setCullState(NO_CULL)
         .setWriteMaskState(COLOR_WRITE)
         .createCompositeState(false)
   );
   private static final RenderType HIT_PARTICLE = create(
      "britva_hit_particle",
      com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_TEX_COLOR,
      VertexFormat.Mode.QUADS,
      1536,
      false,
      true,
      RenderType.CompositeState.builder()
         .setShaderState(POSITION_TEXTURE_COLOR_SHADER)
         .setTextureState(new RenderStateShard.TextureStateShard(HitParticleAtlas.TEXTURE, TriState.TRUE, false))
         .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
         .setDepthTestState(LEQUAL_DEPTH_TEST)
         .setCullState(NO_CULL)
         .setWriteMaskState(COLOR_WRITE)
         .createCompositeState(false)
   );
   private static final RenderType HIT_PARTICLE_GLOW = create(
      "britva_hit_particle_glow",
      com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_TEX_COLOR,
      VertexFormat.Mode.QUADS,
      1536,
      false,
      true,
      RenderType.CompositeState.builder()
         .setShaderState(POSITION_TEXTURE_COLOR_SHADER)
         .setTextureState(new RenderStateShard.TextureStateShard(HitParticleAtlas.TEXTURE, TriState.TRUE, false))
         .setTransparencyState(ADDITIVE_TRANSPARENCY)
         .setDepthTestState(LEQUAL_DEPTH_TEST)
         .setCullState(NO_CULL)
         .setWriteMaskState(COLOR_WRITE)
         .createCompositeState(false)
   );
   private static final RenderType BRITVA_SKIN_PIECES = create(
      "britva_skin_pieces",
      com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR_LIGHTMAP,
      VertexFormat.Mode.QUADS,
      1536,
      false,
      false,
      RenderType.CompositeState.builder()
         .setShaderState(RENDERTYPE_LEASH_SHADER)
         .setLightmapState(LIGHTMAP)
         .setTransparencyState(NO_TRANSPARENCY)
         .setDepthTestState(LEQUAL_DEPTH_TEST)
         .setCullState(NO_CULL)
         .setWriteMaskState(COLOR_DEPTH_WRITE)
         .createCompositeState(false)
   );
   private static final RenderType BRITVA_SKIN_DUST = create(
      "britva_skin_dust",
      com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR_LIGHTMAP,
      VertexFormat.Mode.QUADS,
      1536,
      false,
      false,
      RenderType.CompositeState.builder()
         .setShaderState(RENDERTYPE_LEASH_SHADER)
         .setLightmapState(LIGHTMAP)
         .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
         .setDepthTestState(LEQUAL_DEPTH_TEST)
         .setCullState(NO_CULL)
         .setWriteMaskState(COLOR_WRITE)
         .createCompositeState(false)
   );
   private static final RenderType ABILITY_PREVIEW = create(
      "britva_ability_preview",
      com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR,
      VertexFormat.Mode.QUADS,
      1536,
      false,
      true,
      RenderType.CompositeState.builder()
         .setShaderState(POSITION_COLOR_SHADER)
         .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
         .setDepthTestState(LEQUAL_DEPTH_TEST)
         .setCullState(NO_CULL)
         .setWriteMaskState(COLOR_WRITE)
         .createCompositeState(false)
   );
   private static final RenderType ABILITY_PREVIEW_THROUGH = create(
      "britva_ability_preview_through",
      com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR,
      VertexFormat.Mode.QUADS,
      1536,
      false,
      true,
      RenderType.CompositeState.builder()
         .setShaderState(POSITION_COLOR_SHADER)
         .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
         .setDepthTestState(NO_DEPTH_TEST)
         .setCullState(NO_CULL)
         .setWriteMaskState(COLOR_WRITE)
         .createCompositeState(false)
   );
   private static final RenderType ABILITY_PREVIEW_BEHIND = create(
      "britva_ability_preview_behind",
      com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR,
      VertexFormat.Mode.QUADS,
      1536,
      false,
      true,
      RenderType.CompositeState.builder()
         .setShaderState(POSITION_COLOR_SHADER)
         .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
         .setDepthTestState(GREATER_DEPTH_TEST)
         .setCullState(NO_CULL)
         .setWriteMaskState(COLOR_WRITE)
         .createCompositeState(false)
   );
   private static final RenderType AURORA = create(
      "aurora",
      com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION,
      VertexFormat.Mode.QUADS,
      1536,
      false,
      true,
      RenderType.CompositeState.builder()
         .setShaderState(new RenderStateShard.ShaderStateShard(sg.AuroraShader::getShader))
         .setTextureState(new RenderStateShard.TextureStateShard(sg.AuroraNoiseTexture.TEXTURE_ID, TriState.TRUE, false))
         .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
         .setCullState(NO_CULL)
         .setWriteMaskState(COLOR_WRITE)
         .setOutputState(new RenderStateShard.OutputStateShard("britva_aurora_target", sg.AuroraOverlayTarget::bindOutputTarget, () -> {}))
         .createCompositeState(false)
   );
   private static final RenderType STARS = create(
      "stars",
      com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION,
      VertexFormat.Mode.QUADS,
      1536,
      false,
      false,
      RenderType.CompositeState.builder()
         .setShaderState(POSITION_SHADER)
         .setTransparencyState(OVERLAY_TRANSPARENCY)
         .setWriteMaskState(COLOR_WRITE)
         .createCompositeState(false)
   );
   private static final Function<ResourceLocation, RenderType> CELESTIAL = Util.memoize(
      arg0_mdc39c578b0c17977 -> create(
         "celestial",
         com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_TEX_COLOR,
         VertexFormat.Mode.QUADS,
         1536,
         false,
         false,
         RenderType.CompositeState.builder()
            .setShaderState(POSITION_TEXTURE_COLOR_SHADER)
            .setTextureState(new RenderStateShard.TextureStateShard(arg0_mdc39c578b0c17977, TriState.FALSE, false))
            .setTransparencyState(OVERLAY_TRANSPARENCY)
            .setWriteMaskState(COLOR_WRITE)
            .createCompositeState(false)
      )
   );
   private static final Function<ResourceLocation, RenderType> BLOCK_SCREEN_EFFECT = Util.memoize(
      arg0_m8fb09cffa19c960f -> create(
         "block_screen_effect",
         com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_TEX_COLOR,
         VertexFormat.Mode.QUADS,
         1536,
         false,
         false,
         RenderType.CompositeState.builder()
            .setShaderState(POSITION_TEXTURE_COLOR_SHADER)
            .setTextureState(new RenderStateShard.TextureStateShard(arg0_m8fb09cffa19c960f, TriState.FALSE, false))
            .setDepthTestState(NO_DEPTH_TEST)
            .setWriteMaskState(COLOR_WRITE)
            .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
            .createCompositeState(false)
      )
   );
   private static final Function<ResourceLocation, RenderType> FIRE_SCREEN_EFFECT = Util.memoize(
      arg0_m53656eecd5450dc2 -> create(
         "fire_screen_effect",
         com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_TEX_COLOR,
         VertexFormat.Mode.QUADS,
         1536,
         false,
         false,
         RenderType.CompositeState.builder()
            .setShaderState(POSITION_TEXTURE_COLOR_SHADER)
            .setTextureState(new RenderStateShard.TextureStateShard(arg0_m53656eecd5450dc2, TriState.FALSE, false))
            .setDepthTestState(NO_DEPTH_TEST)
            .setWriteMaskState(COLOR_WRITE)
            .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
            .createCompositeState(false)
      )
   );
   private static final RenderType.CompositeRenderType GUI = create(
      "gui",
      com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR,
      VertexFormat.Mode.QUADS,
      786432,
      RenderType.CompositeState.builder()
         .setShaderState(RENDERTYPE_GUI_SHADER)
         .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
         .setDepthTestState(LEQUAL_DEPTH_TEST)
         .createCompositeState(false)
   );
   private static final RenderType.CompositeRenderType GUI_OVERLAY = create(
      "gui_overlay",
      com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR,
      VertexFormat.Mode.QUADS,
      1536,
      RenderType.CompositeState.builder()
         .setShaderState(RENDERTYPE_GUI_OVERLAY_SHADER)
         .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
         .setDepthTestState(NO_DEPTH_TEST)
         .setWriteMaskState(COLOR_WRITE)
         .createCompositeState(false)
   );
   private static final Function<ResourceLocation, RenderType> GUI_TEXTURED_OVERLAY = Util.memoize(
      arg0_mc79ceb50fe1dc1c4 -> create(
         "gui_textured_overlay",
         com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_TEX_COLOR,
         VertexFormat.Mode.QUADS,
         1536,
         RenderType.CompositeState.builder()
            .setTextureState(new RenderStateShard.TextureStateShard(arg0_mc79ceb50fe1dc1c4, TriState.DEFAULT, false))
            .setShaderState(POSITION_TEXTURE_COLOR_SHADER)
            .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
            .setDepthTestState(NO_DEPTH_TEST)
            .setWriteMaskState(COLOR_WRITE)
            .createCompositeState(false)
      )
   );
   private static final Function<ResourceLocation, RenderType> GUI_OPAQUE_TEXTURED_BACKGROUND = Util.memoize(
      arg0_m7b1f68b2ccc9b5f7 -> create(
         "gui_opaque_textured_background",
         com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_TEX_COLOR,
         VertexFormat.Mode.QUADS,
         786432,
         RenderType.CompositeState.builder()
            .setTextureState(new RenderStateShard.TextureStateShard(arg0_m7b1f68b2ccc9b5f7, TriState.FALSE, false))
            .setShaderState(POSITION_TEXTURE_COLOR_SHADER)
            .setTransparencyState(NO_TRANSPARENCY)
            .setDepthTestState(LEQUAL_DEPTH_TEST)
            .createCompositeState(false)
      )
   );
   private static final RenderType.CompositeRenderType GUI_NAUSEA_OVERLAY = create(
      "gui_nausea_overlay",
      com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_TEX_COLOR,
      VertexFormat.Mode.QUADS,
      1536,
      RenderType.CompositeState.builder()
         .setTextureState(new RenderStateShard.TextureStateShard(Gui.NAUSEA_LOCATION, TriState.DEFAULT, false))
         .setShaderState(POSITION_TEXTURE_COLOR_SHADER)
         .setTransparencyState(NAUSEA_OVERLAY_TRANSPARENCY)
         .setDepthTestState(NO_DEPTH_TEST)
         .setWriteMaskState(COLOR_WRITE)
         .createCompositeState(false)
   );
   private static final RenderType.CompositeRenderType GUI_TEXT_HIGHLIGHT = create(
      "gui_text_highlight",
      com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR,
      VertexFormat.Mode.QUADS,
      1536,
      RenderType.CompositeState.builder()
         .setShaderState(RENDERTYPE_GUI_TEXT_HIGHLIGHT_SHADER)
         .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
         .setDepthTestState(NO_DEPTH_TEST)
         .setColorLogicState(OR_REVERSE_COLOR_LOGIC)
         .createCompositeState(false)
   );
   private static final RenderType.CompositeRenderType GUI_GHOST_RECIPE_OVERLAY = create(
      "gui_ghost_recipe_overlay",
      com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR,
      VertexFormat.Mode.QUADS,
      1536,
      RenderType.CompositeState.builder()
         .setShaderState(RENDERTYPE_GUI_GHOST_RECIPE_OVERLAY_SHADER)
         .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
         .setDepthTestState(GREATER_DEPTH_TEST)
         .setWriteMaskState(COLOR_WRITE)
         .createCompositeState(false)
   );
   private static final Function<ResourceLocation, RenderType> GUI_TEXTURED = Util.memoize(
      arg0_m88f3de2d378ee706 -> create(
         "gui_textured",
         com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_TEX_COLOR,
         VertexFormat.Mode.QUADS,
         786432,
         RenderType.CompositeState.builder()
            .setTextureState(new RenderStateShard.TextureStateShard(arg0_m88f3de2d378ee706, TriState.FALSE, false))
            .setShaderState(POSITION_TEXTURE_COLOR_SHADER)
            .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
            .setDepthTestState(LEQUAL_DEPTH_TEST)
            .createCompositeState(false)
      )
   );
   private static final Function<ResourceLocation, RenderType> VIGNETTE = Util.memoize(
      arg0_m65bf12e84e4b1f39 -> create(
         "vignette",
         com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_TEX_COLOR,
         VertexFormat.Mode.QUADS,
         786432,
         RenderType.CompositeState.builder()
            .setTextureState(new RenderStateShard.TextureStateShard(arg0_m65bf12e84e4b1f39, TriState.DEFAULT, false))
            .setShaderState(POSITION_TEXTURE_COLOR_SHADER)
            .setTransparencyState(VIGNETTE_TRANSPARENCY)
            .setDepthTestState(NO_DEPTH_TEST)
            .setWriteMaskState(COLOR_WRITE)
            .createCompositeState(false)
      )
   );
   private static final Function<ResourceLocation, RenderType> CROSSHAIR = Util.memoize(
      arg0_m98d6b25d0e4cf9be -> create(
         "crosshair",
         com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_TEX_COLOR,
         VertexFormat.Mode.QUADS,
         786432,
         RenderType.CompositeState.builder()
            .setTextureState(new RenderStateShard.TextureStateShard(arg0_m98d6b25d0e4cf9be, TriState.FALSE, false))
            .setShaderState(POSITION_TEXTURE_COLOR_SHADER)
            .setTransparencyState(CROSSHAIR_TRANSPARENCY)
            .createCompositeState(false)
      )
   );
   private static final RenderType.CompositeRenderType MOJANG_LOGO = create(
      "mojang_logo",
      com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_TEX_COLOR,
      VertexFormat.Mode.QUADS,
      786432,
      RenderType.CompositeState.builder()
         .setTextureState(new RenderStateShard.TextureStateShard(LoadingOverlay.MOJANG_STUDIOS_LOGO_LOCATION, TriState.DEFAULT, false))
         .setShaderState(POSITION_TEXTURE_COLOR_SHADER)
         .setTransparencyState(MOJANG_LOGO_TRANSPARENCY)
         .setDepthTestState(NO_DEPTH_TEST)
         .setWriteMaskState(COLOR_WRITE)
         .createCompositeState(false)
   );
   private static final ImmutableList<RenderType> CHUNK_BUFFER_LAYERS = ImmutableList.of(solid(), cutoutMipped(), cutout(), translucent(), tripwire());
   private final VertexFormat format;
   private final VertexFormat.Mode mode;
   private final int bufferSize;
   private final boolean affectsCrumbling;
   private final boolean sortOnUpload;

   private static Function<ResourceLocation, RenderType> createWeather(boolean arg0_m827897da136f560c) {
      return Util.memoize(
         arg1_m260a0b005a093eb1 -> create(
            "weather",
            com.mojang.blaze3d.vertex.DefaultVertexFormat.PARTICLE,
            VertexFormat.Mode.QUADS,
            1536,
            false,
            false,
            RenderType.CompositeState.builder()
               .setShaderState(PARTICLE_SHADER)
               .setTextureState(new RenderStateShard.TextureStateShard(arg1_m260a0b005a093eb1, TriState.FALSE, false))
               .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
               .setOutputState(WEATHER_TARGET)
               .setLightmapState(LIGHTMAP)
               .setWriteMaskState(arg0_m827897da136f560c ? COLOR_DEPTH_WRITE : COLOR_WRITE)
               .setCullState(NO_CULL)
               .createCompositeState(false)
         )
      );
   }

   public static RenderType handChams(ResourceLocation arg0_m55c612187ee22c01) {
      return HAND_CHAMS.apply(arg0_m55c612187ee22c01);
   }

   public static RenderType mojangLogo() {
      return MOJANG_LOGO;
   }

   public static RenderType armorEntityGlint() {
      return ARMOR_ENTITY_GLINT;
   }

   public static RenderType textBackground() {
      return TEXT_BACKGROUND;
   }

   public boolean affectsCrumbling() {
      return this.affectsCrumbling;
   }

   public static RenderType entityCutoutNoCullZOffset(ResourceLocation arg0_m1f17e193f66cb5e0, boolean arg1_m1f17e193f66cb5e0) {
      return ENTITY_CUTOUT_NO_CULL_Z_OFFSET.apply(arg0_m1f17e193f66cb5e0, arg1_m1f17e193f66cb5e0);
   }

   public static RenderType lineStrip() {
      return LINE_STRIP;
   }

   private static RenderType.CompositeState translucentMovingBlockState() {
      return RenderType.CompositeState.builder()
         .setLightmapState(LIGHTMAP)
         .setShaderState(RENDERTYPE_TRANSLUCENT_MOVING_BLOCK_SHADER)
         .setTextureState(BLOCK_SHEET_MIPPED)
         .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
         .setOutputState(ITEM_ENTITY_TARGET)
         .createCompositeState(true);
   }

   public static RenderType translucent() {
      return TRANSLUCENT;
   }

   public static RenderType outline(ResourceLocation arg0_m5dc0d1a774a88145) {
      return RenderType.CompositeRenderType.OUTLINE.apply(arg0_m5dc0d1a774a88145, NO_CULL);
   }

   public static RenderType textSeeThrough(ResourceLocation arg0_m9d1262b2f9f6a095) {
      return TEXT_SEE_THROUGH.apply(arg0_m9d1262b2f9f6a095);
   }

   public static List<RenderType> chunkBufferLayers() {
      return CHUNK_BUFFER_LAYERS;
   }

   public static RenderType entitySolid(ResourceLocation arg0_m8f54a189c7974c5a) {
      return ENTITY_SOLID.apply(arg0_m8f54a189c7974c5a);
   }

   public static RenderType glint() {
      return GLINT;
   }

   public static RenderType crumbling(ResourceLocation arg0_mfc1bc6acef9d99a5) {
      return CRUMBLING.apply(arg0_mfc1bc6acef9d99a5);
   }

   public boolean isOutline() {
      return false;
   }

   public static RenderType vignette(ResourceLocation arg0_m7b71c2f0bf52215e) {
      return VIGNETTE.apply(arg0_m7b71c2f0bf52215e);
   }

   public static RenderType celestial(ResourceLocation arg0_md1fc23ddd679aafb) {
      return CELESTIAL.apply(arg0_md1fc23ddd679aafb);
   }

   public static RenderType guiGhostRecipeOverlay() {
      return GUI_GHOST_RECIPE_OVERLAY;
   }

   public static RenderType endSky() {
      return END_SKY;
   }

   private static RenderType createWorldBorder(boolean arg0_m832435a49d32b604) {
      return create(
         "world_border",
         com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_TEX,
         VertexFormat.Mode.QUADS,
         1536,
         false,
         false,
         RenderType.CompositeState.builder()
            .setShaderState(POSITION_TEX_SHADER)
            .setTextureState(new RenderStateShard.TextureStateShard(WorldBorderRenderer.FORCEFIELD_LOCATION, TriState.FALSE, false))
            .setTransparencyState(OVERLAY_TRANSPARENCY)
            .setLightmapState(LIGHTMAP)
            .setOutputState(WEATHER_TARGET)
            .setWriteMaskState(arg0_m832435a49d32b604 ? COLOR_DEPTH_WRITE : COLOR_WRITE)
            .setLayeringState(WORLD_BORDER_LAYERING)
            .setCullState(NO_CULL)
            .createCompositeState(false)
      );
   }

   public static RenderType lines() {
      return LINES;
   }

   public boolean canConsolidateConsecutiveGeometry() {
      return !this.mode.connectedPrimitives;
   }

   public static RenderType guiOpaqueTexturedBackground(ResourceLocation arg0_ma98b7ebd6dd02af3) {
      return GUI_OPAQUE_TEXTURED_BACKGROUND.apply(arg0_ma98b7ebd6dd02af3);
   }

   public VertexFormat format() {
      return this.format;
   }

   public static RenderType worldBorder(boolean arg0_m4cc91ca8982b3793) {
      return arg0_m4cc91ca8982b3793 ? WORLD_BORDER_DEPTH_WRITE : WORLD_BORDER_NO_DEPTH_WRITE;
   }

   private static RenderType.CompositeRenderType createClouds(boolean arg0_m1aae7f409ab542bf, boolean arg1_m1aae7f409ab542bf) {
      return create(
         "clouds",
         com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR,
         VertexFormat.Mode.QUADS,
         786432,
         false,
         false,
         RenderType.CompositeState.builder()
            .setShaderState(RENDERTYPE_CLOUDS_SHADER)
            .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
            .setCullState(arg1_m1aae7f409ab542bf ? CULL : NO_CULL)
            .setWriteMaskState(arg0_m1aae7f409ab542bf ? DEPTH_WRITE : COLOR_DEPTH_WRITE)
            .setOutputState(CLOUDS_TARGET)
            .createCompositeState(true)
      );
   }

   public static RenderType dragonRaysDepth() {
      return DRAGON_RAYS_DEPTH;
   }

   public static RenderType.CompositeRenderType create(
      String arg0_m1dc896b21fde5b99,
      VertexFormat arg1_m1dc896b21fde5b99,
      VertexFormat.Mode arg2_m1dc896b21fde5b99,
      int arg3_m1dc896b21fde5b99,
      boolean arg4_m1dc896b21fde5b99,
      boolean arg5_m1dc896b21fde5b99,
      RenderType.CompositeState arg6_m1dc896b21fde5b99
   ) {
      return new RenderType.CompositeRenderType(
         arg0_m1dc896b21fde5b99,
         arg1_m1dc896b21fde5b99,
         arg2_m1dc896b21fde5b99,
         arg3_m1dc896b21fde5b99,
         arg4_m1dc896b21fde5b99,
         arg5_m1dc896b21fde5b99,
         arg6_m1dc896b21fde5b99
      );
   }

   public static RenderType forceTranslucent(RenderType arg0_m95e7c45387067255) {
      if (arg0_m95e7c45387067255 instanceof RenderType.CompositeRenderType local1_1_m95e7c45387067255) {
         RenderType local2_4_m95e7c45387067255 = FORCED_TRANSLUCENT.get(arg0_m95e7c45387067255);
         if (local2_4_m95e7c45387067255 != null) {
            return local2_4_m95e7c45387067255;
         }

         RenderType.CompositeState local3_6_m95e7c45387067255 = local1_1_m95e7c45387067255.state();
         RenderType.CompositeState local4_7_m95e7c45387067255 = RenderType.CompositeState.builder()
            .setTextureState(local3_6_m95e7c45387067255.textureState)
            .setShaderState(local3_6_m95e7c45387067255.shaderState)
            .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
            .setDepthTestState(local3_6_m95e7c45387067255.depthTestState)
            .setCullState(local3_6_m95e7c45387067255.cullState)
            .setLightmapState(local3_6_m95e7c45387067255.lightmapState)
            .setOverlayState(local3_6_m95e7c45387067255.overlayState)
            .setLayeringState(local3_6_m95e7c45387067255.layeringState)
            .setOutputState(local3_6_m95e7c45387067255.outputState)
            .setTexturingState(local3_6_m95e7c45387067255.texturingState)
            .setWriteMaskState(local3_6_m95e7c45387067255.writeMaskState)
            .setLineState(local3_6_m95e7c45387067255.lineState)
            .setColorLogicState(local3_6_m95e7c45387067255.colorLogicState)
            .createCompositeState(local3_6_m95e7c45387067255.outlineProperty);
         RenderType local5_8_m95e7c45387067255 = create(
            arg0_m95e7c45387067255.toString() + "_forced_translucent",
            arg0_m95e7c45387067255.format(),
            arg0_m95e7c45387067255.mode(),
            arg0_m95e7c45387067255.bufferSize(),
            arg0_m95e7c45387067255.affectsCrumbling,
            arg0_m95e7c45387067255.sortOnUpload,
            local4_7_m95e7c45387067255
         );
         FORCED_TRANSLUCENT.put(arg0_m95e7c45387067255, local5_8_m95e7c45387067255);
         return local5_8_m95e7c45387067255;
      } else {
         return arg0_m95e7c45387067255;
      }
   }

   public VertexFormat.Mode mode() {
      return this.mode;
   }

   public static RenderType entityCutoutNoCull(ResourceLocation arg0_m8a5354f18e5ad5ac, boolean arg1_m8a5354f18e5ad5ac) {
      return ENTITY_CUTOUT_NO_CULL.apply(arg0_m8a5354f18e5ad5ac, arg1_m8a5354f18e5ad5ac);
   }

   public static Optional<ResourceLocation> extractCutoutTexture(RenderType arg0_mce68043b5128f252) {
      return arg0_mce68043b5128f252 instanceof RenderType.CompositeRenderType local1_1_mce68043b5128f252
         ? local1_1_mce68043b5128f252.state().textureState.cutoutTexture()
         : Optional.empty();
   }

   public static RenderType abilityPreview() {
      return ABILITY_PREVIEW;
   }

   public static RenderType secondaryBlockOutline() {
      return SECONDARY_BLOCK_OUTLINE;
   }

   public static RenderType britvaChams(ResourceLocation arg0_m08993f06ae36a203) {
      return BRITVA_CHAMS.apply(arg0_m08993f06ae36a203);
   }

   public static RenderType opaqueParticle(ResourceLocation arg0_m4fea4bf5895e1ade) {
      return OPAQUE_PARTICLE.apply(arg0_m4fea4bf5895e1ade);
   }

   public static RenderType hitParticle() {
      return HIT_PARTICLE;
   }

   public static RenderType cloudsDepthOnly() {
      return CLOUDS_DEPTH_ONLY;
   }

   public static RenderType armorCutoutNoCull(ResourceLocation arg0_mf1d3205995537839) {
      return ARMOR_CUTOUT_NO_CULL.apply(arg0_mf1d3205995537839);
   }

   public static RenderType tripwire() {
      return TRIPWIRE;
   }

   public static RenderType entityTranslucentEmissive(ResourceLocation arg0_ma6fa4e329dcf54df, boolean arg1_ma6fa4e329dcf54df) {
      return ENTITY_TRANSLUCENT_EMISSIVE.apply(arg0_ma6fa4e329dcf54df, arg1_ma6fa4e329dcf54df);
   }

   public static RenderType gui() {
      return GUI;
   }

   public static RenderType britvaSkinPieces() {
      return BRITVA_SKIN_PIECES;
   }

   public static RenderType cutout() {
      return CUTOUT;
   }

   public static RenderType armorTranslucent(ResourceLocation arg0_md608f0fe62a66ffc) {
      return ARMOR_TRANSLUCENT.apply(arg0_md608f0fe62a66ffc);
   }

   public static RenderType entityDecal(ResourceLocation arg0_m0f504d8de17af6f4) {
      return ENTITY_DECAL.apply(arg0_m0f504d8de17af6f4);
   }

   public static RenderType text(ResourceLocation arg0_m87722bba41d41fc5) {
      return TEXT.apply(arg0_m87722bba41d41fc5);
   }

   public static RenderType breezeEyes(ResourceLocation arg0_me9e6ee0fff15cb6b) {
      return ENTITY_TRANSLUCENT_EMISSIVE.apply(arg0_me9e6ee0fff15cb6b, false);
   }

   public static RenderType jumpCircle() {
      return JUMP_CIRCLE;
   }

   public static RenderType waterMask() {
      return WATER_MASK;
   }

   public static RenderType textBackgroundSeeThrough() {
      return TEXT_BACKGROUND_SEE_THROUGH;
   }

   public static RenderType debugFilledBox() {
      return DEBUG_FILLED_BOX;
   }

   public static RenderType aurora() {
      return AURORA;
   }

   public static RenderType textPolygonOffset(ResourceLocation arg0_m04830bdff55b205e) {
      return TEXT_POLYGON_OFFSET.apply(arg0_m04830bdff55b205e);
   }

   public static RenderType entityCutoutNoCullZOffset(ResourceLocation arg0_ma80134cd9b1ae2f0) {
      return entityCutoutNoCullZOffset(arg0_ma80134cd9b1ae2f0, true);
   }

   public static RenderType itemEntityTranslucentCull(ResourceLocation arg0_m2e72ba1d04d7cece) {
      return ITEM_ENTITY_TRANSLUCENT_CULL.apply(arg0_m2e72ba1d04d7cece);
   }

   public static RenderType handIce(ResourceLocation arg0_m22997770ed20d2d7) {
      return HAND_ICE.apply(arg0_m22997770ed20d2d7);
   }

   public static RenderType entityCutout(ResourceLocation arg0_maec4105a9e4dfa96) {
      return ENTITY_CUTOUT.apply(arg0_maec4105a9e4dfa96);
   }

   public static RenderType flatClouds() {
      return FLAT_CLOUDS;
   }

   public static RenderType entityCutoutNoCull(ResourceLocation arg0_mc34e59e0d7b90279) {
      return entityCutoutNoCull(arg0_mc34e59e0d7b90279, true);
   }

   public static RenderType debugTriangleFan() {
      return DEBUG_TRIANGLE_FAN;
   }

   public void draw(MeshData arg0_m127a6af0b084139c) {
      this.setupRenderState();
      com.mojang.blaze3d.vertex.BufferUploader.drawWithShader(arg0_m127a6af0b084139c);
      this.clearRenderState();
   }

   public RenderType(
      String arg0_m47977640bafa4a1e,
      VertexFormat arg1_m47977640bafa4a1e,
      VertexFormat.Mode arg2_m47977640bafa4a1e,
      int arg3_m47977640bafa4a1e,
      boolean arg4_m47977640bafa4a1e,
      boolean arg5_m47977640bafa4a1e,
      Runnable arg6_m47977640bafa4a1e,
      Runnable arg7_m47977640bafa4a1e
   ) {
      super(arg0_m47977640bafa4a1e, arg6_m47977640bafa4a1e, arg7_m47977640bafa4a1e);
      this.format = arg1_m47977640bafa4a1e;
      this.mode = arg2_m47977640bafa4a1e;
      this.bufferSize = arg3_m47977640bafa4a1e;
      this.affectsCrumbling = arg4_m47977640bafa4a1e;
      this.sortOnUpload = arg5_m47977640bafa4a1e;
   }

   public static RenderType weather(ResourceLocation arg0_m63299cdf4bf457c7, boolean arg1_m63299cdf4bf457c7) {
      return (arg1_m63299cdf4bf457c7 ? WEATHER_DEPTH_WRITE : WEATHER_NO_DEPTH_WRITE).apply(arg0_m63299cdf4bf457c7);
   }

   public static RenderType crosshair(ResourceLocation arg0_m5d65fd3f669c36a7) {
      return CROSSHAIR.apply(arg0_m5d65fd3f669c36a7);
   }

   public boolean sortOnUpload() {
      return this.sortOnUpload;
   }

   public static RenderType entitySolidZOffsetForward(ResourceLocation arg0_mbbf927b745b65789) {
      return ENTITY_SOLID_Z_OFFSET_FORWARD.apply(arg0_mbbf927b745b65789);
   }

   public static RenderType asItemTranslucent(RenderType arg0_m2ba5c12b2e01549b) {
      Optional<ResourceLocation> local1_1_m2ba5c12b2e01549b = extractCutoutTexture(arg0_m2ba5c12b2e01549b);
      return local1_1_m2ba5c12b2e01549b.map(RenderType::itemEntityTranslucentCull).orElse(arg0_m2ba5c12b2e01549b);
   }

   public static RenderType dragonExplosionAlpha(ResourceLocation arg0_mfb3ab03343d7f3e2) {
      return DRAGON_EXPLOSION_ALPHA.apply(arg0_mfb3ab03343d7f3e2);
   }

   public static RenderType britvaSkinDust() {
      return BRITVA_SKIN_DUST;
   }

   public static RenderType endPortal() {
      return END_PORTAL;
   }

   public static RenderType textIntensity(ResourceLocation arg0_m969920dad0f8104d) {
      return TEXT_INTENSITY.apply(arg0_m969920dad0f8104d);
   }

   public static RenderType translucentMovingBlock() {
      return TRANSLUCENT_MOVING_BLOCK;
   }

   public static RenderType entityTranslucent(ResourceLocation arg0_m82c8a26582bf5a58) {
      return entityTranslucent(arg0_m82c8a26582bf5a58, true);
   }

   public static RenderType abilityPreviewThroughWalls() {
      return ABILITY_PREVIEW_THROUGH;
   }

   private static RenderType.CompositeState tripwireState() {
      return RenderType.CompositeState.builder()
         .setLightmapState(LIGHTMAP)
         .setShaderState(RENDERTYPE_TRIPWIRE_SHADER)
         .setTextureState(BLOCK_SHEET_MIPPED)
         .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
         .setOutputState(WEATHER_TARGET)
         .createCompositeState(true);
   }

   public static RenderType cutoutMipped() {
      return CUTOUT_MIPPED;
   }

   public Optional<RenderType> outline() {
      return Optional.empty();
   }

   public static RenderType entityShadow(ResourceLocation arg0_me94a50add1e97db1) {
      return ENTITY_SHADOW.apply(arg0_me94a50add1e97db1);
   }

   public static RenderType leash() {
      return LEASH;
   }

   public static RenderType debugQuads() {
      return DEBUG_QUADS;
   }

   public static RenderType dragonRays() {
      return DRAGON_RAYS;
   }

   public static RenderType glintTranslucent() {
      return GLINT_TRANSLUCENT;
   }

   public static RenderType fireScreenEffect(ResourceLocation arg0_m06f953877a9c47ac) {
      return FIRE_SCREEN_EFFECT.apply(arg0_m06f953877a9c47ac);
   }

   public static RenderType guiNauseaOverlay() {
      return GUI_NAUSEA_OVERLAY;
   }

   public static RenderType guiTexturedOverlay(ResourceLocation arg0_m7ffbf1378b1b11f3) {
      return GUI_TEXTURED_OVERLAY.apply(arg0_m7ffbf1378b1b11f3);
   }

   public static RenderType abilityPreviewBehind() {
      return ABILITY_PREVIEW_BEHIND;
   }

   public static RenderType guiOverlay() {
      return GUI_OVERLAY;
   }

   public static RenderType debugLineStrip(double arg0_mb9f3506eac93a39e) {
      return DEBUG_LINE_STRIP.apply(arg0_mb9f3506eac93a39e);
   }

   public static RenderType translucentParticle(ResourceLocation arg0_m049daf8e270b117c) {
      return TRANSLUCENT_PARTICLE.apply(arg0_m049daf8e270b117c);
   }

   public static RenderType textIntensitySeeThrough(ResourceLocation arg0_m10ec927704c0f665) {
      return TEXT_INTENSITY_SEE_THROUGH.apply(arg0_m10ec927704c0f665);
   }

   public static RenderType endGateway() {
      return END_GATEWAY;
   }

   @Override
   public String toString() {
      return this.name;
   }

   public static RenderType sunriseSunset() {
      return SUNRISE_SUNSET;
   }

   public static RenderType createArmorDecalCutoutNoCull(ResourceLocation arg0_m53efb9924bb738b4) {
      return createArmorCutoutNoCull("armor_decal_cutout_no_cull", arg0_m53efb9924bb738b4, true);
   }

   public static RenderType solid() {
      return SOLID;
   }

   static RenderType.CompositeRenderType create(
      String arg0_m839851db8e237b07,
      VertexFormat arg1_m839851db8e237b07,
      VertexFormat.Mode arg2_m839851db8e237b07,
      int arg3_m839851db8e237b07,
      RenderType.CompositeState arg4_m839851db8e237b07
   ) {
      return create(arg0_m839851db8e237b07, arg1_m839851db8e237b07, arg2_m839851db8e237b07, arg3_m839851db8e237b07, false, false, arg4_m839851db8e237b07);
   }

   public static RenderType entityNoOutline(ResourceLocation arg0_mb08e7965a9886910) {
      return ENTITY_NO_OUTLINE.apply(arg0_mb08e7965a9886910);
   }

   public static RenderType debugStructureQuads() {
      return DEBUG_STRUCTURE_QUADS;
   }

   private static RenderType.CompositeRenderType createArmorCutoutNoCull(
      String arg0_m49925b46b8b3a82a, ResourceLocation arg1_m49925b46b8b3a82a, boolean arg2_m49925b46b8b3a82a
   ) {
      RenderType.CompositeState local3_3_m49925b46b8b3a82a = RenderType.CompositeState.builder()
         .setShaderState(RENDERTYPE_ARMOR_CUTOUT_NO_CULL_SHADER)
         .setTextureState(new RenderStateShard.TextureStateShard(arg1_m49925b46b8b3a82a, TriState.FALSE, false))
         .setTransparencyState(NO_TRANSPARENCY)
         .setCullState(NO_CULL)
         .setLightmapState(LIGHTMAP)
         .setOverlayState(OVERLAY)
         .setLayeringState(VIEW_OFFSET_Z_LAYERING)
         .setDepthTestState(arg2_m49925b46b8b3a82a ? EQUAL_DEPTH_TEST : LEQUAL_DEPTH_TEST)
         .createCompositeState(true);
      return create(arg0_m49925b46b8b3a82a, com.mojang.blaze3d.vertex.DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 1536, true, false, local3_3_m49925b46b8b3a82a);
   }

   public static RenderType stars() {
      return STARS;
   }

   public static RenderType sky() {
      return SKY;
   }

   @Nullable
   public ResourceLocation britvaTexture() {
      return null;
   }

   public static RenderType guiTextHighlight() {
      return GUI_TEXT_HIGHLIGHT;
   }

   public static RenderType beaconBeam(ResourceLocation arg0_md37735aae10c76e4, boolean arg1_md37735aae10c76e4) {
      return BEACON_BEAM.apply(arg0_md37735aae10c76e4, arg1_md37735aae10c76e4);
   }

   public static RenderType hitParticleGlow() {
      return HIT_PARTICLE_GLOW;
   }

   public static RenderType textIntensityPolygonOffset(ResourceLocation arg0_mb38355caec3e103f) {
      return TEXT_INTENSITY_POLYGON_OFFSET.apply(arg0_mb38355caec3e103f);
   }

   public static RenderType guiTextured(ResourceLocation arg0_m93381942410ef6b8) {
      return GUI_TEXTURED.apply(arg0_m93381942410ef6b8);
   }

   private static RenderType.CompositeState translucentState(RenderStateShard.ShaderStateShard arg0_m885786d815c54804) {
      return RenderType.CompositeState.builder()
         .setLightmapState(LIGHTMAP)
         .setShaderState(arg0_m885786d815c54804)
         .setTextureState(BLOCK_SHEET_MIPPED)
         .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
         .setOutputState(TRANSLUCENT_TARGET)
         .createCompositeState(true);
   }

   public static RenderType debugSectionQuads() {
      return DEBUG_SECTION_QUADS;
   }

   public static RenderType entityTranslucentEmissive(ResourceLocation arg0_ma25000d70ed11082) {
      return entityTranslucentEmissive(arg0_ma25000d70ed11082, true);
   }

   public static RenderType blockScreenEffect(ResourceLocation arg0_mf8478b8d05c11d75) {
      return BLOCK_SCREEN_EFFECT.apply(arg0_mf8478b8d05c11d75);
   }

   public static RenderType eyes(ResourceLocation arg0_m3c0751661be2ce53) {
      return EYES.apply(arg0_m3c0751661be2ce53, TRANSLUCENT_TRANSPARENCY);
   }

   public static RenderType entityTranslucent(ResourceLocation arg0_m3171bafa16812e52, boolean arg1_m3171bafa16812e52) {
      return ENTITY_TRANSLUCENT.apply(arg0_m3171bafa16812e52, arg1_m3171bafa16812e52);
   }

   public static RenderType entityGlint() {
      return ENTITY_GLINT;
   }

   public static RenderType breezeWind(ResourceLocation arg0_m2556f1aa00a0a494, float arg1_m2556f1aa00a0a494, float arg2_m2556f1aa00a0a494) {
      return create(
         "breeze_wind",
         com.mojang.blaze3d.vertex.DefaultVertexFormat.NEW_ENTITY,
         VertexFormat.Mode.QUADS,
         1536,
         false,
         true,
         RenderType.CompositeState.builder()
            .setShaderState(RENDERTYPE_BREEZE_WIND_SHADER)
            .setTextureState(new RenderStateShard.TextureStateShard(arg0_m2556f1aa00a0a494, TriState.FALSE, false))
            .setTexturingState(new RenderStateShard.OffsetTexturingStateShard(arg1_m2556f1aa00a0a494, arg2_m2556f1aa00a0a494))
            .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
            .setCullState(NO_CULL)
            .setLightmapState(LIGHTMAP)
            .setOverlayState(NO_OVERLAY)
            .createCompositeState(false)
      );
   }

   public static RenderType clouds() {
      return CLOUDS;
   }

   public int bufferSize() {
      return this.bufferSize;
   }

   public static RenderType energySwirl(ResourceLocation arg0_m57b4670faf25c731, float arg1_m57b4670faf25c731, float arg2_m57b4670faf25c731) {
      return create(
         "energy_swirl",
         com.mojang.blaze3d.vertex.DefaultVertexFormat.NEW_ENTITY,
         VertexFormat.Mode.QUADS,
         1536,
         false,
         true,
         RenderType.CompositeState.builder()
            .setShaderState(RENDERTYPE_ENERGY_SWIRL_SHADER)
            .setTextureState(new RenderStateShard.TextureStateShard(arg0_m57b4670faf25c731, TriState.FALSE, false))
            .setTexturingState(new RenderStateShard.OffsetTexturingStateShard(arg1_m57b4670faf25c731, arg2_m57b4670faf25c731))
            .setTransparencyState(ADDITIVE_TRANSPARENCY)
            .setCullState(NO_CULL)
            .setLightmapState(LIGHTMAP)
            .setOverlayState(OVERLAY)
            .createCompositeState(false)
      );
   }

   public static RenderType entitySmoothCutout(ResourceLocation arg0_m67d838edab3416de) {
      return ENTITY_SMOOTH_CUTOUT.apply(arg0_m67d838edab3416de);
   }

   public static RenderType lightning() {
      return LIGHTNING;
   }

   @OnlyIn(Dist.CLIENT)
   static final class CompositeRenderType extends RenderType {
      static final BiFunction<ResourceLocation, RenderStateShard.CullStateShard, RenderType> OUTLINE = Util.memoize(
         (arg0_mf01ecc26d9108816, arg1_mf01ecc26d9108816) -> RenderType.create(
            "outline",
            com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_TEX_COLOR,
            VertexFormat.Mode.QUADS,
            1536,
            RenderType.CompositeState.builder()
               .setShaderState(RENDERTYPE_OUTLINE_SHADER)
               .setTextureState(new RenderStateShard.TextureStateShard(arg0_mf01ecc26d9108816, TriState.FALSE, false))
               .setCullState(arg1_mf01ecc26d9108816)
               .setDepthTestState(NO_DEPTH_TEST)
               .setOutputState(OUTLINE_TARGET)
               .createCompositeState(RenderType.OutlineProperty.IS_OUTLINE)
         )
      );
      private final RenderType.CompositeState state;
      private final Optional<RenderType> outline;
      private final boolean isOutline;

      protected final RenderType.CompositeState state() {
         return this.state;
      }

      CompositeRenderType(
         String arg0_m7bb505badc10d621,
         VertexFormat arg1_m7bb505badc10d621,
         VertexFormat.Mode arg2_m7bb505badc10d621,
         int arg3_m7bb505badc10d621,
         boolean arg4_m7bb505badc10d621,
         boolean arg5_m7bb505badc10d621,
         RenderType.CompositeState arg6_m7bb505badc10d621
      ) {
         super(
            arg0_m7bb505badc10d621,
            arg1_m7bb505badc10d621,
            arg2_m7bb505badc10d621,
            arg3_m7bb505badc10d621,
            arg4_m7bb505badc10d621,
            arg5_m7bb505badc10d621,
            () -> arg6_m7bb505badc10d621.states.forEach(RenderStateShard::setupRenderState),
            () -> arg6_m7bb505badc10d621.states.forEach(RenderStateShard::clearRenderState)
         );
         this.state = arg6_m7bb505badc10d621;
         this.outline = arg6_m7bb505badc10d621.outlineProperty == RenderType.OutlineProperty.AFFECTS_OUTLINE
            ? arg6_m7bb505badc10d621.textureState
               .cutoutTexture()
               .map(arg1_m009ddde10c671bd9 -> OUTLINE.apply(arg1_m009ddde10c671bd9, arg6_m7bb505badc10d621.cullState))
            : Optional.empty();
         this.isOutline = arg6_m7bb505badc10d621.outlineProperty == RenderType.OutlineProperty.IS_OUTLINE;
      }

      @Override
      public Optional<RenderType> outline() {
         return this.outline;
      }

      @Override
      public String toString() {
         return "RenderType[" + this.name + ":" + this.state + "]";
      }

      @Nullable
      @Override
      public ResourceLocation britvaTexture() {
         return this.state.textureState.cutoutTexture().orElse(null);
      }

      @Override
      public boolean isOutline() {
         return this.isOutline;
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static final class CompositeState {
      final RenderStateShard.EmptyTextureStateShard textureState;
      private final RenderStateShard.ShaderStateShard shaderState;
      private final RenderStateShard.TransparencyStateShard transparencyState;
      private final RenderStateShard.DepthTestStateShard depthTestState;
      final RenderStateShard.CullStateShard cullState;
      private final RenderStateShard.LightmapStateShard lightmapState;
      private final RenderStateShard.OverlayStateShard overlayState;
      private final RenderStateShard.LayeringStateShard layeringState;
      private final RenderStateShard.OutputStateShard outputState;
      private final RenderStateShard.TexturingStateShard texturingState;
      private final RenderStateShard.WriteMaskStateShard writeMaskState;
      private final RenderStateShard.LineStateShard lineState;
      private final RenderStateShard.ColorLogicStateShard colorLogicState;
      final RenderType.OutlineProperty outlineProperty;
      final ImmutableList<RenderStateShard> states;

      @Override
      public String toString() {
         return "CompositeState[" + this.states + ", outlineProperty=" + this.outlineProperty + "]";
      }

      CompositeState(
         RenderStateShard.EmptyTextureStateShard var1,
         RenderStateShard.ShaderStateShard var2,
         RenderStateShard.TransparencyStateShard var3,
         RenderStateShard.DepthTestStateShard var4,
         RenderStateShard.CullStateShard var5,
         RenderStateShard.LightmapStateShard var6,
         RenderStateShard.OverlayStateShard var7,
         RenderStateShard.LayeringStateShard var8,
         RenderStateShard.OutputStateShard var9,
         RenderStateShard.TexturingStateShard var10,
         RenderStateShard.WriteMaskStateShard var11,
         RenderStateShard.LineStateShard var12,
         RenderStateShard.ColorLogicStateShard var13,
         RenderType.OutlineProperty var14
      ) {
         this.textureState = var1;
         this.shaderState = var2;
         this.transparencyState = var3;
         this.depthTestState = var4;
         this.cullState = var5;
         this.lightmapState = var6;
         this.overlayState = var7;
         this.layeringState = var8;
         this.outputState = var9;
         this.texturingState = var10;
         this.writeMaskState = var11;
         this.lineState = var12;
         this.colorLogicState = var13;
         this.outlineProperty = var14;
         this.states = ImmutableList.of(
            this.textureState,
            this.shaderState,
            this.transparencyState,
            this.depthTestState,
            this.cullState,
            this.lightmapState,
            this.overlayState,
            this.layeringState,
            this.outputState,
            this.texturingState,
            this.writeMaskState,
            this.colorLogicState,
            this.lineState
         );
      }

      public static RenderType.CompositeState.CompositeStateBuilder builder() {
         return new RenderType.CompositeState.CompositeStateBuilder();
      }

      @OnlyIn(Dist.CLIENT)
      public static class CompositeStateBuilder {
         private RenderStateShard.EmptyTextureStateShard textureState = RenderStateShard.NO_TEXTURE;
         private RenderStateShard.ShaderStateShard shaderState = RenderStateShard.NO_SHADER;
         private RenderStateShard.TransparencyStateShard transparencyState = RenderStateShard.NO_TRANSPARENCY;
         private RenderStateShard.DepthTestStateShard depthTestState = RenderStateShard.LEQUAL_DEPTH_TEST;
         private RenderStateShard.CullStateShard cullState = RenderStateShard.CULL;
         private RenderStateShard.LightmapStateShard lightmapState = RenderStateShard.NO_LIGHTMAP;
         private RenderStateShard.OverlayStateShard overlayState = RenderStateShard.NO_OVERLAY;
         private RenderStateShard.LayeringStateShard layeringState = RenderStateShard.NO_LAYERING;
         private RenderStateShard.OutputStateShard outputState = RenderStateShard.MAIN_TARGET;
         private RenderStateShard.TexturingStateShard texturingState = RenderStateShard.DEFAULT_TEXTURING;
         private RenderStateShard.WriteMaskStateShard writeMaskState = RenderStateShard.COLOR_DEPTH_WRITE;
         private RenderStateShard.LineStateShard lineState = RenderStateShard.DEFAULT_LINE;
         private RenderStateShard.ColorLogicStateShard colorLogicState = RenderStateShard.NO_COLOR_LOGIC;

         public RenderType.CompositeState.CompositeStateBuilder setLightmapState(RenderStateShard.LightmapStateShard arg0_mcb16564de405a7e5) {
            this.lightmapState = arg0_mcb16564de405a7e5;
            return this;
         }

         public RenderType.CompositeState.CompositeStateBuilder setOverlayState(RenderStateShard.OverlayStateShard arg0_mcce4761f41d390d1) {
            this.overlayState = arg0_mcce4761f41d390d1;
            return this;
         }

         CompositeStateBuilder() {
         }

         public RenderType.CompositeState createCompositeState(boolean arg0_m2e864b165da6346b) {
            return this.createCompositeState(arg0_m2e864b165da6346b ? RenderType.OutlineProperty.AFFECTS_OUTLINE : RenderType.OutlineProperty.NONE);
         }

         public RenderType.CompositeState.CompositeStateBuilder setDepthTestState(RenderStateShard.DepthTestStateShard arg0_m7a8d60af3fe9f845) {
            this.depthTestState = arg0_m7a8d60af3fe9f845;
            return this;
         }

         public RenderType.CompositeState.CompositeStateBuilder setTransparencyState(RenderStateShard.TransparencyStateShard arg0_mfb69c6ead99398ed) {
            this.transparencyState = arg0_mfb69c6ead99398ed;
            return this;
         }

         public RenderType.CompositeState.CompositeStateBuilder setWriteMaskState(RenderStateShard.WriteMaskStateShard arg0_m3d193a83e2510c17) {
            this.writeMaskState = arg0_m3d193a83e2510c17;
            return this;
         }

         public RenderType.CompositeState.CompositeStateBuilder setCullState(RenderStateShard.CullStateShard arg0_m00d3327dd583b7f4) {
            this.cullState = arg0_m00d3327dd583b7f4;
            return this;
         }

         public RenderType.CompositeState createCompositeState(RenderType.OutlineProperty arg0_m6e074d9435f931d5) {
            return new RenderType.CompositeState(
               this.textureState,
               this.shaderState,
               this.transparencyState,
               this.depthTestState,
               this.cullState,
               this.lightmapState,
               this.overlayState,
               this.layeringState,
               this.outputState,
               this.texturingState,
               this.writeMaskState,
               this.lineState,
               this.colorLogicState,
               arg0_m6e074d9435f931d5
            );
         }

         public RenderType.CompositeState.CompositeStateBuilder setColorLogicState(RenderStateShard.ColorLogicStateShard arg0_m3314ca8cada3add9) {
            this.colorLogicState = arg0_m3314ca8cada3add9;
            return this;
         }

         public RenderType.CompositeState.CompositeStateBuilder setTextureState(RenderStateShard.EmptyTextureStateShard arg0_ma88bd95f46525378) {
            this.textureState = arg0_ma88bd95f46525378;
            return this;
         }

         public RenderType.CompositeState.CompositeStateBuilder setTexturingState(RenderStateShard.TexturingStateShard arg0_me5006ca1df444d65) {
            this.texturingState = arg0_me5006ca1df444d65;
            return this;
         }

         public RenderType.CompositeState.CompositeStateBuilder setShaderState(RenderStateShard.ShaderStateShard arg0_m895f5fc12b6aef32) {
            this.shaderState = arg0_m895f5fc12b6aef32;
            return this;
         }

         public RenderType.CompositeState.CompositeStateBuilder setOutputState(RenderStateShard.OutputStateShard arg0_m400c02bcc271b5c6) {
            this.outputState = arg0_m400c02bcc271b5c6;
            return this;
         }

         public RenderType.CompositeState.CompositeStateBuilder setLayeringState(RenderStateShard.LayeringStateShard arg0_m73efa5cd37e03975) {
            this.layeringState = arg0_m73efa5cd37e03975;
            return this;
         }

         public RenderType.CompositeState.CompositeStateBuilder setLineState(RenderStateShard.LineStateShard arg0_mada8e7b60ce2a1af) {
            this.lineState = arg0_mada8e7b60ce2a1af;
            return this;
         }
      }
   }

   @OnlyIn(Dist.CLIENT)
   enum OutlineProperty {
      NONE("none"),
      IS_OUTLINE("is_outline"),
      AFFECTS_OUTLINE("affects_outline");

      private final String name;

      OutlineProperty(String var3) {
         this.name = var3;
      }

      @Override
      public String toString() {
         return this.name;
      }
   }
}
