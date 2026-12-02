package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

public class DropExperienceBlock extends Block {
   public static final MapCodec<DropExperienceBlock> CODEC = RecordCodecBuilder.mapCodec(
      arg0_mddc330b294dfeec1 -> arg0_mddc330b294dfeec1.group(
            IntProvider.codec(0, 10).fieldOf("experience").forGetter(arg0_mbd2b6339666c790f -> arg0_mbd2b6339666c790f.xpRange), propertiesCodec()
         )
         .apply(arg0_mddc330b294dfeec1, DropExperienceBlock::new)
   );
   private final IntProvider xpRange;

   @Override
   public MapCodec<? extends DropExperienceBlock> codec() {
      return CODEC;
   }

   public DropExperienceBlock(IntProvider arg0_m7e39398b65897102, BlockBehaviour.Properties arg1_m7e39398b65897102) {
      super(arg1_m7e39398b65897102);
      this.xpRange = arg0_m7e39398b65897102;
   }

   @Override
   protected void spawnAfterBreak(
      BlockState arg0_m5eb09ada32a92953,
      ServerLevel arg1_m5eb09ada32a92953,
      BlockPos arg2_m5eb09ada32a92953,
      ItemStack arg3_m5eb09ada32a92953,
      boolean arg4_m5eb09ada32a92953
   ) {
      super.spawnAfterBreak(arg0_m5eb09ada32a92953, arg1_m5eb09ada32a92953, arg2_m5eb09ada32a92953, arg3_m5eb09ada32a92953, arg4_m5eb09ada32a92953);
      if (arg4_m5eb09ada32a92953) {
         this.tryDropExperience(arg1_m5eb09ada32a92953, arg2_m5eb09ada32a92953, arg3_m5eb09ada32a92953, this.xpRange);
      }
   }
}
