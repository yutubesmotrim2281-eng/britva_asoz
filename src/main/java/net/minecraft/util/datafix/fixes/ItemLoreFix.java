package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.serialization.Dynamic;
import java.util.stream.Stream;
import net.minecraft.util.datafix.ComponentDataFixUtils;

public class ItemLoreFix extends DataFix {
   private static <T> Stream<Dynamic<T>> fixLoreList(Stream<Dynamic<T>> arg0_mcfab9f486162d2cf) {
      return arg0_mcfab9f486162d2cf.map(ComponentDataFixUtils::wrapLiteralStringAsComponent);
   }

   @Override
   protected TypeRewriteRule makeRule() {
      Type<?> local1_1_m92981b5e87a75d23 = this.getInputSchema().getType(References.ITEM_STACK);
      OpticFinder<?> local2_2_m92981b5e87a75d23 = local1_1_m92981b5e87a75d23.findField("tag");
      return this.fixTypeEverywhereTyped(
         "Item Lore componentize",
         local1_1_m92981b5e87a75d23,
         arg1_m89703974c46e961c -> arg1_m89703974c46e961c.updateTyped(
            local2_2_m92981b5e87a75d23,
            arg0_m2ef0feae0519790d -> arg0_m2ef0feae0519790d.update(
               DSL.remainderFinder(),
               arg0_m0823cf3d6330d697 -> arg0_m0823cf3d6330d697.update(
                  "display",
                  arg0_m171deb0d2a92c335 -> arg0_m171deb0d2a92c335.update(
                     "Lore",
                     arg0_m7b8978a4ba4bb85d -> DataFixUtils.orElse(
                        arg0_m7b8978a4ba4bb85d.asStreamOpt().map(ItemLoreFix::fixLoreList).map(arg0_m7b8978a4ba4bb85d::createList).result(),
                        arg0_m7b8978a4ba4bb85d
                     )
                  )
               )
            )
         )
      );
   }

   public ItemLoreFix(Schema arg0_m5da221aa554cff00, boolean arg1_m5da221aa554cff00) {
      super(arg0_m5da221aa554cff00, arg1_m5da221aa554cff00);
   }
}
