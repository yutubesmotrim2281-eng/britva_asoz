package net.minecraft.world.entity.ai.behavior;

import com.google.common.collect.ImmutableMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootTable;

public class GiveGiftToHero extends Behavior<Villager> {
   private static final int THROW_GIFT_AT_DISTANCE = 5;
   private static final int MIN_TIME_BETWEEN_GIFTS = 600;
   private static final int MAX_TIME_BETWEEN_GIFTS = 6600;
   private static final int TIME_TO_DELAY_FOR_HEAD_TO_FINISH_TURNING = 20;
   private static final Map<VillagerProfession, ResourceKey<LootTable>> GIFTS = ImmutableMap.<VillagerProfession, ResourceKey<LootTable>>builder()
      .put(VillagerProfession.ARMORER, BuiltInLootTables.ARMORER_GIFT)
      .put(VillagerProfession.BUTCHER, BuiltInLootTables.BUTCHER_GIFT)
      .put(VillagerProfession.CARTOGRAPHER, BuiltInLootTables.CARTOGRAPHER_GIFT)
      .put(VillagerProfession.CLERIC, BuiltInLootTables.CLERIC_GIFT)
      .put(VillagerProfession.FARMER, BuiltInLootTables.FARMER_GIFT)
      .put(VillagerProfession.FISHERMAN, BuiltInLootTables.FISHERMAN_GIFT)
      .put(VillagerProfession.FLETCHER, BuiltInLootTables.FLETCHER_GIFT)
      .put(VillagerProfession.LEATHERWORKER, BuiltInLootTables.LEATHERWORKER_GIFT)
      .put(VillagerProfession.LIBRARIAN, BuiltInLootTables.LIBRARIAN_GIFT)
      .put(VillagerProfession.MASON, BuiltInLootTables.MASON_GIFT)
      .put(VillagerProfession.SHEPHERD, BuiltInLootTables.SHEPHERD_GIFT)
      .put(VillagerProfession.TOOLSMITH, BuiltInLootTables.TOOLSMITH_GIFT)
      .put(VillagerProfession.WEAPONSMITH, BuiltInLootTables.WEAPONSMITH_GIFT)
      .build();
   private static final float SPEED_MODIFIER = 0.5F;
   private int timeUntilNextGift = 600;
   private boolean giftGivenDuringThisRun;
   private long timeSinceStart;

   private static int calculateTimeUntilNextGift(ServerLevel arg0_m63ce127b096a3a90) {
      return 600 + arg0_m63ce127b096a3a90.random.nextInt(6001);
   }

   private void throwGift(ServerLevel arg0_m9d4aa339ff2e99d6, Villager arg1_m9d4aa339ff2e99d6, LivingEntity arg2_m9d4aa339ff2e99d6) {
      arg1_m9d4aa339ff2e99d6.dropFromGiftLootTable(
         arg0_m9d4aa339ff2e99d6,
         getLootTableToThrow(arg1_m9d4aa339ff2e99d6),
         (arg2_me11b73abe1b2c500, arg3_me11b73abe1b2c500) -> BehaviorUtils.throwItem(
            arg1_m9d4aa339ff2e99d6, arg3_me11b73abe1b2c500, arg2_m9d4aa339ff2e99d6.position()
         )
      );
   }

   protected boolean checkExtraStartConditions(ServerLevel arg0_m8070feef5fe08d40, Villager arg1_m8070feef5fe08d40) {
      if (!this.isHeroVisible(arg1_m8070feef5fe08d40)) {
         return false;
      } else if (this.timeUntilNextGift > 0) {
         this.timeUntilNextGift--;
         return false;
      } else {
         return true;
      }
   }

   private boolean isHero(Player arg0_m0e54bb8d79bfa75a) {
      return arg0_m0e54bb8d79bfa75a.hasEffect(MobEffects.HERO_OF_THE_VILLAGE);
   }

   public GiveGiftToHero(int arg0_m79a88e07bdc8d2c8) {
      super(
         ImmutableMap.of(
            MemoryModuleType.WALK_TARGET,
            MemoryStatus.REGISTERED,
            MemoryModuleType.LOOK_TARGET,
            MemoryStatus.REGISTERED,
            MemoryModuleType.INTERACTION_TARGET,
            MemoryStatus.REGISTERED,
            MemoryModuleType.NEAREST_VISIBLE_PLAYER,
            MemoryStatus.VALUE_PRESENT
         ),
         arg0_m79a88e07bdc8d2c8
      );
   }

