package net.minecraft.util.datafix.fixes;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Dynamic;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.TagParser;
import net.minecraft.util.Mth;
import net.minecraft.util.datafix.schemas.NamespacedSchema;
import org.slf4j.Logger;

public class ParticleUnflatteningFix extends DataFix {
   private static final Logger LOGGER = LogUtils.getLogger();

   private <T> Dynamic<T> updateDust(Dynamic<T> arg0_m32fa1974b062aac9, String arg1_m32fa1974b062aac9) {
      try {
         StringReader local3_1_m32fa1974b062aac9 = new StringReader(arg1_m32fa1974b062aac9);
         Dynamic<T> local4_2_m32fa1974b062aac9 = readVector(arg0_m32fa1974b062aac9, local3_1_m32fa1974b062aac9);
         local3_1_m32fa1974b062aac9.expect(' ');
         float local5_3_m32fa1974b062aac9 = local3_1_m32fa1974b062aac9.readFloat();
         return arg0_m32fa1974b062aac9.set("color", local4_2_m32fa1974b062aac9).set("scale", arg0_m32fa1974b062aac9.createFloat(local5_3_m32fa1974b062aac9));
      } catch (Exception local3_6_m32fa1974b062aac9) {
         LOGGER.warn("Failed to parse particle options: {}", arg1_m32fa1974b062aac9, local3_6_m32fa1974b062aac9);
         return arg0_m32fa1974b062aac9;
      }
   }

   private <T> Dynamic<T> updateBlock(Dynamic<T> arg0_m711d04e3c697e349, String arg1_m711d04e3c697e349) {
      int local3_1_m711d04e3c697e349 = arg1_m711d04e3c697e349.indexOf("[");
      Dynamic<T> local4_2_m711d04e3c697e349 = arg0_m711d04e3c697e349.emptyMap();
      if (local3_1_m711d04e3c697e349 == -1) {
         local4_2_m711d04e3c697e349 = local4_2_m711d04e3c697e349.set(
            "Name", arg0_m711d04e3c697e349.createString(NamespacedSchema.ensureNamespaced(arg1_m711d04e3c697e349))
         );
      } else {
         local4_2_m711d04e3c697e349 = local4_2_m711d04e3c697e349.set(
            "Name", arg0_m711d04e3c697e349.createString(NamespacedSchema.ensureNamespaced(arg1_m711d04e3c697e349.substring(0, local3_1_m711d04e3c697e349)))
         );
         Map<Dynamic<T>, Dynamic<T>> local5_4_m711d04e3c697e349 = parseBlockProperties(
            arg0_m711d04e3c697e349, arg1_m711d04e3c697e349.substring(local3_1_m711d04e3c697e349)
         );
         if (!local5_4_m711d04e3c697e349.isEmpty()) {
            local4_2_m711d04e3c697e349 = local4_2_m711d04e3c697e349.set("Properties", arg0_m711d04e3c697e349.createMap(local5_4_m711d04e3c697e349));
         }
      }

      return arg0_m711d04e3c697e349.set("block_state", local4_2_m711d04e3c697e349);
   }

   @Nullable
   private static CompoundTag parseTag(String arg0_m49cf16c00854ebe2) {
      try {
         return TagParser.parseTag(arg0_m49cf16c00854ebe2);
      } catch (Exception local1_3_m49cf16c00854ebe2) {
         LOGGER.warn("Failed to parse tag: {}", arg0_m49cf16c00854ebe2, local1_3_m49cf16c00854ebe2);
         return null;
      }
   }

