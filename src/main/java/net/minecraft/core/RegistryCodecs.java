package net.minecraft.core;

import com.mojang.serialization.Codec;
import net.minecraft.resources.HolderSetCodec;
import net.minecraft.resources.RegistryFileCodec;
import net.minecraft.resources.RegistryFixedCodec;
import net.minecraft.resources.ResourceKey;

public class RegistryCodecs {
   public static <E> Codec<HolderSet<E>> homogeneousList(ResourceKey<? extends Registry<E>> arg0_m2e8ba415048196fa) {
      return homogeneousList(arg0_m2e8ba415048196fa, false);
   }

   public static <E> Codec<HolderSet<E>> homogeneousList(ResourceKey<? extends Registry<E>> arg0_mc4cd144a3199ec77, boolean arg1_mc4cd144a3199ec77) {
      return HolderSetCodec.create(arg0_mc4cd144a3199ec77, RegistryFixedCodec.create(arg0_mc4cd144a3199ec77), arg1_mc4cd144a3199ec77);
   }

   public static <E> Codec<HolderSet<E>> homogeneousList(ResourceKey<? extends Registry<E>> arg0_m98beb07239f3a061, Codec<E> arg1_m98beb07239f3a061) {
      return homogeneousList(arg0_m98beb07239f3a061, arg1_m98beb07239f3a061, false);
   }

   public static <E> Codec<HolderSet<E>> homogeneousList(
      ResourceKey<? extends Registry<E>> arg0_ma8e453fc923e21f6, Codec<E> arg1_ma8e453fc923e21f6, boolean arg2_ma8e453fc923e21f6
   ) {
      return HolderSetCodec.create(arg0_ma8e453fc923e21f6, RegistryFileCodec.create(arg0_ma8e453fc923e21f6, arg1_ma8e453fc923e21f6), arg2_ma8e453fc923e21f6);
   }
}
