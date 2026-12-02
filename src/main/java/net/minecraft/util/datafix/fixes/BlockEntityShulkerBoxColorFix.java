package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import net.minecraft.util.datafix.fixes.NamedEntityFix;
import net.minecraft.util.datafix.fixes.References;

public class BlockEntityShulkerBoxColorFix extends NamedEntityFix {
   public BlockEntityShulkerBoxColorFix(Schema arg0_m1afbd84e9cc3d7e5, boolean arg1_m1afbd84e9cc3d7e5) {
      super(arg0_m1afbd84e9cc3d7e5, arg1_m1afbd84e9cc3d7e5, "BlockEntityShulkerBoxColorFix", References.BLOCK_ENTITY, "minecraft:shulker_box");
   }

   @Override
   protected Typed<?> fix(Typed<?> arg0_mf6aa6ba24613ae16) {
      return arg0_mf6aa6ba24613ae16.update(DSL.remainderFinder(), arg0_ma4eb6ea8e252cfc8 -> arg0_ma4eb6ea8e252cfc8.remove("Color"));
   }
}
