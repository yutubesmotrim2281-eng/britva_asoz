package net.minecraft.client.renderer.texture;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.stream.IntStream;
import javax.annotation.Nullable;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.client.resources.metadata.animation.AnimationFrame;
import net.minecraft.client.resources.metadata.animation.AnimationMetadataSection;
import net.minecraft.client.resources.metadata.animation.FrameSize;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceMetadata;
import net.minecraft.util.ARGB;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;

@OnlyIn(Dist.CLIENT)
public class SpriteContents implements Stitcher.Entry, AutoCloseable {
   private static final Logger LOGGER = LogUtils.getLogger();
   private final ResourceLocation name;
   final int width;
   final int height;
   private final NativeImage originalImage;
   NativeImage[] byMipLevel;
   @Nullable
   private final SpriteContents.AnimatedTexture animatedTexture;
   private final ResourceMetadata metadata;

   public ResourceMetadata metadata() {
      return this.metadata;
   }

   public SpriteContents(
      ResourceLocation arg0_m2c38a3f847475cc8, FrameSize arg1_m2c38a3f847475cc8, NativeImage arg2_m2c38a3f847475cc8, ResourceMetadata arg3_m2c38a3f847475cc8
   ) {
      this.name = arg0_m2c38a3f847475cc8;
      this.width = arg1_m2c38a3f847475cc8.width();
      this.height = arg1_m2c38a3f847475cc8.height();
      this.metadata = arg3_m2c38a3f847475cc8;
      this.animatedTexture = arg3_m2c38a3f847475cc8.getSection(AnimationMetadataSection.TYPE)
         .map(
            arg2_m91a0273bea4a6977 -> this.createAnimatedTexture(
               arg1_m2c38a3f847475cc8, arg2_m2c38a3f847475cc8.getWidth(), arg2_m2c38a3f847475cc8.getHeight(), arg2_m91a0273bea4a6977
            )
         )
         .orElse(null);
      this.originalImage = arg2_m2c38a3f847475cc8;
      this.byMipLevel = new NativeImage[]{this.originalImage};
   }

   private int getFrameCount() {
      return this.animatedTexture != null ? this.animatedTexture.frames.size() : 1;
   }

   @Override
   public void close() {
      for (NativeImage local4_2_mf11d818c8f7fa3ef : this.byMipLevel) {
         local4_2_mf11d818c8f7fa3ef.close();
      }
   }

   @Override
   public int height() {
      return this.height;
   }

