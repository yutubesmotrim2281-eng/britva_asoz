package net.minecraft.world.entity.ai.goal;

import java.util.List;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiRecord;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.phys.Vec3;

public class GolemRandomStrollInVillageGoal extends RandomStrollGoal {
   private static final int POI_SECTION_SCAN_RADIUS = 2;
   private static final int VILLAGER_SCAN_RADIUS = 32;
   private static final int RANDOM_POS_XY_DISTANCE = 10;
   private static final int RANDOM_POS_Y_DISTANCE = 7;

   @Nullable
   private Vec3 getPositionTowardsVillagerWhoWantsGolem() {
      ServerLevel local1_1_m551549d985f02429 = (ServerLevel)this.mob.level();
      List<Villager> local2_2_m551549d985f02429 = local1_1_m551549d985f02429.getEntities(
         EntityType.VILLAGER, this.mob.getBoundingBox().inflate(32.0), this::doesVillagerWantGolem
      );
      if (local2_2_m551549d985f02429.isEmpty()) {
         return null;
      }

      Villager local3_4_m551549d985f02429 = local2_2_m551549d985f02429.get(this.mob.level().random.nextInt(local2_2_m551549d985f02429.size()));
      Vec3 local4_5_m551549d985f02429 = local3_4_m551549d985f02429.position();
      return LandRandomPos.getPosTowards(this.mob, 10, 7, local4_5_m551549d985f02429);
   }

   private boolean doesVillagerWantGolem(Villager arg0_mb3f6c7dab23d79de) {
      return arg0_mb3f6c7dab23d79de.wantsToSpawnGolem(this.mob.level().getGameTime());
   }

   public GolemRandomStrollInVillageGoal(PathfinderMob arg0_m899b2c04d1fe8e1b, double arg1_m899b2c04d1fe8e1b) {
      super(arg0_m899b2c04d1fe8e1b, arg1_m899b2c04d1fe8e1b, 240, false);
   }

   @Nullable
   @Override
   protected Vec3 getPosition() {
      float local1_1_mbc97265571f693b5 = this.mob.level().random.nextFloat();
      if (this.mob.level().random.nextFloat() < 0.3F) {
         return this.getPositionTowardsAnywhere();
      }

      Vec3 local2_3_mbc97265571f693b5;
      if (local1_1_mbc97265571f693b5 < 0.7F) {
         local2_3_mbc97265571f693b5 = this.getPositionTowardsVillagerWhoWantsGolem();
         if (local2_3_mbc97265571f693b5 == null) {
            local2_3_mbc97265571f693b5 = this.getPositionTowardsPoi();
         }
      } else {
         local2_3_mbc97265571f693b5 = this.getPositionTowardsPoi();
         if (local2_3_mbc97265571f693b5 == null) {
            local2_3_mbc97265571f693b5 = this.getPositionTowardsVillagerWhoWantsGolem();
         }
      }

      return local2_3_mbc97265571f693b5 == null ? this.getPositionTowardsAnywhere() : local2_3_mbc97265571f693b5;
   }

   @Nullable
   private BlockPos getRandomPoiWithinSection(SectionPos arg0_m0a3b6e3aa52e2cdd) {
      ServerLevel local2_1_m0a3b6e3aa52e2cdd = (ServerLevel)this.mob.level();
      PoiManager local3_2_m0a3b6e3aa52e2cdd = local2_1_m0a3b6e3aa52e2cdd.getPoiManager();
      List<BlockPos> local4_3_m0a3b6e3aa52e2cdd = local3_2_m0a3b6e3aa52e2cdd.getInRange(
            arg0_m426a99bbe3d19664 -> true, arg0_m0a3b6e3aa52e2cdd.center(), 8, PoiManager.Occupancy.IS_OCCUPIED
         )
         .map(PoiRecord::getPos)
         .collect(Collectors.toList());
      return local4_3_m0a3b6e3aa52e2cdd.isEmpty()
         ? null
         : local4_3_m0a3b6e3aa52e2cdd.get(local2_1_m0a3b6e3aa52e2cdd.random.nextInt(local4_3_m0a3b6e3aa52e2cdd.size()));
   }

   @Nullable
   private Vec3 getPositionTowardsAnywhere() {
      return LandRandomPos.getPos(this.mob, 10, 7);
   }

   @Nullable
   private Vec3 getPositionTowardsPoi() {
      SectionPos local1_1_m3700b25dc0d5e848 = this.getRandomVillageSection();
      if (local1_1_m3700b25dc0d5e848 == null) {
         return null;
      }

      BlockPos local2_3_m3700b25dc0d5e848 = this.getRandomPoiWithinSection(local1_1_m3700b25dc0d5e848);
      return local2_3_m3700b25dc0d5e848 == null ? null : LandRandomPos.getPosTowards(this.mob, 10, 7, Vec3.atBottomCenterOf(local2_3_m3700b25dc0d5e848));
   }

   @Nullable
   private SectionPos getRandomVillageSection() {
      ServerLevel local1_1_mcbe90c03d830ab21 = (ServerLevel)this.mob.level();
      List<SectionPos> local2_2_mcbe90c03d830ab21 = SectionPos.cube(SectionPos.of(this.mob), 2)
         .filter(arg1_mcb987374194213e1 -> local1_1_mcbe90c03d830ab21.sectionsToVillage(arg1_mcb987374194213e1) == 0)
         .collect(Collectors.toList());
      return local2_2_mcbe90c03d830ab21.isEmpty()
         ? null
         : local2_2_mcbe90c03d830ab21.get(local1_1_mcbe90c03d830ab21.random.nextInt(local2_2_mcbe90c03d830ab21.size()));
   }
}
