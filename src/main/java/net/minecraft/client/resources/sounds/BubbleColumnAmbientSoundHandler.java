package net.minecraft.client.resources.sounds;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BubbleColumnBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class BubbleColumnAmbientSoundHandler implements AmbientSoundHandler {
   private final LocalPlayer player;
   private boolean wasInBubbleColumn;
   private boolean firstTick = true;

   public BubbleColumnAmbientSoundHandler(LocalPlayer arg0_m6786ea468e02737c) {
      this.player = arg0_m6786ea468e02737c;
   }

   @Override
   public void tick() {
      Level local1_1_maa2d62f030646a08 = this.player.level();
      BlockState local2_2_maa2d62f030646a08 = local1_1_maa2d62f030646a08.getBlockStatesIfLoaded(
            this.player.getBoundingBox().inflate(0.0, -0.4F, 0.0).deflate(1.0E-6)
         )
         .filter(arg0_m91ab7a7b3e62fc3a -> arg0_m91ab7a7b3e62fc3a.is(Blocks.BUBBLE_COLUMN))
         .findFirst()
         .orElse(null);
      if (local2_2_maa2d62f030646a08 != null) {
         if (!this.wasInBubbleColumn && !this.firstTick && local2_2_maa2d62f030646a08.is(Blocks.BUBBLE_COLUMN) && !this.player.isSpectator()) {
            boolean local3_3_maa2d62f030646a08 = local2_2_maa2d62f030646a08.getValue(BubbleColumnBlock.DRAG_DOWN);
            if (local3_3_maa2d62f030646a08) {
               this.player.playSound(SoundEvents.BUBBLE_COLUMN_WHIRLPOOL_INSIDE, 1.0F, 1.0F);
            } else {
               this.player.playSound(SoundEvents.BUBBLE_COLUMN_UPWARDS_INSIDE, 1.0F, 1.0F);
            }
         }

         this.wasInBubbleColumn = true;
      } else {
         this.wasInBubbleColumn = false;
      }

      this.firstTick = false;
   }
}
