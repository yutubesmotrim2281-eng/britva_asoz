package net.minecraft.world.entity.ai;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.google.common.collect.ImmutableList.Builder;
import com.mojang.datafixers.util.Pair;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.MapLike;
import com.mojang.serialization.RecordBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.Supplier;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import net.minecraft.world.entity.ai.memory.ExpirableValue;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.ai.sensing.SensorType;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.entity.schedule.Schedule;
import org.apache.commons.lang3.mutable.MutableObject;
import org.slf4j.Logger;
import net.minecraft.util.VisibleForDebug;

public class Brain<E extends LivingEntity> {
   static final Logger LOGGER = LogUtils.getLogger();
   private final Supplier<Codec<Brain<E>>> codec;
   private static final int SCHEDULE_UPDATE_DELAY = 20;
   private final Map<MemoryModuleType<?>, Optional<? extends ExpirableValue<?>>> memories = Maps.newHashMap();
   private final Map<SensorType<? extends Sensor<? super E>>, Sensor<? super E>> sensors = Maps.newLinkedHashMap();
   private final Map<Integer, Map<Activity, Set<BehaviorControl<? super E>>>> availableBehaviorsByPriority = Maps.newTreeMap();
   private Schedule schedule = Schedule.EMPTY;
   private final Map<Activity, Set<Pair<MemoryModuleType<?>, MemoryStatus>>> activityRequirements = Maps.newHashMap();
   private final Map<Activity, Set<MemoryModuleType<?>>> activityMemoriesToEraseWhenStopped = Maps.newHashMap();
   private Set<Activity> coreActivities = Sets.newHashSet();
   private final Set<Activity> activeActivities = Sets.newHashSet();
   private Activity defaultActivity = Activity.IDLE;
   private long lastScheduleUpdate = -9999L;

   private boolean isEmptyCollection(Object arg0_m57fd33ae10df22c1) {
      return arg0_m57fd33ae10df22c1 instanceof Collection && ((Collection)arg0_m57fd33ae10df22c1).isEmpty();
   }

   public static <E extends LivingEntity> Codec<Brain<E>> codec(
      final Collection<? extends MemoryModuleType<?>> arg0_m987c34d19f77877b,
      final Collection<? extends SensorType<? extends Sensor<? super E>>> arg1_m987c34d19f77877b
   ) {
      final MutableObject<Codec<Brain<E>>> local2_1_m987c34d19f77877b = new MutableObject<>();
      local2_1_m987c34d19f77877b.setValue(
         (new MapCodec<Brain<E>>() {
               @Override
               public <T> DataResult<Brain<E>> decode(DynamicOps<T> var1, MapLike<T> var2) {
                  MutableObject<DataResult<Builder<Brain.MemoryValue<?>>>> var3 = new MutableObject<>(DataResult.success(ImmutableList.builder()));
                  var2.entries().forEach(var3x -> {
                     com.mojang.serialization.DataResult<net.minecraft.world.entity.ai.memory.MemoryModuleType<?>> var4x = BuiltInRegistries.MEMORY_MODULE_TYPE.byNameCodec().parse(var1, var3x.getFirst());
                     DataResult<? extends Brain.MemoryValue<?>> var5 = var4x.flatMap(var3xx -> this.captureRead(var3xx, var1, (T)var3x.getSecond()));
                     var3.setValue(var3.getValue().apply2(Builder::add, var5));
                  });
                  ImmutableList<Brain.MemoryValue<?>> var4 = var3.getValue().resultOrPartial(Brain.LOGGER::error).map(Builder::build).orElseGet(ImmutableList::of);
                  return DataResult.success(new Brain<>(arg0_m987c34d19f77877b, arg1_m987c34d19f77877b, var4, local2_1_m987c34d19f77877b::getValue));
               }

               public <T> RecordBuilder<T> encode(Brain<E> var1, DynamicOps<T> var2, RecordBuilder<T> var3) {
                  var1.memories().forEach(var2x -> var2x.serialize(var2, var3));
                  return var3;
               }

               @Override
               public <T> Stream<T> keys(DynamicOps<T> var1) {
                  return arg0_m987c34d19f77877b.stream()
                     .flatMap(var0 -> var0.getCodec().map(var1x -> BuiltInRegistries.MEMORY_MODULE_TYPE.getKey((MemoryModuleType<?>)var0)).stream())
                     .map(var1x -> (T)var1.createString(var1x.toString()));
               }

               private <T, U> DataResult<Brain.MemoryValue<U>> captureRead(MemoryModuleType<U> var1, DynamicOps<T> var2, T var3) {
                  return var1.getCodec()
                     .map(DataResult::success)
                     .orElseGet(() -> DataResult.error(() -> "No codec for memory: " + var1))
                     .<ExpirableValue<U>>flatMap(var2x -> var2x.parse(var2, var3))
                     .map(var1x -> new Brain.MemoryValue<>(var1, Optional.of((ExpirableValue<U>)var1x)));
               }
            })
            .fieldOf("memories")
            .codec()
      );
      return local2_1_m987c34d19f77877b.getValue();
   }

