package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import net.minecraft.util.datafix.ComponentDataFixUtils;

public class BlockEntitySignTextStrictJsonFix extends NamedEntityFix {
   private Dynamic<?> updateLine(Dynamic<?> arg0_m0e8bec8532da9f23, String arg1_m0e8bec8532da9f23) {
      return arg0_m0e8bec8532da9f23.update(arg1_m0e8bec8532da9f23, ComponentDataFixUtils::rewriteFromLenient);
   }

   @Override
   protected Typed<?> fix(Typed<?> arg0_m436e862b3fb9a5a6) {
      return arg0_m436e862b3fb9a5a6.update(DSL.remainderFinder(), arg0_m5cc31f00f47c42b3 -> {
         arg0_m5cc31f00f47c42b3 = this.updateLine(arg0_m5cc31f00f47c42b3, "Text1");
         arg0_m5cc31f00f47c42b3 = this.updateLine(arg0_m5cc31f00f47c42b3, "Text2");
         arg0_m5cc31f00f47c42b3 = this.updateLine(arg0_m5cc31f00f47c42b3, "Text3");
         return this.updateLine(arg0_m5cc31f00f47c42b3, "Text4");
      });
   }

   public BlockEntitySignTextStrictJsonFix(Schema arg0_m1eb9aec4fc64ae0c, boolean arg1_m1eb9aec4fc64ae0c) {
      super(arg0_m1eb9aec4fc64ae0c, arg1_m1eb9aec4fc64ae0c, "BlockEntitySignTextStrictJsonFix", References.BLOCK_ENTITY, "Sign");
   }
}
