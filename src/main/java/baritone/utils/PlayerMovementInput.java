package baritone.utils;

import baritone.api.utils.input.Input;
import britva.client.BritvaClient;
import britva.client.event.impl.MovementInputEvent;
import net.minecraft.client.player.ClientInput;

public class PlayerMovementInput extends ClientInput {
   private final InputOverrideHandler handler;

   @Override
   public void tick() {
      this.leftImpulse = 0.0F;
      this.forwardImpulse = 0.0F;
      boolean local1_1_maeb50652602e4a2b = this.handler.shouldJump();
      boolean local2_2_maeb50652602e4a2b = this.handler.isInputForcedDown(Input.MOVE_FORWARD);
      if (local2_2_maeb50652602e4a2b) {
         this.forwardImpulse++;
      }

      boolean local3_4_maeb50652602e4a2b = this.handler.isInputForcedDown(Input.MOVE_BACK);
      if (local3_4_maeb50652602e4a2b) {
         this.forwardImpulse--;
      }

      boolean local4_6_maeb50652602e4a2b = this.handler.isInputForcedDown(Input.MOVE_LEFT);
      if (local4_6_maeb50652602e4a2b) {
         this.leftImpulse++;
      }

      boolean local5_8_maeb50652602e4a2b = this.handler.isInputForcedDown(Input.MOVE_RIGHT);
      if (local5_8_maeb50652602e4a2b) {
         this.leftImpulse--;
      }

      boolean local6_10_maeb50652602e4a2b = this.handler.isInputForcedDown(Input.SNEAK);
      int local7_11_maeb50652602e4a2b = this.handler.fallGuardMode(this.forwardImpulse, this.leftImpulse, local1_1_maeb50652602e4a2b);
      if (local7_11_maeb50652602e4a2b == 2) {
         this.forwardImpulse = 0.0F;
         this.leftImpulse = 0.0F;
         local2_2_maeb50652602e4a2b = false;
         local3_4_maeb50652602e4a2b = false;
         local4_6_maeb50652602e4a2b = false;
         local5_8_maeb50652602e4a2b = false;
         local1_1_maeb50652602e4a2b = false;
         local6_10_maeb50652602e4a2b = true;
      } else if (local7_11_maeb50652602e4a2b == 1) {
         local6_10_maeb50652602e4a2b = true;
      }

      int local8_14_maeb50652602e4a2b = this.handler.knockAirKeys(this.forwardImpulse, this.leftImpulse);
      if (local8_14_maeb50652602e4a2b >= 0 && local7_11_maeb50652602e4a2b != 2) {
         local2_2_maeb50652602e4a2b = (local8_14_maeb50652602e4a2b & 1) != 0;
         local3_4_maeb50652602e4a2b = (local8_14_maeb50652602e4a2b & 64) != 0;
         local4_6_maeb50652602e4a2b = (local8_14_maeb50652602e4a2b & 2) != 0;
         local5_8_maeb50652602e4a2b = (local8_14_maeb50652602e4a2b & 4) != 0;
         this.forwardImpulse = (local2_2_maeb50652602e4a2b ? 1.0F : 0.0F) - (local3_4_maeb50652602e4a2b ? 1.0F : 0.0F);
         this.leftImpulse = (local4_6_maeb50652602e4a2b ? 1.0F : 0.0F) - (local5_8_maeb50652602e4a2b ? 1.0F : 0.0F);
      }

      boolean local9_35_maeb50652602e4a2b = this.handler.isInputForcedDown(Input.SPRINT)
         || this.handler.ctx.player() != null && this.handler.ctx.player().isSprinting();
      MovementInputEvent local10_36_maeb50652602e4a2b = new MovementInputEvent(
         this.forwardImpulse,
         this.leftImpulse,
         local1_1_maeb50652602e4a2b,
         local6_10_maeb50652602e4a2b,
         local2_2_maeb50652602e4a2b,
         local3_4_maeb50652602e4a2b,
         local5_8_maeb50652602e4a2b,
         local4_6_maeb50652602e4a2b,
         local9_35_maeb50652602e4a2b
      );
      BritvaClient.getInstance().getEventBus().post(local10_36_maeb50652602e4a2b);
      local1_1_maeb50652602e4a2b = local10_36_maeb50652602e4a2b.isJump();
      this.keyPresses = new net.minecraft.world.entity.player.Input(
         local2_2_maeb50652602e4a2b,
         local3_4_maeb50652602e4a2b,
         local4_6_maeb50652602e4a2b,
         local5_8_maeb50652602e4a2b,
         local1_1_maeb50652602e4a2b,
         local6_10_maeb50652602e4a2b,
         local9_35_maeb50652602e4a2b
      );
   }

   PlayerMovementInput(InputOverrideHandler arg0_m1a029e86d6034171) {
      this.handler = arg0_m1a029e86d6034171;
   }
}
