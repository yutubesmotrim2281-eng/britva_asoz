package com.mojang.realmsclient.gui.screens;

import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.util.task.LongRunningTask;
import java.time.Duration;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.GameNarrator;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.LoadingDotsWidget;
import net.minecraft.client.gui.layouts.FrameLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.realms.RealmsScreen;
import net.minecraft.realms.RepeatedNarrator;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;
import com.mojang.realmsclient.exception.RealmsDefaultUncaughtExceptionHandler;

@OnlyIn(Dist.CLIENT)
public class RealmsLongRunningMcoTaskScreen extends RealmsScreen {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final RepeatedNarrator REPEATED_NARRATOR = new RepeatedNarrator(Duration.ofSeconds(5L));
   private final List<LongRunningTask> queuedTasks;
   private final Screen lastScreen;
   private final LinearLayout layout = LinearLayout.vertical();
   private volatile Component title;
   @Nullable
   private LoadingDotsWidget loadingDotsWidget;

   @Override
   public boolean keyPressed(int arg0_m8674653ce9508f3f, int arg1_m8674653ce9508f3f, int arg2_m8674653ce9508f3f) {
      if (arg0_m8674653ce9508f3f == 256) {
         this.cancel();
         return true;
      } else {
         return super.keyPressed(arg0_m8674653ce9508f3f, arg1_m8674653ce9508f3f, arg2_m8674653ce9508f3f);
      }
   }

   public RealmsLongRunningMcoTaskScreen(Screen arg0_mf99aa3a118d75880, LongRunningTask... arg1_mf99aa3a118d75880) {
      super(GameNarrator.NO_TITLE);
      this.lastScreen = arg0_mf99aa3a118d75880;
      this.queuedTasks = List.of(arg1_mf99aa3a118d75880);
      if (this.queuedTasks.isEmpty()) {
         throw new IllegalArgumentException("No tasks added");
      }

      this.title = this.queuedTasks.get(0).getTitle();
      Runnable local3_2_mf99aa3a118d75880 = () -> {
         for (LongRunningTask local5_2_m549be2442e492f49 : arg1_mf99aa3a118d75880) {
            this.setTitle(local5_2_m549be2442e492f49.getTitle());
            if (local5_2_m549be2442e492f49.aborted()) {
               break;
            }

            local5_2_m549be2442e492f49.run();
            if (local5_2_m549be2442e492f49.aborted()) {
               return;
            }
         }
      };
      Thread local4_3_mf99aa3a118d75880 = new Thread(local3_2_mf99aa3a118d75880, "Realms-long-running-task");
      local4_3_mf99aa3a118d75880.setUncaughtExceptionHandler(new com.mojang.realmsclient.exception.RealmsDefaultUncaughtExceptionHandler(LOGGER));
      local4_3_mf99aa3a118d75880.start();
   }

   protected void cancel() {
      for (LongRunningTask local2_2_m22f1e4a444dabb73 : this.queuedTasks) {
         local2_2_m22f1e4a444dabb73.abortTask();
      }

      this.minecraft.setScreen(this.lastScreen);
   }

   public void setTitle(Component arg0_m9383b2e7b7415093) {
      if (this.loadingDotsWidget != null) {
         this.loadingDotsWidget.setMessage(arg0_m9383b2e7b7415093);
      }

      this.title = arg0_m9383b2e7b7415093;
   }

   @Override
   protected void repositionElements() {
      this.layout.arrangeElements();
      FrameLayout.centerInRectangle(this.layout, this.getRectangle());
   }

   @Override
   public void init() {
      this.layout.defaultCellSetting().alignHorizontallyCenter();
      this.loadingDotsWidget = new LoadingDotsWidget(this.font, this.title);
      this.layout.addChild(this.loadingDotsWidget, arg0_m2f40217cc1328bb7 -> arg0_m2f40217cc1328bb7.paddingBottom(30));
      this.layout.addChild(Button.builder(CommonComponents.GUI_CANCEL, arg0_mbd22cad1795b3d67 -> this.cancel()).build());
      this.layout.visitWidgets(arg0_m726fe6b2c9fde588 -> {
         AbstractWidget local2_1_m726fe6b2c9fde588 = this.addRenderableWidget(arg0_m726fe6b2c9fde588);
      });
      this.repositionElements();
   }

   @Override
   public void tick() {
      super.tick();
      if (this.loadingDotsWidget != null) {
         REPEATED_NARRATOR.narrate(this.minecraft.getNarrator(), this.loadingDotsWidget.getMessage());
      }
   }
}
