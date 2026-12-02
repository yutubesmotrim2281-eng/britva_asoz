package net.minecraft.world.level.storage.loot.functions;

import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Lists;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.RandomSource;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;
import net.minecraft.world.level.storage.loot.providers.number.NumberProviders;

public class SetAttributesFunction extends LootItemConditionalFunction {
   public static final MapCodec<SetAttributesFunction> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m4c57712eeacd6c09 -> commonFields(arg0_m4c57712eeacd6c09)
         .and(
            arg0_m4c57712eeacd6c09.group(
               SetAttributesFunction.Modifier.CODEC.listOf().fieldOf("modifiers").forGetter(arg0_m46fdf45cca6688a6 -> arg0_m46fdf45cca6688a6.modifiers),
               Codec.BOOL.optionalFieldOf("replace", true).forGetter(arg0_m551a211695a31b01 -> arg0_m551a211695a31b01.replace)
            )
         )
         .apply(arg0_m4c57712eeacd6c09, SetAttributesFunction::new)
   );
   private final List<SetAttributesFunction.Modifier> modifiers;
   private final boolean replace;

   @Override
   public LootItemFunctionType<SetAttributesFunction> getType() {
      return LootItemFunctions.SET_ATTRIBUTES;
   }

   public static SetAttributesFunction.Builder setAttributes() {
      return new SetAttributesFunction.Builder();
   }

   public static SetAttributesFunction.ModifierBuilder modifier(
      ResourceLocation arg0_m43659c5a8ef0b2ec,
      Holder<Attribute> arg1_m43659c5a8ef0b2ec,
      AttributeModifier.Operation arg2_m43659c5a8ef0b2ec,
      NumberProvider arg3_m43659c5a8ef0b2ec
   ) {
      return new SetAttributesFunction.ModifierBuilder(arg0_m43659c5a8ef0b2ec, arg1_m43659c5a8ef0b2ec, arg2_m43659c5a8ef0b2ec, arg3_m43659c5a8ef0b2ec);
   }

   private ItemAttributeModifiers updateModifiers(LootContext arg0_m78e609dae0f45e68, ItemAttributeModifiers arg1_m78e609dae0f45e68) {
      RandomSource local3_1_m78e609dae0f45e68 = arg0_m78e609dae0f45e68.getRandom();

      for (SetAttributesFunction.Modifier local5_3_m78e609dae0f45e68 : this.modifiers) {
         EquipmentSlotGroup local6_4_m78e609dae0f45e68 = Util.getRandom(local5_3_m78e609dae0f45e68.slots, local3_1_m78e609dae0f45e68);
         arg1_m78e609dae0f45e68 = arg1_m78e609dae0f45e68.withModifierAdded(
            local5_3_m78e609dae0f45e68.attribute,
            new AttributeModifier(
               local5_3_m78e609dae0f45e68.id, local5_3_m78e609dae0f45e68.amount.getFloat(arg0_m78e609dae0f45e68), local5_3_m78e609dae0f45e68.operation
            ),
            local6_4_m78e609dae0f45e68
         );
      }

      return arg1_m78e609dae0f45e68;
   }

   @Override
   public ItemStack run(ItemStack arg0_me019f758ee279261, LootContext arg1_me019f758ee279261) {
      if (this.replace) {
         arg0_me019f758ee279261.set(DataComponents.ATTRIBUTE_MODIFIERS, this.updateModifiers(arg1_me019f758ee279261, ItemAttributeModifiers.EMPTY));
      } else {
         arg0_me019f758ee279261.update(
            DataComponents.ATTRIBUTE_MODIFIERS,
            ItemAttributeModifiers.EMPTY,
            arg1_me31d1656ff1d2d2f -> this.updateModifiers(arg1_me019f758ee279261, arg1_me31d1656ff1d2d2f)
         );
      }

      return arg0_me019f758ee279261;
   }

   SetAttributesFunction(
      List<LootItemCondition> arg0_m02c796e9d87bfac8, List<SetAttributesFunction.Modifier> arg1_m02c796e9d87bfac8, boolean arg2_m02c796e9d87bfac8
   ) {
      super(arg0_m02c796e9d87bfac8);
      this.modifiers = List.copyOf(arg1_m02c796e9d87bfac8);
      this.replace = arg2_m02c796e9d87bfac8;
   }

   @Override
   public Set<ContextKey<?>> getReferencedContextParams() {
      return this.modifiers
         .stream()
         .flatMap(arg0_m9b1b50604145889b -> arg0_m9b1b50604145889b.amount.getReferencedContextParams().stream())
         .collect(ImmutableSet.toImmutableSet());
   }

   public static class Builder extends LootItemConditionalFunction.Builder<SetAttributesFunction.Builder> {
      private final boolean replace;
      private final List<SetAttributesFunction.Modifier> modifiers = Lists.newArrayList();

      public Builder(boolean arg0_m92e31d0b73acfd9f) {
         this.replace = arg0_m92e31d0b73acfd9f;
      }

      protected SetAttributesFunction.Builder getThis() {
         return this;
      }

      @Override
      public LootItemFunction build() {
         return new SetAttributesFunction(this.getConditions(), this.modifiers, this.replace);
      }

      public SetAttributesFunction.Builder withModifier(SetAttributesFunction.ModifierBuilder arg0_m4c88b7b60fb7a865) {
         this.modifiers.add(arg0_m4c88b7b60fb7a865.build());
         return this;
      }

      public Builder() {
         this(false);
      }
   }

   record Modifier(
      ResourceLocation id, Holder<Attribute> attribute, AttributeModifier.Operation operation, NumberProvider amount, List<EquipmentSlotGroup> slots
   ) {
      private static final Codec<List<EquipmentSlotGroup>> SLOTS_CODEC = ExtraCodecs.nonEmptyList(ExtraCodecs.compactListCodec(EquipmentSlotGroup.CODEC));
      public static final Codec<SetAttributesFunction.Modifier> CODEC = RecordCodecBuilder.create(
         var0 -> var0.group(
               ResourceLocation.CODEC.fieldOf("id").forGetter(SetAttributesFunction.Modifier::id),
               Attribute.CODEC.fieldOf("attribute").forGetter(SetAttributesFunction.Modifier::attribute),
               AttributeModifier.Operation.CODEC.fieldOf("operation").forGetter(SetAttributesFunction.Modifier::operation),
               NumberProviders.CODEC.fieldOf("amount").forGetter(SetAttributesFunction.Modifier::amount),
               SLOTS_CODEC.fieldOf("slot").forGetter(SetAttributesFunction.Modifier::slots)
            )
            .apply(var0, SetAttributesFunction.Modifier::new)
      );
   }

   public static class ModifierBuilder {
      private final ResourceLocation id;
      private final Holder<Attribute> attribute;
      private final AttributeModifier.Operation operation;
      private final NumberProvider amount;
      private final Set<EquipmentSlotGroup> slots = EnumSet.noneOf(EquipmentSlotGroup.class);

      public ModifierBuilder(ResourceLocation var1, Holder<Attribute> var2, AttributeModifier.Operation var3, NumberProvider var4) {
         this.id = var1;
         this.attribute = var2;
         this.operation = var3;
         this.amount = var4;
      }

      public SetAttributesFunction.Modifier build() {
         return new SetAttributesFunction.Modifier(this.id, this.attribute, this.operation, this.amount, List.copyOf(this.slots));
      }

      public SetAttributesFunction.ModifierBuilder forSlot(EquipmentSlotGroup var1) {
         this.slots.add(var1);
         return this;
      }
   }
}
