package net.minecraft.world.level.gameevent.vibrations;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.Reference2IntOpenHashMap;
import java.util.List;
import java.util.Optional;
import java.util.function.ToIntFunction;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.VibrationParticleOption;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.GameEventTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ClipBlockStateContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.GameEventListener;
import net.minecraft.world.level.gameevent.PositionSource;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public interface VibrationSystem {
   List<ResourceKey<GameEvent>> RESONANCE_EVENTS = List.of(
      GameEvent.RESONATE_1.key(),
      GameEvent.RESONATE_2.key(),
      GameEvent.RESONATE_3.key(),
      GameEvent.RESONATE_4.key(),
      GameEvent.RESONATE_5.key(),
      GameEvent.RESONATE_6.key(),
      GameEvent.RESONATE_7.key(),
      GameEvent.RESONATE_8.key(),
      GameEvent.RESONATE_9.key(),
      GameEvent.RESONATE_10.key(),
      GameEvent.RESONATE_11.key(),
      GameEvent.RESONATE_12.key(),
      GameEvent.RESONATE_13.key(),
      GameEvent.RESONATE_14.key(),
      GameEvent.RESONATE_15.key()
   );
   int DEFAULT_VIBRATION_FREQUENCY = 0;
   ToIntFunction<ResourceKey<GameEvent>> VIBRATION_FREQUENCY_FOR_EVENT = Util.make(new Reference2IntOpenHashMap<>(), arg0_me72d754351a6e15e -> {
      arg0_me72d754351a6e15e.defaultReturnValue(0);
      arg0_me72d754351a6e15e.put(GameEvent.STEP.key(), 1);
      arg0_me72d754351a6e15e.put(GameEvent.SWIM.key(), 1);
      arg0_me72d754351a6e15e.put(GameEvent.FLAP.key(), 1);
      arg0_me72d754351a6e15e.put(GameEvent.PROJECTILE_LAND.key(), 2);
      arg0_me72d754351a6e15e.put(GameEvent.HIT_GROUND.key(), 2);
      arg0_me72d754351a6e15e.put(GameEvent.SPLASH.key(), 2);
      arg0_me72d754351a6e15e.put(GameEvent.ITEM_INTERACT_FINISH.key(), 3);
      arg0_me72d754351a6e15e.put(GameEvent.PROJECTILE_SHOOT.key(), 3);
      arg0_me72d754351a6e15e.put(GameEvent.INSTRUMENT_PLAY.key(), 3);
      arg0_me72d754351a6e15e.put(GameEvent.ENTITY_ACTION.key(), 4);
      arg0_me72d754351a6e15e.put(GameEvent.ELYTRA_GLIDE.key(), 4);
      arg0_me72d754351a6e15e.put(GameEvent.UNEQUIP.key(), 4);
      arg0_me72d754351a6e15e.put(GameEvent.ENTITY_DISMOUNT.key(), 5);
      arg0_me72d754351a6e15e.put(GameEvent.EQUIP.key(), 5);
      arg0_me72d754351a6e15e.put(GameEvent.ENTITY_INTERACT.key(), 6);
      arg0_me72d754351a6e15e.put(GameEvent.SHEAR.key(), 6);
      arg0_me72d754351a6e15e.put(GameEvent.ENTITY_MOUNT.key(), 6);
      arg0_me72d754351a6e15e.put(GameEvent.ENTITY_DAMAGE.key(), 7);
      arg0_me72d754351a6e15e.put(GameEvent.DRINK.key(), 8);
      arg0_me72d754351a6e15e.put(GameEvent.EAT.key(), 8);
      arg0_me72d754351a6e15e.put(GameEvent.CONTAINER_CLOSE.key(), 9);
      arg0_me72d754351a6e15e.put(GameEvent.BLOCK_CLOSE.key(), 9);
      arg0_me72d754351a6e15e.put(GameEvent.BLOCK_DEACTIVATE.key(), 9);
      arg0_me72d754351a6e15e.put(GameEvent.BLOCK_DETACH.key(), 9);
      arg0_me72d754351a6e15e.put(GameEvent.CONTAINER_OPEN.key(), 10);
      arg0_me72d754351a6e15e.put(GameEvent.BLOCK_OPEN.key(), 10);
      arg0_me72d754351a6e15e.put(GameEvent.BLOCK_ACTIVATE.key(), 10);
      arg0_me72d754351a6e15e.put(GameEvent.BLOCK_ATTACH.key(), 10);
      arg0_me72d754351a6e15e.put(GameEvent.PRIME_FUSE.key(), 10);
      arg0_me72d754351a6e15e.put(GameEvent.NOTE_BLOCK_PLAY.key(), 10);
      arg0_me72d754351a6e15e.put(GameEvent.BLOCK_CHANGE.key(), 11);
      arg0_me72d754351a6e15e.put(GameEvent.BLOCK_DESTROY.key(), 12);
      arg0_me72d754351a6e15e.put(GameEvent.FLUID_PICKUP.key(), 12);
      arg0_me72d754351a6e15e.put(GameEvent.BLOCK_PLACE.key(), 13);
      arg0_me72d754351a6e15e.put(GameEvent.FLUID_PLACE.key(), 13);
      arg0_me72d754351a6e15e.put(GameEvent.ENTITY_PLACE.key(), 14);
      arg0_me72d754351a6e15e.put(GameEvent.LIGHTNING_STRIKE.key(), 14);
      arg0_me72d754351a6e15e.put(GameEvent.TELEPORT.key(), 14);
      arg0_me72d754351a6e15e.put(GameEvent.ENTITY_DIE.key(), 15);
      arg0_me72d754351a6e15e.put(GameEvent.EXPLODE.key(), 15);

      for (int local1_1_me72d754351a6e15e = 1; local1_1_me72d754351a6e15e <= 15; local1_1_me72d754351a6e15e++) {
         arg0_me72d754351a6e15e.put(getResonanceEventByFrequency(local1_1_me72d754351a6e15e), local1_1_me72d754351a6e15e);
      }
   });

   static ResourceKey<GameEvent> getResonanceEventByFrequency(int arg0_m9f79a32891fdcbc0) {
      return RESONANCE_EVENTS.get(arg0_m9f79a32891fdcbc0 - 1);
   }

   VibrationSystem.User getVibrationUser();

   static int getGameEventFrequency(ResourceKey<GameEvent> arg0_mbca7a011233a356b) {
      return VIBRATION_FREQUENCY_FOR_EVENT.applyAsInt(arg0_mbca7a011233a356b);
   }

   VibrationSystem.Data getVibrationData();

   static int getRedstoneStrengthForDistance(float arg0_m58e3469dc73239e4, int arg1_m58e3469dc73239e4) {
      double local2_1_m58e3469dc73239e4 = 15.0 / arg1_m58e3469dc73239e4;
      return Math.max(1, 15 - Mth.floor(local2_1_m58e3469dc73239e4 * arg0_m58e3469dc73239e4));
   }

   static int getGameEventFrequency(Holder<GameEvent> arg0_m6542e83ed1bea4e1) {
      return arg0_m6542e83ed1bea4e1.unwrapKey().map(VibrationSystem::getGameEventFrequency).orElse(0);
   }

   final class Data {
      public static Codec<VibrationSystem.Data> CODEC = RecordCodecBuilder.create(
         arg0_mf217b90f8f33f2e0 -> arg0_mf217b90f8f33f2e0.group(
               VibrationInfo.CODEC
                  .lenientOptionalFieldOf("event")
                  .forGetter(arg0_mf5e7bd36e2c4bbd8 -> Optional.ofNullable(arg0_mf5e7bd36e2c4bbd8.currentVibration)),
               VibrationSelector.CODEC.fieldOf("selector").forGetter(VibrationSystem.Data::getSelectionStrategy),
               ExtraCodecs.NON_NEGATIVE_INT.fieldOf("event_delay").orElse(0).forGetter(VibrationSystem.Data::getTravelTimeInTicks)
            )
            .apply(
               arg0_mf217b90f8f33f2e0,
               (arg0_me38416d20f86390f, arg1_me38416d20f86390f, arg2_me38416d20f86390f) -> new VibrationSystem.Data(
                  arg0_me38416d20f86390f.orElse(null), arg1_me38416d20f86390f, arg2_me38416d20f86390f, true
               )
            )
      );
      public static final String NBT_TAG_KEY = "listener";
      @Nullable
      VibrationInfo currentVibration;
      private int travelTimeInTicks;
      final VibrationSelector selectionStrategy;
      private boolean reloadVibrationParticle;

      public VibrationSelector getSelectionStrategy() {
         return this.selectionStrategy;
      }

      public Data() {
         this(null, new VibrationSelector(), 0, false);
      }

      public boolean shouldReloadVibrationParticle() {
         return this.reloadVibrationParticle;
      }

      public void setCurrentVibration(@Nullable VibrationInfo arg0_m2fb07ba664169351) {
         this.currentVibration = arg0_m2fb07ba664169351;
      }

      public void setTravelTimeInTicks(int arg0_m8f32b4a7f409e317) {
         this.travelTimeInTicks = arg0_m8f32b4a7f409e317;
      }

      public void setReloadVibrationParticle(boolean arg0_m4c5a47f925a0bbc3) {
         this.reloadVibrationParticle = arg0_m4c5a47f925a0bbc3;
      }

      private Data(
         @Nullable VibrationInfo arg0_m17d359a7ab2ab0da, VibrationSelector arg1_m17d359a7ab2ab0da, int arg2_m17d359a7ab2ab0da, boolean arg3_m17d359a7ab2ab0da
      ) {
         this.currentVibration = arg0_m17d359a7ab2ab0da;
         this.travelTimeInTicks = arg2_m17d359a7ab2ab0da;
         this.selectionStrategy = arg1_m17d359a7ab2ab0da;
         this.reloadVibrationParticle = arg3_m17d359a7ab2ab0da;
      }

      public void decrementTravelTime() {
         this.travelTimeInTicks = Math.max(0, this.travelTimeInTicks - 1);
      }

      @Nullable
      public VibrationInfo getCurrentVibration() {
         return this.currentVibration;
      }

      public int getTravelTimeInTicks() {
         return this.travelTimeInTicks;
      }
   }

   class Listener implements GameEventListener {
      private final VibrationSystem system;

      public static float distanceBetweenInBlocks(BlockPos var0, BlockPos var1) {
         return (float)Math.sqrt(var0.distSqr(var1));
      }

      private void scheduleVibration(ServerLevel var1, VibrationSystem.Data var2, Holder<GameEvent> var3, GameEvent.Context var4, Vec3 var5, Vec3 var6) {
         var2.selectionStrategy.addCandidate(new VibrationInfo(var3, (float)var5.distanceTo(var6), var5, var4.sourceEntity()), var1.getGameTime());
      }

      @Override
      public int getListenerRadius() {
         return this.system.getVibrationUser().getListenerRadius();
      }

      private static boolean isOccluded(Level var0, Vec3 var1, Vec3 var2) {
         Vec3 var3 = new Vec3(Mth.floor(var1.x) + 0.5, Mth.floor(var1.y) + 0.5, Mth.floor(var1.z) + 0.5);
         Vec3 var4 = new Vec3(Mth.floor(var2.x) + 0.5, Mth.floor(var2.y) + 0.5, Mth.floor(var2.z) + 0.5);

         for (Direction var8 : Direction.values()) {
            Vec3 var9 = var3.relative(var8, 1.0E-5F);
            if (var0.isBlockInLine(new ClipBlockStateContext(var9, var4, var0x -> var0x.is(BlockTags.OCCLUDES_VIBRATION_SIGNALS))).getType()
               != HitResult.Type.BLOCK) {
               return false;
            }
         }

         return true;
      }

      public void forceScheduleVibration(ServerLevel var1, Holder<GameEvent> var2, GameEvent.Context var3, Vec3 var4) {
         this.system
            .getVibrationUser()
            .getPositionSource()
            .getPosition(var1)
            .ifPresent(var5 -> this.scheduleVibration(var1, this.system.getVibrationData(), var2, var3, var4, var5));
      }

      @Override
      public boolean handleGameEvent(ServerLevel var1, Holder<GameEvent> var2, GameEvent.Context var3, Vec3 var4) {
         VibrationSystem.Data var5 = this.system.getVibrationData();
         VibrationSystem.User var6 = this.system.getVibrationUser();
         if (var5.getCurrentVibration() != null) {
            return false;
         }

         if (!var6.isValidVibration(var2, var3)) {
            return false;
         }

         java.util.Optional<net.minecraft.world.phys.Vec3> var7 = var6.getPositionSource().getPosition(var1);
         if (var7.isEmpty()) {
            return false;
         }

         Vec3 var8 = (Vec3)var7.get();
         if (!var6.canReceiveVibration(var1, BlockPos.containing(var4), var2, var3)) {
            return false;
         }

         if (isOccluded(var1, var4, var8)) {
            return false;
         }

         this.scheduleVibration(var1, var5, var2, var3, var4, var8);
         return true;
      }

      public Listener(VibrationSystem var1) {
         this.system = var1;
      }

      @Override
      public PositionSource getListenerSource() {
         return this.system.getVibrationUser().getPositionSource();
      }
   }

   interface Ticker {
      private static void tryReloadVibrationParticle(
         ServerLevel arg0_m0aa06de2ef0abcf7, VibrationSystem.Data arg1_m0aa06de2ef0abcf7, VibrationSystem.User arg2_m0aa06de2ef0abcf7
      ) {
         if (arg1_m0aa06de2ef0abcf7.shouldReloadVibrationParticle()) {
            if (arg1_m0aa06de2ef0abcf7.currentVibration == null) {
               arg1_m0aa06de2ef0abcf7.setReloadVibrationParticle(false);
            } else {
               Vec3 local3_2_m0aa06de2ef0abcf7 = arg1_m0aa06de2ef0abcf7.currentVibration.pos();
               PositionSource local4_3_m0aa06de2ef0abcf7 = arg2_m0aa06de2ef0abcf7.getPositionSource();
               Vec3 local5_4_m0aa06de2ef0abcf7 = local4_3_m0aa06de2ef0abcf7.getPosition(arg0_m0aa06de2ef0abcf7).orElse(local3_2_m0aa06de2ef0abcf7);
               int local6_5_m0aa06de2ef0abcf7 = arg1_m0aa06de2ef0abcf7.getTravelTimeInTicks();
               int local7_6_m0aa06de2ef0abcf7 = arg2_m0aa06de2ef0abcf7.calculateTravelTimeInTicks(arg1_m0aa06de2ef0abcf7.currentVibration.distance());
               double local8_7_m0aa06de2ef0abcf7 = 1.0 - (double)local6_5_m0aa06de2ef0abcf7 / local7_6_m0aa06de2ef0abcf7;
               double local10_8_m0aa06de2ef0abcf7 = Mth.lerp(local8_7_m0aa06de2ef0abcf7, local3_2_m0aa06de2ef0abcf7.x, local5_4_m0aa06de2ef0abcf7.x);
               double local12_9_m0aa06de2ef0abcf7 = Mth.lerp(local8_7_m0aa06de2ef0abcf7, local3_2_m0aa06de2ef0abcf7.y, local5_4_m0aa06de2ef0abcf7.y);
               double local14_10_m0aa06de2ef0abcf7 = Mth.lerp(local8_7_m0aa06de2ef0abcf7, local3_2_m0aa06de2ef0abcf7.z, local5_4_m0aa06de2ef0abcf7.z);
               boolean local16_13_m0aa06de2ef0abcf7 = arg0_m0aa06de2ef0abcf7.sendParticles(
                     new VibrationParticleOption(local4_3_m0aa06de2ef0abcf7, local6_5_m0aa06de2ef0abcf7),
                     local10_8_m0aa06de2ef0abcf7,
                     local12_9_m0aa06de2ef0abcf7,
                     local14_10_m0aa06de2ef0abcf7,
                     1,
                     0.0,
                     0.0,
                     0.0,
                     0.0
                  )
                  > 0;
               if (local16_13_m0aa06de2ef0abcf7) {
                  arg1_m0aa06de2ef0abcf7.setReloadVibrationParticle(false);
               }
            }
         }
      }

      private static void trySelectAndScheduleVibration(
         ServerLevel arg0_m47b1f2b798062580, VibrationSystem.Data arg1_m47b1f2b798062580, VibrationSystem.User arg2_m47b1f2b798062580
      ) {
         arg1_m47b1f2b798062580.getSelectionStrategy()
            .chosenCandidate(arg0_m47b1f2b798062580.getGameTime())
            .ifPresent(
               arg3_m565614088159507c -> {
                  arg1_m47b1f2b798062580.setCurrentVibration(arg3_m565614088159507c);
                  Vec3 local4_1_m565614088159507c = arg3_m565614088159507c.pos();
                  arg1_m47b1f2b798062580.setTravelTimeInTicks(arg2_m47b1f2b798062580.calculateTravelTimeInTicks(arg3_m565614088159507c.distance()));
                  arg0_m47b1f2b798062580.sendParticles(
                     new VibrationParticleOption(arg2_m47b1f2b798062580.getPositionSource(), arg1_m47b1f2b798062580.getTravelTimeInTicks()),
                     local4_1_m565614088159507c.x,
                     local4_1_m565614088159507c.y,
                     local4_1_m565614088159507c.z,
                     1,
                     0.0,
                     0.0,
                     0.0,
                     0.0
                  );
                  arg2_m47b1f2b798062580.onDataChanged();
                  arg1_m47b1f2b798062580.getSelectionStrategy().startOver();
               }
            );
      }

      static void tick(Level arg0_m6fcf0ee8e3e0d078, VibrationSystem.Data arg1_m6fcf0ee8e3e0d078, VibrationSystem.User arg2_m6fcf0ee8e3e0d078) {
         if (arg0_m6fcf0ee8e3e0d078 instanceof ServerLevel local3_1_m6fcf0ee8e3e0d078) {
            if (arg1_m6fcf0ee8e3e0d078.currentVibration == null) {
               trySelectAndScheduleVibration(local3_1_m6fcf0ee8e3e0d078, arg1_m6fcf0ee8e3e0d078, arg2_m6fcf0ee8e3e0d078);
            }

            if (arg1_m6fcf0ee8e3e0d078.currentVibration != null) {
               boolean local4_5_m6fcf0ee8e3e0d078 = arg1_m6fcf0ee8e3e0d078.getTravelTimeInTicks() > 0;
               tryReloadVibrationParticle(local3_1_m6fcf0ee8e3e0d078, arg1_m6fcf0ee8e3e0d078, arg2_m6fcf0ee8e3e0d078);
               arg1_m6fcf0ee8e3e0d078.decrementTravelTime();
               if (arg1_m6fcf0ee8e3e0d078.getTravelTimeInTicks() <= 0) {
                  local4_5_m6fcf0ee8e3e0d078 = receiveVibration(
                     local3_1_m6fcf0ee8e3e0d078, arg1_m6fcf0ee8e3e0d078, arg2_m6fcf0ee8e3e0d078, arg1_m6fcf0ee8e3e0d078.currentVibration
                  );
               }

               if (local4_5_m6fcf0ee8e3e0d078) {
                  arg2_m6fcf0ee8e3e0d078.onDataChanged();
               }
            }
         }
      }

      private static boolean receiveVibration(
         ServerLevel arg0_mbb3a3dad21c52fb3,
         VibrationSystem.Data arg1_mbb3a3dad21c52fb3,
         VibrationSystem.User arg2_mbb3a3dad21c52fb3,
         VibrationInfo arg3_mbb3a3dad21c52fb3
      ) {
         BlockPos local4_1_mbb3a3dad21c52fb3 = BlockPos.containing(arg3_mbb3a3dad21c52fb3.pos());
         BlockPos local5_2_mbb3a3dad21c52fb3 = arg2_mbb3a3dad21c52fb3.getPositionSource()
            .getPosition(arg0_mbb3a3dad21c52fb3)
            .map(BlockPos::containing)
            .orElse(local4_1_mbb3a3dad21c52fb3);
         if (arg2_mbb3a3dad21c52fb3.requiresAdjacentChunksToBeTicking() && !areAdjacentChunksTicking(arg0_mbb3a3dad21c52fb3, local5_2_mbb3a3dad21c52fb3)) {
            return false;
         }

         arg2_mbb3a3dad21c52fb3.onReceiveVibration(
            arg0_mbb3a3dad21c52fb3,
            local4_1_mbb3a3dad21c52fb3,
            arg3_mbb3a3dad21c52fb3.gameEvent(),
            arg3_mbb3a3dad21c52fb3.getEntity(arg0_mbb3a3dad21c52fb3).orElse(null),
            arg3_mbb3a3dad21c52fb3.getProjectileOwner(arg0_mbb3a3dad21c52fb3).orElse(null),
            VibrationSystem.Listener.distanceBetweenInBlocks(local4_1_mbb3a3dad21c52fb3, local5_2_mbb3a3dad21c52fb3)
         );
         arg1_mbb3a3dad21c52fb3.setCurrentVibration(null);
         return true;
      }

      private static boolean areAdjacentChunksTicking(Level arg0_m91f7782e5137873d, BlockPos arg1_m91f7782e5137873d) {
         ChunkPos local2_1_m91f7782e5137873d = new ChunkPos(arg1_m91f7782e5137873d);

         for (int local3_2_m91f7782e5137873d = local2_1_m91f7782e5137873d.x - 1;
            local3_2_m91f7782e5137873d <= local2_1_m91f7782e5137873d.x + 1;
            local3_2_m91f7782e5137873d++
         ) {
            for (int local4_3_m91f7782e5137873d = local2_1_m91f7782e5137873d.z - 1;
               local4_3_m91f7782e5137873d <= local2_1_m91f7782e5137873d.z + 1;
               local4_3_m91f7782e5137873d++
            ) {
               if (!arg0_m91f7782e5137873d.shouldTickBlocksAt(ChunkPos.asLong(local3_2_m91f7782e5137873d, local4_3_m91f7782e5137873d))
                  || arg0_m91f7782e5137873d.getChunkSource().getChunkNow(local3_2_m91f7782e5137873d, local4_3_m91f7782e5137873d) == null) {
                  return false;
               }
            }
         }

         return true;
      }
   }

   interface User {
      void onReceiveVibration(ServerLevel var1, BlockPos var2, Holder<GameEvent> var3, @Nullable Entity var4, @Nullable Entity var5, float var6);

      int getListenerRadius();

      default void onDataChanged() {
      }

      default boolean canTriggerAvoidVibration() {
         return false;
      }

      PositionSource getPositionSource();

      default TagKey<GameEvent> getListenableEvents() {
         return GameEventTags.VIBRATIONS;
      }

      default boolean isValidVibration(Holder<GameEvent> arg0_m4d81f4f618f34789, GameEvent.Context arg1_m4d81f4f618f34789) {
         if (!arg0_m4d81f4f618f34789.is(this.getListenableEvents())) {
            return false;
         }

         Entity local3_2_m4d81f4f618f34789 = arg1_m4d81f4f618f34789.sourceEntity();
         if (local3_2_m4d81f4f618f34789 != null) {
            if (local3_2_m4d81f4f618f34789.isSpectator()) {
               return false;
            }

            if (local3_2_m4d81f4f618f34789.isSteppingCarefully() && arg0_m4d81f4f618f34789.is(GameEventTags.IGNORE_VIBRATIONS_SNEAKING)) {
               if (this.canTriggerAvoidVibration() && local3_2_m4d81f4f618f34789 instanceof ServerPlayer local4_4_m4d81f4f618f34789) {
                  CriteriaTriggers.AVOID_VIBRATION.trigger(local4_4_m4d81f4f618f34789);
               }

               return false;
            }

            if (local3_2_m4d81f4f618f34789.dampensVibrations()) {
               return false;
            }
         }

         return arg1_m4d81f4f618f34789.affectedState() != null ? !arg1_m4d81f4f618f34789.affectedState().is(BlockTags.DAMPENS_VIBRATIONS) : true;
      }

      default int calculateTravelTimeInTicks(float arg0_m67db8d281b90c5e9) {
         return Mth.floor(arg0_m67db8d281b90c5e9);
      }

      boolean canReceiveVibration(ServerLevel var1, BlockPos var2, Holder<GameEvent> var3, GameEvent.Context var4);

      default boolean requiresAdjacentChunksToBeTicking() {
         return false;
      }
   }
}
