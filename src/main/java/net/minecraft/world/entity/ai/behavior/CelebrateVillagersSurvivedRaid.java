package net.minecraft.world.entity.ai.behavior;

import com.google.common.collect.ImmutableMap;
import it.unimi.dsi.fastutil.ints.IntList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.raid.Raid;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.FireworkExplosion;
import net.minecraft.world.item.component.Fireworks;

public class CelebrateVillagersSurvivedRaid extends Behavior<Villager> {
   @Nullable
   private Raid currentRaid;

   protected boolean canStillUse(ServerLevel arg0_m2c553965d8996435, Villager arg1_m2c553965d8996435, long arg2_m2c553965d8996435) {
      return this.currentRaid != null && !this.currentRaid.isStopped();
   }

   protected void tick(ServerLevel arg0_m9e97645a4baae4d9, Villager arg1_m9e97645a4baae4d9, long arg2_m9e97645a4baae4d9) {
      RandomSource local5_1_m9e97645a4baae4d9 = arg1_m9e97645a4baae4d9.getRandom();
      if (local5_1_m9e97645a4baae4d9.nextInt(100) == 0) {
         arg1_m9e97645a4baae4d9.playCelebrateSound();
      }

      if (local5_1_m9e97645a4baae4d9.nextInt(200) == 0
         && MoveToSkySeeingSpot.hasNoBlocksAbove(arg0_m9e97645a4baae4d9, arg1_m9e97645a4baae4d9, arg1_m9e97645a4baae4d9.blockPosition())) {
         DyeColor local6_3_m9e97645a4baae4d9 = Util.getRandom(DyeColor.values(), local5_1_m9e97645a4baae4d9);
         int local7_4_m9e97645a4baae4d9 = local5_1_m9e97645a4baae4d9.nextInt(3);
         ItemStack local8_5_m9e97645a4baae4d9 = this.getFirework(local6_3_m9e97645a4baae4d9, local7_4_m9e97645a4baae4d9);
         Projectile.spawnProjectile(
            new FireworkRocketEntity(
               arg1_m9e97645a4baae4d9.level(),
               arg1_m9e97645a4baae4d9,
               arg1_m9e97645a4baae4d9.getX(),
               arg1_m9e97645a4baae4d9.getEyeY(),
               arg1_m9e97645a4baae4d9.getZ(),
               local8_5_m9e97645a4baae4d9
            ),
            arg0_m9e97645a4baae4d9,
            local8_5_m9e97645a4baae4d9
         );
      }
   }

   public CelebrateVillagersSurvivedRaid(int arg0_mb8925c67717c444f, int arg1_mb8925c67717c444f) {
      super(ImmutableMap.of(), arg0_mb8925c67717c444f, arg1_mb8925c67717c444f);
   }

   private ItemStack getFirework(DyeColor arg0_m2a6beb3e9564c17f, int arg1_m2a6beb3e9564c17f) {
      ItemStack local3_1_m2a6beb3e9564c17f = new ItemStack(Items.FIREWORK_ROCKET);
      local3_1_m2a6beb3e9564c17f.set(
         DataComponents.FIREWORKS,
         new Fireworks(
            (byte)arg1_m2a6beb3e9564c17f,
            List.of(new FireworkExplosion(FireworkExplosion.Shape.BURST, IntList.of(arg0_m2a6beb3e9564c17f.getFireworkColor()), IntList.of(), false, false))
         )
      );
      return local3_1_m2a6beb3e9564c17f;
   }

   protected void stop(ServerLevel arg0_m43f442a8dcfb19f2, Villager arg1_m43f442a8dcfb19f2, long arg2_m43f442a8dcfb19f2) {
      this.currentRaid = null;
      arg1_m43f442a8dcfb19f2.getBrain().updateActivityFromSchedule(arg0_m43f442a8dcfb19f2.getDayTime(), arg0_m43f442a8dcfb19f2.getGameTime());
   }

   protected boolean checkExtraStartConditions(ServerLevel arg0_mb47415a26f9a568d, Villager arg1_mb47415a26f9a568d) {
      BlockPos local3_1_mb47415a26f9a568d = arg1_mb47415a26f9a568d.blockPosition();
      this.currentRaid = arg0_mb47415a26f9a568d.getRaidAt(local3_1_mb47415a26f9a568d);
      return this.currentRaid != null
         && this.currentRaid.isVictory()
         && MoveToSkySeeingSpot.hasNoBlocksAbove(arg0_mb47415a26f9a568d, arg1_mb47415a26f9a568d, local3_1_mb47415a26f9a568d);
   }
}
