package net.minecraft.world.item.crafting.display;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.SmithingTrimRecipe;
import net.minecraft.world.level.block.entity.FuelValues;

public interface SlotDisplay {
   Codec<SlotDisplay> CODEC = BuiltInRegistries.SLOT_DISPLAY.byNameCodec().dispatch(SlotDisplay::type, SlotDisplay.Type::codec);
   StreamCodec<RegistryFriendlyByteBuf, SlotDisplay> STREAM_CODEC = ByteBufCodecs.registry(Registries.SLOT_DISPLAY)
      .dispatch(SlotDisplay::type, SlotDisplay.Type::streamCodec);

   <T> Stream<T> resolve(ContextMap var1, DisplayContentsFactory<T> var2);

   default ItemStack resolveForFirstStack(ContextMap var1) {
      return this.resolve(var1, SlotDisplay.ItemStackContentsFactory.INSTANCE).findFirst().orElse(ItemStack.EMPTY);
   }

   default List<ItemStack> resolveForStacks(ContextMap var1) {
      return this.resolve(var1, SlotDisplay.ItemStackContentsFactory.INSTANCE).toList();
   }

   default boolean isEnabled(FeatureFlagSet var1) {
      return true;
   }

   SlotDisplay.Type<? extends SlotDisplay> type();

   class AnyFuel implements SlotDisplay {
      public static final SlotDisplay.AnyFuel INSTANCE = new SlotDisplay.AnyFuel();
      public static final MapCodec<SlotDisplay.AnyFuel> MAP_CODEC = MapCodec.unit(INSTANCE);
      public static final StreamCodec<RegistryFriendlyByteBuf, SlotDisplay.AnyFuel> STREAM_CODEC = StreamCodec.unit(INSTANCE);
      public static final SlotDisplay.Type<SlotDisplay.AnyFuel> TYPE = new SlotDisplay.Type<>(MAP_CODEC, STREAM_CODEC);

      @Override
      public SlotDisplay.Type<SlotDisplay.AnyFuel> type() {
         return TYPE;
      }

      private AnyFuel() {
      }

      @Override
      public <T> Stream<T> resolve(ContextMap var1, DisplayContentsFactory<T> var2) {
         if (var2 instanceof DisplayContentsFactory.ForStacks<T> var3) {
            FuelValues var4 = var1.getOptional(SlotDisplayContext.FUEL_VALUES);
            if (var4 != null) {
               return var4.fuelItems().stream().map(var3::forStack);
            }
         }

         return Stream.empty();
      }

      @Override
      public String toString() {
         return "<any fuel>";
      }
   }

   record Composite(List<SlotDisplay> contents) implements SlotDisplay {
      public static final MapCodec<SlotDisplay.Composite> MAP_CODEC = RecordCodecBuilder.mapCodec(
         var0 -> var0.group(SlotDisplay.CODEC.listOf().fieldOf("contents").forGetter(SlotDisplay.Composite::contents)).apply(var0, SlotDisplay.Composite::new)
      );
      public static final StreamCodec<RegistryFriendlyByteBuf, SlotDisplay.Composite> STREAM_CODEC = StreamCodec.composite(
         SlotDisplay.STREAM_CODEC.apply(ByteBufCodecs.list()), SlotDisplay.Composite::contents, SlotDisplay.Composite::new
      );
      public static final SlotDisplay.Type<SlotDisplay.Composite> TYPE = new SlotDisplay.Type<>(MAP_CODEC, STREAM_CODEC);

      @Override
      public SlotDisplay.Type<SlotDisplay.Composite> type() {
         return TYPE;
      }

      @Override
      public boolean isEnabled(FeatureFlagSet var1) {
         return this.contents.stream().allMatch(var1x -> var1x.isEnabled(var1));
      }

      @Override
      public <T> Stream<T> resolve(ContextMap var1, DisplayContentsFactory<T> var2) {
         return this.contents.stream().flatMap(var2x -> var2x.resolve(var1, var2));
      }
   }

