package net.minecraft.world.level.storage.loot.functions;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Stream;
import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import org.slf4j.Logger;

public class EnchantRandomlyFunction extends LootItemConditionalFunction {
   private static final Logger LOGGER = LogUtils.getLogger();
   public static final MapCodec<EnchantRandomlyFunction> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m4119a9b733078a3f -> commonFields(arg0_m4119a9b733078a3f)
         .and(
            arg0_m4119a9b733078a3f.group(
               RegistryCodecs.homogeneousList(Registries.ENCHANTMENT)
                  .optionalFieldOf("options")
                  .forGetter(arg0_m2b77877a0c9fc7cb -> arg0_m2b77877a0c9fc7cb.options),
               Codec.BOOL.optionalFieldOf("only_compatible", true).forGetter(arg0_m5e35b4988c6ac66e -> arg0_m5e35b4988c6ac66e.onlyCompatible)
            )
         )
         .apply(arg0_m4119a9b733078a3f, EnchantRandomlyFunction::new)
   );
   private final Optional<HolderSet<Enchantment>> options;
   private final boolean onlyCompatible;

   @Override
   public ItemStack run(ItemStack arg0_m75792c866c46d1f2, LootContext arg1_m75792c866c46d1f2) {
      RandomSource local3_1_m75792c866c46d1f2 = arg1_m75792c866c46d1f2.getRandom();
      boolean local4_2_m75792c866c46d1f2 = arg0_m75792c866c46d1f2.is(Items.BOOK);
      boolean local5_5_m75792c866c46d1f2 = !local4_2_m75792c866c46d1f2 && this.onlyCompatible;
      Stream<Holder<Enchantment>> local6_6_m75792c866c46d1f2 = this.options
         .map(HolderSet::stream)
         .orElseGet(() -> arg1_m75792c866c46d1f2.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).listElements().map(Function.identity()))
         .filter(arg2_m0606beff199a336b -> !local5_5_m75792c866c46d1f2 || arg2_m0606beff199a336b.value().canEnchant(arg0_m75792c866c46d1f2));
      List<Holder<Enchantment>> local7_7_m75792c866c46d1f2 = local6_6_m75792c866c46d1f2.toList();
      Optional<Holder<Enchantment>> local8_8_m75792c866c46d1f2 = Util.getRandomSafe(local7_7_m75792c866c46d1f2, local3_1_m75792c866c46d1f2);
      if (local8_8_m75792c866c46d1f2.isEmpty()) {
         LOGGER.warn("Couldn't find a compatible enchantment for {}", arg0_m75792c866c46d1f2);
         return arg0_m75792c866c46d1f2;
      } else {
         return enchantItem(arg0_m75792c866c46d1f2, local8_8_m75792c866c46d1f2.get(), local3_1_m75792c866c46d1f2);
      }
   }

   @Override
   public LootItemFunctionType<EnchantRandomlyFunction> getType() {
      return LootItemFunctions.ENCHANT_RANDOMLY;
   }

   public static EnchantRandomlyFunction.Builder randomApplicableEnchantment(HolderLookup.Provider arg0_m595a1eac4edfe415) {
      return randomEnchantment().withOneOf(arg0_m595a1eac4edfe415.lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(EnchantmentTags.ON_RANDOM_LOOT));
   }

   private static ItemStack enchantItem(ItemStack arg0_m858c0587ee20ef1c, Holder<Enchantment> arg1_m858c0587ee20ef1c, RandomSource arg2_m858c0587ee20ef1c) {
      int local3_1_m858c0587ee20ef1c = Mth.nextInt(
         arg2_m858c0587ee20ef1c, arg1_m858c0587ee20ef1c.value().getMinLevel(), arg1_m858c0587ee20ef1c.value().getMaxLevel()
      );
      if (arg0_m858c0587ee20ef1c.is(Items.BOOK)) {
         arg0_m858c0587ee20ef1c = new ItemStack(Items.ENCHANTED_BOOK);
      }

      arg0_m858c0587ee20ef1c.enchant(arg1_m858c0587ee20ef1c, local3_1_m858c0587ee20ef1c);
      return arg0_m858c0587ee20ef1c;
   }

   EnchantRandomlyFunction(
      List<LootItemCondition> arg0_md9140e416b0d7596, Optional<HolderSet<Enchantment>> arg1_md9140e416b0d7596, boolean arg2_md9140e416b0d7596
   ) {
      super(arg0_md9140e416b0d7596);
      this.options = arg1_md9140e416b0d7596;
      this.onlyCompatible = arg2_md9140e416b0d7596;
   }

   public static EnchantRandomlyFunction.Builder randomEnchantment() {
      return new EnchantRandomlyFunction.Builder();
   }

   public static class Builder extends LootItemConditionalFunction.Builder<EnchantRandomlyFunction.Builder> {
      private Optional<HolderSet<Enchantment>> options = Optional.empty();
      private boolean onlyCompatible = true;

      public EnchantRandomlyFunction.Builder withOneOf(HolderSet<Enchantment> var1) {
         this.options = Optional.of(var1);
         return this;
      }

      @Override
      public LootItemFunction build() {
         return new EnchantRandomlyFunction(this.getConditions(), this.options, this.onlyCompatible);
      }

      public EnchantRandomlyFunction.Builder allowingIncompatibleEnchantments() {
         this.onlyCompatible = false;
         return this;
      }

      public EnchantRandomlyFunction.Builder withEnchantment(Holder<Enchantment> var1) {
         this.options = Optional.of(HolderSet.direct(var1));
         return this;
      }

      protected EnchantRandomlyFunction.Builder getThis() {
         return this;
      }
   }
}
