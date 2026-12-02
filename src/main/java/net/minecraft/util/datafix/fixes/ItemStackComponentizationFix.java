package net.minecraft.util.datafix.fixes;

import com.google.common.base.Splitter;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.MapLike;
import com.mojang.serialization.OptionalDynamic;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.util.Mth;
import net.minecraft.util.datafix.ComponentDataFixUtils;
import net.minecraft.util.datafix.schemas.NamespacedSchema;

public class ItemStackComponentizationFix extends DataFix {
   private static final int HIDE_ENCHANTMENTS = 1;
   private static final int HIDE_MODIFIERS = 2;
   private static final int HIDE_UNBREAKABLE = 4;
   private static final int HIDE_CAN_DESTROY = 8;
   private static final int HIDE_CAN_PLACE = 16;
   private static final int HIDE_ADDITIONAL = 32;
   private static final int HIDE_DYE = 64;
   private static final int HIDE_UPGRADES = 128;
   private static final Set<String> POTION_HOLDER_IDS = Set.of(
      "minecraft:potion", "minecraft:splash_potion", "minecraft:lingering_potion", "minecraft:tipped_arrow"
   );
   private static final Set<String> BUCKETED_MOB_IDS = Set.of(
      "minecraft:pufferfish_bucket",
      "minecraft:salmon_bucket",
      "minecraft:cod_bucket",
      "minecraft:tropical_fish_bucket",
      "minecraft:axolotl_bucket",
      "minecraft:tadpole_bucket"
   );
   private static final List<String> BUCKETED_MOB_TAGS = List.of(
      "NoAI", "Silent", "NoGravity", "Glowing", "Invulnerable", "Health", "Age", "Variant", "HuntingCooldown", "BucketVariantTag"
   );
   private static final Set<String> BOOLEAN_BLOCK_STATE_PROPERTIES = Set.of(
      "attached",
      "bottom",
      "conditional",
      "disarmed",
      "drag",
      "enabled",
      "extended",
      "eye",
      "falling",
      "hanging",
      "has_bottle_0",
      "has_bottle_1",
      "has_bottle_2",
      "has_record",
      "has_book",
      "inverted",
      "in_wall",
      "lit",
      "locked",
      "occupied",
      "open",
      "persistent",
      "powered",
      "short",
      "signal_fire",
      "snowy",
      "triggered",
      "unstable",
      "waterlogged",
      "berries",
      "bloom",
      "shrieking",
      "can_summon",
      "up",
      "down",
      "north",
      "east",
      "south",
      "west",
      "slot_0_occupied",
      "slot_1_occupied",
      "slot_2_occupied",
      "slot_3_occupied",
      "slot_4_occupied",
      "slot_5_occupied",
      "cracked",
      "crafting"
   );
   private static final Splitter PROPERTY_SPLITTER = Splitter.on(',');

   private static boolean isValidPlayerName(String arg0_me4961a5e4508e2cd) {
      return arg0_me4961a5e4508e2cd.length() > 16
         ? false
         : arg0_me4961a5e4508e2cd.chars().filter(arg0_m3f61daaf9809251d -> arg0_m3f61daaf9809251d <= 32 || arg0_m3f61daaf9809251d >= 127).findAny().isEmpty();
   }

   private static void fixWrittenBook(ItemStackComponentizationFix.ItemStackData arg0_m352141847d2355e5, Dynamic<?> arg1_m352141847d2355e5) {
      Dynamic<?> local2_1_m352141847d2355e5 = fixBookPages(arg0_m352141847d2355e5, arg1_m352141847d2355e5);
      String local3_2_m352141847d2355e5 = arg0_m352141847d2355e5.removeTag("title").asString("");
      Optional<String> local4_3_m352141847d2355e5 = arg0_m352141847d2355e5.removeTag("filtered_title").asString().result();
      Dynamic<?> local5_4_m352141847d2355e5 = arg1_m352141847d2355e5.emptyMap();
      local5_4_m352141847d2355e5 = local5_4_m352141847d2355e5.set(
         "title", createFilteredText(arg1_m352141847d2355e5, local3_2_m352141847d2355e5, local4_3_m352141847d2355e5)
      );
      local5_4_m352141847d2355e5 = arg0_m352141847d2355e5.moveTagInto("author", local5_4_m352141847d2355e5, "author");
      local5_4_m352141847d2355e5 = arg0_m352141847d2355e5.moveTagInto("resolved", local5_4_m352141847d2355e5, "resolved");
      local5_4_m352141847d2355e5 = arg0_m352141847d2355e5.moveTagInto("generation", local5_4_m352141847d2355e5, "generation");
      if (local2_1_m352141847d2355e5 != null) {
         local5_4_m352141847d2355e5 = local5_4_m352141847d2355e5.set("pages", local2_1_m352141847d2355e5);
      }

      arg0_m352141847d2355e5.setComponent("minecraft:written_book_content", local5_4_m352141847d2355e5);
   }

   private static String fixMapDecorationType(int arg0_me4d3dab085e5180c) {
      return switch (arg0_me4d3dab085e5180c) {
         case 1 -> "frame";
         case 2 -> "red_marker";
         case 3 -> "blue_marker";
         case 4 -> "target_x";
         case 5 -> "target_point";
         case 6 -> "player_off_map";
         case 7 -> "player_off_limits";
         case 8 -> "mansion";
         case 9 -> "monument";
         case 10 -> "banner_white";
         case 11 -> "banner_orange";
         case 12 -> "banner_magenta";
         case 13 -> "banner_light_blue";
         case 14 -> "banner_yellow";
         case 15 -> "banner_lime";
         case 16 -> "banner_pink";
         case 17 -> "banner_gray";
         case 18 -> "banner_light_gray";
         case 19 -> "banner_cyan";
         case 20 -> "banner_purple";
         case 21 -> "banner_blue";
         case 22 -> "banner_brown";
         case 23 -> "banner_green";
         case 24 -> "banner_red";
         case 25 -> "banner_black";
         case 26 -> "red_x";
         case 27 -> "village_desert";
         case 28 -> "village_plains";
         case 29 -> "village_savanna";
         case 30 -> "village_snowy";
         case 31 -> "village_taiga";
         case 32 -> "jungle_temple";
         case 33 -> "swamp_hut";
         default -> "player";
      };
   }

   private static void fixAdventureModeChecks(
      ItemStackComponentizationFix.ItemStackData arg0_m42ab3a2d61724d3c, Dynamic<?> arg1_m42ab3a2d61724d3c, int arg2_m42ab3a2d61724d3c
   ) {
      fixBlockStatePredicates(arg0_m42ab3a2d61724d3c, arg1_m42ab3a2d61724d3c, "CanDestroy", "minecraft:can_break", (arg2_m42ab3a2d61724d3c & 8) != 0);
      fixBlockStatePredicates(arg0_m42ab3a2d61724d3c, arg1_m42ab3a2d61724d3c, "CanPlaceOn", "minecraft:can_place_on", (arg2_m42ab3a2d61724d3c & 16) != 0);
   }

