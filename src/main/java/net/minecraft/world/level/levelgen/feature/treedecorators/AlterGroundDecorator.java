package net.minecraft.world.level.levelgen.feature.treedecorators;

import com.google.common.collect.Lists;
import com.mojang.serialization.MapCodec;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

public class AlterGroundDecorator extends TreeDecorator {
   public static final MapCodec<AlterGroundDecorator> CODEC = BlockStateProvider.CODEC
      .fieldOf("provider")
      .xmap(AlterGroundDecorator::new, arg0_m4bf49608c512a593 -> arg0_m4bf49608c512a593.provider);
   private final BlockStateProvider provider;

   private void placeBlockAt(TreeDecorator.Context arg0_m3919721895a893cc, BlockPos arg1_m3919721895a893cc) {
      for (int local3_1_m3919721895a893cc = 2; local3_1_m3919721895a893cc >= -3; local3_1_m3919721895a893cc--) {
         BlockPos local4_2_m3919721895a893cc = arg1_m3919721895a893cc.above(local3_1_m3919721895a893cc);
         if (Feature.isGrassOrDirt(arg0_m3919721895a893cc.level(), local4_2_m3919721895a893cc)) {
            arg0_m3919721895a893cc.setBlock(local4_2_m3919721895a893cc, this.provider.getState(arg0_m3919721895a893cc.random(), arg1_m3919721895a893cc));
            break;
         }

         if (!arg0_m3919721895a893cc.isAir(local4_2_m3919721895a893cc) && local3_1_m3919721895a893cc < 0) {
            break;
         }
      }
   }

   @Override
   protected TreeDecoratorType<?> type() {
      return TreeDecoratorType.ALTER_GROUND;
   }

   @Override
   public void place(TreeDecorator.Context arg0_me557b2ac8ecbb752) {
      List<BlockPos> local2_1_me557b2ac8ecbb752 = Lists.newArrayList();
      List<BlockPos> local3_2_me557b2ac8ecbb752 = arg0_me557b2ac8ecbb752.roots();
      List<BlockPos> local4_3_me557b2ac8ecbb752 = arg0_me557b2ac8ecbb752.logs();
      if (local3_2_me557b2ac8ecbb752.isEmpty()) {
         local2_1_me557b2ac8ecbb752.addAll(local4_3_me557b2ac8ecbb752);
      } else if (!local4_3_me557b2ac8ecbb752.isEmpty() && local3_2_me557b2ac8ecbb752.get(0).getY() == local4_3_me557b2ac8ecbb752.get(0).getY()) {
         local2_1_me557b2ac8ecbb752.addAll(local4_3_me557b2ac8ecbb752);
         local2_1_me557b2ac8ecbb752.addAll(local3_2_me557b2ac8ecbb752);
      } else {
         local2_1_me557b2ac8ecbb752.addAll(local3_2_me557b2ac8ecbb752);
      }

      if (!local2_1_me557b2ac8ecbb752.isEmpty()) {
         int local5_7_me557b2ac8ecbb752 = local2_1_me557b2ac8ecbb752.get(0).getY();
         local2_1_me557b2ac8ecbb752.stream()
            .filter(arg1_m9f041ee939e4354d -> arg1_m9f041ee939e4354d.getY() == local5_7_me557b2ac8ecbb752)
            .forEach(arg1_m92022b6d4af715d5 -> {
               this.placeCircle(arg0_me557b2ac8ecbb752, arg1_m92022b6d4af715d5.west().north());
               this.placeCircle(arg0_me557b2ac8ecbb752, arg1_m92022b6d4af715d5.east(2).north());
               this.placeCircle(arg0_me557b2ac8ecbb752, arg1_m92022b6d4af715d5.west().south(2));
               this.placeCircle(arg0_me557b2ac8ecbb752, arg1_m92022b6d4af715d5.east(2).south(2));

               for (int local3_1_m92022b6d4af715d5 = 0; local3_1_m92022b6d4af715d5 < 5; local3_1_m92022b6d4af715d5++) {
                  int local4_2_m92022b6d4af715d5 = arg0_me557b2ac8ecbb752.random().nextInt(64);
                  int local5_3_m92022b6d4af715d5 = local4_2_m92022b6d4af715d5 % 8;
                  int local6_4_m92022b6d4af715d5 = local4_2_m92022b6d4af715d5 / 8;
                  if (local5_3_m92022b6d4af715d5 == 0 || local5_3_m92022b6d4af715d5 == 7 || local6_4_m92022b6d4af715d5 == 0 || local6_4_m92022b6d4af715d5 == 7) {
                     this.placeCircle(
                        arg0_me557b2ac8ecbb752, arg1_m92022b6d4af715d5.offset(-3 + local5_3_m92022b6d4af715d5, 0, -3 + local6_4_m92022b6d4af715d5)
                     );
                  }
               }
            });
      }
   }

   public AlterGroundDecorator(BlockStateProvider arg0_m5357c18f44c06e59) {
      this.provider = arg0_m5357c18f44c06e59;
   }

   private void placeCircle(TreeDecorator.Context arg0_m9bc2bfc40381a6d5, BlockPos arg1_m9bc2bfc40381a6d5) {
      for (int local3_1_m9bc2bfc40381a6d5 = -2; local3_1_m9bc2bfc40381a6d5 <= 2; local3_1_m9bc2bfc40381a6d5++) {
         for (int local4_2_m9bc2bfc40381a6d5 = -2; local4_2_m9bc2bfc40381a6d5 <= 2; local4_2_m9bc2bfc40381a6d5++) {
            if (Math.abs(local3_1_m9bc2bfc40381a6d5) != 2 || Math.abs(local4_2_m9bc2bfc40381a6d5) != 2) {
               this.placeBlockAt(arg0_m9bc2bfc40381a6d5, arg1_m9bc2bfc40381a6d5.offset(local3_1_m9bc2bfc40381a6d5, 0, local4_2_m9bc2bfc40381a6d5));
            }
         }
      }
   }
}
