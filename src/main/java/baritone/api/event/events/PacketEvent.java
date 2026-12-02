package baritone.api.event.events;

import baritone.api.event.events.type.EventState;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;

public final class PacketEvent {
   private final Connection networkManager;
   private final EventState state;
   private final Packet<?> packet;

   public final EventState getState() {
      return this.state;
   }

   public final Packet<?> getPacket() {
      return this.packet;
   }

   public PacketEvent(Connection arg0_mb8bb5619eba6ca1d, EventState arg1_mb8bb5619eba6ca1d, Packet<?> arg2_mb8bb5619eba6ca1d) {
      this.networkManager = arg0_mb8bb5619eba6ca1d;
      this.state = arg1_mb8bb5619eba6ca1d;
      this.packet = arg2_mb8bb5619eba6ca1d;
   }

   public final Connection getNetworkManager() {
      return this.networkManager;
   }

   public final <T extends Packet<?>> T cast() {
      return (T)this.packet;
   }
}
