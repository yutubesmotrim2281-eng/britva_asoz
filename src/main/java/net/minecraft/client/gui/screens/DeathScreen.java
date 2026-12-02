package net.minecraft.client.gui.screens;

import com.google.common.collect.Lists;
import it.unimi.dsi.fastutil.booleans.BooleanConsumer;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.client.gui.screens.GenericMessageScreen;

@OnlyIn(Dist.CLIENT)
public class DeathScreen extends Screen {
   private static final ResourceLocation DRAFT_REPORT_SPRITE = ResourceLocation.withDefaultNamespace("icon/draft_report");
   private int delayTicker;
   private final Component causeOfDeath;
   private final boolean hardcore;
   private Component deathScore;
   private final List<Button> exitButtons = Lists.newArrayList();
   @Nullable
   private Button exitToTitleButton;

   private void handleExitToTitleScreen() {
      if (this.hardcore) {
         this.exitToTitleScreen();
      } else {
         ConfirmScreen local1_2_m22541e2584f36990 = new DeathScreen.TitleConfirmScreen(
            arg0_m5c4fb4df1596e059 -> {
               if (arg0_m5c4fb4df1596e059) {
                  this.exitToTitleScreen();
               } else {
                  this.minecraft.player.respawn();
                  this.minecraft.setScreen(null);
               }
            },
            Component.translatable("deathScreen.quit.confirm"),
            CommonComponents.EMPTY,
            Component.translatable("deathScreen.titleScreen"),
            Component.translatable("deathScreen.respawn")
         );
         this.minecraft.setScreen(local1_2_m22541e2584f36990);
         local1_2_m22541e2584f36990.setDelay(20);
      }
   }

   @Override
   protected void init() {
      this.delayTicker = 0;
      this.exitButtons.clear();
      Component local1_3_mdd3610ff3bbe8e46 = this.hardcore ? Component.translatable("deathScreen.spectate") : Component.translatable("deathScreen.respawn");
      this.exitButtons.add(this.addRenderableWidget(Button.builder(local1_3_mdd3610ff3bbe8e46, arg0_mbac2dbeec4a37c17 -> {
         this.minecraft.player.respawn();
         arg0_mbac2dbeec4a37c17.active = false;
      }).bounds(this.width / 2 - 100, this.height / 4 + 72, 200, 20).build()));
      this.exitToTitleButton = this.addRenderableWidget(
         Button.builder(
               Component.translatable("deathScreen.titleScreen"),
               arg0_mb5d25258eacaf6b4 -> this.minecraft.getReportingContext().draftReportHandled(this.minecraft, this, this::handleExitToTitleScreen, true)
            )
            .bounds(this.width / 2 - 100, this.height / 4 + 96, 200, 20)
            .build()
      );
      this.exitButtons.add(this.exitToTitleButton);
      this.setButtonsActive(false);
      this.deathScore = Component.translatable(
         "deathScreen.score.value", Component.literal(Integer.toString(this.minecraft.player.getScore())).withStyle(ChatFormatting.YELLOW)
      );
   }

   static void renderDeathBackground(GuiGraphics arg0_mdd07b7092fd7c687, int arg1_mdd07b7092fd7c687, int arg2_mdd07b7092fd7c687) {
      arg0_mdd07b7092fd7c687.fillGradient(0, 0, arg1_mdd07b7092fd7c687, arg2_mdd07b7092fd7c687, 1615855616, -1602211792);
   }

   public DeathScreen(@Nullable Component arg0_m4f1b14ad551e4875, boolean arg1_m4f1b14ad551e4875) {
      super(Component.translatable(arg1_m4f1b14ad551e4875 ? "deathScreen.title.hardcore" : "deathScreen.title"));
      this.causeOfDeath = arg0_m4f1b14ad551e4875;
      this.hardcore = arg1_m4f1b14ad551e4875;
   }

   @Override
   public void tick() {
      super.tick();
      this.delayTicker++;
      if (this.delayTicker == 20) {
         this.setButtonsActive(true);
      }
   }

   @Override
   public boolean shouldCloseOnEsc() {
      return false;
   }

   @Override
   public boolean mouseClicked(double arg0_md9ab39b5d1afa54d, double arg1_md9ab39b5d1afa54d, int arg2_md9ab39b5d1afa54d) {
      if (this.causeOfDeath != null && arg1_md9ab39b5d1afa54d > 85.0 && arg1_md9ab39b5d1afa54d < 94.0) {
         Style local6_1_md9ab39b5d1afa54d = this.getClickedComponentStyleAt((int)arg0_md9ab39b5d1afa54d);
         if (local6_1_md9ab39b5d1afa54d != null
            && local6_1_md9ab39b5d1afa54d.getClickEvent() != null
            && local6_1_md9ab39b5d1afa54d.getClickEvent().getAction() == ClickEvent.Action.OPEN_URL) {
            this.handleComponentClicked(local6_1_md9ab39b5d1afa54d);
            return false;
         }
      }

      return super.mouseClicked(arg0_md9ab39b5d1afa54d, arg1_md9ab39b5d1afa54d, arg2_md9ab39b5d1afa54d);
   }

