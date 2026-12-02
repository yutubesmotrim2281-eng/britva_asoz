package net.minecraft.client.renderer.block.model;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.lang.reflect.Type;
import javax.annotation.Nullable;
import net.minecraft.core.Direction;
import net.minecraft.util.GsonHelper;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public record BlockElementFace(@Nullable Direction cullForDirection, int tintIndex, String texture, BlockFaceUV uv) {
   public static final int NO_TINT = -1;

   @OnlyIn(Dist.CLIENT)
   protected static class Deserializer implements JsonDeserializer<BlockElementFace> {
      private static final int DEFAULT_TINT_INDEX = -1;

      public BlockElementFace deserialize(JsonElement arg0_m66a4531d3ebd7263, Type arg1_m66a4531d3ebd7263, JsonDeserializationContext arg2_m66a4531d3ebd7263) throws JsonParseException {
         JsonObject local4_1_m66a4531d3ebd7263 = arg0_m66a4531d3ebd7263.getAsJsonObject();
         Direction local5_2_m66a4531d3ebd7263 = this.getCullFacing(local4_1_m66a4531d3ebd7263);
         int local6_3_m66a4531d3ebd7263 = this.getTintIndex(local4_1_m66a4531d3ebd7263);
         String local7_4_m66a4531d3ebd7263 = this.getTexture(local4_1_m66a4531d3ebd7263);
         BlockFaceUV local8_5_m66a4531d3ebd7263 = arg2_m66a4531d3ebd7263.deserialize(local4_1_m66a4531d3ebd7263, BlockFaceUV.class);
         return new BlockElementFace(local5_2_m66a4531d3ebd7263, local6_3_m66a4531d3ebd7263, local7_4_m66a4531d3ebd7263, local8_5_m66a4531d3ebd7263);
      }

      protected int getTintIndex(JsonObject arg0_m941370a2bff78edc) {
         return GsonHelper.getAsInt(arg0_m941370a2bff78edc, "tintindex", -1);
      }

      private String getTexture(JsonObject arg0_ma82700b75e925c28) {
         return GsonHelper.getAsString(arg0_ma82700b75e925c28, "texture");
      }

      @Nullable
      private Direction getCullFacing(JsonObject arg0_m302e5ca89901a967) {
         String local2_1_m302e5ca89901a967 = GsonHelper.getAsString(arg0_m302e5ca89901a967, "cullface", "");
         return Direction.byName(local2_1_m302e5ca89901a967);
      }
   }
}
