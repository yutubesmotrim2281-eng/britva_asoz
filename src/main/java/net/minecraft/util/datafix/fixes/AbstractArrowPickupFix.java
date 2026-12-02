package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.serialization.Dynamic;
import java.util.function.Function;

public class AbstractArrowPickupFix extends DataFix {
   private static Dynamic<?> updatePickup(Dynamic<?> arg0_m977efa55475eb1e1) {
      if (arg0_m977efa55475eb1e1.get("pickup").result().isPresent()) {
         return arg0_m977efa55475eb1e1;
      }

      boolean local1_2_m977efa55475eb1e1 = arg0_m977efa55475eb1e1.get("player").asBoolean(true);
      return arg0_m977efa55475eb1e1.set("pickup", arg0_m977efa55475eb1e1.createByte((byte)(local1_2_m977efa55475eb1e1 ? 1 : 0))).remove("player");
   }

   public AbstractArrowPickupFix(Schema arg0_m4f26e7713308860d) {
      super(arg0_m4f26e7713308860d, false);
   }

   @Override
   protected TypeRewriteRule makeRule() {
      Schema local1_1_mbf0c5f35a60d3d36 = this.getInputSchema();
      return this.fixTypeEverywhereTyped("AbstractArrowPickupFix", local1_1_mbf0c5f35a60d3d36.getType(References.ENTITY), this::updateProjectiles);
   }

   private Typed<?> updateEntity(Typed<?> arg0_m8cf52716638938fb, String arg1_m8cf52716638938fb, Function<Dynamic<?>, Dynamic<?>> arg2_m8cf52716638938fb) {
      Type<?> local4_1_m8cf52716638938fb = this.getInputSchema().getChoiceType(References.ENTITY, arg1_m8cf52716638938fb);
      Type<?> local5_2_m8cf52716638938fb = this.getOutputSchema().getChoiceType(References.ENTITY, arg1_m8cf52716638938fb);
      return arg0_m8cf52716638938fb.updateTyped(
         DSL.namedChoice(arg1_m8cf52716638938fb, local4_1_m8cf52716638938fb),
         local5_2_m8cf52716638938fb,
         arg1_m0eb79a4fc24c1351 -> arg1_m0eb79a4fc24c1351.update(DSL.remainderFinder(), arg2_m8cf52716638938fb)
      );
   }

   private Typed<?> updateProjectiles(Typed<?> arg0_m8284d690297006cd) {
      arg0_m8284d690297006cd = this.updateEntity(arg0_m8284d690297006cd, "minecraft:arrow", AbstractArrowPickupFix::updatePickup);
      arg0_m8284d690297006cd = this.updateEntity(arg0_m8284d690297006cd, "minecraft:spectral_arrow", AbstractArrowPickupFix::updatePickup);
      return this.updateEntity(arg0_m8284d690297006cd, "minecraft:trident", AbstractArrowPickupFix::updatePickup);
   }
}
