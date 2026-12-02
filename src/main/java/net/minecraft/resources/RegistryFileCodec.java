package net.minecraft.resources;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.Lifecycle;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderOwner;
import net.minecraft.core.Registry;

public final class RegistryFileCodec<E> implements Codec<Holder<E>> {
   private final ResourceKey<? extends Registry<E>> registryKey;
   private final Codec<E> elementCodec;
   private final boolean allowInline;

   public static <E> RegistryFileCodec<E> create(
      ResourceKey<? extends Registry<E>> arg0_m64c6a1493a137fd7, Codec<E> arg1_m64c6a1493a137fd7, boolean arg2_m64c6a1493a137fd7
   ) {
      return new RegistryFileCodec<>(arg0_m64c6a1493a137fd7, arg1_m64c6a1493a137fd7, arg2_m64c6a1493a137fd7);
   }

   @Override
   public String toString() {
      return "RegistryFileCodec[" + this.registryKey + " " + this.elementCodec + "]";
   }

   private RegistryFileCodec(ResourceKey<? extends Registry<E>> arg0_mcaf09d6e7acc84ea, Codec<E> arg1_mcaf09d6e7acc84ea, boolean arg2_mcaf09d6e7acc84ea) {
      this.registryKey = arg0_mcaf09d6e7acc84ea;
      this.elementCodec = arg1_mcaf09d6e7acc84ea;
      this.allowInline = arg2_mcaf09d6e7acc84ea;
   }

   public <T> DataResult<T> encode(Holder<E> arg0_mf3ebcad4035f3200, DynamicOps<T> arg1_mf3ebcad4035f3200, T arg2_mf3ebcad4035f3200) {
      if (arg1_mf3ebcad4035f3200 instanceof RegistryOps<?> local4_1_mf3ebcad4035f3200) {
         Optional<HolderOwner<E>> local5_2_mf3ebcad4035f3200 = local4_1_mf3ebcad4035f3200.owner(this.registryKey);
         if (local5_2_mf3ebcad4035f3200.isPresent()) {
            if (!arg0_mf3ebcad4035f3200.canSerializeIn(local5_2_mf3ebcad4035f3200.get())) {
               return DataResult.error(() -> "Element " + arg0_mf3ebcad4035f3200 + " is not valid in current registry set");
            }

            return arg0_mf3ebcad4035f3200.unwrap()
               .map(
                  arg2_m5fadc998b1ec9206 -> ResourceLocation.CODEC.encode(arg2_m5fadc998b1ec9206.location(), arg1_mf3ebcad4035f3200, arg2_mf3ebcad4035f3200),
                  arg2_mf3ee909e31a1091f -> this.elementCodec.encode((E)arg2_mf3ee909e31a1091f, arg1_mf3ebcad4035f3200, arg2_mf3ebcad4035f3200)
               );
         }
      }

      return this.elementCodec.encode(arg0_mf3ebcad4035f3200.value(), arg1_mf3ebcad4035f3200, arg2_mf3ebcad4035f3200);
   }

   @Override
   public <T> DataResult<Pair<Holder<E>, T>> decode(DynamicOps<T> arg0_mc6b13cbdec76c6a4, T arg1_mc6b13cbdec76c6a4) {
      if (arg0_mc6b13cbdec76c6a4 instanceof RegistryOps<?> local3_1_mc6b13cbdec76c6a4) {
         Optional<HolderGetter<E>> local4_2_mc6b13cbdec76c6a4 = local3_1_mc6b13cbdec76c6a4.getter(this.registryKey);
         if (local4_2_mc6b13cbdec76c6a4.isEmpty()) {
            return DataResult.error(() -> "Registry does not exist: " + this.registryKey);
         }

         HolderGetter<E> local5_4_mc6b13cbdec76c6a4 = local4_2_mc6b13cbdec76c6a4.get();
         DataResult<Pair<ResourceLocation, T>> local6_5_mc6b13cbdec76c6a4 = ResourceLocation.CODEC.decode(arg0_mc6b13cbdec76c6a4, arg1_mc6b13cbdec76c6a4);
         if (local6_5_mc6b13cbdec76c6a4.result().isEmpty()) {
            return !this.allowInline
               ? DataResult.error(() -> "Inline definitions not allowed here")
               : this.elementCodec
                  .decode(arg0_mc6b13cbdec76c6a4, arg1_mc6b13cbdec76c6a4)
                  .map(arg0_m30eeed88f313dc01 -> arg0_m30eeed88f313dc01.mapFirst(Holder::direct));
         }

         Pair<ResourceLocation, T> local7_9_mc6b13cbdec76c6a4 = local6_5_mc6b13cbdec76c6a4.result().get();
         ResourceKey<E> local8_10_mc6b13cbdec76c6a4 = ResourceKey.create(this.registryKey, local7_9_mc6b13cbdec76c6a4.getFirst());
         return local5_4_mc6b13cbdec76c6a4.get(local8_10_mc6b13cbdec76c6a4)
            .map(DataResult::success)
            .orElseGet(() -> DataResult.error(() -> "Failed to get element " + local8_10_mc6b13cbdec76c6a4))
            .<Pair<Holder<E>, T>>map(arg1_m4f6b0c997b04b70d -> Pair.of(arg1_m4f6b0c997b04b70d, local7_9_mc6b13cbdec76c6a4.getSecond()))
            .setLifecycle(Lifecycle.stable());
      } else {
         return this.elementCodec
            .decode(arg0_mc6b13cbdec76c6a4, arg1_mc6b13cbdec76c6a4)
            .map(arg0_me9e7079cab3185b2 -> arg0_me9e7079cab3185b2.mapFirst(Holder::direct));
      }
   }

   public static <E> RegistryFileCodec<E> create(ResourceKey<? extends Registry<E>> arg0_m3e00ad6261b26a6b, Codec<E> arg1_m3e00ad6261b26a6b) {
      return create(arg0_m3e00ad6261b26a6b, arg1_m3e00ad6261b26a6b, true);
   }
}
