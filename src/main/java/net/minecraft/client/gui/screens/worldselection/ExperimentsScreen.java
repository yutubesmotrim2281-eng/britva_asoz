package net.minecraft.client.gui.screens.worldselection;

import com.google.common.collect.Lists;
import it.unimi.dsi.fastutil.objects.Object2BooleanLinkedOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2BooleanMap;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractContainerWidget;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.MultiLineTextWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.Layout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.navigation.ScreenDirection;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ExperimentsScreen extends Screen {
   private static final Component TITLE = Component.translatable("selectWorld.experiments");
   private static final Component INFO = Component.translatable("selectWorld.experiments.info").withStyle(ChatFormatting.RED);
   private static final int MAIN_CONTENT_WIDTH = 310;
   private static final int SCROLL_AREA_MIN_HEIGHT = 130;
   private final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this);
   private final Screen parent;
   private final PackRepository packRepository;
   private final Consumer<PackRepository> output;
   private final Object2BooleanMap<Pack> packs = new Object2BooleanLinkedOpenHashMap<>();
   @Nullable
   private ExperimentsScreen.ScrollArea scrollArea;

   public ExperimentsScreen(Screen arg0_m4a8084bd5e071c5c, PackRepository arg1_m4a8084bd5e071c5c, Consumer<PackRepository> arg2_m4a8084bd5e071c5c) {
      super(TITLE);
      this.parent = arg0_m4a8084bd5e071c5c;
      this.packRepository = arg1_m4a8084bd5e071c5c;
      this.output = arg2_m4a8084bd5e071c5c;

      for (Pack local5_2_m4a8084bd5e071c5c : arg1_m4a8084bd5e071c5c.getAvailablePacks()) {
         if (local5_2_m4a8084bd5e071c5c.getPackSource() == PackSource.FEATURE) {
            this.packs.put(local5_2_m4a8084bd5e071c5c, arg1_m4a8084bd5e071c5c.getSelectedPacks().contains(local5_2_m4a8084bd5e071c5c));
         }
      }
   }

   @Override
   public Component getNarrationMessage() {
      return CommonComponents.joinForNarration(super.getNarrationMessage(), INFO);
   }

   private void onDone() {
      List<Pack> local1_1_mf6481d579f7dd392 = new ArrayList<>(this.packRepository.getSelectedPacks());
      List<Pack> local2_2_mf6481d579f7dd392 = new ArrayList<>();
      this.packs.forEach((arg2_mf66d55b87e117a93, arg3_mf66d55b87e117a93) -> {
         local1_1_mf6481d579f7dd392.remove(arg2_mf66d55b87e117a93);
         if (arg3_mf66d55b87e117a93) {
            local2_2_mf6481d579f7dd392.add(arg2_mf66d55b87e117a93);
         }
      });
      local1_1_mf6481d579f7dd392.addAll(Lists.reverse(local2_2_mf6481d579f7dd392));
      this.packRepository.setSelected(local1_1_mf6481d579f7dd392.stream().map(Pack::getId).toList());
      this.output.accept(this.packRepository);
   }

   @Override
   protected void init() {
      this.layout.addTitleHeader(TITLE, this.font);
      LinearLayout local1_1_m1a7003bef72fc66c = this.layout.addToContents(LinearLayout.vertical());
      local1_1_m1a7003bef72fc66c.addChild(
         new MultiLineTextWidget(INFO, this.font).setMaxWidth(310), arg0_me30d614e827d4aeb -> arg0_me30d614e827d4aeb.paddingBottom(15)
      );
      SwitchGrid.Builder local2_2_m1a7003bef72fc66c = SwitchGrid.builder(299).withInfoUnderneath(2, true).withRowSpacing(4);
      this.packs
         .forEach(
            (arg1_mb7d15868e462ffa2, arg2_mb7d15868e462ffa2) -> local2_2_m1a7003bef72fc66c.addSwitch(
                  getHumanReadableTitle(arg1_mb7d15868e462ffa2),
                  () -> this.packs.getBoolean(arg1_mb7d15868e462ffa2),
                  arg1_m0e175ba3764310c6 -> this.packs.put(arg1_mb7d15868e462ffa2, arg1_m0e175ba3764310c6.booleanValue())
               )
               .withInfo(arg1_mb7d15868e462ffa2.getDescription())
         );
      Layout local3_3_m1a7003bef72fc66c = local2_2_m1a7003bef72fc66c.build().layout();
      this.scrollArea = new ExperimentsScreen.ScrollArea(local3_3_m1a7003bef72fc66c, 310, 130);
      local1_1_m1a7003bef72fc66c.addChild(this.scrollArea);
      LinearLayout local4_4_m1a7003bef72fc66c = this.layout.addToFooter(LinearLayout.horizontal().spacing(8));
      local4_4_m1a7003bef72fc66c.addChild(Button.builder(CommonComponents.GUI_DONE, arg0_mb20ca1dc256d9f88 -> this.onDone()).build());
      local4_4_m1a7003bef72fc66c.addChild(Button.builder(CommonComponents.GUI_CANCEL, arg0_m1fa948d28f3978ae -> this.onClose()).build());
      this.layout.visitWidgets(arg0_m39c1372a7ba27613 -> {
         AbstractWidget local2_1_m39c1372a7ba27613 = this.addRenderableWidget(arg0_m39c1372a7ba27613);
      });
      this.repositionElements();
   }

   @Override
   protected void repositionElements() {
      this.scrollArea.setHeight(130);
      this.layout.arrangeElements();
      int local1_1_m3fba36811599a3d6 = this.height - this.layout.getFooterHeight() - this.scrollArea.getRectangle().bottom();
      this.scrollArea.setHeight(this.scrollArea.getHeight() + local1_1_m3fba36811599a3d6);
      this.scrollArea.refreshScrollAmount();
   }

   @Override
   public void onClose() {
      this.minecraft.setScreen(this.parent);
   }

   private static Component getHumanReadableTitle(Pack arg0_m4a4e89caa2b99eea) {
      String local1_1_m4a4e89caa2b99eea = "dataPack." + arg0_m4a4e89caa2b99eea.getId() + ".name";
      return I18n.exists(local1_1_m4a4e89caa2b99eea) ? Component.translatable(local1_1_m4a4e89caa2b99eea) : arg0_m4a4e89caa2b99eea.getTitle();
   }

   @OnlyIn(Dist.CLIENT)
   public class ScrollArea extends AbstractContainerWidget {
      private final List<AbstractWidget> children = new ArrayList<>();
      private final Layout layout;

      @Override
      protected void updateWidgetNarration(NarrationElementOutput arg0_m06444b2aaad348b4) {
      }

      @Override
      public List<? extends GuiEventListener> children() {
         return this.children;
      }

      @Override
      public void setY(int arg0_m0e70d04ffbc432fd) {
         super.setY(arg0_m0e70d04ffbc432fd);
         this.layout.setY(arg0_m0e70d04ffbc432fd);
         this.layout.arrangeElements();
      }

      @Override
      public void setFocused(@Nullable GuiEventListener arg0_mfee736cdfde408cc) {
         super.setFocused(arg0_mfee736cdfde408cc);
         if (arg0_mfee736cdfde408cc != null) {
            ScreenRectangle local2_1_mfee736cdfde408cc = this.getRectangle();
            ScreenRectangle local3_2_mfee736cdfde408cc = arg0_mfee736cdfde408cc.getRectangle();
            int local4_3_mfee736cdfde408cc = (int)(local3_2_mfee736cdfde408cc.top() - this.scrollAmount() - local2_1_mfee736cdfde408cc.top());
            int local5_4_mfee736cdfde408cc = (int)(local3_2_mfee736cdfde408cc.bottom() - this.scrollAmount() - local2_1_mfee736cdfde408cc.bottom());
            if (local4_3_mfee736cdfde408cc < 0) {
               this.setScrollAmount(this.scrollAmount() + local4_3_mfee736cdfde408cc - 14.0);
            } else if (local5_4_mfee736cdfde408cc > 0) {
               this.setScrollAmount(this.scrollAmount() + local5_4_mfee736cdfde408cc + 14.0);
            }
         }
      }

      @Override
      public ScreenRectangle getBorderForArrowNavigation(ScreenDirection arg0_m80c0c5f64fa48b2d) {
         return new ScreenRectangle(this.getX(), this.getY(), this.width, this.contentHeight());
      }

      public ScrollArea(Layout arg1_m3f31cb7f0a890b7b, int arg2_m3f31cb7f0a890b7b, int arg3_m3f31cb7f0a890b7b) {
         super(0, 0, arg2_m3f31cb7f0a890b7b, arg3_m3f31cb7f0a890b7b, CommonComponents.EMPTY);
         this.layout = arg1_m3f31cb7f0a890b7b;
         arg1_m3f31cb7f0a890b7b.visitWidgets(this::addWidget);
      }

      @Override
      protected void renderWidget(GuiGraphics arg0_m051f3948d23b5d0a, int arg1_m051f3948d23b5d0a, int arg2_m051f3948d23b5d0a, float arg3_m051f3948d23b5d0a) {
         arg0_m051f3948d23b5d0a.enableScissor(this.getX(), this.getY(), this.getX() + this.width, this.getY() + this.height);
         arg0_m051f3948d23b5d0a.pose().pushPose();
         arg0_m051f3948d23b5d0a.pose().translate(0.0, -this.scrollAmount(), 0.0);

         for (AbstractWidget local6_2_m051f3948d23b5d0a : this.children) {
            local6_2_m051f3948d23b5d0a.render(arg0_m051f3948d23b5d0a, arg1_m051f3948d23b5d0a, arg2_m051f3948d23b5d0a, arg3_m051f3948d23b5d0a);
         }

         arg0_m051f3948d23b5d0a.pose().popPose();
         arg0_m051f3948d23b5d0a.disableScissor();
         this.renderScrollbar(arg0_m051f3948d23b5d0a);
      }

      @Override
      public void setX(int arg0_m7b0cfbcde12a4fd6) {
         super.setX(arg0_m7b0cfbcde12a4fd6);
         this.layout.setX(arg0_m7b0cfbcde12a4fd6);
         this.layout.arrangeElements();
      }

      @Override
      protected int contentHeight() {
         return this.layout.getHeight();
      }

      @Override
      public Collection<? extends NarratableEntry> getNarratables() {
         return this.children;
      }

      @Override
      protected double scrollRate() {
         return 10.0;
      }

      public void addWidget(AbstractWidget arg0_m242a9a1df5daa522) {
         this.children.add(arg0_m242a9a1df5daa522);
      }
   }
}
