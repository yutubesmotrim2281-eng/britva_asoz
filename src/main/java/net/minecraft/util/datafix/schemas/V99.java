package net.minecraft.util.datafix.schemas;

import com.google.common.collect.Maps;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import com.mojang.datafixers.types.templates.Hook.HookFunction;
import com.mojang.datafixers.util.Pair;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.DynamicOps;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.fixes.References;
import org.slf4j.Logger;

public class V99 extends Schema {
   private static final Logger LOGGER = LogUtils.getLogger();
   static final Map<String, String> ITEM_TO_BLOCKENTITY = DataFixUtils.make(Maps.newHashMap(), arg0_m7ee93a2f77dbc8ef -> {
      arg0_m7ee93a2f77dbc8ef.put("minecraft:furnace", "Furnace");
      arg0_m7ee93a2f77dbc8ef.put("minecraft:lit_furnace", "Furnace");
      arg0_m7ee93a2f77dbc8ef.put("minecraft:chest", "Chest");
      arg0_m7ee93a2f77dbc8ef.put("minecraft:trapped_chest", "Chest");
      arg0_m7ee93a2f77dbc8ef.put("minecraft:ender_chest", "EnderChest");
      arg0_m7ee93a2f77dbc8ef.put("minecraft:jukebox", "RecordPlayer");
      arg0_m7ee93a2f77dbc8ef.put("minecraft:dispenser", "Trap");
      arg0_m7ee93a2f77dbc8ef.put("minecraft:dropper", "Dropper");
      arg0_m7ee93a2f77dbc8ef.put("minecraft:sign", "Sign");
      arg0_m7ee93a2f77dbc8ef.put("minecraft:mob_spawner", "MobSpawner");
      arg0_m7ee93a2f77dbc8ef.put("minecraft:noteblock", "Music");
      arg0_m7ee93a2f77dbc8ef.put("minecraft:brewing_stand", "Cauldron");
      arg0_m7ee93a2f77dbc8ef.put("minecraft:enhanting_table", "EnchantTable");
      arg0_m7ee93a2f77dbc8ef.put("minecraft:command_block", "CommandBlock");
      arg0_m7ee93a2f77dbc8ef.put("minecraft:beacon", "Beacon");
      arg0_m7ee93a2f77dbc8ef.put("minecraft:skull", "Skull");
      arg0_m7ee93a2f77dbc8ef.put("minecraft:daylight_detector", "DLDetector");
      arg0_m7ee93a2f77dbc8ef.put("minecraft:hopper", "Hopper");
      arg0_m7ee93a2f77dbc8ef.put("minecraft:banner", "Banner");
      arg0_m7ee93a2f77dbc8ef.put("minecraft:flower_pot", "FlowerPot");
      arg0_m7ee93a2f77dbc8ef.put("minecraft:repeating_command_block", "CommandBlock");
      arg0_m7ee93a2f77dbc8ef.put("minecraft:chain_command_block", "CommandBlock");
      arg0_m7ee93a2f77dbc8ef.put("minecraft:standing_sign", "Sign");
      arg0_m7ee93a2f77dbc8ef.put("minecraft:wall_sign", "Sign");
      arg0_m7ee93a2f77dbc8ef.put("minecraft:piston_head", "Piston");
      arg0_m7ee93a2f77dbc8ef.put("minecraft:daylight_detector_inverted", "DLDetector");
      arg0_m7ee93a2f77dbc8ef.put("minecraft:unpowered_comparator", "Comparator");
      arg0_m7ee93a2f77dbc8ef.put("minecraft:powered_comparator", "Comparator");
      arg0_m7ee93a2f77dbc8ef.put("minecraft:wall_banner", "Banner");
      arg0_m7ee93a2f77dbc8ef.put("minecraft:standing_banner", "Banner");
      arg0_m7ee93a2f77dbc8ef.put("minecraft:structure_block", "Structure");
      arg0_m7ee93a2f77dbc8ef.put("minecraft:end_portal", "Airportal");
      arg0_m7ee93a2f77dbc8ef.put("minecraft:end_gateway", "EndGateway");
      arg0_m7ee93a2f77dbc8ef.put("minecraft:shield", "Banner");
   });
   public static final Map<String, String> ITEM_TO_ENTITY = Map.of("minecraft:armor_stand", "ArmorStand", "minecraft:painting", "Painting");
   protected static final HookFunction ADD_NAMES = new HookFunction() {
      @Override
      public <T> T apply(DynamicOps<T> var1, T var2) {
         return V99.addNames(new Dynamic<>(var1, (T)var2), V99.ITEM_TO_BLOCKENTITY, V99.ITEM_TO_ENTITY);
      }
   };

