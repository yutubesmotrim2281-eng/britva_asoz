package sg;

import britva.client.api.MinecraftAccess;
import britva.client.render.GuiTransform;
import java.util.Arrays;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix3x2f;

public final class GuiGraphicsUiRenderBackend extends sg.AbstractUiRenderBackend implements MinecraftAccess {
   private GuiGraphics graphics;
   private ItemStack[] queuedItems = new ItemStack[16];
   private float[] queuedItemCoordinates = new float[48];
   private int[] queuedItemTints = new int[16];
   private Matrix3x2f[] queuedItemTransforms = new Matrix3x2f[16];
   private boolean[] queuedItemTransformed = new boolean[16];
   private int queuedItemCount;
   private float itemGroupScale = 1.0F;
   private final sg.UiRenderBackend.ItemSink itemSink = this::queueItem;
   private static final float MIN_SKIN_ALPHA = 0.004F;
   private static final float SKIN_BLUR_BOUNDS_FACTOR = 1.5F;
   private static final float SKIN_FACE_MIN_U = 0.125F;
   private static final float SKIN_FACE_MIN_V = 0.125F;
   private static final float SKIN_FACE_MAX_U = 0.25F;
   private static final float SKIN_FACE_MAX_V = 0.25F;
   private static final float SKIN_OVERLAY_MIN_U = 0.625F;
   private static final float SKIN_OVERLAY_MIN_V = 0.125F;
   private static final float SKIN_OVERLAY_MAX_U = 0.75F;
   private static final float SKIN_OVERLAY_MAX_V = 0.25F;
   private static final float MIN_EFFECT_ALPHA = 0.004F;
   private static final float EFFECT_BLUR_BOUNDS_FACTOR = 1.5F;
   private static final float MAX_ITEM_ALPHA = 255.0F;
   private static final float MIN_ITEM_GROUP_SCALE = 1.0E-4F;
   private static final int ITEM_TINT_RGB = 16777215;
   private static final float ITEM_BASE_PIXEL_SIZE = 16.0F;

   @Override
   public void submitItems(sg.UiRenderBackend.ItemPass itemPass) {
      if (this.graphics != null) {
         this.beginDeferredItemGroup();
         this.itemGroupScale = this.transformScale();
         itemPass.collectItems(this.itemSink);
      }
   }

   private void queueItem(
      Object item, float x, float y, float size, float alpha
   ) {
      if (item instanceof ItemStack itemStack && !itemStack.isEmpty()) {
         this.applyDetailReveal(
            this.transformX(x + size / 2.0F, y + size / 2.0F),
            this.transformY(x + size / 2.0F, y + size / 2.0F)
         );
         int tintAlpha = Math.round(MAX_ITEM_ALPHA * Math.max(0.0F, Math.min(1.0F, alpha * this.effectiveDetailAlpha())));
         if (tintAlpha > 2) {
            float revealedY = y + this.revealOffsetY() / Math.max(MIN_ITEM_GROUP_SCALE, this.itemGroupScale);
            int itemIndex = this.queuedItemCount;
            if (itemIndex == this.queuedItems.length) {
               this.growItemQueue();
            }

            this.queuedItems[itemIndex] = itemStack;
            this.queuedItemCoordinates[itemIndex * 3] = x;
            this.queuedItemCoordinates[itemIndex * 3 + 1] = revealedY;
            this.queuedItemCoordinates[itemIndex * 3 + 2] = size;
            this.queuedItemTints[itemIndex] = tintAlpha << 24 | ITEM_TINT_RGB;
            this.queuedItemTransformed[itemIndex] = GuiTransform.isActive();
            if (this.queuedItemTransformed[itemIndex]) {
               if (this.queuedItemTransforms[itemIndex] == null) {
                  this.queuedItemTransforms[itemIndex] = new Matrix3x2f();
               }

               this.queuedItemTransforms[itemIndex].set(GuiTransform.getMatrix());
            }

            this.queuedItemCount = itemIndex + 1;
            float left = this.transformX(x, revealedY);
            float top = this.transformY(x, revealedY);
            float right = this.transformX(x + size, revealedY + size);
            float bottom = this.transformY(x + size, revealedY + size);
            float boundsPadding = Math.abs(right - left) / ITEM_BASE_PIXEL_SIZE + 1.0F;
            this.includeDeferredItemBounds(
               Math.min(left, right) - boundsPadding,
               Math.min(top, bottom) - boundsPadding,
               Math.max(left, right) + boundsPadding,
               Math.max(top, bottom) + boundsPadding
            );
         }
      }
   }

   @Override
   protected float transformScale() {
      if (!GuiTransform.isActive()) {
         return 1.0F;
      }

      Matrix3x2f transform = GuiTransform.getMatrix();
      return (float)Math.sqrt(
         transform.m00() * transform.m00() + transform.m01() * transform.m01()
      );
   }

   void beginPass(GuiGraphics graphics, boolean materialStyleEnabled, int glowPassId) {
      this.graphics = graphics;
      this.setGlowPassId(glowPassId);
      this.beginRenderState(materialStyleEnabled);
   }

   void endPass() {
      if (this.graphics != null) {
         this.endRenderState();
      }

      this.graphics = null;
   }

   @Override
   protected void discardDeferredItems() {
      Arrays.fill(this.queuedItems, 0, this.queuedItemCount, null);
      this.queuedItemCount = 0;
   }

   @Override
   protected void flushThroughBatchPositions(int[] batchPositions) {
      if (this.graphics != null) {
         sg.UiRenderer.flushGuiPasses(this.graphics, batchPositions);
      }
   }

