package com.mojang.realmsclient.util;

import com.google.common.collect.Maps;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.Base64;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.lwjgl.system.MemoryUtil;
import org.slf4j.Logger;

@OnlyIn(Dist.CLIENT)
public class RealmsTextureManager {
   private static final Map<String, RealmsTextureManager.RealmsTexture> TEXTURES = Maps.newHashMap();
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final ResourceLocation TEMPLATE_ICON_LOCATION = ResourceLocation.withDefaultNamespace("textures/gui/presets/isles.png");

   public static ResourceLocation worldTemplate(String arg0_mdf68fdcb4c30d3d7, @Nullable String arg1_mdf68fdcb4c30d3d7) {
      return arg1_mdf68fdcb4c30d3d7 == null ? TEMPLATE_ICON_LOCATION : getTexture(arg0_mdf68fdcb4c30d3d7, arg1_mdf68fdcb4c30d3d7);
   }

   @Nullable
   private static NativeImage loadImage(String arg0_m65dcf17fa53137b8) {
      byte[] local1_1_m65dcf17fa53137b8 = Base64.getDecoder().decode(arg0_m65dcf17fa53137b8);
      ByteBuffer local2_2_m65dcf17fa53137b8 = MemoryUtil.memAlloc(local1_1_m65dcf17fa53137b8.length);

      try {
         return NativeImage.read(local2_2_m65dcf17fa53137b8.put(local1_1_m65dcf17fa53137b8).flip());
      } catch (IOException local3_5_m65dcf17fa53137b8) {
         LOGGER.warn("Failed to load world image: {}", arg0_m65dcf17fa53137b8, local3_5_m65dcf17fa53137b8);
      } finally {
         MemoryUtil.memFree(local2_2_m65dcf17fa53137b8);
      }

      return null;
   }

   private static ResourceLocation getTexture(String arg0_m52e1b3541cd44b4e, String arg1_m52e1b3541cd44b4e) {
      RealmsTextureManager.RealmsTexture local2_1_m52e1b3541cd44b4e = TEXTURES.get(arg0_m52e1b3541cd44b4e);
      if (local2_1_m52e1b3541cd44b4e != null && local2_1_m52e1b3541cd44b4e.image().equals(arg1_m52e1b3541cd44b4e)) {
         return local2_1_m52e1b3541cd44b4e.textureId;
      } else {
         NativeImage local3_3_m52e1b3541cd44b4e = loadImage(arg1_m52e1b3541cd44b4e);
         if (local3_3_m52e1b3541cd44b4e == null) {
            ResourceLocation local4_4_m52e1b3541cd44b4e = MissingTextureAtlasSprite.getLocation();
            TEXTURES.put(arg0_m52e1b3541cd44b4e, new RealmsTextureManager.RealmsTexture(arg1_m52e1b3541cd44b4e, local4_4_m52e1b3541cd44b4e));
            return local4_4_m52e1b3541cd44b4e;
         } else {
            ResourceLocation local4_6_m52e1b3541cd44b4e = ResourceLocation.fromNamespaceAndPath("realms", "dynamic/" + arg0_m52e1b3541cd44b4e);
            Minecraft.getInstance().getTextureManager().register(local4_6_m52e1b3541cd44b4e, new DynamicTexture(local3_3_m52e1b3541cd44b4e));
            TEXTURES.put(arg0_m52e1b3541cd44b4e, new RealmsTextureManager.RealmsTexture(arg1_m52e1b3541cd44b4e, local4_6_m52e1b3541cd44b4e));
            return local4_6_m52e1b3541cd44b4e;
         }
      }
   }

   @OnlyIn(Dist.CLIENT)
   public record RealmsTexture(String image, ResourceLocation textureId) {
   }
}
