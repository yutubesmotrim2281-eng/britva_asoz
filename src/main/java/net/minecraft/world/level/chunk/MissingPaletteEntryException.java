package net.minecraft.world.level.chunk;

public class MissingPaletteEntryException extends RuntimeException {
   public MissingPaletteEntryException(int arg0_ma775c5deac660ba8) {
      super("Missing Palette entry for index " + arg0_ma775c5deac660ba8 + ".");
   }
}
