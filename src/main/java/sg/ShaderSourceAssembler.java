package sg;

import java.util.regex.Pattern;

public final class ShaderSourceAssembler {
   private static final Pattern ATTRIBUTE_PATTERN = Pattern.compile(sg.ShaderSourceAssembler.ATTRIBUTE_REGEX);
   private static final Pattern VARYING_PATTERN = Pattern.compile(sg.ShaderSourceAssembler.VARYING_REGEX);
   private static final Pattern TEXTURE_2D_PATTERN = Pattern.compile(sg.ShaderSourceAssembler.TEXTURE_2D_REGEX);
   private static final Pattern FRAGMENT_COLOR_PATTERN = Pattern.compile(sg.ShaderSourceAssembler.FRAGMENT_COLOR_REGEX);
   private static final String VERSION_PREFIX = "#version ";
   private static final String EXTENSION_PREFIX = "#extension ";
   private static final String EXTENSION_ENABLE_SUFFIX = " : enable\n";
   private static final String VERTEX_INPUT_KEYWORD = "in";
   private static final String VERTEX_OUTPUT_KEYWORD = "out";
   private static final String FRAGMENT_INPUT_KEYWORD = "in";
   private static final String FRAGMENT_OUTPUT_DECLARATION = "out vec4 FragColor;\n";
   private static final String TEXTURE_FUNCTION = "texture";
   private static final String FRAGMENT_OUTPUT_NAME = "FragColor";
   private static final String ATTRIBUTE_REGEX = "\\battribute\\b";
   private static final String VARYING_REGEX = "\\bvarying\\b";
   private static final String TEXTURE_2D_REGEX = "\\btexture2D\\b";
   private static final String FRAGMENT_COLOR_REGEX = "\\bgl_FragColor\\b";

   public static String vertexSource(sg.ShaderSourcePart part) {
      return assemble(true, part);
   }

   private ShaderSourceAssembler() {
   }

   private static String assemble(boolean vertex, sg.ShaderSourcePart part) {
      int glslVersion = part.glslVersion();
      StringBuilder source = new StringBuilder().append(VERSION_PREFIX).append(glslVersion).append('\n');
      String[] extensions = part.extensions();
      if (extensions != null) {
         for (String extension : extensions) {
            if (extension != null && !extension.isBlank()) {
               source.append(EXTENSION_PREFIX).append(extension).append(EXTENSION_ENABLE_SUFFIX);
            }
         }
      }

      if (glslVersion < 130) {
         source.append(part.attributes()).append('\n');
         source.append(part.uniforms()).append('\n');
         source.append(part.varyings()).append('\n');
         source.append(part.body());
         return source.toString();
      }

      if (vertex) {
         source.append(ATTRIBUTE_PATTERN.matcher(part.attributes()).replaceAll(VERTEX_INPUT_KEYWORD)).append('\n');
      }

      source.append(VARYING_PATTERN.matcher(part.varyings()).replaceAll(vertex ? VERTEX_OUTPUT_KEYWORD : FRAGMENT_INPUT_KEYWORD)).append('\n');
      source.append(part.uniforms()).append('\n');
      if (!vertex) {
         source.append(FRAGMENT_OUTPUT_DECLARATION);
      }

      String body = part.body();
      if (!vertex) {
         body = TEXTURE_2D_PATTERN.matcher(body).replaceAll(TEXTURE_FUNCTION);
         body = FRAGMENT_COLOR_PATTERN.matcher(body).replaceAll(FRAGMENT_OUTPUT_NAME);
      }

      source.append(body);
      return source.toString();
   }

   public static String fragmentSource(sg.ShaderSourcePart part) {
      return assemble(false, part);
   }
}
