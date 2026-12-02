package net.minecraft.client.tutorial;

import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.toasts.TutorialToast;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class PunchTreeTutorialStepInstance implements TutorialStepInstance {
   private static final int HINT_DELAY = 600;
   private static final Component TITLE = Component.translatable("tutorial.punch_tree.title");
   private static final Component DESCRIPTION = Component.translatable("tutorial.punch_tree.description", Tutorial.key("attack"));
   private final Tutorial tutorial;
   @Nullable
   private TutorialToast toast;
   private int timeWaiting;
   private int resetCount;

   @Override
   public void tick() {
      this.timeWaiting++;
      if (!this.tutorial.isSurvival()) {
         this.tutorial.setStep(TutorialSteps.NONE);
      } else {
         Minecraft local1_2_mb9e449d189b4a272 = this.tutorial.getMinecraft();
         if (this.timeWaiting == 1) {
            LocalPlayer local2_3_mb9e449d189b4a272 = local1_2_mb9e449d189b4a272.player;
            if (local2_3_mb9e449d189b4a272 != null) {
               if (local2_3_mb9e449d189b4a272.getInventory().contains(ItemTags.LOGS)) {
                  this.tutorial.setStep(TutorialSteps.CRAFT_PLANKS);
                  return;
               }

               if (FindTreeTutorialStepInstance.hasPunchedTreesPreviously(local2_3_mb9e449d189b4a272)) {
                  this.tutorial.setStep(TutorialSteps.CRAFT_PLANKS);
                  return;
               }
            }
         }

         if ((this.timeWaiting >= 600 || this.resetCount > 3) && this.toast == null) {
            this.toast = new TutorialToast(local1_2_mb9e449d189b4a272.font, TutorialToast.Icons.TREE, TITLE, DESCRIPTION, true);
            local1_2_mb9e449d189b4a272.getToastManager().addToast(this.toast);
         }
      }
   }

   @Override
   public void clear() {
      if (this.toast != null) {
         this.toast.hide();
         this.toast = null;
      }
   }

   @Override
   public void onDestroyBlock(
      ClientLevel arg0_mb5a44d1907786d86, BlockPos arg1_mb5a44d1907786d86, BlockState arg2_mb5a44d1907786d86, float arg3_mb5a44d1907786d86
   ) {
      boolean local5_1_mb5a44d1907786d86 = arg2_mb5a44d1907786d86.is(BlockTags.LOGS);
      if (local5_1_mb5a44d1907786d86 && arg3_mb5a44d1907786d86 > 0.0F) {
         if (this.toast != null) {
            this.toast.updateProgress(arg3_mb5a44d1907786d86);
         }

         if (arg3_mb5a44d1907786d86 >= 1.0F) {
            this.tutorial.setStep(TutorialSteps.OPEN_INVENTORY);
         }
      } else if (this.toast != null) {
         this.toast.updateProgress(0.0F);
      } else if (local5_1_mb5a44d1907786d86) {
         this.resetCount++;
      }
   }

   public PunchTreeTutorialStepInstance(Tutorial arg0_mdebbf4e4ddcb918e) {
      this.tutorial = arg0_mdebbf4e4ddcb918e;
   }

   @Override
   public void onGetItem(ItemStack arg0_m0433aec7d5b923cb) {
      if (arg0_m0433aec7d5b923cb.is(ItemTags.LOGS)) {
         this.tutorial.setStep(TutorialSteps.CRAFT_PLANKS);
      }
   }
}
