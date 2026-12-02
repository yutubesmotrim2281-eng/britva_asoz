package net.minecraft.client.renderer.texture;

import com.mojang.logging.LogUtils;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.Function;
import java.util.stream.Collectors;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.Util;
import net.minecraft.client.renderer.texture.atlas.SpriteResourceLoader;
import net.minecraft.client.renderer.texture.atlas.SpriteSourceList;
import net.minecraft.client.resources.metadata.animation.AnimationMetadataSection;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.metadata.MetadataSectionType;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;

@OnlyIn(Dist.CLIENT)
public class SpriteLoader {
   public static final Set<MetadataSectionType<?>> DEFAULT_METADATA_SECTIONS = Set.of(AnimationMetadataSection.TYPE);
   private static final Logger LOGGER = LogUtils.getLogger();
   private final ResourceLocation location;
   private final int maxSupportedTextureSize;
   private final int minWidth;
   private final int minHeight;

   public SpriteLoader.Preparations stitch(List<SpriteContents> arg0_m17c85ecf2985c0ea, int arg1_m17c85ecf2985c0ea, Executor arg2_m17c85ecf2985c0ea) {
      int local4_1_m17c85ecf2985c0ea = this.maxSupportedTextureSize;
      Stitcher<SpriteContents> local5_2_m17c85ecf2985c0ea = new Stitcher<>(local4_1_m17c85ecf2985c0ea, local4_1_m17c85ecf2985c0ea, arg1_m17c85ecf2985c0ea);
      int local6_3_m17c85ecf2985c0ea = Integer.MAX_VALUE;
      int local7_4_m17c85ecf2985c0ea = 1 << arg1_m17c85ecf2985c0ea;

      for (SpriteContents local9_6_m17c85ecf2985c0ea : arg0_m17c85ecf2985c0ea) {
         local6_3_m17c85ecf2985c0ea = Math.min(local6_3_m17c85ecf2985c0ea, Math.min(local9_6_m17c85ecf2985c0ea.width(), local9_6_m17c85ecf2985c0ea.height()));
         int local10_7_m17c85ecf2985c0ea = Math.min(
            Integer.lowestOneBit(local9_6_m17c85ecf2985c0ea.width()), Integer.lowestOneBit(local9_6_m17c85ecf2985c0ea.height())
         );
         if (local10_7_m17c85ecf2985c0ea < local7_4_m17c85ecf2985c0ea) {
            LOGGER.warn(
               "Texture {} with size {}x{} limits mip level from {} to {}",
               local9_6_m17c85ecf2985c0ea.name(),
               local9_6_m17c85ecf2985c0ea.width(),
               local9_6_m17c85ecf2985c0ea.height(),
               Mth.log2(local7_4_m17c85ecf2985c0ea),
               Mth.log2(local10_7_m17c85ecf2985c0ea)
            );
            local7_4_m17c85ecf2985c0ea = local10_7_m17c85ecf2985c0ea;
         }

         local5_2_m17c85ecf2985c0ea.registerSprite(local9_6_m17c85ecf2985c0ea);
      }

      int local8_11_m17c85ecf2985c0ea = Math.min(local6_3_m17c85ecf2985c0ea, local7_4_m17c85ecf2985c0ea);
      int local9_12_m17c85ecf2985c0ea = Mth.log2(local8_11_m17c85ecf2985c0ea);
      int local10_13_m17c85ecf2985c0ea;
      if (local9_12_m17c85ecf2985c0ea < arg1_m17c85ecf2985c0ea) {
         LOGGER.warn(
            "{}: dropping miplevel from {} to {}, because of minimum power of two: {}",
            this.location,
            arg1_m17c85ecf2985c0ea,
            local9_12_m17c85ecf2985c0ea,
            local8_11_m17c85ecf2985c0ea
         );
         local10_13_m17c85ecf2985c0ea = local9_12_m17c85ecf2985c0ea;
      } else {
         local10_13_m17c85ecf2985c0ea = arg1_m17c85ecf2985c0ea;
      }

      try {
         local5_2_m17c85ecf2985c0ea.stitch();
      } catch (StitcherException local11_18_m17c85ecf2985c0ea) {
         CrashReport local12_19_m17c85ecf2985c0ea = CrashReport.forThrowable(local11_18_m17c85ecf2985c0ea, "Stitching");
         CrashReportCategory local13_20_m17c85ecf2985c0ea = local12_19_m17c85ecf2985c0ea.addCategory("Stitcher");
         local13_20_m17c85ecf2985c0ea.setDetail(
            "Sprites",
            local11_18_m17c85ecf2985c0ea.getAllSprites()
               .stream()
               .map(
                  arg0_mbc6cba3b0681fcf5 -> String.format(
                     Locale.ROOT, "%s[%dx%d]", arg0_mbc6cba3b0681fcf5.name(), arg0_mbc6cba3b0681fcf5.width(), arg0_mbc6cba3b0681fcf5.height()
                  )
               )
               .collect(Collectors.joining(","))
         );
         local13_20_m17c85ecf2985c0ea.setDetail("Max Texture Size", local4_1_m17c85ecf2985c0ea);
         throw new ReportedException(local12_19_m17c85ecf2985c0ea);
      }

      int local11_22_m17c85ecf2985c0ea = Math.max(local5_2_m17c85ecf2985c0ea.getWidth(), this.minWidth);
      int local12_23_m17c85ecf2985c0ea = Math.max(local5_2_m17c85ecf2985c0ea.getHeight(), this.minHeight);
      Map<ResourceLocation, TextureAtlasSprite> local13_24_m17c85ecf2985c0ea = this.getStitchedSprites(
         local5_2_m17c85ecf2985c0ea, local11_22_m17c85ecf2985c0ea, local12_23_m17c85ecf2985c0ea
      );
      TextureAtlasSprite local14_25_m17c85ecf2985c0ea = local13_24_m17c85ecf2985c0ea.get(MissingTextureAtlasSprite.getLocation());
      CompletableFuture<Void> local15_26_m17c85ecf2985c0ea;
      if (local10_13_m17c85ecf2985c0ea > 0) {
         local15_26_m17c85ecf2985c0ea = CompletableFuture.runAsync(
            () -> local13_24_m17c85ecf2985c0ea.values()
               .forEach(arg1_m40f3bc0e553e5fac -> arg1_m40f3bc0e553e5fac.contents().increaseMipLevel(local10_13_m17c85ecf2985c0ea)),
            arg2_m17c85ecf2985c0ea
         );
      } else {
         local15_26_m17c85ecf2985c0ea = CompletableFuture.completedFuture(null);
      }

      return new SpriteLoader.Preparations(
         local11_22_m17c85ecf2985c0ea,
         local12_23_m17c85ecf2985c0ea,
         local10_13_m17c85ecf2985c0ea,
         local14_25_m17c85ecf2985c0ea,
         local13_24_m17c85ecf2985c0ea,
         local15_26_m17c85ecf2985c0ea
      );
   }

