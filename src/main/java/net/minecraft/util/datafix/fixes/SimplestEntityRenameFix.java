package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.types.templates.TaggedChoice.TaggedChoiceType;
import com.mojang.datafixers.util.Pair;
import java.util.Locale;
import java.util.Objects;
import net.minecraft.util.datafix.schemas.NamespacedSchema;

public abstract class SimplestEntityRenameFix extends DataFix {
   private final String name;

   @Override
   public TypeRewriteRule makeRule() {
      TaggedChoiceType<String> local1_1_mae6bb1030c524d72 = (TaggedChoiceType<String>)this.getInputSchema().findChoiceType(References.ENTITY);
      TaggedChoiceType<String> local2_2_mae6bb1030c524d72 = (TaggedChoiceType<String>)this.getOutputSchema().findChoiceType(References.ENTITY);
      Type<Pair<String, String>> local3_3_mae6bb1030c524d72 = DSL.named(References.ENTITY_NAME.typeName(), NamespacedSchema.namespacedString());
      if (!Objects.equals(this.getOutputSchema().getType(References.ENTITY_NAME), local3_3_mae6bb1030c524d72)) {
         throw new IllegalStateException("Entity name type is not what was expected.");
      } else {
         return TypeRewriteRule.seq(
            this.fixTypeEverywhere(
               this.name,
               local1_1_mae6bb1030c524d72,
               local2_2_mae6bb1030c524d72,
               arg2_m5544519bc094e684 -> arg2_mf5b89e675dd8e130 -> arg2_mf5b89e675dd8e130.mapFirst(
                  arg2_m43b230dcc692cfae -> {
                     String local4_1_m43b230dcc692cfae = this.rename(arg2_m43b230dcc692cfae);
                     Type<?> local5_2_m43b230dcc692cfae = local1_1_mae6bb1030c524d72.types().get(arg2_m43b230dcc692cfae);
                     Type<?> local6_3_m43b230dcc692cfae = local2_2_mae6bb1030c524d72.types().get(local4_1_m43b230dcc692cfae);
                     if (!local6_3_m43b230dcc692cfae.equals(local5_2_m43b230dcc692cfae, true, true)) {
                        throw new IllegalStateException(
                           String.format(Locale.ROOT, "Dynamic type check failed: %s not equal to %s", local6_3_m43b230dcc692cfae, local5_2_m43b230dcc692cfae)
                        );
                     } else {
                        return local4_1_m43b230dcc692cfae;
                     }
                  }
               )
            ),
            this.fixTypeEverywhere(
               this.name + " for entity name",
               local3_3_mae6bb1030c524d72,
               arg0_m860d1c88971a56f4 -> arg0_m37606872075dfe23 -> arg0_m37606872075dfe23.mapSecond(this::rename)
            )
         );
      }
   }

   public SimplestEntityRenameFix(String arg0_m20a38c080b3baa9f, Schema arg1_m20a38c080b3baa9f, boolean arg2_m20a38c080b3baa9f) {
      super(arg1_m20a38c080b3baa9f, arg2_m20a38c080b3baa9f);
      this.name = arg0_m20a38c080b3baa9f;
   }

   protected abstract String rename(String var1);
}
