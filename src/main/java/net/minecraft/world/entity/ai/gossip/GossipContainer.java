package net.minecraft.world.entity.ai.gossip;

import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.Object2IntMap.Entry;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.DoublePredicate;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.core.UUIDUtil;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.RandomSource;
import org.slf4j.Logger;
import net.minecraft.util.VisibleForDebug;

public class GossipContainer {
   private static final Logger LOGGER = LogUtils.getLogger();
   public static final int DISCARD_THRESHOLD = 2;
   private final Map<UUID, GossipContainer.EntityGossips> gossips = Maps.newHashMap();

   private static int mergeValuesForTransfer(int arg0_mea851889ea6db1aa, int arg1_mea851889ea6db1aa) {
      return Math.max(arg0_mea851889ea6db1aa, arg1_mea851889ea6db1aa);
   }

   @net.minecraft.util.VisibleForDebug
   public Map<UUID, Object2IntMap<GossipType>> getGossipEntries() {
      Map<UUID, Object2IntMap<GossipType>> local1_1_md4481094ff1cb6c3 = Maps.newHashMap();
      this.gossips.keySet().forEach(arg1_m755617c89f2b21e0 -> {
         GossipContainer.EntityGossips local3_1_m755617c89f2b21e0 = this.gossips.get(arg1_m755617c89f2b21e0);
         local1_1_md4481094ff1cb6c3.put(arg1_m755617c89f2b21e0, local3_1_m755617c89f2b21e0.entries);
      });
      return local1_1_md4481094ff1cb6c3;
   }

   public void remove(UUID arg0_mcd96d213c7a22626, GossipType arg1_mcd96d213c7a22626) {
      GossipContainer.EntityGossips local3_1_mcd96d213c7a22626 = this.gossips.get(arg0_mcd96d213c7a22626);
      if (local3_1_mcd96d213c7a22626 != null) {
         local3_1_mcd96d213c7a22626.remove(arg1_mcd96d213c7a22626);
         if (local3_1_mcd96d213c7a22626.isEmpty()) {
            this.gossips.remove(arg0_mcd96d213c7a22626);
         }
      }
   }

   public <T> T store(DynamicOps<T> arg0_m6b7354fb36b25a1f) {
      return GossipContainer.GossipEntry.LIST_CODEC
         .encodeStart(arg0_m6b7354fb36b25a1f, this.unpack().toList())
         .resultOrPartial(arg0_me2a4237ae940e383 -> LOGGER.warn("Failed to serialize gossips: {}", arg0_me2a4237ae940e383))
         .orElseGet(arg0_m6b7354fb36b25a1f::emptyList);
   }

   private GossipContainer.EntityGossips getOrCreate(UUID arg0_m2f933925e26f8db9) {
      return this.gossips.computeIfAbsent(arg0_m2f933925e26f8db9, arg0_m07208c29497403d2 -> new GossipContainer.EntityGossips());
   }

   public void update(Dynamic<?> arg0_m3a248686f65307d1) {
      GossipContainer.GossipEntry.LIST_CODEC
         .decode(arg0_m3a248686f65307d1)
         .resultOrPartial(arg0_mafd04b2d8a099b83 -> LOGGER.warn("Failed to deserialize gossips: {}", arg0_mafd04b2d8a099b83))
         .stream()
         .flatMap(arg0_m3a650888223c32a3 -> arg0_m3a650888223c32a3.getFirst().stream())
         .forEach(
            arg0_m146b39d26641db1e -> this.getOrCreate(arg0_m146b39d26641db1e.target).entries.put(arg0_m146b39d26641db1e.type, arg0_m146b39d26641db1e.value)
         );
   }

   public void add(UUID arg0_m478aa2147dbfc1d3, GossipType arg1_m478aa2147dbfc1d3, int arg2_m478aa2147dbfc1d3) {
      GossipContainer.EntityGossips local4_1_m478aa2147dbfc1d3 = this.getOrCreate(arg0_m478aa2147dbfc1d3);
      local4_1_m478aa2147dbfc1d3.entries
         .mergeInt(
            arg1_m478aa2147dbfc1d3,
            arg2_m478aa2147dbfc1d3,
            (arg1_mf78d52c869ba06ae, arg2_mf78d52c869ba06ae) -> this.mergeValuesForAddition(
               arg1_m478aa2147dbfc1d3, arg1_mf78d52c869ba06ae, arg2_mf78d52c869ba06ae
            )
         );
      local4_1_m478aa2147dbfc1d3.makeSureValueIsntTooLowOrTooHigh(arg1_m478aa2147dbfc1d3);
      if (local4_1_m478aa2147dbfc1d3.isEmpty()) {
         this.gossips.remove(arg0_m478aa2147dbfc1d3);
      }
   }

   public void decay() {
      Iterator<GossipContainer.EntityGossips> local1_1_m6ca04af38655b878 = this.gossips.values().iterator();

      while (local1_1_m6ca04af38655b878.hasNext()) {
         GossipContainer.EntityGossips local2_2_m6ca04af38655b878 = local1_1_m6ca04af38655b878.next();
         local2_2_m6ca04af38655b878.decay();
         if (local2_2_m6ca04af38655b878.isEmpty()) {
            local1_1_m6ca04af38655b878.remove();
         }
      }
   }

