package sg;

enum ShaderProgramId {
   SHADOW("shadow", null, true),
   SHADOW_SOLID("shadow_solid", SHADOW, true),
   SHADOW_CUTOUT("shadow_cutout", SHADOW, true),
   SHADOW_WATER("shadow_water", SHADOW, true),
   SHADOW_ENTITIES("shadow_entities", SHADOW, true),
   SHADOW_LIGHTNING("shadow_lightning", SHADOW_ENTITIES, true),
   SHADOW_BLOCK("shadow_block", SHADOW, true),
   BASIC("gbuffers_basic", null, false),
   LINE("gbuffers_line", BASIC, false),
   TEXTURED("gbuffers_textured", BASIC, false),
   TEXTURED_LIT("gbuffers_textured_lit", TEXTURED, false),
   SKY_BASIC("gbuffers_skybasic", BASIC, false),
   SKY_TEXTURED("gbuffers_skytextured", TEXTURED, false),
   CLOUDS("gbuffers_clouds", TEXTURED, false),
   TERRAIN("gbuffers_terrain", TEXTURED_LIT, false),
   TERRAIN_SOLID("gbuffers_terrain_solid", TERRAIN, false),
   TERRAIN_CUTOUT("gbuffers_terrain_cutout", TERRAIN, false),
   DAMAGED_BLOCK("gbuffers_damagedblock", TERRAIN, false),
   BLOCK("gbuffers_block", TERRAIN, false),
   BLOCK_TRANSLUCENT("gbuffers_block_translucent", BLOCK, false),
   BEACON_BEAM("gbuffers_beaconbeam", TEXTURED, false),
   ITEM("gbuffers_item", TEXTURED_LIT, false),
   ENTITIES("gbuffers_entities", TEXTURED_LIT, false),
   ENTITIES_TRANSLUCENT("gbuffers_entities_translucent", ENTITIES, false),
   LIGHTNING("gbuffers_lightning", ENTITIES, false),
   PARTICLES("gbuffers_particles", TEXTURED_LIT, false),
   PARTICLES_TRANSLUCENT("gbuffers_particles_translucent", PARTICLES, false),
   ENTITIES_GLOWING("gbuffers_entities_glowing", ENTITIES, false),
   ARMOR_GLINT("gbuffers_armor_glint", TEXTURED, false),
   SPIDER_EYES("gbuffers_spidereyes", TEXTURED, false),
   HAND("gbuffers_hand", TEXTURED_LIT, false),
   WEATHER("gbuffers_weather", TEXTURED_LIT, false),
   WATER("gbuffers_water", TERRAIN, false),
   HAND_WATER("gbuffers_hand_water", HAND, false),
   FINAL("final", null, false);

   private final String fileName;
   private final sg.ShaderProgramId fallback;
   private final boolean shadow;

   ShaderProgramId(String fileName, sg.ShaderProgramId fallback, boolean shadow) {
      this.fileName = fileName;
      this.fallback = fallback;
      this.shadow = shadow;
   }

   String fileName() {
      return this.fileName;
   }

   sg.ShaderProgramId fallback() {
      return this.fallback;
   }

   boolean isShadow() {
      return this.shadow;
   }

   sg.ShaderPackProperties.BlendOverride defaultBlend() {
      if (this.shadow) {
         return sg.ShaderPackProperties.BlendOverride.OFF;
      } else {
         return this == SPIDER_EYES ? sg.ShaderPackProperties.BlendOverride.additive() : null;
      }
   }
}
