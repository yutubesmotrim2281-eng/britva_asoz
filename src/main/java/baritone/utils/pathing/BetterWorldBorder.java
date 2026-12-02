package baritone.utils.pathing;

import net.minecraft.world.level.border.WorldBorder;

public class BetterWorldBorder {
   private final double minX;
   private final double maxX;
   private final double minZ;
   private final double maxZ;

   public boolean canPlaceAt(int arg0_m47a87baaa7768f99, int arg1_m47a87baaa7768f99) {
      return arg0_m47a87baaa7768f99 > this.minX
         && arg0_m47a87baaa7768f99 + 1 < this.maxX
         && arg1_m47a87baaa7768f99 > this.minZ
         && arg1_m47a87baaa7768f99 + 1 < this.maxZ;
   }

   public boolean entirelyContains(int arg0_mfb44b25018fca7ec, int arg1_mfb44b25018fca7ec) {
      return arg0_mfb44b25018fca7ec + 1 > this.minX
         && arg0_mfb44b25018fca7ec < this.maxX
         && arg1_mfb44b25018fca7ec + 1 > this.minZ
         && arg1_mfb44b25018fca7ec < this.maxZ;
   }

   public BetterWorldBorder(WorldBorder arg0_m556ff9f29a0b1d4d) {
      this.minX = arg0_m556ff9f29a0b1d4d.getMinX();
      this.maxX = arg0_m556ff9f29a0b1d4d.getMaxX();
      this.minZ = arg0_m556ff9f29a0b1d4d.getMinZ();
      this.maxZ = arg0_m556ff9f29a0b1d4d.getMaxZ();
   }
}
