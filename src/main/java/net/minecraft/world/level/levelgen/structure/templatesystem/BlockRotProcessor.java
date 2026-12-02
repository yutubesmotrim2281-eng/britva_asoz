package net.minecraft.world.level.levelgen.structure.templatesystem;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;

public class BlockRotProcessor extends StructureProcessor {
   public static final MapCodec<BlockRotProcessor> CODEC = RecordCodecBuilder.mapCodec(
      arg0_me87515799b491416 -> arg0_me87515799b491416.group(
            RegistryCodecs.homogeneousList(Registries.BLOCK)
               .optionalFieldOf("rottable_blocks")
               .forGetter(arg0_m6abe9e9c6fac86a7 -> arg0_m6abe9e9c6fac86a7.rottableBlocks),
            Codec.floatRange(0.0F, 1.0F).fieldOf("integrity").forGetter(arg0_mc2a71ce708f5835b -> arg0_mc2a71ce708f5835b.integrity)
         )
         .apply(arg0_me87515799b491416, BlockRotProcessor::new)
   );
   private final Optional<HolderSet<Block>> rottableBlocks;
   private final float integrity;

   public BlockRotProcessor(HolderSet<Block> arg0_m151ce22c3c2ec085, float arg1_m151ce22c3c2ec085) {
      this(Optional.of(arg0_m151ce22c3c2ec085), arg1_m151ce22c3c2ec085);
   }

   @Nullable
   @Override
   public StructureTemplate.StructureBlockInfo processBlock(
      LevelReader arg0_m37a6b2e88c2bb8a4,
      BlockPos arg1_m37a6b2e88c2bb8a4,
      BlockPos arg2_m37a6b2e88c2bb8a4,
      StructureTemplate.StructureBlockInfo arg3_m37a6b2e88c2bb8a4,
      StructureTemplate.StructureBlockInfo arg4_m37a6b2e88c2bb8a4,
      StructurePlaceSettings arg5_m37a6b2e88c2bb8a4
   ) {
      RandomSource local7_1_m37a6b2e88c2bb8a4 = arg5_m37a6b2e88c2bb8a4.getRandom(arg4_m37a6b2e88c2bb8a4.pos());
      return (!this.rottableBlocks.isPresent() || arg3_m37a6b2e88c2bb8a4.state().is(this.rottableBlocks.get()))
            && !(local7_1_m37a6b2e88c2bb8a4.nextFloat() <= this.integrity)
         ? null
         : arg4_m37a6b2e88c2bb8a4;
   }

   @Override
   protected StructureProcessorType<?> getType() {
      return StructureProcessorType.BLOCK_ROT;
   }

   public BlockRotProcessor(float arg0_mfde6034bc4310406) {
      this(Optional.empty(), arg0_mfde6034bc4310406);
   }

   private BlockRotProcessor(Optional<HolderSet<Block>> arg0_mf15d3be24f81d1fa, float arg1_mf15d3be24f81d1fa) {
      this.integrity = arg1_mf15d3be24f81d1fa;
      this.rottableBlocks = arg0_mf15d3be24f81d1fa;
   }
}
