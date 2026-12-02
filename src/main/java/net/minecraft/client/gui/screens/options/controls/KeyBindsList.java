package net.minecraft.client.gui.screens.options.controls;

import com.google.common.collect.ImmutableList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.apache.commons.lang3.ArrayUtils;

@OnlyIn(Dist.CLIENT)
public class KeyBindsList extends ContainerObjectSelectionList<KeyBindsList.Entry> {
   private static final int ITEM_HEIGHT = 20;
   final KeyBindsScreen keyBindsScreen;
   private int maxNameWidth;

   public KeyBindsList(KeyBindsScreen arg0_md32e5b340fc5421c, Minecraft arg1_md32e5b340fc5421c) {
      super(
         arg1_md32e5b340fc5421c,
         arg0_md32e5b340fc5421c.width,
         arg0_md32e5b340fc5421c.layout.getContentHeight(),
         arg0_md32e5b340fc5421c.layout.getHeaderHeight(),
         20
      );
      this.keyBindsScreen = arg0_md32e5b340fc5421c;
      KeyMapping[] local3_1_md32e5b340fc5421c = ArrayUtils.clone(arg1_md32e5b340fc5421c.options.keyMappings);
      Arrays.sort(local3_1_md32e5b340fc5421c);
      String local4_2_md32e5b340fc5421c = null;

      for (KeyMapping local8_4_md32e5b340fc5421c : local3_1_md32e5b340fc5421c) {
         String local9_5_md32e5b340fc5421c = local8_4_md32e5b340fc5421c.getCategory();
         if (!local9_5_md32e5b340fc5421c.equals(local4_2_md32e5b340fc5421c)) {
            local4_2_md32e5b340fc5421c = local9_5_md32e5b340fc5421c;
            this.addEntry(new KeyBindsList.CategoryEntry(Component.translatable(local9_5_md32e5b340fc5421c)));
         }

         Component local10_7_md32e5b340fc5421c = Component.translatable(local8_4_md32e5b340fc5421c.getName());
         int local11_8_md32e5b340fc5421c = arg1_md32e5b340fc5421c.font.width(local10_7_md32e5b340fc5421c);
         if (local11_8_md32e5b340fc5421c > this.maxNameWidth) {
            this.maxNameWidth = local11_8_md32e5b340fc5421c;
         }

         this.addEntry(new KeyBindsList.KeyEntry(local8_4_md32e5b340fc5421c, local10_7_md32e5b340fc5421c));
      }
   }

   @Override
   public int getRowWidth() {
      return 340;
   }

   public void refreshEntries() {
      this.children().forEach(KeyBindsList.Entry::refreshEntry);
   }

   public void resetMappingAndUpdateButtons() {
      KeyMapping.resetMapping();
      this.refreshEntries();
   }

   @OnlyIn(Dist.CLIENT)
   public class CategoryEntry extends KeyBindsList.Entry {
      final Component name;
      private final int width;

      @Nullable
      @Override
      public ComponentPath nextFocusPath(FocusNavigationEvent arg0_m19fac87c418fc381) {
         return null;
      }

      @Override
      protected void refreshEntry() {
      }

      @Override
      public List<? extends GuiEventListener> children() {
         return Collections.emptyList();
      }

      @Override
      public void render(
         GuiGraphics arg0_m1592c70e2c38be06,
         int arg1_m1592c70e2c38be06,
         int arg2_m1592c70e2c38be06,
         int arg3_m1592c70e2c38be06,
         int arg4_m1592c70e2c38be06,
         int arg5_m1592c70e2c38be06,
         int arg6_m1592c70e2c38be06,
         int arg7_m1592c70e2c38be06,
         boolean arg8_m1592c70e2c38be06,
         float arg9_m1592c70e2c38be06
      ) {
         arg0_m1592c70e2c38be06.drawString(
            KeyBindsList.this.minecraft.font,
            this.name,
            KeyBindsList.this.width / 2 - this.width / 2,
            arg2_m1592c70e2c38be06 + arg5_m1592c70e2c38be06 - 9 - 1,
            -1
         );
      }

      public CategoryEntry(Component arg1_mb728e28a96317357) {
         this.name = arg1_mb728e28a96317357;
         this.width = KeyBindsList.this.minecraft.font.width(this.name);
      }

      @Override
      public List<? extends NarratableEntry> narratables() {
         return ImmutableList.of(new NarratableEntry() {
            @Override
            public NarratableEntry.NarrationPriority narrationPriority() {
               return NarratableEntry.NarrationPriority.HOVERED;
            }

            @Override
            public void updateNarration(NarrationElementOutput var1) {
               var1.add(NarratedElementType.TITLE, CategoryEntry.this.name);
            }
         });
      }
   }

   @OnlyIn(Dist.CLIENT)
   public abstract static class Entry extends ContainerObjectSelectionList.Entry<KeyBindsList.Entry> {
      abstract void refreshEntry();
   }

   @OnlyIn(Dist.CLIENT)
   public class KeyEntry extends KeyBindsList.Entry {
      private static final Component RESET_BUTTON_TITLE = Component.translatable("controls.reset");
      private static final int PADDING = 10;
      private final KeyMapping key;
      private final Component name;
      private final Button changeButton;
      private final Button resetButton;
      private boolean hasCollision = false;

      @Override
      public List<? extends GuiEventListener> children() {
         return ImmutableList.of(this.changeButton, this.resetButton);
      }

