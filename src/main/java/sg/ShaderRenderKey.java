package sg;

import net.minecraft.client.renderer.CoreShaders;
import net.minecraft.client.renderer.ShaderProgram;

enum ShaderRenderKey {
   BASIC(sg.ShaderProgramId.BASIC, sg.ShaderRenderKey.Alpha.OFF),
   BASIC_COLOR(sg.ShaderProgramId.BASIC, sg.ShaderRenderKey.Alpha.NON_ZERO),
   TEXTURED(sg.ShaderProgramId.TEXTURED, sg.ShaderRenderKey.Alpha.NON_ZERO),
   TEXTURED_COLOR(sg.ShaderProgramId.TEXTURED, sg.ShaderRenderKey.Alpha.ONE_TENTH),
   SKY_BASIC(sg.ShaderProgramId.SKY_BASIC, sg.ShaderRenderKey.Alpha.OFF),
   SKY_BASIC_COLOR(sg.ShaderProgramId.SKY_BASIC, sg.ShaderRenderKey.Alpha.NON_ZERO),
   SKY_TEXTURED(sg.ShaderProgramId.SKY_TEXTURED, sg.ShaderRenderKey.Alpha.OFF),
   SKY_TEXTURED_COLOR(sg.ShaderProgramId.SKY_TEXTURED, sg.ShaderRenderKey.Alpha.OFF),
   CLOUDS(sg.ShaderProgramId.CLOUDS, sg.ShaderRenderKey.Alpha.ONE_TENTH),
   TERRAIN_SOLID(sg.ShaderProgramId.TERRAIN_SOLID, sg.ShaderRenderKey.Alpha.OFF, 3),
   TERRAIN_CUTOUT(sg.ShaderProgramId.TERRAIN_CUTOUT, sg.ShaderRenderKey.Alpha.ONE_TENTH, 3),
   TERRAIN_TRANSLUCENT(sg.ShaderProgramId.WATER, sg.ShaderRenderKey.Alpha.OFF, 3),
   TERRAIN_TRIPWIRE(sg.ShaderProgramId.TEXTURED_LIT, sg.ShaderRenderKey.Alpha.ONE_TENTH, 3),
   MOVING_BLOCK(sg.ShaderProgramId.BLOCK, sg.ShaderRenderKey.Alpha.ONE_TENTH, 1),
   ENTITIES_ALPHA(sg.ShaderProgramId.ENTITIES, sg.ShaderRenderKey.Alpha.VERTEX),
   ENTITIES_SOLID(sg.ShaderProgramId.ENTITIES, sg.ShaderRenderKey.Alpha.OFF),
   ENTITIES_CUTOUT(sg.ShaderProgramId.ENTITIES, sg.ShaderRenderKey.Alpha.ONE_TENTH),
   ENTITIES_TRANSLUCENT(sg.ShaderProgramId.ENTITIES_TRANSLUCENT, sg.ShaderRenderKey.Alpha.ONE_TENTH),
   GLOWING_ALPHA(sg.ShaderProgramId.ENTITIES_GLOWING, sg.ShaderRenderKey.Alpha.VERTEX),
   GLOWING_SOLID(sg.ShaderProgramId.ENTITIES_GLOWING, sg.ShaderRenderKey.Alpha.OFF),
   GLOWING_CUTOUT(sg.ShaderProgramId.ENTITIES_GLOWING, sg.ShaderRenderKey.Alpha.ONE_TENTH),
   ENTITIES_EYES(sg.ShaderProgramId.SPIDER_EYES, sg.ShaderRenderKey.Alpha.NON_ZERO),
   ENTITIES_EYES_TRANS(sg.ShaderProgramId.SPIDER_EYES, sg.ShaderRenderKey.Alpha.ONE_TENTH),
   HAND_CUTOUT(sg.ShaderProgramId.HAND, sg.ShaderRenderKey.Alpha.ONE_TENTH),
   HAND_TRANSLUCENT(sg.ShaderProgramId.HAND_WATER, sg.ShaderRenderKey.Alpha.ONE_TENTH),
   HAND_TEXT(sg.ShaderProgramId.HAND, sg.ShaderRenderKey.Alpha.NON_ZERO, 8),
   LIGHTNING(sg.ShaderProgramId.LIGHTNING, sg.ShaderRenderKey.Alpha.OFF),
   LEASH(sg.ShaderProgramId.BASIC, sg.ShaderRenderKey.Alpha.OFF),
   TEXT_BG(sg.ShaderProgramId.ENTITIES_TRANSLUCENT, sg.ShaderRenderKey.Alpha.ONE_TENTH),
   PARTICLES(sg.ShaderProgramId.PARTICLES, sg.ShaderRenderKey.Alpha.ONE_TENTH),
   WEATHER(sg.ShaderProgramId.WEATHER, sg.ShaderRenderKey.Alpha.ONE_TENTH),
   CRUMBLING(sg.ShaderProgramId.DAMAGED_BLOCK, sg.ShaderRenderKey.Alpha.ONE_TENTH, 1),
   TEXT(sg.ShaderProgramId.ENTITIES_TRANSLUCENT, sg.ShaderRenderKey.Alpha.ONE_TENTH, 8),
   TEXT_BE(sg.ShaderProgramId.BLOCK_TRANSLUCENT, sg.ShaderRenderKey.Alpha.ONE_TENTH, 8),
   BLOCK_ENTITY(sg.ShaderProgramId.BLOCK, sg.ShaderRenderKey.Alpha.ONE_TENTH),
   BE_TRANSLUCENT(sg.ShaderProgramId.BLOCK_TRANSLUCENT, sg.ShaderRenderKey.Alpha.ONE_TENTH),
   BEACON(sg.ShaderProgramId.BEACON_BEAM, sg.ShaderRenderKey.Alpha.OFF),
   GLINT(sg.ShaderProgramId.ARMOR_GLINT, sg.ShaderRenderKey.Alpha.NON_ZERO, 4),
   LINES(sg.ShaderProgramId.LINE, sg.ShaderRenderKey.Alpha.OFF, 16),
   SHADOW_TERRAIN_SOLID(sg.ShaderProgramId.SHADOW_SOLID, sg.ShaderRenderKey.Alpha.OFF, 35),
   SHADOW_TERRAIN_CUTOUT(sg.ShaderProgramId.SHADOW_CUTOUT, sg.ShaderRenderKey.Alpha.ONE_TENTH, 35),
   SHADOW_TRANSLUCENT(sg.ShaderProgramId.SHADOW_WATER, sg.ShaderRenderKey.Alpha.ONE_TENTH, 35),
   SHADOW_MOVING_BLOCK(sg.ShaderProgramId.SHADOW_BLOCK, sg.ShaderRenderKey.Alpha.ONE_TENTH, 33),
   SHADOW_ENTITIES_CUTOUT(sg.ShaderProgramId.SHADOW_ENTITIES, sg.ShaderRenderKey.Alpha.ONE_TENTH, 32),
   SHADOW_BLOCK(sg.ShaderProgramId.SHADOW_BLOCK, sg.ShaderRenderKey.Alpha.ONE_TENTH, 32),
   SHADOW_BEACON_BEAM(sg.ShaderProgramId.SHADOW_ENTITIES, sg.ShaderRenderKey.Alpha.OFF, 32),
   SHADOW_BASIC(sg.ShaderProgramId.SHADOW, sg.ShaderRenderKey.Alpha.OFF, 32),
   SHADOW_BASIC_COLOR(sg.ShaderProgramId.SHADOW, sg.ShaderRenderKey.Alpha.NON_ZERO, 32),
   SHADOW_TEX(sg.ShaderProgramId.SHADOW, sg.ShaderRenderKey.Alpha.NON_ZERO, 32),
   SHADOW_TEX_COLOR(sg.ShaderProgramId.SHADOW, sg.ShaderRenderKey.Alpha.ONE_TENTH, 32),
   SHADOW_CLOUDS(sg.ShaderProgramId.SHADOW, sg.ShaderRenderKey.Alpha.ONE_TENTH, 32),
   SHADOW_LINES(sg.ShaderProgramId.SHADOW, sg.ShaderRenderKey.Alpha.OFF, 48),
   SHADOW_LEASH(sg.ShaderProgramId.SHADOW, sg.ShaderRenderKey.Alpha.OFF, 32),
   SHADOW_LIGHTNING(sg.ShaderProgramId.SHADOW_LIGHTNING, sg.ShaderRenderKey.Alpha.OFF, 32),
   SHADOW_PARTICLES(sg.ShaderProgramId.SHADOW, sg.ShaderRenderKey.Alpha.ONE_TENTH, 32),
   SHADOW_TEXT(sg.ShaderProgramId.SHADOW_ENTITIES, sg.ShaderRenderKey.Alpha.NON_ZERO, 40),
   SHADOW_TEXT_BG(sg.ShaderProgramId.SHADOW_ENTITIES, sg.ShaderRenderKey.Alpha.NON_ZERO, 32);

