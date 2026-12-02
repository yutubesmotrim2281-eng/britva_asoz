package net.minecraft.util.datafix.schemas;

import com.google.common.collect.Maps;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import com.mojang.datafixers.types.templates.Hook.HookFunction;
import com.mojang.datafixers.util.Pair;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.fixes.References;

public class V1460 extends NamespacedSchema {
   @Override
   public Map<String, Supplier<TypeTemplate>> registerEntities(Schema arg0_m9f43c98815014076) {
      Map<String, Supplier<TypeTemplate>> local2_1_m9f43c98815014076 = Maps.newHashMap();
      arg0_m9f43c98815014076.register(
         local2_1_m9f43c98815014076,
         "minecraft:area_effect_cloud",
         arg1_m56808d3494252e59 -> DSL.optionalFields("Particle", References.PARTICLE.in(arg0_m9f43c98815014076))
      );
      registerMob(arg0_m9f43c98815014076, local2_1_m9f43c98815014076, "minecraft:armor_stand");
      arg0_m9f43c98815014076.register(
         local2_1_m9f43c98815014076,
         "minecraft:arrow",
         arg1_mb04fd18df7166686 -> DSL.optionalFields("inBlockState", References.BLOCK_STATE.in(arg0_m9f43c98815014076))
      );
      registerMob(arg0_m9f43c98815014076, local2_1_m9f43c98815014076, "minecraft:bat");
      registerMob(arg0_m9f43c98815014076, local2_1_m9f43c98815014076, "minecraft:blaze");
      arg0_m9f43c98815014076.registerSimple(local2_1_m9f43c98815014076, "minecraft:boat");
      registerMob(arg0_m9f43c98815014076, local2_1_m9f43c98815014076, "minecraft:cave_spider");
      arg0_m9f43c98815014076.register(
         local2_1_m9f43c98815014076,
         "minecraft:chest_minecart",
         arg1_me398de78c78a97ad -> DSL.optionalFields(
            "DisplayState", References.BLOCK_STATE.in(arg0_m9f43c98815014076), "Items", DSL.list(References.ITEM_STACK.in(arg0_m9f43c98815014076))
         )
      );
      registerMob(arg0_m9f43c98815014076, local2_1_m9f43c98815014076, "minecraft:chicken");
      arg0_m9f43c98815014076.register(
         local2_1_m9f43c98815014076,
         "minecraft:commandblock_minecart",
         arg1_m6db807ee17d3f48d -> DSL.optionalFields("DisplayState", References.BLOCK_STATE.in(arg0_m9f43c98815014076))
      );
      registerMob(arg0_m9f43c98815014076, local2_1_m9f43c98815014076, "minecraft:cow");
      registerMob(arg0_m9f43c98815014076, local2_1_m9f43c98815014076, "minecraft:creeper");
      arg0_m9f43c98815014076.register(
         local2_1_m9f43c98815014076,
         "minecraft:donkey",
         arg1_m55217313c01e671a -> DSL.optionalFields(
            "Items",
            DSL.list(References.ITEM_STACK.in(arg0_m9f43c98815014076)),
            "SaddleItem",
            References.ITEM_STACK.in(arg0_m9f43c98815014076),
            V100.equipment(arg0_m9f43c98815014076)
         )
      );
      arg0_m9f43c98815014076.registerSimple(local2_1_m9f43c98815014076, "minecraft:dragon_fireball");
      arg0_m9f43c98815014076.registerSimple(local2_1_m9f43c98815014076, "minecraft:egg");
      registerMob(arg0_m9f43c98815014076, local2_1_m9f43c98815014076, "minecraft:elder_guardian");
      arg0_m9f43c98815014076.registerSimple(local2_1_m9f43c98815014076, "minecraft:ender_crystal");
      registerMob(arg0_m9f43c98815014076, local2_1_m9f43c98815014076, "minecraft:ender_dragon");
      arg0_m9f43c98815014076.register(
         local2_1_m9f43c98815014076,
         "minecraft:enderman",
         arg1_m22931519b96216e9 -> DSL.optionalFields(
            "carriedBlockState", References.BLOCK_STATE.in(arg0_m9f43c98815014076), V100.equipment(arg0_m9f43c98815014076)
         )
      );
      registerMob(arg0_m9f43c98815014076, local2_1_m9f43c98815014076, "minecraft:endermite");
      arg0_m9f43c98815014076.registerSimple(local2_1_m9f43c98815014076, "minecraft:ender_pearl");
      arg0_m9f43c98815014076.registerSimple(local2_1_m9f43c98815014076, "minecraft:evocation_fangs");
      registerMob(arg0_m9f43c98815014076, local2_1_m9f43c98815014076, "minecraft:evocation_illager");
      arg0_m9f43c98815014076.registerSimple(local2_1_m9f43c98815014076, "minecraft:eye_of_ender_signal");
      arg0_m9f43c98815014076.register(
         local2_1_m9f43c98815014076,
         "minecraft:falling_block",
         arg1_m25c4dcbc0d5b86d6 -> DSL.optionalFields(
            "BlockState", References.BLOCK_STATE.in(arg0_m9f43c98815014076), "TileEntityData", References.BLOCK_ENTITY.in(arg0_m9f43c98815014076)
         )
      );
      arg0_m9f43c98815014076.registerSimple(local2_1_m9f43c98815014076, "minecraft:fireball");
      arg0_m9f43c98815014076.register(
         local2_1_m9f43c98815014076,
         "minecraft:fireworks_rocket",
         arg1_m2952688ce743e15c -> DSL.optionalFields("FireworksItem", References.ITEM_STACK.in(arg0_m9f43c98815014076))
      );
      arg0_m9f43c98815014076.register(
         local2_1_m9f43c98815014076,
         "minecraft:furnace_minecart",
         arg1_mc7522c6e65ee682f -> DSL.optionalFields("DisplayState", References.BLOCK_STATE.in(arg0_m9f43c98815014076))
      );
      registerMob(arg0_m9f43c98815014076, local2_1_m9f43c98815014076, "minecraft:ghast");
      registerMob(arg0_m9f43c98815014076, local2_1_m9f43c98815014076, "minecraft:giant");
      registerMob(arg0_m9f43c98815014076, local2_1_m9f43c98815014076, "minecraft:guardian");
      arg0_m9f43c98815014076.register(
         local2_1_m9f43c98815014076,
         "minecraft:hopper_minecart",
         arg1_m1d60896d22741864 -> DSL.optionalFields(
            "DisplayState", References.BLOCK_STATE.in(arg0_m9f43c98815014076), "Items", DSL.list(References.ITEM_STACK.in(arg0_m9f43c98815014076))
         )
      );
      arg0_m9f43c98815014076.register(
         local2_1_m9f43c98815014076,
         "minecraft:horse",
         arg1_mf4b0cf2094606b9d -> DSL.optionalFields(
            "ArmorItem",
            References.ITEM_STACK.in(arg0_m9f43c98815014076),
            "SaddleItem",
            References.ITEM_STACK.in(arg0_m9f43c98815014076),
            V100.equipment(arg0_m9f43c98815014076)
         )
      );
      registerMob(arg0_m9f43c98815014076, local2_1_m9f43c98815014076, "minecraft:husk");
      arg0_m9f43c98815014076.registerSimple(local2_1_m9f43c98815014076, "minecraft:illusion_illager");
      arg0_m9f43c98815014076.register(
         local2_1_m9f43c98815014076, "minecraft:item", arg1_m1d75db3b99f95230 -> DSL.optionalFields("Item", References.ITEM_STACK.in(arg0_m9f43c98815014076))
      );
      arg0_m9f43c98815014076.register(
         local2_1_m9f43c98815014076,
         "minecraft:item_frame",
         arg1_m5366cef91b02e308 -> DSL.optionalFields("Item", References.ITEM_STACK.in(arg0_m9f43c98815014076))
      );
      arg0_m9f43c98815014076.registerSimple(local2_1_m9f43c98815014076, "minecraft:leash_knot");
      arg0_m9f43c98815014076.register(
         local2_1_m9f43c98815014076,
         "minecraft:llama",
         arg1_m5baf4984358f7556 -> DSL.optionalFields(
            "Items",
            DSL.list(References.ITEM_STACK.in(arg0_m9f43c98815014076)),
            "SaddleItem",
            References.ITEM_STACK.in(arg0_m9f43c98815014076),
            "DecorItem",
            References.ITEM_STACK.in(arg0_m9f43c98815014076),
            V100.equipment(arg0_m9f43c98815014076)
         )
      );
      arg0_m9f43c98815014076.registerSimple(local2_1_m9f43c98815014076, "minecraft:llama_spit");
      registerMob(arg0_m9f43c98815014076, local2_1_m9f43c98815014076, "minecraft:magma_cube");
      arg0_m9f43c98815014076.register(
         local2_1_m9f43c98815014076,
         "minecraft:minecart",
         arg1_m6568192c075d84a6 -> DSL.optionalFields("DisplayState", References.BLOCK_STATE.in(arg0_m9f43c98815014076))
      );
      registerMob(arg0_m9f43c98815014076, local2_1_m9f43c98815014076, "minecraft:mooshroom");
      arg0_m9f43c98815014076.register(
         local2_1_m9f43c98815014076,
         "minecraft:mule",
         arg1_mf48b174846a00faa -> DSL.optionalFields(
            "Items",
            DSL.list(References.ITEM_STACK.in(arg0_m9f43c98815014076)),
            "SaddleItem",
            References.ITEM_STACK.in(arg0_m9f43c98815014076),
            V100.equipment(arg0_m9f43c98815014076)
         )
      );
      registerMob(arg0_m9f43c98815014076, local2_1_m9f43c98815014076, "minecraft:ocelot");
      arg0_m9f43c98815014076.registerSimple(local2_1_m9f43c98815014076, "minecraft:painting");
      arg0_m9f43c98815014076.registerSimple(local2_1_m9f43c98815014076, "minecraft:parrot");
      registerMob(arg0_m9f43c98815014076, local2_1_m9f43c98815014076, "minecraft:pig");
      registerMob(arg0_m9f43c98815014076, local2_1_m9f43c98815014076, "minecraft:polar_bear");
      arg0_m9f43c98815014076.register(
         local2_1_m9f43c98815014076,
         "minecraft:potion",
         arg1_mf3c6ac9bcbcaf2bc -> DSL.optionalFields("Potion", References.ITEM_STACK.in(arg0_m9f43c98815014076))
      );
      registerMob(arg0_m9f43c98815014076, local2_1_m9f43c98815014076, "minecraft:rabbit");
      registerMob(arg0_m9f43c98815014076, local2_1_m9f43c98815014076, "minecraft:sheep");
      registerMob(arg0_m9f43c98815014076, local2_1_m9f43c98815014076, "minecraft:shulker");
      arg0_m9f43c98815014076.registerSimple(local2_1_m9f43c98815014076, "minecraft:shulker_bullet");
      registerMob(arg0_m9f43c98815014076, local2_1_m9f43c98815014076, "minecraft:silverfish");
      registerMob(arg0_m9f43c98815014076, local2_1_m9f43c98815014076, "minecraft:skeleton");
      arg0_m9f43c98815014076.register(
         local2_1_m9f43c98815014076,
         "minecraft:skeleton_horse",
         arg1_m03a10016ad9a3ed5 -> DSL.optionalFields("SaddleItem", References.ITEM_STACK.in(arg0_m9f43c98815014076), V100.equipment(arg0_m9f43c98815014076))
      );
      registerMob(arg0_m9f43c98815014076, local2_1_m9f43c98815014076, "minecraft:slime");
      arg0_m9f43c98815014076.registerSimple(local2_1_m9f43c98815014076, "minecraft:small_fireball");
      arg0_m9f43c98815014076.registerSimple(local2_1_m9f43c98815014076, "minecraft:snowball");
      registerMob(arg0_m9f43c98815014076, local2_1_m9f43c98815014076, "minecraft:snowman");
      arg0_m9f43c98815014076.register(
         local2_1_m9f43c98815014076,
         "minecraft:spawner_minecart",
         arg1_m593a7deef5a783b9 -> DSL.optionalFields(
            "DisplayState", References.BLOCK_STATE.in(arg0_m9f43c98815014076), References.UNTAGGED_SPAWNER.in(arg0_m9f43c98815014076)
         )
      );
      arg0_m9f43c98815014076.register(
         local2_1_m9f43c98815014076,
         "minecraft:spectral_arrow",
         arg1_m71896e91c9a59111 -> DSL.optionalFields("inBlockState", References.BLOCK_STATE.in(arg0_m9f43c98815014076))
      );
      registerMob(arg0_m9f43c98815014076, local2_1_m9f43c98815014076, "minecraft:spider");
      registerMob(arg0_m9f43c98815014076, local2_1_m9f43c98815014076, "minecraft:squid");
      registerMob(arg0_m9f43c98815014076, local2_1_m9f43c98815014076, "minecraft:stray");
      arg0_m9f43c98815014076.registerSimple(local2_1_m9f43c98815014076, "minecraft:tnt");
      arg0_m9f43c98815014076.register(
         local2_1_m9f43c98815014076,
         "minecraft:tnt_minecart",
         arg1_mae1bd259df66283c -> DSL.optionalFields("DisplayState", References.BLOCK_STATE.in(arg0_m9f43c98815014076))
      );
      registerMob(arg0_m9f43c98815014076, local2_1_m9f43c98815014076, "minecraft:vex");
      arg0_m9f43c98815014076.register(
         local2_1_m9f43c98815014076,
         "minecraft:villager",
         arg1_me42d70021957f123 -> DSL.optionalFields(
            "Inventory",
            DSL.list(References.ITEM_STACK.in(arg0_m9f43c98815014076)),
            "Offers",
            DSL.optionalFields("Recipes", DSL.list(References.VILLAGER_TRADE.in(arg0_m9f43c98815014076))),
            V100.equipment(arg0_m9f43c98815014076)
         )
      );
      registerMob(arg0_m9f43c98815014076, local2_1_m9f43c98815014076, "minecraft:villager_golem");
      registerMob(arg0_m9f43c98815014076, local2_1_m9f43c98815014076, "minecraft:vindication_illager");
      registerMob(arg0_m9f43c98815014076, local2_1_m9f43c98815014076, "minecraft:witch");
      registerMob(arg0_m9f43c98815014076, local2_1_m9f43c98815014076, "minecraft:wither");
      registerMob(arg0_m9f43c98815014076, local2_1_m9f43c98815014076, "minecraft:wither_skeleton");
      arg0_m9f43c98815014076.registerSimple(local2_1_m9f43c98815014076, "minecraft:wither_skull");
      registerMob(arg0_m9f43c98815014076, local2_1_m9f43c98815014076, "minecraft:wolf");
      arg0_m9f43c98815014076.registerSimple(local2_1_m9f43c98815014076, "minecraft:xp_bottle");
      arg0_m9f43c98815014076.registerSimple(local2_1_m9f43c98815014076, "minecraft:xp_orb");
      registerMob(arg0_m9f43c98815014076, local2_1_m9f43c98815014076, "minecraft:zombie");
      arg0_m9f43c98815014076.register(
         local2_1_m9f43c98815014076,
         "minecraft:zombie_horse",
         arg1_m9c386ffcda288411 -> DSL.optionalFields("SaddleItem", References.ITEM_STACK.in(arg0_m9f43c98815014076), V100.equipment(arg0_m9f43c98815014076))
      );
      registerMob(arg0_m9f43c98815014076, local2_1_m9f43c98815014076, "minecraft:zombie_pigman");
      arg0_m9f43c98815014076.register(
         local2_1_m9f43c98815014076,
         "minecraft:zombie_villager",
         arg1_mc4c3533dab830bee -> DSL.optionalFields(
            "Offers", DSL.optionalFields("Recipes", DSL.list(References.VILLAGER_TRADE.in(arg0_m9f43c98815014076))), V100.equipment(arg0_m9f43c98815014076)
         )
      );
      return local2_1_m9f43c98815014076;
   }

