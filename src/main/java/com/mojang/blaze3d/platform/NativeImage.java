package com.mojang.blaze3d.platform;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.jtracy.MemoryPool;
import com.mojang.jtracy.TracyClient;
import com.mojang.logging.LogUtils;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.nio.channels.WritableByteChannel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.EnumSet;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.function.IntUnaryOperator;
import javax.annotation.Nullable;
import net.minecraft.client.gui.font.providers.FreeTypeUtil;
import net.minecraft.util.ARGB;
import net.minecraft.util.PngInfo;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.apache.commons.io.IOUtils;
import org.lwjgl.stb.STBIWriteCallback;
import org.lwjgl.stb.STBImage;
import org.lwjgl.stb.STBImageResize;
import org.lwjgl.stb.STBImageWrite;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import org.lwjgl.util.freetype.FT_Bitmap;
import org.lwjgl.util.freetype.FT_Face;
import org.lwjgl.util.freetype.FT_GlyphSlot;
import org.lwjgl.util.freetype.FreeType;
import org.slf4j.Logger;

@OnlyIn(Dist.CLIENT)
public final class NativeImage implements AutoCloseable {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final MemoryPool MEMORY_POOL = TracyClient.createMemoryPool("NativeImage");
   private static final Set<StandardOpenOption> OPEN_OPTIONS = EnumSet.of(
      StandardOpenOption.WRITE, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING
   );
   private final NativeImage.Format format;
   private final int width;
   private final int height;
   private final boolean useStbFree;
   private long pixels;
   private final long size;

   public void untrack() {
      DebugMemoryUntracker.untrack(this.pixels);
   }

   public NativeImage(NativeImage.Format arg0_m4bccd2e13ea054ae, int arg1_m4bccd2e13ea054ae, int arg2_m4bccd2e13ea054ae, boolean arg3_m4bccd2e13ea054ae) {
      if (arg1_m4bccd2e13ea054ae > 0 && arg2_m4bccd2e13ea054ae > 0) {
         this.format = arg0_m4bccd2e13ea054ae;
         this.width = arg1_m4bccd2e13ea054ae;
         this.height = arg2_m4bccd2e13ea054ae;
         this.size = (long)arg1_m4bccd2e13ea054ae * arg2_m4bccd2e13ea054ae * arg0_m4bccd2e13ea054ae.components();
         this.useStbFree = false;
         if (arg3_m4bccd2e13ea054ae) {
            this.pixels = MemoryUtil.nmemCalloc(1L, this.size);
         } else {
            this.pixels = MemoryUtil.nmemAlloc(this.size);
         }

         MEMORY_POOL.malloc(this.pixels, (int)this.size);
         if (this.pixels == 0L) {
            throw new IllegalStateException(
               "Unable to allocate texture of size "
                  + arg1_m4bccd2e13ea054ae
                  + "x"
                  + arg2_m4bccd2e13ea054ae
                  + " ("
                  + arg0_m4bccd2e13ea054ae.components()
                  + " channels)"
            );
         }
      } else {
         throw new IllegalArgumentException("Invalid texture size: " + arg1_m4bccd2e13ea054ae + "x" + arg2_m4bccd2e13ea054ae);
      }
   }

   public int getPixel(int arg0_mbe6454c34bb31c0b, int arg1_mbe6454c34bb31c0b) {
      return ARGB.fromABGR(this.getPixelABGR(arg0_mbe6454c34bb31c0b, arg1_mbe6454c34bb31c0b));
   }

   public void resizeSubRectTo(
      int arg0_mbb7333b0a4ec0255, int arg1_mbb7333b0a4ec0255, int arg2_mbb7333b0a4ec0255, int arg3_mbb7333b0a4ec0255, NativeImage arg4_mbb7333b0a4ec0255
   ) {
      this.checkAllocated();
      if (arg4_mbb7333b0a4ec0255.format() != this.format) {
         throw new UnsupportedOperationException("resizeSubRectTo only works for images of the same format.");
      }

      int local6_2_mbb7333b0a4ec0255 = this.format.components();
      STBImageResize.nstbir_resize_uint8(
         this.pixels + (arg0_mbb7333b0a4ec0255 + arg1_mbb7333b0a4ec0255 * this.getWidth()) * local6_2_mbb7333b0a4ec0255,
         arg2_mbb7333b0a4ec0255,
         arg3_mbb7333b0a4ec0255,
         this.getWidth() * local6_2_mbb7333b0a4ec0255,
         arg4_mbb7333b0a4ec0255.pixels,
         arg4_mbb7333b0a4ec0255.getWidth(),
         arg4_mbb7333b0a4ec0255.getHeight(),
         0,
         local6_2_mbb7333b0a4ec0255
      );
   }

   public void drawPixels() {
      RenderSystem.assertOnRenderThread();
      this.format.setUnpackPixelStoreState();
      GlStateManager._glDrawPixels(this.width, this.height, this.format.glFormat(), 5121, this.pixels);
   }

   public NativeImage(int arg0_mabe794ba822cf3a2, int arg1_mabe794ba822cf3a2, boolean arg2_mabe794ba822cf3a2) {
      this(NativeImage.Format.RGBA, arg0_mabe794ba822cf3a2, arg1_mabe794ba822cf3a2, arg2_mabe794ba822cf3a2);
   }

