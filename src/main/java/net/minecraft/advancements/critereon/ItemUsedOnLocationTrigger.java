package net.minecraft.advancements.critereon;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Arrays;
import java.util.Optional;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.advancements.Criterion;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.predicates.LocationCheck;
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.MatchTool;

public class ItemUsedOnLocationTrigger extends SimpleCriterionTrigger<ItemUsedOnLocationTrigger.TriggerInstance> {
   public void trigger(ServerPlayer var1, BlockPos var2, ItemStack var3) {
      ServerLevel var4 = var1.serverLevel();
      BlockState var5 = var4.getBlockState(var2);
      LootParams var6 = new LootParams.Builder(var4)
         .withParameter(LootContextParams.ORIGIN, var2.getCenter())
         .withParameter(LootContextParams.THIS_ENTITY, var1)
         .withParameter(LootContextParams.BLOCK_STATE, var5)
         .withParameter(LootContextParams.TOOL, var3)
         .create(LootContextParamSets.ADVANCEMENT_LOCATION);
      LootContext var7 = new LootContext.Builder(var6).create(Optional.empty());
      this.trigger(var1, var1x -> var1x.matches(var7));
   }

   @Override
   public Codec<ItemUsedOnLocationTrigger.TriggerInstance> codec() {
      return ItemUsedOnLocationTrigger.TriggerInstance.CODEC;
   }

   public record TriggerInstance(Optional<ContextAwarePredicate> player, Optional<ContextAwarePredicate> location)
      implements SimpleCriterionTrigger.SimpleInstance {
      public static final Codec<ItemUsedOnLocationTrigger.TriggerInstance> CODEC = RecordCodecBuilder.create(
         arg0_mb5cfc3cecf46ead8 -> arg0_mb5cfc3cecf46ead8.group(
               EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(ItemUsedOnLocationTrigger.TriggerInstance::player),
               ContextAwarePredicate.CODEC.optionalFieldOf("location").forGetter(ItemUsedOnLocationTrigger.TriggerInstance::location)
            )
            .apply(arg0_mb5cfc3cecf46ead8, ItemUsedOnLocationTrigger.TriggerInstance::new)
      );

      public static Criterion<ItemUsedOnLocationTrigger.TriggerInstance> itemUsedOnBlock(
         LocationPredicate.Builder arg0_m09f6cc3eedf42f2e, ItemPredicate.Builder arg1_m09f6cc3eedf42f2e
      ) {
         return CriteriaTriggers.ITEM_USED_ON_BLOCK.createCriterion(itemUsedOnLocation(arg0_m09f6cc3eedf42f2e, arg1_m09f6cc3eedf42f2e));
      }

      private static ItemUsedOnLocationTrigger.TriggerInstance itemUsedOnLocation(
         LocationPredicate.Builder arg0_m229896860419c2ee, ItemPredicate.Builder arg1_m229896860419c2ee
      ) {
         ContextAwarePredicate local2_1_m229896860419c2ee = ContextAwarePredicate.create(
            LocationCheck.checkLocation(arg0_m229896860419c2ee).build(), MatchTool.toolMatches(arg1_m229896860419c2ee).build()
         );
         return new ItemUsedOnLocationTrigger.TriggerInstance(Optional.empty(), Optional.of(local2_1_m229896860419c2ee));
      }

      public static Criterion<ItemUsedOnLocationTrigger.TriggerInstance> placedBlock(LootItemCondition.Builder... arg0_mb2371332a66fb6fb) {
         ContextAwarePredicate local1_1_mb2371332a66fb6fb = ContextAwarePredicate.create(
            Arrays.stream(arg0_mb2371332a66fb6fb).map(LootItemCondition.Builder::build).toArray(LootItemCondition[]::new)
         );
         return CriteriaTriggers.PLACED_BLOCK
            .createCriterion(new ItemUsedOnLocationTrigger.TriggerInstance(Optional.empty(), Optional.of(local1_1_mb2371332a66fb6fb)));
      }

      public static Criterion<ItemUsedOnLocationTrigger.TriggerInstance> placedBlock(Block arg0_m13dcdaa02966a255) {
         ContextAwarePredicate local1_1_m13dcdaa02966a255 = ContextAwarePredicate.create(
            LootItemBlockStatePropertyCondition.hasBlockStateProperties(arg0_m13dcdaa02966a255).build()
         );
         return CriteriaTriggers.PLACED_BLOCK
            .createCriterion(new ItemUsedOnLocationTrigger.TriggerInstance(Optional.empty(), Optional.of(local1_1_m13dcdaa02966a255)));
      }

      @Override
      public void validate(CriterionValidator arg0_ma0a259ed99867ee3) {
         SimpleCriterionTrigger.SimpleInstance.super.validate(arg0_ma0a259ed99867ee3);
         this.location
            .ifPresent(
               arg1_m9a851e8a66aa4963 -> arg0_ma0a259ed99867ee3.validate(arg1_m9a851e8a66aa4963, LootContextParamSets.ADVANCEMENT_LOCATION, ".location")
            );
      }

      public static Criterion<ItemUsedOnLocationTrigger.TriggerInstance> allayDropItemOnBlock(
         LocationPredicate.Builder arg0_m764c90cd55a53a90, ItemPredicate.Builder arg1_m764c90cd55a53a90
      ) {
         return CriteriaTriggers.ALLAY_DROP_ITEM_ON_BLOCK.createCriterion(itemUsedOnLocation(arg0_m764c90cd55a53a90, arg1_m764c90cd55a53a90));
      }

      public boolean matches(LootContext arg0_m7a424b0b43dbe662) {
         return this.location.isEmpty() || this.location.get().matches(arg0_m7a424b0b43dbe662);
      }
   }
}
