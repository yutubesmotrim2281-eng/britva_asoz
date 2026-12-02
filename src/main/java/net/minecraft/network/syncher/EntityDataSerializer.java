package net.minecraft.network.syncher;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

public interface EntityDataSerializer<T> {
   default EntityDataAccessor<T> createAccessor(int arg0_mf9d27396e51d4506) {
      return new EntityDataAccessor<>(arg0_mf9d27396e51d4506, this);
   }

   T copy(T var1);

   StreamCodec<? super RegistryFriendlyByteBuf, T> codec();

   static <T> EntityDataSerializer<T> forValueType(StreamCodec<? super RegistryFriendlyByteBuf, T> arg0_mfaec589f8dbe6a39) {
      return (EntityDataSerializer.ForValueType<T>) () -> arg0_mfaec589f8dbe6a39;
   }

   interface ForValueType<T> extends EntityDataSerializer<T> {
      @Override
      default T copy(T var1) {
         return (T)var1;
      }
   }
}
