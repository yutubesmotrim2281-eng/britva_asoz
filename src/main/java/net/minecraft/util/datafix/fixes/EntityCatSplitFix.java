package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Dynamic;
import java.util.Objects;

public class EntityCatSplitFix extends SimpleEntityRenameFix {
   public EntityCatSplitFix(Schema arg0_mb9106b6b7f714e07, boolean arg1_mb9106b6b7f714e07) {
      super("EntityCatSplitFix", arg0_mb9106b6b7f714e07, arg1_mb9106b6b7f714e07);
   }

   @Override
   protected Pair<String, Dynamic<?>> getNewNameAndTag(String arg0_m60201e695e6c176a, Dynamic<?> arg1_m60201e695e6c176a) {
      if (Objects.equals("minecraft:ocelot", arg0_m60201e695e6c176a)) {
         int local3_1_m60201e695e6c176a = arg1_m60201e695e6c176a.get("CatType").asInt(0);
         if (local3_1_m60201e695e6c176a == 0) {
            String local4_2_m60201e695e6c176a = arg1_m60201e695e6c176a.get("Owner").asString("");
            String local5_3_m60201e695e6c176a = arg1_m60201e695e6c176a.get("OwnerUUID").asString("");
            if (local4_2_m60201e695e6c176a.length() > 0 || local5_3_m60201e695e6c176a.length() > 0) {
               arg1_m60201e695e6c176a.set("Trusting", arg1_m60201e695e6c176a.createBoolean(true));
            }
         } else if (local3_1_m60201e695e6c176a > 0 && local3_1_m60201e695e6c176a < 4) {
            arg1_m60201e695e6c176a = arg1_m60201e695e6c176a.set("CatType", arg1_m60201e695e6c176a.createInt(local3_1_m60201e695e6c176a));
            arg1_m60201e695e6c176a = arg1_m60201e695e6c176a.set(
               "OwnerUUID", arg1_m60201e695e6c176a.createString(arg1_m60201e695e6c176a.get("OwnerUUID").asString(""))
            );
            return Pair.of("minecraft:cat", arg1_m60201e695e6c176a);
         }
      }

      return Pair.of(arg0_m60201e695e6c176a, arg1_m60201e695e6c176a);
   }
}
