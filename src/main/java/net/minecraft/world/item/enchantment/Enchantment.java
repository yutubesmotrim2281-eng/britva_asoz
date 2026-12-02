package net.minecraft.world.item.enchantment;

import com.google.common.collect.Maps;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArraySet;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.RegistryFixedCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Unit;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.effects.DamageImmunity;
import net.minecraft.world.item.enchantment.effects.EnchantmentAttributeEffect;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.item.enchantment.effects.EnchantmentLocationBasedEffect;
import net.minecraft.world.item.enchantment.effects.EnchantmentValueEffect;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.phys.Vec3;
import org.apache.commons.lang3.mutable.MutableFloat;

public record Enchantment(Component description, Enchantment.EnchantmentDefinition definition, HolderSet<Enchantment> exclusiveSet, DataComponentMap effects) {
   public static final int MAX_LEVEL = 255;
   public static final Codec<Enchantment> DIRECT_CODEC = RecordCodecBuilder.create(
      arg0_m08aea0cad76ab730 -> arg0_m08aea0cad76ab730.group(
            ComponentSerialization.CODEC.fieldOf("description").forGetter(Enchantment::description),
            Enchantment.EnchantmentDefinition.CODEC.forGetter(Enchantment::definition),
            RegistryCodecs.homogeneousList(Registries.ENCHANTMENT).optionalFieldOf("exclusive_set", HolderSet.direct()).forGetter(Enchantment::exclusiveSet),
            EnchantmentEffectComponents.CODEC.optionalFieldOf("effects", DataComponentMap.EMPTY).forGetter(Enchantment::effects)
         )
         .apply(arg0_m08aea0cad76ab730, Enchantment::new)
   );
   public static final Codec<Holder<Enchantment>> CODEC = RegistryFixedCodec.create(Registries.ENCHANTMENT);
   public static final StreamCodec<RegistryFriendlyByteBuf, Holder<Enchantment>> STREAM_CODEC = ByteBufCodecs.holderRegistry(Registries.ENCHANTMENT);

   public HolderSet<Item> getSupportedItems() {
      return this.definition.supportedItems();
   }

   public void modifyProjectileCount(
      ServerLevel arg0_md8a5d7b437b78b7b,
      int arg1_md8a5d7b437b78b7b,
      ItemStack arg2_md8a5d7b437b78b7b,
      Entity arg3_md8a5d7b437b78b7b,
      MutableFloat arg4_md8a5d7b437b78b7b
   ) {
      this.modifyEntityFilteredValue(
         EnchantmentEffectComponents.PROJECTILE_COUNT,
         arg0_md8a5d7b437b78b7b,
         arg1_md8a5d7b437b78b7b,
         arg2_md8a5d7b437b78b7b,
         arg3_md8a5d7b437b78b7b,
         arg4_md8a5d7b437b78b7b
      );
   }

   public void onProjectileSpawned(
      ServerLevel arg0_m94cf29e2de80ad97, int arg1_m94cf29e2de80ad97, EnchantedItemInUse arg2_m94cf29e2de80ad97, Entity arg3_m94cf29e2de80ad97
   ) {
      applyEffects(
         this.getEffects(EnchantmentEffectComponents.PROJECTILE_SPAWNED),
         entityContext(arg0_m94cf29e2de80ad97, arg1_m94cf29e2de80ad97, arg3_m94cf29e2de80ad97, arg3_m94cf29e2de80ad97.position()),
         arg4_m05973bc604e67f3d -> arg4_m05973bc604e67f3d.apply(
            arg0_m94cf29e2de80ad97, arg1_m94cf29e2de80ad97, arg2_m94cf29e2de80ad97, arg3_m94cf29e2de80ad97, arg3_m94cf29e2de80ad97.position()
         )
      );
   }

   public void modifyTridentSpinAttackStrength(RandomSource arg0_m6013ec3d7e3874a3, int arg1_m6013ec3d7e3874a3, MutableFloat arg2_m6013ec3d7e3874a3) {
      this.modifyUnfilteredValue(
         EnchantmentEffectComponents.TRIDENT_SPIN_ATTACK_STRENGTH, arg0_m6013ec3d7e3874a3, arg1_m6013ec3d7e3874a3, arg2_m6013ec3d7e3874a3
      );
   }

   private void modifyEntityFilteredValue(
      DataComponentType<List<ConditionalEffect<EnchantmentValueEffect>>> arg0_mf2a60bcd9dca8812,
      ServerLevel arg1_mf2a60bcd9dca8812,
      int arg2_mf2a60bcd9dca8812,
      ItemStack arg3_mf2a60bcd9dca8812,
      Entity arg4_mf2a60bcd9dca8812,
      MutableFloat arg5_mf2a60bcd9dca8812
   ) {
      applyEffects(
         this.getEffects(arg0_mf2a60bcd9dca8812),
         entityContext(arg1_mf2a60bcd9dca8812, arg2_mf2a60bcd9dca8812, arg4_mf2a60bcd9dca8812, arg4_mf2a60bcd9dca8812.position()),
         arg3_m8c3c8c083333de44 -> arg5_mf2a60bcd9dca8812.setValue(
            arg3_m8c3c8c083333de44.process(arg2_mf2a60bcd9dca8812, arg4_mf2a60bcd9dca8812.getRandom(), arg5_mf2a60bcd9dca8812.floatValue())
         )
      );
   }

   public void modifyFallBasedDamage(
      ServerLevel arg0_ma45b216bfd8f90fd,
      int arg1_ma45b216bfd8f90fd,
      ItemStack arg2_ma45b216bfd8f90fd,
      Entity arg3_ma45b216bfd8f90fd,
      DamageSource arg4_ma45b216bfd8f90fd,
      MutableFloat arg5_ma45b216bfd8f90fd
   ) {
      this.modifyDamageFilteredValue(
         EnchantmentEffectComponents.SMASH_DAMAGE_PER_FALLEN_BLOCK,
         arg0_ma45b216bfd8f90fd,
         arg1_ma45b216bfd8f90fd,
         arg2_ma45b216bfd8f90fd,
         arg3_ma45b216bfd8f90fd,
         arg4_ma45b216bfd8f90fd,
         arg5_ma45b216bfd8f90fd
      );
   }