   public boolean isActive(Activity arg0_m4fa291fd033c6cdc) {
      return this.activeActivities.contains(arg0_m4fa291fd033c6cdc);
   }

   <U> void setMemoryInternal(MemoryModuleType<U> arg0_m071ac02eadcb15d4, Optional<? extends ExpirableValue<?>> arg1_m071ac02eadcb15d4) {
      if (this.memories.containsKey(arg0_m071ac02eadcb15d4)) {
         if (arg1_m071ac02eadcb15d4.isPresent() && this.isEmptyCollection(arg1_m071ac02eadcb15d4.get().getValue())) {
            this.eraseMemory(arg0_m071ac02eadcb15d4);
         } else {
            this.memories.put(arg0_m071ac02eadcb15d4, arg1_m071ac02eadcb15d4);
         }
      }
   }

   @Deprecated
   @net.minecraft.util.VisibleForDebug
   public Map<MemoryModuleType<?>, Optional<? extends ExpirableValue<?>>> getMemories() {
      return this.memories;
   }

   public <U> void setMemory(MemoryModuleType<U> arg0_m6086adf502484d57, @Nullable U arg1_m6086adf502484d57) {
      this.setMemory(arg0_m6086adf502484d57, Optional.ofNullable(arg1_m6086adf502484d57));
   }

   public void setActiveActivityToFirstValid(List<Activity> arg0_mb0d39fd197bf0da9) {
      for (Activity local3_2_mb0d39fd197bf0da9 : arg0_mb0d39fd197bf0da9) {
         if (this.activityRequirementsAreMet(local3_2_mb0d39fd197bf0da9)) {
            this.setActiveActivity(local3_2_mb0d39fd197bf0da9);
            break;
         }
      }
   }

   public void setCoreActivities(Set<Activity> arg0_mc163a4acc4e80536) {
      this.coreActivities = arg0_mc163a4acc4e80536;
   }

   public void setSchedule(Schedule arg0_m1474e42c0e7d8561) {
      this.schedule = arg0_m1474e42c0e7d8561;
   }

   public void tick(ServerLevel arg0_ma0aaf713d940eb7c, E arg1_ma0aaf713d940eb7c) {
      this.forgetOutdatedMemories();
      this.tickSensors(arg0_ma0aaf713d940eb7c, arg1_ma0aaf713d940eb7c);
      this.startEachNonRunningBehavior(arg0_ma0aaf713d940eb7c, arg1_ma0aaf713d940eb7c);
      this.tickEachRunningBehavior(arg0_ma0aaf713d940eb7c, arg1_ma0aaf713d940eb7c);
   }

   @Deprecated
   @net.minecraft.util.VisibleForDebug
   public Set<Activity> getActiveActivities() {
      return this.activeActivities;
   }

   public void updateActivityFromSchedule(long arg0_m926cc2073a34cd13, long arg1_m926cc2073a34cd13) {
      if (arg1_m926cc2073a34cd13 - this.lastScheduleUpdate > 20L) {
         this.lastScheduleUpdate = arg1_m926cc2073a34cd13;
         Activity local5_1_m926cc2073a34cd13 = this.getSchedule().getActivityAt((int)(arg0_m926cc2073a34cd13 % 24000L));
         if (!this.activeActivities.contains(local5_1_m926cc2073a34cd13)) {
            this.setActiveActivityIfPossible(local5_1_m926cc2073a34cd13);
         }
      }
   }

   @VisibleForTesting
   public void removeAllBehaviors() {
      this.availableBehaviorsByPriority.clear();
   }

