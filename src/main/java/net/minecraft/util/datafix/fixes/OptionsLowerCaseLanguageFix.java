package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import java.util.Locale;
import java.util.Optional;

public class OptionsLowerCaseLanguageFix extends DataFix {
   public OptionsLowerCaseLanguageFix(Schema arg0_me980bcbecb7b04f0, boolean arg1_me980bcbecb7b04f0) {
      super(arg0_me980bcbecb7b04f0, arg1_me980bcbecb7b04f0);
   }

   @Override
   public TypeRewriteRule makeRule() {
      return this.fixTypeEverywhereTyped(
         "OptionsLowerCaseLanguageFix",
         this.getInputSchema().getType(References.OPTIONS),
         arg0_m488f601c8bdbf3ff -> arg0_m488f601c8bdbf3ff.update(
            DSL.remainderFinder(),
            arg0_mfcaee4ad137b8953 -> {
               Optional<String> local1_1_mfcaee4ad137b8953 = arg0_mfcaee4ad137b8953.get("lang").asString().result();
               return local1_1_mfcaee4ad137b8953.isPresent()
                  ? arg0_mfcaee4ad137b8953.set("lang", arg0_mfcaee4ad137b8953.createString(local1_1_mfcaee4ad137b8953.get().toLowerCase(Locale.ROOT)))
                  : arg0_mfcaee4ad137b8953;
            }
         )
      );
   }
}
