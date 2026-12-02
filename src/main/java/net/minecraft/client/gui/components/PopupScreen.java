package net.minecraft.client.gui.components;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.layouts.FrameLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import sg.VanillaUiSkinRenderer;

@OnlyIn(Dist.CLIENT)
public class PopupScreen extends Screen {
   private static final ResourceLocation BACKGROUND_SPRITE = ResourceLocation.withDefaultNamespace("popup/background");
   private static final int SPACING = 12;
   private static final int BG_BORDER_WITH_SPACING = 18;
   private static final int BUTTON_SPACING = 6;
   private static final int IMAGE_SIZE_X = 130;
   private static final int IMAGE_SIZE_Y = 64;
   private static final int POPUP_DEFAULT_WIDTH = 250;
   private final Screen backgroundScreen;
   @Nullable
   private final ResourceLocation image;
   private final Component message;
   private final List<PopupScreen.ButtonOption> buttons;
   @Nullable
   private final Runnable onClose;
   private final int contentWidth;
   private final LinearLayout layout = LinearLayout.vertical();

   PopupScreen(
      Screen arg0_m5cbc681fe507338a,
      int arg1_m5cbc681fe507338a,
      @Nullable ResourceLocation arg2_m5cbc681fe507338a,
      Component arg3_m5cbc681fe507338a,
      Component arg4_m5cbc681fe507338a,
      List<PopupScreen.ButtonOption> arg5_m5cbc681fe507338a,
      @Nullable Runnable arg6_m5cbc681fe507338a
   ) {
      super(arg3_m5cbc681fe507338a);
      this.backgroundScreen = arg0_m5cbc681fe507338a;
      this.image = arg2_m5cbc681fe507338a;
      this.message = arg4_m5cbc681fe507338a;
      this.buttons = arg5_m5cbc681fe507338a;
      this.onClose = arg6_m5cbc681fe507338a;
      this.contentWidth = arg1_m5cbc681fe507338a - 36;
   }

   @Override
   public Component getNarrationMessage() {
      return CommonComponents.joinForNarration(this.title, this.message);
   }

   private LinearLayout buildButtonRow() {
      int local1_1_mf28c072b25e7abc9 = 6 * (this.buttons.size() - 1);
      int local2_2_mf28c072b25e7abc9 = Math.min((this.contentWidth - local1_1_mf28c072b25e7abc9) / this.buttons.size(), 150);
      LinearLayout local3_3_mf28c072b25e7abc9 = LinearLayout.horizontal();
      local3_3_mf28c072b25e7abc9.spacing(6);

      for (PopupScreen.ButtonOption local5_5_mf28c072b25e7abc9 : this.buttons) {
         local3_3_mf28c072b25e7abc9.addChild(
            Button.builder(local5_5_mf28c072b25e7abc9.message(), arg1_mbf44f6309c45058f -> local5_5_mf28c072b25e7abc9.action().accept(this))
               .width(local2_2_mf28c072b25e7abc9)
               .build()
         );
      }

      return local3_3_mf28c072b25e7abc9;
   }

   @Override
   protected void repositionElements() {
      this.backgroundScreen.resize(this.minecraft, this.width, this.height);
      this.layout.arrangeElements();
      FrameLayout.centerInRectangle(this.layout, this.getRectangle());
   }

   @Override
   protected void init() {
      this.backgroundScreen.init(this.minecraft, this.width, this.height);
      this.layout.spacing(12).defaultCellSetting().alignHorizontallyCenter();
      this.layout
         .addChild(new MultiLineTextWidget(this.title.copy().withStyle(ChatFormatting.BOLD), this.font).setMaxWidth(this.contentWidth).setCentered(true));
      if (this.image != null) {
         this.layout.addChild(ImageWidget.texture(130, 64, this.image, 130, 64));
      }

      this.layout.addChild(new MultiLineTextWidget(this.message, this.font).setMaxWidth(this.contentWidth).setCentered(true));
      this.layout.addChild(this.buildButtonRow());
      this.layout.visitWidgets(arg0_mcc27ad21caecd68f -> {
         AbstractWidget local2_1_mcc27ad21caecd68f = this.addRenderableWidget(arg0_mcc27ad21caecd68f);
      });
      this.repositionElements();
   }

