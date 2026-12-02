package baritone.utils.type;

import it.unimi.dsi.fastutil.bytes.ByteArrayList;
import it.unimi.dsi.fastutil.bytes.ByteList;

public final class VarInt {
   private final int value;
   private final byte[] serialized;
   private final int size;

   public static VarInt read(byte[] arg0_m536d5290d3f22a0f, int arg1_m536d5290d3f22a0f) {
      int local2_1_m536d5290d3f22a0f = 0;
      int local3_2_m536d5290d3f22a0f = 0;
      int local4_3_m536d5290d3f22a0f = arg1_m536d5290d3f22a0f;

      byte local5_4_m536d5290d3f22a0f;
      do {
         local5_4_m536d5290d3f22a0f = arg0_m536d5290d3f22a0f[local4_3_m536d5290d3f22a0f++];
         local2_1_m536d5290d3f22a0f |= (local5_4_m536d5290d3f22a0f & 127) << local3_2_m536d5290d3f22a0f++ * 7;
         if (local3_2_m536d5290d3f22a0f > 5) {
            throw new IllegalArgumentException("VarInt size cannot exceed 5 bytes");
         }
      } while ((local5_4_m536d5290d3f22a0f & 128) != 0);

      return new VarInt(local2_1_m536d5290d3f22a0f);
   }

   private static byte[] serialize0(int arg0_m0cfbcd62f968b175) {
      ByteList local1_1_m0cfbcd62f968b175 = new ByteArrayList();

      int local2_2_m0cfbcd62f968b175;
      for (local2_2_m0cfbcd62f968b175 = arg0_m0cfbcd62f968b175; (local2_2_m0cfbcd62f968b175 & 128) != 0; local2_2_m0cfbcd62f968b175 >>>= 7) {
         local1_1_m0cfbcd62f968b175.add((byte)(local2_2_m0cfbcd62f968b175 & 127 | 128));
      }

      local1_1_m0cfbcd62f968b175.add((byte)(local2_2_m0cfbcd62f968b175 & 0xFF));
      return local1_1_m0cfbcd62f968b175.toByteArray();
   }

   public final byte[] serialize() {
      return this.serialized;
   }

   public static VarInt read(byte[] arg0_m968fbbe5e36dbc94) {
      return read(arg0_m968fbbe5e36dbc94, 0);
   }

   public final int getSize() {
      return this.size;
   }

   public final int getValue() {
      return this.value;
   }

   public VarInt(int arg0_m12c2e81b6704c4b0) {
      this.value = arg0_m12c2e81b6704c4b0;
      this.serialized = serialize0(this.value);
      this.size = this.serialized.length;
   }
}
