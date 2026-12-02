package net.minecraft.world.level.storage.loot;

import baritone.api.utils.accessor.ILootTable;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.RegistryFileCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.context.ContextKeySet;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.functions.FunctionUserBuilder;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctions;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import org.slf4j.Logger;

public class LootTable implements ILootTable {
   private static final Logger LOGGER = LogUtils.getLogger();
   public static final LootTable EMPTY = new LootTable(LootContextParamSets.EMPTY, Optional.empty(), List.of(), List.of());
   public static final ContextKeySet DEFAULT_PARAM_SET = LootContextParamSets.ALL_PARAMS;
   public static final long RANDOMIZE_SEED = 0L;
   public static final Codec<LootTable> DIRECT_CODEC = RecordCodecBuilder.create(
      arg0_m2760107e80858f49 -> arg0_m2760107e80858f49.group(
            LootContextParamSets.CODEC.lenientOptionalFieldOf("type", DEFAULT_PARAM_SET).forGetter(arg0_m9e57c868870d8787 -> arg0_m9e57c868870d8787.paramSet),
            ResourceLocation.CODEC.optionalFieldOf("random_sequence").forGetter(arg0_m5106c896a4306666 -> arg0_m5106c896a4306666.randomSequence),
            LootPool.CODEC.listOf().optionalFieldOf("pools", List.of()).forGetter(arg0_mdf42b62e0b6b7204 -> arg0_mdf42b62e0b6b7204.pools),
            LootItemFunctions.ROOT_CODEC.listOf().optionalFieldOf("functions", List.of()).forGetter(arg0_mc9e6e85757e5fec7 -> arg0_mc9e6e85757e5fec7.functions)
         )
         .apply(arg0_m2760107e80858f49, LootTable::new)
   );
   public static final Codec<Holder<LootTable>> CODEC = RegistryFileCodec.create(Registries.LOOT_TABLE, DIRECT_CODEC);
   private final ContextKeySet paramSet;
   private final Optional<ResourceLocation> randomSequence;
   private final List<LootPool> pools;
   private final List<LootItemFunction> functions;
   private final BiFunction<ItemStack, LootContext, ItemStack> compositeFunction;

   LootTable(
      ContextKeySet arg0_ma61cbcc57c807bbc,
      Optional<ResourceLocation> arg1_ma61cbcc57c807bbc,
      List<LootPool> arg2_ma61cbcc57c807bbc,
      List<LootItemFunction> arg3_ma61cbcc57c807bbc
   ) {
      this.paramSet = arg0_ma61cbcc57c807bbc;
      this.randomSequence = arg1_ma61cbcc57c807bbc;
      this.pools = arg2_ma61cbcc57c807bbc;
      this.functions = arg3_ma61cbcc57c807bbc;
      this.compositeFunction = LootItemFunctions.compose(arg3_ma61cbcc57c807bbc);
   }

   public ObjectArrayList<ItemStack> getRandomItems(LootParams arg0_m77203dcc8c3be4c0, long arg1_m77203dcc8c3be4c0) {
      return this.getRandomItems(new LootContext.Builder(arg0_m77203dcc8c3be4c0).withOptionalRandomSeed(arg1_m77203dcc8c3be4c0).create(this.randomSequence));
   }

   private ObjectArrayList<ItemStack> getRandomItems(LootContext arg0_m238cd90ff72859a6) {
      ObjectArrayList<ItemStack> local2_1_m238cd90ff72859a6 = new ObjectArrayList<>();
      this.getRandomItems(arg0_m238cd90ff72859a6, local2_1_m238cd90ff72859a6::add);
      return local2_1_m238cd90ff72859a6;
   }

   @Override
   public ObjectArrayList<ItemStack> invokeGetRandomItems(LootContext arg0_m825db666183e466e) {
      return this.getRandomItems(arg0_m825db666183e466e);
   }

   public void getRandomItemsRaw(LootParams arg0_mc8ea02b8e686663d, Consumer<ItemStack> arg1_mc8ea02b8e686663d) {
      this.getRandomItemsRaw(new LootContext.Builder(arg0_mc8ea02b8e686663d).create(this.randomSequence), arg1_mc8ea02b8e686663d);
   }

