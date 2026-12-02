package net.minecraft.core;

import com.mojang.serialization.DynamicOps;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.nbt.Tag;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.RegistryDataLoader;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.RegistryLayer;
import net.minecraft.server.packs.repository.KnownPack;

public class RegistrySynchronization {
   private static final Set<ResourceKey<? extends Registry<?>>> NETWORKABLE_REGISTRIES = RegistryDataLoader.SYNCHRONIZED_REGISTRIES
      .stream()
      .map(RegistryDataLoader.RegistryData::key)
      .collect(Collectors.toUnmodifiableSet());

   public static void packRegistries(
      DynamicOps<Tag> arg0_mbd90457ab122be61,
      RegistryAccess arg1_mbd90457ab122be61,
      Set<KnownPack> arg2_mbd90457ab122be61,
      BiConsumer<ResourceKey<? extends Registry<?>>, List<RegistrySynchronization.PackedRegistryEntry>> arg3_mbd90457ab122be61
   ) {
      RegistryDataLoader.SYNCHRONIZED_REGISTRIES
         .forEach(
            arg4_m0f828ef85190d6b5 -> packRegistry(
               arg0_mbd90457ab122be61,
               (RegistryDataLoader.RegistryData<?>)arg4_m0f828ef85190d6b5,
               arg1_mbd90457ab122be61,
               arg2_mbd90457ab122be61,
               arg3_mbd90457ab122be61
            )
         );
   }

   private static <T> void packRegistry(
      DynamicOps<Tag> arg0_m211c04bb34a5c32a,
      RegistryDataLoader.RegistryData<T> arg1_m211c04bb34a5c32a,
      RegistryAccess arg2_m211c04bb34a5c32a,
      Set<KnownPack> arg3_m211c04bb34a5c32a,
      BiConsumer<ResourceKey<? extends Registry<?>>, List<RegistrySynchronization.PackedRegistryEntry>> arg4_m211c04bb34a5c32a
   ) {
      arg2_m211c04bb34a5c32a.lookup(arg1_m211c04bb34a5c32a.key())
         .ifPresent(
            arg4_mf7a4f62e96774014 -> {
               List<RegistrySynchronization.PackedRegistryEntry> local5_1_mf7a4f62e96774014 = new ArrayList<>(arg4_mf7a4f62e96774014.size());
               arg4_mf7a4f62e96774014.listElements()
                  .forEach(
                     arg5_m43f1f137866e0bac -> {
                        boolean local6_1_m43f1f137866e0bac = arg4_mf7a4f62e96774014.registrationInfo(arg5_m43f1f137866e0bac.key())
                           .flatMap(RegistrationInfo::knownPackInfo)
                           .filter(arg3_m211c04bb34a5c32a::contains)
                           .isPresent();
                        Optional<Tag> local7_2_m43f1f137866e0bac;
                        if (local6_1_m43f1f137866e0bac) {
                           local7_2_m43f1f137866e0bac = Optional.empty();
                        } else {
                           Tag local8_4_m43f1f137866e0bac = arg1_m211c04bb34a5c32a.elementCodec()
                              .encodeStart(arg0_m211c04bb34a5c32a, arg5_m43f1f137866e0bac.value())
                              .getOrThrow(
                                 arg1_m2fc60c3b1091259d -> new IllegalArgumentException(
                                    "Failed to serialize " + arg5_m43f1f137866e0bac.key() + ": " + arg1_m2fc60c3b1091259d
                                 )
                              );
                           local7_2_m43f1f137866e0bac = Optional.of(local8_4_m43f1f137866e0bac);
                        }

                        local5_1_mf7a4f62e96774014.add(
                           new RegistrySynchronization.PackedRegistryEntry(arg5_m43f1f137866e0bac.key().location(), local7_2_m43f1f137866e0bac)
                        );
                     }
                  );
               arg4_m211c04bb34a5c32a.accept(arg4_mf7a4f62e96774014.key(), local5_1_mf7a4f62e96774014);
            }
         );
   }

   public static Stream<RegistryAccess.RegistryEntry<?>> networkedRegistries(LayeredRegistryAccess<RegistryLayer> arg0_m17a88db536469139) {
      return ownedNetworkableRegistries(arg0_m17a88db536469139.getAccessFrom(RegistryLayer.WORLDGEN));
   }

   public static Stream<RegistryAccess.RegistryEntry<?>> networkSafeRegistries(LayeredRegistryAccess<RegistryLayer> arg0_m1ee2abe160128466) {
      Stream<RegistryAccess.RegistryEntry<?>> local1_1_m1ee2abe160128466 = arg0_m1ee2abe160128466.getLayer(RegistryLayer.STATIC).registries();
      Stream<RegistryAccess.RegistryEntry<?>> local2_2_m1ee2abe160128466 = networkedRegistries(arg0_m1ee2abe160128466);
      return Stream.concat(local2_2_m1ee2abe160128466, local1_1_m1ee2abe160128466);
   }

   private static Stream<RegistryAccess.RegistryEntry<?>> ownedNetworkableRegistries(RegistryAccess arg0_mde93526468a86a2d) {
      return arg0_mde93526468a86a2d.registries().filter(arg0_m3a81cf7312dc2704 -> isNetworkable(arg0_m3a81cf7312dc2704.key()));
   }

   public static boolean isNetworkable(ResourceKey<? extends Registry<?>> arg0_mffb06b70435dc126) {
      return NETWORKABLE_REGISTRIES.contains(arg0_mffb06b70435dc126);
   }

   public record PackedRegistryEntry(ResourceLocation id, Optional<Tag> data) {
      public static final StreamCodec<ByteBuf, RegistrySynchronization.PackedRegistryEntry> STREAM_CODEC = StreamCodec.composite(
         ResourceLocation.STREAM_CODEC,
         RegistrySynchronization.PackedRegistryEntry::id,
         ByteBufCodecs.TAG.apply(ByteBufCodecs::optional),
         RegistrySynchronization.PackedRegistryEntry::data,
         RegistrySynchronization.PackedRegistryEntry::new
      );
   }
}
