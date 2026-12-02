package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import net.minecraft.util.datafix.fixes.NamedEntityFix;
import net.minecraft.util.datafix.fixes.References;

public class EntityShulkerColorFix extends NamedEntityFix {
   @Override
   protected Typed<?> fix(Typed<?> arg0_md66208dcbf4ea513) {
      return arg0_md66208dcbf4ea513.update(DSL.remainderFinder(), this::fixTag);
   }

   public EntityShulkerColorFix(Schema arg0_m40580c0003e701b3, boolean arg1_m40580c0003e701b3) {
      super(arg0_m40580c0003e701b3, arg1_m40580c0003e701b3, "EntityShulkerColorFix", References.ENTITY, "minecraft:shulker");
   }

   public Dynamic<?> fixTag(Dynamic<?> arg0_m8976bba3ada28302) {
      return arg0_m8976bba3ada28302.get("Color").map(Dynamic::asNumber).result().isEmpty()
         ? arg0_m8976bba3ada28302.set("Color", arg0_m8976bba3ada28302.createByte((byte)10))
         : arg0_m8976bba3ada28302;
   }
}
