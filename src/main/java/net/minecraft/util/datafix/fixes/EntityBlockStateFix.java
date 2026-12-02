package net.minecraft.util.datafix.fixes;

import com.google.common.collect.Maps;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Pair;
import com.mojang.datafixers.util.Unit;
import com.mojang.serialization.Dynamic;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.util.datafix.schemas.NamespacedSchema;

public class EntityBlockStateFix extends DataFix {
   private static final Map<String, Integer> MAP = DataFixUtils.make(Maps.newHashMap(), arg0_m058b6bb51c2fd0ee -> {
      arg0_m058b6bb51c2fd0ee.put("minecraft:air", 0);
      arg0_m058b6bb51c2fd0ee.put("minecraft:stone", 1);
      arg0_m058b6bb51c2fd0ee.put("minecraft:grass", 2);
      arg0_m058b6bb51c2fd0ee.put("minecraft:dirt", 3);
      arg0_m058b6bb51c2fd0ee.put("minecraft:cobblestone", 4);
      arg0_m058b6bb51c2fd0ee.put("minecraft:planks", 5);
      arg0_m058b6bb51c2fd0ee.put("minecraft:sapling", 6);
      arg0_m058b6bb51c2fd0ee.put("minecraft:bedrock", 7);
      arg0_m058b6bb51c2fd0ee.put("minecraft:flowing_water", 8);
      arg0_m058b6bb51c2fd0ee.put("minecraft:water", 9);
      arg0_m058b6bb51c2fd0ee.put("minecraft:flowing_lava", 10);
      arg0_m058b6bb51c2fd0ee.put("minecraft:lava", 11);
      arg0_m058b6bb51c2fd0ee.put("minecraft:sand", 12);
      arg0_m058b6bb51c2fd0ee.put("minecraft:gravel", 13);
      arg0_m058b6bb51c2fd0ee.put("minecraft:gold_ore", 14);
      arg0_m058b6bb51c2fd0ee.put("minecraft:iron_ore", 15);
      arg0_m058b6bb51c2fd0ee.put("minecraft:coal_ore", 16);
      arg0_m058b6bb51c2fd0ee.put("minecraft:log", 17);
      arg0_m058b6bb51c2fd0ee.put("minecraft:leaves", 18);
      arg0_m058b6bb51c2fd0ee.put("minecraft:sponge", 19);
      arg0_m058b6bb51c2fd0ee.put("minecraft:glass", 20);
      arg0_m058b6bb51c2fd0ee.put("minecraft:lapis_ore", 21);
      arg0_m058b6bb51c2fd0ee.put("minecraft:lapis_block", 22);
      arg0_m058b6bb51c2fd0ee.put("minecraft:dispenser", 23);
      arg0_m058b6bb51c2fd0ee.put("minecraft:sandstone", 24);
      arg0_m058b6bb51c2fd0ee.put("minecraft:noteblock", 25);
      arg0_m058b6bb51c2fd0ee.put("minecraft:bed", 26);
      arg0_m058b6bb51c2fd0ee.put("minecraft:golden_rail", 27);
      arg0_m058b6bb51c2fd0ee.put("minecraft:detector_rail", 28);
      arg0_m058b6bb51c2fd0ee.put("minecraft:sticky_piston", 29);
      arg0_m058b6bb51c2fd0ee.put("minecraft:web", 30);
      arg0_m058b6bb51c2fd0ee.put("minecraft:tallgrass", 31);
      arg0_m058b6bb51c2fd0ee.put("minecraft:deadbush", 32);
      arg0_m058b6bb51c2fd0ee.put("minecraft:piston", 33);
      arg0_m058b6bb51c2fd0ee.put("minecraft:piston_head", 34);
      arg0_m058b6bb51c2fd0ee.put("minecraft:wool", 35);
      arg0_m058b6bb51c2fd0ee.put("minecraft:piston_extension", 36);
      arg0_m058b6bb51c2fd0ee.put("minecraft:yellow_flower", 37);
      arg0_m058b6bb51c2fd0ee.put("minecraft:red_flower", 38);
      arg0_m058b6bb51c2fd0ee.put("minecraft:brown_mushroom", 39);
      arg0_m058b6bb51c2fd0ee.put("minecraft:red_mushroom", 40);
      arg0_m058b6bb51c2fd0ee.put("minecraft:gold_block", 41);
      arg0_m058b6bb51c2fd0ee.put("minecraft:iron_block", 42);
      arg0_m058b6bb51c2fd0ee.put("minecraft:double_stone_slab", 43);
      arg0_m058b6bb51c2fd0ee.put("minecraft:stone_slab", 44);
      arg0_m058b6bb51c2fd0ee.put("minecraft:brick_block", 45);
      arg0_m058b6bb51c2fd0ee.put("minecraft:tnt", 46);
      arg0_m058b6bb51c2fd0ee.put("minecraft:bookshelf", 47);
      arg0_m058b6bb51c2fd0ee.put("minecraft:mossy_cobblestone", 48);
      arg0_m058b6bb51c2fd0ee.put("minecraft:obsidian", 49);
      arg0_m058b6bb51c2fd0ee.put("minecraft:torch", 50);
      arg0_m058b6bb51c2fd0ee.put("minecraft:fire", 51);
      arg0_m058b6bb51c2fd0ee.put("minecraft:mob_spawner", 52);
      arg0_m058b6bb51c2fd0ee.put("minecraft:oak_stairs", 53);
      arg0_m058b6bb51c2fd0ee.put("minecraft:chest", 54);
      arg0_m058b6bb51c2fd0ee.put("minecraft:redstone_wire", 55);
      arg0_m058b6bb51c2fd0ee.put("minecraft:diamond_ore", 56);
      arg0_m058b6bb51c2fd0ee.put("minecraft:diamond_block", 57);
      arg0_m058b6bb51c2fd0ee.put("minecraft:crafting_table", 58);
      arg0_m058b6bb51c2fd0ee.put("minecraft:wheat", 59);
      arg0_m058b6bb51c2fd0ee.put("minecraft:farmland", 60);
      arg0_m058b6bb51c2fd0ee.put("minecraft:furnace", 61);
      arg0_m058b6bb51c2fd0ee.put("minecraft:lit_furnace", 62);
      arg0_m058b6bb51c2fd0ee.put("minecraft:standing_sign", 63);
      arg0_m058b6bb51c2fd0ee.put("minecraft:wooden_door", 64);
      arg0_m058b6bb51c2fd0ee.put("minecraft:ladder", 65);
      arg0_m058b6bb51c2fd0ee.put("minecraft:rail", 66);
      arg0_m058b6bb51c2fd0ee.put("minecraft:stone_stairs", 67);
      arg0_m058b6bb51c2fd0ee.put("minecraft:wall_sign", 68);
      arg0_m058b6bb51c2fd0ee.put("minecraft:lever", 69);
      arg0_m058b6bb51c2fd0ee.put("minecraft:stone_pressure_plate", 70);
      arg0_m058b6bb51c2fd0ee.put("minecraft:iron_door", 71);
      arg0_m058b6bb51c2fd0ee.put("minecraft:wooden_pressure_plate", 72);
      arg0_m058b6bb51c2fd0ee.put("minecraft:redstone_ore", 73);
      arg0_m058b6bb51c2fd0ee.put("minecraft:lit_redstone_ore", 74);
      arg0_m058b6bb51c2fd0ee.put("minecraft:unlit_redstone_torch", 75);
      arg0_m058b6bb51c2fd0ee.put("minecraft:redstone_torch", 76);
      arg0_m058b6bb51c2fd0ee.put("minecraft:stone_button", 77);
      arg0_m058b6bb51c2fd0ee.put("minecraft:snow_layer", 78);
      arg0_m058b6bb51c2fd0ee.put("minecraft:ice", 79);
      arg0_m058b6bb51c2fd0ee.put("minecraft:snow", 80);
      arg0_m058b6bb51c2fd0ee.put("minecraft:cactus", 81);
      arg0_m058b6bb51c2fd0ee.put("minecraft:clay", 82);
      arg0_m058b6bb51c2fd0ee.put("minecraft:reeds", 83);
      arg0_m058b6bb51c2fd0ee.put("minecraft:jukebox", 84);
      arg0_m058b6bb51c2fd0ee.put("minecraft:fence", 85);
      arg0_m058b6bb51c2fd0ee.put("minecraft:pumpkin", 86);
      arg0_m058b6bb51c2fd0ee.put("minecraft:netherrack", 87);
      arg0_m058b6bb51c2fd0ee.put("minecraft:soul_sand", 88);
      arg0_m058b6bb51c2fd0ee.put("minecraft:glowstone", 89);
      arg0_m058b6bb51c2fd0ee.put("minecraft:portal", 90);
      arg0_m058b6bb51c2fd0ee.put("minecraft:lit_pumpkin", 91);
      arg0_m058b6bb51c2fd0ee.put("minecraft:cake", 92);
      arg0_m058b6bb51c2fd0ee.put("minecraft:unpowered_repeater", 93);
      arg0_m058b6bb51c2fd0ee.put("minecraft:powered_repeater", 94);
      arg0_m058b6bb51c2fd0ee.put("minecraft:stained_glass", 95);
      arg0_m058b6bb51c2fd0ee.put("minecraft:trapdoor", 96);
      arg0_m058b6bb51c2fd0ee.put("minecraft:monster_egg", 97);
      arg0_m058b6bb51c2fd0ee.put("minecraft:stonebrick", 98);
      arg0_m058b6bb51c2fd0ee.put("minecraft:brown_mushroom_block", 99);
      arg0_m058b6bb51c2fd0ee.put("minecraft:red_mushroom_block", 100);
      arg0_m058b6bb51c2fd0ee.put("minecraft:iron_bars", 101);
      arg0_m058b6bb51c2fd0ee.put("minecraft:glass_pane", 102);
      arg0_m058b6bb51c2fd0ee.put("minecraft:melon_block", 103);
      arg0_m058b6bb51c2fd0ee.put("minecraft:pumpkin_stem", 104);
      arg0_m058b6bb51c2fd0ee.put("minecraft:melon_stem", 105);
      arg0_m058b6bb51c2fd0ee.put("minecraft:vine", 106);
      arg0_m058b6bb51c2fd0ee.put("minecraft:fence_gate", 107);
      arg0_m058b6bb51c2fd0ee.put("minecraft:brick_stairs", 108);
      arg0_m058b6bb51c2fd0ee.put("minecraft:stone_brick_stairs", 109);
      arg0_m058b6bb51c2fd0ee.put("minecraft:mycelium", 110);
      arg0_m058b6bb51c2fd0ee.put("minecraft:waterlily", 111);
      arg0_m058b6bb51c2fd0ee.put("minecraft:nether_brick", 112);
      arg0_m058b6bb51c2fd0ee.put("minecraft:nether_brick_fence", 113);
      arg0_m058b6bb51c2fd0ee.put("minecraft:nether_brick_stairs", 114);
      arg0_m058b6bb51c2fd0ee.put("minecraft:nether_wart", 115);
      arg0_m058b6bb51c2fd0ee.put("minecraft:enchanting_table", 116);
      arg0_m058b6bb51c2fd0ee.put("minecraft:brewing_stand", 117);
      arg0_m058b6bb51c2fd0ee.put("minecraft:cauldron", 118);
      arg0_m058b6bb51c2fd0ee.put("minecraft:end_portal", 119);
      arg0_m058b6bb51c2fd0ee.put("minecraft:end_portal_frame", 120);
      arg0_m058b6bb51c2fd0ee.put("minecraft:end_stone", 121);
      arg0_m058b6bb51c2fd0ee.put("minecraft:dragon_egg", 122);
      arg0_m058b6bb51c2fd0ee.put("minecraft:redstone_lamp", 123);
      arg0_m058b6bb51c2fd0ee.put("minecraft:lit_redstone_lamp", 124);
      arg0_m058b6bb51c2fd0ee.put("minecraft:double_wooden_slab", 125);
      arg0_m058b6bb51c2fd0ee.put("minecraft:wooden_slab", 126);
      arg0_m058b6bb51c2fd0ee.put("minecraft:cocoa", 127);
      arg0_m058b6bb51c2fd0ee.put("minecraft:sandstone_stairs", 128);
      arg0_m058b6bb51c2fd0ee.put("minecraft:emerald_ore", 129);
      arg0_m058b6bb51c2fd0ee.put("minecraft:ender_chest", 130);
      arg0_m058b6bb51c2fd0ee.put("minecraft:tripwire_hook", 131);
      arg0_m058b6bb51c2fd0ee.put("minecraft:tripwire", 132);
      arg0_m058b6bb51c2fd0ee.put("minecraft:emerald_block", 133);
      arg0_m058b6bb51c2fd0ee.put("minecraft:spruce_stairs", 134);
      arg0_m058b6bb51c2fd0ee.put("minecraft:birch_stairs", 135);
      arg0_m058b6bb51c2fd0ee.put("minecraft:jungle_stairs", 136);
      arg0_m058b6bb51c2fd0ee.put("minecraft:command_block", 137);
      arg0_m058b6bb51c2fd0ee.put("minecraft:beacon", 138);
      arg0_m058b6bb51c2fd0ee.put("minecraft:cobblestone_wall", 139);
      arg0_m058b6bb51c2fd0ee.put("minecraft:flower_pot", 140);
      arg0_m058b6bb51c2fd0ee.put("minecraft:carrots", 141);
      arg0_m058b6bb51c2fd0ee.put("minecraft:potatoes", 142);
      arg0_m058b6bb51c2fd0ee.put("minecraft:wooden_button", 143);
      arg0_m058b6bb51c2fd0ee.put("minecraft:skull", 144);
      arg0_m058b6bb51c2fd0ee.put("minecraft:anvil", 145);
      arg0_m058b6bb51c2fd0ee.put("minecraft:trapped_chest", 146);
      arg0_m058b6bb51c2fd0ee.put("minecraft:light_weighted_pressure_plate", 147);
      arg0_m058b6bb51c2fd0ee.put("minecraft:heavy_weighted_pressure_plate", 148);
      arg0_m058b6bb51c2fd0ee.put("minecraft:unpowered_comparator", 149);
      arg0_m058b6bb51c2fd0ee.put("minecraft:powered_comparator", 150);
      arg0_m058b6bb51c2fd0ee.put("minecraft:daylight_detector", 151);
      arg0_m058b6bb51c2fd0ee.put("minecraft:redstone_block", 152);
      arg0_m058b6bb51c2fd0ee.put("minecraft:quartz_ore", 153);
      arg0_m058b6bb51c2fd0ee.put("minecraft:hopper", 154);
      arg0_m058b6bb51c2fd0ee.put("minecraft:quartz_block", 155);
      arg0_m058b6bb51c2fd0ee.put("minecraft:quartz_stairs", 156);
      arg0_m058b6bb51c2fd0ee.put("minecraft:activator_rail", 157);
      arg0_m058b6bb51c2fd0ee.put("minecraft:dropper", 158);
      arg0_m058b6bb51c2fd0ee.put("minecraft:stained_hardened_clay", 159);
      arg0_m058b6bb51c2fd0ee.put("minecraft:stained_glass_pane", 160);
      arg0_m058b6bb51c2fd0ee.put("minecraft:leaves2", 161);
      arg0_m058b6bb51c2fd0ee.put("minecraft:log2", 162);
      arg0_m058b6bb51c2fd0ee.put("minecraft:acacia_stairs", 163);
      arg0_m058b6bb51c2fd0ee.put("minecraft:dark_oak_stairs", 164);
      arg0_m058b6bb51c2fd0ee.put("minecraft:slime", 165);
      arg0_m058b6bb51c2fd0ee.put("minecraft:barrier", 166);
      arg0_m058b6bb51c2fd0ee.put("minecraft:iron_trapdoor", 167);
      arg0_m058b6bb51c2fd0ee.put("minecraft:prismarine", 168);
      arg0_m058b6bb51c2fd0ee.put("minecraft:sea_lantern", 169);
      arg0_m058b6bb51c2fd0ee.put("minecraft:hay_block", 170);
      arg0_m058b6bb51c2fd0ee.put("minecraft:carpet", 171);
      arg0_m058b6bb51c2fd0ee.put("minecraft:hardened_clay", 172);
      arg0_m058b6bb51c2fd0ee.put("minecraft:coal_block", 173);
      arg0_m058b6bb51c2fd0ee.put("minecraft:packed_ice", 174);
      arg0_m058b6bb51c2fd0ee.put("minecraft:double_plant", 175);
      arg0_m058b6bb51c2fd0ee.put("minecraft:standing_banner", 176);
      arg0_m058b6bb51c2fd0ee.put("minecraft:wall_banner", 177);
      arg0_m058b6bb51c2fd0ee.put("minecraft:daylight_detector_inverted", 178);
      arg0_m058b6bb51c2fd0ee.put("minecraft:red_sandstone", 179);
      arg0_m058b6bb51c2fd0ee.put("minecraft:red_sandstone_stairs", 180);
      arg0_m058b6bb51c2fd0ee.put("minecraft:double_stone_slab2", 181);
      arg0_m058b6bb51c2fd0ee.put("minecraft:stone_slab2", 182);
      arg0_m058b6bb51c2fd0ee.put("minecraft:spruce_fence_gate", 183);
      arg0_m058b6bb51c2fd0ee.put("minecraft:birch_fence_gate", 184);
      arg0_m058b6bb51c2fd0ee.put("minecraft:jungle_fence_gate", 185);
      arg0_m058b6bb51c2fd0ee.put("minecraft:dark_oak_fence_gate", 186);
      arg0_m058b6bb51c2fd0ee.put("minecraft:acacia_fence_gate", 187);
      arg0_m058b6bb51c2fd0ee.put("minecraft:spruce_fence", 188);
      arg0_m058b6bb51c2fd0ee.put("minecraft:birch_fence", 189);
      arg0_m058b6bb51c2fd0ee.put("minecraft:jungle_fence", 190);
      arg0_m058b6bb51c2fd0ee.put("minecraft:dark_oak_fence", 191);
      arg0_m058b6bb51c2fd0ee.put("minecraft:acacia_fence", 192);
      arg0_m058b6bb51c2fd0ee.put("minecraft:spruce_door", 193);
      arg0_m058b6bb51c2fd0ee.put("minecraft:birch_door", 194);
      arg0_m058b6bb51c2fd0ee.put("minecraft:jungle_door", 195);
      arg0_m058b6bb51c2fd0ee.put("minecraft:acacia_door", 196);
      arg0_m058b6bb51c2fd0ee.put("minecraft:dark_oak_door", 197);
      arg0_m058b6bb51c2fd0ee.put("minecraft:end_rod", 198);
      arg0_m058b6bb51c2fd0ee.put("minecraft:chorus_plant", 199);
      arg0_m058b6bb51c2fd0ee.put("minecraft:chorus_flower", 200);
      arg0_m058b6bb51c2fd0ee.put("minecraft:purpur_block", 201);
      arg0_m058b6bb51c2fd0ee.put("minecraft:purpur_pillar", 202);
      arg0_m058b6bb51c2fd0ee.put("minecraft:purpur_stairs", 203);
      arg0_m058b6bb51c2fd0ee.put("minecraft:purpur_double_slab", 204);
      arg0_m058b6bb51c2fd0ee.put("minecraft:purpur_slab", 205);
      arg0_m058b6bb51c2fd0ee.put("minecraft:end_bricks", 206);
      arg0_m058b6bb51c2fd0ee.put("minecraft:beetroots", 207);
      arg0_m058b6bb51c2fd0ee.put("minecraft:grass_path", 208);
      arg0_m058b6bb51c2fd0ee.put("minecraft:end_gateway", 209);
      arg0_m058b6bb51c2fd0ee.put("minecraft:repeating_command_block", 210);
      arg0_m058b6bb51c2fd0ee.put("minecraft:chain_command_block", 211);
      arg0_m058b6bb51c2fd0ee.put("minecraft:frosted_ice", 212);
      arg0_m058b6bb51c2fd0ee.put("minecraft:magma", 213);
      arg0_m058b6bb51c2fd0ee.put("minecraft:nether_wart_block", 214);
      arg0_m058b6bb51c2fd0ee.put("minecraft:red_nether_brick", 215);
      arg0_m058b6bb51c2fd0ee.put("minecraft:bone_block", 216);
      arg0_m058b6bb51c2fd0ee.put("minecraft:structure_void", 217);
      arg0_m058b6bb51c2fd0ee.put("minecraft:observer", 218);
      arg0_m058b6bb51c2fd0ee.put("minecraft:white_shulker_box", 219);
      arg0_m058b6bb51c2fd0ee.put("minecraft:orange_shulker_box", 220);
      arg0_m058b6bb51c2fd0ee.put("minecraft:magenta_shulker_box", 221);
      arg0_m058b6bb51c2fd0ee.put("minecraft:light_blue_shulker_box", 222);
      arg0_m058b6bb51c2fd0ee.put("minecraft:yellow_shulker_box", 223);
      arg0_m058b6bb51c2fd0ee.put("minecraft:lime_shulker_box", 224);
      arg0_m058b6bb51c2fd0ee.put("minecraft:pink_shulker_box", 225);
      arg0_m058b6bb51c2fd0ee.put("minecraft:gray_shulker_box", 226);
      arg0_m058b6bb51c2fd0ee.put("minecraft:silver_shulker_box", 227);
      arg0_m058b6bb51c2fd0ee.put("minecraft:cyan_shulker_box", 228);
      arg0_m058b6bb51c2fd0ee.put("minecraft:purple_shulker_box", 229);
      arg0_m058b6bb51c2fd0ee.put("minecraft:blue_shulker_box", 230);
      arg0_m058b6bb51c2fd0ee.put("minecraft:brown_shulker_box", 231);
      arg0_m058b6bb51c2fd0ee.put("minecraft:green_shulker_box", 232);
      arg0_m058b6bb51c2fd0ee.put("minecraft:red_shulker_box", 233);
      arg0_m058b6bb51c2fd0ee.put("minecraft:black_shulker_box", 234);
      arg0_m058b6bb51c2fd0ee.put("minecraft:white_glazed_terracotta", 235);
      arg0_m058b6bb51c2fd0ee.put("minecraft:orange_glazed_terracotta", 236);
      arg0_m058b6bb51c2fd0ee.put("minecraft:magenta_glazed_terracotta", 237);
      arg0_m058b6bb51c2fd0ee.put("minecraft:light_blue_glazed_terracotta", 238);
      arg0_m058b6bb51c2fd0ee.put("minecraft:yellow_glazed_terracotta", 239);
      arg0_m058b6bb51c2fd0ee.put("minecraft:lime_glazed_terracotta", 240);
      arg0_m058b6bb51c2fd0ee.put("minecraft:pink_glazed_terracotta", 241);
      arg0_m058b6bb51c2fd0ee.put("minecraft:gray_glazed_terracotta", 242);
      arg0_m058b6bb51c2fd0ee.put("minecraft:silver_glazed_terracotta", 243);
      arg0_m058b6bb51c2fd0ee.put("minecraft:cyan_glazed_terracotta", 244);
      arg0_m058b6bb51c2fd0ee.put("minecraft:purple_glazed_terracotta", 245);
      arg0_m058b6bb51c2fd0ee.put("minecraft:blue_glazed_terracotta", 246);
      arg0_m058b6bb51c2fd0ee.put("minecraft:brown_glazed_terracotta", 247);
      arg0_m058b6bb51c2fd0ee.put("minecraft:green_glazed_terracotta", 248);
      arg0_m058b6bb51c2fd0ee.put("minecraft:red_glazed_terracotta", 249);
      arg0_m058b6bb51c2fd0ee.put("minecraft:black_glazed_terracotta", 250);
      arg0_m058b6bb51c2fd0ee.put("minecraft:concrete", 251);
      arg0_m058b6bb51c2fd0ee.put("minecraft:concrete_powder", 252);
      arg0_m058b6bb51c2fd0ee.put("minecraft:structure_block", 255);
   });