   private Optional<Player> getNearestTargetableHero(Villager arg0_mc45f35b4508f2b87) {
      return arg0_mc45f35b4508f2b87.getBrain().getMemory(MemoryModuleType.NEAREST_VISIBLE_PLAYER).filter(this::isHero);
   }

   protected void stop(ServerLevel arg0_mbf1137ac820ee4b3, Villager arg1_mbf1137ac820ee4b3, long arg2_mbf1137ac820ee4b3) {
      this.timeUntilNextGift = calculateTimeUntilNextGift(arg0_mbf1137ac820ee4b3);
      arg1_mbf1137ac820ee4b3.getBrain().eraseMemory(MemoryModuleType.INTERACTION_TARGET);
      arg1_mbf1137ac820ee4b3.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
      arg1_mbf1137ac820ee4b3.getBrain().eraseMemory(MemoryModuleType.LOOK_TARGET);
   }

   private boolean isWithinThrowingDistance(Villager arg0_m258e1142a2e4de35, Player arg1_m258e1142a2e4de35) {
      BlockPos local3_1_m258e1142a2e4de35 = arg1_m258e1142a2e4de35.blockPosition();
      BlockPos local4_2_m258e1142a2e4de35 = arg0_m258e1142a2e4de35.blockPosition();
      return local4_2_m258e1142a2e4de35.closerThan(local3_1_m258e1142a2e4de35, 5.0);
   }

   private boolean isHeroVisible(Villager arg0_m7e76338c417330bf) {
      return this.getNearestTargetableHero(arg0_m7e76338c417330bf).isPresent();
   }

   private static ResourceKey<LootTable> getLootTableToThrow(Villager arg0_m7240ed559fbc1590) {
      if (arg0_m7240ed559fbc1590.isBaby()) {
         return BuiltInLootTables.BABY_VILLAGER_GIFT;
      }

      VillagerProfession local1_2_m7240ed559fbc1590 = arg0_m7240ed559fbc1590.getVillagerData().getProfession();
      return GIFTS.getOrDefault(local1_2_m7240ed559fbc1590, BuiltInLootTables.UNEMPLOYED_GIFT);
   }

   protected void tick(ServerLevel arg0_mc36d924db4a14cb3, Villager arg1_mc36d924db4a14cb3, long arg2_mc36d924db4a14cb3) {
      Player local5_1_mc36d924db4a14cb3 = this.getNearestTargetableHero(arg1_mc36d924db4a14cb3).get();
      BehaviorUtils.lookAtEntity(arg1_mc36d924db4a14cb3, local5_1_mc36d924db4a14cb3);
      if (this.isWithinThrowingDistance(arg1_mc36d924db4a14cb3, local5_1_mc36d924db4a14cb3)) {
         if (arg2_mc36d924db4a14cb3 - this.timeSinceStart > 20L) {
            this.throwGift(arg0_mc36d924db4a14cb3, arg1_mc36d924db4a14cb3, local5_1_mc36d924db4a14cb3);
            this.giftGivenDuringThisRun = true;
         }
      } else {
         BehaviorUtils.setWalkAndLookTargetMemories(arg1_mc36d924db4a14cb3, local5_1_mc36d924db4a14cb3, 0.5F, 5);
      }
   }

   protected void start(ServerLevel arg0_m13acd2467b819bea, Villager arg1_m13acd2467b819bea, long arg2_m13acd2467b819bea) {
      this.giftGivenDuringThisRun = false;
      this.timeSinceStart = arg2_m13acd2467b819bea;
      Player local5_1_m13acd2467b819bea = this.getNearestTargetableHero(arg1_m13acd2467b819bea).get();
      arg1_m13acd2467b819bea.getBrain().setMemory(MemoryModuleType.INTERACTION_TARGET, local5_1_m13acd2467b819bea);
      BehaviorUtils.lookAtEntity(arg1_m13acd2467b819bea, local5_1_m13acd2467b819bea);
   }

   protected boolean canStillUse(ServerLevel arg0_mdde4bb7b39eab9a3, Villager arg1_mdde4bb7b39eab9a3, long arg2_mdde4bb7b39eab9a3) {
      return this.isHeroVisible(arg1_mdde4bb7b39eab9a3) && !this.giftGivenDuringThisRun;
   }
}
