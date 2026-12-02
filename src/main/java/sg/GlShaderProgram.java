package sg;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import lombok.Generated;
import org.lwjgl.opengl.GL30;

public final class GlShaderProgram implements AutoCloseable {
   private final int programId;
   private final boolean valid;
   private final Map<String, Integer> uniformLocations = HashMap.newHashMap(8);
   private final Map<String, sg.GlShaderProgram.UniformValue> uniformValues = HashMap.newHashMap(8);
   private static final int VERTEX_SHADER = 35633;
   private static final int FRAGMENT_SHADER = 35632;
   private static final int LINK_STATUS = 35714;
   private static final int COMPILE_STATUS = 35713;

   private boolean isIntUnchanged(String uniformName, int value) {
      sg.GlShaderProgram.UniformValue cachedValue = this.uniformValues
         .computeIfAbsent(uniformName, cacheKey -> new sg.GlShaderProgram.UniformValue());
      int integerValueType = 2;
      if (cachedValue.valueType == integerValueType && cachedValue.intValue == value) {
         return true;
      }

      cachedValue.valueType = integerValueType;
      cachedValue.intValue = value;
      return false;
   }

   public void setFloat4(
      String uniformName, float x, float y, float z, float w
   ) {
      if (this.valid) {
         int uniformLocation = this.uniformLocation(uniformName);
         if (uniformLocation != -1
            && !this.isFloat4Unchanged(uniformName, x, y, z, w)) {
            GL30.glUniform4f(uniformLocation, x, y, z, w);
         }
      }
   }

   public GlShaderProgram(int programId, boolean valid) {
      this.programId = programId;
      this.valid = valid;
   }

   public void setFloats(String uniformName, float... components) {
      if (this.valid && components.length != 0 && components.length <= 4) {
         int uniformLocation = this.uniformLocation(uniformName);
         if (uniformLocation != -1) {
            if (!this.areFloatsUnchanged(uniformName, components)) {
               switch (components.length) {
                  case 1:
                     GL30.glUniform1f(uniformLocation, components[0]);
                     break;
                  case 2:
                     GL30.glUniform2f(uniformLocation, components[0], components[1]);
                     break;
                  case 3:
                     GL30.glUniform3f(uniformLocation, components[0], components[1], components[2]);
                     break;
                  case 4:
                     GL30.glUniform4f(
                        uniformLocation, components[0], components[1], components[2], components[3]
                     );
               }
            }
         }
      }
   }

   public static void endDraw() {
      RenderSystem.disableBlend();
      RenderSystem.enableCull();
      RenderSystem.enableDepthTest();
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
   }

   private int uniformLocation(String uniformName) {
      return this.uniformLocations.computeIfAbsent(uniformName, missingUniformName -> GL30.glGetUniformLocation(this.programId, missingUniformName));
   }

   public void setFloat3(String uniformName, float x, float y, float z) {
      if (this.valid) {
         int uniformLocation = this.uniformLocation(uniformName);
         if (uniformLocation != -1
            && !this.isFloat3Unchanged(uniformName, x, y, z)) {
            GL30.glUniform3f(uniformLocation, x, y, z);
         }
      }
   }

   private boolean isFloat1Unchanged(String uniformName, float value) {
      return this.areFloatBitsUnchanged(uniformName, Float.floatToIntBits(value), 0, 0, 0, 1);
   }

   private static void deleteHandles(int programId, int vertexShaderId, int fragmentShaderId) {
      if (vertexShaderId != 0) {
         GlStateManager.glDeleteShader(vertexShaderId);
      }

      if (fragmentShaderId != 0) {
         GlStateManager.glDeleteShader(fragmentShaderId);
      }

      if (programId != 0) {
         GlStateManager.glDeleteProgram(programId);
      }
   }

   private boolean isFloat2Unchanged(String uniformName, float x, float y) {
      return this.areFloatBitsUnchanged(uniformName, Float.floatToIntBits(x), Float.floatToIntBits(y), 0, 0, 2);
   }

   public static sg.GlShaderProgram compile(String vertexSource, String fragmentSource) {
      int programId = GlStateManager.glCreateProgram();
      if (programId == 0) {
         return invalid();
      } else {
         int vertexShaderId = compileShader(VERTEX_SHADER, vertexSource);
         int fragmentShaderId = compileShader(FRAGMENT_SHADER, fragmentSource);
         if (vertexShaderId != 0 && fragmentShaderId != 0) {
            GlStateManager.glAttachShader(programId, vertexShaderId);
            GlStateManager.glAttachShader(programId, fragmentShaderId);
            GlStateManager.glLinkProgram(programId);
            boolean linked = GL30.glGetProgrami(programId, LINK_STATUS) != 0;
            GlStateManager.glDeleteShader(vertexShaderId);
            GlStateManager.glDeleteShader(fragmentShaderId);
            return linked ? new sg.GlShaderProgram(programId, true) : invalid();
         } else {
            deleteHandles(programId, vertexShaderId, fragmentShaderId);
            return invalid();
         }
      }
   }

