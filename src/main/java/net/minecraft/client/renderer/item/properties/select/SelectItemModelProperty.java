package net.minecraft.client.renderer.item.properties.select;

import com.google.common.collect.HashMultiset;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.stream.Collectors;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.SelectItemModel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public interface SelectItemModelProperty<T> {
   @Nullable
   T get(ItemStack var1, @Nullable ClientLevel var2, @Nullable LivingEntity var3, int var4, ItemDisplayContext var5);

   SelectItemModelProperty.Type<? extends SelectItemModelProperty<T>, T> type();

   @OnlyIn(Dist.CLIENT)
   record Type<P extends SelectItemModelProperty<T>, T>(MapCodec<SelectItemModel.UnbakedSwitch<P, T>> switchCodec) {
      public static <P extends SelectItemModelProperty<T>, T> SelectItemModelProperty.Type<P, T> create(MapCodec<P> var0, Codec<T> var1) {
         com.mojang.serialization.Codec<java.util.List<net.minecraft.client.renderer.item.SelectItemModel.SwitchCase<T>>> var2 = SelectItemModel.SwitchCase.codec(var1)
            .listOf()
            .validate(
               var0x -> {
                  if (var0x.isEmpty()) {
                     return DataResult.error(() -> "Empty case list");
                  }

                  HashMultiset<T> var1x = HashMultiset.create();

                  for (net.minecraft.client.renderer.item.SelectItemModel.SwitchCase<T> var3x : var0x) {
                     var1x.addAll(var3x.values());
                  }

                  return var1x.size() != var1x.entrySet().size()
                     ? DataResult.error(
                        () -> "Duplicate case conditions: "
                           + var1x.entrySet()
                              .stream()
                              .filter(var0xxx -> var0xxx.getCount() > 1)
                              .map(var0xxx -> var0xxx.getElement().toString())
                              .collect(Collectors.joining(", "))
                     )
                     : DataResult.success(var0x);
               }
            );
         MapCodec<SelectItemModel.UnbakedSwitch<P, T>> var3 = RecordCodecBuilder.mapCodec(
            var2x -> var2x.group(var0.forGetter(SelectItemModel.UnbakedSwitch::property), var2.fieldOf("cases").forGetter(SelectItemModel.UnbakedSwitch::cases))
               .apply(var2x, SelectItemModel.UnbakedSwitch::new)
         );
         return new SelectItemModelProperty.Type<>(var3);
      }
   }
}
