package net.minecraft.commands.arguments.coordinates;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Objects;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;

public class LocalCoordinates implements Coordinates {
   public static final char PREFIX_LOCAL_COORDINATE = '^';
   private final double left;
   private final double up;
   private final double forwards;

   private static double readDouble(StringReader arg0_me9383f06a654b1d8, int arg1_me9383f06a654b1d8) throws CommandSyntaxException {
      if (!arg0_me9383f06a654b1d8.canRead()) {
         throw WorldCoordinate.ERROR_EXPECTED_DOUBLE.createWithContext(arg0_me9383f06a654b1d8);
      } else if (arg0_me9383f06a654b1d8.peek() != '^') {
         arg0_me9383f06a654b1d8.setCursor(arg1_me9383f06a654b1d8);
         throw Vec3Argument.ERROR_MIXED_TYPE.createWithContext(arg0_me9383f06a654b1d8);
      } else {
         arg0_me9383f06a654b1d8.skip();
         return arg0_me9383f06a654b1d8.canRead() && arg0_me9383f06a654b1d8.peek() != ' ' ? arg0_me9383f06a654b1d8.readDouble() : 0.0;
      }
   }

   public static LocalCoordinates parse(StringReader arg0_m9b38722c75affea9) throws CommandSyntaxException {
      int local1_1_m9b38722c75affea9 = arg0_m9b38722c75affea9.getCursor();
      double local2_2_m9b38722c75affea9 = readDouble(arg0_m9b38722c75affea9, local1_1_m9b38722c75affea9);
      if (arg0_m9b38722c75affea9.canRead() && arg0_m9b38722c75affea9.peek() == ' ') {
         arg0_m9b38722c75affea9.skip();
         double local4_3_m9b38722c75affea9 = readDouble(arg0_m9b38722c75affea9, local1_1_m9b38722c75affea9);
         if (arg0_m9b38722c75affea9.canRead() && arg0_m9b38722c75affea9.peek() == ' ') {
            arg0_m9b38722c75affea9.skip();
            double local6_4_m9b38722c75affea9 = readDouble(arg0_m9b38722c75affea9, local1_1_m9b38722c75affea9);
            return new LocalCoordinates(local2_2_m9b38722c75affea9, local4_3_m9b38722c75affea9, local6_4_m9b38722c75affea9);
         } else {
            arg0_m9b38722c75affea9.setCursor(local1_1_m9b38722c75affea9);
            throw Vec3Argument.ERROR_NOT_COMPLETE.createWithContext(arg0_m9b38722c75affea9);
         }
      } else {
         arg0_m9b38722c75affea9.setCursor(local1_1_m9b38722c75affea9);
         throw Vec3Argument.ERROR_NOT_COMPLETE.createWithContext(arg0_m9b38722c75affea9);
      }
   }

   @Override
   public boolean equals(Object arg0_m9ecc1a87a76a057d) {
      if (this == arg0_m9ecc1a87a76a057d) {
         return true;
      } else {
         return arg0_m9ecc1a87a76a057d instanceof LocalCoordinates local2_2_m9ecc1a87a76a057d
            ? this.left == local2_2_m9ecc1a87a76a057d.left && this.up == local2_2_m9ecc1a87a76a057d.up && this.forwards == local2_2_m9ecc1a87a76a057d.forwards
            : false;
      }
   }

   @Override
   public int hashCode() {
      return Objects.hash(this.left, this.up, this.forwards);
   }

   @Override
   public Vec3 getPosition(CommandSourceStack arg0_m37dcda3a09dc507f) {
      Vec2 local2_1_m37dcda3a09dc507f = arg0_m37dcda3a09dc507f.getRotation();
      Vec3 local3_2_m37dcda3a09dc507f = arg0_m37dcda3a09dc507f.getAnchor().apply(arg0_m37dcda3a09dc507f);
      float local4_3_m37dcda3a09dc507f = Mth.cos((local2_1_m37dcda3a09dc507f.y + 90.0F) * (float) (Math.PI / 180.0));
      float local5_4_m37dcda3a09dc507f = Mth.sin((local2_1_m37dcda3a09dc507f.y + 90.0F) * (float) (Math.PI / 180.0));
      float local6_5_m37dcda3a09dc507f = Mth.cos(-local2_1_m37dcda3a09dc507f.x * (float) (Math.PI / 180.0));
      float local7_6_m37dcda3a09dc507f = Mth.sin(-local2_1_m37dcda3a09dc507f.x * (float) (Math.PI / 180.0));
      float local8_7_m37dcda3a09dc507f = Mth.cos((-local2_1_m37dcda3a09dc507f.x + 90.0F) * (float) (Math.PI / 180.0));
      float local9_8_m37dcda3a09dc507f = Mth.sin((-local2_1_m37dcda3a09dc507f.x + 90.0F) * (float) (Math.PI / 180.0));
      Vec3 local10_9_m37dcda3a09dc507f = new Vec3(
         local4_3_m37dcda3a09dc507f * local6_5_m37dcda3a09dc507f, local7_6_m37dcda3a09dc507f, local5_4_m37dcda3a09dc507f * local6_5_m37dcda3a09dc507f
      );
      Vec3 local11_10_m37dcda3a09dc507f = new Vec3(
         local4_3_m37dcda3a09dc507f * local8_7_m37dcda3a09dc507f, local9_8_m37dcda3a09dc507f, local5_4_m37dcda3a09dc507f * local8_7_m37dcda3a09dc507f
      );
      Vec3 local12_11_m37dcda3a09dc507f = local10_9_m37dcda3a09dc507f.cross(local11_10_m37dcda3a09dc507f).scale(-1.0);
      double local13_12_m37dcda3a09dc507f = local10_9_m37dcda3a09dc507f.x * this.forwards
         + local11_10_m37dcda3a09dc507f.x * this.up
         + local12_11_m37dcda3a09dc507f.x * this.left;
      double local15_13_m37dcda3a09dc507f = local10_9_m37dcda3a09dc507f.y * this.forwards
         + local11_10_m37dcda3a09dc507f.y * this.up
         + local12_11_m37dcda3a09dc507f.y * this.left;
      double local17_14_m37dcda3a09dc507f = local10_9_m37dcda3a09dc507f.z * this.forwards
         + local11_10_m37dcda3a09dc507f.z * this.up
         + local12_11_m37dcda3a09dc507f.z * this.left;
      return new Vec3(
         local3_2_m37dcda3a09dc507f.x + local13_12_m37dcda3a09dc507f,
         local3_2_m37dcda3a09dc507f.y + local15_13_m37dcda3a09dc507f,
         local3_2_m37dcda3a09dc507f.z + local17_14_m37dcda3a09dc507f
      );
   }

   @Override
   public boolean isXRelative() {
      return true;
   }

   @Override
   public Vec2 getRotation(CommandSourceStack arg0_m6365332e2f061c65) {
      return Vec2.ZERO;
   }

   public LocalCoordinates(double arg0_m6d93a78a582c58ed, double arg1_m6d93a78a582c58ed, double arg2_m6d93a78a582c58ed) {
      this.left = arg0_m6d93a78a582c58ed;
      this.up = arg1_m6d93a78a582c58ed;
      this.forwards = arg2_m6d93a78a582c58ed;
   }

   @Override
   public boolean isYRelative() {
      return true;
   }

   @Override
   public boolean isZRelative() {
      return true;
   }
}
