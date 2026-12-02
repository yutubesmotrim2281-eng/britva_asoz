package baritone.utils.player;

import baritone.api.utils.IPlayerController;
import britva.client.module.impl.player.MineBaritone;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;

public final class BaritonePlayerController implements IPlayerController {
   private final Minecraft mc;

   @Override
   public boolean clickBlock(BlockPos arg0_m235e85637a06c66d, Direction arg1_m235e85637a06c66d) {
      return MineBaritone.isOutsideRestrictedMineBounds(arg0_m235e85637a06c66d.getX(), arg0_m235e85637a06c66d.getY(), arg0_m235e85637a06c66d.getZ())
         ? false
         : this.mc.gameMode.startDestroyBlock(arg0_m235e85637a06c66d, arg1_m235e85637a06c66d);
   }

   @Override
   public boolean onPlayerDamageBlock(BlockPos arg0_m5c2f7ac4fdc2be21, Direction arg1_m5c2f7ac4fdc2be21) {
      return MineBaritone.isOutsideRestrictedMineBounds(arg0_m5c2f7ac4fdc2be21.getX(), arg0_m5c2f7ac4fdc2be21.getY(), arg0_m5c2f7ac4fdc2be21.getZ())
         ? false
         : this.mc.gameMode.continueDestroyBlock(arg0_m5c2f7ac4fdc2be21, arg1_m5c2f7ac4fdc2be21);
   }

   @Override
   public void windowClick(
      int arg0_mbab203d92f6289b1, int arg1_mbab203d92f6289b1, int arg2_mbab203d92f6289b1, ClickType arg3_mbab203d92f6289b1, Player arg4_mbab203d92f6289b1
   ) {
      this.mc
         .gameMode
         .handleInventoryMouseClick(arg0_mbab203d92f6289b1, arg1_mbab203d92f6289b1, arg2_mbab203d92f6289b1, arg3_mbab203d92f6289b1, arg4_mbab203d92f6289b1);
   }

   @Override
   public void resetBlockRemoving() {
      this.mc.gameMode.stopDestroyBlock();
   }

   @Override
   public InteractionResult processRightClick(LocalPlayer arg0_m87cb682192d43921, Level arg1_m87cb682192d43921, InteractionHand arg2_m87cb682192d43921) {
      return this.mc.gameMode.useItem(arg0_m87cb682192d43921, arg2_m87cb682192d43921);
   }

   @Override
   public GameType getGameType() {
      return this.mc.gameMode.getPlayerMode();
   }

   @Override
   public InteractionResult processRightClickBlock(
      LocalPlayer arg0_mbf1713c26099500a, Level arg1_mbf1713c26099500a, InteractionHand arg2_mbf1713c26099500a, BlockHitResult arg3_mbf1713c26099500a
   ) {
      return this.mc.gameMode.useItemOn(arg0_mbf1713c26099500a, arg2_mbf1713c26099500a, arg3_mbf1713c26099500a);
   }

   @Override
   public boolean hasBrokenBlock() {
      return !this.mc.gameMode.isHittingBlock();
   }

   public BaritonePlayerController(Minecraft arg0_m376be70a21e1164f) {
      this.mc = arg0_m376be70a21e1164f;
   }

   @Override
   public void syncHeldItem() {
      this.mc.gameMode.callSyncCurrentPlayItem();
   }

   @Override
   public void setHittingBlock(boolean arg0_md14aab49651a05e7) {
      this.mc.gameMode.setIsHittingBlock(arg0_md14aab49651a05e7);
   }
}