   final sg.ShaderProgramId programId;
   final sg.ShaderRenderKey.Alpha alpha;
   private final int flags;

   ShaderRenderKey(sg.ShaderProgramId programId, sg.ShaderRenderKey.Alpha alpha) {
      this(programId, alpha, 0);
   }

   ShaderRenderKey(sg.ShaderProgramId programId, sg.ShaderRenderKey.Alpha alpha, int flags) {
      this.programId = programId;
      this.alpha = alpha;
      this.flags = flags;
   }

   boolean usesExtendedTerrainFormat() {
      return (this.flags & 1) != 0;
   }

   boolean usesChunkOffset() {
      return (this.flags & 2) != 0;
   }

   boolean isGlint() {
      return (this.flags & 4) != 0;
   }

   boolean isText() {
      return (this.flags & 8) != 0;
   }

   boolean isLines() {
      return (this.flags & 16) != 0;
   }

   boolean isShadow() {
      return (this.flags & 32) != 0;
   }

   static sg.ShaderRenderKey glowingVariant(sg.ShaderRenderKey key) {
      if (key == ENTITIES_ALPHA) {
         return GLOWING_ALPHA;
      } else if (key == ENTITIES_SOLID) {
         return GLOWING_SOLID;
      } else {
         return key == ENTITIES_CUTOUT ? GLOWING_CUTOUT : key;
      }
   }