      @Override
      public void render(
         GuiGraphics arg0_m0c6ad58767eed16d,
         int arg1_m0c6ad58767eed16d,
         int arg2_m0c6ad58767eed16d,
         int arg3_m0c6ad58767eed16d,
         int arg4_m0c6ad58767eed16d,
         int arg5_m0c6ad58767eed16d,
         int arg6_m0c6ad58767eed16d,
         int arg7_m0c6ad58767eed16d,
         boolean arg8_m0c6ad58767eed16d,
         float arg9_m0c6ad58767eed16d
      ) {
         int local11_1_m0c6ad58767eed16d = KeyBindsList.this.scrollBarX() - this.resetButton.getWidth() - 10;
         int local12_2_m0c6ad58767eed16d = arg2_m0c6ad58767eed16d - 2;
         this.resetButton.setPosition(local11_1_m0c6ad58767eed16d, local12_2_m0c6ad58767eed16d);
         this.resetButton.render(arg0_m0c6ad58767eed16d, arg6_m0c6ad58767eed16d, arg7_m0c6ad58767eed16d, arg9_m0c6ad58767eed16d);
         int local13_3_m0c6ad58767eed16d = local11_1_m0c6ad58767eed16d - 5 - this.changeButton.getWidth();
         this.changeButton.setPosition(local13_3_m0c6ad58767eed16d, local12_2_m0c6ad58767eed16d);
         this.changeButton.render(arg0_m0c6ad58767eed16d, arg6_m0c6ad58767eed16d, arg7_m0c6ad58767eed16d, arg9_m0c6ad58767eed16d);
         arg0_m0c6ad58767eed16d.drawString(
            KeyBindsList.this.minecraft.font, this.name, arg3_m0c6ad58767eed16d, arg2_m0c6ad58767eed16d + arg5_m0c6ad58767eed16d / 2 - 4, -1
         );
         if (this.hasCollision) {
            int local14_4_m0c6ad58767eed16d = 3;
            int local15_5_m0c6ad58767eed16d = this.changeButton.getX() - 6;
            arg0_m0c6ad58767eed16d.fill(
               local15_5_m0c6ad58767eed16d,
               arg2_m0c6ad58767eed16d - 1,
               local15_5_m0c6ad58767eed16d + 3,
               arg2_m0c6ad58767eed16d + arg5_m0c6ad58767eed16d,
               -65536
            );
         }
      }

      @Override
      public List<? extends NarratableEntry> narratables() {
         return ImmutableList.of(this.changeButton, this.resetButton);
      }

      KeyEntry(KeyMapping arg1_maad9e2a9286e69a2, Component arg2_maad9e2a9286e69a2) {
         this.key = arg1_maad9e2a9286e69a2;
         this.name = arg2_maad9e2a9286e69a2;
         this.changeButton = Button.builder(arg2_maad9e2a9286e69a2, arg1_m411203dd5ea4f403 -> {
               KeyBindsList.this.keyBindsScreen.selectedKey = arg1_maad9e2a9286e69a2;
               KeyBindsList.this.resetMappingAndUpdateButtons();
            })
            .bounds(0, 0, 75, 20)
            .createNarration(
               arg2_me09fb5aa157b3c9f -> arg1_maad9e2a9286e69a2.isUnbound()
                  ? Component.translatable("narrator.controls.unbound", arg2_maad9e2a9286e69a2)
                  : Component.translatable("narrator.controls.bound", arg2_maad9e2a9286e69a2, arg2_me09fb5aa157b3c9f.get())
            )
            .build();
         this.resetButton = Button.builder(RESET_BUTTON_TITLE, arg1_m435f6e1f5c8b7624 -> {
            arg1_maad9e2a9286e69a2.setKey(arg1_maad9e2a9286e69a2.getDefaultKey());
            KeyBindsList.this.resetMappingAndUpdateButtons();
         }).bounds(0, 0, 50, 20).createNarration(arg1_mf030d89d7aaba857 -> Component.translatable("narrator.controls.reset", arg2_maad9e2a9286e69a2)).build();
         this.refreshEntry();
      }

      @Override
      protected void refreshEntry() {
         this.changeButton.setMessage(this.key.getTranslatedKeyMessage());
         this.resetButton.active = !this.key.isDefault();
         this.hasCollision = false;
         MutableComponent local1_3_ma9198b6d547953da = Component.empty();
         if (!this.key.isUnbound()) {
            for (KeyMapping local5_5_ma9198b6d547953da : KeyBindsList.this.minecraft.options.keyMappings) {
               if (local5_5_ma9198b6d547953da != this.key && this.key.same(local5_5_ma9198b6d547953da)) {
                  if (this.hasCollision) {
                     local1_3_ma9198b6d547953da.append(", ");
                  }

                  this.hasCollision = true;
                  local1_3_ma9198b6d547953da.append(Component.translatable(local5_5_ma9198b6d547953da.getName()));
               }
            }
         }

         if (this.hasCollision) {
            this.changeButton
               .setMessage(
                  Component.literal("[ ")
                     .append(this.changeButton.getMessage().copy().withStyle(ChatFormatting.WHITE))
                     .append(" ]")
                     .withStyle(ChatFormatting.RED)
               );
            this.changeButton.setTooltip(Tooltip.create(Component.translatable("controls.keybinds.duplicateKeybinds", local1_3_ma9198b6d547953da)));
         } else {
            this.changeButton.setTooltip(null);
         }

         if (KeyBindsList.this.keyBindsScreen.selectedKey == this.key) {
            this.changeButton
               .setMessage(
                  Component.literal("> ")
                     .append(this.changeButton.getMessage().copy().withStyle(ChatFormatting.WHITE, ChatFormatting.UNDERLINE))
                     .append(" <")
                     .withStyle(ChatFormatting.YELLOW)
               );
         }
      }
   }
}