   private static LootContext blockHitContext(
      ServerLevel arg0_m1a310e119832ee44,
      int arg1_m1a310e119832ee44,
      Entity arg2_m1a310e119832ee44,
      Vec3 arg3_m1a310e119832ee44,
      BlockState arg4_m1a310e119832ee44
   ) {
      LootParams local5_1_m1a310e119832ee44 = new LootParams.Builder(arg0_m1a310e119832ee44)
         .withParameter(LootContextParams.THIS_ENTITY, arg2_m1a310e119832ee44)
         .withParameter(LootContextParams.ENCHANTMENT_LEVEL, arg1_m1a310e119832ee44)
         .withParameter(LootContextParams.ORIGIN, arg3_m1a310e119832ee44)
         .withParameter(LootContextParams.BLOCK_STATE, arg4_m1a310e119832ee44)
         .create(LootContextParamSets.HIT_BLOCK);
      return new LootContext.Builder(local5_1_m1a310e119832ee44).create(Optional.empty());
   }

   private void modifyDamageFilteredValue(
      DataComponentType<List<ConditionalEffect<EnchantmentValueEffect>>> arg0_m53efd49f842239e4,
      ServerLevel arg1_m53efd49f842239e4,
      int arg2_m53efd49f842239e4,
      ItemStack arg3_m53efd49f842239e4,
      Entity arg4_m53efd49f842239e4,
      DamageSource arg5_m53efd49f842239e4,
      MutableFloat arg6_m53efd49f842239e4
   ) {
      applyEffects(
         this.getEffects(arg0_m53efd49f842239e4),
         damageContext(arg1_m53efd49f842239e4, arg2_m53efd49f842239e4, arg4_m53efd49f842239e4, arg5_m53efd49f842239e4),
         arg3_m6091bdc39b4bf668 -> arg6_m53efd49f842239e4.setValue(
            arg3_m6091bdc39b4bf668.process(arg2_m53efd49f842239e4, arg4_m53efd49f842239e4.getRandom(), arg6_m53efd49f842239e4.floatValue())
         )
      );
   }

   public void modifyUnfilteredValue(
      DataComponentType<EnchantmentValueEffect> arg0_m3aed06cc3a57518e,
      RandomSource arg1_m3aed06cc3a57518e,
      int arg2_m3aed06cc3a57518e,
      MutableFloat arg3_m3aed06cc3a57518e
   ) {
      EnchantmentValueEffect local5_1_m3aed06cc3a57518e = this.effects.get(arg0_m3aed06cc3a57518e);
      if (local5_1_m3aed06cc3a57518e != null) {
         arg3_m3aed06cc3a57518e.setValue(
            local5_1_m3aed06cc3a57518e.process(arg2_m3aed06cc3a57518e, arg1_m3aed06cc3a57518e, arg3_m3aed06cc3a57518e.floatValue())
         );
      }
   }

   public void modifyPiercingCount(
      ServerLevel arg0_m9c82b065d2fee0fb, int arg1_m9c82b065d2fee0fb, ItemStack arg2_m9c82b065d2fee0fb, MutableFloat arg3_m9c82b065d2fee0fb
   ) {
      this.modifyItemFilteredCount(
         EnchantmentEffectComponents.PROJECTILE_PIERCING, arg0_m9c82b065d2fee0fb, arg1_m9c82b065d2fee0fb, arg2_m9c82b065d2fee0fb, arg3_m9c82b065d2fee0fb
      );
   }

   public static Component getFullname(Holder<Enchantment> arg0_md1d3323799c1d6a6, int arg1_md1d3323799c1d6a6) {
      MutableComponent local2_1_md1d3323799c1d6a6 = arg0_md1d3323799c1d6a6.value().description.copy();
      if (arg0_md1d3323799c1d6a6.is(EnchantmentTags.CURSE)) {
         ComponentUtils.mergeStyles(local2_1_md1d3323799c1d6a6, Style.EMPTY.withColor(ChatFormatting.RED));
      } else {
         ComponentUtils.mergeStyles(local2_1_md1d3323799c1d6a6, Style.EMPTY.withColor(ChatFormatting.GRAY));
      }

      if (arg1_md1d3323799c1d6a6 != 1 || arg0_md1d3323799c1d6a6.value().getMaxLevel() != 1) {
         local2_1_md1d3323799c1d6a6.append(CommonComponents.SPACE).append(Component.translatable("enchantment.level." + arg1_md1d3323799c1d6a6));
      }

      return local2_1_md1d3323799c1d6a6;
   }

