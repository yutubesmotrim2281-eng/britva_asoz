package net.minecraft.client.renderer.texture;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.gui.screens.AddRealmPopupScreen;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;

@OnlyIn(Dist.CLIENT)
public class TextureManager implements Tickable, AutoCloseable, PreparableReloadListener {
   private static final Logger LOGGER = LogUtils.getLogger();
   public static final ResourceLocation INTENTIONAL_MISSING_TEXTURE = ResourceLocation.withDefaultNamespace("");
   private final Map<ResourceLocation, AbstractTexture> byPath = new HashMap<>();
   private final Set<Tickable> tickableTextures = new HashSet<>();
   private final ResourceManager resourceManager;

   private void safeClose(ResourceLocation arg0_m841630be624e7255, AbstractTexture arg1_m841630be624e7255) {
      this.tickableTextures.remove(arg1_m841630be624e7255);

      try {
         arg1_m841630be624e7255.close();
      } catch (Exception local3_4_m841630be624e7255) {
         LOGGER.warn("Failed to close texture {}", arg0_m841630be624e7255, local3_4_m841630be624e7255);
      }

      arg1_m841630be624e7255.releaseId();
   }

   private TextureContents loadContentsSafe(ResourceLocation arg0_m109201b2645f5d60, ReloadableTexture arg1_m109201b2645f5d60) {
      try {
         return loadContents(this.resourceManager, arg0_m109201b2645f5d60, arg1_m109201b2645f5d60);
      } catch (Exception local3_3_m109201b2645f5d60) {
         LOGGER.error("Failed to load texture {} into slot {}", arg1_m109201b2645f5d60.resourceId(), arg0_m109201b2645f5d60, local3_3_m109201b2645f5d60);
         return TextureContents.createMissing();
      }
   }

   public AbstractTexture getTexture(ResourceLocation arg0_mdd8b1f7e47fa3888) {
      AbstractTexture local2_1_mdd8b1f7e47fa3888 = this.byPath.get(arg0_mdd8b1f7e47fa3888);
      if (local2_1_mdd8b1f7e47fa3888 != null) {
         return local2_1_mdd8b1f7e47fa3888;
      }

      SimpleTexture local3_3_mdd8b1f7e47fa3888 = new SimpleTexture(arg0_mdd8b1f7e47fa3888);
      this.registerAndLoad(arg0_mdd8b1f7e47fa3888, local3_3_mdd8b1f7e47fa3888);
      return local3_3_mdd8b1f7e47fa3888;
   }

   @Override
   public void tick() {
      for (Tickable local2_2_m6f5e10cb9031acac : this.tickableTextures) {
         local2_2_m6f5e10cb9031acac.tick();
      }
   }

   public void registerForNextReload(ResourceLocation arg0_me1e48f770e62b6e9) {
      this.register(arg0_me1e48f770e62b6e9, new SimpleTexture(arg0_me1e48f770e62b6e9));
   }

   public TextureManager(ResourceManager arg0_m2b2c99882afdc312) {
      this.resourceManager = arg0_m2b2c99882afdc312;
      NativeImage local2_1_m2b2c99882afdc312 = MissingTextureAtlasSprite.generateMissingImage();
      this.register(MissingTextureAtlasSprite.getLocation(), new DynamicTexture(local2_1_m2b2c99882afdc312));
   }

   private static TextureManager.PendingReload scheduleLoad(
      ResourceManager arg0_m378bf94049762ebb,
      ResourceLocation arg1_m378bf94049762ebb,
      ReloadableTexture arg2_m378bf94049762ebb,
      Executor arg3_m378bf94049762ebb
   ) {
      return new TextureManager.PendingReload(arg2_m378bf94049762ebb, CompletableFuture.supplyAsync(() -> {
         try {
            return loadContents(arg0_m378bf94049762ebb, arg1_m378bf94049762ebb, arg2_m378bf94049762ebb);
         } catch (IOException local3_3_mb9e1e86b6a314298) {
            throw new UncheckedIOException(local3_3_mb9e1e86b6a314298);
         }
      }, arg3_m378bf94049762ebb));
   }

   public void register(ResourceLocation arg0_m0ef2ed79f502f0eb, AbstractTexture arg1_m0ef2ed79f502f0eb) {
      AbstractTexture local3_1_m0ef2ed79f502f0eb = this.byPath.put(arg0_m0ef2ed79f502f0eb, arg1_m0ef2ed79f502f0eb);
      if (local3_1_m0ef2ed79f502f0eb != arg1_m0ef2ed79f502f0eb) {
         if (local3_1_m0ef2ed79f502f0eb != null) {
            this.safeClose(arg0_m0ef2ed79f502f0eb, local3_1_m0ef2ed79f502f0eb);
         }

         if (arg1_m0ef2ed79f502f0eb instanceof Tickable local4_3_m0ef2ed79f502f0eb) {
            this.tickableTextures.add(local4_3_m0ef2ed79f502f0eb);
         }
      }
   }