   protected static void registerInventory(
      Schema arg0_m39e21beeadb71149, Map<String, Supplier<TypeTemplate>> arg1_m39e21beeadb71149, String arg2_m39e21beeadb71149
   ) {
      arg0_m39e21beeadb71149.register(
         arg1_m39e21beeadb71149, arg2_m39e21beeadb71149, () -> DSL.optionalFields("Items", DSL.list(References.ITEM_STACK.in(arg0_m39e21beeadb71149)))
      );
   }

   protected static void registerMob(Schema arg0_m0cd099be64b0618b, Map<String, Supplier<TypeTemplate>> arg1_m0cd099be64b0618b, String arg2_m0cd099be64b0618b) {
      arg0_m0cd099be64b0618b.register(arg1_m0cd099be64b0618b, arg2_m0cd099be64b0618b, () -> V100.equipment(arg0_m0cd099be64b0618b));
   }

   @Override
   public Map<String, Supplier<TypeTemplate>> registerBlockEntities(Schema arg0_mfc231d30a21e8355) {
      Map<String, Supplier<TypeTemplate>> local2_1_mfc231d30a21e8355 = Maps.newHashMap();
      registerInventory(arg0_mfc231d30a21e8355, local2_1_mfc231d30a21e8355, "minecraft:furnace");
      registerInventory(arg0_mfc231d30a21e8355, local2_1_mfc231d30a21e8355, "minecraft:chest");
      registerInventory(arg0_mfc231d30a21e8355, local2_1_mfc231d30a21e8355, "minecraft:trapped_chest");
      arg0_mfc231d30a21e8355.registerSimple(local2_1_mfc231d30a21e8355, "minecraft:ender_chest");
      arg0_mfc231d30a21e8355.register(
         local2_1_mfc231d30a21e8355,
         "minecraft:jukebox",
         arg1_m686d7fb8f9b289a3 -> DSL.optionalFields("RecordItem", References.ITEM_STACK.in(arg0_mfc231d30a21e8355))
      );
      registerInventory(arg0_mfc231d30a21e8355, local2_1_mfc231d30a21e8355, "minecraft:dispenser");
      registerInventory(arg0_mfc231d30a21e8355, local2_1_mfc231d30a21e8355, "minecraft:dropper");
      arg0_mfc231d30a21e8355.registerSimple(local2_1_mfc231d30a21e8355, "minecraft:sign");
      arg0_mfc231d30a21e8355.register(
         local2_1_mfc231d30a21e8355, "minecraft:mob_spawner", arg1_medecfb35d1653844 -> References.UNTAGGED_SPAWNER.in(arg0_mfc231d30a21e8355)
      );
      arg0_mfc231d30a21e8355.register(
         local2_1_mfc231d30a21e8355,
         "minecraft:piston",
         arg1_m610e805436b34a54 -> DSL.optionalFields("blockState", References.BLOCK_STATE.in(arg0_mfc231d30a21e8355))
      );
      registerInventory(arg0_mfc231d30a21e8355, local2_1_mfc231d30a21e8355, "minecraft:brewing_stand");
      arg0_mfc231d30a21e8355.registerSimple(local2_1_mfc231d30a21e8355, "minecraft:enchanting_table");
      arg0_mfc231d30a21e8355.registerSimple(local2_1_mfc231d30a21e8355, "minecraft:end_portal");
      arg0_mfc231d30a21e8355.registerSimple(local2_1_mfc231d30a21e8355, "minecraft:beacon");
      arg0_mfc231d30a21e8355.registerSimple(local2_1_mfc231d30a21e8355, "minecraft:skull");
      arg0_mfc231d30a21e8355.registerSimple(local2_1_mfc231d30a21e8355, "minecraft:daylight_detector");
      registerInventory(arg0_mfc231d30a21e8355, local2_1_mfc231d30a21e8355, "minecraft:hopper");
      arg0_mfc231d30a21e8355.registerSimple(local2_1_mfc231d30a21e8355, "minecraft:comparator");
      arg0_mfc231d30a21e8355.registerSimple(local2_1_mfc231d30a21e8355, "minecraft:banner");
      arg0_mfc231d30a21e8355.registerSimple(local2_1_mfc231d30a21e8355, "minecraft:structure_block");
      arg0_mfc231d30a21e8355.registerSimple(local2_1_mfc231d30a21e8355, "minecraft:end_gateway");
      arg0_mfc231d30a21e8355.registerSimple(local2_1_mfc231d30a21e8355, "minecraft:command_block");
      registerInventory(arg0_mfc231d30a21e8355, local2_1_mfc231d30a21e8355, "minecraft:shulker_box");
      arg0_mfc231d30a21e8355.registerSimple(local2_1_mfc231d30a21e8355, "minecraft:bed");
      return local2_1_mfc231d30a21e8355;
   }

