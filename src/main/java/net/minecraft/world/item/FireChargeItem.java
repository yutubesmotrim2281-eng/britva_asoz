package net.minecraft.world.item;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.SmallFireball;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.CandleCakeBlock;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;

public class FireChargeItem extends Item implements ProjectileItem {
   @Override
   public Projectile asProjectile(
      Level arg0_m7280222e4544260d, Position arg1_m7280222e4544260d, ItemStack arg2_m7280222e4544260d, Direction arg3_m7280222e4544260d
   ) {
      RandomSource local5_1_m7280222e4544260d = arg0_m7280222e4544260d.getRandom();
      double local6_2_m7280222e4544260d = local5_1_m7280222e4544260d.triangle(arg3_m7280222e4544260d.getStepX(), 0.11485000000000001);
      double local8_3_m7280222e4544260d = local5_1_m7280222e4544260d.triangle(arg3_m7280222e4544260d.getStepY(), 0.11485000000000001);
      double local10_4_m7280222e4544260d = local5_1_m7280222e4544260d.triangle(arg3_m7280222e4544260d.getStepZ(), 0.11485000000000001);
      Vec3 local12_5_m7280222e4544260d = new Vec3(local6_2_m7280222e4544260d, local8_3_m7280222e4544260d, local10_4_m7280222e4544260d);
      SmallFireball local13_6_m7280222e4544260d = new SmallFireball(
         arg0_m7280222e4544260d, arg1_m7280222e4544260d.x(), arg1_m7280222e4544260d.y(), arg1_m7280222e4544260d.z(), local12_5_m7280222e4544260d.normalize()
      );
      local13_6_m7280222e4544260d.setItem(arg2_m7280222e4544260d);
      return local13_6_m7280222e4544260d;
   }

   @Override
   public ProjectileItem.DispenseConfig createDispenseConfig() {
      return ProjectileItem.DispenseConfig.builder()
         .positionFunction((arg0_mfe9ab947c1d7b1bf, arg1_mfe9ab947c1d7b1bf) -> DispenserBlock.getDispensePosition(arg0_mfe9ab947c1d7b1bf, 1.0, Vec3.ZERO))
         .uncertainty(6.6666665F)
         .power(1.0F)
         .overrideDispenseEvent(1018)
         .build();
   }

   private void playSound(Level arg0_m8872f167c0931aaa, BlockPos arg1_m8872f167c0931aaa) {
      RandomSource local3_1_m8872f167c0931aaa = arg0_m8872f167c0931aaa.getRandom();
      arg0_m8872f167c0931aaa.playSound(
         (Player)null,
         arg1_m8872f167c0931aaa,
         SoundEvents.FIRECHARGE_USE,
         SoundSource.BLOCKS,
         1.0F,
         (local3_1_m8872f167c0931aaa.nextFloat() - local3_1_m8872f167c0931aaa.nextFloat()) * 0.2F + 1.0F
      );
   }

   public FireChargeItem(Item.Properties arg0_m7b59143f8a011dfc) {
      super(arg0_m7b59143f8a011dfc);
   }

   @Override
   public InteractionResult useOn(UseOnContext arg0_mb7b9ace72ba72562) {
      Level local2_1_mb7b9ace72ba72562 = arg0_mb7b9ace72ba72562.getLevel();
      BlockPos local3_2_mb7b9ace72ba72562 = arg0_mb7b9ace72ba72562.getClickedPos();
      BlockState local4_3_mb7b9ace72ba72562 = local2_1_mb7b9ace72ba72562.getBlockState(local3_2_mb7b9ace72ba72562);
      boolean local5_4_mb7b9ace72ba72562 = false;
      if (!CampfireBlock.canLight(local4_3_mb7b9ace72ba72562)
         && !CandleBlock.canLight(local4_3_mb7b9ace72ba72562)
         && !CandleCakeBlock.canLight(local4_3_mb7b9ace72ba72562)) {
         local3_2_mb7b9ace72ba72562 = local3_2_mb7b9ace72ba72562.relative(arg0_mb7b9ace72ba72562.getClickedFace());
         if (BaseFireBlock.canBePlacedAt(local2_1_mb7b9ace72ba72562, local3_2_mb7b9ace72ba72562, arg0_mb7b9ace72ba72562.getHorizontalDirection())) {
            this.playSound(local2_1_mb7b9ace72ba72562, local3_2_mb7b9ace72ba72562);
            local2_1_mb7b9ace72ba72562.setBlockAndUpdate(
               local3_2_mb7b9ace72ba72562, BaseFireBlock.getState(local2_1_mb7b9ace72ba72562, local3_2_mb7b9ace72ba72562)
            );
            local2_1_mb7b9ace72ba72562.gameEvent(arg0_mb7b9ace72ba72562.getPlayer(), GameEvent.BLOCK_PLACE, local3_2_mb7b9ace72ba72562);
            local5_4_mb7b9ace72ba72562 = true;
         }
      } else {
         this.playSound(local2_1_mb7b9ace72ba72562, local3_2_mb7b9ace72ba72562);
         local2_1_mb7b9ace72ba72562.setBlockAndUpdate(local3_2_mb7b9ace72ba72562, local4_3_mb7b9ace72ba72562.setValue(BlockStateProperties.LIT, true));
         local2_1_mb7b9ace72ba72562.gameEvent(arg0_mb7b9ace72ba72562.getPlayer(), GameEvent.BLOCK_CHANGE, local3_2_mb7b9ace72ba72562);
         local5_4_mb7b9ace72ba72562 = true;
      }

      if (local5_4_mb7b9ace72ba72562) {
         arg0_mb7b9ace72ba72562.getItemInHand().shrink(1);
         return InteractionResult.SUCCESS;
      } else {
         return InteractionResult.FAIL;
      }
   }

   @Override
   public void shoot(
      Projectile arg0_me51919af8fee58c3,
      double arg1_me51919af8fee58c3,
      double arg2_me51919af8fee58c3,
      double arg3_me51919af8fee58c3,
      float arg4_me51919af8fee58c3,
      float arg5_me51919af8fee58c3
   ) {
   }
}
