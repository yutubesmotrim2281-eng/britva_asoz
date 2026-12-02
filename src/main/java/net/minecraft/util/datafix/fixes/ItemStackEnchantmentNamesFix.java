package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.serialization.Dynamic;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.Optional;

public class ItemStackEnchantmentNamesFix extends DataFix {
   private static final Int2ObjectMap<String> MAP = DataFixUtils.make(new Int2ObjectOpenHashMap<>(), arg0_md2a9a4c6f2a2199d -> {
      arg0_md2a9a4c6f2a2199d.put(0, "minecraft:protection");
      arg0_md2a9a4c6f2a2199d.put(1, "minecraft:fire_protection");
      arg0_md2a9a4c6f2a2199d.put(2, "minecraft:feather_falling");
      arg0_md2a9a4c6f2a2199d.put(3, "minecraft:blast_protection");
      arg0_md2a9a4c6f2a2199d.put(4, "minecraft:projectile_protection");
      arg0_md2a9a4c6f2a2199d.put(5, "minecraft:respiration");
      arg0_md2a9a4c6f2a2199d.put(6, "minecraft:aqua_affinity");
      arg0_md2a9a4c6f2a2199d.put(7, "minecraft:thorns");
      arg0_md2a9a4c6f2a2199d.put(8, "minecraft:depth_strider");
      arg0_md2a9a4c6f2a2199d.put(9, "minecraft:frost_walker");
      arg0_md2a9a4c6f2a2199d.put(10, "minecraft:binding_curse");
      arg0_md2a9a4c6f2a2199d.put(16, "minecraft:sharpness");
      arg0_md2a9a4c6f2a2199d.put(17, "minecraft:smite");
      arg0_md2a9a4c6f2a2199d.put(18, "minecraft:bane_of_arthropods");
      arg0_md2a9a4c6f2a2199d.put(19, "minecraft:knockback");
      arg0_md2a9a4c6f2a2199d.put(20, "minecraft:fire_aspect");
      arg0_md2a9a4c6f2a2199d.put(21, "minecraft:looting");
      arg0_md2a9a4c6f2a2199d.put(22, "minecraft:sweeping");
      arg0_md2a9a4c6f2a2199d.put(32, "minecraft:efficiency");
      arg0_md2a9a4c6f2a2199d.put(33, "minecraft:silk_touch");
      arg0_md2a9a4c6f2a2199d.put(34, "minecraft:unbreaking");
      arg0_md2a9a4c6f2a2199d.put(35, "minecraft:fortune");
      arg0_md2a9a4c6f2a2199d.put(48, "minecraft:power");
      arg0_md2a9a4c6f2a2199d.put(49, "minecraft:punch");
      arg0_md2a9a4c6f2a2199d.put(50, "minecraft:flame");
      arg0_md2a9a4c6f2a2199d.put(51, "minecraft:infinity");
      arg0_md2a9a4c6f2a2199d.put(61, "minecraft:luck_of_the_sea");
      arg0_md2a9a4c6f2a2199d.put(62, "minecraft:lure");
      arg0_md2a9a4c6f2a2199d.put(65, "minecraft:loyalty");
      arg0_md2a9a4c6f2a2199d.put(66, "minecraft:impaling");
      arg0_md2a9a4c6f2a2199d.put(67, "minecraft:riptide");
      arg0_md2a9a4c6f2a2199d.put(68, "minecraft:channeling");
      arg0_md2a9a4c6f2a2199d.put(70, "minecraft:mending");
      arg0_md2a9a4c6f2a2199d.put(71, "minecraft:vanishing_curse");
   });

   private Dynamic<?> fixTag(Dynamic<?> arg0_ma0418d255549aa21) {
      Optional<? extends Dynamic<?>> local2_1_ma0418d255549aa21 = arg0_ma0418d255549aa21.get("ench")
         .asStreamOpt()
         .map(
            arg0_m75469068566a852b -> arg0_m75469068566a852b.map(
               arg0_m67b5e2d3c264a39b -> arg0_m67b5e2d3c264a39b.set(
                  "id", arg0_m67b5e2d3c264a39b.createString(MAP.getOrDefault(arg0_m67b5e2d3c264a39b.get("id").asInt(0), "null"))
               )
            )
         )
         .map(arg0_ma0418d255549aa21::createList)
         .result();
      if (local2_1_ma0418d255549aa21.isPresent()) {
         arg0_ma0418d255549aa21 = arg0_ma0418d255549aa21.remove("ench").set("Enchantments", (Dynamic<?>)local2_1_ma0418d255549aa21.get());
      }

      return arg0_ma0418d255549aa21.update(
         "StoredEnchantments",
         arg0_m6ba42eb96d177974 -> DataFixUtils.orElse(
            arg0_m6ba42eb96d177974.asStreamOpt()
               .map(
                  arg0_m694cc02a8d0bc709 -> arg0_m694cc02a8d0bc709.map(
                     arg0_me77dc8abf9a4a00c -> arg0_me77dc8abf9a4a00c.set(
                        "id", arg0_me77dc8abf9a4a00c.createString(MAP.getOrDefault(arg0_me77dc8abf9a4a00c.get("id").asInt(0), "null"))
                     )
                  )
               )
               .map(arg0_m6ba42eb96d177974::createList)
               .result(),
            arg0_m6ba42eb96d177974
         )
      );
   }

   public ItemStackEnchantmentNamesFix(Schema arg0_m562f26c1d3e143e5, boolean arg1_m562f26c1d3e143e5) {
      super(arg0_m562f26c1d3e143e5, arg1_m562f26c1d3e143e5);
   }

   @Override
   protected TypeRewriteRule makeRule() {
      Type<?> local1_1_m1adb67214743d2f0 = this.getInputSchema().getType(References.ITEM_STACK);
      OpticFinder<?> local2_2_m1adb67214743d2f0 = local1_1_m1adb67214743d2f0.findField("tag");
      return this.fixTypeEverywhereTyped(
         "ItemStackEnchantmentFix",
         local1_1_m1adb67214743d2f0,
         arg1_mf2340a3bd58784c1 -> arg1_mf2340a3bd58784c1.updateTyped(
            local2_2_m1adb67214743d2f0, arg0_ma18da550f6771ce8 -> arg0_ma18da550f6771ce8.update(DSL.remainderFinder(), this::fixTag)
         )
      );
   }
}
