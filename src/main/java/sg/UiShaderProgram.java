package sg;

import com.mojang.blaze3d.platform.GlStateManager;
import java.nio.FloatBuffer;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL20;
import org.lwjgl.system.MemoryStack;

public final class UiShaderProgram implements AutoCloseable {
   private final int programId;
   private final Map<String, Integer> uniformLocations = new HashMap<>();
   private int[] uniformValueBits = new int[128];
   private boolean[] uniformValueCached = new boolean[32];
   private static sg.UiShaderProgram boundProgram;
   private static int batchDepth;
   private static final int VERTEX_SHADER = 35633;
   private static final int FRAGMENT_SHADER = 35632;
   private static final int LINK_STATUS = 35714;
   private static final int PROGRAM_LOG_MAX_LENGTH = 32768;
   private static final String RECT_ATTRIBUTE = "ARect";
   private static final String POSITION_ATTRIBUTE = "Position";
   private static final String UV_ATTRIBUTE = "UV0";
   private static final String RADII_ATTRIBUTE = "ARadii";
   private static final String PARAMS_ATTRIBUTE = "AParams";
   private static final String THICKNESS_ATTRIBUTE = "AThickness";
   private static final String ALPHA_ATTRIBUTE = "AAlpha";
   private static final String TYPE_ATTRIBUTE = "AType";
   private static final String COLOR1_ATTRIBUTE = "AColor1";
   private static final String COLOR2_ATTRIBUTE = "AColor2";
   private static final String COLOR3_ATTRIBUTE = "AColor3";
   private static final String COLOR4_ATTRIBUTE = "AColor4";
   private static final String TEXTURE_UV_ATTRIBUTE = "ATexUV";
   private static final String WEIGHT_ATTRIBUTE = "AWeight";
   private static final String CLIP_ATTRIBUTE = "AClip";
   private static final int COMPILE_STATUS = 35713;
   private static final int SHADER_LOG_MAX_LENGTH = 32768;

   public static void endBatch() {
      if (batchDepth > 0 && --batchDepth == 0 && boundProgram != null) {
         boundProgram = null;
         GlStateManager._glUseProgram(0);
      }
   }

   public void setUniformInt(String name, int value) {
      int location = this.uniformLocation(name);
      if (location != -1 && !this.isUniformUnchanged(location, value, 0, 0, 0)) {
         GL20.glUniform1i(location, value);
      }
   }

   public void setUniformMatrix(String name, Matrix4f matrix) {
      int location = this.uniformLocation(name);
      if (location != -1) {
         try (MemoryStack stack = MemoryStack.stackPush()) {
            FloatBuffer matrixBuffer = stack.mallocFloat(16);
            matrix.get(matrixBuffer);
            GL20.glUniformMatrix4fv(location, false, matrixBuffer);
         }
      }
   }

   public void setUniform(String name, float first, float second) {
      int location = this.uniformLocation(name);
      if (location != -1
         && !this.isUniformUnchanged(
            location, Float.floatToRawIntBits(first), Float.floatToRawIntBits(second), 0, 0
         )) {
         GL20.glUniform2f(location, first, second);
      }
   }

   public void setUniform(String name, float value) {
      int location = this.uniformLocation(name);
      if (location != -1 && !this.isUniformUnchanged(location, Float.floatToRawIntBits(value), 0, 0, 0)) {
         GL20.glUniform1f(location, value);
      }
   }

   public void unbind() {
      if (batchDepth <= 0) {
         GlStateManager._glUseProgram(0);
      }
   }

   public static sg.UiShaderProgram create(sg.ShaderSourcePart fragmentPart) {
      sg.ShaderSourcePart vertexPart = fragmentPart.vertexPart();
      if (vertexPart == null) {
         throw new IllegalArgumentException("Нет вершинной части у шейдера " + fragmentPart.getClass().getSimpleName());
      }

      int vertexShader = compileShader(
         VERTEX_SHADER, sg.ShaderSourceAssembler.vertexSource(vertexPart), vertexPart.getClass().getSimpleName()
      );
      int fragmentShader = compileShader(FRAGMENT_SHADER, sg.ShaderSourceAssembler.fragmentSource(fragmentPart), fragmentPart.getClass().getSimpleName());
      int programId = GlStateManager.glCreateProgram();
      GlStateManager.glAttachShader(programId, vertexShader);
      GlStateManager.glAttachShader(programId, fragmentShader);
      bindAttributes(programId);
      GlStateManager.glLinkProgram(programId);
      if (GlStateManager.glGetProgrami(programId, LINK_STATUS) == 0) {
         throw new IllegalStateException(
            "Программа "
               + fragmentPart.getClass().getSimpleName()
               + " не слинковалась: "
               + GlStateManager.glGetProgramInfoLog(programId, PROGRAM_LOG_MAX_LENGTH)
         );
      }

      GlStateManager.glDeleteShader(vertexShader);
      GlStateManager.glDeleteShader(fragmentShader);
      return new sg.UiShaderProgram(programId);
   }