   @Override
   public void drawSkinFace(
      Object skin,
      float x,
      float y,
      float size,
      float cornerRadius,
      float alpha
   ) {
      if (skin instanceof ResourceLocation skinLocation && !(alpha <= MIN_SKIN_ALPHA)) {
         int textureId = mc.getTextureManager().getTexture(skinLocation).getId();
         float scale = this.transformScale();
         float screenX = this.transformX(x, y);
         float screenY = this.transformY(x, y);
         float screenSize = size * scale;
         float screenRadius = this.clampSquareRadius(size, cornerRadius) * scale;
         this.applyDetailReveal(screenX + screenSize / 2.0F, screenY + screenSize / 2.0F);
         screenY += this.revealOffsetY();
         float boundsPadding = Math.max(sg.UiRenderer.imageBlur(), sg.UiRenderer.defaultBlur()) * SKIN_BLUR_BOUNDS_FACTOR + 1.0F;
         this.includeLayerBounds(
            1,
            screenX - boundsPadding,
            screenY - boundsPadding,
            screenX + screenSize + boundsPadding,
            screenY + screenSize + boundsPadding
         );
         sg.UiRenderer.drawImageRegion(
            textureId,
            screenX,
            screenY,
            screenSize,
            screenSize,
            screenRadius,
            alpha,
            SKIN_FACE_MIN_U,
            SKIN_FACE_MIN_V,
            SKIN_FACE_MAX_U,
            SKIN_FACE_MAX_V,
            true
         );
         sg.UiRenderer.drawImageRegion(
            textureId,
            screenX,
            screenY,
            screenSize,
            screenSize,
            screenRadius,
            alpha,
            SKIN_OVERLAY_MIN_U,
            SKIN_OVERLAY_MIN_V,
            SKIN_OVERLAY_MAX_U,
            SKIN_OVERLAY_MAX_V,
            true
         );
      }
   }

   @Override
   public void pushScale(float pivotX, float pivotY, float scale) {
      GuiTransform.pushScale(pivotX, pivotY, scale);
   }

   @Override
   protected float transformY(float x, float y) {
      if (!GuiTransform.isActive()) {
         return y;
      }

      Matrix3x2f transform = GuiTransform.getMatrix();
      return x * transform.m01()
         + y * transform.m11()
         + transform.m21();
   }

   @Override
   public void drawEffectIcon(
      Object effect, float x, float y, float size, float alpha
   ) {
      if (effect instanceof Holder<?> effectHolder && !(alpha <= MIN_EFFECT_ALPHA)) {
         TextureAtlasSprite sprite = mc.getMobEffectTextures().get((Holder<MobEffect>)effectHolder);
         if (sprite != null) {
            int textureId = mc.getTextureManager().getTexture(sprite.atlasLocation()).getId();
            float scale = this.transformScale();
            float screenX = this.transformX(x, y);
            float screenY = this.transformY(x, y);
            this.applyDetailReveal(
               screenX + size * scale / 2.0F,
               screenY + size * scale / 2.0F
            );
            float boundsPadding = Math.max(sg.UiRenderer.imageBlur(), sg.UiRenderer.defaultBlur()) * EFFECT_BLUR_BOUNDS_FACTOR + 1.0F;
            this.includeLayerBounds(
               1,
               screenX - boundsPadding,
               screenY + this.revealOffsetY() - boundsPadding,
               screenX + size * scale + boundsPadding,
               screenY + this.revealOffsetY() + size * scale + boundsPadding
            );
            sg.UiRenderer.drawImageRegion(
               textureId,
               screenX,
               screenY + this.revealOffsetY(),
               size * scale,
               size * scale,
               0.0F,
               alpha,
               sprite.getU0(),
               sprite.getV0(),
               sprite.getU1(),
               sprite.getV1(),
               true
            );
         }
      }
   }

   @Override
   protected void flushRenderBatches() {
      if (this.graphics != null) {
         sg.UiRenderer.flushGui(this.graphics);
      }
   }

   private void growItemQueue() {
      int newCapacity = this.queuedItems.length * 2;
      this.queuedItems = Arrays.copyOf(this.queuedItems, newCapacity);
      this.queuedItemCoordinates = Arrays.copyOf(this.queuedItemCoordinates, newCapacity * 3);
      this.queuedItemTints = Arrays.copyOf(this.queuedItemTints, newCapacity);
      this.queuedItemTransforms = Arrays.copyOf(this.queuedItemTransforms, newCapacity);
      this.queuedItemTransformed = Arrays.copyOf(this.queuedItemTransformed, newCapacity);
   }

   @Override
   protected float transformX(float x, float y) {
      if (!GuiTransform.isActive()) {
         return x;
      }

      Matrix3x2f transform = GuiTransform.getMatrix();
      return x * transform.m00()
         + y * transform.m10()
         + transform.m20();
   }

   @Override
   public void popTransform() {
      GuiTransform.pop();
   }

   @Override
   public Object itemKey(Object item) {
      return item instanceof ItemStack itemStack ? itemStack.getItem() : item;
   }

   @Override
   protected void renderDeferredItems() {
      if (this.graphics != null && this.queuedItemCount > 0) {
         try (sg.ShaderGuiDrawing.ItemTexture.Batch itemBatch = sg.ShaderGuiDrawing.ItemTexture.beginBatch(this.graphics)) {
            for (int itemIndex = 0; itemIndex < this.queuedItemCount; itemIndex++) {
               itemBatch.draw(
                  null,
                  this.queuedItems[itemIndex],
                  this.queuedItemCoordinates[itemIndex * 3],
                  this.queuedItemCoordinates[itemIndex * 3 + 1],
                  this.queuedItemCoordinates[itemIndex * 3 + 2],
                  this.queuedItemTints[itemIndex],
                  this.queuedItemTransformed[itemIndex] ? this.queuedItemTransforms[itemIndex] : null
               );
            }
         }
      }

      this.discardDeferredItems();
   }
}
