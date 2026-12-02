package net.minecraft.client.gui.components;

import java.time.Duration;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.layouts.LayoutElement;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import sg.UiMotion;
import sg.TextWipeTransition;
import sg.UiRenderer;
import sg.VanillaUiSkinRenderer;

@OnlyIn(Dist.CLIENT)
public abstract class AbstractWidget implements LayoutElement, NarratableEntry, GuiEventListener, Renderable {
   private static final double PERIOD_PER_SCROLLED_PIXEL = 0.5;
   private static final double MIN_SCROLL_PERIOD = 3.0;
   protected int width;
   protected int height;
   public int x;
   private int y;
   private Component message;
   protected boolean isHovered;
   public boolean active = true;
   public boolean visible = true;
   protected float alpha = 1.0F;
   public float britvaHover;
   public int britvaRow;
   public float britvaSwitch = -1.0F;
   public final sg.TextWipeTransition britvaValueSwap = new sg.TextWipeTransition();
   public final sg.UiMotion.Spring britvaHoverMotion = new sg.UiMotion.Spring(sg.UiMotion.STANDARD_CURVE, 0.0F);
   public final sg.UiMotion.Spring britvaSwitchMotion = new sg.UiMotion.Spring(sg.UiMotion.ELASTIC_CURVE);
   private int tabOrderGroup;
   private boolean focused;
   private final WidgetTooltipHolder tooltip = new WidgetTooltipHolder();

   @Override
   public int getX() {
      return this.x;
   }

   @Override
   public boolean isFocused() {
      return this.focused;
   }

   @Override
   public final void render(GuiGraphics arg0_md33387626dfe49f6, int arg1_md33387626dfe49f6, int arg2_md33387626dfe49f6, float arg3_md33387626dfe49f6) {
      if (this.visible) {
         this.isHovered = arg0_md33387626dfe49f6.containsPointInScissor(arg1_md33387626dfe49f6, arg2_md33387626dfe49f6)
            && arg1_md33387626dfe49f6 >= this.getX()
            && arg2_md33387626dfe49f6 >= this.getY()
            && arg1_md33387626dfe49f6 < this.getX() + this.width
            && arg2_md33387626dfe49f6 < this.getY() + this.height;
         this.renderWidget(arg0_md33387626dfe49f6, arg1_md33387626dfe49f6, arg2_md33387626dfe49f6, arg3_md33387626dfe49f6);
         if (sg.VanillaUiSkinRenderer.isActive()) {
            sg.UiRenderer.setImageBlur(0.0F);
         }

         this.tooltip.refreshTooltipForNextRenderPass(this.isHovered(), this.isFocused(), this.getRectangle());
      }
   }

   @Override
   public ScreenRectangle getRectangle() {
      return LayoutElement.super.getRectangle();
   }

   public static MutableComponent wrapDefaultNarrationMessage(Component arg0_mb54a3e61f1bc5fb1) {
      return Component.translatable("gui.narrate.button", arg0_mb54a3e61f1bc5fb1);
   }

   @Override
   public void setX(int arg0_mcd81675f0930d4b9) {
      this.x = arg0_mcd81675f0930d4b9;
   }

   @Nullable
   @Override
   public ComponentPath nextFocusPath(FocusNavigationEvent arg0_m3ddbf8e5ed13a952) {
      if (this.active && this.visible) {
         return !this.isFocused() ? ComponentPath.leaf(this) : null;
      } else {
         return null;
      }
   }

