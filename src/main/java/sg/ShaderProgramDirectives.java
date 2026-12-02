package sg;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

final class ShaderProgramDirectives {
   private static final String DRAWBUFFERS_DIRECTIVE_TOKEN = "DRAWBUFFERS:";
   private static final String RENDERTARGETS_DIRECTIVE_TOKEN = "RENDERTARGETS:";
   final int[] drawBuffers;
   boolean explicitDrawBuffers;
   final boolean[] mipmappedBuffers = new boolean[16];
   float viewportScale = 1.0F;
   float viewportX;
   float viewportY;
   sg.ShaderPackProperties.AlphaTest alphaTest;
   sg.ShaderPackProperties.BlendOverride blendOverride;
   Map<Integer, sg.ShaderPackProperties.BlendOverride> perTargetBlendOverrides;
   private static final String DRAWBUFFERS_PREFIX = "DRAWBUFFERS:";
   private static final String DRAWBUFFERS_VALUE_PREFIX = "DRAWBUFFERS:";
   private static final String RENDERTARGETS_PREFIX = "RENDERTARGETS:";
   private static final String RENDERTARGETS_VALUE_PREFIX = "RENDERTARGETS:";
   private static final String DRAWBUFFER_WHITESPACE_PATTERN = "\\s";
   private static final String RENDERTARGET_WHITESPACE_PATTERN = "\\s";
   private static final String RENDERTARGET_SEPARATOR = ",";
   private static final String BLOCK_COMMENT_START = "/*";
   private static final String BLOCK_COMMENT_END = "*/";

   private static List<String> blockComments(String source) {
      List<String> comments = new ArrayList<>();
      int position = 0;

      while (position < source.length()) {
         int commentStart = source.indexOf(BLOCK_COMMENT_START, position);
         if (commentStart < 0) {
            break;
         }

         int commentEnd = source.indexOf(BLOCK_COMMENT_END, commentStart + 2);
         if (commentEnd < 0) {
            break;
         }

         comments.add(source.substring(commentStart + 2, commentEnd));
         position = commentEnd + 2;
      }

      return comments;
   }

   private static int[] parseDrawBuffers(String source) {
      if (source == null) {
         return null;
      }

      int[] drawBuffers = null;

      for (String comment : blockComments(source)) {
         String directive = comment.trim();
         if (directive.startsWith(DRAWBUFFERS_PREFIX)) {
            drawBuffers = parseDrawBufferDigits(directive.substring(DRAWBUFFERS_VALUE_PREFIX.length()).trim());
         } else if (directive.startsWith(RENDERTARGETS_PREFIX)) {
            drawBuffers = parseRenderTargets(directive.substring(RENDERTARGETS_VALUE_PREFIX.length()).trim());
         }
      }

      return drawBuffers;
   }

   static sg.ShaderProgramDirectives parse(String source, sg.GlslConstantDeclarations constants) {
      int[] drawBuffers = parseDrawBuffers(source);
      boolean explicitDrawBuffers = drawBuffers != null;
      sg.ShaderProgramDirectives directives = new sg.ShaderProgramDirectives(drawBuffers == null ? new int[]{0} : drawBuffers);
      directives.explicitDrawBuffers = explicitDrawBuffers;

      for (int bufferIndex = 0; bufferIndex < directives.mipmappedBuffers.length; bufferIndex++) {
         directives.mipmappedBuffers[bufferIndex] = constants.getBoolean("colortex" + bufferIndex + "MipmapEnabled", false);
         if (bufferIndex < sg.ShaderPackDirectives.COLOR_BUFFER_ALIASES.length) {
            directives.mipmappedBuffers[bufferIndex] = directives.mipmappedBuffers[bufferIndex]
               | constants.getBoolean(sg.ShaderPackDirectives.COLOR_BUFFER_ALIASES[bufferIndex] + "MipmapEnabled", false);
         }
      }

      return directives;
   }

   private static int[] parseRenderTargets(String value) {
      String[] components = value.split(RENDERTARGET_WHITESPACE_PATTERN)[0].split(RENDERTARGET_SEPARATOR);
      int[] drawBuffers = new int[components.length];

      try {
         for (int index = 0; index < components.length; index++) {
            drawBuffers[index] = Integer.parseInt(components[index].trim());
         }
      } catch (NumberFormatException invalidTarget) {
         return null;
      }

      return sanitizeDrawBuffers(drawBuffers);
   }

   private static int[] parseDrawBufferDigits(String value) {
      String digits = value.split(DRAWBUFFER_WHITESPACE_PATTERN)[0];
      int[] drawBuffers = new int[digits.length()];

      for (int index = 0; index < digits.length(); index++) {
         int target = Character.digit(digits.charAt(index), 10);
         if (target < 0) {
            return null;
         }

         drawBuffers[index] = target;
      }

      return sanitizeDrawBuffers(drawBuffers);
   }

   private ShaderProgramDirectives(int[] drawBuffers) {
      this.drawBuffers = drawBuffers;
   }

   private static int[] sanitizeDrawBuffers(int[] drawBuffers) {
      if (drawBuffers.length == 0) {
         return null;
      }

      for (int index = 0; index < drawBuffers.length; index++) {
         if (drawBuffers[index] < 0 || drawBuffers[index] >= 16) {
            drawBuffers[index] = -1;
         }
      }

      return drawBuffers;
   }
}
