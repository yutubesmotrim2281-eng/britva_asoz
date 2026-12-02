package britva.client.render.particle;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.logging.LogUtils;
import java.io.InputStream;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;

public final class HitParticleAtlas {
   private static final Logger LOGGER = LogUtils.getLogger();
   public static final ResourceLocation TEXTURE = ResourceLocation.withDefaultNamespace(HitParticleAtlas.TEXTURE_PATH);
   private static final String IMAGE_RESOURCE = "/britva/hit_particles.png";
   private static final int COLUMNS = 7;
   private static final int ROWS = 2;
   private static boolean registered;
   private static final String READ_IMAGE_RESOURCE = "/britva/hit_particles.png";
   private static final String MISSING_IMAGE_MESSAGE = "Лист картинок {} не найден, эффект удара выключен";
   private static final String MISSING_IMAGE_RESOURCE = "/britva/hit_particles.png";
   private static final String IMAGE_READ_FAILURE_MESSAGE = "Не удалось прочитать лист картинок {}, эффект удара выключен";
   private static final String FAILURE_IMAGE_RESOURCE = "/britva/hit_particles.png";
   private static final String TEXTURE_PATH = "britva/hit_particles";

   private static NativeImage readImage() {
      try (InputStream imageStream = HitParticleAtlas.class.getResourceAsStream(READ_IMAGE_RESOURCE)) {
         if (imageStream != null) {
            return NativeImage.read(imageStream);
         }

         LOGGER.warn(MISSING_IMAGE_MESSAGE, MISSING_IMAGE_RESOURCE);
      } catch (Exception imageReadFailure) {
         LOGGER.warn(IMAGE_READ_FAILURE_MESSAGE, FAILURE_IMAGE_RESOURCE, imageReadFailure);
      }

      return null;
   }

   public static void registerTexture() {
      if (!registered) {
         registered = true;
         NativeImage image = readImage();
         if (image == null) {
            return;
         }

         DynamicTexture texture = new DynamicTexture(image);
         texture.setFilter(true, false);
         texture.setClamp(true);
         Minecraft.getInstance().getTextureManager().register(TEXTURE, texture);
      }
   }

   public enum Sprite {
      CROSS("Крестики"),
      DOLLAR("Баксы"),
      STAR("Звёзды"),
      BLOOM("Орбизы");

      private static final HitParticleAtlas.Sprite[] SPRITES = values();
      private final String displayName;
      private final float[] normalUv;
      private final float[] alternateUv;

      Sprite(String displayName) {
         this.displayName = displayName;
         this.normalUv = createUv(this.ordinal(), 0);
         this.alternateUv = createUv(this.ordinal(), 1);
      }

      public String getDisplayName() {
         return this.displayName;
      }

      public float[] getUv(boolean alternate) {
         return alternate ? this.alternateUv : this.normalUv;
      }

      public static HitParticleAtlas.Sprite byIndex(int index) {
         return SPRITES[Math.floorMod(index, SPRITES.length)];
      }

      public static int count() {
         return SPRITES.length;
      }

      private static float[] createUv(int column, int row) {
         float minU = column / 7.0F;
         float minV = row / 2.0F;
         return new float[]{
            minU, minV, minU + 0.14285715F, minV + 0.5F
         };
      }
   }
}
