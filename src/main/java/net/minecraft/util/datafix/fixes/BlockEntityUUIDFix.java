package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;

public class BlockEntityUUIDFix extends AbstractUUIDFix {
   private Dynamic<?> updateSkull(Dynamic<?> var1) {
      return var1.get("Owner")
         .get()
         .map(var0 -> replaceUUIDString((Dynamic<?>)var0, "Id", "Id").orElse((Dynamic<?>)var0))
         .<Dynamic<?>>map(var1x -> var1.remove("Owner").set("SkullOwner", (Dynamic<?>)var1x))
         .result()
         .orElse(var1);
   }

   @Override
   protected TypeRewriteRule makeRule() {
      return this.fixTypeEverywhereTyped("BlockEntityUUIDFix", this.getInputSchema().getType(this.typeReference), var1 -> {
         var1 = this.updateNamedChoice(var1, "minecraft:conduit", this::updateConduit);
         return this.updateNamedChoice(var1, "minecraft:skull", this::updateSkull);
      });
   }

   public BlockEntityUUIDFix(Schema var1) {
      super(var1, References.BLOCK_ENTITY);
   }

   private Dynamic<?> updateConduit(Dynamic<?> var1) {
      return replaceUUIDMLTag(var1, "target_uuid", "Target").orElse(var1);
   }
}
