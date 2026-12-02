package net.minecraft.client.renderer.block.model;

import com.google.common.collect.Maps;
import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.lang.reflect.Type;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import javax.annotation.Nullable;
import net.minecraft.core.Direction;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Vector3f;

@OnlyIn(Dist.CLIENT)
public class BlockElement {
   private static final boolean DEFAULT_RESCALE = false;
   private static final float MIN_EXTENT = -16.0F;
   private static final float MAX_EXTENT = 32.0F;
   public final Vector3f from;
   public final Vector3f to;
   public final Map<Direction, BlockElementFace> faces;
   @Nullable
   public final BlockElementRotation rotation;
   public final boolean shade;
   public final int lightEmission;

   public BlockElement(
      Vector3f arg0_m4ce8c4b71aa20d79,
      Vector3f arg1_m4ce8c4b71aa20d79,
      Map<Direction, BlockElementFace> arg2_m4ce8c4b71aa20d79,
      @Nullable BlockElementRotation arg3_m4ce8c4b71aa20d79,
      boolean arg4_m4ce8c4b71aa20d79,
      int arg5_m4ce8c4b71aa20d79
   ) {
      this.from = arg0_m4ce8c4b71aa20d79;
      this.to = arg1_m4ce8c4b71aa20d79;
      this.faces = arg2_m4ce8c4b71aa20d79;
      this.rotation = arg3_m4ce8c4b71aa20d79;
      this.shade = arg4_m4ce8c4b71aa20d79;
      this.lightEmission = arg5_m4ce8c4b71aa20d79;
      this.fillUvs();
   }

   private void fillUvs() {
      for (Entry<Direction, BlockElementFace> local2_2_md3f1e257cac2b6dc : this.faces.entrySet()) {
         float[] local3_3_md3f1e257cac2b6dc = this.uvsByFace(local2_2_md3f1e257cac2b6dc.getKey());
         local2_2_md3f1e257cac2b6dc.getValue().uv().setMissingUv(local3_3_md3f1e257cac2b6dc);
      }
   }

   public BlockElement(Vector3f arg0_mef4e540ae85b1bc5, Vector3f arg1_mef4e540ae85b1bc5, Map<Direction, BlockElementFace> arg2_mef4e540ae85b1bc5) {
      this(arg0_mef4e540ae85b1bc5, arg1_mef4e540ae85b1bc5, arg2_mef4e540ae85b1bc5, null, true, 0);
   }

   private float[] uvsByFace(Direction arg0_m4430058e42d1a9ef) {
      return switch (arg0_m4430058e42d1a9ef) {
         case DOWN -> new float[]{this.from.x(), 16.0F - this.to.z(), this.to.x(), 16.0F - this.from.z()};
         case UP -> new float[]{this.from.x(), this.from.z(), this.to.x(), this.to.z()};
         case NORTH -> new float[]{16.0F - this.to.x(), 16.0F - this.to.y(), 16.0F - this.from.x(), 16.0F - this.from.y()};
         case SOUTH -> new float[]{this.from.x(), 16.0F - this.to.y(), this.to.x(), 16.0F - this.from.y()};
         case WEST -> new float[]{this.from.z(), 16.0F - this.to.y(), this.to.z(), 16.0F - this.from.y()};
         case EAST -> new float[]{16.0F - this.to.z(), 16.0F - this.to.y(), 16.0F - this.from.z(), 16.0F - this.from.y()};
      };
   }

   @OnlyIn(Dist.CLIENT)
   protected static class Deserializer implements JsonDeserializer<BlockElement> {
      private static final boolean DEFAULT_SHADE = true;
      private static final int DEFAULT_LIGHT_EMISSION = 0;

      private Vector3f getVector3f(JsonObject arg0_mdc3b372f0409b80e, String arg1_mdc3b372f0409b80e) {
         JsonArray local3_1_mdc3b372f0409b80e = GsonHelper.getAsJsonArray(arg0_mdc3b372f0409b80e, arg1_mdc3b372f0409b80e);
         if (local3_1_mdc3b372f0409b80e.size() != 3) {
            throw new JsonParseException("Expected 3 " + arg1_mdc3b372f0409b80e + " values, found: " + local3_1_mdc3b372f0409b80e.size());
         }

         float[] local4_3_mdc3b372f0409b80e = new float[3];

         for (int local5_4_mdc3b372f0409b80e = 0; local5_4_mdc3b372f0409b80e < local4_3_mdc3b372f0409b80e.length; local5_4_mdc3b372f0409b80e++) {
            local4_3_mdc3b372f0409b80e[local5_4_mdc3b372f0409b80e] = GsonHelper.convertToFloat(
               local3_1_mdc3b372f0409b80e.get(local5_4_mdc3b372f0409b80e), arg1_mdc3b372f0409b80e + "[" + local5_4_mdc3b372f0409b80e + "]"
            );
         }

         return new Vector3f(local4_3_mdc3b372f0409b80e[0], local4_3_mdc3b372f0409b80e[1], local4_3_mdc3b372f0409b80e[2]);
      }

