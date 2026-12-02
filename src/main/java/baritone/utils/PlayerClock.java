package baritone.utils;

import java.lang.ref.WeakReference;
import net.minecraft.client.player.LocalPlayer;

public final class PlayerClock {
   private WeakReference<LocalPlayer> player = new WeakReference<>(null);
   private int base;
   private int last;

   public int now(LocalPlayer arg0_m9f25100dc4fa9975) {
      if (arg0_m9f25100dc4fa9975 == null) {
         return this.last;
      }

      if (this.player.get() != arg0_m9f25100dc4fa9975) {
         this.player = new WeakReference<>(arg0_m9f25100dc4fa9975);
         this.base = this.last + 1 - arg0_m9f25100dc4fa9975.tickCount;
      }

      this.last = this.base + arg0_m9f25100dc4fa9975.tickCount;
      return this.last;
   }
}