   @Override
   public TypeRewriteRule makeRule() {
      Schema local1_1_m6115454705184555 = this.getInputSchema();
      Schema local2_2_m6115454705184555 = this.getOutputSchema();
      Function<Typed<?>, Typed<?>> local3_3_m6115454705184555 = arg0_mbf62887567765ed1 -> this.updateBlockToBlockState(
         arg0_mbf62887567765ed1, "DisplayTile", "DisplayData", "DisplayState"
      );
      Function<Typed<?>, Typed<?>> local4_4_m6115454705184555 = arg0_ma999c6b6468bb61a -> this.updateBlockToBlockState(
         arg0_ma999c6b6468bb61a, "inTile", "inData", "inBlockState"
      );
      Type<Pair<Either<Pair<String, Either<Integer, String>>, Unit>, Dynamic<?>>> local5_5_m6115454705184555 = DSL.and(
         DSL.optional(DSL.field("inTile", DSL.named(References.BLOCK_NAME.typeName(), DSL.or(DSL.intType(), NamespacedSchema.namespacedString())))),
         DSL.remainderType()
      );
      Function<Typed<?>, Typed<?>> local6_6_m6115454705184555 = arg1_m7e4626ed7fc6ccab -> arg1_m7e4626ed7fc6ccab.update(
         local5_5_m6115454705184555.finder(), DSL.remainderType(), Pair::getSecond
      );
      return this.fixTypeEverywhereTyped(
         "EntityBlockStateFix",
         local1_1_m6115454705184555.getType(References.ENTITY),
         local2_2_m6115454705184555.getType(References.ENTITY),
         arg3_m5fa4de008b8a08df -> {
            arg3_m5fa4de008b8a08df = this.updateEntity(arg3_m5fa4de008b8a08df, "minecraft:falling_block", this::updateFallingBlock);
            arg3_m5fa4de008b8a08df = this.updateEntity(
               arg3_m5fa4de008b8a08df,
               "minecraft:enderman",
               arg0_m3ced4356175cf05d -> this.updateBlockToBlockState(arg0_m3ced4356175cf05d, "carried", "carriedData", "carriedBlockState")
            );
            arg3_m5fa4de008b8a08df = this.updateEntity(arg3_m5fa4de008b8a08df, "minecraft:arrow", local4_4_m6115454705184555);
            arg3_m5fa4de008b8a08df = this.updateEntity(arg3_m5fa4de008b8a08df, "minecraft:spectral_arrow", local4_4_m6115454705184555);
            arg3_m5fa4de008b8a08df = this.updateEntity(arg3_m5fa4de008b8a08df, "minecraft:egg", local6_6_m6115454705184555);
            arg3_m5fa4de008b8a08df = this.updateEntity(arg3_m5fa4de008b8a08df, "minecraft:ender_pearl", local6_6_m6115454705184555);
            arg3_m5fa4de008b8a08df = this.updateEntity(arg3_m5fa4de008b8a08df, "minecraft:fireball", local6_6_m6115454705184555);
            arg3_m5fa4de008b8a08df = this.updateEntity(arg3_m5fa4de008b8a08df, "minecraft:potion", local6_6_m6115454705184555);
            arg3_m5fa4de008b8a08df = this.updateEntity(arg3_m5fa4de008b8a08df, "minecraft:small_fireball", local6_6_m6115454705184555);
            arg3_m5fa4de008b8a08df = this.updateEntity(arg3_m5fa4de008b8a08df, "minecraft:snowball", local6_6_m6115454705184555);
            arg3_m5fa4de008b8a08df = this.updateEntity(arg3_m5fa4de008b8a08df, "minecraft:wither_skull", local6_6_m6115454705184555);
            arg3_m5fa4de008b8a08df = this.updateEntity(arg3_m5fa4de008b8a08df, "minecraft:xp_bottle", local6_6_m6115454705184555);
            arg3_m5fa4de008b8a08df = this.updateEntity(arg3_m5fa4de008b8a08df, "minecraft:commandblock_minecart", local3_3_m6115454705184555);
            arg3_m5fa4de008b8a08df = this.updateEntity(arg3_m5fa4de008b8a08df, "minecraft:minecart", local3_3_m6115454705184555);
            arg3_m5fa4de008b8a08df = this.updateEntity(arg3_m5fa4de008b8a08df, "minecraft:chest_minecart", local3_3_m6115454705184555);
            arg3_m5fa4de008b8a08df = this.updateEntity(arg3_m5fa4de008b8a08df, "minecraft:furnace_minecart", local3_3_m6115454705184555);
            arg3_m5fa4de008b8a08df = this.updateEntity(arg3_m5fa4de008b8a08df, "minecraft:tnt_minecart", local3_3_m6115454705184555);
            arg3_m5fa4de008b8a08df = this.updateEntity(arg3_m5fa4de008b8a08df, "minecraft:hopper_minecart", local3_3_m6115454705184555);
            return this.updateEntity(arg3_m5fa4de008b8a08df, "minecraft:spawner_minecart", local3_3_m6115454705184555);
         }
      );
   }

