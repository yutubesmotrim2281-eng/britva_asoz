package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.fixes.References;

public class V1125 extends NamespacedSchema {
   @Override
   public Map<String, Supplier<TypeTemplate>> registerBlockEntities(Schema arg0_m5671b344089dd8c6) {
      Map<String, Supplier<TypeTemplate>> local2_1_m5671b344089dd8c6 = super.registerBlockEntities(arg0_m5671b344089dd8c6);
      arg0_m5671b344089dd8c6.registerSimple(local2_1_m5671b344089dd8c6, "minecraft:bed");
      return local2_1_m5671b344089dd8c6;
   }

   @Override
   public void registerTypes(
      Schema arg0_me57b29a57706cf71, Map<String, Supplier<TypeTemplate>> arg1_me57b29a57706cf71, Map<String, Supplier<TypeTemplate>> arg2_me57b29a57706cf71
   ) {
      super.registerTypes(arg0_me57b29a57706cf71, arg1_me57b29a57706cf71, arg2_me57b29a57706cf71);
      arg0_me57b29a57706cf71.registerType(
         false,
         References.ADVANCEMENTS,
         () -> DSL.optionalFields(
            "minecraft:adventure/adventuring_time",
            DSL.optionalFields("criteria", DSL.compoundList(References.BIOME.in(arg0_me57b29a57706cf71), DSL.constType(DSL.string()))),
            "minecraft:adventure/kill_a_mob",
            DSL.optionalFields("criteria", DSL.compoundList(References.ENTITY_NAME.in(arg0_me57b29a57706cf71), DSL.constType(DSL.string()))),
            "minecraft:adventure/kill_all_mobs",
            DSL.optionalFields("criteria", DSL.compoundList(References.ENTITY_NAME.in(arg0_me57b29a57706cf71), DSL.constType(DSL.string()))),
            "minecraft:husbandry/bred_all_animals",
            DSL.optionalFields("criteria", DSL.compoundList(References.ENTITY_NAME.in(arg0_me57b29a57706cf71), DSL.constType(DSL.string())))
         )
      );
      arg0_me57b29a57706cf71.registerType(false, References.BIOME, () -> DSL.constType(namespacedString()));
      arg0_me57b29a57706cf71.registerType(false, References.ENTITY_NAME, () -> DSL.constType(namespacedString()));
   }

   public V1125(int arg0_mcb02fd792ba7b2c2, Schema arg1_mcb02fd792ba7b2c2) {
      super(arg0_mcb02fd792ba7b2c2, arg1_mcb02fd792ba7b2c2);
   }
}
