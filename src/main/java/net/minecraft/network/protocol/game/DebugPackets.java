package net.minecraft.network.protocol.game;

import com.google.common.collect.Lists;
import com.mojang.logging.LogUtils;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.Map.Entry;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.GameTestAddMarkerDebugPayload;
import net.minecraft.network.protocol.common.custom.GameTestClearMarkersDebugPayload;
import net.minecraft.network.protocol.common.custom.RedstoneWireOrientationsDebugPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Nameable;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.behavior.BlockPosTracker;
import net.minecraft.world.entity.ai.behavior.EntityTracker;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.entity.ai.memory.ExpirableValue;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.entity.monster.breeze.Breeze;
import net.minecraft.world.entity.raid.Raid;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.entity.BeehiveBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.GameEventListener;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;

public class DebugPackets {
   private static final Logger LOGGER = LogUtils.getLogger();

   public static void sendGameEventListenerInfo(Level arg0_m7237375503d88de8, GameEventListener arg1_m7237375503d88de8) {
   }

   public static void sendGameTestAddMarker(
      ServerLevel arg0_m899c61cf9abf36e7,
      BlockPos arg1_m899c61cf9abf36e7,
      String arg2_m899c61cf9abf36e7,
      int arg3_m899c61cf9abf36e7,
      int arg4_m899c61cf9abf36e7
   ) {
      sendPacketToAllPlayers(
         arg0_m899c61cf9abf36e7,
         new GameTestAddMarkerDebugPayload(arg1_m899c61cf9abf36e7, arg3_m899c61cf9abf36e7, arg2_m899c61cf9abf36e7, arg4_m899c61cf9abf36e7)
      );
   }

   public static void sendGameEventInfo(Level arg0_mbbd48e715f96740c, Holder<GameEvent> arg1_mbbd48e715f96740c, Vec3 arg2_mbbd48e715f96740c) {
   }

   public static void sendBeeInfo(Bee arg0_m846eb401fb656096) {
   }

   public static void sendRaids(ServerLevel arg0_mb5c9517554fb9051, Collection<Raid> arg1_mb5c9517554fb9051) {
   }

   public static void sendPathFindingPacket(
      Level arg0_m1513b54c0494fcda, Mob arg1_m1513b54c0494fcda, @Nullable Path arg2_m1513b54c0494fcda, float arg3_m1513b54c0494fcda
   ) {
   }

   public static void sendPoiPacketsForChunk(ServerLevel arg0_m1e73de9516fb4ea2, ChunkPos arg1_m1e73de9516fb4ea2) {
   }

   public static void sendNeighborsUpdatePacket(Level arg0_m5c8467c2a8b795a7, BlockPos arg1_m5c8467c2a8b795a7) {
   }

   public static void sendPoiTicketCountPacket(ServerLevel arg0_m2d9223605c2f5190, BlockPos arg1_m2d9223605c2f5190) {
      sendVillageSectionsPacket(arg0_m2d9223605c2f5190, arg1_m2d9223605c2f5190);
   }

   public static void sendGoalSelector(Level arg0_m13c218d301ae8319, Mob arg1_m13c218d301ae8319, GoalSelector arg2_m13c218d301ae8319) {
   }

   public static void sendHiveInfo(
      Level arg0_m4990f71b5f1585c3, BlockPos arg1_m4990f71b5f1585c3, BlockState arg2_m4990f71b5f1585c3, BeehiveBlockEntity arg3_m4990f71b5f1585c3
   ) {
   }

   private static void sendPacketToAllPlayers(ServerLevel arg0_m37e5e40890aa664e, CustomPacketPayload arg1_m37e5e40890aa664e) {
      Packet<?> local2_1_m37e5e40890aa664e = new ClientboundCustomPayloadPacket(arg1_m37e5e40890aa664e);

      for (ServerPlayer local4_3_m37e5e40890aa664e : arg0_m37e5e40890aa664e.players()) {
         local4_3_m37e5e40890aa664e.connection.send(local2_1_m37e5e40890aa664e);
      }
   }

   public static void sendStructurePacket(WorldGenLevel arg0_md1277feb54e6c886, StructureStart arg1_md1277feb54e6c886) {
   }

   public static void sendPoiAddedPacket(ServerLevel arg0_mf0244486eaf08794, BlockPos arg1_mf0244486eaf08794) {
      sendVillageSectionsPacket(arg0_mf0244486eaf08794, arg1_mf0244486eaf08794);
   }