      private Vector3f getTo(JsonObject arg0_mbd7018a0268dcd3e) {
         Vector3f local2_1_mbd7018a0268dcd3e = this.getVector3f(arg0_mbd7018a0268dcd3e, "to");
         if (!(local2_1_mbd7018a0268dcd3e.x() < -16.0F)
            && !(local2_1_mbd7018a0268dcd3e.y() < -16.0F)
            && !(local2_1_mbd7018a0268dcd3e.z() < -16.0F)
            && !(local2_1_mbd7018a0268dcd3e.x() > 32.0F)
            && !(local2_1_mbd7018a0268dcd3e.y() > 32.0F)
            && !(local2_1_mbd7018a0268dcd3e.z() > 32.0F)) {
            return local2_1_mbd7018a0268dcd3e;
         } else {
            throw new JsonParseException("'to' specifier exceeds the allowed boundaries: " + local2_1_mbd7018a0268dcd3e);
         }
      }

      @Nullable
      private BlockElementRotation getRotation(JsonObject arg0_m08858a3676555825) {
         BlockElementRotation local2_1_m08858a3676555825 = null;
         if (arg0_m08858a3676555825.has("rotation")) {
            JsonObject local3_2_m08858a3676555825 = GsonHelper.getAsJsonObject(arg0_m08858a3676555825, "rotation");
            Vector3f local4_3_m08858a3676555825 = this.getVector3f(local3_2_m08858a3676555825, "origin");
            local4_3_m08858a3676555825.mul(0.0625F);
            Direction.Axis local5_4_m08858a3676555825 = this.getAxis(local3_2_m08858a3676555825);
            float local6_5_m08858a3676555825 = this.getAngle(local3_2_m08858a3676555825);
            boolean local7_6_m08858a3676555825 = GsonHelper.getAsBoolean(local3_2_m08858a3676555825, "rescale", false);
            local2_1_m08858a3676555825 = new BlockElementRotation(
               local4_3_m08858a3676555825, local5_4_m08858a3676555825, local6_5_m08858a3676555825, local7_6_m08858a3676555825
            );
         }

         return local2_1_m08858a3676555825;
      }

      private float getAngle(JsonObject arg0_mf67dc663e115a497) {
         float local2_1_mf67dc663e115a497 = GsonHelper.getAsFloat(arg0_mf67dc663e115a497, "angle");
         if (local2_1_mf67dc663e115a497 != 0.0F && Mth.abs(local2_1_mf67dc663e115a497) != 22.5F && Mth.abs(local2_1_mf67dc663e115a497) != 45.0F) {
            throw new JsonParseException("Invalid rotation " + local2_1_mf67dc663e115a497 + " found, only -45/-22.5/0/22.5/45 allowed");
         } else {
            return local2_1_mf67dc663e115a497;
         }
      }

      private Vector3f getFrom(JsonObject arg0_mea50545b3afaad87) {
         Vector3f local2_1_mea50545b3afaad87 = this.getVector3f(arg0_mea50545b3afaad87, "from");
         if (!(local2_1_mea50545b3afaad87.x() < -16.0F)
            && !(local2_1_mea50545b3afaad87.y() < -16.0F)
            && !(local2_1_mea50545b3afaad87.z() < -16.0F)
            && !(local2_1_mea50545b3afaad87.x() > 32.0F)
            && !(local2_1_mea50545b3afaad87.y() > 32.0F)
            && !(local2_1_mea50545b3afaad87.z() > 32.0F)) {
            return local2_1_mea50545b3afaad87;
         } else {
            throw new JsonParseException("'from' specifier exceeds the allowed boundaries: " + local2_1_mea50545b3afaad87);
         }
      }

      private Map<Direction, BlockElementFace> getFaces(JsonDeserializationContext arg0_m4502d2bd9e02f980, JsonObject arg1_m4502d2bd9e02f980) {
         Map<Direction, BlockElementFace> local3_1_m4502d2bd9e02f980 = this.filterNullFromFaces(arg0_m4502d2bd9e02f980, arg1_m4502d2bd9e02f980);
         if (local3_1_m4502d2bd9e02f980.isEmpty()) {
            throw new JsonParseException("Expected between 1 and 6 unique faces, got 0");
         } else {
            return local3_1_m4502d2bd9e02f980;
         }
      }

