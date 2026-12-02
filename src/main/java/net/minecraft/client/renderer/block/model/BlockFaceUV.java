package net.minecraft.client.renderer.block.model;

import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.lang.reflect.Type;
import javax.annotation.Nullable;
import net.minecraft.util.GsonHelper;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class BlockFaceUV {
   public float[] uvs;
   public final int rotation;

   public float getU(int arg0_mc54f879efc8985b5) {
      if (this.uvs == null) {
         throw new NullPointerException("uvs");
      }

      int local2_2_mc54f879efc8985b5 = this.getShiftedIndex(arg0_mc54f879efc8985b5);
      return this.uvs[local2_2_mc54f879efc8985b5 != 0 && local2_2_mc54f879efc8985b5 != 1 ? 2 : 0];
   }

   public BlockFaceUV(@Nullable float[] arg0_m728b886496ccdd85, int arg1_m728b886496ccdd85) {
      this.uvs = arg0_m728b886496ccdd85;
      this.rotation = arg1_m728b886496ccdd85;
   }

   private int getShiftedIndex(int arg0_m0292a7e25b6c529b) {
      return (arg0_m0292a7e25b6c529b + this.rotation / 90) % 4;
   }

   public void setMissingUv(float[] arg0_m13c4feebb1fe0d54) {
      if (this.uvs == null) {
         this.uvs = arg0_m13c4feebb1fe0d54;
      }
   }

   public int getReverseIndex(int arg0_maefd81c11e9c8fc6) {
      return (arg0_maefd81c11e9c8fc6 + 4 - this.rotation / 90) % 4;
   }

   public float getV(int arg0_md859d290a8e60086) {
      if (this.uvs == null) {
         throw new NullPointerException("uvs");
      }

      int local2_2_md859d290a8e60086 = this.getShiftedIndex(arg0_md859d290a8e60086);
      return this.uvs[local2_2_md859d290a8e60086 != 0 && local2_2_md859d290a8e60086 != 3 ? 3 : 1];
   }

   @OnlyIn(Dist.CLIENT)
   protected static class Deserializer implements JsonDeserializer<BlockFaceUV> {
      private static final int DEFAULT_ROTATION = 0;

      protected int getRotation(JsonObject arg0_m682adb6b24b7b030) {
         int local2_1_m682adb6b24b7b030 = GsonHelper.getAsInt(arg0_m682adb6b24b7b030, "rotation", 0);
         if (local2_1_m682adb6b24b7b030 >= 0 && local2_1_m682adb6b24b7b030 % 90 == 0 && local2_1_m682adb6b24b7b030 / 90 <= 3) {
            return local2_1_m682adb6b24b7b030;
         } else {
            throw new JsonParseException("Invalid rotation " + local2_1_m682adb6b24b7b030 + " found, only 0/90/180/270 allowed");
         }
      }

      @Nullable
      private float[] getUVs(JsonObject arg0_m66c1a1ac8cfced9f) {
         if (!arg0_m66c1a1ac8cfced9f.has("uv")) {
            return null;
         }

         JsonArray local2_2_m66c1a1ac8cfced9f = GsonHelper.getAsJsonArray(arg0_m66c1a1ac8cfced9f, "uv");
         if (local2_2_m66c1a1ac8cfced9f.size() != 4) {
            throw new JsonParseException("Expected 4 uv values, found: " + local2_2_m66c1a1ac8cfced9f.size());
         }

         float[] local3_4_m66c1a1ac8cfced9f = new float[4];

         for (int local4_5_m66c1a1ac8cfced9f = 0; local4_5_m66c1a1ac8cfced9f < local3_4_m66c1a1ac8cfced9f.length; local4_5_m66c1a1ac8cfced9f++) {
            local3_4_m66c1a1ac8cfced9f[local4_5_m66c1a1ac8cfced9f] = GsonHelper.convertToFloat(
               local2_2_m66c1a1ac8cfced9f.get(local4_5_m66c1a1ac8cfced9f), "uv[" + local4_5_m66c1a1ac8cfced9f + "]"
            );
         }

         return local3_4_m66c1a1ac8cfced9f;
      }

      public BlockFaceUV deserialize(JsonElement arg0_m0c63f9b269ceb0f8, Type arg1_m0c63f9b269ceb0f8, JsonDeserializationContext arg2_m0c63f9b269ceb0f8) throws JsonParseException {
         JsonObject local4_1_m0c63f9b269ceb0f8 = arg0_m0c63f9b269ceb0f8.getAsJsonObject();
         float[] local5_2_m0c63f9b269ceb0f8 = this.getUVs(local4_1_m0c63f9b269ceb0f8);
         int local6_3_m0c63f9b269ceb0f8 = this.getRotation(local4_1_m0c63f9b269ceb0f8);
         return new BlockFaceUV(local5_2_m0c63f9b269ceb0f8, local6_3_m0c63f9b269ceb0f8);
      }
   }
}
