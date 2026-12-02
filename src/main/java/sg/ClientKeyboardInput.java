package sg;

import britva.client.BritvaClient;
import britva.client.event.impl.MoveControlEvent;
import britva.client.event.impl.MovementInputEvent;
import britva.client.module.impl.combat.AutoSwap;
import britva.client.module.impl.movement.InvWalk;
import britva.client.module.impl.player.ElytraHelper;
import britva.client.module.impl.utils.Bots;
import britva.client.module.impl.utils.ClickHelper;
import britva.client.module.impl.utils.FTHelper;
import britva.client.module.impl.utils.SplashHelper;
import britva.client.screen.alpha.AlphaNoticeScreen;
import britva.client.screen.basefinder.BaseFinderGui;
import britva.client.screen.changelog.ChangelogScreen;
import britva.client.screen.equalizer.EqualizerGui;
import britva.client.screen.gui.ClickGui;
import britva.client.screen.loot.LootGui;
import britva.client.ui.setting.TextSettingComponent;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.ShulkerBoxScreen;
import net.minecraft.client.gui.screens.inventory.SignEditScreen;
import net.minecraft.client.player.ClientInput;
import net.minecraft.world.entity.player.Input;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ClientKeyboardInput extends ClientInput {
   private final Options options;
   private static final float APPLIED_BACKWARD_IMPULSE = -1.0F;
   private static final float APPLIED_RIGHT_IMPULSE = -1.0F;
   private static final float EVENT_BACKWARD_IMPULSE = -1.0F;
   private static final float EVENT_RIGHT_IMPULSE = -1.0F;

   @Override
   public void tick() {
      Minecraft minecraft = Minecraft.getInstance();
      long windowHandle = minecraft.getWindow().getWindow();
      boolean priceEditorFocused = minecraft.screen instanceof AbstractContainerScreen<?> containerScreen
         && containerScreen.inlinePriceEditor != null
         && containerScreen.inlinePriceEditor.hasFocusedInput();
      boolean inputOwnedByScreen = minecraft.screen instanceof ChatScreen
         || minecraft.screen instanceof SignEditScreen
         || minecraft.screen instanceof ShulkerBoxScreen
         || priceEditorFocused
         || Bots.isAnyFieldFocused()
         || sg.DiscordPresenceSettingsScreen.isEditingText()
         || BaseFinderGui.isCurrentInputFocused()
         || sg.ContainerItemSearch.isCurrentSearchFocused()
         || EqualizerGui.isNameFocused()
         || LootGui.isSearchFocused()
         || AlphaNoticeScreen.isOpen()
         || ChangelogScreen.isOpen()
         || sg.FpvDroneController.isInputOwner()
         || ClickGui.isSearchFocused()
         || minecraft.screen == BritvaClient.getInstance().getClickGui() && TextSettingComponent.isAnyInputFocused();
      ElytraHelper elytraHelper = ElytraHelper.INSTANCE.get();
      boolean elytraSwapBlocksInput = elytraHelper != null && elytraHelper.isEnabled() && elytraHelper.isSwapInputBlocked();
      AutoSwap autoSwap = AutoSwap.INSTANCE.get();
      boolean autoSwapBlocksInput = autoSwap != null && autoSwap.isEnabled() && autoSwap.isSwapActive();
      ClickHelper clickHelper = ClickHelper.INSTANCE;
      boolean pearlUseBlocksInput = clickHelper != null
         && clickHelper.isEnabled()
         && clickHelper.isPearlUseActive();
      FTHelper funTimeHelper = FTHelper.INSTANCE;
      boolean funTimeActionBlocksInput = funTimeHelper != null
         && funTimeHelper.isEnabled()
         && funTimeHelper.isBusy();
      SplashHelper splashHelper = SplashHelper.INSTANCE;
      boolean splashActionBlocksInput = splashHelper != null
         && splashHelper.isEnabled()
         && splashHelper.isBusy();
      boolean inventoryUseBlocksInput = sg.InventoryActions.isInventoryUseBusy();
      if (!inputOwnedByScreen
         && !elytraSwapBlocksInput
         && !autoSwapBlocksInput
         && !inventoryUseBlocksInput
         && !pearlUseBlocksInput
         && !funTimeActionBlocksInput
         && !splashActionBlocksInput) {
         boolean screenOpen = minecraft.screen != null;
         boolean inventoryWalkEnabled = InvWalk.INSTANCE.get().isActiveForPrimarySession();
         if (screenOpen && !inventoryWalkEnabled) {
            this.keyPresses = new Input(false, false, false, false, false, false, false);
            this.forwardImpulse = 0.0F;
            this.leftImpulse = 0.0F;
         } else {
            boolean forwardPressed;
            boolean backwardPressed;
            boolean leftPressed;
            boolean rightPressed;
            boolean jumpPressed;
            boolean shiftPressed;
            if (screenOpen) {
               forwardPressed = InputConstants.isKeyDown(windowHandle, this.options.keyUp.key.getValue());
               backwardPressed = InputConstants.isKeyDown(windowHandle, this.options.keyDown.key.getValue());
               leftPressed = InputConstants.isKeyDown(windowHandle, this.options.keyLeft.key.getValue());
               rightPressed = InputConstants.isKeyDown(windowHandle, this.options.keyRight.key.getValue());
               jumpPressed = InputConstants.isKeyDown(windowHandle, this.options.keyJump.key.getValue());
               shiftPressed = false;
            } else {
               forwardPressed = InputConstants.isKeyDown(windowHandle, this.options.keyUp.key.getValue());
               backwardPressed = InputConstants.isKeyDown(windowHandle, this.options.keyDown.key.getValue());
               leftPressed = InputConstants.isKeyDown(windowHandle, this.options.keyLeft.key.getValue());
               rightPressed = InputConstants.isKeyDown(windowHandle, this.options.keyRight.key.getValue());
               jumpPressed = InputConstants.isKeyDown(windowHandle, this.options.keyJump.key.getValue());
               shiftPressed = InputConstants.isKeyDown(windowHandle, this.options.keyShift.key.getValue());
            }

            MoveControlEvent moveControls = new MoveControlEvent(
               forwardPressed,
               leftPressed,
               backwardPressed,
               rightPressed,
               jumpPressed,
               shiftPressed
            );
            BritvaClient.getInstance().getEventBus().post(moveControls);
            this.applyMoveControls(moveControls);
            this.postMovementInputEvent();
         }
      } else {
         this.keyPresses = new Input(false, false, false, false, false, false, false);
         this.forwardImpulse = 0.0F;
         this.leftImpulse = 0.0F;
      }
   }

   private void applyMoveControls(MoveControlEvent moveControls) {
      boolean sprintPressed = this.options.keySprint.isDown();
      this.keyPresses = new Input(
         moveControls.isForward(),
         moveControls.isBackward(),
         moveControls.isLeft(),
         moveControls.isRight(),
         moveControls.isJump(),
         moveControls.isShift(),
         sprintPressed
      );
      this.forwardImpulse = this.keyPresses.forward() == this.keyPresses.backward() ? 0.0F : (this.keyPresses.forward() ? 1.0F : APPLIED_BACKWARD_IMPULSE);
      this.leftImpulse = this.keyPresses.left() == this.keyPresses.right() ? 0.0F : (this.keyPresses.left() ? 1.0F : APPLIED_RIGHT_IMPULSE);
   }

   private void postMovementInputEvent() {
      this.forwardImpulse = this.keyPresses.forward() == this.keyPresses.backward() ? 0.0F : (this.keyPresses.forward() ? 1.0F : EVENT_BACKWARD_IMPULSE);
      this.leftImpulse = this.keyPresses.left() == this.keyPresses.right() ? 0.0F : (this.keyPresses.left() ? 1.0F : EVENT_RIGHT_IMPULSE);
      MovementInputEvent movementInput = new MovementInputEvent(
         this.forwardImpulse,
         this.leftImpulse,
         this.keyPresses.jump(),
         this.keyPresses.shift(),
         this.keyPresses.forward(),
         this.keyPresses.backward(),
         this.keyPresses.right(),
         this.keyPresses.left(),
         this.keyPresses.sprint()
      );
      BritvaClient.getInstance().getEventBus().post(movementInput);
      this.forwardImpulse = movementInput.getForwardImpulse();
      this.leftImpulse = movementInput.getLeftImpulse();
      this.keyPresses = new Input(
         this.forwardImpulse > 0.0F,
         this.forwardImpulse < 0.0F,
         this.leftImpulse > 0.0F,
         this.leftImpulse < 0.0F,
         movementInput.isJump(),
         this.keyPresses.shift(),
         this.keyPresses.sprint()
      );
   }

   public ClientKeyboardInput(Options options) {
      this.options = options;
   }
}
