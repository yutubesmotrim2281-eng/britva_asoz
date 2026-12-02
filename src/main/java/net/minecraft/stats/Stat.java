package net.minecraft.stats;

import java.util.Objects;
import javax.annotation.Nullable;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;

public class Stat<T> extends ObjectiveCriteria {
   public static final StreamCodec<RegistryFriendlyByteBuf, Stat<?>> STREAM_CODEC = ByteBufCodecs.registry(Registries.STAT_TYPE)
      .dispatch(Stat::getType, StatType::streamCodec);
   private final StatFormatter formatter;
   private final T value;
   private final StatType<T> type;

   @Override
   public String toString() {
      return "Stat{name=" + this.getName() + ", formatter=" + this.formatter + "}";
   }

   @Override
   public boolean equals(Object arg0_me04c4441d1860268) {
      return this == arg0_me04c4441d1860268
         || arg0_me04c4441d1860268 instanceof Stat && Objects.equals(this.getName(), ((Stat)arg0_me04c4441d1860268).getName());
   }

   public T getValue() {
      return this.value;
   }

   public static <T> String buildName(StatType<T> arg0_md9bec9117a0fe29a, T arg1_md9bec9117a0fe29a) {
      return locationToKey(BuiltInRegistries.STAT_TYPE.getKey(arg0_md9bec9117a0fe29a))
         + ":"
         + locationToKey(arg0_md9bec9117a0fe29a.getRegistry().getKey(arg1_md9bec9117a0fe29a));
   }

   @Override
   public int hashCode() {
      return this.getName().hashCode();
   }

   protected Stat(StatType<T> arg0_m4601dc6fe1405408, T arg1_m4601dc6fe1405408, StatFormatter arg2_m4601dc6fe1405408) {
      super(buildName(arg0_m4601dc6fe1405408, arg1_m4601dc6fe1405408));
      this.type = arg0_m4601dc6fe1405408;
      this.formatter = arg2_m4601dc6fe1405408;
      this.value = arg1_m4601dc6fe1405408;
   }

   public String format(int arg0_mf719b350987f879b) {
      return this.formatter.format(arg0_mf719b350987f879b);
   }

   private static <T> String locationToKey(@Nullable ResourceLocation arg0_md718204c35a1dc1f) {
      return arg0_md718204c35a1dc1f.toString().replace(':', '.');
   }

   public StatType<T> getType() {
      return this.type;
   }
}