   public ObjectArrayList<ItemStack> getRandomItems(LootParams arg0_m2c3a7062b1b8d7ee, RandomSource arg1_m2c3a7062b1b8d7ee) {
      return this.getRandomItems(new LootContext.Builder(arg0_m2c3a7062b1b8d7ee).withOptionalRandomSource(arg1_m2c3a7062b1b8d7ee).create(this.randomSequence));
   }

   public ObjectArrayList<ItemStack> getRandomItems(LootParams arg0_mb5156ca828d96dca) {
      return this.getRandomItems(new LootContext.Builder(arg0_mb5156ca828d96dca).create(this.randomSequence));
   }

   private void shuffleAndSplitItems(ObjectArrayList<ItemStack> arg0_m630f2945163a9642, int arg1_m630f2945163a9642, RandomSource arg2_m630f2945163a9642) {
      List<ItemStack> local4_1_m630f2945163a9642 = Lists.newArrayList();
      Iterator<ItemStack> local5_2_m630f2945163a9642 = arg0_m630f2945163a9642.iterator();

      while (local5_2_m630f2945163a9642.hasNext()) {
         ItemStack local6_3_m630f2945163a9642 = local5_2_m630f2945163a9642.next();
         if (local6_3_m630f2945163a9642.isEmpty()) {
            local5_2_m630f2945163a9642.remove();
         } else if (local6_3_m630f2945163a9642.getCount() > 1) {
            local4_1_m630f2945163a9642.add(local6_3_m630f2945163a9642);
            local5_2_m630f2945163a9642.remove();
         }
      }

      while (arg1_m630f2945163a9642 - arg0_m630f2945163a9642.size() - local4_1_m630f2945163a9642.size() > 0 && !local4_1_m630f2945163a9642.isEmpty()) {
         ItemStack local6_7_m630f2945163a9642 = local4_1_m630f2945163a9642.remove(Mth.nextInt(arg2_m630f2945163a9642, 0, local4_1_m630f2945163a9642.size() - 1));
         int local7_8_m630f2945163a9642 = Mth.nextInt(arg2_m630f2945163a9642, 1, local6_7_m630f2945163a9642.getCount() / 2);
         ItemStack local8_9_m630f2945163a9642 = local6_7_m630f2945163a9642.split(local7_8_m630f2945163a9642);
         if (local6_7_m630f2945163a9642.getCount() > 1 && arg2_m630f2945163a9642.nextBoolean()) {
            local4_1_m630f2945163a9642.add(local6_7_m630f2945163a9642);
         } else {
            arg0_m630f2945163a9642.add(local6_7_m630f2945163a9642);
         }

         if (local8_9_m630f2945163a9642.getCount() > 1 && arg2_m630f2945163a9642.nextBoolean()) {
            local4_1_m630f2945163a9642.add(local8_9_m630f2945163a9642);
         } else {
            arg0_m630f2945163a9642.add(local8_9_m630f2945163a9642);
         }
      }

      arg0_m630f2945163a9642.addAll(local4_1_m630f2945163a9642);
      Util.shuffle(arg0_m630f2945163a9642, arg2_m630f2945163a9642);
   }

