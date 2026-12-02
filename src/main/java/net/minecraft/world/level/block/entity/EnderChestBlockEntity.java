package net.minecraft.world.level.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class EnderChestBlockEntity extends BlockEntity implements LidBlockEntity {
   private final ChestLidController chestLidController = new ChestLidController();
   private final ContainerOpenersCounter openersCounter = new ContainerOpenersCounter() {
      @Override
      protected void onClose(Level arg0_m4161d2b25950f18c, BlockPos arg1_m4161d2b25950f18c, BlockState arg2_m4161d2b25950f18c) {
         arg0_m4161d2b25950f18c.playSound(
            null,
            arg1_m4161d2b25950f18c.getX() + 0.5,
            arg1_m4161d2b25950f18c.getY() + 0.5,
            arg1_m4161d2b25950f18c.getZ() + 0.5,
            SoundEvents.ENDER_CHEST_CLOSE,
            SoundSource.BLOCKS,
            0.5F,
            arg0_m4161d2b25950f18c.random.nextFloat() * 0.1F + 0.9F
         );
      }

      @Override
      protected void onOpen(Level arg0_md715223ac4444540, BlockPos arg1_md715223ac4444540, BlockState arg2_md715223ac4444540) {
         arg0_md715223ac4444540.playSound(
            null,
            arg1_md715223ac4444540.getX() + 0.5,
            arg1_md715223ac4444540.getY() + 0.5,
            arg1_md715223ac4444540.getZ() + 0.5,
            SoundEvents.ENDER_CHEST_OPEN,
            SoundSource.BLOCKS,
            0.5F,
            arg0_md715223ac4444540.random.nextFloat() * 0.1F + 0.9F
         );
      }

      @Override
      protected boolean isOwnContainer(Player arg0_mebbd6e47f351b425) {
         return arg0_mebbd6e47f351b425.getEnderChestInventory().isActiveChest(EnderChestBlockEntity.this);
      }

      @Override
      protected void openerCountChanged(
         Level arg0_mf30c840e8ce5225c,
         BlockPos arg1_mf30c840e8ce5225c,
         BlockState arg2_mf30c840e8ce5225c,
         int arg3_mf30c840e8ce5225c,
         int arg4_mf30c840e8ce5225c
      ) {
         arg0_mf30c840e8ce5225c.blockEvent(EnderChestBlockEntity.this.worldPosition, Blocks.ENDER_CHEST, 1, arg4_mf30c840e8ce5225c);
      }
   };

   public EnderChestBlockEntity(BlockPos arg0_m38a9cd281a91c311, BlockState arg1_m38a9cd281a91c311) {
      super(BlockEntityType.ENDER_CHEST, arg0_m38a9cd281a91c311, arg1_m38a9cd281a91c311);
   }

   public void recheckOpen() {
      if (!this.remove) {
         this.openersCounter.recheckOpeners(this.getLevel(), this.getBlockPos(), this.getBlockState());
      }
   }

   public void stopOpen(Player arg0_m938ed2c2f49d287e) {
      if (!this.remove && !arg0_m938ed2c2f49d287e.isSpectator()) {
         this.openersCounter.decrementOpeners(arg0_m938ed2c2f49d287e, this.getLevel(), this.getBlockPos(), this.getBlockState());
      }
   }

   public void startOpen(Player arg0_m29abecce6f0abe79) {
      if (!this.remove && !arg0_m29abecce6f0abe79.isSpectator()) {
         this.openersCounter.incrementOpeners(arg0_m29abecce6f0abe79, this.getLevel(), this.getBlockPos(), this.getBlockState());
      }
   }

   public boolean stillValid(Player arg0_mf2a652fa0e15a752) {
      return Container.stillValidBlockEntity(this, arg0_mf2a652fa0e15a752);
   }

   @Override
   public boolean triggerEvent(int arg0_ma8e0d7511e520ae8, int arg1_ma8e0d7511e520ae8) {
      if (arg0_ma8e0d7511e520ae8 == 1) {
         this.chestLidController.shouldBeOpen(arg1_ma8e0d7511e520ae8 > 0);
         return true;
      } else {
         return super.triggerEvent(arg0_ma8e0d7511e520ae8, arg1_ma8e0d7511e520ae8);
      }
   }

   public static void lidAnimateTick(
      Level arg0_m891fb8f53f8ddb24, BlockPos arg1_m891fb8f53f8ddb24, BlockState arg2_m891fb8f53f8ddb24, EnderChestBlockEntity arg3_m891fb8f53f8ddb24
   ) {
      arg3_m891fb8f53f8ddb24.chestLidController.tickLid();
   }

   @Override
   public float getOpenNess(float arg0_m1a0c30055eb13195) {
      return this.chestLidController.getOpenness(arg0_m1a0c30055eb13195);
   }
}