   class Empty implements SlotDisplay {
      public static final SlotDisplay.Empty INSTANCE = new SlotDisplay.Empty();
      public static final MapCodec<SlotDisplay.Empty> MAP_CODEC = MapCodec.unit(INSTANCE);
      public static final StreamCodec<RegistryFriendlyByteBuf, SlotDisplay.Empty> STREAM_CODEC = StreamCodec.unit(INSTANCE);
      public static final SlotDisplay.Type<SlotDisplay.Empty> TYPE = new SlotDisplay.Type<>(MAP_CODEC, STREAM_CODEC);

      @Override
      public <T> Stream<T> resolve(ContextMap var1, DisplayContentsFactory<T> var2) {
         return Stream.empty();
      }

      private Empty() {
      }

      @Override
      public SlotDisplay.Type<SlotDisplay.Empty> type() {
         return TYPE;
      }

      @Override
      public String toString() {
         return "<empty>";
      }
   }

   record ItemSlotDisplay(Holder<Item> item) implements SlotDisplay {
      public static final MapCodec<SlotDisplay.ItemSlotDisplay> MAP_CODEC = RecordCodecBuilder.mapCodec(
         var0 -> var0.group(Item.CODEC.fieldOf("item").forGetter(SlotDisplay.ItemSlotDisplay::item)).apply(var0, SlotDisplay.ItemSlotDisplay::new)
      );
      public static final StreamCodec<RegistryFriendlyByteBuf, SlotDisplay.ItemSlotDisplay> STREAM_CODEC = StreamCodec.composite(
         ByteBufCodecs.holderRegistry(Registries.ITEM), SlotDisplay.ItemSlotDisplay::item, SlotDisplay.ItemSlotDisplay::new
      );
      public static final SlotDisplay.Type<SlotDisplay.ItemSlotDisplay> TYPE = new SlotDisplay.Type<>(MAP_CODEC, STREAM_CODEC);

      @Override
      public SlotDisplay.Type<SlotDisplay.ItemSlotDisplay> type() {
         return TYPE;
      }

      @Override
      public boolean isEnabled(FeatureFlagSet var1) {
         return this.item.value().isEnabled(var1);
      }

      public ItemSlotDisplay(Item var1) {
         this(var1.builtInRegistryHolder());
      }

      @Override
      public <T> Stream<T> resolve(ContextMap var1, DisplayContentsFactory<T> var2) {
         return var2 instanceof DisplayContentsFactory.ForStacks<T> var3 ? Stream.of((T)var3.forStack(this.item)) : Stream.empty();
      }
   }

   class ItemStackContentsFactory implements DisplayContentsFactory.ForStacks<ItemStack> {
      public static final SlotDisplay.ItemStackContentsFactory INSTANCE = new SlotDisplay.ItemStackContentsFactory();

      public ItemStack forStack(ItemStack var1) {
         return var1;
      }
   }

   record ItemStackSlotDisplay(ItemStack stack) implements SlotDisplay {
      public static final MapCodec<SlotDisplay.ItemStackSlotDisplay> MAP_CODEC = RecordCodecBuilder.mapCodec(
         var0 -> var0.group(ItemStack.STRICT_CODEC.fieldOf("item").forGetter(SlotDisplay.ItemStackSlotDisplay::stack))
            .apply(var0, SlotDisplay.ItemStackSlotDisplay::new)
      );
      public static final StreamCodec<RegistryFriendlyByteBuf, SlotDisplay.ItemStackSlotDisplay> STREAM_CODEC = StreamCodec.composite(
         ItemStack.STREAM_CODEC, SlotDisplay.ItemStackSlotDisplay::stack, SlotDisplay.ItemStackSlotDisplay::new
      );
      public static final SlotDisplay.Type<SlotDisplay.ItemStackSlotDisplay> TYPE = new SlotDisplay.Type<>(MAP_CODEC, STREAM_CODEC);

