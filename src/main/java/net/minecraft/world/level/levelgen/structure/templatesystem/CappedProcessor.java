package net.minecraft.world.level.levelgen.structure.templatesystem;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntIterator;
import java.util.List;
import java.util.stream.IntStream;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.ServerLevelAccessor;

public class CappedProcessor extends StructureProcessor {
   public static final MapCodec<CappedProcessor> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m6646717209c183bc -> arg0_m6646717209c183bc.group(
            StructureProcessorType.SINGLE_CODEC.fieldOf("delegate").forGetter(arg0_m8aedc188782381bf -> arg0_m8aedc188782381bf.delegate),
            IntProvider.POSITIVE_CODEC.fieldOf("limit").forGetter(arg0_ma7bfa1ae03870e21 -> arg0_ma7bfa1ae03870e21.limit)
         )
         .apply(arg0_m6646717209c183bc, CappedProcessor::new)
   );
   private final StructureProcessor delegate;
   private final IntProvider limit;

   @Override
   protected StructureProcessorType<?> getType() {
      return StructureProcessorType.CAPPED;
   }

   @Override
   public final List<StructureTemplate.StructureBlockInfo> finalizeProcessing(
      ServerLevelAccessor arg0_m382b8c15a330233f,
      BlockPos arg1_m382b8c15a330233f,
      BlockPos arg2_m382b8c15a330233f,
      List<StructureTemplate.StructureBlockInfo> arg3_m382b8c15a330233f,
      List<StructureTemplate.StructureBlockInfo> arg4_m382b8c15a330233f,
      StructurePlaceSettings arg5_m382b8c15a330233f
   ) {
      if (this.limit.getMaxValue() != 0 && !arg4_m382b8c15a330233f.isEmpty()) {
         if (arg3_m382b8c15a330233f.size() != arg4_m382b8c15a330233f.size()) {
            Util.logAndPauseIfInIde(
               "Original block info list not in sync with processed list, skipping processing. Original size: "
                  + arg3_m382b8c15a330233f.size()
                  + ", Processed size: "
                  + arg4_m382b8c15a330233f.size()
            );
            return arg4_m382b8c15a330233f;
         }

         RandomSource local7_2_m382b8c15a330233f = RandomSource.create(arg0_m382b8c15a330233f.getLevel().getSeed()).forkPositional().at(arg1_m382b8c15a330233f);
         int local8_3_m382b8c15a330233f = Math.min(this.limit.sample(local7_2_m382b8c15a330233f), arg4_m382b8c15a330233f.size());
         if (local8_3_m382b8c15a330233f < 1) {
            return arg4_m382b8c15a330233f;
         }

         IntArrayList local9_5_m382b8c15a330233f = Util.toShuffledList(IntStream.range(0, arg4_m382b8c15a330233f.size()), local7_2_m382b8c15a330233f);
         IntIterator local10_6_m382b8c15a330233f = local9_5_m382b8c15a330233f.intIterator();
         int local11_7_m382b8c15a330233f = 0;

         while (local10_6_m382b8c15a330233f.hasNext() && local11_7_m382b8c15a330233f < local8_3_m382b8c15a330233f) {
            int local12_8_m382b8c15a330233f = local10_6_m382b8c15a330233f.nextInt();
            StructureTemplate.StructureBlockInfo local13_9_m382b8c15a330233f = arg3_m382b8c15a330233f.get(local12_8_m382b8c15a330233f);
            StructureTemplate.StructureBlockInfo local14_10_m382b8c15a330233f = arg4_m382b8c15a330233f.get(local12_8_m382b8c15a330233f);
            StructureTemplate.StructureBlockInfo local15_11_m382b8c15a330233f = this.delegate
               .processBlock(
                  arg0_m382b8c15a330233f,
                  arg1_m382b8c15a330233f,
                  arg2_m382b8c15a330233f,
                  local13_9_m382b8c15a330233f,
                  local14_10_m382b8c15a330233f,
                  arg5_m382b8c15a330233f
               );
            if (local15_11_m382b8c15a330233f != null && !local14_10_m382b8c15a330233f.equals(local15_11_m382b8c15a330233f)) {
               local11_7_m382b8c15a330233f++;
               arg4_m382b8c15a330233f.set(local12_8_m382b8c15a330233f, local15_11_m382b8c15a330233f);
            }
         }

         return arg4_m382b8c15a330233f;
      } else {
         return arg4_m382b8c15a330233f;
      }
   }

   public CappedProcessor(StructureProcessor arg0_mca26b2f358a779cc, IntProvider arg1_mca26b2f358a779cc) {
      this.delegate = arg0_mca26b2f358a779cc;
      this.limit = arg1_mca26b2f358a779cc;
   }
}