   private NativeImage(
      NativeImage.Format arg0_m5153a6dbddddceaf,
      int arg1_m5153a6dbddddceaf,
      int arg2_m5153a6dbddddceaf,
      boolean arg3_m5153a6dbddddceaf,
      long arg4_m5153a6dbddddceaf
   ) {
      if (arg1_m5153a6dbddddceaf > 0 && arg2_m5153a6dbddddceaf > 0) {
         this.format = arg0_m5153a6dbddddceaf;
         this.width = arg1_m5153a6dbddddceaf;
         this.height = arg2_m5153a6dbddddceaf;
         this.useStbFree = arg3_m5153a6dbddddceaf;
         this.pixels = arg4_m5153a6dbddddceaf;
         this.size = (long)arg1_m5153a6dbddddceaf * arg2_m5153a6dbddddceaf * arg0_m5153a6dbddddceaf.components();
      } else {
         throw new IllegalArgumentException("Invalid texture size: " + arg1_m5153a6dbddddceaf + "x" + arg2_m5153a6dbddddceaf);
      }
   }

   public int getWidth() {
      return this.width;
   }

   public static NativeImage read(@Nullable NativeImage.Format arg0_m4072ef23a5d82e7a, ByteBuffer arg1_m4072ef23a5d82e7a) throws IOException {
      if (arg0_m4072ef23a5d82e7a != null && !arg0_m4072ef23a5d82e7a.supportedByStb()) {
         throw new UnsupportedOperationException("Don't know how to read format " + arg0_m4072ef23a5d82e7a);
      }

      if (MemoryUtil.memAddress(arg1_m4072ef23a5d82e7a) == 0L) {
         throw new IllegalArgumentException("Invalid buffer");
      }

      PngInfo.validateHeader(arg1_m4072ef23a5d82e7a);

      try (MemoryStack local3_3_m4072ef23a5d82e7a = MemoryStack.stackPush()) {
         IntBuffer local4_4_m4072ef23a5d82e7a = local3_3_m4072ef23a5d82e7a.mallocInt(1);
         IntBuffer local5_5_m4072ef23a5d82e7a = local3_3_m4072ef23a5d82e7a.mallocInt(1);
         IntBuffer local6_6_m4072ef23a5d82e7a = local3_3_m4072ef23a5d82e7a.mallocInt(1);
         ByteBuffer local7_9_m4072ef23a5d82e7a = STBImage.stbi_load_from_memory(
            arg1_m4072ef23a5d82e7a,
            local4_4_m4072ef23a5d82e7a,
            local5_5_m4072ef23a5d82e7a,
            local6_6_m4072ef23a5d82e7a,
            arg0_m4072ef23a5d82e7a == null ? 0 : arg0_m4072ef23a5d82e7a.components
         );
         if (local7_9_m4072ef23a5d82e7a == null) {
            throw new IOException("Could not load image: " + STBImage.stbi_failure_reason());
         }

         long local8_11_m4072ef23a5d82e7a = MemoryUtil.memAddress(local7_9_m4072ef23a5d82e7a);
         MEMORY_POOL.malloc(local8_11_m4072ef23a5d82e7a, local7_9_m4072ef23a5d82e7a.limit());
         return new NativeImage(
            arg0_m4072ef23a5d82e7a == null ? NativeImage.Format.getStbFormat(local6_6_m4072ef23a5d82e7a.get(0)) : arg0_m4072ef23a5d82e7a,
            local4_4_m4072ef23a5d82e7a.get(0),
            local5_5_m4072ef23a5d82e7a.get(0),
            true,
            local8_11_m4072ef23a5d82e7a
         );
      }
   }

   public void upload(
      int arg0_mdf7c84d842d25bf6,
      int arg1_mdf7c84d842d25bf6,
      int arg2_mdf7c84d842d25bf6,
      int arg3_mdf7c84d842d25bf6,
      int arg4_mdf7c84d842d25bf6,
      int arg5_mdf7c84d842d25bf6,
      int arg6_mdf7c84d842d25bf6,
      boolean arg7_mdf7c84d842d25bf6
   ) {
      if (!RenderSystem.isOnRenderThreadOrInit()) {
         RenderSystem.recordRenderCall(
            () -> this._upload(
               arg0_mdf7c84d842d25bf6,
               arg1_mdf7c84d842d25bf6,
               arg2_mdf7c84d842d25bf6,
               arg3_mdf7c84d842d25bf6,
               arg4_mdf7c84d842d25bf6,
               arg5_mdf7c84d842d25bf6,
               arg6_mdf7c84d842d25bf6,
               arg7_mdf7c84d842d25bf6
            )
         );
      } else {
         this._upload(
            arg0_mdf7c84d842d25bf6,
            arg1_mdf7c84d842d25bf6,
            arg2_mdf7c84d842d25bf6,
            arg3_mdf7c84d842d25bf6,
            arg4_mdf7c84d842d25bf6,
            arg5_mdf7c84d842d25bf6,
            arg6_mdf7c84d842d25bf6,
            arg7_mdf7c84d842d25bf6
         );
      }
   }

   public static NativeImage read(InputStream arg0_m34286dedc0a29b11) throws IOException {
      return read(NativeImage.Format.RGBA, arg0_m34286dedc0a29b11);
   }

   public static NativeImage read(ByteBuffer arg0_m6bbc12310589179a) throws IOException {
      return read(NativeImage.Format.RGBA, arg0_m6bbc12310589179a);
   }

   @Override
   public String toString() {
      return "NativeImage[" + this.format + " " + this.width + "x" + this.height + "@" + this.pixels + (this.useStbFree ? "S" : "N") + "]";
   }

