package baritone.api.process;

import baritone.api.utils.BlockOptionalMeta;
import baritone.api.utils.BlockOptionalMetaLookup;
import java.util.stream.Stream;
import net.minecraft.world.level.block.Block;

public interface IMineProcess extends IBaritoneProcess {
   default void mine(Block... arg0_m041e9fcc45e6f80e) {
      this.mine(0, arg0_m041e9fcc45e6f80e);
   }

   default void mine(int arg0_m1971b3a013762622, Block... arg1_m1971b3a013762622) {
      this.mine(
         arg0_m1971b3a013762622, new BlockOptionalMetaLookup(Stream.of(arg1_m1971b3a013762622).map(BlockOptionalMeta::new).toArray(BlockOptionalMeta[]::new))
      );
   }

   default void mine(int arg0_m14a30d4a971ddb3b, BlockOptionalMeta... arg1_m14a30d4a971ddb3b) {
      this.mine(arg0_m14a30d4a971ddb3b, new BlockOptionalMetaLookup(arg1_m14a30d4a971ddb3b));
   }

   void mine(int var1, BlockOptionalMetaLookup var2);

   default void mineByName(String... arg0_m6548dafb79da0719) {
      this.mineByName(0, arg0_m6548dafb79da0719);
   }

   void mineByName(int var1, String... var2);

   default void mine(BlockOptionalMetaLookup arg0_mfabc522357ff1b42) {
      this.mine(0, arg0_mfabc522357ff1b42);
   }

   default void cancel() {
      this.onLostControl();
   }

   default void mine(BlockOptionalMeta... arg0_m6a80c8b66e2ecc62) {
      this.mine(0, arg0_m6a80c8b66e2ecc62);
   }
}
