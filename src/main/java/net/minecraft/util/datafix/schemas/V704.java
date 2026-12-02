package net.minecraft.util.datafix.schemas;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.DSL.TypeReference;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.types.templates.TypeTemplate;
import com.mojang.datafixers.types.templates.Hook.HookFunction;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.DynamicOps;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;
import net.minecraft.util.datafix.fixes.References;

public class V704 extends Schema {
   protected static final Map<String, String> ITEM_TO_BLOCKENTITY = DataFixUtils.make(() -> {
      Map<String, String> local0_0_mabb66402adaa665a = Maps.newHashMap();
      local0_0_mabb66402adaa665a.put("minecraft:furnace", "minecraft:furnace");
      local0_0_mabb66402adaa665a.put("minecraft:lit_furnace", "minecraft:furnace");
      local0_0_mabb66402adaa665a.put("minecraft:chest", "minecraft:chest");
      local0_0_mabb66402adaa665a.put("minecraft:trapped_chest", "minecraft:chest");
      local0_0_mabb66402adaa665a.put("minecraft:ender_chest", "minecraft:ender_chest");
      local0_0_mabb66402adaa665a.put("minecraft:jukebox", "minecraft:jukebox");
      local0_0_mabb66402adaa665a.put("minecraft:dispenser", "minecraft:dispenser");
      local0_0_mabb66402adaa665a.put("minecraft:dropper", "minecraft:dropper");
      local0_0_mabb66402adaa665a.put("minecraft:sign", "minecraft:sign");
      local0_0_mabb66402adaa665a.put("minecraft:mob_spawner", "minecraft:mob_spawner");
      local0_0_mabb66402adaa665a.put("minecraft:spawner", "minecraft:mob_spawner");
      local0_0_mabb66402adaa665a.put("minecraft:noteblock", "minecraft:noteblock");
      local0_0_mabb66402adaa665a.put("minecraft:brewing_stand", "minecraft:brewing_stand");
      local0_0_mabb66402adaa665a.put("minecraft:enhanting_table", "minecraft:enchanting_table");
      local0_0_mabb66402adaa665a.put("minecraft:command_block", "minecraft:command_block");
      local0_0_mabb66402adaa665a.put("minecraft:beacon", "minecraft:beacon");
      local0_0_mabb66402adaa665a.put("minecraft:skull", "minecraft:skull");
      local0_0_mabb66402adaa665a.put("minecraft:daylight_detector", "minecraft:daylight_detector");
      local0_0_mabb66402adaa665a.put("minecraft:hopper", "minecraft:hopper");
      local0_0_mabb66402adaa665a.put("minecraft:banner", "minecraft:banner");
      local0_0_mabb66402adaa665a.put("minecraft:flower_pot", "minecraft:flower_pot");
      local0_0_mabb66402adaa665a.put("minecraft:repeating_command_block", "minecraft:command_block");
      local0_0_mabb66402adaa665a.put("minecraft:chain_command_block", "minecraft:command_block");
      local0_0_mabb66402adaa665a.put("minecraft:shulker_box", "minecraft:shulker_box");
      local0_0_mabb66402adaa665a.put("minecraft:white_shulker_box", "minecraft:shulker_box");
      local0_0_mabb66402adaa665a.put("minecraft:orange_shulker_box", "minecraft:shulker_box");
      local0_0_mabb66402adaa665a.put("minecraft:magenta_shulker_box", "minecraft:shulker_box");
      local0_0_mabb66402adaa665a.put("minecraft:light_blue_shulker_box", "minecraft:shulker_box");
      local0_0_mabb66402adaa665a.put("minecraft:yellow_shulker_box", "minecraft:shulker_box");
      local0_0_mabb66402adaa665a.put("minecraft:lime_shulker_box", "minecraft:shulker_box");
      local0_0_mabb66402adaa665a.put("minecraft:pink_shulker_box", "minecraft:shulker_box");
      local0_0_mabb66402adaa665a.put("minecraft:gray_shulker_box", "minecraft:shulker_box");
      local0_0_mabb66402adaa665a.put("minecraft:silver_shulker_box", "minecraft:shulker_box");
      local0_0_mabb66402adaa665a.put("minecraft:cyan_shulker_box", "minecraft:shulker_box");
      local0_0_mabb66402adaa665a.put("minecraft:purple_shulker_box", "minecraft:shulker_box");
      local0_0_mabb66402adaa665a.put("minecraft:blue_shulker_box", "minecraft:shulker_box");
      local0_0_mabb66402adaa665a.put("minecraft:brown_shulker_box", "minecraft:shulker_box");
      local0_0_mabb66402adaa665a.put("minecraft:green_shulker_box", "minecraft:shulker_box");
      local0_0_mabb66402adaa665a.put("minecraft:red_shulker_box", "minecraft:shulker_box");
      local0_0_mabb66402adaa665a.put("minecraft:black_shulker_box", "minecraft:shulker_box");
      local0_0_mabb66402adaa665a.put("minecraft:bed", "minecraft:bed");
      local0_0_mabb66402adaa665a.put("minecraft:light_gray_shulker_box", "minecraft:shulker_box");
      local0_0_mabb66402adaa665a.put("minecraft:banner", "minecraft:banner");
      local0_0_mabb66402adaa665a.put("minecraft:white_banner", "minecraft:banner");
      local0_0_mabb66402adaa665a.put("minecraft:orange_banner", "minecraft:banner");
      local0_0_mabb66402adaa665a.put("minecraft:magenta_banner", "minecraft:banner");
      local0_0_mabb66402adaa665a.put("minecraft:light_blue_banner", "minecraft:banner");
      local0_0_mabb66402adaa665a.put("minecraft:yellow_banner", "minecraft:banner");
      local0_0_mabb66402adaa665a.put("minecraft:lime_banner", "minecraft:banner");
      local0_0_mabb66402adaa665a.put("minecraft:pink_banner", "minecraft:banner");
      local0_0_mabb66402adaa665a.put("minecraft:gray_banner", "minecraft:banner");
      local0_0_mabb66402adaa665a.put("minecraft:silver_banner", "minecraft:banner");
      local0_0_mabb66402adaa665a.put("minecraft:light_gray_banner", "minecraft:banner");
      local0_0_mabb66402adaa665a.put("minecraft:cyan_banner", "minecraft:banner");
      local0_0_mabb66402adaa665a.put("minecraft:purple_banner", "minecraft:banner");
      local0_0_mabb66402adaa665a.put("minecraft:blue_banner", "minecraft:banner");
      local0_0_mabb66402adaa665a.put("minecraft:brown_banner", "minecraft:banner");
      local0_0_mabb66402adaa665a.put("minecraft:green_banner", "minecraft:banner");
      local0_0_mabb66402adaa665a.put("minecraft:red_banner", "minecraft:banner");
      local0_0_mabb66402adaa665a.put("minecraft:black_banner", "minecraft:banner");
      local0_0_mabb66402adaa665a.put("minecraft:standing_sign", "minecraft:sign");
      local0_0_mabb66402adaa665a.put("minecraft:wall_sign", "minecraft:sign");
      local0_0_mabb66402adaa665a.put("minecraft:piston_head", "minecraft:piston");
      local0_0_mabb66402adaa665a.put("minecraft:daylight_detector_inverted", "minecraft:daylight_detector");
      local0_0_mabb66402adaa665a.put("minecraft:unpowered_comparator", "minecraft:comparator");
      local0_0_mabb66402adaa665a.put("minecraft:powered_comparator", "minecraft:comparator");
      local0_0_mabb66402adaa665a.put("minecraft:wall_banner", "minecraft:banner");
      local0_0_mabb66402adaa665a.put("minecraft:standing_banner", "minecraft:banner");
      local0_0_mabb66402adaa665a.put("minecraft:structure_block", "minecraft:structure_block");
      local0_0_mabb66402adaa665a.put("minecraft:end_portal", "minecraft:end_portal");
      local0_0_mabb66402adaa665a.put("minecraft:end_gateway", "minecraft:end_gateway");
      local0_0_mabb66402adaa665a.put("minecraft:sign", "minecraft:sign");
      local0_0_mabb66402adaa665a.put("minecraft:shield", "minecraft:banner");
      local0_0_mabb66402adaa665a.put("minecraft:white_bed", "minecraft:bed");
      local0_0_mabb66402adaa665a.put("minecraft:orange_bed", "minecraft:bed");
      local0_0_mabb66402adaa665a.put("minecraft:magenta_bed", "minecraft:bed");
      local0_0_mabb66402adaa665a.put("minecraft:light_blue_bed", "minecraft:bed");
      local0_0_mabb66402adaa665a.put("minecraft:yellow_bed", "minecraft:bed");
      local0_0_mabb66402adaa665a.put("minecraft:lime_bed", "minecraft:bed");
      local0_0_mabb66402adaa665a.put("minecraft:pink_bed", "minecraft:bed");
      local0_0_mabb66402adaa665a.put("minecraft:gray_bed", "minecraft:bed");
      local0_0_mabb66402adaa665a.put("minecraft:silver_bed", "minecraft:bed");
      local0_0_mabb66402adaa665a.put("minecraft:light_gray_bed", "minecraft:bed");
      local0_0_mabb66402adaa665a.put("minecraft:cyan_bed", "minecraft:bed");
      local0_0_mabb66402adaa665a.put("minecraft:purple_bed", "minecraft:bed");
      local0_0_mabb66402adaa665a.put("minecraft:blue_bed", "minecraft:bed");
      local0_0_mabb66402adaa665a.put("minecraft:brown_bed", "minecraft:bed");
      local0_0_mabb66402adaa665a.put("minecraft:green_bed", "minecraft:bed");
      local0_0_mabb66402adaa665a.put("minecraft:red_bed", "minecraft:bed");
      local0_0_mabb66402adaa665a.put("minecraft:black_bed", "minecraft:bed");
      local0_0_mabb66402adaa665a.put("minecraft:oak_sign", "minecraft:sign");
      local0_0_mabb66402adaa665a.put("minecraft:spruce_sign", "minecraft:sign");
      local0_0_mabb66402adaa665a.put("minecraft:birch_sign", "minecraft:sign");
      local0_0_mabb66402adaa665a.put("minecraft:jungle_sign", "minecraft:sign");
      local0_0_mabb66402adaa665a.put("minecraft:acacia_sign", "minecraft:sign");
      local0_0_mabb66402adaa665a.put("minecraft:dark_oak_sign", "minecraft:sign");
      local0_0_mabb66402adaa665a.put("minecraft:crimson_sign", "minecraft:sign");
      local0_0_mabb66402adaa665a.put("minecraft:warped_sign", "minecraft:sign");
      local0_0_mabb66402adaa665a.put("minecraft:skeleton_skull", "minecraft:skull");
      local0_0_mabb66402adaa665a.put("minecraft:wither_skeleton_skull", "minecraft:skull");
      local0_0_mabb66402adaa665a.put("minecraft:zombie_head", "minecraft:skull");
      local0_0_mabb66402adaa665a.put("minecraft:player_head", "minecraft:skull");
      local0_0_mabb66402adaa665a.put("minecraft:creeper_head", "minecraft:skull");
      local0_0_mabb66402adaa665a.put("minecraft:dragon_head", "minecraft:skull");
      local0_0_mabb66402adaa665a.put("minecraft:barrel", "minecraft:barrel");
      local0_0_mabb66402adaa665a.put("minecraft:conduit", "minecraft:conduit");
      local0_0_mabb66402adaa665a.put("minecraft:smoker", "minecraft:smoker");
      local0_0_mabb66402adaa665a.put("minecraft:blast_furnace", "minecraft:blast_furnace");
      local0_0_mabb66402adaa665a.put("minecraft:lectern", "minecraft:lectern");
      local0_0_mabb66402adaa665a.put("minecraft:bell", "minecraft:bell");
      local0_0_mabb66402adaa665a.put("minecraft:jigsaw", "minecraft:jigsaw");
      local0_0_mabb66402adaa665a.put("minecraft:campfire", "minecraft:campfire");
      local0_0_mabb66402adaa665a.put("minecraft:bee_nest", "minecraft:beehive");
      local0_0_mabb66402adaa665a.put("minecraft:beehive", "minecraft:beehive");
      local0_0_mabb66402adaa665a.put("minecraft:sculk_sensor", "minecraft:sculk_sensor");
      local0_0_mabb66402adaa665a.put("minecraft:decorated_pot", "minecraft:decorated_pot");
      local0_0_mabb66402adaa665a.put("minecraft:crafter", "minecraft:crafter");
      return ImmutableMap.copyOf(local0_0_mabb66402adaa665a);
   });
   protected static final HookFunction ADD_NAMES = new HookFunction() {
      @Override
      public <T> T apply(DynamicOps<T> var1, T var2) {
         return V99.addNames(new Dynamic<>(var1, (T)var2), V704.ITEM_TO_BLOCKENTITY, V99.ITEM_TO_ENTITY);
      }
   };

