package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;

public class BlockEntityKeepPacked extends NamedEntityFix {
   public BlockEntityKeepPacked(Schema arg0_m98ea94aa6ec9845f, boolean arg1_m98ea94aa6ec9845f) {
      super(arg0_m98ea94aa6ec9845f, arg1_m98ea94aa6ec9845f, "BlockEntityKeepPacked", References.BLOCK_ENTITY, "DUMMY");
   }

   private static Dynamic<?> fixTag(Dynamic<?> arg0_m98a9ddc891c2a844) {
      return arg0_m98a9ddc891c2a844.set("keepPacked", arg0_m98a9ddc891c2a844.createBoolean(true));
   }

   @Override
   protected Typed<?> fix(Typed<?> arg0_m93b2a0eedf93ea3f) {
      return arg0_m93b2a0eedf93ea3f.update(DSL.remainderFinder(), BlockEntityKeepPacked::fixTag);
   }
}
