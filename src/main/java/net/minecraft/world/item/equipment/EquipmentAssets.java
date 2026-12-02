package net.minecraft.world.item.equipment;

import java.util.Map;
import net.minecraft.Util;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.equipment.EquipmentAsset;

public interface EquipmentAssets {
   ResourceKey<? extends Registry<net.minecraft.world.item.equipment.EquipmentAsset>> ROOT_ID = ResourceKey.createRegistryKey(ResourceLocation.withDefaultNamespace("equipment_asset"));
   ResourceKey<net.minecraft.world.item.equipment.EquipmentAsset> LEATHER = createId("leather");
   ResourceKey<net.minecraft.world.item.equipment.EquipmentAsset> CHAINMAIL = createId("chainmail");
   ResourceKey<net.minecraft.world.item.equipment.EquipmentAsset> IRON = createId("iron");
   ResourceKey<net.minecraft.world.item.equipment.EquipmentAsset> GOLD = createId("gold");
   ResourceKey<net.minecraft.world.item.equipment.EquipmentAsset> DIAMOND = createId("diamond");
   ResourceKey<net.minecraft.world.item.equipment.EquipmentAsset> TURTLE_SCUTE = createId("turtle_scute");
   ResourceKey<net.minecraft.world.item.equipment.EquipmentAsset> NETHERITE = createId("netherite");
   ResourceKey<net.minecraft.world.item.equipment.EquipmentAsset> ARMADILLO_SCUTE = createId("armadillo_scute");
   ResourceKey<net.minecraft.world.item.equipment.EquipmentAsset> ELYTRA = createId("elytra");
   Map<DyeColor, ResourceKey<net.minecraft.world.item.equipment.EquipmentAsset>> CARPETS = Util.makeEnumMap(DyeColor.class, var0 -> createId(var0.getSerializedName() + "_carpet"));
   ResourceKey<net.minecraft.world.item.equipment.EquipmentAsset> TRADER_LLAMA = createId("trader_llama");

   static ResourceKey<net.minecraft.world.item.equipment.EquipmentAsset> createId(String var0) {
      return ResourceKey.create(ROOT_ID, ResourceLocation.withDefaultNamespace(var0));
   }
}