   @Nullable
   private SpriteContents.AnimatedTexture createAnimatedTexture(
      FrameSize arg0_m25595564aafb776c, int arg1_m25595564aafb776c, int arg2_m25595564aafb776c, AnimationMetadataSection arg3_m25595564aafb776c
   ) {
      int local5_1_m25595564aafb776c = arg1_m25595564aafb776c / arg0_m25595564aafb776c.width();
      int local6_2_m25595564aafb776c = arg2_m25595564aafb776c / arg0_m25595564aafb776c.height();
      int local7_3_m25595564aafb776c = local5_1_m25595564aafb776c * local6_2_m25595564aafb776c;
      int local8_4_m25595564aafb776c = arg3_m25595564aafb776c.defaultFrameTime();
      List<SpriteContents.FrameInfo> local9_5_m25595564aafb776c;
      if (arg3_m25595564aafb776c.frames().isEmpty()) {
         local9_5_m25595564aafb776c = new ArrayList<>(local7_3_m25595564aafb776c);

         for (int local10_6_m25595564aafb776c = 0; local10_6_m25595564aafb776c < local7_3_m25595564aafb776c; local10_6_m25595564aafb776c++) {
            local9_5_m25595564aafb776c.add(new SpriteContents.FrameInfo(local10_6_m25595564aafb776c, local8_4_m25595564aafb776c));
         }
      } else {
         List<AnimationFrame> local10_9_m25595564aafb776c = arg3_m25595564aafb776c.frames().get();
         local9_5_m25595564aafb776c = new ArrayList<>(local10_9_m25595564aafb776c.size());

         for (AnimationFrame local12_12_m25595564aafb776c : local10_9_m25595564aafb776c) {
            local9_5_m25595564aafb776c.add(
               new SpriteContents.FrameInfo(local12_12_m25595564aafb776c.index(), local12_12_m25595564aafb776c.timeOr(local8_4_m25595564aafb776c))
            );
         }

         int local11_15_m25595564aafb776c = 0;
         IntSet local12_16_m25595564aafb776c = new IntOpenHashSet();

         for (Iterator<SpriteContents.FrameInfo> local13_17_m25595564aafb776c = local9_5_m25595564aafb776c.iterator();
            local13_17_m25595564aafb776c.hasNext();
            local11_15_m25595564aafb776c++
         ) {
            SpriteContents.FrameInfo local14_18_m25595564aafb776c = local13_17_m25595564aafb776c.next();
            boolean local15_19_m25595564aafb776c = true;
            if (local14_18_m25595564aafb776c.time <= 0) {
               LOGGER.warn("Invalid frame duration on sprite {} frame {}: {}", this.name, local11_15_m25595564aafb776c, local14_18_m25595564aafb776c.time);
               local15_19_m25595564aafb776c = false;
            }

            if (local14_18_m25595564aafb776c.index < 0 || local14_18_m25595564aafb776c.index >= local7_3_m25595564aafb776c) {
               LOGGER.warn("Invalid frame index on sprite {} frame {}: {}", this.name, local11_15_m25595564aafb776c, local14_18_m25595564aafb776c.index);
               local15_19_m25595564aafb776c = false;
            }

            if (local15_19_m25595564aafb776c) {
               local12_16_m25595564aafb776c.add(local14_18_m25595564aafb776c.index);
            } else {
               local13_17_m25595564aafb776c.remove();
            }
         }

         int[] local13_26_m25595564aafb776c = IntStream.range(0, local7_3_m25595564aafb776c)
            .filter(arg1_me68d35e88be00fd2 -> !local12_16_m25595564aafb776c.contains(arg1_me68d35e88be00fd2))
            .toArray();
         if (local13_26_m25595564aafb776c.length > 0) {
            LOGGER.warn("Unused frames in sprite {}: {}", this.name, Arrays.toString(local13_26_m25595564aafb776c));
         }
      }

      return local9_5_m25595564aafb776c.size() <= 1
         ? null
         : new SpriteContents.AnimatedTexture(List.copyOf(local9_5_m25595564aafb776c), local5_1_m25595564aafb776c, arg3_m25595564aafb776c.interpolatedFrames());
   }

   public IntStream getUniqueFrames() {
      return this.animatedTexture != null ? this.animatedTexture.getUniqueFrames() : IntStream.of(1);
   }

   @Override
   public String toString() {
      return "SpriteContents{name=" + this.name + ", frameCount=" + this.getFrameCount() + ", height=" + this.height + ", width=" + this.width + "}";
   }

   @Override
   public int width() {
      return this.width;
   }

   @Nullable
   public SpriteTicker createTicker() {
      return this.animatedTexture != null ? this.animatedTexture.createTicker() : null;
   }

   public boolean britvaOpaque(float arg0_me610136b4e14977d, float arg1_me610136b4e14977d) {
      int local3_1_me610136b4e14977d = Math.max(0, Math.min(this.width - 1, (int)(arg0_me610136b4e14977d * this.width)));
      int local4_2_me610136b4e14977d = Math.max(0, Math.min(this.height - 1, (int)(arg1_me610136b4e14977d * this.height)));
      return ARGB.alpha(this.originalImage.getPixel(local3_1_me610136b4e14977d, local4_2_me610136b4e14977d)) > 8;
   }

   public void increaseMipLevel(int arg0_m62bd6423bc6398c5) {
      try {
         this.byMipLevel = MipmapGenerator.generateMipLevels(this.byMipLevel, arg0_m62bd6423bc6398c5);
      } catch (Throwable local2_3_m62bd6423bc6398c5) {
         CrashReport local3_4_m62bd6423bc6398c5 = CrashReport.forThrowable(local2_3_m62bd6423bc6398c5, "Generating mipmaps for frame");
         CrashReportCategory local4_5_m62bd6423bc6398c5 = local3_4_m62bd6423bc6398c5.addCategory("Sprite being mipmapped");
         local4_5_m62bd6423bc6398c5.setDetail("First frame", () -> {
            StringBuilder local1_1_m1f34684745c26483 = new StringBuilder();
            if (local1_1_m1f34684745c26483.length() > 0) {
               local1_1_m1f34684745c26483.append(", ");
            }

            local1_1_m1f34684745c26483.append(this.originalImage.getWidth()).append("x").append(this.originalImage.getHeight());
            return local1_1_m1f34684745c26483.toString();
         });
         CrashReportCategory local5_6_m62bd6423bc6398c5 = local3_4_m62bd6423bc6398c5.addCategory("Frame being iterated");
         local5_6_m62bd6423bc6398c5.setDetail("Sprite name", this.name);
         local5_6_m62bd6423bc6398c5.setDetail("Sprite size", () -> this.width + " x " + this.height);
         local5_6_m62bd6423bc6398c5.setDetail("Sprite frames", () -> this.getFrameCount() + " frames");
         local5_6_m62bd6423bc6398c5.setDetail("Mipmap levels", arg0_m62bd6423bc6398c5);
         throw new ReportedException(local3_4_m62bd6423bc6398c5);
      }
   }