   private static int compileShader(int shaderType, String source, String shaderLabel) {
      int shaderId = GlStateManager.glCreateShader(shaderType);
      GlStateManager.glShaderSource(shaderId, source);
      GlStateManager.glCompileShader(shaderId);
      if (GlStateManager.glGetShaderi(shaderId, COMPILE_STATUS) == 0) {
         throw new IllegalStateException(
            "Шейдер " + shaderLabel + " не скомпилировался: " + GlStateManager.glGetShaderInfoLog(shaderId, SHADER_LOG_MAX_LENGTH)
         );
      } else {
         return shaderId;
      }
   }

   private int uniformLocation(String name) {
      Integer cachedLocation = this.uniformLocations.get(name);
      if (cachedLocation != null) {
         return cachedLocation;
      }

      int location = GL20.glGetUniformLocation(this.programId, name);
      this.uniformLocations.put(name, location);
      return location;
   }

   private static void bindAttributes(int programId) {
      GL20.glBindAttribLocation(programId, 0, RECT_ATTRIBUTE);
      GL20.glBindAttribLocation(programId, 0, POSITION_ATTRIBUTE);
      GL20.glBindAttribLocation(programId, 2, UV_ATTRIBUTE);
      GL20.glBindAttribLocation(programId, 3, RADII_ATTRIBUTE);
      GL20.glBindAttribLocation(programId, 4, PARAMS_ATTRIBUTE);
      GL20.glBindAttribLocation(programId, 4, THICKNESS_ATTRIBUTE);
      GL20.glBindAttribLocation(programId, 5, ALPHA_ATTRIBUTE);
      GL20.glBindAttribLocation(programId, 6, TYPE_ATTRIBUTE);
      GL20.glBindAttribLocation(programId, 7, COLOR1_ATTRIBUTE);
      GL20.glBindAttribLocation(programId, 8, COLOR2_ATTRIBUTE);
      GL20.glBindAttribLocation(programId, 9, COLOR3_ATTRIBUTE);
      GL20.glBindAttribLocation(programId, 10, COLOR4_ATTRIBUTE);
      GL20.glBindAttribLocation(programId, 11, TEXTURE_UV_ATTRIBUTE);
      GL20.glBindAttribLocation(programId, 12, WEIGHT_ATTRIBUTE);
      GL20.glBindAttribLocation(programId, 13, CLIP_ATTRIBUTE);
   }

   private boolean isUniformUnchanged(
      int location, int firstBits, int secondBits, int thirdBits, int fourthBits
   ) {
      if (location >= this.uniformValueCached.length) {
         int newCapacity = Math.max(location + 1, this.uniformValueCached.length * 2);
         this.uniformValueCached = Arrays.copyOf(this.uniformValueCached, newCapacity);
         this.uniformValueBits = Arrays.copyOf(this.uniformValueBits, newCapacity * 4);
      }

      int valueOffset = location * 4;
      if (this.uniformValueCached[location]
         && this.uniformValueBits[valueOffset] == firstBits
         && this.uniformValueBits[valueOffset + 1] == secondBits
         && this.uniformValueBits[valueOffset + 2] == thirdBits
         && this.uniformValueBits[valueOffset + 3] == fourthBits) {
         return true;
      }

      this.uniformValueCached[location] = true;
      this.uniformValueBits[valueOffset] = firstBits;
      this.uniformValueBits[valueOffset + 1] = secondBits;
      this.uniformValueBits[valueOffset + 2] = thirdBits;
      this.uniformValueBits[valueOffset + 3] = fourthBits;
      return false;
   }

   public void setUniform(
      String name, float first, float second, float third, float fourth
   ) {
      int location = this.uniformLocation(name);
      if (location != -1
         && !this.isUniformUnchanged(
            location,
            Float.floatToRawIntBits(first),
            Float.floatToRawIntBits(second),
            Float.floatToRawIntBits(third),
            Float.floatToRawIntBits(fourth)
         )) {
         GL20.glUniform4f(location, first, second, third, fourth);
      }
   }

   @Override
   public void close() {
      GlStateManager.glDeleteProgram(this.programId);
      this.uniformLocations.clear();
   }

   public void bind() {
      if (batchDepth > 0) {
         if (boundProgram == this) {
            return;
         }

         boundProgram = this;
      }

      GlStateManager._glUseProgram(this.programId);
   }

   public int programId() {
      return this.programId;
   }

   public static void beginBatch() {
      if (batchDepth++ == 0) {
         boundProgram = null;
      }
   }

   public void setUniform4Array(String name, float[] values, int offset, int vectorCount) {
      int location = this.uniformLocation(name);
      if (location != -1 && vectorCount > 0) {
         try (MemoryStack stack = MemoryStack.stackPush()) {
            FloatBuffer vectorBuffer = stack.mallocFloat(vectorCount * 4);
            vectorBuffer.put(values, offset, vectorCount * 4);
            vectorBuffer.flip();
            GL20.glUniform4fv(location, vectorBuffer);
         }
      }
   }

   private UiShaderProgram(int programId) {
      this.programId = programId;
   }
}
