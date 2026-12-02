package com.mojang.realmsclient.gui.screens;

import com.mojang.realmsclient.util.task.LongRunningTask;
import net.minecraft.client.gui.screens.Screen;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class RealmsLongRunningMcoTickTaskScreen extends RealmsLongRunningMcoTaskScreen {
   private final LongRunningTask task;

   @Override
   protected void cancel() {
      this.task.abortTask();
      super.cancel();
   }

   @Override
   public void tick() {
      super.tick();
      this.task.tick();
   }

   public RealmsLongRunningMcoTickTaskScreen(Screen arg0_md242a5307fef135b, LongRunningTask arg1_md242a5307fef135b) {
      super(arg0_md242a5307fef135b, arg1_md242a5307fef135b);
      this.task = arg1_md242a5307fef135b;
   }
}
