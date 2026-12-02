package net.minecraft.world.item.enchantment;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2IntMap.Entry;
import java.util.Collections;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipProvider;

public class ItemEnchantments implements TooltipProvider {
   public static final ItemEnchantments EMPTY = new ItemEnchantments(new Object2IntOpenHashMap<>(), true);
   private static final Codec<Integer> LEVEL_CODEC = Codec.intRange(1, 255);
   private static final Codec<Object2IntOpenHashMap<Holder<Enchantment>>> LEVELS_CODEC = Codec.unboundedMap(Enchantment.CODEC, LEVEL_CODEC)
      .xmap(Object2IntOpenHashMap::new, Function.identity());
   private static final Codec<ItemEnchantments> FULL_CODEC = RecordCodecBuilder.create(
      arg0_mab78e866236d361e -> arg0_mab78e866236d361e.group(
            LEVELS_CODEC.fieldOf("levels").forGetter(arg0_mc25991271b8f7b5f -> arg0_mc25991271b8f7b5f.enchantments),
            Codec.BOOL.optionalFieldOf("show_in_tooltip", true).forGetter(arg0_m202793c8640e5423 -> arg0_m202793c8640e5423.showInTooltip)
         )
         .apply(arg0_mab78e866236d361e, ItemEnchantments::new)
   );
   public static final Codec<ItemEnchantments> CODEC = Codec.withAlternative(
      FULL_CODEC, LEVELS_CODEC, arg0_mec39a1bca54bebf6 -> new ItemEnchantments(arg0_mec39a1bca54bebf6, true)
   );
   public static final StreamCodec<RegistryFriendlyByteBuf, ItemEnchantments> STREAM_CODEC = StreamCodec.composite(
      ByteBufCodecs.map(Object2IntOpenHashMap::new, Enchantment.STREAM_CODEC, ByteBufCodecs.VAR_INT),
      arg0_ma819ad7d3f6db25f -> arg0_ma819ad7d3f6db25f.enchantments,
      ByteBufCodecs.BOOL,
      arg0_mb7bc7f823dadc7ac -> arg0_mb7bc7f823dadc7ac.showInTooltip,
      ItemEnchantments::new
   );
   final Object2IntOpenHashMap<Holder<Enchantment>> enchantments;
   final boolean showInTooltip;

   public boolean isEmpty() {
      return this.enchantments.isEmpty();
   }

   @Override
   public int hashCode() {
      int local1_1_m8b93a32dba41c1b8 = this.enchantments.hashCode();
      return 31 * local1_1_m8b93a32dba41c1b8 + (this.showInTooltip ? 1 : 0);
   }

   public Set<Entry<Holder<Enchantment>>> entrySet() {
      return Collections.unmodifiableSet(this.enchantments.object2IntEntrySet());
   }

   @Override
   public boolean equals(Object arg0_m868d5a97df142a18) {
      if (this == arg0_m868d5a97df142a18) {
         return true;
      } else {
         return arg0_m868d5a97df142a18 instanceof ItemEnchantments local2_2_m868d5a97df142a18
            ? this.showInTooltip == local2_2_m868d5a97df142a18.showInTooltip && this.enchantments.equals(local2_2_m868d5a97df142a18.enchantments)
            : false;
      }
   }

   @Override
   public void addToTooltip(Item.TooltipContext arg0_m7df7f05961c1415c, Consumer<Component> arg1_m7df7f05961c1415c, TooltipFlag arg2_m7df7f05961c1415c) {
      if (this.showInTooltip) {
         HolderLookup.Provider local4_1_m7df7f05961c1415c = arg0_m7df7f05961c1415c.registries();
         HolderSet<Enchantment> local5_2_m7df7f05961c1415c = getTagOrEmpty(local4_1_m7df7f05961c1415c, Registries.ENCHANTMENT, EnchantmentTags.TOOLTIP_ORDER);

         for (Holder<Enchantment> local7_4_m7df7f05961c1415c : local5_2_m7df7f05961c1415c) {
            int local8_5_m7df7f05961c1415c = this.enchantments.getInt(local7_4_m7df7f05961c1415c);
            if (local8_5_m7df7f05961c1415c > 0) {
               arg1_m7df7f05961c1415c.accept(Enchantment.getFullname(local7_4_m7df7f05961c1415c, local8_5_m7df7f05961c1415c));
            }
         }

         for (Entry<Holder<Enchantment>> local7_9_m7df7f05961c1415c : this.enchantments.object2IntEntrySet()) {
            Holder<Enchantment> local8_10_m7df7f05961c1415c = local7_9_m7df7f05961c1415c.getKey();
            if (!local5_2_m7df7f05961c1415c.contains(local8_10_m7df7f05961c1415c)) {
               arg1_m7df7f05961c1415c.accept(Enchantment.getFullname(local7_9_m7df7f05961c1415c.getKey(), local7_9_m7df7f05961c1415c.getIntValue()));
            }
         }
      }
   }