   @Override
   public CompletableFuture<Void> reload(
      PreparableReloadListener.PreparationBarrier arg0_m1850c65d52b28a28,
      ResourceManager arg1_m1850c65d52b28a28,
      Executor arg2_m1850c65d52b28a28,
      Executor arg3_m1850c65d52b28a28
   ) {
      List<TextureManager.PendingReload> local5_1_m1850c65d52b28a28 = new ArrayList<>();
      this.byPath.forEach((arg3_mf7789b7300871a6c, arg4_mf7789b7300871a6c) -> {
         if (arg4_mf7789b7300871a6c instanceof ReloadableTexture local5_1_mf7789b7300871a6c) {
            local5_1_m1850c65d52b28a28.add(scheduleLoad(arg1_m1850c65d52b28a28, arg3_mf7789b7300871a6c, local5_1_mf7789b7300871a6c, arg2_m1850c65d52b28a28));
         }
      });
      return CompletableFuture.allOf(local5_1_m1850c65d52b28a28.stream().map(TextureManager.PendingReload::newContents).toArray(CompletableFuture[]::new))
         .thenCompose(arg0_m1850c65d52b28a28::wait)
         .thenAcceptAsync(arg1_me3964320503b04c1 -> {
            AddRealmPopupScreen.updateCarouselImages(this.resourceManager);

            for (TextureManager.PendingReload local4_2_me3964320503b04c1 : local5_1_m1850c65d52b28a28) {
               local4_2_me3964320503b04c1.texture.apply(local4_2_me3964320503b04c1.newContents.join());
            }
         }, arg3_m1850c65d52b28a28);
   }

   @Override
   public void close() {
      this.byPath.forEach(this::safeClose);
      this.byPath.clear();
      this.tickableTextures.clear();
   }

   public void dumpAllSheets(Path arg0_m8ded5739dee6720b) {
      if (!RenderSystem.isOnRenderThread()) {
         RenderSystem.recordRenderCall(() -> this._dumpAllSheets(arg0_m8ded5739dee6720b));
      } else {
         this._dumpAllSheets(arg0_m8ded5739dee6720b);
      }
   }

   private void _dumpAllSheets(Path arg0_m5d90232c69c2c101) {
      try {
         Files.createDirectories(arg0_m5d90232c69c2c101);
      } catch (IOException local2_3_m5d90232c69c2c101) {
         LOGGER.error("Failed to create directory {}", arg0_m5d90232c69c2c101, local2_3_m5d90232c69c2c101);
         return;
      }

      this.byPath.forEach((arg1_m18f9d161f2a10111, arg2_m18f9d161f2a10111) -> {
         if (arg2_m18f9d161f2a10111 instanceof Dumpable local3_1_m18f9d161f2a10111) {
            try {
               local3_1_m18f9d161f2a10111.dumpContents(arg1_m18f9d161f2a10111, arg0_m5d90232c69c2c101);
            } catch (IOException local4_4_m18f9d161f2a10111) {
               LOGGER.error("Failed to dump texture {}", arg1_m18f9d161f2a10111, local4_4_m18f9d161f2a10111);
            }
         }
      });
   }

   public void release(ResourceLocation arg0_mb600ca47a2ae38dc) {
      AbstractTexture local2_1_mb600ca47a2ae38dc = this.byPath.remove(arg0_mb600ca47a2ae38dc);
      if (local2_1_mb600ca47a2ae38dc != null) {
         this.safeClose(arg0_mb600ca47a2ae38dc, local2_1_mb600ca47a2ae38dc);
      }
   }

   private static TextureContents loadContents(
      ResourceManager arg0_m47d71a12f4b40687, ResourceLocation arg1_m47d71a12f4b40687, ReloadableTexture arg2_m47d71a12f4b40687
   ) throws IOException {
      try {
         return arg2_m47d71a12f4b40687.loadContents(arg0_m47d71a12f4b40687);
      } catch (FileNotFoundException local3_3_m47d71a12f4b40687) {
         if (arg1_m47d71a12f4b40687 != INTENTIONAL_MISSING_TEXTURE) {
            LOGGER.warn("Missing resource {} referenced from {}", arg2_m47d71a12f4b40687.resourceId(), arg1_m47d71a12f4b40687);
         }

         return TextureContents.createMissing();
      }
   }

   public void registerAndLoad(ResourceLocation arg0_mab4947df08175e88, ReloadableTexture arg1_mab4947df08175e88) {
      try {
         arg1_mab4947df08175e88.apply(this.loadContentsSafe(arg0_mab4947df08175e88, arg1_mab4947df08175e88));
      } catch (Throwable local3_3_mab4947df08175e88) {
         CrashReport local4_4_mab4947df08175e88 = CrashReport.forThrowable(local3_3_mab4947df08175e88, "Uploading texture");
         CrashReportCategory local5_5_mab4947df08175e88 = local4_4_mab4947df08175e88.addCategory("Uploaded texture");
         local5_5_mab4947df08175e88.setDetail("Resource location", arg1_mab4947df08175e88.resourceId());
         local5_5_mab4947df08175e88.setDetail("Texture id", arg0_mab4947df08175e88);
         throw new ReportedException(local4_4_mab4947df08175e88);
      }

      this.register(arg0_mab4947df08175e88, arg1_mab4947df08175e88);
   }

   @OnlyIn(Dist.CLIENT)
   record PendingReload(ReloadableTexture texture, CompletableFuture<TextureContents> newContents) {
   }
}