   public void addActivityAndRemoveMemoriesWhenStopped(
      Activity arg0_mae79da967beab1a2,
      ImmutableList<? extends Pair<Integer, ? extends BehaviorControl<? super E>>> arg1_mae79da967beab1a2,
      Set<Pair<MemoryModuleType<?>, MemoryStatus>> arg2_mae79da967beab1a2,
      Set<MemoryModuleType<?>> arg3_mae79da967beab1a2
   ) {
      this.activityRequirements.put(arg0_mae79da967beab1a2, arg2_mae79da967beab1a2);
      if (!arg3_mae79da967beab1a2.isEmpty()) {
         this.activityMemoriesToEraseWhenStopped.put(arg0_mae79da967beab1a2, arg3_mae79da967beab1a2);
      }

      for (Pair<Integer, ? extends BehaviorControl<? super E>> local6_3_mae79da967beab1a2 : arg1_mae79da967beab1a2) {
         this.availableBehaviorsByPriority
            .computeIfAbsent(local6_3_mae79da967beab1a2.getFirst(), arg0_mb35457e5473128e8 -> Maps.newHashMap())
            .computeIfAbsent(arg0_mae79da967beab1a2, arg0_m96efa94c691ad6f8 -> Sets.newLinkedHashSet())
            .add((BehaviorControl<? super E>)local6_3_mae79da967beab1a2.getSecond());
      }
   }

   public <U> void eraseMemory(MemoryModuleType<U> arg0_mb2ade6aab5e75c28) {
      this.setMemory(arg0_mb2ade6aab5e75c28, Optional.empty());
   }

   ImmutableList<? extends Pair<Integer, ? extends BehaviorControl<? super E>>> createPriorityPairs(
      int arg0_m3938939f43db5f48, ImmutableList<? extends BehaviorControl<? super E>> arg1_m3938939f43db5f48
   ) {
      int local3_1_m3938939f43db5f48 = arg0_m3938939f43db5f48;
      Builder<Pair<Integer, ? extends BehaviorControl<? super E>>> local4_2_m3938939f43db5f48 = ImmutableList.builder();

      for (BehaviorControl<? super E> local6_4_m3938939f43db5f48 : arg1_m3938939f43db5f48) {
         local4_2_m3938939f43db5f48.add(Pair.of(local3_1_m3938939f43db5f48++, local6_4_m3938939f43db5f48));
      }

      return local4_2_m3938939f43db5f48.build();
   }

   public void addActivityAndRemoveMemoryWhenStopped(
      Activity arg0_m1f0d3df90584df57,
      int arg1_m1f0d3df90584df57,
      ImmutableList<? extends BehaviorControl<? super E>> arg2_m1f0d3df90584df57,
      MemoryModuleType<?> arg3_m1f0d3df90584df57
   ) {
      Set<Pair<MemoryModuleType<?>, MemoryStatus>> local5_1_m1f0d3df90584df57 = ImmutableSet.of(Pair.of(arg3_m1f0d3df90584df57, MemoryStatus.VALUE_PRESENT));
      Set<MemoryModuleType<?>> local6_2_m1f0d3df90584df57 = ImmutableSet.of(arg3_m1f0d3df90584df57);
      this.addActivityAndRemoveMemoriesWhenStopped(
         arg0_m1f0d3df90584df57,
         this.createPriorityPairs(arg1_m1f0d3df90584df57, arg2_m1f0d3df90584df57),
         local5_1_m1f0d3df90584df57,
         local6_2_m1f0d3df90584df57
      );
   }

   public <U> boolean isMemoryValue(MemoryModuleType<U> arg0_mffed266e20d92805, U arg1_mffed266e20d92805) {
      return !this.hasMemoryValue(arg0_mffed266e20d92805)
         ? false
         : this.getMemory(arg0_mffed266e20d92805).filter(arg1_m21460029d510e908 -> arg1_m21460029d510e908.equals(arg1_mffed266e20d92805)).isPresent();
   }

   @Nullable
   public <U> Optional<U> getMemoryInternal(MemoryModuleType<U> arg0_m59d79506b981d00c) {
      Optional<? extends ExpirableValue<U>> local2_1_m59d79506b981d00c = (Optional<? extends ExpirableValue<U>>)(Optional<?>)this.memories.get(arg0_m59d79506b981d00c);
      return local2_1_m59d79506b981d00c == null ? null : local2_1_m59d79506b981d00c.map(ExpirableValue::getValue);
   }

