package sg;

import com.google.common.hash.Hashing;
import com.mojang.blaze3d.platform.NativeImage;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.resources.IoSupplier;

public final class PackIconCache {
   private static final ResourceLocation UNKNOWN_ICON = ResourceLocation.withDefaultNamespace(sg.PackIconCache.UNKNOWN_ICON_PATH);
   private final Map<String, ResourceLocation> icons = new HashMap<>();
   private static final String PACK_ICON_FILENAME = "pack.png";
   private static final String UNKNOWN_ICON_PATH = "textures/misc/unknown_pack.png";

   public ResourceLocation get(Pack pack) {
      return this.icons.computeIfAbsent(pack.getId(), packId -> load(pack, packId));
   }

   private static ResourceLocation load(Pack pack, String packId) {
      try (PackResources packResources = pack.open()) {
         IoSupplier<InputStream> iconSupplier = packResources.getRootResource(PACK_ICON_FILENAME);
         if (iconSupplier == null) {
            return UNKNOWN_ICON;
         }

         ResourceLocation iconLocation = ResourceLocation.withDefaultNamespace(
            "pack/"
               + Util.sanitizeName(packId, ResourceLocation::validPathChar)
               + "/"
               + Hashing.sha1().hashUnencodedChars(packId)
               + "/icon"
         );

         try (InputStream iconStream = iconSupplier.get()) {
            Minecraft.getInstance().getTextureManager().register(iconLocation, new DynamicTexture(NativeImage.read(iconStream)));
            return iconLocation;
         }
      } catch (Exception loadFailure) {
         return UNKNOWN_ICON;
      }
   }

   public void clear() {
      this.icons.clear();
   }
}
