package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.serialization.Dynamic;

public class BlockEntityJukeboxFix extends NamedEntityFix {
   @Override
   protected Typed<?> fix(Typed<?> arg0_mc01674c358a66b92) {
      Type<?> local2_1_mc01674c358a66b92 = this.getInputSchema().getChoiceType(References.BLOCK_ENTITY, "minecraft:jukebox");
      Type<?> local3_2_mc01674c358a66b92 = local2_1_mc01674c358a66b92.findFieldType("RecordItem");
      OpticFinder<?> local4_3_mc01674c358a66b92 = DSL.fieldFinder("RecordItem", local3_2_mc01674c358a66b92);
      Dynamic<?> local5_4_mc01674c358a66b92 = arg0_mc01674c358a66b92.get(DSL.remainderFinder());
      int local6_5_mc01674c358a66b92 = local5_4_mc01674c358a66b92.get("Record").asInt(0);
      if (local6_5_mc01674c358a66b92 > 0) {
         local5_4_mc01674c358a66b92.remove("Record");
         String local7_6_mc01674c358a66b92 = ItemStackTheFlatteningFix.updateItem(ItemIdFix.getItem(local6_5_mc01674c358a66b92), 0);
         if (local7_6_mc01674c358a66b92 != null) {
            Dynamic<?> local8_7_mc01674c358a66b92 = local5_4_mc01674c358a66b92.emptyMap();
            local8_7_mc01674c358a66b92 = local8_7_mc01674c358a66b92.set("id", local8_7_mc01674c358a66b92.createString(local7_6_mc01674c358a66b92));
            local8_7_mc01674c358a66b92 = local8_7_mc01674c358a66b92.set("Count", local8_7_mc01674c358a66b92.createByte((byte)1));
            return arg0_mc01674c358a66b92.set(
                  local4_3_mc01674c358a66b92,
                  local3_2_mc01674c358a66b92.readTyped(local8_7_mc01674c358a66b92)
                     .result()
                     .orElseThrow(() -> new IllegalStateException("Could not create record item stack."))
                     .getFirst()
               )
               .set(DSL.remainderFinder(), local5_4_mc01674c358a66b92);
         }
      }

      return arg0_mc01674c358a66b92;
   }

   public BlockEntityJukeboxFix(Schema arg0_m4765aec850547abd, boolean arg1_m4765aec850547abd) {
      super(arg0_m4765aec850547abd, arg1_m4765aec850547abd, "BlockEntityJukeboxFix", References.BLOCK_ENTITY, "minecraft:jukebox");
   }
}
