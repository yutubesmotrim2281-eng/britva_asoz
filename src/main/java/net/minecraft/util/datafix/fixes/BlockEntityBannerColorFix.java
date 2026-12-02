package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;

public class BlockEntityBannerColorFix extends NamedEntityFix {
   public Dynamic<?> fixTag(Dynamic<?> arg0_m33b66acd4334fc8a) {
      arg0_m33b66acd4334fc8a = arg0_m33b66acd4334fc8a.update(
         "Base", arg0_mffbc8054ddfe5548 -> arg0_mffbc8054ddfe5548.createInt(15 - arg0_mffbc8054ddfe5548.asInt(0))
      );
      return arg0_m33b66acd4334fc8a.update(
         "Patterns",
         arg0_m82784461496a7c8c -> DataFixUtils.orElse(
            arg0_m82784461496a7c8c.asStreamOpt()
               .map(
                  arg0_m78d23f0d321b7d8b -> arg0_m78d23f0d321b7d8b.map(
                     arg0_m8b3d7066b0c2e38c -> arg0_m8b3d7066b0c2e38c.update(
                        "Color", arg0_mc094a75471568062 -> arg0_mc094a75471568062.createInt(15 - arg0_mc094a75471568062.asInt(0))
                     )
                  )
               )
               .map(arg0_m82784461496a7c8c::createList)
               .result(),
            arg0_m82784461496a7c8c
         )
      );
   }

   @Override
   protected Typed<?> fix(Typed<?> arg0_mc4cca2a9a057bdb6) {
      return arg0_mc4cca2a9a057bdb6.update(DSL.remainderFinder(), this::fixTag);
   }

   public BlockEntityBannerColorFix(Schema arg0_mb1c1bb30cdb590ed, boolean arg1_mb1c1bb30cdb590ed) {
      super(arg0_mb1c1bb30cdb590ed, arg1_mb1c1bb30cdb590ed, "BlockEntityBannerColorFix", References.BLOCK_ENTITY, "minecraft:banner");
   }
}