   public static NativeImage read(byte[] arg0_m0fc23086c7b7c6f5) throws IOException {
      MemoryStack local1_1_m0fc23086c7b7c6f5 = MemoryStack.stackGet();
      int local2_2_m0fc23086c7b7c6f5 = local1_1_m0fc23086c7b7c6f5.getPointer();
      if (local2_2_m0fc23086c7b7c6f5 < arg0_m0fc23086c7b7c6f5.length) {
         ByteBuffer local3_3_m0fc23086c7b7c6f5 = MemoryUtil.memAlloc(arg0_m0fc23086c7b7c6f5.length);

         NativeImage local4_4_m0fc23086c7b7c6f5;
         try {
            local4_4_m0fc23086c7b7c6f5 = putAndRead(local3_3_m0fc23086c7b7c6f5, arg0_m0fc23086c7b7c6f5);
         } finally {
            MemoryUtil.memFree(local3_3_m0fc23086c7b7c6f5);
         }

         return local4_4_m0fc23086c7b7c6f5;
      } else {
         try (MemoryStack local4_9_m0fc23086c7b7c6f5 = MemoryStack.stackPush()) {
            ByteBuffer local5_10_m0fc23086c7b7c6f5 = local4_9_m0fc23086c7b7c6f5.malloc(arg0_m0fc23086c7b7c6f5.length);
            return putAndRead(local5_10_m0fc23086c7b7c6f5, arg0_m0fc23086c7b7c6f5);
         }
      }
   }

   public void copyFrom(NativeImage arg0_m04c2223ac42dce4a) {
      if (arg0_m04c2223ac42dce4a.format() != this.format) {
         throw new UnsupportedOperationException("Image formats don't match.");
      }

      int local2_2_m04c2223ac42dce4a = this.format.components();
      this.checkAllocated();
      arg0_m04c2223ac42dce4a.checkAllocated();
      if (this.width == arg0_m04c2223ac42dce4a.width) {
         MemoryUtil.memCopy(arg0_m04c2223ac42dce4a.pixels, this.pixels, Math.min(this.size, arg0_m04c2223ac42dce4a.size));
      } else {
         int local3_4_m04c2223ac42dce4a = Math.min(this.getWidth(), arg0_m04c2223ac42dce4a.getWidth());
         int local4_5_m04c2223ac42dce4a = Math.min(this.getHeight(), arg0_m04c2223ac42dce4a.getHeight());

         for (int local5_6_m04c2223ac42dce4a = 0; local5_6_m04c2223ac42dce4a < local4_5_m04c2223ac42dce4a; local5_6_m04c2223ac42dce4a++) {
            int local6_7_m04c2223ac42dce4a = local5_6_m04c2223ac42dce4a * arg0_m04c2223ac42dce4a.getWidth() * local2_2_m04c2223ac42dce4a;
            int local7_8_m04c2223ac42dce4a = local5_6_m04c2223ac42dce4a * this.getWidth() * local2_2_m04c2223ac42dce4a;
            MemoryUtil.memCopy(arg0_m04c2223ac42dce4a.pixels + local6_7_m04c2223ac42dce4a, this.pixels + local7_8_m04c2223ac42dce4a, local3_4_m04c2223ac42dce4a);
         }
      }
   }

   public void downloadDepthBuffer(float arg0_m6501ba253b3f7ac8) {
      RenderSystem.assertOnRenderThread();
      if (this.format.components() != 1) {
         throw new IllegalStateException("Depth buffer must be stored in NativeImage with 1 component.");
      }

      this.checkAllocated();
      this.format.setPackPixelStoreState();
      GlStateManager._readPixels(0, 0, this.width, this.height, 6402, 5121, this.pixels);
   }

   public NativeImage.Format format() {
      return this.format;
   }

   public void upload(int arg0_m79d24c573e0608e1, int arg1_m79d24c573e0608e1, int arg2_m79d24c573e0608e1, boolean arg3_m79d24c573e0608e1) {
      this.upload(arg0_m79d24c573e0608e1, arg1_m79d24c573e0608e1, arg2_m79d24c573e0608e1, 0, 0, this.width, this.height, arg3_m79d24c573e0608e1);
   }

   public void copyRect(
      int arg0_m112e3fd325c77722,
      int arg1_m112e3fd325c77722,
      int arg2_m112e3fd325c77722,
      int arg3_m112e3fd325c77722,
      int arg4_m112e3fd325c77722,
      int arg5_m112e3fd325c77722,
      boolean arg6_m112e3fd325c77722,
      boolean arg7_m112e3fd325c77722
   ) {
      this.copyRect(
         this,
         arg0_m112e3fd325c77722,
         arg1_m112e3fd325c77722,
         arg0_m112e3fd325c77722 + arg2_m112e3fd325c77722,
         arg1_m112e3fd325c77722 + arg3_m112e3fd325c77722,
         arg4_m112e3fd325c77722,
         arg5_m112e3fd325c77722,
         arg6_m112e3fd325c77722,
         arg7_m112e3fd325c77722
      );
   }

   public void flipY() {
      this.checkAllocated();
      int local1_1_mabc623f97a0be0ff = this.format.components();
      int local2_2_mabc623f97a0be0ff = this.getWidth() * local1_1_mabc623f97a0be0ff;
      long local3_3_mabc623f97a0be0ff = MemoryUtil.nmemAlloc(local2_2_mabc623f97a0be0ff);

      try {
         for (int local5_4_mabc623f97a0be0ff = 0; local5_4_mabc623f97a0be0ff < this.getHeight() / 2; local5_4_mabc623f97a0be0ff++) {
            int local6_5_mabc623f97a0be0ff = local5_4_mabc623f97a0be0ff * this.getWidth() * local1_1_mabc623f97a0be0ff;
            int local7_6_mabc623f97a0be0ff = (this.getHeight() - 1 - local5_4_mabc623f97a0be0ff) * this.getWidth() * local1_1_mabc623f97a0be0ff;
            MemoryUtil.memCopy(this.pixels + local6_5_mabc623f97a0be0ff, local3_3_mabc623f97a0be0ff, local2_2_mabc623f97a0be0ff);
            MemoryUtil.memCopy(this.pixels + local7_6_mabc623f97a0be0ff, this.pixels + local6_5_mabc623f97a0be0ff, local2_2_mabc623f97a0be0ff);
            MemoryUtil.memCopy(local3_3_mabc623f97a0be0ff, this.pixels + local7_6_mabc623f97a0be0ff, local2_2_mabc623f97a0be0ff);
         }
      } finally {
         MemoryUtil.nmemFree(local3_3_mabc623f97a0be0ff);
      }
   }

