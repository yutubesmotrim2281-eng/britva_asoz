package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Dynamic;
import java.util.Objects;
import java.util.Optional;
import net.minecraft.util.datafix.schemas.NamespacedSchema;

public class ItemPotionFix extends DataFix {
   private static final int SPLASH = 16384;
   private static final String[] POTIONS = DataFixUtils.make(new String[128], arg0_m8fab30e570626bb7 -> {
      arg0_m8fab30e570626bb7[0] = "minecraft:water";
      arg0_m8fab30e570626bb7[1] = "minecraft:regeneration";
      arg0_m8fab30e570626bb7[2] = "minecraft:swiftness";
      arg0_m8fab30e570626bb7[3] = "minecraft:fire_resistance";
      arg0_m8fab30e570626bb7[4] = "minecraft:poison";
      arg0_m8fab30e570626bb7[5] = "minecraft:healing";
      arg0_m8fab30e570626bb7[6] = "minecraft:night_vision";
      arg0_m8fab30e570626bb7[7] = null;
      arg0_m8fab30e570626bb7[8] = "minecraft:weakness";
      arg0_m8fab30e570626bb7[9] = "minecraft:strength";
      arg0_m8fab30e570626bb7[10] = "minecraft:slowness";
      arg0_m8fab30e570626bb7[11] = "minecraft:leaping";
      arg0_m8fab30e570626bb7[12] = "minecraft:harming";
      arg0_m8fab30e570626bb7[13] = "minecraft:water_breathing";
      arg0_m8fab30e570626bb7[14] = "minecraft:invisibility";
      arg0_m8fab30e570626bb7[15] = null;
      arg0_m8fab30e570626bb7[16] = "minecraft:awkward";
      arg0_m8fab30e570626bb7[17] = "minecraft:regeneration";
      arg0_m8fab30e570626bb7[18] = "minecraft:swiftness";
      arg0_m8fab30e570626bb7[19] = "minecraft:fire_resistance";
      arg0_m8fab30e570626bb7[20] = "minecraft:poison";
      arg0_m8fab30e570626bb7[21] = "minecraft:healing";
      arg0_m8fab30e570626bb7[22] = "minecraft:night_vision";
      arg0_m8fab30e570626bb7[23] = null;
      arg0_m8fab30e570626bb7[24] = "minecraft:weakness";
      arg0_m8fab30e570626bb7[25] = "minecraft:strength";
      arg0_m8fab30e570626bb7[26] = "minecraft:slowness";
      arg0_m8fab30e570626bb7[27] = "minecraft:leaping";
      arg0_m8fab30e570626bb7[28] = "minecraft:harming";
      arg0_m8fab30e570626bb7[29] = "minecraft:water_breathing";
      arg0_m8fab30e570626bb7[30] = "minecraft:invisibility";
      arg0_m8fab30e570626bb7[31] = null;
      arg0_m8fab30e570626bb7[32] = "minecraft:thick";
      arg0_m8fab30e570626bb7[33] = "minecraft:strong_regeneration";
      arg0_m8fab30e570626bb7[34] = "minecraft:strong_swiftness";
      arg0_m8fab30e570626bb7[35] = "minecraft:fire_resistance";
      arg0_m8fab30e570626bb7[36] = "minecraft:strong_poison";
      arg0_m8fab30e570626bb7[37] = "minecraft:strong_healing";
      arg0_m8fab30e570626bb7[38] = "minecraft:night_vision";
      arg0_m8fab30e570626bb7[39] = null;
      arg0_m8fab30e570626bb7[40] = "minecraft:weakness";
      arg0_m8fab30e570626bb7[41] = "minecraft:strong_strength";
      arg0_m8fab30e570626bb7[42] = "minecraft:slowness";
      arg0_m8fab30e570626bb7[43] = "minecraft:strong_leaping";
      arg0_m8fab30e570626bb7[44] = "minecraft:strong_harming";
      arg0_m8fab30e570626bb7[45] = "minecraft:water_breathing";
      arg0_m8fab30e570626bb7[46] = "minecraft:invisibility";
      arg0_m8fab30e570626bb7[47] = null;
      arg0_m8fab30e570626bb7[48] = null;
      arg0_m8fab30e570626bb7[49] = "minecraft:strong_regeneration";
      arg0_m8fab30e570626bb7[50] = "minecraft:strong_swiftness";
      arg0_m8fab30e570626bb7[51] = "minecraft:fire_resistance";
      arg0_m8fab30e570626bb7[52] = "minecraft:strong_poison";
      arg0_m8fab30e570626bb7[53] = "minecraft:strong_healing";
      arg0_m8fab30e570626bb7[54] = "minecraft:night_vision";
      arg0_m8fab30e570626bb7[55] = null;
      arg0_m8fab30e570626bb7[56] = "minecraft:weakness";
      arg0_m8fab30e570626bb7[57] = "minecraft:strong_strength";
      arg0_m8fab30e570626bb7[58] = "minecraft:slowness";
      arg0_m8fab30e570626bb7[59] = "minecraft:strong_leaping";
      arg0_m8fab30e570626bb7[60] = "minecraft:strong_harming";
      arg0_m8fab30e570626bb7[61] = "minecraft:water_breathing";
      arg0_m8fab30e570626bb7[62] = "minecraft:invisibility";
      arg0_m8fab30e570626bb7[63] = null;
      arg0_m8fab30e570626bb7[64] = "minecraft:mundane";
      arg0_m8fab30e570626bb7[65] = "minecraft:long_regeneration";
      arg0_m8fab30e570626bb7[66] = "minecraft:long_swiftness";
      arg0_m8fab30e570626bb7[67] = "minecraft:long_fire_resistance";
      arg0_m8fab30e570626bb7[68] = "minecraft:long_poison";
      arg0_m8fab30e570626bb7[69] = "minecraft:healing";
      arg0_m8fab30e570626bb7[70] = "minecraft:long_night_vision";
      arg0_m8fab30e570626bb7[71] = null;
      arg0_m8fab30e570626bb7[72] = "minecraft:long_weakness";
      arg0_m8fab30e570626bb7[73] = "minecraft:long_strength";
      arg0_m8fab30e570626bb7[74] = "minecraft:long_slowness";
      arg0_m8fab30e570626bb7[75] = "minecraft:long_leaping";
      arg0_m8fab30e570626bb7[76] = "minecraft:harming";
      arg0_m8fab30e570626bb7[77] = "minecraft:long_water_breathing";
      arg0_m8fab30e570626bb7[78] = "minecraft:long_invisibility";
      arg0_m8fab30e570626bb7[79] = null;
      arg0_m8fab30e570626bb7[80] = "minecraft:awkward";
      arg0_m8fab30e570626bb7[81] = "minecraft:long_regeneration";
      arg0_m8fab30e570626bb7[82] = "minecraft:long_swiftness";
      arg0_m8fab30e570626bb7[83] = "minecraft:long_fire_resistance";
      arg0_m8fab30e570626bb7[84] = "minecraft:long_poison";
      arg0_m8fab30e570626bb7[85] = "minecraft:healing";
      arg0_m8fab30e570626bb7[86] = "minecraft:long_night_vision";
      arg0_m8fab30e570626bb7[87] = null;
      arg0_m8fab30e570626bb7[88] = "minecraft:long_weakness";
      arg0_m8fab30e570626bb7[89] = "minecraft:long_strength";
      arg0_m8fab30e570626bb7[90] = "minecraft:long_slowness";
      arg0_m8fab30e570626bb7[91] = "minecraft:long_leaping";
      arg0_m8fab30e570626bb7[92] = "minecraft:harming";
      arg0_m8fab30e570626bb7[93] = "minecraft:long_water_breathing";
      arg0_m8fab30e570626bb7[94] = "minecraft:long_invisibility";
      arg0_m8fab30e570626bb7[95] = null;
      arg0_m8fab30e570626bb7[96] = "minecraft:thick";
      arg0_m8fab30e570626bb7[97] = "minecraft:regeneration";
      arg0_m8fab30e570626bb7[98] = "minecraft:swiftness";
      arg0_m8fab30e570626bb7[99] = "minecraft:long_fire_resistance";
      arg0_m8fab30e570626bb7[100] = "minecraft:poison";
      arg0_m8fab30e570626bb7[101] = "minecraft:strong_healing";
      arg0_m8fab30e570626bb7[102] = "minecraft:long_night_vision";
      arg0_m8fab30e570626bb7[103] = null;
      arg0_m8fab30e570626bb7[104] = "minecraft:long_weakness";
      arg0_m8fab30e570626bb7[105] = "minecraft:strength";
      arg0_m8fab30e570626bb7[106] = "minecraft:long_slowness";
      arg0_m8fab30e570626bb7[107] = "minecraft:leaping";
      arg0_m8fab30e570626bb7[108] = "minecraft:strong_harming";
      arg0_m8fab30e570626bb7[109] = "minecraft:long_water_breathing";
      arg0_m8fab30e570626bb7[110] = "minecraft:long_invisibility";
      arg0_m8fab30e570626bb7[111] = null;
      arg0_m8fab30e570626bb7[112] = null;
      arg0_m8fab30e570626bb7[113] = "minecraft:regeneration";
      arg0_m8fab30e570626bb7[114] = "minecraft:swiftness";
      arg0_m8fab30e570626bb7[115] = "minecraft:long_fire_resistance";
      arg0_m8fab30e570626bb7[116] = "minecraft:poison";
      arg0_m8fab30e570626bb7[117] = "minecraft:strong_healing";
      arg0_m8fab30e570626bb7[118] = "minecraft:long_night_vision";
      arg0_m8fab30e570626bb7[119] = null;
      arg0_m8fab30e570626bb7[120] = "minecraft:long_weakness";
      arg0_m8fab30e570626bb7[121] = "minecraft:strength";
      arg0_m8fab30e570626bb7[122] = "minecraft:long_slowness";
      arg0_m8fab30e570626bb7[123] = "minecraft:leaping";
      arg0_m8fab30e570626bb7[124] = "minecraft:strong_harming";
      arg0_m8fab30e570626bb7[125] = "minecraft:long_water_breathing";
      arg0_m8fab30e570626bb7[126] = "minecraft:long_invisibility";
      arg0_m8fab30e570626bb7[127] = null;
   });
   public static final String DEFAULT = "minecraft:water";

