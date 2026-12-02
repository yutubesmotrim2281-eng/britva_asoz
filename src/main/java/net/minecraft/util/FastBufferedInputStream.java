package net.minecraft.util;

import java.io.IOException;
import java.io.InputStream;

public class FastBufferedInputStream extends InputStream {
   private static final int DEFAULT_BUFFER_SIZE = 8192;
   private final InputStream in;
   private final byte[] buffer;
   private int limit;
   private int position;

   public FastBufferedInputStream(InputStream arg0_mcbd8743d7fb4537b, int arg1_mcbd8743d7fb4537b) {
      this.in = arg0_mcbd8743d7fb4537b;
      this.buffer = new byte[arg1_mcbd8743d7fb4537b];
   }

   @Override
   public long skip(long arg0_ma33393442377f9c9) throws IOException {
      if (arg0_ma33393442377f9c9 <= 0L) {
         return 0L;
      }

      long local3_2_ma33393442377f9c9 = this.bytesInBuffer();
      if (local3_2_ma33393442377f9c9 <= 0L) {
         return this.in.skip(arg0_ma33393442377f9c9);
      }

      if (arg0_ma33393442377f9c9 > local3_2_ma33393442377f9c9) {
         arg0_ma33393442377f9c9 = local3_2_ma33393442377f9c9;
      }

      this.position = (int)(this.position + arg0_ma33393442377f9c9);
      return arg0_ma33393442377f9c9;
   }

   @Override
   public int read() throws IOException {
      if (this.position >= this.limit) {
         this.fill();
         if (this.position >= this.limit) {
            return -1;
         }
      }

      return Byte.toUnsignedInt(this.buffer[this.position++]);
   }

   public FastBufferedInputStream(InputStream arg0_m21502496f7f405b8) {
      this(arg0_m21502496f7f405b8, 8192);
   }

   private int bytesInBuffer() {
      return this.limit - this.position;
   }

   @Override
   public int read(byte[] arg0_m67684593f0105133, int arg1_m67684593f0105133, int arg2_m67684593f0105133) throws IOException {
      int local4_1_m67684593f0105133 = this.bytesInBuffer();
      if (local4_1_m67684593f0105133 <= 0) {
         if (arg2_m67684593f0105133 >= this.buffer.length) {
            return this.in.read(arg0_m67684593f0105133, arg1_m67684593f0105133, arg2_m67684593f0105133);
         }

         this.fill();
         local4_1_m67684593f0105133 = this.bytesInBuffer();
         if (local4_1_m67684593f0105133 <= 0) {
            return -1;
         }
      }

      if (arg2_m67684593f0105133 > local4_1_m67684593f0105133) {
         arg2_m67684593f0105133 = local4_1_m67684593f0105133;
      }

      System.arraycopy(this.buffer, this.position, arg0_m67684593f0105133, arg1_m67684593f0105133, arg2_m67684593f0105133);
      this.position += arg2_m67684593f0105133;
      return arg2_m67684593f0105133;
   }

   private void fill() throws IOException {
      this.limit = 0;
      this.position = 0;
      int local1_1_mcc0dcedd0ea95173 = this.in.read(this.buffer, 0, this.buffer.length);
      if (local1_1_mcc0dcedd0ea95173 > 0) {
         this.limit = local1_1_mcc0dcedd0ea95173;
      }
   }

   @Override
   public int available() throws IOException {
      return this.bytesInBuffer() + this.in.available();
   }

   @Override
   public void close() throws IOException {
      this.in.close();
   }
}
