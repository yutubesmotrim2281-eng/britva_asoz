package net.minecraft.util.datafix.schemas;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import com.mojang.datafixers.types.templates.Hook.HookFunction;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.DynamicOps;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.fixes.References;

public class V705 extends NamespacedSchema {
   static final Map<String, String> ITEM_TO_ENTITY = ImmutableMap.<String, String>builder()
      .put("minecraft:armor_stand", "minecraft:armor_stand")
      .put("minecraft:painting", "minecraft:painting")
      .put("minecraft:armadillo_spawn_egg", "minecraft:armadillo")
      .put("minecraft:allay_spawn_egg", "minecraft:allay")
      .put("minecraft:axolotl_spawn_egg", "minecraft:axolotl")
      .put("minecraft:bat_spawn_egg", "minecraft:bat")
      .put("minecraft:bee_spawn_egg", "minecraft:bee")
      .put("minecraft:blaze_spawn_egg", "minecraft:blaze")
      .put("minecraft:bogged_spawn_egg", "minecraft:bogged")
      .put("minecraft:breeze_spawn_egg", "minecraft:breeze")
      .put("minecraft:cat_spawn_egg", "minecraft:cat")
      .put("minecraft:camel_spawn_egg", "minecraft:camel")
      .put("minecraft:cave_spider_spawn_egg", "minecraft:cave_spider")
      .put("minecraft:chicken_spawn_egg", "minecraft:chicken")
      .put("minecraft:cod_spawn_egg", "minecraft:cod")
      .put("minecraft:cow_spawn_egg", "minecraft:cow")
      .put("minecraft:creeper_spawn_egg", "minecraft:creeper")
      .put("minecraft:dolphin_spawn_egg", "minecraft:dolphin")
      .put("minecraft:donkey_spawn_egg", "minecraft:donkey")
      .put("minecraft:drowned_spawn_egg", "minecraft:drowned")
      .put("minecraft:elder_guardian_spawn_egg", "minecraft:elder_guardian")
      .put("minecraft:ender_dragon_spawn_egg", "minecraft:ender_dragon")
      .put("minecraft:enderman_spawn_egg", "minecraft:enderman")
      .put("minecraft:endermite_spawn_egg", "minecraft:endermite")
      .put("minecraft:evoker_spawn_egg", "minecraft:evoker")
      .put("minecraft:fox_spawn_egg", "minecraft:fox")
      .put("minecraft:frog_spawn_egg", "minecraft:frog")
      .put("minecraft:ghast_spawn_egg", "minecraft:ghast")
      .put("minecraft:glow_squid_spawn_egg", "minecraft:glow_squid")
      .put("minecraft:goat_spawn_egg", "minecraft:goat")
      .put("minecraft:guardian_spawn_egg", "minecraft:guardian")
      .put("minecraft:hoglin_spawn_egg", "minecraft:hoglin")
      .put("minecraft:horse_spawn_egg", "minecraft:horse")
      .put("minecraft:husk_spawn_egg", "minecraft:husk")
      .put("minecraft:iron_golem_spawn_egg", "minecraft:iron_golem")
      .put("minecraft:llama_spawn_egg", "minecraft:llama")
      .put("minecraft:magma_cube_spawn_egg", "minecraft:magma_cube")
      .put("minecraft:mooshroom_spawn_egg", "minecraft:mooshroom")
      .put("minecraft:mule_spawn_egg", "minecraft:mule")
      .put("minecraft:ocelot_spawn_egg", "minecraft:ocelot")
      .put("minecraft:panda_spawn_egg", "minecraft:panda")
      .put("minecraft:parrot_spawn_egg", "minecraft:parrot")
      .put("minecraft:phantom_spawn_egg", "minecraft:phantom")
      .put("minecraft:pig_spawn_egg", "minecraft:pig")
      .put("minecraft:piglin_spawn_egg", "minecraft:piglin")
      .put("minecraft:piglin_brute_spawn_egg", "minecraft:piglin_brute")
      .put("minecraft:pillager_spawn_egg", "minecraft:pillager")
      .put("minecraft:polar_bear_spawn_egg", "minecraft:polar_bear")
      .put("minecraft:pufferfish_spawn_egg", "minecraft:pufferfish")
      .put("minecraft:rabbit_spawn_egg", "minecraft:rabbit")
      .put("minecraft:ravager_spawn_egg", "minecraft:ravager")
      .put("minecraft:salmon_spawn_egg", "minecraft:salmon")
      .put("minecraft:sheep_spawn_egg", "minecraft:sheep")
      .put("minecraft:shulker_spawn_egg", "minecraft:shulker")
      .put("minecraft:silverfish_spawn_egg", "minecraft:silverfish")
      .put("minecraft:skeleton_spawn_egg", "minecraft:skeleton")
      .put("minecraft:skeleton_horse_spawn_egg", "minecraft:skeleton_horse")
      .put("minecraft:slime_spawn_egg", "minecraft:slime")
      .put("minecraft:sniffer_spawn_egg", "minecraft:sniffer")
      .put("minecraft:snow_golem_spawn_egg", "minecraft:snow_golem")
      .put("minecraft:spider_spawn_egg", "minecraft:spider")
      .put("minecraft:squid_spawn_egg", "minecraft:squid")
      .put("minecraft:stray_spawn_egg", "minecraft:stray")
      .put("minecraft:strider_spawn_egg", "minecraft:strider")
      .put("minecraft:tadpole_spawn_egg", "minecraft:tadpole")
      .put("minecraft:trader_llama_spawn_egg", "minecraft:trader_llama")
      .put("minecraft:tropical_fish_spawn_egg", "minecraft:tropical_fish")
      .put("minecraft:turtle_spawn_egg", "minecraft:turtle")
      .put("minecraft:vex_spawn_egg", "minecraft:vex")
      .put("minecraft:villager_spawn_egg", "minecraft:villager")
      .put("minecraft:vindicator_spawn_egg", "minecraft:vindicator")
      .put("minecraft:wandering_trader_spawn_egg", "minecraft:wandering_trader")
      .put("minecraft:warden_spawn_egg", "minecraft:warden")
      .put("minecraft:witch_spawn_egg", "minecraft:witch")
      .put("minecraft:wither_spawn_egg", "minecraft:wither")
      .put("minecraft:wither_skeleton_spawn_egg", "minecraft:wither_skeleton")
      .put("minecraft:wolf_spawn_egg", "minecraft:wolf")
      .put("minecraft:zoglin_spawn_egg", "minecraft:zoglin")
      .put("minecraft:zombie_spawn_egg", "minecraft:zombie")
      .put("minecraft:zombie_horse_spawn_egg", "minecraft:zombie_horse")
      .put("minecraft:zombie_villager_spawn_egg", "minecraft:zombie_villager")
      .put("minecraft:zombified_piglin_spawn_egg", "minecraft:zombified_piglin")
      .put("minecraft:item_frame", "minecraft:item_frame")
      .put("minecraft:boat", "minecraft:oak_boat")
      .put("minecraft:oak_boat", "minecraft:oak_boat")
      .put("minecraft:oak_chest_boat", "minecraft:oak_chest_boat")
      .put("minecraft:spruce_boat", "minecraft:spruce_boat")
      .put("minecraft:spruce_chest_boat", "minecraft:spruce_chest_boat")
      .put("minecraft:birch_boat", "minecraft:birch_boat")
      .put("minecraft:birch_chest_boat", "minecraft:birch_chest_boat")
      .put("minecraft:jungle_boat", "minecraft:jungle_boat")
      .put("minecraft:jungle_chest_boat", "minecraft:jungle_chest_boat")
      .put("minecraft:acacia_boat", "minecraft:acacia_boat")
      .put("minecraft:acacia_chest_boat", "minecraft:acacia_chest_boat")
      .put("minecraft:cherry_boat", "minecraft:cherry_boat")
      .put("minecraft:cherry_chest_boat", "minecraft:cherry_chest_boat")
      .put("minecraft:dark_oak_boat", "minecraft:dark_oak_boat")
      .put("minecraft:dark_oak_chest_boat", "minecraft:dark_oak_chest_boat")
      .put("minecraft:mangrove_boat", "minecraft:mangrove_boat")
      .put("minecraft:mangrove_chest_boat", "minecraft:mangrove_chest_boat")
      .put("minecraft:bamboo_raft", "minecraft:bamboo_raft")
      .put("minecraft:bamboo_chest_raft", "minecraft:bamboo_chest_raft")
      .put("minecraft:minecart", "minecraft:minecart")
      .put("minecraft:chest_minecart", "minecraft:chest_minecart")
      .put("minecraft:furnace_minecart", "minecraft:furnace_minecart")
      .put("minecraft:tnt_minecart", "minecraft:tnt_minecart")
      .put("minecraft:hopper_minecart", "minecraft:hopper_minecart")
      .build();
   protected static final HookFunction ADD_NAMES = new HookFunction() {
      @Override
      public <T> T apply(DynamicOps<T> var1, T var2) {
         return V99.addNames(new Dynamic<>(var1, (T)var2), V704.ITEM_TO_BLOCKENTITY, V705.ITEM_TO_ENTITY);
      }
   };

