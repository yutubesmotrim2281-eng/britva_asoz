package net.minecraft.commands.synchronization;

import com.google.gson.JsonObject;
import com.mojang.brigadier.arguments.ArgumentType;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.network.FriendlyByteBuf;

public interface ArgumentTypeInfo<A extends ArgumentType<?>, T extends ArgumentTypeInfo.Template<A>> {
   T deserializeFromNetwork(FriendlyByteBuf var1);

   T unpack(A var1);

   void serializeToJson(T var1, JsonObject var2);

   void serializeToNetwork(T var1, FriendlyByteBuf var2);

   interface Template<A extends ArgumentType<?>> {
      ArgumentTypeInfo<A, ?> type();

      A instantiate(CommandBuildContext var1);
   }
}
