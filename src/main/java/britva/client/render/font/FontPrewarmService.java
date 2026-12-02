package britva.client.render.font;

import sg.AwtGlyphAtlas;

import britva.client.render.font.FontRenderer;
import com.mojang.blaze3d.platform.NativeImage;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class FontPrewarmService {
   private static final Map<String, FontPrewarmService.Prepared> preparedFonts = new ConcurrentHashMap<>();
   private static final Set<String> pendingKeys = ConcurrentHashMap.newKeySet();
   private static final Set<String> failedKeys = ConcurrentHashMap.newKeySet();
   private static final Object preparedLock = new Object();
   private static volatile int generation;
   private static final ExecutorService executor = Executors.newSingleThreadExecutor(task -> {
      Thread thread = new Thread(task, FontPrewarmService.WORKER_THREAD_NAME);
      thread.setDaemon(true);
      thread.setPriority(1);
      return thread;
   });
   private static final float FONT_SIZE_KEY_SCALE = 10.0F;
   private static final float GUI_SCALE_KEY_SCALE = 10.0F;
   private static final String WORKER_THREAD_NAME = "Britva-FontPrewarm";

   public static FontPrewarmService.Prepared takePrepared(String fontName, float fontSize, float guiScale) {
      return preparedFonts.remove(cacheKey(fontName, fontSize, guiScale));
   }

   private static void closeImage(NativeImage image) {
      if (image != null) {
         try {
            image.close();
         } catch (Throwable closeFailure) {
         }
      }
   }

   private FontPrewarmService() {
   }

   public static boolean isPreparedOrFailed(String fontName, float fontSize, float guiScale) {
      String key = cacheKey(fontName, fontSize, guiScale);
      return preparedFonts.containsKey(key) || failedKeys.contains(key);
   }

   public static void prewarm(String fontName, float fontSize, float guiScale) {
      String key = cacheKey(fontName, fontSize, guiScale);
      if (!preparedFonts.containsKey(key) && !failedKeys.contains(key) && pendingKeys.add(key)) {
         int requestGeneration = generation;
         executor.execute(
            () -> {
               NativeImage image = null;

               try {
                  if (requestGeneration != generation) {
                     return;
                  }

                  sg.AwtGlyphAtlas glyphAtlas = FontRenderer.createGlyphAtlas(
                     fontName, fontSize, guiScale
                  );
                  image = FontRenderer.createAtlasImage(glyphAtlas);
                  synchronized (preparedLock) {
                     if (requestGeneration == generation) {
                        preparedFonts.put(key, new FontPrewarmService.Prepared(glyphAtlas, image));
                        image = null;
                        return;
                     }
                  }
               } catch (Throwable prewarmFailure) {
                  failedKeys.add(key);
                  return;
               } finally {
                  pendingKeys.remove(key);
                  closeImage(image);
               }
            }
         );
      }
   }

   public static void clear() {
      synchronized (preparedLock) {
         generation++;

         for (FontPrewarmService.Prepared prepared : preparedFonts.values()) {
            closeImage(prepared.image());
         }

         preparedFonts.clear();
      }

      pendingKeys.clear();
      failedKeys.clear();
   }

   private static String cacheKey(String fontName, float fontSize, float guiScale) {
      return fontName + "|" + Math.round(fontSize * FONT_SIZE_KEY_SCALE) + "|" + Math.round(guiScale * GUI_SCALE_KEY_SCALE);
   }

   public static void discardPrepared(String fontName, float fontSize, float guiScale) {
      FontPrewarmService.Prepared prepared = takePrepared(fontName, fontSize, guiScale);
      if (prepared != null) {
         closeImage(prepared.image());
      }
   }

   public record Prepared(sg.AwtGlyphAtlas glyph, NativeImage image) {
   }
}
