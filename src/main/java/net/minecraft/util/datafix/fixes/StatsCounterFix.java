package net.minecraft.util.datafix.fixes;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Maps;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.serialization.Dynamic;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.Map.Entry;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.util.datafix.schemas.V1451_6;
import org.apache.commons.lang3.StringUtils;

public class StatsCounterFix extends DataFix {
   private static final Set<String> SPECIAL_OBJECTIVE_CRITERIA = Set.of(
      "dummy",
      "trigger",
      "deathCount",
      "playerKillCount",
      "totalKillCount",
      "health",
      "food",
      "air",
      "armor",
      "xp",
      "level",
      "killedByTeam.aqua",
      "killedByTeam.black",
      "killedByTeam.blue",
      "killedByTeam.dark_aqua",
      "killedByTeam.dark_blue",
      "killedByTeam.dark_gray",
      "killedByTeam.dark_green",
      "killedByTeam.dark_purple",
      "killedByTeam.dark_red",
      "killedByTeam.gold",
      "killedByTeam.gray",
      "killedByTeam.green",
      "killedByTeam.light_purple",
      "killedByTeam.red",
      "killedByTeam.white",
      "killedByTeam.yellow",
      "teamkill.aqua",
      "teamkill.black",
      "teamkill.blue",
      "teamkill.dark_aqua",
      "teamkill.dark_blue",
      "teamkill.dark_gray",
      "teamkill.dark_green",
      "teamkill.dark_purple",
      "teamkill.dark_red",
      "teamkill.gold",
      "teamkill.gray",
      "teamkill.green",
      "teamkill.light_purple",
      "teamkill.red",
      "teamkill.white",
      "teamkill.yellow"
   );
   private static final Set<String> SKIP = ImmutableSet.<String>builder()
      .add("stat.craftItem.minecraft.spawn_egg")
      .add("stat.useItem.minecraft.spawn_egg")
      .add("stat.breakItem.minecraft.spawn_egg")
      .add("stat.pickup.minecraft.spawn_egg")
      .add("stat.drop.minecraft.spawn_egg")
      .build();
   private static final Map<String, String> CUSTOM_MAP = ImmutableMap.<String, String>builder()
      .put("stat.leaveGame", "minecraft:leave_game")
      .put("stat.playOneMinute", "minecraft:play_one_minute")
      .put("stat.timeSinceDeath", "minecraft:time_since_death")
      .put("stat.sneakTime", "minecraft:sneak_time")
      .put("stat.walkOneCm", "minecraft:walk_one_cm")
      .put("stat.crouchOneCm", "minecraft:crouch_one_cm")
      .put("stat.sprintOneCm", "minecraft:sprint_one_cm")
      .put("stat.swimOneCm", "minecraft:swim_one_cm")
      .put("stat.fallOneCm", "minecraft:fall_one_cm")
      .put("stat.climbOneCm", "minecraft:climb_one_cm")
      .put("stat.flyOneCm", "minecraft:fly_one_cm")
      .put("stat.diveOneCm", "minecraft:dive_one_cm")
      .put("stat.minecartOneCm", "minecraft:minecart_one_cm")
      .put("stat.boatOneCm", "minecraft:boat_one_cm")
      .put("stat.pigOneCm", "minecraft:pig_one_cm")
      .put("stat.horseOneCm", "minecraft:horse_one_cm")
      .put("stat.aviateOneCm", "minecraft:aviate_one_cm")
      .put("stat.jump", "minecraft:jump")
      .put("stat.drop", "minecraft:drop")
      .put("stat.damageDealt", "minecraft:damage_dealt")
      .put("stat.damageTaken", "minecraft:damage_taken")
      .put("stat.deaths", "minecraft:deaths")
      .put("stat.mobKills", "minecraft:mob_kills")
      .put("stat.animalsBred", "minecraft:animals_bred")
      .put("stat.playerKills", "minecraft:player_kills")
      .put("stat.fishCaught", "minecraft:fish_caught")
      .put("stat.talkedToVillager", "minecraft:talked_to_villager")
      .put("stat.tradedWithVillager", "minecraft:traded_with_villager")
      .put("stat.cakeSlicesEaten", "minecraft:eat_cake_slice")
      .put("stat.cauldronFilled", "minecraft:fill_cauldron")
      .put("stat.cauldronUsed", "minecraft:use_cauldron")
      .put("stat.armorCleaned", "minecraft:clean_armor")
      .put("stat.bannerCleaned", "minecraft:clean_banner")
      .put("stat.brewingstandInteraction", "minecraft:interact_with_brewingstand")
      .put("stat.beaconInteraction", "minecraft:interact_with_beacon")
      .put("stat.dropperInspected", "minecraft:inspect_dropper")
      .put("stat.hopperInspected", "minecraft:inspect_hopper")
      .put("stat.dispenserInspected", "minecraft:inspect_dispenser")
      .put("stat.noteblockPlayed", "minecraft:play_noteblock")
      .put("stat.noteblockTuned", "minecraft:tune_noteblock")
      .put("stat.flowerPotted", "minecraft:pot_flower")
      .put("stat.trappedChestTriggered", "minecraft:trigger_trapped_chest")
      .put("stat.enderchestOpened", "minecraft:open_enderchest")
      .put("stat.itemEnchanted", "minecraft:enchant_item")
      .put("stat.recordPlayed", "minecraft:play_record")
      .put("stat.furnaceInteraction", "minecraft:interact_with_furnace")
      .put("stat.craftingTableInteraction", "minecraft:interact_with_crafting_table")
      .put("stat.chestOpened", "minecraft:open_chest")
      .put("stat.sleepInBed", "minecraft:sleep_in_bed")
      .put("stat.shulkerBoxOpened", "minecraft:open_shulker_box")
      .build();
   private static final String BLOCK_KEY = "stat.mineBlock";
   private static final String NEW_BLOCK_KEY = "minecraft:mined";
   private static final Map<String, String> ITEM_KEYS = ImmutableMap.<String, String>builder()
      .put("stat.craftItem", "minecraft:crafted")
      .put("stat.useItem", "minecraft:used")
      .put("stat.breakItem", "minecraft:broken")
      .put("stat.pickup", "minecraft:picked_up")
      .put("stat.drop", "minecraft:dropped")
      .build();
   private static final Map<String, String> ENTITY_KEYS = ImmutableMap.<String, String>builder()
      .put("stat.entityKilledBy", "minecraft:killed_by")
      .put("stat.killEntity", "minecraft:killed")
      .build();
   private static final Map<String, String> ENTITIES = ImmutableMap.<String, String>builder()
      .put("Bat", "minecraft:bat")
      .put("Blaze", "minecraft:blaze")
      .put("CaveSpider", "minecraft:cave_spider")
      .put("Chicken", "minecraft:chicken")
      .put("Cow", "minecraft:cow")
      .put("Creeper", "minecraft:creeper")
      .put("Donkey", "minecraft:donkey")
      .put("ElderGuardian", "minecraft:elder_guardian")
      .put("Enderman", "minecraft:enderman")
      .put("Endermite", "minecraft:endermite")
      .put("EvocationIllager", "minecraft:evocation_illager")
      .put("Ghast", "minecraft:ghast")
      .put("Guardian", "minecraft:guardian")
      .put("Horse", "minecraft:horse")
      .put("Husk", "minecraft:husk")
      .put("Llama", "minecraft:llama")
      .put("LavaSlime", "minecraft:magma_cube")
      .put("MushroomCow", "minecraft:mooshroom")
      .put("Mule", "minecraft:mule")
      .put("Ozelot", "minecraft:ocelot")
      .put("Parrot", "minecraft:parrot")
      .put("Pig", "minecraft:pig")
      .put("PolarBear", "minecraft:polar_bear")
      .put("Rabbit", "minecraft:rabbit")
      .put("Sheep", "minecraft:sheep")
      .put("Shulker", "minecraft:shulker")
      .put("Silverfish", "minecraft:silverfish")
      .put("SkeletonHorse", "minecraft:skeleton_horse")
      .put("Skeleton", "minecraft:skeleton")
      .put("Slime", "minecraft:slime")
      .put("Spider", "minecraft:spider")
      .put("Squid", "minecraft:squid")
      .put("Stray", "minecraft:stray")
      .put("Vex", "minecraft:vex")
      .put("Villager", "minecraft:villager")
      .put("VindicationIllager", "minecraft:vindication_illager")
      .put("Witch", "minecraft:witch")
      .put("WitherSkeleton", "minecraft:wither_skeleton")
      .put("Wolf", "minecraft:wolf")
      .put("ZombieHorse", "minecraft:zombie_horse")
      .put("PigZombie", "minecraft:zombie_pigman")
      .put("ZombieVillager", "minecraft:zombie_villager")
      .put("Zombie", "minecraft:zombie")
      .build();
   private static final String NEW_CUSTOM_KEY = "minecraft:custom";