   private <T> Dynamic<T> updateDustTransition(Dynamic<T> arg0_m918566a05dc4bc07, String arg1_m918566a05dc4bc07) {
      try {
         StringReader local3_1_m918566a05dc4bc07 = new StringReader(arg1_m918566a05dc4bc07);
         Dynamic<T> local4_2_m918566a05dc4bc07 = readVector(arg0_m918566a05dc4bc07, local3_1_m918566a05dc4bc07);
         local3_1_m918566a05dc4bc07.expect(' ');
         float local5_3_m918566a05dc4bc07 = local3_1_m918566a05dc4bc07.readFloat();
         local3_1_m918566a05dc4bc07.expect(' ');
         Dynamic<T> local6_4_m918566a05dc4bc07 = readVector(arg0_m918566a05dc4bc07, local3_1_m918566a05dc4bc07);
         return arg0_m918566a05dc4bc07.set("from_color", local4_2_m918566a05dc4bc07)
            .set("to_color", local6_4_m918566a05dc4bc07)
            .set("scale", arg0_m918566a05dc4bc07.createFloat(local5_3_m918566a05dc4bc07));
      } catch (Exception local3_7_m918566a05dc4bc07) {
         LOGGER.warn("Failed to parse particle options: {}", arg1_m918566a05dc4bc07, local3_7_m918566a05dc4bc07);
         return arg0_m918566a05dc4bc07;
      }
   }

   private <T> Dynamic<T> updateSculkCharge(Dynamic<T> arg0_mbfefed89a2454e10, String arg1_mbfefed89a2454e10) {
      try {
         StringReader local3_1_mbfefed89a2454e10 = new StringReader(arg1_mbfefed89a2454e10);
         float local4_2_mbfefed89a2454e10 = local3_1_mbfefed89a2454e10.readFloat();
         return arg0_mbfefed89a2454e10.set("roll", arg0_mbfefed89a2454e10.createFloat(local4_2_mbfefed89a2454e10));
      } catch (Exception local3_5_mbfefed89a2454e10) {
         LOGGER.warn("Failed to parse particle options: {}", arg1_mbfefed89a2454e10, local3_5_mbfefed89a2454e10);
         return arg0_mbfefed89a2454e10;
      }
   }

   private <T> Dynamic<T> updateItem(Dynamic<T> arg0_mf0186b290e470093, String arg1_mf0186b290e470093) {
      int local3_1_mf0186b290e470093 = arg1_mf0186b290e470093.indexOf("{");
      Dynamic<T> local4_2_mf0186b290e470093 = arg0_mf0186b290e470093.createMap(
         Map.of(arg0_mf0186b290e470093.createString("Count"), arg0_mf0186b290e470093.createInt(1))
      );
      if (local3_1_mf0186b290e470093 == -1) {
         local4_2_mf0186b290e470093 = local4_2_mf0186b290e470093.set("id", arg0_mf0186b290e470093.createString(arg1_mf0186b290e470093));
      } else {
         local4_2_mf0186b290e470093 = local4_2_mf0186b290e470093.set(
            "id", arg0_mf0186b290e470093.createString(arg1_mf0186b290e470093.substring(0, local3_1_mf0186b290e470093))
         );
         CompoundTag local5_4_mf0186b290e470093 = parseTag(arg1_mf0186b290e470093.substring(local3_1_mf0186b290e470093));
         if (local5_4_mf0186b290e470093 != null) {
            local4_2_mf0186b290e470093 = local4_2_mf0186b290e470093.set(
               "tag", new Dynamic<>(NbtOps.INSTANCE, local5_4_mf0186b290e470093).convert(arg0_mf0186b290e470093.getOps())
            );
         }
      }

      return arg0_mf0186b290e470093.set("item", local4_2_mf0186b290e470093);
   }

   private <T> Dynamic<T> updateVibration(Dynamic<T> arg0_meb3f7aad29964a22, String arg1_meb3f7aad29964a22) {
      try {
         StringReader local3_1_meb3f7aad29964a22 = new StringReader(arg1_meb3f7aad29964a22);
         float local4_2_meb3f7aad29964a22 = (float)local3_1_meb3f7aad29964a22.readDouble();
         local3_1_meb3f7aad29964a22.expect(' ');
         float local5_3_meb3f7aad29964a22 = (float)local3_1_meb3f7aad29964a22.readDouble();
         local3_1_meb3f7aad29964a22.expect(' ');
         float local6_4_meb3f7aad29964a22 = (float)local3_1_meb3f7aad29964a22.readDouble();
         local3_1_meb3f7aad29964a22.expect(' ');
         int local7_5_meb3f7aad29964a22 = local3_1_meb3f7aad29964a22.readInt();
         Dynamic<T> local8_6_meb3f7aad29964a22 = (Dynamic<T>)arg0_meb3f7aad29964a22.createIntList(
            IntStream.of(Mth.floor(local4_2_meb3f7aad29964a22), Mth.floor(local5_3_meb3f7aad29964a22), Mth.floor(local6_4_meb3f7aad29964a22))
         );
         Dynamic<T> local9_7_meb3f7aad29964a22 = arg0_meb3f7aad29964a22.createMap(
            Map.of(
               arg0_meb3f7aad29964a22.createString("type"),
               arg0_meb3f7aad29964a22.createString("minecraft:block"),
               arg0_meb3f7aad29964a22.createString("pos"),
               local8_6_meb3f7aad29964a22
            )
         );
         return arg0_meb3f7aad29964a22.set("destination", local9_7_meb3f7aad29964a22)
            .set("arrival_in_ticks", arg0_meb3f7aad29964a22.createInt(local7_5_meb3f7aad29964a22));
      } catch (Exception local3_10_meb3f7aad29964a22) {
         LOGGER.warn("Failed to parse particle options: {}", arg1_meb3f7aad29964a22, local3_10_meb3f7aad29964a22);
         return arg0_meb3f7aad29964a22;
      }
   }

