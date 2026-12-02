package com.mojang.blaze3d.platform;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.resources.IoSupplier;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.apache.commons.lang3.ArrayUtils;

@OnlyIn(Dist.CLIENT)
public enum IconSet {
   RELEASE("icons"),
   SNAPSHOT("icons", "snapshot");

   private final String[] path;

   IconSet(String... arg2_ma3f645d14506e0ba) {
      this.path = arg2_ma3f645d14506e0ba;
   }

   public List<IoSupplier<InputStream>> getStandardIcons(PackResources arg0_m5e49dbdd7a5522be) throws IOException {
      return List.of(
         this.getFile(arg0_m5e49dbdd7a5522be, "icon_16x16.png"),
         this.getFile(arg0_m5e49dbdd7a5522be, "icon_32x32.png"),
         this.getFile(arg0_m5e49dbdd7a5522be, "icon_48x48.png"),
         this.getFile(arg0_m5e49dbdd7a5522be, "icon_128x128.png"),
         this.getFile(arg0_m5e49dbdd7a5522be, "icon_256x256.png")
      );
   }

   public IoSupplier<InputStream> getMacIcon(PackResources arg0_m9ede4bc9e2735cfb) throws IOException {
      return this.getFile(arg0_m9ede4bc9e2735cfb, "minecraft.icns");
   }

   private IoSupplier<InputStream> getFile(PackResources arg0_m1ceb6aedbc656ccb, String arg1_m1ceb6aedbc656ccb) throws IOException {
      String[] local3_1_m1ceb6aedbc656ccb = ArrayUtils.add(this.path, arg1_m1ceb6aedbc656ccb);
      IoSupplier<InputStream> local4_2_m1ceb6aedbc656ccb = arg0_m1ceb6aedbc656ccb.getRootResource(local3_1_m1ceb6aedbc656ccb);
      if (local4_2_m1ceb6aedbc656ccb == null) {
         throw new FileNotFoundException(String.join("/", local3_1_m1ceb6aedbc656ccb));
      } else {
         return local4_2_m1ceb6aedbc656ccb;
      }
   }
}
