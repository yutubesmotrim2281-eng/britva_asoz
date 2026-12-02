package baritone.utils;

import baritone.Baritone;
import baritone.api.process.IBaritoneProcess;
import baritone.api.utils.Helper;
import baritone.api.utils.IPlayerContext;
import britva.client.bot.BotSession;
import britva.client.bot.BotSessionManager;

public abstract class BaritoneProcessHelper implements IBaritoneProcess, Helper {
   protected final Baritone baritone;
   protected final IPlayerContext ctx;

   public BaritoneProcessHelper(Baritone arg0_m2390530574d74fa1) {
      this.baritone = arg0_m2390530574d74fa1;
      this.ctx = arg0_m2390530574d74fa1.getPlayerContext();
   }

   @Override
   public BotSession logOwner() {
      BotSession local1_1_ma3401bcc13e718c4 = BotSessionManager.getInstance().findSessionForBaritone(this.baritone);
      return local1_1_ma3401bcc13e718c4 != null ? local1_1_ma3401bcc13e718c4 : Helper.super.logOwner();
   }

   @Override
   public boolean isTemporary() {
      return false;
   }
}
