package net.minecraft.client.gui.components;

import com.google.common.collect.Lists;
import java.util.AbstractList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.navigation.ScreenDirection;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import sg.VanillaUiSkinRenderer;

@OnlyIn(Dist.CLIENT)
public abstract class AbstractSelectionList<E extends AbstractSelectionList.Entry<E>> extends AbstractContainerWidget {
   private static final ResourceLocation MENU_LIST_BACKGROUND = ResourceLocation.withDefaultNamespace("textures/gui/menu_list_background.png");
   private static final ResourceLocation INWORLD_MENU_LIST_BACKGROUND = ResourceLocation.withDefaultNamespace("textures/gui/inworld_menu_list_background.png");
   protected final Minecraft minecraft;
   protected final int itemHeight;
   private final List<E> children = new AbstractSelectionList.TrackedList();
   protected boolean centerListVertically = true;
   private boolean renderHeader;
   protected int headerHeight;
   @Nullable
   private E selected;
   @Nullable
   private E hovered;

   @Override
   public final List<E> children() {
      return this.children;
   }

   @Nullable
   protected E nextEntry(ScreenDirection arg0_m5bb797cfba55605b, Predicate<E> arg1_m5bb797cfba55605b, @Nullable E arg2_m5bb797cfba55605b) {
      int local4_6_m5bb797cfba55605b = switch (arg0_m5bb797cfba55605b) {
         case RIGHT, LEFT -> 0;
         case UP -> -1;
         case DOWN -> 1;
      };
      if (!this.children().isEmpty() && local4_6_m5bb797cfba55605b != 0) {
         int local5_9_m5bb797cfba55605b;
         if (arg2_m5bb797cfba55605b == null) {
            local5_9_m5bb797cfba55605b = local4_6_m5bb797cfba55605b > 0 ? 0 : this.children().size() - 1;
         } else {
            local5_9_m5bb797cfba55605b = this.children().indexOf(arg2_m5bb797cfba55605b) + local4_6_m5bb797cfba55605b;
         }

         for (int local6_12_m5bb797cfba55605b = local5_9_m5bb797cfba55605b;
            local6_12_m5bb797cfba55605b >= 0 && local6_12_m5bb797cfba55605b < this.children.size();
            local6_12_m5bb797cfba55605b += local4_6_m5bb797cfba55605b
         ) {
            E local7_13_m5bb797cfba55605b = this.children().get(local6_12_m5bb797cfba55605b);
            if (arg1_m5bb797cfba55605b.test(local7_13_m5bb797cfba55605b)) {
               return local7_13_m5bb797cfba55605b;
            }
         }
      }

      return null;
   }

   @Nullable
   protected E nextEntry(ScreenDirection arg0_m32c11a5c1f078036, Predicate<E> arg1_m32c11a5c1f078036) {
      return this.nextEntry(arg0_m32c11a5c1f078036, arg1_m32c11a5c1f078036, this.getSelected());
   }

   public void updateSizeAndPosition(int arg0_mc1fb0e2099d8f42b, int arg1_mc1fb0e2099d8f42b, int arg2_mc1fb0e2099d8f42b) {
      this.setSize(arg0_mc1fb0e2099d8f42b, arg1_mc1fb0e2099d8f42b);
      this.setPosition(0, arg2_mc1fb0e2099d8f42b);
      this.refreshScrollAmount();
   }

   protected int getItemCount() {
      return this.children().size();
   }

   @Nullable
   protected E remove(int arg0_m1dcff895ddae4425) {
      E local2_1_m1dcff895ddae4425 = this.children.get(arg0_m1dcff895ddae4425);
      return this.removeEntry(this.children.get(arg0_m1dcff895ddae4425)) ? local2_1_m1dcff895ddae4425 : null;
   }

   public AbstractSelectionList(
      Minecraft arg0_mceea2f4c46926da5,
      int arg1_mceea2f4c46926da5,
      int arg2_mceea2f4c46926da5,
      int arg3_mceea2f4c46926da5,
      int arg4_mceea2f4c46926da5,
      int arg5_mceea2f4c46926da5
   ) {
      this(arg0_mceea2f4c46926da5, arg1_mceea2f4c46926da5, arg2_mceea2f4c46926da5, arg3_mceea2f4c46926da5, arg4_mceea2f4c46926da5);
      this.renderHeader = true;
      this.headerHeight = arg5_mceea2f4c46926da5;
   }

   public int getRowWidth() {
      return 220;
   }

