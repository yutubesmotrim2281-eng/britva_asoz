package net.minecraft.commands.arguments.item;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.mojang.serialization.DynamicOps;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.TypedDataComponent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class ItemInput {
   private static final Dynamic2CommandExceptionType ERROR_STACK_TOO_BIG = new Dynamic2CommandExceptionType(
      (arg0_m60c82eade59187a0, arg1_m60c82eade59187a0) -> Component.translatableEscape(
         "arguments.item.overstacked", arg0_m60c82eade59187a0, arg1_m60c82eade59187a0
      )
   );
   private final Holder<Item> item;
   private final DataComponentPatch components;

   public ItemInput(Holder<Item> arg0_m35c4d94995d387e4, DataComponentPatch arg1_m35c4d94995d387e4) {
      this.item = arg0_m35c4d94995d387e4;
      this.components = arg1_m35c4d94995d387e4;
   }

   public ItemStack createItemStack(int arg0_md211885436961018, boolean arg1_md211885436961018) throws CommandSyntaxException {
      ItemStack local3_1_md211885436961018 = new ItemStack(this.item, arg0_md211885436961018);
      local3_1_md211885436961018.applyComponents(this.components);
      if (arg1_md211885436961018 && arg0_md211885436961018 > local3_1_md211885436961018.getMaxStackSize()) {
         throw ERROR_STACK_TOO_BIG.create(this.getItemName(), local3_1_md211885436961018.getMaxStackSize());
      } else {
         return local3_1_md211885436961018;
      }
   }

   public Item getItem() {
      return this.item.value();
   }

   private String getItemName() {
      return this.item.unwrapKey().<Object>map(ResourceKey::location).orElseGet(() -> "unknown[" + this.item + "]").toString();
   }

   private String serializeComponents(HolderLookup.Provider arg0_m1e6f81e8fe0b4a19) {
      DynamicOps<Tag> local2_1_m1e6f81e8fe0b4a19 = arg0_m1e6f81e8fe0b4a19.createSerializationContext(NbtOps.INSTANCE);
      return this.components
         .entrySet()
         .stream()
         .flatMap(
            arg1_m394ce42c4044a8cb -> {
               DataComponentType<?> local2_1_m394ce42c4044a8cb = arg1_m394ce42c4044a8cb.getKey();
               ResourceLocation local3_2_m394ce42c4044a8cb = BuiltInRegistries.DATA_COMPONENT_TYPE.getKey(local2_1_m394ce42c4044a8cb);
               if (local3_2_m394ce42c4044a8cb == null) {
                  return Stream.empty();
               } else {
                  Optional<?> local4_4_m394ce42c4044a8cb = arg1_m394ce42c4044a8cb.getValue();
                  if (local4_4_m394ce42c4044a8cb.isPresent()) {
                     TypedDataComponent<?> local5_5_m394ce42c4044a8cb = TypedDataComponent.createUnchecked(
                        local2_1_m394ce42c4044a8cb, local4_4_m394ce42c4044a8cb.get()
                     );
                     return local5_5_m394ce42c4044a8cb.encodeValue(local2_1_m1e6f81e8fe0b4a19)
                        .result()
                        .stream()
                        .map(arg1_m9cca9d3853221f16 -> local3_2_m394ce42c4044a8cb.toString() + "=" + arg1_m9cca9d3853221f16);
                  } else {
                     return Stream.of("!" + local3_2_m394ce42c4044a8cb.toString());
                  }
               }
            }
         )
         .collect(Collectors.joining(String.valueOf(',')));
   }

   public String serialize(HolderLookup.Provider arg0_mb7de223a5c21fbe8) {
      StringBuilder local2_1_mb7de223a5c21fbe8 = new StringBuilder(this.getItemName());
      String local3_2_mb7de223a5c21fbe8 = this.serializeComponents(arg0_mb7de223a5c21fbe8);
      if (!local3_2_mb7de223a5c21fbe8.isEmpty()) {
         local2_1_mb7de223a5c21fbe8.append('[');
         local2_1_mb7de223a5c21fbe8.append(local3_2_mb7de223a5c21fbe8);
         local2_1_mb7de223a5c21fbe8.append(']');
      }

      return local2_1_mb7de223a5c21fbe8.toString();
   }
}
