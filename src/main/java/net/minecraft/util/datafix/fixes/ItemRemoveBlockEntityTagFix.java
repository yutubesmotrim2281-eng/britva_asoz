package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Dynamic;
import java.util.Optional;
import java.util.Set;
import net.minecraft.util.datafix.schemas.NamespacedSchema;

public class ItemRemoveBlockEntityTagFix extends DataFix {
   private final Set<String> items;

   @Override
   public TypeRewriteRule makeRule() {
      Type<?> local1_1_m89151beec711045e = this.getInputSchema().getType(References.ITEM_STACK);
      OpticFinder<Pair<String, String>> local2_2_m89151beec711045e = DSL.fieldFinder(
         "id", DSL.named(References.ITEM_NAME.typeName(), NamespacedSchema.namespacedString())
      );
      OpticFinder<?> local3_3_m89151beec711045e = local1_1_m89151beec711045e.findField("tag");
      OpticFinder<?> local4_4_m89151beec711045e = local3_3_m89151beec711045e.type().findField("BlockEntityTag");
      return this.fixTypeEverywhereTyped(
         "ItemRemoveBlockEntityTagFix",
         local1_1_m89151beec711045e,
         arg3_m1499691f32de4fb3 -> {
            Optional<Pair<String, String>> local5_1_m1499691f32de4fb3 = arg3_m1499691f32de4fb3.getOptional(local2_2_m89151beec711045e);
            if (local5_1_m1499691f32de4fb3.isPresent() && this.items.contains(local5_1_m1499691f32de4fb3.get().getSecond())) {
               Optional<? extends Typed<?>> local6_2_m1499691f32de4fb3 = arg3_m1499691f32de4fb3.getOptionalTyped(local3_3_m89151beec711045e);
               if (local6_2_m1499691f32de4fb3.isPresent()) {
                  Typed<?> local7_3_m1499691f32de4fb3 = (Typed<?>)local6_2_m1499691f32de4fb3.get();
                  Optional<? extends Typed<?>> local8_4_m1499691f32de4fb3 = local7_3_m1499691f32de4fb3.getOptionalTyped(local4_4_m89151beec711045e);
                  if (local8_4_m1499691f32de4fb3.isPresent()) {
                     Optional<? extends Dynamic<?>> local9_5_m1499691f32de4fb3 = local7_3_m1499691f32de4fb3.write().result();
                     Dynamic<?> local10_8_m1499691f32de4fb3 = (Dynamic<?>)(local9_5_m1499691f32de4fb3.isPresent()
                        ? local9_5_m1499691f32de4fb3.get()
                        : local7_3_m1499691f32de4fb3.get(DSL.remainderFinder()));
                     Dynamic<?> local11_9_m1499691f32de4fb3 = local10_8_m1499691f32de4fb3.remove("BlockEntityTag");
                     Optional<? extends Pair<? extends Typed<?>, ?>> local12_10_m1499691f32de4fb3 = local3_3_m89151beec711045e.type()
                        .readTyped(local11_9_m1499691f32de4fb3)
                        .result();
                     if (local12_10_m1499691f32de4fb3.isEmpty()) {
                        return arg3_m1499691f32de4fb3;
                     }

                     return arg3_m1499691f32de4fb3.set(local3_3_m89151beec711045e, (Typed<?>)local12_10_m1499691f32de4fb3.get().getFirst());
                  }
               }
            }

            return arg3_m1499691f32de4fb3;
         }
      );
   }

   public ItemRemoveBlockEntityTagFix(Schema arg0_m431d700fbbcec47e, boolean arg1_m431d700fbbcec47e, Set<String> arg2_m431d700fbbcec47e) {
      super(arg0_m431d700fbbcec47e, arg1_m431d700fbbcec47e);
      this.items = arg2_m431d700fbbcec47e;
   }
}
