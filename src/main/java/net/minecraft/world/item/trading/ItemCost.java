package net.minecraft.world.item.trading;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import java.util.function.UnaryOperator;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentPredicate;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

public record ItemCost(Holder<Item> item, int count, DataComponentPredicate components, ItemStack itemStack) {
   public static final Codec<ItemCost> CODEC = RecordCodecBuilder.create(
      arg0_ma52aee8c6b33af1f -> arg0_ma52aee8c6b33af1f.group(
            Item.CODEC.fieldOf("id").forGetter(ItemCost::item),
            ExtraCodecs.POSITIVE_INT.fieldOf("count").orElse(1).forGetter(ItemCost::count),
            DataComponentPredicate.CODEC.optionalFieldOf("components", DataComponentPredicate.EMPTY).forGetter(ItemCost::components)
         )
         .apply(arg0_ma52aee8c6b33af1f, ItemCost::new)
   );
   public static final StreamCodec<RegistryFriendlyByteBuf, ItemCost> STREAM_CODEC = StreamCodec.composite(
      ByteBufCodecs.holderRegistry(Registries.ITEM),
      ItemCost::item,
      ByteBufCodecs.VAR_INT,
      ItemCost::count,
      DataComponentPredicate.STREAM_CODEC,
      ItemCost::components,
      ItemCost::new
   );
   public static final StreamCodec<RegistryFriendlyByteBuf, Optional<ItemCost>> OPTIONAL_STREAM_CODEC = STREAM_CODEC.apply(ByteBufCodecs::optional);

   public ItemCost(Holder<Item> arg0_m54f3870f780b45b5, int arg1_m54f3870f780b45b5, DataComponentPredicate arg2_m54f3870f780b45b5) {
      this(
         arg0_m54f3870f780b45b5,
         arg1_m54f3870f780b45b5,
         arg2_m54f3870f780b45b5,
         createStack(arg0_m54f3870f780b45b5, arg1_m54f3870f780b45b5, arg2_m54f3870f780b45b5)
      );
   }

   public ItemCost withComponents(UnaryOperator<DataComponentPredicate.Builder> arg0_mdfd826b6eef0b1b6) {
      return new ItemCost(this.item, this.count, arg0_mdfd826b6eef0b1b6.apply(DataComponentPredicate.builder()).build());
   }

   public ItemCost(ItemLike arg0_m209b04f3689a99a9, int arg1_m209b04f3689a99a9) {
      this(arg0_m209b04f3689a99a9.asItem().builtInRegistryHolder(), arg1_m209b04f3689a99a9, DataComponentPredicate.EMPTY);
   }

   public ItemCost(ItemLike arg0_mffd5a896c5e11fde) {
      this(arg0_mffd5a896c5e11fde, 1);
   }

   private static ItemStack createStack(Holder<Item> arg0_mddae781fa7c4fece, int arg1_mddae781fa7c4fece, DataComponentPredicate arg2_mddae781fa7c4fece) {
      return new ItemStack(arg0_mddae781fa7c4fece, arg1_mddae781fa7c4fece, arg2_mddae781fa7c4fece.asPatch());
   }

   public boolean test(ItemStack arg0_mfdd357335fcfd984) {
      return arg0_mfdd357335fcfd984.is(this.item) && this.components.test(arg0_mfdd357335fcfd984);
   }
}