   private static void fixEnchantments(
      ItemStackComponentizationFix.ItemStackData arg0_m3e7a8f52622d42b8,
      Dynamic<?> arg1_m3e7a8f52622d42b8,
      String arg2_m3e7a8f52622d42b8,
      String arg3_m3e7a8f52622d42b8,
      boolean arg4_m3e7a8f52622d42b8
   ) {
      OptionalDynamic<?> local5_1_m3e7a8f52622d42b8 = arg0_m3e7a8f52622d42b8.removeTag(arg2_m3e7a8f52622d42b8);
      List<Pair<String, Integer>> local6_2_m3e7a8f52622d42b8 = local5_1_m3e7a8f52622d42b8.asList(Function.identity())
         .stream()
         .flatMap(arg0_m44d6201b79a3299b -> parseEnchantment((Dynamic<?>)arg0_m44d6201b79a3299b).stream())
         .toList();
      if (!local6_2_m3e7a8f52622d42b8.isEmpty() || arg4_m3e7a8f52622d42b8) {
         Dynamic<?> local7_4_m3e7a8f52622d42b8 = arg1_m3e7a8f52622d42b8.emptyMap();
         Dynamic<?> local8_5_m3e7a8f52622d42b8 = arg1_m3e7a8f52622d42b8.emptyMap();

         for (Pair<String, Integer> local10_7_m3e7a8f52622d42b8 : local6_2_m3e7a8f52622d42b8) {
            local8_5_m3e7a8f52622d42b8 = local8_5_m3e7a8f52622d42b8.set(
               local10_7_m3e7a8f52622d42b8.getFirst(), arg1_m3e7a8f52622d42b8.createInt(local10_7_m3e7a8f52622d42b8.getSecond())
            );
         }

         local7_4_m3e7a8f52622d42b8 = local7_4_m3e7a8f52622d42b8.set("levels", local8_5_m3e7a8f52622d42b8);
         if (arg4_m3e7a8f52622d42b8) {
            local7_4_m3e7a8f52622d42b8 = local7_4_m3e7a8f52622d42b8.set("show_in_tooltip", arg1_m3e7a8f52622d42b8.createBoolean(false));
         }

         arg0_m3e7a8f52622d42b8.setComponent(arg3_m3e7a8f52622d42b8, local7_4_m3e7a8f52622d42b8);
      }

      if (local5_1_m3e7a8f52622d42b8.result().isPresent() && local6_2_m3e7a8f52622d42b8.isEmpty()) {
         arg0_m3e7a8f52622d42b8.setComponent("minecraft:enchantment_glint_override", arg1_m3e7a8f52622d42b8.createBoolean(true));
      }
   }

   public ItemStackComponentizationFix(Schema arg0_m76b2061100d2539b) {
      super(arg0_m76b2061100d2539b, true);
   }

   @Nullable
   private static Dynamic<?> fixBookPages(ItemStackComponentizationFix.ItemStackData arg0_m40cb2f6c9b6d6344, Dynamic<?> arg1_m40cb2f6c9b6d6344) {
      List<String> local2_1_m40cb2f6c9b6d6344 = arg0_m40cb2f6c9b6d6344.removeTag("pages").asList(arg0_m5c4f71371e3ae2e5 -> arg0_m5c4f71371e3ae2e5.asString(""));
      Map<String, String> local3_2_m40cb2f6c9b6d6344 = arg0_m40cb2f6c9b6d6344.removeTag("filtered_pages")
         .asMap(arg0_m3b6036bf721e4b71 -> arg0_m3b6036bf721e4b71.asString("0"), arg0_ma499d7fbf8330208 -> arg0_ma499d7fbf8330208.asString(""));
      if (local2_1_m40cb2f6c9b6d6344.isEmpty()) {
         return null;
      }

      List<Dynamic<?>> local4_4_m40cb2f6c9b6d6344 = new ArrayList<>(local2_1_m40cb2f6c9b6d6344.size());

      for (int local5_5_m40cb2f6c9b6d6344 = 0; local5_5_m40cb2f6c9b6d6344 < local2_1_m40cb2f6c9b6d6344.size(); local5_5_m40cb2f6c9b6d6344++) {
         String local6_6_m40cb2f6c9b6d6344 = local2_1_m40cb2f6c9b6d6344.get(local5_5_m40cb2f6c9b6d6344);
         String local7_7_m40cb2f6c9b6d6344 = local3_2_m40cb2f6c9b6d6344.get(String.valueOf(local5_5_m40cb2f6c9b6d6344));
         local4_4_m40cb2f6c9b6d6344.add(createFilteredText(arg1_m40cb2f6c9b6d6344, local6_6_m40cb2f6c9b6d6344, Optional.ofNullable(local7_7_m40cb2f6c9b6d6344)));
      }

      return arg1_m40cb2f6c9b6d6344.createList(local4_4_m40cb2f6c9b6d6344.stream());
   }

   public static Dynamic<?> fixProfile(Dynamic<?> arg0_m39398ec0db073787) {
      Optional<String> local1_1_m39398ec0db073787 = arg0_m39398ec0db073787.asString().result();
      if (local1_1_m39398ec0db073787.isPresent()) {
         return isValidPlayerName(local1_1_m39398ec0db073787.get())
            ? arg0_m39398ec0db073787.emptyMap().set("name", arg0_m39398ec0db073787.createString(local1_1_m39398ec0db073787.get()))
            : arg0_m39398ec0db073787.emptyMap();
      }

      String local2_5_m39398ec0db073787 = arg0_m39398ec0db073787.get("Name").asString("");
      Optional<? extends Dynamic<?>> local3_6_m39398ec0db073787 = arg0_m39398ec0db073787.get("Id").result();
      Dynamic<?> local4_7_m39398ec0db073787 = fixProfileProperties(arg0_m39398ec0db073787.get("Properties"));
      Dynamic<?> local5_8_m39398ec0db073787 = arg0_m39398ec0db073787.emptyMap();
      if (isValidPlayerName(local2_5_m39398ec0db073787)) {
         local5_8_m39398ec0db073787 = local5_8_m39398ec0db073787.set("name", arg0_m39398ec0db073787.createString(local2_5_m39398ec0db073787));
      }

      if (local3_6_m39398ec0db073787.isPresent()) {
         local5_8_m39398ec0db073787 = local5_8_m39398ec0db073787.set("id", (Dynamic<?>)local3_6_m39398ec0db073787.get());
      }

      if (local4_7_m39398ec0db073787 != null) {
         local5_8_m39398ec0db073787 = local5_8_m39398ec0db073787.set("properties", local4_7_m39398ec0db073787);
      }

      return local5_8_m39398ec0db073787;
   }