   @Override
   public void registerTypes(
      Schema arg0_m071462950bc6b75a, Map<String, Supplier<TypeTemplate>> arg1_m071462950bc6b75a, Map<String, Supplier<TypeTemplate>> arg2_m071462950bc6b75a
   ) {
      super.registerTypes(arg0_m071462950bc6b75a, arg1_m071462950bc6b75a, arg2_m071462950bc6b75a);
      arg0_m071462950bc6b75a.registerType(true, References.ENTITY, () -> DSL.taggedChoiceLazy("id", namespacedString(), arg1_m071462950bc6b75a));
      arg0_m071462950bc6b75a.registerType(
         true,
         References.ITEM_STACK,
         () -> DSL.hook(
            DSL.optionalFields(
               "id",
               References.ITEM_NAME.in(arg0_m071462950bc6b75a),
               "tag",
               DSL.optionalFields(
                  Pair.of("EntityTag", References.ENTITY_TREE.in(arg0_m071462950bc6b75a)),
                  Pair.of("BlockEntityTag", References.BLOCK_ENTITY.in(arg0_m071462950bc6b75a)),
                  Pair.of("CanDestroy", DSL.list(References.BLOCK_NAME.in(arg0_m071462950bc6b75a))),
                  Pair.of("CanPlaceOn", DSL.list(References.BLOCK_NAME.in(arg0_m071462950bc6b75a))),
                  Pair.of("Items", DSL.list(References.ITEM_STACK.in(arg0_m071462950bc6b75a))),
                  Pair.of("ChargedProjectiles", DSL.list(References.ITEM_STACK.in(arg0_m071462950bc6b75a)))
               )
            ),
            ADD_NAMES,
            HookFunction.IDENTITY
         )
      );
   }

