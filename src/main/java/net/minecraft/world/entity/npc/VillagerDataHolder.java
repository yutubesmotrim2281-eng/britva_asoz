package net.minecraft.world.entity.npc;

import net.minecraft.world.entity.VariantHolder;

public interface VillagerDataHolder extends VariantHolder<VillagerType> {
   default void setVariant(VillagerType var1) {
      this.setVillagerData(this.getVillagerData().setType(var1));
   }

   void setVillagerData(VillagerData var1);

   default VillagerType getVariant() {
      return this.getVillagerData().getType();
   }

   VillagerData getVillagerData();
}
