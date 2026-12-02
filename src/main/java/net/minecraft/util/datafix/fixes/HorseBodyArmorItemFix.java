package net.minecraft.util.datafix.fixes;

import com.google.common.collect.Streams;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import java.util.Optional;

public class HorseBodyArmorItemFix extends NamedEntityWriteReadFix {
   private final String previousBodyArmorTag;
   private final boolean clearArmorItems;

   @Override
   protected <T> Dynamic<T> fix(Dynamic<T> arg0_md13e90d799552d9d) {
      Optional<? extends Dynamic<?>> local2_1_md13e90d799552d9d = arg0_md13e90d799552d9d.get(this.previousBodyArmorTag).result();
      if (local2_1_md13e90d799552d9d.isPresent()) {
         Dynamic<?> local3_2_md13e90d799552d9d = (Dynamic<?>)local2_1_md13e90d799552d9d.get();
         Dynamic<T> local4_3_md13e90d799552d9d = arg0_md13e90d799552d9d.remove(this.previousBodyArmorTag);
         if (this.clearArmorItems) {
            local4_3_md13e90d799552d9d = local4_3_md13e90d799552d9d.update(
               "ArmorItems",
               arg0_maebadb79a89b0222 -> arg0_maebadb79a89b0222.createList(
                  Streams.mapWithIndex(
                     arg0_maebadb79a89b0222.asStream(),
                     (arg0_m9ac884f04c2cf591, arg1_m9ac884f04c2cf591) -> arg1_m9ac884f04c2cf591 == 2L
                        ? arg0_m9ac884f04c2cf591.emptyMap()
                        : arg0_m9ac884f04c2cf591
                  )
               )
            );
            local4_3_md13e90d799552d9d = local4_3_md13e90d799552d9d.update(
               "ArmorDropChances",
               arg0_m2e7bdad23fe81ed0 -> arg0_m2e7bdad23fe81ed0.createList(
                  Streams.mapWithIndex(
                     arg0_m2e7bdad23fe81ed0.asStream(),
                     (arg0_m639c6914d3a87af8, arg1_m639c6914d3a87af8) -> arg1_m639c6914d3a87af8 == 2L
                        ? arg0_m639c6914d3a87af8.createFloat(0.085F)
                        : arg0_m639c6914d3a87af8
                  )
               )
            );
         }

         local4_3_md13e90d799552d9d = local4_3_md13e90d799552d9d.set("body_armor_item", local3_2_md13e90d799552d9d);
         return local4_3_md13e90d799552d9d.set("body_armor_drop_chance", arg0_md13e90d799552d9d.createFloat(2.0F));
      } else {
         return arg0_md13e90d799552d9d;
      }
   }

   public HorseBodyArmorItemFix(Schema arg0_mfbb40ae84f21903e, String arg1_mfbb40ae84f21903e, String arg2_mfbb40ae84f21903e, boolean arg3_mfbb40ae84f21903e) {
      super(arg0_mfbb40ae84f21903e, true, "Horse armor fix for " + arg1_mfbb40ae84f21903e, References.ENTITY, arg1_mfbb40ae84f21903e);
      this.previousBodyArmorTag = arg2_mfbb40ae84f21903e;
      this.clearArmorItems = arg3_mfbb40ae84f21903e;
   }
}
