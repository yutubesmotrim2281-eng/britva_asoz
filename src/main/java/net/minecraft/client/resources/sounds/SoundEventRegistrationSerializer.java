package net.minecraft.client.resources.sounds;

import com.google.common.collect.Lists;
import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.lang.reflect.Type;
import java.util.List;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.valueproviders.ConstantFloat;
import net.minecraft.util.valueproviders.FloatProvider;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.apache.commons.lang3.Validate;

@OnlyIn(Dist.CLIENT)
public class SoundEventRegistrationSerializer implements JsonDeserializer<SoundEventRegistration> {
   private static final FloatProvider DEFAULT_FLOAT = ConstantFloat.of(1.0F);

   private Sound.Type getType(JsonObject arg0_me68809fb412de17c, Sound.Type arg1_me68809fb412de17c) {
      Sound.Type local3_1_me68809fb412de17c = arg1_me68809fb412de17c;
      if (arg0_me68809fb412de17c.has("type")) {
         local3_1_me68809fb412de17c = Sound.Type.getByName(GsonHelper.getAsString(arg0_me68809fb412de17c, "type"));
         Validate.notNull(local3_1_me68809fb412de17c, "Invalid type");
      }

      return local3_1_me68809fb412de17c;
   }

   private List<Sound> getSounds(JsonObject arg0_m66e1a3f0c2ad61d3) {
      List<Sound> local2_1_m66e1a3f0c2ad61d3 = Lists.newArrayList();
      if (arg0_m66e1a3f0c2ad61d3.has("sounds")) {
         JsonArray local3_2_m66e1a3f0c2ad61d3 = GsonHelper.getAsJsonArray(arg0_m66e1a3f0c2ad61d3, "sounds");

         for (int local4_3_m66e1a3f0c2ad61d3 = 0; local4_3_m66e1a3f0c2ad61d3 < local3_2_m66e1a3f0c2ad61d3.size(); local4_3_m66e1a3f0c2ad61d3++) {
            JsonElement local5_4_m66e1a3f0c2ad61d3 = local3_2_m66e1a3f0c2ad61d3.get(local4_3_m66e1a3f0c2ad61d3);
            if (GsonHelper.isStringValue(local5_4_m66e1a3f0c2ad61d3)) {
               ResourceLocation local6_5_m66e1a3f0c2ad61d3 = ResourceLocation.parse(GsonHelper.convertToString(local5_4_m66e1a3f0c2ad61d3, "sound"));
               local2_1_m66e1a3f0c2ad61d3.add(new Sound(local6_5_m66e1a3f0c2ad61d3, DEFAULT_FLOAT, DEFAULT_FLOAT, 1, Sound.Type.FILE, false, false, 16));
            } else {
               local2_1_m66e1a3f0c2ad61d3.add(this.getSound(GsonHelper.convertToJsonObject(local5_4_m66e1a3f0c2ad61d3, "sound")));
            }
         }
      }

      return local2_1_m66e1a3f0c2ad61d3;
   }

   public SoundEventRegistration deserialize(JsonElement arg0_m52d87a644b852772, Type arg1_m52d87a644b852772, JsonDeserializationContext arg2_m52d87a644b852772) throws JsonParseException {
      JsonObject local4_1_m52d87a644b852772 = GsonHelper.convertToJsonObject(arg0_m52d87a644b852772, "entry");
      boolean local5_2_m52d87a644b852772 = GsonHelper.getAsBoolean(local4_1_m52d87a644b852772, "replace", false);
      String local6_3_m52d87a644b852772 = GsonHelper.getAsString(local4_1_m52d87a644b852772, "subtitle", null);
      List<Sound> local7_4_m52d87a644b852772 = this.getSounds(local4_1_m52d87a644b852772);
      return new SoundEventRegistration(local7_4_m52d87a644b852772, local5_2_m52d87a644b852772, local6_3_m52d87a644b852772);
   }

   private Sound getSound(JsonObject arg0_m52c3e3b46d197101) {
      ResourceLocation local2_1_m52c3e3b46d197101 = ResourceLocation.parse(GsonHelper.getAsString(arg0_m52c3e3b46d197101, "name"));
      Sound.Type local3_2_m52c3e3b46d197101 = this.getType(arg0_m52c3e3b46d197101, Sound.Type.FILE);
      float local4_3_m52c3e3b46d197101 = GsonHelper.getAsFloat(arg0_m52c3e3b46d197101, "volume", 1.0F);
      Validate.isTrue(local4_3_m52c3e3b46d197101 > 0.0F, "Invalid volume");
      float local5_6_m52c3e3b46d197101 = GsonHelper.getAsFloat(arg0_m52c3e3b46d197101, "pitch", 1.0F);
      Validate.isTrue(local5_6_m52c3e3b46d197101 > 0.0F, "Invalid pitch");
      int local6_9_m52c3e3b46d197101 = GsonHelper.getAsInt(arg0_m52c3e3b46d197101, "weight", 1);
      Validate.isTrue(local6_9_m52c3e3b46d197101 > 0, "Invalid weight");
      boolean local7_12_m52c3e3b46d197101 = GsonHelper.getAsBoolean(arg0_m52c3e3b46d197101, "preload", false);
      boolean local8_13_m52c3e3b46d197101 = GsonHelper.getAsBoolean(arg0_m52c3e3b46d197101, "stream", false);
      int local9_14_m52c3e3b46d197101 = GsonHelper.getAsInt(arg0_m52c3e3b46d197101, "attenuation_distance", 16);
      return new Sound(
         local2_1_m52c3e3b46d197101,
         ConstantFloat.of(local4_3_m52c3e3b46d197101),
         ConstantFloat.of(local5_6_m52c3e3b46d197101),
         local6_9_m52c3e3b46d197101,
         local3_2_m52c3e3b46d197101,
         local8_13_m52c3e3b46d197101,
         local7_12_m52c3e3b46d197101,
         local9_14_m52c3e3b46d197101
      );
   }
}
