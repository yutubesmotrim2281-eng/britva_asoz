package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.types.templates.TaggedChoice.TaggedChoiceType;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.DynamicOps;
import java.util.Locale;
import java.util.function.Function;
import net.minecraft.Util;
import net.minecraft.util.datafix.ExtraDataFixUtils;

public abstract class EntityRenameFix extends DataFix {
   protected final String name;

   @Override
   public TypeRewriteRule makeRule() {
      TaggedChoiceType<String> local1_1_m703c1e79c26127a1 = (TaggedChoiceType<String>)this.getInputSchema().findChoiceType(References.ENTITY);
      TaggedChoiceType<String> local2_2_m703c1e79c26127a1 = (TaggedChoiceType<String>)this.getOutputSchema().findChoiceType(References.ENTITY);
      Function<String, Type<?>> local3_3_m703c1e79c26127a1 = Util.memoize(arg2_m3a3e34b7db3c8a46 -> {
         Type<?> local3_1_m3a3e34b7db3c8a46 = local1_1_m703c1e79c26127a1.types().get(arg2_m3a3e34b7db3c8a46);
         return ExtraDataFixUtils.patchSubType(local3_1_m3a3e34b7db3c8a46, local1_1_m703c1e79c26127a1, local2_2_m703c1e79c26127a1);
      });
      return this.fixTypeEverywhere(
         this.name,
         local1_1_m703c1e79c26127a1,
         local2_2_m703c1e79c26127a1,
         arg2_me9779db26d25ef6c -> arg3_ma149b8f1ff00f67d -> {
            String local5_1_ma149b8f1ff00f67d = arg3_ma149b8f1ff00f67d.getFirst();
            Type<?> local6_2_ma149b8f1ff00f67d = local3_3_m703c1e79c26127a1.apply(local5_1_ma149b8f1ff00f67d);
            Pair<String, Typed<?>> local7_3_ma149b8f1ff00f67d = this.fix(
               local5_1_ma149b8f1ff00f67d, this.getEntity(arg3_ma149b8f1ff00f67d.getSecond(), arg2_me9779db26d25ef6c, local6_2_ma149b8f1ff00f67d)
            );
            Type<?> local8_4_ma149b8f1ff00f67d = local2_2_m703c1e79c26127a1.types().get(local7_3_ma149b8f1ff00f67d.getFirst());
            if (!local8_4_ma149b8f1ff00f67d.equals(local7_3_ma149b8f1ff00f67d.getSecond().getType(), true, true)) {
               throw new IllegalStateException(
                  String.format(
                     Locale.ROOT, "Dynamic type check failed: %s not equal to %s", local8_4_ma149b8f1ff00f67d, local7_3_ma149b8f1ff00f67d.getSecond().getType()
                  )
               );
            } else {
               return Pair.of(local7_3_ma149b8f1ff00f67d.getFirst(), local7_3_ma149b8f1ff00f67d.getSecond().getValue());
            }
         }
      );
   }

   protected abstract Pair<String, Typed<?>> fix(String var1, Typed<?> var2);

   private <A> Typed<A> getEntity(Object arg0_m3362f6be526edbb7, DynamicOps<?> arg1_m3362f6be526edbb7, Type<A> arg2_m3362f6be526edbb7) {
      return new Typed<>(arg2_m3362f6be526edbb7, arg1_m3362f6be526edbb7, (A)arg0_m3362f6be526edbb7);
   }

   public EntityRenameFix(String arg0_m7402dc5d562097af, Schema arg1_m7402dc5d562097af, boolean arg2_m7402dc5d562097af) {
      super(arg1_m7402dc5d562097af, arg2_m7402dc5d562097af);
      this.name = arg0_m7402dc5d562097af;
   }
}
