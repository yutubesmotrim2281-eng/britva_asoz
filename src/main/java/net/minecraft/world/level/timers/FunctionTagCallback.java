package net.minecraft.world.level.timers;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.functions.CommandFunction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.ServerFunctionManager;

public class FunctionTagCallback implements TimerCallback<MinecraftServer> {
   final ResourceLocation tagId;

   public FunctionTagCallback(ResourceLocation arg0_mba850ee444a95b9e) {
      this.tagId = arg0_mba850ee444a95b9e;
   }

   public void handle(MinecraftServer arg0_m2c9c0eeb3346c862, TimerQueue<MinecraftServer> arg1_m2c9c0eeb3346c862, long arg2_m2c9c0eeb3346c862) {
      ServerFunctionManager local5_1_m2c9c0eeb3346c862 = arg0_m2c9c0eeb3346c862.getFunctions();

      for (CommandFunction<CommandSourceStack> local7_3_m2c9c0eeb3346c862 : local5_1_m2c9c0eeb3346c862.getTag(this.tagId)) {
         local5_1_m2c9c0eeb3346c862.execute(local7_3_m2c9c0eeb3346c862, local5_1_m2c9c0eeb3346c862.getGameLoopSender());
      }
   }

   public static class Serializer extends TimerCallback.Serializer<MinecraftServer, FunctionTagCallback> {
      public Serializer() {
         super(ResourceLocation.withDefaultNamespace("function_tag"), FunctionTagCallback.class);
      }

      public FunctionTagCallback deserialize(CompoundTag var1) {
         ResourceLocation var2 = ResourceLocation.parse(var1.getString("Name"));
         return new FunctionTagCallback(var2);
      }

      public void serialize(CompoundTag var1, FunctionTagCallback var2) {
         var1.putString("Name", var2.tagId.toString());
      }
   }
}
