package sg;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GLCapabilities;

final class ShaderEnvironmentDefines {
   static final String[] RENDER_STAGES = new String[]{
      sg.ShaderEnvironmentDefines.NONE_STAGE,
      sg.ShaderEnvironmentDefines.SKY_STAGE,
      sg.ShaderEnvironmentDefines.SUNSET_STAGE,
      sg.ShaderEnvironmentDefines.CUSTOM_SKY_STAGE,
      sg.ShaderEnvironmentDefines.SUN_STAGE,
      sg.ShaderEnvironmentDefines.MOON_STAGE,
      sg.ShaderEnvironmentDefines.STARS_STAGE,
      sg.ShaderEnvironmentDefines.VOID_STAGE,
      sg.ShaderEnvironmentDefines.TERRAIN_SOLID_STAGE,
      sg.ShaderEnvironmentDefines.TERRAIN_CUTOUT_MIPPED_STAGE,
      sg.ShaderEnvironmentDefines.TERRAIN_CUTOUT_STAGE,
      sg.ShaderEnvironmentDefines.ENTITIES_STAGE,
      sg.ShaderEnvironmentDefines.BLOCK_ENTITIES_STAGE,
      sg.ShaderEnvironmentDefines.DESTROY_STAGE,
      sg.ShaderEnvironmentDefines.OUTLINE_STAGE,
      sg.ShaderEnvironmentDefines.DEBUG_STAGE,
      sg.ShaderEnvironmentDefines.HAND_SOLID_STAGE,
      sg.ShaderEnvironmentDefines.TERRAIN_TRANSLUCENT_STAGE,
      sg.ShaderEnvironmentDefines.TRIPWIRE_STAGE,
      sg.ShaderEnvironmentDefines.PARTICLES_STAGE,
      sg.ShaderEnvironmentDefines.CLOUDS_STAGE,
      sg.ShaderEnvironmentDefines.RAIN_SNOW_STAGE,
      sg.ShaderEnvironmentDefines.WORLD_BORDER_STAGE,
      sg.ShaderEnvironmentDefines.HAND_TRANSLUCENT_STAGE
   };
   static final List<String> SUPPORTED_FEATURES = new ArrayList<>();
   private static final String COMPUTE_SHADERS_FEATURE = "COMPUTE_SHADERS";
   private static final String SSBO_FEATURE = "SSBO";
   private static final String CUSTOM_IMAGES_FEATURE = "CUSTOM_IMAGES";
   private static final String MC_VERSION_DEFINE = "MC_VERSION";
   private static final String MC_VERSION_VALUE = "12104";
   private static final String MC_MIPMAP_LEVEL_DEFINE = "MC_MIPMAP_LEVEL";
   private static final String MC_MIPMAP_LEVEL_VALUE = "4";
   private static final String MC_NORMAL_MAP_DEFINE = "MC_NORMAL_MAP";
   private static final String MC_NORMAL_MAP_VALUE = "1";
   private static final String MC_SPECULAR_MAP_DEFINE = "MC_SPECULAR_MAP";
   private static final String MC_SPECULAR_MAP_VALUE = "1";
   private static final String MC_RENDER_QUALITY_DEFINE = "MC_RENDER_QUALITY";
   private static final String MC_SHADOW_QUALITY_DEFINE = "MC_SHADOW_QUALITY";
   private static final String MC_HAND_DEPTH_DEFINE = "MC_HAND_DEPTH";
   private static final String MC_GL_VERSION_DEFINE = "MC_GL_VERSION";
   private static final String MC_GLSL_VERSION_DEFINE = "MC_GLSL_VERSION";
   private static final String IS_IRIS_DEFINE = "IS_IRIS";
   private static final String IS_IRIS_VALUE = "1";
   private static final String IRIS_VERSION_DEFINE = "IRIS_VERSION";
   private static final String IRIS_VERSION_VALUE = "11007";
   private static final String MAX_COLOR_BUFFERS_DEFINE = "MAX_COLOR_BUFFERS";
   private static final String TRANSLUCENCY_SORTING_DEFINE = "IRIS_HAS_TRANSLUCENCY_SORTING";
   private static final String TRANSLUCENCY_SORTING_VALUE = "1";
   private static final String TAG_SUPPORT_DEFINE = "IRIS_TAG_SUPPORT";
   private static final String TAG_SUPPORT_VALUE = "2";
   private static final String OS_FLAG_VALUE = "1";
   private static final String FEATURE_FLAG_VALUE = "1";
   private static final String OS_NAME_PROPERTY = "os.name";
   private static final String WINDOWS_OS_TOKEN = "win";
   private static final String WINDOWS_OS_DEFINE = "MC_OS_WINDOWS";
   private static final String MAC_OS_TOKEN = "mac";
   private static final String DARWIN_OS_TOKEN = "darwin";
   private static final String MAC_OS_DEFINE = "MC_OS_MAC";
   private static final String LINUX_OS_DEFINE = "MC_OS_LINUX";
   private static final String NVIDIA_VENDOR_TOKEN = "nvidia";
   private static final String NVIDIA_VENDOR_DEFINE = "MC_GL_VENDOR_NVIDIA";
   private static final String NVIDIA_VENDOR_FLAG_VALUE = "1";
   private static final String ATI_VENDOR_TOKEN = "ati";
   private static final String AMD_VENDOR_TOKEN = "amd";
   private static final String ATI_VENDOR_DEFINE = "MC_GL_VENDOR_ATI";
   private static final String ATI_VENDOR_FLAG_VALUE = "1";
   private static final String INTEL_VENDOR_TOKEN = "intel";
   private static final String INTEL_VENDOR_DEFINE = "MC_GL_VENDOR_INTEL";
   private static final String INTEL_VENDOR_FLAG_VALUE = "1";
   private static final String MESA_VENDOR_TOKEN = "mesa";
   private static final String XORG_VENDOR_TOKEN = "x.org";
   private static final String MESA_VENDOR_DEFINE = "MC_GL_VENDOR_MESA";
   private static final String MESA_VENDOR_FLAG_VALUE = "1";
   private static final String OTHER_VENDOR_DEFINE = "MC_GL_VENDOR_OTHER";
   private static final String OTHER_VENDOR_FLAG_VALUE = "1";
   private static final String GEFORCE_RENDERER_TOKEN = "geforce";
   private static final String NVIDIA_RENDERER_TOKEN = "nvidia";
   private static final String RTX_RENDERER_TOKEN = "rtx";
   private static final String GTX_RENDERER_TOKEN = "gtx";
   private static final String GEFORCE_RENDERER_DEFINE = "MC_GL_RENDERER_GEFORCE";
   private static final String GEFORCE_RENDERER_FLAG_VALUE = "1";
   private static final String QUADRO_RENDERER_TOKEN = "quadro";
   private static final String QUADRO_RENDERER_DEFINE = "MC_GL_RENDERER_QUADRO";
   private static final String QUADRO_RENDERER_FLAG_VALUE = "1";
   private static final String RADEON_RENDERER_TOKEN = "radeon";
   private static final String RADEON_RENDERER_DEFINE = "MC_GL_RENDERER_RADEON";
   private static final String RADEON_RENDERER_FLAG_VALUE = "1";
   private static final String INTEL_RENDERER_TOKEN = "intel";
   private static final String INTEL_RENDERER_DEFINE = "MC_GL_RENDERER_INTEL";
   private static final String INTEL_RENDERER_FLAG_VALUE = "1";
   private static final String GALLIUM_RENDERER_TOKEN = "gallium";
   private static final String GALLIUM_RENDERER_DEFINE = "MC_GL_RENDERER_GALLIUM";
   private static final String GALLIUM_RENDERER_FLAG_VALUE = "1";
   private static final String OTHER_RENDERER_DEFINE = "MC_GL_RENDERER_OTHER";
   private static final String OTHER_RENDERER_FLAG_VALUE = "1";
   private static final String NONE_STAGE = "NONE";
   private static final String SKY_STAGE = "SKY";
   private static final String SUNSET_STAGE = "SUNSET";
   private static final String CUSTOM_SKY_STAGE = "CUSTOM_SKY";
   private static final String SUN_STAGE = "SUN";
   private static final String MOON_STAGE = "MOON";
   private static final String STARS_STAGE = "STARS";
   private static final String VOID_STAGE = "VOID";
   private static final String TERRAIN_SOLID_STAGE = "TERRAIN_SOLID";
   private static final String TERRAIN_CUTOUT_MIPPED_STAGE = "TERRAIN_CUTOUT_MIPPED";
   private static final String TERRAIN_CUTOUT_STAGE = "TERRAIN_CUTOUT";
   private static final String ENTITIES_STAGE = "ENTITIES";
   private static final String BLOCK_ENTITIES_STAGE = "BLOCK_ENTITIES";
   private static final String DESTROY_STAGE = "DESTROY";
   private static final String OUTLINE_STAGE = "OUTLINE";
   private static final String DEBUG_STAGE = "DEBUG";
   private static final String HAND_SOLID_STAGE = "HAND_SOLID";
   private static final String TERRAIN_TRANSLUCENT_STAGE = "TERRAIN_TRANSLUCENT";
   private static final String TRIPWIRE_STAGE = "TRIPWIRE";
   private static final String PARTICLES_STAGE = "PARTICLES";
   private static final String CLOUDS_STAGE = "CLOUDS";
   private static final String RAIN_SNOW_STAGE = "RAIN_SNOW";
   private static final String WORLD_BORDER_STAGE = "WORLD_BORDER";
   private static final String HAND_TRANSLUCENT_STAGE = "HAND_TRANSLUCENT";

