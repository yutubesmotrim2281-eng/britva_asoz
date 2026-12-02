package net.minecraft.util.datafix.fixes;

import com.google.common.collect.Maps;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.util.Pair;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import net.minecraft.util.datafix.schemas.NamespacedSchema;

public class ItemStackSpawnEggFix extends DataFix {
   private final String itemType;
   private static final Map<String, String> MAP = DataFixUtils.make(Maps.newHashMap(), arg0_m7028d7f44f67fe49 -> {
      arg0_m7028d7f44f67fe49.put("minecraft:bat", "minecraft:bat_spawn_egg");
      arg0_m7028d7f44f67fe49.put("minecraft:blaze", "minecraft:blaze_spawn_egg");
      arg0_m7028d7f44f67fe49.put("minecraft:cave_spider", "minecraft:cave_spider_spawn_egg");
      arg0_m7028d7f44f67fe49.put("minecraft:chicken", "minecraft:chicken_spawn_egg");
      arg0_m7028d7f44f67fe49.put("minecraft:cow", "minecraft:cow_spawn_egg");
      arg0_m7028d7f44f67fe49.put("minecraft:creeper", "minecraft:creeper_spawn_egg");
      arg0_m7028d7f44f67fe49.put("minecraft:donkey", "minecraft:donkey_spawn_egg");
      arg0_m7028d7f44f67fe49.put("minecraft:elder_guardian", "minecraft:elder_guardian_spawn_egg");
      arg0_m7028d7f44f67fe49.put("minecraft:ender_dragon", "minecraft:ender_dragon_spawn_egg");
      arg0_m7028d7f44f67fe49.put("minecraft:enderman", "minecraft:enderman_spawn_egg");
      arg0_m7028d7f44f67fe49.put("minecraft:endermite", "minecraft:endermite_spawn_egg");
      arg0_m7028d7f44f67fe49.put("minecraft:evocation_illager", "minecraft:evocation_illager_spawn_egg");
      arg0_m7028d7f44f67fe49.put("minecraft:ghast", "minecraft:ghast_spawn_egg");
      arg0_m7028d7f44f67fe49.put("minecraft:guardian", "minecraft:guardian_spawn_egg");
      arg0_m7028d7f44f67fe49.put("minecraft:horse", "minecraft:horse_spawn_egg");
      arg0_m7028d7f44f67fe49.put("minecraft:husk", "minecraft:husk_spawn_egg");
      arg0_m7028d7f44f67fe49.put("minecraft:iron_golem", "minecraft:iron_golem_spawn_egg");
      arg0_m7028d7f44f67fe49.put("minecraft:llama", "minecraft:llama_spawn_egg");
      arg0_m7028d7f44f67fe49.put("minecraft:magma_cube", "minecraft:magma_cube_spawn_egg");
      arg0_m7028d7f44f67fe49.put("minecraft:mooshroom", "minecraft:mooshroom_spawn_egg");
      arg0_m7028d7f44f67fe49.put("minecraft:mule", "minecraft:mule_spawn_egg");
      arg0_m7028d7f44f67fe49.put("minecraft:ocelot", "minecraft:ocelot_spawn_egg");
      arg0_m7028d7f44f67fe49.put("minecraft:pufferfish", "minecraft:pufferfish_spawn_egg");
      arg0_m7028d7f44f67fe49.put("minecraft:parrot", "minecraft:parrot_spawn_egg");
      arg0_m7028d7f44f67fe49.put("minecraft:pig", "minecraft:pig_spawn_egg");
      arg0_m7028d7f44f67fe49.put("minecraft:polar_bear", "minecraft:polar_bear_spawn_egg");
      arg0_m7028d7f44f67fe49.put("minecraft:rabbit", "minecraft:rabbit_spawn_egg");
      arg0_m7028d7f44f67fe49.put("minecraft:sheep", "minecraft:sheep_spawn_egg");
      arg0_m7028d7f44f67fe49.put("minecraft:shulker", "minecraft:shulker_spawn_egg");
      arg0_m7028d7f44f67fe49.put("minecraft:silverfish", "minecraft:silverfish_spawn_egg");
      arg0_m7028d7f44f67fe49.put("minecraft:skeleton", "minecraft:skeleton_spawn_egg");
      arg0_m7028d7f44f67fe49.put("minecraft:skeleton_horse", "minecraft:skeleton_horse_spawn_egg");
      arg0_m7028d7f44f67fe49.put("minecraft:slime", "minecraft:slime_spawn_egg");
      arg0_m7028d7f44f67fe49.put("minecraft:snow_golem", "minecraft:snow_golem_spawn_egg");
      arg0_m7028d7f44f67fe49.put("minecraft:spider", "minecraft:spider_spawn_egg");
      arg0_m7028d7f44f67fe49.put("minecraft:squid", "minecraft:squid_spawn_egg");
      arg0_m7028d7f44f67fe49.put("minecraft:stray", "minecraft:stray_spawn_egg");
      arg0_m7028d7f44f67fe49.put("minecraft:turtle", "minecraft:turtle_spawn_egg");
      arg0_m7028d7f44f67fe49.put("minecraft:vex", "minecraft:vex_spawn_egg");
      arg0_m7028d7f44f67fe49.put("minecraft:villager", "minecraft:villager_spawn_egg");
      arg0_m7028d7f44f67fe49.put("minecraft:vindication_illager", "minecraft:vindication_illager_spawn_egg");
      arg0_m7028d7f44f67fe49.put("minecraft:witch", "minecraft:witch_spawn_egg");
      arg0_m7028d7f44f67fe49.put("minecraft:wither", "minecraft:wither_spawn_egg");
      arg0_m7028d7f44f67fe49.put("minecraft:wither_skeleton", "minecraft:wither_skeleton_spawn_egg");
      arg0_m7028d7f44f67fe49.put("minecraft:wolf", "minecraft:wolf_spawn_egg");
      arg0_m7028d7f44f67fe49.put("minecraft:zombie", "minecraft:zombie_spawn_egg");
      arg0_m7028d7f44f67fe49.put("minecraft:zombie_horse", "minecraft:zombie_horse_spawn_egg");
      arg0_m7028d7f44f67fe49.put("minecraft:zombie_pigman", "minecraft:zombie_pigman_spawn_egg");
      arg0_m7028d7f44f67fe49.put("minecraft:zombie_villager", "minecraft:zombie_villager_spawn_egg");
   });