   protected static void registerInventory(
      Schema arg0_mcdfb7f12e7ad5729, Map<String, Supplier<TypeTemplate>> arg1_mcdfb7f12e7ad5729, String arg2_mcdfb7f12e7ad5729
   ) {
      arg0_mcdfb7f12e7ad5729.register(
         arg1_mcdfb7f12e7ad5729, arg2_mcdfb7f12e7ad5729, () -> DSL.optionalFields("Items", DSL.list(References.ITEM_STACK.in(arg0_mcdfb7f12e7ad5729)))
      );
   }

   @Override
   public Map<String, Supplier<TypeTemplate>> registerBlockEntities(Schema arg0_mf89675e641c908f6) {
      Map<String, Supplier<TypeTemplate>> local2_1_mf89675e641c908f6 = Maps.newHashMap();
      registerInventory(arg0_mf89675e641c908f6, local2_1_mf89675e641c908f6, "Furnace");
      registerInventory(arg0_mf89675e641c908f6, local2_1_mf89675e641c908f6, "Chest");
      arg0_mf89675e641c908f6.registerSimple(local2_1_mf89675e641c908f6, "EnderChest");
      arg0_mf89675e641c908f6.register(
         local2_1_mf89675e641c908f6,
         "RecordPlayer",
         arg1_mb3cbc0830182a08b -> DSL.optionalFields("RecordItem", References.ITEM_STACK.in(arg0_mf89675e641c908f6))
      );
      registerInventory(arg0_mf89675e641c908f6, local2_1_mf89675e641c908f6, "Trap");
      registerInventory(arg0_mf89675e641c908f6, local2_1_mf89675e641c908f6, "Dropper");
      arg0_mf89675e641c908f6.registerSimple(local2_1_mf89675e641c908f6, "Sign");
      arg0_mf89675e641c908f6.register(
         local2_1_mf89675e641c908f6, "MobSpawner", arg1_med034180ee94db65 -> References.UNTAGGED_SPAWNER.in(arg0_mf89675e641c908f6)
      );
      arg0_mf89675e641c908f6.registerSimple(local2_1_mf89675e641c908f6, "Music");
      arg0_mf89675e641c908f6.registerSimple(local2_1_mf89675e641c908f6, "Piston");
      registerInventory(arg0_mf89675e641c908f6, local2_1_mf89675e641c908f6, "Cauldron");
      arg0_mf89675e641c908f6.registerSimple(local2_1_mf89675e641c908f6, "EnchantTable");
      arg0_mf89675e641c908f6.registerSimple(local2_1_mf89675e641c908f6, "Airportal");
      arg0_mf89675e641c908f6.registerSimple(local2_1_mf89675e641c908f6, "Control");
      arg0_mf89675e641c908f6.registerSimple(local2_1_mf89675e641c908f6, "Beacon");
      arg0_mf89675e641c908f6.registerSimple(local2_1_mf89675e641c908f6, "Skull");
      arg0_mf89675e641c908f6.registerSimple(local2_1_mf89675e641c908f6, "DLDetector");
      registerInventory(arg0_mf89675e641c908f6, local2_1_mf89675e641c908f6, "Hopper");
      arg0_mf89675e641c908f6.registerSimple(local2_1_mf89675e641c908f6, "Comparator");
      arg0_mf89675e641c908f6.register(
         local2_1_mf89675e641c908f6,
         "FlowerPot",
         arg1_maf97855483fda82e -> DSL.optionalFields("Item", DSL.or(DSL.constType(DSL.intType()), References.ITEM_NAME.in(arg0_mf89675e641c908f6)))
      );
      arg0_mf89675e641c908f6.registerSimple(local2_1_mf89675e641c908f6, "Banner");
      arg0_mf89675e641c908f6.registerSimple(local2_1_mf89675e641c908f6, "Structure");
      arg0_mf89675e641c908f6.registerSimple(local2_1_mf89675e641c908f6, "EndGateway");
      return local2_1_mf89675e641c908f6;
   }

