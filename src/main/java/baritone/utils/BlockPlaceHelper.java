package baritone.utils;

import baritone.Baritone;
import baritone.api.utils.IPlayerContext;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import sg.BotDebugLog;

public class BlockPlaceHelper {
   private static final int BASE_PLACE_DELAY = 1;
   private final IPlayerContext ctx;
   private int rightClickTimer;

   public void tick(boolean arg0_m61c971f1c5c17e65) {
      if (this.rightClickTimer > 0) {
         this.rightClickTimer--;
      } else {
         HitResult local2_2_m61c971f1c5c17e65 = this.ctx.objectMouseOver();
         if (arg0_m61c971f1c5c17e65
            && !this.ctx.player().isHandsBusy()
            && local2_2_m61c971f1c5c17e65 != null
            && local2_2_m61c971f1c5c17e65.getType() == HitResult.Type.BLOCK) {
            this.rightClickTimer = Baritone.settings().rightClickSpeed.value - 1;

            for (InteractionHand local6_6_m61c971f1c5c17e65 : InteractionHand.values()) {
               InteractionResult local7_7_m61c971f1c5c17e65 = this.ctx
                  .playerController()
                  .processRightClickBlock(this.ctx.player(), this.ctx.world(), local6_6_m61c971f1c5c17e65, (BlockHitResult)local2_2_m61c971f1c5c17e65);
               sg.BotDebugLog.logChanged(
                  "place",
                  "итог " + local6_6_m61c971f1c5c17e65,
                  "установка "
                     + ((BlockHitResult)local2_2_m61c971f1c5c17e65).getBlockPos()
                     + " грань="
                     + ((BlockHitResult)local2_2_m61c971f1c5c17e65).getDirection()
                     + " рука="
                     + local6_6_m61c971f1c5c17e65
                     + " предмет="
                     + this.ctx.player().getItemInHand(local6_6_m61c971f1c5c17e65).getItem()
                     + " итог="
                     + local7_7_m61c971f1c5c17e65
               );
               if (local7_7_m61c971f1c5c17e65 == InteractionResult.SUCCESS) {
                  this.ctx.player().swing(local6_6_m61c971f1c5c17e65);
                  return;
               }

               if (!this.ctx.player().getItemInHand(local6_6_m61c971f1c5c17e65).isEmpty()
                  && this.ctx.playerController().processRightClick(this.ctx.player(), this.ctx.world(), local6_6_m61c971f1c5c17e65)
                     == InteractionResult.SUCCESS) {
                  return;
               }
            }
         }
      }
   }

   BlockPlaceHelper(IPlayerContext arg0_m3f38eb140f6963d2) {
      this.ctx = arg0_m3f38eb140f6963d2;
   }
}
