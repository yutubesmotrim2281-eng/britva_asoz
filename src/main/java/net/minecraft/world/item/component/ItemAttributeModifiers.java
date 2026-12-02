package net.minecraft.world.item.component;

import com.google.common.collect.ImmutableList;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.List;
import java.util.Locale;
import java.util.function.BiConsumer;
import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

public record ItemAttributeModifiers(List<ItemAttributeModifiers.Entry> modifiers, boolean showInTooltip) {
   public static final ItemAttributeModifiers EMPTY = new ItemAttributeModifiers(List.of(), true);
   private static final Codec<ItemAttributeModifiers> FULL_CODEC = RecordCodecBuilder.create(
      arg0_m476ef2e845d46fea -> arg0_m476ef2e845d46fea.group(
            ItemAttributeModifiers.Entry.CODEC.listOf().fieldOf("modifiers").forGetter(ItemAttributeModifiers::modifiers),
            Codec.BOOL.optionalFieldOf("show_in_tooltip", true).forGetter(ItemAttributeModifiers::showInTooltip)
         )
         .apply(arg0_m476ef2e845d46fea, ItemAttributeModifiers::new)
   );
   public static final Codec<ItemAttributeModifiers> CODEC = Codec.withAlternative(
      FULL_CODEC, ItemAttributeModifiers.Entry.CODEC.listOf(), arg0_m804cb1abd45f77b1 -> new ItemAttributeModifiers(arg0_m804cb1abd45f77b1, true)
   );
   public static final StreamCodec<RegistryFriendlyByteBuf, ItemAttributeModifiers> STREAM_CODEC = StreamCodec.composite(
      ItemAttributeModifiers.Entry.STREAM_CODEC.apply(ByteBufCodecs.list()),
      ItemAttributeModifiers::modifiers,
      ByteBufCodecs.BOOL,
      ItemAttributeModifiers::showInTooltip,
      ItemAttributeModifiers::new
   );
   public static final DecimalFormat ATTRIBUTE_MODIFIER_FORMAT = Util.make(
      new DecimalFormat("#.##"), arg0_mc3abba454dbe2df0 -> arg0_mc3abba454dbe2df0.setDecimalFormatSymbols(DecimalFormatSymbols.getInstance(Locale.ROOT))
   );

   public static ItemAttributeModifiers.Builder builder() {
      return new ItemAttributeModifiers.Builder();
   }

   public ItemAttributeModifiers withModifierAdded(
      Holder<Attribute> arg0_m8851b07c37f6a608, AttributeModifier arg1_m8851b07c37f6a608, EquipmentSlotGroup arg2_m8851b07c37f6a608
   ) {
      ImmutableList.Builder<ItemAttributeModifiers.Entry> local4_1_m8851b07c37f6a608 = ImmutableList.builderWithExpectedSize(this.modifiers.size() + 1);

      for (ItemAttributeModifiers.Entry local6_3_m8851b07c37f6a608 : this.modifiers) {
         if (!local6_3_m8851b07c37f6a608.matches(arg0_m8851b07c37f6a608, arg1_m8851b07c37f6a608.id())) {
            local4_1_m8851b07c37f6a608.add(local6_3_m8851b07c37f6a608);
         }
      }

      local4_1_m8851b07c37f6a608.add(new ItemAttributeModifiers.Entry(arg0_m8851b07c37f6a608, arg1_m8851b07c37f6a608, arg2_m8851b07c37f6a608));
      return new ItemAttributeModifiers(local4_1_m8851b07c37f6a608.build(), this.showInTooltip);
   }

   public void forEach(EquipmentSlot arg0_m2eb880d23d727434, BiConsumer<Holder<Attribute>, AttributeModifier> arg1_m2eb880d23d727434) {
      for (ItemAttributeModifiers.Entry local4_2_m2eb880d23d727434 : this.modifiers) {
         if (local4_2_m2eb880d23d727434.slot.test(arg0_m2eb880d23d727434)) {
            arg1_m2eb880d23d727434.accept(local4_2_m2eb880d23d727434.attribute, local4_2_m2eb880d23d727434.modifier);
         }
      }
   }