   private static <T> Dynamic<T> readVector(Dynamic<T> arg0_mb05a585e47412b92, StringReader arg1_mb05a585e47412b92) throws CommandSyntaxException {
      float local2_1_mb05a585e47412b92 = arg1_mb05a585e47412b92.readFloat();
      arg1_mb05a585e47412b92.expect(' ');
      float local3_2_mb05a585e47412b92 = arg1_mb05a585e47412b92.readFloat();
      arg1_mb05a585e47412b92.expect(' ');
      float local4_3_mb05a585e47412b92 = arg1_mb05a585e47412b92.readFloat();
      return arg0_mb05a585e47412b92.createList(
         Stream.of(local2_1_mb05a585e47412b92, local3_2_mb05a585e47412b92, local4_3_mb05a585e47412b92).map(arg0_mb05a585e47412b92::createFloat)
      );
   }

   @Override
   protected TypeRewriteRule makeRule() {
      Type<?> local1_1_m1b6ea5e00e7a0514 = this.getInputSchema().getType(References.PARTICLE);
      Type<?> local2_2_m1b6ea5e00e7a0514 = this.getOutputSchema().getType(References.PARTICLE);
      return this.writeFixAndRead("ParticleUnflatteningFix", local1_1_m1b6ea5e00e7a0514, local2_2_m1b6ea5e00e7a0514, this::fix);
   }

   public ParticleUnflatteningFix(Schema arg0_m25abd37fb6642fec) {
      super(arg0_m25abd37fb6642fec, true);
   }

   private <T> Dynamic<T> updateShriek(Dynamic<T> arg0_m0c3d4d7bc6e77cbf, String arg1_m0c3d4d7bc6e77cbf) {
      try {
         StringReader local3_1_m0c3d4d7bc6e77cbf = new StringReader(arg1_m0c3d4d7bc6e77cbf);
         int local4_2_m0c3d4d7bc6e77cbf = local3_1_m0c3d4d7bc6e77cbf.readInt();
         return arg0_m0c3d4d7bc6e77cbf.set("delay", arg0_m0c3d4d7bc6e77cbf.createInt(local4_2_m0c3d4d7bc6e77cbf));
      } catch (Exception local3_5_m0c3d4d7bc6e77cbf) {
         LOGGER.warn("Failed to parse particle options: {}", arg1_m0c3d4d7bc6e77cbf, local3_5_m0c3d4d7bc6e77cbf);
         return arg0_m0c3d4d7bc6e77cbf;
      }
   }