      @Override
      public <T> Stream<T> resolve(ContextMap var1, DisplayContentsFactory<T> var2) {
         return var2 instanceof DisplayContentsFactory.ForStacks<T> var3 ? Stream.of((T)var3.forStack(this.stack)) : Stream.empty();
      }

      @Override
      public boolean isEnabled(FeatureFlagSet var1) {
         return this.stack.getItem().isEnabled(var1);
      }

      @Override
      public boolean equals(Object var1) {
         return this == var1 ? true : var1 instanceof SlotDisplay.ItemStackSlotDisplay var2 && ItemStack.matches(this.stack, var2.stack);
      }

      @Override
      public SlotDisplay.Type<SlotDisplay.ItemStackSlotDisplay> type() {
         return TYPE;
      }
   }

   record SmithingTrimDemoSlotDisplay(SlotDisplay base, SlotDisplay material, SlotDisplay pattern) implements SlotDisplay {
      public static final MapCodec<SlotDisplay.SmithingTrimDemoSlotDisplay> MAP_CODEC = RecordCodecBuilder.mapCodec(
         var0 -> var0.group(
               SlotDisplay.CODEC.fieldOf("base").forGetter(SlotDisplay.SmithingTrimDemoSlotDisplay::base),
               SlotDisplay.CODEC.fieldOf("material").forGetter(SlotDisplay.SmithingTrimDemoSlotDisplay::material),
               SlotDisplay.CODEC.fieldOf("pattern").forGetter(SlotDisplay.SmithingTrimDemoSlotDisplay::pattern)
            )
            .apply(var0, SlotDisplay.SmithingTrimDemoSlotDisplay::new)
      );
      public static final StreamCodec<RegistryFriendlyByteBuf, SlotDisplay.SmithingTrimDemoSlotDisplay> STREAM_CODEC = StreamCodec.composite(
         SlotDisplay.STREAM_CODEC,
         SlotDisplay.SmithingTrimDemoSlotDisplay::base,
         SlotDisplay.STREAM_CODEC,
         SlotDisplay.SmithingTrimDemoSlotDisplay::material,
         SlotDisplay.STREAM_CODEC,
         SlotDisplay.SmithingTrimDemoSlotDisplay::pattern,
         SlotDisplay.SmithingTrimDemoSlotDisplay::new
      );
      public static final SlotDisplay.Type<SlotDisplay.SmithingTrimDemoSlotDisplay> TYPE = new SlotDisplay.Type<>(MAP_CODEC, STREAM_CODEC);

      @Override
      public <T> Stream<T> resolve(ContextMap var1, DisplayContentsFactory<T> var2) {
         if (var2 instanceof DisplayContentsFactory.ForStacks<T> var3) {
            HolderLookup.Provider var4 = var1.getOptional(SlotDisplayContext.REGISTRIES);
            if (var4 != null) {
               RandomSource var5 = RandomSource.create(System.identityHashCode(this));
               java.util.List<net.minecraft.world.item.ItemStack> var6 = this.base.resolveForStacks(var1);
               if (var6.isEmpty()) {
                  return Stream.empty();
               }

               java.util.List<net.minecraft.world.item.ItemStack> var7 = this.material.resolveForStacks(var1);
               if (var7.isEmpty()) {
                  return Stream.empty();
               }

               java.util.List<net.minecraft.world.item.ItemStack> var8 = this.pattern.resolveForStacks(var1);
               if (var8.isEmpty()) {
                  return Stream.empty();
               }

               return Stream.<ItemStack>generate(() -> {
                  ItemStack var5x = Util.getRandom(var6, var5);
                  ItemStack var6x = Util.getRandom(var7, var5);
                  ItemStack var7x = Util.getRandom(var8, var5);
                  return SmithingTrimRecipe.applyTrim(var4, var5x, var6x, var7x);
               }).limit(256L).filter(var0 -> !var0.isEmpty()).limit(16L).map(var3::forStack);
            }
         }

         return Stream.empty();
      }