   protected static void registerMob(Schema arg0_m11740702fe6b00a1, Map<String, Supplier<TypeTemplate>> arg1_m11740702fe6b00a1, String arg2_m11740702fe6b00a1) {
      arg0_m11740702fe6b00a1.register(arg1_m11740702fe6b00a1, arg2_m11740702fe6b00a1, () -> V100.equipment(arg0_m11740702fe6b00a1));
   }

   @Override
   public Map<String, Supplier<TypeTemplate>> registerEntities(Schema arg0_m02e52188614285dd) {
      Map<String, Supplier<TypeTemplate>> local2_1_m02e52188614285dd = Maps.newHashMap();
      arg0_m02e52188614285dd.register(
         local2_1_m02e52188614285dd,
         "minecraft:area_effect_cloud",
         arg1_meb3cd1a0f7d22fff -> DSL.optionalFields("Particle", References.PARTICLE.in(arg0_m02e52188614285dd))
      );
      registerMob(arg0_m02e52188614285dd, local2_1_m02e52188614285dd, "minecraft:armor_stand");
      arg0_m02e52188614285dd.register(
         local2_1_m02e52188614285dd,
         "minecraft:arrow",
         arg1_mc5bbc9d15cb1e681 -> DSL.optionalFields("inTile", References.BLOCK_NAME.in(arg0_m02e52188614285dd))
      );
      registerMob(arg0_m02e52188614285dd, local2_1_m02e52188614285dd, "minecraft:bat");
      registerMob(arg0_m02e52188614285dd, local2_1_m02e52188614285dd, "minecraft:blaze");
      arg0_m02e52188614285dd.registerSimple(local2_1_m02e52188614285dd, "minecraft:boat");
      registerMob(arg0_m02e52188614285dd, local2_1_m02e52188614285dd, "minecraft:cave_spider");
      arg0_m02e52188614285dd.register(
         local2_1_m02e52188614285dd,
         "minecraft:chest_minecart",
         arg1_m53279ee91806540a -> DSL.optionalFields(
            "DisplayTile", References.BLOCK_NAME.in(arg0_m02e52188614285dd), "Items", DSL.list(References.ITEM_STACK.in(arg0_m02e52188614285dd))
         )
      );
      registerMob(arg0_m02e52188614285dd, local2_1_m02e52188614285dd, "minecraft:chicken");
      arg0_m02e52188614285dd.register(
         local2_1_m02e52188614285dd,
         "minecraft:commandblock_minecart",
         arg1_m0d1bf6abb00701ee -> DSL.optionalFields("DisplayTile", References.BLOCK_NAME.in(arg0_m02e52188614285dd))
      );
      registerMob(arg0_m02e52188614285dd, local2_1_m02e52188614285dd, "minecraft:cow");
      registerMob(arg0_m02e52188614285dd, local2_1_m02e52188614285dd, "minecraft:creeper");
      arg0_m02e52188614285dd.register(
         local2_1_m02e52188614285dd,
         "minecraft:donkey",
         arg1_mfaecc48a3f18b690 -> DSL.optionalFields(
            "Items",
            DSL.list(References.ITEM_STACK.in(arg0_m02e52188614285dd)),
            "SaddleItem",
            References.ITEM_STACK.in(arg0_m02e52188614285dd),
            V100.equipment(arg0_m02e52188614285dd)
         )
      );
      arg0_m02e52188614285dd.registerSimple(local2_1_m02e52188614285dd, "minecraft:dragon_fireball");
      registerThrowableProjectile(arg0_m02e52188614285dd, local2_1_m02e52188614285dd, "minecraft:egg");
      registerMob(arg0_m02e52188614285dd, local2_1_m02e52188614285dd, "minecraft:elder_guardian");
      arg0_m02e52188614285dd.registerSimple(local2_1_m02e52188614285dd, "minecraft:ender_crystal");
      registerMob(arg0_m02e52188614285dd, local2_1_m02e52188614285dd, "minecraft:ender_dragon");
      arg0_m02e52188614285dd.register(
         local2_1_m02e52188614285dd,
         "minecraft:enderman",
         arg1_made195398b4ad5a1 -> DSL.optionalFields("carried", References.BLOCK_NAME.in(arg0_m02e52188614285dd), V100.equipment(arg0_m02e52188614285dd))
      );
      registerMob(arg0_m02e52188614285dd, local2_1_m02e52188614285dd, "minecraft:endermite");
      registerThrowableProjectile(arg0_m02e52188614285dd, local2_1_m02e52188614285dd, "minecraft:ender_pearl");
      arg0_m02e52188614285dd.registerSimple(local2_1_m02e52188614285dd, "minecraft:eye_of_ender_signal");
      arg0_m02e52188614285dd.register(
         local2_1_m02e52188614285dd,
         "minecraft:falling_block",
         arg1_m2a17f268d1dd5d66 -> DSL.optionalFields(
            "Block", References.BLOCK_NAME.in(arg0_m02e52188614285dd), "TileEntityData", References.BLOCK_ENTITY.in(arg0_m02e52188614285dd)
         )
      );
      registerThrowableProjectile(arg0_m02e52188614285dd, local2_1_m02e52188614285dd, "minecraft:fireball");
      arg0_m02e52188614285dd.register(
         local2_1_m02e52188614285dd,
         "minecraft:fireworks_rocket",
         arg1_m4a0b8bcf0ac4a61e -> DSL.optionalFields("FireworksItem", References.ITEM_STACK.in(arg0_m02e52188614285dd))
      );
      arg0_m02e52188614285dd.register(
         local2_1_m02e52188614285dd,
         "minecraft:furnace_minecart",
         arg1_m3013f5741602859c -> DSL.optionalFields("DisplayTile", References.BLOCK_NAME.in(arg0_m02e52188614285dd))
      );
      registerMob(arg0_m02e52188614285dd, local2_1_m02e52188614285dd, "minecraft:ghast");
      registerMob(arg0_m02e52188614285dd, local2_1_m02e52188614285dd, "minecraft:giant");
      registerMob(arg0_m02e52188614285dd, local2_1_m02e52188614285dd, "minecraft:guardian");
      arg0_m02e52188614285dd.register(
         local2_1_m02e52188614285dd,
         "minecraft:hopper_minecart",
         arg1_m633051dd8c486a8e -> DSL.optionalFields(
            "DisplayTile", References.BLOCK_NAME.in(arg0_m02e52188614285dd), "Items", DSL.list(References.ITEM_STACK.in(arg0_m02e52188614285dd))
         )
      );
      arg0_m02e52188614285dd.register(
         local2_1_m02e52188614285dd,
         "minecraft:horse",
         arg1_m65231b39ec74f8bf -> DSL.optionalFields(
            "ArmorItem",
            References.ITEM_STACK.in(arg0_m02e52188614285dd),
            "SaddleItem",
            References.ITEM_STACK.in(arg0_m02e52188614285dd),
            V100.equipment(arg0_m02e52188614285dd)
         )
      );
      registerMob(arg0_m02e52188614285dd, local2_1_m02e52188614285dd, "minecraft:husk");
      arg0_m02e52188614285dd.register(
         local2_1_m02e52188614285dd, "minecraft:item", arg1_mc903c14867a7ac2b -> DSL.optionalFields("Item", References.ITEM_STACK.in(arg0_m02e52188614285dd))
      );
      arg0_m02e52188614285dd.register(
         local2_1_m02e52188614285dd,
         "minecraft:item_frame",
         arg1_m4beb4b1c2a5e2572 -> DSL.optionalFields("Item", References.ITEM_STACK.in(arg0_m02e52188614285dd))
      );
      arg0_m02e52188614285dd.registerSimple(local2_1_m02e52188614285dd, "minecraft:leash_knot");
      registerMob(arg0_m02e52188614285dd, local2_1_m02e52188614285dd, "minecraft:magma_cube");
      arg0_m02e52188614285dd.register(
         local2_1_m02e52188614285dd,
         "minecraft:minecart",
         arg1_mf85c07c50eaf63fa -> DSL.optionalFields("DisplayTile", References.BLOCK_NAME.in(arg0_m02e52188614285dd))
      );
      registerMob(arg0_m02e52188614285dd, local2_1_m02e52188614285dd, "minecraft:mooshroom");
      arg0_m02e52188614285dd.register(
         local2_1_m02e52188614285dd,
         "minecraft:mule",
         arg1_mf92e38f6c01421b6 -> DSL.optionalFields(
            "Items",
            DSL.list(References.ITEM_STACK.in(arg0_m02e52188614285dd)),
            "SaddleItem",
            References.ITEM_STACK.in(arg0_m02e52188614285dd),
            V100.equipment(arg0_m02e52188614285dd)
         )
      );
      registerMob(arg0_m02e52188614285dd, local2_1_m02e52188614285dd, "minecraft:ocelot");
      arg0_m02e52188614285dd.registerSimple(local2_1_m02e52188614285dd, "minecraft:painting");
      arg0_m02e52188614285dd.registerSimple(local2_1_m02e52188614285dd, "minecraft:parrot");
      registerMob(arg0_m02e52188614285dd, local2_1_m02e52188614285dd, "minecraft:pig");
      registerMob(arg0_m02e52188614285dd, local2_1_m02e52188614285dd, "minecraft:polar_bear");
      arg0_m02e52188614285dd.register(
         local2_1_m02e52188614285dd,
         "minecraft:potion",
         arg1_m001060fce6b90c42 -> DSL.optionalFields(
            "Potion", References.ITEM_STACK.in(arg0_m02e52188614285dd), "inTile", References.BLOCK_NAME.in(arg0_m02e52188614285dd)
         )
      );
      registerMob(arg0_m02e52188614285dd, local2_1_m02e52188614285dd, "minecraft:rabbit");
      registerMob(arg0_m02e52188614285dd, local2_1_m02e52188614285dd, "minecraft:sheep");
      registerMob(arg0_m02e52188614285dd, local2_1_m02e52188614285dd, "minecraft:shulker");
      arg0_m02e52188614285dd.registerSimple(local2_1_m02e52188614285dd, "minecraft:shulker_bullet");
      registerMob(arg0_m02e52188614285dd, local2_1_m02e52188614285dd, "minecraft:silverfish");
      registerMob(arg0_m02e52188614285dd, local2_1_m02e52188614285dd, "minecraft:skeleton");
      arg0_m02e52188614285dd.register(
         local2_1_m02e52188614285dd,
         "minecraft:skeleton_horse",
         arg1_m1907fd533df75ba6 -> DSL.optionalFields("SaddleItem", References.ITEM_STACK.in(arg0_m02e52188614285dd), V100.equipment(arg0_m02e52188614285dd))
      );
      registerMob(arg0_m02e52188614285dd, local2_1_m02e52188614285dd, "minecraft:slime");
      registerThrowableProjectile(arg0_m02e52188614285dd, local2_1_m02e52188614285dd, "minecraft:small_fireball");
      registerThrowableProjectile(arg0_m02e52188614285dd, local2_1_m02e52188614285dd, "minecraft:snowball");
      registerMob(arg0_m02e52188614285dd, local2_1_m02e52188614285dd, "minecraft:snowman");
      arg0_m02e52188614285dd.register(
         local2_1_m02e52188614285dd,
         "minecraft:spawner_minecart",
         arg1_m007867e588d3e68f -> DSL.optionalFields(
            "DisplayTile", References.BLOCK_NAME.in(arg0_m02e52188614285dd), References.UNTAGGED_SPAWNER.in(arg0_m02e52188614285dd)
         )
      );
      arg0_m02e52188614285dd.register(
         local2_1_m02e52188614285dd,
         "minecraft:spectral_arrow",
         arg1_md62ac60976d613d8 -> DSL.optionalFields("inTile", References.BLOCK_NAME.in(arg0_m02e52188614285dd))
      );
      registerMob(arg0_m02e52188614285dd, local2_1_m02e52188614285dd, "minecraft:spider");
      registerMob(arg0_m02e52188614285dd, local2_1_m02e52188614285dd, "minecraft:squid");
      registerMob(arg0_m02e52188614285dd, local2_1_m02e52188614285dd, "minecraft:stray");
      arg0_m02e52188614285dd.registerSimple(local2_1_m02e52188614285dd, "minecraft:tnt");
      arg0_m02e52188614285dd.register(
         local2_1_m02e52188614285dd,
         "minecraft:tnt_minecart",
         arg1_mb6d633834f1856cc -> DSL.optionalFields("DisplayTile", References.BLOCK_NAME.in(arg0_m02e52188614285dd))
      );
      arg0_m02e52188614285dd.register(
         local2_1_m02e52188614285dd,
         "minecraft:villager",
         arg1_mb850029cf4dfabed -> DSL.optionalFields(
            "Inventory",
            DSL.list(References.ITEM_STACK.in(arg0_m02e52188614285dd)),
            "Offers",
            DSL.optionalFields("Recipes", DSL.list(References.VILLAGER_TRADE.in(arg0_m02e52188614285dd))),
            V100.equipment(arg0_m02e52188614285dd)
         )
      );
      registerMob(arg0_m02e52188614285dd, local2_1_m02e52188614285dd, "minecraft:villager_golem");
      registerMob(arg0_m02e52188614285dd, local2_1_m02e52188614285dd, "minecraft:witch");
      registerMob(arg0_m02e52188614285dd, local2_1_m02e52188614285dd, "minecraft:wither");
      registerMob(arg0_m02e52188614285dd, local2_1_m02e52188614285dd, "minecraft:wither_skeleton");
      registerThrowableProjectile(arg0_m02e52188614285dd, local2_1_m02e52188614285dd, "minecraft:wither_skull");
      registerMob(arg0_m02e52188614285dd, local2_1_m02e52188614285dd, "minecraft:wolf");
      registerThrowableProjectile(arg0_m02e52188614285dd, local2_1_m02e52188614285dd, "minecraft:xp_bottle");
      arg0_m02e52188614285dd.registerSimple(local2_1_m02e52188614285dd, "minecraft:xp_orb");
      registerMob(arg0_m02e52188614285dd, local2_1_m02e52188614285dd, "minecraft:zombie");
      arg0_m02e52188614285dd.register(
         local2_1_m02e52188614285dd,
         "minecraft:zombie_horse",
         arg1_ma8e773297fc0b257 -> DSL.optionalFields("SaddleItem", References.ITEM_STACK.in(arg0_m02e52188614285dd), V100.equipment(arg0_m02e52188614285dd))
      );
      registerMob(arg0_m02e52188614285dd, local2_1_m02e52188614285dd, "minecraft:zombie_pigman");
      arg0_m02e52188614285dd.register(
         local2_1_m02e52188614285dd,
         "minecraft:zombie_villager",
         arg1_mde20eed2c3aeab72 -> DSL.optionalFields(
            "Offers", DSL.optionalFields("Recipes", DSL.list(References.VILLAGER_TRADE.in(arg0_m02e52188614285dd))), V100.equipment(arg0_m02e52188614285dd)
         )
      );
      arg0_m02e52188614285dd.registerSimple(local2_1_m02e52188614285dd, "minecraft:evocation_fangs");
      registerMob(arg0_m02e52188614285dd, local2_1_m02e52188614285dd, "minecraft:evocation_illager");
      arg0_m02e52188614285dd.registerSimple(local2_1_m02e52188614285dd, "minecraft:illusion_illager");
      arg0_m02e52188614285dd.register(
         local2_1_m02e52188614285dd,
         "minecraft:llama",
         arg1_mc53541378bc680bd -> DSL.optionalFields(
            "Items",
            DSL.list(References.ITEM_STACK.in(arg0_m02e52188614285dd)),
            "SaddleItem",
            References.ITEM_STACK.in(arg0_m02e52188614285dd),
            "DecorItem",
            References.ITEM_STACK.in(arg0_m02e52188614285dd),
            V100.equipment(arg0_m02e52188614285dd)
         )
      );
      arg0_m02e52188614285dd.registerSimple(local2_1_m02e52188614285dd, "minecraft:llama_spit");
      registerMob(arg0_m02e52188614285dd, local2_1_m02e52188614285dd, "minecraft:vex");
      registerMob(arg0_m02e52188614285dd, local2_1_m02e52188614285dd, "minecraft:vindication_illager");
      return local2_1_m02e52188614285dd;
   }

   public V705(int arg0_m11a875aadb353f28, Schema arg1_m11a875aadb353f28) {
      super(arg0_m11a875aadb353f28, arg1_m11a875aadb353f28);
   }

   protected static void registerThrowableProjectile(
      Schema arg0_m0dbd6ce417f521ac, Map<String, Supplier<TypeTemplate>> arg1_m0dbd6ce417f521ac, String arg2_m0dbd6ce417f521ac
   ) {
      arg0_m0dbd6ce417f521ac.register(
         arg1_m0dbd6ce417f521ac, arg2_m0dbd6ce417f521ac, () -> DSL.optionalFields("inTile", References.BLOCK_NAME.in(arg0_m0dbd6ce417f521ac))
      );
   }
}
