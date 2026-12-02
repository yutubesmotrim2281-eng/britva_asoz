package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.fixes.References;

public class V3683 extends NamespacedSchema {
   @Override
   public Map<String, Supplier<TypeTemplate>> registerEntities(Schema arg0_md812e84bc47e9f12) {
      Map<String, Supplier<TypeTemplate>> local2_1_md812e84bc47e9f12 = super.registerEntities(arg0_md812e84bc47e9f12);
      arg0_md812e84bc47e9f12.register(
         local2_1_md812e84bc47e9f12, "minecraft:tnt", () -> DSL.optionalFields("block_state", References.BLOCK_STATE.in(arg0_md812e84bc47e9f12))
      );
      return local2_1_md812e84bc47e9f12;
   }

   public V3683(int arg0_md1f44a8b31ffc086, Schema arg1_md1f44a8b31ffc086) {
      super(arg0_md1f44a8b31ffc086, arg1_md1f44a8b31ffc086);
   }
}