   static Map<String, String> createDefines(
      String glVersion, String glslVersion, String vendor, String renderer
   ) {
      refreshSupportedFeatures();
      Map<String, String> defines = new LinkedHashMap<>();
      defines.put(MC_VERSION_DEFINE, MC_VERSION_VALUE);
      defines.put(MC_MIPMAP_LEVEL_DEFINE, MC_MIPMAP_LEVEL_VALUE);
      defines.put(MC_NORMAL_MAP_DEFINE, MC_NORMAL_MAP_VALUE);
      defines.put(MC_SPECULAR_MAP_DEFINE, MC_SPECULAR_MAP_VALUE);
      defines.put(MC_RENDER_QUALITY_DEFINE, sg.ShaderVideoSettings.formatMultiplier(sg.ShaderVideoSettings.renderResolutionMultiplier()));
      defines.put(MC_SHADOW_QUALITY_DEFINE, sg.ShaderVideoSettings.formatMultiplier(sg.ShaderVideoSettings.shadowResolutionMultiplier()));
      defines.put(MC_HAND_DEPTH_DEFINE, sg.ShaderVideoSettings.formatMultiplier(sg.ShaderVideoSettings.handDepthMultiplier()));
      defines.put(MC_GL_VERSION_DEFINE, String.valueOf(parseVersionNumber(glVersion)));
      defines.put(MC_GLSL_VERSION_DEFINE, String.valueOf(parseVersionNumber(glslVersion)));
      defines.put(IS_IRIS_DEFINE, IS_IRIS_VALUE);
      defines.put(IRIS_VERSION_DEFINE, IRIS_VERSION_VALUE);
      defines.put(MAX_COLOR_BUFFERS_DEFINE, String.valueOf(16));
      defines.put(TRANSLUCENCY_SORTING_DEFINE, TRANSLUCENCY_SORTING_VALUE);
      defines.put(TAG_SUPPORT_DEFINE, TAG_SUPPORT_VALUE);
      defines.put(osDefine(), OS_FLAG_VALUE);
      addVendorDefine(defines, vendor);
      addRendererDefine(defines, renderer);

      for (int stageIndex = 0; stageIndex < RENDER_STAGES.length; stageIndex++) {
         defines.put("MC_RENDER_STAGE_" + RENDER_STAGES[stageIndex], String.valueOf(stageIndex));
      }

      for (String feature : SUPPORTED_FEATURES) {
         defines.put("IRIS_FEATURE_" + feature, FEATURE_FLAG_VALUE);
      }

      return defines;
   }

