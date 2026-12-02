package net.minecraft.client.renderer.block.model;

import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.mojang.blaze3d.vertex.PoseStack;
import java.lang.reflect.Type;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Quaternionf;
import org.joml.Vector3f;

@OnlyIn(Dist.CLIENT)
public class ItemTransform {
   public static final ItemTransform NO_TRANSFORM = new ItemTransform(new Vector3f(), new Vector3f(), new Vector3f(1.0F, 1.0F, 1.0F));
   public final Vector3f rotation;
   public final Vector3f translation;
   public final Vector3f scale;
   private static final ThreadLocal<Quaternionf> ROTATION = ThreadLocal.withInitial(Quaternionf::new);

   @Override
   public int hashCode() {
      int local1_1_m2b9d4e8fb47d10bb = this.rotation.hashCode();
      local1_1_m2b9d4e8fb47d10bb = 31 * local1_1_m2b9d4e8fb47d10bb + this.translation.hashCode();
      return 31 * local1_1_m2b9d4e8fb47d10bb + this.scale.hashCode();
   }

   public ItemTransform(Vector3f arg0_m4e1e4527a108cd97, Vector3f arg1_m4e1e4527a108cd97, Vector3f arg2_m4e1e4527a108cd97) {
      this.rotation = new Vector3f(arg0_m4e1e4527a108cd97);
      this.translation = new Vector3f(arg1_m4e1e4527a108cd97);
      this.scale = new Vector3f(arg2_m4e1e4527a108cd97);
   }

   public void apply(boolean arg0_m6dd2ef9eb115408b, PoseStack arg1_m6dd2ef9eb115408b) {
      if (this != NO_TRANSFORM) {
         float local3_1_m6dd2ef9eb115408b = this.rotation.x();
         float local4_2_m6dd2ef9eb115408b = this.rotation.y();
         float local5_3_m6dd2ef9eb115408b = this.rotation.z();
         if (arg0_m6dd2ef9eb115408b) {
            local4_2_m6dd2ef9eb115408b = -local4_2_m6dd2ef9eb115408b;
            local5_3_m6dd2ef9eb115408b = -local5_3_m6dd2ef9eb115408b;
         }

         int local6_7_m6dd2ef9eb115408b = arg0_m6dd2ef9eb115408b ? -1 : 1;
         arg1_m6dd2ef9eb115408b.translate(local6_7_m6dd2ef9eb115408b * this.translation.x(), this.translation.y(), this.translation.z());
         arg1_m6dd2ef9eb115408b.mulPose(
            ROTATION.get()
               .rotationXYZ(
                  local3_1_m6dd2ef9eb115408b * (float) (Math.PI / 180.0),
                  local4_2_m6dd2ef9eb115408b * (float) (Math.PI / 180.0),
                  local5_3_m6dd2ef9eb115408b * (float) (Math.PI / 180.0)
               )
         );
         arg1_m6dd2ef9eb115408b.scale(this.scale.x(), this.scale.y(), this.scale.z());
      }
   }

   @Override
   public boolean equals(Object arg0_m8f8491886916d1c1) {
      if (this == arg0_m8f8491886916d1c1) {
         return true;
      }

      if (this.getClass() != arg0_m8f8491886916d1c1.getClass()) {
         return false;
      }

      ItemTransform local2_3_m8f8491886916d1c1 = (ItemTransform)arg0_m8f8491886916d1c1;
      return this.rotation.equals(local2_3_m8f8491886916d1c1.rotation)
         && this.scale.equals(local2_3_m8f8491886916d1c1.scale)
         && this.translation.equals(local2_3_m8f8491886916d1c1.translation);
   }

   @OnlyIn(Dist.CLIENT)
   protected static class Deserializer implements JsonDeserializer<ItemTransform> {
      private static final Vector3f DEFAULT_ROTATION = new Vector3f(0.0F, 0.0F, 0.0F);
      private static final Vector3f DEFAULT_TRANSLATION = new Vector3f(0.0F, 0.0F, 0.0F);
      private static final Vector3f DEFAULT_SCALE = new Vector3f(1.0F, 1.0F, 1.0F);
      public static final float MAX_TRANSLATION = 5.0F;
      public static final float MAX_SCALE = 4.0F;

      public ItemTransform deserialize(JsonElement arg0_m11cabbea74f24cf0, Type arg1_m11cabbea74f24cf0, JsonDeserializationContext arg2_m11cabbea74f24cf0) throws JsonParseException {
         JsonObject local4_1_m11cabbea74f24cf0 = arg0_m11cabbea74f24cf0.getAsJsonObject();
         Vector3f local5_2_m11cabbea74f24cf0 = this.getVector3f(local4_1_m11cabbea74f24cf0, "rotation", DEFAULT_ROTATION);
         Vector3f local6_3_m11cabbea74f24cf0 = this.getVector3f(local4_1_m11cabbea74f24cf0, "translation", DEFAULT_TRANSLATION);
         local6_3_m11cabbea74f24cf0.mul(0.0625F);
         local6_3_m11cabbea74f24cf0.set(
            Mth.clamp(local6_3_m11cabbea74f24cf0.x, -5.0F, 5.0F),
            Mth.clamp(local6_3_m11cabbea74f24cf0.y, -5.0F, 5.0F),
            Mth.clamp(local6_3_m11cabbea74f24cf0.z, -5.0F, 5.0F)
         );
         Vector3f local7_4_m11cabbea74f24cf0 = this.getVector3f(local4_1_m11cabbea74f24cf0, "scale", DEFAULT_SCALE);
         local7_4_m11cabbea74f24cf0.set(
            Mth.clamp(local7_4_m11cabbea74f24cf0.x, -4.0F, 4.0F),
            Mth.clamp(local7_4_m11cabbea74f24cf0.y, -4.0F, 4.0F),
            Mth.clamp(local7_4_m11cabbea74f24cf0.z, -4.0F, 4.0F)
         );
         return new ItemTransform(local5_2_m11cabbea74f24cf0, local6_3_m11cabbea74f24cf0, local7_4_m11cabbea74f24cf0);
      }

      private Vector3f getVector3f(JsonObject arg0_m25b18013444d71fc, String arg1_m25b18013444d71fc, Vector3f arg2_m25b18013444d71fc) {
         if (!arg0_m25b18013444d71fc.has(arg1_m25b18013444d71fc)) {
            return arg2_m25b18013444d71fc;
         }

         JsonArray local4_2_m25b18013444d71fc = GsonHelper.getAsJsonArray(arg0_m25b18013444d71fc, arg1_m25b18013444d71fc);
         if (local4_2_m25b18013444d71fc.size() != 3) {
            throw new JsonParseException("Expected 3 " + arg1_m25b18013444d71fc + " values, found: " + local4_2_m25b18013444d71fc.size());
         }

         float[] local5_4_m25b18013444d71fc = new float[3];

         for (int local6_5_m25b18013444d71fc = 0; local6_5_m25b18013444d71fc < local5_4_m25b18013444d71fc.length; local6_5_m25b18013444d71fc++) {
            local5_4_m25b18013444d71fc[local6_5_m25b18013444d71fc] = GsonHelper.convertToFloat(
               local4_2_m25b18013444d71fc.get(local6_5_m25b18013444d71fc), arg1_m25b18013444d71fc + "[" + local6_5_m25b18013444d71fc + "]"
            );
         }

         return new Vector3f(local5_4_m25b18013444d71fc[0], local5_4_m25b18013444d71fc[1], local5_4_m25b18013444d71fc[2]);
      }
   }
}