   public void runLocationChangedEffects(
      ServerLevel arg0_mbe5ed3ae25fa1db7, int arg1_mbe5ed3ae25fa1db7, EnchantedItemInUse arg2_mbe5ed3ae25fa1db7, LivingEntity arg3_mbe5ed3ae25fa1db7
   ) {
      EquipmentSlot local5_1_mbe5ed3ae25fa1db7 = arg2_mbe5ed3ae25fa1db7.inSlot();
      if (local5_1_mbe5ed3ae25fa1db7 != null) {
         Map<Enchantment, Set<EnchantmentLocationBasedEffect>> local6_2_mbe5ed3ae25fa1db7 = arg3_mbe5ed3ae25fa1db7.activeLocationDependentEnchantments(
            local5_1_mbe5ed3ae25fa1db7
         );
         if (!this.matchingSlot(local5_1_mbe5ed3ae25fa1db7)) {
            Set<EnchantmentLocationBasedEffect> local7_3_mbe5ed3ae25fa1db7 = local6_2_mbe5ed3ae25fa1db7.remove(this);
            if (local7_3_mbe5ed3ae25fa1db7 != null) {
               local7_3_mbe5ed3ae25fa1db7.forEach(
                  arg3_ma03c7fb024e25eb0 -> arg3_ma03c7fb024e25eb0.onDeactivated(
                     arg2_mbe5ed3ae25fa1db7, arg3_mbe5ed3ae25fa1db7, arg3_mbe5ed3ae25fa1db7.position(), arg1_mbe5ed3ae25fa1db7
                  )
               );
            }
         } else {
            Set<EnchantmentLocationBasedEffect> local7_6_mbe5ed3ae25fa1db7 = local6_2_mbe5ed3ae25fa1db7.get(this);

            for (ConditionalEffect<EnchantmentLocationBasedEffect> local9_8_mbe5ed3ae25fa1db7 : this.getEffects(EnchantmentEffectComponents.LOCATION_CHANGED)) {
               EnchantmentLocationBasedEffect local10_9_mbe5ed3ae25fa1db7 = local9_8_mbe5ed3ae25fa1db7.effect();
               boolean local11_12_mbe5ed3ae25fa1db7 = local7_6_mbe5ed3ae25fa1db7 != null && local7_6_mbe5ed3ae25fa1db7.contains(local10_9_mbe5ed3ae25fa1db7);
               if (local9_8_mbe5ed3ae25fa1db7.matches(
                  locationContext(arg0_mbe5ed3ae25fa1db7, arg1_mbe5ed3ae25fa1db7, arg3_mbe5ed3ae25fa1db7, local11_12_mbe5ed3ae25fa1db7)
               )) {
                  if (!local11_12_mbe5ed3ae25fa1db7) {
                     if (local7_6_mbe5ed3ae25fa1db7 == null) {
                        local7_6_mbe5ed3ae25fa1db7 = new ObjectArraySet<>();
                        local6_2_mbe5ed3ae25fa1db7.put(this, local7_6_mbe5ed3ae25fa1db7);
                     }

                     local7_6_mbe5ed3ae25fa1db7.add(local10_9_mbe5ed3ae25fa1db7);
                  }

                  local10_9_mbe5ed3ae25fa1db7.onChangedBlock(
                     arg0_mbe5ed3ae25fa1db7,
                     arg1_mbe5ed3ae25fa1db7,
                     arg2_mbe5ed3ae25fa1db7,
                     arg3_mbe5ed3ae25fa1db7,
                     arg3_mbe5ed3ae25fa1db7.position(),
                     !local11_12_mbe5ed3ae25fa1db7
                  );
               } else if (local7_6_mbe5ed3ae25fa1db7 != null && local7_6_mbe5ed3ae25fa1db7.remove(local10_9_mbe5ed3ae25fa1db7)) {
                  local10_9_mbe5ed3ae25fa1db7.onDeactivated(
                     arg2_mbe5ed3ae25fa1db7, arg3_mbe5ed3ae25fa1db7, arg3_mbe5ed3ae25fa1db7.position(), arg1_mbe5ed3ae25fa1db7
                  );
               }
            }

            if (local7_6_mbe5ed3ae25fa1db7 != null && local7_6_mbe5ed3ae25fa1db7.isEmpty()) {
               local6_2_mbe5ed3ae25fa1db7.remove(this);
            }
         }
      }
   }

   public void modifyKnockback(
      ServerLevel arg0_ma9f8aa90c9e68950,
      int arg1_ma9f8aa90c9e68950,
      ItemStack arg2_ma9f8aa90c9e68950,
      Entity arg3_ma9f8aa90c9e68950,
      DamageSource arg4_ma9f8aa90c9e68950,
      MutableFloat arg5_ma9f8aa90c9e68950
   ) {
      this.modifyDamageFilteredValue(
         EnchantmentEffectComponents.KNOCKBACK,
         arg0_ma9f8aa90c9e68950,
         arg1_ma9f8aa90c9e68950,
         arg2_ma9f8aa90c9e68950,
         arg3_ma9f8aa90c9e68950,
         arg4_ma9f8aa90c9e68950,
         arg5_ma9f8aa90c9e68950
      );
   }

   public boolean isImmuneToDamage(
      ServerLevel arg0_mc4ec86194a5b36bf, int arg1_mc4ec86194a5b36bf, Entity arg2_mc4ec86194a5b36bf, DamageSource arg3_mc4ec86194a5b36bf
   ) {
      LootContext local5_1_mc4ec86194a5b36bf = damageContext(arg0_mc4ec86194a5b36bf, arg1_mc4ec86194a5b36bf, arg2_mc4ec86194a5b36bf, arg3_mc4ec86194a5b36bf);

      for (ConditionalEffect<DamageImmunity> local7_3_mc4ec86194a5b36bf : this.getEffects(EnchantmentEffectComponents.DAMAGE_IMMUNITY)) {
         if (local7_3_mc4ec86194a5b36bf.matches(local5_1_mc4ec86194a5b36bf)) {
            return true;
         }
      }

      return false;
   }

   public int getMaxLevel() {
      return this.definition.maxLevel();
   }

   public int getMinCost(int arg0_mee4b285c52e6ef92) {
      return this.definition.minCost().calculate(arg0_mee4b285c52e6ef92);
   }

   public static Enchantment.EnchantmentDefinition definition(
      HolderSet<Item> arg0_m9bd0ad8b2f548bdf,
      int arg1_m9bd0ad8b2f548bdf,
      int arg2_m9bd0ad8b2f548bdf,
      Enchantment.Cost arg3_m9bd0ad8b2f548bdf,
      Enchantment.Cost arg4_m9bd0ad8b2f548bdf,
      int arg5_m9bd0ad8b2f548bdf,
      EquipmentSlotGroup... arg6_m9bd0ad8b2f548bdf
   ) {
      return new Enchantment.EnchantmentDefinition(
         arg0_m9bd0ad8b2f548bdf,
         Optional.empty(),
         arg1_m9bd0ad8b2f548bdf,
         arg2_m9bd0ad8b2f548bdf,
         arg3_m9bd0ad8b2f548bdf,
         arg4_m9bd0ad8b2f548bdf,
         arg5_m9bd0ad8b2f548bdf,
         List.of(arg6_m9bd0ad8b2f548bdf)
      );
   }