   @Override
   protected double scrollRate() {
      return this.itemHeight / 2.0;
   }

   @Override
   public NarratableEntry.NarrationPriority narrationPriority() {
      if (this.isFocused()) {
         return NarratableEntry.NarrationPriority.FOCUSED;
      } else {
         return this.hovered != null ? NarratableEntry.NarrationPriority.HOVERED : NarratableEntry.NarrationPriority.NONE;
      }
   }

   @Override
   protected int scrollBarX() {
      return this.getRowRight() + 6 + 2;
   }

   public void setSelected(@Nullable E arg0_m60a8223059d47583) {
      this.selected = arg0_m60a8223059d47583;
   }

   protected void renderListItems(GuiGraphics arg0_m83e71d9d35576474, int arg1_m83e71d9d35576474, int arg2_m83e71d9d35576474, float arg3_m83e71d9d35576474) {
      int local5_1_m83e71d9d35576474 = this.getRowLeft();
      int local6_2_m83e71d9d35576474 = this.getRowWidth();
      int local7_3_m83e71d9d35576474 = this.itemHeight - 4;
      int local8_4_m83e71d9d35576474 = this.getItemCount();

      for (int local9_5_m83e71d9d35576474 = 0; local9_5_m83e71d9d35576474 < local8_4_m83e71d9d35576474; local9_5_m83e71d9d35576474++) {
         int local10_6_m83e71d9d35576474 = this.getRowTop(local9_5_m83e71d9d35576474);
         int local11_7_m83e71d9d35576474 = this.getRowBottom(local9_5_m83e71d9d35576474);
         if (local11_7_m83e71d9d35576474 >= this.getY() && local10_6_m83e71d9d35576474 <= this.getBottom()) {
            this.renderItem(
               arg0_m83e71d9d35576474,
               arg1_m83e71d9d35576474,
               arg2_m83e71d9d35576474,
               arg3_m83e71d9d35576474,
               local9_5_m83e71d9d35576474,
               local5_1_m83e71d9d35576474,
               local10_6_m83e71d9d35576474,
               local6_2_m83e71d9d35576474,
               local7_3_m83e71d9d35576474
            );
         }
      }
   }

   protected void clearEntries() {
      this.children.clear();
      this.selected = null;
   }

   @Override
   public void renderWidget(GuiGraphics arg0_mf9ffced38c2cb86f, int arg1_mf9ffced38c2cb86f, int arg2_mf9ffced38c2cb86f, float arg3_mf9ffced38c2cb86f) {
      this.hovered = this.isMouseOver(arg1_mf9ffced38c2cb86f, arg2_mf9ffced38c2cb86f)
         ? this.getEntryAtPosition(arg1_mf9ffced38c2cb86f, arg2_mf9ffced38c2cb86f)
         : null;
      this.renderListBackground(arg0_mf9ffced38c2cb86f);
      this.enableScissor(arg0_mf9ffced38c2cb86f);
      if (this.renderHeader) {
         int local5_3_mf9ffced38c2cb86f = this.getRowLeft();
         int local6_4_mf9ffced38c2cb86f = this.getY() + 4 - (int)this.scrollAmount();
         this.renderHeader(arg0_mf9ffced38c2cb86f, local5_3_mf9ffced38c2cb86f, local6_4_mf9ffced38c2cb86f);
      }

      this.renderListItems(arg0_mf9ffced38c2cb86f, arg1_mf9ffced38c2cb86f, arg2_mf9ffced38c2cb86f, arg3_mf9ffced38c2cb86f);
      arg0_mf9ffced38c2cb86f.disableScissor();
      this.renderListSeparators(arg0_mf9ffced38c2cb86f);
      this.renderScrollbar(arg0_mf9ffced38c2cb86f);
      this.renderDecorations(arg0_mf9ffced38c2cb86f, arg1_mf9ffced38c2cb86f, arg2_mf9ffced38c2cb86f);
   }

   protected void renderListBackground(GuiGraphics arg0_m2e7d778e4629a01b) {
      if (!sg.VanillaUiSkinRenderer.isActive()) {
         ResourceLocation local2_4_m2e7d778e4629a01b = this.minecraft.level == null ? MENU_LIST_BACKGROUND : INWORLD_MENU_LIST_BACKGROUND;
         arg0_m2e7d778e4629a01b.blit(
            RenderType::guiTextured,
            local2_4_m2e7d778e4629a01b,
            this.getX(),
            this.getY(),
            this.getRight(),
            this.getBottom() + (int)this.scrollAmount(),
            this.getWidth(),
            this.getHeight(),
            32,
            32
         );
      }
   }

