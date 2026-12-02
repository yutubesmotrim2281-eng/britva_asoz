package net.minecraft.world.item;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.equipment.ArmorMaterial;

public class AnimalArmorItem extends Item {
   private final AnimalArmorItem.BodyType bodyType;

   @Override
   public SoundEvent getBreakingSound() {
      return this.bodyType.breakingSound;
   }

   public AnimalArmorItem(
      ArmorMaterial arg0_m0efd676c503a9d6e,
      AnimalArmorItem.BodyType arg1_m0efd676c503a9d6e,
      Holder<SoundEvent> arg2_m0efd676c503a9d6e,
      boolean arg3_m0efd676c503a9d6e,
      Item.Properties arg4_m0efd676c503a9d6e
   ) {
      super(
         arg0_m0efd676c503a9d6e.animalProperties(arg4_m0efd676c503a9d6e, arg2_m0efd676c503a9d6e, arg3_m0efd676c503a9d6e, arg1_m0efd676c503a9d6e.allowedEntities)
      );
      this.bodyType = arg1_m0efd676c503a9d6e;
   }

   public AnimalArmorItem(ArmorMaterial arg0_mbd0e1496f1a70703, AnimalArmorItem.BodyType arg1_mbd0e1496f1a70703, Item.Properties arg2_mbd0e1496f1a70703) {
      super(arg0_mbd0e1496f1a70703.animalProperties(arg2_mbd0e1496f1a70703, arg1_mbd0e1496f1a70703.allowedEntities));
      this.bodyType = arg1_mbd0e1496f1a70703;
   }

   public enum BodyType {
      EQUESTRIAN(SoundEvents.ITEM_BREAK, EntityType.HORSE),
      CANINE(SoundEvents.WOLF_ARMOR_BREAK, EntityType.WOLF);

      final SoundEvent breakingSound;
      final HolderSet<EntityType<?>> allowedEntities;

      BodyType(SoundEvent var3, EntityType<?>... var4) {
         this.breakingSound = var3;
         this.allowedEntities = HolderSet.direct(EntityType::builtInRegistryHolder, var4);
      }
   }
}
