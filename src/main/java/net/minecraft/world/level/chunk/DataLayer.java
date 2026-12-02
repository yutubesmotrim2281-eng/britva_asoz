package net.minecraft.world.level.chunk;

import java.util.Arrays;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.util.VisibleForDebug;

public class DataLayer {
   public static final int LAYER_COUNT = 16;
   public static final int LAYER_SIZE = 128;
   public static final int SIZE = 2048;
   private static final int NIBBLE_SIZE = 4;
   @Nullable
   protected byte[] data;
   private int defaultValue;

   @net.minecraft.util.VisibleForDebug
   public String layerToString(int arg0_m2145d6131c466fd5) {
      StringBuilder local2_1_m2145d6131c466fd5 = new StringBuilder();

      for (int local3_2_m2145d6131c466fd5 = 0; local3_2_m2145d6131c466fd5 < 256; local3_2_m2145d6131c466fd5++) {
         local2_1_m2145d6131c466fd5.append(Integer.toHexString(this.get(local3_2_m2145d6131c466fd5)));
         if ((local3_2_m2145d6131c466fd5 & 15) == 15) {
            local2_1_m2145d6131c466fd5.append("\n");
         }
      }

      return local2_1_m2145d6131c466fd5.toString();
   }

   private int get(int arg0_m2c6ed6714adc21c4) {
      if (this.data == null) {
         return this.defaultValue;
      }

      int local2_2_m2c6ed6714adc21c4 = getByteIndex(arg0_m2c6ed6714adc21c4);
      int local3_3_m2c6ed6714adc21c4 = getNibbleIndex(arg0_m2c6ed6714adc21c4);
      return this.data[local2_2_m2c6ed6714adc21c4] >> 4 * local3_3_m2c6ed6714adc21c4 & 15;
   }

   public DataLayer(int arg0_m38a0d8f49dfaf639) {
      this.defaultValue = arg0_m38a0d8f49dfaf639;
   }

   public int get(int arg0_m9747aa91e95a0098, int arg1_m9747aa91e95a0098, int arg2_m9747aa91e95a0098) {
      return this.get(getIndex(arg0_m9747aa91e95a0098, arg1_m9747aa91e95a0098, arg2_m9747aa91e95a0098));
   }

   public void set(int arg0_m47077b339085ef02, int arg1_m47077b339085ef02, int arg2_m47077b339085ef02, int arg3_m47077b339085ef02) {
      this.set(getIndex(arg0_m47077b339085ef02, arg1_m47077b339085ef02, arg2_m47077b339085ef02), arg3_m47077b339085ef02);
   }

   private static int getNibbleIndex(int arg0_m84c792b26b71a550) {
      return arg0_m84c792b26b71a550 & 1;
   }

   @Override
   public String toString() {
      StringBuilder local1_1_m326f800659436da3 = new StringBuilder();

      for (int local2_2_m326f800659436da3 = 0; local2_2_m326f800659436da3 < 4096; local2_2_m326f800659436da3++) {
         local1_1_m326f800659436da3.append(Integer.toHexString(this.get(local2_2_m326f800659436da3)));
         if ((local2_2_m326f800659436da3 & 15) == 15) {
            local1_1_m326f800659436da3.append("\n");
         }

         if ((local2_2_m326f800659436da3 & 0xFF) == 255) {
            local1_1_m326f800659436da3.append("\n");
         }
      }

      return local1_1_m326f800659436da3.toString();
   }

   public boolean isDefinitelyHomogenous() {
      return this.data == null;
   }

   private static byte packFilled(int arg0_ma1fbf629481c6395) {
      byte local1_1_ma1fbf629481c6395 = (byte)arg0_ma1fbf629481c6395;

      for (int local2_2_ma1fbf629481c6395 = 4; local2_2_ma1fbf629481c6395 < 8; local2_2_ma1fbf629481c6395 += 4) {
         local1_1_ma1fbf629481c6395 = (byte)(local1_1_ma1fbf629481c6395 | arg0_ma1fbf629481c6395 << local2_2_ma1fbf629481c6395);
      }

      return local1_1_ma1fbf629481c6395;
   }

   private static int getByteIndex(int arg0_m0ff637af78c4d1f8) {
      return arg0_m0ff637af78c4d1f8 >> 1;
   }

   private static int getIndex(int arg0_m598aba862b43571d, int arg1_m598aba862b43571d, int arg2_m598aba862b43571d) {
      return arg1_m598aba862b43571d << 8 | arg2_m598aba862b43571d << 4 | arg0_m598aba862b43571d;
   }

   private void set(int arg0_maf065559d944744b, int arg1_maf065559d944744b) {
      byte[] local3_1_maf065559d944744b = this.getData();
      int local4_2_maf065559d944744b = getByteIndex(arg0_maf065559d944744b);
      int local5_3_maf065559d944744b = getNibbleIndex(arg0_maf065559d944744b);
      int local6_4_maf065559d944744b = ~(15 << 4 * local5_3_maf065559d944744b);
      int local7_5_maf065559d944744b = (arg1_maf065559d944744b & 15) << 4 * local5_3_maf065559d944744b;
      local3_1_maf065559d944744b[local4_2_maf065559d944744b] = (byte)(
         local3_1_maf065559d944744b[local4_2_maf065559d944744b] & local6_4_maf065559d944744b | local7_5_maf065559d944744b
      );
   }

   public DataLayer copy() {
      return this.data == null ? new DataLayer(this.defaultValue) : new DataLayer((byte[])this.data.clone());
   }

   public byte[] getData() {
      if (this.data == null) {
         this.data = new byte[2048];
         if (this.defaultValue != 0) {
            Arrays.fill(this.data, packFilled(this.defaultValue));
         }
      }

      return this.data;
   }

   public boolean isEmpty() {
      return this.data == null && this.defaultValue == 0;
   }

   public boolean isDefinitelyFilledWith(int arg0_m3826f8f500ed0a54) {
      return this.data == null && this.defaultValue == arg0_m3826f8f500ed0a54;
   }

   public DataLayer(byte[] arg0_m4049e9854b164d8f) {
      this.data = arg0_m4049e9854b164d8f;
      this.defaultValue = 0;
      if (arg0_m4049e9854b164d8f.length != 2048) {
         throw (IllegalArgumentException)Util.pauseInIde(new IllegalArgumentException("DataLayer should be 2048 bytes not: " + arg0_m4049e9854b164d8f.length));
      }
   }

   public DataLayer() {
      this(0);
   }

   public void fill(int arg0_mff7408fe28121cfd) {
      this.defaultValue = arg0_mff7408fe28121cfd;
      this.data = null;
   }
}