   @Override
   public Type<?> getChoiceType(TypeReference arg0_me41bb8822115cea4, String arg1_me41bb8822115cea4) {
      return Objects.equals(arg0_me41bb8822115cea4.typeName(), References.BLOCK_ENTITY.typeName())
         ? super.getChoiceType(arg0_me41bb8822115cea4, NamespacedSchema.ensureNamespaced(arg1_me41bb8822115cea4))
         : super.getChoiceType(arg0_me41bb8822115cea4, arg1_me41bb8822115cea4);
   }

   @Override
   public Map<String, Supplier<TypeTemplate>> registerBlockEntities(Schema arg0_m3d1c2de9573d6604) {
      Map<String, Supplier<TypeTemplate>> local2_1_m3d1c2de9573d6604 = Maps.newHashMap();
      registerInventory(arg0_m3d1c2de9573d6604, local2_1_m3d1c2de9573d6604, "minecraft:furnace");
      registerInventory(arg0_m3d1c2de9573d6604, local2_1_m3d1c2de9573d6604, "minecraft:chest");
      arg0_m3d1c2de9573d6604.registerSimple(local2_1_m3d1c2de9573d6604, "minecraft:ender_chest");
      arg0_m3d1c2de9573d6604.register(
         local2_1_m3d1c2de9573d6604,
         "minecraft:jukebox",
         arg1_m51303414bc5571e1 -> DSL.optionalFields("RecordItem", References.ITEM_STACK.in(arg0_m3d1c2de9573d6604))
      );
      registerInventory(arg0_m3d1c2de9573d6604, local2_1_m3d1c2de9573d6604, "minecraft:dispenser");
      registerInventory(arg0_m3d1c2de9573d6604, local2_1_m3d1c2de9573d6604, "minecraft:dropper");
      arg0_m3d1c2de9573d6604.registerSimple(local2_1_m3d1c2de9573d6604, "minecraft:sign");
      arg0_m3d1c2de9573d6604.register(
         local2_1_m3d1c2de9573d6604, "minecraft:mob_spawner", arg1_mfc56c72189a01d0b -> References.UNTAGGED_SPAWNER.in(arg0_m3d1c2de9573d6604)
      );
      arg0_m3d1c2de9573d6604.registerSimple(local2_1_m3d1c2de9573d6604, "minecraft:noteblock");
      arg0_m3d1c2de9573d6604.registerSimple(local2_1_m3d1c2de9573d6604, "minecraft:piston");
      registerInventory(arg0_m3d1c2de9573d6604, local2_1_m3d1c2de9573d6604, "minecraft:brewing_stand");
      arg0_m3d1c2de9573d6604.registerSimple(local2_1_m3d1c2de9573d6604, "minecraft:enchanting_table");
      arg0_m3d1c2de9573d6604.registerSimple(local2_1_m3d1c2de9573d6604, "minecraft:end_portal");
      arg0_m3d1c2de9573d6604.registerSimple(local2_1_m3d1c2de9573d6604, "minecraft:beacon");
      arg0_m3d1c2de9573d6604.registerSimple(local2_1_m3d1c2de9573d6604, "minecraft:skull");
      arg0_m3d1c2de9573d6604.registerSimple(local2_1_m3d1c2de9573d6604, "minecraft:daylight_detector");
      registerInventory(arg0_m3d1c2de9573d6604, local2_1_m3d1c2de9573d6604, "minecraft:hopper");
      arg0_m3d1c2de9573d6604.registerSimple(local2_1_m3d1c2de9573d6604, "minecraft:comparator");
      arg0_m3d1c2de9573d6604.register(
         local2_1_m3d1c2de9573d6604,
         "minecraft:flower_pot",
         arg1_ma443f8213eeec250 -> DSL.optionalFields("Item", DSL.or(DSL.constType(DSL.intType()), References.ITEM_NAME.in(arg0_m3d1c2de9573d6604)))
      );
      arg0_m3d1c2de9573d6604.registerSimple(local2_1_m3d1c2de9573d6604, "minecraft:banner");
      arg0_m3d1c2de9573d6604.registerSimple(local2_1_m3d1c2de9573d6604, "minecraft:structure_block");
      arg0_m3d1c2de9573d6604.registerSimple(local2_1_m3d1c2de9573d6604, "minecraft:end_gateway");
      arg0_m3d1c2de9573d6604.registerSimple(local2_1_m3d1c2de9573d6604, "minecraft:command_block");
      return local2_1_m3d1c2de9573d6604;
   }

