package net.minecraft.client.gui.screens.options;

import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.navigation.CommonInputs;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.LanguageInfo;
import net.minecraft.client.resources.language.LanguageManager;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class LanguageSelectScreen extends OptionsSubScreen {
   private static final Component WARNING_LABEL = Component.translatable("options.languageAccuracyWarning").withColor(-4539718);
   private static final int FOOTER_HEIGHT = 53;
   private LanguageSelectScreen.LanguageSelectionList languageSelectionList;
   final LanguageManager languageManager;

   @Override
   protected void addOptions() {
   }

   @Override
   protected void addFooter() {
      LinearLayout var1 = this.layout.addToFooter(LinearLayout.vertical()).spacing(8);
      var1.defaultCellSetting().alignHorizontallyCenter();
      var1.addChild(new StringWidget(WARNING_LABEL, this.font));
      LinearLayout var2 = var1.addChild(LinearLayout.horizontal().spacing(8));
      var2.addChild(
         Button.builder(Component.translatable("options.font"), var1x -> this.minecraft.setScreen(new FontOptionsScreen(this, this.options))).build()
      );
      var2.addChild(Button.builder(CommonComponents.GUI_DONE, var1x -> this.onDone()).build());
   }

   public LanguageSelectScreen(Screen var1, Options var2, LanguageManager var3) {
      super(var1, var2, Component.translatable("options.language.title"));
      this.languageManager = var3;
      this.layout.setFooterHeight(53);
   }

   @Override
   protected void repositionElements() {
      super.repositionElements();
      this.languageSelectionList.updateSize(this.width, this.layout);
   }

   void onDone() {
      LanguageSelectScreen.LanguageSelectionList.Entry var1 = this.languageSelectionList.getSelected();
      if (var1 != null && !var1.code.equals(this.languageManager.getSelected())) {
         this.languageManager.setSelected(var1.code);
         this.options.languageCode = var1.code;
         this.minecraft.reloadResourcePacks();
      }

      this.minecraft.setScreen(this.lastScreen);
   }

   @Override
   protected void addContents() {
      this.languageSelectionList = this.layout.addToContents(new LanguageSelectScreen.LanguageSelectionList(this.minecraft));
   }

   @OnlyIn(Dist.CLIENT)
   class LanguageSelectionList extends ObjectSelectionList<LanguageSelectScreen.LanguageSelectionList.Entry> {
      public LanguageSelectionList(Minecraft var2) {
         super(var2, LanguageSelectScreen.this.width, LanguageSelectScreen.this.height - 33 - 53, 33, 18);
         String var3 = LanguageSelectScreen.this.languageManager.getSelected();
         LanguageSelectScreen.this.languageManager.getLanguages().forEach((var2x, var3x) -> {
            LanguageSelectScreen.LanguageSelectionList.Entry var4 = new LanguageSelectScreen.LanguageSelectionList.Entry(var2x, var3x);
            this.addEntry(var4);
            if (var3.equals(var2x)) {
               this.setSelected(var4);
            }
         });
         if (this.getSelected() != null) {
            this.centerScrollOn(this.getSelected());
         }
      }

      @Override
      public int getRowWidth() {
         return super.getRowWidth() + 50;
      }

      @OnlyIn(Dist.CLIENT)
      public class Entry extends ObjectSelectionList.Entry<LanguageSelectScreen.LanguageSelectionList.Entry> {
         final String code;
         private final Component language;
         private long lastClickTime;

         @Override
         public Component getNarration() {
            return Component.translatable("narrator.select", this.language);
         }

         private void select() {
            LanguageSelectionList.this.setSelected(this);
         }

         public Entry(String arg1_m75f929b40a6c6988, LanguageInfo arg2_m75f929b40a6c6988) {
            this.code = arg1_m75f929b40a6c6988;
            this.language = arg2_m75f929b40a6c6988.toComponent();
         }

         @Override
         public void render(
            GuiGraphics arg0_m1acc05759d36d751,
            int arg1_m1acc05759d36d751,
            int arg2_m1acc05759d36d751,
            int arg3_m1acc05759d36d751,
            int arg4_m1acc05759d36d751,
            int arg5_m1acc05759d36d751,
            int arg6_m1acc05759d36d751,
            int arg7_m1acc05759d36d751,
            boolean arg8_m1acc05759d36d751,
            float arg9_m1acc05759d36d751
         ) {
            arg0_m1acc05759d36d751.drawCenteredString(
               LanguageSelectScreen.this.font, this.language, LanguageSelectionList.this.width / 2, arg2_m1acc05759d36d751 + arg5_m1acc05759d36d751 / 2 - 4, -1
            );
         }

         @Override
         public boolean mouseClicked(double arg0_m67119d8611898555, double arg1_m67119d8611898555, int arg2_m67119d8611898555) {
            this.select();
            if (Util.getMillis() - this.lastClickTime < 250L) {
               LanguageSelectScreen.this.onDone();
            }

            this.lastClickTime = Util.getMillis();
            return super.mouseClicked(arg0_m67119d8611898555, arg1_m67119d8611898555, arg2_m67119d8611898555);
         }

         @Override
         public boolean keyPressed(int arg0_mdfe447293a46f524, int arg1_mdfe447293a46f524, int arg2_mdfe447293a46f524) {
            if (CommonInputs.selected(arg0_mdfe447293a46f524)) {
               this.select();
               LanguageSelectScreen.this.onDone();
               return true;
            } else {
               return super.keyPressed(arg0_mdfe447293a46f524, arg1_mdfe447293a46f524, arg2_mdfe447293a46f524);
            }
         }
      }
   }
}
