package baritone.utils.pathing;

import baritone.Baritone;
import baritone.api.cache.ICachedWorld;
import baritone.api.utils.BetterBlockPos;
import baritone.api.utils.IPlayerContext;
import baritone.cache.CachedWorld;
import it.unimi.dsi.fastutil.longs.Long2DoubleOpenHashMap;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.entity.monster.ZombifiedPiglin;

public class Avoidance {
   private final int centerX;
   private final int centerY;
   private final int centerZ;
   private final double coefficient;
   private final int radius;
   private final int radiusSq;

   public Avoidance(
      int arg0_m63e388241556f626, int arg1_m63e388241556f626, int arg2_m63e388241556f626, double arg3_m63e388241556f626, int arg4_m63e388241556f626
   ) {
      this.centerX = arg0_m63e388241556f626;
      this.centerY = arg1_m63e388241556f626;
      this.centerZ = arg2_m63e388241556f626;
      this.coefficient = arg3_m63e388241556f626;
      this.radius = arg4_m63e388241556f626;
      this.radiusSq = arg4_m63e388241556f626 * arg4_m63e388241556f626;
   }

   public void applySpherical(Long2DoubleOpenHashMap arg0_m45255f1d7612d5e1) {
      for (int local2_1_m45255f1d7612d5e1 = -this.radius; local2_1_m45255f1d7612d5e1 <= this.radius; local2_1_m45255f1d7612d5e1++) {
         for (int local3_2_m45255f1d7612d5e1 = -this.radius; local3_2_m45255f1d7612d5e1 <= this.radius; local3_2_m45255f1d7612d5e1++) {
            for (int local4_3_m45255f1d7612d5e1 = -this.radius; local4_3_m45255f1d7612d5e1 <= this.radius; local4_3_m45255f1d7612d5e1++) {
               if (local2_1_m45255f1d7612d5e1 * local2_1_m45255f1d7612d5e1
                     + local3_2_m45255f1d7612d5e1 * local3_2_m45255f1d7612d5e1
                     + local4_3_m45255f1d7612d5e1 * local4_3_m45255f1d7612d5e1
                  <= this.radius * this.radius) {
                  long local5_4_m45255f1d7612d5e1 = BetterBlockPos.longHash(
                     this.centerX + local2_1_m45255f1d7612d5e1, this.centerY + local3_2_m45255f1d7612d5e1, this.centerZ + local4_3_m45255f1d7612d5e1
                  );
                  arg0_m45255f1d7612d5e1.put(local5_4_m45255f1d7612d5e1, arg0_m45255f1d7612d5e1.get(local5_4_m45255f1d7612d5e1) * this.coefficient);
               }
            }
         }
      }
   }

   public static List<Avoidance> create(IPlayerContext arg0_mfbac63973628313b) {
      if (!Baritone.settings().avoidance.value) {
         return Collections.emptyList();
      }

      List<Avoidance> local1_2_mfbac63973628313b = new ArrayList<>();
      double local2_3_mfbac63973628313b = Baritone.settings().mobSpawnerAvoidanceCoefficient.value;
      double local4_4_mfbac63973628313b = Baritone.settings().mobAvoidanceCoefficient.value;
      if (local2_3_mfbac63973628313b != 1.0 && arg0_mfbac63973628313b.worldData() != null) {
         ICachedWorld local6_5_mfbac63973628313b = arg0_mfbac63973628313b.worldData().getCachedWorld();
         ArrayList<BlockPos> local7_9_mfbac63973628313b = local6_5_mfbac63973628313b instanceof CachedWorld local8_6_mfbac63973628313b
            ? local8_6_mfbac63973628313b.getLocationsOfLoaded("mob_spawner", 1, arg0_mfbac63973628313b.playerFeet().x, arg0_mfbac63973628313b.playerFeet().z, 2)
            : local6_5_mfbac63973628313b.getLocationsOf("mob_spawner", 1, arg0_mfbac63973628313b.playerFeet().x, arg0_mfbac63973628313b.playerFeet().z, 2);
         local7_9_mfbac63973628313b.forEach(
            arg2_md4689cb6fa4464e3 -> local1_2_mfbac63973628313b.add(
               new Avoidance(arg2_md4689cb6fa4464e3, local2_3_mfbac63973628313b, Baritone.settings().mobSpawnerAvoidanceRadius.value)
            )
         );
      }

      if (local4_4_mfbac63973628313b != 1.0) {
         arg0_mfbac63973628313b.entitiesStream()
            .filter(arg0_m1247f199e0bb8612 -> arg0_m1247f199e0bb8612 instanceof Mob)
            .filter(
               arg1_m94e1f7165aa80ef0 -> !(arg1_m94e1f7165aa80ef0 instanceof Spider)
                  || arg0_mfbac63973628313b.player().getLightLevelDependentMagicValue() < 0.5
            )
            .filter(
               arg0_m37c8bea0e6fc3000 -> !(arg0_m37c8bea0e6fc3000 instanceof ZombifiedPiglin)
                  || ((ZombifiedPiglin)arg0_m37c8bea0e6fc3000).getLastHurtByMob() != null
            )
            .filter(arg0_m658ddaca2ced94d3 -> !(arg0_m658ddaca2ced94d3 instanceof EnderMan) || ((EnderMan)arg0_m658ddaca2ced94d3).isCreepy())
            .forEach(
               arg2_mc0b6ff42431320b7 -> local1_2_mfbac63973628313b.add(
                  new Avoidance(arg2_mc0b6ff42431320b7.blockPosition(), local4_4_mfbac63973628313b, Baritone.settings().mobAvoidanceRadius.value)
               )
            );
      }

      return local1_2_mfbac63973628313b;
   }

   public double coefficient(int arg0_m82685ea4648c521c, int arg1_m82685ea4648c521c, int arg2_m82685ea4648c521c) {
      int local4_1_m82685ea4648c521c = arg0_m82685ea4648c521c - this.centerX;
      int local5_2_m82685ea4648c521c = arg1_m82685ea4648c521c - this.centerY;
      int local6_3_m82685ea4648c521c = arg2_m82685ea4648c521c - this.centerZ;
      return local4_1_m82685ea4648c521c * local4_1_m82685ea4648c521c
               + local5_2_m82685ea4648c521c * local5_2_m82685ea4648c521c
               + local6_3_m82685ea4648c521c * local6_3_m82685ea4648c521c
            <= this.radiusSq
         ? this.coefficient
         : 1.0;
   }

   public Avoidance(BlockPos arg0_m49d2b3ea081e0c64, double arg1_m49d2b3ea081e0c64, int arg2_m49d2b3ea081e0c64) {
      this(arg0_m49d2b3ea081e0c64.getX(), arg0_m49d2b3ea081e0c64.getY(), arg0_m49d2b3ea081e0c64.getZ(), arg1_m49d2b3ea081e0c64, arg2_m49d2b3ea081e0c64);
   }
}
