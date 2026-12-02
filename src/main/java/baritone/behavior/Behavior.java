package baritone.behavior;

import baritone.Baritone;
import baritone.api.behavior.IBehavior;
import baritone.api.utils.IPlayerContext;

public class Behavior implements IBehavior {
   public final Baritone baritone;
   public final IPlayerContext ctx;

   protected Behavior(Baritone arg0_me34a64379e70a059) {
      this.baritone = arg0_me34a64379e70a059;
      this.ctx = arg0_me34a64379e70a059.getPlayerContext();
   }
}
