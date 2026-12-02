package net.minecraft.world.level.levelgen.feature.treedecorators;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.features.VegetationFeatures;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HangingMossBlock;
import org.apache.commons.lang3.mutable.Mutable;
import org.apache.commons.lang3.mutable.MutableObject;

public class PaleMossDecorator extends TreeDecorator {
   public static final MapCodec<PaleMossDecorator> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m91785ae212b050de -> arg0_m91785ae212b050de.group(
            Codec.floatRange(0.0F, 1.0F).fieldOf("leaves_probability").forGetter(arg0_m6322e5e2b2835c49 -> arg0_m6322e5e2b2835c49.leavesProbability),
            Codec.floatRange(0.0F, 1.0F).fieldOf("trunk_probability").forGetter(arg0_mc8eb720410aab7fa -> arg0_mc8eb720410aab7fa.trunkProbability),
            Codec.floatRange(0.0F, 1.0F).fieldOf("ground_probability").forGetter(arg0_mbf08223ef46e9c20 -> arg0_mbf08223ef46e9c20.groundProbability)
         )
         .apply(arg0_m91785ae212b050de, PaleMossDecorator::new)
   );
   private final float leavesProbability;
   private final float trunkProbability;
   private final float groundProbability;

   public PaleMossDecorator(float arg0_m30fdc5cac024987d, float arg1_m30fdc5cac024987d, float arg2_m30fdc5cac024987d) {
      this.leavesProbability = arg0_m30fdc5cac024987d;
      this.trunkProbability = arg1_m30fdc5cac024987d;
      this.groundProbability = arg2_m30fdc5cac024987d;
   }

   private static void addMossHanger(BlockPos arg0_mbc89b69520c2f7e2, TreeDecorator.Context arg1_mbc89b69520c2f7e2) {
      while (arg1_mbc89b69520c2f7e2.isAir(arg0_mbc89b69520c2f7e2.below()) && !(arg1_mbc89b69520c2f7e2.random().nextFloat() < 0.5)) {
         arg1_mbc89b69520c2f7e2.setBlock(arg0_mbc89b69520c2f7e2, Blocks.PALE_HANGING_MOSS.defaultBlockState().setValue(HangingMossBlock.TIP, false));
         arg0_mbc89b69520c2f7e2 = arg0_mbc89b69520c2f7e2.below();
      }

      arg1_mbc89b69520c2f7e2.setBlock(arg0_mbc89b69520c2f7e2, Blocks.PALE_HANGING_MOSS.defaultBlockState().setValue(HangingMossBlock.TIP, true));
   }

   @Override
   protected TreeDecoratorType<?> type() {
      return TreeDecoratorType.PALE_MOSS;
   }

   @Override
   public void place(TreeDecorator.Context arg0_md50f0f6f0e73548f) {
      RandomSource local2_1_md50f0f6f0e73548f = arg0_md50f0f6f0e73548f.random();
      WorldGenLevel local3_2_md50f0f6f0e73548f = (WorldGenLevel)arg0_md50f0f6f0e73548f.level();
      List<BlockPos> local4_3_md50f0f6f0e73548f = Util.shuffledCopy(arg0_md50f0f6f0e73548f.logs(), local2_1_md50f0f6f0e73548f);
      if (!local4_3_md50f0f6f0e73548f.isEmpty()) {
         Mutable<BlockPos> local5_4_md50f0f6f0e73548f = new MutableObject<>(local4_3_md50f0f6f0e73548f.getFirst());
         local4_3_md50f0f6f0e73548f.forEach(arg1_m7128be45b8703085 -> {
            if (arg1_m7128be45b8703085.getY() < local5_4_md50f0f6f0e73548f.getValue().getY()) {
               local5_4_md50f0f6f0e73548f.setValue(arg1_m7128be45b8703085);
            }
         });
         BlockPos local6_5_md50f0f6f0e73548f = local5_4_md50f0f6f0e73548f.getValue();
         if (local2_1_md50f0f6f0e73548f.nextFloat() < this.groundProbability) {
            local3_2_md50f0f6f0e73548f.registryAccess()
               .lookup(Registries.CONFIGURED_FEATURE)
               .flatMap(arg0_mae6185a3d6e74d03 -> arg0_mae6185a3d6e74d03.get(VegetationFeatures.PALE_MOSS_PATCH))
               .ifPresent(
                  arg3_m669f9d2ff1597937 -> arg3_m669f9d2ff1597937.value()
                     .place(
                        local3_2_md50f0f6f0e73548f,
                        local3_2_md50f0f6f0e73548f.getLevel().getChunkSource().getGenerator(),
                        local2_1_md50f0f6f0e73548f,
                        local6_5_md50f0f6f0e73548f.above()
                     )
               );
         }

         arg0_md50f0f6f0e73548f.logs().forEach(arg2_mce27b7c12f123f43 -> {
            if (local2_1_md50f0f6f0e73548f.nextFloat() < this.trunkProbability) {
               BlockPos local4_1_mce27b7c12f123f43 = arg2_mce27b7c12f123f43.below();
               if (arg0_md50f0f6f0e73548f.isAir(local4_1_mce27b7c12f123f43)) {
                  addMossHanger(local4_1_mce27b7c12f123f43, arg0_md50f0f6f0e73548f);
               }
            }
         });
         arg0_md50f0f6f0e73548f.leaves().forEach(arg2_me694be1d94b1c8d3 -> {
            if (local2_1_md50f0f6f0e73548f.nextFloat() < this.leavesProbability) {
               BlockPos local4_1_me694be1d94b1c8d3 = arg2_me694be1d94b1c8d3.below();
               if (arg0_md50f0f6f0e73548f.isAir(local4_1_me694be1d94b1c8d3)) {
                  addMossHanger(local4_1_me694be1d94b1c8d3, arg0_md50f0f6f0e73548f);
               }
            }
         });
      }
   }
}