   private Collection<GossipContainer.GossipEntry> selectGossipsForTransfer(RandomSource arg0_m31ad615f30e91e15, int arg1_m31ad615f30e91e15) {
      List<GossipContainer.GossipEntry> local3_1_m31ad615f30e91e15 = this.unpack().toList();
      if (local3_1_m31ad615f30e91e15.isEmpty()) {
         return Collections.emptyList();
      }

      int[] local4_3_m31ad615f30e91e15 = new int[local3_1_m31ad615f30e91e15.size()];
      int local5_4_m31ad615f30e91e15 = 0;

      for (int local6_5_m31ad615f30e91e15 = 0; local6_5_m31ad615f30e91e15 < local3_1_m31ad615f30e91e15.size(); local6_5_m31ad615f30e91e15++) {
         GossipContainer.GossipEntry local7_6_m31ad615f30e91e15 = local3_1_m31ad615f30e91e15.get(local6_5_m31ad615f30e91e15);
         local5_4_m31ad615f30e91e15 += Math.abs(local7_6_m31ad615f30e91e15.weightedValue());
         local4_3_m31ad615f30e91e15[local6_5_m31ad615f30e91e15] = local5_4_m31ad615f30e91e15 - 1;
      }

      Set<GossipContainer.GossipEntry> local6_9_m31ad615f30e91e15 = Sets.newIdentityHashSet();

      for (int local7_10_m31ad615f30e91e15 = 0; local7_10_m31ad615f30e91e15 < arg1_m31ad615f30e91e15; local7_10_m31ad615f30e91e15++) {
         int local8_11_m31ad615f30e91e15 = arg0_m31ad615f30e91e15.nextInt(local5_4_m31ad615f30e91e15);
         int local9_12_m31ad615f30e91e15 = Arrays.binarySearch(local4_3_m31ad615f30e91e15, local8_11_m31ad615f30e91e15);
         local6_9_m31ad615f30e91e15.add(
            local3_1_m31ad615f30e91e15.get(local9_12_m31ad615f30e91e15 < 0 ? -local9_12_m31ad615f30e91e15 - 1 : local9_12_m31ad615f30e91e15)
         );
      }

      return local6_9_m31ad615f30e91e15;
   }

   public int getReputation(UUID arg0_m19a882761726fc42, Predicate<GossipType> arg1_m19a882761726fc42) {
      GossipContainer.EntityGossips local3_1_m19a882761726fc42 = this.gossips.get(arg0_m19a882761726fc42);
      return local3_1_m19a882761726fc42 != null ? local3_1_m19a882761726fc42.weightedValue(arg1_m19a882761726fc42) : 0;
   }

   public long getCountForType(GossipType arg0_m95154817e3283490, DoublePredicate arg1_m95154817e3283490) {
      return this.gossips
         .values()
         .stream()
         .filter(
            arg2_m7c823c50ac6cbf66 -> arg1_m95154817e3283490.test(
               arg2_m7c823c50ac6cbf66.entries.getOrDefault(arg0_m95154817e3283490, 0) * arg0_m95154817e3283490.weight
            )
         )
         .count();
   }

   public void remove(GossipType arg0_mb61e2df9b0d1aaea) {
      Iterator<GossipContainer.EntityGossips> local2_1_mb61e2df9b0d1aaea = this.gossips.values().iterator();

      while (local2_1_mb61e2df9b0d1aaea.hasNext()) {
         GossipContainer.EntityGossips local3_2_mb61e2df9b0d1aaea = local2_1_mb61e2df9b0d1aaea.next();
         local3_2_mb61e2df9b0d1aaea.remove(arg0_mb61e2df9b0d1aaea);
         if (local3_2_mb61e2df9b0d1aaea.isEmpty()) {
            local2_1_mb61e2df9b0d1aaea.remove();
         }
      }
   }

   public void remove(UUID arg0_me2bf3e58bab09be8, GossipType arg1_me2bf3e58bab09be8, int arg2_me2bf3e58bab09be8) {
      this.add(arg0_me2bf3e58bab09be8, arg1_me2bf3e58bab09be8, -arg2_me2bf3e58bab09be8);
   }

   private int mergeValuesForAddition(GossipType arg0_mf4ab8d244d2a2cd0, int arg1_mf4ab8d244d2a2cd0, int arg2_mf4ab8d244d2a2cd0) {
      int local4_1_mf4ab8d244d2a2cd0 = arg1_mf4ab8d244d2a2cd0 + arg2_mf4ab8d244d2a2cd0;
      return local4_1_mf4ab8d244d2a2cd0 > arg0_mf4ab8d244d2a2cd0.max
         ? Math.max(arg0_mf4ab8d244d2a2cd0.max, arg1_mf4ab8d244d2a2cd0)
         : local4_1_mf4ab8d244d2a2cd0;
   }

