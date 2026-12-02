package net.minecraft.world.level.storage.loot.functions;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.AdventureModePredicate;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.JukeboxPlayable;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.Unbreakable;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.item.equipment.trim.ArmorTrim;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

public class ToggleTooltips extends LootItemConditionalFunction {
   private static final Map<DataComponentType<?>, ToggleTooltips.ComponentToggle<?>> TOGGLES = Stream.of(
         new ToggleTooltips.ComponentToggle<>(DataComponents.TRIM, ArmorTrim::withTooltip),
         new ToggleTooltips.ComponentToggle<>(DataComponents.DYED_COLOR, DyedItemColor::withTooltip),
         new ToggleTooltips.ComponentToggle<>(DataComponents.ENCHANTMENTS, ItemEnchantments::withTooltip),
         new ToggleTooltips.ComponentToggle<>(DataComponents.STORED_ENCHANTMENTS, ItemEnchantments::withTooltip),
         new ToggleTooltips.ComponentToggle<>(DataComponents.UNBREAKABLE, Unbreakable::withTooltip),
         new ToggleTooltips.ComponentToggle<>(DataComponents.CAN_BREAK, AdventureModePredicate::withTooltip),
         new ToggleTooltips.ComponentToggle<>(DataComponents.CAN_PLACE_ON, AdventureModePredicate::withTooltip),
         new ToggleTooltips.ComponentToggle<>(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers::withTooltip),
         new ToggleTooltips.ComponentToggle<>(DataComponents.JUKEBOX_PLAYABLE, JukeboxPlayable::withTooltip)
      )
      .collect(Collectors.toMap(ToggleTooltips.ComponentToggle::type, var0 -> (ToggleTooltips.ComponentToggle<?>)var0));
   private static final Codec<ToggleTooltips.ComponentToggle<?>> TOGGLE_CODEC = BuiltInRegistries.DATA_COMPONENT_TYPE
      .byNameCodec()
      .comapFlatMap(
         var0 -> {
            ToggleTooltips.ComponentToggle<?> var1 = TOGGLES.get(var0);
            return var1 != null
               ? DataResult.<ToggleTooltips.ComponentToggle<?>>success(var1)
               : DataResult.error(() -> "Can't toggle tooltip visiblity for " + BuiltInRegistries.DATA_COMPONENT_TYPE.getKey((DataComponentType<?>)var0));
         },
         ToggleTooltips.ComponentToggle::type
      );
   public static final MapCodec<ToggleTooltips> CODEC = RecordCodecBuilder.mapCodec(
      var0 -> commonFields(var0)
         .and(Codec.unboundedMap(TOGGLE_CODEC, Codec.BOOL).fieldOf("toggles").forGetter(var0x -> var0x.values))
         .apply(var0, ToggleTooltips::new)
   );
   private final Map<ToggleTooltips.ComponentToggle<?>, Boolean> values;

   @Override
   public LootItemFunctionType<ToggleTooltips> getType() {
      return LootItemFunctions.TOGGLE_TOOLTIPS;
   }

   @Override
   protected ItemStack run(ItemStack var1, LootContext var2) {
      this.values.forEach((var1x, var2x) -> var1x.applyIfPresent(var1, var2x));
      return var1;
   }

   private ToggleTooltips(List<LootItemCondition> var1, Map<ToggleTooltips.ComponentToggle<?>, Boolean> var2) {
      super(var1);
      this.values = var2;
   }

   record ComponentToggle<T>(DataComponentType<T> type, ToggleTooltips.TooltipWither<T> setter) {
      public void applyIfPresent(ItemStack arg0_ma4687e409c03e350, boolean arg1_ma4687e409c03e350) {
         T local3_1_ma4687e409c03e350 = arg0_ma4687e409c03e350.get(this.type);
         if (local3_1_ma4687e409c03e350 != null) {
            arg0_ma4687e409c03e350.set(this.type, this.setter.withTooltip(local3_1_ma4687e409c03e350, arg1_ma4687e409c03e350));
         }
      }
   }

   @FunctionalInterface
   interface TooltipWither<T> {
      T withTooltip(T var1, boolean var2);
   }
}