   @Override
   public boolean mouseClicked(double arg0_m2fe3c0ca183b2a91, double arg1_m2fe3c0ca183b2a91, int arg2_m2fe3c0ca183b2a91) {
      if (this.active && this.visible) {
         if (this.isValidClickButton(arg2_m2fe3c0ca183b2a91)) {
            boolean local6_1_m2fe3c0ca183b2a91 = this.isMouseOver(arg0_m2fe3c0ca183b2a91, arg1_m2fe3c0ca183b2a91);
            if (local6_1_m2fe3c0ca183b2a91) {
               this.playDownSound(Minecraft.getInstance().getSoundManager());
               this.onClick(arg0_m2fe3c0ca183b2a91, arg1_m2fe3c0ca183b2a91);
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   @Override
   public void setY(int arg0_m1cb52d31244bd24d) {
      this.y = arg0_m1cb52d31244bd24d;
   }

   public void onClick(double arg0_m5f0aaf2b1f3f0ad6, double arg1_m5f0aaf2b1f3f0ad6) {
   }

   protected boolean isValidClickButton(int arg0_m21a7c55d39a5b86d) {
      return arg0_m21a7c55d39a5b86d == 0;
   }

   @Override
   public boolean mouseReleased(double arg0_m085b1135fe0346b7, double arg1_m085b1135fe0346b7, int arg2_m085b1135fe0346b7) {
      if (this.isValidClickButton(arg2_m085b1135fe0346b7)) {
         this.onRelease(arg0_m085b1135fe0346b7, arg1_m085b1135fe0346b7);
         return true;
      } else {
         return false;
      }
   }

   public void setTooltip(@Nullable Tooltip arg0_md0a92da8448ca5a8) {
      this.tooltip.set(arg0_md0a92da8448ca5a8);
   }

   public AbstractWidget(
      int arg0_m36f2e54eaee56744, int arg1_m36f2e54eaee56744, int arg2_m36f2e54eaee56744, int arg3_m36f2e54eaee56744, Component arg4_m36f2e54eaee56744
   ) {
      this.x = arg0_m36f2e54eaee56744;
      this.y = arg1_m36f2e54eaee56744;
      this.width = arg2_m36f2e54eaee56744;
      this.height = arg3_m36f2e54eaee56744;
      this.message = arg4_m36f2e54eaee56744;
   }

   protected void defaultButtonNarrationText(NarrationElementOutput arg0_m39e8a894e54e4efc) {
      arg0_m39e8a894e54e4efc.add(NarratedElementType.TITLE, this.createNarrationMessage());
      if (this.active) {
         if (this.isFocused()) {
            arg0_m39e8a894e54e4efc.add(NarratedElementType.USAGE, Component.translatable("narration.button.usage.focused"));
         } else {
            arg0_m39e8a894e54e4efc.add(NarratedElementType.USAGE, Component.translatable("narration.button.usage.hovered"));
         }
      }
   }

   protected void renderScrollingString(GuiGraphics arg0_md1a101fae5a9932f, Font arg1_md1a101fae5a9932f, int arg2_md1a101fae5a9932f, int arg3_md1a101fae5a9932f) {
      int local5_1_md1a101fae5a9932f = this.getX() + arg2_md1a101fae5a9932f;
      int local6_2_md1a101fae5a9932f = this.getX() + this.getWidth() - arg2_md1a101fae5a9932f;
      renderScrollingString(
         arg0_md1a101fae5a9932f,
         arg1_md1a101fae5a9932f,
         this.getMessage(),
         local5_1_md1a101fae5a9932f,
         this.getY(),
         local6_2_md1a101fae5a9932f,
         this.getY() + this.getHeight(),
         arg3_md1a101fae5a9932f
      );
   }

   protected static void renderScrollingString(
      GuiGraphics arg0_m8ce23c606409c5cd,
      Font arg1_m8ce23c606409c5cd,
      Component arg2_m8ce23c606409c5cd,
      int arg3_m8ce23c606409c5cd,
      int arg4_m8ce23c606409c5cd,
      int arg5_m8ce23c606409c5cd,
      int arg6_m8ce23c606409c5cd,
      int arg7_m8ce23c606409c5cd
   ) {
      renderScrollingString(
         arg0_m8ce23c606409c5cd,
         arg1_m8ce23c606409c5cd,
         arg2_m8ce23c606409c5cd,
         (arg3_m8ce23c606409c5cd + arg5_m8ce23c606409c5cd) / 2,
         arg3_m8ce23c606409c5cd,
         arg4_m8ce23c606409c5cd,
         arg5_m8ce23c606409c5cd,
         arg6_m8ce23c606409c5cd,
         arg7_m8ce23c606409c5cd
      );
   }

   public int getRight() {
      return this.getX() + this.getWidth();
   }

   public void setAlpha(float arg0_m1b79c9c490810519) {
      this.alpha = arg0_m1b79c9c490810519;
   }

   @Override
   public void setFocused(boolean arg0_ma049c263cfeb0bb2) {
      this.focused = arg0_ma049c263cfeb0bb2;
   }

   public void setWidth(int arg0_maaec499e58636bf8) {
      this.width = arg0_maaec499e58636bf8;
   }

   @Override
   public boolean isActive() {
      return this.visible && this.active;
   }

   public void setRectangle(int arg0_mee8c3663549b0b1b, int arg1_mee8c3663549b0b1b, int arg2_mee8c3663549b0b1b, int arg3_mee8c3663549b0b1b) {
      this.setSize(arg0_mee8c3663549b0b1b, arg1_mee8c3663549b0b1b);
      this.setPosition(arg2_mee8c3663549b0b1b, arg3_mee8c3663549b0b1b);
   }

   @Override
   public boolean mouseDragged(
      double arg0_m66d8d6791096a5c1, double arg1_m66d8d6791096a5c1, int arg2_m66d8d6791096a5c1, double arg3_m66d8d6791096a5c1, double arg4_m66d8d6791096a5c1
   ) {
      if (this.isValidClickButton(arg2_m66d8d6791096a5c1)) {
         this.onDrag(arg0_m66d8d6791096a5c1, arg1_m66d8d6791096a5c1, arg3_m66d8d6791096a5c1, arg4_m66d8d6791096a5c1);
         return true;
      } else {
         return false;
      }
   }

   @Override
   public NarratableEntry.NarrationPriority narrationPriority() {
      if (this.isFocused()) {
         return NarratableEntry.NarrationPriority.FOCUSED;
      } else {
         return this.isHovered ? NarratableEntry.NarrationPriority.HOVERED : NarratableEntry.NarrationPriority.NONE;
      }
   }

   @Override
   public int getY() {
      return this.y;
   }

   protected void onDrag(double arg0_m2059dde0c3738c37, double arg1_m2059dde0c3738c37, double arg2_m2059dde0c3738c37, double arg3_m2059dde0c3738c37) {
   }

   protected abstract void renderWidget(GuiGraphics var1, int var2, int var3, float var4);

   public void setTooltipDelay(Duration arg0_m1dcf07c4f61c5c87) {
      this.tooltip.setDelay(arg0_m1dcf07c4f61c5c87);
   }

   public void playDownSound(SoundManager arg0_m1c3b8fff36c15252) {
      playButtonClickSound(arg0_m1c3b8fff36c15252);
   }

   public Component getMessage() {
      return this.message;
   }

   @Override
   public boolean isMouseOver(double arg0_mec032233486b77aa, double arg1_mec032233486b77aa) {
      return this.active
         && this.visible
         && arg0_mec032233486b77aa >= this.getX()
         && arg1_mec032233486b77aa >= this.getY()
         && arg0_mec032233486b77aa < this.getRight()
         && arg1_mec032233486b77aa < this.getBottom();
   }

   @Override
   public final void updateNarration(NarrationElementOutput arg0_mb01d980bc4169a94) {
      this.updateWidgetNarration(arg0_mb01d980bc4169a94);
      this.tooltip.updateNarration(arg0_mb01d980bc4169a94);
   }

   protected abstract void updateWidgetNarration(NarrationElementOutput var1);

   @Nullable
   public Tooltip getTooltip() {
      return this.tooltip.get();
   }

   public void setMessage(Component arg0_m9a57c8a8a91fc498) {
      this.message = arg0_m9a57c8a8a91fc498;
   }

   @Override
   public int getWidth() {
      return this.width;
   }

   public static void playButtonClickSound(SoundManager arg0_m1e4b49064c962414) {
      if (Minecraft.getInstance().level != null) {
         arg0_m1e4b49064c962414.play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
      }
   }

   public void setTabOrderGroup(int arg0_m6ac5e122df70fd9e) {
      this.tabOrderGroup = arg0_m6ac5e122df70fd9e;
   }

   public void setHeight(int arg0_me30ae191e58a9487) {
      this.height = arg0_me30ae191e58a9487;
   }

   @Override
   public void visitWidgets(Consumer<AbstractWidget> arg0_m926f455c67f269ec) {
      arg0_m926f455c67f269ec.accept(this);
   }

   protected MutableComponent createNarrationMessage() {
      return wrapDefaultNarrationMessage(this.getMessage());
   }

   @Override
   public int getTabOrderGroup() {
      return this.tabOrderGroup;
   }

   public int getBottom() {
      return this.getY() + this.getHeight();
   }

   public void onRelease(double arg0_m3493697487948579, double arg1_m3493697487948579) {
   }

   public boolean isHoveredOrFocused() {
      return this.isHovered() || this.isFocused();
   }

   protected static void renderScrollingString(
      GuiGraphics arg0_mabeb8fa64a845215,
      Font arg1_mabeb8fa64a845215,
      Component arg2_mabeb8fa64a845215,
      int arg3_mabeb8fa64a845215,
      int arg4_mabeb8fa64a845215,
      int arg5_mabeb8fa64a845215,
      int arg6_mabeb8fa64a845215,
      int arg7_mabeb8fa64a845215,
      int arg8_mabeb8fa64a845215
   ) {
      if (sg.VanillaUiSkinRenderer.isActive()) {
         sg.VanillaUiSkinRenderer.drawComponentInBounds(
            arg2_mabeb8fa64a845215,
            arg4_mabeb8fa64a845215,
            arg5_mabeb8fa64a845215,
            arg6_mabeb8fa64a845215 - arg4_mabeb8fa64a845215,
            arg7_mabeb8fa64a845215 - arg5_mabeb8fa64a845215,
            arg8_mabeb8fa64a845215,
            0
         );
      } else {
         int local9_2_mabeb8fa64a845215 = arg1_mabeb8fa64a845215.width(arg2_mabeb8fa64a845215);
         int local10_3_mabeb8fa64a845215 = (arg5_mabeb8fa64a845215 + arg7_mabeb8fa64a845215 - 9) / 2 + 1;
         int local11_4_mabeb8fa64a845215 = arg6_mabeb8fa64a845215 - arg4_mabeb8fa64a845215;
         if (local9_2_mabeb8fa64a845215 > local11_4_mabeb8fa64a845215) {
            int local12_5_mabeb8fa64a845215 = local9_2_mabeb8fa64a845215 - local11_4_mabeb8fa64a845215;
            double local13_6_mabeb8fa64a845215 = Util.getMillis() / 1000.0;
            double local15_7_mabeb8fa64a845215 = Math.max(local12_5_mabeb8fa64a845215 * 0.5, 3.0);
            double local17_8_mabeb8fa64a845215 = Math.sin((Math.PI / 2) * Math.cos((Math.PI * 2) * local13_6_mabeb8fa64a845215 / local15_7_mabeb8fa64a845215))
                  / 2.0
               + 0.5;
            double local19_9_mabeb8fa64a845215 = Mth.lerp(local17_8_mabeb8fa64a845215, 0.0, local12_5_mabeb8fa64a845215);
            arg0_mabeb8fa64a845215.enableScissor(arg4_mabeb8fa64a845215, arg5_mabeb8fa64a845215, arg6_mabeb8fa64a845215, arg7_mabeb8fa64a845215);
            arg0_mabeb8fa64a845215.drawString(
               arg1_mabeb8fa64a845215,
               arg2_mabeb8fa64a845215,
               arg4_mabeb8fa64a845215 - (int)local19_9_mabeb8fa64a845215,
               local10_3_mabeb8fa64a845215,
               arg8_mabeb8fa64a845215
            );
            arg0_mabeb8fa64a845215.disableScissor();
         } else {
            int local12_12_mabeb8fa64a845215 = Mth.clamp(
               arg3_mabeb8fa64a845215, arg4_mabeb8fa64a845215 + local9_2_mabeb8fa64a845215 / 2, arg6_mabeb8fa64a845215 - local9_2_mabeb8fa64a845215 / 2
            );
            arg0_mabeb8fa64a845215.drawCenteredString(
               arg1_mabeb8fa64a845215, arg2_mabeb8fa64a845215, local12_12_mabeb8fa64a845215, local10_3_mabeb8fa64a845215, arg8_mabeb8fa64a845215
            );
         }
      }
   }

   @Override
   public int getHeight() {
      return this.height;
   }

   public void setSize(int arg0_m53b0f6c33e0de2b6, int arg1_m53b0f6c33e0de2b6) {
      this.width = arg0_m53b0f6c33e0de2b6;
      this.height = arg1_m53b0f6c33e0de2b6;
   }

   public boolean isHovered() {
      return this.isHovered;
   }

   public float britvaAlpha() {
      return this.alpha;
   }
}
