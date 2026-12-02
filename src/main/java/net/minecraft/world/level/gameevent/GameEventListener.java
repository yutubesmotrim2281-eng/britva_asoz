package net.minecraft.world.level.gameevent;

import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

public interface GameEventListener {
   boolean handleGameEvent(ServerLevel var1, Holder<GameEvent> var2, GameEvent.Context var3, Vec3 var4);

   PositionSource getListenerSource();

   default GameEventListener.DeliveryMode getDeliveryMode() {
      return GameEventListener.DeliveryMode.UNSPECIFIED;
   }

   int getListenerRadius();

   enum DeliveryMode {
      UNSPECIFIED,
      BY_DISTANCE;
   }

   interface Provider<T extends GameEventListener> {
      T getListener();
   }
}
