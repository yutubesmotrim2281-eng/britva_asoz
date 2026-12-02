package net.minecraft.world.item;

import net.minecraft.network.protocol.game.ClientboundCooldownPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

public class ServerItemCooldowns extends ItemCooldowns {
   private final ServerPlayer player;

   @Override
   protected void onCooldownEnded(ResourceLocation arg0_m2c9eb2bdec44209a) {
      super.onCooldownEnded(arg0_m2c9eb2bdec44209a);
      this.player.connection.send(new ClientboundCooldownPacket(arg0_m2c9eb2bdec44209a, 0));
   }

   public ServerItemCooldowns(ServerPlayer arg0_medc41e55b2ead7ac) {
      this.player = arg0_medc41e55b2ead7ac;
   }

   @Override
   protected void onCooldownStarted(ResourceLocation arg0_m9e512a664de461cd, int arg1_m9e512a664de461cd) {
      super.onCooldownStarted(arg0_m9e512a664de461cd, arg1_m9e512a664de461cd);
      this.player.connection.send(new ClientboundCooldownPacket(arg0_m9e512a664de461cd, arg1_m9e512a664de461cd));
   }
}
