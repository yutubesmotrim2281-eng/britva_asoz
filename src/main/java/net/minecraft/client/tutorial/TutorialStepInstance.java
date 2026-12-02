package net.minecraft.client.tutorial;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.ClientInput;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public interface TutorialStepInstance {
   default void onInput(ClientInput arg0_m903457acc1d84f40) {
   }

   default void onMouse(double arg0_mf3c2e2adb4fef1b8, double arg1_mf3c2e2adb4fef1b8) {
   }

   default void onLookAt(ClientLevel arg0_m4b7594b30bae6632, HitResult arg1_m4b7594b30bae6632) {
   }

   default void onOpenInventory() {
   }

   default void onDestroyBlock(
      ClientLevel arg0_m3549340e9152fc2e, BlockPos arg1_m3549340e9152fc2e, BlockState arg2_m3549340e9152fc2e, float arg3_m3549340e9152fc2e
   ) {
   }

   default void onGetItem(ItemStack arg0_m81390479956af546) {
   }

   default void clear() {
   }

   default void tick() {
   }
}