   private TypeRewriteRule makeObjectiveFixer() {
      Type<?> local1_1_m3c16fcad7a28c643 = this.getInputSchema().getType(References.OBJECTIVE);
      Type<?> local2_2_m3c16fcad7a28c643 = this.getOutputSchema().getType(References.OBJECTIVE);
      return this.fixTypeEverywhereTyped(
         "ObjectiveStatFix",
         local1_1_m3c16fcad7a28c643,
         local2_2_m3c16fcad7a28c643,
         arg1_m396235bf80b0f06b -> {
            Dynamic<?> local2_1_m396235bf80b0f06b = arg1_m396235bf80b0f06b.get(DSL.remainderFinder());
            Dynamic<?> local3_2_m396235bf80b0f06b = local2_1_m396235bf80b0f06b.update(
               "CriteriaName",
               arg0_mf54982658a8f1b50 -> DataFixUtils.orElse(
                  arg0_mf54982658a8f1b50.asString()
                     .result()
                     .map(
                        arg0_m0539a1ea5fc459db -> {
                           if (SPECIAL_OBJECTIVE_CRITERIA.contains(arg0_m0539a1ea5fc459db)) {
                              return (String)arg0_m0539a1ea5fc459db;
                           }

                           StatsCounterFix.StatType local1_2_m0539a1ea5fc459db = unpackLegacyKey(arg0_m0539a1ea5fc459db);
                           return local1_2_m0539a1ea5fc459db == null
                              ? "dummy"
                              : V1451_6.packNamespacedWithDot(local1_2_m0539a1ea5fc459db.type)
                                 + ":"
                                 + V1451_6.packNamespacedWithDot(local1_2_m0539a1ea5fc459db.typeKey);
                        }
                     )
                     .map(arg0_mf54982658a8f1b50::createString),
                  arg0_mf54982658a8f1b50
               )
            );
            return Util.readTypedOrThrow(local2_2_m3c16fcad7a28c643, local3_2_m396235bf80b0f06b);
         }
      );
   }