   public void doPostAttack(
      ServerLevel arg0_m2a441f35e6e8083a,
      int arg1_m2a441f35e6e8083a,
      EnchantedItemInUse arg2_m2a441f35e6e8083a,
      EnchantmentTarget arg3_m2a441f35e6e8083a,
      Entity arg4_m2a441f35e6e8083a,
      DamageSource arg5_m2a441f35e6e8083a
   ) {
      for (TargetedConditionalEffect<EnchantmentEntityEffect> local8_2_m2a441f35e6e8083a : this.getEffects(EnchantmentEffectComponents.POST_ATTACK)) {
         if (arg3_m2a441f35e6e8083a == local8_2_m2a441f35e6e8083a.enchanted()) {
            doPostAttack(
               local8_2_m2a441f35e6e8083a,
               arg0_m2a441f35e6e8083a,
               arg1_m2a441f35e6e8083a,
               arg2_m2a441f35e6e8083a,
               arg4_m2a441f35e6e8083a,
               arg5_m2a441f35e6e8083a
            );
         }
      }
   }

   public void modifyFishingLuckBonus(
      ServerLevel arg0_m86485483560b873c,
      int arg1_m86485483560b873c,
      ItemStack arg2_m86485483560b873c,
      Entity arg3_m86485483560b873c,
      MutableFloat arg4_m86485483560b873c
   ) {
      this.modifyEntityFilteredValue(
         EnchantmentEffectComponents.FISHING_LUCK_BONUS,
         arg0_m86485483560b873c,
         arg1_m86485483560b873c,
         arg2_m86485483560b873c,
         arg3_m86485483560b873c,
         arg4_m86485483560b873c
      );
   }

   public static Enchantment.EnchantmentDefinition definition(
      HolderSet<Item> arg0_mbc74fa0617cf01f0,
      HolderSet<Item> arg1_mbc74fa0617cf01f0,
      int arg2_mbc74fa0617cf01f0,
      int arg3_mbc74fa0617cf01f0,
      Enchantment.Cost arg4_mbc74fa0617cf01f0,
      Enchantment.Cost arg5_mbc74fa0617cf01f0,
      int arg6_mbc74fa0617cf01f0,
      EquipmentSlotGroup... arg7_mbc74fa0617cf01f0
   ) {
      return new Enchantment.EnchantmentDefinition(
         arg0_mbc74fa0617cf01f0,
         Optional.of(arg1_mbc74fa0617cf01f0),
         arg2_mbc74fa0617cf01f0,
         arg3_mbc74fa0617cf01f0,
         arg4_mbc74fa0617cf01f0,
         arg5_mbc74fa0617cf01f0,
         arg6_mbc74fa0617cf01f0,
         List.of(arg7_mbc74fa0617cf01f0)
      );
   }

   private static LootContext locationContext(
      ServerLevel arg0_m7c53d33b3c982646, int arg1_m7c53d33b3c982646, Entity arg2_m7c53d33b3c982646, boolean arg3_m7c53d33b3c982646
   ) {
      LootParams local4_1_m7c53d33b3c982646 = new LootParams.Builder(arg0_m7c53d33b3c982646)
         .withParameter(LootContextParams.THIS_ENTITY, arg2_m7c53d33b3c982646)
         .withParameter(LootContextParams.ENCHANTMENT_LEVEL, arg1_m7c53d33b3c982646)
         .withParameter(LootContextParams.ORIGIN, arg2_m7c53d33b3c982646.position())
         .withParameter(LootContextParams.ENCHANTMENT_ACTIVE, arg3_m7c53d33b3c982646)
         .create(LootContextParamSets.ENCHANTED_LOCATION);
      return new LootContext.Builder(local4_1_m7c53d33b3c982646).create(Optional.empty());
   }

   public void modifyTridentReturnToOwnerAcceleration(
      ServerLevel arg0_m89c2e42b1e83ed0e,
      int arg1_m89c2e42b1e83ed0e,
      ItemStack arg2_m89c2e42b1e83ed0e,
      Entity arg3_m89c2e42b1e83ed0e,
      MutableFloat arg4_m89c2e42b1e83ed0e
   ) {
      this.modifyEntityFilteredValue(
         EnchantmentEffectComponents.TRIDENT_RETURN_ACCELERATION,
         arg0_m89c2e42b1e83ed0e,
         arg1_m89c2e42b1e83ed0e,
         arg2_m89c2e42b1e83ed0e,
         arg3_m89c2e42b1e83ed0e,
         arg4_m89c2e42b1e83ed0e
      );
   }

   public boolean isSupportedItem(ItemStack arg0_m328c30beaf008ef8) {
      return arg0_m328c30beaf008ef8.is(this.definition.supportedItems);
   }

   public void modifyProjectileSpread(
      ServerLevel arg0_mc4ee263cf74fe65b,
      int arg1_mc4ee263cf74fe65b,
      ItemStack arg2_mc4ee263cf74fe65b,
      Entity arg3_mc4ee263cf74fe65b,
      MutableFloat arg4_mc4ee263cf74fe65b
   ) {
      this.modifyEntityFilteredValue(
         EnchantmentEffectComponents.PROJECTILE_SPREAD,
         arg0_mc4ee263cf74fe65b,
         arg1_mc4ee263cf74fe65b,
         arg2_mc4ee263cf74fe65b,
         arg3_mc4ee263cf74fe65b,
         arg4_mc4ee263cf74fe65b
      );
   }

   public void modifyCrossbowChargeTime(RandomSource arg0_m6ac590c8bd1f39f5, int arg1_m6ac590c8bd1f39f5, MutableFloat arg2_m6ac590c8bd1f39f5) {
      this.modifyUnfilteredValue(EnchantmentEffectComponents.CROSSBOW_CHARGE_TIME, arg0_m6ac590c8bd1f39f5, arg1_m6ac590c8bd1f39f5, arg2_m6ac590c8bd1f39f5);
   }

