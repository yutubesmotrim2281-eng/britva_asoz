package net.minecraft.world.level.levelgen.structure.templatesystem;

import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

public class LavaSubmergedBlockProcessor extends StructureProcessor {
   public static final MapCodec<LavaSubmergedBlockProcessor> CODEC = MapCodec.unit(() -> LavaSubmergedBlockProcessor.INSTANCE);
   public static final LavaSubmergedBlockProcessor INSTANCE = new LavaSubmergedBlockProcessor();

   @Nullable
   @Override
   public StructureTemplate.StructureBlockInfo processBlock(
      LevelReader arg0_m64996ae4e9a715de,
      BlockPos arg1_m64996ae4e9a715de,
      BlockPos arg2_m64996ae4e9a715de,
      StructureTemplate.StructureBlockInfo arg3_m64996ae4e9a715de,
      StructureTemplate.StructureBlockInfo arg4_m64996ae4e9a715de,
      StructurePlaceSettings arg5_m64996ae4e9a715de
   ) {
      BlockPos local7_1_m64996ae4e9a715de = arg4_m64996ae4e9a715de.pos();
      boolean local8_2_m64996ae4e9a715de = arg0_m64996ae4e9a715de.getBlockState(local7_1_m64996ae4e9a715de).is(Blocks.LAVA);
      return local8_2_m64996ae4e9a715de && !Block.isShapeFullBlock(arg4_m64996ae4e9a715de.state().getShape(arg0_m64996ae4e9a715de, local7_1_m64996ae4e9a715de))
         ? new StructureTemplate.StructureBlockInfo(local7_1_m64996ae4e9a715de, Blocks.LAVA.defaultBlockState(), arg4_m64996ae4e9a715de.nbt())
         : arg4_m64996ae4e9a715de;
   }

   @Override
   protected StructureProcessorType<?> getType() {
      return StructureProcessorType.LAVA_SUBMERGED_BLOCK;
   }
}
