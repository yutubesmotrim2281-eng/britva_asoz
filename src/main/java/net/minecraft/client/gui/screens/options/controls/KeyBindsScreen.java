package net.minecraft.client.gui.screens.options.controls;

import com.mojang.blaze3d.platform.InputConstants;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Options;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class KeyBindsScreen extends OptionsSubScreen {
   private static final Component TITLE = Component.translatable("controls.keybinds.title");
   @Nullable
   public KeyMapping selectedKey;
   public long lastKeySelection;
   private KeyBindsList keyBindsList;
   private Button resetButton;

   @Override
   public boolean mouseClicked(double arg0_m964c1a976278ed25, double arg1_m964c1a976278ed25, int arg2_m964c1a976278ed25) {
      if (this.selectedKey != null) {
         this.selectedKey.setKey(InputConstants.Type.MOUSE.getOrCreate(arg2_m964c1a976278ed25));
         this.selectedKey = null;
         this.keyBindsList.resetMappingAndUpdateButtons();
         return true;
      } else {
         return super.mouseClicked(arg0_m964c1a976278ed25, arg1_m964c1a976278ed25, arg2_m964c1a976278ed25);
      }
   }

   @Override
   protected void repositionElements() {
      this.layout.arrangeElements();
      this.keyBindsList.updateSize(this.width, this.layout);
   }

   @Override
   public boolean keyPressed(int arg0_mbb8b7ed199b0416c, int arg1_mbb8b7ed199b0416c, int arg2_mbb8b7ed199b0416c) {
      if (this.selectedKey != null) {
         if (arg0_mbb8b7ed199b0416c == 256) {
            this.selectedKey.setKey(InputConstants.UNKNOWN);
         } else {
            this.selectedKey.setKey(InputConstants.getKey(arg0_mbb8b7ed199b0416c, arg1_mbb8b7ed199b0416c));
         }

         this.selectedKey = null;
         this.lastKeySelection = Util.getMillis();
         this.keyBindsList.resetMappingAndUpdateButtons();
         return true;
      } else {
         return super.keyPressed(arg0_mbb8b7ed199b0416c, arg1_mbb8b7ed199b0416c, arg2_mbb8b7ed199b0416c);
      }
   }

   @Override
   public void render(GuiGraphics arg0_m67456219a37bdb90, int arg1_m67456219a37bdb90, int arg2_m67456219a37bdb90, float arg3_m67456219a37bdb90) {
      super.render(arg0_m67456219a37bdb90, arg1_m67456219a37bdb90, arg2_m67456219a37bdb90, arg3_m67456219a37bdb90);
      boolean local5_1_m67456219a37bdb90 = false;

      for (KeyMapping local9_3_m67456219a37bdb90 : this.options.keyMappings) {
         if (!local9_3_m67456219a37bdb90.isDefault()) {
            local5_1_m67456219a37bdb90 = true;
            break;
         }
      }

      this.resetButton.active = local5_1_m67456219a37bdb90;
   }

   public KeyBindsScreen(Screen arg0_mea2713c2ebbaf731, Options arg1_mea2713c2ebbaf731) {
      super(arg0_mea2713c2ebbaf731, arg1_mea2713c2ebbaf731, TITLE);
   }

   @Override
   protected void addFooter() {
      this.resetButton = Button.builder(Component.translatable("controls.resetAll"), arg0_me1e448cc4ee2b873 -> {
         for (KeyMapping local5_2_me1e448cc4ee2b873 : this.options.keyMappings) {
            local5_2_me1e448cc4ee2b873.setKey(local5_2_me1e448cc4ee2b873.getDefaultKey());
         }

         this.keyBindsList.resetMappingAndUpdateButtons();
      }).build();
      LinearLayout local1_1_m6efdc69ce394aebe = this.layout.addToFooter(LinearLayout.horizontal().spacing(8));
      local1_1_m6efdc69ce394aebe.addChild(this.resetButton);
      local1_1_m6efdc69ce394aebe.addChild(Button.builder(CommonComponents.GUI_DONE, arg0_mdcc38c86a61912e9 -> this.onClose()).build());
   }

   @Override
   protected void addContents() {
      this.keyBindsList = this.layout.addToContents(new KeyBindsList(this, this.minecraft));
   }

   @Override
   protected void addOptions() {
   }
}
