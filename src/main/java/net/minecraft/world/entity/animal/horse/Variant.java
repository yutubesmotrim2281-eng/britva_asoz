package net.minecraft.world.entity.animal.horse;

import com.mojang.serialization.Codec;
import java.util.function.IntFunction;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.StringRepresentable;

public enum Variant implements StringRepresentable {
   WHITE(0, "white"),
   CREAMY(1, "creamy"),
   CHESTNUT(2, "chestnut"),
   BROWN(3, "brown"),
   BLACK(4, "black"),
   GRAY(5, "gray"),
   DARK_BROWN(6, "dark_brown");

   public static final Codec<Variant> CODEC = StringRepresentable.fromEnum(Variant::values);
   private static final IntFunction<Variant> BY_ID = ByIdMap.continuous(Variant::getId, values(), ByIdMap.OutOfBoundsStrategy.WRAP);
   private final int id;
   private final String name;

   Variant(int arg2_m64d530b5ecf42224, String arg3_m64d530b5ecf42224) {
      this.id = arg2_m64d530b5ecf42224;
      this.name = arg3_m64d530b5ecf42224;
   }

   public int getId() {
      return this.id;
   }

   public static Variant byId(int arg0_m200a8595dce70895) {
      return BY_ID.apply(arg0_m200a8595dce70895);
   }

   @Override
   public String getSerializedName() {
      return this.name;
   }
}