   protected static TypeTemplate equipment(Schema arg0_m9694c6d14029a421) {
      return DSL.optionalFields("Equipment", DSL.list(References.ITEM_STACK.in(arg0_m9694c6d14029a421)));
   }

   protected static <T> T addNames(Dynamic<T> arg0_mcac9ad15479bdb55, Map<String, String> arg1_mcac9ad15479bdb55, Map<String, String> arg2_mcac9ad15479bdb55) {
      return arg0_mcac9ad15479bdb55.update(
            "tag",
            arg3_m3d618941de2e8abf -> arg3_m3d618941de2e8abf.update(
                  "BlockEntityTag",
                  arg2_m83f46db3e88b38e8 -> {
                     String local3_1_m83f46db3e88b38e8 = arg0_mcac9ad15479bdb55.get("id")
                        .asString()
                        .result()
                        .map(NamespacedSchema::ensureNamespaced)
                        .orElse("minecraft:air");
                     if (!"minecraft:air".equals(local3_1_m83f46db3e88b38e8)) {
                        String local4_2_m83f46db3e88b38e8 = arg1_mcac9ad15479bdb55.get(local3_1_m83f46db3e88b38e8);
                        if (local4_2_m83f46db3e88b38e8 != null) {
                           return arg2_m83f46db3e88b38e8.set("id", arg0_mcac9ad15479bdb55.createString(local4_2_m83f46db3e88b38e8));
                        }

                        LOGGER.warn("Unable to resolve BlockEntity for ItemStack: {}", local3_1_m83f46db3e88b38e8);
                     }

                     return arg2_m83f46db3e88b38e8;
                  }
               )
               .update(
                  "EntityTag",
                  arg2_m4e122d2b631855ff -> {
                     if (arg2_m4e122d2b631855ff.get("id").result().isPresent()) {
                        return arg2_m4e122d2b631855ff;
                     }

                     String local3_2_m4e122d2b631855ff = NamespacedSchema.ensureNamespaced(arg0_mcac9ad15479bdb55.get("id").asString(""));
                     String local4_3_m4e122d2b631855ff = arg2_mcac9ad15479bdb55.get(local3_2_m4e122d2b631855ff);
                     return local4_3_m4e122d2b631855ff != null
                        ? arg2_m4e122d2b631855ff.set("id", arg0_mcac9ad15479bdb55.createString(local4_3_m4e122d2b631855ff))
                        : arg2_m4e122d2b631855ff;
                  }
               )
         )
         .getValue();
   }

