package net.minecraft.world.entity.monster.warden;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.Streams;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.Object2IntMap.Entry;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public class AngerManagement {
   @VisibleForTesting
   protected static final int CONVERSION_DELAY = 2;
   @VisibleForTesting
   protected static final int MAX_ANGER = 150;
   private static final int DEFAULT_ANGER_DECREASE = 1;
   private int conversionDelay = Mth.randomBetweenInclusive(RandomSource.create(), 0, 2);
   int highestAnger;
   private static final Codec<Pair<UUID, Integer>> SUSPECT_ANGER_PAIR = RecordCodecBuilder.create(
      arg0_m18eb049d70168c07 -> arg0_m18eb049d70168c07.group(
            UUIDUtil.CODEC.fieldOf("uuid").forGetter(Pair::getFirst), ExtraCodecs.NON_NEGATIVE_INT.fieldOf("anger").forGetter(Pair::getSecond)
         )
         .apply(arg0_m18eb049d70168c07, Pair::of)
   );
   private final Predicate<Entity> filter;
   @VisibleForTesting
   protected final ArrayList<Entity> suspects;
   private final AngerManagement.Sorter suspectSorter;
   @VisibleForTesting
   protected final Object2IntMap<Entity> angerBySuspect;
   @VisibleForTesting
   protected final Object2IntMap<UUID> angerByUuid;

   public Optional<LivingEntity> getActiveEntity() {
      return Optional.ofNullable(this.getTopSuspect())
         .filter(arg0_m9775f7e44fefbbd4 -> arg0_m9775f7e44fefbbd4 instanceof LivingEntity)
         .map(arg0_m2b6f473b3fabb05b -> (LivingEntity)arg0_m2b6f473b3fabb05b);
   }

   public void clearAnger(Entity arg0_mfaf004c6625cc4bf) {
      this.angerBySuspect.removeInt(arg0_mfaf004c6625cc4bf);
      this.suspects.remove(arg0_mfaf004c6625cc4bf);
      this.sortAndUpdateHighestAnger();
   }

   public static Codec<AngerManagement> codec(Predicate<Entity> arg0_ma88e6a01c4fc8055) {
      return RecordCodecBuilder.create(
         arg1_md0399054b5f792ba -> arg1_md0399054b5f792ba.group(
               SUSPECT_ANGER_PAIR.listOf().fieldOf("suspects").orElse(Collections.emptyList()).forGetter(AngerManagement::createUuidAngerPairs)
            )
            .apply(arg1_md0399054b5f792ba, arg1_mdc66ada6c20a1e49 -> new AngerManagement(arg0_ma88e6a01c4fc8055, arg1_mdc66ada6c20a1e49))
      );
   }

   private void convertFromUuids(ServerLevel arg0_m9955008a56831db8) {
      ObjectIterator<Entry<UUID>> local2_1_m9955008a56831db8 = this.angerByUuid.object2IntEntrySet().iterator();

      while (local2_1_m9955008a56831db8.hasNext()) {
         Entry<UUID> local3_2_m9955008a56831db8 = local2_1_m9955008a56831db8.next();
         int local4_3_m9955008a56831db8 = local3_2_m9955008a56831db8.getIntValue();
         Entity local5_4_m9955008a56831db8 = arg0_m9955008a56831db8.getEntity(local3_2_m9955008a56831db8.getKey());
         if (local5_4_m9955008a56831db8 != null) {
            this.angerBySuspect.put(local5_4_m9955008a56831db8, local4_3_m9955008a56831db8);
            this.suspects.add(local5_4_m9955008a56831db8);
            local2_1_m9955008a56831db8.remove();
         }
      }
   }

   public int getActiveAnger(@Nullable Entity arg0_mce2d372d7e7915b0) {
      return arg0_mce2d372d7e7915b0 == null ? this.highestAnger : this.angerBySuspect.getInt(arg0_mce2d372d7e7915b0);
   }

   @Nullable
   private Entity getTopSuspect() {
      return this.suspects.stream().filter(this.filter).findFirst().orElse(null);
   }

   public int increaseAnger(Entity arg0_m3678c52739aa0da1, int arg1_m3678c52739aa0da1) {
      boolean local3_3_m3678c52739aa0da1 = !this.angerBySuspect.containsKey(arg0_m3678c52739aa0da1);
      int local4_4_m3678c52739aa0da1 = this.angerBySuspect
         .computeInt(
            arg0_m3678c52739aa0da1,
            (arg1_m65979d102048017d, arg2_m65979d102048017d) -> Math.min(
               150, (arg2_m65979d102048017d == null ? 0 : arg2_m65979d102048017d) + arg1_m3678c52739aa0da1
            )
         );
      if (local3_3_m3678c52739aa0da1) {
         int local5_5_m3678c52739aa0da1 = this.angerByUuid.removeInt(arg0_m3678c52739aa0da1.getUUID());
         local4_4_m3678c52739aa0da1 += local5_5_m3678c52739aa0da1;
         this.angerBySuspect.put(arg0_m3678c52739aa0da1, local4_4_m3678c52739aa0da1);
         this.suspects.add(arg0_m3678c52739aa0da1);
      }

      this.sortAndUpdateHighestAnger();
      return local4_4_m3678c52739aa0da1;
   }

   private List<Pair<UUID, Integer>> createUuidAngerPairs() {
      return Streams.<Pair<UUID, Integer>>concat(
            this.suspects.stream().map(arg0_mc45f1aa1b2707164 -> Pair.of(arg0_mc45f1aa1b2707164.getUUID(), this.angerBySuspect.getInt(arg0_mc45f1aa1b2707164))),
            this.angerByUuid
               .object2IntEntrySet()
               .stream()
               .map(arg0_m2fb0914a4909fd0a -> Pair.of(arg0_m2fb0914a4909fd0a.getKey(), arg0_m2fb0914a4909fd0a.getIntValue()))
         )
         .collect(Collectors.toList());
   }

   public void tick(ServerLevel arg0_m1420fe9a67d604d7, Predicate<Entity> arg1_m1420fe9a67d604d7) {
      this.conversionDelay--;
      if (this.conversionDelay <= 0) {
         this.convertFromUuids(arg0_m1420fe9a67d604d7);
         this.conversionDelay = 2;
      }

      ObjectIterator<Entry<UUID>> local3_2_m1420fe9a67d604d7 = this.angerByUuid.object2IntEntrySet().iterator();

      while (local3_2_m1420fe9a67d604d7.hasNext()) {
         Entry<UUID> local4_3_m1420fe9a67d604d7 = local3_2_m1420fe9a67d604d7.next();
         int local5_4_m1420fe9a67d604d7 = local4_3_m1420fe9a67d604d7.getIntValue();
         if (local5_4_m1420fe9a67d604d7 <= 1) {
            local3_2_m1420fe9a67d604d7.remove();
         } else {
            local4_3_m1420fe9a67d604d7.setValue(local5_4_m1420fe9a67d604d7 - 1);
         }
      }

      ObjectIterator<Entry<Entity>> local4_8_m1420fe9a67d604d7 = this.angerBySuspect.object2IntEntrySet().iterator();

      while (local4_8_m1420fe9a67d604d7.hasNext()) {
         Entry<Entity> local5_9_m1420fe9a67d604d7 = local4_8_m1420fe9a67d604d7.next();
         int local6_10_m1420fe9a67d604d7 = local5_9_m1420fe9a67d604d7.getIntValue();
         Entity local7_11_m1420fe9a67d604d7 = local5_9_m1420fe9a67d604d7.getKey();
         Entity.RemovalReason local8_12_m1420fe9a67d604d7 = local7_11_m1420fe9a67d604d7.getRemovalReason();
         if (local6_10_m1420fe9a67d604d7 > 1 && arg1_m1420fe9a67d604d7.test(local7_11_m1420fe9a67d604d7) && local8_12_m1420fe9a67d604d7 == null) {
            local5_9_m1420fe9a67d604d7.setValue(local6_10_m1420fe9a67d604d7 - 1);
         } else {
            this.suspects.remove(local7_11_m1420fe9a67d604d7);
            local4_8_m1420fe9a67d604d7.remove();
            if (local6_10_m1420fe9a67d604d7 > 1 && local8_12_m1420fe9a67d604d7 != null) {
               switch (local8_12_m1420fe9a67d604d7) {
                  case CHANGED_DIMENSION:
                  case UNLOADED_TO_CHUNK:
                  case UNLOADED_WITH_PLAYER:
                     this.angerByUuid.put(local7_11_m1420fe9a67d604d7.getUUID(), local6_10_m1420fe9a67d604d7 - 1);
               }
            }
         }
      }

      this.sortAndUpdateHighestAnger();
   }

   public AngerManagement(Predicate<Entity> arg0_m43c92aa06007e9f4, List<Pair<UUID, Integer>> arg1_m43c92aa06007e9f4) {
      this.filter = arg0_m43c92aa06007e9f4;
      this.suspects = new ArrayList<>();
      this.suspectSorter = new AngerManagement.Sorter(this);
      this.angerBySuspect = new Object2IntOpenHashMap<>();
      this.angerByUuid = new Object2IntOpenHashMap<>(arg1_m43c92aa06007e9f4.size());
      arg1_m43c92aa06007e9f4.forEach(arg0_m87496f10e850ecb0 -> this.angerByUuid.put(arg0_m87496f10e850ecb0.getFirst(), arg0_m87496f10e850ecb0.getSecond()));
   }

   private void sortAndUpdateHighestAnger() {
      this.highestAnger = 0;
      this.suspects.sort(this.suspectSorter);
      if (this.suspects.size() == 1) {
         this.highestAnger = this.angerBySuspect.getInt(this.suspects.get(0));
      }
   }

   @VisibleForTesting
   protected record Sorter(AngerManagement angerManagement) implements Comparator<Entity> {
      public int compare(Entity arg0_m42fe5e9317a86839, Entity arg1_m42fe5e9317a86839) {
         if (arg0_m42fe5e9317a86839.equals(arg1_m42fe5e9317a86839)) {
            return 0;
         } else {
            int local3_2_m42fe5e9317a86839 = this.angerManagement.angerBySuspect.getOrDefault(arg0_m42fe5e9317a86839, 0);
            int local4_3_m42fe5e9317a86839 = this.angerManagement.angerBySuspect.getOrDefault(arg1_m42fe5e9317a86839, 0);
            this.angerManagement.highestAnger = Math.max(this.angerManagement.highestAnger, Math.max(local3_2_m42fe5e9317a86839, local4_3_m42fe5e9317a86839));
            boolean local5_4_m42fe5e9317a86839 = AngerLevel.byAnger(local3_2_m42fe5e9317a86839).isAngry();
            boolean local6_5_m42fe5e9317a86839 = AngerLevel.byAnger(local4_3_m42fe5e9317a86839).isAngry();
            if (local5_4_m42fe5e9317a86839 != local6_5_m42fe5e9317a86839) {
               return local5_4_m42fe5e9317a86839 ? -1 : 1;
            } else {
               boolean local7_9_m42fe5e9317a86839 = arg0_m42fe5e9317a86839 instanceof Player;
               boolean local8_10_m42fe5e9317a86839 = arg1_m42fe5e9317a86839 instanceof Player;
               if (local7_9_m42fe5e9317a86839 != local8_10_m42fe5e9317a86839) {
                  return local7_9_m42fe5e9317a86839 ? -1 : 1;
               } else {
                  return Integer.compare(local4_3_m42fe5e9317a86839, local3_2_m42fe5e9317a86839);
               }
            }
         }
      }
   }
}