   private static void refreshSupportedFeatures() {
      SUPPORTED_FEATURES.clear();
      GLCapabilities capabilities = GL.getCapabilities();
      if (capabilities.OpenGL43 || capabilities.GL_ARB_compute_shader) {
         SUPPORTED_FEATURES.add(COMPUTE_SHADERS_FEATURE);
      }

      if (capabilities.OpenGL43 || capabilities.GL_ARB_shader_storage_buffer_object) {
         SUPPORTED_FEATURES.add(SSBO_FEATURE);
      }

      if (capabilities.OpenGL42 || capabilities.GL_ARB_shader_image_load_store) {
         SUPPORTED_FEATURES.add(CUSTOM_IMAGES_FEATURE);
      }
   }

   private static void addRendererDefine(Map<String, String> defines, String renderer) {
      String normalizedRenderer = renderer == null ? "" : renderer.toLowerCase(Locale.ROOT);
      if (normalizedRenderer.contains(GEFORCE_RENDERER_TOKEN)
         || normalizedRenderer.contains(NVIDIA_RENDERER_TOKEN)
         || normalizedRenderer.contains(RTX_RENDERER_TOKEN)
         || normalizedRenderer.contains(GTX_RENDERER_TOKEN)) {
         defines.put(GEFORCE_RENDERER_DEFINE, GEFORCE_RENDERER_FLAG_VALUE);
      } else if (normalizedRenderer.contains(QUADRO_RENDERER_TOKEN)) {
         defines.put(QUADRO_RENDERER_DEFINE, QUADRO_RENDERER_FLAG_VALUE);
      } else if (normalizedRenderer.contains(RADEON_RENDERER_TOKEN)) {
         defines.put(RADEON_RENDERER_DEFINE, RADEON_RENDERER_FLAG_VALUE);
      } else if (normalizedRenderer.contains(INTEL_RENDERER_TOKEN)) {
         defines.put(INTEL_RENDERER_DEFINE, INTEL_RENDERER_FLAG_VALUE);
      } else if (normalizedRenderer.contains(GALLIUM_RENDERER_TOKEN)) {
         defines.put(GALLIUM_RENDERER_DEFINE, GALLIUM_RENDERER_FLAG_VALUE);
      } else {
         defines.put(OTHER_RENDERER_DEFINE, OTHER_RENDERER_FLAG_VALUE);
      }
   }

