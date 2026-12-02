package britva.client.module.impl.render;

import britva.client.BritvaClient;
import britva.client.event.Subscribe;
import britva.client.event.impl.WorldRenderEvent;
import britva.client.module.api.Category;
import britva.client.module.api.Module;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.CoreShaders;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;
import sg.LazyValue;
import sg.MenuWorldManager;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.BufferUploader;

public class ChinaHat extends Module {
   public static sg.LazyValue<ChinaHat> INSTANCE = sg.LazyValue.of(() -> Module.getModule(ChinaHat.class));
   private static Matrix4f queuedMatrix;
   private static float queuedRadius;
   private static float queuedReveal = 1.0F;
   private static boolean hasQueuedHat;
   private static Matrix4f menuMatrix;
   private static float menuRadius;
   private static final String MODULE_NAME = "ChinaHat";
   private static final String DESCRIPTION = "Китайская шляпа";
   private static final float MIN_REVEAL = 0.004F;
   private static final float FULL_CIRCLE_RADIANS = (float) (Math.PI * 2);
   private static final float CONE_HEIGHT = 0.3F;
   private static final float CENTER_ALPHA = 160.0F;
   private static final float RIM_ALPHA = 110.0F;
   private static final float OUTLINE_WIDTH = 3.0F;
   private static final float OUTLINE_ALPHA = 180.0F;

   @Subscribe
   public void onWorldRender(WorldRenderEvent event) {
      if (this.isEnabled()) {
         this.flushQueuedHat();
      }
   }

   private void renderHat(Matrix4f matrix, float radius, float reveal) {
      if (!(reveal <= MIN_REVEAL)) {
         int accentColor = BritvaClient.getTheme().accentColor();
         int red = accentColor >> 16 & 0xFF;
         int green = accentColor >> 8 & 0xFF;
         int blue = accentColor & 0xFF;
         float fullCircleRadians = FULL_CIRCLE_RADIANS;
         RenderSystem.enableBlend();
         RenderSystem.defaultBlendFunc();
         RenderSystem.disableCull();
         RenderSystem.enableDepthTest();
         RenderSystem.depthMask(false);
         RenderSystem.setShader(CoreShaders.POSITION_COLOR);
         Tesselator tesselator = Tesselator.getInstance();
         int segments = 360;
         BufferBuilder coneBuilder = tesselator.begin(VertexFormat.Mode.TRIANGLE_FAN, com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR);
         coneBuilder.addVertex(matrix, 0.0F, CONE_HEIGHT, 0.0F)
            .setColor(red, green, blue, (int)(CENTER_ALPHA * reveal));

         for (int coneSegment = 0; coneSegment <= segments; coneSegment++) {
            float coneX = -Mth.sin(coneSegment * fullCircleRadians / segments)
               * radius;
            float coneZ = Mth.cos(coneSegment * fullCircleRadians / segments)
               * radius;
            coneBuilder.addVertex(matrix, coneX, 0.0F, coneZ)
               .setColor(red, green, blue, (int)(RIM_ALPHA * reveal));
         }

         MeshData coneMesh = coneBuilder.build();
         if (coneMesh != null) {
            com.mojang.blaze3d.vertex.BufferUploader.drawWithShader(coneMesh);
         }

         RenderSystem.lineWidth(OUTLINE_WIDTH);
         BufferBuilder outlineBuilder = tesselator.begin(VertexFormat.Mode.DEBUG_LINE_STRIP, com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR);

         for (int outlineSegment = 0; outlineSegment <= segments; outlineSegment++) {
            float outlineX = -Mth.sin(outlineSegment * fullCircleRadians / segments)
               * radius;
            float outlineZ = Mth.cos(outlineSegment * fullCircleRadians / segments)
               * radius;
            outlineBuilder.addVertex(matrix, outlineX, 0.0F, outlineZ)
               .setColor(red, green, blue, (int)(OUTLINE_ALPHA * reveal));
         }

         MeshData outlineMesh = outlineBuilder.build();
         if (outlineMesh != null) {
            com.mojang.blaze3d.vertex.BufferUploader.drawWithShader(outlineMesh);
         }

         RenderSystem.depthMask(true);
         RenderSystem.lineWidth(1.0F);
         RenderSystem.enableCull();
         RenderSystem.disableBlend();
      }
   }

   public ChinaHat() {
      super(MODULE_NAME, Category.Render, -1, DESCRIPTION);
   }

   public static void queueHat(Matrix4f matrix, float radius, float reveal) {
      queuedMatrix = matrix;
      queuedRadius = radius;
      queuedReveal = Mth.clamp(reveal, 0.0F, 1.0F);
      hasQueuedHat = true;
   }

   public static void setMenuHat(Matrix4f matrix, float radius) {
      menuMatrix = matrix;
      menuRadius = radius;
   }

   public static void clearMenuHat() {
      menuMatrix = null;
   }

   public static void queueOpaqueHat(Matrix4f matrix, float radius) {
      queueHat(matrix, radius, 1.0F);
   }

   public static void renderMenuHat() {
      ChinaHat module = INSTANCE.get();
      if (module != null && module.isEnabled() && menuMatrix != null) {
         module.renderHat(menuMatrix, menuRadius, sg.MenuWorldManager.hatRevealProgress());
      }
   }

   public void flushQueuedHat() {
      if (hasQueuedHat && queuedMatrix != null) {
         Matrix4f matrix = queuedMatrix;
         float radius = queuedRadius;
         float reveal = queuedReveal;
         hasQueuedHat = false;
         this.renderHat(matrix, radius, reveal);
      }
   }
}