   void upload(
      int arg0_m1e92df38869db7a7, int arg1_m1e92df38869db7a7, int arg2_m1e92df38869db7a7, int arg3_m1e92df38869db7a7, NativeImage[] arg4_m1e92df38869db7a7
   ) {
      for (int local6_1_m1e92df38869db7a7 = 0; local6_1_m1e92df38869db7a7 < this.byMipLevel.length; local6_1_m1e92df38869db7a7++) {
         arg4_m1e92df38869db7a7[local6_1_m1e92df38869db7a7]
            .upload(
               local6_1_m1e92df38869db7a7,
               arg0_m1e92df38869db7a7 >> local6_1_m1e92df38869db7a7,
               arg1_m1e92df38869db7a7 >> local6_1_m1e92df38869db7a7,
               arg2_m1e92df38869db7a7 >> local6_1_m1e92df38869db7a7,
               arg3_m1e92df38869db7a7 >> local6_1_m1e92df38869db7a7,
               this.width >> local6_1_m1e92df38869db7a7,
               this.height >> local6_1_m1e92df38869db7a7,
               false
            );
      }
   }

   public boolean isTransparent(int arg0_mb56d19bcfbb03957, int arg1_mb56d19bcfbb03957, int arg2_mb56d19bcfbb03957) {
      int local4_1_mb56d19bcfbb03957 = arg1_mb56d19bcfbb03957;
      int local5_2_mb56d19bcfbb03957 = arg2_mb56d19bcfbb03957;
      if (this.animatedTexture != null) {
         local4_1_mb56d19bcfbb03957 = arg1_mb56d19bcfbb03957 + this.animatedTexture.getFrameX(arg0_mb56d19bcfbb03957) * this.width;
         local5_2_mb56d19bcfbb03957 = arg2_mb56d19bcfbb03957 + this.animatedTexture.getFrameY(arg0_mb56d19bcfbb03957) * this.height;
      }

      return ARGB.alpha(this.originalImage.getPixel(local4_1_mb56d19bcfbb03957, local5_2_mb56d19bcfbb03957)) == 0;
   }

   @Override
   public ResourceLocation name() {
      return this.name;
   }

   public void uploadFirstFrame(int arg0_m7dca462856d93978, int arg1_m7dca462856d93978) {
      if (this.animatedTexture != null) {
         this.animatedTexture.uploadFirstFrame(arg0_m7dca462856d93978, arg1_m7dca462856d93978);
      } else {
         this.upload(arg0_m7dca462856d93978, arg1_m7dca462856d93978, 0, 0, this.byMipLevel);
      }
   }

   @OnlyIn(Dist.CLIENT)
   class AnimatedTexture {
      final List<SpriteContents.FrameInfo> frames;
      private final int frameRowSize;
      private final boolean interpolateFrames;

      int getFrameX(int arg0_md36501a807d0ef82) {
         return arg0_md36501a807d0ef82 % this.frameRowSize;
      }

      public SpriteTicker createTicker() {
         return SpriteContents.this.new Ticker(this, this.interpolateFrames ? SpriteContents.this.new InterpolationData() : null);
      }

      AnimatedTexture(List<SpriteContents.FrameInfo> arg1_m5951231ad74dea8c, int arg2_m5951231ad74dea8c, boolean arg3_m5951231ad74dea8c) {
         this.frames = arg1_m5951231ad74dea8c;
         this.frameRowSize = arg2_m5951231ad74dea8c;
         this.interpolateFrames = arg3_m5951231ad74dea8c;
      }