   public static NativeImage read(@Nullable NativeImage.Format arg0_mfe82459d1e810b00, InputStream arg1_mfe82459d1e810b00) throws IOException {
      ByteBuffer local2_1_mfe82459d1e810b00 = null;

      NativeImage local3_2_mfe82459d1e810b00;
      try {
         local2_1_mfe82459d1e810b00 = TextureUtil.readResource(arg1_mfe82459d1e810b00);
         local2_1_mfe82459d1e810b00.rewind();
         local3_2_mfe82459d1e810b00 = read(arg0_mfe82459d1e810b00, local2_1_mfe82459d1e810b00);
      } finally {
         MemoryUtil.memFree(local2_1_mfe82459d1e810b00);
         IOUtils.closeQuietly(arg1_mfe82459d1e810b00);
      }

      return local3_2_mfe82459d1e810b00;
   }

   public byte getLuminanceOrAlpha(int arg0_mb6f443429bf705c4, int arg1_mb6f443429bf705c4) {
      if (!this.format.hasLuminanceOrAlpha()) {
         throw new IllegalArgumentException(String.format(Locale.ROOT, "no luminance or alpha in %s", this.format));
      }

      if (this.isOutsideBounds(arg0_mb6f443429bf705c4, arg1_mb6f443429bf705c4)) {
         throw new IllegalArgumentException(
            String.format(Locale.ROOT, "(%s, %s) outside of image bounds (%s, %s)", arg0_mb6f443429bf705c4, arg1_mb6f443429bf705c4, this.width, this.height)
         );
      }

      int local3_3_mb6f443429bf705c4 = (arg0_mb6f443429bf705c4 + arg1_mb6f443429bf705c4 * this.width) * this.format.components()
         + this.format.luminanceOrAlphaOffset() / 8;
      return MemoryUtil.memGetByte(this.pixels + local3_3_mb6f443429bf705c4);
   }

   public int[] getPixelsABGR() {
      if (this.format != NativeImage.Format.RGBA) {
         throw new IllegalArgumentException(String.format(Locale.ROOT, "getPixels only works on RGBA images; have %s", this.format));
      }

      this.checkAllocated();
      int[] local1_2_ma3471eebee25e556 = new int[this.width * this.height];
      MemoryUtil.memIntBuffer(this.pixels, this.width * this.height).get(local1_2_ma3471eebee25e556);
      return local1_2_ma3471eebee25e556;
   }

   private int getPixelABGR(int arg0_m721fa6bd85348afe, int arg1_m721fa6bd85348afe) {
      if (this.format != NativeImage.Format.RGBA) {
         throw new IllegalArgumentException(String.format(Locale.ROOT, "getPixelRGBA only works on RGBA images; have %s", this.format));
      }

      if (this.isOutsideBounds(arg0_m721fa6bd85348afe, arg1_m721fa6bd85348afe)) {
         throw new IllegalArgumentException(
            String.format(Locale.ROOT, "(%s, %s) outside of image bounds (%s, %s)", arg0_m721fa6bd85348afe, arg1_m721fa6bd85348afe, this.width, this.height)
         );
      }

      this.checkAllocated();
      long local3_3_m721fa6bd85348afe = (arg0_m721fa6bd85348afe + (long)arg1_m721fa6bd85348afe * this.width) * 4L;
      return MemoryUtil.memGetInt(this.pixels + local3_3_m721fa6bd85348afe);
   }

   private void setPixelABGR(int arg0_me86d2c147623ea9a, int arg1_me86d2c147623ea9a, int arg2_me86d2c147623ea9a) {
      if (this.format != NativeImage.Format.RGBA) {
         throw new IllegalArgumentException(String.format(Locale.ROOT, "setPixelRGBA only works on RGBA images; have %s", this.format));
      }

      if (this.isOutsideBounds(arg0_me86d2c147623ea9a, arg1_me86d2c147623ea9a)) {
         throw new IllegalArgumentException(
            String.format(Locale.ROOT, "(%s, %s) outside of image bounds (%s, %s)", arg0_me86d2c147623ea9a, arg1_me86d2c147623ea9a, this.width, this.height)
         );
      }

      this.checkAllocated();
      long local4_3_me86d2c147623ea9a = (arg0_me86d2c147623ea9a + (long)arg1_me86d2c147623ea9a * this.width) * 4L;
      MemoryUtil.memPutInt(this.pixels + local4_3_me86d2c147623ea9a, arg2_me86d2c147623ea9a);
   }

