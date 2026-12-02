package net.minecraft.advancements;

import com.google.common.collect.ImmutableList;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import net.minecraft.commands.CacheableFunction;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.functions.CommandFunction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

public record AdvancementRewards(int experience, List<ResourceKey<LootTable>> loot, List<ResourceKey<Recipe<?>>> recipes, Optional<CacheableFunction> function) {
   public static final Codec<AdvancementRewards> CODEC = RecordCodecBuilder.create(
      arg0_m85d6db76035603e1 -> arg0_m85d6db76035603e1.group(
            Codec.INT.optionalFieldOf("experience", 0).forGetter(AdvancementRewards::experience),
            ResourceKey.codec(Registries.LOOT_TABLE).listOf().optionalFieldOf("loot", List.of()).forGetter(AdvancementRewards::loot),
            ResourceKey.codec(Registries.RECIPE).listOf().optionalFieldOf("recipes", List.of()).forGetter(AdvancementRewards::recipes),
            CacheableFunction.CODEC.optionalFieldOf("function").forGetter(AdvancementRewards::function)
         )
         .apply(arg0_m85d6db76035603e1, AdvancementRewards::new)
   );
   public static final AdvancementRewards EMPTY = new AdvancementRewards(0, List.of(), List.of(), Optional.empty());

   public void grant(ServerPlayer arg0_meebdc086ceef5d95) {
      arg0_meebdc086ceef5d95.giveExperiencePoints(this.experience);
      LootParams local2_1_meebdc086ceef5d95 = new LootParams.Builder(arg0_meebdc086ceef5d95.serverLevel())
         .withParameter(LootContextParams.THIS_ENTITY, arg0_meebdc086ceef5d95)
         .withParameter(LootContextParams.ORIGIN, arg0_meebdc086ceef5d95.position())
         .create(LootContextParamSets.ADVANCEMENT_REWARD);
      boolean local3_2_meebdc086ceef5d95 = false;

      for (ResourceKey<LootTable> local5_4_meebdc086ceef5d95 : this.loot) {
         for (ItemStack local7_6_meebdc086ceef5d95 : arg0_meebdc086ceef5d95.server
            .reloadableRegistries()
            .getLootTable(local5_4_meebdc086ceef5d95)
            .getRandomItems(local2_1_meebdc086ceef5d95)) {
            if (arg0_meebdc086ceef5d95.addItem(local7_6_meebdc086ceef5d95)) {
               arg0_meebdc086ceef5d95.level()
                  .playSound(
                     null,
                     arg0_meebdc086ceef5d95.getX(),
                     arg0_meebdc086ceef5d95.getY(),
                     arg0_meebdc086ceef5d95.getZ(),
                     SoundEvents.ITEM_PICKUP,
                     SoundSource.PLAYERS,
                     0.2F,
                     ((arg0_meebdc086ceef5d95.getRandom().nextFloat() - arg0_meebdc086ceef5d95.getRandom().nextFloat()) * 0.7F + 1.0F) * 2.0F
                  );
               local3_2_meebdc086ceef5d95 = true;
            } else {
               ItemEntity local8_8_meebdc086ceef5d95 = arg0_meebdc086ceef5d95.drop(local7_6_meebdc086ceef5d95, false);
               if (local8_8_meebdc086ceef5d95 != null) {
                  local8_8_meebdc086ceef5d95.setNoPickUpDelay();
                  local8_8_meebdc086ceef5d95.setTarget(arg0_meebdc086ceef5d95.getUUID());
               }
            }
         }
      }

      if (local3_2_meebdc086ceef5d95) {
         arg0_meebdc086ceef5d95.containerMenu.broadcastChanges();
      }

      if (!this.recipes.isEmpty()) {
         arg0_meebdc086ceef5d95.awardRecipesByKey(this.recipes);
      }

      MinecraftServer local4_14_meebdc086ceef5d95 = arg0_meebdc086ceef5d95.server;
      this.function
         .flatMap(arg1_ma37c7af0b57cbb93 -> arg1_ma37c7af0b57cbb93.get(local4_14_meebdc086ceef5d95.getFunctions()))
         .ifPresent(
            arg2_md38bde06951d61e8 -> local4_14_meebdc086ceef5d95.getFunctions()
               .execute(
                  (CommandFunction<CommandSourceStack>)arg2_md38bde06951d61e8,
                  arg0_meebdc086ceef5d95.createCommandSourceStack().withSuppressedOutput().withPermission(2)
               )
         );
   }

   public static class Builder {
      private int experience;
      private final ImmutableList.Builder<ResourceKey<LootTable>> loot = ImmutableList.builder();
      private final ImmutableList.Builder<ResourceKey<Recipe<?>>> recipes = ImmutableList.builder();
      private Optional<ResourceLocation> function = Optional.empty();

      public AdvancementRewards.Builder addExperience(int arg0_mc0e96f168c9a66ae) {
         this.experience += arg0_mc0e96f168c9a66ae;
         return this;
      }

      public static AdvancementRewards.Builder function(ResourceLocation arg0_m947ecba23eb1bc6a) {
         return new AdvancementRewards.Builder().runs(arg0_m947ecba23eb1bc6a);
      }

      public AdvancementRewards.Builder runs(ResourceLocation arg0_m5d9da85aba95f3e9) {
         this.function = Optional.of(arg0_m5d9da85aba95f3e9);
         return this;
      }

      public AdvancementRewards.Builder addRecipe(ResourceKey<Recipe<?>> arg0_m9b3c9d21744eb8c8) {
         this.recipes.add(arg0_m9b3c9d21744eb8c8);
         return this;
      }

      public AdvancementRewards.Builder addLootTable(ResourceKey<LootTable> arg0_m296eb81d523e4696) {
         this.loot.add(arg0_m296eb81d523e4696);
         return this;
      }

      public static AdvancementRewards.Builder loot(ResourceKey<LootTable> arg0_m0ec7071d6a2818ce) {
         return new AdvancementRewards.Builder().addLootTable(arg0_m0ec7071d6a2818ce);
      }

      public static AdvancementRewards.Builder recipe(ResourceKey<Recipe<?>> arg0_m36037f9fd56642a8) {
         return new AdvancementRewards.Builder().addRecipe(arg0_m36037f9fd56642a8);
      }

      public AdvancementRewards build() {
         return new AdvancementRewards(this.experience, this.loot.build(), this.recipes.build(), this.function.map(CacheableFunction::new));
      }

      public static AdvancementRewards.Builder experience(int arg0_m06acc73e263ecf94) {
         return new AdvancementRewards.Builder().addExperience(arg0_m06acc73e263ecf94);
      }
   }
}
