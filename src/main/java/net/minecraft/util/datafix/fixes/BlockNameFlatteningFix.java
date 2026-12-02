package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Pair;
import java.util.Objects;
import net.minecraft.util.datafix.schemas.NamespacedSchema;

public class BlockNameFlatteningFix extends DataFix {
   public BlockNameFlatteningFix(Schema arg0_m451c88f85ad2b8cc, boolean arg1_m451c88f85ad2b8cc) {
      super(arg0_m451c88f85ad2b8cc, arg1_m451c88f85ad2b8cc);
   }

   @Override
   public TypeRewriteRule makeRule() {
      Type<?> local1_1_m5ff94dbae451312e = this.getInputSchema().getType(References.BLOCK_NAME);
      Type<?> local2_2_m5ff94dbae451312e = this.getOutputSchema().getType(References.BLOCK_NAME);
      Type<Pair<String, Either<Integer, String>>> local3_3_m5ff94dbae451312e = DSL.named(
         References.BLOCK_NAME.typeName(), DSL.or(DSL.intType(), NamespacedSchema.namespacedString())
      );
      Type<Pair<String, String>> local4_4_m5ff94dbae451312e = DSL.named(References.BLOCK_NAME.typeName(), NamespacedSchema.namespacedString());
      if (Objects.equals(local1_1_m5ff94dbae451312e, local3_3_m5ff94dbae451312e) && Objects.equals(local2_2_m5ff94dbae451312e, local4_4_m5ff94dbae451312e)) {
         return this.fixTypeEverywhere(
            "BlockNameFlatteningFix",
            local3_3_m5ff94dbae451312e,
            local4_4_m5ff94dbae451312e,
            arg0_mc230de61e2ce525f -> arg0_m7f30c4d7a739e6a9 -> arg0_m7f30c4d7a739e6a9.mapSecond(
               arg0_mb8f6ff5d2a90d2e1 -> arg0_mb8f6ff5d2a90d2e1.map(
                  BlockStateData::upgradeBlock,
                  arg0_m788b801a4b9839e7 -> BlockStateData.upgradeBlock(NamespacedSchema.ensureNamespaced(arg0_m788b801a4b9839e7))
               )
            )
         );
      } else {
         throw new IllegalStateException("Expected and actual types don't match.");
      }
   }
}
