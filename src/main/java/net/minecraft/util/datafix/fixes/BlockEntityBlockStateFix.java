package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.serialization.Dynamic;

public class BlockEntityBlockStateFix extends NamedEntityFix {
   @Override
   protected Typed<?> fix(Typed<?> arg0_m6d9a35592535dc01) {
      Type<?> local2_1_m6d9a35592535dc01 = this.getOutputSchema().getChoiceType(References.BLOCK_ENTITY, "minecraft:piston");
      Type<?> local3_2_m6d9a35592535dc01 = local2_1_m6d9a35592535dc01.findFieldType("blockState");
      OpticFinder<?> local4_3_m6d9a35592535dc01 = DSL.fieldFinder("blockState", local3_2_m6d9a35592535dc01);
      Dynamic<?> local5_4_m6d9a35592535dc01 = arg0_m6d9a35592535dc01.get(DSL.remainderFinder());
      int local6_5_m6d9a35592535dc01 = local5_4_m6d9a35592535dc01.get("blockId").asInt(0);
      local5_4_m6d9a35592535dc01 = local5_4_m6d9a35592535dc01.remove("blockId");
      int local7_6_m6d9a35592535dc01 = local5_4_m6d9a35592535dc01.get("blockData").asInt(0) & 15;
      local5_4_m6d9a35592535dc01 = local5_4_m6d9a35592535dc01.remove("blockData");
      Dynamic<?> local8_7_m6d9a35592535dc01 = BlockStateData.getTag(local6_5_m6d9a35592535dc01 << 4 | local7_6_m6d9a35592535dc01);
      Typed<?> local9_8_m6d9a35592535dc01 = local2_1_m6d9a35592535dc01.pointTyped(arg0_m6d9a35592535dc01.getOps())
         .orElseThrow(() -> new IllegalStateException("Could not create new piston block entity."));
      return local9_8_m6d9a35592535dc01.set(DSL.remainderFinder(), local5_4_m6d9a35592535dc01)
         .set(
            local4_3_m6d9a35592535dc01,
            local3_2_m6d9a35592535dc01.readTyped(local8_7_m6d9a35592535dc01)
               .result()
               .orElseThrow(() -> new IllegalStateException("Could not parse newly created block state tag."))
               .getFirst()
         );
   }

   public BlockEntityBlockStateFix(Schema arg0_ma875bbd9f73291fd, boolean arg1_ma875bbd9f73291fd) {
      super(arg0_ma875bbd9f73291fd, arg1_ma875bbd9f73291fd, "BlockEntityBlockStateFix", References.BLOCK_ENTITY, "minecraft:piston");
   }
}