   @Override
   public TypeRewriteRule makeRule() {
      Type<?> local1_1_mcf2a474431d3a5ae = this.getInputSchema().getType(References.ITEM_STACK);
      OpticFinder<Pair<String, String>> local2_2_mcf2a474431d3a5ae = DSL.fieldFinder(
         "id", DSL.named(References.ITEM_NAME.typeName(), NamespacedSchema.namespacedString())
      );
      OpticFinder<?> local3_3_mcf2a474431d3a5ae = local1_1_mcf2a474431d3a5ae.findField("tag");
      return this.fixTypeEverywhereTyped(
         "ItemPotionFix",
         local1_1_mcf2a474431d3a5ae,
         arg2_m46d1dea8a378602e -> {
            Optional<Pair<String, String>> local3_1_m46d1dea8a378602e = arg2_m46d1dea8a378602e.getOptional(local2_2_mcf2a474431d3a5ae);
            if (local3_1_m46d1dea8a378602e.isPresent() && Objects.equals(local3_1_m46d1dea8a378602e.get().getSecond(), "minecraft:potion")) {
               Dynamic<?> local4_2_m46d1dea8a378602e = arg2_m46d1dea8a378602e.get(DSL.remainderFinder());
               Optional<? extends Typed<?>> local5_3_m46d1dea8a378602e = arg2_m46d1dea8a378602e.getOptionalTyped(local3_3_mcf2a474431d3a5ae);
               short local6_4_m46d1dea8a378602e = local4_2_m46d1dea8a378602e.get("Damage").asShort((short)0);
               if (local5_3_m46d1dea8a378602e.isPresent()) {
                  Typed<?> local7_5_m46d1dea8a378602e = arg2_m46d1dea8a378602e;
                  Dynamic<?> local8_6_m46d1dea8a378602e = local5_3_m46d1dea8a378602e.get().get(DSL.remainderFinder());
                  Optional<String> local9_7_m46d1dea8a378602e = local8_6_m46d1dea8a378602e.get("Potion").asString().result();
                  if (local9_7_m46d1dea8a378602e.isEmpty()) {
                     String local10_8_m46d1dea8a378602e = POTIONS[local6_4_m46d1dea8a378602e & 127];
                     Typed<?> local11_11_m46d1dea8a378602e = local5_3_m46d1dea8a378602e.get()
                        .set(
                           DSL.remainderFinder(),
                           local8_6_m46d1dea8a378602e.set(
                              "Potion",
                              local8_6_m46d1dea8a378602e.createString(local10_8_m46d1dea8a378602e == null ? "minecraft:water" : local10_8_m46d1dea8a378602e)
                           )
                        );
                     local7_5_m46d1dea8a378602e = arg2_m46d1dea8a378602e.set(local3_3_mcf2a474431d3a5ae, local11_11_m46d1dea8a378602e);
                     if ((local6_4_m46d1dea8a378602e & 16384) == 16384) {
                        local7_5_m46d1dea8a378602e = local7_5_m46d1dea8a378602e.set(
                           local2_2_mcf2a474431d3a5ae, Pair.of(References.ITEM_NAME.typeName(), "minecraft:splash_potion")
                        );
                     }
                  }

                  if (local6_4_m46d1dea8a378602e != 0) {
                     local4_2_m46d1dea8a378602e = local4_2_m46d1dea8a378602e.set("Damage", local4_2_m46d1dea8a378602e.createShort((short)0));
                  }

                  return local7_5_m46d1dea8a378602e.set(DSL.remainderFinder(), local4_2_m46d1dea8a378602e);
               }
            }

            return arg2_m46d1dea8a378602e;
         }
      );
   }

   public ItemPotionFix(Schema arg0_md234d341bf6a7f48, boolean arg1_md234d341bf6a7f48) {
      super(arg0_md234d341bf6a7f48, arg1_md234d341bf6a7f48);
   }
}
