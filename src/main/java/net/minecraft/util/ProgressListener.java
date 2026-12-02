package net.minecraft.util;

import net.minecraft.network.chat.Component;

public interface ProgressListener {
   void progressStart(Component var1);

   void progressStartNoAbort(Component var1);

   void progressStage(Component var1);

   void progressStagePercentage(int var1);

   void stop();
}