      void uploadFrame(int arg0_m8384a9e5e6b6278c, int arg1_m8384a9e5e6b6278c, int arg2_m8384a9e5e6b6278c) {
         int local4_1_m8384a9e5e6b6278c = this.getFrameX(arg2_m8384a9e5e6b6278c) * SpriteContents.this.width;
         int local5_2_m8384a9e5e6b6278c = this.getFrameY(arg2_m8384a9e5e6b6278c) * SpriteContents.this.height;
         SpriteContents.this.upload(
            arg0_m8384a9e5e6b6278c, arg1_m8384a9e5e6b6278c, local4_1_m8384a9e5e6b6278c, local5_2_m8384a9e5e6b6278c, SpriteContents.this.byMipLevel
         );
      }

      int getFrameY(int arg0_m2effb45b168d3d91) {
         return arg0_m2effb45b168d3d91 / this.frameRowSize;
      }

      public void uploadFirstFrame(int arg0_m63f73d2d08ef0b24, int arg1_m63f73d2d08ef0b24) {
         this.uploadFrame(arg0_m63f73d2d08ef0b24, arg1_m63f73d2d08ef0b24, this.frames.get(0).index);
      }

      public IntStream getUniqueFrames() {
         return this.frames.stream().mapToInt(arg0_m4bca1253d49fec18 -> arg0_m4bca1253d49fec18.index).distinct();
      }
   }

   @OnlyIn(Dist.CLIENT)
   record FrameInfo(int index, int time) {
   }

   @OnlyIn(Dist.CLIENT)
   final class InterpolationData implements AutoCloseable {
      private final NativeImage[] activeFrame = new NativeImage[SpriteContents.this.byMipLevel.length];

      private int getPixel(
         SpriteContents.AnimatedTexture arg0_mf2b2e4af01bc7c78,
         int arg1_mf2b2e4af01bc7c78,
         int arg2_mf2b2e4af01bc7c78,
         int arg3_mf2b2e4af01bc7c78,
         int arg4_mf2b2e4af01bc7c78
      ) {
         return SpriteContents.this.byMipLevel[arg2_mf2b2e4af01bc7c78]
            .getPixel(
               arg3_mf2b2e4af01bc7c78 + (arg0_mf2b2e4af01bc7c78.getFrameX(arg1_mf2b2e4af01bc7c78) * SpriteContents.this.width >> arg2_mf2b2e4af01bc7c78),
               arg4_mf2b2e4af01bc7c78 + (arg0_mf2b2e4af01bc7c78.getFrameY(arg1_mf2b2e4af01bc7c78) * SpriteContents.this.height >> arg2_mf2b2e4af01bc7c78)
            );
      }

      @Override
      public void close() {
         for (NativeImage local4_2_m7eddb0385072bdce : this.activeFrame) {
            local4_2_m7eddb0385072bdce.close();
         }
      }