   public int size() {
      return this.enchantments.size();
   }

   public ItemEnchantments withTooltip(boolean arg0_mde0ec8b7c8fdf4bd) {
      return new ItemEnchantments(this.enchantments, arg0_mde0ec8b7c8fdf4bd);
   }

   ItemEnchantments(Object2IntOpenHashMap<Holder<Enchantment>> arg0_m9831b314d0922808, boolean arg1_m9831b314d0922808) {
      this.enchantments = arg0_m9831b314d0922808;
      this.showInTooltip = arg1_m9831b314d0922808;

      for (Entry<Holder<Enchantment>> local4_2_m9831b314d0922808 : arg0_m9831b314d0922808.object2IntEntrySet()) {
         int local5_3_m9831b314d0922808 = local4_2_m9831b314d0922808.getIntValue();
         if (local5_3_m9831b314d0922808 < 0 || local5_3_m9831b314d0922808 > 255) {
            throw new IllegalArgumentException("Enchantment " + local4_2_m9831b314d0922808.getKey() + " has invalid level " + local5_3_m9831b314d0922808);
         }
      }
   }

   public int getLevel(Holder<Enchantment> arg0_m62d76d558eda4c67) {
      return this.enchantments.getInt(arg0_m62d76d558eda4c67);
   }

   private static <T> HolderSet<T> getTagOrEmpty(
      @Nullable HolderLookup.Provider arg0_m43a1031ad76d08df, ResourceKey<Registry<T>> arg1_m43a1031ad76d08df, TagKey<T> arg2_m43a1031ad76d08df
   ) {
      if (arg0_m43a1031ad76d08df != null) {
         Optional<HolderSet.Named<T>> local3_1_m43a1031ad76d08df = arg0_m43a1031ad76d08df.lookupOrThrow(arg1_m43a1031ad76d08df).get(arg2_m43a1031ad76d08df);
         if (local3_1_m43a1031ad76d08df.isPresent()) {
            return local3_1_m43a1031ad76d08df.get();
         }
      }

      return HolderSet.direct();
   }

   public Set<Holder<Enchantment>> keySet() {
      return Collections.unmodifiableSet(this.enchantments.keySet());
   }

   @Override
   public String toString() {
      return "ItemEnchantments{enchantments=" + this.enchantments + ", showInTooltip=" + this.showInTooltip + "}";
   }

   public static class Mutable {
      private final Object2IntOpenHashMap<Holder<Enchantment>> enchantments = new Object2IntOpenHashMap<>();
      private final boolean showInTooltip;

      public void removeIf(Predicate<Holder<Enchantment>> arg0_m1b5d459bc9cb7eb4) {
         this.enchantments.keySet().removeIf(arg0_m1b5d459bc9cb7eb4);
      }

      public void upgrade(Holder<Enchantment> arg0_m09486e081b678f73, int arg1_m09486e081b678f73) {
         if (arg1_m09486e081b678f73 > 0) {
            this.enchantments.merge(arg0_m09486e081b678f73, Math.min(arg1_m09486e081b678f73, 255), Integer::max);
         }
      }

      public Mutable(ItemEnchantments arg0_m4716b90ce287379e) {
         this.enchantments.putAll(arg0_m4716b90ce287379e.enchantments);
         this.showInTooltip = arg0_m4716b90ce287379e.showInTooltip;
      }

      public int getLevel(Holder<Enchantment> arg0_mfc4e5f7bd8b31e62) {
         return this.enchantments.getOrDefault(arg0_mfc4e5f7bd8b31e62, 0);
      }

      public Set<Holder<Enchantment>> keySet() {
         return this.enchantments.keySet();
      }

      public void set(Holder<Enchantment> arg0_mf45fd6a15d27ec7a, int arg1_mf45fd6a15d27ec7a) {
         if (arg1_mf45fd6a15d27ec7a <= 0) {
            this.enchantments.removeInt(arg0_mf45fd6a15d27ec7a);
         } else {
            this.enchantments.put(arg0_mf45fd6a15d27ec7a, Math.min(arg1_mf45fd6a15d27ec7a, 255));
         }
      }

      public ItemEnchantments toImmutable() {
         return new ItemEnchantments(this.enchantments, this.showInTooltip);
      }
   }
}
