package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.serialization.Dynamic;
import java.util.Optional;

public class HeightmapRenamingFix extends DataFix {
   public HeightmapRenamingFix(Schema arg0_mc3d60edcaf03717b, boolean arg1_mc3d60edcaf03717b) {
      super(arg0_mc3d60edcaf03717b, arg1_mc3d60edcaf03717b);
   }

   private Dynamic<?> fix(Dynamic<?> arg0_mb89fa08fcdb419a2) {
      Optional<? extends Dynamic<?>> local2_1_mb89fa08fcdb419a2 = arg0_mb89fa08fcdb419a2.get("Heightmaps").result();
      if (local2_1_mb89fa08fcdb419a2.isEmpty()) {
         return arg0_mb89fa08fcdb419a2;
      }

      Dynamic<?> local3_3_mb89fa08fcdb419a2 = (Dynamic<?>)local2_1_mb89fa08fcdb419a2.get();
      Optional<? extends Dynamic<?>> local4_4_mb89fa08fcdb419a2 = local3_3_mb89fa08fcdb419a2.get("LIQUID").result();
      if (local4_4_mb89fa08fcdb419a2.isPresent()) {
         local3_3_mb89fa08fcdb419a2 = local3_3_mb89fa08fcdb419a2.remove("LIQUID");
         local3_3_mb89fa08fcdb419a2 = local3_3_mb89fa08fcdb419a2.set("WORLD_SURFACE_WG", (Dynamic<?>)local4_4_mb89fa08fcdb419a2.get());
      }

      Optional<? extends Dynamic<?>> local5_6_mb89fa08fcdb419a2 = local3_3_mb89fa08fcdb419a2.get("SOLID").result();
      if (local5_6_mb89fa08fcdb419a2.isPresent()) {
         local3_3_mb89fa08fcdb419a2 = local3_3_mb89fa08fcdb419a2.remove("SOLID");
         local3_3_mb89fa08fcdb419a2 = local3_3_mb89fa08fcdb419a2.set("OCEAN_FLOOR_WG", (Dynamic<?>)local5_6_mb89fa08fcdb419a2.get());
         local3_3_mb89fa08fcdb419a2 = local3_3_mb89fa08fcdb419a2.set("OCEAN_FLOOR", (Dynamic<?>)local5_6_mb89fa08fcdb419a2.get());
      }

      Optional<? extends Dynamic<?>> local6_8_mb89fa08fcdb419a2 = local3_3_mb89fa08fcdb419a2.get("LIGHT").result();
      if (local6_8_mb89fa08fcdb419a2.isPresent()) {
         local3_3_mb89fa08fcdb419a2 = local3_3_mb89fa08fcdb419a2.remove("LIGHT");
         local3_3_mb89fa08fcdb419a2 = local3_3_mb89fa08fcdb419a2.set("LIGHT_BLOCKING", (Dynamic<?>)local6_8_mb89fa08fcdb419a2.get());
      }

      Optional<? extends Dynamic<?>> local7_10_mb89fa08fcdb419a2 = local3_3_mb89fa08fcdb419a2.get("RAIN").result();
      if (local7_10_mb89fa08fcdb419a2.isPresent()) {
         local3_3_mb89fa08fcdb419a2 = local3_3_mb89fa08fcdb419a2.remove("RAIN");
         local3_3_mb89fa08fcdb419a2 = local3_3_mb89fa08fcdb419a2.set("MOTION_BLOCKING", (Dynamic<?>)local7_10_mb89fa08fcdb419a2.get());
         local3_3_mb89fa08fcdb419a2 = local3_3_mb89fa08fcdb419a2.set("MOTION_BLOCKING_NO_LEAVES", (Dynamic<?>)local7_10_mb89fa08fcdb419a2.get());
      }

      return arg0_mb89fa08fcdb419a2.set("Heightmaps", local3_3_mb89fa08fcdb419a2);
   }

   @Override
   protected TypeRewriteRule makeRule() {
      Type<?> local1_1_m71f5a74e5737c7a4 = this.getInputSchema().getType(References.CHUNK);
      OpticFinder<?> local2_2_m71f5a74e5737c7a4 = local1_1_m71f5a74e5737c7a4.findField("Level");
      return this.fixTypeEverywhereTyped(
         "HeightmapRenamingFix",
         local1_1_m71f5a74e5737c7a4,
         arg1_m303dd2f502a41574 -> arg1_m303dd2f502a41574.updateTyped(
            local2_2_m71f5a74e5737c7a4, arg0_m40a101411be04a58 -> arg0_m40a101411be04a58.update(DSL.remainderFinder(), this::fix)
         )
      );
   }
}
