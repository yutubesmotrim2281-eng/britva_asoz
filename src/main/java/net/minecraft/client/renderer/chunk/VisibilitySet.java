package net.minecraft.client.renderer.chunk;

import java.util.BitSet;
import java.util.Set;
import net.minecraft.core.Direction;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class VisibilitySet {
   private static final int FACINGS = Direction.values().length;
   private final BitSet data = new BitSet(FACINGS * FACINGS);

   public void add(Set<Direction> arg0_m1da978c51865c3a3) {
      for (Direction local3_2_m1da978c51865c3a3 : arg0_m1da978c51865c3a3) {
         for (Direction local5_4_m1da978c51865c3a3 : arg0_m1da978c51865c3a3) {
            this.set(local3_2_m1da978c51865c3a3, local5_4_m1da978c51865c3a3, true);
         }
      }
   }

   @Override
   public String toString() {
      StringBuilder local1_1_mf7cbded649a38b4c = new StringBuilder();
      local1_1_mf7cbded649a38b4c.append(' ');

      for (Direction local5_3_mf7cbded649a38b4c : Direction.values()) {
         local1_1_mf7cbded649a38b4c.append(' ').append(local5_3_mf7cbded649a38b4c.toString().toUpperCase().charAt(0));
      }

      local1_1_mf7cbded649a38b4c.append('\n');

      for (Direction local5_7_mf7cbded649a38b4c : Direction.values()) {
         local1_1_mf7cbded649a38b4c.append(local5_7_mf7cbded649a38b4c.toString().toUpperCase().charAt(0));

         for (Direction local9_9_mf7cbded649a38b4c : Direction.values()) {
            if (local5_7_mf7cbded649a38b4c == local9_9_mf7cbded649a38b4c) {
               local1_1_mf7cbded649a38b4c.append("  ");
            } else {
               boolean local10_11_mf7cbded649a38b4c = this.visibilityBetween(local5_7_mf7cbded649a38b4c, local9_9_mf7cbded649a38b4c);
               local1_1_mf7cbded649a38b4c.append(' ').append((char)(local10_11_mf7cbded649a38b4c ? 'Y' : 'n'));
            }
         }

         local1_1_mf7cbded649a38b4c.append('\n');
      }

      return local1_1_mf7cbded649a38b4c.toString();
   }

   public void setAll(boolean arg0_m59b96ed4c908d1f0) {
      this.data.set(0, this.data.size(), arg0_m59b96ed4c908d1f0);
   }

   public void set(Direction arg0_md2b6ca129fc78758, Direction arg1_md2b6ca129fc78758, boolean arg2_md2b6ca129fc78758) {
      this.data.set(arg0_md2b6ca129fc78758.ordinal() + arg1_md2b6ca129fc78758.ordinal() * FACINGS, arg2_md2b6ca129fc78758);
      this.data.set(arg1_md2b6ca129fc78758.ordinal() + arg0_md2b6ca129fc78758.ordinal() * FACINGS, arg2_md2b6ca129fc78758);
   }

   public boolean visibilityBetween(Direction arg0_m0ebc59f10d72b64d, Direction arg1_m0ebc59f10d72b64d) {
      return this.data.get(arg0_m0ebc59f10d72b64d.ordinal() + arg1_m0ebc59f10d72b64d.ordinal() * FACINGS);
   }
}