   public <U> Optional<U> getMemory(MemoryModuleType<U> arg0_m88f45ebeea284e24) {
      Optional<? extends ExpirableValue<U>> local2_1_m88f45ebeea284e24 = (Optional<? extends ExpirableValue<U>>)(Optional<?>)this.memories.get(arg0_m88f45ebeea284e24);
      if (local2_1_m88f45ebeea284e24 == null) {
         throw new IllegalStateException("Unregistered memory fetched: " + arg0_m88f45ebeea284e24);
      } else {
         return local2_1_m88f45ebeea284e24.map(ExpirableValue::getValue);
      }
   }

   public static <E extends LivingEntity> Brain.Provider<E> provider(
      Collection<? extends MemoryModuleType<?>> arg0_mbf0d4f0c7e44ce5d, Collection<? extends SensorType<? extends Sensor<? super E>>> arg1_mbf0d4f0c7e44ce5d
   ) {
      return new Brain.Provider<>(arg0_mbf0d4f0c7e44ce5d, arg1_mbf0d4f0c7e44ce5d);
   }

   private void setActiveActivity(Activity arg0_m5651517555c86ea2) {
      if (!this.isActive(arg0_m5651517555c86ea2)) {
         this.eraseMemoriesForOtherActivitesThan(arg0_m5651517555c86ea2);
         this.activeActivities.clear();
         this.activeActivities.addAll(this.coreActivities);
         this.activeActivities.add(arg0_m5651517555c86ea2);
      }
   }

   public Brain<E> copyWithoutBehaviors() {
      Brain<E> local1_1_m7b6859a9fb3cef45 = new Brain<>(this.memories.keySet(), this.sensors.keySet(), ImmutableList.of(), this.codec);

      for (Entry<MemoryModuleType<?>, Optional<? extends ExpirableValue<?>>> local3_3_m7b6859a9fb3cef45 : this.memories.entrySet()) {
         MemoryModuleType<?> local4_4_m7b6859a9fb3cef45 = local3_3_m7b6859a9fb3cef45.getKey();
         if (local3_3_m7b6859a9fb3cef45.getValue().isPresent()) {
            local1_1_m7b6859a9fb3cef45.memories.put(local4_4_m7b6859a9fb3cef45, local3_3_m7b6859a9fb3cef45.getValue());
         }
      }

      return local1_1_m7b6859a9fb3cef45;
   }

   public void clearMemories() {
      this.memories.keySet().forEach(arg0_m8dc977ff488f442e -> this.memories.put((MemoryModuleType<?>)arg0_m8dc977ff488f442e, Optional.empty()));
   }

   public Schedule getSchedule() {
      return this.schedule;
   }

   public void addActivity(Activity arg0_mf0ab9e4f965b1241, ImmutableList<? extends Pair<Integer, ? extends BehaviorControl<? super E>>> arg1_mf0ab9e4f965b1241) {
      this.addActivityAndRemoveMemoriesWhenStopped(arg0_mf0ab9e4f965b1241, arg1_mf0ab9e4f965b1241, ImmutableSet.of(), Sets.newHashSet());
   }

   public Optional<Activity> getActiveNonCoreActivity() {
      for (Activity local2_2_me6a9206c2e562312 : this.activeActivities) {
         if (!this.coreActivities.contains(local2_2_me6a9206c2e562312)) {
            return Optional.of(local2_2_me6a9206c2e562312);
         }
      }

      return Optional.empty();
   }

   private void forgetOutdatedMemories() {
      for (Entry<MemoryModuleType<?>, Optional<? extends ExpirableValue<?>>> local2_2_ma7d2ce44ebe0d298 : this.memories.entrySet()) {
         if (local2_2_ma7d2ce44ebe0d298.getValue().isPresent()) {
            ExpirableValue<?> local3_3_ma7d2ce44ebe0d298 = (ExpirableValue<?>)local2_2_ma7d2ce44ebe0d298.getValue().get();
            if (local3_3_ma7d2ce44ebe0d298.hasExpired()) {
               this.eraseMemory(local2_2_ma7d2ce44ebe0d298.getKey());
            }

            local3_3_ma7d2ce44ebe0d298.tick();
         }
      }
   }