   public Map<EquipmentSlot, ItemStack> getSlotItems(LivingEntity arg0_m5e1213e5f3a57aae) {
      Map<EquipmentSlot, ItemStack> local2_1_m5e1213e5f3a57aae = Maps.newEnumMap(EquipmentSlot.class);

      for (EquipmentSlot local4_3_m5e1213e5f3a57aae : EquipmentSlot.VALUES) {
         if (this.matchingSlot(local4_3_m5e1213e5f3a57aae)) {
            ItemStack local5_4_m5e1213e5f3a57aae = arg0_m5e1213e5f3a57aae.getItemBySlot(local4_3_m5e1213e5f3a57aae);
            if (!local5_4_m5e1213e5f3a57aae.isEmpty()) {
               local2_1_m5e1213e5f3a57aae.put(local4_3_m5e1213e5f3a57aae, local5_4_m5e1213e5f3a57aae);
            }
         }
      }

      return local2_1_m5e1213e5f3a57aae;
   }

   public int getMaxCost(int arg0_m98001e9c6922d502) {
      return this.definition.maxCost().calculate(arg0_m98001e9c6922d502);
   }

   public void modifyDamage(
      ServerLevel arg0_m3b996b389ee41a5e,
      int arg1_m3b996b389ee41a5e,
      ItemStack arg2_m3b996b389ee41a5e,
      Entity arg3_m3b996b389ee41a5e,
      DamageSource arg4_m3b996b389ee41a5e,
      MutableFloat arg5_m3b996b389ee41a5e
   ) {
      this.modifyDamageFilteredValue(
         EnchantmentEffectComponents.DAMAGE,
         arg0_m3b996b389ee41a5e,
         arg1_m3b996b389ee41a5e,
         arg2_m3b996b389ee41a5e,
         arg3_m3b996b389ee41a5e,
         arg4_m3b996b389ee41a5e,
         arg5_m3b996b389ee41a5e
      );
   }

   public void onHitBlock(
      ServerLevel arg0_m66ac05f98bc247e1,
      int arg1_m66ac05f98bc247e1,
      EnchantedItemInUse arg2_m66ac05f98bc247e1,
      Entity arg3_m66ac05f98bc247e1,
      Vec3 arg4_m66ac05f98bc247e1,
      BlockState arg5_m66ac05f98bc247e1
   ) {
      applyEffects(
         this.getEffects(EnchantmentEffectComponents.HIT_BLOCK),
         blockHitContext(arg0_m66ac05f98bc247e1, arg1_m66ac05f98bc247e1, arg3_m66ac05f98bc247e1, arg4_m66ac05f98bc247e1, arg5_m66ac05f98bc247e1),
         arg5_mae5b2a6dc125bcae -> arg5_mae5b2a6dc125bcae.apply(
            arg0_m66ac05f98bc247e1, arg1_m66ac05f98bc247e1, arg2_m66ac05f98bc247e1, arg3_m66ac05f98bc247e1, arg4_m66ac05f98bc247e1
         )
      );
   }

   public void modifyDurabilityChange(
      ServerLevel arg0_m85908389927defba, int arg1_m85908389927defba, ItemStack arg2_m85908389927defba, MutableFloat arg3_m85908389927defba
   ) {
      this.modifyItemFilteredCount(
         EnchantmentEffectComponents.ITEM_DAMAGE, arg0_m85908389927defba, arg1_m85908389927defba, arg2_m85908389927defba, arg3_m85908389927defba
      );
   }

   public void modifyArmorEffectivness(
      ServerLevel arg0_m4a43c040b7ab2c5c,
      int arg1_m4a43c040b7ab2c5c,
      ItemStack arg2_m4a43c040b7ab2c5c,
      Entity arg3_m4a43c040b7ab2c5c,
      DamageSource arg4_m4a43c040b7ab2c5c,
      MutableFloat arg5_m4a43c040b7ab2c5c
   ) {
      this.modifyDamageFilteredValue(
         EnchantmentEffectComponents.ARMOR_EFFECTIVENESS,
         arg0_m4a43c040b7ab2c5c,
         arg1_m4a43c040b7ab2c5c,
         arg2_m4a43c040b7ab2c5c,
         arg3_m4a43c040b7ab2c5c,
         arg4_m4a43c040b7ab2c5c,
         arg5_m4a43c040b7ab2c5c
      );
   }

   public int getAnvilCost() {
      return this.definition.anvilCost();
   }

   public void modifyDamageProtection(
      ServerLevel arg0_mf0c830ebb51810cd,
      int arg1_mf0c830ebb51810cd,
      ItemStack arg2_mf0c830ebb51810cd,
      Entity arg3_mf0c830ebb51810cd,
      DamageSource arg4_mf0c830ebb51810cd,
      MutableFloat arg5_mf0c830ebb51810cd
   ) {
      LootContext local7_1_mf0c830ebb51810cd = damageContext(arg0_mf0c830ebb51810cd, arg1_mf0c830ebb51810cd, arg3_mf0c830ebb51810cd, arg4_mf0c830ebb51810cd);

      for (ConditionalEffect<EnchantmentValueEffect> local9_3_mf0c830ebb51810cd : this.getEffects(EnchantmentEffectComponents.DAMAGE_PROTECTION)) {
         if (local9_3_mf0c830ebb51810cd.matches(local7_1_mf0c830ebb51810cd)) {
            arg5_mf0c830ebb51810cd.setValue(
               local9_3_mf0c830ebb51810cd.effect().process(arg1_mf0c830ebb51810cd, arg3_mf0c830ebb51810cd.getRandom(), arg5_mf0c830ebb51810cd.floatValue())
            );
         }
      }
   }

   private void modifyItemFilteredCount(
      DataComponentType<List<ConditionalEffect<EnchantmentValueEffect>>> arg0_mc8005c485beca57c,
      ServerLevel arg1_mc8005c485beca57c,
      int arg2_mc8005c485beca57c,
      ItemStack arg3_mc8005c485beca57c,
      MutableFloat arg4_mc8005c485beca57c
   ) {
      applyEffects(
         this.getEffects(arg0_mc8005c485beca57c),
         itemContext(arg1_mc8005c485beca57c, arg2_mc8005c485beca57c, arg3_mc8005c485beca57c),
         arg3_m78a30659345a404f -> arg4_mc8005c485beca57c.setValue(
            arg3_m78a30659345a404f.process(arg2_mc8005c485beca57c, arg1_mc8005c485beca57c.getRandom(), arg4_mc8005c485beca57c.getValue())
         )
      );
   }