   private static <T> Dynamic<T> fixBlockEntityTag(
      ItemStackComponentizationFix.ItemStackData arg0_md6632a2b6e98b448, Dynamic<T> arg1_md6632a2b6e98b448, String arg2_md6632a2b6e98b448
   ) {
      arg0_md6632a2b6e98b448.setComponent("minecraft:lock", arg1_md6632a2b6e98b448.get("Lock"));
      arg1_md6632a2b6e98b448 = arg1_md6632a2b6e98b448.remove("Lock");
      Optional<Dynamic<T>> local3_1_md6632a2b6e98b448 = arg1_md6632a2b6e98b448.get("LootTable").result();
      if (local3_1_md6632a2b6e98b448.isPresent()) {
         Dynamic<T> local4_2_md6632a2b6e98b448 = arg1_md6632a2b6e98b448.emptyMap().set("loot_table", local3_1_md6632a2b6e98b448.get());
         long local5_3_md6632a2b6e98b448 = arg1_md6632a2b6e98b448.get("LootTableSeed").asLong(0L);
         if (local5_3_md6632a2b6e98b448 != 0L) {
            local4_2_md6632a2b6e98b448 = local4_2_md6632a2b6e98b448.set("seed", arg1_md6632a2b6e98b448.createLong(local5_3_md6632a2b6e98b448));
         }

         arg0_md6632a2b6e98b448.setComponent("minecraft:container_loot", local4_2_md6632a2b6e98b448);
         arg1_md6632a2b6e98b448 = arg1_md6632a2b6e98b448.remove("LootTable").remove("LootTableSeed");
      }
      return switch (arg2_md6632a2b6e98b448) {
         case "minecraft:skull" -> {
            arg0_md6632a2b6e98b448.setComponent("minecraft:note_block_sound", arg1_md6632a2b6e98b448.get("note_block_sound"));
            yield arg1_md6632a2b6e98b448.remove("note_block_sound");
         }
         case "minecraft:decorated_pot" -> {
            arg0_md6632a2b6e98b448.setComponent("minecraft:pot_decorations", arg1_md6632a2b6e98b448.get("sherds"));
            Optional<Dynamic<T>> local6_28_md6632a2b6e98b448 = arg1_md6632a2b6e98b448.get("item").result();
            if (local6_28_md6632a2b6e98b448.isPresent()) {
               arg0_md6632a2b6e98b448.setComponent(
                  "minecraft:container",
                  arg1_md6632a2b6e98b448.createList(
                     Stream.of(
                        arg1_md6632a2b6e98b448.emptyMap().set("slot", arg1_md6632a2b6e98b448.createInt(0)).set("item", local6_28_md6632a2b6e98b448.get())
                     )
                  )
               );
            }

            yield arg1_md6632a2b6e98b448.remove("sherds").remove("item");
         }
         case "minecraft:banner" -> {
            arg0_md6632a2b6e98b448.setComponent("minecraft:banner_patterns", arg1_md6632a2b6e98b448.get("patterns"));
            Optional<Number> local6_31_md6632a2b6e98b448 = arg1_md6632a2b6e98b448.get("Base").asNumber().result();
            if (local6_31_md6632a2b6e98b448.isPresent()) {
               arg0_md6632a2b6e98b448.setComponent(
                  "minecraft:base_color", arg1_md6632a2b6e98b448.createString(BannerPatternFormatFix.fixColor(local6_31_md6632a2b6e98b448.get().intValue()))
               );
            }

            yield arg1_md6632a2b6e98b448.remove("patterns").remove("Base");
         }
         case "minecraft:shulker_box", "minecraft:chest", "minecraft:trapped_chest", "minecraft:furnace", "minecraft:ender_chest", "minecraft:dispenser", "minecraft:dropper", "minecraft:brewing_stand", "minecraft:hopper", "minecraft:barrel", "minecraft:smoker", "minecraft:blast_furnace", "minecraft:campfire", "minecraft:chiseled_bookshelf", "minecraft:crafter" -> {
            List<Dynamic<T>> local6_34_md6632a2b6e98b448 = arg1_md6632a2b6e98b448.get("Items")
               .asList(
                  arg0_m3e98039ae48c964f -> arg0_m3e98039ae48c964f.emptyMap()
                     .set("slot", arg0_m3e98039ae48c964f.createInt(arg0_m3e98039ae48c964f.get("Slot").asByte((byte)0) & 255))
                     .set("item", arg0_m3e98039ae48c964f.remove("Slot"))
               );
            if (!local6_34_md6632a2b6e98b448.isEmpty()) {
               arg0_md6632a2b6e98b448.setComponent("minecraft:container", arg1_md6632a2b6e98b448.createList(local6_34_md6632a2b6e98b448.stream()));
            }

            yield arg1_md6632a2b6e98b448.remove("Items");
         }
         case "minecraft:beehive" -> {
            arg0_md6632a2b6e98b448.setComponent("minecraft:bees", arg1_md6632a2b6e98b448.get("bees"));
            yield arg1_md6632a2b6e98b448.remove("bees");
         }
         default -> arg1_md6632a2b6e98b448;
      };
   }

   private static Optional<Pair<String, Integer>> parseEnchantment(Dynamic<?> arg0_m2b2315579d617c8c) {
      return arg0_m2b2315579d617c8c.get("id")
         .asString()
         .apply2stable(
            (arg0_m42e243ad33479922, arg1_m42e243ad33479922) -> Pair.of(arg0_m42e243ad33479922, Mth.clamp(arg1_m42e243ad33479922.intValue(), 0, 255)),
            arg0_m2b2315579d617c8c.get("lvl").asNumber()
         )
         .result();
   }

   private static void fixBlockStatePredicates(
      ItemStackComponentizationFix.ItemStackData arg0_mcf412c1987a85479,
      Dynamic<?> arg1_mcf412c1987a85479,
      String arg2_mcf412c1987a85479,
      String arg3_mcf412c1987a85479,
      boolean arg4_mcf412c1987a85479
   ) {
      Optional<? extends Dynamic<?>> local5_1_mcf412c1987a85479 = arg0_mcf412c1987a85479.removeTag(arg2_mcf412c1987a85479).result();
      if (!local5_1_mcf412c1987a85479.isEmpty()) {
         Dynamic<?> local6_2_mcf412c1987a85479 = arg1_mcf412c1987a85479.emptyMap()
            .set(
               "predicates",
               arg1_mcf412c1987a85479.createList(
                  local5_1_mcf412c1987a85479.get()
                     .asStream()
                     .map(
                        arg0_m88dadac8bcdefe00 -> DataFixUtils.orElse(
                           arg0_m88dadac8bcdefe00.asString()
                              .map(arg1_m268e4aa0edbed436 -> fixBlockStatePredicate((Dynamic<?>)arg0_m88dadac8bcdefe00, arg1_m268e4aa0edbed436))
                              .result(),
                           arg0_m88dadac8bcdefe00
                        )
                     )
               )
            );
         if (arg4_mcf412c1987a85479) {
            local6_2_mcf412c1987a85479 = local6_2_mcf412c1987a85479.set("show_in_tooltip", arg1_mcf412c1987a85479.createBoolean(false));
         }

         arg0_mcf412c1987a85479.setComponent(arg3_mcf412c1987a85479, local6_2_mcf412c1987a85479);
      }
   }

   private static Dynamic<?> fixBlockStateTag(Dynamic<?> arg0_mc65e852dfdc0ce98) {
      return DataFixUtils.orElse(
         arg0_mc65e852dfdc0ce98.asMapOpt()
            .result()
            .map(
               arg0_mac94a5d146cb5bff -> arg0_mac94a5d146cb5bff.collect(
                  Collectors.toMap(
                     Pair::getFirst,
                     arg0_m83b970ab6be19be9 -> {
                        String local1_1_m83b970ab6be19be9 = ((Dynamic)arg0_m83b970ab6be19be9.getFirst()).asString("");
                        Dynamic<?> local2_2_m83b970ab6be19be9 = (Dynamic<?>)arg0_m83b970ab6be19be9.getSecond();
                        if (BOOLEAN_BLOCK_STATE_PROPERTIES.contains(local1_1_m83b970ab6be19be9)) {
                           Optional<Boolean> local3_3_m83b970ab6be19be9 = local2_2_m83b970ab6be19be9.asBoolean().result();
                           if (local3_3_m83b970ab6be19be9.isPresent()) {
                              return local2_2_m83b970ab6be19be9.createString(String.valueOf(local3_3_m83b970ab6be19be9.get()));
                           }
                        }

                        Optional<Number> local3_5_m83b970ab6be19be9 = local2_2_m83b970ab6be19be9.asNumber().result();
                        return local3_5_m83b970ab6be19be9.isPresent()
                           ? local2_2_m83b970ab6be19be9.createString(local3_5_m83b970ab6be19be9.get().toString())
                           : local2_2_m83b970ab6be19be9;
                     }
                  )
               )
            )
            .map(arg0_mc65e852dfdc0ce98::createMap),
         arg0_mc65e852dfdc0ce98
      );
   }

