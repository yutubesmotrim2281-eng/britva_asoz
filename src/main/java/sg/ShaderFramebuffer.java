package sg;

import com.mojang.blaze3d.platform.GlStateManager;
import java.nio.IntBuffer;
import org.lwjgl.opengl.GL30;
import org.lwjgl.system.MemoryStack;

final class ShaderFramebuffer implements AutoCloseable {
   private final int framebufferId = GlStateManager.glGenFramebuffers();
   private int colorAttachmentCount;
   private static final int COLOR_ATTACHMENT_FRAMEBUFFER_TARGET = 36160;
   private static final int COLOR_ATTACHMENT_BASE = 36064;
   private static final int DEPTH_ATTACHMENT_FRAMEBUFFER_TARGET = 36160;
   private static final int DEPTH_ATTACHMENT = 36096;
   private static final int DRAW_COLOR_ATTACHMENT_BASE = 36064;
   private static final int READ_COLOR_ATTACHMENT_BASE = 36064;
   private static final int BIND_FRAMEBUFFER_TARGET = 36160;
   private static final int STATUS_FRAMEBUFFER_TARGET = 36160;
   private static final int FRAMEBUFFER_COMPLETE = 36053;
   private static final int CLOSE_FRAMEBUFFER_TARGET = 36160;

   void attachDepthTexture(int textureId) {
      this.bind();
      GlStateManager._glFramebufferTexture2D(DEPTH_ATTACHMENT_FRAMEBUFFER_TARGET, DEPTH_ATTACHMENT, 3553, textureId, 0);
   }

   @Override
   public void close() {
      GlStateManager._glDeleteFramebuffers(this.framebufferId);
      GlStateManager._glBindFramebuffer(CLOSE_FRAMEBUFFER_TARGET, 0);
   }

   void setDrawBuffers(int[] attachments) {
      this.bind();
      if (attachments != null && attachments.length != 0) {
         try (MemoryStack stack = MemoryStack.stackPush()) {
            IntBuffer drawBuffers = stack.mallocInt(attachments.length);

            for (int attachment : attachments) {
               drawBuffers.put(attachment < 0 ? 0 : DRAW_COLOR_ATTACHMENT_BASE + attachment);
            }

            drawBuffers.flip();
            GL30.glDrawBuffers(drawBuffers);
         }

         GL30.glReadBuffer(READ_COLOR_ATTACHMENT_BASE + attachments[0]);
      } else {
         GL30.glDrawBuffers(0);
         GL30.glReadBuffer(0);
      }
   }

   int getId() {
      return this.framebufferId;
   }

   int getColorAttachmentCount() {
      return this.colorAttachmentCount;
   }

   void attachColorTexture(int attachment, int textureId) {
      this.bind();
      GlStateManager._glFramebufferTexture2D(COLOR_ATTACHMENT_FRAMEBUFFER_TARGET, COLOR_ATTACHMENT_BASE + attachment, 3553, textureId, 0);
      this.colorAttachmentCount = Math.max(this.colorAttachmentCount, attachment + 1);
   }

   void bind() {
      bindFramebuffer(BIND_FRAMEBUFFER_TARGET, this.framebufferId);
   }

   static void bindFramebuffer(int target, int framebufferId) {
      if (framebufferId != 0) {
         GlStateManager._glBindFramebuffer(target, 0);
      }

      GlStateManager._glBindFramebuffer(target, framebufferId);
   }

   boolean isComplete() {
      this.bind();
      return GlStateManager.glCheckFramebufferStatus(STATUS_FRAMEBUFFER_TARGET) == FRAMEBUFFER_COMPLETE;
   }
}
