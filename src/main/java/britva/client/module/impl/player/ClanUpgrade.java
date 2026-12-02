package britva.client.module.impl.player;

import britva.client.chat.ClientChat;
import britva.client.event.Subscribe;
import britva.client.event.impl.PlayerUpdateEvent;
import britva.client.module.api.Category;
import britva.client.module.api.Module;
import britva.client.util.rotation.CameraRotationHandler;
import britva.client.util.rotation.Rotation;
import britva.client.util.rotation.SmoothRotationHandler;
import britva.client.util.time.Stopwatch;
import net.minecraft.core.BlockPos;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import sg.LazyValue;

public class ClanUpgrade extends Module {
   public static sg.LazyValue<ClanUpgrade> INSTANCE = sg.LazyValue.of(() -> Module.getModule(ClanUpgrade.class));
   boolean breakReady = false;
   boolean placementCycleActive = false;
   boolean breakCompleted = false;
   boolean placementCompleted = false;
   private float вС;
   private float вЗ;
   private float вЮ;
   Stopwatch cycleTimer;
   private static final String MODULE_NAME = "ClanUpgrade";
   private static final String DESCRIPTION = "Автоматически прокачивает клан с помощью редстоуна";
   private static final float INITIAL_PITCH = 90.0F;
   private static final float INITIAL_INTERPOLATION_FACTOR = 0.1F;
   private static final String NO_REDSTONE_MESSAGE = "Нет редстоуна в инвентаре";
   private static final float DOWNWARD_PITCH = 90.0F;
   private static final float AIM_YAW_DIVISOR = 1.5F;
   private static final float AIM_PITCH_DIVISOR = 1.5F;
   private static final float RETURN_YAW_DIVISOR = 1.5F;
   private static final float RETURN_PITCH_DIVISOR = 1.5F;
   private static final String PLACEMENT_REDSTONE_MARKER = "redstone";
   private static final double MIN_PLACEMENT_PITCH = 89.5;
   private static final String BREAK_REDSTONE_MARKER = "redstone";
   private static final String CLOSE_SCREEN_MESSAGE = "закройте гуи и потом включайте функцию";
   private static final String ENABLE_NO_REDSTONE_MESSAGE = "Нет редстоуна в инвентаре";

   @Subscribe
   public void onPlayerUpdate(PlayerUpdateEvent event) {
      if (mc.player.getMainHandItem().getItem() != Items.REDSTONE) {
         int redstoneSlot = this.findInventoryItem(Items.REDSTONE);
         if (redstoneSlot == -1) {
            ClientChat.send(NO_REDSTONE_MESSAGE);
            this.setEnabled(false);
            return;
         }

         if (redstoneSlot < 9) {
            if (mc.player.getInventory().selected != redstoneSlot) {
               mc.player.getInventory().selected = redstoneSlot;
            }
         } else {
            int swapHotbarSlot = 4;
            mc.gameMode.handleInventoryMouseClick(0, redstoneSlot, swapHotbarSlot, ClickType.SWAP, mc.player);
            mc.player.getInventory().selected = swapHotbarSlot;
         }
      }

      SmoothRotationHandler.aim(new Rotation(CameraRotationHandler.getYaw(), DOWNWARD_PITCH), AIM_YAW_DIVISOR, AIM_PITCH_DIVISOR, RETURN_YAW_DIVISOR, RETURN_PITCH_DIVISOR, 1, 3, false);
      if (!this.placementCycleActive && !this.breakReady) {
         HitResult placementHit = mc.hitResult;
         if (placementHit != null && placementHit.getType() == HitResult.Type.BLOCK) {
            BlockHitResult placementBlockHit = (BlockHitResult)placementHit;
            BlockPos placementPos = placementBlockHit.getBlockPos();
            BlockState placementState = mc.level.getBlockState(placementPos);
            Block placementBlock = placementState.getBlock();
            if (!placementBlock.getDescriptionId().contains(PLACEMENT_REDSTONE_MARKER) && mc.player.getXRot() >= MIN_PLACEMENT_PITCH) {
               mc.startUseItem();
               this.placementCompleted = true;
               this.placementCycleActive = true;
               this.breakReady = false;
               this.cycleTimer.reset();
            }
         }
      }

      if (this.placementCompleted && this.cycleTimer.hasElapsed(1.0, true)) {
         this.placementCompleted = false;
         this.breakReady = true;
      }

      if (this.breakReady && this.placementCycleActive) {
         HitResult breakHit = mc.hitResult;
         if (breakHit != null && breakHit.getType() == HitResult.Type.BLOCK) {
            BlockHitResult breakBlockHit = (BlockHitResult)breakHit;
            BlockPos breakPos = breakBlockHit.getBlockPos();
            BlockState breakState = mc.level.getBlockState(breakPos);
            Block breakBlock = breakState.getBlock();
            if (breakBlock.getDescriptionId().contains(BREAK_REDSTONE_MARKER)) {
               mc.startAttack();
               this.breakCompleted = true;
               this.breakReady = false;
               this.cycleTimer.reset();
            }
         }
      }

      if (this.breakCompleted && this.cycleTimer.hasElapsed(1.0, true)) {
         this.breakCompleted = false;
         this.placementCycleActive = false;
      }
   }

   private int findInventoryItem(Item item) {
      for (int slot = 0; slot < mc.player.getInventory().items.size(); slot++) {
         if (mc.player.getInventory().getItem(slot).getItem() == item) {
            return slot;
         }
      }

      return -1;
   }

   public ClanUpgrade() {
      super(MODULE_NAME, Category.Player, -1, DESCRIPTION);
      this.вЗ = INITIAL_PITCH;
      this.вЮ = INITIAL_INTERPOLATION_FACTOR;
      this.cycleTimer = new Stopwatch();
   }

   private float interpolate(float from, float to, float progress) {
      return from + (to - from) * progress;
   }

   @Override
   public void onEnabled() {
      super.onEnabled();
      if (mc.screen != null) {
         ClientChat.send(CLOSE_SCREEN_MESSAGE);
         this.setEnabled(false);
      }

      if (mc.player.getMainHandItem().getItem() != Items.REDSTONE) {
         int redstoneSlot = this.findInventoryItem(Items.REDSTONE);
         if (redstoneSlot == -1) {
            ClientChat.send(ENABLE_NO_REDSTONE_MESSAGE);
            this.setEnabled(false);
            return;
         }
      }

      this.breakReady = false;
      this.placementCycleActive = false;
      this.placementCompleted = false;
      this.breakCompleted = false;
      this.cycleTimer.reset();
   }
}