   public void forEach(EquipmentSlotGroup arg0_m03e03e9903fb349a, BiConsumer<Holder<Attribute>, AttributeModifier> arg1_m03e03e9903fb349a) {
      for (ItemAttributeModifiers.Entry local4_2_m03e03e9903fb349a : this.modifiers) {
         if (local4_2_m03e03e9903fb349a.slot.equals(arg0_m03e03e9903fb349a)) {
            arg1_m03e03e9903fb349a.accept(local4_2_m03e03e9903fb349a.attribute, local4_2_m03e03e9903fb349a.modifier);
         }
      }
   }

   public ItemAttributeModifiers withTooltip(boolean arg0_m8bac7151aa86e28d) {
      return new ItemAttributeModifiers(this.modifiers, arg0_m8bac7151aa86e28d);
   }

   public double compute(double arg0_m6a2a422b10bf7ae7, EquipmentSlot arg1_m6a2a422b10bf7ae7) {
      double local4_1_m6a2a422b10bf7ae7 = arg0_m6a2a422b10bf7ae7;

      for (ItemAttributeModifiers.Entry local7_3_m6a2a422b10bf7ae7 : this.modifiers) {
         if (local7_3_m6a2a422b10bf7ae7.slot.test(arg1_m6a2a422b10bf7ae7)) {
            double local8_4_m6a2a422b10bf7ae7 = local7_3_m6a2a422b10bf7ae7.modifier.amount();

            local4_1_m6a2a422b10bf7ae7 += switch (local7_3_m6a2a422b10bf7ae7.modifier.operation()) {
               case ADD_VALUE -> local8_4_m6a2a422b10bf7ae7;
               case ADD_MULTIPLIED_BASE -> local8_4_m6a2a422b10bf7ae7 * arg0_m6a2a422b10bf7ae7;
               case ADD_MULTIPLIED_TOTAL -> local8_4_m6a2a422b10bf7ae7 * local4_1_m6a2a422b10bf7ae7;
            };
         }
      }

      return local4_1_m6a2a422b10bf7ae7;
   }

   public static class Builder {
      private final ImmutableList.Builder<ItemAttributeModifiers.Entry> entries = ImmutableList.builder();

      public ItemAttributeModifiers build() {
         return new ItemAttributeModifiers(this.entries.build(), true);
      }

      Builder() {
      }

      public ItemAttributeModifiers.Builder add(Holder<Attribute> var1, AttributeModifier var2, EquipmentSlotGroup var3) {
         this.entries.add(new ItemAttributeModifiers.Entry(var1, var2, var3));
         return this;
      }
   }

   public record Entry(Holder<Attribute> attribute, AttributeModifier modifier, EquipmentSlotGroup slot) {
      public static final Codec<ItemAttributeModifiers.Entry> CODEC = RecordCodecBuilder.create(
         var0 -> var0.group(
               Attribute.CODEC.fieldOf("type").forGetter(ItemAttributeModifiers.Entry::attribute),
               AttributeModifier.MAP_CODEC.forGetter(ItemAttributeModifiers.Entry::modifier),
               EquipmentSlotGroup.CODEC.optionalFieldOf("slot", EquipmentSlotGroup.ANY).forGetter(ItemAttributeModifiers.Entry::slot)
            )
            .apply(var0, ItemAttributeModifiers.Entry::new)
      );
      public static final StreamCodec<RegistryFriendlyByteBuf, ItemAttributeModifiers.Entry> STREAM_CODEC = StreamCodec.composite(
         Attribute.STREAM_CODEC,
         ItemAttributeModifiers.Entry::attribute,
         AttributeModifier.STREAM_CODEC,
         ItemAttributeModifiers.Entry::modifier,
         EquipmentSlotGroup.STREAM_CODEC,
         ItemAttributeModifiers.Entry::slot,
         ItemAttributeModifiers.Entry::new
      );

      public boolean matches(Holder<Attribute> var1, ResourceLocation var2) {
         return var1.equals(this.attribute) && this.modifier.is(var2);
      }
   }
}
