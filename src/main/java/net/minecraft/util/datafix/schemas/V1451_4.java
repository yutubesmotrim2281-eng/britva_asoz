package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.fixes.References;

public class V1451_4 extends NamespacedSchema {
   @Override
   public void registerTypes(
      Schema arg0_mb4cd9951f5cddda1, Map<String, Supplier<TypeTemplate>> arg1_mb4cd9951f5cddda1, Map<String, Supplier<TypeTemplate>> arg2_mb4cd9951f5cddda1
   ) {
      super.registerTypes(arg0_mb4cd9951f5cddda1, arg1_mb4cd9951f5cddda1, arg2_mb4cd9951f5cddda1);
      arg0_mb4cd9951f5cddda1.registerType(false, References.BLOCK_NAME, () -> DSL.constType(namespacedString()));
   }

   public V1451_4(int arg0_m2d5b52f66489ef9e, Schema arg1_m2d5b52f66489ef9e) {
      super(arg0_m2d5b52f66489ef9e, arg1_m2d5b52f66489ef9e);
   }
}
