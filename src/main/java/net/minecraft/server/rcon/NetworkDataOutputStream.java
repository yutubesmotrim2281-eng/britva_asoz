package net.minecraft.server.rcon;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;

public class NetworkDataOutputStream {
   private final ByteArrayOutputStream outputStream;
   private final DataOutputStream dataOutputStream;

   public void reset() {
      this.outputStream.reset();
   }

   public void writeBytes(byte[] arg0_mb0c12222bb160686) throws IOException {
      this.dataOutputStream.write(arg0_mb0c12222bb160686, 0, arg0_mb0c12222bb160686.length);
   }

   public void writeString(String arg0_m70216c7331f392c9) throws IOException {
      this.dataOutputStream.writeBytes(arg0_m70216c7331f392c9);
      this.dataOutputStream.write(0);
   }

   public void write(int arg0_m442331186063671e) throws IOException {
      this.dataOutputStream.write(arg0_m442331186063671e);
   }

   public void writeFloat(float arg0_m645f74aa84f33862) throws IOException {
      this.dataOutputStream.writeInt(Integer.reverseBytes(Float.floatToIntBits(arg0_m645f74aa84f33862)));
   }

   public byte[] toByteArray() {
      return this.outputStream.toByteArray();
   }

   public NetworkDataOutputStream(int arg0_m9adf5e900e0d28fe) {
      this.outputStream = new ByteArrayOutputStream(arg0_m9adf5e900e0d28fe);
      this.dataOutputStream = new DataOutputStream(this.outputStream);
   }

   public void writeShort(short arg0_m89e539a86d967b63) throws IOException {
      this.dataOutputStream.writeShort(Short.reverseBytes(arg0_m89e539a86d967b63));
   }

   public void writeInt(int arg0_mcb70aab294536939) throws IOException {
      this.dataOutputStream.writeInt(Integer.reverseBytes(arg0_mcb70aab294536939));
   }
}
