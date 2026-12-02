package net.minecraft.client.resources.model;

import com.google.common.collect.Sets;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.client.renderer.block.model.UnbakedBlockStateModel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ModelGroupCollector {
   static final int SINGLETON_MODEL_GROUP = -1;
   private static final int INVISIBLE_MODEL_GROUP = 0;

   public static Object2IntMap<BlockState> build(BlockColors arg0_me6331f56ee020657, BlockStateModelLoader.LoadedModels arg1_me6331f56ee020657) {
      Map<Block, List<Property<?>>> local2_1_me6331f56ee020657 = new HashMap<>();
      Map<ModelGroupCollector.GroupKey, Set<BlockState>> local3_2_me6331f56ee020657 = new HashMap<>();
      arg1_me6331f56ee020657.models()
         .forEach(
            (arg3_m06dd9cc0adc46f0b, arg4_m06dd9cc0adc46f0b) -> {
               List<Property<?>> local5_1_m06dd9cc0adc46f0b = local2_1_me6331f56ee020657.computeIfAbsent(
                  arg4_m06dd9cc0adc46f0b.state().getBlock(),
                  arg1_ma60d5b3595a15779 -> List.copyOf(arg0_me6331f56ee020657.getColoringProperties(arg1_ma60d5b3595a15779))
               );
               ModelGroupCollector.GroupKey local6_2_m06dd9cc0adc46f0b = ModelGroupCollector.GroupKey.create(
                  arg4_m06dd9cc0adc46f0b.state(), arg4_m06dd9cc0adc46f0b.model(), local5_1_m06dd9cc0adc46f0b
               );
               local3_2_me6331f56ee020657.computeIfAbsent(local6_2_m06dd9cc0adc46f0b, arg0_m4d7d3bad8b82662e -> Sets.newIdentityHashSet())
                  .add(arg4_m06dd9cc0adc46f0b.state());
            }
         );
      int local4_3_me6331f56ee020657 = 1;
      Object2IntMap<BlockState> local5_4_me6331f56ee020657 = new Object2IntOpenHashMap<>();
      local5_4_me6331f56ee020657.defaultReturnValue(-1);

      for (Set<BlockState> local7_6_me6331f56ee020657 : local3_2_me6331f56ee020657.values()) {
         Iterator<BlockState> local8_7_me6331f56ee020657 = local7_6_me6331f56ee020657.iterator();

         while (local8_7_me6331f56ee020657.hasNext()) {
            BlockState local9_8_me6331f56ee020657 = local8_7_me6331f56ee020657.next();
            if (local9_8_me6331f56ee020657.getRenderShape() != RenderShape.MODEL) {
               local8_7_me6331f56ee020657.remove();
               local5_4_me6331f56ee020657.put(local9_8_me6331f56ee020657, 0);
            }
         }

         if (local7_6_me6331f56ee020657.size() > 1) {
            int local9_11_me6331f56ee020657 = local4_3_me6331f56ee020657++;
            local7_6_me6331f56ee020657.forEach(arg2_md172fb572f81a99a -> local5_4_me6331f56ee020657.put(arg2_md172fb572f81a99a, local9_11_me6331f56ee020657));
         }
      }

      return local5_4_me6331f56ee020657;
   }

   @OnlyIn(Dist.CLIENT)
   record GroupKey(Object equalityGroup, List<Object> coloringValues) {
      public static ModelGroupCollector.GroupKey create(
         BlockState arg0_m91e0e4f9d2162007, UnbakedBlockStateModel arg1_m91e0e4f9d2162007, List<Property<?>> arg2_m91e0e4f9d2162007
      ) {
         List<Object> local3_1_m91e0e4f9d2162007 = getColoringValues(arg0_m91e0e4f9d2162007, arg2_m91e0e4f9d2162007);
         Object local4_2_m91e0e4f9d2162007 = arg1_m91e0e4f9d2162007.visualEqualityGroup(arg0_m91e0e4f9d2162007);
         return new ModelGroupCollector.GroupKey(local4_2_m91e0e4f9d2162007, local3_1_m91e0e4f9d2162007);
      }

      private static List<Object> getColoringValues(BlockState arg0_m62dbaadc12912dcd, List<Property<?>> arg1_m62dbaadc12912dcd) {
         Object[] local2_1_m62dbaadc12912dcd = new Object[arg1_m62dbaadc12912dcd.size()];

         for (int local3_2_m62dbaadc12912dcd = 0; local3_2_m62dbaadc12912dcd < arg1_m62dbaadc12912dcd.size(); local3_2_m62dbaadc12912dcd++) {
            local2_1_m62dbaadc12912dcd[local3_2_m62dbaadc12912dcd] = arg0_m62dbaadc12912dcd.getValue(arg1_m62dbaadc12912dcd.get(local3_2_m62dbaadc12912dcd));
         }

         return List.of(local2_1_m62dbaadc12912dcd);
      }
   }
}