   static sg.ShaderRenderKey select(ShaderProgram program, int renderStage, boolean hand, boolean shadow) {
      return shadow ? selectShadow(program) : selectMain(program, renderStage, hand);
   }

   private static sg.ShaderRenderKey selectMain(ShaderProgram program, int renderStage, boolean hand) {
      boolean skyStage = isSkyStage(renderStage);
      boolean blockEntityStage = renderStage == 12;
      sg.ShaderRenderKey handKey = renderStage == 23 ? HAND_TRANSLUCENT : HAND_CUTOUT;
      if (program == CoreShaders.POSITION) {
         return skyStage ? SKY_BASIC : BASIC;
      }

      if (program == CoreShaders.POSITION_TEX) {
         return skyStage ? SKY_TEXTURED : TEXTURED;
      }

      if (program == CoreShaders.POSITION_TEX_COLOR) {
         return skyStage ? SKY_TEXTURED_COLOR : TEXTURED_COLOR;
      }

      if (program == CoreShaders.POSITION_COLOR) {
         return skyStage ? SKY_BASIC_COLOR : BASIC_COLOR;
      }

      if (program == CoreShaders.PARTICLE) {
         return renderStage == 21 ? WEATHER : PARTICLES;
      }

      if (program != CoreShaders.RENDERTYPE_ENTITY_CUTOUT
         && program != CoreShaders.RENDERTYPE_ARMOR_CUTOUT_NO_CULL
         && program != CoreShaders.RENDERTYPE_ENTITY_CUTOUT_NO_CULL
         && program != CoreShaders.RENDERTYPE_ENTITY_CUTOUT_NO_CULL_Z_OFFSET
         && program != CoreShaders.RENDERTYPE_ENTITY_SHADOW
         && program != CoreShaders.RENDERTYPE_ENTITY_SMOOTH_CUTOUT
         && program != CoreShaders.RENDERTYPE_ENTITY_DECAL) {
         if (program == CoreShaders.RENDERTYPE_ENTITY_SOLID) {
            return hand ? HAND_CUTOUT : (blockEntityStage ? BLOCK_ENTITY : ENTITIES_SOLID);
         } else if (program == CoreShaders.RENDERTYPE_ARMOR_TRANSLUCENT) {
            return hand ? handKey : ENTITIES_TRANSLUCENT;
         } else if (program == CoreShaders.RENDERTYPE_ENTITY_TRANSLUCENT
            || program == CoreShaders.RENDERTYPE_ITEM_ENTITY_TRANSLUCENT_CULL
            || program == CoreShaders.RENDERTYPE_ENTITY_NO_OUTLINE
            || program == CoreShaders.RENDERTYPE_BREEZE_WIND) {
            return hand ? handKey : (blockEntityStage ? BE_TRANSLUCENT : ENTITIES_TRANSLUCENT);
         } else if (program == CoreShaders.RENDERTYPE_GLINT
            || program == CoreShaders.RENDERTYPE_ENTITY_GLINT
            || program == CoreShaders.RENDERTYPE_GLINT_TRANSLUCENT
            || program == CoreShaders.RENDERTYPE_ARMOR_ENTITY_GLINT) {
            return GLINT;
         } else if (program == CoreShaders.RENDERTYPE_ENTITY_TRANSLUCENT_EMISSIVE) {
            return ENTITIES_EYES_TRANS;
         } else if (program == CoreShaders.RENDERTYPE_ENTITY_ALPHA) {
            return ENTITIES_ALPHA;
         } else if (program == CoreShaders.RENDERTYPE_EYES) {
            return ENTITIES_EYES;
         } else if (program == CoreShaders.RENDERTYPE_ENERGY_SWIRL) {
            return ENTITIES_CUTOUT;
         } else if (program == CoreShaders.RENDERTYPE_SOLID) {
            return blockEntityStage ? MOVING_BLOCK : TERRAIN_SOLID;
         } else if (program == CoreShaders.RENDERTYPE_CUTOUT || program == CoreShaders.RENDERTYPE_CUTOUT_MIPPED) {
            return blockEntityStage ? MOVING_BLOCK : TERRAIN_CUTOUT;
         } else if (program == CoreShaders.RENDERTYPE_TRANSLUCENT) {
            return blockEntityStage ? MOVING_BLOCK : TERRAIN_TRANSLUCENT;
         } else if (program == CoreShaders.RENDERTYPE_TRIPWIRE) {
            return TERRAIN_TRIPWIRE;
         } else if (program == CoreShaders.RENDERTYPE_TRANSLUCENT_MOVING_BLOCK) {
            return MOVING_BLOCK;
         } else if (program == CoreShaders.RENDERTYPE_LINES) {
            return LINES;
         } else if (program == CoreShaders.RENDERTYPE_TEXT_BACKGROUND
            || program == CoreShaders.RENDERTYPE_TEXT_BACKGROUND_SEE_THROUGH) {
            return TEXT_BG;
         } else if (program == CoreShaders.RENDERTYPE_TEXT
            || program == CoreShaders.RENDERTYPE_TEXT_SEE_THROUGH
            || program == CoreShaders.RENDERTYPE_TEXT_INTENSITY
            || program == CoreShaders.RENDERTYPE_TEXT_INTENSITY_SEE_THROUGH) {
            return hand ? HAND_TEXT : (blockEntityStage ? TEXT_BE : TEXT);
         } else if (program == CoreShaders.RENDERTYPE_BEACON_BEAM) {
            return BEACON;
         } else if (program == CoreShaders.RENDERTYPE_LIGHTNING) {
            return LIGHTNING;
         } else if (program == CoreShaders.RENDERTYPE_LEASH) {
            return LEASH;
         } else if (program == CoreShaders.RENDERTYPE_WATER_MASK) {
            return ENTITIES_SOLID;
         } else if (program == CoreShaders.RENDERTYPE_CLOUDS) {
            return CLOUDS;
         } else {
            return program == CoreShaders.RENDERTYPE_CRUMBLING ? CRUMBLING : null;
         }
      } else {
         return hand ? HAND_CUTOUT : (blockEntityStage ? BLOCK_ENTITY : ENTITIES_CUTOUT);
      }
   }