      private Map<Direction, BlockElementFace> filterNullFromFaces(JsonDeserializationContext arg0_mde73f24abcb7fa1c, JsonObject arg1_mde73f24abcb7fa1c) {
         Map<Direction, BlockElementFace> local3_1_mde73f24abcb7fa1c = Maps.newEnumMap(Direction.class);
         JsonObject local4_2_mde73f24abcb7fa1c = GsonHelper.getAsJsonObject(arg1_mde73f24abcb7fa1c, "faces");

         for (Entry<String, JsonElement> local6_4_mde73f24abcb7fa1c : local4_2_mde73f24abcb7fa1c.entrySet()) {
            Direction local7_5_mde73f24abcb7fa1c = this.getFacing(local6_4_mde73f24abcb7fa1c.getKey());
            local3_1_mde73f24abcb7fa1c.put(
               local7_5_mde73f24abcb7fa1c, arg0_mde73f24abcb7fa1c.deserialize(local6_4_mde73f24abcb7fa1c.getValue(), BlockElementFace.class)
            );
         }

         return local3_1_mde73f24abcb7fa1c;
      }

      private Direction.Axis getAxis(JsonObject arg0_mc666d05f821bbd29) {
         String local2_1_mc666d05f821bbd29 = GsonHelper.getAsString(arg0_mc666d05f821bbd29, "axis");
         Direction.Axis local3_2_mc666d05f821bbd29 = Direction.Axis.byName(local2_1_mc666d05f821bbd29.toLowerCase(Locale.ROOT));
         if (local3_2_mc666d05f821bbd29 == null) {
            throw new JsonParseException("Invalid rotation axis: " + local2_1_mc666d05f821bbd29);
         } else {
            return local3_2_mc666d05f821bbd29;
         }
      }

      private Direction getFacing(String arg0_ma29c7a010e66d743) {
         Direction local2_1_ma29c7a010e66d743 = Direction.byName(arg0_ma29c7a010e66d743);
         if (local2_1_ma29c7a010e66d743 == null) {
            throw new JsonParseException("Unknown facing: " + arg0_ma29c7a010e66d743);
         } else {
            return local2_1_ma29c7a010e66d743;
         }
      }

      public BlockElement deserialize(JsonElement arg0_m0109067621c78661, Type arg1_m0109067621c78661, JsonDeserializationContext arg2_m0109067621c78661) throws JsonParseException {
         JsonObject local4_1_m0109067621c78661 = arg0_m0109067621c78661.getAsJsonObject();
         Vector3f local5_2_m0109067621c78661 = this.getFrom(local4_1_m0109067621c78661);
         Vector3f local6_3_m0109067621c78661 = this.getTo(local4_1_m0109067621c78661);
         BlockElementRotation local7_4_m0109067621c78661 = this.getRotation(local4_1_m0109067621c78661);
         Map<Direction, BlockElementFace> local8_5_m0109067621c78661 = this.getFaces(arg2_m0109067621c78661, local4_1_m0109067621c78661);
         if (local4_1_m0109067621c78661.has("shade") && !GsonHelper.isBooleanValue(local4_1_m0109067621c78661, "shade")) {
            throw new JsonParseException("Expected shade to be a Boolean");
         }

         boolean local9_7_m0109067621c78661 = GsonHelper.getAsBoolean(local4_1_m0109067621c78661, "shade", true);
         int local10_8_m0109067621c78661 = 0;
         if (local4_1_m0109067621c78661.has("light_emission")) {
            boolean local11_9_m0109067621c78661 = GsonHelper.isNumberValue(local4_1_m0109067621c78661, "light_emission");
            if (local11_9_m0109067621c78661) {
               local10_8_m0109067621c78661 = GsonHelper.getAsInt(local4_1_m0109067621c78661, "light_emission");
            }

            if (!local11_9_m0109067621c78661 || local10_8_m0109067621c78661 < 0 || local10_8_m0109067621c78661 > 15) {
               throw new JsonParseException("Expected light_emission to be an Integer between (inclusive) 0 and 15");
            }
         }

         return new BlockElement(
            local5_2_m0109067621c78661,
            local6_3_m0109067621c78661,
            local8_5_m0109067621c78661,
            local7_4_m0109067621c78661,
            local9_7_m0109067621c78661,
            local10_8_m0109067621c78661
         );
      }
   }
}
