package net.minecraft.world.item.equipment;

import java.util.Map;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.equipment.EquipmentAsset;

public record ArmorMaterial(
   int durability,
   Map<ArmorType, Integer> defense,
   int enchantmentValue,
   Holder<SoundEvent> equipSound,
   float toughness,
   float knockbackResistance,
   TagKey<Item> repairIngredient,
   ResourceKey<net.minecraft.world.item.equipment.EquipmentAsset> assetId
) {
   private ItemAttributeModifiers createAttributes(ArmorType arg0_mb7f46ab6b4fb47af) {
      int local2_1_mb7f46ab6b4fb47af = this.defense.getOrDefault(arg0_mb7f46ab6b4fb47af, 0);
      ItemAttributeModifiers.Builder local3_2_mb7f46ab6b4fb47af = ItemAttributeModifiers.builder();
      EquipmentSlotGroup local4_3_mb7f46ab6b4fb47af = EquipmentSlotGroup.bySlot(arg0_mb7f46ab6b4fb47af.getSlot());
      ResourceLocation local5_4_mb7f46ab6b4fb47af = ResourceLocation.withDefaultNamespace("armor." + arg0_mb7f46ab6b4fb47af.getName());
      local3_2_mb7f46ab6b4fb47af.add(
         Attributes.ARMOR,
         new AttributeModifier(local5_4_mb7f46ab6b4fb47af, local2_1_mb7f46ab6b4fb47af, AttributeModifier.Operation.ADD_VALUE),
         local4_3_mb7f46ab6b4fb47af
      );
      local3_2_mb7f46ab6b4fb47af.add(
         Attributes.ARMOR_TOUGHNESS,
         new AttributeModifier(local5_4_mb7f46ab6b4fb47af, this.toughness, AttributeModifier.Operation.ADD_VALUE),
         local4_3_mb7f46ab6b4fb47af
      );
      if (this.knockbackResistance > 0.0F) {
         local3_2_mb7f46ab6b4fb47af.add(
            Attributes.KNOCKBACK_RESISTANCE,
            new AttributeModifier(local5_4_mb7f46ab6b4fb47af, this.knockbackResistance, AttributeModifier.Operation.ADD_VALUE),
            local4_3_mb7f46ab6b4fb47af
         );
      }

      return local3_2_mb7f46ab6b4fb47af.build();
   }

   public Item.Properties animalProperties(Item.Properties arg0_m288d5d1d397430c2, HolderSet<EntityType<?>> arg1_m288d5d1d397430c2) {
      return arg0_m288d5d1d397430c2.durability(ArmorType.BODY.getDurability(this.durability))
         .attributes(this.createAttributes(ArmorType.BODY))
         .repairable(this.repairIngredient)
         .component(
            DataComponents.EQUIPPABLE,
            Equippable.builder(EquipmentSlot.BODY).setEquipSound(this.equipSound).setAsset(this.assetId).setAllowedEntities(arg1_m288d5d1d397430c2).build()
         );
   }

   public Item.Properties humanoidProperties(Item.Properties arg0_m27b61ec79643c960, ArmorType arg1_m27b61ec79643c960) {
      return arg0_m27b61ec79643c960.durability(arg1_m27b61ec79643c960.getDurability(this.durability))
         .attributes(this.createAttributes(arg1_m27b61ec79643c960))
         .enchantable(this.enchantmentValue)
         .component(
            DataComponents.EQUIPPABLE, Equippable.builder(arg1_m27b61ec79643c960.getSlot()).setEquipSound(this.equipSound).setAsset(this.assetId).build()
         )
         .repairable(this.repairIngredient);
   }

   public Item.Properties animalProperties(
      Item.Properties arg0_m9a6c7a77359b85df,
      Holder<SoundEvent> arg1_m9a6c7a77359b85df,
      boolean arg2_m9a6c7a77359b85df,
      HolderSet<EntityType<?>> arg3_m9a6c7a77359b85df
   ) {
      if (arg2_m9a6c7a77359b85df) {
         arg0_m9a6c7a77359b85df = arg0_m9a6c7a77359b85df.durability(ArmorType.BODY.getDurability(this.durability)).repairable(this.repairIngredient);
      }

      return arg0_m9a6c7a77359b85df.attributes(this.createAttributes(ArmorType.BODY))
         .component(
            DataComponents.EQUIPPABLE,
            Equippable.builder(EquipmentSlot.BODY)
               .setEquipSound(arg1_m9a6c7a77359b85df)
               .setAsset(this.assetId)
               .setAllowedEntities(arg3_m9a6c7a77359b85df)
               .setDamageOnHurt(arg2_m9a6c7a77359b85df)
               .build()
         );
   }
}
