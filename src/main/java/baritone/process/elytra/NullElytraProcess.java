package baritone.process.elytra;

import baritone.Baritone;
import baritone.api.pathing.goals.Goal;
import baritone.api.process.IElytraProcess;
import baritone.api.process.PathingCommand;
import baritone.utils.BaritoneProcessHelper;
import net.minecraft.core.BlockPos;

public final class NullElytraProcess extends BaritoneProcessHelper implements IElytraProcess {
   @Override
   public String displayName0() {
      return "NullElytraProcess";
   }

   @Override
   public boolean isLoaded() {
      return false;
   }

   @Override
   public boolean isSafeToCancel() {
      return true;
   }

   public NullElytraProcess(Baritone arg0_m8d841d0e37f984b1) {
      super(arg0_m8d841d0e37f984b1);
   }

   @Override
   public void repackChunks() {
      throw new UnsupportedOperationException("Called repackChunks() on NullElytraBehavior");
   }

   @Override
   public boolean isActive() {
      return false;
   }

   @Override
   public void pathTo(Goal arg0_m5eb9aa7e5dd3b0fc) {
      throw new UnsupportedOperationException("Called pathTo() on NullElytraBehavior");
   }

   @Override
   public PathingCommand onTick(boolean arg0_mf6820068511a1690, boolean arg1_mf6820068511a1690) {
      throw new UnsupportedOperationException("Called onTick on NullElytraProcess");
   }

   @Override
   public BlockPos currentDestination() {
      return null;
   }

   @Override
   public void onLostControl() {
   }

   @Override
   public void resetState() {
   }

   @Override
   public void pathTo(BlockPos arg0_ma0134503f9aaa3d0) {
      throw new UnsupportedOperationException("Called pathTo() on NullElytraBehavior");
   }
}