   public AbstractSelectionList(
      Minecraft arg0_m726b7368c38c87e6, int arg1_m726b7368c38c87e6, int arg2_m726b7368c38c87e6, int arg3_m726b7368c38c87e6, int arg4_m726b7368c38c87e6
   ) {
      super(0, arg3_m726b7368c38c87e6, arg1_m726b7368c38c87e6, arg2_m726b7368c38c87e6, CommonComponents.EMPTY);
      this.minecraft = arg0_m726b7368c38c87e6;
      this.itemHeight = arg4_m726b7368c38c87e6;
   }

   protected void enableScissor(GuiGraphics arg0_m81c1f3607721b9de) {
      arg0_m81c1f3607721b9de.enableScissor(this.getX(), this.getY(), this.getRight(), this.getBottom());
   }

   protected void renderDecorations(GuiGraphics arg0_m4cf304f26abf1c1b, int arg1_m4cf304f26abf1c1b, int arg2_m4cf304f26abf1c1b) {
   }

   @Nullable
   public E getFocused() {
      return (E)super.getFocused();
   }

   @Override
   public void setFocused(@Nullable GuiEventListener arg0_m2ac5065110329550) {
      E local2_1_m2ac5065110329550 = this.getFocused();
      if (local2_1_m2ac5065110329550 != arg0_m2ac5065110329550 && local2_1_m2ac5065110329550 instanceof ContainerEventHandler local3_2_m2ac5065110329550) {
         local3_2_m2ac5065110329550.setFocused(null);
      }

      super.setFocused(arg0_m2ac5065110329550);
      int local3_4_m2ac5065110329550 = this.children.indexOf(arg0_m2ac5065110329550);
      if (local3_4_m2ac5065110329550 >= 0) {
         E local4_5_m2ac5065110329550 = this.children.get(local3_4_m2ac5065110329550);
         this.setSelected(local4_5_m2ac5065110329550);
         if (this.minecraft.getLastInputType().isKeyboard()) {
            this.ensureVisible(local4_5_m2ac5065110329550);
         }
      }
   }

   private void scroll(int arg0_m7db3d5734dab6f32) {
      this.setScrollAmount(this.scrollAmount() + arg0_m7db3d5734dab6f32);
   }

   public void replaceEntries(Collection<E> arg0_m08e413b301cf2a0a) {
      this.clearEntries();
      this.children.addAll(arg0_m08e413b301cf2a0a);
   }

   protected void renderSelection(
      GuiGraphics arg0_m101402375e0c14d3,
      int arg1_m101402375e0c14d3,
      int arg2_m101402375e0c14d3,
      int arg3_m101402375e0c14d3,
      int arg4_m101402375e0c14d3,
      int arg5_m101402375e0c14d3
   ) {
      if (sg.VanillaUiSkinRenderer.isActive()) {
         sg.VanillaUiSkinRenderer.drawTextFieldBackground(
            this.getX() + (this.width - arg2_m101402375e0c14d3) / 2,
            arg1_m101402375e0c14d3 - 2.0F,
            arg2_m101402375e0c14d3,
            arg3_m101402375e0c14d3 + 4.0F,
            this.isFocused()
         );
      } else {
         int local7_2_m101402375e0c14d3 = this.getX() + (this.width - arg2_m101402375e0c14d3) / 2;
         int local8_3_m101402375e0c14d3 = this.getX() + (this.width + arg2_m101402375e0c14d3) / 2;
         arg0_m101402375e0c14d3.fill(
            local7_2_m101402375e0c14d3,
            arg1_m101402375e0c14d3 - 2,
            local8_3_m101402375e0c14d3,
            arg1_m101402375e0c14d3 + arg3_m101402375e0c14d3 + 2,
            arg4_m101402375e0c14d3
         );
         arg0_m101402375e0c14d3.fill(
            local7_2_m101402375e0c14d3 + 1,
            arg1_m101402375e0c14d3 - 1,
            local8_3_m101402375e0c14d3 - 1,
            arg1_m101402375e0c14d3 + arg3_m101402375e0c14d3 + 1,
            arg5_m101402375e0c14d3
         );
      }
   }