   private boolean areFloatBitsUnchanged(
      String uniformName,
      int xBits,
      int yBits,
      int zBits,
      int wBits,
      int componentCount
   ) {
      sg.GlShaderProgram.UniformValue cachedValue = this.uniformValues
         .computeIfAbsent(uniformName, cacheKey -> new sg.GlShaderProgram.UniformValue());
      int floatValueType = 1;
      if (cachedValue.valueType == floatValueType
         && cachedValue.componentCount == componentCount
         && cachedValue.floatBits[0] == xBits
         && cachedValue.floatBits[1] == yBits
         && cachedValue.floatBits[2] == zBits
         && cachedValue.floatBits[3] == wBits) {
         return true;
      }

      cachedValue.valueType = floatValueType;
      cachedValue.componentCount = componentCount;
      cachedValue.floatBits[0] = xBits;
      cachedValue.floatBits[1] = yBits;
      cachedValue.floatBits[2] = zBits;
      cachedValue.floatBits[3] = wBits;
      return false;
   }

   public void setFloat1(String uniformName, float value) {
      if (this.valid) {
         int uniformLocation = this.uniformLocation(uniformName);
         if (uniformLocation != -1 && !this.isFloat1Unchanged(uniformName, value)) {
            GL30.glUniform1f(uniformLocation, value);
         }
      }
   }

   @Generated
   public boolean isValid() {
      return this.valid;
   }

   private static sg.GlShaderProgram invalid() {
      return new sg.GlShaderProgram(0, false);
   }

   @Generated
   public int getProgramId() {
      return this.programId;
   }

   private static int compileShader(int shaderType, String shaderSource) {
      int shaderId = GlStateManager.glCreateShader(shaderType);
      if (shaderId == 0) {
         return 0;
      }

      GlStateManager.glShaderSource(shaderId, shaderSource);
      GlStateManager.glCompileShader(shaderId);
      return GL30.glGetShaderi(shaderId, COMPILE_STATUS) != 0 ? shaderId : 0;
   }

   public void bind() {
      if (this.valid) {
         GlStateManager._glUseProgram(this.programId);
      }
   }

   public static void beginPremultipliedDraw() {
      RenderSystem.enableBlend();
      RenderSystem.blendFuncSeparate(
         GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ZERO, GlStateManager.DestFactor.ONE
      );
      RenderSystem.disableCull();
      RenderSystem.disableDepthTest();
   }

   public void setFloat2(String uniformName, float x, float y) {
      if (this.valid) {
         int uniformLocation = this.uniformLocation(uniformName);
         if (uniformLocation != -1 && !this.isFloat2Unchanged(uniformName, x, y)) {
            GL30.glUniform2f(uniformLocation, x, y);
         }
      }
   }

   @Override
   public void close() {
      if (this.programId != 0) {
         GlStateManager.glDeleteProgram(this.programId);
      }
   }

   private boolean isFloat4Unchanged(
      String uniformName, float x, float y, float z, float w
   ) {
      return this.areFloatBitsUnchanged(
         uniformName,
         Float.floatToIntBits(x),
         Float.floatToIntBits(y),
         Float.floatToIntBits(z),
         Float.floatToIntBits(w),
         4
      );
   }

   public void setInt(String uniformName, int value) {
      if (this.valid) {
         int uniformLocation = this.uniformLocation(uniformName);
         if (uniformLocation != -1) {
            if (!this.isIntUnchanged(uniformName, value)) {
               GL30.glUniform1i(uniformLocation, value);
            }
         }
      }
   }

   private boolean areFloatsUnchanged(String uniformName, float[] components) {
      sg.GlShaderProgram.UniformValue cachedValue = this.uniformValues
         .computeIfAbsent(uniformName, cacheKey -> new sg.GlShaderProgram.UniformValue());
      int floatValueType = 1;
      int componentCount = components.length;
      if (cachedValue.valueType == floatValueType && cachedValue.componentCount == componentCount) {
         boolean unchanged = true;

         for (int comparisonIndex = 0; comparisonIndex < componentCount; comparisonIndex++) {
            if (cachedValue.floatBits[comparisonIndex] != Float.floatToIntBits(components[comparisonIndex])) {
               unchanged = false;
               break;
            }
         }

         if (unchanged) {
            return true;
         }
      }

      cachedValue.valueType = floatValueType;
      cachedValue.componentCount = componentCount;
      if (cachedValue.floatBits.length < componentCount) {
         cachedValue.floatBits = Arrays.copyOf(cachedValue.floatBits, componentCount);
      }

      for (int storageIndex = 0; storageIndex < componentCount; storageIndex++) {
         cachedValue.floatBits[storageIndex] = Float.floatToIntBits(components[storageIndex]);
      }

      return false;
   }

   public static void beginAlphaDraw() {
      RenderSystem.enableBlend();
      RenderSystem.blendFuncSeparate(
         GlStateManager.SourceFactor.SRC_ALPHA,
         GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
         GlStateManager.SourceFactor.ONE,
         GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA
      );
      RenderSystem.disableCull();
      RenderSystem.disableDepthTest();
   }

   private boolean isFloat3Unchanged(
      String uniformName, float x, float y, float z
   ) {
      return this.areFloatBitsUnchanged(
         uniformName,
         Float.floatToIntBits(x),
         Float.floatToIntBits(y),
         Float.floatToIntBits(z),
         0,
         3
      );
   }

   private static final class UniformValue {
      private int valueType = 1;
      private int componentCount = 0;
      private int[] floatBits = new int[4];
      private int intValue = 0;
   }
}
