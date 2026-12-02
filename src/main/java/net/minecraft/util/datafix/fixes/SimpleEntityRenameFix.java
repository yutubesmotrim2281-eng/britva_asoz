package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Dynamic;

public abstract class SimpleEntityRenameFix extends EntityRenameFix {
   @Override
   protected Pair<String, Typed<?>> fix(String arg0_m05b4b9a17ed4b5cb, Typed<?> arg1_m05b4b9a17ed4b5cb) {
      Pair<String, Dynamic<?>> local3_1_m05b4b9a17ed4b5cb = this.getNewNameAndTag(
         arg0_m05b4b9a17ed4b5cb, arg1_m05b4b9a17ed4b5cb.getOrCreate(DSL.remainderFinder())
      );
      return Pair.of(local3_1_m05b4b9a17ed4b5cb.getFirst(), arg1_m05b4b9a17ed4b5cb.set(DSL.remainderFinder(), local3_1_m05b4b9a17ed4b5cb.getSecond()));
   }

   protected abstract Pair<String, Dynamic<?>> getNewNameAndTag(String var1, Dynamic<?> var2);

   public SimpleEntityRenameFix(String arg0_m6ae0e9e6084d0bc5, Schema arg1_m6ae0e9e6084d0bc5, boolean arg2_m6ae0e9e6084d0bc5) {
      super(arg0_m6ae0e9e6084d0bc5, arg1_m6ae0e9e6084d0bc5, arg2_m6ae0e9e6084d0bc5);
   }
}
