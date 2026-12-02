package net.minecraft.client.gui.screens.advancements;

import com.google.common.collect.Lists;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.advancements.AdvancementNode;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.advancements.DisplayInfo;
import net.minecraft.client.Minecraft;
import net.minecraft.client.StringSplitter;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class AdvancementWidget {
   private static final ResourceLocation TITLE_BOX_SPRITE = ResourceLocation.withDefaultNamespace("advancements/title_box");
   private static final int HEIGHT = 26;
   private static final int BOX_X = 0;
   private static final int BOX_WIDTH = 200;
   private static final int FRAME_WIDTH = 26;
   private static final int ICON_X = 8;
   private static final int ICON_Y = 5;
   private static final int ICON_WIDTH = 26;
   private static final int TITLE_PADDING_LEFT = 3;
   private static final int TITLE_PADDING_RIGHT = 5;
   private static final int TITLE_X = 32;
   private static final int TITLE_PADDING_TOP = 9;
   private static final int TITLE_PADDING_BOTTOM = 8;
   private static final int TITLE_MAX_WIDTH = 163;
   private static final int TITLE_MIN_WIDTH = 80;
   private static final int[] TEST_SPLIT_OFFSETS = new int[]{0, 10, -10, 25, -25};
   private final AdvancementTab tab;
   private final AdvancementNode advancementNode;
   private final DisplayInfo display;
   private final List<FormattedCharSequence> titleLines;
   private final int width;
   private final List<FormattedCharSequence> description;
   private final Minecraft minecraft;
   @Nullable
   private AdvancementWidget parent;
   private final List<AdvancementWidget> children = Lists.newArrayList();
   @Nullable
   private AdvancementProgress progress;
   private final int x;
   private final int y;

   @Nullable
   private AdvancementWidget getFirstVisibleParent(AdvancementNode arg0_m6f6c807578f988b4) {
      do {
         arg0_m6f6c807578f988b4 = arg0_m6f6c807578f988b4.parent();
      } while (arg0_m6f6c807578f988b4 != null && arg0_m6f6c807578f988b4.advancement().display().isEmpty());

      return arg0_m6f6c807578f988b4 != null && !arg0_m6f6c807578f988b4.advancement().display().isEmpty()
         ? this.tab.getWidget(arg0_m6f6c807578f988b4.holder())
         : null;
   }

   private static float getMaxWidth(StringSplitter arg0_m602954d5a0af0ec7, List<FormattedText> arg1_m602954d5a0af0ec7) {
      return (float)arg1_m602954d5a0af0ec7.stream().mapToDouble(arg0_m602954d5a0af0ec7::stringWidth).max().orElse(0.0);
   }

   public boolean isMouseOver(int arg0_m7c3cb2eeb4bb168e, int arg1_m7c3cb2eeb4bb168e, int arg2_m7c3cb2eeb4bb168e, int arg3_m7c3cb2eeb4bb168e) {
      if (!this.display.isHidden() || this.progress != null && this.progress.isDone()) {
         int local5_2_m7c3cb2eeb4bb168e = arg0_m7c3cb2eeb4bb168e + this.x;
         int local6_3_m7c3cb2eeb4bb168e = local5_2_m7c3cb2eeb4bb168e + 26;
         int local7_4_m7c3cb2eeb4bb168e = arg1_m7c3cb2eeb4bb168e + this.y;
         int local8_5_m7c3cb2eeb4bb168e = local7_4_m7c3cb2eeb4bb168e + 26;
         return arg2_m7c3cb2eeb4bb168e >= local5_2_m7c3cb2eeb4bb168e
            && arg2_m7c3cb2eeb4bb168e <= local6_3_m7c3cb2eeb4bb168e
            && arg3_m7c3cb2eeb4bb168e >= local7_4_m7c3cb2eeb4bb168e
            && arg3_m7c3cb2eeb4bb168e <= local8_5_m7c3cb2eeb4bb168e;
      } else {
         return false;
      }
   }

   public void draw(GuiGraphics arg0_mda35ee3be9debf79, int arg1_mda35ee3be9debf79, int arg2_mda35ee3be9debf79) {
      if (!this.display.isHidden() || this.progress != null && this.progress.isDone()) {
         float local4_4_mda35ee3be9debf79 = this.progress == null ? 0.0F : this.progress.getPercent();
         AdvancementWidgetType local5_5_mda35ee3be9debf79;
         if (local4_4_mda35ee3be9debf79 >= 1.0F) {
            local5_5_mda35ee3be9debf79 = AdvancementWidgetType.OBTAINED;
         } else {
            local5_5_mda35ee3be9debf79 = AdvancementWidgetType.UNOBTAINED;
         }

         arg0_mda35ee3be9debf79.blitSprite(
            RenderType::guiTextured,
            local5_5_mda35ee3be9debf79.frameSprite(this.display.getType()),
            arg1_mda35ee3be9debf79 + this.x + 3,
            arg2_mda35ee3be9debf79 + this.y,
            26,
            26
         );
         arg0_mda35ee3be9debf79.renderFakeItem(this.display.getIcon(), arg1_mda35ee3be9debf79 + this.x + 8, arg2_mda35ee3be9debf79 + this.y + 5);
      }

      for (AdvancementWidget local5_10_mda35ee3be9debf79 : this.children) {
         local5_10_mda35ee3be9debf79.draw(arg0_mda35ee3be9debf79, arg1_mda35ee3be9debf79, arg2_mda35ee3be9debf79);
      }
   }

   private List<FormattedText> findOptimalLines(Component arg0_m7741d1af39bc65d7, int arg1_m7741d1af39bc65d7) {
      StringSplitter local3_1_m7741d1af39bc65d7 = this.minecraft.font.getSplitter();
      List<FormattedText> local4_2_m7741d1af39bc65d7 = null;
      float local5_3_m7741d1af39bc65d7 = Float.MAX_VALUE;

      for (int local9_5_m7741d1af39bc65d7 : TEST_SPLIT_OFFSETS) {
         List<FormattedText> local10_6_m7741d1af39bc65d7 = local3_1_m7741d1af39bc65d7.splitLines(
            arg0_m7741d1af39bc65d7, arg1_m7741d1af39bc65d7 - local9_5_m7741d1af39bc65d7, Style.EMPTY
         );
         float local11_7_m7741d1af39bc65d7 = Math.abs(getMaxWidth(local3_1_m7741d1af39bc65d7, local10_6_m7741d1af39bc65d7) - arg1_m7741d1af39bc65d7);
         if (local11_7_m7741d1af39bc65d7 <= 10.0F) {
            return local10_6_m7741d1af39bc65d7;
         }

         if (local11_7_m7741d1af39bc65d7 < local5_3_m7741d1af39bc65d7) {
            local5_3_m7741d1af39bc65d7 = local11_7_m7741d1af39bc65d7;
            local4_2_m7741d1af39bc65d7 = local10_6_m7741d1af39bc65d7;
         }
      }

      return local4_2_m7741d1af39bc65d7;
   }

   public void attachToParent() {
      if (this.parent == null && this.advancementNode.parent() != null) {
         this.parent = this.getFirstVisibleParent(this.advancementNode);
         if (this.parent != null) {
            this.parent.addChild(this);
         }
      }
   }

   public AdvancementWidget(
      AdvancementTab arg0_mc5eb87afc963cf9f, Minecraft arg1_mc5eb87afc963cf9f, AdvancementNode arg2_mc5eb87afc963cf9f, DisplayInfo arg3_mc5eb87afc963cf9f
   ) {
      this.tab = arg0_mc5eb87afc963cf9f;
      this.advancementNode = arg2_mc5eb87afc963cf9f;
      this.display = arg3_mc5eb87afc963cf9f;
      this.minecraft = arg1_mc5eb87afc963cf9f;
      this.titleLines = arg1_mc5eb87afc963cf9f.font.split(arg3_mc5eb87afc963cf9f.getTitle(), 163);
      this.x = Mth.floor(arg3_mc5eb87afc963cf9f.getX() * 28.0F);
      this.y = Mth.floor(arg3_mc5eb87afc963cf9f.getY() * 27.0F);
      int local5_1_mc5eb87afc963cf9f = Math.max(this.titleLines.stream().mapToInt(arg1_mc5eb87afc963cf9f.font::width).max().orElse(0), 80);
      int local6_2_mc5eb87afc963cf9f = this.getMaxProgressWidth();
      int local7_3_mc5eb87afc963cf9f = 29 + local5_1_mc5eb87afc963cf9f + local6_2_mc5eb87afc963cf9f;
      this.description = Language.getInstance()
         .getVisualOrder(
            this.findOptimalLines(
               ComponentUtils.mergeStyles(
                  arg3_mc5eb87afc963cf9f.getDescription().copy(), Style.EMPTY.withColor(arg3_mc5eb87afc963cf9f.getType().getChatColor())
               ),
               local7_3_mc5eb87afc963cf9f
            )
         );

      for (FormattedCharSequence local9_5_mc5eb87afc963cf9f : this.description) {
         local7_3_mc5eb87afc963cf9f = Math.max(local7_3_mc5eb87afc963cf9f, arg1_mc5eb87afc963cf9f.font.width(local9_5_mc5eb87afc963cf9f));
      }

      this.width = local7_3_mc5eb87afc963cf9f + 3 + 5;
   }

   private void drawMultilineText(
      GuiGraphics arg0_m190b25126a8b445e,
      List<FormattedCharSequence> arg1_m190b25126a8b445e,
      int arg2_m190b25126a8b445e,
      int arg3_m190b25126a8b445e,
      int arg4_m190b25126a8b445e
   ) {
      Font local6_1_m190b25126a8b445e = this.minecraft.font;

      for (int local7_2_m190b25126a8b445e = 0; local7_2_m190b25126a8b445e < arg1_m190b25126a8b445e.size(); local7_2_m190b25126a8b445e++) {
         arg0_m190b25126a8b445e.drawString(
            local6_1_m190b25126a8b445e,
            arg1_m190b25126a8b445e.get(local7_2_m190b25126a8b445e),
            arg2_m190b25126a8b445e,
            arg3_m190b25126a8b445e + local7_2_m190b25126a8b445e * 9,
            arg4_m190b25126a8b445e
         );
      }
   }

   public void drawConnectivity(GuiGraphics arg0_m704c885b9bd1cc48, int arg1_m704c885b9bd1cc48, int arg2_m704c885b9bd1cc48, boolean arg3_m704c885b9bd1cc48) {
      if (this.parent != null) {
         int local5_1_m704c885b9bd1cc48 = arg1_m704c885b9bd1cc48 + this.parent.x + 13;
         int local6_2_m704c885b9bd1cc48 = arg1_m704c885b9bd1cc48 + this.parent.x + 26 + 4;
         int local7_3_m704c885b9bd1cc48 = arg2_m704c885b9bd1cc48 + this.parent.y + 13;
         int local8_4_m704c885b9bd1cc48 = arg1_m704c885b9bd1cc48 + this.x + 13;
         int local9_5_m704c885b9bd1cc48 = arg2_m704c885b9bd1cc48 + this.y + 13;
         int local10_8_m704c885b9bd1cc48 = arg3_m704c885b9bd1cc48 ? -16777216 : -1;
         if (arg3_m704c885b9bd1cc48) {
            arg0_m704c885b9bd1cc48.hLine(local6_2_m704c885b9bd1cc48, local5_1_m704c885b9bd1cc48, local7_3_m704c885b9bd1cc48 - 1, local10_8_m704c885b9bd1cc48);
            arg0_m704c885b9bd1cc48.hLine(local6_2_m704c885b9bd1cc48 + 1, local5_1_m704c885b9bd1cc48, local7_3_m704c885b9bd1cc48, local10_8_m704c885b9bd1cc48);
            arg0_m704c885b9bd1cc48.hLine(local6_2_m704c885b9bd1cc48, local5_1_m704c885b9bd1cc48, local7_3_m704c885b9bd1cc48 + 1, local10_8_m704c885b9bd1cc48);
            arg0_m704c885b9bd1cc48.hLine(
               local8_4_m704c885b9bd1cc48, local6_2_m704c885b9bd1cc48 - 1, local9_5_m704c885b9bd1cc48 - 1, local10_8_m704c885b9bd1cc48
            );
            arg0_m704c885b9bd1cc48.hLine(local8_4_m704c885b9bd1cc48, local6_2_m704c885b9bd1cc48 - 1, local9_5_m704c885b9bd1cc48, local10_8_m704c885b9bd1cc48);
            arg0_m704c885b9bd1cc48.hLine(
               local8_4_m704c885b9bd1cc48, local6_2_m704c885b9bd1cc48 - 1, local9_5_m704c885b9bd1cc48 + 1, local10_8_m704c885b9bd1cc48
            );
            arg0_m704c885b9bd1cc48.vLine(local6_2_m704c885b9bd1cc48 - 1, local9_5_m704c885b9bd1cc48, local7_3_m704c885b9bd1cc48, local10_8_m704c885b9bd1cc48);
            arg0_m704c885b9bd1cc48.vLine(local6_2_m704c885b9bd1cc48 + 1, local9_5_m704c885b9bd1cc48, local7_3_m704c885b9bd1cc48, local10_8_m704c885b9bd1cc48);
         } else {
            arg0_m704c885b9bd1cc48.hLine(local6_2_m704c885b9bd1cc48, local5_1_m704c885b9bd1cc48, local7_3_m704c885b9bd1cc48, local10_8_m704c885b9bd1cc48);
            arg0_m704c885b9bd1cc48.hLine(local8_4_m704c885b9bd1cc48, local6_2_m704c885b9bd1cc48, local9_5_m704c885b9bd1cc48, local10_8_m704c885b9bd1cc48);
            arg0_m704c885b9bd1cc48.vLine(local6_2_m704c885b9bd1cc48, local9_5_m704c885b9bd1cc48, local7_3_m704c885b9bd1cc48, local10_8_m704c885b9bd1cc48);
         }
      }

      for (AdvancementWidget local6_12_m704c885b9bd1cc48 : this.children) {
         local6_12_m704c885b9bd1cc48.drawConnectivity(arg0_m704c885b9bd1cc48, arg1_m704c885b9bd1cc48, arg2_m704c885b9bd1cc48, arg3_m704c885b9bd1cc48);
      }
   }

   public int getX() {
      return this.x;
   }

   public void addChild(AdvancementWidget arg0_m548cfe2115f795e5) {
      this.children.add(arg0_m548cfe2115f795e5);
   }

   private int getMaxProgressWidth() {
      int local1_1_m83af0dca3133f849 = this.advancementNode.advancement().requirements().size();
      if (local1_1_m83af0dca3133f849 <= 1) {
         return 0;
      }

      int local2_3_m83af0dca3133f849 = 8;
      Component local3_4_m83af0dca3133f849 = Component.translatable("advancements.progress", local1_1_m83af0dca3133f849, local1_1_m83af0dca3133f849);
      return this.minecraft.font.width(local3_4_m83af0dca3133f849) + 8;
   }

   public int getY() {
      return this.y;
   }

   public void setProgress(AdvancementProgress arg0_m56b39de050d74508) {
      this.progress = arg0_m56b39de050d74508;
   }

   public void drawHover(
      GuiGraphics arg0_m03d21df18120cd21,
      int arg1_m03d21df18120cd21,
      int arg2_m03d21df18120cd21,
      float arg3_m03d21df18120cd21,
      int arg4_m03d21df18120cd21,
      int arg5_m03d21df18120cd21
   ) {
      Font local7_1_m03d21df18120cd21 = this.minecraft.font;
      int local8_2_m03d21df18120cd21 = 9 * this.titleLines.size() + 9 + 8;
      int local9_3_m03d21df18120cd21 = arg2_m03d21df18120cd21 + this.y + (26 - local8_2_m03d21df18120cd21) / 2;
      int local10_4_m03d21df18120cd21 = local9_3_m03d21df18120cd21 + local8_2_m03d21df18120cd21;
      int local11_5_m03d21df18120cd21 = this.description.size() * 9;
      int local12_6_m03d21df18120cd21 = 6 + local11_5_m03d21df18120cd21;
      boolean local13_9_m03d21df18120cd21 = arg4_m03d21df18120cd21 + arg1_m03d21df18120cd21 + this.x + this.width + 26 >= this.tab.getScreen().width;
      Component local14_12_m03d21df18120cd21 = this.progress == null ? null : this.progress.getProgressText();
      int local15_15_m03d21df18120cd21 = local14_12_m03d21df18120cd21 == null ? 0 : local7_1_m03d21df18120cd21.width(local14_12_m03d21df18120cd21);
      boolean local16_18_m03d21df18120cd21 = local10_4_m03d21df18120cd21 + local12_6_m03d21df18120cd21 >= 113;
      float local17_21_m03d21df18120cd21 = this.progress == null ? 0.0F : this.progress.getPercent();
      int local18_22_m03d21df18120cd21 = Mth.floor(local17_21_m03d21df18120cd21 * this.width);
      AdvancementWidgetType local19_23_m03d21df18120cd21;
      AdvancementWidgetType local20_24_m03d21df18120cd21;
      AdvancementWidgetType local21_25_m03d21df18120cd21;
      if (local17_21_m03d21df18120cd21 >= 1.0F) {
         local18_22_m03d21df18120cd21 = this.width / 2;
         local19_23_m03d21df18120cd21 = AdvancementWidgetType.OBTAINED;
         local20_24_m03d21df18120cd21 = AdvancementWidgetType.OBTAINED;
         local21_25_m03d21df18120cd21 = AdvancementWidgetType.OBTAINED;
      } else if (local18_22_m03d21df18120cd21 < 2) {
         local18_22_m03d21df18120cd21 = this.width / 2;
         local19_23_m03d21df18120cd21 = AdvancementWidgetType.UNOBTAINED;
         local20_24_m03d21df18120cd21 = AdvancementWidgetType.UNOBTAINED;
         local21_25_m03d21df18120cd21 = AdvancementWidgetType.UNOBTAINED;
      } else if (local18_22_m03d21df18120cd21 > this.width - 2) {
         local18_22_m03d21df18120cd21 = this.width / 2;
         local19_23_m03d21df18120cd21 = AdvancementWidgetType.OBTAINED;
         local20_24_m03d21df18120cd21 = AdvancementWidgetType.OBTAINED;
         local21_25_m03d21df18120cd21 = AdvancementWidgetType.UNOBTAINED;
      } else {
         local19_23_m03d21df18120cd21 = AdvancementWidgetType.OBTAINED;
         local20_24_m03d21df18120cd21 = AdvancementWidgetType.UNOBTAINED;
         local21_25_m03d21df18120cd21 = AdvancementWidgetType.UNOBTAINED;
      }

      int local22_38_m03d21df18120cd21 = this.width - local18_22_m03d21df18120cd21;
      int local23_39_m03d21df18120cd21;
      if (local13_9_m03d21df18120cd21) {
         local23_39_m03d21df18120cd21 = arg1_m03d21df18120cd21 + this.x - this.width + 26 + 6;
      } else {
         local23_39_m03d21df18120cd21 = arg1_m03d21df18120cd21 + this.x;
      }

      int local24_42_m03d21df18120cd21 = local8_2_m03d21df18120cd21 + local12_6_m03d21df18120cd21;
      if (!this.description.isEmpty()) {
         if (local16_18_m03d21df18120cd21) {
            arg0_m03d21df18120cd21.blitSprite(
               RenderType::guiTextured,
               TITLE_BOX_SPRITE,
               local23_39_m03d21df18120cd21,
               local10_4_m03d21df18120cd21 - local24_42_m03d21df18120cd21,
               this.width,
               local24_42_m03d21df18120cd21
            );
         } else {
            arg0_m03d21df18120cd21.blitSprite(
               RenderType::guiTextured, TITLE_BOX_SPRITE, local23_39_m03d21df18120cd21, local9_3_m03d21df18120cd21, this.width, local24_42_m03d21df18120cd21
            );
         }
      }

      if (local19_23_m03d21df18120cd21 != local20_24_m03d21df18120cd21) {
         arg0_m03d21df18120cd21.blitSprite(
            RenderType::guiTextured,
            local19_23_m03d21df18120cd21.boxSprite(),
            200,
            local8_2_m03d21df18120cd21,
            0,
            0,
            local23_39_m03d21df18120cd21,
            local9_3_m03d21df18120cd21,
            local18_22_m03d21df18120cd21,
            local8_2_m03d21df18120cd21
         );
         arg0_m03d21df18120cd21.blitSprite(
            RenderType::guiTextured,
            local20_24_m03d21df18120cd21.boxSprite(),
            200,
            local8_2_m03d21df18120cd21,
            200 - local22_38_m03d21df18120cd21,
            0,
            local23_39_m03d21df18120cd21 + local18_22_m03d21df18120cd21,
            local9_3_m03d21df18120cd21,
            local22_38_m03d21df18120cd21,
            local8_2_m03d21df18120cd21
         );
      } else {
         arg0_m03d21df18120cd21.blitSprite(
            RenderType::guiTextured,
            local19_23_m03d21df18120cd21.boxSprite(),
            local23_39_m03d21df18120cd21,
            local9_3_m03d21df18120cd21,
            this.width,
            local8_2_m03d21df18120cd21
         );
      }

      arg0_m03d21df18120cd21.blitSprite(
         RenderType::guiTextured,
         local21_25_m03d21df18120cd21.frameSprite(this.display.getType()),
         arg1_m03d21df18120cd21 + this.x + 3,
         arg2_m03d21df18120cd21 + this.y,
         26,
         26
      );
      int local25_47_m03d21df18120cd21 = local23_39_m03d21df18120cd21 + 5;
      if (local13_9_m03d21df18120cd21) {
         this.drawMultilineText(arg0_m03d21df18120cd21, this.titleLines, local25_47_m03d21df18120cd21, local9_3_m03d21df18120cd21 + 9, -1);
         if (local14_12_m03d21df18120cd21 != null) {
            arg0_m03d21df18120cd21.drawString(
               local7_1_m03d21df18120cd21,
               local14_12_m03d21df18120cd21,
               arg1_m03d21df18120cd21 + this.x - local15_15_m03d21df18120cd21,
               local9_3_m03d21df18120cd21 + 9,
               -1
            );
         }
      } else {
         this.drawMultilineText(arg0_m03d21df18120cd21, this.titleLines, arg1_m03d21df18120cd21 + this.x + 32, local9_3_m03d21df18120cd21 + 9, -1);
         if (local14_12_m03d21df18120cd21 != null) {
            arg0_m03d21df18120cd21.drawString(
               local7_1_m03d21df18120cd21,
               local14_12_m03d21df18120cd21,
               arg1_m03d21df18120cd21 + this.x + this.width - local15_15_m03d21df18120cd21 - 5,
               local9_3_m03d21df18120cd21 + 9,
               -1
            );
         }
      }

      if (local16_18_m03d21df18120cd21) {
         this.drawMultilineText(
            arg0_m03d21df18120cd21, this.description, local25_47_m03d21df18120cd21, local9_3_m03d21df18120cd21 - local11_5_m03d21df18120cd21 + 1, -16711936
         );
      } else {
         this.drawMultilineText(arg0_m03d21df18120cd21, this.description, local25_47_m03d21df18120cd21, local10_4_m03d21df18120cd21, -16711936);
      }

      arg0_m03d21df18120cd21.renderFakeItem(this.display.getIcon(), arg1_m03d21df18120cd21 + this.x + 8, arg2_m03d21df18120cd21 + this.y + 5);
   }

   public int getWidth() {
      return this.width;
   }
}
