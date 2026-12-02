package net.minecraft.client.gui.layouts;

import java.util.function.Consumer;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class HeaderAndFooterLayout implements Layout {
   public static final int DEFAULT_HEADER_AND_FOOTER_HEIGHT = 33;
   private static final int CONTENT_MARGIN_TOP = 30;
   private final FrameLayout headerFrame = new FrameLayout();
   private final FrameLayout footerFrame = new FrameLayout();
   private final FrameLayout contentsFrame = new FrameLayout();
   private final Screen screen;
   private int headerHeight;
   private int footerHeight;

   @Override
   public int getHeight() {
      return this.screen.height;
   }

   public HeaderAndFooterLayout(Screen arg0_m245c4d32af5aaa61, int arg1_m245c4d32af5aaa61, int arg2_m245c4d32af5aaa61) {
      this.screen = arg0_m245c4d32af5aaa61;
      this.headerHeight = arg1_m245c4d32af5aaa61;
      this.footerHeight = arg2_m245c4d32af5aaa61;
      this.headerFrame.defaultChildLayoutSetting().align(0.5F, 0.5F);
      this.footerFrame.defaultChildLayoutSetting().align(0.5F, 0.5F);
   }

   public void setFooterHeight(int arg0_m5975d94a985443dc) {
      this.footerHeight = arg0_m5975d94a985443dc;
   }

   public void addTitleHeader(Component arg0_m99cd1f8107e92803, Font arg1_m99cd1f8107e92803) {
      this.headerFrame.addChild(new StringWidget(arg0_m99cd1f8107e92803, arg1_m99cd1f8107e92803));
   }

   @Override
   public int getY() {
      return 0;
   }

   public int getFooterHeight() {
      return this.footerHeight;
   }

   @Override
   public void arrangeElements() {
      int local1_1_m6243f9b810ffd41b = this.getHeaderHeight();
      int local2_2_m6243f9b810ffd41b = this.getFooterHeight();
      this.headerFrame.setMinWidth(this.screen.width);
      this.headerFrame.setMinHeight(local1_1_m6243f9b810ffd41b);
      this.headerFrame.setPosition(0, 0);
      this.headerFrame.arrangeElements();
      this.footerFrame.setMinWidth(this.screen.width);
      this.footerFrame.setMinHeight(local2_2_m6243f9b810ffd41b);
      this.footerFrame.arrangeElements();
      this.footerFrame.setY(this.screen.height - local2_2_m6243f9b810ffd41b);
      this.contentsFrame.setMinWidth(this.screen.width);
      this.contentsFrame.arrangeElements();
      int local3_3_m6243f9b810ffd41b = local1_1_m6243f9b810ffd41b + 30;
      int local4_4_m6243f9b810ffd41b = this.screen.height - local2_2_m6243f9b810ffd41b - this.contentsFrame.getHeight();
      this.contentsFrame.setPosition(0, Math.min(local3_3_m6243f9b810ffd41b, local4_4_m6243f9b810ffd41b));
   }

   public int getHeaderHeight() {
      return this.headerHeight;
   }

   @Override
   public void setY(int arg0_m5fd1a263820b04b2) {
   }

   public <T extends LayoutElement> T addToHeader(T arg0_mec3e3d6e3b7a0636) {
      return this.headerFrame.addChild(arg0_mec3e3d6e3b7a0636);
   }

   public HeaderAndFooterLayout(Screen arg0_mdb8335952d079be8, int arg1_mdb8335952d079be8) {
      this(arg0_mdb8335952d079be8, arg1_mdb8335952d079be8, arg1_mdb8335952d079be8);
   }

   @Override
   public void setX(int arg0_me1f9728b9c6b8267) {
   }

   public <T extends LayoutElement> T addToFooter(T arg0_m432766b675185512, Consumer<LayoutSettings> arg1_m432766b675185512) {
      return this.footerFrame.addChild(arg0_m432766b675185512, arg1_m432766b675185512);
   }

   public <T extends LayoutElement> T addToContents(T arg0_me5c926cd494e68d2, Consumer<LayoutSettings> arg1_me5c926cd494e68d2) {
      return this.contentsFrame.addChild(arg0_me5c926cd494e68d2, arg1_me5c926cd494e68d2);
   }

   public <T extends LayoutElement> T addToHeader(T arg0_md4e11667b0e67464, Consumer<LayoutSettings> arg1_md4e11667b0e67464) {
      return this.headerFrame.addChild(arg0_md4e11667b0e67464, arg1_md4e11667b0e67464);
   }

   public int getContentHeight() {
      return this.screen.height - this.getHeaderHeight() - this.getFooterHeight();
   }

   @Override
   public void visitChildren(Consumer<LayoutElement> arg0_m65cb8366779a847a) {
      this.headerFrame.visitChildren(arg0_m65cb8366779a847a);
      this.contentsFrame.visitChildren(arg0_m65cb8366779a847a);
      this.footerFrame.visitChildren(arg0_m65cb8366779a847a);
   }

   public void setHeaderHeight(int arg0_m7219a0f426da9ff2) {
      this.headerHeight = arg0_m7219a0f426da9ff2;
   }

   public <T extends LayoutElement> T addToFooter(T arg0_m0f3b6dfd952c95f2) {
      return this.footerFrame.addChild(arg0_m0f3b6dfd952c95f2);
   }

   @Override
   public int getWidth() {
      return this.screen.width;
   }

   public HeaderAndFooterLayout(Screen arg0_md1eafb0788d4a6c9) {
      this(arg0_md1eafb0788d4a6c9, 33);
   }

   @Override
   public int getX() {
      return 0;
   }

   public <T extends LayoutElement> T addToContents(T arg0_m10c9f5437ae15a33) {
      return this.contentsFrame.addChild(arg0_m10c9f5437ae15a33);
   }
}
