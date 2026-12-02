package baritone.behavior;

import baritone.Baritone;
import baritone.api.event.events.TickEvent;
import baritone.api.utils.Helper;
import baritone.utils.ToolSet;
import britva.client.bot.BotSession;
import britva.client.bot.BotSessionManager;
import britva.client.module.impl.player.XrayBaritone;
import java.util.ArrayList;
import java.util.OptionalInt;
import java.util.Random;
import java.util.function.Predicate;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public final class InventoryBehavior extends Behavior implements Helper {
   int ticksSinceLastInventoryMove;
   int[] lastTickRequestedMove;
   private final Random tempSlotPicker = new Random();

   private int firstValidThrowaway() {
      NonNullList<ItemStack> local1_1_m00b2b9181b740795 = this.ctx.player().getInventory().items;

      for (int local2_2_m00b2b9181b740795 = 0; local2_2_m00b2b9181b740795 < local1_1_m00b2b9181b740795.size(); local2_2_m00b2b9181b740795++) {
         if (Baritone.settings().acceptableThrowawayItems.value.contains(local1_1_m00b2b9181b740795.get(local2_2_m00b2b9181b740795).getItem())) {
            return local2_2_m00b2b9181b740795;
         }
      }

      return -1;
   }

   @Override
   public BotSession logOwner() {
      BotSession local1_1_m43ddd47551623549 = BotSessionManager.getInstance().findSessionForBaritone(this.baritone);
      return local1_1_m43ddd47551623549 != null ? local1_1_m43ddd47551623549 : Helper.super.logOwner();
   }

   public boolean throwaway(boolean arg0_mb7aba7f9faefb4c0, Predicate<? super ItemStack> arg1_mb7aba7f9faefb4c0) {
      return this.throwaway(arg0_mb7aba7f9faefb4c0, arg1_mb7aba7f9faefb4c0, Baritone.settings().allowInventory.value);
   }

   @Override
   public void onTick(TickEvent arg0_me33a60e2a31d8b8c) {
      if (Baritone.settings().allowInventory.value) {
         if (arg0_me33a60e2a31d8b8c.getType() != TickEvent.Type.OUT) {
            if (this.ctx.player().containerMenu == this.ctx.player().inventoryMenu) {
               this.ticksSinceLastInventoryMove++;

               boolean local2_5_me33a60e2a31d8b8c;
               try {
                  local2_5_me33a60e2a31d8b8c = BotSessionManager.getInstance().isModuleActiveForCurrentSession(XrayBaritone.INSTANCE.get());
               } catch (Throwable local3_7_me33a60e2a31d8b8c) {
                  local2_5_me33a60e2a31d8b8c = false;
               }

               if (local2_5_me33a60e2a31d8b8c) {
                  int local3_10_me33a60e2a31d8b8c = this.firstValidThrowaway();
                  if (local3_10_me33a60e2a31d8b8c >= 9) {
                     this.requestSwapWithHotBar(local3_10_me33a60e2a31d8b8c, 8);
                  }

                  if (this.lastTickRequestedMove != null) {
                     this.logDebug("Remembering to move " + this.lastTickRequestedMove[0] + " " + this.lastTickRequestedMove[1] + " from a previous tick");
                     this.requestSwapWithHotBar(this.lastTickRequestedMove[0], this.lastTickRequestedMove[1]);
                  }
               }
            }
         }
      }
   }

   public boolean selectThrowawayForLocation(boolean arg0_m6986b18187a199cf, int arg1_m6986b18187a199cf, int arg2_m6986b18187a199cf, int arg3_m6986b18187a199cf) {
      BlockState local5_1_m6986b18187a199cf = this.baritone
         .getBuilderProcess()
         .placeAt(
            arg1_m6986b18187a199cf,
            arg2_m6986b18187a199cf,
            arg3_m6986b18187a199cf,
            this.baritone.bsi.get0(arg1_m6986b18187a199cf, arg2_m6986b18187a199cf, arg3_m6986b18187a199cf)
         );
      if (local5_1_m6986b18187a199cf != null
         && this.throwaway(
            arg0_m6986b18187a199cf,
            arg1_m156cf9e539332f96 -> arg1_m156cf9e539332f96.getItem() instanceof BlockItem
               && local5_1_m6986b18187a199cf.equals(
                  ((BlockItem)arg1_m156cf9e539332f96.getItem())
                     .getBlock()
                     .getStateForPlacement(
                        new BlockPlaceContext(
                           new UseOnContext(
                              this.ctx.world(),
                              this.ctx.player(),
                              InteractionHand.MAIN_HAND,
                              arg1_m156cf9e539332f96,
                              new BlockHitResult(
                                 new Vec3(this.ctx.player().position().x, this.ctx.player().position().y, this.ctx.player().position().z),
                                 Direction.UP,
                                 this.ctx.playerFeet(),
                                 false
                              )
                           ) {}
                        )
                     )
               )
         )) {
         return true;
      }

      if (local5_1_m6986b18187a199cf != null
         && this.throwaway(
            arg0_m6986b18187a199cf,
            arg1_maf8b1aa48d8413e8 -> arg1_maf8b1aa48d8413e8.getItem() instanceof BlockItem
               && ((BlockItem)arg1_maf8b1aa48d8413e8.getItem()).getBlock().equals(local5_1_m6986b18187a199cf.getBlock())
         )) {
         return true;
      }

      for (Item local7_5_m6986b18187a199cf : Baritone.settings().acceptableThrowawayItems.value) {
         if (this.throwaway(arg0_m6986b18187a199cf, arg1_m7160960986553283 -> local7_5_m6986b18187a199cf.equals(arg1_m7160960986553283.getItem()))) {
            return true;
         }
      }

      return false;
   }

   public OptionalInt getTempHotbarSlot(Predicate<Integer> arg0_m2ce05b1e5088cc17) {
      ArrayList<Integer> local2_1_m2ce05b1e5088cc17 = new ArrayList<>();

      for (int local3_2_m2ce05b1e5088cc17 = 1; local3_2_m2ce05b1e5088cc17 < 8; local3_2_m2ce05b1e5088cc17++) {
         if (this.ctx.player().getInventory().items.get(local3_2_m2ce05b1e5088cc17).isEmpty()
            && !arg0_m2ce05b1e5088cc17.test(local3_2_m2ce05b1e5088cc17)
            && !this.reservedByHelper(local3_2_m2ce05b1e5088cc17)) {
            local2_1_m2ce05b1e5088cc17.add(local3_2_m2ce05b1e5088cc17);
         }
      }

      if (local2_1_m2ce05b1e5088cc17.isEmpty()) {
         for (int local3_5_m2ce05b1e5088cc17 = 1; local3_5_m2ce05b1e5088cc17 < 8; local3_5_m2ce05b1e5088cc17++) {
            if (!arg0_m2ce05b1e5088cc17.test(local3_5_m2ce05b1e5088cc17) && !this.reservedByHelper(local3_5_m2ce05b1e5088cc17)) {
               local2_1_m2ce05b1e5088cc17.add(local3_5_m2ce05b1e5088cc17);
            }
         }
      }

      return local2_1_m2ce05b1e5088cc17.isEmpty()
         ? OptionalInt.empty()
         : OptionalInt.of(local2_1_m2ce05b1e5088cc17.get(this.tempSlotPicker.nextInt(local2_1_m2ce05b1e5088cc17.size())));
   }

   private boolean reservedByHelper(int arg0_md631fdeb479cf5a9) {
      return XrayBaritone.isCurrentOwnerActive() && XrayBaritone.isManagedHotbarSlot(arg0_md631fdeb479cf5a9);
   }

   public InventoryBehavior(Baritone arg0_mf0a57712622b51ea) {
      super(arg0_mf0a57712622b51ea);
   }

   public boolean attemptToPutOnHotbar(int arg0_m3a8375991e75fe73, Predicate<Integer> arg1_m3a8375991e75fe73) {
      OptionalInt local3_1_m3a8375991e75fe73 = this.getTempHotbarSlot(arg1_m3a8375991e75fe73);
      return !local3_1_m3a8375991e75fe73.isPresent() || this.requestSwapWithHotBar(arg0_m3a8375991e75fe73, local3_1_m3a8375991e75fe73.getAsInt());
   }

   public boolean hasGenericThrowaway() {
      for (Item local2_2_mc2d9bdf141a92259 : Baritone.settings().acceptableThrowawayItems.value) {
         if (this.throwaway(false, arg1_mbd0bb1298f03382f -> local2_2_mc2d9bdf141a92259.equals(arg1_mbd0bb1298f03382f.getItem()))) {
            return true;
         }
      }

      return false;
   }

   public boolean throwaway(boolean arg0_m5f954f97a24e9c72, Predicate<? super ItemStack> arg1_m5f954f97a24e9c72, boolean arg2_m5f954f97a24e9c72) {
      LocalPlayer local4_1_m5f954f97a24e9c72 = this.ctx.player();
      NonNullList<ItemStack> local5_2_m5f954f97a24e9c72 = local4_1_m5f954f97a24e9c72.getInventory().items;

      for (int local6_3_m5f954f97a24e9c72 = 0; local6_3_m5f954f97a24e9c72 < 9; local6_3_m5f954f97a24e9c72++) {
         ItemStack local7_4_m5f954f97a24e9c72 = local5_2_m5f954f97a24e9c72.get(local6_3_m5f954f97a24e9c72);
         if (arg1_m5f954f97a24e9c72.test(local7_4_m5f954f97a24e9c72)) {
            if (arg0_m5f954f97a24e9c72) {
               local4_1_m5f954f97a24e9c72.getInventory().selected = local6_3_m5f954f97a24e9c72;
            }

            return true;
         }
      }

      if (arg1_m5f954f97a24e9c72.test(local4_1_m5f954f97a24e9c72.getInventory().offhand.get(0))) {
         for (int local6_8_m5f954f97a24e9c72 = 0; local6_8_m5f954f97a24e9c72 < 9; local6_8_m5f954f97a24e9c72++) {
            ItemStack local7_9_m5f954f97a24e9c72 = local5_2_m5f954f97a24e9c72.get(local6_8_m5f954f97a24e9c72);
            if (local7_9_m5f954f97a24e9c72.isEmpty() || local7_9_m5f954f97a24e9c72.getItem() instanceof PickaxeItem) {
               if (arg0_m5f954f97a24e9c72) {
                  local4_1_m5f954f97a24e9c72.getInventory().selected = local6_8_m5f954f97a24e9c72;
               }

               return true;
            }
         }
      }

      if (arg2_m5f954f97a24e9c72) {
         for (int local6_14_m5f954f97a24e9c72 = 9; local6_14_m5f954f97a24e9c72 < 36; local6_14_m5f954f97a24e9c72++) {
            if (arg1_m5f954f97a24e9c72.test(local5_2_m5f954f97a24e9c72.get(local6_14_m5f954f97a24e9c72))) {
               if (arg0_m5f954f97a24e9c72) {
                  this.requestSwapWithHotBar(local6_14_m5f954f97a24e9c72, 7);
                  local4_1_m5f954f97a24e9c72.getInventory().selected = 7;
               }

               return true;
            }
         }
      }

      return false;
   }

   private int bestToolAgainst(Block arg0_m19c9dca06fae7e86, Class<? extends DiggerItem> arg1_m19c9dca06fae7e86) {
      NonNullList<ItemStack> local3_1_m19c9dca06fae7e86 = this.ctx.player().getInventory().items;
      int local4_2_m19c9dca06fae7e86 = -1;
      double local5_3_m19c9dca06fae7e86 = -1.0;

      for (int local7_4_m19c9dca06fae7e86 = 0; local7_4_m19c9dca06fae7e86 < local3_1_m19c9dca06fae7e86.size(); local7_4_m19c9dca06fae7e86++) {
         ItemStack local8_5_m19c9dca06fae7e86 = local3_1_m19c9dca06fae7e86.get(local7_4_m19c9dca06fae7e86);
         if (!local8_5_m19c9dca06fae7e86.isEmpty()
            && (
               !Baritone.settings().itemSaver.value
                  || local8_5_m19c9dca06fae7e86.getDamageValue() + Baritone.settings().itemSaverThreshold.value < local8_5_m19c9dca06fae7e86.getMaxDamage()
                  || local8_5_m19c9dca06fae7e86.getMaxDamage() <= 1
            )
            && arg1_m19c9dca06fae7e86.isInstance(local8_5_m19c9dca06fae7e86.getItem())) {
            double local9_8_m19c9dca06fae7e86 = ToolSet.calculateSpeedVsBlock(local8_5_m19c9dca06fae7e86, arg0_m19c9dca06fae7e86.defaultBlockState());
            if (local9_8_m19c9dca06fae7e86 > local5_3_m19c9dca06fae7e86) {
               local5_3_m19c9dca06fae7e86 = local9_8_m19c9dca06fae7e86;
               local4_2_m19c9dca06fae7e86 = local7_4_m19c9dca06fae7e86;
            }
         }
      }

      return local4_2_m19c9dca06fae7e86;
   }

   private boolean requestSwapWithHotBar(int arg0_m01a0b3590194df30, int arg1_m01a0b3590194df30) {
      this.lastTickRequestedMove = new int[]{arg0_m01a0b3590194df30, arg1_m01a0b3590194df30};
      if (this.ticksSinceLastInventoryMove < Baritone.settings().ticksBetweenInventoryMoves.value) {
         this.logDebug("Inventory move requested but delaying " + this.ticksSinceLastInventoryMove + " " + Baritone.settings().ticksBetweenInventoryMoves.value);
         return false;
      } else if (Baritone.settings().inventoryMoveOnlyIfStationary.value && !this.baritone.getInventoryPauserProcess().stationaryForInventoryMove()) {
         this.logDebug("Inventory move requested but delaying until stationary");
         return false;
      } else {
         this.ctx
            .playerController()
            .windowClick(
               this.ctx.player().inventoryMenu.containerId,
               arg0_m01a0b3590194df30 < 9 ? arg0_m01a0b3590194df30 + 36 : arg0_m01a0b3590194df30,
               arg1_m01a0b3590194df30,
               ClickType.SWAP,
               this.ctx.player()
            );
         this.ticksSinceLastInventoryMove = 0;
         this.lastTickRequestedMove = null;
         return true;
      }
   }
}
