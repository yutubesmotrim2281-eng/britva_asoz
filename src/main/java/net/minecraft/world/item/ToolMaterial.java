package net.minecraft.world.item;

import java.util.List;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

public record ToolMaterial(
   TagKey<Block> incorrectBlocksForDrops, int durability, float speed, float attackDamageBonus, int enchantmentValue, TagKey<Item> repairItems
) {
   public static final ToolMaterial WOOD = new ToolMaterial(BlockTags.INCORRECT_FOR_WOODEN_TOOL, 59, 2.0F, 0.0F, 15, ItemTags.WOODEN_TOOL_MATERIALS);
   public static final ToolMaterial STONE = new ToolMaterial(BlockTags.INCORRECT_FOR_STONE_TOOL, 131, 4.0F, 1.0F, 5, ItemTags.STONE_TOOL_MATERIALS);
   public static final ToolMaterial IRON = new ToolMaterial(BlockTags.INCORRECT_FOR_IRON_TOOL, 250, 6.0F, 2.0F, 14, ItemTags.IRON_TOOL_MATERIALS);
   public static final ToolMaterial DIAMOND = new ToolMaterial(BlockTags.INCORRECT_FOR_DIAMOND_TOOL, 1561, 8.0F, 3.0F, 10, ItemTags.DIAMOND_TOOL_MATERIALS);
   public static final ToolMaterial GOLD = new ToolMaterial(BlockTags.INCORRECT_FOR_GOLD_TOOL, 32, 12.0F, 0.0F, 22, ItemTags.GOLD_TOOL_MATERIALS);
   public static final ToolMaterial NETHERITE = new ToolMaterial(
      BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 2031, 9.0F, 4.0F, 15, ItemTags.NETHERITE_TOOL_MATERIALS
   );

   private Item.Properties applyCommonProperties(Item.Properties arg0_ma395a2e3a225c788) {
      return arg0_ma395a2e3a225c788.durability(this.durability).repairable(this.repairItems).enchantable(this.enchantmentValue);
   }

   public Item.Properties applyToolProperties(
      Item.Properties arg0_m392d6fd4dd75b6d8, TagKey<Block> arg1_m392d6fd4dd75b6d8, float arg2_m392d6fd4dd75b6d8, float arg3_m392d6fd4dd75b6d8
   ) {
      HolderGetter<Block> local5_1_m392d6fd4dd75b6d8 = BuiltInRegistries.acquireBootstrapRegistrationLookup(BuiltInRegistries.BLOCK);
      return this.applyCommonProperties(arg0_m392d6fd4dd75b6d8)
         .component(
            DataComponents.TOOL,
            new Tool(
               List.of(
                  Tool.Rule.deniesDrops(local5_1_m392d6fd4dd75b6d8.getOrThrow(this.incorrectBlocksForDrops)),
                  Tool.Rule.minesAndDrops(local5_1_m392d6fd4dd75b6d8.getOrThrow(arg1_m392d6fd4dd75b6d8), this.speed)
               ),
               1.0F,
               1
            )
         )
         .attributes(this.createToolAttributes(arg2_m392d6fd4dd75b6d8, arg3_m392d6fd4dd75b6d8));
   }

   private ItemAttributeModifiers createToolAttributes(float arg0_m2f6b840f9e667091, float arg1_m2f6b840f9e667091) {
      return ItemAttributeModifiers.builder()
         .add(
            Attributes.ATTACK_DAMAGE,
            new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID, arg0_m2f6b840f9e667091 + this.attackDamageBonus, AttributeModifier.Operation.ADD_VALUE),
            EquipmentSlotGroup.MAINHAND
         )
         .add(
            Attributes.ATTACK_SPEED,
            new AttributeModifier(Item.BASE_ATTACK_SPEED_ID, arg1_m2f6b840f9e667091, AttributeModifier.Operation.ADD_VALUE),
            EquipmentSlotGroup.MAINHAND
         )
         .build();
   }

   public Item.Properties applySwordProperties(Item.Properties arg0_m20b604c1f475f2a5, float arg1_m20b604c1f475f2a5, float arg2_m20b604c1f475f2a5) {
      HolderGetter<Block> local4_1_m20b604c1f475f2a5 = BuiltInRegistries.acquireBootstrapRegistrationLookup(BuiltInRegistries.BLOCK);
      return this.applyCommonProperties(arg0_m20b604c1f475f2a5)
         .component(
            DataComponents.TOOL,
            new Tool(
               List.of(
                  Tool.Rule.minesAndDrops(HolderSet.direct(Blocks.COBWEB.builtInRegistryHolder()), 15.0F),
                  Tool.Rule.overrideSpeed(local4_1_m20b604c1f475f2a5.getOrThrow(BlockTags.SWORD_EFFICIENT), 1.5F)
               ),
               1.0F,
               2
            )
         )
         .attributes(this.createSwordAttributes(arg1_m20b604c1f475f2a5, arg2_m20b604c1f475f2a5));
   }

   private ItemAttributeModifiers createSwordAttributes(float arg0_m0398e90f691931e2, float arg1_m0398e90f691931e2) {
      return ItemAttributeModifiers.builder()
         .add(
            Attributes.ATTACK_DAMAGE,
            new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID, arg0_m0398e90f691931e2 + this.attackDamageBonus, AttributeModifier.Operation.ADD_VALUE),
            EquipmentSlotGroup.MAINHAND
         )
         .add(
            Attributes.ATTACK_SPEED,
            new AttributeModifier(Item.BASE_ATTACK_SPEED_ID, arg1_m0398e90f691931e2, AttributeModifier.Operation.ADD_VALUE),
            EquipmentSlotGroup.MAINHAND
         )
         .build();
   }
}