   private void exitToTitleScreen() {
      if (this.minecraft.level != null) {
         this.minecraft.level.disconnect();
      }

      this.minecraft.disconnect(new net.minecraft.client.gui.screens.GenericMessageScreen(Component.translatable("menu.savingLevel")));
      this.minecraft.setScreen(new TitleScreen());
   }

   @Nullable
   private Style getClickedComponentStyleAt(int arg0_mda8d56ef70e8025e) {
      if (this.causeOfDeath == null) {
         return null;
      }

      int local2_2_mda8d56ef70e8025e = this.minecraft.font.width(this.causeOfDeath);
      int local3_3_mda8d56ef70e8025e = this.width / 2 - local2_2_mda8d56ef70e8025e / 2;
      int local4_4_mda8d56ef70e8025e = this.width / 2 + local2_2_mda8d56ef70e8025e / 2;
      return arg0_mda8d56ef70e8025e >= local3_3_mda8d56ef70e8025e && arg0_mda8d56ef70e8025e <= local4_4_mda8d56ef70e8025e
         ? this.minecraft.font.getSplitter().componentStyleAtWidth(this.causeOfDeath, arg0_mda8d56ef70e8025e - local3_3_mda8d56ef70e8025e)
         : null;
   }

   @Override
   public boolean isPauseScreen() {
      return false;
   }

   private void setButtonsActive(boolean arg0_m1ecaf060de079b32) {
      for (Button local3_2_m1ecaf060de079b32 : this.exitButtons) {
         local3_2_m1ecaf060de079b32.active = arg0_m1ecaf060de079b32;
      }
   }

   @Override
   public void renderBackground(GuiGraphics arg0_m63ced9ccb350defc, int arg1_m63ced9ccb350defc, int arg2_m63ced9ccb350defc, float arg3_m63ced9ccb350defc) {
      renderDeathBackground(arg0_m63ced9ccb350defc, this.width, this.height);
   }

   @Override
   public void render(GuiGraphics arg0_m42f568b18addf94b, int arg1_m42f568b18addf94b, int arg2_m42f568b18addf94b, float arg3_m42f568b18addf94b) {
      super.render(arg0_m42f568b18addf94b, arg1_m42f568b18addf94b, arg2_m42f568b18addf94b, arg3_m42f568b18addf94b);
      arg0_m42f568b18addf94b.pose().pushPose();
      arg0_m42f568b18addf94b.pose().scale(2.0F, 2.0F, 2.0F);
      arg0_m42f568b18addf94b.drawCenteredString(this.font, this.title, this.width / 2 / 2, 30, 16777215);
      arg0_m42f568b18addf94b.pose().popPose();
      if (this.causeOfDeath != null) {
         arg0_m42f568b18addf94b.drawCenteredString(this.font, this.causeOfDeath, this.width / 2, 85, 16777215);
      }

      arg0_m42f568b18addf94b.drawCenteredString(this.font, this.deathScore, this.width / 2, 100, 16777215);
      if (this.causeOfDeath != null && arg2_m42f568b18addf94b > 85 && arg2_m42f568b18addf94b < 94) {
         Style local5_2_m42f568b18addf94b = this.getClickedComponentStyleAt(arg1_m42f568b18addf94b);
         arg0_m42f568b18addf94b.renderComponentHoverEffect(this.font, local5_2_m42f568b18addf94b, arg1_m42f568b18addf94b, arg2_m42f568b18addf94b);
      }

      if (this.exitToTitleButton != null && this.minecraft.getReportingContext().hasDraftReport()) {
         arg0_m42f568b18addf94b.blitSprite(
            RenderType::guiTextured,
            DRAFT_REPORT_SPRITE,
            this.exitToTitleButton.getX() + this.exitToTitleButton.getWidth() - 17,
            this.exitToTitleButton.getY() + 3,
            15,
            15
         );
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static class TitleConfirmScreen extends ConfirmScreen {
      public TitleConfirmScreen(
         BooleanConsumer arg0_m8942b1d950305027,
         Component arg1_m8942b1d950305027,
         Component arg2_m8942b1d950305027,
         Component arg3_m8942b1d950305027,
         Component arg4_m8942b1d950305027
      ) {
         super(arg0_m8942b1d950305027, arg1_m8942b1d950305027, arg2_m8942b1d950305027, arg3_m8942b1d950305027, arg4_m8942b1d950305027);
      }

      @Override
      public void renderBackground(GuiGraphics arg0_mba9dd6cd625e0ec1, int arg1_mba9dd6cd625e0ec1, int arg2_mba9dd6cd625e0ec1, float arg3_mba9dd6cd625e0ec1) {
         DeathScreen.renderDeathBackground(arg0_mba9dd6cd625e0ec1, this.width, this.height);
      }
   }
}
