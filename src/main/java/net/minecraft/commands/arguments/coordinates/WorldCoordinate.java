package net.minecraft.commands.arguments.coordinates;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import net.minecraft.network.chat.Component;

public class WorldCoordinate {
   private static final char PREFIX_RELATIVE = '~';
   public static final SimpleCommandExceptionType ERROR_EXPECTED_DOUBLE = new SimpleCommandExceptionType(Component.translatable("argument.pos.missing.double"));
   public static final SimpleCommandExceptionType ERROR_EXPECTED_INT = new SimpleCommandExceptionType(Component.translatable("argument.pos.missing.int"));
   private final boolean relative;
   private final double value;

   public static WorldCoordinate parseDouble(StringReader arg0_m26ba422e389a5408, boolean arg1_m26ba422e389a5408) throws CommandSyntaxException {
      if (arg0_m26ba422e389a5408.canRead() && arg0_m26ba422e389a5408.peek() == '^') {
         throw Vec3Argument.ERROR_MIXED_TYPE.createWithContext(arg0_m26ba422e389a5408);
      }

      if (!arg0_m26ba422e389a5408.canRead()) {
         throw ERROR_EXPECTED_DOUBLE.createWithContext(arg0_m26ba422e389a5408);
      }

      boolean local2_3_m26ba422e389a5408 = isRelative(arg0_m26ba422e389a5408);
      int local3_4_m26ba422e389a5408 = arg0_m26ba422e389a5408.getCursor();
      double local4_7_m26ba422e389a5408 = arg0_m26ba422e389a5408.canRead() && arg0_m26ba422e389a5408.peek() != ' ' ? arg0_m26ba422e389a5408.readDouble() : 0.0;
      String local6_8_m26ba422e389a5408 = arg0_m26ba422e389a5408.getString().substring(local3_4_m26ba422e389a5408, arg0_m26ba422e389a5408.getCursor());
      if (local2_3_m26ba422e389a5408 && local6_8_m26ba422e389a5408.isEmpty()) {
         return new WorldCoordinate(true, 0.0);
      }

      if (!local6_8_m26ba422e389a5408.contains(".") && !local2_3_m26ba422e389a5408 && arg1_m26ba422e389a5408) {
         local4_7_m26ba422e389a5408 += 0.5;
      }

      return new WorldCoordinate(local2_3_m26ba422e389a5408, local4_7_m26ba422e389a5408);
   }

   public WorldCoordinate(boolean arg0_m2b76c26c9e419db3, double arg1_m2b76c26c9e419db3) {
      this.relative = arg0_m2b76c26c9e419db3;
      this.value = arg1_m2b76c26c9e419db3;
   }

   @Override
   public int hashCode() {
      int local1_3_mcaf003b6d6483cde = this.relative ? 1 : 0;
      long local2_4_mcaf003b6d6483cde = Double.doubleToLongBits(this.value);
      return 31 * local1_3_mcaf003b6d6483cde + (int)(local2_4_mcaf003b6d6483cde ^ local2_4_mcaf003b6d6483cde >>> 32);
   }

   @Override
   public boolean equals(Object arg0_mae9a27dbbd41cdbb) {
      if (this == arg0_mae9a27dbbd41cdbb) {
         return true;
      } else if (arg0_mae9a27dbbd41cdbb instanceof WorldCoordinate local2_2_mae9a27dbbd41cdbb) {
         return this.relative != local2_2_mae9a27dbbd41cdbb.relative ? false : Double.compare(local2_2_mae9a27dbbd41cdbb.value, this.value) == 0;
      } else {
         return false;
      }
   }

   public static WorldCoordinate parseInt(StringReader arg0_mb7a988da333bfee9) throws CommandSyntaxException {
      if (arg0_mb7a988da333bfee9.canRead() && arg0_mb7a988da333bfee9.peek() == '^') {
         throw Vec3Argument.ERROR_MIXED_TYPE.createWithContext(arg0_mb7a988da333bfee9);
      }

      if (!arg0_mb7a988da333bfee9.canRead()) {
         throw ERROR_EXPECTED_INT.createWithContext(arg0_mb7a988da333bfee9);
      }

      boolean local1_3_mb7a988da333bfee9 = isRelative(arg0_mb7a988da333bfee9);
      double local2_6_mb7a988da333bfee9;
      if (arg0_mb7a988da333bfee9.canRead() && arg0_mb7a988da333bfee9.peek() != ' ') {
         local2_6_mb7a988da333bfee9 = local1_3_mb7a988da333bfee9 ? arg0_mb7a988da333bfee9.readDouble() : arg0_mb7a988da333bfee9.readInt();
      } else {
         local2_6_mb7a988da333bfee9 = 0.0;
      }

      return new WorldCoordinate(local1_3_mb7a988da333bfee9, local2_6_mb7a988da333bfee9);
   }

   public double get(double arg0_m1362de152b59d128) {
      return this.relative ? this.value + arg0_m1362de152b59d128 : this.value;
   }

   public static boolean isRelative(StringReader arg0_me326ca5c2795e1f5) {
      boolean local1_1_me326ca5c2795e1f5;
      if (arg0_me326ca5c2795e1f5.peek() == '~') {
         local1_1_me326ca5c2795e1f5 = true;
         arg0_me326ca5c2795e1f5.skip();
      } else {
         local1_1_me326ca5c2795e1f5 = false;
      }

      return local1_1_me326ca5c2795e1f5;
   }

   public boolean isRelative() {
      return this.relative;
   }
}