   private boolean writeToChannel(WritableByteChannel arg0_m9e793aa7a2a2cdc9) throws IOException {
      NativeImage.WriteCallback local2_1_m9e793aa7a2a2cdc9 = new NativeImage.WriteCallback(arg0_m9e793aa7a2a2cdc9);

      boolean local3_6_m9e793aa7a2a2cdc9;
      try {
         int local4_2_m9e793aa7a2a2cdc9 = Math.min(this.getHeight(), Integer.MAX_VALUE / this.getWidth() / this.format.components());
         if (local4_2_m9e793aa7a2a2cdc9 < this.getHeight()) {
            LOGGER.warn("Dropping image height from {} to {} to fit the size into 32-bit signed int", this.getHeight(), local4_2_m9e793aa7a2a2cdc9);
         }

         if (STBImageWrite.nstbi_write_png_to_func(
               local2_1_m9e793aa7a2a2cdc9.address(), 0L, this.getWidth(), local4_2_m9e793aa7a2a2cdc9, this.format.components(), this.pixels, 0
            )
            != 0) {
            local2_1_m9e793aa7a2a2cdc9.throwIfException();
            return true;
         }

         local3_6_m9e793aa7a2a2cdc9 = false;
      } finally {
         local2_1_m9e793aa7a2a2cdc9.free();
      }

      return local3_6_m9e793aa7a2a2cdc9;
   }

   @Deprecated
   public int[] makePixelArray() {
      if (this.format != NativeImage.Format.RGBA) {
         throw new UnsupportedOperationException("can only call makePixelArray for RGBA images.");
      }

      this.checkAllocated();
      int[] local1_2_md068774fa6e11bb0 = new int[this.getWidth() * this.getHeight()];

      for (int local2_3_md068774fa6e11bb0 = 0; local2_3_md068774fa6e11bb0 < this.getHeight(); local2_3_md068774fa6e11bb0++) {
         for (int local3_4_md068774fa6e11bb0 = 0; local3_4_md068774fa6e11bb0 < this.getWidth(); local3_4_md068774fa6e11bb0++) {
            local1_2_md068774fa6e11bb0[local3_4_md068774fa6e11bb0 + local2_3_md068774fa6e11bb0 * this.getWidth()] = this.getPixel(
               local3_4_md068774fa6e11bb0, local2_3_md068774fa6e11bb0
            );
         }
      }

      return local1_2_md068774fa6e11bb0;
   }

   public boolean copyFromFont(FT_Face arg0_mdd53a58a90b12bd7, int arg1_mdd53a58a90b12bd7) {
      if (this.format.components() != 1) {
         throw new IllegalArgumentException("Can only write fonts into 1-component images.");
      } else if (FreeTypeUtil.checkError(FreeType.FT_Load_Glyph(arg0_mdd53a58a90b12bd7, arg1_mdd53a58a90b12bd7, 4), "Loading glyph")) {
         return false;
      } else {
         FT_GlyphSlot local3_3_mdd53a58a90b12bd7 = Objects.requireNonNull(arg0_mdd53a58a90b12bd7.glyph(), "Glyph not initialized");
         FT_Bitmap local4_4_mdd53a58a90b12bd7 = local3_3_mdd53a58a90b12bd7.bitmap();
         if (local4_4_mdd53a58a90b12bd7.pixel_mode() != 2) {
            throw new IllegalStateException("Rendered glyph was not 8-bit grayscale");
         } else if (local4_4_mdd53a58a90b12bd7.width() == this.getWidth() && local4_4_mdd53a58a90b12bd7.rows() == this.getHeight()) {
            int local5_6_mdd53a58a90b12bd7 = local4_4_mdd53a58a90b12bd7.width() * local4_4_mdd53a58a90b12bd7.rows();
            ByteBuffer local6_7_mdd53a58a90b12bd7 = Objects.requireNonNull(local4_4_mdd53a58a90b12bd7.buffer(local5_6_mdd53a58a90b12bd7), "Glyph has no bitmap");
            MemoryUtil.memCopy(MemoryUtil.memAddress(local6_7_mdd53a58a90b12bd7), this.pixels, local5_6_mdd53a58a90b12bd7);
            return true;
         } else {
            throw new IllegalArgumentException(
               String.format(
                  Locale.ROOT,
                  "Glyph bitmap of size %sx%s does not match image of size: %sx%s",
                  local4_4_mdd53a58a90b12bd7.width(),
                  local4_4_mdd53a58a90b12bd7.rows(),
                  this.getWidth(),
                  this.getHeight()
               )
            );
         }
      }
   }

   public void applyToAllPixels(IntUnaryOperator arg0_mc981c45d13410037) {
      if (this.format != NativeImage.Format.RGBA) {
         throw new IllegalArgumentException(String.format(Locale.ROOT, "function application only works on RGBA images; have %s", this.format));
      }

      this.checkAllocated();
      int local2_2_mc981c45d13410037 = this.width * this.height;
      IntBuffer local3_3_mc981c45d13410037 = MemoryUtil.memIntBuffer(this.pixels, local2_2_mc981c45d13410037);

      for (int local4_4_mc981c45d13410037 = 0; local4_4_mc981c45d13410037 < local2_2_mc981c45d13410037; local4_4_mc981c45d13410037++) {
         int local5_5_mc981c45d13410037 = ARGB.fromABGR(local3_3_mc981c45d13410037.get(local4_4_mc981c45d13410037));
         int local6_6_mc981c45d13410037 = arg0_mc981c45d13410037.applyAsInt(local5_5_mc981c45d13410037);
         local3_3_mc981c45d13410037.put(local4_4_mc981c45d13410037, ARGB.toABGR(local6_6_mc981c45d13410037));
      }
   }