   private boolean activityRequirementsAreMet(Activity arg0_md62253229a763635) {
      if (!this.activityRequirements.containsKey(arg0_md62253229a763635)) {
         return false;
      }

      for (Pair<MemoryModuleType<?>, MemoryStatus> local3_3_md62253229a763635 : this.activityRequirements.get(arg0_md62253229a763635)) {
         MemoryModuleType<?> local4_4_md62253229a763635 = local3_3_md62253229a763635.getFirst();
         MemoryStatus local5_5_md62253229a763635 = local3_3_md62253229a763635.getSecond();
         if (!this.checkMemory(local4_4_md62253229a763635, local5_5_md62253229a763635)) {
            return false;
         }
      }

      return true;
   }

   private void eraseMemoriesForOtherActivitesThan(Activity arg0_m6075445b130ce694) {
      for (Activity local3_2_m6075445b130ce694 : this.activeActivities) {
         if (local3_2_m6075445b130ce694 != arg0_m6075445b130ce694) {
            Set<MemoryModuleType<?>> local4_3_m6075445b130ce694 = this.activityMemoriesToEraseWhenStopped.get(local3_2_m6075445b130ce694);
            if (local4_3_m6075445b130ce694 != null) {
               for (MemoryModuleType<?> local6_5_m6075445b130ce694 : local4_3_m6075445b130ce694) {
                  this.eraseMemory(local6_5_m6075445b130ce694);
               }
            }
         }
      }
   }

   private void startEachNonRunningBehavior(ServerLevel arg0_m12276f65086fc2d5, E arg1_m12276f65086fc2d5) {
      long local3_1_m12276f65086fc2d5 = arg0_m12276f65086fc2d5.getGameTime();

      for (Map<Activity, Set<BehaviorControl<? super E>>> local6_3_m12276f65086fc2d5 : this.availableBehaviorsByPriority.values()) {
         for (Entry<Activity, Set<BehaviorControl<? super E>>> local8_5_m12276f65086fc2d5 : local6_3_m12276f65086fc2d5.entrySet()) {
            Activity local9_6_m12276f65086fc2d5 = local8_5_m12276f65086fc2d5.getKey();
            if (this.activeActivities.contains(local9_6_m12276f65086fc2d5)) {
               for (BehaviorControl<? super E> local11_8_m12276f65086fc2d5 : local8_5_m12276f65086fc2d5.getValue()) {
                  if (local11_8_m12276f65086fc2d5.getStatus() == Behavior.Status.STOPPED) {
                     local11_8_m12276f65086fc2d5.tryStart(arg0_m12276f65086fc2d5, arg1_m12276f65086fc2d5, local3_1_m12276f65086fc2d5);
                  }
               }
            }
         }
      }
   }

   public void addActivity(
      Activity arg0_m1c943721f1c2d55d, int arg1_m1c943721f1c2d55d, ImmutableList<? extends BehaviorControl<? super E>> arg2_m1c943721f1c2d55d
   ) {
      this.addActivity(arg0_m1c943721f1c2d55d, this.createPriorityPairs(arg1_m1c943721f1c2d55d, arg2_m1c943721f1c2d55d));
   }

   public <T> DataResult<T> serializeStart(DynamicOps<T> arg0_m99efcdd2590b6f93) {
      return this.codec.get().encodeStart(arg0_m99efcdd2590b6f93, this);
   }

   @Deprecated
   @net.minecraft.util.VisibleForDebug
   public List<BehaviorControl<? super E>> getRunningBehaviors() {
      List<BehaviorControl<? super E>> local1_1_m633816261a9d4c91 = new ObjectArrayList<>();

      for (Map<Activity, Set<BehaviorControl<? super E>>> local3_3_m633816261a9d4c91 : this.availableBehaviorsByPriority.values()) {
         for (Set<BehaviorControl<? super E>> local5_5_m633816261a9d4c91 : local3_3_m633816261a9d4c91.values()) {
            for (BehaviorControl<? super E> local7_7_m633816261a9d4c91 : local5_5_m633816261a9d4c91) {
               if (local7_7_m633816261a9d4c91.getStatus() == Behavior.Status.RUNNING) {
                  local1_1_m633816261a9d4c91.add(local7_7_m633816261a9d4c91);
               }
            }
         }
      }

      return local1_1_m633816261a9d4c91;
   }