   private Typed<?> updateEntity(Typed<?> arg0_m32c4e0cc80ba4b19, String arg1_m32c4e0cc80ba4b19, Function<Typed<?>, Typed<?>> arg2_m32c4e0cc80ba4b19) {
      Type<?> local4_1_m32c4e0cc80ba4b19 = this.getInputSchema().getChoiceType(References.ENTITY, arg1_m32c4e0cc80ba4b19);
      Type<?> local5_2_m32c4e0cc80ba4b19 = this.getOutputSchema().getChoiceType(References.ENTITY, arg1_m32c4e0cc80ba4b19);
      return arg0_m32c4e0cc80ba4b19.updateTyped(
         DSL.namedChoice(arg1_m32c4e0cc80ba4b19, local4_1_m32c4e0cc80ba4b19), local5_2_m32c4e0cc80ba4b19, arg2_m32c4e0cc80ba4b19
      );
   }

   public EntityBlockStateFix(Schema arg0_me528e68554471f7d, boolean arg1_me528e68554471f7d) {
      super(arg0_me528e68554471f7d, arg1_me528e68554471f7d);
   }

   private Typed<?> updateFallingBlock(Typed<?> arg0_m84d00c4b9fbc13a2) {
      Type<Either<Pair<String, Either<Integer, String>>, Unit>> local2_1_m84d00c4b9fbc13a2 = DSL.optional(
         DSL.field("Block", DSL.named(References.BLOCK_NAME.typeName(), DSL.or(DSL.intType(), NamespacedSchema.namespacedString())))
      );
      Type<Either<Pair<String, Dynamic<?>>, Unit>> local3_2_m84d00c4b9fbc13a2 = DSL.optional(
         DSL.field("BlockState", DSL.named(References.BLOCK_STATE.typeName(), DSL.remainderType()))
      );
      Dynamic<?> local4_3_m84d00c4b9fbc13a2 = arg0_m84d00c4b9fbc13a2.get(DSL.remainderFinder());
      return arg0_m84d00c4b9fbc13a2.update(
            local2_1_m84d00c4b9fbc13a2.finder(),
            local3_2_m84d00c4b9fbc13a2,
            arg1_m8d2743b6176f8564 -> {
               int local2_1_m8d2743b6176f8564 = arg1_m8d2743b6176f8564.map(
                  arg0_m35640cd07c7d37c0 -> arg0_m35640cd07c7d37c0.getSecond()
                     .map(arg0_m804abd04bcd468de -> (Integer)arg0_m804abd04bcd468de, EntityBlockStateFix::getBlockId),
                  arg1_m87f334a5c3f257fb -> {
                     Optional<Number> local2_1_m87f334a5c3f257fb = local4_3_m84d00c4b9fbc13a2.get("TileID").asNumber().result();
                     return local2_1_m87f334a5c3f257fb.map(Number::intValue).orElseGet(() -> local4_3_m84d00c4b9fbc13a2.get("Tile").asByte((byte)0) & 0xFF);
                  }
               );
               int local3_2_m8d2743b6176f8564 = local4_3_m84d00c4b9fbc13a2.get("Data").asInt(0) & 15;
               return Either.left(
                  Pair.of(References.BLOCK_STATE.typeName(), BlockStateData.getTag(local2_1_m8d2743b6176f8564 << 4 | local3_2_m8d2743b6176f8564))
               );
            }
         )
         .set(DSL.remainderFinder(), local4_3_m84d00c4b9fbc13a2.remove("Data").remove("TileID").remove("Tile"));
   }

