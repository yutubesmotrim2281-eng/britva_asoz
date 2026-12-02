package net.minecraft.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.Message;
import com.mojang.brigadier.ResultConsumer;
import com.mojang.brigadier.exceptions.CommandExceptionType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import javax.annotation.Nullable;
import net.minecraft.commands.execution.TraceCallbacks;

public interface ExecutionCommandSource<T extends ExecutionCommandSource<T>> {
   boolean hasPermission(int var1);

   default T clearCallbacks() {
      return this.withCallback(CommandResultCallback.EMPTY);
   }

   void handleError(CommandExceptionType var1, Message var2, boolean var3, @Nullable TraceCallbacks var4);

   default void handleError(CommandSyntaxException arg0_m099f7842a962b5cb, boolean arg1_m099f7842a962b5cb, @Nullable TraceCallbacks arg2_m099f7842a962b5cb) {
      this.handleError(arg0_m099f7842a962b5cb.getType(), arg0_m099f7842a962b5cb.getRawMessage(), arg1_m099f7842a962b5cb, arg2_m099f7842a962b5cb);
   }

   T withCallback(CommandResultCallback var1);

   static <T extends ExecutionCommandSource<T>> ResultConsumer<T> resultConsumer() {
      return (arg0_mdd5da57267063e61, arg1_mdd5da57267063e61, arg2_mdd5da57267063e61) -> arg0_mdd5da57267063e61.getSource()
         .callback()
         .onResult(arg1_mdd5da57267063e61, arg2_mdd5da57267063e61);
   }

   CommandResultCallback callback();

   boolean isSilent();

   CommandDispatcher<T> dispatcher();
}
