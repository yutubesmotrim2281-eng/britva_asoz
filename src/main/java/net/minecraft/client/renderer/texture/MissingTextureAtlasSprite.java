package net.minecraft.client.renderer.texture;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.resources.metadata.animation.FrameSize;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceMetadata;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public final class MissingTextureAtlasSprite {
   private static final int MISSING_IMAGE_WIDTH = 16;
   private static final int MISSING_IMAGE_HEIGHT = 16;
   private static final String MISSING_TEXTURE_NAME = "missingno";
   private static final ResourceLocation MISSING_TEXTURE_LOCATION = ResourceLocation.withDefaultNamespace("missingno");

   public static ResourceLocation getLocation() {
      return MISSING_TEXTURE_LOCATION;
   }

   public static NativeImage generateMissingImage() {
      return generateMissingImage(16, 16);
   }

   public static SpriteContents create() {
      NativeImage local0_0_m144472ec9029397f = generateMissingImage(16, 16);
      return new SpriteContents(MISSING_TEXTURE_LOCATION, new FrameSize(16, 16), local0_0_m144472ec9029397f, ResourceMetadata.EMPTY);
   }

   public static NativeImage generateMissingImage(int arg0_m439f0ae52631082c, int arg1_m439f0ae52631082c) {
      NativeImage local2_1_m439f0ae52631082c = new NativeImage(arg0_m439f0ae52631082c, arg1_m439f0ae52631082c, false);
      int local3_2_m439f0ae52631082c = -524040;

      for (int local4_3_m439f0ae52631082c = 0; local4_3_m439f0ae52631082c < arg1_m439f0ae52631082c; local4_3_m439f0ae52631082c++) {
         for (int local5_4_m439f0ae52631082c = 0; local5_4_m439f0ae52631082c < arg0_m439f0ae52631082c; local5_4_m439f0ae52631082c++) {
            if (local4_3_m439f0ae52631082c < arg1_m439f0ae52631082c / 2 ^ local5_4_m439f0ae52631082c < arg0_m439f0ae52631082c / 2) {
               local2_1_m439f0ae52631082c.setPixel(local5_4_m439f0ae52631082c, local4_3_m439f0ae52631082c, -524040);
            } else {
               local2_1_m439f0ae52631082c.setPixel(local5_4_m439f0ae52631082c, local4_3_m439f0ae52631082c, -16777216);
            }
         }
      }

      return local2_1_m439f0ae52631082c;
   }
}
