package net.minecraft.world.entity.vehicle;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BaseSpawner;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class MinecartSpawner extends AbstractMinecart {
   private final BaseSpawner spawner = new BaseSpawner() {
      @Override
      public void broadcastEvent(Level arg0_m6215df84d82303aa, BlockPos arg1_m6215df84d82303aa, int arg2_m6215df84d82303aa) {
         arg0_m6215df84d82303aa.broadcastEntityEvent(MinecartSpawner.this, (byte)arg2_m6215df84d82303aa);
      }
   };
   private final Runnable ticker;

   public BaseSpawner getSpawner() {
      return this.spawner;
   }

   @Override
   protected void addAdditionalSaveData(CompoundTag arg0_m2d262b1b5b5ecbfb) {
      super.addAdditionalSaveData(arg0_m2d262b1b5b5ecbfb);
      this.spawner.save(arg0_m2d262b1b5b5ecbfb);
   }

   @Override
   public void tick() {
      super.tick();
      this.ticker.run();
   }

   @Override
   public void handleEntityEvent(byte arg0_me1de84437f570cf9) {
      this.spawner.onEventTriggered(this.level(), arg0_me1de84437f570cf9);
   }

   @Override
   public BlockState getDefaultDisplayBlockState() {
      return Blocks.SPAWNER.defaultBlockState();
   }

   @Override
   public ItemStack getPickResult() {
      return new ItemStack(Items.MINECART);
   }

   @Override
   protected void readAdditionalSaveData(CompoundTag arg0_mdb100acc94b3a92e) {
      super.readAdditionalSaveData(arg0_mdb100acc94b3a92e);
      this.spawner.load(this.level(), this.blockPosition(), arg0_mdb100acc94b3a92e);
   }

   private Runnable createTicker(Level arg0_mdfd0dc2ad178550c) {
      return arg0_mdfd0dc2ad178550c instanceof ServerLevel
         ? () -> this.spawner.serverTick((ServerLevel)arg0_mdfd0dc2ad178550c, this.blockPosition())
         : () -> this.spawner.clientTick(arg0_mdfd0dc2ad178550c, this.blockPosition());
   }

   @Override
   protected Item getDropItem() {
      return Items.MINECART;
   }

   public MinecartSpawner(EntityType<? extends MinecartSpawner> arg0_m34f4c7ceaf745678, Level arg1_m34f4c7ceaf745678) {
      super(arg0_m34f4c7ceaf745678, arg1_m34f4c7ceaf745678);
      this.ticker = this.createTicker(arg1_m34f4c7ceaf745678);
   }
}
