package baritone.api.event.events;

import net.minecraft.core.BlockPos;

public final class BlockInteractEvent {
   private final BlockPos pos;
   private final BlockInteractEvent.Type type;

   public final BlockInteractEvent.Type getType() {
      return this.type;
   }

   public BlockInteractEvent(BlockPos arg0_m3b7aa86908f6546f, BlockInteractEvent.Type arg1_m3b7aa86908f6546f) {
      this.pos = arg0_m3b7aa86908f6546f;
      this.type = arg1_m3b7aa86908f6546f;
   }

   public final BlockPos getPos() {
      return this.pos;
   }

   public enum Type {
      START_BREAK,
      USE;
   }
}
