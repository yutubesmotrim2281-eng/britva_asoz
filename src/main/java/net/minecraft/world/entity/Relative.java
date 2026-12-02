package net.minecraft.world.entity;

import io.netty.buffer.ByteBuf;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public enum Relative {
   X(0),
   Y(1),
   Z(2),
   Y_ROT(3),
   X_ROT(4),
   DELTA_X(5),
   DELTA_Y(6),
   DELTA_Z(7),
   ROTATE_DELTA(8);

   public static final Set<Relative> ALL = Set.of(values());
   public static final Set<Relative> ROTATION = Set.of(X_ROT, Y_ROT);
   public static final Set<Relative> DELTA = Set.of(DELTA_X, DELTA_Y, DELTA_Z, ROTATE_DELTA);
   public static final StreamCodec<ByteBuf, Set<Relative>> SET_STREAM_CODEC = ByteBufCodecs.INT.map(Relative::unpack, Relative::pack);
   private final int bit;

   @SafeVarargs
   public static Set<Relative> union(Set<Relative>... arg0_m1b49de72af83425c) {
      HashSet<Relative> local1_1_m1b49de72af83425c = new HashSet<>();

      for (Set<Relative> local5_3_m1b49de72af83425c : arg0_m1b49de72af83425c) {
         local1_1_m1b49de72af83425c.addAll(local5_3_m1b49de72af83425c);
      }

      return local1_1_m1b49de72af83425c;
   }

   Relative(int arg2_m0ae65ecf84655e29) {
      this.bit = arg2_m0ae65ecf84655e29;
   }

   private int getMask() {
      return 1 << this.bit;
   }

   private boolean isSet(int arg0_m5eb7d74ba364b049) {
      return (arg0_m5eb7d74ba364b049 & this.getMask()) == this.getMask();
   }

   public static Set<Relative> unpack(int arg0_mf8b01fdb58c38b89) {
      Set<Relative> local1_1_mf8b01fdb58c38b89 = EnumSet.noneOf(Relative.class);

      for (Relative local5_3_mf8b01fdb58c38b89 : values()) {
         if (local5_3_mf8b01fdb58c38b89.isSet(arg0_mf8b01fdb58c38b89)) {
            local1_1_mf8b01fdb58c38b89.add(local5_3_mf8b01fdb58c38b89);
         }
      }

      return local1_1_mf8b01fdb58c38b89;
   }

   public static int pack(Set<Relative> arg0_m655a1aa86aa35ac6) {
      int local1_1_m655a1aa86aa35ac6 = 0;

      for (Relative local3_3_m655a1aa86aa35ac6 : arg0_m655a1aa86aa35ac6) {
         local1_1_m655a1aa86aa35ac6 |= local3_3_m655a1aa86aa35ac6.getMask();
      }

      return local1_1_m655a1aa86aa35ac6;
   }
}