   public ItemStackSpawnEggFix(Schema arg0_mc19b69958ef37606, boolean arg1_mc19b69958ef37606, String arg2_mc19b69958ef37606) {
      super(arg0_mc19b69958ef37606, arg1_mc19b69958ef37606);
      this.itemType = arg2_mc19b69958ef37606;
   }

   @Override
   public TypeRewriteRule makeRule() {
      Type<?> local1_1_m592337ffcb95fedd = this.getInputSchema().getType(References.ITEM_STACK);
      OpticFinder<Pair<String, String>> local2_2_m592337ffcb95fedd = DSL.fieldFinder(
         "id", DSL.named(References.ITEM_NAME.typeName(), NamespacedSchema.namespacedString())
      );
      OpticFinder<String> local3_3_m592337ffcb95fedd = DSL.fieldFinder("id", NamespacedSchema.namespacedString());
      OpticFinder<?> local4_4_m592337ffcb95fedd = local1_1_m592337ffcb95fedd.findField("tag");
      OpticFinder<?> local5_5_m592337ffcb95fedd = local4_4_m592337ffcb95fedd.type().findField("EntityTag");
      return this.fixTypeEverywhereTyped(
         "ItemInstanceSpawnEggFix" + this.getOutputSchema().getVersionKey(),
         local1_1_m592337ffcb95fedd,
         arg4_m4665d1bbc6a0ee7b -> {
            Optional<Pair<String, String>> local6_1_m4665d1bbc6a0ee7b = arg4_m4665d1bbc6a0ee7b.getOptional(local2_2_m592337ffcb95fedd);
            if (local6_1_m4665d1bbc6a0ee7b.isPresent() && Objects.equals(local6_1_m4665d1bbc6a0ee7b.get().getSecond(), this.itemType)) {
               Typed<?> local7_2_m4665d1bbc6a0ee7b = arg4_m4665d1bbc6a0ee7b.getOrCreateTyped(local4_4_m592337ffcb95fedd);
               Typed<?> local8_3_m4665d1bbc6a0ee7b = local7_2_m4665d1bbc6a0ee7b.getOrCreateTyped(local5_5_m592337ffcb95fedd);
               Optional<String> local9_4_m4665d1bbc6a0ee7b = local8_3_m4665d1bbc6a0ee7b.getOptional(local3_3_m592337ffcb95fedd);
               if (local9_4_m4665d1bbc6a0ee7b.isPresent()) {
                  return arg4_m4665d1bbc6a0ee7b.set(
                     local2_2_m592337ffcb95fedd,
                     Pair.of(References.ITEM_NAME.typeName(), MAP.getOrDefault(local9_4_m4665d1bbc6a0ee7b.get(), "minecraft:pig_spawn_egg"))
                  );
               }
            }

            return arg4_m4665d1bbc6a0ee7b;
         }
      );
   }
}
