package net.minecraft.client.resources.model;

import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class MultiPartBakedModel extends DelegateBakedModel {
   private final List<MultiPartBakedModel.Selector> selectors;
   private final Map<BlockState, BitSet> selectorCache = new Reference2ObjectOpenHashMap<>();

   @Override
   public List<BakedQuad> getQuads(@Nullable BlockState arg0_m2b12f0a74c69d50c, @Nullable Direction arg1_m2b12f0a74c69d50c, RandomSource arg2_m2b12f0a74c69d50c) {
      if (arg0_m2b12f0a74c69d50c == null) {
         return Collections.emptyList();
      }

      BitSet local4_2_m2b12f0a74c69d50c = this.selectorCache.get(arg0_m2b12f0a74c69d50c);
      if (local4_2_m2b12f0a74c69d50c == null) {
         local4_2_m2b12f0a74c69d50c = new BitSet();

         for (int local5_3_m2b12f0a74c69d50c = 0; local5_3_m2b12f0a74c69d50c < this.selectors.size(); local5_3_m2b12f0a74c69d50c++) {
            if (this.selectors.get(local5_3_m2b12f0a74c69d50c).condition.test(arg0_m2b12f0a74c69d50c)) {
               local4_2_m2b12f0a74c69d50c.set(local5_3_m2b12f0a74c69d50c);
            }
         }

         this.selectorCache.put(arg0_m2b12f0a74c69d50c, local4_2_m2b12f0a74c69d50c);
      }

      List<BakedQuad> local5_7_m2b12f0a74c69d50c = new ArrayList<>();
      long local6_8_m2b12f0a74c69d50c = arg2_m2b12f0a74c69d50c.nextLong();

      for (int local8_9_m2b12f0a74c69d50c = 0; local8_9_m2b12f0a74c69d50c < local4_2_m2b12f0a74c69d50c.length(); local8_9_m2b12f0a74c69d50c++) {
         if (local4_2_m2b12f0a74c69d50c.get(local8_9_m2b12f0a74c69d50c)) {
            arg2_m2b12f0a74c69d50c.setSeed(local6_8_m2b12f0a74c69d50c);
            local5_7_m2b12f0a74c69d50c.addAll(
               this.selectors.get(local8_9_m2b12f0a74c69d50c).model.getQuads(arg0_m2b12f0a74c69d50c, arg1_m2b12f0a74c69d50c, arg2_m2b12f0a74c69d50c)
            );
         }
      }

      return local5_7_m2b12f0a74c69d50c;
   }

   private static BakedModel getFirstModel(List<MultiPartBakedModel.Selector> arg0_mb503194df7aba975) {
      if (arg0_mb503194df7aba975.isEmpty()) {
         throw new IllegalArgumentException("Model must have at least one selector");
      } else {
         return arg0_mb503194df7aba975.getFirst().model();
      }
   }

   public MultiPartBakedModel(List<MultiPartBakedModel.Selector> arg0_md2c3f89567f497bf) {
      super(getFirstModel(arg0_md2c3f89567f497bf));
      this.selectors = arg0_md2c3f89567f497bf;
   }

   @OnlyIn(Dist.CLIENT)
   public record Selector(Predicate<BlockState> condition, BakedModel model) {
   }
}
