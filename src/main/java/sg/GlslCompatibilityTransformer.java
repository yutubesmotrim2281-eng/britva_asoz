package sg;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class GlslCompatibilityTransformer {
   static final int VERTEX_STAGE = 0;
   static final int FRAGMENT_STAGE = 1;
   static final int COMPUTE_STAGE = 2;
   private static final String LIGHTMAP_MATRIX_EXPRESSION = "mat4(vec4(0.00390625, 0.0, 0.0, 0.0), vec4(0.0, 0.00390625, 0.0, 0.0), vec4(0.0, 0.0, 0.00390625, 0.0), vec4(0.03125, 0.03125, 0.03125, 1.0))";
   private static final String FULLSCREEN_PROJECTION_EXPRESSION = "mat4(vec4(2.0, 0.0, 0.0, 0.0), vec4(0.0, 2.0, 0.0, 0.0), vec4(0.0), vec4(-1.0, -1.0, 0.0, 1.0))";
   private static final String[] MODERN_INPUT_NAMES = new String[]{
      sg.GlslCompatibilityTransformer.MODERN_INPUT_POSITION_NAME,
      sg.GlslCompatibilityTransformer.MODERN_INPUT_COLOR_NAME,
      sg.GlslCompatibilityTransformer.MODERN_INPUT_UV0_NAME,
      sg.GlslCompatibilityTransformer.MODERN_INPUT_UV1_NAME,
      sg.GlslCompatibilityTransformer.MODERN_INPUT_UV2_NAME,
      sg.GlslCompatibilityTransformer.MODERN_INPUT_NORMAL_NAME,
      sg.GlslCompatibilityTransformer.MODERN_INPUT_MODELVIEW_NAME,
      sg.GlslCompatibilityTransformer.MODERN_INPUT_PROJECTION_NAME,
      sg.GlslCompatibilityTransformer.MODERN_INPUT_MODELVIEW_INVERSE_NAME,
      sg.GlslCompatibilityTransformer.MODERN_INPUT_PROJECTION_INVERSE_NAME,
      sg.GlslCompatibilityTransformer.MODERN_INPUT_NORMAL_MATRIX_NAME,
      sg.GlslCompatibilityTransformer.MODERN_INPUT_TEXTURE_MATRIX_NAME,
      sg.GlslCompatibilityTransformer.MODERN_INPUT_CHUNK_OFFSET_NAME,
      sg.GlslCompatibilityTransformer.MODERN_INPUT_ALPHA_TEST_NAME
   };
   private final int stage;
   private final List<sg.GlslTokenizer.Token> tokens;
   private final List<String> extensions = new ArrayList<>();
   private final Set<String> declarations = new LinkedHashSet<>();
   private final Set<String> helperFunctions = new LinkedHashSet<>();
   private final List<String> mainPrologue = new ArrayList<>();
   private final List<String> mainEpilogue = new ArrayList<>();
   private int sourceVersion = 110;
   private String sourceProfile;
   private static final String SOURCE_LINE_SPLIT_PATTERN = "\\R";
   private static final String SOURCE_VERSION_DIRECTIVE_PREFIX = "#version";
   private static final String SOURCE_EXTENSION_DIRECTIVE_PREFIX = "#extension";
   private static final String REQUIRED_EXTENSION_PATTERN = ":\\s*require\\b";
   private static final String ENABLED_EXTENSION_REPLACEMENT = ": enable";
   private static final String PARSED_VERSION_DIRECTIVE_PREFIX = "#version";
   private static final String PARSED_VERSION_PART_SEPARATOR_PATTERN = "\\s+";
   private static final String CORE_SOURCE_PROFILE_NAME = "core";
   private static final String MODERN_VERTEX_ID_DETECTION_NAME = "gl_VertexID";
   private static final String EXISTING_VERTEX_OUTPUT_QUALIFIER = "out";
   private static final String REQUIRED_FRAGMENT_INPUT_QUALIFIER = "in";
   private static final String RESERVED_BUILTIN_NAME_PREFIX = "gl_";
   private static final String ADDED_VERTEX_OUTPUT_QUALIFIER = "out";
   private static final String VERTEX_OUTPUT_SOURCE_LINE_SPLIT_PATTERN = "\\R";
   private static final String VERTEX_OUTPUT_VERSION_DIRECTIVE_PREFIX = "#version";
   private static final String VERTEX_OUTPUT_EXTENSION_DIRECTIVE_PREFIX = "#extension";
   private static final String VARYING_PREPROCESSOR_DIRECTIVE_PATTERN = "(?m)^[ \\t]*#.*$";
   private static final String VARYING_SCOPE_OPEN_BRACE_TOKEN = "{";
   private static final String VARYING_SCOPE_CLOSE_BRACE_TOKEN = "}";
   private static final String VARYING_FLAT_INTERPOLATION_KEYWORD = "flat";
   private static final String VARYING_SMOOTH_INTERPOLATION_KEYWORD = "smooth";
   private static final String VARYING_NOPERSPECTIVE_INTERPOLATION_KEYWORD = "noperspective";
   private static final String VARYING_CENTROID_INTERPOLATION_KEYWORD = "centroid";
   private static final String VARYING_INVARIANT_INTERPOLATION_KEYWORD = "invariant";
   private static final String VARYING_TYPE_STATEMENT_BOUNDARY_TOKEN = ";";
   private static final String VARYING_TYPE_SCOPE_BOUNDARY_TOKEN = "}";
   private static final String VARYING_TYPE_PARAMETER_BOUNDARY_TOKEN = ")";
   private static final String VARYING_ARRAY_OPEN_BRACKET_TOKEN = "[";
   private static final String VARYING_ARRAY_CLOSE_BRACKET_TOKEN = "]";
   private static final String VARYING_ARRAY_WHITESPACE_PATTERN = "\\s";
   private static final String VARYING_NEXT_DECLARATOR_SEPARATOR_TOKEN = ",";
   private static final String HIGH_PRECISION_QUALIFIER = "highp";
   private static final String MEDIUM_PRECISION_QUALIFIER = "mediump";
   private static final String LOW_PRECISION_QUALIFIER = "lowp";
   private static final String COMMON_FOG_COORD_SOURCE_NAME = "gl_FogFragCoord";
   private static final String COMMON_FOG_COORD_REPLACEMENT_NAME = "iris_FogFragCoord";
   private static final String COMMON_FOG_DETECTION_NAME = "gl_Fog";
   private static final String COMMON_FOG_SOURCE_NAME = "gl_Fog";
   private static final String COMMON_FOG_REPLACEMENT_NAME = "iris_Fog";
   private static final String FOG_COLOR_UNIFORM_DECLARATION = "uniform vec4 iris_FogColor;";
   private static final String FOG_START_UNIFORM_DECLARATION = "uniform float iris_FogStart;";
   private static final String FOG_END_UNIFORM_DECLARATION = "uniform float iris_FogEnd;";
   private static final String FOG_DENSITY_UNIFORM_DECLARATION = "uniform float iris_FogDensity;";
   private static final String FOG_PARAMETERS_STRUCT_DECLARATION = "struct iris_FogParameters { vec4 color; float density; float start; float end; float scale; };";
   private static final String FOG_PARAMETERS_INITIALIZER_DECLARATION = "iris_FogParameters iris_Fog = iris_FogParameters(iris_FogColor, iris_FogDensity, iris_FogStart, iris_FogEnd, 1.0 / (iris_FogEnd - iris_FogStart));";
   private static final String VERTEX_FOG_COORD_OUTPUT_DECLARATION = "out float iris_FogFragCoord;";
   private static final String VERTEX_FOG_COORD_INITIALIZATION = "iris_FogFragCoord = 0.0;";
   private static final String VERTEX_FRONT_COLOR_DETECTION_NAME = "gl_FrontColor";
   private static final String VERTEX_FRONT_COLOR_SOURCE_NAME = "gl_FrontColor";
   private static final String VERTEX_FRONT_COLOR_REPLACEMENT_NAME = "irs_Color";
   private static final String VERTEX_FRONT_COLOR_OUTPUT_DECLARATION = "out vec4 irs_Color;";
   private static final String VERTEX_TEXCOORD_DETECTION_NAME = "gl_TexCoord";
   private static final String VERTEX_TEXCOORD_SOURCE_NAME = "gl_TexCoord";
   private static final String VERTEX_TEXCOORD_REPLACEMENT_NAME = "irs_texCoords";
   private static final String VERTEX_TEXCOORD_OUTPUT_ARRAY_DECLARATION = "out vec4 irs_texCoords[8];";
   private static final String FRAGMENT_FOG_COORD_INPUT_DECLARATION = "in float iris_FogFragCoord;";
   private static final String FRAGMENT_COLOR_DETECTION_NAME = "gl_FragColor";
   private static final String FRAGMENT_COLOR_SOURCE_NAME = "gl_FragColor";
   private static final String FRAGMENT_COLOR_REPLACEMENT_NAME = "iris_FragData0";
   private static final String FRAGMENT_TEXCOORD_DETECTION_NAME = "gl_TexCoord";
   private static final String FRAGMENT_TEXCOORD_SOURCE_NAME = "gl_TexCoord";
   private static final String FRAGMENT_TEXCOORD_REPLACEMENT_NAME = "irs_texCoords";
   private static final String FRAGMENT_TEXCOORD_INPUT_ARRAY_DECLARATION = "in vec4 irs_texCoords[8];";
   private static final String FRAGMENT_VERTEX_COLOR_DETECTION_NAME = "gl_Color";
   private static final String FRAGMENT_VERTEX_COLOR_SOURCE_NAME = "gl_Color";
   private static final String FRAGMENT_VERTEX_COLOR_REPLACEMENT_NAME = "irs_Color";
   private static final String FRAGMENT_VERTEX_COLOR_INPUT_DECLARATION = "in vec4 irs_Color;";
   private static final String FRAGMENT_VERTEX_ALPHA_INPUT_DECLARATION = "in float iris_vertexAlpha;";
   private static final String FRAGMENT_VERTEX_ALPHA_DISCARD_STATEMENT = "if (!(iris_FragData0.a > iris_vertexAlpha)) { discard; }";
   private static final String FRAGMENT_ALPHA_TEST_UNIFORM_DECLARATION = "uniform float iris_currentAlphaTest;";
   private static final String LEGACY_ATTRIBUTE_KEYWORD = "attribute";
   private static final String MODERN_ATTRIBUTE_QUALIFIER = "in";
   private static final String LEGACY_VARYING_KEYWORD = "varying";
   private static final String VERTEX_VARYING_QUALIFIER = "out";
   private static final String FRAGMENT_VARYING_QUALIFIER = "in";
   private static final String LEGACY_TEXTURE_2D_FUNCTION_NAME = "texture2D";
   private static final String TEXTURE_2D_REPLACEMENT_FUNCTION_NAME = "texture";
   private static final String LEGACY_TEXTURE_3D_FUNCTION_NAME = "texture3D";
   private static final String TEXTURE_3D_REPLACEMENT_FUNCTION_NAME = "texture";
   private static final String LEGACY_TEXTURE_CUBE_FUNCTION_NAME = "textureCube";
   private static final String TEXTURE_CUBE_REPLACEMENT_FUNCTION_NAME = "texture";
   private static final String LEGACY_TEXTURE_2D_LOD_FUNCTION_NAME = "texture2DLod";
   private static final String TEXTURE_2D_LOD_REPLACEMENT_FUNCTION_NAME = "textureLod";
   private static final String LEGACY_TEXTURE_3D_LOD_FUNCTION_NAME = "texture3DLod";
   private static final String TEXTURE_3D_LOD_REPLACEMENT_FUNCTION_NAME = "textureLod";
   private static final String LEGACY_TEXTURE_CUBE_LOD_FUNCTION_NAME = "textureCubeLod";
   private static final String TEXTURE_CUBE_LOD_REPLACEMENT_FUNCTION_NAME = "textureLod";
   private static final String LEGACY_TEXTURE_2D_LOD_EXT_FUNCTION_NAME = "texture2DLodEXT";
   private static final String TEXTURE_2D_LOD_EXT_REPLACEMENT_FUNCTION_NAME = "textureLod";
   private static final String LEGACY_TEXTURE_2D_PROJ_FUNCTION_NAME = "texture2DProj";
   private static final String TEXTURE_2D_PROJ_REPLACEMENT_FUNCTION_NAME = "textureProj";
   private static final String LEGACY_TEXTURE_3D_PROJ_FUNCTION_NAME = "texture3DProj";
   private static final String TEXTURE_3D_PROJ_REPLACEMENT_FUNCTION_NAME = "textureProj";
   private static final String LEGACY_TEXTURE_2D_PROJ_LOD_FUNCTION_NAME = "texture2DProjLod";
   private static final String TEXTURE_2D_PROJ_LOD_REPLACEMENT_FUNCTION_NAME = "textureProjLod";
   private static final String LEGACY_TEXTURE_2D_GRAD_FUNCTION_NAME = "texture2DGrad";
   private static final String TEXTURE_2D_GRAD_REPLACEMENT_FUNCTION_NAME = "textureGrad";
   private static final String LEGACY_TEXTURE_2D_GRAD_ARB_FUNCTION_NAME = "texture2DGradARB";
   private static final String TEXTURE_2D_GRAD_ARB_REPLACEMENT_FUNCTION_NAME = "textureGrad";
   private static final String LEGACY_TEXTURE_2D_GRAD_EXT_FUNCTION_NAME = "texture2DGradEXT";
   private static final String TEXTURE_2D_GRAD_EXT_REPLACEMENT_FUNCTION_NAME = "textureGrad";
   private static final String LEGACY_TEXTURE_3D_GRAD_FUNCTION_NAME = "texture3DGrad";
   private static final String TEXTURE_3D_GRAD_REPLACEMENT_FUNCTION_NAME = "textureGrad";
   private static final String LEGACY_TEXEL_FETCH_2D_FUNCTION_NAME = "texelFetch2D";
   private static final String TEXEL_FETCH_2D_REPLACEMENT_FUNCTION_NAME = "texelFetch";
   private static final String LEGACY_TEXEL_FETCH_3D_FUNCTION_NAME = "texelFetch3D";
   private static final String TEXEL_FETCH_3D_REPLACEMENT_FUNCTION_NAME = "texelFetch";
   private static final String LEGACY_TEXTURE_SIZE_2D_FUNCTION_NAME = "textureSize2D";
   private static final String TEXTURE_SIZE_2D_REPLACEMENT_FUNCTION_NAME = "textureSize";
   private static final String LEGACY_SHADOW_2D_FUNCTION_NAME = "shadow2D";
   private static final String SHADOW_2D_REPLACEMENT_FUNCTION_NAME = "texture";
   private static final String LEGACY_SHADOW_2D_LOD_FUNCTION_NAME = "shadow2DLod";
   private static final String SHADOW_2D_LOD_REPLACEMENT_FUNCTION_NAME = "textureLod";
   private static final String LEGACY_SHADOW_2D_PROJ_FUNCTION_NAME = "shadow2DProj";
   private static final String SHADOW_2D_PROJ_REPLACEMENT_FUNCTION_NAME = "textureProj";
   private static final String OVERLAY_REMOVED_COLOR_DECLARATION_NAME = "entityColor";
   private static final String OVERLAY_SAMPLER_UNIFORM_DECLARATION = "uniform sampler2D iris_overlay;";
   private static final String OVERLAY_VERTEX_COLOR_OUTPUT_DECLARATION = "out vec4 entityColor;";
   private static final String OVERLAY_UV_INPUT_DECLARATION = "in ivec2 iris_UV1;";
   private static final String OVERLAY_MAIN_WRAPPER_NAME = "irisMain_overlayColor";
   private static final String OVERLAY_MAIN_PROLOGUE_BODY = "vec4 iris_overlayColor = texelFetch(iris_overlay, iris_UV1, 0);\nentityColor = vec4(iris_overlayColor.rgb, 1.0 - iris_overlayColor.a);\n";
   private static final String OVERLAY_FRAGMENT_COLOR_DETECTION_NAME = "entityColor";
   private static final String OVERLAY_FRAGMENT_COLOR_INPUT_DECLARATION = "in vec4 entityColor;";
   private static final String LEGACY_CHUNK_FADE_DETECTION_NAME = "mc_chunkFade";
   private static final String LEGACY_CHUNK_FADE_DECLARATION_SEARCH_NAME = "mc_chunkFade";
   private static final String LEGACY_CHUNK_FADE_FALLBACK_DECLARATION = "const float mc_chunkFade = -1.0;";
   private static final String LEGACY_LIGHTMAP_TEXCOORD_SOURCE_NAME = "gl_MultiTexCoord2";
   private static final String LEGACY_LIGHTMAP_TEXCOORD_REPLACEMENT_NAME = "gl_MultiTexCoord1";
   private static final String LEGACY_ENABLED_UV0_SOURCE_NAME = "gl_MultiTexCoord0";
   private static final String LEGACY_ENABLED_UV0_REPLACEMENT_EXPRESSION = "vec4(iris_UV0, 0.0, 1.0)";
   private static final String LEGACY_UV0_INPUT_DECLARATION = "in vec2 iris_UV0;";
   private static final String LEGACY_DISABLED_UV0_SOURCE_NAME = "gl_MultiTexCoord0";
   private static final String LEGACY_DISABLED_UV0_CENTER_EXPRESSION = "vec4(0.5, 0.5, 0.0, 1.0)";
   private static final String LEGACY_ENABLED_LIGHTMAP_SOURCE_NAME = "gl_MultiTexCoord1";
   private static final String LEGACY_ENABLED_LIGHTMAP_REPLACEMENT_EXPRESSION = "vec4(iris_UV2, 0.0, 1.0)";
   private static final String LEGACY_LIGHTMAP_INPUT_DECLARATION = "in ivec2 iris_UV2;";
   private static final String LEGACY_DISABLED_LIGHTMAP_SOURCE_NAME = "gl_MultiTexCoord1";
   private static final String LEGACY_DISABLED_LIGHTMAP_FULLBRIGHT_EXPRESSION = "vec4(240.0, 240.0, 0.0, 1.0)";
   private static final String LEGACY_MID_TEXCOORD_DETECTION_NAME = "gl_MultiTexCoord3";
   private static final String LEGACY_MID_TEXCOORD_REPLACEMENT_DETECTION_NAME = "mc_midTexCoord";
   private static final String LEGACY_MID_TEXCOORD_SOURCE_NAME = "gl_MultiTexCoord3";
   private static final String LEGACY_MID_TEXCOORD_REPLACEMENT_NAME = "mc_midTexCoord";
   private static final String LEGACY_MID_TEXCOORD_INPUT_DECLARATION = "in vec4 mc_midTexCoord;";
   private static final String LEGACY_UNUSED_TEXCOORD_REPLACEMENT_EXPRESSION = "vec4(0.0, 0.0, 0.0, 1.0)";
   private static final String LEGACY_COLOR_MODULATOR_UNIFORM_DECLARATION = "uniform vec4 iris_ColorModulator;";
   private static final String LEGACY_VERTEX_ALPHA_COLOR_SOURCE_NAME = "gl_Color";
   private static final String LEGACY_VERTEX_ALPHA_COLOR_REPLACEMENT_EXPRESSION = "vec4((iris_Color * iris_ColorModulator).rgb, iris_ColorModulator.a)";
   private static final String LEGACY_VERTEX_ALPHA_OUTPUT_DECLARATION = "out float iris_vertexAlpha;";
   private static final String LEGACY_VERTEX_ALPHA_CAPTURE_STATEMENT = "iris_vertexAlpha = iris_Color.a;";
   private static final String LEGACY_VERTEX_COLOR_SOURCE_NAME = "gl_Color";
   private static final String LEGACY_VERTEX_COLOR_REPLACEMENT_EXPRESSION = "iris_Color * iris_ColorModulator";
   private static final String LEGACY_VERTEX_COLOR_INPUT_DECLARATION = "in vec4 iris_Color;";
   private static final String LEGACY_GLINT_ALPHA_UNIFORM_DECLARATION = "uniform float iris_GlintAlpha;";
   private static final String LEGACY_GLINT_COLOR_SOURCE_NAME = "gl_Color";
   private static final String LEGACY_GLINT_COLOR_REPLACEMENT_EXPRESSION = "vec4(iris_ColorModulator.rgb, iris_ColorModulator.a * iris_GlintAlpha)";
   private static final String LEGACY_UNCOLORED_SOURCE_NAME = "gl_Color";
   private static final String LEGACY_UNCOLORED_REPLACEMENT_NAME = "iris_ColorModulator";
   private static final String LEGACY_LINE_NORMAL_SOURCE_NAME = "gl_Normal";
   private static final String LEGACY_LINE_NORMAL_REPLACEMENT_EXPRESSION = "vec3(0.0, 0.0, 1.0)";
   private static final String LEGACY_VERTEX_NORMAL_SOURCE_NAME = "gl_Normal";
   private static final String LEGACY_VERTEX_NORMAL_REPLACEMENT_NAME = "iris_Normal";
   private static final String LEGACY_NORMAL_INPUT_DECLARATION = "in vec3 iris_Normal;";
   private static final String LEGACY_DISABLED_NORMAL_SOURCE_NAME = "gl_Normal";
   private static final String LEGACY_DISABLED_NORMAL_REPLACEMENT_EXPRESSION = "vec3(0.0, 0.0, 1.0)";
   private static final String LEGACY_LIGHTMAP_MATRIX_UNIFORM_DECLARATION = "uniform mat4 iris_LightmapTextureMatrix;";
   private static final String LEGACY_TEXTURE_MATRIX_UNIFORM_DECLARATION = "uniform mat4 iris_TextureMat;";
   private static final String LEGACY_MODELVIEW_MATRIX_UNIFORM_DECLARATION = "uniform mat4 iris_ModelViewMat;";
   private static final String LEGACY_PRIMARY_TEXTURE_MATRIX_SOURCE_NAME = "gl_TextureMatrix";
   private static final String LEGACY_PRIMARY_TEXTURE_MATRIX_REPLACEMENT_EXPRESSION = "iris_TextureMat";
   private static final String LEGACY_SECONDARY_TEXTURE_MATRIX_SOURCE_NAME = "gl_TextureMatrix";
   private static final String LEGACY_SECONDARY_TEXTURE_MATRIX_REPLACEMENT_EXPRESSION = "iris_LightmapTextureMatrix";
   private static final String LEGACY_TERTIARY_TEXTURE_MATRIX_SOURCE_NAME = "gl_TextureMatrix";
   private static final String LEGACY_TERTIARY_TEXTURE_MATRIX_REPLACEMENT_EXPRESSION = "iris_LightmapTextureMatrix";
   private static final String LEGACY_NORMAL_MATRIX_SOURCE_NAME = "gl_NormalMatrix";
   private static final String LEGACY_NORMAL_MATRIX_REPLACEMENT_EXPRESSION = "iris_NormalMat";
   private static final String LEGACY_MODELVIEW_INVERSE_SOURCE_NAME = "gl_ModelViewMatrixInverse";
   private static final String LEGACY_MODELVIEW_INVERSE_REPLACEMENT_EXPRESSION = "iris_ModelViewMatInverse";
   private static final String LEGACY_PROJECTION_INVERSE_SOURCE_NAME = "gl_ProjectionMatrixInverse";
   private static final String LEGACY_PROJECTION_INVERSE_REPLACEMENT_EXPRESSION = "iris_ProjMatInverse";
   private static final String LEGACY_NORMAL_MATRIX_UNIFORM_DECLARATION = "uniform mat3 iris_NormalMat;";
   private static final String LEGACY_PROJECTION_INVERSE_UNIFORM_DECLARATION = "uniform mat4 iris_ProjMatInverse;";
   private static final String LEGACY_MODELVIEW_INVERSE_UNIFORM_DECLARATION = "uniform mat4 iris_ModelViewMatInverse;";
   private static final String LEGACY_VERTEX_POSITION_INPUT_DECLARATION = "in vec3 iris_Position;";
   private static final String LEGACY_FTRANSFORM_SOURCE_NAME = "ftransform";
   private static final String LEGACY_FTRANSFORM_REPLACEMENT_EXPRESSION = "gl_ModelViewProjectionMatrix * gl_Vertex";
   private static final String LEGACY_LINE_VERTEX_SOURCE_NAME = "gl_Vertex";
   private static final String LEGACY_LINE_VERTEX_OFFSET_EXPRESSION = "vec4(iris_Position + iris_vertex_offset, 1.0)";
   private static final String LEGACY_LINE_VERTEX_OFFSET_DECLARATION = "vec3 iris_vertex_offset = vec3(0.0);";
   private static final String LEGACY_LINE_SCREEN_SIZE_UNIFORM_DECLARATION = "uniform vec2 iris_ScreenSize;";
   private static final String LEGACY_LINE_WIDTH_UNIFORM_DECLARATION = "uniform float iris_LineWidth;";
   private static final String LEGACY_LINE_MAIN_WRAPPER_NAME = "irisMain_lines";
   private static final String LEGACY_LINE_MAIN_WRAPPER_BODY = "iris_vertex_offset = iris_Normal;\nirisMain_lines();\nvec4 linePosEnd = gl_Position;\ngl_Position = vec4(0.0);\niris_vertex_offset = vec3(0.0);\nirisMain_lines();\nvec4 linePosStart = gl_Position;\nvec3 ndc1 = linePosStart.xyz / linePosStart.w;\nvec3 ndc2 = linePosEnd.xyz / linePosEnd.w;\nvec2 lineScreenDirection = normalize((ndc2.xy - ndc1.xy) * iris_ScreenSize);\nvec2 lineOffset = vec2(-lineScreenDirection.y, lineScreenDirection.x) * iris_LineWidth / iris_ScreenSize;\nif (lineOffset.x < 0.0) { lineOffset *= -1.0; }\nif (gl_VertexID % 2 == 0) { gl_Position = vec4((ndc1 + vec3(lineOffset, 0.0)) * linePosStart.w, linePosStart.w); }\nelse { gl_Position = vec4((ndc1 - vec3(lineOffset, 0.0)) * linePosStart.w, linePosStart.w); }\nreturn;\n";
   private static final String LEGACY_VERTEX_SOURCE_NAME = "gl_Vertex";
   private static final String LEGACY_VERTEX_REPLACEMENT_EXPRESSION = "vec4(iris_Position, 1.0)";
   private static final String LEGACY_MODELVIEW_PROJECTION_SOURCE_NAME = "gl_ModelViewProjectionMatrix";
   private static final String LEGACY_MODELVIEW_PROJECTION_REPLACEMENT_EXPRESSION = "gl_ProjectionMatrix * gl_ModelViewMatrix";
   private static final String LEGACY_CHUNK_MODELVIEW_SOURCE_NAME = "gl_ModelViewMatrix";
   private static final String LEGACY_CHUNK_MODELVIEW_TRANSLATION_EXPRESSION = "iris_ModelViewMat * iris_translate(iris_ModelOffset)";
   private static final String LEGACY_CHUNK_MODEL_OFFSET_UNIFORM_DECLARATION = "uniform vec3 iris_ModelOffset;";
   private static final String LEGACY_CHUNK_TRANSLATION_HELPER_FUNCTION = "mat4 iris_translate(vec3 offset) { return mat4(1.0, 0.0, 0.0, 0.0, 0.0, 1.0, 0.0, 0.0, 0.0, 0.0, 1.0, 0.0, offset.x, offset.y, offset.z, 1.0); }";
   private static final String LEGACY_LINE_VIEW_SHRINK_DECLARATION = "const float iris_VIEW_SHRINK = 1.0 - (1.0 / 256.0);";
   private static final String LEGACY_LINE_VIEW_SCALE_DECLARATION = "const mat4 iris_VIEW_SCALE = mat4(iris_VIEW_SHRINK, 0.0, 0.0, 0.0, 0.0, iris_VIEW_SHRINK, 0.0, 0.0, 0.0, 0.0, iris_VIEW_SHRINK, 0.0, 0.0, 0.0, 0.0, 1.0);";
   private static final String LEGACY_LINE_MODELVIEW_SOURCE_NAME = "gl_ModelViewMatrix";
   private static final String LEGACY_LINE_MODELVIEW_SHRINK_EXPRESSION = "iris_VIEW_SCALE * iris_ModelViewMat";
   private static final String LEGACY_PLAIN_MODELVIEW_SOURCE_NAME = "gl_ModelViewMatrix";
   private static final String LEGACY_PLAIN_MODELVIEW_REPLACEMENT_NAME = "iris_ModelViewMat";
   private static final String LEGACY_PROJECTION_SOURCE_NAME = "gl_ProjectionMatrix";
   private static final String LEGACY_PROJECTION_REPLACEMENT_NAME = "iris_ProjMat";
   private static final String LEGACY_PROJECTION_UNIFORM_DECLARATION = "uniform mat4 iris_ProjMat;";
   private static final String MODERN_ALPHA_TEST_SOURCE_NAME = "alphaTestRef";
   private static final String MODERN_ALPHA_TEST_REPLACEMENT_NAME = "iris_currentAlphaTest";
   private static final String MODERN_MODELVIEW_PROJECTION_SOURCE_NAME = "gl_ModelViewProjectionMatrix";
   private static final String MODERN_MODELVIEW_PROJECTION_REPLACEMENT_EXPRESSION = "gl_ProjectionMatrix * gl_ModelViewMatrix";
   private static final String MODERN_MODELVIEW_INPUT_SOURCE_NAME = "modelViewMatrix";
   private static final String MODERN_MODELVIEW_INPUT_REPLACEMENT_NAME = "iris_ModelViewMat";
   private static final String MODERN_GL_MODELVIEW_SOURCE_NAME = "gl_ModelViewMatrix";
   private static final String MODERN_GL_MODELVIEW_REPLACEMENT_NAME = "iris_ModelViewMat";
   private static final String MODERN_MODELVIEW_INVERSE_INPUT_SOURCE_NAME = "modelViewMatrixInverse";
   private static final String MODERN_MODELVIEW_INVERSE_INPUT_REPLACEMENT_NAME = "iris_ModelViewMatInverse";
   private static final String MODERN_GL_MODELVIEW_INVERSE_SOURCE_NAME = "gl_ModelViewMatrixInverse";
   private static final String MODERN_GL_MODELVIEW_INVERSE_REPLACEMENT_NAME = "iris_ModelViewMatInverse";
   private static final String MODERN_PROJECTION_INPUT_SOURCE_NAME = "projectionMatrix";
   private static final String MODERN_PROJECTION_INPUT_REPLACEMENT_NAME = "iris_ProjMat";
   private static final String MODERN_GL_PROJECTION_SOURCE_NAME = "gl_ProjectionMatrix";
   private static final String MODERN_GL_PROJECTION_REPLACEMENT_NAME = "iris_ProjMat";
   private static final String MODERN_PROJECTION_INVERSE_INPUT_SOURCE_NAME = "projectionMatrixInverse";
   private static final String MODERN_PROJECTION_INVERSE_INPUT_REPLACEMENT_NAME = "iris_ProjMatInverse";
   private static final String MODERN_GL_PROJECTION_INVERSE_SOURCE_NAME = "gl_ProjectionMatrixInverse";
   private static final String MODERN_GL_PROJECTION_INVERSE_REPLACEMENT_NAME = "iris_ProjMatInverse";
   private static final String MODERN_TEXTURE_MATRIX_INPUT_SOURCE_NAME = "textureMatrix";
   private static final String MODERN_TEXTURE_MATRIX_INPUT_REPLACEMENT_NAME = "iris_TextureMat";
   private static final String MODERN_PRIMARY_TEXTURE_MATRIX_SOURCE_NAME = "gl_TextureMatrix";
   private static final String MODERN_PRIMARY_TEXTURE_MATRIX_REPLACEMENT_EXPRESSION = "iris_TextureMat";
   private static final String MODERN_SECONDARY_TEXTURE_MATRIX_SOURCE_NAME = "gl_TextureMatrix";
   private static final String MODERN_SECONDARY_LIGHTMAP_MATRIX_EXPRESSION = "mat4(vec4(0.00390625, 0.0, 0.0, 0.0), vec4(0.0, 0.00390625, 0.0, 0.0), vec4(0.0, 0.0, 0.00390625, 0.0), vec4(0.03125, 0.03125, 0.03125, 1.0))";
   private static final String MODERN_TERTIARY_TEXTURE_MATRIX_SOURCE_NAME = "gl_TextureMatrix";
   private static final String MODERN_TERTIARY_LIGHTMAP_MATRIX_EXPRESSION = "mat4(vec4(0.00390625, 0.0, 0.0, 0.0), vec4(0.0, 0.00390625, 0.0, 0.0), vec4(0.0, 0.0, 0.00390625, 0.0), vec4(0.03125, 0.03125, 0.03125, 1.0))";
   private static final String MODERN_TEXTURE_MATRIX_DECLARATION_NAME = "iris_TextureMat";
   private static final String MODERN_TEXTURE_MATRIX_DECLARATION_TYPE = "uniform mat4";
   private static final String MODERN_PROJECTION_DECLARATION_NAME = "iris_ProjMat";
   private static final String MODERN_PROJECTION_DECLARATION_TYPE = "uniform mat4";
   private static final String MODERN_PROJECTION_INVERSE_DECLARATION_NAME = "iris_ProjMatInverse";
   private static final String MODERN_PROJECTION_INVERSE_DECLARATION_TYPE = "uniform mat4";
   private static final String MODERN_MODELVIEW_DECLARATION_NAME = "iris_ModelViewMat";
   private static final String MODERN_MODELVIEW_DECLARATION_TYPE = "uniform mat4";
   private static final String MODERN_MODELVIEW_INVERSE_DECLARATION_NAME = "iris_ModelViewMatInverse";
   private static final String MODERN_MODELVIEW_INVERSE_DECLARATION_TYPE = "uniform mat4";
   private static final String MODERN_NORMAL_MATRIX_INPUT_SOURCE_NAME = "normalMatrix";
   private static final String MODERN_NORMAL_MATRIX_INPUT_REPLACEMENT_NAME = "iris_NormalMat";
   private static final String MODERN_GL_NORMAL_MATRIX_SOURCE_NAME = "gl_NormalMatrix";
   private static final String MODERN_GL_NORMAL_MATRIX_REPLACEMENT_NAME = "iris_NormalMat";
   private static final String MODERN_NORMAL_MATRIX_DECLARATION_NAME = "iris_NormalMat";
   private static final String MODERN_NORMAL_MATRIX_DECLARATION_TYPE = "uniform mat3";
   private static final String MODERN_CHUNK_OFFSET_SOURCE_NAME = "chunkOffset";
   private static final String MODERN_CHUNK_OFFSET_REPLACEMENT_NAME = "iris_ModelOffset";
   private static final String MODERN_MODEL_OFFSET_DECLARATION_NAME = "iris_ModelOffset";
   private static final String MODERN_MODEL_OFFSET_DECLARATION_TYPE = "uniform vec3";
   private static final String MODERN_ALPHA_TEST_DECLARATION_NAME = "iris_currentAlphaTest";
   private static final String MODERN_ALPHA_TEST_DECLARATION_TYPE = "uniform float";
   private static final String MODERN_ALPHA_TEST_USAGE_NAME = "iris_currentAlphaTest";
   private static final String MODERN_FTRANSFORM_SOURCE_NAME = "ftransform";
   private static final String MODERN_FTRANSFORM_REPLACEMENT_EXPRESSION = "iris_ProjMat * iris_ModelViewMat * gl_Vertex";
   private static final String MODERN_GL_VERTEX_SOURCE_NAME = "gl_Vertex";
   private static final String MODERN_GL_VERTEX_REPLACEMENT_EXPRESSION = "vec4(iris_Position, 1.0)";
   private static final String MODERN_POSITION_SOURCE_NAME = "vaPosition";
   private static final String MODERN_POSITION_REPLACEMENT_NAME = "iris_Position";
   private static final String MODERN_ENABLED_COLOR_SOURCE_NAME = "vaColor";
   private static final String MODERN_ENABLED_COLOR_REPLACEMENT_EXPRESSION = "iris_Color * iris_ColorModulator";
   private static final String MODERN_ENABLED_GL_COLOR_SOURCE_NAME = "gl_Color";
   private static final String MODERN_ENABLED_GL_COLOR_REPLACEMENT_EXPRESSION = "iris_Color * iris_ColorModulator";
   private static final String MODERN_DISABLED_COLOR_SOURCE_NAME = "vaColor";
   private static final String MODERN_DISABLED_COLOR_REPLACEMENT_EXPRESSION = "iris_ColorModulator";
   private static final String MODERN_DISABLED_GL_COLOR_SOURCE_NAME = "gl_Color";
   private static final String MODERN_DISABLED_GL_COLOR_REPLACEMENT_EXPRESSION = "iris_ColorModulator";
   private static final String MODERN_NORMAL_SOURCE_NAME = "vaNormal";
   private static final String MODERN_NORMAL_REPLACEMENT_NAME = "iris_Normal";
   private static final String MODERN_GL_NORMAL_SOURCE_NAME = "gl_Normal";
   private static final String MODERN_GL_NORMAL_REPLACEMENT_NAME = "iris_Normal";
   private static final String MODERN_UV0_SOURCE_NAME = "vaUV0";
   private static final String MODERN_UV0_REPLACEMENT_NAME = "iris_UV0";
   private static final String MODERN_GL_UV0_SOURCE_NAME = "gl_MultiTexCoord0";
   private static final String MODERN_GL_UV0_REPLACEMENT_EXPRESSION = "vec4(iris_UV0, 0.0, 1.0)";
   private static final String MODERN_ENABLED_GL_UV1_SOURCE_NAME = "gl_MultiTexCoord1";
   private static final String MODERN_ENABLED_GL_UV1_REPLACEMENT_EXPRESSION = "vec4(iris_UV2, 0.0, 1.0)";
   private static final String MODERN_ENABLED_GL_UV2_SOURCE_NAME = "gl_MultiTexCoord2";
   private static final String MODERN_ENABLED_GL_UV2_REPLACEMENT_EXPRESSION = "vec4(iris_UV2, 0.0, 1.0)";
   private static final String MODERN_DISABLED_GL_UV1_SOURCE_NAME = "gl_MultiTexCoord1";
   private static final String MODERN_DISABLED_GL_UV1_FULLBRIGHT_EXPRESSION = "vec4(240.0, 240.0, 0.0, 1.0)";
   private static final String MODERN_DISABLED_GL_UV2_SOURCE_NAME = "gl_MultiTexCoord2";
   private static final String MODERN_DISABLED_GL_UV2_FULLBRIGHT_EXPRESSION = "vec4(240.0, 240.0, 0.0, 1.0)";
   private static final String MODERN_UV2_SOURCE_NAME = "vaUV2";
   private static final String MODERN_UV2_REPLACEMENT_NAME = "iris_UV2";
   private static final String MODERN_UV1_SOURCE_NAME = "vaUV1";
   private static final String MODERN_UV1_REPLACEMENT_NAME = "iris_UV1";
   private static final String MODERN_UNUSED_TEXCOORD_REPLACEMENT_EXPRESSION = "vec4(0.0, 0.0, 0.0, 1.0)";
   private static final String MODERN_COLOR_DECLARATION_NAME = "iris_Color";
   private static final String MODERN_COLOR_DECLARATION_TYPE = "in vec4";
   private static final String MODERN_COLOR_MODULATOR_DECLARATION_NAME = "iris_ColorModulator";
   private static final String MODERN_COLOR_MODULATOR_DECLARATION_TYPE = "uniform vec4";
   private static final String MODERN_POSITION_DECLARATION_NAME = "iris_Position";
   private static final String MODERN_POSITION_DECLARATION_TYPE = "in vec3";
   private static final String MODERN_NORMAL_DECLARATION_NAME = "iris_Normal";
   private static final String MODERN_NORMAL_DECLARATION_TYPE = "in vec3";
   private static final String MODERN_UV0_DECLARATION_NAME = "iris_UV0";
   private static final String MODERN_UV0_DECLARATION_TYPE = "in vec2";
   private static final String MODERN_UV1_DECLARATION_NAME = "iris_UV1";
   private static final String MODERN_UV1_DECLARATION_TYPE = "in ivec2";
   private static final String MODERN_UV2_DECLARATION_NAME = "iris_UV2";
   private static final String MODERN_UV2_DECLARATION_TYPE = "in ivec2";
   private static final String LEGACY_FULLSCREEN_TEXTURE_MATRIX_SOURCE_NAME = "gl_TextureMatrix";
   private static final String LEGACY_FULLSCREEN_TEXTURE_MATRIX_IDENTITY_EXPRESSION = "mat4(1.0)";
   private static final String LEGACY_FULLSCREEN_UV0_SOURCE_NAME = "gl_MultiTexCoord0";
   private static final String LEGACY_FULLSCREEN_UV0_REPLACEMENT_EXPRESSION = "vec4(UV0, 0.0, 1.0)";
   private static final String LEGACY_FULLSCREEN_UV0_INPUT_DECLARATION = "in vec2 UV0;";
   private static final String LEGACY_FULLSCREEN_UNUSED_TEXCOORD_EXPRESSION = "vec4(0.0, 0.0, 0.0, 1.0)";
   private static final String LEGACY_FULLSCREEN_COLOR_SOURCE_NAME = "gl_Color";
   private static final String LEGACY_FULLSCREEN_WHITE_COLOR_EXPRESSION = "vec4(1.0, 1.0, 1.0, 1.0)";
   private static final String LEGACY_FULLSCREEN_NORMAL_SOURCE_NAME = "gl_Normal";
   private static final String LEGACY_FULLSCREEN_NORMAL_REPLACEMENT_EXPRESSION = "vec3(0.0, 0.0, 1.0)";
   private static final String LEGACY_FULLSCREEN_POSITION_INPUT_DECLARATION = "in vec3 Position;";
   private static final String LEGACY_FULLSCREEN_FTRANSFORM_SOURCE_NAME = "ftransform";
   private static final String LEGACY_FULLSCREEN_FTRANSFORM_REPLACEMENT_EXPRESSION = "gl_ModelViewProjectionMatrix * gl_Vertex";
   private static final String LEGACY_FULLSCREEN_VERTEX_SOURCE_NAME = "gl_Vertex";
   private static final String LEGACY_FULLSCREEN_VERTEX_REPLACEMENT_EXPRESSION = "vec4(Position, 1.0)";
   private static final String LEGACY_FULLSCREEN_NORMAL_MATRIX_SOURCE_NAME = "gl_NormalMatrix";
   private static final String LEGACY_FULLSCREEN_NORMAL_MATRIX_IDENTITY_EXPRESSION = "mat3(1.0)";
   private static final String LEGACY_FULLSCREEN_MODELVIEW_PROJECTION_SOURCE_NAME = "gl_ModelViewProjectionMatrix";
   private static final String LEGACY_FULLSCREEN_MODELVIEW_PROJECTION_REPLACEMENT_EXPRESSION = "gl_ProjectionMatrix * gl_ModelViewMatrix";
   private static final String LEGACY_FULLSCREEN_MODELVIEW_SOURCE_NAME = "gl_ModelViewMatrix";
   private static final String LEGACY_FULLSCREEN_MODELVIEW_IDENTITY_EXPRESSION = "mat4(1.0)";
   private static final String LEGACY_FULLSCREEN_PROJECTION_SOURCE_NAME = "gl_ProjectionMatrix";
   private static final String LEGACY_FULLSCREEN_PROJECTION_REPLACEMENT_EXPRESSION = "mat4(vec4(2.0, 0.0, 0.0, 0.0), vec4(0.0, 2.0, 0.0, 0.0), vec4(0.0), vec4(-1.0, -1.0, 0.0, 1.0))";
   private static final String MODERN_FULLSCREEN_POSITION_SOURCE_NAME = "vaPosition";
   private static final String MODERN_FULLSCREEN_POSITION_REPLACEMENT_NAME = "Position";
   private static final String MODERN_FULLSCREEN_UV0_SOURCE_NAME = "vaUV0";
   private static final String MODERN_FULLSCREEN_UV0_REPLACEMENT_NAME = "UV0";
   private static final String MODERN_FULLSCREEN_MODELVIEW_SOURCE_NAME = "modelViewMatrix";
   private static final String MODERN_FULLSCREEN_MODELVIEW_IDENTITY_EXPRESSION = "mat4(1.0)";
   private static final String MODERN_FULLSCREEN_PROJECTION_SOURCE_NAME = "projectionMatrix";
   private static final String MODERN_FULLSCREEN_PROJECTION_REPLACEMENT_EXPRESSION = "mat4(vec4(2.0, 0.0, 0.0, 0.0), vec4(0.0, 2.0, 0.0, 0.0), vec4(0.0), vec4(-1.0, -1.0, 0.0, 1.0))";
   private static final String MODERN_FULLSCREEN_MODELVIEW_INVERSE_SOURCE_NAME = "modelViewMatrixInverse";
   private static final String MODERN_FULLSCREEN_MODELVIEW_INVERSE_IDENTITY_EXPRESSION = "mat4(1.0)";
   private static final String MODERN_FULLSCREEN_PROJECTION_INVERSE_SOURCE_NAME = "projectionMatrixInverse";
   private static final String MODERN_FULLSCREEN_PROJECTION_INVERSE_EXPRESSION = "inverse(mat4(vec4(2.0, 0.0, 0.0, 0.0), vec4(0.0, 2.0, 0.0, 0.0), vec4(0.0), vec4(-1.0, -1.0, 0.0, 1.0)))";
   private static final String MODERN_FULLSCREEN_TEXTURE_MATRIX_SOURCE_NAME = "textureMatrix";
   private static final String MODERN_FULLSCREEN_TEXTURE_MATRIX_IDENTITY_EXPRESSION = "mat4(1.0)";
   private static final String MODERN_FULLSCREEN_VERTEX_SOURCE_NAME = "gl_Vertex";
   private static final String MODERN_FULLSCREEN_VERTEX_REPLACEMENT_EXPRESSION = "vec4(Position, 1.0)";
   private static final String MODERN_FULLSCREEN_GL_UV0_SOURCE_NAME = "gl_MultiTexCoord0";
   private static final String MODERN_FULLSCREEN_GL_UV0_REPLACEMENT_EXPRESSION = "vec4(UV0, 0.0, 1.0)";
   private static final String MODERN_FULLSCREEN_POSITION_DECLARATION_NAME = "Position";
   private static final String MODERN_FULLSCREEN_POSITION_DECLARATION_TYPE = "in vec3";
   private static final String MODERN_FULLSCREEN_UV0_DECLARATION_NAME = "UV0";
   private static final String MODERN_FULLSCREEN_UV0_DECLARATION_TYPE = "in vec2";
   private static final String MODERN_FULLSCREEN_COLOR_SOURCE_NAME = "gl_Color";
   private static final String MODERN_FULLSCREEN_WHITE_COLOR_EXPRESSION = "vec4(1.0, 1.0, 1.0, 1.0)";
   private static final String BUILT_SOURCE_VERSION_DIRECTIVE_PREFIX = "#version ";
   private static final String BUILT_SOURCE_CORE_PROFILE_LINE_END = " core\n";
   private static final String WRAPPED_MAIN_SOURCE_FUNCTION_NAME = "main";
   private static final String MAIN_EPILOGUE_STATEMENT_SEPARATOR = "\n";
   private static final String MAIN_PROLOGUE_STATEMENT_SEPARATOR = "\n";
   private static final String MAIN_SEARCH_OPEN_BRACE_TOKEN = "{";
   private static final String MAIN_SEARCH_CLOSE_BRACE_TOKEN = "}";
   private static final String MAIN_FUNCTION_DETECTION_NAME = "main";
   private static final String MAIN_FUNCTION_OPEN_PAREN_TOKEN = "(";
   private static final String FUNCTION_BODY_OPEN_BRACE_TOKEN = "{";
   private static final String BODY_SEARCH_STATEMENT_TERMINATOR_TOKEN = ";";
   private static final String MATCHING_BODY_OPEN_BRACE_TOKEN = "{";
   private static final String MATCHING_BODY_CLOSE_BRACE_TOKEN = "}";
   private static final String MEMBER_ACCESS_DOT_TOKEN = ".";
   private static final String DECLARATION_SEARCH_SCOPE_OPEN_BRACE_TOKEN = "{";
   private static final String DECLARATION_SEARCH_SCOPE_CLOSE_BRACE_TOKEN = "}";
   private static final String DECLARATION_SEARCH_PARAMETER_OPEN_PAREN_TOKEN = "(";
   private static final String DECLARATION_SEARCH_PARAMETER_CLOSE_PAREN_TOKEN = ")";
   private static final String DECLARATION_SEARCH_PREVIOUS_STATEMENT_TERMINATOR_TOKEN = ";";
   private static final String DECLARATION_NAME_STATEMENT_BOUNDARY_TOKEN = ";";
   private static final String DECLARATION_NAME_ARRAY_BOUNDARY_TOKEN = "[";
   private static final String DECLARATION_NAME_INITIALIZER_BOUNDARY_TOKEN = "=";
   private static final String DECLARATION_SEARCH_FINAL_STATEMENT_TERMINATOR_TOKEN = ";";
   private static final String DECLARATION_SEARCH_PREVIOUS_SEPARATOR_TOKEN = ",";
   private static final String DECLARATION_SEARCH_FOLLOWING_SEPARATOR_TOKEN = ",";
   private static final String REMOVED_DECLARATION_SCOPE_OPEN_BRACE_TOKEN = "{";
   private static final String REMOVED_DECLARATION_SCOPE_CLOSE_BRACE_TOKEN = "}";
   private static final String REMOVED_DECLARATION_PREVIOUS_SEPARATOR_TOKEN = ",";
   private static final String REMOVED_DECLARATION_NEXT_SEPARATOR_TOKEN = ",";
   private static final String REMOVED_DECLARATION_STATEMENT_TERMINATOR_TOKEN = ";";
   private static final String REMOVED_FIRST_DECLARATOR_SEPARATOR_TOKEN = ",";
   private static final String BLANKED_TOKEN_WHITESPACE = " ";
   private static final String RENAMED_FUNCTION_OPEN_PAREN_TOKEN = "(";
   private static final String REPLACED_ARRAY_OPEN_BRACKET_TOKEN = "[";
   private static final String REPLACED_ARRAY_CLOSE_BRACKET_TOKEN = "]";
   private static final String LEGACY_FRAGMENT_OUTPUT_ARRAY_NAME = "gl_FragData";
   private static final String FRAGMENT_OUTPUT_OPEN_BRACKET_TOKEN = "[";
   private static final String FRAGMENT_OUTPUT_CLOSE_BRACKET_TOKEN = "]";
   private static final String NO_ARGUMENT_CALL_OPEN_PAREN_TOKEN = "(";
   private static final String NO_ARGUMENT_CALL_CLOSE_PAREN_TOKEN = ")";
   private static final String SHADOW_CALL_OPEN_PAREN_TOKEN = "(";
   private static final String SHADOW_ARGUMENT_NESTED_OPEN_PAREN_TOKEN = "(";
   private static final String SHADOW_ARGUMENT_CLOSE_PAREN_TOKEN = ")";
   private static final String SHADOW_RESULT_CLOSE_PAREN_TOKEN = ")";
   private static final String SHADOW_RESULT_OPEN_PAREN_TOKEN = "(";
   private static final String SHADOW_RESULT_VECTOR_TYPE_NAME = "vec4";
   private static final String LEGACY_TEXTURE_SAMPLER_DETECTION_NAME = "texture";
   private static final String LEGACY_GCOLOR_SAMPLER_DETECTION_NAME = "gcolor";
   private static final String LEGACY_TEXTURE_SAMPLER_RENAME_SOURCE_NAME = "texture";
   private static final String LEGACY_GCOLOR_SAMPLER_RENAME_SOURCE_NAME = "gcolor";
   private static final String DUPLICATE_SAMPLER_PRIMARY_SEARCH_NAME = "gtexture";
   private static final String DUPLICATE_SAMPLER_SECONDARY_SEARCH_NAME = "gtexture";
   private static final String DUPLICATE_SAMPLER_DECLARATION_TERMINATOR_TOKEN = ";";
   private static final String SAMPLER_REFERENCE_CALL_OPEN_PAREN_TOKEN = "(";
   private static final String SAMPLER_REFERENCE_REPLACEMENT_NAME = "gtexture";
   private static final String SAMPLER_UNIFORM_KEYWORD = "uniform";
   private static final String SAMPLER_TYPE_NAME_FRAGMENT = "sampler";
   private static final String TEXTURE_TARGET_1D_NAME = "TEXTURE_1D";
   private static final String TEXTURE_TARGET_3D_NAME = "TEXTURE_3D";
   private static final String TEXTURE_TARGET_RECTANGLE_NAME = "TEXTURE_RECTANGLE";
   private static final String SAMPLER_SUFFIX_1D = "1D";
   private static final String SAMPLER_SUFFIX_3D = "3D";
   private static final String SAMPLER_SUFFIX_RECTANGLE = "2DRect";
   private static final String SAMPLER_SUFFIX_DEFAULT_2D = "2D";
   private static final String MODERN_INPUT_POSITION_NAME = "vaPosition";
   private static final String MODERN_INPUT_COLOR_NAME = "vaColor";
   private static final String MODERN_INPUT_UV0_NAME = "vaUV0";
   private static final String MODERN_INPUT_UV1_NAME = "vaUV1";
   private static final String MODERN_INPUT_UV2_NAME = "vaUV2";
   private static final String MODERN_INPUT_NORMAL_NAME = "vaNormal";
   private static final String MODERN_INPUT_MODELVIEW_NAME = "modelViewMatrix";
   private static final String MODERN_INPUT_PROJECTION_NAME = "projectionMatrix";
   private static final String MODERN_INPUT_MODELVIEW_INVERSE_NAME = "modelViewMatrixInverse";
   private static final String MODERN_INPUT_PROJECTION_INVERSE_NAME = "projectionMatrixInverse";
   private static final String MODERN_INPUT_NORMAL_MATRIX_NAME = "normalMatrix";
   private static final String MODERN_INPUT_TEXTURE_MATRIX_NAME = "textureMatrix";
   private static final String MODERN_INPUT_CHUNK_OFFSET_NAME = "chunkOffset";
   private static final String MODERN_INPUT_ALPHA_TEST_NAME = "alphaTestRef";

   private int findSamplerUniform(String samplerName, int startIndex) {
      for (int tokenIndex = Math.max(startIndex, 0); tokenIndex < this.tokens.size(); tokenIndex++) {
         if (this.tokens.get(tokenIndex).isIdent(SAMPLER_UNIFORM_KEYWORD)) {
            int typeIndex = sg.GlslTokenizer.skipBlankForward(this.tokens, tokenIndex + 1);
            if (typeIndex < this.tokens.size()
               && this.tokens.get(typeIndex).type() == 0
               && isPrecisionQualifier(this.tokens.get(typeIndex).text())) {
               typeIndex = sg.GlslTokenizer.skipBlankForward(this.tokens, typeIndex + 1);
            }

            int nameIndex = typeIndex < this.tokens.size()
               ? sg.GlslTokenizer.skipBlankForward(this.tokens, typeIndex + 1)
               : this.tokens.size();
            if (nameIndex < this.tokens.size()
               && this.tokens.get(typeIndex).type() == 0
               && this.tokens.get(typeIndex).text().contains(SAMPLER_TYPE_NAME_FRAGMENT)
               && this.tokens.get(nameIndex).isIdent(samplerName)) {
               return tokenIndex;
            }
         }
      }

      return -1;
   }

   private void injectMainStatements() {
      if (!this.mainPrologue.isEmpty() || !this.mainEpilogue.isEmpty()) {
         int mainIndex = this.findMain();
         int openingBraceIndex = mainIndex < 0 ? -1 : this.findOpeningBrace(mainIndex);
         int closingBraceIndex = openingBraceIndex < 0 ? -1 : this.findMatchingClosingBrace(openingBraceIndex);
         if (closingBraceIndex >= 0) {
            if (!this.mainEpilogue.isEmpty()) {
               this.tokens.addAll(closingBraceIndex, sg.GlslTokenizer.tokenize("\n" + String.join(MAIN_EPILOGUE_STATEMENT_SEPARATOR, this.mainEpilogue) + "\n"));
            }

            if (!this.mainPrologue.isEmpty()) {
               this.tokens.addAll(openingBraceIndex + 1, sg.GlslTokenizer.tokenize("\n" + String.join(MAIN_PROLOGUE_STATEMENT_SEPARATOR, this.mainPrologue) + "\n"));
            }
         }
      }
   }

   private boolean isMemberAccess(int tokenIndex) {
      int previousIndex = sg.GlslTokenizer.skipBlankBackward(this.tokens, tokenIndex - 1);
      return previousIndex >= 0 && this.tokens.get(previousIndex).is(MEMBER_ACCESS_DOT_TOKEN);
   }

   private void rewriteShadowLookup(String oldFunctionName, String newFunctionName) {
      for (int functionIndex = this.tokens.size() - 1; functionIndex >= 0; functionIndex--) {
         if (this.tokens.get(functionIndex).isIdent(oldFunctionName) && !this.isMemberAccess(functionIndex)) {
            int openingParenthesisIndex = sg.GlslTokenizer.skipBlankForward(this.tokens, functionIndex + 1);
            if (openingParenthesisIndex < this.tokens.size() && this.tokens.get(openingParenthesisIndex).is(SHADOW_CALL_OPEN_PAREN_TOKEN)) {
               int nesting = 0;
               int closingParenthesisIndex = -1;

               for (int scanIndex = openingParenthesisIndex; scanIndex < this.tokens.size(); scanIndex++) {
                  sg.GlslTokenizer.Token token = this.tokens.get(scanIndex);
                  if (token.is(SHADOW_ARGUMENT_NESTED_OPEN_PAREN_TOKEN)) {
                     nesting++;
                  } else if (token.is(SHADOW_ARGUMENT_CLOSE_PAREN_TOKEN)) {
                     if (--nesting == 0) {
                        closingParenthesisIndex = scanIndex;
                        break;
                     }
                  }
               }

               if (closingParenthesisIndex > 0) {
                  this.tokens.set(functionIndex, new sg.GlslTokenizer.Token(0, newFunctionName));
                  this.tokens.add(closingParenthesisIndex + 1, new sg.GlslTokenizer.Token(2, SHADOW_RESULT_CLOSE_PAREN_TOKEN));
                  this.tokens.add(functionIndex, new sg.GlslTokenizer.Token(2, SHADOW_RESULT_OPEN_PAREN_TOKEN));
                  this.tokens.add(functionIndex, new sg.GlslTokenizer.Token(0, SHADOW_RESULT_VECTOR_TYPE_NAME));
               }
            }
         }
      }
   }

   private void renameIdentifier(String oldName, String newName) {
      for (int tokenIndex = 0; tokenIndex < this.tokens.size(); tokenIndex++) {
         if (this.tokens.get(tokenIndex).isIdent(oldName) && !this.isMemberAccess(tokenIndex)) {
            this.tokens.set(tokenIndex, new sg.GlslTokenizer.Token(0, newName));
         }
      }
   }

   private GlslCompatibilityTransformer(String source, int stage) {
      this.stage = stage;
      StringBuilder body = new StringBuilder();

      for (String line : source.split(SOURCE_LINE_SPLIT_PATTERN, -1)) {
         String trimmedLine = line.trim();
         if (trimmedLine.startsWith(SOURCE_VERSION_DIRECTIVE_PREFIX)) {
            this.parseVersion(trimmedLine);
            body.append('\n');
         } else if (trimmedLine.startsWith(SOURCE_EXTENSION_DIRECTIVE_PREFIX)) {
            String extension = trimmedLine.replaceAll(REQUIRED_EXTENSION_PATTERN, ENABLED_EXTENSION_REPLACEMENT);
            if (!this.extensions.contains(extension)) {
               this.extensions.add(extension);
            }

            body.append('\n');
         } else {
            body.append(line).append('\n');
         }
      }

      this.tokens = new ArrayList<>(sg.GlslTokenizer.tokenize(body.toString()));
   }

   private void rewriteCommonBuiltins(sg.GlslCompatibilityTransformer.Inputs inputs, boolean skipAlphaTest) {
      this.renameIdentifier(COMMON_FOG_COORD_SOURCE_NAME, COMMON_FOG_COORD_REPLACEMENT_NAME);
      if (this.containsIdentifier(COMMON_FOG_DETECTION_NAME)) {
         this.renameIdentifier(COMMON_FOG_SOURCE_NAME, COMMON_FOG_REPLACEMENT_NAME);
         this.declarations.add(FOG_COLOR_UNIFORM_DECLARATION);
         this.declarations.add(FOG_START_UNIFORM_DECLARATION);
         this.declarations.add(FOG_END_UNIFORM_DECLARATION);
         this.declarations.add(FOG_DENSITY_UNIFORM_DECLARATION);
         this.declarations.add(FOG_PARAMETERS_STRUCT_DECLARATION);
         this.declarations.add(FOG_PARAMETERS_INITIALIZER_DECLARATION);
      }

      if (this.stage == 0) {
         this.declarations.add(VERTEX_FOG_COORD_OUTPUT_DECLARATION);
         this.mainPrologue.add(VERTEX_FOG_COORD_INITIALIZATION);
         if (this.containsIdentifier(VERTEX_FRONT_COLOR_DETECTION_NAME)) {
            this.renameIdentifier(VERTEX_FRONT_COLOR_SOURCE_NAME, VERTEX_FRONT_COLOR_REPLACEMENT_NAME);
            this.declarations.add(VERTEX_FRONT_COLOR_OUTPUT_DECLARATION);
         }

         if (this.containsIdentifier(VERTEX_TEXCOORD_DETECTION_NAME)) {
            this.renameIdentifier(VERTEX_TEXCOORD_SOURCE_NAME, VERTEX_TEXCOORD_REPLACEMENT_NAME);
            this.declarations.add(VERTEX_TEXCOORD_OUTPUT_ARRAY_DECLARATION);
         }
      } else if (this.stage == 1) {
         this.declarations.add(FRAGMENT_FOG_COORD_INPUT_DECLARATION);
      }

      if (this.stage == 1) {
         TreeSet<Integer> outputLocations = new TreeSet<>();
         if (this.containsIdentifier(FRAGMENT_COLOR_DETECTION_NAME)) {
            this.renameIdentifier(FRAGMENT_COLOR_SOURCE_NAME, FRAGMENT_COLOR_REPLACEMENT_NAME);
            outputLocations.add(0);
         }

         if (this.containsIdentifier(FRAGMENT_TEXCOORD_DETECTION_NAME)) {
            this.renameIdentifier(FRAGMENT_TEXCOORD_SOURCE_NAME, FRAGMENT_TEXCOORD_REPLACEMENT_NAME);
            this.declarations.add(FRAGMENT_TEXCOORD_INPUT_ARRAY_DECLARATION);
         }

         if (this.containsIdentifier(FRAGMENT_VERTEX_COLOR_DETECTION_NAME)) {
            this.renameIdentifier(FRAGMENT_VERTEX_COLOR_SOURCE_NAME, FRAGMENT_VERTEX_COLOR_REPLACEMENT_NAME);
            this.declarations.add(FRAGMENT_VERTEX_COLOR_INPUT_DECLARATION);
         }

         outputLocations.addAll(this.rewriteFragmentOutputs());

         for (int outputLocation : outputLocations) {
            this.declarations.add("layout (location = " + outputLocation + ") out vec4 iris_FragData" + outputLocation + ";");
         }

         if (!skipAlphaTest && inputs != null && inputs.alpha != null && outputLocations.contains(0)) {
            if (inputs.vertexAlpha) {
               this.declarations.add(FRAGMENT_VERTEX_ALPHA_INPUT_DECLARATION);
               this.mainEpilogue.add(FRAGMENT_VERTEX_ALPHA_DISCARD_STATEMENT);
            } else {
               this.declarations.add(FRAGMENT_ALPHA_TEST_UNIFORM_DECLARATION);
               this.mainEpilogue.add("if (!(iris_FragData0.a " + inputs.alpha + " iris_currentAlphaTest)) { discard; }");
            }
         }
      }

      this.renameIdentifier(LEGACY_ATTRIBUTE_KEYWORD, MODERN_ATTRIBUTE_QUALIFIER);
      this.renameIdentifier(LEGACY_VARYING_KEYWORD, this.stage == 0 ? VERTEX_VARYING_QUALIFIER : FRAGMENT_VARYING_QUALIFIER);
      this.rewriteTextureSamplers();
      this.renameFunctionCalls(LEGACY_TEXTURE_2D_FUNCTION_NAME, TEXTURE_2D_REPLACEMENT_FUNCTION_NAME);
      this.renameFunctionCalls(LEGACY_TEXTURE_3D_FUNCTION_NAME, TEXTURE_3D_REPLACEMENT_FUNCTION_NAME);
      this.renameFunctionCalls(LEGACY_TEXTURE_CUBE_FUNCTION_NAME, TEXTURE_CUBE_REPLACEMENT_FUNCTION_NAME);
      this.renameFunctionCalls(LEGACY_TEXTURE_2D_LOD_FUNCTION_NAME, TEXTURE_2D_LOD_REPLACEMENT_FUNCTION_NAME);
      this.renameFunctionCalls(LEGACY_TEXTURE_3D_LOD_FUNCTION_NAME, TEXTURE_3D_LOD_REPLACEMENT_FUNCTION_NAME);
      this.renameFunctionCalls(LEGACY_TEXTURE_CUBE_LOD_FUNCTION_NAME, TEXTURE_CUBE_LOD_REPLACEMENT_FUNCTION_NAME);
      this.renameFunctionCalls(LEGACY_TEXTURE_2D_LOD_EXT_FUNCTION_NAME, TEXTURE_2D_LOD_EXT_REPLACEMENT_FUNCTION_NAME);
      this.renameFunctionCalls(LEGACY_TEXTURE_2D_PROJ_FUNCTION_NAME, TEXTURE_2D_PROJ_REPLACEMENT_FUNCTION_NAME);
      this.renameFunctionCalls(LEGACY_TEXTURE_3D_PROJ_FUNCTION_NAME, TEXTURE_3D_PROJ_REPLACEMENT_FUNCTION_NAME);
      this.renameFunctionCalls(LEGACY_TEXTURE_2D_PROJ_LOD_FUNCTION_NAME, TEXTURE_2D_PROJ_LOD_REPLACEMENT_FUNCTION_NAME);
      this.renameFunctionCalls(LEGACY_TEXTURE_2D_GRAD_FUNCTION_NAME, TEXTURE_2D_GRAD_REPLACEMENT_FUNCTION_NAME);
      this.renameFunctionCalls(LEGACY_TEXTURE_2D_GRAD_ARB_FUNCTION_NAME, TEXTURE_2D_GRAD_ARB_REPLACEMENT_FUNCTION_NAME);
      this.renameFunctionCalls(LEGACY_TEXTURE_2D_GRAD_EXT_FUNCTION_NAME, TEXTURE_2D_GRAD_EXT_REPLACEMENT_FUNCTION_NAME);
      this.renameFunctionCalls(LEGACY_TEXTURE_3D_GRAD_FUNCTION_NAME, TEXTURE_3D_GRAD_REPLACEMENT_FUNCTION_NAME);
      this.renameFunctionCalls(LEGACY_TEXEL_FETCH_2D_FUNCTION_NAME, TEXEL_FETCH_2D_REPLACEMENT_FUNCTION_NAME);
      this.renameFunctionCalls(LEGACY_TEXEL_FETCH_3D_FUNCTION_NAME, TEXEL_FETCH_3D_REPLACEMENT_FUNCTION_NAME);
      this.renameFunctionCalls(LEGACY_TEXTURE_SIZE_2D_FUNCTION_NAME, TEXTURE_SIZE_2D_REPLACEMENT_FUNCTION_NAME);
      this.rewriteShadowLookup(LEGACY_SHADOW_2D_FUNCTION_NAME, SHADOW_2D_REPLACEMENT_FUNCTION_NAME);
      this.rewriteShadowLookup(LEGACY_SHADOW_2D_LOD_FUNCTION_NAME, SHADOW_2D_LOD_REPLACEMENT_FUNCTION_NAME);
      this.rewriteShadowLookup(LEGACY_SHADOW_2D_PROJ_FUNCTION_NAME, SHADOW_2D_PROJ_REPLACEMENT_FUNCTION_NAME);
   }

   private void rewriteModernInputs(sg.GlslCompatibilityTransformer.Inputs inputs) {
      this.renameIdentifier(MODERN_ALPHA_TEST_SOURCE_NAME, MODERN_ALPHA_TEST_REPLACEMENT_NAME);
      this.replaceIdentifierWithExpression(MODERN_MODELVIEW_PROJECTION_SOURCE_NAME, MODERN_MODELVIEW_PROJECTION_REPLACEMENT_EXPRESSION);
      this.renameIdentifier(MODERN_MODELVIEW_INPUT_SOURCE_NAME, MODERN_MODELVIEW_INPUT_REPLACEMENT_NAME);
      this.renameIdentifier(MODERN_GL_MODELVIEW_SOURCE_NAME, MODERN_GL_MODELVIEW_REPLACEMENT_NAME);
      this.renameIdentifier(MODERN_MODELVIEW_INVERSE_INPUT_SOURCE_NAME, MODERN_MODELVIEW_INVERSE_INPUT_REPLACEMENT_NAME);
      this.renameIdentifier(MODERN_GL_MODELVIEW_INVERSE_SOURCE_NAME, MODERN_GL_MODELVIEW_INVERSE_REPLACEMENT_NAME);
      this.renameIdentifier(MODERN_PROJECTION_INPUT_SOURCE_NAME, MODERN_PROJECTION_INPUT_REPLACEMENT_NAME);
      this.renameIdentifier(MODERN_GL_PROJECTION_SOURCE_NAME, MODERN_GL_PROJECTION_REPLACEMENT_NAME);
      this.renameIdentifier(MODERN_PROJECTION_INVERSE_INPUT_SOURCE_NAME, MODERN_PROJECTION_INVERSE_INPUT_REPLACEMENT_NAME);
      this.renameIdentifier(MODERN_GL_PROJECTION_INVERSE_SOURCE_NAME, MODERN_GL_PROJECTION_INVERSE_REPLACEMENT_NAME);
      this.renameIdentifier(MODERN_TEXTURE_MATRIX_INPUT_SOURCE_NAME, MODERN_TEXTURE_MATRIX_INPUT_REPLACEMENT_NAME);
      this.replaceArrayElement(MODERN_PRIMARY_TEXTURE_MATRIX_SOURCE_NAME, 0, MODERN_PRIMARY_TEXTURE_MATRIX_REPLACEMENT_EXPRESSION);
      this.replaceArrayElement(MODERN_SECONDARY_TEXTURE_MATRIX_SOURCE_NAME, 1, MODERN_SECONDARY_LIGHTMAP_MATRIX_EXPRESSION);
      this.replaceArrayElement(MODERN_TERTIARY_TEXTURE_MATRIX_SOURCE_NAME, 2, MODERN_TERTIARY_LIGHTMAP_MATRIX_EXPRESSION);
      this.ensureDeclaration(MODERN_TEXTURE_MATRIX_DECLARATION_NAME, MODERN_TEXTURE_MATRIX_DECLARATION_TYPE);
      this.ensureDeclaration(MODERN_PROJECTION_DECLARATION_NAME, MODERN_PROJECTION_DECLARATION_TYPE);
      this.ensureDeclaration(MODERN_PROJECTION_INVERSE_DECLARATION_NAME, MODERN_PROJECTION_INVERSE_DECLARATION_TYPE);
      this.ensureDeclaration(MODERN_MODELVIEW_DECLARATION_NAME, MODERN_MODELVIEW_DECLARATION_TYPE);
      this.ensureDeclaration(MODERN_MODELVIEW_INVERSE_DECLARATION_NAME, MODERN_MODELVIEW_INVERSE_DECLARATION_TYPE);
      this.renameIdentifier(MODERN_NORMAL_MATRIX_INPUT_SOURCE_NAME, MODERN_NORMAL_MATRIX_INPUT_REPLACEMENT_NAME);
      this.renameIdentifier(MODERN_GL_NORMAL_MATRIX_SOURCE_NAME, MODERN_GL_NORMAL_MATRIX_REPLACEMENT_NAME);
      this.ensureDeclaration(MODERN_NORMAL_MATRIX_DECLARATION_NAME, MODERN_NORMAL_MATRIX_DECLARATION_TYPE);
      this.renameIdentifier(MODERN_CHUNK_OFFSET_SOURCE_NAME, MODERN_CHUNK_OFFSET_REPLACEMENT_NAME);
      this.ensureDeclaration(MODERN_MODEL_OFFSET_DECLARATION_NAME, MODERN_MODEL_OFFSET_DECLARATION_TYPE);
      this.ensureDeclarationIfUsed(MODERN_ALPHA_TEST_DECLARATION_NAME, MODERN_ALPHA_TEST_DECLARATION_TYPE, MODERN_ALPHA_TEST_USAGE_NAME);
      if (this.stage == 0) {
         this.replaceNoArgumentCall(MODERN_FTRANSFORM_SOURCE_NAME, MODERN_FTRANSFORM_REPLACEMENT_EXPRESSION);
         this.replaceIdentifierWithExpression(MODERN_GL_VERTEX_SOURCE_NAME, MODERN_GL_VERTEX_REPLACEMENT_EXPRESSION);
         this.renameIdentifier(MODERN_POSITION_SOURCE_NAME, MODERN_POSITION_REPLACEMENT_NAME);
         if (inputs.color) {
            this.replaceIdentifierWithExpression(MODERN_ENABLED_COLOR_SOURCE_NAME, MODERN_ENABLED_COLOR_REPLACEMENT_EXPRESSION);
            this.replaceIdentifierWithExpression(MODERN_ENABLED_GL_COLOR_SOURCE_NAME, MODERN_ENABLED_GL_COLOR_REPLACEMENT_EXPRESSION);
         } else {
            this.replaceIdentifierWithExpression(MODERN_DISABLED_COLOR_SOURCE_NAME, MODERN_DISABLED_COLOR_REPLACEMENT_EXPRESSION);
            this.replaceIdentifierWithExpression(MODERN_DISABLED_GL_COLOR_SOURCE_NAME, MODERN_DISABLED_GL_COLOR_REPLACEMENT_EXPRESSION);
         }

         this.renameIdentifier(MODERN_NORMAL_SOURCE_NAME, MODERN_NORMAL_REPLACEMENT_NAME);
         this.renameIdentifier(MODERN_GL_NORMAL_SOURCE_NAME, MODERN_GL_NORMAL_REPLACEMENT_NAME);
         this.renameIdentifier(MODERN_UV0_SOURCE_NAME, MODERN_UV0_REPLACEMENT_NAME);
         this.replaceIdentifierWithExpression(MODERN_GL_UV0_SOURCE_NAME, MODERN_GL_UV0_REPLACEMENT_EXPRESSION);
         if (inputs.light) {
            this.replaceIdentifierWithExpression(MODERN_ENABLED_GL_UV1_SOURCE_NAME, MODERN_ENABLED_GL_UV1_REPLACEMENT_EXPRESSION);
            this.replaceIdentifierWithExpression(MODERN_ENABLED_GL_UV2_SOURCE_NAME, MODERN_ENABLED_GL_UV2_REPLACEMENT_EXPRESSION);
         } else {
            this.replaceIdentifierWithExpression(MODERN_DISABLED_GL_UV1_SOURCE_NAME, MODERN_DISABLED_GL_UV1_FULLBRIGHT_EXPRESSION);
            this.replaceIdentifierWithExpression(MODERN_DISABLED_GL_UV2_SOURCE_NAME, MODERN_DISABLED_GL_UV2_FULLBRIGHT_EXPRESSION);
         }

         this.renameIdentifier(MODERN_UV2_SOURCE_NAME, MODERN_UV2_REPLACEMENT_NAME);
         this.renameIdentifier(MODERN_UV1_SOURCE_NAME, MODERN_UV1_REPLACEMENT_NAME);

         for (int textureCoordinateIndex = 3; textureCoordinateIndex <= 7; textureCoordinateIndex++) {
            this.replaceIdentifierWithExpression("gl_MultiTexCoord" + textureCoordinateIndex, MODERN_UNUSED_TEXCOORD_REPLACEMENT_EXPRESSION);
         }

         this.ensureDeclaration(MODERN_COLOR_DECLARATION_NAME, MODERN_COLOR_DECLARATION_TYPE);
         this.ensureDeclaration(MODERN_COLOR_MODULATOR_DECLARATION_NAME, MODERN_COLOR_MODULATOR_DECLARATION_TYPE);
         this.ensureDeclaration(MODERN_POSITION_DECLARATION_NAME, MODERN_POSITION_DECLARATION_TYPE);
         this.ensureDeclaration(MODERN_NORMAL_DECLARATION_NAME, MODERN_NORMAL_DECLARATION_TYPE);
         this.ensureDeclaration(MODERN_UV0_DECLARATION_NAME, MODERN_UV0_DECLARATION_TYPE);
         this.ensureDeclaration(MODERN_UV1_DECLARATION_NAME, MODERN_UV1_DECLARATION_TYPE);
         this.ensureDeclaration(MODERN_UV2_DECLARATION_NAME, MODERN_UV2_DECLARATION_TYPE);
      }
   }

   private int findOpeningBrace(int startIndex) {
      for (int tokenIndex = startIndex; tokenIndex < this.tokens.size(); tokenIndex++) {
         if (this.tokens.get(tokenIndex).is(FUNCTION_BODY_OPEN_BRACE_TOKEN)) {
            return tokenIndex;
         }

         if (this.tokens.get(tokenIndex).is(BODY_SEARCH_STATEMENT_TERMINATOR_TOKEN)) {
            return -1;
         }
      }

      return -1;
   }

   private int findMatchingClosingBrace(int openingBraceIndex) {
      int nesting = 0;

      for (int tokenIndex = openingBraceIndex; tokenIndex < this.tokens.size(); tokenIndex++) {
         sg.GlslTokenizer.Token token = this.tokens.get(tokenIndex);
         if (token.is(MATCHING_BODY_OPEN_BRACE_TOKEN)) {
            nesting++;
         } else if (token.is(MATCHING_BODY_CLOSE_BRACE_TOKEN)) {
            if (--nesting == 0) {
               return tokenIndex;
            }
         }
      }

      return -1;
   }

   private void blankRange(int startIndex, int endIndex) {
      for (int tokenIndex = startIndex; tokenIndex <= endIndex; tokenIndex++) {
         if (!this.tokens.get(tokenIndex).blank()) {
            this.tokens.set(tokenIndex, new sg.GlslTokenizer.Token(3, BLANKED_TOKEN_WHITESPACE));
         }
      }
   }

   private boolean usesModernInputs() {
      if (this.containsIdentifier(MODERN_VERTEX_ID_DETECTION_NAME)) {
         return true;
      }

      for (String inputName : MODERN_INPUT_NAMES) {
         if (this.containsIdentifier(inputName)) {
            return true;
         }
      }

      return false;
   }

   private void renameSamplerReferences(String samplerName) {
      for (int tokenIndex = 0; tokenIndex < this.tokens.size(); tokenIndex++) {
         if (this.tokens.get(tokenIndex).isIdent(samplerName) && !this.isMemberAccess(tokenIndex)) {
            int nextIndex = sg.GlslTokenizer.skipBlankForward(this.tokens, tokenIndex + 1);
            if (nextIndex >= this.tokens.size() || !this.tokens.get(nextIndex).is(SAMPLER_REFERENCE_CALL_OPEN_PAREN_TOKEN)) {
               this.tokens.set(tokenIndex, new sg.GlslTokenizer.Token(0, SAMPLER_REFERENCE_REPLACEMENT_NAME));
            }
         }
      }
   }

   private void rewriteLegacyFullscreenInputs() {
      for (int textureMatrixIndex = 0; textureMatrixIndex <= 7; textureMatrixIndex++) {
         this.replaceArrayElement(LEGACY_FULLSCREEN_TEXTURE_MATRIX_SOURCE_NAME, textureMatrixIndex, LEGACY_FULLSCREEN_TEXTURE_MATRIX_IDENTITY_EXPRESSION);
      }

      if (this.stage == 0) {
         this.replaceIdentifierWithExpression(LEGACY_FULLSCREEN_UV0_SOURCE_NAME, LEGACY_FULLSCREEN_UV0_REPLACEMENT_EXPRESSION);
         this.declarations.add(LEGACY_FULLSCREEN_UV0_INPUT_DECLARATION);

         for (int textureCoordinateIndex = 1; textureCoordinateIndex <= 7; textureCoordinateIndex++) {
            this.replaceIdentifierWithExpression("gl_MultiTexCoord" + textureCoordinateIndex, LEGACY_FULLSCREEN_UNUSED_TEXCOORD_EXPRESSION);
         }
      }

      this.replaceIdentifierWithExpression(LEGACY_FULLSCREEN_COLOR_SOURCE_NAME, LEGACY_FULLSCREEN_WHITE_COLOR_EXPRESSION);
      if (this.stage == 0) {
         this.replaceIdentifierWithExpression(LEGACY_FULLSCREEN_NORMAL_SOURCE_NAME, LEGACY_FULLSCREEN_NORMAL_REPLACEMENT_EXPRESSION);
         this.declarations.add(LEGACY_FULLSCREEN_POSITION_INPUT_DECLARATION);
         this.replaceNoArgumentCall(LEGACY_FULLSCREEN_FTRANSFORM_SOURCE_NAME, LEGACY_FULLSCREEN_FTRANSFORM_REPLACEMENT_EXPRESSION);
         this.replaceIdentifierWithExpression(LEGACY_FULLSCREEN_VERTEX_SOURCE_NAME, LEGACY_FULLSCREEN_VERTEX_REPLACEMENT_EXPRESSION);
      }

      this.replaceIdentifierWithExpression(LEGACY_FULLSCREEN_NORMAL_MATRIX_SOURCE_NAME, LEGACY_FULLSCREEN_NORMAL_MATRIX_IDENTITY_EXPRESSION);
      this.replaceIdentifierWithExpression(LEGACY_FULLSCREEN_MODELVIEW_PROJECTION_SOURCE_NAME, LEGACY_FULLSCREEN_MODELVIEW_PROJECTION_REPLACEMENT_EXPRESSION);
      this.replaceIdentifierWithExpression(LEGACY_FULLSCREEN_MODELVIEW_SOURCE_NAME, LEGACY_FULLSCREEN_MODELVIEW_IDENTITY_EXPRESSION);
      this.replaceIdentifierWithExpression(LEGACY_FULLSCREEN_PROJECTION_SOURCE_NAME, LEGACY_FULLSCREEN_PROJECTION_REPLACEMENT_EXPRESSION);
   }

   private boolean containsIdentifier(String name) {
      for (int tokenIndex = 0; tokenIndex < this.tokens.size(); tokenIndex++) {
         if (this.tokens.get(tokenIndex).isIdent(name) && !this.isMemberAccess(tokenIndex)) {
            return true;
         }
      }

      return false;
   }

   private int findMain() {
      int nesting = 0;
      int mainIndex = -1;

      for (int tokenIndex = 0; tokenIndex < this.tokens.size(); tokenIndex++) {
         sg.GlslTokenizer.Token token = this.tokens.get(tokenIndex);
         if (token.is(MAIN_SEARCH_OPEN_BRACE_TOKEN)) {
            nesting++;
         } else if (token.is(MAIN_SEARCH_CLOSE_BRACE_TOKEN)) {
            nesting--;
         } else if (nesting == 0 && token.isIdent(MAIN_FUNCTION_DETECTION_NAME) && !this.isMemberAccess(tokenIndex)) {
            int nextIndex = sg.GlslTokenizer.skipBlankForward(this.tokens, tokenIndex + 1);
            if (nextIndex < this.tokens.size() && this.tokens.get(nextIndex).is(MAIN_FUNCTION_OPEN_PAREN_TOKEN) && this.findOpeningBrace(tokenIndex) >= 0) {
               mainIndex = tokenIndex;
            }
         }
      }

      return mainIndex;
   }

   static String addMissingVertexOutputs(String vertexSource, String fragmentSource) {
      Map<String, sg.GlslCompatibilityTransformer.Varying> vertexOutputs = parseVaryings(vertexSource, EXISTING_VERTEX_OUTPUT_QUALIFIER);
      List<String> missingDeclarations = new ArrayList<>();

      for (sg.GlslCompatibilityTransformer.Varying varying : parseVaryings(fragmentSource, REQUIRED_FRAGMENT_INPUT_QUALIFIER).values()) {
         if (!vertexOutputs.containsKey(varying.name) && !varying.name.startsWith(RESERVED_BUILTIN_NAME_PREFIX)) {
            missingDeclarations.add(varying.declaration(ADDED_VERTEX_OUTPUT_QUALIFIER));
         }
      }

      if (missingDeclarations.isEmpty()) {
         return vertexSource;
      }

      StringBuilder result = new StringBuilder();
      boolean inserted = false;

      for (String line : vertexSource.split(VERTEX_OUTPUT_SOURCE_LINE_SPLIT_PATTERN, -1)) {
         String trimmedLine = line.trim();
         if (!inserted && !trimmedLine.startsWith(VERTEX_OUTPUT_VERSION_DIRECTIVE_PREFIX) && !trimmedLine.startsWith(VERTEX_OUTPUT_EXTENSION_DIRECTIVE_PREFIX)) {
            inserted = true;

            for (String declaration : missingDeclarations) {
               result.append(declaration).append('\n');
            }
         }

         result.append(line).append('\n');
      }

      return result.toString();
   }

   private void rewriteTextureSamplers() {
      boolean hasTextureSampler = this.findSamplerUniform(LEGACY_TEXTURE_SAMPLER_DETECTION_NAME) >= 0;
      boolean hasGcolorSampler = this.findSamplerUniform(LEGACY_GCOLOR_SAMPLER_DETECTION_NAME) >= 0;
      if (hasTextureSampler) {
         this.renameSamplerReferences(LEGACY_TEXTURE_SAMPLER_RENAME_SOURCE_NAME);
      }

      if (hasGcolorSampler) {
         this.renameSamplerReferences(LEGACY_GCOLOR_SAMPLER_RENAME_SOURCE_NAME);
      }

      if (hasTextureSampler && hasGcolorSampler) {
         int firstUniformIndex = this.findSamplerUniform(DUPLICATE_SAMPLER_PRIMARY_SEARCH_NAME);
         int duplicateUniformIndex = this.findSamplerUniform(DUPLICATE_SAMPLER_SECONDARY_SEARCH_NAME, firstUniformIndex + 1);
         if (duplicateUniformIndex >= 0) {
            int declarationEndIndex = duplicateUniformIndex;

            while (declarationEndIndex < this.tokens.size() && !this.tokens.get(declarationEndIndex).is(DUPLICATE_SAMPLER_DECLARATION_TERMINATOR_TOKEN)) {
               declarationEndIndex++;
            }

            this.blankRange(duplicateUniformIndex, Math.min(declarationEndIndex, this.tokens.size() - 1));
         }
      }
   }

   private void renameFunctionCalls(String oldName, String newName) {
      for (int tokenIndex = 0; tokenIndex < this.tokens.size(); tokenIndex++) {
         if (this.tokens.get(tokenIndex).isIdent(oldName) && !this.isMemberAccess(tokenIndex)) {
            int nextIndex = sg.GlslTokenizer.skipBlankForward(this.tokens, tokenIndex + 1);
            if (nextIndex < this.tokens.size() && this.tokens.get(nextIndex).is(RENAMED_FUNCTION_OPEN_PAREN_TOKEN)) {
               this.tokens.set(tokenIndex, new sg.GlslTokenizer.Token(0, newName));
            }
         }
      }
   }

   private void prependMainWrapper(String wrappedMainName, String prologue) {
      this.wrapMain(wrappedMainName, prologue + wrappedMainName + "();\n");
   }

   private void rewriteLegacyInputs(sg.GlslCompatibilityTransformer.Inputs inputs) {
      if (this.containsIdentifier(LEGACY_CHUNK_FADE_DETECTION_NAME) && !this.hasDeclaration(LEGACY_CHUNK_FADE_DECLARATION_SEARCH_NAME)) {
         this.declarations.add(LEGACY_CHUNK_FADE_FALLBACK_DECLARATION);
      }

      if (this.stage == 0) {
         this.renameIdentifier(LEGACY_LIGHTMAP_TEXCOORD_SOURCE_NAME, LEGACY_LIGHTMAP_TEXCOORD_REPLACEMENT_NAME);
         if (inputs.texture) {
            this.replaceIdentifierWithExpression(LEGACY_ENABLED_UV0_SOURCE_NAME, LEGACY_ENABLED_UV0_REPLACEMENT_EXPRESSION);
            this.declarations.add(LEGACY_UV0_INPUT_DECLARATION);
         } else {
            this.replaceIdentifierWithExpression(LEGACY_DISABLED_UV0_SOURCE_NAME, LEGACY_DISABLED_UV0_CENTER_EXPRESSION);
         }

         if (inputs.light) {
            this.replaceIdentifierWithExpression(LEGACY_ENABLED_LIGHTMAP_SOURCE_NAME, LEGACY_ENABLED_LIGHTMAP_REPLACEMENT_EXPRESSION);
            this.declarations.add(LEGACY_LIGHTMAP_INPUT_DECLARATION);
         } else {
            this.replaceIdentifierWithExpression(LEGACY_DISABLED_LIGHTMAP_SOURCE_NAME, LEGACY_DISABLED_LIGHTMAP_FULLBRIGHT_EXPRESSION);
         }

         if (this.containsIdentifier(LEGACY_MID_TEXCOORD_DETECTION_NAME) && !this.containsIdentifier(LEGACY_MID_TEXCOORD_REPLACEMENT_DETECTION_NAME)) {
            this.renameIdentifier(LEGACY_MID_TEXCOORD_SOURCE_NAME, LEGACY_MID_TEXCOORD_REPLACEMENT_NAME);
            this.declarations.add(LEGACY_MID_TEXCOORD_INPUT_DECLARATION);
         }

         for (int textureCoordinateIndex = 4; textureCoordinateIndex <= 7; textureCoordinateIndex++) {
            this.replaceIdentifierWithExpression("gl_MultiTexCoord" + textureCoordinateIndex, LEGACY_UNUSED_TEXCOORD_REPLACEMENT_EXPRESSION);
         }
      }

      this.declarations.add(LEGACY_COLOR_MODULATOR_UNIFORM_DECLARATION);
      if (inputs.color && this.stage == 0) {
         if (inputs.vertexAlpha) {
            this.replaceIdentifierWithExpression(LEGACY_VERTEX_ALPHA_COLOR_SOURCE_NAME, LEGACY_VERTEX_ALPHA_COLOR_REPLACEMENT_EXPRESSION);
            this.declarations.add(LEGACY_VERTEX_ALPHA_OUTPUT_DECLARATION);
            this.mainPrologue.add(LEGACY_VERTEX_ALPHA_CAPTURE_STATEMENT);
         } else {
            this.replaceIdentifierWithExpression(LEGACY_VERTEX_COLOR_SOURCE_NAME, LEGACY_VERTEX_COLOR_REPLACEMENT_EXPRESSION);
         }

         this.declarations.add(LEGACY_VERTEX_COLOR_INPUT_DECLARATION);
      } else if (inputs.glint) {
         this.declarations.add(LEGACY_GLINT_ALPHA_UNIFORM_DECLARATION);
         this.replaceIdentifierWithExpression(LEGACY_GLINT_COLOR_SOURCE_NAME, LEGACY_GLINT_COLOR_REPLACEMENT_EXPRESSION);
      } else {
         this.renameIdentifier(LEGACY_UNCOLORED_SOURCE_NAME, LEGACY_UNCOLORED_REPLACEMENT_NAME);
      }

      if (this.stage == 0) {
         if (inputs.normal) {
            if (inputs.lines) {
               this.replaceIdentifierWithExpression(LEGACY_LINE_NORMAL_SOURCE_NAME, LEGACY_LINE_NORMAL_REPLACEMENT_EXPRESSION);
            } else {
               this.renameIdentifier(LEGACY_VERTEX_NORMAL_SOURCE_NAME, LEGACY_VERTEX_NORMAL_REPLACEMENT_NAME);
            }

            this.declarations.add(LEGACY_NORMAL_INPUT_DECLARATION);
         } else {
            this.replaceIdentifierWithExpression(LEGACY_DISABLED_NORMAL_SOURCE_NAME, LEGACY_DISABLED_NORMAL_REPLACEMENT_EXPRESSION);
         }
      }

      this.declarations.add(LEGACY_LIGHTMAP_MATRIX_UNIFORM_DECLARATION);
      this.declarations.add(LEGACY_TEXTURE_MATRIX_UNIFORM_DECLARATION);
      this.declarations.add(LEGACY_MODELVIEW_MATRIX_UNIFORM_DECLARATION);
      this.replaceArrayElement(LEGACY_PRIMARY_TEXTURE_MATRIX_SOURCE_NAME, 0, LEGACY_PRIMARY_TEXTURE_MATRIX_REPLACEMENT_EXPRESSION);
      this.replaceArrayElement(LEGACY_SECONDARY_TEXTURE_MATRIX_SOURCE_NAME, 1, LEGACY_SECONDARY_TEXTURE_MATRIX_REPLACEMENT_EXPRESSION);
      this.replaceArrayElement(LEGACY_TERTIARY_TEXTURE_MATRIX_SOURCE_NAME, 2, LEGACY_TERTIARY_TEXTURE_MATRIX_REPLACEMENT_EXPRESSION);
      this.replaceIdentifierWithExpression(LEGACY_NORMAL_MATRIX_SOURCE_NAME, LEGACY_NORMAL_MATRIX_REPLACEMENT_EXPRESSION);
      this.replaceIdentifierWithExpression(LEGACY_MODELVIEW_INVERSE_SOURCE_NAME, LEGACY_MODELVIEW_INVERSE_REPLACEMENT_EXPRESSION);
      this.replaceIdentifierWithExpression(LEGACY_PROJECTION_INVERSE_SOURCE_NAME, LEGACY_PROJECTION_INVERSE_REPLACEMENT_EXPRESSION);
      this.declarations.add(LEGACY_NORMAL_MATRIX_UNIFORM_DECLARATION);
      this.declarations.add(LEGACY_PROJECTION_INVERSE_UNIFORM_DECLARATION);
      this.declarations.add(LEGACY_MODELVIEW_INVERSE_UNIFORM_DECLARATION);
      if (this.stage == 0) {
         this.declarations.add(LEGACY_VERTEX_POSITION_INPUT_DECLARATION);
         this.replaceNoArgumentCall(LEGACY_FTRANSFORM_SOURCE_NAME, LEGACY_FTRANSFORM_REPLACEMENT_EXPRESSION);
         if (inputs.lines) {
            this.replaceIdentifierWithExpression(LEGACY_LINE_VERTEX_SOURCE_NAME, LEGACY_LINE_VERTEX_OFFSET_EXPRESSION);
            this.declarations.add(LEGACY_LINE_VERTEX_OFFSET_DECLARATION);
            this.declarations.add(LEGACY_LINE_SCREEN_SIZE_UNIFORM_DECLARATION);
            this.declarations.add(LEGACY_LINE_WIDTH_UNIFORM_DECLARATION);
            this.wrapMain(LEGACY_LINE_MAIN_WRAPPER_NAME, LEGACY_LINE_MAIN_WRAPPER_BODY);
         } else {
            this.replaceIdentifierWithExpression(LEGACY_VERTEX_SOURCE_NAME, LEGACY_VERTEX_REPLACEMENT_EXPRESSION);
         }
      }

      this.replaceIdentifierWithExpression(LEGACY_MODELVIEW_PROJECTION_SOURCE_NAME, LEGACY_MODELVIEW_PROJECTION_REPLACEMENT_EXPRESSION);
      if (inputs.chunkOffset) {
         this.replaceIdentifierWithExpression(LEGACY_CHUNK_MODELVIEW_SOURCE_NAME, LEGACY_CHUNK_MODELVIEW_TRANSLATION_EXPRESSION);
         this.declarations.add(LEGACY_CHUNK_MODEL_OFFSET_UNIFORM_DECLARATION);
         this.helperFunctions.add(LEGACY_CHUNK_TRANSLATION_HELPER_FUNCTION);
      } else if (inputs.lines) {
         this.declarations.add(LEGACY_LINE_VIEW_SHRINK_DECLARATION);
         this.declarations.add(LEGACY_LINE_VIEW_SCALE_DECLARATION);
         this.replaceIdentifierWithExpression(LEGACY_LINE_MODELVIEW_SOURCE_NAME, LEGACY_LINE_MODELVIEW_SHRINK_EXPRESSION);
      } else {
         this.renameIdentifier(LEGACY_PLAIN_MODELVIEW_SOURCE_NAME, LEGACY_PLAIN_MODELVIEW_REPLACEMENT_NAME);
      }

      this.renameIdentifier(LEGACY_PROJECTION_SOURCE_NAME, LEGACY_PROJECTION_REPLACEMENT_NAME);
      this.declarations.add(LEGACY_PROJECTION_UNIFORM_DECLARATION);
   }

   private String buildSource() {
      this.injectMainStatements();
      StringBuilder result = new StringBuilder();
      result.append(BUILT_SOURCE_VERSION_DIRECTIVE_PREFIX).append(Math.max(330, this.sourceVersion)).append(BUILT_SOURCE_CORE_PROFILE_LINE_END);

      for (String extension : this.extensions) {
         result.append(extension).append('\n');
      }

      for (String declaration : this.declarations) {
         result.append(declaration).append('\n');
      }

      for (String helperFunction : this.helperFunctions) {
         result.append(helperFunction).append('\n');
      }

      return result.append(sg.GlslTokenizer.join(this.tokens)).toString();
   }

   private static Map<String, sg.GlslCompatibilityTransformer.Varying> parseVaryings(String source, String storageQualifier) {
      Map<String, sg.GlslCompatibilityTransformer.Varying> varyings = new LinkedHashMap<>();
      List<sg.GlslTokenizer.Token> tokens = sg.GlslTokenizer.tokenize(source.replaceAll(VARYING_PREPROCESSOR_DIRECTIVE_PATTERN, ""));
      int nesting = 0;

      for (int tokenIndex = 0; tokenIndex < tokens.size(); tokenIndex++) {
         sg.GlslTokenizer.Token token = tokens.get(tokenIndex);
         if (token.is(VARYING_SCOPE_OPEN_BRACE_TOKEN)) {
            nesting++;
         } else if (token.is(VARYING_SCOPE_CLOSE_BRACE_TOKEN)) {
            nesting--;
         } else if (nesting == 0 && token.isIdent(storageQualifier)) {
            int previousIndex = sg.GlslTokenizer.skipBlankBackward(tokens, tokenIndex - 1);
            String interpolation = "";
            if (previousIndex >= 0 && tokens.get(previousIndex).type() == 0) {
               String qualifier = tokens.get(previousIndex).text();
               if (!qualifier.equals(VARYING_FLAT_INTERPOLATION_KEYWORD)
                  && !qualifier.equals(VARYING_SMOOTH_INTERPOLATION_KEYWORD)
                  && !qualifier.equals(VARYING_NOPERSPECTIVE_INTERPOLATION_KEYWORD)
                  && !qualifier.equals(VARYING_CENTROID_INTERPOLATION_KEYWORD)
                  && !qualifier.equals(VARYING_INVARIANT_INTERPOLATION_KEYWORD)) {
                  continue;
               }

               interpolation = qualifier;
               previousIndex = sg.GlslTokenizer.skipBlankBackward(tokens, previousIndex - 1);
               if (previousIndex >= 0 && tokens.get(previousIndex).type() == 0) {
                  interpolation = tokens.get(previousIndex).text() + " " + interpolation;
                  previousIndex = sg.GlslTokenizer.skipBlankBackward(tokens, previousIndex - 1);
               }
            }

            if (previousIndex < 0
               || tokens.get(previousIndex).is(VARYING_TYPE_STATEMENT_BOUNDARY_TOKEN)
               || tokens.get(previousIndex).is(VARYING_TYPE_SCOPE_BOUNDARY_TOKEN)
               || tokens.get(previousIndex).is(VARYING_TYPE_PARAMETER_BOUNDARY_TOKEN)) {
               int typeIndex = sg.GlslTokenizer.skipBlankForward(tokens, tokenIndex + 1);
               if (typeIndex < tokens.size()
                  && tokens.get(typeIndex).type() == 0
                  && isPrecisionQualifier(tokens.get(typeIndex).text())) {
                  typeIndex = sg.GlslTokenizer.skipBlankForward(tokens, typeIndex + 1);
               }

               if (typeIndex < tokens.size() && tokens.get(typeIndex).type() == 0) {
                  int nameIndex = sg.GlslTokenizer.skipBlankForward(tokens, typeIndex + 1);

                  while (
                     nameIndex < tokens.size()
                        && tokens.get(nameIndex).type() == 0
                  ) {
                     String varyingName = tokens.get(nameIndex).text();
                     int nextIndex = sg.GlslTokenizer.skipBlankForward(tokens, nameIndex + 1);
                     String arraySuffix = "";
                     if (nextIndex < tokens.size()
                        && tokens.get(nextIndex).is(VARYING_ARRAY_OPEN_BRACKET_TOKEN)) {
                        int arrayEndIndex = nextIndex;

                        while (
                           arrayEndIndex < tokens.size()
                              && !tokens.get(arrayEndIndex).is(VARYING_ARRAY_CLOSE_BRACKET_TOKEN)
                        ) {
                           arrayEndIndex++;
                        }

                        if (arrayEndIndex >= tokens.size()) {
                           break;
                        }

                        arraySuffix = sg.GlslTokenizer.join(
                              tokens.subList(nextIndex, arrayEndIndex + 1)
                           )
                           .replaceAll(VARYING_ARRAY_WHITESPACE_PATTERN, "");
                        nextIndex = sg.GlslTokenizer.skipBlankForward(tokens, arrayEndIndex + 1);
                     }

                     varyings.put(
                        varyingName,
                        new sg.GlslCompatibilityTransformer.Varying(
                           interpolation,
                           tokens.get(typeIndex).text(),
                           varyingName,
                           arraySuffix
                        )
                     );
                     if (nextIndex >= tokens.size()
                        || !tokens.get(nextIndex).is(VARYING_NEXT_DECLARATOR_SEPARATOR_TOKEN)) {
                        break;
                     }

                     nameIndex = sg.GlslTokenizer.skipBlankForward(tokens, nextIndex + 1);
                  }
               }
            }
         }
      }

      return varyings;
   }

   private int findSamplerUniform(String samplerName) {
      return this.findSamplerUniform(samplerName, 0);
   }

   static String renameSamplerForTarget(String source, String samplerName, String textureTarget, String replacementName) {
      String samplerDimension = switch (textureTarget) {
         case TEXTURE_TARGET_1D_NAME -> SAMPLER_SUFFIX_1D;
         case TEXTURE_TARGET_3D_NAME -> SAMPLER_SUFFIX_3D;
         case TEXTURE_TARGET_RECTANGLE_NAME -> SAMPLER_SUFFIX_RECTANGLE;
         default -> SAMPLER_SUFFIX_DEFAULT_2D;
      };
      String quotedName = Pattern.quote(samplerName);
      Pattern uniformPattern = Pattern.compile(
         "\\buniform\\s+[ui]?sampler" + samplerDimension + "\\s+" + quotedName + "\\s*[;,\\[]"
      );
      return !uniformPattern.matcher(source).find()
         ? source
         : source.replaceAll("\\b" + quotedName + "\\b", Matcher.quoteReplacement(replacementName));
   }

   private static boolean isPrecisionQualifier(String qualifier) {
      return qualifier.equals(HIGH_PRECISION_QUALIFIER) || qualifier.equals(MEDIUM_PRECISION_QUALIFIER) || qualifier.equals(LOW_PRECISION_QUALIFIER);
   }

   private void rewriteModernFullscreenInputs() {
      if (this.stage == 0) {
         this.renameIdentifier(MODERN_FULLSCREEN_POSITION_SOURCE_NAME, MODERN_FULLSCREEN_POSITION_REPLACEMENT_NAME);
         this.renameIdentifier(MODERN_FULLSCREEN_UV0_SOURCE_NAME, MODERN_FULLSCREEN_UV0_REPLACEMENT_NAME);
         this.replaceIdentifierWithExpression(MODERN_FULLSCREEN_MODELVIEW_SOURCE_NAME, MODERN_FULLSCREEN_MODELVIEW_IDENTITY_EXPRESSION);
         this.replaceIdentifierWithExpression(MODERN_FULLSCREEN_PROJECTION_SOURCE_NAME, MODERN_FULLSCREEN_PROJECTION_REPLACEMENT_EXPRESSION);
         this.replaceIdentifierWithExpression(MODERN_FULLSCREEN_MODELVIEW_INVERSE_SOURCE_NAME, MODERN_FULLSCREEN_MODELVIEW_INVERSE_IDENTITY_EXPRESSION);
         this.replaceIdentifierWithExpression(MODERN_FULLSCREEN_PROJECTION_INVERSE_SOURCE_NAME, MODERN_FULLSCREEN_PROJECTION_INVERSE_EXPRESSION);
         this.replaceIdentifierWithExpression(MODERN_FULLSCREEN_TEXTURE_MATRIX_SOURCE_NAME, MODERN_FULLSCREEN_TEXTURE_MATRIX_IDENTITY_EXPRESSION);
         this.replaceIdentifierWithExpression(MODERN_FULLSCREEN_VERTEX_SOURCE_NAME, MODERN_FULLSCREEN_VERTEX_REPLACEMENT_EXPRESSION);
         this.replaceIdentifierWithExpression(MODERN_FULLSCREEN_GL_UV0_SOURCE_NAME, MODERN_FULLSCREEN_GL_UV0_REPLACEMENT_EXPRESSION);
         this.ensureDeclaration(MODERN_FULLSCREEN_POSITION_DECLARATION_NAME, MODERN_FULLSCREEN_POSITION_DECLARATION_TYPE);
         this.ensureDeclaration(MODERN_FULLSCREEN_UV0_DECLARATION_NAME, MODERN_FULLSCREEN_UV0_DECLARATION_TYPE);
      }

      this.replaceIdentifierWithExpression(MODERN_FULLSCREEN_COLOR_SOURCE_NAME, MODERN_FULLSCREEN_WHITE_COLOR_EXPRESSION);
   }

   static String transformCompute(String source) {
      sg.GlslCompatibilityTransformer transformer = new sg.GlslCompatibilityTransformer(source, 2);
      transformer.rewriteCommonBuiltins(null, true);
      return transformer.buildSource();
   }

   private boolean hasDeclaration(String name) {
      if (this.findDeclarationRange(name) != null) {
         return true;
      }

      for (String declaration : this.declarations) {
         if (declaration.matches(".*\\b" + name + "\\b\\s*(\\[[^\\]]*\\])?\\s*[;=].*")) {
            return true;
         }
      }

      return false;
   }

   static String transformProgram(String source, int stage, sg.GlslCompatibilityTransformer.Inputs inputs) {
      sg.GlslCompatibilityTransformer transformer = new sg.GlslCompatibilityTransformer(source, stage);
      boolean modernInputs = transformer.usesCoreProfile() || inputs.lines && transformer.usesModernInputs();
      transformer.rewriteOverlayColor(inputs);
      transformer.rewriteCommonBuiltins(inputs, modernInputs);
      if (modernInputs) {
         transformer.rewriteModernInputs(inputs);
      } else {
         transformer.rewriteLegacyInputs(inputs);
      }

      return transformer.buildSource();
   }

   private void rewriteOverlayColor(sg.GlslCompatibilityTransformer.Inputs inputs) {
      if (inputs.overlay && !inputs.text) {
         this.removeDeclaration(OVERLAY_REMOVED_COLOR_DECLARATION_NAME);
         if (this.stage == 0) {
            this.declarations.add(OVERLAY_SAMPLER_UNIFORM_DECLARATION);
            this.declarations.add(OVERLAY_VERTEX_COLOR_OUTPUT_DECLARATION);
            this.declarations.add(OVERLAY_UV_INPUT_DECLARATION);
            this.prependMainWrapper(OVERLAY_MAIN_WRAPPER_NAME, OVERLAY_MAIN_PROLOGUE_BODY);
         } else if (this.containsIdentifier(OVERLAY_FRAGMENT_COLOR_DETECTION_NAME)) {
            this.declarations.add(OVERLAY_FRAGMENT_COLOR_INPUT_DECLARATION);
         }
      }
   }

   private void removeDeclaration(String name) {
      int[] declarationRange = this.findDeclarationRange(name);
      if (declarationRange != null) {
         this.blankRange(declarationRange[0], declarationRange[1]);
      } else {
         int nesting = 0;

         for (int tokenIndex = 0; tokenIndex < this.tokens.size(); tokenIndex++) {
            sg.GlslTokenizer.Token token = this.tokens.get(tokenIndex);
            if (token.is(REMOVED_DECLARATION_SCOPE_OPEN_BRACE_TOKEN)) {
               nesting++;
            } else if (token.is(REMOVED_DECLARATION_SCOPE_CLOSE_BRACE_TOKEN)) {
               nesting--;
            } else if (nesting == 0 && token.isIdent(name)) {
               int previousIndex = sg.GlslTokenizer.skipBlankBackward(this.tokens, tokenIndex - 1);
               int nextIndex = sg.GlslTokenizer.skipBlankForward(this.tokens, tokenIndex + 1);
               if (previousIndex < 0
                  || !this.tokens.get(previousIndex).is(REMOVED_DECLARATION_PREVIOUS_SEPARATOR_TOKEN)
                  || nextIndex >= this.tokens.size()
                  || !this.tokens.get(nextIndex).is(REMOVED_DECLARATION_NEXT_SEPARATOR_TOKEN) && !this.tokens.get(nextIndex).is(REMOVED_DECLARATION_STATEMENT_TERMINATOR_TOKEN)) {
                  if (nextIndex < this.tokens.size()
                     && this.tokens.get(nextIndex).is(REMOVED_FIRST_DECLARATOR_SEPARATOR_TOKEN)
                     && previousIndex >= 0
                     && this.tokens.get(previousIndex).type() == 0) {
                     this.blankRange(tokenIndex, nextIndex);
                  }
               } else {
                  this.blankRange(previousIndex, tokenIndex);
               }
            }
         }
      }
   }

   private boolean usesCoreProfile() {
      return CORE_SOURCE_PROFILE_NAME.equals(this.sourceProfile) || this.sourceVersion >= 150 && this.sourceProfile == null;
   }

   private void replaceArrayElement(String arrayName, int elementIndex, String expression) {
      List<sg.GlslTokenizer.Token> replacementTokens = sg.GlslTokenizer.tokenize("(" + expression + ")");
      int tokenIndex = 0;

      while (tokenIndex < this.tokens.size()) {
         if (this.tokens.get(tokenIndex).isIdent(arrayName) && !this.isMemberAccess(tokenIndex)) {
            int openingBracketIndex = sg.GlslTokenizer.skipBlankForward(this.tokens, tokenIndex + 1);
            int elementTokenIndex = openingBracketIndex < this.tokens.size()
               ? sg.GlslTokenizer.skipBlankForward(this.tokens, openingBracketIndex + 1)
               : this.tokens.size();
            int closingBracketIndex = elementTokenIndex < this.tokens.size()
               ? sg.GlslTokenizer.skipBlankForward(this.tokens, elementTokenIndex + 1)
               : this.tokens.size();
            if (closingBracketIndex < this.tokens.size()
               && this.tokens.get(openingBracketIndex).is(REPLACED_ARRAY_OPEN_BRACKET_TOKEN)
               && this.tokens.get(elementTokenIndex).type() == 1
               && this.tokens.get(closingBracketIndex).is(REPLACED_ARRAY_CLOSE_BRACKET_TOKEN)
               && (int)sg.GlslPreprocessor.parseNumber(this.tokens.get(elementTokenIndex).text()) == elementIndex) {
               for (int removeIndex = closingBracketIndex;
                  removeIndex >= tokenIndex;
                  removeIndex--
               ) {
                  this.tokens.remove(removeIndex);
               }

               this.tokens.addAll(tokenIndex, replacementTokens);
               tokenIndex += replacementTokens.size();
               continue;
            }
         }

         tokenIndex++;
      }
   }

   private void ensureDeclarationIfUsed(String name, String declarationType, String usedName) {
      if (this.containsIdentifier(usedName)) {
         this.ensureDeclaration(name, declarationType);
      }
   }

   static String transformFullscreen(String source, int stage) {
      sg.GlslCompatibilityTransformer transformer = new sg.GlslCompatibilityTransformer(source, stage);
      transformer.rewriteCommonBuiltins(null, true);
      if (transformer.usesCoreProfile()) {
         transformer.rewriteModernFullscreenInputs();
      } else {
         transformer.rewriteLegacyFullscreenInputs();
      }

      return transformer.buildSource();
   }

   private void parseVersion(String versionLine) {
      String[] versionParts = versionLine.substring(PARSED_VERSION_DIRECTIVE_PREFIX.length()).trim().split(PARSED_VERSION_PART_SEPARATOR_PATTERN);

      try {
         this.sourceVersion = Integer.parseInt(versionParts[0]);
      } catch (NumberFormatException invalidVersion) {
         this.sourceVersion = 110;
      }

      this.sourceProfile = versionParts.length > 1 ? versionParts[1].toLowerCase(Locale.ROOT) : null;
   }

   private void wrapMain(String wrappedMainName, String wrapperBody) {
      if (this.findMain() >= 0) {
         this.renameIdentifier(WRAPPED_MAIN_SOURCE_FUNCTION_NAME, wrappedMainName);
         this.tokens.addAll(sg.GlslTokenizer.tokenize("\nvoid main() {\n" + wrapperBody + "}\n"));
      }
   }

   private void replaceIdentifierWithExpression(String name, String expression) {
      if (this.containsIdentifier(name)) {
         this.removeDeclaration(name);
         List<sg.GlslTokenizer.Token> replacementTokens = sg.GlslTokenizer.tokenize("(" + expression + ")");
         List<sg.GlslTokenizer.Token> rewrittenTokens = new ArrayList<>(this.tokens.size());

         for (int tokenIndex = 0; tokenIndex < this.tokens.size(); tokenIndex++) {
            sg.GlslTokenizer.Token token = this.tokens.get(tokenIndex);
            if (token.isIdent(name) && !this.isMemberAccess(tokenIndex)) {
               rewrittenTokens.addAll(replacementTokens);
            } else {
               rewrittenTokens.add(token);
            }
         }

         this.tokens.clear();
         this.tokens.addAll(rewrittenTokens);
      }
   }

   private int[] findDeclarationRange(String name) {
      int braceDepth = 0;
      int parenthesisDepth = 0;
      int declarationStartIndex = 0;

      for (int tokenIndex = 0; tokenIndex < this.tokens.size(); tokenIndex++) {
         sg.GlslTokenizer.Token token = this.tokens.get(tokenIndex);
         if (token.is(DECLARATION_SEARCH_SCOPE_OPEN_BRACE_TOKEN)) {
            braceDepth++;
         } else if (token.is(DECLARATION_SEARCH_SCOPE_CLOSE_BRACE_TOKEN)) {
            braceDepth--;
            declarationStartIndex = tokenIndex + 1;
         } else if (token.is(DECLARATION_SEARCH_PARAMETER_OPEN_PAREN_TOKEN)) {
            parenthesisDepth++;
         } else if (token.is(DECLARATION_SEARCH_PARAMETER_CLOSE_PAREN_TOKEN)) {
            parenthesisDepth--;
         } else if (token.is(DECLARATION_SEARCH_PREVIOUS_STATEMENT_TERMINATOR_TOKEN)) {
            if (braceDepth == 0) {
               declarationStartIndex = tokenIndex + 1;
            }
         } else if (braceDepth == 0
            && parenthesisDepth == 0
            && token.isIdent(name)
            && !this.isMemberAccess(tokenIndex)) {
            int previousIndex = sg.GlslTokenizer.skipBlankBackward(this.tokens, tokenIndex - 1);
            int nextIndex = sg.GlslTokenizer.skipBlankForward(this.tokens, tokenIndex + 1);
            if (previousIndex >= declarationStartIndex
               && this.tokens.get(previousIndex).type() == 0
               && nextIndex < this.tokens.size()) {
               sg.GlslTokenizer.Token nextToken = this.tokens.get(nextIndex);
               if (nextToken.is(DECLARATION_NAME_STATEMENT_BOUNDARY_TOKEN) || nextToken.is(DECLARATION_NAME_ARRAY_BOUNDARY_TOKEN) || nextToken.is(DECLARATION_NAME_INITIALIZER_BOUNDARY_TOKEN)) {
                  int declarationEndIndex;
                  for (declarationEndIndex = nextIndex;
                     declarationEndIndex < this.tokens.size() && !this.tokens.get(declarationEndIndex).is(DECLARATION_SEARCH_FINAL_STATEMENT_TERMINATOR_TOKEN);
                     declarationEndIndex++
                  ) {
                     if (this.tokens.get(declarationEndIndex).is(DECLARATION_SEARCH_PREVIOUS_SEPARATOR_TOKEN)) {
                        return null;
                     }
                  }

                  for (int prefixIndex = declarationStartIndex;
                     prefixIndex < tokenIndex;
                     prefixIndex++
                  ) {
                     if (this.tokens.get(prefixIndex).is(DECLARATION_SEARCH_FOLLOWING_SEPARATOR_TOKEN)) {
                        return null;
                     }
                  }

                  return declarationEndIndex < this.tokens.size() ? new int[]{declarationStartIndex, declarationEndIndex} : null;
               }
            }
         }
      }

      return null;
   }

   private void ensureDeclaration(String name, String declarationType) {
      if (!this.hasDeclaration(name)) {
         this.declarations.add(declarationType + " " + name + ";");
      }
   }

   private void replaceNoArgumentCall(String functionName, String expression) {
      List<sg.GlslTokenizer.Token> replacementTokens = sg.GlslTokenizer.tokenize("(" + expression + ")");
      int tokenIndex = 0;

      while (tokenIndex < this.tokens.size()) {
         if (this.tokens.get(tokenIndex).isIdent(functionName) && !this.isMemberAccess(tokenIndex)) {
            int openingParenthesisIndex = sg.GlslTokenizer.skipBlankForward(this.tokens, tokenIndex + 1);
            int closingParenthesisIndex = openingParenthesisIndex < this.tokens.size()
               ? sg.GlslTokenizer.skipBlankForward(this.tokens, openingParenthesisIndex + 1)
               : this.tokens.size();
            if (closingParenthesisIndex < this.tokens.size()
               && this.tokens.get(openingParenthesisIndex).is(NO_ARGUMENT_CALL_OPEN_PAREN_TOKEN)
               && this.tokens.get(closingParenthesisIndex).is(NO_ARGUMENT_CALL_CLOSE_PAREN_TOKEN)) {
               for (int removeIndex = closingParenthesisIndex;
                  removeIndex >= tokenIndex;
                  removeIndex--
               ) {
                  this.tokens.remove(removeIndex);
               }

               this.tokens.addAll(tokenIndex, replacementTokens);
               tokenIndex += replacementTokens.size();
               continue;
            }
         }

         tokenIndex++;
      }
   }

   private Set<Integer> rewriteFragmentOutputs() {
      TreeSet<Integer> outputLocations = new TreeSet<>();

      for (int tokenIndex = 0; tokenIndex < this.tokens.size(); tokenIndex++) {
         if (this.tokens.get(tokenIndex).isIdent(LEGACY_FRAGMENT_OUTPUT_ARRAY_NAME) && !this.isMemberAccess(tokenIndex)) {
            int openingBracketIndex = sg.GlslTokenizer.skipBlankForward(this.tokens, tokenIndex + 1);
            int locationTokenIndex = openingBracketIndex < this.tokens.size()
               ? sg.GlslTokenizer.skipBlankForward(this.tokens, openingBracketIndex + 1)
               : this.tokens.size();
            int closingBracketIndex = locationTokenIndex < this.tokens.size()
               ? sg.GlslTokenizer.skipBlankForward(this.tokens, locationTokenIndex + 1)
               : this.tokens.size();
            if (closingBracketIndex < this.tokens.size()
               && this.tokens.get(openingBracketIndex).is(FRAGMENT_OUTPUT_OPEN_BRACKET_TOKEN)
               && this.tokens.get(locationTokenIndex).type() == 1
               && this.tokens.get(closingBracketIndex).is(FRAGMENT_OUTPUT_CLOSE_BRACKET_TOKEN)) {
               int outputLocation = (int)sg.GlslPreprocessor.parseNumber(this.tokens.get(locationTokenIndex).text());
               outputLocations.add(outputLocation);

               for (int removeIndex = closingBracketIndex;
                  removeIndex >= tokenIndex;
                  removeIndex--
               ) {
                  this.tokens.remove(removeIndex);
               }

               this.tokens.add(tokenIndex, new sg.GlslTokenizer.Token(0, "iris_FragData" + outputLocation));
            }
         }
      }

      return outputLocations;
   }

   record Inputs(
      boolean texture,
      boolean color,
      boolean normal,
      boolean light,
      boolean overlay,
      boolean glint,
      boolean text,
      boolean lines,
      boolean chunkOffset,
      boolean vertexAlpha,
      String alpha
   ) {
   }

   private record Varying(String interpolation, String type, String name, String array) {
      String declaration(String storageQualifier) {
         return (this.interpolation.isEmpty() ? "" : this.interpolation + " ") + storageQualifier + " " + this.type + " " + this.name + this.array + ";";
      }
   }
}