   public StatsCounterFix(Schema arg0_maa18964950e06f2d, boolean arg1_maa18964950e06f2d) {
      super(arg0_maa18964950e06f2d, arg1_maa18964950e06f2d);
   }

   @Nullable
   private static String upgradeItem(String arg0_md6b6bb000916df61) {
      return ItemStackTheFlatteningFix.updateItem(arg0_md6b6bb000916df61, 0);
   }

   @Override
   public TypeRewriteRule makeRule() {
      return TypeRewriteRule.seq(this.makeStatFixer(), this.makeObjectiveFixer());
   }

   @Nullable
   private static StatsCounterFix.StatType unpackLegacyKey(String arg0_m6b47574dfbd8b463) {
      if (SKIP.contains(arg0_m6b47574dfbd8b463)) {
         return null;
      } else {
         String local1_2_m6b47574dfbd8b463 = CUSTOM_MAP.get(arg0_m6b47574dfbd8b463);
         if (local1_2_m6b47574dfbd8b463 != null) {
            return new StatsCounterFix.StatType("minecraft:custom", local1_2_m6b47574dfbd8b463);
         } else {
            int local2_4_m6b47574dfbd8b463 = StringUtils.ordinalIndexOf(arg0_m6b47574dfbd8b463, ".", 2);
            if (local2_4_m6b47574dfbd8b463 < 0) {
               return null;
            } else {
               String local3_6_m6b47574dfbd8b463 = arg0_m6b47574dfbd8b463.substring(0, local2_4_m6b47574dfbd8b463);
               if ("stat.mineBlock".equals(local3_6_m6b47574dfbd8b463)) {
                  String local4_7_m6b47574dfbd8b463 = upgradeBlock(arg0_m6b47574dfbd8b463.substring(local2_4_m6b47574dfbd8b463 + 1).replace('.', ':'));
                  return new StatsCounterFix.StatType("minecraft:mined", local4_7_m6b47574dfbd8b463);
               } else {
                  String local4_9_m6b47574dfbd8b463 = ITEM_KEYS.get(local3_6_m6b47574dfbd8b463);
                  if (local4_9_m6b47574dfbd8b463 != null) {
                     String local5_10_m6b47574dfbd8b463 = arg0_m6b47574dfbd8b463.substring(local2_4_m6b47574dfbd8b463 + 1).replace('.', ':');
                     String local6_11_m6b47574dfbd8b463 = upgradeItem(local5_10_m6b47574dfbd8b463);
                     String local7_14_m6b47574dfbd8b463 = local6_11_m6b47574dfbd8b463 == null ? local5_10_m6b47574dfbd8b463 : local6_11_m6b47574dfbd8b463;
                     return new StatsCounterFix.StatType(local4_9_m6b47574dfbd8b463, local7_14_m6b47574dfbd8b463);
                  } else {
                     String local5_16_m6b47574dfbd8b463 = ENTITY_KEYS.get(local3_6_m6b47574dfbd8b463);
                     if (local5_16_m6b47574dfbd8b463 != null) {
                        String local6_17_m6b47574dfbd8b463 = arg0_m6b47574dfbd8b463.substring(local2_4_m6b47574dfbd8b463 + 1).replace('.', ':');
                        String local7_18_m6b47574dfbd8b463 = ENTITIES.getOrDefault(local6_17_m6b47574dfbd8b463, local6_17_m6b47574dfbd8b463);
                        return new StatsCounterFix.StatType(local5_16_m6b47574dfbd8b463, local7_18_m6b47574dfbd8b463);
                     } else {
                        return null;
                     }
                  }
               }
            }
         }
      }
   }

