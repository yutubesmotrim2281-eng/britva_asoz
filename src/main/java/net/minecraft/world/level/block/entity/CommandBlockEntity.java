package net.minecraft.world.level.block.entity;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BaseCommandBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CommandBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;

public class CommandBlockEntity extends BlockEntity {
   private boolean powered;
   private boolean auto;
   private boolean conditionMet;
   private final BaseCommandBlock commandBlock = new BaseCommandBlock() {
      @Override
      public boolean isValid() {
         return !CommandBlockEntity.this.isRemoved();
      }

      @Override
      public CommandSourceStack createCommandSourceStack() {
         Direction var1 = CommandBlockEntity.this.getBlockState().getValue(CommandBlock.FACING);
         return new CommandSourceStack(
            this,
            Vec3.atCenterOf(CommandBlockEntity.this.worldPosition),
            new Vec2(0.0F, var1.toYRot()),
            this.getLevel(),
            2,
            this.getName().getString(),
            this.getName(),
            this.getLevel().getServer(),
            null
         );
      }

      @Override
      public Vec3 getPosition() {
         return Vec3.atCenterOf(CommandBlockEntity.this.worldPosition);
      }

      @Override
      public ServerLevel getLevel() {
         return (ServerLevel)CommandBlockEntity.this.level;
      }

      @Override
      public void setCommand(String var1) {
         super.setCommand(var1);
         CommandBlockEntity.this.setChanged();
      }

      @Override
      public void onUpdated() {
         BlockState var1 = CommandBlockEntity.this.level.getBlockState(CommandBlockEntity.this.worldPosition);
         this.getLevel().sendBlockUpdated(CommandBlockEntity.this.worldPosition, var1, var1, 3);
      }
   };

   public boolean wasConditionMet() {
      return this.conditionMet;
   }

   private void scheduleTick() {
      Block local1_1_mb70c5b57bb75fa20 = this.getBlockState().getBlock();
      if (local1_1_mb70c5b57bb75fa20 instanceof CommandBlock) {
         this.markConditionMet();
         this.level.scheduleTick(this.worldPosition, local1_1_mb70c5b57bb75fa20, 1);
      }
   }

   public BaseCommandBlock getCommandBlock() {
      return this.commandBlock;
   }

   public CommandBlockEntity(BlockPos arg0_m6cd33ebdbdbdfe19, BlockState arg1_m6cd33ebdbdbdfe19) {
      super(BlockEntityType.COMMAND_BLOCK, arg0_m6cd33ebdbdbdfe19, arg1_m6cd33ebdbdbdfe19);
   }

   @Override
   public void removeComponentsFromTag(CompoundTag arg0_m7d9aee0b202c23ed) {
      super.removeComponentsFromTag(arg0_m7d9aee0b202c23ed);
      arg0_m7d9aee0b202c23ed.remove("CustomName");
      arg0_m7d9aee0b202c23ed.remove("conditionMet");
      arg0_m7d9aee0b202c23ed.remove("powered");
   }

   @Override
   protected void saveAdditional(CompoundTag arg0_mfc2e0842d741fbe4, HolderLookup.Provider arg1_mfc2e0842d741fbe4) {
      super.saveAdditional(arg0_mfc2e0842d741fbe4, arg1_mfc2e0842d741fbe4);
      this.commandBlock.save(arg0_mfc2e0842d741fbe4, arg1_mfc2e0842d741fbe4);
      arg0_mfc2e0842d741fbe4.putBoolean("powered", this.isPowered());
      arg0_mfc2e0842d741fbe4.putBoolean("conditionMet", this.wasConditionMet());
      arg0_mfc2e0842d741fbe4.putBoolean("auto", this.isAutomatic());
   }

   @Override
   protected void applyImplicitComponents(BlockEntity.DataComponentInput arg0_m8c115f759c6c9b1b) {
      super.applyImplicitComponents(arg0_m8c115f759c6c9b1b);
      this.commandBlock.setCustomName(arg0_m8c115f759c6c9b1b.get(DataComponents.CUSTOM_NAME));
   }

