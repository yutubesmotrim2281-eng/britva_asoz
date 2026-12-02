package net.minecraft.world.item.equipment;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.equipment.EquipmentAsset;

public record Equippable(
   EquipmentSlot slot,
   Holder<SoundEvent> equipSound,
   Optional<ResourceKey<net.minecraft.world.item.equipment.EquipmentAsset>> assetId,
   Optional<ResourceLocation> cameraOverlay,
   Optional<HolderSet<EntityType<?>>> allowedEntities,
   boolean dispensable,
   boolean swappable,
   boolean damageOnHurt
) {
   public static final Codec<Equippable> CODEC = RecordCodecBuilder.create(
      arg0_m9820819c345da187 -> arg0_m9820819c345da187.group(
            EquipmentSlot.CODEC.fieldOf("slot").forGetter(Equippable::slot),
            SoundEvent.CODEC.optionalFieldOf("equip_sound", SoundEvents.ARMOR_EQUIP_GENERIC).forGetter(Equippable::equipSound),
            ResourceKey.codec(EquipmentAssets.ROOT_ID).optionalFieldOf("asset_id").forGetter(Equippable::assetId),
            ResourceLocation.CODEC.optionalFieldOf("camera_overlay").forGetter(Equippable::cameraOverlay),
            RegistryCodecs.homogeneousList(Registries.ENTITY_TYPE).optionalFieldOf("allowed_entities").forGetter(Equippable::allowedEntities),
            Codec.BOOL.optionalFieldOf("dispensable", true).forGetter(Equippable::dispensable),
            Codec.BOOL.optionalFieldOf("swappable", true).forGetter(Equippable::swappable),
            Codec.BOOL.optionalFieldOf("damage_on_hurt", true).forGetter(Equippable::damageOnHurt)
         )
         .apply(arg0_m9820819c345da187, Equippable::new)
   );
   public static final StreamCodec<RegistryFriendlyByteBuf, Equippable> STREAM_CODEC = StreamCodec.composite(
      EquipmentSlot.STREAM_CODEC,
      Equippable::slot,
      SoundEvent.STREAM_CODEC,
      Equippable::equipSound,
      ResourceKey.streamCodec(EquipmentAssets.ROOT_ID).apply(ByteBufCodecs::optional),
      Equippable::assetId,
      ResourceLocation.STREAM_CODEC.apply(ByteBufCodecs::optional),
      Equippable::cameraOverlay,
      ByteBufCodecs.holderSet(Registries.ENTITY_TYPE).apply(ByteBufCodecs::optional),
      Equippable::allowedEntities,
      ByteBufCodecs.BOOL,
      Equippable::dispensable,
      ByteBufCodecs.BOOL,
      Equippable::swappable,
      ByteBufCodecs.BOOL,
      Equippable::damageOnHurt,
      Equippable::new
   );

   public boolean canBeEquippedBy(EntityType<?> arg0_mde5d288edf60b9d6) {
      return this.allowedEntities.isEmpty() || this.allowedEntities.get().contains(arg0_mde5d288edf60b9d6.builtInRegistryHolder());
   }

   public static Equippable.Builder builder(EquipmentSlot arg0_m4df8d610affe00ca) {
      return new Equippable.Builder(arg0_m4df8d610affe00ca);
   }

   public static Equippable llamaSwag(DyeColor arg0_m2232fca97ed2fba1) {
      return builder(EquipmentSlot.BODY)
         .setEquipSound(SoundEvents.LLAMA_SWAG)
         .setAsset(EquipmentAssets.CARPETS.get(arg0_m2232fca97ed2fba1))
         .setAllowedEntities(EntityType.LLAMA, EntityType.TRADER_LLAMA)
         .build();
   }

   public InteractionResult swapWithEquipmentSlot(ItemStack arg0_m62af54635a67f335, Player arg1_m62af54635a67f335) {
      if (!arg1_m62af54635a67f335.canUseSlot(this.slot)) {
         return InteractionResult.PASS;
      }

      ItemStack local3_2_m62af54635a67f335 = arg1_m62af54635a67f335.getItemBySlot(this.slot);
      if ((!EnchantmentHelper.has(local3_2_m62af54635a67f335, EnchantmentEffectComponents.PREVENT_ARMOR_CHANGE) || arg1_m62af54635a67f335.isCreative())
         && !ItemStack.isSameItemSameComponents(arg0_m62af54635a67f335, local3_2_m62af54635a67f335)) {
         if (!arg1_m62af54635a67f335.level().isClientSide()) {
            arg1_m62af54635a67f335.awardStat(Stats.ITEM_USED.get(arg0_m62af54635a67f335.getItem()));
         }

         if (arg0_m62af54635a67f335.getCount() <= 1) {
            ItemStack local4_7_m62af54635a67f335 = local3_2_m62af54635a67f335.isEmpty() ? arg0_m62af54635a67f335 : local3_2_m62af54635a67f335.copyAndClear();
            ItemStack local5_10_m62af54635a67f335 = arg1_m62af54635a67f335.isCreative() ? arg0_m62af54635a67f335.copy() : arg0_m62af54635a67f335.copyAndClear();
            arg1_m62af54635a67f335.setItemSlot(this.slot, local5_10_m62af54635a67f335);
            return InteractionResult.SUCCESS.heldItemTransformedTo(local4_7_m62af54635a67f335);
         }

         ItemStack local4_12_m62af54635a67f335 = local3_2_m62af54635a67f335.copyAndClear();
         ItemStack local5_13_m62af54635a67f335 = arg0_m62af54635a67f335.consumeAndReturn(1, arg1_m62af54635a67f335);
         arg1_m62af54635a67f335.setItemSlot(this.slot, local5_13_m62af54635a67f335);
         if (!arg1_m62af54635a67f335.getInventory().add(local4_12_m62af54635a67f335)) {
            arg1_m62af54635a67f335.drop(local4_12_m62af54635a67f335, false);
         }

         return InteractionResult.SUCCESS.heldItemTransformedTo(arg0_m62af54635a67f335);
      } else {
         return InteractionResult.FAIL;
      }
   }

   public static class Builder {
      private final EquipmentSlot slot;
      private Holder<SoundEvent> equipSound = SoundEvents.ARMOR_EQUIP_GENERIC;
      private Optional<ResourceKey<net.minecraft.world.item.equipment.EquipmentAsset>> assetId = Optional.empty();
      private Optional<ResourceLocation> cameraOverlay = Optional.empty();
      private Optional<HolderSet<EntityType<?>>> allowedEntities = Optional.empty();
      private boolean dispensable = true;
      private boolean swappable = true;
      private boolean damageOnHurt = true;

      public Equippable.Builder setAllowedEntities(EntityType<?>... arg0_m04f2cc9f206a6409) {
         return this.setAllowedEntities(HolderSet.direct(EntityType::builtInRegistryHolder, arg0_m04f2cc9f206a6409));
      }

      public Equippable.Builder setAsset(ResourceKey<net.minecraft.world.item.equipment.EquipmentAsset> arg0_m18ea297a99117e21) {
         this.assetId = Optional.of(arg0_m18ea297a99117e21);
         return this;
      }

      public Equippable.Builder setAllowedEntities(HolderSet<EntityType<?>> arg0_mda34e05be56cfdad) {
         this.allowedEntities = Optional.of(arg0_mda34e05be56cfdad);
         return this;
      }

      public Equippable build() {
         return new Equippable(
            this.slot, this.equipSound, this.assetId, this.cameraOverlay, this.allowedEntities, this.dispensable, this.swappable, this.damageOnHurt
         );
      }

      public Equippable.Builder setCameraOverlay(ResourceLocation arg0_m762da7e7bde2792c) {
         this.cameraOverlay = Optional.of(arg0_m762da7e7bde2792c);
         return this;
      }

      Builder(EquipmentSlot arg0_m9feab819c4392a4c) {
         this.slot = arg0_m9feab819c4392a4c;
      }

      public Equippable.Builder setDispensable(boolean arg0_m12e4fd50f5bebe73) {
         this.dispensable = arg0_m12e4fd50f5bebe73;
         return this;
      }

      public Equippable.Builder setSwappable(boolean arg0_m283d29ad9307e470) {
         this.swappable = arg0_m283d29ad9307e470;
         return this;
      }

      public Equippable.Builder setDamageOnHurt(boolean arg0_m06a39cb5716ef805) {
         this.damageOnHurt = arg0_m06a39cb5716ef805;
         return this;
      }

      public Equippable.Builder setEquipSound(Holder<SoundEvent> arg0_m07403dd8bf405be9) {
         this.equipSound = arg0_m07403dd8bf405be9;
         return this;
      }
   }
}
