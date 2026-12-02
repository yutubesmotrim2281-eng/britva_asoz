package net.minecraft.client.gui.screens;

import it.unimi.dsi.fastutil.booleans.BooleanConsumer;
import java.net.URI;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ConfirmLinkScreen extends ConfirmScreen {
   private static final Component COPY_BUTTON_TEXT = Component.translatable("chat.copy");
   private static final Component WARNING_TEXT = Component.translatable("chat.link.warning");
   private final String url;
   private final boolean showWarning;

   protected static MutableComponent confirmMessage(boolean arg0_m2c689321d70b6669, String arg1_m2c689321d70b6669) {
      return confirmMessage(arg0_m2c689321d70b6669).append(CommonComponents.SPACE).append(Component.literal(arg1_m2c689321d70b6669));
   }

   public ConfirmLinkScreen(
      BooleanConsumer arg0_mab7c6586fad8adaf, Component arg1_mab7c6586fad8adaf, URI arg2_mab7c6586fad8adaf, boolean arg3_mab7c6586fad8adaf
   ) {
      this(arg0_mab7c6586fad8adaf, arg1_mab7c6586fad8adaf, arg2_mab7c6586fad8adaf.toString(), arg3_mab7c6586fad8adaf);
   }

   public ConfirmLinkScreen(
      BooleanConsumer arg0_m80b5376ae04c5503, Component arg1_m80b5376ae04c5503, String arg2_m80b5376ae04c5503, boolean arg3_m80b5376ae04c5503
   ) {
      this(
         arg0_m80b5376ae04c5503,
         arg1_m80b5376ae04c5503,
         confirmMessage(arg3_m80b5376ae04c5503, arg2_m80b5376ae04c5503),
         arg2_m80b5376ae04c5503,
         arg3_m80b5376ae04c5503 ? CommonComponents.GUI_CANCEL : CommonComponents.GUI_NO,
         arg3_m80b5376ae04c5503
      );
   }

   public static void confirmLinkNow(Screen arg0_mfe856f12ef5f196b, String arg1_mfe856f12ef5f196b) {
      confirmLinkNow(arg0_mfe856f12ef5f196b, arg1_mfe856f12ef5f196b, true);
   }

   public ConfirmLinkScreen(
      BooleanConsumer arg0_m84480345bfea66d3,
      Component arg1_m84480345bfea66d3,
      Component arg2_m84480345bfea66d3,
      String arg3_m84480345bfea66d3,
      Component arg4_m84480345bfea66d3,
      boolean arg5_m84480345bfea66d3
   ) {
      super(arg0_m84480345bfea66d3, arg1_m84480345bfea66d3, arg2_m84480345bfea66d3);
      this.yesButton = arg5_m84480345bfea66d3 ? Component.translatable("chat.link.open") : CommonComponents.GUI_YES;
      this.noButton = arg4_m84480345bfea66d3;
      this.showWarning = !arg5_m84480345bfea66d3;
      this.url = arg3_m84480345bfea66d3;
   }

   public static Button.OnPress confirmLink(Screen arg0_mbf46c478e8992fc7, String arg1_mbf46c478e8992fc7) {
      return confirmLink(arg0_mbf46c478e8992fc7, arg1_mbf46c478e8992fc7, true);
   }

   public static Button.OnPress confirmLink(Screen arg0_m5ad377bb82d7fe2a, URI arg1_m5ad377bb82d7fe2a, boolean arg2_m5ad377bb82d7fe2a) {
      return arg3_m0ba2c11d2756d7ba -> confirmLinkNow(arg0_m5ad377bb82d7fe2a, arg1_m5ad377bb82d7fe2a, arg2_m5ad377bb82d7fe2a);
   }

   public static void confirmLinkNow(Screen arg0_m17115450b614026e, URI arg1_m17115450b614026e, boolean arg2_m17115450b614026e) {
      Minecraft local3_1_m17115450b614026e = Minecraft.getInstance();
      local3_1_m17115450b614026e.setScreen(new ConfirmLinkScreen(arg3_m956d519f7433f658 -> {
         if (arg3_m956d519f7433f658) {
            Util.getPlatform().openUri(arg1_m17115450b614026e);
         }

         local3_1_m17115450b614026e.setScreen(arg0_m17115450b614026e);
      }, arg1_m17115450b614026e.toString(), arg2_m17115450b614026e));
   }

   public static Button.OnPress confirmLink(Screen arg0_me32b76c932fac3f6, String arg1_me32b76c932fac3f6, boolean arg2_me32b76c932fac3f6) {
      return arg3_m70a0425d0f2343f1 -> confirmLinkNow(arg0_me32b76c932fac3f6, arg1_me32b76c932fac3f6, arg2_me32b76c932fac3f6);
   }

   public static Button.OnPress confirmLink(Screen arg0_m58127ec43aea1823, URI arg1_m58127ec43aea1823) {
      return confirmLink(arg0_m58127ec43aea1823, arg1_m58127ec43aea1823, true);
   }

   public static void confirmLinkNow(Screen arg0_ma6e199e13da32067, URI arg1_ma6e199e13da32067) {
      confirmLinkNow(arg0_ma6e199e13da32067, arg1_ma6e199e13da32067, true);
   }

   @Override
   protected void addButtons(int arg0_md795c7fa8d9617d4) {
      this.addRenderableWidget(
         Button.builder(this.yesButton, arg0_ma713ba4525905c8c -> this.callback.accept(true))
            .bounds(this.width / 2 - 50 - 105, arg0_md795c7fa8d9617d4, 100, 20)
            .build()
      );
      this.addRenderableWidget(Button.builder(COPY_BUTTON_TEXT, arg0_m3ea37ce54e7a4505 -> {
         this.copyToClipboard();
         this.callback.accept(false);
      }).bounds(this.width / 2 - 50, arg0_md795c7fa8d9617d4, 100, 20).build());
      this.addRenderableWidget(
         Button.builder(this.noButton, arg0_ma3119cfb5b17f17e -> this.callback.accept(false))
            .bounds(this.width / 2 - 50 + 105, arg0_md795c7fa8d9617d4, 100, 20)
            .build()
      );
   }

   protected static MutableComponent confirmMessage(boolean arg0_me2e73e3a2dd43f34) {
      return Component.translatable(arg0_me2e73e3a2dd43f34 ? "chat.link.confirmTrusted" : "chat.link.confirm");
   }

   @Override
   public void render(GuiGraphics arg0_mc2a7718df84d5c99, int arg1_mc2a7718df84d5c99, int arg2_mc2a7718df84d5c99, float arg3_mc2a7718df84d5c99) {
      super.render(arg0_mc2a7718df84d5c99, arg1_mc2a7718df84d5c99, arg2_mc2a7718df84d5c99, arg3_mc2a7718df84d5c99);
      if (this.showWarning) {
         arg0_mc2a7718df84d5c99.drawCenteredString(this.font, WARNING_TEXT, this.width / 2, 110, 16764108);
      }
   }

   public ConfirmLinkScreen(
      BooleanConsumer arg0_mc633c8e173e3a16e,
      Component arg1_mc633c8e173e3a16e,
      Component arg2_mc633c8e173e3a16e,
      URI arg3_mc633c8e173e3a16e,
      Component arg4_mc633c8e173e3a16e,
      boolean arg5_mc633c8e173e3a16e
   ) {
      this(arg0_mc633c8e173e3a16e, arg1_mc633c8e173e3a16e, arg2_mc633c8e173e3a16e, arg3_mc633c8e173e3a16e.toString(), arg4_mc633c8e173e3a16e, true);
   }

   public void copyToClipboard() {
      this.minecraft.keyboardHandler.setClipboard(this.url);
   }

   public static void confirmLinkNow(Screen arg0_me2c13afdb8296ec2, String arg1_me2c13afdb8296ec2, boolean arg2_me2c13afdb8296ec2) {
      Minecraft local3_1_me2c13afdb8296ec2 = Minecraft.getInstance();
      local3_1_me2c13afdb8296ec2.setScreen(new ConfirmLinkScreen(arg3_me9f33c05a8fa6a88 -> {
         if (arg3_me9f33c05a8fa6a88) {
            Util.getPlatform().openUri(arg1_me2c13afdb8296ec2);
         }

         local3_1_me2c13afdb8296ec2.setScreen(arg0_me2c13afdb8296ec2);
      }, arg1_me2c13afdb8296ec2, arg2_me2c13afdb8296ec2));
   }

   public ConfirmLinkScreen(BooleanConsumer arg0_m521d0735571b2d2f, String arg1_m521d0735571b2d2f, boolean arg2_m521d0735571b2d2f) {
      this(
         arg0_m521d0735571b2d2f,
         confirmMessage(arg2_m521d0735571b2d2f),
         Component.literal(arg1_m521d0735571b2d2f),
         arg1_m521d0735571b2d2f,
         arg2_m521d0735571b2d2f ? CommonComponents.GUI_CANCEL : CommonComponents.GUI_NO,
         arg2_m521d0735571b2d2f
      );
   }
}