   @Override
   protected void collectImplicitComponents(DataComponentMap.Builder arg0_m14ca02b3628647c0) {
      super.collectImplicitComponents(arg0_m14ca02b3628647c0);
      arg0_m14ca02b3628647c0.set(DataComponents.CUSTOM_NAME, this.commandBlock.getCustomName());
   }

   public boolean isPowered() {
      return this.powered;
   }

   public boolean markConditionMet() {
      this.conditionMet = true;
      if (this.isConditional()) {
         BlockPos local1_1_mf95dcb94626c874a = this.worldPosition
            .relative(this.level.getBlockState(this.worldPosition).getValue(CommandBlock.FACING).getOpposite());
         if (this.level.getBlockState(local1_1_mf95dcb94626c874a).getBlock() instanceof CommandBlock) {
            BlockEntity local2_2_mf95dcb94626c874a = this.level.getBlockEntity(local1_1_mf95dcb94626c874a);
            this.conditionMet = local2_2_mf95dcb94626c874a instanceof CommandBlockEntity
               && ((CommandBlockEntity)local2_2_mf95dcb94626c874a).getCommandBlock().getSuccessCount() > 0;
         } else {
            this.conditionMet = false;
         }
      }

      return this.conditionMet;
   }

   public CommandBlockEntity.Mode getMode() {
      BlockState local1_1_mf9f775b3ff40d826 = this.getBlockState();
      if (local1_1_mf9f775b3ff40d826.is(Blocks.COMMAND_BLOCK)) {
         return CommandBlockEntity.Mode.REDSTONE;
      } else if (local1_1_mf9f775b3ff40d826.is(Blocks.REPEATING_COMMAND_BLOCK)) {
         return CommandBlockEntity.Mode.AUTO;
      } else {
         return local1_1_mf9f775b3ff40d826.is(Blocks.CHAIN_COMMAND_BLOCK) ? CommandBlockEntity.Mode.SEQUENCE : CommandBlockEntity.Mode.REDSTONE;
      }
   }

   public void onModeSwitch() {
      CommandBlockEntity.Mode local1_1_m614d02c9c5f4a90b = this.getMode();
      if (local1_1_m614d02c9c5f4a90b == CommandBlockEntity.Mode.AUTO && (this.powered || this.auto) && this.level != null) {
         this.scheduleTick();
      }
   }

   public void setPowered(boolean arg0_md87f6a01ed9014c5) {
      this.powered = arg0_md87f6a01ed9014c5;
   }

   public boolean isAutomatic() {
      return this.auto;
   }

   public boolean isConditional() {
      BlockState local1_1_m7c2975f4252b8786 = this.level.getBlockState(this.getBlockPos());
      return local1_1_m7c2975f4252b8786.getBlock() instanceof CommandBlock ? local1_1_m7c2975f4252b8786.getValue(CommandBlock.CONDITIONAL) : false;
   }

   public void setAutomatic(boolean arg0_m50cfb8231154c5f1) {
      boolean local2_1_m50cfb8231154c5f1 = this.auto;
      this.auto = arg0_m50cfb8231154c5f1;
      if (!local2_1_m50cfb8231154c5f1 && arg0_m50cfb8231154c5f1 && !this.powered && this.level != null && this.getMode() != CommandBlockEntity.Mode.SEQUENCE) {
         this.scheduleTick();
      }
   }

   @Override
   protected void loadAdditional(CompoundTag arg0_m48b524ff012b88d6, HolderLookup.Provider arg1_m48b524ff012b88d6) {
      super.loadAdditional(arg0_m48b524ff012b88d6, arg1_m48b524ff012b88d6);
      this.commandBlock.load(arg0_m48b524ff012b88d6, arg1_m48b524ff012b88d6);
      this.powered = arg0_m48b524ff012b88d6.getBoolean("powered");
      this.conditionMet = arg0_m48b524ff012b88d6.getBoolean("conditionMet");
      this.setAutomatic(arg0_m48b524ff012b88d6.getBoolean("auto"));
   }

   public enum Mode {
      SEQUENCE,
      AUTO,
      REDSTONE;
   }
}
