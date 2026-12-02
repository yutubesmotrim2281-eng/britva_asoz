package net.minecraft.network.chat.numbers;

import net.minecraft.network.chat.MutableComponent;

public interface NumberFormat {
   NumberFormatType<? extends NumberFormat> type();

   MutableComponent format(int var1);
}
