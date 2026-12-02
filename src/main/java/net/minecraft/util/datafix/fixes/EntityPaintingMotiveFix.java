package net.minecraft.util.datafix.fixes;

import com.google.common.collect.Maps;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import net.minecraft.util.datafix.schemas.NamespacedSchema;

public class EntityPaintingMotiveFix extends NamedEntityFix {
   private static final Map<String, String> MAP = DataFixUtils.make(Maps.newHashMap(), arg0_m9e05b9c253bf1589 -> {
      arg0_m9e05b9c253bf1589.put("donkeykong", "donkey_kong");
      arg0_m9e05b9c253bf1589.put("burningskull", "burning_skull");
      arg0_m9e05b9c253bf1589.put("skullandroses", "skull_and_roses");
   });

   public Dynamic<?> fixTag(Dynamic<?> arg0_m2fd613d6c239c54c) {
      Optional<String> local2_1_m2fd613d6c239c54c = arg0_m2fd613d6c239c54c.get("Motive").asString().result();
      if (local2_1_m2fd613d6c239c54c.isPresent()) {
         String local3_2_m2fd613d6c239c54c = local2_1_m2fd613d6c239c54c.get().toLowerCase(Locale.ROOT);
         return arg0_m2fd613d6c239c54c.set(
            "Motive",
            arg0_m2fd613d6c239c54c.createString(NamespacedSchema.ensureNamespaced(MAP.getOrDefault(local3_2_m2fd613d6c239c54c, local3_2_m2fd613d6c239c54c)))
         );
      } else {
         return arg0_m2fd613d6c239c54c;
      }
   }

   public EntityPaintingMotiveFix(Schema arg0_ma42f7eb02985a145, boolean arg1_ma42f7eb02985a145) {
      super(arg0_ma42f7eb02985a145, arg1_ma42f7eb02985a145, "EntityPaintingMotiveFix", References.ENTITY, "minecraft:painting");
   }

   @Override
   protected Typed<?> fix(Typed<?> arg0_mdab63fcdd5b2256a) {
      return arg0_mdab63fcdd5b2256a.update(DSL.remainderFinder(), this::fixTag);
   }
}