   @Nullable
   private static Dynamic<?> fixProfileProperties(OptionalDynamic<?> arg0_m37567a2ca2180adb) {
      Map<String, List<Pair<String, Optional<String>>>> local1_1_m37567a2ca2180adb = arg0_m37567a2ca2180adb.asMap(
         arg0_md6254c626a0c35c2 -> arg0_md6254c626a0c35c2.asString(""), arg0_me2169b1692e79d1a -> arg0_me2169b1692e79d1a.asList(arg0_m63247ba445514474 -> {
            String local1_1_m63247ba445514474 = arg0_m63247ba445514474.get("Value").asString("");
            Optional<String> local2_2_m63247ba445514474 = arg0_m63247ba445514474.get("Signature").asString().result();
            return Pair.of(local1_1_m63247ba445514474, local2_2_m63247ba445514474);
         })
      );
      return local1_1_m37567a2ca2180adb.isEmpty()
         ? null
         : arg0_m37567a2ca2180adb.createList(
            local1_1_m37567a2ca2180adb.entrySet()
               .stream()
               .flatMap(
                  arg1_md912587837552f64 -> arg1_md912587837552f64.getValue()
                     .stream()
                     .map(
                        arg2_m79a3567bda39f7c9 -> {
                           Dynamic<?> local3_1_m79a3567bda39f7c9 = arg0_m37567a2ca2180adb.emptyMap()
                              .set("name", arg0_m37567a2ca2180adb.createString(arg1_md912587837552f64.getKey()))
                              .set("value", arg0_m37567a2ca2180adb.createString(arg2_m79a3567bda39f7c9.getFirst()));
                           Optional<String> local4_2_m79a3567bda39f7c9 = arg2_m79a3567bda39f7c9.getSecond();
                           return local4_2_m79a3567bda39f7c9.isPresent()
                              ? local3_1_m79a3567bda39f7c9.set("signature", arg0_m37567a2ca2180adb.createString(local4_2_m79a3567bda39f7c9.get()))
                              : local3_1_m79a3567bda39f7c9;
                        }
                     )
               )
         );
   }

   private static Dynamic<?> fixDisplay(
      ItemStackComponentizationFix.ItemStackData arg0_m82d4227eab4d29bd, Dynamic<?> arg1_m82d4227eab4d29bd, int arg2_m82d4227eab4d29bd
   ) {
      arg0_m82d4227eab4d29bd.setComponent("minecraft:custom_name", arg1_m82d4227eab4d29bd.get("Name"));
      arg0_m82d4227eab4d29bd.setComponent("minecraft:lore", arg1_m82d4227eab4d29bd.get("Lore"));
      Optional<Integer> local3_1_m82d4227eab4d29bd = arg1_m82d4227eab4d29bd.get("color").asNumber().result().map(Number::intValue);
      boolean local4_4_m82d4227eab4d29bd = (arg2_m82d4227eab4d29bd & 64) != 0;
      if (local3_1_m82d4227eab4d29bd.isPresent() || local4_4_m82d4227eab4d29bd) {
         Dynamic<?> local5_6_m82d4227eab4d29bd = arg1_m82d4227eab4d29bd.emptyMap()
            .set("rgb", arg1_m82d4227eab4d29bd.createInt(local3_1_m82d4227eab4d29bd.orElse(10511680)));
         if (local4_4_m82d4227eab4d29bd) {
            local5_6_m82d4227eab4d29bd = local5_6_m82d4227eab4d29bd.set("show_in_tooltip", arg1_m82d4227eab4d29bd.createBoolean(false));
         }

         arg0_m82d4227eab4d29bd.setComponent("minecraft:dyed_color", local5_6_m82d4227eab4d29bd);
      }

      Optional<String> local5_9_m82d4227eab4d29bd = arg1_m82d4227eab4d29bd.get("LocName").asString().result();
      if (local5_9_m82d4227eab4d29bd.isPresent()) {
         arg0_m82d4227eab4d29bd.setComponent(
            "minecraft:item_name", ComponentDataFixUtils.createTranslatableComponent(arg1_m82d4227eab4d29bd.getOps(), local5_9_m82d4227eab4d29bd.get())
         );
      }

      if (arg0_m82d4227eab4d29bd.is("minecraft:filled_map")) {
         arg0_m82d4227eab4d29bd.setComponent("minecraft:map_color", arg1_m82d4227eab4d29bd.get("MapColor"));
         arg1_m82d4227eab4d29bd = arg1_m82d4227eab4d29bd.remove("MapColor");
      }

      return arg1_m82d4227eab4d29bd.remove("Name").remove("Lore").remove("color").remove("LocName");
   }

   private static Dynamic<?> fixFireworkExplosion(Dynamic<?> arg0_m4dfaf3231641d1f7) {
      arg0_m4dfaf3231641d1f7 = arg0_m4dfaf3231641d1f7.set("shape", arg0_m4dfaf3231641d1f7.createString(switch (arg0_m4dfaf3231641d1f7.get("Type").asInt(0)) {
         case 1 -> "large_ball";
         case 2 -> "star";
         case 3 -> "creeper";
         case 4 -> "burst";
         default -> "small_ball";
      })).remove("Type");
      arg0_m4dfaf3231641d1f7 = arg0_m4dfaf3231641d1f7.renameField("Colors", "colors");
      arg0_m4dfaf3231641d1f7 = arg0_m4dfaf3231641d1f7.renameField("FadeColors", "fade_colors");
      arg0_m4dfaf3231641d1f7 = arg0_m4dfaf3231641d1f7.renameField("Trail", "has_trail");
      return arg0_m4dfaf3231641d1f7.renameField("Flicker", "has_twinkle");
   }

   private static void fixWritableBook(ItemStackComponentizationFix.ItemStackData arg0_m730b54f37d795a83, Dynamic<?> arg1_m730b54f37d795a83) {
      Dynamic<?> local2_1_m730b54f37d795a83 = fixBookPages(arg0_m730b54f37d795a83, arg1_m730b54f37d795a83);
      if (local2_1_m730b54f37d795a83 != null) {
         arg0_m730b54f37d795a83.setComponent("minecraft:writable_book_content", arg1_m730b54f37d795a83.emptyMap().set("pages", local2_1_m730b54f37d795a83));
      }
   }

