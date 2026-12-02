package net.minecraft.world.item.equipment;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.EquipmentSlot;

public enum ArmorType implements StringRepresentable {
   HELMET(EquipmentSlot.HEAD, 11, "helmet"),
   CHESTPLATE(EquipmentSlot.CHEST, 16, "chestplate"),
   LEGGINGS(EquipmentSlot.LEGS, 15, "leggings"),
   BOOTS(EquipmentSlot.FEET, 13, "boots"),
   BODY(EquipmentSlot.BODY, 16, "body");

   public static final Codec<ArmorType> CODEC = StringRepresentable.fromValues(ArmorType::values);
   private final EquipmentSlot slot;
   private final String name;
   private final int unitDurability;

   ArmorType(EquipmentSlot arg2_m7eea0e08372d7775, int arg3_m7eea0e08372d7775, String arg4_m7eea0e08372d7775) {
      this.slot = arg2_m7eea0e08372d7775;
      this.name = arg4_m7eea0e08372d7775;
      this.unitDurability = arg3_m7eea0e08372d7775;
   }

   public int getDurability(int arg0_me476cfaade6ff577) {
      return this.unitDurability * arg0_me476cfaade6ff577;
   }

   public EquipmentSlot getSlot() {
      return this.slot;
   }

   public String getName() {
      return this.name;
   }

   @Override
   public String getSerializedName() {
      return this.name;
   }
}
