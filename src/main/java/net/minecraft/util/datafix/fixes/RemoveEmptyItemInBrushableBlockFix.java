package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import java.util.Optional;
import net.minecraft.util.datafix.schemas.NamespacedSchema;

public class RemoveEmptyItemInBrushableBlockFix extends NamedEntityWriteReadFix {
   @Override
   protected <T> Dynamic<T> fix(Dynamic<T> arg0_m138cb3f902f03390) {
      Optional<Dynamic<T>> local2_1_m138cb3f902f03390 = arg0_m138cb3f902f03390.get("item").result();
      return local2_1_m138cb3f902f03390.isPresent() && isEmptyStack(local2_1_m138cb3f902f03390.get())
         ? arg0_m138cb3f902f03390.remove("item")
         : arg0_m138cb3f902f03390;
   }

   private static boolean isEmptyStack(Dynamic<?> arg0_ma492ae2e855a4753) {
      String local1_1_ma492ae2e855a4753 = NamespacedSchema.ensureNamespaced(arg0_ma492ae2e855a4753.get("id").asString("minecraft:air"));
      int local2_2_ma492ae2e855a4753 = arg0_ma492ae2e855a4753.get("count").asInt(0);
      return local1_1_ma492ae2e855a4753.equals("minecraft:air") || local2_2_ma492ae2e855a4753 == 0;
   }

   public RemoveEmptyItemInBrushableBlockFix(Schema arg0_m513b09355b7d6a28) {
      super(arg0_m513b09355b7d6a28, false, "RemoveEmptyItemInSuspiciousBlockFix", References.BLOCK_ENTITY, "minecraft:brushable_block");
   }
}
