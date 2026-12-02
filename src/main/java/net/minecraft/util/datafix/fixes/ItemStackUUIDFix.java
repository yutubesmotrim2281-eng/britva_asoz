package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Dynamic;
import net.minecraft.util.datafix.schemas.NamespacedSchema;

public class ItemStackUUIDFix extends AbstractUUIDFix {
   private Dynamic<?> updateSkullOwner(Dynamic<?> var1) {
      return var1.update("SkullOwner", var0 -> replaceUUIDString(var0, "Id", "Id").orElse(var0));
   }

   public ItemStackUUIDFix(Schema var1) {
      super(var1, References.ITEM_STACK);
   }

   private Dynamic<?> updateAttributeModifiers(Dynamic<?> var1) {
      return var1.update(
         "AttributeModifiers",
         var1x -> var1.createList(var1x.asStream().map(var0x -> replaceUUIDLeastMost((Dynamic<?>)var0x, "UUID", "UUID").orElse((Dynamic<?>)var0x)))
      );
   }

   @Override
   public TypeRewriteRule makeRule() {
      com.mojang.datafixers.OpticFinder<com.mojang.datafixers.util.Pair<java.lang.String,java.lang.String>> var1 = DSL.fieldFinder("id", DSL.named(References.ITEM_NAME.typeName(), NamespacedSchema.namespacedString()));
      return this.fixTypeEverywhereTyped("ItemStackUUIDFix", this.getInputSchema().getType(this.typeReference), var2 -> {
         OpticFinder var3 = var2.getType().findField("tag");
         return var2.updateTyped(var3, var3x -> var3x.update(DSL.remainderFinder(), var3xx -> {
            var3xx = this.updateAttributeModifiers(var3xx);
            if (var2.<Pair<String, String>>getOptional(var1).map(var0 -> "minecraft:player_head".equals(var0.getSecond())).orElse(false)) {
               var3xx = this.updateSkullOwner(var3xx);
            }

            return var3xx;
         }));
      });
   }
}