   private Stream<GossipContainer.GossipEntry> unpack() {
      return this.gossips.entrySet().stream().flatMap(arg0_m649e4657754afe0f -> arg0_m649e4657754afe0f.getValue().unpack(arg0_m649e4657754afe0f.getKey()));
   }

   public void transferFrom(GossipContainer arg0_m3f35f035dbfb7d15, RandomSource arg1_m3f35f035dbfb7d15, int arg2_m3f35f035dbfb7d15) {
      Collection<GossipContainer.GossipEntry> local4_1_m3f35f035dbfb7d15 = arg0_m3f35f035dbfb7d15.selectGossipsForTransfer(
         arg1_m3f35f035dbfb7d15, arg2_m3f35f035dbfb7d15
      );
      local4_1_m3f35f035dbfb7d15.forEach(
         arg0_m157a7c714a38131b -> {
            int local2_1_m157a7c714a38131b = arg0_m157a7c714a38131b.value - arg0_m157a7c714a38131b.type.decayPerTransfer;
            if (local2_1_m157a7c714a38131b >= 2) {
               this.getOrCreate(arg0_m157a7c714a38131b.target)
                  .entries
                  .mergeInt(arg0_m157a7c714a38131b.type, local2_1_m157a7c714a38131b, GossipContainer::mergeValuesForTransfer);
            }
         }
      );
   }

   static class EntityGossips {
      final Object2IntMap<GossipType> entries = new Object2IntOpenHashMap<>();

      public void makeSureValueIsntTooLowOrTooHigh(GossipType arg0_ma07ca1d2272795ed) {
         int local2_1_ma07ca1d2272795ed = this.entries.getInt(arg0_ma07ca1d2272795ed);
         if (local2_1_ma07ca1d2272795ed > arg0_ma07ca1d2272795ed.max) {
            this.entries.put(arg0_ma07ca1d2272795ed, arg0_ma07ca1d2272795ed.max);
         }

         if (local2_1_ma07ca1d2272795ed < 2) {
            this.remove(arg0_ma07ca1d2272795ed);
         }
      }

      public int weightedValue(Predicate<GossipType> arg0_mfe96733c34d3a1e3) {
         return this.entries
            .object2IntEntrySet()
            .stream()
            .filter(arg1_mfc43bded9f8151e4 -> arg0_mfe96733c34d3a1e3.test(arg1_mfc43bded9f8151e4.getKey()))
            .mapToInt(arg0_m8fe280eb1a79eea4 -> arg0_m8fe280eb1a79eea4.getIntValue() * arg0_m8fe280eb1a79eea4.getKey().weight)
            .sum();
      }

      public boolean isEmpty() {
         return this.entries.isEmpty();
      }

      public Stream<GossipContainer.GossipEntry> unpack(UUID arg0_m3d4bb16d9bc13640) {
         return this.entries
            .object2IntEntrySet()
            .stream()
            .map(
               arg1_m7a139a34b76bb9a3 -> new GossipContainer.GossipEntry(
                  arg0_m3d4bb16d9bc13640, arg1_m7a139a34b76bb9a3.getKey(), arg1_m7a139a34b76bb9a3.getIntValue()
               )
            );
      }

      public void remove(GossipType arg0_mcd82c4c9a9c2a7fb) {
         this.entries.removeInt(arg0_mcd82c4c9a9c2a7fb);
      }

      public void decay() {
         ObjectIterator<Entry<GossipType>> local1_1_m14a16140ea28233d = this.entries.object2IntEntrySet().iterator();

         while (local1_1_m14a16140ea28233d.hasNext()) {
            Entry<GossipType> local2_2_m14a16140ea28233d = local1_1_m14a16140ea28233d.next();
            int local3_3_m14a16140ea28233d = local2_2_m14a16140ea28233d.getIntValue() - local2_2_m14a16140ea28233d.getKey().decayPerDay;
            if (local3_3_m14a16140ea28233d < 2) {
               local1_1_m14a16140ea28233d.remove();
            } else {
               local2_2_m14a16140ea28233d.setValue(local3_3_m14a16140ea28233d);
            }
         }
      }
   }

   record GossipEntry(UUID target, GossipType type, int value) {
      public static final Codec<GossipContainer.GossipEntry> CODEC = RecordCodecBuilder.create(
         arg0_m41da0d030fb692f4 -> arg0_m41da0d030fb692f4.group(
               UUIDUtil.CODEC.fieldOf("Target").forGetter(GossipContainer.GossipEntry::target),
               GossipType.CODEC.fieldOf("Type").forGetter(GossipContainer.GossipEntry::type),
               ExtraCodecs.POSITIVE_INT.fieldOf("Value").forGetter(GossipContainer.GossipEntry::value)
            )
            .apply(arg0_m41da0d030fb692f4, GossipContainer.GossipEntry::new)
      );
      public static final Codec<List<GossipContainer.GossipEntry>> LIST_CODEC = CODEC.listOf();

      public int weightedValue() {
         return this.value * this.type.weight;
      }
   }
}