   protected void ensureVisible(E arg0_m02ed9493589291f8) {
      int local2_1_m02ed9493589291f8 = this.getRowTop(this.children().indexOf(arg0_m02ed9493589291f8));
      int local3_2_m02ed9493589291f8 = local2_1_m02ed9493589291f8 - this.getY() - 4 - this.itemHeight;
      if (local3_2_m02ed9493589291f8 < 0) {
         this.scroll(local3_2_m02ed9493589291f8);
      }

      int local4_4_m02ed9493589291f8 = this.getBottom() - local2_1_m02ed9493589291f8 - this.itemHeight - this.itemHeight;
      if (local4_4_m02ed9493589291f8 < 0) {
         this.scroll(-local4_4_m02ed9493589291f8);
      }
   }

   public void setSelectedIndex(int arg0_m220cca401345b9ed) {
      if (arg0_m220cca401345b9ed == -1) {
         this.setSelected(null);
      } else if (this.getItemCount() != 0) {
         this.setSelected(this.getEntry(arg0_m220cca401345b9ed));
      }
   }

   @Nullable
   protected E getHovered() {
      return this.hovered;
   }

   protected void renderListSeparators(GuiGraphics arg0_m0843f7b932b8819e) {
      if (sg.VanillaUiSkinRenderer.isActive()) {
         sg.VanillaUiSkinRenderer.drawDivider(this.getX(), this.getY() - 1.0F, this.getWidth());
         sg.VanillaUiSkinRenderer.drawDivider(this.getX(), this.getBottom(), this.getWidth());
      } else {
         ResourceLocation local2_4_m0843f7b932b8819e = this.minecraft.level == null ? Screen.HEADER_SEPARATOR : Screen.INWORLD_HEADER_SEPARATOR;
         ResourceLocation local3_7_m0843f7b932b8819e = this.minecraft.level == null ? Screen.FOOTER_SEPARATOR : Screen.INWORLD_FOOTER_SEPARATOR;
         arg0_m0843f7b932b8819e.blit(RenderType::guiTextured, local2_4_m0843f7b932b8819e, this.getX(), this.getY() - 2, 0.0F, 0.0F, this.getWidth(), 2, 32, 2);
         arg0_m0843f7b932b8819e.blit(RenderType::guiTextured, local3_7_m0843f7b932b8819e, this.getX(), this.getBottom(), 0.0F, 0.0F, this.getWidth(), 2, 32, 2);
      }
   }

   protected boolean removeEntryFromTop(E arg0_m66933fc2eb00ab22) {
      double local2_1_m66933fc2eb00ab22 = this.maxScrollAmount() - this.scrollAmount();
      boolean local4_2_m66933fc2eb00ab22 = this.removeEntry(arg0_m66933fc2eb00ab22);
      this.setScrollAmount(this.maxScrollAmount() - local2_1_m66933fc2eb00ab22);
      return local4_2_m66933fc2eb00ab22;
   }

   protected boolean isSelectedItem(int arg0_mce6bd96f077554a0) {
      return Objects.equals(this.getSelected(), this.children().get(arg0_mce6bd96f077554a0));
   }

   @Nullable
   protected final E getEntryAtPosition(double arg0_m1e7a2ef1093097be, double arg1_m1e7a2ef1093097be) {
      int local5_1_m1e7a2ef1093097be = this.getRowWidth() / 2;
      int local6_2_m1e7a2ef1093097be = this.getX() + this.width / 2;
      int local7_3_m1e7a2ef1093097be = local6_2_m1e7a2ef1093097be - local5_1_m1e7a2ef1093097be;
      int local8_4_m1e7a2ef1093097be = local6_2_m1e7a2ef1093097be + local5_1_m1e7a2ef1093097be;
      int local9_5_m1e7a2ef1093097be = Mth.floor(arg1_m1e7a2ef1093097be - this.getY()) - this.headerHeight + (int)this.scrollAmount() - 4;
      int local10_6_m1e7a2ef1093097be = local9_5_m1e7a2ef1093097be / this.itemHeight;
      return arg0_m1e7a2ef1093097be >= local7_3_m1e7a2ef1093097be
            && arg0_m1e7a2ef1093097be <= local8_4_m1e7a2ef1093097be
            && local10_6_m1e7a2ef1093097be >= 0
            && local9_5_m1e7a2ef1093097be >= 0
            && local10_6_m1e7a2ef1093097be < this.getItemCount()
         ? this.children().get(local10_6_m1e7a2ef1093097be)
         : null;
   }

   public int getRowTop(int arg0_m6dade7b4b616a960) {
      return this.getY() + 4 - (int)this.scrollAmount() + arg0_m6dade7b4b616a960 * this.itemHeight + this.headerHeight;
   }

