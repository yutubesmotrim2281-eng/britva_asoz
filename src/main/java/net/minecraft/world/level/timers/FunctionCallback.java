package net.minecraft.world.level.timers;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.functions.CommandFunction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.ServerFunctionManager;

public class FunctionCallback implements TimerCallback<MinecraftServer> {
   final ResourceLocation functionId;

   public void handle(MinecraftServer arg0_m4e6d73559bf6c47d, TimerQueue<MinecraftServer> arg1_m4e6d73559bf6c47d, long arg2_m4e6d73559bf6c47d) {
      ServerFunctionManager local5_1_m4e6d73559bf6c47d = arg0_m4e6d73559bf6c47d.getFunctions();
      local5_1_m4e6d73559bf6c47d.get(this.functionId)
         .ifPresent(
            arg1_m47f5a7644f0bfe1c -> local5_1_m4e6d73559bf6c47d.execute(
               (CommandFunction<CommandSourceStack>)arg1_m47f5a7644f0bfe1c, local5_1_m4e6d73559bf6c47d.getGameLoopSender()
            )
         );
   }

   public FunctionCallback(ResourceLocation arg0_m7839cdaec3b28656) {
      this.functionId = arg0_m7839cdaec3b28656;
   }

   public static class Serializer extends TimerCallback.Serializer<MinecraftServer, FunctionCallback> {
      public void serialize(CompoundTag var1, FunctionCallback var2) {
         var1.putString("Name", var2.functionId.toString());
      }

      public Serializer() {
         super(ResourceLocation.withDefaultNamespace("function"), FunctionCallback.class);
      }

      public FunctionCallback deserialize(CompoundTag var1) {
         ResourceLocation var2 = ResourceLocation.parse(var1.getString("Name"));
         return new FunctionCallback(var2);
      }
   }
}