   protected static void registerInventory(
      Schema arg0_m599773bc610d39a6, Map<String, Supplier<TypeTemplate>> arg1_m599773bc610d39a6, String arg2_m599773bc610d39a6
   ) {
      arg0_m599773bc610d39a6.register(
         arg1_m599773bc610d39a6, arg2_m599773bc610d39a6, () -> DSL.optionalFields("Items", DSL.list(References.ITEM_STACK.in(arg0_m599773bc610d39a6)))
      );
   }

   public V704(int arg0_m76005e696a6e8148, Schema arg1_m76005e696a6e8148) {
      super(arg0_m76005e696a6e8148, arg1_m76005e696a6e8148);
   }

   @Override
   public void registerTypes(
      Schema arg0_mbce9916aa5664a16, Map<String, Supplier<TypeTemplate>> arg1_mbce9916aa5664a16, Map<String, Supplier<TypeTemplate>> arg2_mbce9916aa5664a16
   ) {
      super.registerTypes(arg0_mbce9916aa5664a16, arg1_mbce9916aa5664a16, arg2_mbce9916aa5664a16);
      arg0_mbce9916aa5664a16.registerType(
         true,
         References.BLOCK_ENTITY,
         () -> DSL.optionalFields(
            "components",
            References.DATA_COMPONENTS.in(arg0_mbce9916aa5664a16),
            DSL.taggedChoiceLazy("id", NamespacedSchema.namespacedString(), arg2_mbce9916aa5664a16)
         )
      );
      arg0_mbce9916aa5664a16.registerType(
         true,
         References.ITEM_STACK,
         () -> DSL.hook(
            DSL.optionalFields(
               "id",
               References.ITEM_NAME.in(arg0_mbce9916aa5664a16),
               "tag",
               DSL.optionalFields(
                  Pair.of("EntityTag", References.ENTITY_TREE.in(arg0_mbce9916aa5664a16)),
                  Pair.of("BlockEntityTag", References.BLOCK_ENTITY.in(arg0_mbce9916aa5664a16)),
                  Pair.of("CanDestroy", DSL.list(References.BLOCK_NAME.in(arg0_mbce9916aa5664a16))),
                  Pair.of("CanPlaceOn", DSL.list(References.BLOCK_NAME.in(arg0_mbce9916aa5664a16))),
                  Pair.of("Items", DSL.list(References.ITEM_STACK.in(arg0_mbce9916aa5664a16))),
                  Pair.of("ChargedProjectiles", DSL.list(References.ITEM_STACK.in(arg0_mbce9916aa5664a16)))
               )
            ),
            ADD_NAMES,
            HookFunction.IDENTITY
         )
      );
   }
}
