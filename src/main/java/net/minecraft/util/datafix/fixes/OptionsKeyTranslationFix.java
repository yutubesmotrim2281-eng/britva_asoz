package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.util.Pair;
import java.util.stream.Collectors;

public class OptionsKeyTranslationFix extends DataFix {
   @Override
   public TypeRewriteRule makeRule() {
      return this.fixTypeEverywhereTyped(
         "OptionsKeyTranslationFix",
         this.getInputSchema().getType(References.OPTIONS),
         arg0_m03211d70f2d83ef4 -> arg0_m03211d70f2d83ef4.update(
            DSL.remainderFinder(),
            arg0_m8d8f6e016e3ef81d -> arg0_m8d8f6e016e3ef81d.getMapValues()
               .<com.mojang.serialization.Dynamic<?>>map(
                  arg1_mfeab778ba16a027e -> arg0_m8d8f6e016e3ef81d.createMap(
                     arg1_mfeab778ba16a027e.entrySet()
                        .stream()
                        .map(
                           arg1_m033346caca33e7bf -> {
                              if (arg1_m033346caca33e7bf.getKey().asString("").startsWith("key_")) {
                                 String local2_1_m033346caca33e7bf = arg1_m033346caca33e7bf.getValue().asString("");
                                 if (!local2_1_m033346caca33e7bf.startsWith("key.mouse") && !local2_1_m033346caca33e7bf.startsWith("scancode.")) {
                                    return Pair.of(
                                       arg1_m033346caca33e7bf.getKey(),
                                       arg0_m8d8f6e016e3ef81d.createString("key.keyboard." + local2_1_m033346caca33e7bf.substring("key.".length()))
                                    );
                                 }
                              }

                              return Pair.of(arg1_m033346caca33e7bf.getKey(), arg1_m033346caca33e7bf.getValue());
                           }
                        )
                        .collect(Collectors.toMap(Pair::getFirst, Pair::getSecond))
                  )
               )
               .result()
               .orElse(arg0_m8d8f6e016e3ef81d)
         )
      );
   }

   public OptionsKeyTranslationFix(Schema arg0_mbe2f9a526c98fa0f, boolean arg1_mbe2f9a526c98fa0f) {
      super(arg0_mbe2f9a526c98fa0f, arg1_mbe2f9a526c98fa0f);
   }
}
