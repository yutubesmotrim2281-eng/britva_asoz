package sg;

import com.mojang.blaze3d.platform.GlStateManager;
import java.nio.FloatBuffer;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import org.lwjgl.system.MemoryStack;

final class UnitQuadMesh implements AutoCloseable {
   private final int vertexArrayId = GL30.glGenVertexArrays();
   private final int vertexBufferId = GL15.glGenBuffers();
   private static final int CONSTRUCTION_VAO_BINDING = 34229;
   private static final int ARRAY_BUFFER_BIND_TARGET = 34962;
   private static final int ARRAY_BUFFER_UPLOAD_TARGET = 34962;
   private static final int STATIC_DRAW_USAGE = 35044;
   private static final long UV_BYTE_OFFSET = 12L;
   private static final int ARRAY_BUFFER_UNBIND_TARGET = 34962;
   private static final int DRAW_VAO_BINDING = 34229;

   UnitQuadMesh() {
      int previousVertexArray = GL11.glGetInteger(CONSTRUCTION_VAO_BINDING);
      GL30.glBindVertexArray(this.vertexArrayId);
      GlStateManager._glBindBuffer(ARRAY_BUFFER_BIND_TARGET, this.vertexBufferId);

      try (MemoryStack stack = MemoryStack.stackPush()) {
         FloatBuffer vertices = stack.mallocFloat(20);
         vertices.put(
            new float[]{0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.0F, 0.0F, 0.0F, 1.0F, 0.0F, 0.0F, 1.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F, 0.0F, 1.0F, 1.0F}
         );
         vertices.flip();
         GL15.glBufferData(ARRAY_BUFFER_UPLOAD_TARGET, vertices, STATIC_DRAW_USAGE);
      }

      GL20.glEnableVertexAttribArray(0);
      GL20.glVertexAttribPointer(0, 3, 5126, false, 20, 0L);
      GL20.glEnableVertexAttribArray(1);
      GL20.glVertexAttribPointer(1, 2, 5126, false, 20, UV_BYTE_OFFSET);
      GL30.glBindVertexArray(previousVertexArray);
      GlStateManager._glBindBuffer(ARRAY_BUFFER_UNBIND_TARGET, 0);
   }

   void draw() {
      int previousVertexArray = GL11.glGetInteger(DRAW_VAO_BINDING);
      GL30.glBindVertexArray(this.vertexArrayId);
      GL11.glDrawArrays(5, 0, 4);
      GL30.glBindVertexArray(previousVertexArray);
   }

   @Override
   public void close() {
      GL15.glDeleteBuffers(this.vertexBufferId);
      GL30.glDeleteVertexArrays(this.vertexArrayId);
   }
}
