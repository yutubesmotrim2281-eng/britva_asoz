package sg;

import com.mojang.blaze3d.shaders.Uniform;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import org.lwjgl.system.MemoryStack;

final class ShaderUniformStore {
   static final int FLOAT_TYPE = 0;
   static final int VEC2_TYPE = 1;
   static final int VEC3_TYPE = 2;
   static final int VEC4_TYPE = 3;
   static final int INTEGER_TYPE = 4;
   static final int IVEC2_TYPE = 5;
   static final int BOOLEAN_TYPE = 6;
   static final int MAT3_TYPE = 7;
   static final int MAT4_TYPE = 8;
   private final Map<String, sg.ShaderUniformStore.Value> valuesByName = new LinkedHashMap<>();
   private final List<sg.ShaderUniformStore.Value> values = new ArrayList<>();
   private final List<sg.ShaderUniformStore.Value> perDrawValues = new ArrayList<>();
   private static final String VALUE_DESCRIPTION_SEPARATOR = " =";
   private static final int GL_ACTIVE_UNIFORMS = 35718;

   void updateFrame() {
      for (sg.ShaderUniformStore.Value uniformValue : this.values) {
         if (uniformValue.updater != null) {
            uniformValue.updater.update(uniformValue);
         }
      }
   }

   sg.ShaderUniformStore.BoundUniforms bind(int programId) {
      List<sg.ShaderUniformStore.Value> boundValues = new ArrayList<>();
      List<Integer> boundLocations = new ArrayList<>();
      List<Integer> boundGlTypes = new ArrayList<>();
      int activeUniformCount = GL20.glGetProgrami(programId, GL_ACTIVE_UNIFORMS);

      try (MemoryStack stack = MemoryStack.stackPush()) {
         IntBuffer uniformSizeBuffer = stack.mallocInt(1);
         IntBuffer uniformTypeBuffer = stack.mallocInt(1);

         for (int uniformIndex = 0; uniformIndex < activeUniformCount; uniformIndex++) {
            String uniformName = GL20.glGetActiveUniform(
               programId, uniformIndex, 256, uniformSizeBuffer, uniformTypeBuffer
            );
            sg.ShaderUniformStore.Value uniformValue = this.valuesByName.get(uniformName);
            if (uniformValue != null) {
               int uniformLocation = Uniform.glGetUniformLocation(programId, uniformName);
               if (uniformLocation != -1) {
                  boundValues.add(uniformValue);
                  boundLocations.add(uniformLocation);
                  boundGlTypes.add(uniformTypeBuffer.get(0));
               }
            }
         }
      }

      int[] locations = new int[boundLocations.size()];
      int[] glTypes = new int[boundGlTypes.size()];

      for (int boundIndex = 0; boundIndex < locations.length; boundIndex++) {
         locations[boundIndex] = boundLocations.get(boundIndex);
         glTypes[boundIndex] = boundGlTypes.get(boundIndex);
      }

      return new sg.ShaderUniformStore.BoundUniforms(
         boundValues.toArray(new sg.ShaderUniformStore.Value[0]), locations, glTypes
      );
   }

   void updatePerDraw() {
      for (sg.ShaderUniformStore.Value uniformValue : this.perDrawValues) {
         uniformValue.updater.update(uniformValue);
      }
   }

   String describeValues() {
      StringBuilder description = new StringBuilder();

      for (sg.ShaderUniformStore.Value uniformValue : this.values) {
         int componentCount = uniformValue.type == 8
            ? 16
            : (
               uniformValue.type == 7
                  ? 9
                  : (
                     uniformValue.type == 3
                        ? 4
                        : (uniformValue.type == 2 ? 3 : (uniformValue.type != 1 && uniformValue.type != 5 ? 1 : 2))
                  )
            );
         description.append(uniformValue.name).append(VALUE_DESCRIPTION_SEPARATOR);

         for (int componentIndex = 0; componentIndex < componentCount; componentIndex++) {
            description.append(' ').append(uniformValue.components[componentIndex]);
         }

         description.append('\n');
      }

      return description.toString();
   }

   sg.ShaderUniformStore.Value get(String name) {
      return this.valuesByName.get(name);
   }

   sg.ShaderUniformStore.Value registerPerDraw(String name, int type, sg.ShaderUniformStore.Updater updater) {
      sg.ShaderUniformStore.Value uniformValue = this.register(name, type, updater);
      uniformValue.perDraw = true;
      this.perDrawValues.add(uniformValue);
      return uniformValue;
   }

   sg.ShaderUniformStore.Value register(String name, int type, sg.ShaderUniformStore.Updater updater) {
      sg.ShaderUniformStore.Value uniformValue = new sg.ShaderUniformStore.Value(name, type, updater);
      sg.ShaderUniformStore.Value replacedValue = this.valuesByName.put(name, uniformValue);
      if (replacedValue != null) {
         this.values.remove(replacedValue);
         this.perDrawValues.remove(replacedValue);
      }

      this.values.add(uniformValue);
      return uniformValue;
   }

   static final class BoundUniforms {
      private final sg.ShaderUniformStore.Value[] values;
      private final int[] locations;
      private final int[] glTypes;

      BoundUniforms(sg.ShaderUniformStore.Value[] values, int[] locations, int[] glTypes) {
         this.values = values;
         this.locations = locations;
         this.glTypes = glTypes;
      }

