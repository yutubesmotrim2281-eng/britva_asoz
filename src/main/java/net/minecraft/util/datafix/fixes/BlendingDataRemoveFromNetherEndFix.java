package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.OptionalDynamic;

public class BlendingDataRemoveFromNetherEndFix extends DataFix {
   private static Dynamic<?> updateChunkTag(Dynamic<?> arg0_m58fcff88f957f352, OptionalDynamic<?> arg1_m58fcff88f957f352) {
      boolean local2_1_m58fcff88f957f352 = "minecraft:overworld".equals(arg1_m58fcff88f957f352.get("dimension").asString().result().orElse(""));
      return local2_1_m58fcff88f957f352 ? arg0_m58fcff88f957f352 : arg0_m58fcff88f957f352.remove("blending_data");
   }

   @Override
   protected TypeRewriteRule makeRule() {
      Type<?> local1_1_m443a245e4ad2878e = this.getOutputSchema().getType(References.CHUNK);
      return this.fixTypeEverywhereTyped(
         "BlendingDataRemoveFromNetherEndFix",
         local1_1_m443a245e4ad2878e,
         arg0_m2ae175dddd725db8 -> arg0_m2ae175dddd725db8.update(
            DSL.remainderFinder(), arg0_m2c2970c49d1564e2 -> updateChunkTag(arg0_m2c2970c49d1564e2, arg0_m2c2970c49d1564e2.get("__context"))
         )
      );
   }

   public BlendingDataRemoveFromNetherEndFix(Schema arg0_m1f2ca243f4cfe96b) {
      super(arg0_m1f2ca243f4cfe96b, false);
   }
}