   public void useDefaultActivity() {
      this.setActiveActivity(this.defaultActivity);
   }

   public void stopAll(ServerLevel arg0_mbd47b65db657293c, E arg1_mbd47b65db657293c) {
      long local3_1_mbd47b65db657293c = arg1_mbd47b65db657293c.level().getGameTime();

      for (BehaviorControl<? super E> local6_3_mbd47b65db657293c : this.getRunningBehaviors()) {
         local6_3_mbd47b65db657293c.doStop(arg0_mbd47b65db657293c, arg1_mbd47b65db657293c, local3_1_mbd47b65db657293c);
      }
   }

   public void setDefaultActivity(Activity arg0_mfe4dff8b998c1e41) {
      this.defaultActivity = arg0_mfe4dff8b998c1e41;
   }

   public <U> long getTimeUntilExpiry(MemoryModuleType<U> arg0_m522fff9cf6820f49) {
      Optional<? extends ExpirableValue<?>> local2_1_m522fff9cf6820f49 = this.memories.get(arg0_m522fff9cf6820f49);
      return local2_1_m522fff9cf6820f49.map(ExpirableValue::getTimeToLive).orElse(0L);
   }

   public Brain(
      Collection<? extends MemoryModuleType<?>> arg0_mec600a020646877b,
      Collection<? extends SensorType<? extends Sensor<? super E>>> arg1_mec600a020646877b,
      ImmutableList<Brain.MemoryValue<?>> arg2_mec600a020646877b,
      Supplier<Codec<Brain<E>>> arg3_mec600a020646877b
   ) {
      this.codec = arg3_mec600a020646877b;

      for (MemoryModuleType<?> local6_2_mec600a020646877b : arg0_mec600a020646877b) {
         this.memories.put(local6_2_mec600a020646877b, Optional.empty());
      }

      for (SensorType<? extends Sensor<? super E>> local6_6_mec600a020646877b : arg1_mec600a020646877b) {
         this.sensors.put(local6_6_mec600a020646877b, (Sensor<? super E>)local6_6_mec600a020646877b.create());
      }

      for (Sensor<? super E> local6_10_mec600a020646877b : this.sensors.values()) {
         for (MemoryModuleType<?> local8_12_mec600a020646877b : local6_10_mec600a020646877b.requires()) {
            this.memories.put(local8_12_mec600a020646877b, Optional.empty());
         }
      }

      for (Brain.MemoryValue<?> local6_17_mec600a020646877b : arg2_mec600a020646877b) {
         local6_17_mec600a020646877b.setMemoryInternal(this);
      }
   }

   public void addActivityWithConditions(
      Activity arg0_m4d9740929d359609,
      ImmutableList<? extends Pair<Integer, ? extends BehaviorControl<? super E>>> arg1_m4d9740929d359609,
      Set<Pair<MemoryModuleType<?>, MemoryStatus>> arg2_m4d9740929d359609
   ) {
      this.addActivityAndRemoveMemoriesWhenStopped(arg0_m4d9740929d359609, arg1_m4d9740929d359609, arg2_m4d9740929d359609, Sets.newHashSet());
   }

   public boolean hasMemoryValue(MemoryModuleType<?> arg0_m6bfc5546b1755aa2) {
      return this.checkMemory(arg0_m6bfc5546b1755aa2, MemoryStatus.VALUE_PRESENT);
   }

   Stream<Brain.MemoryValue<?>> memories() {
      return this.memories
         .entrySet()
         .stream()
         .map(arg0_m6daf79f1e0cf6ae5 -> Brain.MemoryValue.createUnchecked(arg0_m6daf79f1e0cf6ae5.getKey(), arg0_m6daf79f1e0cf6ae5.getValue()));
   }

   private void tickSensors(ServerLevel arg0_m71f8447cb62d762a, E arg1_m71f8447cb62d762a) {
      for (Sensor<? super E> local4_2_m71f8447cb62d762a : this.sensors.values()) {
         local4_2_m71f8447cb62d762a.tick(arg0_m71f8447cb62d762a, arg1_m71f8447cb62d762a);
      }
   }

