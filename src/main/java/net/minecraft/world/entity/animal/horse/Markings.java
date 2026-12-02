package net.minecraft.world.entity.animal.horse;

import java.util.function.IntFunction;
import net.minecraft.util.ByIdMap;

public enum Markings {
   NONE(0),
   WHITE(1),
   WHITE_FIELD(2),
   WHITE_DOTS(3),
   BLACK_DOTS(4);

   private static final IntFunction<Markings> BY_ID = ByIdMap.continuous(Markings::getId, values(), ByIdMap.OutOfBoundsStrategy.WRAP);
   private final int id;

   Markings(int arg2_mae351baa5405d05c) {
      this.id = arg2_mae351baa5405d05c;
   }

   public int getId() {
      return this.id;
   }

   public static Markings byId(int arg0_m72f7249e307d4d11) {
      return BY_ID.apply(arg0_m72f7249e307d4d11);
   }
}