   public int getRowLeft() {
      return this.getX() + this.width / 2 - this.getRowWidth() / 2 + 2;
   }

   protected void narrateListElementPosition(NarrationElementOutput arg0_m087c0bcbaa537845, E arg1_m087c0bcbaa537845) {
      List<E> local3_1_m087c0bcbaa537845 = this.children();
      if (local3_1_m087c0bcbaa537845.size() > 1) {
         int local4_2_m087c0bcbaa537845 = local3_1_m087c0bcbaa537845.indexOf(arg1_m087c0bcbaa537845);
         if (local4_2_m087c0bcbaa537845 != -1) {
            arg0_m087c0bcbaa537845.add(
               NarratedElementType.POSITION,
               Component.translatable("narrator.position.list", local4_2_m087c0bcbaa537845 + 1, local3_1_m087c0bcbaa537845.size())
            );
         }
      }
   }

   protected E getEntry(int arg0_m26d396d2a1bf1a99) {
      return this.children().get(arg0_m26d396d2a1bf1a99);
   }

   @Nullable
   public E getSelected() {
      return this.selected;
   }

   @Override
   public Optional<GuiEventListener> getChildAt(double arg0_m39bf937edcb2a74d, double arg1_m39bf937edcb2a74d) {
      return Optional.ofNullable(this.getEntryAtPosition(arg0_m39bf937edcb2a74d, arg1_m39bf937edcb2a74d));
   }

   protected void addEntryToTop(E arg0_m2a80938fc4dd3553) {
      double local2_1_m2a80938fc4dd3553 = this.maxScrollAmount() - this.scrollAmount();
      this.children.add(0, arg0_m2a80938fc4dd3553);
      this.setScrollAmount(this.maxScrollAmount() - local2_1_m2a80938fc4dd3553);
   }

   protected void renderHeader(GuiGraphics arg0_mb1890b9d25639b4c, int arg1_mb1890b9d25639b4c, int arg2_mb1890b9d25639b4c) {
   }

   protected int addEntry(E arg0_m8ac94cd1005b2809) {
      this.children.add(arg0_m8ac94cd1005b2809);
      return this.children.size() - 1;
   }

   protected boolean removeEntry(E arg0_m6ac2d9817d6847d5) {
      boolean local2_1_m6ac2d9817d6847d5 = this.children.remove(arg0_m6ac2d9817d6847d5);
      if (local2_1_m6ac2d9817d6847d5 && arg0_m6ac2d9817d6847d5 == this.getSelected()) {
         this.setSelected(null);
      }

      return local2_1_m6ac2d9817d6847d5;
   }

   @Override
   protected int contentHeight() {
      return this.getItemCount() * this.itemHeight + this.headerHeight + 4;
   }

   public int getRowRight() {
      return this.getRowLeft() + this.getRowWidth();
   }

   public E getFirstElement() {
      return this.children.get(0);
   }

   protected void renderItem(
      GuiGraphics arg0_ma63ac059b56dbeab,
      int arg1_ma63ac059b56dbeab,
      int arg2_ma63ac059b56dbeab,
      float arg3_ma63ac059b56dbeab,
      int arg4_ma63ac059b56dbeab,
      int arg5_ma63ac059b56dbeab,
      int arg6_ma63ac059b56dbeab,
      int arg7_ma63ac059b56dbeab,
      int arg8_ma63ac059b56dbeab
   ) {
      E local10_1_ma63ac059b56dbeab = this.getEntry(arg4_ma63ac059b56dbeab);
      local10_1_ma63ac059b56dbeab.renderBack(
         arg0_ma63ac059b56dbeab,
         arg4_ma63ac059b56dbeab,
         arg6_ma63ac059b56dbeab,
         arg5_ma63ac059b56dbeab,
         arg7_ma63ac059b56dbeab,
         arg8_ma63ac059b56dbeab,
         arg1_ma63ac059b56dbeab,
         arg2_ma63ac059b56dbeab,
         Objects.equals(this.hovered, local10_1_ma63ac059b56dbeab),
         arg3_ma63ac059b56dbeab
      );
      if (this.isSelectedItem(arg4_ma63ac059b56dbeab)) {
         int local11_4_ma63ac059b56dbeab = this.isFocused() ? -1 : -8355712;
         this.renderSelection(
            arg0_ma63ac059b56dbeab, arg6_ma63ac059b56dbeab, arg7_ma63ac059b56dbeab, arg8_ma63ac059b56dbeab, local11_4_ma63ac059b56dbeab, -16777216
         );
      }

      local10_1_ma63ac059b56dbeab.render(
         arg0_ma63ac059b56dbeab,
         arg4_ma63ac059b56dbeab,
         arg6_ma63ac059b56dbeab,
         arg5_ma63ac059b56dbeab,
         arg7_ma63ac059b56dbeab,
         arg8_ma63ac059b56dbeab,
         arg1_ma63ac059b56dbeab,
         arg2_ma63ac059b56dbeab,
         Objects.equals(this.hovered, local10_1_ma63ac059b56dbeab),
         arg3_ma63ac059b56dbeab
      );
   }