   public void fill(Container arg0_m8485d3c3c6fc56c3, LootParams arg1_m8485d3c3c6fc56c3, long arg2_m8485d3c3c6fc56c3) {
      LootContext local5_1_m8485d3c3c6fc56c3 = new LootContext.Builder(arg1_m8485d3c3c6fc56c3)
         .withOptionalRandomSeed(arg2_m8485d3c3c6fc56c3)
         .create(this.randomSequence);
      ObjectArrayList<ItemStack> local6_2_m8485d3c3c6fc56c3 = this.getRandomItems(local5_1_m8485d3c3c6fc56c3);
      RandomSource local7_3_m8485d3c3c6fc56c3 = local5_1_m8485d3c3c6fc56c3.getRandom();
      List<Integer> local8_4_m8485d3c3c6fc56c3 = this.getAvailableSlots(arg0_m8485d3c3c6fc56c3, local7_3_m8485d3c3c6fc56c3);
      this.shuffleAndSplitItems(local6_2_m8485d3c3c6fc56c3, local8_4_m8485d3c3c6fc56c3.size(), local7_3_m8485d3c3c6fc56c3);

      for (ItemStack local10_6_m8485d3c3c6fc56c3 : local6_2_m8485d3c3c6fc56c3) {
         if (local8_4_m8485d3c3c6fc56c3.isEmpty()) {
            LOGGER.warn("Tried to over-fill a container");
            return;
         }

         if (local10_6_m8485d3c3c6fc56c3.isEmpty()) {
            arg0_m8485d3c3c6fc56c3.setItem(local8_4_m8485d3c3c6fc56c3.remove(local8_4_m8485d3c3c6fc56c3.size() - 1), ItemStack.EMPTY);
         } else {
            arg0_m8485d3c3c6fc56c3.setItem(local8_4_m8485d3c3c6fc56c3.remove(local8_4_m8485d3c3c6fc56c3.size() - 1), local10_6_m8485d3c3c6fc56c3);
         }
      }
   }

   public void validate(ValidationContext arg0_mfbd95bd885eeee2b) {
      for (int local2_1_mfbd95bd885eeee2b = 0; local2_1_mfbd95bd885eeee2b < this.pools.size(); local2_1_mfbd95bd885eeee2b++) {
         this.pools.get(local2_1_mfbd95bd885eeee2b).validate(arg0_mfbd95bd885eeee2b.forChild(".pools[" + local2_1_mfbd95bd885eeee2b + "]"));
      }

      for (int local2_3_mfbd95bd885eeee2b = 0; local2_3_mfbd95bd885eeee2b < this.functions.size(); local2_3_mfbd95bd885eeee2b++) {
         this.functions.get(local2_3_mfbd95bd885eeee2b).validate(arg0_mfbd95bd885eeee2b.forChild(".functions[" + local2_3_mfbd95bd885eeee2b + "]"));
      }
   }

   public ContextKeySet getParamSet() {
      return this.paramSet;
   }

   public void getRandomItemsRaw(LootContext arg0_mcdf1fe9972388255, Consumer<ItemStack> arg1_mcdf1fe9972388255) {
      LootContext.VisitedEntry<?> local3_1_mcdf1fe9972388255 = LootContext.createVisitedEntry(this);
      if (arg0_mcdf1fe9972388255.pushVisitedElement(local3_1_mcdf1fe9972388255)) {
         Consumer<ItemStack> local4_2_mcdf1fe9972388255 = LootItemFunction.decorate(this.compositeFunction, arg1_mcdf1fe9972388255, arg0_mcdf1fe9972388255);

         for (LootPool local6_4_mcdf1fe9972388255 : this.pools) {
            local6_4_mcdf1fe9972388255.addRandomItems(local4_2_mcdf1fe9972388255, arg0_mcdf1fe9972388255);
         }

         arg0_mcdf1fe9972388255.popVisitedElement(local3_1_mcdf1fe9972388255);
      } else {
         LOGGER.warn("Detected infinite loop in loot tables");
      }
   }

   public static LootTable.Builder lootTable() {
      return new LootTable.Builder();
   }

   public void getRandomItems(LootParams arg0_m34eec6ebbb7a7dbe, Consumer<ItemStack> arg1_m34eec6ebbb7a7dbe) {
      this.getRandomItemsRaw(arg0_m34eec6ebbb7a7dbe, createStackSplitter(arg0_m34eec6ebbb7a7dbe.getLevel(), arg1_m34eec6ebbb7a7dbe));
   }

   public void getRandomItems(LootContext arg0_me1e6411823125158, Consumer<ItemStack> arg1_me1e6411823125158) {
      this.getRandomItemsRaw(arg0_me1e6411823125158, createStackSplitter(arg0_me1e6411823125158.getLevel(), arg1_me1e6411823125158));
   }

