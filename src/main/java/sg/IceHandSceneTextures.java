package sg;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.logging.LogUtils;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;

public final class IceHandSceneTextures {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final Map<String, String> SCENE_RESOURCES = Map.of(
      sg.IceHandSceneTextures.VALLEY_MAP_LABEL, sg.IceHandSceneTextures.VALLEY_RESOURCE, sg.IceHandSceneTextures.CABIN_MAP_LABEL, sg.IceHandSceneTextures.CABIN_RESOURCE, sg.IceHandSceneTextures.MOUNTAIN_MAP_LABEL, sg.IceHandSceneTextures.MOUNTAIN_RESOURCE
   );
   public static final String DEFAULT_SCENE = "Долина";
   private static final Map<String, sg.IceHandSceneTextures.Picture> pictures = new HashMap<>();
   private static final String VALLEY_SCENE_LABEL = "Долина";
   private static final String CABIN_SCENE_LABEL = "Домик";
   private static final String MOUNTAIN_SCENE_LABEL = "Горы";
   private static final String FALLBACK_SCENE_LABEL = "Долина";
   private static final float FALLBACK_ASPECT = 1.5F;
   private static final String MISSING_IMAGE_MESSAGE = "Картинка {} не найдена, ледяные руки будут без сцены внутри";
   private static final String UNREADABLE_IMAGE_MESSAGE = "Не удалось прочитать картинку {}, ледяные руки будут без сцены внутри";
   private static final String VALLEY_MAP_LABEL = "Долина";
   private static final String VALLEY_RESOURCE = "test1";
   private static final String CABIN_MAP_LABEL = "Домик";
   private static final String CABIN_RESOURCE = "ice_scene";
   private static final String MOUNTAIN_MAP_LABEL = "Горы";
   private static final String MOUNTAIN_RESOURCE = "use";

   private IceHandSceneTextures() {
   }

   private static NativeImage readImage(String resourcePath) {
      try (InputStream imageStream = sg.IceHandSceneTextures.class.getResourceAsStream(resourcePath)) {
         if (imageStream != null) {
            return NativeImage.read(imageStream);
         }

         LOGGER.warn(MISSING_IMAGE_MESSAGE, resourcePath);
      } catch (Exception imageFailure) {
         LOGGER.warn(UNREADABLE_IMAGE_MESSAGE, resourcePath, imageFailure);
      }

      return null;
   }

   private static sg.IceHandSceneTextures.Picture loadPicture(String resourceName) {
      String resourcePath = "/britva/" + resourceName + ".png";
      NativeImage image = readImage(resourcePath);
      if (image == null) {
         return new sg.IceHandSceneTextures.Picture(0, FALLBACK_ASPECT);
      }

      float aspect = (float)image.getWidth() / Math.max(1, image.getHeight());
      DynamicTexture texture = new DynamicTexture(image);
      texture.setFilter(true, false);
      texture.setClamp(true);
      Minecraft.getInstance()
         .getTextureManager()
         .register(ResourceLocation.withDefaultNamespace("britva/fx_" + resourceName), texture);
      return new sg.IceHandSceneTextures.Picture(texture.getId(), aspect);
   }

   public static float getAspect(String sceneName) {
      return getPicture(sceneName).aspect;
   }

   private static sg.IceHandSceneTextures.Picture getPicture(String sceneName) {
      String resolvedScene = SCENE_RESOURCES.containsKey(sceneName) ? sceneName : FALLBACK_SCENE_LABEL;
      sg.IceHandSceneTextures.Picture picture = pictures.get(resolvedScene);
      if (picture == null) {
         picture = loadPicture(SCENE_RESOURCES.get(resolvedScene));
         pictures.put(resolvedScene, picture);
      }

      return picture;
   }

   public static int getTextureId(String sceneName) {
      return getPicture(sceneName).id;
   }

   public static String[] getSceneNames() {
      return new String[]{VALLEY_SCENE_LABEL, CABIN_SCENE_LABEL, MOUNTAIN_SCENE_LABEL};
   }

   private record Picture(int id, float aspect) {
   }
}