   public static Enchantment.Cost dynamicCost(int arg0_mfed3a4f90fdfacfa, int arg1_mfed3a4f90fdfacfa) {
      return new Enchantment.Cost(arg0_mfed3a4f90fdfacfa, arg1_mfed3a4f90fdfacfa);
   }

   public void tick(ServerLevel arg0_m435724e0daba2352, int arg1_m435724e0daba2352, EnchantedItemInUse arg2_m435724e0daba2352, Entity arg3_m435724e0daba2352) {
      applyEffects(
         this.getEffects(EnchantmentEffectComponents.TICK),
         entityContext(arg0_m435724e0daba2352, arg1_m435724e0daba2352, arg3_m435724e0daba2352, arg3_m435724e0daba2352.position()),
         arg4_m5cd510dd387cb3b3 -> arg4_m5cd510dd387cb3b3.apply(
            arg0_m435724e0daba2352, arg1_m435724e0daba2352, arg2_m435724e0daba2352, arg3_m435724e0daba2352, arg3_m435724e0daba2352.position()
         )
      );
   }

   public void modifyDurabilityToRepairFromXp(
      ServerLevel arg0_m4feeb061f9c61a0e, int arg1_m4feeb061f9c61a0e, ItemStack arg2_m4feeb061f9c61a0e, MutableFloat arg3_m4feeb061f9c61a0e
   ) {
      this.modifyItemFilteredCount(
         EnchantmentEffectComponents.REPAIR_WITH_XP, arg0_m4feeb061f9c61a0e, arg1_m4feeb061f9c61a0e, arg2_m4feeb061f9c61a0e, arg3_m4feeb061f9c61a0e
      );
   }

   public int getWeight() {
      return this.definition.weight();
   }

   @Override
   public String toString() {
      return "Enchantment " + this.description.getString();
   }

   public void modifyBlockExperience(
      ServerLevel arg0_mba7a8a60429b0ae8, int arg1_mba7a8a60429b0ae8, ItemStack arg2_mba7a8a60429b0ae8, MutableFloat arg3_mba7a8a60429b0ae8
   ) {
      this.modifyItemFilteredCount(
         EnchantmentEffectComponents.BLOCK_EXPERIENCE, arg0_mba7a8a60429b0ae8, arg1_mba7a8a60429b0ae8, arg2_mba7a8a60429b0ae8, arg3_mba7a8a60429b0ae8
      );
   }

   public <T> List<T> getEffects(DataComponentType<List<T>> arg0_m8e7a9682cf5de425) {
      return this.effects.getOrDefault(arg0_m8e7a9682cf5de425, List.of());
   }

   public void modifyFishingTimeReduction(
      ServerLevel arg0_m6ffee59c1072761e,
      int arg1_m6ffee59c1072761e,
      ItemStack arg2_m6ffee59c1072761e,
      Entity arg3_m6ffee59c1072761e,
      MutableFloat arg4_m6ffee59c1072761e
   ) {
      this.modifyEntityFilteredValue(
         EnchantmentEffectComponents.FISHING_TIME_REDUCTION,
         arg0_m6ffee59c1072761e,
         arg1_m6ffee59c1072761e,
         arg2_m6ffee59c1072761e,
         arg3_m6ffee59c1072761e,
         arg4_m6ffee59c1072761e
      );
   }

   public static LootContext damageContext(
      ServerLevel arg0_m089fbbb6d43938df, int arg1_m089fbbb6d43938df, Entity arg2_m089fbbb6d43938df, DamageSource arg3_m089fbbb6d43938df
   ) {
      LootParams local4_1_m089fbbb6d43938df = new LootParams.Builder(arg0_m089fbbb6d43938df)
         .withParameter(LootContextParams.THIS_ENTITY, arg2_m089fbbb6d43938df)
         .withParameter(LootContextParams.ENCHANTMENT_LEVEL, arg1_m089fbbb6d43938df)
         .withParameter(LootContextParams.ORIGIN, arg2_m089fbbb6d43938df.position())
         .withParameter(LootContextParams.DAMAGE_SOURCE, arg3_m089fbbb6d43938df)
         .withOptionalParameter(LootContextParams.ATTACKING_ENTITY, arg3_m089fbbb6d43938df.getEntity())
         .withOptionalParameter(LootContextParams.DIRECT_ATTACKING_ENTITY, arg3_m089fbbb6d43938df.getDirectEntity())
         .create(LootContextParamSets.ENCHANTED_DAMAGE);
      return new LootContext.Builder(local4_1_m089fbbb6d43938df).create(Optional.empty());
   }

   public static boolean areCompatible(Holder<Enchantment> arg0_m380523e7a0e735a7, Holder<Enchantment> arg1_m380523e7a0e735a7) {
      return !arg0_m380523e7a0e735a7.equals(arg1_m380523e7a0e735a7)
         && !arg0_m380523e7a0e735a7.value().exclusiveSet.contains(arg1_m380523e7a0e735a7)
         && !arg1_m380523e7a0e735a7.value().exclusiveSet.contains(arg0_m380523e7a0e735a7);
   }

   public static Enchantment.Builder enchantment(Enchantment.EnchantmentDefinition arg0_m9fe356dbf3e944ac) {
      return new Enchantment.Builder(arg0_m9fe356dbf3e944ac);
   }

   private static <T> void applyEffects(
      List<ConditionalEffect<T>> arg0_mf73558ab3419083d, LootContext arg1_mf73558ab3419083d, Consumer<T> arg2_mf73558ab3419083d
   ) {
      for (ConditionalEffect<T> local4_2_mf73558ab3419083d : arg0_mf73558ab3419083d) {
         if (local4_2_mf73558ab3419083d.matches(arg1_mf73558ab3419083d)) {
            arg2_mf73558ab3419083d.accept(local4_2_mf73558ab3419083d.effect());
         }
      }
   }

