package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import java.util.Objects;
import java.util.Optional;
import net.minecraft.util.datafix.schemas.NamespacedSchema;

public class BlockEntityCustomNameToComponentFix extends DataFix {
   @Override
   public TypeRewriteRule makeRule() {
      OpticFinder<String> local1_1_me033728aa2139d7f = DSL.fieldFinder("id", NamespacedSchema.namespacedString());
      return this.fixTypeEverywhereTyped(
         "BlockEntityCustomNameToComponentFix",
         this.getInputSchema().getType(References.BLOCK_ENTITY),
         arg1_m91c6bb9fc6eb24df -> arg1_m91c6bb9fc6eb24df.update(
            DSL.remainderFinder(),
            arg2_me9b0b3976fcc72ad -> {
               Optional<String> local3_1_me9b0b3976fcc72ad = arg1_m91c6bb9fc6eb24df.getOptional(local1_1_me033728aa2139d7f);
               return local3_1_me9b0b3976fcc72ad.isPresent() && Objects.equals(local3_1_me9b0b3976fcc72ad.get(), "minecraft:command_block")
                  ? arg2_me9b0b3976fcc72ad
                  : EntityCustomNameToComponentFix.fixTagCustomName(arg2_me9b0b3976fcc72ad);
            }
         )
      );
   }

   public BlockEntityCustomNameToComponentFix(Schema arg0_me259f99715f9604e, boolean arg1_me259f99715f9604e) {
      super(arg0_me259f99715f9604e, arg1_me259f99715f9604e);
   }
}
