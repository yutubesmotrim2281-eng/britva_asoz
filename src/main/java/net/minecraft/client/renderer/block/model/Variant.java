package net.minecraft.client.renderer.block.model;

import com.google.common.annotations.VisibleForTesting;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.mojang.math.Transformation;
import java.lang.reflect.Type;
import net.minecraft.client.resources.model.BlockModelRotation;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public record Variant(ResourceLocation modelLocation, Transformation rotation, boolean uvLock, int weight) implements ModelState {
   @Override
   public boolean isUvLocked() {
      return this.uvLock;
   }

   @Override
   public Transformation getRotation() {
      return this.rotation;
   }

   @OnlyIn(Dist.CLIENT)
   public static class Deserializer implements JsonDeserializer<Variant> {
      @VisibleForTesting
      static final boolean DEFAULT_UVLOCK = false;
      @VisibleForTesting
      static final int DEFAULT_WEIGHT = 1;
      @VisibleForTesting
      static final int DEFAULT_X_ROTATION = 0;
      @VisibleForTesting
      static final int DEFAULT_Y_ROTATION = 0;

      public Variant deserialize(JsonElement arg0_m5e33026c445dc8d8, Type arg1_m5e33026c445dc8d8, JsonDeserializationContext arg2_m5e33026c445dc8d8) throws JsonParseException {
         JsonObject local4_1_m5e33026c445dc8d8 = arg0_m5e33026c445dc8d8.getAsJsonObject();
         ResourceLocation local5_2_m5e33026c445dc8d8 = this.getModel(local4_1_m5e33026c445dc8d8);
         BlockModelRotation local6_3_m5e33026c445dc8d8 = this.getBlockRotation(local4_1_m5e33026c445dc8d8);
         boolean local7_4_m5e33026c445dc8d8 = this.getUvLock(local4_1_m5e33026c445dc8d8);
         int local8_5_m5e33026c445dc8d8 = this.getWeight(local4_1_m5e33026c445dc8d8);
         return new Variant(local5_2_m5e33026c445dc8d8, local6_3_m5e33026c445dc8d8.getRotation(), local7_4_m5e33026c445dc8d8, local8_5_m5e33026c445dc8d8);
      }

      protected ResourceLocation getModel(JsonObject arg0_mc63eab802e3b53d8) {
         return ResourceLocation.parse(GsonHelper.getAsString(arg0_mc63eab802e3b53d8, "model"));
      }

      protected BlockModelRotation getBlockRotation(JsonObject arg0_m8d55d4e7a97d674d) {
         int local2_1_m8d55d4e7a97d674d = GsonHelper.getAsInt(arg0_m8d55d4e7a97d674d, "x", 0);
         int local3_2_m8d55d4e7a97d674d = GsonHelper.getAsInt(arg0_m8d55d4e7a97d674d, "y", 0);
         BlockModelRotation local4_3_m8d55d4e7a97d674d = BlockModelRotation.by(local2_1_m8d55d4e7a97d674d, local3_2_m8d55d4e7a97d674d);
         if (local4_3_m8d55d4e7a97d674d == null) {
            throw new JsonParseException("Invalid BlockModelRotation x: " + local2_1_m8d55d4e7a97d674d + ", y: " + local3_2_m8d55d4e7a97d674d);
         } else {
            return local4_3_m8d55d4e7a97d674d;
         }
      }

      private boolean getUvLock(JsonObject arg0_mbc15e0f12764c410) {
         return GsonHelper.getAsBoolean(arg0_mbc15e0f12764c410, "uvlock", false);
      }

      protected int getWeight(JsonObject arg0_m56371aed2e4857d4) {
         int local2_1_m56371aed2e4857d4 = GsonHelper.getAsInt(arg0_m56371aed2e4857d4, "weight", 1);
         if (local2_1_m56371aed2e4857d4 < 1) {
            throw new JsonParseException("Invalid weight " + local2_1_m56371aed2e4857d4 + " found, expected integer >= 1");
         } else {
            return local2_1_m56371aed2e4857d4;
         }
      }
   }
}
