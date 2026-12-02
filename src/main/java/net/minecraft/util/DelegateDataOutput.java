package net.minecraft.util;

import java.io.DataOutput;
import java.io.IOException;

public class DelegateDataOutput implements DataOutput {
   private final DataOutput parent;

   @Override
   public void write(byte[] arg0_m31665df5fe6dea46, int arg1_m31665df5fe6dea46, int arg2_m31665df5fe6dea46) throws IOException {
      this.parent.write(arg0_m31665df5fe6dea46, arg1_m31665df5fe6dea46, arg2_m31665df5fe6dea46);
   }

   @Override
   public void writeChar(int arg0_m86e84a5e0152992c) throws IOException {
      this.parent.writeChar(arg0_m86e84a5e0152992c);
   }

   @Override
   public void write(byte[] arg0_mef8ade327df1dc1e) throws IOException {
      this.parent.write(arg0_mef8ade327df1dc1e);
   }

   @Override
   public void writeChars(String arg0_m7642e5ad1bf3f0da) throws IOException {
      this.parent.writeChars(arg0_m7642e5ad1bf3f0da);
   }

   @Override
   public void writeFloat(float arg0_m05acf9fb1146d8e9) throws IOException {
      this.parent.writeFloat(arg0_m05acf9fb1146d8e9);
   }

   @Override
   public void writeLong(long arg0_mf68f0181b749361a) throws IOException {
      this.parent.writeLong(arg0_mf68f0181b749361a);
   }

   @Override
   public void writeUTF(String arg0_m50b22179ff81fb75) throws IOException {
      this.parent.writeUTF(arg0_m50b22179ff81fb75);
   }

   @Override
   public void writeByte(int arg0_m2f4029d5d1bd9242) throws IOException {
      this.parent.writeByte(arg0_m2f4029d5d1bd9242);
   }

   @Override
   public void writeBytes(String arg0_m1cc239d965a8fde2) throws IOException {
      this.parent.writeBytes(arg0_m1cc239d965a8fde2);
   }

   @Override
   public void write(int arg0_mf9feb02d4ed52075) throws IOException {
      this.parent.write(arg0_mf9feb02d4ed52075);
   }

   @Override
   public void writeDouble(double arg0_m5f25fe476140613f) throws IOException {
      this.parent.writeDouble(arg0_m5f25fe476140613f);
   }

   public DelegateDataOutput(DataOutput arg0_mf8db8a1e6ef1d763) {
      this.parent = arg0_mf8db8a1e6ef1d763;
   }

   @Override
   public void writeBoolean(boolean arg0_m4f1c229d6cdefec3) throws IOException {
      this.parent.writeBoolean(arg0_m4f1c229d6cdefec3);
   }

   @Override
   public void writeShort(int arg0_mebc5a864e7657c5b) throws IOException {
      this.parent.writeShort(arg0_mebc5a864e7657c5b);
   }

   @Override
   public void writeInt(int arg0_mc55fcef9907c26ef) throws IOException {
      this.parent.writeInt(arg0_mc55fcef9907c26ef);
   }
}
