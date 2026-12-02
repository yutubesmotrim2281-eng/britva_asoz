package com.mojang.realmsclient;

import java.util.Locale;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public enum Unit {
   B,
   KB,
   MB,
   GB;

   private static final int BASE_UNIT = 1024;

   public static Unit getLargest(long arg0_m13aa9d3bafb01f10) {
      if (arg0_m13aa9d3bafb01f10 < 1024L) {
         return B;
      }

      try {
         int local2_2_m13aa9d3bafb01f10 = (int)(Math.log(arg0_m13aa9d3bafb01f10) / Math.log(1024.0));
         String local3_3_m13aa9d3bafb01f10 = String.valueOf("KMGTPE".charAt(local2_2_m13aa9d3bafb01f10 - 1));
         return valueOf(local3_3_m13aa9d3bafb01f10 + "B");
      } catch (Exception local2_6_m13aa9d3bafb01f10) {
         return GB;
      }
   }

   public static double convertTo(long arg0_mc3b9486dc80ad1e5, Unit arg1_mc3b9486dc80ad1e5) {
      return arg1_mc3b9486dc80ad1e5 == B ? arg0_mc3b9486dc80ad1e5 : arg0_mc3b9486dc80ad1e5 / Math.pow(1024.0, arg1_mc3b9486dc80ad1e5.ordinal());
   }

   public static String humanReadable(long arg0_m33354d1c886ced6e) {
      int local2_1_m33354d1c886ced6e = 1024;
      if (arg0_m33354d1c886ced6e < 1024L) {
         return arg0_m33354d1c886ced6e + " B";
      }

      int local3_3_m33354d1c886ced6e = (int)(Math.log(arg0_m33354d1c886ced6e) / Math.log(1024.0));
      String local4_4_m33354d1c886ced6e = "KMGTPE".charAt(local3_3_m33354d1c886ced6e - 1) + "";
      return String.format(Locale.ROOT, "%.1f %sB", arg0_m33354d1c886ced6e / Math.pow(1024.0, local3_3_m33354d1c886ced6e), local4_4_m33354d1c886ced6e);
   }

   public static String humanReadable(long arg0_me8f00925ae018def, Unit arg1_me8f00925ae018def) {
      return String.format(
         Locale.ROOT,
         "%." + (arg1_me8f00925ae018def == GB ? "1" : "0") + "f %s",
         convertTo(arg0_me8f00925ae018def, arg1_me8f00925ae018def),
         arg1_me8f00925ae018def.name()
      );
   }
}
