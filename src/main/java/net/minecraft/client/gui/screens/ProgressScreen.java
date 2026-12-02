package net.minecraft.client.gui.screens;

import javax.annotation.Nullable;
import net.minecraft.client.GameNarrator;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ProgressListener;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import sg.LoadingScreenRenderer;

@OnlyIn(Dist.CLIENT)
public class ProgressScreen extends Screen implements ProgressListener {
   @Nullable
   private Component header;
   @Nullable
   private Component stage;
   private int progress;
   private boolean stop;
   private final boolean clearScreenAfterStop;

   public ProgressScreen(boolean arg0_m1d510af40f1040f9) {
      super(GameNarrator.NO_TITLE);
      this.clearScreenAfterStop = arg0_m1d510af40f1040f9;
   }

   @Override
   public void progressStartNoAbort(Component arg0_mc3b95e6e20b06369) {
      this.progressStart(arg0_mc3b95e6e20b06369);
   }

   @Override
   public boolean shouldCloseOnEsc() {
      return false;
   }

   @Override
   protected boolean shouldNarrateNavigation() {
      return false;
   }

   @Override
   public void render(GuiGraphics arg0_m9d6bee3d806fad05, int arg1_m9d6bee3d806fad05, int arg2_m9d6bee3d806fad05, float arg3_m9d6bee3d806fad05) {
      if (this.stop) {
         if (this.clearScreenAfterStop) {
            this.minecraft.setScreen(null);
         }
      } else {
         String local5_4_m9d6bee3d806fad05 = this.header == null ? "Подождите" : sg.LoadingScreenRenderer.statusLabel(this.header);
         String local6_9_m9d6bee3d806fad05 = this.stage == null
            ? ""
            : sg.LoadingScreenRenderer.statusLabel(this.stage) + (this.progress != 0 ? "  " + this.progress + "%" : "");
         sg.LoadingScreenRenderer.renderProgress(
            arg0_m9d6bee3d806fad05,
            this.width,
            this.height,
            local5_4_m9d6bee3d806fad05,
            local6_9_m9d6bee3d806fad05,
            this.progress != 0 ? this.progress / 100.0F : -1.0F
         );
      }
   }

   @Override
   public void progressStage(Component arg0_meaf51de2702bfe39) {
      this.stage = arg0_meaf51de2702bfe39;
      this.progressStagePercentage(0);
   }

   @Override
   public void progressStart(Component arg0_m0dcb6a5a530c349d) {
      this.header = arg0_m0dcb6a5a530c349d;
      this.progressStage(Component.translatable("menu.working"));
   }

   @Override
   public void progressStagePercentage(int arg0_mf8c58c0198b5c8f5) {
      this.progress = arg0_mf8c58c0198b5c8f5;
   }

   @Override
   public void stop() {
      this.stop = true;
   }
}