   private static Dynamic<?> fixBlockStatePredicate(Dynamic<?> arg0_mf75b22f6daed451b, String arg1_mf75b22f6daed451b) {
      int local2_1_mf75b22f6daed451b = arg1_mf75b22f6daed451b.indexOf(91);
      int local3_2_mf75b22f6daed451b = arg1_mf75b22f6daed451b.indexOf(123);
      int local4_3_mf75b22f6daed451b = arg1_mf75b22f6daed451b.length();
      if (local2_1_mf75b22f6daed451b != -1) {
         local4_3_mf75b22f6daed451b = local2_1_mf75b22f6daed451b;
      }

      if (local3_2_mf75b22f6daed451b != -1) {
         local4_3_mf75b22f6daed451b = Math.min(local4_3_mf75b22f6daed451b, local3_2_mf75b22f6daed451b);
      }

      String local5_6_mf75b22f6daed451b = arg1_mf75b22f6daed451b.substring(0, local4_3_mf75b22f6daed451b);
      Dynamic<?> local6_7_mf75b22f6daed451b = arg0_mf75b22f6daed451b.emptyMap()
         .set("blocks", arg0_mf75b22f6daed451b.createString(local5_6_mf75b22f6daed451b.trim()));
      int local7_8_mf75b22f6daed451b = arg1_mf75b22f6daed451b.indexOf(93);
      if (local2_1_mf75b22f6daed451b != -1 && local7_8_mf75b22f6daed451b != -1) {
         Dynamic<?> local8_9_mf75b22f6daed451b = arg0_mf75b22f6daed451b.emptyMap();

         for (String local10_11_mf75b22f6daed451b : PROPERTY_SPLITTER.split(
            arg1_mf75b22f6daed451b.substring(local2_1_mf75b22f6daed451b + 1, local7_8_mf75b22f6daed451b)
         )) {
            int local11_12_mf75b22f6daed451b = local10_11_mf75b22f6daed451b.indexOf(61);
            if (local11_12_mf75b22f6daed451b != -1) {
               String local12_13_mf75b22f6daed451b = local10_11_mf75b22f6daed451b.substring(0, local11_12_mf75b22f6daed451b).trim();
               String local13_14_mf75b22f6daed451b = local10_11_mf75b22f6daed451b.substring(local11_12_mf75b22f6daed451b + 1).trim();
               local8_9_mf75b22f6daed451b = local8_9_mf75b22f6daed451b.set(
                  local12_13_mf75b22f6daed451b, arg0_mf75b22f6daed451b.createString(local13_14_mf75b22f6daed451b)
               );
            }
         }

         local6_7_mf75b22f6daed451b = local6_7_mf75b22f6daed451b.set("state", local8_9_mf75b22f6daed451b);
      }

      int local8_18_mf75b22f6daed451b = arg1_mf75b22f6daed451b.indexOf(125);
      if (local3_2_mf75b22f6daed451b != -1 && local8_18_mf75b22f6daed451b != -1) {
         local6_7_mf75b22f6daed451b = local6_7_mf75b22f6daed451b.set(
            "nbt", arg0_mf75b22f6daed451b.createString(arg1_mf75b22f6daed451b.substring(local3_2_mf75b22f6daed451b, local8_18_mf75b22f6daed451b + 1))
         );
      }

      return local6_7_mf75b22f6daed451b;
   }

   private static void fixLodestoneTracker(ItemStackComponentizationFix.ItemStackData arg0_m4168d1cd96ac433f, Dynamic<?> arg1_m4168d1cd96ac433f) {
      Optional<? extends Dynamic<?>> local2_1_m4168d1cd96ac433f = arg0_m4168d1cd96ac433f.removeTag("LodestonePos").result();
      Optional<? extends Dynamic<?>> local3_2_m4168d1cd96ac433f = arg0_m4168d1cd96ac433f.removeTag("LodestoneDimension").result();
      if (!local2_1_m4168d1cd96ac433f.isEmpty() || !local3_2_m4168d1cd96ac433f.isEmpty()) {
         boolean local4_4_m4168d1cd96ac433f = arg0_m4168d1cd96ac433f.removeTag("LodestoneTracked").asBoolean(true);
         Dynamic<?> local5_5_m4168d1cd96ac433f = arg1_m4168d1cd96ac433f.emptyMap();
         if (local2_1_m4168d1cd96ac433f.isPresent() && local3_2_m4168d1cd96ac433f.isPresent()) {
            local5_5_m4168d1cd96ac433f = local5_5_m4168d1cd96ac433f.set(
               "target",
               arg1_m4168d1cd96ac433f.emptyMap()
                  .set("pos", (Dynamic<?>)local2_1_m4168d1cd96ac433f.get())
                  .set("dimension", (Dynamic<?>)local3_2_m4168d1cd96ac433f.get())
            );
         }

         if (!local4_4_m4168d1cd96ac433f) {
            local5_5_m4168d1cd96ac433f = local5_5_m4168d1cd96ac433f.set("tracked", arg1_m4168d1cd96ac433f.createBoolean(false));
         }

         arg0_m4168d1cd96ac433f.setComponent("minecraft:lodestone_tracker", local5_5_m4168d1cd96ac433f);
      }
   }

   private static void fixFireworkStar(ItemStackComponentizationFix.ItemStackData arg0_mfc2e9789596b6052) {
      arg0_mfc2e9789596b6052.fixSubTag("Explosion", true, arg1_m26694797c44a23bd -> {
         arg0_mfc2e9789596b6052.setComponent("minecraft:firework_explosion", fixFireworkExplosion(arg1_m26694797c44a23bd));
         return arg1_m26694797c44a23bd.remove("Type").remove("Colors").remove("FadeColors").remove("Trail").remove("Flicker");
      });
   }

   @Override
   protected TypeRewriteRule makeRule() {
      return this.writeFixAndRead(
         "ItemStack componentization",
         this.getInputSchema().getType(References.ITEM_STACK),
         this.getOutputSchema().getType(References.ITEM_STACK),
         arg0_mc94484ae81e2729b -> {
            Optional<? extends Dynamic<?>> local1_1_mc94484ae81e2729b = ItemStackComponentizationFix.ItemStackData.read(arg0_mc94484ae81e2729b)
               .map(arg0_m95c58463cb26f61f -> {
                  fixItemStack(arg0_m95c58463cb26f61f, arg0_m95c58463cb26f61f.tag);
                  return arg0_m95c58463cb26f61f.write();
               });
            return DataFixUtils.orElse(local1_1_mc94484ae81e2729b, arg0_mc94484ae81e2729b);
         }
      );
   }

   private static Dynamic<?> createFilteredText(Dynamic<?> arg0_mfa5f2f00c7658b92, String arg1_mfa5f2f00c7658b92, Optional<String> arg2_mfa5f2f00c7658b92) {
      Dynamic<?> local3_1_mfa5f2f00c7658b92 = arg0_mfa5f2f00c7658b92.emptyMap().set("raw", arg0_mfa5f2f00c7658b92.createString(arg1_mfa5f2f00c7658b92));
      if (arg2_mfa5f2f00c7658b92.isPresent()) {
         local3_1_mfa5f2f00c7658b92 = local3_1_mfa5f2f00c7658b92.set("filtered", arg0_mfa5f2f00c7658b92.createString(arg2_mfa5f2f00c7658b92.get()));
      }

      return local3_1_mfa5f2f00c7658b92;
   }

   private static Dynamic<?> fixAttributeModifier(Dynamic<?> arg0_m7df703954116aa17) {
      Dynamic<?> local1_1_m7df703954116aa17 = arg0_m7df703954116aa17.emptyMap()
         .set("name", arg0_m7df703954116aa17.createString(""))
         .set("amount", arg0_m7df703954116aa17.createDouble(0.0))
         .set("operation", arg0_m7df703954116aa17.createString("add_value"));
      local1_1_m7df703954116aa17 = Dynamic.copyField(arg0_m7df703954116aa17, "AttributeName", local1_1_m7df703954116aa17, "type");
      local1_1_m7df703954116aa17 = Dynamic.copyField(arg0_m7df703954116aa17, "Slot", local1_1_m7df703954116aa17, "slot");
      local1_1_m7df703954116aa17 = Dynamic.copyField(arg0_m7df703954116aa17, "UUID", local1_1_m7df703954116aa17, "uuid");
      local1_1_m7df703954116aa17 = Dynamic.copyField(arg0_m7df703954116aa17, "Name", local1_1_m7df703954116aa17, "name");
      local1_1_m7df703954116aa17 = Dynamic.copyField(arg0_m7df703954116aa17, "Amount", local1_1_m7df703954116aa17, "amount");
      return Dynamic.copyAndFixField(arg0_m7df703954116aa17, "Operation", local1_1_m7df703954116aa17, "operation", arg0_m779c6346f9496d53 -> {
         return arg0_m779c6346f9496d53.createString(switch (arg0_m779c6346f9496d53.asInt(0)) {
            case 1 -> "add_multiplied_base";
            case 2 -> "add_multiplied_total";
            default -> "add_value";
         });
      });
   }