   private static <T> Map<Dynamic<T>, Dynamic<T>> parseBlockProperties(Dynamic<T> arg0_m2100107676249064, String arg1_m2100107676249064) {
      try {
         Map<Dynamic<T>, Dynamic<T>> local2_1_m2100107676249064 = new HashMap<>();
         StringReader local3_2_m2100107676249064 = new StringReader(arg1_m2100107676249064);
         local3_2_m2100107676249064.expect('[');
         local3_2_m2100107676249064.skipWhitespace();

         while (local3_2_m2100107676249064.canRead() && local3_2_m2100107676249064.peek() != ']') {
            local3_2_m2100107676249064.skipWhitespace();
            String local4_4_m2100107676249064 = local3_2_m2100107676249064.readString();
            local3_2_m2100107676249064.skipWhitespace();
            local3_2_m2100107676249064.expect('=');
            local3_2_m2100107676249064.skipWhitespace();
            String local5_5_m2100107676249064 = local3_2_m2100107676249064.readString();
            local3_2_m2100107676249064.skipWhitespace();
            local2_1_m2100107676249064.put(
               arg0_m2100107676249064.createString(local4_4_m2100107676249064), arg0_m2100107676249064.createString(local5_5_m2100107676249064)
            );
            if (local3_2_m2100107676249064.canRead()) {
               if (local3_2_m2100107676249064.peek() != ',') {
                  break;
               }

               local3_2_m2100107676249064.skip();
            }
         }

         local3_2_m2100107676249064.expect(']');
         return local2_1_m2100107676249064;
      } catch (Exception local2_11_m2100107676249064) {
         LOGGER.warn("Failed to parse block properties: {}", arg1_m2100107676249064, local2_11_m2100107676249064);
         return Map.of();
      }
   }

   private <T> Dynamic<T> fix(Dynamic<T> arg0_ma7711f0143fc3686) {
      Optional<String> local2_1_ma7711f0143fc3686 = arg0_ma7711f0143fc3686.asString().result();
      if (local2_1_ma7711f0143fc3686.isEmpty()) {
         return arg0_ma7711f0143fc3686;
      }

      String local3_3_ma7711f0143fc3686 = local2_1_ma7711f0143fc3686.get();
      String[] local4_4_ma7711f0143fc3686 = local3_3_ma7711f0143fc3686.split(" ", 2);
      String local5_5_ma7711f0143fc3686 = NamespacedSchema.ensureNamespaced(local4_4_ma7711f0143fc3686[0]);
      Dynamic<T> local6_6_ma7711f0143fc3686 = arg0_ma7711f0143fc3686.createMap(
         Map.of(arg0_ma7711f0143fc3686.createString("type"), arg0_ma7711f0143fc3686.createString(local5_5_ma7711f0143fc3686))
      );

      return switch (local5_5_ma7711f0143fc3686) {
         case "minecraft:item" -> local4_4_ma7711f0143fc3686.length > 1
            ? this.updateItem(local6_6_ma7711f0143fc3686, local4_4_ma7711f0143fc3686[1])
            : local6_6_ma7711f0143fc3686;
         case "minecraft:block", "minecraft:block_marker", "minecraft:falling_dust", "minecraft:dust_pillar" -> local4_4_ma7711f0143fc3686.length > 1
            ? this.updateBlock(local6_6_ma7711f0143fc3686, local4_4_ma7711f0143fc3686[1])
            : local6_6_ma7711f0143fc3686;
         case "minecraft:dust" -> local4_4_ma7711f0143fc3686.length > 1
            ? this.updateDust(local6_6_ma7711f0143fc3686, local4_4_ma7711f0143fc3686[1])
            : local6_6_ma7711f0143fc3686;
         case "minecraft:dust_color_transition" -> local4_4_ma7711f0143fc3686.length > 1
            ? this.updateDustTransition(local6_6_ma7711f0143fc3686, local4_4_ma7711f0143fc3686[1])
            : local6_6_ma7711f0143fc3686;
         case "minecraft:sculk_charge" -> local4_4_ma7711f0143fc3686.length > 1
            ? this.updateSculkCharge(local6_6_ma7711f0143fc3686, local4_4_ma7711f0143fc3686[1])
            : local6_6_ma7711f0143fc3686;
         case "minecraft:vibration" -> local4_4_ma7711f0143fc3686.length > 1
            ? this.updateVibration(local6_6_ma7711f0143fc3686, local4_4_ma7711f0143fc3686[1])
            : local6_6_ma7711f0143fc3686;
         case "minecraft:shriek" -> local4_4_ma7711f0143fc3686.length > 1
            ? this.updateShriek(local6_6_ma7711f0143fc3686, local4_4_ma7711f0143fc3686[1])
            : local6_6_ma7711f0143fc3686;
         default -> local6_6_ma7711f0143fc3686;
      };
   }
}
