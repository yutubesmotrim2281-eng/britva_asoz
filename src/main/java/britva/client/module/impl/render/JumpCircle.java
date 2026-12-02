package britva.client.module.impl.render;

import britva.client.event.Subscribe;
import britva.client.event.impl.PlayerJumpEvent;
import britva.client.event.impl.WorldRenderEvent;
import britva.client.module.api.Category;
import britva.client.module.api.Module;
import britva.client.render.ColorUtils;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.client.renderer.CoreShaders;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import ru.hogoshi.Animation;
import ru.hogoshi.util.Easings;
import sg.LazyValue;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import sg.ClientTextureCache;
import com.mojang.blaze3d.vertex.BufferUploader;

public class JumpCircle extends Module {
   public static sg.LazyValue<JumpCircle> INSTANCE = sg.LazyValue.of(() -> Module.getModule(JumpCircle.class));
   private final CopyOnWriteArrayList<JumpCircle.Circle> circles = new CopyOnWriteArrayList<>();
   private static final String MODULE_NAME = "JumpCircle";
   private static final String DESCRIPTION = "Джампсёрклы";
   private static final double GROUND_OFFSET = 0.05;
   private static final String TEXTURE_PATH = "image/circle.png";
   private static final long SHRINK_DELAY_MILLIS = 1500L;
   private static final double SHRINK_DURATION_SECONDS = 0.5;
   private static final float ALPHA_SCALE = 255.0F;
   private static final long LIFETIME_MILLIS = 2000L;

   public JumpCircle() {
      super(MODULE_NAME, Category.Render, -1, DESCRIPTION);
   }

   @Subscribe
   public void onPlayerJump(PlayerJumpEvent event) {
      if (mc.player != null) {
         float partialTick = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
         this.circles.add(new JumpCircle.Circle(mc.player.getPosition(partialTick).add(0.0, GROUND_OFFSET, 0.0)));
      }
   }

   @Override
   public void onEnabled() {
      super.onEnabled();
      this.circles.clear();
   }

   @Override
   public void onDisabled() {
      super.onDisabled();
      this.circles.clear();
   }

   private static void emitVertex(
      BufferBuilder buffer,
      double x,
      double y,
      double z,
      int color,
      float u,
      float v
   ) {
      float[] rgba = ColorUtils.getRgba(color);
      buffer.addVertex((float)x, (float)y, (float)z)
         .setUv(u, v)
         .setColor(rgba[0], rgba[1], rgba[2], rgba[3]);
   }

   @Subscribe
   public void onWorldRender(WorldRenderEvent event) {
      if (!this.circles.isEmpty()) {
         long now = System.currentTimeMillis();
         this.circles.removeIf(circle -> now - circle.createdAtMillis > LIFETIME_MILLIS);
         if (!this.circles.isEmpty()) {
            Vec3 cameraPosition = mc.gameRenderer.getMainCamera().getPosition();
            RenderSystem.enableBlend();
            RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
            RenderSystem.depthMask(false);
            RenderSystem.disableCull();
            RenderSystem.enableDepthTest();
            RenderSystem.setShader(CoreShaders.POSITION_TEX_COLOR);
            DynamicTexture texture = sg.ClientTextureCache.get(TEXTURE_PATH);
            assert texture != null;
            RenderSystem.setShaderTexture(0, texture.getId());
            Tesselator tesselator = Tesselator.getInstance();
            BufferBuilder buffer = tesselator.begin(VertexFormat.Mode.QUADS, com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_TEX_COLOR);

            for (JumpCircle.Circle circle : this.circles) {
               if (now - circle.createdAtMillis > SHRINK_DELAY_MILLIS && !circle.shrinking) {
                  circle.sizeAnimation.animate(0.0, SHRINK_DURATION_SECONDS, Easings.BACK_IN);
                  circle.shrinking = true;
               }

               circle.sizeAnimation.update();
               float size = (float)circle.sizeAnimation.getValue();
               double x = circle.position.x - cameraPosition.x - size / 2.0F;
               double y = circle.position.y - cameraPosition.y;
               double z = circle.position.z - cameraPosition.z - size / 2.0F;
               int alpha = (int)(ALPHA_SCALE * Mth.clamp(size, 0.0F, 1.0F));
               emitVertex(
                  buffer,
                  x,
                  y,
                  z,
                  ColorUtils.withAlpha(ColorUtils.getThemeColor(), alpha),
                  0.0F,
                  0.0F
               );
               emitVertex(
                  buffer,
                  x + size,
                  y,
                  z,
                  ColorUtils.withAlpha(ColorUtils.getThemeColor(), alpha),
                  1.0F,
                  0.0F
               );
               emitVertex(
                  buffer,
                  x + size,
                  y,
                  z + size,
                  ColorUtils.withAlpha(ColorUtils.getThemeColor(), alpha),
                  1.0F,
                  1.0F
               );
               emitVertex(
                  buffer,
                  x,
                  y,
                  z + size,
                  ColorUtils.withAlpha(ColorUtils.getThemeColor(), alpha),
                  0.0F,
                  1.0F
               );
            }

            MeshData mesh = buffer.build();
            if (mesh != null) {
               com.mojang.blaze3d.vertex.BufferUploader.drawWithShader(mesh);
            }

            RenderSystem.depthMask(true);
            RenderSystem.enableCull();
            RenderSystem.disableBlend();
         }
      }
   }

   private static class Circle {
      private final Vec3 position;
      private final long createdAtMillis;
      private final Animation sizeAnimation = new Animation();
      private boolean shrinking;
      private static final double EXPAND_DURATION_SECONDS = 0.5;

      public Circle(Vec3 position) {
         this.position = position;
         this.createdAtMillis = System.currentTimeMillis();
         this.sizeAnimation.animate(1.0, EXPAND_DURATION_SECONDS, Easings.BACK_OUT);
      }
   }
}