   @Nullable
   protected E nextEntry(ScreenDirection arg0_m929abe071dd21633) {
      return this.nextEntry(arg0_m929abe071dd21633, arg0_m3dddaaf49acf53af -> true);
   }

   public void updateSize(int arg0_mc29889688f673450, HeaderAndFooterLayout arg1_mc29889688f673450) {
      this.updateSizeAndPosition(arg0_mc29889688f673450, arg1_mc29889688f673450.getContentHeight(), arg1_mc29889688f673450.getHeaderHeight());
   }

   protected void centerScrollOn(E arg0_mbd3fd1e9ff03782d) {
      this.setScrollAmount(this.children().indexOf(arg0_mbd3fd1e9ff03782d) * this.itemHeight + this.itemHeight / 2 - this.height / 2);
   }

   public int getRowBottom(int arg0_m30e8499e20def5d7) {
      return this.getRowTop(arg0_m30e8499e20def5d7) + this.itemHeight;
   }

   void bindEntryToSelf(AbstractSelectionList.Entry<E> arg0_mc38ffbc8d0a83f31) {
      arg0_mc38ffbc8d0a83f31.list = this;
   }

   @OnlyIn(Dist.CLIENT)
   protected abstract static class Entry<E extends AbstractSelectionList.Entry<E>> implements GuiEventListener {
      @Deprecated
      AbstractSelectionList<E> list;

      @Override
      public void setFocused(boolean arg0_mda1af33ccfc91605) {
      }

      @Override
      public boolean isMouseOver(double arg0_m7236bd08f34264cd, double arg1_m7236bd08f34264cd) {
         return Objects.equals(this.list.getEntryAtPosition(arg0_m7236bd08f34264cd, arg1_m7236bd08f34264cd), this);
      }

      @Override
      public boolean isFocused() {
         return this.list.getFocused() == this;
      }

      public void renderBack(
         GuiGraphics arg0_mba91412b6ea41e2f,
         int arg1_mba91412b6ea41e2f,
         int arg2_mba91412b6ea41e2f,
         int arg3_mba91412b6ea41e2f,
         int arg4_mba91412b6ea41e2f,
         int arg5_mba91412b6ea41e2f,
         int arg6_mba91412b6ea41e2f,
         int arg7_mba91412b6ea41e2f,
         boolean arg8_mba91412b6ea41e2f,
         float arg9_mba91412b6ea41e2f
      ) {
      }

      public abstract void render(GuiGraphics var1, int var2, int var3, int var4, int var5, int var6, int var7, int var8, boolean var9, float var10);
   }

   @OnlyIn(Dist.CLIENT)
   class TrackedList extends AbstractList<E> {
      private final List<E> delegate = Lists.newArrayList();

      public E remove(int arg0_m6049fe8bdc02fd6c) {
         return this.delegate.remove(arg0_m6049fe8bdc02fd6c);
      }

      public E get(int arg0_m6f57f6575dfa29d8) {
         return this.delegate.get(arg0_m6f57f6575dfa29d8);
      }

      @Override
      public int size() {
         return this.delegate.size();
      }

      public E set(int arg0_mf87ff4931eb134ac, E arg1_mf87ff4931eb134ac) {
         E local3_1_mf87ff4931eb134ac = this.delegate.set(arg0_mf87ff4931eb134ac, arg1_mf87ff4931eb134ac);
         AbstractSelectionList.this.bindEntryToSelf(arg1_mf87ff4931eb134ac);
         return local3_1_mf87ff4931eb134ac;
      }

      public void add(int arg0_m2ec943b265743fdd, E arg1_m2ec943b265743fdd) {
         this.delegate.add(arg0_m2ec943b265743fdd, arg1_m2ec943b265743fdd);
         AbstractSelectionList.this.bindEntryToSelf(arg1_m2ec943b265743fdd);
      }
   }
}