      @Override
      public SlotDisplay.Type<SlotDisplay.SmithingTrimDemoSlotDisplay> type() {
         return TYPE;
      }
   }

   record TagSlotDisplay(TagKey<Item> tag) implements SlotDisplay {
      public static final MapCodec<SlotDisplay.TagSlotDisplay> MAP_CODEC = RecordCodecBuilder.mapCodec(
         var0 -> var0.group(TagKey.codec(Registries.ITEM).fieldOf("tag").forGetter(SlotDisplay.TagSlotDisplay::tag))
            .apply(var0, SlotDisplay.TagSlotDisplay::new)
      );
      public static final StreamCodec<RegistryFriendlyByteBuf, SlotDisplay.TagSlotDisplay> STREAM_CODEC = StreamCodec.composite(
         TagKey.streamCodec(Registries.ITEM), SlotDisplay.TagSlotDisplay::tag, SlotDisplay.TagSlotDisplay::new
      );
      public static final SlotDisplay.Type<SlotDisplay.TagSlotDisplay> TYPE = new SlotDisplay.Type<>(MAP_CODEC, STREAM_CODEC);

      @Override
      public <T> Stream<T> resolve(ContextMap var1, DisplayContentsFactory<T> var2) {
         if (var2 instanceof DisplayContentsFactory.ForStacks<T> var3) {
            HolderLookup.Provider var4 = var1.getOptional(SlotDisplayContext.REGISTRIES);
            if (var4 != null) {
               return var4.lookupOrThrow(Registries.ITEM).get(this.tag).map(var1x -> var1x.stream().map(var3::forStack)).stream().flatMap(var0 -> var0);
            }
         }

         return Stream.empty();
      }

      @Override
      public SlotDisplay.Type<SlotDisplay.TagSlotDisplay> type() {
         return TYPE;
      }
   }

   record Type<T extends SlotDisplay>(MapCodec<T> codec, StreamCodec<RegistryFriendlyByteBuf, T> streamCodec) {
   }

   record WithRemainder(SlotDisplay input, SlotDisplay remainder) implements SlotDisplay {
      public static final MapCodec<SlotDisplay.WithRemainder> MAP_CODEC = RecordCodecBuilder.mapCodec(
         var0 -> var0.group(
               SlotDisplay.CODEC.fieldOf("input").forGetter(SlotDisplay.WithRemainder::input),
               SlotDisplay.CODEC.fieldOf("remainder").forGetter(SlotDisplay.WithRemainder::remainder)
            )
            .apply(var0, SlotDisplay.WithRemainder::new)
      );
      public static final StreamCodec<RegistryFriendlyByteBuf, SlotDisplay.WithRemainder> STREAM_CODEC = StreamCodec.composite(
         SlotDisplay.STREAM_CODEC,
         SlotDisplay.WithRemainder::input,
         SlotDisplay.STREAM_CODEC,
         SlotDisplay.WithRemainder::remainder,
         SlotDisplay.WithRemainder::new
      );
      public static final SlotDisplay.Type<SlotDisplay.WithRemainder> TYPE = new SlotDisplay.Type<>(MAP_CODEC, STREAM_CODEC);

      @Override
      public <T> Stream<T> resolve(ContextMap var1, DisplayContentsFactory<T> var2) {
         if (var2 instanceof DisplayContentsFactory.ForRemainders<T> var3) {
            java.util.List<T> var4 = this.remainder.resolve(var1, var2).toList();
            return this.input.<T>resolve(var1, var2).map(var2x -> (T)var3.addRemainder(var2x, var4));
         } else {
            return this.input.resolve(var1, var2);
         }
      }

      @Override
      public boolean isEnabled(FeatureFlagSet var1) {
         return this.input.isEnabled(var1) && this.remainder.isEnabled(var1);
      }

      @Override
      public SlotDisplay.Type<SlotDisplay.WithRemainder> type() {
         return TYPE;
      }
   }
}
