package net.minecraft.world.entity.vehicle;

import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.piglin.PiglinAi;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;

public class MinecartChest extends AbstractMinecartContainer {
   @Override
   public int getDefaultDisplayOffset() {
      return 8;
   }

   @Override
   public AbstractContainerMenu createMenu(int arg0_mf924c116181c0c92, Inventory arg1_mf924c116181c0c92) {
      return ChestMenu.threeRows(arg0_mf924c116181c0c92, arg1_mf924c116181c0c92, this);
   }

   @Override
   public BlockState getDefaultDisplayBlockState() {
      return Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.NORTH);
   }

   @Override
   public InteractionResult interact(Player arg0_m047c451c15422183, InteractionHand arg1_m047c451c15422183) {
      InteractionResult local3_1_m047c451c15422183 = this.interactWithContainerVehicle(arg0_m047c451c15422183);
      if (local3_1_m047c451c15422183.consumesAction() && arg0_m047c451c15422183.level() instanceof ServerLevel local4_2_m047c451c15422183) {
         this.gameEvent(GameEvent.CONTAINER_OPEN, arg0_m047c451c15422183);
         PiglinAi.angerNearbyPiglins(local4_2_m047c451c15422183, arg0_m047c451c15422183, true);
      }

      return local3_1_m047c451c15422183;
   }

   @Override
   public ItemStack getPickResult() {
      return new ItemStack(Items.CHEST_MINECART);
   }

   @Override
   protected Item getDropItem() {
      return Items.CHEST_MINECART;
   }

   @Override
   public int getContainerSize() {
      return 27;
   }

   public MinecartChest(EntityType<? extends MinecartChest> arg0_m29a065d06810db70, Level arg1_m29a065d06810db70) {
      super(arg0_m29a065d06810db70, arg1_m29a065d06810db70);
   }

   @Override
   public void stopOpen(Player arg0_m4fb4ea6d383afd3b) {
      this.level().gameEvent(GameEvent.CONTAINER_CLOSE, this.position(), GameEvent.Context.of(arg0_m4fb4ea6d383afd3b));
   }
}