   @Override
   public Map<String, Supplier<TypeTemplate>> registerEntities(Schema arg0_mad7db8ad671a2bef) {
      Map<String, Supplier<TypeTemplate>> local2_1_mad7db8ad671a2bef = Maps.newHashMap();
      arg0_mad7db8ad671a2bef.register(
         local2_1_mad7db8ad671a2bef, "Item", arg1_mb52573a9b2f4ae8d -> DSL.optionalFields("Item", References.ITEM_STACK.in(arg0_mad7db8ad671a2bef))
      );
      arg0_mad7db8ad671a2bef.registerSimple(local2_1_mad7db8ad671a2bef, "XPOrb");
      registerThrowableProjectile(arg0_mad7db8ad671a2bef, local2_1_mad7db8ad671a2bef, "ThrownEgg");
      arg0_mad7db8ad671a2bef.registerSimple(local2_1_mad7db8ad671a2bef, "LeashKnot");
      arg0_mad7db8ad671a2bef.registerSimple(local2_1_mad7db8ad671a2bef, "Painting");
      arg0_mad7db8ad671a2bef.register(
         local2_1_mad7db8ad671a2bef, "Arrow", arg1_mdafb5199ece6c6e0 -> DSL.optionalFields("inTile", References.BLOCK_NAME.in(arg0_mad7db8ad671a2bef))
      );
      arg0_mad7db8ad671a2bef.register(
         local2_1_mad7db8ad671a2bef, "TippedArrow", arg1_m1fa4e08563a0af22 -> DSL.optionalFields("inTile", References.BLOCK_NAME.in(arg0_mad7db8ad671a2bef))
      );
      arg0_mad7db8ad671a2bef.register(
         local2_1_mad7db8ad671a2bef, "SpectralArrow", arg1_m1fa5c78d52ed86f3 -> DSL.optionalFields("inTile", References.BLOCK_NAME.in(arg0_mad7db8ad671a2bef))
      );
      registerThrowableProjectile(arg0_mad7db8ad671a2bef, local2_1_mad7db8ad671a2bef, "Snowball");
      registerThrowableProjectile(arg0_mad7db8ad671a2bef, local2_1_mad7db8ad671a2bef, "Fireball");
      registerThrowableProjectile(arg0_mad7db8ad671a2bef, local2_1_mad7db8ad671a2bef, "SmallFireball");
      registerThrowableProjectile(arg0_mad7db8ad671a2bef, local2_1_mad7db8ad671a2bef, "ThrownEnderpearl");
      arg0_mad7db8ad671a2bef.registerSimple(local2_1_mad7db8ad671a2bef, "EyeOfEnderSignal");
      arg0_mad7db8ad671a2bef.register(
         local2_1_mad7db8ad671a2bef,
         "ThrownPotion",
         arg1_m77d3bceb253928d1 -> DSL.optionalFields(
            "inTile", References.BLOCK_NAME.in(arg0_mad7db8ad671a2bef), "Potion", References.ITEM_STACK.in(arg0_mad7db8ad671a2bef)
         )
      );
      registerThrowableProjectile(arg0_mad7db8ad671a2bef, local2_1_mad7db8ad671a2bef, "ThrownExpBottle");
      arg0_mad7db8ad671a2bef.register(
         local2_1_mad7db8ad671a2bef, "ItemFrame", arg1_ma3c15cfba28e758a -> DSL.optionalFields("Item", References.ITEM_STACK.in(arg0_mad7db8ad671a2bef))
      );
      registerThrowableProjectile(arg0_mad7db8ad671a2bef, local2_1_mad7db8ad671a2bef, "WitherSkull");
      arg0_mad7db8ad671a2bef.registerSimple(local2_1_mad7db8ad671a2bef, "PrimedTnt");
      arg0_mad7db8ad671a2bef.register(
         local2_1_mad7db8ad671a2bef,
         "FallingSand",
         arg1_mcc8d178933fc75f5 -> DSL.optionalFields(
            "Block", References.BLOCK_NAME.in(arg0_mad7db8ad671a2bef), "TileEntityData", References.BLOCK_ENTITY.in(arg0_mad7db8ad671a2bef)
         )
      );
      arg0_mad7db8ad671a2bef.register(
         local2_1_mad7db8ad671a2bef,
         "FireworksRocketEntity",
         arg1_m9852b12e71683f6c -> DSL.optionalFields("FireworksItem", References.ITEM_STACK.in(arg0_mad7db8ad671a2bef))
      );
      arg0_mad7db8ad671a2bef.registerSimple(local2_1_mad7db8ad671a2bef, "Boat");
      arg0_mad7db8ad671a2bef.register(
         local2_1_mad7db8ad671a2bef,
         "Minecart",
         () -> DSL.optionalFields(
            "DisplayTile", References.BLOCK_NAME.in(arg0_mad7db8ad671a2bef), "Items", DSL.list(References.ITEM_STACK.in(arg0_mad7db8ad671a2bef))
         )
      );
      registerMinecart(arg0_mad7db8ad671a2bef, local2_1_mad7db8ad671a2bef, "MinecartRideable");
      arg0_mad7db8ad671a2bef.register(
         local2_1_mad7db8ad671a2bef,
         "MinecartChest",
         arg1_m72219183c3789c0a -> DSL.optionalFields(
            "DisplayTile", References.BLOCK_NAME.in(arg0_mad7db8ad671a2bef), "Items", DSL.list(References.ITEM_STACK.in(arg0_mad7db8ad671a2bef))
         )
      );
      registerMinecart(arg0_mad7db8ad671a2bef, local2_1_mad7db8ad671a2bef, "MinecartFurnace");
      registerMinecart(arg0_mad7db8ad671a2bef, local2_1_mad7db8ad671a2bef, "MinecartTNT");
      arg0_mad7db8ad671a2bef.register(
         local2_1_mad7db8ad671a2bef,
         "MinecartSpawner",
         () -> DSL.optionalFields("DisplayTile", References.BLOCK_NAME.in(arg0_mad7db8ad671a2bef), References.UNTAGGED_SPAWNER.in(arg0_mad7db8ad671a2bef))
      );
      arg0_mad7db8ad671a2bef.register(
         local2_1_mad7db8ad671a2bef,
         "MinecartHopper",
         arg1_ma038701f747c35b3 -> DSL.optionalFields(
            "DisplayTile", References.BLOCK_NAME.in(arg0_mad7db8ad671a2bef), "Items", DSL.list(References.ITEM_STACK.in(arg0_mad7db8ad671a2bef))
         )
      );
      registerMinecart(arg0_mad7db8ad671a2bef, local2_1_mad7db8ad671a2bef, "MinecartCommandBlock");
      registerMob(arg0_mad7db8ad671a2bef, local2_1_mad7db8ad671a2bef, "ArmorStand");
      registerMob(arg0_mad7db8ad671a2bef, local2_1_mad7db8ad671a2bef, "Creeper");
      registerMob(arg0_mad7db8ad671a2bef, local2_1_mad7db8ad671a2bef, "Skeleton");
      registerMob(arg0_mad7db8ad671a2bef, local2_1_mad7db8ad671a2bef, "Spider");
      registerMob(arg0_mad7db8ad671a2bef, local2_1_mad7db8ad671a2bef, "Giant");
      registerMob(arg0_mad7db8ad671a2bef, local2_1_mad7db8ad671a2bef, "Zombie");
      registerMob(arg0_mad7db8ad671a2bef, local2_1_mad7db8ad671a2bef, "Slime");
      registerMob(arg0_mad7db8ad671a2bef, local2_1_mad7db8ad671a2bef, "Ghast");
      registerMob(arg0_mad7db8ad671a2bef, local2_1_mad7db8ad671a2bef, "PigZombie");
      arg0_mad7db8ad671a2bef.register(
         local2_1_mad7db8ad671a2bef,
         "Enderman",
         arg1_me51c03ae44254eab -> DSL.optionalFields("carried", References.BLOCK_NAME.in(arg0_mad7db8ad671a2bef), equipment(arg0_mad7db8ad671a2bef))
      );
      registerMob(arg0_mad7db8ad671a2bef, local2_1_mad7db8ad671a2bef, "CaveSpider");
      registerMob(arg0_mad7db8ad671a2bef, local2_1_mad7db8ad671a2bef, "Silverfish");
      registerMob(arg0_mad7db8ad671a2bef, local2_1_mad7db8ad671a2bef, "Blaze");
      registerMob(arg0_mad7db8ad671a2bef, local2_1_mad7db8ad671a2bef, "LavaSlime");
      registerMob(arg0_mad7db8ad671a2bef, local2_1_mad7db8ad671a2bef, "EnderDragon");
      registerMob(arg0_mad7db8ad671a2bef, local2_1_mad7db8ad671a2bef, "WitherBoss");
      registerMob(arg0_mad7db8ad671a2bef, local2_1_mad7db8ad671a2bef, "Bat");
      registerMob(arg0_mad7db8ad671a2bef, local2_1_mad7db8ad671a2bef, "Witch");
      registerMob(arg0_mad7db8ad671a2bef, local2_1_mad7db8ad671a2bef, "Endermite");
      registerMob(arg0_mad7db8ad671a2bef, local2_1_mad7db8ad671a2bef, "Guardian");
      registerMob(arg0_mad7db8ad671a2bef, local2_1_mad7db8ad671a2bef, "Pig");
      registerMob(arg0_mad7db8ad671a2bef, local2_1_mad7db8ad671a2bef, "Sheep");
      registerMob(arg0_mad7db8ad671a2bef, local2_1_mad7db8ad671a2bef, "Cow");
      registerMob(arg0_mad7db8ad671a2bef, local2_1_mad7db8ad671a2bef, "Chicken");
      registerMob(arg0_mad7db8ad671a2bef, local2_1_mad7db8ad671a2bef, "Squid");
      registerMob(arg0_mad7db8ad671a2bef, local2_1_mad7db8ad671a2bef, "Wolf");
      registerMob(arg0_mad7db8ad671a2bef, local2_1_mad7db8ad671a2bef, "MushroomCow");
      registerMob(arg0_mad7db8ad671a2bef, local2_1_mad7db8ad671a2bef, "SnowMan");
      registerMob(arg0_mad7db8ad671a2bef, local2_1_mad7db8ad671a2bef, "Ozelot");
      registerMob(arg0_mad7db8ad671a2bef, local2_1_mad7db8ad671a2bef, "VillagerGolem");
      arg0_mad7db8ad671a2bef.register(
         local2_1_mad7db8ad671a2bef,
         "EntityHorse",
         arg1_m058fc210a88688fe -> DSL.optionalFields(
            "Items",
            DSL.list(References.ITEM_STACK.in(arg0_mad7db8ad671a2bef)),
            "ArmorItem",
            References.ITEM_STACK.in(arg0_mad7db8ad671a2bef),
            "SaddleItem",
            References.ITEM_STACK.in(arg0_mad7db8ad671a2bef),
            equipment(arg0_mad7db8ad671a2bef)
         )
      );
      registerMob(arg0_mad7db8ad671a2bef, local2_1_mad7db8ad671a2bef, "Rabbit");
      arg0_mad7db8ad671a2bef.register(
         local2_1_mad7db8ad671a2bef,
         "Villager",
         arg1_mdee8f8d863519e24 -> DSL.optionalFields(
            "Inventory",
            DSL.list(References.ITEM_STACK.in(arg0_mad7db8ad671a2bef)),
            "Offers",
            DSL.optionalFields("Recipes", DSL.list(References.VILLAGER_TRADE.in(arg0_mad7db8ad671a2bef))),
            equipment(arg0_mad7db8ad671a2bef)
         )
      );
      arg0_mad7db8ad671a2bef.registerSimple(local2_1_mad7db8ad671a2bef, "EnderCrystal");
      arg0_mad7db8ad671a2bef.register(
         local2_1_mad7db8ad671a2bef,
         "AreaEffectCloud",
         arg1_mf57bdc7208008262 -> DSL.optionalFields("Particle", References.PARTICLE.in(arg0_mad7db8ad671a2bef))
      );
      arg0_mad7db8ad671a2bef.registerSimple(local2_1_mad7db8ad671a2bef, "ShulkerBullet");
      arg0_mad7db8ad671a2bef.registerSimple(local2_1_mad7db8ad671a2bef, "DragonFireball");
      registerMob(arg0_mad7db8ad671a2bef, local2_1_mad7db8ad671a2bef, "Shulker");
      return local2_1_mad7db8ad671a2bef;
   }