   public void getRandomItems(LootParams arg0_m51502f00b7d2f0d2, long arg1_m51502f00b7d2f0d2, Consumer<ItemStack> arg2_m51502f00b7d2f0d2) {
      this.getRandomItemsRaw(
         new LootContext.Builder(arg0_m51502f00b7d2f0d2).withOptionalRandomSeed(arg1_m51502f00b7d2f0d2).create(this.randomSequence),
         createStackSplitter(arg0_m51502f00b7d2f0d2.getLevel(), arg2_m51502f00b7d2f0d2)
      );
   }

   private List<Integer> getAvailableSlots(Container arg0_m5d85d069b49ded99, RandomSource arg1_m5d85d069b49ded99) {
      ObjectArrayList<Integer> local3_1_m5d85d069b49ded99 = new ObjectArrayList<>();

      for (int local4_2_m5d85d069b49ded99 = 0; local4_2_m5d85d069b49ded99 < arg0_m5d85d069b49ded99.getContainerSize(); local4_2_m5d85d069b49ded99++) {
         if (arg0_m5d85d069b49ded99.getItem(local4_2_m5d85d069b49ded99).isEmpty()) {
            local3_1_m5d85d069b49ded99.add(local4_2_m5d85d069b49ded99);
         }
      }

      Util.shuffle(local3_1_m5d85d069b49ded99, arg1_m5d85d069b49ded99);
      return local3_1_m5d85d069b49ded99;
   }

   public static Consumer<ItemStack> createStackSplitter(ServerLevel arg0_m49ea93a52b9212c0, Consumer<ItemStack> arg1_m49ea93a52b9212c0) {
      return arg2_m54a5fa8c1f76c4de -> {
         if (arg2_m54a5fa8c1f76c4de.isItemEnabled(arg0_m49ea93a52b9212c0.enabledFeatures())) {
            if (arg2_m54a5fa8c1f76c4de.getCount() < arg2_m54a5fa8c1f76c4de.getMaxStackSize()) {
               arg1_m49ea93a52b9212c0.accept(arg2_m54a5fa8c1f76c4de);
            } else {
               int local3_2_m54a5fa8c1f76c4de = arg2_m54a5fa8c1f76c4de.getCount();

               while (local3_2_m54a5fa8c1f76c4de > 0) {
                  ItemStack local4_3_m54a5fa8c1f76c4de = arg2_m54a5fa8c1f76c4de.copyWithCount(
                     Math.min(arg2_m54a5fa8c1f76c4de.getMaxStackSize(), local3_2_m54a5fa8c1f76c4de)
                  );
                  local3_2_m54a5fa8c1f76c4de -= local4_3_m54a5fa8c1f76c4de.getCount();
                  arg1_m49ea93a52b9212c0.accept(local4_3_m54a5fa8c1f76c4de);
               }
            }
         }
      };
   }

   public static class Builder implements FunctionUserBuilder<LootTable.Builder> {
      private final ImmutableList.Builder<LootPool> pools = ImmutableList.builder();
      private final ImmutableList.Builder<LootItemFunction> functions = ImmutableList.builder();
      private ContextKeySet paramSet = LootTable.DEFAULT_PARAM_SET;
      private Optional<ResourceLocation> randomSequence = Optional.empty();

      public LootTable.Builder setRandomSequence(ResourceLocation var1) {
         this.randomSequence = Optional.of(var1);
         return this;
      }

      public LootTable.Builder setParamSet(ContextKeySet var1) {
         this.paramSet = var1;
         return this;
      }

      public LootTable.Builder apply(LootItemFunction.Builder var1) {
         this.functions.add(var1.build());
         return this;
      }

      public LootTable.Builder withPool(LootPool.Builder var1) {
         this.pools.add(var1.build());
         return this;
      }

      public LootTable build() {
         return new LootTable(this.paramSet, this.randomSequence, this.pools.build(), this.functions.build());
      }

      public LootTable.Builder unwrap() {
         return this;
      }
   }
}
