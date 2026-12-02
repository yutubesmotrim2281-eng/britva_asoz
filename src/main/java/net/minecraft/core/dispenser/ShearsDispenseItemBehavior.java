package net.minecraft.core.dispenser;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Shearable;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.BeehiveBlock;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.entity.BeehiveBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;

public class ShearsDispenseItemBehavior extends OptionalDispenseItemBehavior {
   private static boolean tryShearLivingEntity(ServerLevel arg0_mdb969d2edb3da078, BlockPos arg1_mdb969d2edb3da078, ItemStack arg2_mdb969d2edb3da078) {
      for (LivingEntity local4_2_mdb969d2edb3da078 : arg0_mdb969d2edb3da078.getEntitiesOfClass(
         LivingEntity.class, new AABB(arg1_mdb969d2edb3da078), EntitySelector.NO_SPECTATORS
      )) {
         if (local4_2_mdb969d2edb3da078 instanceof Shearable local5_3_mdb969d2edb3da078 && local5_3_mdb969d2edb3da078.readyForShearing()) {
            local5_3_mdb969d2edb3da078.shear(arg0_mdb969d2edb3da078, SoundSource.BLOCKS, arg2_mdb969d2edb3da078);
            arg0_mdb969d2edb3da078.gameEvent(null, GameEvent.SHEAR, arg1_mdb969d2edb3da078);
            return true;
         }
      }

      return false;
   }

   @Override
   protected ItemStack execute(BlockSource arg0_me6547a399905a1db, ItemStack arg1_me6547a399905a1db) {
      ServerLevel local3_1_me6547a399905a1db = arg0_me6547a399905a1db.level();
      if (!local3_1_me6547a399905a1db.isClientSide()) {
         BlockPos local4_2_me6547a399905a1db = arg0_me6547a399905a1db.pos().relative(arg0_me6547a399905a1db.state().getValue(DispenserBlock.FACING));
         this.setSuccess(
            tryShearBeehive(local3_1_me6547a399905a1db, local4_2_me6547a399905a1db)
               || tryShearLivingEntity(local3_1_me6547a399905a1db, local4_2_me6547a399905a1db, arg1_me6547a399905a1db)
         );
         if (this.isSuccess()) {
            arg1_me6547a399905a1db.hurtAndBreak(1, local3_1_me6547a399905a1db, null, arg0_m5e0efa896168efcc -> {});
         }
      }

      return arg1_me6547a399905a1db;
   }

   private static boolean tryShearBeehive(ServerLevel arg0_mdfc64c08809d543c, BlockPos arg1_mdfc64c08809d543c) {
      BlockState local2_1_mdfc64c08809d543c = arg0_mdfc64c08809d543c.getBlockState(arg1_mdfc64c08809d543c);
      if (local2_1_mdfc64c08809d543c.is(
         BlockTags.BEEHIVES,
         arg0_m9c42078e59071a47 -> arg0_m9c42078e59071a47.hasProperty(BeehiveBlock.HONEY_LEVEL) && arg0_m9c42078e59071a47.getBlock() instanceof BeehiveBlock
      )) {
         int local3_2_mdfc64c08809d543c = local2_1_mdfc64c08809d543c.getValue(BeehiveBlock.HONEY_LEVEL);
         if (local3_2_mdfc64c08809d543c >= 5) {
            arg0_mdfc64c08809d543c.playSound((Player)null, arg1_mdfc64c08809d543c, SoundEvents.BEEHIVE_SHEAR, SoundSource.BLOCKS, 1.0F, 1.0F);
            BeehiveBlock.dropHoneycomb(arg0_mdfc64c08809d543c, arg1_mdfc64c08809d543c);
            ((BeehiveBlock)local2_1_mdfc64c08809d543c.getBlock())
               .releaseBeesAndResetHoneyLevel(
                  arg0_mdfc64c08809d543c, local2_1_mdfc64c08809d543c, arg1_mdfc64c08809d543c, null, BeehiveBlockEntity.BeeReleaseStatus.BEE_RELEASED
               );
            arg0_mdfc64c08809d543c.gameEvent(null, GameEvent.SHEAR, arg1_mdfc64c08809d543c);
            return true;
         }
      }

      return false;
   }
}