   @Override
   public void renderBackground(GuiGraphics arg0_md61e04e5fbce06f1, int arg1_md61e04e5fbce06f1, int arg2_md61e04e5fbce06f1, float arg3_md61e04e5fbce06f1) {
      this.backgroundScreen.render(arg0_md61e04e5fbce06f1, -1, -1, arg3_md61e04e5fbce06f1);
      arg0_md61e04e5fbce06f1.flush();
      RenderSystem.clear(256);
      this.renderTransparentBackground(arg0_md61e04e5fbce06f1);
      if (sg.VanillaUiSkinRenderer.isActive()) {
         sg.VanillaUiSkinRenderer.drawFixedPanel(this.layout.getX() - 14.0F, this.layout.getY() - 14.0F, this.layout.getWidth() + 28.0F, this.layout.getHeight() + 28.0F);
      } else {
         arg0_md61e04e5fbce06f1.blitSprite(
            RenderType::guiTextured,
            BACKGROUND_SPRITE,
            this.layout.getX() - 18,
            this.layout.getY() - 18,
            this.layout.getWidth() + 36,
            this.layout.getHeight() + 36
         );
      }
   }

   @Override
   public void onClose() {
      if (this.onClose != null) {
         this.onClose.run();
      }

      this.minecraft.setScreen(this.backgroundScreen);
   }

   @Override
   public void added() {
      super.added();
      this.backgroundScreen.clearFocus();
   }

   @OnlyIn(Dist.CLIENT)
   public static class Builder {
      private final Screen backgroundScreen;
      private final Component title;
      private Component message = CommonComponents.EMPTY;
      private int width = 250;
      @Nullable
      private ResourceLocation image;
      private final List<PopupScreen.ButtonOption> buttons = new ArrayList<>();
      @Nullable
      private Runnable onClose = null;

      public PopupScreen.Builder addButton(Component arg0_mb3caa5c087bac11b, Consumer<PopupScreen> arg1_mb3caa5c087bac11b) {
         this.buttons.add(new PopupScreen.ButtonOption(arg0_mb3caa5c087bac11b, arg1_mb3caa5c087bac11b));
         return this;
      }

      public PopupScreen build() {
         if (this.buttons.isEmpty()) {
            throw new IllegalStateException("Popup must have at least one button");
         } else {
            return new PopupScreen(this.backgroundScreen, this.width, this.image, this.title, this.message, List.copyOf(this.buttons), this.onClose);
         }
      }

      public PopupScreen.Builder setMessage(Component arg0_ma49eacc7c57603f9) {
         this.message = arg0_ma49eacc7c57603f9;
         return this;
      }

      public PopupScreen.Builder onClose(Runnable arg0_m97e15c87f66df781) {
         this.onClose = arg0_m97e15c87f66df781;
         return this;
      }

      public PopupScreen.Builder setWidth(int arg0_m1056e89a5311d563) {
         this.width = arg0_m1056e89a5311d563;
         return this;
      }

      public PopupScreen.Builder setImage(ResourceLocation arg0_me69da0eb1c45b2d8) {
         this.image = arg0_me69da0eb1c45b2d8;
         return this;
      }

      public Builder(Screen arg0_m2e156c4791aa773a, Component arg1_m2e156c4791aa773a) {
         this.backgroundScreen = arg0_m2e156c4791aa773a;
         this.title = arg1_m2e156c4791aa773a;
      }
   }

   @OnlyIn(Dist.CLIENT)
   record ButtonOption(Component message, Consumer<PopupScreen> action) {
   }
}