   public boolean checkMemory(MemoryModuleType<?> arg0_mbdbcba99f2e13c3d, MemoryStatus arg1_mbdbcba99f2e13c3d) {
      Optional<? extends ExpirableValue<?>> local3_1_mbdbcba99f2e13c3d = this.memories.get(arg0_mbdbcba99f2e13c3d);
      return local3_1_mbdbcba99f2e13c3d == null
         ? false
         : arg1_mbdbcba99f2e13c3d == MemoryStatus.REGISTERED
            || arg1_mbdbcba99f2e13c3d == MemoryStatus.VALUE_PRESENT && local3_1_mbdbcba99f2e13c3d.isPresent()
            || arg1_mbdbcba99f2e13c3d == MemoryStatus.VALUE_ABSENT && local3_1_mbdbcba99f2e13c3d.isEmpty();
   }

   public <U> void setMemoryWithExpiry(MemoryModuleType<U> arg0_macfbfcf338e7121b, U arg1_macfbfcf338e7121b, long arg2_macfbfcf338e7121b) {
      this.setMemoryInternal(arg0_macfbfcf338e7121b, Optional.of(ExpirableValue.of(arg1_macfbfcf338e7121b, arg2_macfbfcf338e7121b)));
   }

   private void tickEachRunningBehavior(ServerLevel arg0_m298f183f1eba64d2, E arg1_m298f183f1eba64d2) {
      long local3_1_m298f183f1eba64d2 = arg0_m298f183f1eba64d2.getGameTime();

      for (BehaviorControl<? super E> local6_3_m298f183f1eba64d2 : this.getRunningBehaviors()) {
         local6_3_m298f183f1eba64d2.tickOrStop(arg0_m298f183f1eba64d2, arg1_m298f183f1eba64d2, local3_1_m298f183f1eba64d2);
      }
   }

   public <U> void setMemory(MemoryModuleType<U> arg0_m284a8e4c644a0f11, Optional<? extends U> arg1_m284a8e4c644a0f11) {
      this.setMemoryInternal(arg0_m284a8e4c644a0f11, arg1_m284a8e4c644a0f11.map(ExpirableValue::of));
   }

   public void setActiveActivityIfPossible(Activity arg0_mf1218af72920121e) {
      if (this.activityRequirementsAreMet(arg0_mf1218af72920121e)) {
         this.setActiveActivity(arg0_mf1218af72920121e);
      } else {
         this.useDefaultActivity();
      }
   }

   static final class MemoryValue<U> {
      private final MemoryModuleType<U> type;
      private final Optional<? extends ExpirableValue<U>> value;

      public <T> void serialize(DynamicOps<T> var1, RecordBuilder<T> var2) {
         this.type
            .getCodec()
            .ifPresent(
               var3 -> this.value
                  .ifPresent(
                     var4 -> var2.add(
                        BuiltInRegistries.MEMORY_MODULE_TYPE.byNameCodec().encodeStart(var1, this.type), var3.encodeStart(var1, (ExpirableValue<U>)var4)
                     )
                  )
            );
      }

      void setMemoryInternal(Brain<?> var1) {
         var1.setMemoryInternal(this.type, this.value);
      }

      static <U> Brain.MemoryValue<U> createUnchecked(MemoryModuleType<U> var0, Optional<? extends ExpirableValue<?>> var1) {
         return new Brain.MemoryValue<>(var0, (Optional<? extends ExpirableValue<U>>)(Optional<?>)var1);
      }

      MemoryValue(MemoryModuleType<U> var1, Optional<? extends ExpirableValue<U>> var2) {
         this.type = var1;
         this.value = var2;
      }
   }

   public static final class Provider<E extends LivingEntity> {
      private final Collection<? extends MemoryModuleType<?>> memoryTypes;
      private final Collection<? extends SensorType<? extends Sensor<? super E>>> sensorTypes;
      private final Codec<Brain<E>> codec;

      public Brain<E> makeBrain(Dynamic<?> var1) {
         return this.codec
            .parse(var1)
            .resultOrPartial(Brain.LOGGER::error)
            .orElseGet(() -> new Brain<>(this.memoryTypes, this.sensorTypes, ImmutableList.of(), () -> this.codec));
      }

      Provider(Collection<? extends MemoryModuleType<?>> var1, Collection<? extends SensorType<? extends Sensor<? super E>>> var2) {
         this.memoryTypes = var1;
         this.sensorTypes = var2;
         this.codec = Brain.codec(var1, var2);
      }
   }
}
