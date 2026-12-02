package net.minecraft.core;

import com.mojang.serialization.Lifecycle;
import java.util.Optional;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;

public class DefaultedMappedRegistry<T> extends MappedRegistry<T> implements DefaultedRegistry<T> {
   private final ResourceLocation defaultKey;
   private Holder.Reference<T> defaultValue;

   @Override
   public Optional<Holder.Reference<T>> getRandom(RandomSource arg0_m64e7a434daddba82) {
      return super.getRandom(arg0_m64e7a434daddba82).or(() -> Optional.of(this.defaultValue));
   }

   @Nonnull
   @Override
   public T byId(int arg0_mca9de8d715e81649) {
      T local2_1_mca9de8d715e81649 = super.byId(arg0_mca9de8d715e81649);
      return local2_1_mca9de8d715e81649 == null ? this.defaultValue.value() : local2_1_mca9de8d715e81649;
   }

   @Override
   public ResourceLocation getDefaultKey() {
      return this.defaultKey;
   }

   @Override
   public int getId(@Nullable T arg0_m889164e8bf89cac1) {
      int local2_1_m889164e8bf89cac1 = super.getId(arg0_m889164e8bf89cac1);
      return local2_1_m889164e8bf89cac1 == -1 ? super.getId(this.defaultValue.value()) : local2_1_m889164e8bf89cac1;
   }

   @Nonnull
   @Override
   public T getValue(@Nullable ResourceLocation arg0_m512d01029836d8ab) {
      T local2_1_m512d01029836d8ab = super.getValue(arg0_m512d01029836d8ab);
      return local2_1_m512d01029836d8ab == null ? this.defaultValue.value() : local2_1_m512d01029836d8ab;
   }

   @Nonnull
   @Override
   public ResourceLocation getKey(T arg0_mc2205456b506a563) {
      ResourceLocation local2_1_mc2205456b506a563 = super.getKey(arg0_mc2205456b506a563);
      return local2_1_mc2205456b506a563 == null ? this.defaultKey : local2_1_mc2205456b506a563;
   }

   @Override
   public Holder.Reference<T> register(ResourceKey<T> arg0_m215c35cd89fcb963, T arg1_m215c35cd89fcb963, RegistrationInfo arg2_m215c35cd89fcb963) {
      Holder.Reference<T> local4_1_m215c35cd89fcb963 = super.register(arg0_m215c35cd89fcb963, arg1_m215c35cd89fcb963, arg2_m215c35cd89fcb963);
      if (this.defaultKey.equals(arg0_m215c35cd89fcb963.location())) {
         this.defaultValue = local4_1_m215c35cd89fcb963;
      }

      return local4_1_m215c35cd89fcb963;
   }

   @Override
   public Optional<Holder.Reference<T>> getAny() {
      return Optional.ofNullable(this.defaultValue);
   }

   public DefaultedMappedRegistry(
      String arg0_mcf26648ccf6fd93f,
      ResourceKey<? extends Registry<T>> arg1_mcf26648ccf6fd93f,
      Lifecycle arg2_mcf26648ccf6fd93f,
      boolean arg3_mcf26648ccf6fd93f
   ) {
      super(arg1_mcf26648ccf6fd93f, arg2_mcf26648ccf6fd93f, arg3_mcf26648ccf6fd93f);
      this.defaultKey = ResourceLocation.parse(arg0_mcf26648ccf6fd93f);
   }

   @Override
   public Optional<T> getOptional(@Nullable ResourceLocation arg0_m64734a431593ef02) {
      return Optional.ofNullable(super.getValue(arg0_m64734a431593ef02));
   }
}
