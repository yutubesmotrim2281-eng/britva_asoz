package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.serialization.Dynamic;

public class EntityPaintingItemFrameDirectionFix extends DataFix {
   private static final int[][] DIRECTIONS = new int[][]{{0, 0, 1}, {-1, 0, 0}, {0, 0, -1}, {1, 0, 0}};

   public EntityPaintingItemFrameDirectionFix(Schema arg0_m1c158c9a18481993, boolean arg1_m1c158c9a18481993) {
      super(arg0_m1c158c9a18481993, arg1_m1c158c9a18481993);
   }

   @Override
   public TypeRewriteRule makeRule() {
      Type<?> local1_1_m9873e06c35b74917 = this.getInputSchema().getChoiceType(References.ENTITY, "Painting");
      OpticFinder<?> local2_2_m9873e06c35b74917 = DSL.namedChoice("Painting", local1_1_m9873e06c35b74917);
      Type<?> local3_3_m9873e06c35b74917 = this.getInputSchema().getChoiceType(References.ENTITY, "ItemFrame");
      OpticFinder<?> local4_4_m9873e06c35b74917 = DSL.namedChoice("ItemFrame", local3_3_m9873e06c35b74917);
      Type<?> local5_5_m9873e06c35b74917 = this.getInputSchema().getType(References.ENTITY);
      TypeRewriteRule local6_6_m9873e06c35b74917 = this.fixTypeEverywhereTyped(
         "EntityPaintingFix",
         local5_5_m9873e06c35b74917,
         arg2_mf6775f5ed91c18c5 -> arg2_mf6775f5ed91c18c5.updateTyped(
            local2_2_m9873e06c35b74917,
            local1_1_m9873e06c35b74917,
            arg0_mc1d6af3fa920166b -> arg0_mc1d6af3fa920166b.update(
               DSL.remainderFinder(), arg0_m3f4b41378f486c2a -> this.doFix(arg0_m3f4b41378f486c2a, true, false)
            )
         )
      );
      TypeRewriteRule local7_7_m9873e06c35b74917 = this.fixTypeEverywhereTyped(
         "EntityItemFrameFix",
         local5_5_m9873e06c35b74917,
         arg2_mc4385236eb5dfca0 -> arg2_mc4385236eb5dfca0.updateTyped(
            local4_4_m9873e06c35b74917,
            local3_3_m9873e06c35b74917,
            arg0_m53c4551068dadfb1 -> arg0_m53c4551068dadfb1.update(
               DSL.remainderFinder(), arg0_m3f0c5aabaca36a00 -> this.doFix(arg0_m3f0c5aabaca36a00, false, true)
            )
         )
      );
      return TypeRewriteRule.seq(local6_6_m9873e06c35b74917, local7_7_m9873e06c35b74917);
   }

   private Dynamic<?> doFix(Dynamic<?> arg0_m306d03c2ea5804d5, boolean arg1_m306d03c2ea5804d5, boolean arg2_m306d03c2ea5804d5) {
      if ((arg1_m306d03c2ea5804d5 || arg2_m306d03c2ea5804d5) && arg0_m306d03c2ea5804d5.get("Facing").asNumber().result().isEmpty()) {
         int local4_2_m306d03c2ea5804d5;
         if (arg0_m306d03c2ea5804d5.get("Direction").asNumber().result().isPresent()) {
            local4_2_m306d03c2ea5804d5 = arg0_m306d03c2ea5804d5.get("Direction").asByte((byte)0) % DIRECTIONS.length;
            int[] local5_3_m306d03c2ea5804d5 = DIRECTIONS[local4_2_m306d03c2ea5804d5];
            arg0_m306d03c2ea5804d5 = arg0_m306d03c2ea5804d5.set(
               "TileX", arg0_m306d03c2ea5804d5.createInt(arg0_m306d03c2ea5804d5.get("TileX").asInt(0) + local5_3_m306d03c2ea5804d5[0])
            );
            arg0_m306d03c2ea5804d5 = arg0_m306d03c2ea5804d5.set(
               "TileY", arg0_m306d03c2ea5804d5.createInt(arg0_m306d03c2ea5804d5.get("TileY").asInt(0) + local5_3_m306d03c2ea5804d5[1])
            );
            arg0_m306d03c2ea5804d5 = arg0_m306d03c2ea5804d5.set(
               "TileZ", arg0_m306d03c2ea5804d5.createInt(arg0_m306d03c2ea5804d5.get("TileZ").asInt(0) + local5_3_m306d03c2ea5804d5[2])
            );
            arg0_m306d03c2ea5804d5 = arg0_m306d03c2ea5804d5.remove("Direction");
            if (arg2_m306d03c2ea5804d5 && arg0_m306d03c2ea5804d5.get("ItemRotation").asNumber().result().isPresent()) {
               arg0_m306d03c2ea5804d5 = arg0_m306d03c2ea5804d5.set(
                  "ItemRotation", arg0_m306d03c2ea5804d5.createByte((byte)(arg0_m306d03c2ea5804d5.get("ItemRotation").asByte((byte)0) * 2))
               );
            }
         } else {
            local4_2_m306d03c2ea5804d5 = arg0_m306d03c2ea5804d5.get("Dir").asByte((byte)0) % DIRECTIONS.length;
            arg0_m306d03c2ea5804d5 = arg0_m306d03c2ea5804d5.remove("Dir");
         }

         arg0_m306d03c2ea5804d5 = arg0_m306d03c2ea5804d5.set("Facing", arg0_m306d03c2ea5804d5.createByte((byte)local4_2_m306d03c2ea5804d5));
      }

      return arg0_m306d03c2ea5804d5;
   }
}