   private TypeRewriteRule makeStatFixer() {
      Type<?> local1_1_maefc2ce722e496b1 = this.getInputSchema().getType(References.STATS);
      Type<?> local2_2_maefc2ce722e496b1 = this.getOutputSchema().getType(References.STATS);
      return this.fixTypeEverywhereTyped(
         "StatsCounterFix",
         local1_1_maefc2ce722e496b1,
         local2_2_maefc2ce722e496b1,
         arg1_m973fe3b1281225aa -> {
            Dynamic<?> local2_1_m973fe3b1281225aa = arg1_m973fe3b1281225aa.get(DSL.remainderFinder());
            Map<Dynamic<?>, Dynamic<?>> local3_2_m973fe3b1281225aa = Maps.newHashMap();
            Optional<? extends Map<? extends Dynamic<?>, ? extends Dynamic<?>>> local4_3_m973fe3b1281225aa = local2_1_m973fe3b1281225aa.getMapValues().result();
            if (local4_3_m973fe3b1281225aa.isPresent()) {
               for (Entry<? extends Dynamic<?>, ? extends Dynamic<?>> local6_5_m973fe3b1281225aa : local4_3_m973fe3b1281225aa.get().entrySet()) {
                  if (local6_5_m973fe3b1281225aa.getValue().asNumber().result().isPresent()) {
                     String local7_6_m973fe3b1281225aa = local6_5_m973fe3b1281225aa.getKey().asString("");
                     StatsCounterFix.StatType local8_7_m973fe3b1281225aa = unpackLegacyKey(local7_6_m973fe3b1281225aa);
                     if (local8_7_m973fe3b1281225aa != null) {
                        Dynamic<?> local9_8_m973fe3b1281225aa = local2_1_m973fe3b1281225aa.createString(local8_7_m973fe3b1281225aa.type());
                        Dynamic<?> local10_9_m973fe3b1281225aa = local3_2_m973fe3b1281225aa.computeIfAbsent(
                           local9_8_m973fe3b1281225aa, arg1_m274615981d2f9594 -> local2_1_m973fe3b1281225aa.emptyMap()
                        );
                        local3_2_m973fe3b1281225aa.put(
                           local9_8_m973fe3b1281225aa,
                           local10_9_m973fe3b1281225aa.set(local8_7_m973fe3b1281225aa.typeKey(), (Dynamic<?>)local6_5_m973fe3b1281225aa.getValue())
                        );
                     }
                  }
               }
            }

            return Util.readTypedOrThrow(
               local2_2_maefc2ce722e496b1, local2_1_m973fe3b1281225aa.emptyMap().set("stats", local2_1_m973fe3b1281225aa.createMap(local3_2_m973fe3b1281225aa))
            );
         }
      );
   }

   private static String upgradeBlock(String arg0_m7e1729f2da0618e6) {
      return BlockStateData.upgradeBlock(arg0_m7e1729f2da0618e6);
   }

   record StatType(String type, String typeKey) {
   }
}