   public void modifyMobExperience(
      ServerLevel arg0_md2df7f692c765c39,
      int arg1_md2df7f692c765c39,
      ItemStack arg2_md2df7f692c765c39,
      Entity arg3_md2df7f692c765c39,
      MutableFloat arg4_md2df7f692c765c39
   ) {
      this.modifyEntityFilteredValue(
         EnchantmentEffectComponents.MOB_EXPERIENCE,
         arg0_md2df7f692c765c39,
         arg1_md2df7f692c765c39,
         arg2_md2df7f692c765c39,
         arg3_md2df7f692c765c39,
         arg4_md2df7f692c765c39
      );
   }

   public int getMinLevel() {
      return 1;
   }

   public static Enchantment.Cost constantCost(int arg0_m7486dc8fdfa5497c) {
      return new Enchantment.Cost(arg0_m7486dc8fdfa5497c, 0);
   }

   public boolean matchingSlot(EquipmentSlot arg0_m5f1687df20a37113) {
      return this.definition.slots().stream().anyMatch(arg1_m5c270c0a22f7d5a6 -> arg1_m5c270c0a22f7d5a6.test(arg0_m5f1687df20a37113));
   }

   public void modifyAmmoCount(
      ServerLevel arg0_me9cb8a74adf7d168, int arg1_me9cb8a74adf7d168, ItemStack arg2_me9cb8a74adf7d168, MutableFloat arg3_me9cb8a74adf7d168
   ) {
      this.modifyItemFilteredCount(
         EnchantmentEffectComponents.AMMO_USE, arg0_me9cb8a74adf7d168, arg1_me9cb8a74adf7d168, arg2_me9cb8a74adf7d168, arg3_me9cb8a74adf7d168
      );
   }

   public void stopLocationBasedEffects(int arg0_m60cc92d1ad3e07cd, EnchantedItemInUse arg1_m60cc92d1ad3e07cd, LivingEntity arg2_m60cc92d1ad3e07cd) {
      EquipmentSlot local4_1_m60cc92d1ad3e07cd = arg1_m60cc92d1ad3e07cd.inSlot();
      if (local4_1_m60cc92d1ad3e07cd != null) {
         Set<EnchantmentLocationBasedEffect> local5_2_m60cc92d1ad3e07cd = arg2_m60cc92d1ad3e07cd.activeLocationDependentEnchantments(local4_1_m60cc92d1ad3e07cd)
            .remove(this);
         if (local5_2_m60cc92d1ad3e07cd != null) {
            for (EnchantmentLocationBasedEffect local7_4_m60cc92d1ad3e07cd : local5_2_m60cc92d1ad3e07cd) {
               local7_4_m60cc92d1ad3e07cd.onDeactivated(
                  arg1_m60cc92d1ad3e07cd, arg2_m60cc92d1ad3e07cd, arg2_m60cc92d1ad3e07cd.position(), arg0_m60cc92d1ad3e07cd
               );
            }
         }
      }
   }

   public boolean isPrimaryItem(ItemStack arg0_ma058cf77558f2db1) {
      return this.isSupportedItem(arg0_ma058cf77558f2db1)
         && (this.definition.primaryItems.isEmpty() || arg0_ma058cf77558f2db1.is(this.definition.primaryItems.get()));
   }

   public static void doPostAttack(
      TargetedConditionalEffect<EnchantmentEntityEffect> arg0_m9378052c306b8a6d,
      ServerLevel arg1_m9378052c306b8a6d,
      int arg2_m9378052c306b8a6d,
      EnchantedItemInUse arg3_m9378052c306b8a6d,
      Entity arg4_m9378052c306b8a6d,
      DamageSource arg5_m9378052c306b8a6d
   ) {
      if (arg0_m9378052c306b8a6d.matches(damageContext(arg1_m9378052c306b8a6d, arg2_m9378052c306b8a6d, arg4_m9378052c306b8a6d, arg5_m9378052c306b8a6d))) {
         Entity local6_6_m9378052c306b8a6d = switch (arg0_m9378052c306b8a6d.affected()) {
            case ATTACKER -> arg5_m9378052c306b8a6d.getEntity();
            case DAMAGING_ENTITY -> arg5_m9378052c306b8a6d.getDirectEntity();
            case VICTIM -> arg4_m9378052c306b8a6d;
         };
         if (local6_6_m9378052c306b8a6d != null) {
            arg0_m9378052c306b8a6d.effect()
               .apply(arg1_m9378052c306b8a6d, arg2_m9378052c306b8a6d, arg3_m9378052c306b8a6d, local6_6_m9378052c306b8a6d, local6_6_m9378052c306b8a6d.position());
         }
      }
   }

   private static LootContext itemContext(ServerLevel arg0_mc7e2631093923218, int arg1_mc7e2631093923218, ItemStack arg2_mc7e2631093923218) {
      LootParams local3_1_mc7e2631093923218 = new LootParams.Builder(arg0_mc7e2631093923218)
         .withParameter(LootContextParams.TOOL, arg2_mc7e2631093923218)
         .withParameter(LootContextParams.ENCHANTMENT_LEVEL, arg1_mc7e2631093923218)
         .create(LootContextParamSets.ENCHANTED_ITEM);
      return new LootContext.Builder(local3_1_mc7e2631093923218).create(Optional.empty());
   }

   public boolean canEnchant(ItemStack arg0_m0a4b11a618eb0d6f) {
      return this.definition.supportedItems().contains(arg0_m0a4b11a618eb0d6f.getItemHolder());
   }

   private static LootContext entityContext(
      ServerLevel arg0_mef9fad0be17d2ea7, int arg1_mef9fad0be17d2ea7, Entity arg2_mef9fad0be17d2ea7, Vec3 arg3_mef9fad0be17d2ea7
   ) {
      LootParams local4_1_mef9fad0be17d2ea7 = new LootParams.Builder(arg0_mef9fad0be17d2ea7)
         .withParameter(LootContextParams.THIS_ENTITY, arg2_mef9fad0be17d2ea7)
         .withParameter(LootContextParams.ENCHANTMENT_LEVEL, arg1_mef9fad0be17d2ea7)
         .withParameter(LootContextParams.ORIGIN, arg3_mef9fad0be17d2ea7)
         .create(LootContextParamSets.ENCHANTED_ENTITY);
      return new LootContext.Builder(local4_1_mef9fad0be17d2ea7).create(Optional.empty());
   }