   protected static void registerMinecart(
      Schema arg0_m44190f35060aff53, Map<String, Supplier<TypeTemplate>> arg1_m44190f35060aff53, String arg2_m44190f35060aff53
   ) {
      arg0_m44190f35060aff53.register(
         arg1_m44190f35060aff53, arg2_m44190f35060aff53, () -> DSL.optionalFields("DisplayTile", References.BLOCK_NAME.in(arg0_m44190f35060aff53))
      );
   }

   @Override
   public void registerTypes(
      Schema arg0_mce536fe615bb36de, Map<String, Supplier<TypeTemplate>> arg1_mce536fe615bb36de, Map<String, Supplier<TypeTemplate>> arg2_mce536fe615bb36de
   ) {
      arg0_mce536fe615bb36de.registerType(false, References.LEVEL, DSL::remainder);
      arg0_mce536fe615bb36de.registerType(
         false,
         References.PLAYER,
         () -> DSL.optionalFields(
            "Inventory", DSL.list(References.ITEM_STACK.in(arg0_mce536fe615bb36de)), "EnderItems", DSL.list(References.ITEM_STACK.in(arg0_mce536fe615bb36de))
         )
      );
      arg0_mce536fe615bb36de.registerType(
         false,
         References.CHUNK,
         () -> DSL.fields(
            "Level",
            DSL.optionalFields(
               "Entities",
               DSL.list(References.ENTITY_TREE.in(arg0_mce536fe615bb36de)),
               "TileEntities",
               DSL.list(DSL.or(References.BLOCK_ENTITY.in(arg0_mce536fe615bb36de), DSL.remainder())),
               "TileTicks",
               DSL.list(DSL.fields("i", References.BLOCK_NAME.in(arg0_mce536fe615bb36de)))
            )
         )
      );
      arg0_mce536fe615bb36de.registerType(
         true,
         References.BLOCK_ENTITY,
         () -> DSL.optionalFields(
            "components", References.DATA_COMPONENTS.in(arg0_mce536fe615bb36de), DSL.taggedChoiceLazy("id", DSL.string(), arg2_mce536fe615bb36de)
         )
      );
      arg0_mce536fe615bb36de.registerType(
         true,
         References.ENTITY_TREE,
         () -> DSL.optionalFields("Riding", References.ENTITY_TREE.in(arg0_mce536fe615bb36de), References.ENTITY.in(arg0_mce536fe615bb36de))
      );
      arg0_mce536fe615bb36de.registerType(false, References.ENTITY_NAME, () -> DSL.constType(NamespacedSchema.namespacedString()));
      arg0_mce536fe615bb36de.registerType(true, References.ENTITY, () -> DSL.taggedChoiceLazy("id", DSL.string(), arg1_mce536fe615bb36de));
      arg0_mce536fe615bb36de.registerType(
         true,
         References.ITEM_STACK,
         () -> DSL.hook(
            DSL.optionalFields(
               "id",
               DSL.or(DSL.constType(DSL.intType()), References.ITEM_NAME.in(arg0_mce536fe615bb36de)),
               "tag",
               DSL.optionalFields(
                  Pair.of("EntityTag", References.ENTITY_TREE.in(arg0_mce536fe615bb36de)),
                  Pair.of("BlockEntityTag", References.BLOCK_ENTITY.in(arg0_mce536fe615bb36de)),
                  Pair.of("CanDestroy", DSL.list(References.BLOCK_NAME.in(arg0_mce536fe615bb36de))),
                  Pair.of("CanPlaceOn", DSL.list(References.BLOCK_NAME.in(arg0_mce536fe615bb36de))),
                  Pair.of("Items", DSL.list(References.ITEM_STACK.in(arg0_mce536fe615bb36de))),
                  Pair.of("ChargedProjectiles", DSL.list(References.ITEM_STACK.in(arg0_mce536fe615bb36de)))
               )
            ),
            ADD_NAMES,
            HookFunction.IDENTITY
         )
      );
      arg0_mce536fe615bb36de.registerType(false, References.OPTIONS, DSL::remainder);
      arg0_mce536fe615bb36de.registerType(
         false, References.BLOCK_NAME, () -> DSL.or(DSL.constType(DSL.intType()), DSL.constType(NamespacedSchema.namespacedString()))
      );
      arg0_mce536fe615bb36de.registerType(false, References.ITEM_NAME, () -> DSL.constType(NamespacedSchema.namespacedString()));
      arg0_mce536fe615bb36de.registerType(false, References.STATS, DSL::remainder);
      arg0_mce536fe615bb36de.registerType(false, References.SAVED_DATA_COMMAND_STORAGE, DSL::remainder);
      arg0_mce536fe615bb36de.registerType(false, References.SAVED_DATA_FORCED_CHUNKS, DSL::remainder);
      arg0_mce536fe615bb36de.registerType(false, References.SAVED_DATA_MAP_DATA, DSL::remainder);
      arg0_mce536fe615bb36de.registerType(false, References.SAVED_DATA_MAP_INDEX, DSL::remainder);
      arg0_mce536fe615bb36de.registerType(false, References.SAVED_DATA_RAIDS, DSL::remainder);
      arg0_mce536fe615bb36de.registerType(false, References.SAVED_DATA_RANDOM_SEQUENCES, DSL::remainder);
      arg0_mce536fe615bb36de.registerType(
         false,
         References.SAVED_DATA_SCOREBOARD,
         () -> DSL.optionalFields(
            "data",
            DSL.optionalFields(
               "Objectives", DSL.list(References.OBJECTIVE.in(arg0_mce536fe615bb36de)), "Teams", DSL.list(References.TEAM.in(arg0_mce536fe615bb36de))
            )
         )
      );
      arg0_mce536fe615bb36de.registerType(
         false,
         References.SAVED_DATA_STRUCTURE_FEATURE_INDICES,
         () -> DSL.optionalFields("data", DSL.optionalFields("Features", DSL.compoundList(References.STRUCTURE_FEATURE.in(arg0_mce536fe615bb36de))))
      );
      arg0_mce536fe615bb36de.registerType(false, References.STRUCTURE_FEATURE, DSL::remainder);
      arg0_mce536fe615bb36de.registerType(false, References.OBJECTIVE, DSL::remainder);
      arg0_mce536fe615bb36de.registerType(false, References.TEAM, DSL::remainder);
      arg0_mce536fe615bb36de.registerType(true, References.UNTAGGED_SPAWNER, DSL::remainder);
      arg0_mce536fe615bb36de.registerType(false, References.POI_CHUNK, DSL::remainder);
      arg0_mce536fe615bb36de.registerType(false, References.WORLD_GEN_SETTINGS, DSL::remainder);
      arg0_mce536fe615bb36de.registerType(
         false, References.ENTITY_CHUNK, () -> DSL.optionalFields("Entities", DSL.list(References.ENTITY_TREE.in(arg0_mce536fe615bb36de)))
      );
      arg0_mce536fe615bb36de.registerType(true, References.DATA_COMPONENTS, DSL::remainder);
      arg0_mce536fe615bb36de.registerType(
         true,
         References.VILLAGER_TRADE,
         () -> DSL.optionalFields(
            "buy",
            References.ITEM_STACK.in(arg0_mce536fe615bb36de),
            "buyB",
            References.ITEM_STACK.in(arg0_mce536fe615bb36de),
            "sell",
            References.ITEM_STACK.in(arg0_mce536fe615bb36de)
         )
      );
      arg0_mce536fe615bb36de.registerType(true, References.PARTICLE, () -> DSL.constType(DSL.string()));
   }

   protected static void registerThrowableProjectile(
      Schema arg0_mc76c5285009f8ecd, Map<String, Supplier<TypeTemplate>> arg1_mc76c5285009f8ecd, String arg2_mc76c5285009f8ecd
   ) {
      arg0_mc76c5285009f8ecd.register(
         arg1_mc76c5285009f8ecd, arg2_mc76c5285009f8ecd, () -> DSL.optionalFields("inTile", References.BLOCK_NAME.in(arg0_mc76c5285009f8ecd))
      );
   }

   public V99(int arg0_m1af8d12f5292547f, Schema arg1_m1af8d12f5292547f) {
      super(arg0_m1af8d12f5292547f, arg1_m1af8d12f5292547f);
   }

   protected static void registerMob(Schema arg0_ma92ec38058630526, Map<String, Supplier<TypeTemplate>> arg1_ma92ec38058630526, String arg2_ma92ec38058630526) {
      arg0_ma92ec38058630526.register(arg1_ma92ec38058630526, arg2_ma92ec38058630526, () -> equipment(arg0_ma92ec38058630526));
   }
}
