package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import net.minecraft.util.datafix.fixes.NamedEntityFix;
import net.minecraft.util.datafix.fixes.References;

public class ColorlessShulkerEntityFix extends NamedEntityFix {
   @Override
   protected Typed<?> fix(Typed<?> arg0_m376e5d0b5a97ae1b) {
      return arg0_m376e5d0b5a97ae1b.update(
         DSL.remainderFinder(),
         arg0_md4cdd6ceb4def13f -> arg0_md4cdd6ceb4def13f.get("Color").asInt(0) == 10
            ? arg0_md4cdd6ceb4def13f.set("Color", arg0_md4cdd6ceb4def13f.createByte((byte)16))
            : arg0_md4cdd6ceb4def13f
      );
   }

   public ColorlessShulkerEntityFix(Schema arg0_mca13d28f1245e74b, boolean arg1_mca13d28f1245e74b) {
      super(arg0_mca13d28f1245e74b, arg1_mca13d28f1245e74b, "Colorless shulker entity fix", References.ENTITY, "minecraft:shulker");
   }
}