      void uploadInterpolatedFrame(int arg0_m9afeb26bb870f9de, int arg1_m9afeb26bb870f9de, SpriteContents.Ticker arg2_m9afeb26bb870f9de) {
         SpriteContents.AnimatedTexture local4_1_m9afeb26bb870f9de = arg2_m9afeb26bb870f9de.animationInfo;
         List<SpriteContents.FrameInfo> local5_2_m9afeb26bb870f9de = local4_1_m9afeb26bb870f9de.frames;
         SpriteContents.FrameInfo local6_3_m9afeb26bb870f9de = local5_2_m9afeb26bb870f9de.get(arg2_m9afeb26bb870f9de.frame);
         float local7_4_m9afeb26bb870f9de = (float)arg2_m9afeb26bb870f9de.subFrame / local6_3_m9afeb26bb870f9de.time;
         int local8_5_m9afeb26bb870f9de = local6_3_m9afeb26bb870f9de.index;
         int local9_6_m9afeb26bb870f9de = local5_2_m9afeb26bb870f9de.get((arg2_m9afeb26bb870f9de.frame + 1) % local5_2_m9afeb26bb870f9de.size()).index;
         if (local8_5_m9afeb26bb870f9de != local9_6_m9afeb26bb870f9de) {
            for (int local10_7_m9afeb26bb870f9de = 0; local10_7_m9afeb26bb870f9de < this.activeFrame.length; local10_7_m9afeb26bb870f9de++) {
               int local11_8_m9afeb26bb870f9de = SpriteContents.this.width >> local10_7_m9afeb26bb870f9de;
               int local12_9_m9afeb26bb870f9de = SpriteContents.this.height >> local10_7_m9afeb26bb870f9de;

               for (int local13_10_m9afeb26bb870f9de = 0; local13_10_m9afeb26bb870f9de < local12_9_m9afeb26bb870f9de; local13_10_m9afeb26bb870f9de++) {
                  for (int local14_11_m9afeb26bb870f9de = 0; local14_11_m9afeb26bb870f9de < local11_8_m9afeb26bb870f9de; local14_11_m9afeb26bb870f9de++) {
                     int local15_12_m9afeb26bb870f9de = this.getPixel(
                        local4_1_m9afeb26bb870f9de,
                        local8_5_m9afeb26bb870f9de,
                        local10_7_m9afeb26bb870f9de,
                        local14_11_m9afeb26bb870f9de,
                        local13_10_m9afeb26bb870f9de
                     );
                     int local16_13_m9afeb26bb870f9de = this.getPixel(
                        local4_1_m9afeb26bb870f9de,
                        local9_6_m9afeb26bb870f9de,
                        local10_7_m9afeb26bb870f9de,
                        local14_11_m9afeb26bb870f9de,
                        local13_10_m9afeb26bb870f9de
                     );
                     this.activeFrame[local10_7_m9afeb26bb870f9de]
                        .setPixel(
                           local14_11_m9afeb26bb870f9de,
                           local13_10_m9afeb26bb870f9de,
                           ARGB.lerp(local7_4_m9afeb26bb870f9de, local15_12_m9afeb26bb870f9de, local16_13_m9afeb26bb870f9de)
                        );
                  }
               }
            }

            SpriteContents.this.upload(arg0_m9afeb26bb870f9de, arg1_m9afeb26bb870f9de, 0, 0, this.activeFrame);
         }
      }

      InterpolationData() {
         for (int local2_1_m6bb80c87751118f1 = 0; local2_1_m6bb80c87751118f1 < this.activeFrame.length; local2_1_m6bb80c87751118f1++) {
            int local3_2_m6bb80c87751118f1 = SpriteContents.this.width >> local2_1_m6bb80c87751118f1;
            int local4_3_m6bb80c87751118f1 = SpriteContents.this.height >> local2_1_m6bb80c87751118f1;
            this.activeFrame[local2_1_m6bb80c87751118f1] = new NativeImage(local3_2_m6bb80c87751118f1, local4_3_m6bb80c87751118f1, false);
         }
      }
   }

   @OnlyIn(Dist.CLIENT)
   class Ticker implements SpriteTicker {
      int frame;
      int subFrame;
      final SpriteContents.AnimatedTexture animationInfo;
      @Nullable
      private final SpriteContents.InterpolationData interpolationData;

      @Override
      public void close() {
         if (this.interpolationData != null) {
            this.interpolationData.close();
         }
      }

      @Override
      public void tickAndUpload(int arg0_m24afa5b3bd2223e4, int arg1_m24afa5b3bd2223e4) {
         this.subFrame++;
         SpriteContents.FrameInfo local3_1_m24afa5b3bd2223e4 = this.animationInfo.frames.get(this.frame);
         if (this.subFrame >= local3_1_m24afa5b3bd2223e4.time) {
            int local4_2_m24afa5b3bd2223e4 = local3_1_m24afa5b3bd2223e4.index;
            this.frame = (this.frame + 1) % this.animationInfo.frames.size();
            this.subFrame = 0;
            int local5_3_m24afa5b3bd2223e4 = this.animationInfo.frames.get(this.frame).index;
            if (local4_2_m24afa5b3bd2223e4 != local5_3_m24afa5b3bd2223e4) {
               this.animationInfo.uploadFrame(arg0_m24afa5b3bd2223e4, arg1_m24afa5b3bd2223e4, local5_3_m24afa5b3bd2223e4);
            }
         } else if (this.interpolationData != null) {
            this.interpolationData.uploadInterpolatedFrame(arg0_m24afa5b3bd2223e4, arg1_m24afa5b3bd2223e4, this);
         }
      }

      Ticker(SpriteContents.AnimatedTexture arg1_m8b9967b9b42dee37, @Nullable SpriteContents.InterpolationData arg2_m8b9967b9b42dee37) {
         this.animationInfo = arg1_m8b9967b9b42dee37;
         this.interpolationData = arg2_m8b9967b9b42dee37;
      }
   }
}
