package sg;

import java.util.Arrays;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

public final class WorldGeometryChangeHooks {
   private static volatile sg.WorldGeometryChangeHooks.Listener[] listeners = new sg.WorldGeometryChangeHooks.Listener[0];

   private WorldGeometryChangeHooks() {
   }

   public static synchronized void removeListener(sg.WorldGeometryChangeHooks.Listener listener) {
      sg.WorldGeometryChangeHooks.Listener[] snapshot = listeners;

      for (int index = 0; index < snapshot.length; index++) {
         if (snapshot[index] == listener) {
            sg.WorldGeometryChangeHooks.Listener[] remainingListeners = new sg.WorldGeometryChangeHooks.Listener[snapshot.length - 1];
            System.arraycopy(snapshot, 0, remainingListeners, 0, index);
            System.arraycopy(
               snapshot,
               index + 1,
               remainingListeners,
               index,
               snapshot.length - index - 1
            );
            listeners = remainingListeners;
            return;
         }
      }
   }

   public static void notifyChunkChanged(Level level, int chunkX, int chunkZ) {
      sg.WorldGeometryChangeHooks.Listener[] snapshot = listeners;

      for (sg.WorldGeometryChangeHooks.Listener listener : snapshot) {
         listener.onChunkChanged(level, chunkX, chunkZ);
      }
   }

   public static synchronized void addListener(sg.WorldGeometryChangeHooks.Listener listener) {
      sg.WorldGeometryChangeHooks.Listener[] snapshot = listeners;

      for (sg.WorldGeometryChangeHooks.Listener existingListener : snapshot) {
         if (existingListener == listener) {
            return;
         }
      }

      sg.WorldGeometryChangeHooks.Listener[] expandedListeners = Arrays.copyOf(snapshot, snapshot.length + 1);
      expandedListeners[snapshot.length] = listener;
      listeners = expandedListeners;
   }

   public static void notifyBlockChanged(Level level, BlockPos position) {
      sg.WorldGeometryChangeHooks.Listener[] snapshot = listeners;
      if (snapshot.length != 0) {
         int x = position.getX();
         int y = position.getY();
         int z = position.getZ();

         for (sg.WorldGeometryChangeHooks.Listener listener : snapshot) {
            listener.onBlockChanged(level, x, y, z);
         }
      }
   }

   public interface Listener {
      void onChunkChanged(Level level, int chunkX, int chunkZ);

      void onBlockChanged(Level level, int x, int y, int z);
   }
}