   private Typed<?> updateBlockToBlockState(
      Typed<?> arg0_m7fa20e66a4c6bd54, String arg1_m7fa20e66a4c6bd54, String arg2_m7fa20e66a4c6bd54, String arg3_m7fa20e66a4c6bd54
   ) {
      Type<Pair<String, Either<Integer, String>>> local5_1_m7fa20e66a4c6bd54 = DSL.field(
         arg1_m7fa20e66a4c6bd54, DSL.named(References.BLOCK_NAME.typeName(), DSL.or(DSL.intType(), NamespacedSchema.namespacedString()))
      );
      Type<Pair<String, Dynamic<?>>> local6_2_m7fa20e66a4c6bd54 = DSL.field(
         arg3_m7fa20e66a4c6bd54, DSL.named(References.BLOCK_STATE.typeName(), DSL.remainderType())
      );
      Dynamic<?> local7_3_m7fa20e66a4c6bd54 = arg0_m7fa20e66a4c6bd54.getOrCreate(DSL.remainderFinder());
      return arg0_m7fa20e66a4c6bd54.update(
            local5_1_m7fa20e66a4c6bd54.finder(),
            local6_2_m7fa20e66a4c6bd54,
            arg2_mb0816494acefb86c -> {
               int local3_1_mb0816494acefb86c = arg2_mb0816494acefb86c.getSecond()
                  .map(arg0_m4b14615ab99040c0 -> (Integer)arg0_m4b14615ab99040c0, EntityBlockStateFix::getBlockId);
               int local4_2_mb0816494acefb86c = local7_3_m7fa20e66a4c6bd54.get(arg2_m7fa20e66a4c6bd54).asInt(0) & 15;
               return Pair.of(References.BLOCK_STATE.typeName(), BlockStateData.getTag(local3_1_mb0816494acefb86c << 4 | local4_2_mb0816494acefb86c));
            }
         )
         .set(DSL.remainderFinder(), local7_3_m7fa20e66a4c6bd54.remove(arg2_m7fa20e66a4c6bd54));
   }

   public static int getBlockId(String arg0_m8b0bc96bcbaeb952) {
      Integer local1_1_m8b0bc96bcbaeb952 = MAP.get(arg0_m8b0bc96bcbaeb952);
      return local1_1_m8b0bc96bcbaeb952 == null ? 0 : local1_1_m8b0bc96bcbaeb952;
   }
}