   public static class Builder {
      private final Enchantment.EnchantmentDefinition definition;
      private HolderSet<Enchantment> exclusiveSet = HolderSet.direct();
      private final Map<DataComponentType<?>, List<?>> effectLists = new HashMap<>();
      private final DataComponentMap.Builder effectMapBuilder = DataComponentMap.builder();

      public Enchantment.Builder withEffect(DataComponentType<List<EnchantmentAttributeEffect>> var1, EnchantmentAttributeEffect var2) {
         this.<EnchantmentAttributeEffect>getEffectsList(var1).add(var2);
         return this;
      }

      public <E> Enchantment.Builder withEffect(DataComponentType<List<ConditionalEffect<E>>> var1, E var2) {
         this.<ConditionalEffect<E>>getEffectsList(var1).add(new ConditionalEffect<>(var2, Optional.empty()));
         return this;
      }

      public <E> Enchantment.Builder withEffect(
         DataComponentType<List<TargetedConditionalEffect<E>>> var1, EnchantmentTarget var2, EnchantmentTarget var3, E var4
      ) {
         this.<TargetedConditionalEffect<E>>getEffectsList(var1).add(new TargetedConditionalEffect<>(var2, var3, var4, Optional.empty()));
         return this;
      }

      public <E> Enchantment.Builder withSpecialEffect(DataComponentType<E> var1, E var2) {
         this.effectMapBuilder.set(var1, var2);
         return this;
      }

      private <E> List<E> getEffectsList(DataComponentType<List<E>> var1) {
         return (List<E>)this.effectLists.computeIfAbsent(var1, var2 -> {
            ArrayList var3 = new ArrayList();
            this.effectMapBuilder.set(var1, var3);
            return var3;
         });
      }

      public <E> Enchantment.Builder withEffect(
         DataComponentType<List<TargetedConditionalEffect<E>>> var1, EnchantmentTarget var2, EnchantmentTarget var3, E var4, LootItemCondition.Builder var5
      ) {
         this.<TargetedConditionalEffect<E>>getEffectsList(var1).add(new TargetedConditionalEffect<>(var2, var3, var4, Optional.of(var5.build())));
         return this;
      }

      public Enchantment build(ResourceLocation var1) {
         return new Enchantment(
            Component.translatable(Util.makeDescriptionId("enchantment", var1)), this.definition, this.exclusiveSet, this.effectMapBuilder.build()
         );
      }

      public Builder(Enchantment.EnchantmentDefinition var1) {
         this.definition = var1;
      }

      public Enchantment.Builder withEffect(DataComponentType<Unit> var1) {
         this.effectMapBuilder.set(var1, Unit.INSTANCE);
         return this;
      }

      public <E> Enchantment.Builder withEffect(DataComponentType<List<ConditionalEffect<E>>> var1, E var2, LootItemCondition.Builder var3) {
         this.<ConditionalEffect<E>>getEffectsList(var1).add(new ConditionalEffect<>(var2, Optional.of(var3.build())));
         return this;
      }

      public Enchantment.Builder exclusiveWith(HolderSet<Enchantment> var1) {
         this.exclusiveSet = var1;
         return this;
      }
   }

   public record Cost(int base, int perLevelAboveFirst) {
      public static final Codec<Enchantment.Cost> CODEC = RecordCodecBuilder.create(
         arg0_ma86fdd01f01052ed -> arg0_ma86fdd01f01052ed.group(
               Codec.INT.fieldOf("base").forGetter(Enchantment.Cost::base),
               Codec.INT.fieldOf("per_level_above_first").forGetter(Enchantment.Cost::perLevelAboveFirst)
            )
            .apply(arg0_ma86fdd01f01052ed, Enchantment.Cost::new)
      );

      public int calculate(int arg0_m7511a2596b2e01d1) {
         return this.base + this.perLevelAboveFirst * (arg0_m7511a2596b2e01d1 - 1);
      }
   }

   public record EnchantmentDefinition(
      HolderSet<Item> supportedItems,
      Optional<HolderSet<Item>> primaryItems,
      int weight,
      int maxLevel,
      Enchantment.Cost minCost,
      Enchantment.Cost maxCost,
      int anvilCost,
      List<EquipmentSlotGroup> slots
   ) {
      public static final MapCodec<Enchantment.EnchantmentDefinition> CODEC = RecordCodecBuilder.mapCodec(
         arg0_maef28838feaaa6b8 -> arg0_maef28838feaaa6b8.group(
               RegistryCodecs.homogeneousList(Registries.ITEM).fieldOf("supported_items").forGetter(Enchantment.EnchantmentDefinition::supportedItems),
               RegistryCodecs.homogeneousList(Registries.ITEM).optionalFieldOf("primary_items").forGetter(Enchantment.EnchantmentDefinition::primaryItems),
               ExtraCodecs.intRange(1, 1024).fieldOf("weight").forGetter(Enchantment.EnchantmentDefinition::weight),
               ExtraCodecs.intRange(1, 255).fieldOf("max_level").forGetter(Enchantment.EnchantmentDefinition::maxLevel),
               Enchantment.Cost.CODEC.fieldOf("min_cost").forGetter(Enchantment.EnchantmentDefinition::minCost),
               Enchantment.Cost.CODEC.fieldOf("max_cost").forGetter(Enchantment.EnchantmentDefinition::maxCost),
               ExtraCodecs.NON_NEGATIVE_INT.fieldOf("anvil_cost").forGetter(Enchantment.EnchantmentDefinition::anvilCost),
               EquipmentSlotGroup.CODEC.listOf().fieldOf("slots").forGetter(Enchantment.EnchantmentDefinition::slots)
            )
            .apply(arg0_maef28838feaaa6b8, Enchantment.EnchantmentDefinition::new)
      );
   }
}
