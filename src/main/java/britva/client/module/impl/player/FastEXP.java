package britva.client.module.impl.player;

import britva.client.event.Subscribe;
import britva.client.event.impl.PlayerUpdateEvent;
import britva.client.module.api.Category;
import britva.client.module.api.Module;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.AnvilBlock;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.CraftingTableBlock;
import net.minecraft.world.level.block.EnderChestBlock;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.level.block.TrappedChestBlock;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

public class FastEXP extends Module {
   private static final String MODULE_NAME = "FastEXP";
   private static final String DESCRIPTION = "Отключает кд на пузырьки опыта";

   public FastEXP() {
      super(MODULE_NAME, Category.Player, -1, DESCRIPTION);
   }

   private boolean isTargetingInteractiveBlock() {
      if (mc.level != null && mc.hitResult != null) {
         if (mc.hitResult.getType() != HitResult.Type.BLOCK) {
            return false;
         } else if (!(mc.hitResult instanceof BlockHitResult blockHit)) {
            return false;
         } else {
            Block block = mc.level.getBlockState(blockHit.getBlockPos()).getBlock();
            return block instanceof ChestBlock
               || block instanceof BarrelBlock
               || block instanceof AnvilBlock
               || block instanceof EnderChestBlock
               || block instanceof ShulkerBoxBlock
               || block instanceof CraftingTableBlock
               || block instanceof TrappedChestBlock;
         }
      } else {
         return false;
      }
   }

   @Subscribe
   public void onPlayerUpdate(PlayerUpdateEvent event) {
      if (mc.player.getMainHandItem().getItem() == Items.EXPERIENCE_BOTTLE || mc.player.getOffhandItem().getItem() == Items.EXPERIENCE_BOTTLE) {
         if (this.isTargetingInteractiveBlock()) {
            return;
         }

         mc.rightClickDelay = 0;
      }
   }
}