   private static void fixAttributeModifiers(
      ItemStackComponentizationFix.ItemStackData arg0_me4c4f3a69e57eac2, Dynamic<?> arg1_me4c4f3a69e57eac2, int arg2_me4c4f3a69e57eac2
   ) {
      OptionalDynamic<?> local3_1_me4c4f3a69e57eac2 = arg0_me4c4f3a69e57eac2.removeTag("AttributeModifiers");
      if (!local3_1_me4c4f3a69e57eac2.result().isEmpty()) {
         boolean local4_4_me4c4f3a69e57eac2 = (arg2_me4c4f3a69e57eac2 & 2) != 0;
         List<? extends Dynamic<?>> local5_5_me4c4f3a69e57eac2 = local3_1_me4c4f3a69e57eac2.asList(ItemStackComponentizationFix::fixAttributeModifier);
         Dynamic<?> local6_6_me4c4f3a69e57eac2 = arg1_me4c4f3a69e57eac2.emptyMap()
            .set("modifiers", arg1_me4c4f3a69e57eac2.createList(local5_5_me4c4f3a69e57eac2.stream()));
         if (local4_4_me4c4f3a69e57eac2) {
            local6_6_me4c4f3a69e57eac2 = local6_6_me4c4f3a69e57eac2.set("show_in_tooltip", arg1_me4c4f3a69e57eac2.createBoolean(false));
         }

         arg0_me4c4f3a69e57eac2.setComponent("minecraft:attribute_modifiers", local6_6_me4c4f3a69e57eac2);
      }
   }

   private static Pair<Dynamic<?>, Dynamic<?>> fixMapDecoration(Dynamic<?> arg0_m9b5f6d30a69bac1f) {
      Dynamic<?> local1_1_m9b5f6d30a69bac1f = DataFixUtils.orElseGet(arg0_m9b5f6d30a69bac1f.get("id").result(), () -> arg0_m9b5f6d30a69bac1f.createString(""));
      Dynamic<?> local2_2_m9b5f6d30a69bac1f = arg0_m9b5f6d30a69bac1f.emptyMap()
         .set("type", arg0_m9b5f6d30a69bac1f.createString(fixMapDecorationType(arg0_m9b5f6d30a69bac1f.get("type").asInt(0))))
         .set("x", arg0_m9b5f6d30a69bac1f.createDouble(arg0_m9b5f6d30a69bac1f.get("x").asDouble(0.0)))
         .set("z", arg0_m9b5f6d30a69bac1f.createDouble(arg0_m9b5f6d30a69bac1f.get("z").asDouble(0.0)))
         .set("rotation", arg0_m9b5f6d30a69bac1f.createFloat((float)arg0_m9b5f6d30a69bac1f.get("rot").asDouble(0.0)));
      return Pair.of(local1_1_m9b5f6d30a69bac1f, local2_2_m9b5f6d30a69bac1f);
   }

   private static void fixBucketedMobData(ItemStackComponentizationFix.ItemStackData arg0_m617a1819db4b6c83, Dynamic<?> arg1_m617a1819db4b6c83) {
      Dynamic<?> local2_1_m617a1819db4b6c83 = arg1_m617a1819db4b6c83.emptyMap();

      for (String local4_3_m617a1819db4b6c83 : BUCKETED_MOB_TAGS) {
         local2_1_m617a1819db4b6c83 = arg0_m617a1819db4b6c83.moveTagInto(local4_3_m617a1819db4b6c83, local2_1_m617a1819db4b6c83, local4_3_m617a1819db4b6c83);
      }

      if (!local2_1_m617a1819db4b6c83.equals(arg1_m617a1819db4b6c83.emptyMap())) {
         arg0_m617a1819db4b6c83.setComponent("minecraft:bucket_entity_data", local2_1_m617a1819db4b6c83);
      }
   }

   private static void fixFireworkRocket(ItemStackComponentizationFix.ItemStackData arg0_m44e8ebe1c2ebb89e) {
      arg0_m44e8ebe1c2ebb89e.fixSubTag(
         "Fireworks",
         true,
         arg1_me6883751ce2ae70d -> {
            Stream<? extends Dynamic<?>> local2_1_me6883751ce2ae70d = arg1_me6883751ce2ae70d.get("Explosions")
               .asStream()
               .map(ItemStackComponentizationFix::fixFireworkExplosion);
            int local3_2_me6883751ce2ae70d = arg1_me6883751ce2ae70d.get("Flight").asInt(0);
            arg0_m44e8ebe1c2ebb89e.setComponent(
               "minecraft:fireworks",
               arg1_me6883751ce2ae70d.emptyMap()
                  .set("explosions", arg1_me6883751ce2ae70d.createList(local2_1_me6883751ce2ae70d))
                  .set("flight_duration", arg1_me6883751ce2ae70d.createByte((byte)local3_2_me6883751ce2ae70d))
            );
            return arg1_me6883751ce2ae70d.remove("Explosions").remove("Flight");
         }
      );
   }

   private static void fixPotionContents(ItemStackComponentizationFix.ItemStackData arg0_m1d6cc09e65500dd0, Dynamic<?> arg1_m1d6cc09e65500dd0) {
      Dynamic<?> local2_1_m1d6cc09e65500dd0 = arg1_m1d6cc09e65500dd0.emptyMap();
      Optional<String> local3_2_m1d6cc09e65500dd0 = arg0_m1d6cc09e65500dd0.removeTag("Potion")
         .asString()
         .result()
         .filter(arg0_m8cadaab073784d69 -> !arg0_m8cadaab073784d69.equals("minecraft:empty"));
      if (local3_2_m1d6cc09e65500dd0.isPresent()) {
         local2_1_m1d6cc09e65500dd0 = local2_1_m1d6cc09e65500dd0.set("potion", arg1_m1d6cc09e65500dd0.createString(local3_2_m1d6cc09e65500dd0.get()));
      }

      local2_1_m1d6cc09e65500dd0 = arg0_m1d6cc09e65500dd0.moveTagInto("CustomPotionColor", local2_1_m1d6cc09e65500dd0, "custom_color");
      local2_1_m1d6cc09e65500dd0 = arg0_m1d6cc09e65500dd0.moveTagInto("custom_potion_effects", local2_1_m1d6cc09e65500dd0, "custom_effects");
      if (!local2_1_m1d6cc09e65500dd0.equals(arg1_m1d6cc09e65500dd0.emptyMap())) {
         arg0_m1d6cc09e65500dd0.setComponent("minecraft:potion_contents", local2_1_m1d6cc09e65500dd0);
      }
   }

