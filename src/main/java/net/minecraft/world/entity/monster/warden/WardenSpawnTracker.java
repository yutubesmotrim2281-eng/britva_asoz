package net.minecraft.world.entity.monster.warden;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class WardenSpawnTracker {
   public static final Codec<WardenSpawnTracker> CODEC = RecordCodecBuilder.create(
      arg0_m37eafeb101a1bd06 -> arg0_m37eafeb101a1bd06.group(
            ExtraCodecs.NON_NEGATIVE_INT
               .fieldOf("ticks_since_last_warning")
               .orElse(0)
               .forGetter(arg0_m0022db28a8c5dcfc -> arg0_m0022db28a8c5dcfc.ticksSinceLastWarning),
            ExtraCodecs.NON_NEGATIVE_INT.fieldOf("warning_level").orElse(0).forGetter(arg0_ma5f5528a4c4251d3 -> arg0_ma5f5528a4c4251d3.warningLevel),
            ExtraCodecs.NON_NEGATIVE_INT.fieldOf("cooldown_ticks").orElse(0).forGetter(arg0_m6eb579cadff8f5f0 -> arg0_m6eb579cadff8f5f0.cooldownTicks)
         )
         .apply(arg0_m37eafeb101a1bd06, WardenSpawnTracker::new)
   );
   public static final int MAX_WARNING_LEVEL = 4;
   private static final double PLAYER_SEARCH_RADIUS = 16.0;
   private static final int WARNING_CHECK_DIAMETER = 48;
   private static final int DECREASE_WARNING_LEVEL_EVERY_INTERVAL = 12000;
   private static final int WARNING_LEVEL_INCREASE_COOLDOWN = 200;
   private int ticksSinceLastWarning;
   private int warningLevel;
   private int cooldownTicks;

   public void tick() {
      if (this.ticksSinceLastWarning >= 12000) {
         this.decreaseWarningLevel();
         this.ticksSinceLastWarning = 0;
      } else {
         this.ticksSinceLastWarning++;
      }

      if (this.cooldownTicks > 0) {
         this.cooldownTicks--;
      }
   }

   public void reset() {
      this.ticksSinceLastWarning = 0;
      this.warningLevel = 0;
      this.cooldownTicks = 0;
   }

   private static List<ServerPlayer> getNearbyPlayers(ServerLevel arg0_mecb190c3b00a9177, BlockPos arg1_mecb190c3b00a9177) {
      Vec3 local2_1_mecb190c3b00a9177 = Vec3.atCenterOf(arg1_mecb190c3b00a9177);
      return arg0_mecb190c3b00a9177.getPlayers(
         arg1_mbc726c23ba795f14 -> !arg1_mbc726c23ba795f14.isSpectator()
            && arg1_mbc726c23ba795f14.position().closerThan(local2_1_mecb190c3b00a9177, 16.0)
            && arg1_mbc726c23ba795f14.isAlive()
      );
   }

   private static boolean hasNearbyWarden(ServerLevel arg0_mb6bec3caae14754e, BlockPos arg1_mb6bec3caae14754e) {
      AABB local2_1_mb6bec3caae14754e = AABB.ofSize(Vec3.atCenterOf(arg1_mb6bec3caae14754e), 48.0, 48.0, 48.0);
      return !arg0_mb6bec3caae14754e.getEntitiesOfClass(Warden.class, local2_1_mb6bec3caae14754e).isEmpty();
   }

   public void setWarningLevel(int arg0_mb0de1406bc6f8a96) {
      this.warningLevel = Mth.clamp(arg0_mb0de1406bc6f8a96, 0, 4);
   }

   private void increaseWarningLevel() {
      if (!this.onCooldown()) {
         this.ticksSinceLastWarning = 0;
         this.cooldownTicks = 200;
         this.setWarningLevel(this.getWarningLevel() + 1);
      }
   }

   private boolean onCooldown() {
      return this.cooldownTicks > 0;
   }

   public int getWarningLevel() {
      return this.warningLevel;
   }

   public static OptionalInt tryWarn(ServerLevel arg0_m74a120b24be0d251, BlockPos arg1_m74a120b24be0d251, ServerPlayer arg2_m74a120b24be0d251) {
      if (hasNearbyWarden(arg0_m74a120b24be0d251, arg1_m74a120b24be0d251)) {
         return OptionalInt.empty();
      }

      List<ServerPlayer> local3_2_m74a120b24be0d251 = getNearbyPlayers(arg0_m74a120b24be0d251, arg1_m74a120b24be0d251);
      if (!local3_2_m74a120b24be0d251.contains(arg2_m74a120b24be0d251)) {
         local3_2_m74a120b24be0d251.add(arg2_m74a120b24be0d251);
      }

      if (local3_2_m74a120b24be0d251.stream()
         .anyMatch(arg0_m3c4469bcdd21c15d -> arg0_m3c4469bcdd21c15d.getWardenSpawnTracker().map(WardenSpawnTracker::onCooldown).orElse(false))) {
         return OptionalInt.empty();
      } else {
         Optional<WardenSpawnTracker> local4_5_m74a120b24be0d251 = local3_2_m74a120b24be0d251.stream()
            .flatMap(arg0_m5d75c6e9ec370572 -> arg0_m5d75c6e9ec370572.getWardenSpawnTracker().stream())
            .max(Comparator.comparingInt(WardenSpawnTracker::getWarningLevel));
         if (local4_5_m74a120b24be0d251.isPresent()) {
            WardenSpawnTracker local5_6_m74a120b24be0d251 = local4_5_m74a120b24be0d251.get();
            local5_6_m74a120b24be0d251.increaseWarningLevel();
            local3_2_m74a120b24be0d251.forEach(
               arg1_mac6bb0ebd90747a2 -> arg1_mac6bb0ebd90747a2.getWardenSpawnTracker()
                  .ifPresent(arg1_m1db488643c50d9d7 -> arg1_m1db488643c50d9d7.copyData(local5_6_m74a120b24be0d251))
            );
            return OptionalInt.of(local5_6_m74a120b24be0d251.warningLevel);
         } else {
            return OptionalInt.empty();
         }
      }
   }

   private void copyData(WardenSpawnTracker arg0_m22d1659ccdeaea71) {
      this.warningLevel = arg0_m22d1659ccdeaea71.warningLevel;
      this.cooldownTicks = arg0_m22d1659ccdeaea71.cooldownTicks;
      this.ticksSinceLastWarning = arg0_m22d1659ccdeaea71.ticksSinceLastWarning;
   }

   public WardenSpawnTracker(int arg0_me7b9bf61be7e605a, int arg1_me7b9bf61be7e605a, int arg2_me7b9bf61be7e605a) {
      this.ticksSinceLastWarning = arg0_me7b9bf61be7e605a;
      this.warningLevel = arg1_me7b9bf61be7e605a;
      this.cooldownTicks = arg2_me7b9bf61be7e605a;
   }

   private void decreaseWarningLevel() {
      this.setWarningLevel(this.getWarningLevel() - 1);
   }
}