   public static CompletableFuture<List<SpriteContents>> runSpriteSuppliers(
      SpriteResourceLoader arg0_m66301272024d68e2, List<Function<SpriteResourceLoader, SpriteContents>> arg1_m66301272024d68e2, Executor arg2_m66301272024d68e2
   ) {
      List<CompletableFuture<SpriteContents>> local3_1_m66301272024d68e2 = arg1_m66301272024d68e2.stream()
         .map(
            arg2_m837d9a454728b80b -> CompletableFuture.supplyAsync(
               () -> (SpriteContents)arg2_m837d9a454728b80b.apply(arg0_m66301272024d68e2), arg2_m66301272024d68e2
            )
         )
         .toList();
      return Util.sequence(local3_1_m66301272024d68e2).thenApply(arg0_m65e61c61859af87b -> arg0_m65e61c61859af87b.stream().filter(Objects::nonNull).toList());
   }

   public CompletableFuture<SpriteLoader.Preparations> loadAndStitch(
      ResourceManager arg0_m1e5951dcbebfaf5d, ResourceLocation arg1_m1e5951dcbebfaf5d, int arg2_m1e5951dcbebfaf5d, Executor arg3_m1e5951dcbebfaf5d
   ) {
      return this.loadAndStitch(arg0_m1e5951dcbebfaf5d, arg1_m1e5951dcbebfaf5d, arg2_m1e5951dcbebfaf5d, arg3_m1e5951dcbebfaf5d, DEFAULT_METADATA_SECTIONS);
   }

