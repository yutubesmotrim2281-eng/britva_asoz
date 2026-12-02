package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import java.util.Optional;
import java.util.UUID;

public class EntityStringUuidFix extends DataFix {
   public EntityStringUuidFix(Schema arg0_md74de5ea21056c65, boolean arg1_md74de5ea21056c65) {
      super(arg0_md74de5ea21056c65, arg1_md74de5ea21056c65);
   }

   @Override
   public TypeRewriteRule makeRule() {
      return this.fixTypeEverywhereTyped(
         "EntityStringUuidFix",
         this.getInputSchema().getType(References.ENTITY),
         arg0_m74198832ab9b023a -> arg0_m74198832ab9b023a.update(
            DSL.remainderFinder(),
            arg0_m9784f92e8470b618 -> {
               Optional<String> local1_1_m9784f92e8470b618 = arg0_m9784f92e8470b618.get("UUID").asString().result();
               if (local1_1_m9784f92e8470b618.isPresent()) {
                  UUID local2_2_m9784f92e8470b618 = UUID.fromString(local1_1_m9784f92e8470b618.get());
                  return arg0_m9784f92e8470b618.remove("UUID")
                     .set("UUIDMost", arg0_m9784f92e8470b618.createLong(local2_2_m9784f92e8470b618.getMostSignificantBits()))
                     .set("UUIDLeast", arg0_m9784f92e8470b618.createLong(local2_2_m9784f92e8470b618.getLeastSignificantBits()));
               } else {
                  return arg0_m9784f92e8470b618;
               }
            }
         )
      );
   }
}