   @Override
   public void registerTypes(
      Schema arg0_m86d8a22d16742019, Map<String, Supplier<TypeTemplate>> arg1_m86d8a22d16742019, Map<String, Supplier<TypeTemplate>> arg2_m86d8a22d16742019
   ) {
      arg0_m86d8a22d16742019.registerType(false, References.LEVEL, DSL::remainder);
      arg0_m86d8a22d16742019.registerType(false, References.RECIPE, () -> DSL.constType(namespacedString()));
      arg0_m86d8a22d16742019.registerType(
         false,
         References.PLAYER,
         () -> DSL.optionalFields(
            Pair.of("RootVehicle", DSL.optionalFields("Entity", References.ENTITY_TREE.in(arg0_m86d8a22d16742019))),
            Pair.of("ender_pearls", DSL.list(References.ENTITY_TREE.in(arg0_m86d8a22d16742019))),
            Pair.of("Inventory", DSL.list(References.ITEM_STACK.in(arg0_m86d8a22d16742019))),
            Pair.of("EnderItems", DSL.list(References.ITEM_STACK.in(arg0_m86d8a22d16742019))),
            Pair.of("ShoulderEntityLeft", References.ENTITY_TREE.in(arg0_m86d8a22d16742019)),
            Pair.of("ShoulderEntityRight", References.ENTITY_TREE.in(arg0_m86d8a22d16742019)),
            Pair.of(
               "recipeBook",
               DSL.optionalFields(
                  "recipes", DSL.list(References.RECIPE.in(arg0_m86d8a22d16742019)), "toBeDisplayed", DSL.list(References.RECIPE.in(arg0_m86d8a22d16742019))
               )
            )
         )
      );
      arg0_m86d8a22d16742019.registerType(
         false,
         References.CHUNK,
         () -> DSL.fields(
            "Level",
            DSL.optionalFields(
               "Entities",
               DSL.list(References.ENTITY_TREE.in(arg0_m86d8a22d16742019)),
               "TileEntities",
               DSL.list(DSL.or(References.BLOCK_ENTITY.in(arg0_m86d8a22d16742019), DSL.remainder())),
               "TileTicks",
               DSL.list(DSL.fields("i", References.BLOCK_NAME.in(arg0_m86d8a22d16742019))),
               "Sections",
               DSL.list(DSL.optionalFields("Palette", DSL.list(References.BLOCK_STATE.in(arg0_m86d8a22d16742019))))
            )
         )
      );
      arg0_m86d8a22d16742019.registerType(
         true,
         References.BLOCK_ENTITY,
         () -> DSL.optionalFields(
            "components", References.DATA_COMPONENTS.in(arg0_m86d8a22d16742019), DSL.taggedChoiceLazy("id", namespacedString(), arg2_m86d8a22d16742019)
         )
      );
      arg0_m86d8a22d16742019.registerType(
         true,
         References.ENTITY_TREE,
         () -> DSL.optionalFields("Passengers", DSL.list(References.ENTITY_TREE.in(arg0_m86d8a22d16742019)), References.ENTITY.in(arg0_m86d8a22d16742019))
      );
      arg0_m86d8a22d16742019.registerType(true, References.ENTITY, () -> DSL.taggedChoiceLazy("id", namespacedString(), arg1_m86d8a22d16742019));
      arg0_m86d8a22d16742019.registerType(
         true,
         References.ITEM_STACK,
         () -> DSL.hook(
            DSL.optionalFields(
               "id",
               References.ITEM_NAME.in(arg0_m86d8a22d16742019),
               "tag",
               DSL.optionalFields(
                  Pair.of("EntityTag", References.ENTITY_TREE.in(arg0_m86d8a22d16742019)),
                  Pair.of("BlockEntityTag", References.BLOCK_ENTITY.in(arg0_m86d8a22d16742019)),
                  Pair.of("CanDestroy", DSL.list(References.BLOCK_NAME.in(arg0_m86d8a22d16742019))),
                  Pair.of("CanPlaceOn", DSL.list(References.BLOCK_NAME.in(arg0_m86d8a22d16742019))),
                  Pair.of("Items", DSL.list(References.ITEM_STACK.in(arg0_m86d8a22d16742019))),
                  Pair.of("ChargedProjectiles", DSL.list(References.ITEM_STACK.in(arg0_m86d8a22d16742019)))
               )
            ),
            V705.ADD_NAMES,
            HookFunction.IDENTITY
         )
      );
      arg0_m86d8a22d16742019.registerType(false, References.HOTBAR, () -> DSL.compoundList(DSL.list(References.ITEM_STACK.in(arg0_m86d8a22d16742019))));
      arg0_m86d8a22d16742019.registerType(false, References.OPTIONS, DSL::remainder);
      arg0_m86d8a22d16742019.registerType(
         false,
         References.STRUCTURE,
         () -> DSL.optionalFields(
            "entities",
            DSL.list(DSL.optionalFields("nbt", References.ENTITY_TREE.in(arg0_m86d8a22d16742019))),
            "blocks",
            DSL.list(DSL.optionalFields("nbt", References.BLOCK_ENTITY.in(arg0_m86d8a22d16742019))),
            "palette",
            DSL.list(References.BLOCK_STATE.in(arg0_m86d8a22d16742019))
         )
      );
      arg0_m86d8a22d16742019.registerType(false, References.BLOCK_NAME, () -> DSL.constType(namespacedString()));
      arg0_m86d8a22d16742019.registerType(false, References.ITEM_NAME, () -> DSL.constType(namespacedString()));
      arg0_m86d8a22d16742019.registerType(false, References.BLOCK_STATE, DSL::remainder);
      arg0_m86d8a22d16742019.registerType(false, References.FLAT_BLOCK_STATE, DSL::remainder);
      Supplier<TypeTemplate> local4_1_m86d8a22d16742019 = () -> DSL.compoundList(References.ITEM_NAME.in(arg0_m86d8a22d16742019), DSL.constType(DSL.intType()));
      arg0_m86d8a22d16742019.registerType(
         false,
         References.STATS,
         () -> DSL.optionalFields(
            "stats",
            DSL.optionalFields(
               Pair.of("minecraft:mined", DSL.compoundList(References.BLOCK_NAME.in(arg0_m86d8a22d16742019), DSL.constType(DSL.intType()))),
               Pair.of("minecraft:crafted", local4_1_m86d8a22d16742019.get()),
               Pair.of("minecraft:used", local4_1_m86d8a22d16742019.get()),
               Pair.of("minecraft:broken", local4_1_m86d8a22d16742019.get()),
               Pair.of("minecraft:picked_up", local4_1_m86d8a22d16742019.get()),
               Pair.of("minecraft:dropped", local4_1_m86d8a22d16742019.get()),
               Pair.of("minecraft:killed", DSL.compoundList(References.ENTITY_NAME.in(arg0_m86d8a22d16742019), DSL.constType(DSL.intType()))),
               Pair.of("minecraft:killed_by", DSL.compoundList(References.ENTITY_NAME.in(arg0_m86d8a22d16742019), DSL.constType(DSL.intType()))),
               Pair.of("minecraft:custom", DSL.compoundList(DSL.constType(namespacedString()), DSL.constType(DSL.intType())))
            )
         )
      );
      arg0_m86d8a22d16742019.registerType(false, References.SAVED_DATA_COMMAND_STORAGE, DSL::remainder);
      arg0_m86d8a22d16742019.registerType(false, References.SAVED_DATA_FORCED_CHUNKS, DSL::remainder);
      arg0_m86d8a22d16742019.registerType(false, References.SAVED_DATA_MAP_DATA, DSL::remainder);
      arg0_m86d8a22d16742019.registerType(false, References.SAVED_DATA_MAP_INDEX, DSL::remainder);
      arg0_m86d8a22d16742019.registerType(false, References.SAVED_DATA_RAIDS, DSL::remainder);
      arg0_m86d8a22d16742019.registerType(false, References.SAVED_DATA_RANDOM_SEQUENCES, DSL::remainder);
      arg0_m86d8a22d16742019.registerType(
         false,
         References.SAVED_DATA_SCOREBOARD,
         () -> DSL.optionalFields(
            "data",
            DSL.optionalFields(
               "Objectives", DSL.list(References.OBJECTIVE.in(arg0_m86d8a22d16742019)), "Teams", DSL.list(References.TEAM.in(arg0_m86d8a22d16742019))
            )
         )
      );
      arg0_m86d8a22d16742019.registerType(
         false,
         References.SAVED_DATA_STRUCTURE_FEATURE_INDICES,
         () -> DSL.optionalFields("data", DSL.optionalFields("Features", DSL.compoundList(References.STRUCTURE_FEATURE.in(arg0_m86d8a22d16742019))))
      );
      arg0_m86d8a22d16742019.registerType(false, References.STRUCTURE_FEATURE, DSL::remainder);
      Map<String, Supplier<TypeTemplate>> local5_2_m86d8a22d16742019 = V1451_6.createCriterionTypes(arg0_m86d8a22d16742019);
      arg0_m86d8a22d16742019.registerType(
         false,
         References.OBJECTIVE,
         () -> DSL.hook(
            DSL.optionalFields("CriteriaType", DSL.taggedChoiceLazy("type", DSL.string(), local5_2_m86d8a22d16742019)),
            V1451_6.UNPACK_OBJECTIVE_ID,
            V1451_6.REPACK_OBJECTIVE_ID
         )
      );
      arg0_m86d8a22d16742019.registerType(false, References.TEAM, DSL::remainder);
      arg0_m86d8a22d16742019.registerType(
         true,
         References.UNTAGGED_SPAWNER,
         () -> DSL.optionalFields(
            "SpawnPotentials",
            DSL.list(DSL.fields("Entity", References.ENTITY_TREE.in(arg0_m86d8a22d16742019))),
            "SpawnData",
            References.ENTITY_TREE.in(arg0_m86d8a22d16742019)
         )
      );
      arg0_m86d8a22d16742019.registerType(
         false,
         References.ADVANCEMENTS,
         () -> DSL.optionalFields(
            "minecraft:adventure/adventuring_time",
            DSL.optionalFields("criteria", DSL.compoundList(References.BIOME.in(arg0_m86d8a22d16742019), DSL.constType(DSL.string()))),
            "minecraft:adventure/kill_a_mob",
            DSL.optionalFields("criteria", DSL.compoundList(References.ENTITY_NAME.in(arg0_m86d8a22d16742019), DSL.constType(DSL.string()))),
            "minecraft:adventure/kill_all_mobs",
            DSL.optionalFields("criteria", DSL.compoundList(References.ENTITY_NAME.in(arg0_m86d8a22d16742019), DSL.constType(DSL.string()))),
            "minecraft:husbandry/bred_all_animals",
            DSL.optionalFields("criteria", DSL.compoundList(References.ENTITY_NAME.in(arg0_m86d8a22d16742019), DSL.constType(DSL.string())))
         )
      );
      arg0_m86d8a22d16742019.registerType(false, References.BIOME, () -> DSL.constType(namespacedString()));
      arg0_m86d8a22d16742019.registerType(false, References.ENTITY_NAME, () -> DSL.constType(namespacedString()));
      arg0_m86d8a22d16742019.registerType(false, References.POI_CHUNK, DSL::remainder);
      arg0_m86d8a22d16742019.registerType(false, References.WORLD_GEN_SETTINGS, DSL::remainder);
      arg0_m86d8a22d16742019.registerType(
         false, References.ENTITY_CHUNK, () -> DSL.optionalFields("Entities", DSL.list(References.ENTITY_TREE.in(arg0_m86d8a22d16742019)))
      );
      arg0_m86d8a22d16742019.registerType(true, References.DATA_COMPONENTS, DSL::remainder);
      arg0_m86d8a22d16742019.registerType(
         true,
         References.VILLAGER_TRADE,
         () -> DSL.optionalFields(
            "buy",
            References.ITEM_STACK.in(arg0_m86d8a22d16742019),
            "buyB",
            References.ITEM_STACK.in(arg0_m86d8a22d16742019),
            "sell",
            References.ITEM_STACK.in(arg0_m86d8a22d16742019)
         )
      );
      arg0_m86d8a22d16742019.registerType(true, References.PARTICLE, () -> DSL.constType(DSL.string()));
   }

   public V1460(int arg0_mcc75a4e3b39579d4, Schema arg1_mcc75a4e3b39579d4) {
      super(arg0_mcc75a4e3b39579d4, arg1_mcc75a4e3b39579d4);
   }
}