   private Map<ResourceLocation, TextureAtlasSprite> getStitchedSprites(
      Stitcher<SpriteContents> arg0_me89912b17873ad7d, int arg1_me89912b17873ad7d, int arg2_me89912b17873ad7d
   ) {
      Map<ResourceLocation, TextureAtlasSprite> local4_1_me89912b17873ad7d = new HashMap<>();
      arg0_me89912b17873ad7d.gatherSprites(
         (arg3_mea7c927aff5301af, arg4_mea7c927aff5301af, arg5_mea7c927aff5301af) -> local4_1_me89912b17873ad7d.put(
            arg3_mea7c927aff5301af.name(),
            new TextureAtlasSprite(
               this.location, arg3_mea7c927aff5301af, arg1_me89912b17873ad7d, arg2_me89912b17873ad7d, arg4_mea7c927aff5301af, arg5_mea7c927aff5301af
            )
         )
      );
      return local4_1_me89912b17873ad7d;
   }

   public CompletableFuture<SpriteLoader.Preparations> loadAndStitch(
      ResourceManager arg0_ma008bd55ec9e8256,
      ResourceLocation arg1_ma008bd55ec9e8256,
      int arg2_ma008bd55ec9e8256,
      Executor arg3_ma008bd55ec9e8256,
      Collection<MetadataSectionType<?>> arg4_ma008bd55ec9e8256
   ) {
      SpriteResourceLoader local6_1_ma008bd55ec9e8256 = SpriteResourceLoader.create(arg4_ma008bd55ec9e8256);
      return CompletableFuture.<List<Function<SpriteResourceLoader, SpriteContents>>>supplyAsync(
            () -> SpriteSourceList.load(arg0_ma008bd55ec9e8256, arg1_ma008bd55ec9e8256).list(arg0_ma008bd55ec9e8256), arg3_ma008bd55ec9e8256
         )
         .thenCompose(
            arg2_m95fe1cb38ee7ca03 -> runSpriteSuppliers(
               local6_1_ma008bd55ec9e8256, (List<Function<SpriteResourceLoader, SpriteContents>>)arg2_m95fe1cb38ee7ca03, arg3_ma008bd55ec9e8256
            )
         )
         .thenApply(arg2_md0df57dfc3edf034 -> this.stitch((List<SpriteContents>)arg2_md0df57dfc3edf034, arg2_ma008bd55ec9e8256, arg3_ma008bd55ec9e8256));
   }

   public static SpriteLoader create(TextureAtlas arg0_md450316102573149) {
      return new SpriteLoader(
         arg0_md450316102573149.location(),
         arg0_md450316102573149.maxSupportedTextureSize(),
         arg0_md450316102573149.getWidth(),
         arg0_md450316102573149.getHeight()
      );
   }

   public SpriteLoader(ResourceLocation arg0_m32c154a74560a3f4, int arg1_m32c154a74560a3f4, int arg2_m32c154a74560a3f4, int arg3_m32c154a74560a3f4) {
      this.location = arg0_m32c154a74560a3f4;
      this.maxSupportedTextureSize = arg1_m32c154a74560a3f4;
      this.minWidth = arg2_m32c154a74560a3f4;
      this.minHeight = arg3_m32c154a74560a3f4;
   }

   @OnlyIn(Dist.CLIENT)
   public record Preparations(
      int width,
      int height,
      int mipLevel,
      TextureAtlasSprite missing,
      Map<ResourceLocation, TextureAtlasSprite> regions,
      CompletableFuture<Void> readyForUpload
   ) {
      public CompletableFuture<SpriteLoader.Preparations> waitForUpload() {
         return this.readyForUpload.thenApply(arg0_mf3d9d2814a1f4e26 -> this);
      }
   }
}
