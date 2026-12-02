package net.minecraft.client.tutorial;

import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.ClientInput;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class Tutorial {
   private final Minecraft minecraft;
   @Nullable
   private TutorialStepInstance instance;

   public void onInventoryAction(ItemStack arg0_m3be8e7ea7b9293b9, ItemStack arg1_m3be8e7ea7b9293b9, ClickAction arg2_m3be8e7ea7b9293b9) {
   }

   public void onLookAt(@Nullable ClientLevel arg0_mf7b582235472b4cc, @Nullable HitResult arg1_mf7b582235472b4cc) {
      if (this.instance != null && arg1_mf7b582235472b4cc != null && arg0_mf7b582235472b4cc != null) {
         this.instance.onLookAt(arg0_mf7b582235472b4cc, arg1_mf7b582235472b4cc);
      }
   }

   public Tutorial(Minecraft arg0_m9e2cb755cf730c44, Options arg1_m9e2cb755cf730c44) {
      this.minecraft = arg0_m9e2cb755cf730c44;
   }

   public void start() {
      if (this.instance != null) {
         this.stop();
      }

      this.instance = this.minecraft.options.tutorialStep.create(this);
   }

   public void stop() {
      if (this.instance != null) {
         this.instance.clear();
         this.instance = null;
      }
   }

   public Minecraft getMinecraft() {
      return this.minecraft;
   }

   public boolean isSurvival() {
      return this.minecraft.gameMode == null ? false : this.minecraft.gameMode.getPlayerMode() == GameType.SURVIVAL;
   }

   public void setStep(TutorialSteps arg0_m8f55e5e9e4cffdf1) {
      this.minecraft.options.tutorialStep = arg0_m8f55e5e9e4cffdf1;
      this.minecraft.options.save();
      if (this.instance != null) {
         this.instance.clear();
         this.instance = arg0_m8f55e5e9e4cffdf1.create(this);
      }
   }

   public void onInput(ClientInput arg0_m1b12585a12d4884d) {
      if (this.instance != null) {
         this.instance.onInput(arg0_m1b12585a12d4884d);
      }
   }

   public static Component key(String arg0_m5294dbac3e50bebd) {
      return Component.keybind("key." + arg0_m5294dbac3e50bebd).withStyle(ChatFormatting.BOLD);
   }

   public void onMouse(double arg0_m555a2ce1800d0059, double arg1_m555a2ce1800d0059) {
      if (this.instance != null) {
         this.instance.onMouse(arg0_m555a2ce1800d0059, arg1_m555a2ce1800d0059);
      }
   }

   public void onDestroyBlock(
      ClientLevel arg0_mbdbee0f2ba524d25, BlockPos arg1_mbdbee0f2ba524d25, BlockState arg2_mbdbee0f2ba524d25, float arg3_mbdbee0f2ba524d25
   ) {
      if (this.instance != null) {
         this.instance.onDestroyBlock(arg0_mbdbee0f2ba524d25, arg1_mbdbee0f2ba524d25, arg2_mbdbee0f2ba524d25, arg3_mbdbee0f2ba524d25);
      }
   }

   public void onGetItem(ItemStack arg0_m113c8f4e024830d0) {
      if (this.instance != null) {
         this.instance.onGetItem(arg0_m113c8f4e024830d0);
      }
   }

   public void onOpenInventory() {
      if (this.instance != null) {
         this.instance.onOpenInventory();
      }
   }

   public void tick() {
      if (this.instance != null) {
         if (this.minecraft.level != null) {
            this.instance.tick();
         } else {
            this.stop();
         }
      } else if (this.minecraft.level != null) {
         this.start();
      }
   }
}