      void upload(boolean includeFrameUniforms) {
         for (int uniformIndex = 0; uniformIndex < this.values.length; uniformIndex++) {
            if (includeFrameUniforms || this.values[uniformIndex].perDraw) {
               this.values[uniformIndex].uploadTyped(this.locations[uniformIndex], this.glTypes[uniformIndex]);
            }
         }
      }
   }

   interface Updater {
      void update(sg.ShaderUniformStore.Value uniformValue);
   }

   static final class Value {
      final String name;
      final int type;
      final sg.ShaderUniformStore.Updater updater;
      final float[] components = new float[16];
      boolean perDraw;

      Value(String name, int type, sg.ShaderUniformStore.Updater updater) {
         this.name = name;
         this.type = type;
         this.updater = updater;
      }

      void setMatrix3(Matrix3f matrix) {
         matrix.get(this.components);
      }

      void uploadTyped(int location, int glType) {
         float[] uniformComponents = this.components;
         switch (glType) {
            case 5124:
            case 35670:
               GL20.glUniform1i(location, (int)uniformComponents[0]);
               return;
            case 5125:
               GL30.glUniform1ui(location, (int)Math.max(0.0F, uniformComponents[0]));
               return;
            case 5126:
               GL20.glUniform1f(location, uniformComponents[0]);
               return;
            case 35664:
               GL20.glUniform2f(location, uniformComponents[0], uniformComponents[1]);
               return;
            case 35665:
               GL20.glUniform3f(location, uniformComponents[0], uniformComponents[1], uniformComponents[2]);
               return;
            case 35666:
               GL20.glUniform4f(
                  location,
                  uniformComponents[0],
                  uniformComponents[1],
                  uniformComponents[2],
                  uniformComponents[3]
               );
               return;
            case 35667:
            case 35671:
               GL20.glUniform2i(location, (int)uniformComponents[0], (int)uniformComponents[1]);
               return;
            case 35668:
            case 35672:
               GL20.glUniform3i(
                  location, (int)uniformComponents[0], (int)uniformComponents[1], (int)uniformComponents[2]
               );
               return;
            case 35669:
            case 35673:
               GL20.glUniform4i(
                  location,
                  (int)uniformComponents[0],
                  (int)uniformComponents[1],
                  (int)uniformComponents[2],
                  (int)uniformComponents[3]
               );
               return;
            case 35675:
               if (this.type == 8) {
                  try (MemoryStack stack = MemoryStack.stackPush()) {
                     GL20.glUniformMatrix3fv(
                        location,
                        false,
                        stack.floats(
                           uniformComponents[0],
                           uniformComponents[1],
                           uniformComponents[2],
                           uniformComponents[4],
                           uniformComponents[5],
                           uniformComponents[6],
                           uniformComponents[8],
                           uniformComponents[9],
                           uniformComponents[10]
                        )
                     );
                  }

                  return;
               }
               break;
            case 35676:
               if (this.type != 8) {
                  return;
               }
               break;
            case 36294:
               GL30.glUniform2ui(location, (int)Math.max(0.0F, uniformComponents[0]), (int)Math.max(0.0F, uniformComponents[1]));
               return;
            case 36295:
               GL30.glUniform3ui(
                  location,
                  (int)Math.max(0.0F, uniformComponents[0]),
                  (int)Math.max(0.0F, uniformComponents[1]),
                  (int)Math.max(0.0F, uniformComponents[2])
               );
               return;
         }

         this.upload(location);
      }

      void setMatrix4(Matrix4f matrix) {
         matrix.get(this.components);
      }

      void setFloat(float value) {
         this.components[0] = value;
      }

      void upload(int location) {
         switch (this.type) {
            case 0:
               GL20.glUniform1f(location, this.components[0]);
               break;
            case 1:
               GL20.glUniform2f(location, this.components[0], this.components[1]);
               break;
            case 2:
               GL20.glUniform3f(location, this.components[0], this.components[1], this.components[2]);
               break;
            case 3:
               GL20.glUniform4f(location, this.components[0], this.components[1], this.components[2], this.components[3]);
               break;
            case 4:
            case 6:
               GL20.glUniform1i(location, (int)this.components[0]);
               break;
            case 5:
               GL20.glUniform2i(location, (int)this.components[0], (int)this.components[1]);
               break;
            case 7:
               try (MemoryStack stack = MemoryStack.stackPush()) {
                  FloatBuffer matrix3Buffer = stack.mallocFloat(9);
                  matrix3Buffer.put(this.components, 0, 9).flip();
                  GL20.glUniformMatrix3fv(location, false, matrix3Buffer);
                  break;
               }
            case 8:
               try (MemoryStack stack = MemoryStack.stackPush()) {
                  FloatBuffer matrix4Buffer = stack.mallocFloat(16);
                  matrix4Buffer.put(this.components, 0, 16).flip();
                  GL20.glUniformMatrix4fv(location, false, matrix4Buffer);
               }
         }
      }

      void setFloat3(float x, float y, float z) {
         this.components[0] = x;
         this.components[1] = y;
         this.components[2] = z;
      }

      void setFloat2(float x, float y) {
         this.components[0] = x;
         this.components[1] = y;
      }

      void setFloat4(float x, float y, float z, float w) {
         this.components[0] = x;
         this.components[1] = y;
         this.components[2] = z;
         this.components[3] = w;
      }

      float getFloat() {
         return this.components[0];
      }
   }
}