   private static void fixItemStack(ItemStackComponentizationFix.ItemStackData arg0_m60e33f3f9667bc50, Dynamic<?> arg1_m60e33f3f9667bc50) {
      int local2_1_m60e33f3f9667bc50 = arg0_m60e33f3f9667bc50.removeTag("HideFlags").asInt(0);
      arg0_m60e33f3f9667bc50.moveTagToComponent("Damage", "minecraft:damage", arg1_m60e33f3f9667bc50.createInt(0));
      arg0_m60e33f3f9667bc50.moveTagToComponent("RepairCost", "minecraft:repair_cost", arg1_m60e33f3f9667bc50.createInt(0));
      arg0_m60e33f3f9667bc50.moveTagToComponent("CustomModelData", "minecraft:custom_model_data");
      arg0_m60e33f3f9667bc50.removeTag("BlockStateTag")
         .result()
         .ifPresent(
            arg1_m55509ad9e9aaf91c -> arg0_m60e33f3f9667bc50.setComponent("minecraft:block_state", fixBlockStateTag((Dynamic<?>)arg1_m55509ad9e9aaf91c))
         );
      arg0_m60e33f3f9667bc50.moveTagToComponent("EntityTag", "minecraft:entity_data");
      arg0_m60e33f3f9667bc50.fixSubTag("BlockEntityTag", false, arg1_m0968107e5a58ab34 -> {
         String local2_1_m0968107e5a58ab34 = NamespacedSchema.ensureNamespaced(arg1_m0968107e5a58ab34.get("id").asString(""));
         arg1_m0968107e5a58ab34 = fixBlockEntityTag(arg0_m60e33f3f9667bc50, arg1_m0968107e5a58ab34, local2_1_m0968107e5a58ab34);
         Dynamic<?> local3_2_m0968107e5a58ab34 = arg1_m0968107e5a58ab34.remove("id");
         return local3_2_m0968107e5a58ab34.equals(arg1_m0968107e5a58ab34.emptyMap()) ? local3_2_m0968107e5a58ab34 : arg1_m0968107e5a58ab34;
      });
      arg0_m60e33f3f9667bc50.moveTagToComponent("BlockEntityTag", "minecraft:block_entity_data");
      if (arg0_m60e33f3f9667bc50.removeTag("Unbreakable").asBoolean(false)) {
         Dynamic<?> local3_2_m60e33f3f9667bc50 = arg1_m60e33f3f9667bc50.emptyMap();
         if ((local2_1_m60e33f3f9667bc50 & 4) != 0) {
            local3_2_m60e33f3f9667bc50 = local3_2_m60e33f3f9667bc50.set("show_in_tooltip", arg1_m60e33f3f9667bc50.createBoolean(false));
         }

         arg0_m60e33f3f9667bc50.setComponent("minecraft:unbreakable", local3_2_m60e33f3f9667bc50);
      }

      fixEnchantments(arg0_m60e33f3f9667bc50, arg1_m60e33f3f9667bc50, "Enchantments", "minecraft:enchantments", (local2_1_m60e33f3f9667bc50 & 1) != 0);
      if (arg0_m60e33f3f9667bc50.is("minecraft:enchanted_book")) {
         fixEnchantments(
            arg0_m60e33f3f9667bc50, arg1_m60e33f3f9667bc50, "StoredEnchantments", "minecraft:stored_enchantments", (local2_1_m60e33f3f9667bc50 & 32) != 0
         );
      }

      arg0_m60e33f3f9667bc50.fixSubTag(
         "display", false, arg2_m87f6cce504ac9059 -> fixDisplay(arg0_m60e33f3f9667bc50, arg2_m87f6cce504ac9059, local2_1_m60e33f3f9667bc50)
      );
      fixAdventureModeChecks(arg0_m60e33f3f9667bc50, arg1_m60e33f3f9667bc50, local2_1_m60e33f3f9667bc50);
      fixAttributeModifiers(arg0_m60e33f3f9667bc50, arg1_m60e33f3f9667bc50, local2_1_m60e33f3f9667bc50);
      Optional<? extends Dynamic<?>> local3_10_m60e33f3f9667bc50 = arg0_m60e33f3f9667bc50.removeTag("Trim").result();
      if (local3_10_m60e33f3f9667bc50.isPresent()) {
         Dynamic<?> local4_11_m60e33f3f9667bc50 = (Dynamic<?>)local3_10_m60e33f3f9667bc50.get();
         if ((local2_1_m60e33f3f9667bc50 & 128) != 0) {
            local4_11_m60e33f3f9667bc50 = local4_11_m60e33f3f9667bc50.set("show_in_tooltip", local4_11_m60e33f3f9667bc50.createBoolean(false));
         }

         arg0_m60e33f3f9667bc50.setComponent("minecraft:trim", local4_11_m60e33f3f9667bc50);
      }

      if ((local2_1_m60e33f3f9667bc50 & 32) != 0) {
         arg0_m60e33f3f9667bc50.setComponent("minecraft:hide_additional_tooltip", arg1_m60e33f3f9667bc50.emptyMap());
      }

      if (arg0_m60e33f3f9667bc50.is("minecraft:crossbow")) {
         arg0_m60e33f3f9667bc50.removeTag("Charged");
         arg0_m60e33f3f9667bc50.moveTagToComponent("ChargedProjectiles", "minecraft:charged_projectiles", arg1_m60e33f3f9667bc50.createList(Stream.empty()));
      }

      if (arg0_m60e33f3f9667bc50.is("minecraft:bundle")) {
         arg0_m60e33f3f9667bc50.moveTagToComponent("Items", "minecraft:bundle_contents", arg1_m60e33f3f9667bc50.createList(Stream.empty()));
      }

      if (arg0_m60e33f3f9667bc50.is("minecraft:filled_map")) {
         arg0_m60e33f3f9667bc50.moveTagToComponent("map", "minecraft:map_id");
         Map<? extends Dynamic<?>, ? extends Dynamic<?>> local4_17_m60e33f3f9667bc50 = arg0_m60e33f3f9667bc50.removeTag("Decorations")
            .asStream()
            .map(ItemStackComponentizationFix::fixMapDecoration)
            .collect(Collectors.toMap(Pair::getFirst, Pair::getSecond, (arg0_m5a52aad443f49e71, arg1_m5a52aad443f49e71) -> arg0_m5a52aad443f49e71));
         if (!local4_17_m60e33f3f9667bc50.isEmpty()) {
            arg0_m60e33f3f9667bc50.setComponent("minecraft:map_decorations", arg1_m60e33f3f9667bc50.createMap(local4_17_m60e33f3f9667bc50));
         }
      }

      if (arg0_m60e33f3f9667bc50.is(POTION_HOLDER_IDS)) {
         fixPotionContents(arg0_m60e33f3f9667bc50, arg1_m60e33f3f9667bc50);
      }

      if (arg0_m60e33f3f9667bc50.is("minecraft:writable_book")) {
         fixWritableBook(arg0_m60e33f3f9667bc50, arg1_m60e33f3f9667bc50);
      }

      if (arg0_m60e33f3f9667bc50.is("minecraft:written_book")) {
         fixWrittenBook(arg0_m60e33f3f9667bc50, arg1_m60e33f3f9667bc50);
      }

      if (arg0_m60e33f3f9667bc50.is("minecraft:suspicious_stew")) {
         arg0_m60e33f3f9667bc50.moveTagToComponent("effects", "minecraft:suspicious_stew_effects");
      }

      if (arg0_m60e33f3f9667bc50.is("minecraft:debug_stick")) {
         arg0_m60e33f3f9667bc50.moveTagToComponent("DebugProperty", "minecraft:debug_stick_state");
      }

      if (arg0_m60e33f3f9667bc50.is(BUCKETED_MOB_IDS)) {
         fixBucketedMobData(arg0_m60e33f3f9667bc50, arg1_m60e33f3f9667bc50);
      }

      if (arg0_m60e33f3f9667bc50.is("minecraft:goat_horn")) {
         arg0_m60e33f3f9667bc50.moveTagToComponent("instrument", "minecraft:instrument");
      }

      if (arg0_m60e33f3f9667bc50.is("minecraft:knowledge_book")) {
         arg0_m60e33f3f9667bc50.moveTagToComponent("Recipes", "minecraft:recipes");
      }

      if (arg0_m60e33f3f9667bc50.is("minecraft:compass")) {
         fixLodestoneTracker(arg0_m60e33f3f9667bc50, arg1_m60e33f3f9667bc50);
      }

      if (arg0_m60e33f3f9667bc50.is("minecraft:firework_rocket")) {
         fixFireworkRocket(arg0_m60e33f3f9667bc50);
      }

      if (arg0_m60e33f3f9667bc50.is("minecraft:firework_star")) {
         fixFireworkStar(arg0_m60e33f3f9667bc50);
      }

      if (arg0_m60e33f3f9667bc50.is("minecraft:player_head")) {
         arg0_m60e33f3f9667bc50.removeTag("SkullOwner")
            .result()
            .ifPresent(arg1_mf9f99cbaf9489673 -> arg0_m60e33f3f9667bc50.setComponent("minecraft:profile", fixProfile((Dynamic<?>)arg1_mf9f99cbaf9489673)));
      }
   }