   public void writeToFile(Path arg0_m1d7e824f1893bbca) throws IOException {
      if (!this.format.supportedByStb()) {
         throw new UnsupportedOperationException("Don't know how to write format " + this.format);
      }

      this.checkAllocated();

      try (WritableByteChannel local2_2_m1d7e824f1893bbca = Files.newByteChannel(arg0_m1d7e824f1893bbca, OPEN_OPTIONS)) {
         if (!this.writeToChannel(local2_2_m1d7e824f1893bbca)) {
            throw new IOException(
               "Could not write image to the PNG file \"" + arg0_m1d7e824f1893bbca.toAbsolutePath() + "\": " + STBImage.stbi_failure_reason()
            );
         }
      }
   }

   public int getHeight() {
      return this.height;
   }

   public void writeToFile(File arg0_me64cd4af993ad727) throws IOException {
      this.writeToFile(arg0_me64cd4af993ad727.toPath());
   }

   private void _upload(
      int arg0_m414fe479da6d7b05,
      int arg1_m414fe479da6d7b05,
      int arg2_m414fe479da6d7b05,
      int arg3_m414fe479da6d7b05,
      int arg4_m414fe479da6d7b05,
      int arg5_m414fe479da6d7b05,
      int arg6_m414fe479da6d7b05,
      boolean arg7_m414fe479da6d7b05
   ) {
      try {
         RenderSystem.assertOnRenderThreadOrInit();
         this.checkAllocated();
         if (arg5_m414fe479da6d7b05 == this.getWidth()) {
            GlStateManager._pixelStore(3314, 0);
         } else {
            GlStateManager._pixelStore(3314, this.getWidth());
         }

         GlStateManager._pixelStore(3316, arg3_m414fe479da6d7b05);
         GlStateManager._pixelStore(3315, arg4_m414fe479da6d7b05);
         this.format.setUnpackPixelStoreState();
         GlStateManager._texSubImage2D(
            3553,
            arg0_m414fe479da6d7b05,
            arg1_m414fe479da6d7b05,
            arg2_m414fe479da6d7b05,
            arg5_m414fe479da6d7b05,
            arg6_m414fe479da6d7b05,
            this.format.glFormat(),
            5121,
            this.pixels
         );
      } finally {
         if (arg7_m414fe479da6d7b05) {
            this.close();
         }
      }
   }

   public int[] getPixels() {
      int[] local1_1_mb6a19c371a29b921 = this.getPixelsABGR();

      for (int local2_2_mb6a19c371a29b921 = 0; local2_2_mb6a19c371a29b921 < local1_1_mb6a19c371a29b921.length; local2_2_mb6a19c371a29b921++) {
         local1_1_mb6a19c371a29b921[local2_2_mb6a19c371a29b921] = ARGB.fromABGR(local1_1_mb6a19c371a29b921[local2_2_mb6a19c371a29b921]);
      }

      return local1_1_mb6a19c371a29b921;
   }

   @Override
   public void close() {
      if (this.pixels != 0L) {
         if (this.useStbFree) {
            STBImage.nstbi_image_free(this.pixels);
         } else {
            MemoryUtil.nmemFree(this.pixels);
         }

         MEMORY_POOL.free(this.pixels);
      }

      this.pixels = 0L;
   }

   private void checkAllocated() {
      if (this.pixels == 0L) {
         throw new IllegalStateException("Image is not allocated.");
      }
   }

   private boolean isOutsideBounds(int arg0_mda6fe3aa47f99e2b, int arg1_mda6fe3aa47f99e2b) {
      return arg0_mda6fe3aa47f99e2b < 0 || arg0_mda6fe3aa47f99e2b >= this.width || arg1_mda6fe3aa47f99e2b < 0 || arg1_mda6fe3aa47f99e2b >= this.height;
   }

   public void fillRect(
      int arg0_me73f113e11171d75, int arg1_me73f113e11171d75, int arg2_me73f113e11171d75, int arg3_me73f113e11171d75, int arg4_me73f113e11171d75
   ) {
      for (int local6_1_me73f113e11171d75 = arg1_me73f113e11171d75;
         local6_1_me73f113e11171d75 < arg1_me73f113e11171d75 + arg3_me73f113e11171d75;
         local6_1_me73f113e11171d75++
      ) {
         for (int local7_2_me73f113e11171d75 = arg0_me73f113e11171d75;
            local7_2_me73f113e11171d75 < arg0_me73f113e11171d75 + arg2_me73f113e11171d75;
            local7_2_me73f113e11171d75++
         ) {
            this.setPixel(local7_2_me73f113e11171d75, local6_1_me73f113e11171d75, arg4_me73f113e11171d75);
         }
      }
   }

   public void downloadTexture(int arg0_m668c45a721d7e72e, boolean arg1_m668c45a721d7e72e) {
      RenderSystem.assertOnRenderThread();
      this.checkAllocated();
      this.format.setPackPixelStoreState();
      GlStateManager._getTexImage(3553, arg0_m668c45a721d7e72e, this.format.glFormat(), 5121, this.pixels);
      if (arg1_m668c45a721d7e72e && this.format.hasAlpha()) {
         for (int local3_1_m668c45a721d7e72e = 0; local3_1_m668c45a721d7e72e < this.getHeight(); local3_1_m668c45a721d7e72e++) {
            for (int local4_2_m668c45a721d7e72e = 0; local4_2_m668c45a721d7e72e < this.getWidth(); local4_2_m668c45a721d7e72e++) {
               this.setPixelABGR(
                  local4_2_m668c45a721d7e72e,
                  local3_1_m668c45a721d7e72e,
                  this.getPixelABGR(local4_2_m668c45a721d7e72e, local3_1_m668c45a721d7e72e) | 255 << this.format.alphaOffset()
               );
            }
         }
      }
   }

