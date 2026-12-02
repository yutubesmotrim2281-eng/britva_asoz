package net.minecraft.client.renderer;

import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;

@OnlyIn(Dist.CLIENT)
public class CoreShaders {
   private static final List<ShaderProgram> PROGRAMS = new ArrayList<>();
   public static final ShaderProgram BLIT_SCREEN = register("blit_screen", com.mojang.blaze3d.vertex.DefaultVertexFormat.BLIT_SCREEN);
   public static final ShaderProgram LIGHTMAP = register("lightmap", com.mojang.blaze3d.vertex.DefaultVertexFormat.BLIT_SCREEN);
   public static final ShaderProgram PARTICLE = register("particle", com.mojang.blaze3d.vertex.DefaultVertexFormat.PARTICLE);
   public static final ShaderProgram POSITION = register("position", com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION);
   public static final ShaderProgram POSITION_COLOR = register("position_color", com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR);
   public static final ShaderProgram POSITION_COLOR_LIGHTMAP = register("position_color_lightmap", com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR_LIGHTMAP);
   public static final ShaderProgram POSITION_COLOR_TEX_LIGHTMAP = register("position_color_tex_lightmap", com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP);
   public static final ShaderProgram POSITION_TEX = register("position_tex", com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_TEX);
   public static final ShaderProgram POSITION_TEX_COLOR = register("position_tex_color", com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_TEX_COLOR);
   public static final ShaderProgram RENDERTYPE_SOLID = register("rendertype_solid", com.mojang.blaze3d.vertex.DefaultVertexFormat.BLOCK);
   public static final ShaderProgram RENDERTYPE_CUTOUT_MIPPED = register("rendertype_cutout_mipped", com.mojang.blaze3d.vertex.DefaultVertexFormat.BLOCK);
   public static final ShaderProgram RENDERTYPE_CUTOUT = register("rendertype_cutout", com.mojang.blaze3d.vertex.DefaultVertexFormat.BLOCK);
   public static final ShaderProgram RENDERTYPE_TRANSLUCENT = register("rendertype_translucent", com.mojang.blaze3d.vertex.DefaultVertexFormat.BLOCK);
   public static final ShaderProgram RENDERTYPE_TRANSLUCENT_MOVING_BLOCK = register("rendertype_translucent_moving_block", com.mojang.blaze3d.vertex.DefaultVertexFormat.BLOCK);
   public static final ShaderProgram RENDERTYPE_ARMOR_CUTOUT_NO_CULL = register("rendertype_armor_cutout_no_cull", com.mojang.blaze3d.vertex.DefaultVertexFormat.NEW_ENTITY);
   public static final ShaderProgram RENDERTYPE_ARMOR_TRANSLUCENT = register("rendertype_armor_translucent", com.mojang.blaze3d.vertex.DefaultVertexFormat.NEW_ENTITY);
   public static final ShaderProgram RENDERTYPE_ENTITY_SOLID = register("rendertype_entity_solid", com.mojang.blaze3d.vertex.DefaultVertexFormat.NEW_ENTITY);
   public static final ShaderProgram RENDERTYPE_ENTITY_CUTOUT = register("rendertype_entity_cutout", com.mojang.blaze3d.vertex.DefaultVertexFormat.NEW_ENTITY);
   public static final ShaderProgram RENDERTYPE_ENTITY_CUTOUT_NO_CULL = register("rendertype_entity_cutout_no_cull", com.mojang.blaze3d.vertex.DefaultVertexFormat.NEW_ENTITY);
   public static final ShaderProgram RENDERTYPE_ENTITY_CUTOUT_NO_CULL_Z_OFFSET = register("rendertype_entity_cutout_no_cull_z_offset", com.mojang.blaze3d.vertex.DefaultVertexFormat.NEW_ENTITY);
   public static final ShaderProgram RENDERTYPE_ITEM_ENTITY_TRANSLUCENT_CULL = register("rendertype_item_entity_translucent_cull", com.mojang.blaze3d.vertex.DefaultVertexFormat.NEW_ENTITY);
   public static final ShaderProgram RENDERTYPE_ENTITY_TRANSLUCENT = register("rendertype_entity_translucent", com.mojang.blaze3d.vertex.DefaultVertexFormat.NEW_ENTITY);
   public static final ShaderProgram RENDERTYPE_ENTITY_TRANSLUCENT_EMISSIVE = register("rendertype_entity_translucent_emissive", com.mojang.blaze3d.vertex.DefaultVertexFormat.NEW_ENTITY);
   public static final ShaderProgram RENDERTYPE_ENTITY_SMOOTH_CUTOUT = register("rendertype_entity_smooth_cutout", com.mojang.blaze3d.vertex.DefaultVertexFormat.NEW_ENTITY);
   public static final ShaderProgram RENDERTYPE_BEACON_BEAM = register("rendertype_beacon_beam", com.mojang.blaze3d.vertex.DefaultVertexFormat.BLOCK);
   public static final ShaderProgram RENDERTYPE_ENTITY_DECAL = register("rendertype_entity_decal", com.mojang.blaze3d.vertex.DefaultVertexFormat.NEW_ENTITY);
   public static final ShaderProgram RENDERTYPE_ENTITY_NO_OUTLINE = register("rendertype_entity_no_outline", com.mojang.blaze3d.vertex.DefaultVertexFormat.NEW_ENTITY);
   public static final ShaderProgram RENDERTYPE_ENTITY_SHADOW = register("rendertype_entity_shadow", com.mojang.blaze3d.vertex.DefaultVertexFormat.NEW_ENTITY);
   public static final ShaderProgram RENDERTYPE_ENTITY_ALPHA = register("rendertype_entity_alpha", com.mojang.blaze3d.vertex.DefaultVertexFormat.NEW_ENTITY);
   public static final ShaderProgram RENDERTYPE_EYES = register("rendertype_eyes", com.mojang.blaze3d.vertex.DefaultVertexFormat.NEW_ENTITY);
   public static final ShaderProgram RENDERTYPE_ENERGY_SWIRL = register("rendertype_energy_swirl", com.mojang.blaze3d.vertex.DefaultVertexFormat.NEW_ENTITY);
   public static final ShaderProgram RENDERTYPE_LEASH = register("rendertype_leash", com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR_LIGHTMAP);
   public static final ShaderProgram RENDERTYPE_WATER_MASK = register("rendertype_water_mask", com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION);
   public static final ShaderProgram RENDERTYPE_OUTLINE = register("rendertype_outline", com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_TEX_COLOR);
   public static final ShaderProgram RENDERTYPE_ARMOR_ENTITY_GLINT = register("rendertype_armor_entity_glint", com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_TEX);
   public static final ShaderProgram RENDERTYPE_GLINT_TRANSLUCENT = register("rendertype_glint_translucent", com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_TEX);
   public static final ShaderProgram RENDERTYPE_GLINT = register("rendertype_glint", com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_TEX);
   public static final ShaderProgram RENDERTYPE_ENTITY_GLINT = register("rendertype_entity_glint", com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_TEX);
   public static final ShaderProgram RENDERTYPE_TEXT = register("rendertype_text", com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP);
   public static final ShaderProgram RENDERTYPE_TEXT_BACKGROUND = register("rendertype_text_background", com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR_LIGHTMAP);
   public static final ShaderProgram RENDERTYPE_TEXT_INTENSITY = register("rendertype_text_intensity", com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP);
   public static final ShaderProgram RENDERTYPE_TEXT_SEE_THROUGH = register("rendertype_text_see_through", com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP);
   public static final ShaderProgram RENDERTYPE_TEXT_BACKGROUND_SEE_THROUGH = register("rendertype_text_background_see_through", com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR_LIGHTMAP);
   public static final ShaderProgram RENDERTYPE_TEXT_INTENSITY_SEE_THROUGH = register("rendertype_text_intensity_see_through", com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP);
   public static final ShaderProgram RENDERTYPE_LIGHTNING = register("rendertype_lightning", com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR);
   public static final ShaderProgram RENDERTYPE_TRIPWIRE = register("rendertype_tripwire", com.mojang.blaze3d.vertex.DefaultVertexFormat.BLOCK);
   public static final ShaderProgram RENDERTYPE_END_PORTAL = register("rendertype_end_portal", com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION);
   public static final ShaderProgram RENDERTYPE_END_GATEWAY = register("rendertype_end_gateway", com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION);
   public static final ShaderProgram RENDERTYPE_CLOUDS = register("rendertype_clouds", com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR);
   public static final ShaderProgram RENDERTYPE_LINES = register("rendertype_lines", com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR_NORMAL);
   public static final ShaderProgram RENDERTYPE_CRUMBLING = register("rendertype_crumbling", com.mojang.blaze3d.vertex.DefaultVertexFormat.BLOCK);
   public static final ShaderProgram RENDERTYPE_GUI = register("rendertype_gui", com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR);
   public static final ShaderProgram RENDERTYPE_GUI_OVERLAY = register("rendertype_gui_overlay", com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR);
   public static final ShaderProgram RENDERTYPE_GUI_TEXT_HIGHLIGHT = register("rendertype_gui_text_highlight", com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR);
   public static final ShaderProgram RENDERTYPE_GUI_GHOST_RECIPE_OVERLAY = register("rendertype_gui_ghost_recipe_overlay", com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR);
   public static final ShaderProgram RENDERTYPE_BREEZE_WIND = register("rendertype_breeze_wind", com.mojang.blaze3d.vertex.DefaultVertexFormat.NEW_ENTITY);

   private static ShaderProgram register(String var0, VertexFormat var1) {
      return register(var0, var1, ShaderDefines.EMPTY);
   }

   public static List<ShaderProgram> getProgramsToPreload() {
      return PROGRAMS;
   }

   private static ShaderProgram register(String var0, VertexFormat var1, ShaderDefines var2) {
      ShaderProgram var3 = new ShaderProgram(ResourceLocation.withDefaultNamespace("core/" + var0), var1, var2);
      PROGRAMS.add(var3);
      return var3;
   }
}
