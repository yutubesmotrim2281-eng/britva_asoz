package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.serialization.Dynamic;
import java.util.Optional;
import net.minecraft.util.datafix.ComponentDataFixUtils;

public class ItemCustomNameToComponentFix extends DataFix {
   private Dynamic<?> fixTag(Dynamic<?> arg0_m10db8b2d41471920) {
      Optional<? extends Dynamic<?>> local2_1_m10db8b2d41471920 = arg0_m10db8b2d41471920.get("display").result();
      if (local2_1_m10db8b2d41471920.isPresent()) {
         Dynamic<?> local3_2_m10db8b2d41471920 = (Dynamic<?>)local2_1_m10db8b2d41471920.get();
         Optional<String> local4_3_m10db8b2d41471920 = local3_2_m10db8b2d41471920.get("Name").asString().result();
         if (local4_3_m10db8b2d41471920.isPresent()) {
            local3_2_m10db8b2d41471920 = local3_2_m10db8b2d41471920.set(
               "Name", ComponentDataFixUtils.createPlainTextComponent(local3_2_m10db8b2d41471920.getOps(), local4_3_m10db8b2d41471920.get())
            );
         }

         return arg0_m10db8b2d41471920.set("display", local3_2_m10db8b2d41471920);
      } else {
         return arg0_m10db8b2d41471920;
      }
   }

   @Override
   public TypeRewriteRule makeRule() {
      Type<?> local1_1_m913954dcfa29b8cf = this.getInputSchema().getType(References.ITEM_STACK);
      OpticFinder<?> local2_2_m913954dcfa29b8cf = local1_1_m913954dcfa29b8cf.findField("tag");
      return this.fixTypeEverywhereTyped(
         "ItemCustomNameToComponentFix",
         local1_1_m913954dcfa29b8cf,
         arg1_me404c05ebd111970 -> arg1_me404c05ebd111970.updateTyped(
            local2_2_m913954dcfa29b8cf, arg0_m6bf45f13f96b38c5 -> arg0_m6bf45f13f96b38c5.update(DSL.remainderFinder(), this::fixTag)
         )
      );
   }

   public ItemCustomNameToComponentFix(Schema arg0_m53974977aa26b7fb, boolean arg1_m53974977aa26b7fb) {
      super(arg0_m53974977aa26b7fb, arg1_m53974977aa26b7fb);
   }
}