   public void copyRect(
      NativeImage arg0_m4f7691d8d80f24e1,
      int arg1_m4f7691d8d80f24e1,
      int arg2_m4f7691d8d80f24e1,
      int arg3_m4f7691d8d80f24e1,
      int arg4_m4f7691d8d80f24e1,
      int arg5_m4f7691d8d80f24e1,
      int arg6_m4f7691d8d80f24e1,
      boolean arg7_m4f7691d8d80f24e1,
      boolean arg8_m4f7691d8d80f24e1
   ) {
      for (int local10_1_m4f7691d8d80f24e1 = 0; local10_1_m4f7691d8d80f24e1 < arg6_m4f7691d8d80f24e1; local10_1_m4f7691d8d80f24e1++) {
         for (int local11_2_m4f7691d8d80f24e1 = 0; local11_2_m4f7691d8d80f24e1 < arg5_m4f7691d8d80f24e1; local11_2_m4f7691d8d80f24e1++) {
            int local12_5_m4f7691d8d80f24e1 = arg7_m4f7691d8d80f24e1 ? arg5_m4f7691d8d80f24e1 - 1 - local11_2_m4f7691d8d80f24e1 : local11_2_m4f7691d8d80f24e1;
            int local13_8_m4f7691d8d80f24e1 = arg8_m4f7691d8d80f24e1 ? arg6_m4f7691d8d80f24e1 - 1 - local10_1_m4f7691d8d80f24e1 : local10_1_m4f7691d8d80f24e1;
            int local14_9_m4f7691d8d80f24e1 = this.getPixelABGR(
               arg1_m4f7691d8d80f24e1 + local11_2_m4f7691d8d80f24e1, arg2_m4f7691d8d80f24e1 + local10_1_m4f7691d8d80f24e1
            );
            arg0_m4f7691d8d80f24e1.setPixelABGR(
               arg3_m4f7691d8d80f24e1 + local12_5_m4f7691d8d80f24e1, arg4_m4f7691d8d80f24e1 + local13_8_m4f7691d8d80f24e1, local14_9_m4f7691d8d80f24e1
            );
         }
      }
   }

   public NativeImage mappedCopy(IntUnaryOperator arg0_mfa8cdafdf96d8985) {
      if (this.format != NativeImage.Format.RGBA) {
         throw new IllegalArgumentException(String.format(Locale.ROOT, "function application only works on RGBA images; have %s", this.format));
      }

      this.checkAllocated();
      NativeImage local2_2_mfa8cdafdf96d8985 = new NativeImage(this.width, this.height, false);
      int local3_3_mfa8cdafdf96d8985 = this.width * this.height;
      IntBuffer local4_4_mfa8cdafdf96d8985 = MemoryUtil.memIntBuffer(this.pixels, local3_3_mfa8cdafdf96d8985);
      IntBuffer local5_5_mfa8cdafdf96d8985 = MemoryUtil.memIntBuffer(local2_2_mfa8cdafdf96d8985.pixels, local3_3_mfa8cdafdf96d8985);

      for (int local6_6_mfa8cdafdf96d8985 = 0; local6_6_mfa8cdafdf96d8985 < local3_3_mfa8cdafdf96d8985; local6_6_mfa8cdafdf96d8985++) {
         int local7_7_mfa8cdafdf96d8985 = ARGB.fromABGR(local4_4_mfa8cdafdf96d8985.get(local6_6_mfa8cdafdf96d8985));
         int local8_8_mfa8cdafdf96d8985 = arg0_mfa8cdafdf96d8985.applyAsInt(local7_7_mfa8cdafdf96d8985);
         local5_5_mfa8cdafdf96d8985.put(local6_6_mfa8cdafdf96d8985, ARGB.toABGR(local8_8_mfa8cdafdf96d8985));
      }

      return local2_2_mfa8cdafdf96d8985;
   }

   public void setPixel(int arg0_m528ba1a51fc7374a, int arg1_m528ba1a51fc7374a, int arg2_m528ba1a51fc7374a) {
      this.setPixelABGR(arg0_m528ba1a51fc7374a, arg1_m528ba1a51fc7374a, ARGB.toABGR(arg2_m528ba1a51fc7374a));
   }

   private static NativeImage putAndRead(ByteBuffer arg0_m942a7ae6f31c69dd, byte[] arg1_m942a7ae6f31c69dd) throws IOException {
      arg0_m942a7ae6f31c69dd.put(arg1_m942a7ae6f31c69dd);
      arg0_m942a7ae6f31c69dd.rewind();
      return read(arg0_m942a7ae6f31c69dd);
   }

   @OnlyIn(Dist.CLIENT)
   public enum Format {
      RGBA(4, 6408, true, true, true, false, true, 0, 8, 16, 255, 24, true),
      RGB(3, 6407, true, true, true, false, false, 0, 8, 16, 255, 255, true),
      LUMINANCE_ALPHA(2, 33319, false, false, false, true, true, 255, 255, 255, 0, 8, true),
      LUMINANCE(1, 6403, false, false, false, true, false, 0, 0, 0, 0, 255, true);

      final int components;
      private final int glFormat;
      private final boolean hasRed;
      private final boolean hasGreen;
      private final boolean hasBlue;
      private final boolean hasLuminance;
      private final boolean hasAlpha;
      private final int redOffset;
      private final int greenOffset;
      private final int blueOffset;
      private final int luminanceOffset;
      private final int alphaOffset;
      private final boolean supportedByStb;