   private static sg.ShaderRenderKey selectShadow(ShaderProgram program) {
      if (program == CoreShaders.POSITION) {
         return SHADOW_BASIC;
      } else if (program == CoreShaders.POSITION_TEX) {
         return SHADOW_TEX;
      } else if (program == CoreShaders.POSITION_TEX_COLOR) {
         return SHADOW_TEX_COLOR;
      } else if (program == CoreShaders.POSITION_COLOR) {
         return SHADOW_BASIC_COLOR;
      } else if (program == CoreShaders.PARTICLE) {
         return SHADOW_PARTICLES;
      } else if (program == CoreShaders.RENDERTYPE_SOLID) {
         return SHADOW_TERRAIN_SOLID;
      } else if (program == CoreShaders.RENDERTYPE_CUTOUT
         || program == CoreShaders.RENDERTYPE_CUTOUT_MIPPED
         || program == CoreShaders.RENDERTYPE_TRIPWIRE) {
         return SHADOW_TERRAIN_CUTOUT;
      } else if (program == CoreShaders.RENDERTYPE_TRANSLUCENT) {
         return SHADOW_TRANSLUCENT;
      } else if (program == CoreShaders.RENDERTYPE_TRANSLUCENT_MOVING_BLOCK) {
         return SHADOW_MOVING_BLOCK;
      } else if (program == CoreShaders.RENDERTYPE_LINES) {
         return SHADOW_LINES;
      } else if (program == CoreShaders.RENDERTYPE_TEXT_BACKGROUND
         || program == CoreShaders.RENDERTYPE_TEXT_BACKGROUND_SEE_THROUGH) {
         return SHADOW_TEXT_BG;
      } else if (program == CoreShaders.RENDERTYPE_TEXT
         || program == CoreShaders.RENDERTYPE_TEXT_SEE_THROUGH
         || program == CoreShaders.RENDERTYPE_TEXT_INTENSITY
         || program == CoreShaders.RENDERTYPE_TEXT_INTENSITY_SEE_THROUGH) {
         return SHADOW_TEXT;
      } else if (program == CoreShaders.RENDERTYPE_BEACON_BEAM) {
         return SHADOW_BEACON_BEAM;
      } else if (program == CoreShaders.RENDERTYPE_LIGHTNING) {
         return SHADOW_LIGHTNING;
      } else if (program == CoreShaders.RENDERTYPE_LEASH) {
         return SHADOW_LEASH;
      } else if (program == CoreShaders.RENDERTYPE_CLOUDS) {
         return SHADOW_CLOUDS;
      } else if (program == CoreShaders.RENDERTYPE_CRUMBLING) {
         return SHADOW_BASIC;
      } else {
         return program.vertexFormat() != com.mojang.blaze3d.vertex.DefaultVertexFormat.NEW_ENTITY
               && program != CoreShaders.RENDERTYPE_GLINT
               && program != CoreShaders.RENDERTYPE_ENTITY_GLINT
               && program != CoreShaders.RENDERTYPE_GLINT_TRANSLUCENT
               && program != CoreShaders.RENDERTYPE_ARMOR_ENTITY_GLINT
               && program != CoreShaders.RENDERTYPE_END_PORTAL
               && program != CoreShaders.RENDERTYPE_END_GATEWAY
               && program != CoreShaders.RENDERTYPE_WATER_MASK
            ? null
            : SHADOW_ENTITIES_CUTOUT;
      }
   }

   static boolean isSkyStage(int renderStage) {
      return renderStage == 1
         || renderStage == 2
         || renderStage == 3
         || renderStage == 4
         || renderStage == 5
         || renderStage == 6
         || renderStage == 7;
   }

   enum Alpha {
      OFF(null, 0.0F),
      NON_ZERO(">", 1.0E-4F),
      ONE_TENTH(">", 0.1F),
      VERTEX(">", 0.0F);

      final String comparisonOperator;
      final float threshold;

      Alpha(String comparisonOperator, float threshold) {
         this.comparisonOperator = comparisonOperator;
         this.threshold = threshold;
      }
   }

   static final class Flag {
      static final int EXTENDED_TERRAIN_FORMAT = 1;
      static final int CHUNK_OFFSET = 2;
      static final int GLINT = 4;
      static final int TEXT = 8;
      static final int LINES = 16;
      static final int SHADOW = 32;

      private Flag() {
      }
   }
}
