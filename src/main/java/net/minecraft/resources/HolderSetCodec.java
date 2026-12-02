package net.minecraft.resources;

import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderOwner;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ExtraCodecs;

public class HolderSetCodec<E> implements Codec<HolderSet<E>> {
   private final ResourceKey<? extends Registry<E>> registryKey;
   private final Codec<Holder<E>> elementCodec;
   private final Codec<List<Holder<E>>> homogenousListCodec;
   private final Codec<Either<TagKey<E>, List<Holder<E>>>> registryAwareCodec;

   private static <E> DataResult<HolderSet<E>> lookupTag(HolderGetter<E> arg0_m23ef2fae62c72331, TagKey<E> arg1_m23ef2fae62c72331) {
      return arg0_m23ef2fae62c72331.get(arg1_m23ef2fae62c72331)
         .<DataResult<HolderSet<E>>>map(DataResult::success)
         .orElseGet(
            () -> DataResult.error(() -> "Missing tag: '" + arg1_m23ef2fae62c72331.location() + "' in '" + arg1_m23ef2fae62c72331.registry().location() + "'")
         );
   }

   private <T> DataResult<T> encodeWithoutRegistry(HolderSet<E> arg0_m891f271a73af7c8e, DynamicOps<T> arg1_m891f271a73af7c8e, T arg2_m891f271a73af7c8e) {
      return this.homogenousListCodec.encode(arg0_m891f271a73af7c8e.stream().toList(), arg1_m891f271a73af7c8e, arg2_m891f271a73af7c8e);
   }

   private HolderSetCodec(ResourceKey<? extends Registry<E>> arg0_mccd5457c13fdb885, Codec<Holder<E>> arg1_mccd5457c13fdb885, boolean arg2_mccd5457c13fdb885) {
      this.registryKey = arg0_mccd5457c13fdb885;
      this.elementCodec = arg1_mccd5457c13fdb885;
      this.homogenousListCodec = homogenousList(arg1_mccd5457c13fdb885, arg2_mccd5457c13fdb885);
      this.registryAwareCodec = Codec.either(TagKey.hashedCodec(arg0_mccd5457c13fdb885), this.homogenousListCodec);
   }

   private static <E> Codec<List<Holder<E>>> homogenousList(Codec<Holder<E>> arg0_mc343c4e62d9442d2, boolean arg1_mc343c4e62d9442d2) {
      Codec<List<Holder<E>>> local2_1_mc343c4e62d9442d2 = arg0_mc343c4e62d9442d2.listOf().validate(ExtraCodecs.ensureHomogenous(Holder::kind));
      return arg1_mc343c4e62d9442d2 ? local2_1_mc343c4e62d9442d2 : ExtraCodecs.compactListCodec(arg0_mc343c4e62d9442d2, local2_1_mc343c4e62d9442d2);
   }

   @Override
   public <T> DataResult<Pair<HolderSet<E>, T>> decode(DynamicOps<T> arg0_mbac1783cf2a7e8b4, T arg1_mbac1783cf2a7e8b4) {
      if (arg0_mbac1783cf2a7e8b4 instanceof RegistryOps<T> local3_1_mbac1783cf2a7e8b4) {
         Optional<HolderGetter<E>> local4_2_mbac1783cf2a7e8b4 = local3_1_mbac1783cf2a7e8b4.getter(this.registryKey);
         if (local4_2_mbac1783cf2a7e8b4.isPresent()) {
            HolderGetter<E> local5_3_mbac1783cf2a7e8b4 = local4_2_mbac1783cf2a7e8b4.get();
            return this.registryAwareCodec
               .decode(arg0_mbac1783cf2a7e8b4, arg1_mbac1783cf2a7e8b4)
               .flatMap(
                  arg1_m1250fb1dccd88001 -> {
                     DataResult<HolderSet<E>> local2_1_m1250fb1dccd88001 = arg1_m1250fb1dccd88001.getFirst()
                        .map(
                           arg1_m8422a5a025d717c5 -> lookupTag(local5_3_mbac1783cf2a7e8b4, (TagKey<E>)arg1_m8422a5a025d717c5),
                           arg0_md7749223d6498866 -> DataResult.success(HolderSet.direct((List<? extends Holder<E>>)arg0_md7749223d6498866))
                        );
                     return local2_1_m1250fb1dccd88001.map(
                        arg1_m324cacf049a76ff8 -> Pair.of((HolderSet<E>)arg1_m324cacf049a76ff8, (T)arg1_m1250fb1dccd88001.getSecond())
                     );
                  }
               );
         }
      }

      return this.decodeWithoutRegistry(arg0_mbac1783cf2a7e8b4, arg1_mbac1783cf2a7e8b4);
   }

   private <T> DataResult<Pair<HolderSet<E>, T>> decodeWithoutRegistry(DynamicOps<T> arg0_m4832ffc2c49e3933, T arg1_m4832ffc2c49e3933) {
      return this.elementCodec.listOf().decode(arg0_m4832ffc2c49e3933, arg1_m4832ffc2c49e3933).flatMap(arg0_m356db7bf155a0f62 -> {
         List<Holder.Direct<E>> local1_1_m356db7bf155a0f62 = new ArrayList<>();

         for (Holder<E> local3_3_m356db7bf155a0f62 : arg0_m356db7bf155a0f62.getFirst()) {
            if (!(local3_3_m356db7bf155a0f62 instanceof Holder.Direct<E> local4_4_m356db7bf155a0f62)) {
               return DataResult.error(() -> "Can't decode element " + local3_3_m356db7bf155a0f62 + " without registry");
            }

            local1_1_m356db7bf155a0f62.add(local4_4_m356db7bf155a0f62);
         }

         return DataResult.success(new Pair<>(HolderSet.direct(local1_1_m356db7bf155a0f62), arg0_m356db7bf155a0f62.getSecond()));
      });
   }

   public static <E> Codec<HolderSet<E>> create(
      ResourceKey<? extends Registry<E>> arg0_m745b8e28e8d54b72, Codec<Holder<E>> arg1_m745b8e28e8d54b72, boolean arg2_m745b8e28e8d54b72
   ) {
      return new HolderSetCodec<>(arg0_m745b8e28e8d54b72, arg1_m745b8e28e8d54b72, arg2_m745b8e28e8d54b72);
   }

   public <T> DataResult<T> encode(HolderSet<E> arg0_m6891279e620ac3fc, DynamicOps<T> arg1_m6891279e620ac3fc, T arg2_m6891279e620ac3fc) {
      if (arg1_m6891279e620ac3fc instanceof RegistryOps<T> local4_1_m6891279e620ac3fc) {
         Optional<HolderOwner<E>> local5_2_m6891279e620ac3fc = local4_1_m6891279e620ac3fc.owner(this.registryKey);
         if (local5_2_m6891279e620ac3fc.isPresent()) {
            if (!arg0_m6891279e620ac3fc.canSerializeIn(local5_2_m6891279e620ac3fc.get())) {
               return DataResult.error(() -> "HolderSet " + arg0_m6891279e620ac3fc + " is not valid in current registry set");
            }

            return this.registryAwareCodec.encode(arg0_m6891279e620ac3fc.unwrap().mapRight(List::copyOf), arg1_m6891279e620ac3fc, arg2_m6891279e620ac3fc);
         }
      }

      return this.encodeWithoutRegistry(arg0_m6891279e620ac3fc, arg1_m6891279e620ac3fc, arg2_m6891279e620ac3fc);
   }
}