   static class ItemStackData {
      private final String item;
      private final int count;
      private Dynamic<?> components;
      private final Dynamic<?> remainder;
      Dynamic<?> tag;

      public void setComponent(String arg0_m7e188ced2b3a30ab, OptionalDynamic<?> arg1_m7e188ced2b3a30ab) {
         arg1_m7e188ced2b3a30ab.result()
            .ifPresent(arg1_m78d096f15afd675c -> this.components = this.components.set(arg0_m7e188ced2b3a30ab, (Dynamic<?>)arg1_m78d096f15afd675c));
      }

      public boolean is(Set<String> arg0_meee90422f92fac76) {
         return arg0_meee90422f92fac76.contains(this.item);
      }

      public void moveTagToComponent(String arg0_m4ebf16c3b13d72e8, String arg1_m4ebf16c3b13d72e8, Dynamic<?> arg2_m4ebf16c3b13d72e8) {
         Optional<? extends Dynamic<?>> local4_1_m4ebf16c3b13d72e8 = this.removeTag(arg0_m4ebf16c3b13d72e8).result();
         if (local4_1_m4ebf16c3b13d72e8.isPresent() && !local4_1_m4ebf16c3b13d72e8.get().equals(arg2_m4ebf16c3b13d72e8)) {
            this.setComponent(arg1_m4ebf16c3b13d72e8, (Dynamic<?>)local4_1_m4ebf16c3b13d72e8.get());
         }
      }

      public boolean hasComponent(String arg0_m89e0110d1904665b) {
         return this.components.get(arg0_m89e0110d1904665b).result().isPresent();
      }

      public OptionalDynamic<?> removeTag(String arg0_m2fb3c65b05898766) {
         OptionalDynamic<?> local2_1_m2fb3c65b05898766 = this.tag.get(arg0_m2fb3c65b05898766);
         this.tag = this.tag.remove(arg0_m2fb3c65b05898766);
         return local2_1_m2fb3c65b05898766;
      }

      public static Optional<ItemStackComponentizationFix.ItemStackData> read(Dynamic<?> arg0_mfd0eb6e5653eda45) {
         return arg0_mfd0eb6e5653eda45.get("id")
            .asString()
            .apply2stable(
               (arg1_mbd3bfd455e37f0b1, arg2_mbd3bfd455e37f0b1) -> new ItemStackComponentizationFix.ItemStackData(
                  arg1_mbd3bfd455e37f0b1, arg2_mbd3bfd455e37f0b1.intValue(), arg0_mfd0eb6e5653eda45.remove("id").remove("Count")
               ),
               arg0_mfd0eb6e5653eda45.get("Count").asNumber()
            )
            .result();
      }

      private ItemStackData(String arg0_m354c09cec7772113, int arg1_m354c09cec7772113, Dynamic<?> arg2_m354c09cec7772113) {
         this.item = NamespacedSchema.ensureNamespaced(arg0_m354c09cec7772113);
         this.count = arg1_m354c09cec7772113;
         this.components = arg2_m354c09cec7772113.emptyMap();
         this.tag = arg2_m354c09cec7772113.get("tag").orElseEmptyMap();
         this.remainder = arg2_m354c09cec7772113.remove("tag");
      }

      private static <T> Dynamic<T> mergeRemainder(Dynamic<T> arg0_m9af62d872186b222, Dynamic<?> arg1_m9af62d872186b222) {
         DynamicOps<T> local2_1_m9af62d872186b222 = arg0_m9af62d872186b222.getOps();
         return local2_1_m9af62d872186b222.getMap(arg0_m9af62d872186b222.getValue())
            .flatMap(
               arg2_m0ddca0f46df76314 -> local2_1_m9af62d872186b222.mergeToMap(
                  arg1_m9af62d872186b222.convert(local2_1_m9af62d872186b222).getValue(), (MapLike<T>)arg2_m0ddca0f46df76314
               )
            )
            .map(arg1_m5059d8d34c46c07e -> new Dynamic<>(local2_1_m9af62d872186b222, (T)arg1_m5059d8d34c46c07e))
            .result()
            .orElse(arg0_m9af62d872186b222);
      }

      public void setComponent(String arg0_m35240b3adfa56151, Dynamic<?> arg1_m35240b3adfa56151) {
         this.components = this.components.set(arg0_m35240b3adfa56151, arg1_m35240b3adfa56151);
      }

      public Dynamic<?> moveTagInto(String arg0_m528e7191a813a8ae, Dynamic<?> arg1_m528e7191a813a8ae, String arg2_m528e7191a813a8ae) {
         Optional<? extends Dynamic<?>> local4_1_m528e7191a813a8ae = this.removeTag(arg0_m528e7191a813a8ae).result();
         return local4_1_m528e7191a813a8ae.isPresent()
            ? arg1_m528e7191a813a8ae.set(arg2_m528e7191a813a8ae, (Dynamic<?>)local4_1_m528e7191a813a8ae.get())
            : arg1_m528e7191a813a8ae;
      }

      public Dynamic<?> write() {
         Dynamic<?> local1_1_me6c4452dc6c67929 = this.tag.emptyMap().set("id", this.tag.createString(this.item)).set("count", this.tag.createInt(this.count));
         if (!this.tag.equals(this.tag.emptyMap())) {
            this.components = this.components.set("minecraft:custom_data", this.tag);
         }

         if (!this.components.equals(this.tag.emptyMap())) {
            local1_1_me6c4452dc6c67929 = local1_1_me6c4452dc6c67929.set("components", this.components);
         }

         return mergeRemainder(local1_1_me6c4452dc6c67929, this.remainder);
      }

      public void moveTagToComponent(String arg0_m926df840aaab1232, String arg1_m926df840aaab1232) {
         this.removeTag(arg0_m926df840aaab1232)
            .result()
            .ifPresent(arg1_m0d2490fd69887c70 -> this.setComponent(arg1_m926df840aaab1232, (Dynamic<?>)arg1_m0d2490fd69887c70));
      }

      public void fixSubTag(String arg0_me6a48bfc76c1d141, boolean arg1_me6a48bfc76c1d141, UnaryOperator<Dynamic<?>> arg2_me6a48bfc76c1d141) {
         OptionalDynamic<?> local4_1_me6a48bfc76c1d141 = this.tag.get(arg0_me6a48bfc76c1d141);
         if (!arg1_me6a48bfc76c1d141 || !local4_1_me6a48bfc76c1d141.result().isEmpty()) {
            Dynamic<?> local5_3_me6a48bfc76c1d141 = local4_1_me6a48bfc76c1d141.orElseEmptyMap();
            local5_3_me6a48bfc76c1d141 = arg2_me6a48bfc76c1d141.apply(local5_3_me6a48bfc76c1d141);
            if (local5_3_me6a48bfc76c1d141.equals(local5_3_me6a48bfc76c1d141.emptyMap())) {
               this.tag = this.tag.remove(arg0_me6a48bfc76c1d141);
            } else {
               this.tag = this.tag.set(arg0_me6a48bfc76c1d141, local5_3_me6a48bfc76c1d141);
            }
         }
      }

      public boolean is(String arg0_m95e913b8b9c28581) {
         return this.item.equals(arg0_m95e913b8b9c28581);
      }
   }
}
