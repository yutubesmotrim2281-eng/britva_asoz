package net.minecraft.client.gui.font;

import com.mojang.blaze3d.font.SheetGlyphInfo;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.platform.TextureUtil;
import java.nio.file.Path;
import javax.annotation.Nullable;
import net.minecraft.client.gui.font.glyphs.BakedGlyph;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.Dumpable;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class FontTexture extends AbstractTexture implements Dumpable {
   private static final int SIZE = 256;
   private final GlyphRenderTypes renderTypes;
   private final boolean colored;
   private final FontTexture.Node root;

   public FontTexture(GlyphRenderTypes arg0_mf133d2ecce7fbc81, boolean arg1_mf133d2ecce7fbc81) {
      this.colored = arg1_mf133d2ecce7fbc81;
      this.root = new FontTexture.Node(0, 0, 256, 256);
      TextureUtil.prepareImage(arg1_mf133d2ecce7fbc81 ? NativeImage.InternalGlFormat.RGBA : NativeImage.InternalGlFormat.RED, this.getId(), 256, 256);
      this.setFilter(false, false);
      this.renderTypes = arg0_mf133d2ecce7fbc81;
   }

   @Override
   public void close() {
      this.releaseId();
   }

   @Override
   public void dumpContents(ResourceLocation arg0_m026f69bc2e8265b5, Path arg1_m026f69bc2e8265b5) {
      String local3_1_m026f69bc2e8265b5 = arg0_m026f69bc2e8265b5.toDebugFileName();
      TextureUtil.writeAsPNG(
         arg1_m026f69bc2e8265b5,
         local3_1_m026f69bc2e8265b5,
         this.getId(),
         0,
         256,
         256,
         arg0_m7abf05c5b94be49c -> (arg0_m7abf05c5b94be49c & 0xFF000000) == 0 ? -16777216 : arg0_m7abf05c5b94be49c
      );
   }

   @Nullable
   public BakedGlyph add(SheetGlyphInfo arg0_md27f8a24c058c93d) {
      if (arg0_md27f8a24c058c93d.isColored() != this.colored) {
         return null;
      } else {
         FontTexture.Node local2_2_md27f8a24c058c93d = this.root.insert(arg0_md27f8a24c058c93d);
         if (local2_2_md27f8a24c058c93d != null) {
            this.bind();
            arg0_md27f8a24c058c93d.upload(local2_2_md27f8a24c058c93d.x, local2_2_md27f8a24c058c93d.y);
            float local3_3_md27f8a24c058c93d = 256.0F;
            float local4_4_md27f8a24c058c93d = 256.0F;
            float local5_5_md27f8a24c058c93d = 0.01F;
            return new BakedGlyph(
               this.renderTypes,
               (local2_2_md27f8a24c058c93d.x + 0.01F) / 256.0F,
               (local2_2_md27f8a24c058c93d.x - 0.01F + arg0_md27f8a24c058c93d.getPixelWidth()) / 256.0F,
               (local2_2_md27f8a24c058c93d.y + 0.01F) / 256.0F,
               (local2_2_md27f8a24c058c93d.y - 0.01F + arg0_md27f8a24c058c93d.getPixelHeight()) / 256.0F,
               arg0_md27f8a24c058c93d.getLeft(),
               arg0_md27f8a24c058c93d.getRight(),
               arg0_md27f8a24c058c93d.getTop(),
               arg0_md27f8a24c058c93d.getBottom()
            );
         } else {
            return null;
         }
      }
   }

   @OnlyIn(Dist.CLIENT)
   static class Node {
      final int x;
      final int y;
      private final int width;
      private final int height;
      @Nullable
      private FontTexture.Node left;
      @Nullable
      private FontTexture.Node right;
      private boolean occupied;

      @Nullable
      FontTexture.Node insert(SheetGlyphInfo arg0_m8eb3b66f69e5aded) {
         if (this.left != null && this.right != null) {
            FontTexture.Node local2_1_m8eb3b66f69e5aded = this.left.insert(arg0_m8eb3b66f69e5aded);
            if (local2_1_m8eb3b66f69e5aded == null) {
               local2_1_m8eb3b66f69e5aded = this.right.insert(arg0_m8eb3b66f69e5aded);
            }

            return local2_1_m8eb3b66f69e5aded;
         } else {
            if (this.occupied) {
               return null;
            }

            int local2_5_m8eb3b66f69e5aded = arg0_m8eb3b66f69e5aded.getPixelWidth();
            int local3_6_m8eb3b66f69e5aded = arg0_m8eb3b66f69e5aded.getPixelHeight();
            if (local2_5_m8eb3b66f69e5aded > this.width || local3_6_m8eb3b66f69e5aded > this.height) {
               return null;
            }

            if (local2_5_m8eb3b66f69e5aded == this.width && local3_6_m8eb3b66f69e5aded == this.height) {
               this.occupied = true;
               return this;
            }

            int local4_10_m8eb3b66f69e5aded = this.width - local2_5_m8eb3b66f69e5aded;
            int local5_11_m8eb3b66f69e5aded = this.height - local3_6_m8eb3b66f69e5aded;
            if (local4_10_m8eb3b66f69e5aded > local5_11_m8eb3b66f69e5aded) {
               this.left = new FontTexture.Node(this.x, this.y, local2_5_m8eb3b66f69e5aded, this.height);
               this.right = new FontTexture.Node(this.x + local2_5_m8eb3b66f69e5aded + 1, this.y, this.width - local2_5_m8eb3b66f69e5aded - 1, this.height);
            } else {
               this.left = new FontTexture.Node(this.x, this.y, this.width, local3_6_m8eb3b66f69e5aded);
               this.right = new FontTexture.Node(this.x, this.y + local3_6_m8eb3b66f69e5aded + 1, this.width, this.height - local3_6_m8eb3b66f69e5aded - 1);
            }

            return this.left.insert(arg0_m8eb3b66f69e5aded);
         }
      }

      Node(int arg0_m60985180f656bbfa, int arg1_m60985180f656bbfa, int arg2_m60985180f656bbfa, int arg3_m60985180f656bbfa) {
         this.x = arg0_m60985180f656bbfa;
         this.y = arg1_m60985180f656bbfa;
         this.width = arg2_m60985180f656bbfa;
         this.height = arg3_m60985180f656bbfa;
      }
   }
}
