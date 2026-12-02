package net.minecraft.client.gui.components;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ARGB;
import net.minecraft.util.RandomSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class LogoRenderer {
   public static final ResourceLocation MINECRAFT_LOGO = ResourceLocation.withDefaultNamespace("textures/gui/title/minecraft.png");
   public static final ResourceLocation EASTER_EGG_LOGO = ResourceLocation.withDefaultNamespace("textures/gui/title/minceraft.png");
   public static final ResourceLocation MINECRAFT_EDITION = ResourceLocation.withDefaultNamespace("textures/gui/title/edition.png");
   public static final int LOGO_WIDTH = 256;
   public static final int LOGO_HEIGHT = 44;
   private static final int LOGO_TEXTURE_WIDTH = 256;
   private static final int LOGO_TEXTURE_HEIGHT = 64;
   private static final int EDITION_WIDTH = 128;
   private static final int EDITION_HEIGHT = 14;
   private static final int EDITION_TEXTURE_WIDTH = 128;
   private static final int EDITION_TEXTURE_HEIGHT = 16;
   public static final int DEFAULT_HEIGHT_OFFSET = 30;
   private static final int EDITION_LOGO_OVERLAP = 7;
   private final boolean showEasterEgg = RandomSource.create().nextFloat() < 1.0E-4;
   private final boolean keepLogoThroughFade;

   public void renderLogo(GuiGraphics arg0_m55952a5e9dc93a7e, int arg1_m55952a5e9dc93a7e, float arg2_m55952a5e9dc93a7e) {
      this.renderLogo(arg0_m55952a5e9dc93a7e, arg1_m55952a5e9dc93a7e, arg2_m55952a5e9dc93a7e, 30);
   }

   public void renderLogo(GuiGraphics arg0_ma1f8e448cff01cdd, int arg1_ma1f8e448cff01cdd, float arg2_ma1f8e448cff01cdd, int arg3_ma1f8e448cff01cdd) {
      int local5_1_ma1f8e448cff01cdd = arg1_ma1f8e448cff01cdd / 2 - 128;
      float local6_4_ma1f8e448cff01cdd = this.keepLogoThroughFade ? 1.0F : arg2_ma1f8e448cff01cdd;
      int local7_5_ma1f8e448cff01cdd = ARGB.white(local6_4_ma1f8e448cff01cdd);
      arg0_ma1f8e448cff01cdd.blit(
         RenderType::guiTextured,
         this.showEasterEgg ? EASTER_EGG_LOGO : MINECRAFT_LOGO,
         local5_1_ma1f8e448cff01cdd,
         arg3_ma1f8e448cff01cdd,
         0.0F,
         0.0F,
         256,
         44,
         256,
         64,
         local7_5_ma1f8e448cff01cdd
      );
      int local8_8_ma1f8e448cff01cdd = arg1_ma1f8e448cff01cdd / 2 - 64;
      int local9_9_ma1f8e448cff01cdd = arg3_ma1f8e448cff01cdd + 44 - 7;
      arg0_ma1f8e448cff01cdd.blit(
         RenderType::guiTextured,
         MINECRAFT_EDITION,
         local8_8_ma1f8e448cff01cdd,
         local9_9_ma1f8e448cff01cdd,
         0.0F,
         0.0F,
         128,
         14,
         128,
         16,
         local7_5_ma1f8e448cff01cdd
      );
   }

   public LogoRenderer(boolean arg0_m3833b7076ece3452) {
      this.keepLogoThroughFade = arg0_m3833b7076ece3452;
   }
}
