package net.minecraft.util.datafix.fixes;

import com.google.common.collect.Maps;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.types.templates.TaggedChoice.TaggedChoiceType;
import java.util.Map;

public class BlockEntityIdFix extends DataFix {
   private static final Map<String, String> ID_MAP = DataFixUtils.make(Maps.newHashMap(), arg0_m1e44186a2a8866d5 -> {
      arg0_m1e44186a2a8866d5.put("Airportal", "minecraft:end_portal");
      arg0_m1e44186a2a8866d5.put("Banner", "minecraft:banner");
      arg0_m1e44186a2a8866d5.put("Beacon", "minecraft:beacon");
      arg0_m1e44186a2a8866d5.put("Cauldron", "minecraft:brewing_stand");
      arg0_m1e44186a2a8866d5.put("Chest", "minecraft:chest");
      arg0_m1e44186a2a8866d5.put("Comparator", "minecraft:comparator");
      arg0_m1e44186a2a8866d5.put("Control", "minecraft:command_block");
      arg0_m1e44186a2a8866d5.put("DLDetector", "minecraft:daylight_detector");
      arg0_m1e44186a2a8866d5.put("Dropper", "minecraft:dropper");
      arg0_m1e44186a2a8866d5.put("EnchantTable", "minecraft:enchanting_table");
      arg0_m1e44186a2a8866d5.put("EndGateway", "minecraft:end_gateway");
      arg0_m1e44186a2a8866d5.put("EnderChest", "minecraft:ender_chest");
      arg0_m1e44186a2a8866d5.put("FlowerPot", "minecraft:flower_pot");
      arg0_m1e44186a2a8866d5.put("Furnace", "minecraft:furnace");
      arg0_m1e44186a2a8866d5.put("Hopper", "minecraft:hopper");
      arg0_m1e44186a2a8866d5.put("MobSpawner", "minecraft:mob_spawner");
      arg0_m1e44186a2a8866d5.put("Music", "minecraft:noteblock");
      arg0_m1e44186a2a8866d5.put("Piston", "minecraft:piston");
      arg0_m1e44186a2a8866d5.put("RecordPlayer", "minecraft:jukebox");
      arg0_m1e44186a2a8866d5.put("Sign", "minecraft:sign");
      arg0_m1e44186a2a8866d5.put("Skull", "minecraft:skull");
      arg0_m1e44186a2a8866d5.put("Structure", "minecraft:structure_block");
      arg0_m1e44186a2a8866d5.put("Trap", "minecraft:dispenser");
   });

   @Override
   public TypeRewriteRule makeRule() {
      Type<?> local1_1_mb64d766f8d93f7bf = this.getInputSchema().getType(References.ITEM_STACK);
      Type<?> local2_2_mb64d766f8d93f7bf = this.getOutputSchema().getType(References.ITEM_STACK);
      TaggedChoiceType<String> local3_3_mb64d766f8d93f7bf = (TaggedChoiceType<String>)this.getInputSchema().findChoiceType(References.BLOCK_ENTITY);
      TaggedChoiceType<String> local4_4_mb64d766f8d93f7bf = (TaggedChoiceType<String>)this.getOutputSchema().findChoiceType(References.BLOCK_ENTITY);
      return TypeRewriteRule.seq(
         this.convertUnchecked("item stack block entity name hook converter", local1_1_mb64d766f8d93f7bf, local2_2_mb64d766f8d93f7bf),
         this.fixTypeEverywhere(
            "BlockEntityIdFix",
            local3_3_mb64d766f8d93f7bf,
            local4_4_mb64d766f8d93f7bf,
            arg0_m50a92bf5f006eb31 -> arg0_m83e1e2e504b465a5 -> arg0_m83e1e2e504b465a5.mapFirst(
               arg0_mbfefcb5ac69f1e4d -> ID_MAP.getOrDefault(arg0_mbfefcb5ac69f1e4d, arg0_mbfefcb5ac69f1e4d)
            )
         )
      );
   }

   public BlockEntityIdFix(Schema arg0_m480d7af9e07c9be8, boolean arg1_m480d7af9e07c9be8) {
      super(arg0_m480d7af9e07c9be8, arg1_m480d7af9e07c9be8);
   }
}