      Format(
         int arg2_m5bd9c7f35f4c5cc9,
         int arg3_m5bd9c7f35f4c5cc9,
         boolean arg4_m5bd9c7f35f4c5cc9,
         boolean arg5_m5bd9c7f35f4c5cc9,
         boolean arg6_m5bd9c7f35f4c5cc9,
         boolean arg7_m5bd9c7f35f4c5cc9,
         boolean arg8_m5bd9c7f35f4c5cc9,
         int arg9_m5bd9c7f35f4c5cc9,
         int arg10_m5bd9c7f35f4c5cc9,
         int arg11_m5bd9c7f35f4c5cc9,
         int arg12_m5bd9c7f35f4c5cc9,
         int arg13_m5bd9c7f35f4c5cc9,
         boolean arg14_m5bd9c7f35f4c5cc9
      ) {
         this.components = arg2_m5bd9c7f35f4c5cc9;
         this.glFormat = arg3_m5bd9c7f35f4c5cc9;
         this.hasRed = arg4_m5bd9c7f35f4c5cc9;
         this.hasGreen = arg5_m5bd9c7f35f4c5cc9;
         this.hasBlue = arg6_m5bd9c7f35f4c5cc9;
         this.hasLuminance = arg7_m5bd9c7f35f4c5cc9;
         this.hasAlpha = arg8_m5bd9c7f35f4c5cc9;
         this.redOffset = arg9_m5bd9c7f35f4c5cc9;
         this.greenOffset = arg10_m5bd9c7f35f4c5cc9;
         this.blueOffset = arg11_m5bd9c7f35f4c5cc9;
         this.luminanceOffset = arg12_m5bd9c7f35f4c5cc9;
         this.alphaOffset = arg13_m5bd9c7f35f4c5cc9;
         this.supportedByStb = arg14_m5bd9c7f35f4c5cc9;
      }

      public int components() {
         return this.components;
      }

      public void setPackPixelStoreState() {
         RenderSystem.assertOnRenderThread();
         GlStateManager._pixelStore(3333, this.components());
      }

      public void setUnpackPixelStoreState() {
         RenderSystem.assertOnRenderThreadOrInit();
         GlStateManager._pixelStore(3317, this.components());
      }

      public int glFormat() {
         return this.glFormat;
      }

      public boolean hasRed() {
         return this.hasRed;
      }

      public boolean hasGreen() {
         return this.hasGreen;
      }

      public boolean hasBlue() {
         return this.hasBlue;
      }

      public boolean hasLuminance() {
         return this.hasLuminance;
      }

      public boolean hasAlpha() {
         return this.hasAlpha;
      }

      public int redOffset() {
         return this.redOffset;
      }

      public int greenOffset() {
         return this.greenOffset;
      }

      public int blueOffset() {
         return this.blueOffset;
      }

      public int luminanceOffset() {
         return this.luminanceOffset;
      }

      public int alphaOffset() {
         return this.alphaOffset;
      }

      public boolean hasLuminanceOrRed() {
         return this.hasLuminance || this.hasRed;
      }

      public boolean hasLuminanceOrGreen() {
         return this.hasLuminance || this.hasGreen;
      }

      public boolean hasLuminanceOrBlue() {
         return this.hasLuminance || this.hasBlue;
      }

      public boolean hasLuminanceOrAlpha() {
         return this.hasLuminance || this.hasAlpha;
      }

      public int luminanceOrRedOffset() {
         return this.hasLuminance ? this.luminanceOffset : this.redOffset;
      }

      public int luminanceOrGreenOffset() {
         return this.hasLuminance ? this.luminanceOffset : this.greenOffset;
      }

      public int luminanceOrBlueOffset() {
         return this.hasLuminance ? this.luminanceOffset : this.blueOffset;
      }

      public int luminanceOrAlphaOffset() {
         return this.hasLuminance ? this.luminanceOffset : this.alphaOffset;
      }

      public boolean supportedByStb() {
         return this.supportedByStb;
      }

      static NativeImage.Format getStbFormat(int arg0_m1b511ce2d75b97f5) {
         switch (arg0_m1b511ce2d75b97f5) {
            case 1:
               return LUMINANCE;
            case 2:
               return LUMINANCE_ALPHA;
            case 3:
               return RGB;
            case 4:
            default:
               return RGBA;
         }
      }
   }

   @OnlyIn(Dist.CLIENT)
   public enum InternalGlFormat {
      RGBA(6408),
      RGB(6407),
      RG(33319),
      RED(6403);

      private final int glFormat;

      InternalGlFormat(int arg2_mc9c9dafff6dfbc4d) {
         this.glFormat = arg2_mc9c9dafff6dfbc4d;
      }

      public int glFormat() {
         return this.glFormat;
      }
   }

   @OnlyIn(Dist.CLIENT)
   static class WriteCallback extends STBIWriteCallback {
      private final WritableByteChannel output;
      @Nullable
      private IOException exception;

      public void throwIfException() throws IOException {
         if (this.exception != null) {
            throw this.exception;
         }
      }

      @Override
      public void invoke(long arg0_m0adb4646c4c67e37, long arg1_m0adb4646c4c67e37, int arg2_m0adb4646c4c67e37) {
         ByteBuffer local6_1_m0adb4646c4c67e37 = getData(arg1_m0adb4646c4c67e37, arg2_m0adb4646c4c67e37);

         try {
            this.output.write(local6_1_m0adb4646c4c67e37);
         } catch (IOException local7_4_m0adb4646c4c67e37) {
            this.exception = local7_4_m0adb4646c4c67e37;
         }
      }

      WriteCallback(WritableByteChannel arg0_mf2004cf62269dbc3) {
         this.output = arg0_mf2004cf62269dbc3;
      }
   }
}