   private static List<String> getMemoryDescriptions(LivingEntity arg0_m8fe1011b93eec10f, long arg1_m8fe1011b93eec10f) {
      Map<MemoryModuleType<?>, Optional<? extends ExpirableValue<?>>> local3_1_m8fe1011b93eec10f = arg0_m8fe1011b93eec10f.getBrain().getMemories();
      List<String> local4_2_m8fe1011b93eec10f = Lists.newArrayList();

      for (Entry<MemoryModuleType<?>, Optional<? extends ExpirableValue<?>>> local6_4_m8fe1011b93eec10f : local3_1_m8fe1011b93eec10f.entrySet()) {
         MemoryModuleType<?> local7_5_m8fe1011b93eec10f = local6_4_m8fe1011b93eec10f.getKey();
         Optional<? extends ExpirableValue<?>> local8_6_m8fe1011b93eec10f = local6_4_m8fe1011b93eec10f.getValue();
         String local9_10_m8fe1011b93eec10f;
         if (local8_6_m8fe1011b93eec10f.isPresent()) {
            ExpirableValue<?> local10_7_m8fe1011b93eec10f = (ExpirableValue<?>)local8_6_m8fe1011b93eec10f.get();
            Object local11_8_m8fe1011b93eec10f = local10_7_m8fe1011b93eec10f.getValue();
            if (local7_5_m8fe1011b93eec10f == MemoryModuleType.HEARD_BELL_TIME) {
               long local12_9_m8fe1011b93eec10f = arg1_m8fe1011b93eec10f - (Long)local11_8_m8fe1011b93eec10f;
               local9_10_m8fe1011b93eec10f = local12_9_m8fe1011b93eec10f + " ticks ago";
            } else if (local10_7_m8fe1011b93eec10f.canExpire()) {
               local9_10_m8fe1011b93eec10f = getShortDescription((ServerLevel)arg0_m8fe1011b93eec10f.level(), local11_8_m8fe1011b93eec10f)
                  + " (ttl: "
                  + local10_7_m8fe1011b93eec10f.getTimeToLive()
                  + ")";
            } else {
               local9_10_m8fe1011b93eec10f = getShortDescription((ServerLevel)arg0_m8fe1011b93eec10f.level(), local11_8_m8fe1011b93eec10f);
            }
         } else {
            local9_10_m8fe1011b93eec10f = "-";
         }

         local4_2_m8fe1011b93eec10f.add(BuiltInRegistries.MEMORY_MODULE_TYPE.getKey(local7_5_m8fe1011b93eec10f).getPath() + ": " + local9_10_m8fe1011b93eec10f);
      }

      local4_2_m8fe1011b93eec10f.sort(String::compareTo);
      return local4_2_m8fe1011b93eec10f;
   }

   public static void sendWireUpdates(Level arg0_mf6591c089ef91086, RedstoneWireOrientationsDebugPayload arg1_mf6591c089ef91086) {
      if (arg0_mf6591c089ef91086 instanceof ServerLevel local2_1_mf6591c089ef91086) {
         sendPacketToAllPlayers(local2_1_mf6591c089ef91086, arg1_mf6591c089ef91086);
      }
   }

   public static void sendBreezeInfo(Breeze arg0_mfc78bb9022cb7672) {
   }

   private static String getShortDescription(ServerLevel arg0_md24199a35e1bc10a, @Nullable Object arg1_md24199a35e1bc10a) {
      if (arg1_md24199a35e1bc10a == null) {
         return "-";
      }

      if (arg1_md24199a35e1bc10a instanceof UUID) {
         return getShortDescription(arg0_md24199a35e1bc10a, arg0_md24199a35e1bc10a.getEntity((UUID)arg1_md24199a35e1bc10a));
      }

      if (arg1_md24199a35e1bc10a instanceof LivingEntity) {
         Entity local2_3_md24199a35e1bc10a = (Entity)arg1_md24199a35e1bc10a;
         return DebugEntityNameGenerator.getEntityName(local2_3_md24199a35e1bc10a);
      }

      if (arg1_md24199a35e1bc10a instanceof Nameable) {
         return ((Nameable)arg1_md24199a35e1bc10a).getName().getString();
      }

      if (arg1_md24199a35e1bc10a instanceof WalkTarget) {
         return getShortDescription(arg0_md24199a35e1bc10a, ((WalkTarget)arg1_md24199a35e1bc10a).getTarget());
      }

      if (arg1_md24199a35e1bc10a instanceof EntityTracker) {
         return getShortDescription(arg0_md24199a35e1bc10a, ((EntityTracker)arg1_md24199a35e1bc10a).getEntity());
      }

      if (arg1_md24199a35e1bc10a instanceof GlobalPos) {
         return getShortDescription(arg0_md24199a35e1bc10a, ((GlobalPos)arg1_md24199a35e1bc10a).pos());
      }

      if (arg1_md24199a35e1bc10a instanceof BlockPosTracker) {
         return getShortDescription(arg0_md24199a35e1bc10a, ((BlockPosTracker)arg1_md24199a35e1bc10a).currentBlockPosition());
      }

      if (arg1_md24199a35e1bc10a instanceof DamageSource) {
         Entity local2_10_md24199a35e1bc10a = ((DamageSource)arg1_md24199a35e1bc10a).getEntity();
         return local2_10_md24199a35e1bc10a == null
            ? arg1_md24199a35e1bc10a.toString()
            : getShortDescription(arg0_md24199a35e1bc10a, local2_10_md24199a35e1bc10a);
      }

      if (!(arg1_md24199a35e1bc10a instanceof Collection)) {
         return arg1_md24199a35e1bc10a.toString();
      }

      List<String> local2_15_md24199a35e1bc10a = Lists.newArrayList();

      for (Object local4_17_md24199a35e1bc10a : (Iterable)arg1_md24199a35e1bc10a) {
         local2_15_md24199a35e1bc10a.add(getShortDescription(arg0_md24199a35e1bc10a, local4_17_md24199a35e1bc10a));
      }

      return local2_15_md24199a35e1bc10a.toString();
   }

   private static void sendVillageSectionsPacket(ServerLevel arg0_m4bda1a4810cd2053, BlockPos arg1_m4bda1a4810cd2053) {
   }

   public static void sendPoiRemovedPacket(ServerLevel arg0_mbbcbc2e14bb2ffd3, BlockPos arg1_mbbcbc2e14bb2ffd3) {
      sendVillageSectionsPacket(arg0_mbbcbc2e14bb2ffd3, arg1_mbbcbc2e14bb2ffd3);
   }

   public static void sendGameTestClearPacket(ServerLevel arg0_mdc288888946c5d8c) {
      sendPacketToAllPlayers(arg0_mdc288888946c5d8c, new GameTestClearMarkersDebugPayload());
   }

   public static void sendEntityBrain(LivingEntity arg0_mf6eab8415d6169d6) {
   }
}