   private ShaderEnvironmentDefines() {
   }

   private static int parseVersionNumber(String version) {
      if (version == null) {
         return 330;
      }

      int major = 0;
      int minor = 0;
      int position = 0;

      while (position < version.length() && Character.isDigit(version.charAt(position))) {
         major = major * 10 + Character.digit(version.charAt(position++), 10);
      }

      if (position < version.length() && version.charAt(position) == '.') {
         position++;

         int minorDigits;
         for (minorDigits = 0;
            position < version.length()
               && Character.isDigit(version.charAt(position))
               && minorDigits < 2;
            minorDigits++
         ) {
            minor = minor * 10 + Character.digit(version.charAt(position++), 10);
         }

         if (minorDigits == 1) {
            minor *= 10;
         }
      }

      return major == 0 ? 330 : major * 100 + minor;
   }

   private static void addVendorDefine(Map<String, String> defines, String vendor) {
      String normalizedVendor = vendor == null ? "" : vendor.toLowerCase(Locale.ROOT);
      if (normalizedVendor.contains(NVIDIA_VENDOR_TOKEN)) {
         defines.put(NVIDIA_VENDOR_DEFINE, NVIDIA_VENDOR_FLAG_VALUE);
      } else if (normalizedVendor.contains(ATI_VENDOR_TOKEN) || normalizedVendor.contains(AMD_VENDOR_TOKEN)) {
         defines.put(ATI_VENDOR_DEFINE, ATI_VENDOR_FLAG_VALUE);
      } else if (normalizedVendor.contains(INTEL_VENDOR_TOKEN)) {
         defines.put(INTEL_VENDOR_DEFINE, INTEL_VENDOR_FLAG_VALUE);
      } else if (!normalizedVendor.contains(MESA_VENDOR_TOKEN) && !normalizedVendor.contains(XORG_VENDOR_TOKEN)) {
         defines.put(OTHER_VENDOR_DEFINE, OTHER_VENDOR_FLAG_VALUE);
      } else {
         defines.put(MESA_VENDOR_DEFINE, MESA_VENDOR_FLAG_VALUE);
      }
   }

   private static String osDefine() {
      String osName = System.getProperty(OS_NAME_PROPERTY, "").toLowerCase(Locale.ROOT);
      if (osName.contains(WINDOWS_OS_TOKEN)) {
         return WINDOWS_OS_DEFINE;
      } else {
         return !osName.contains(MAC_OS_TOKEN) && !osName.contains(DARWIN_OS_TOKEN) ? LINUX_OS_DEFINE : MAC_OS_DEFINE;
      }
   }
}
