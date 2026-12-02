package net.minecraft.client.renderer.blockentity;

import it.unimi.dsi.fastutil.ints.Int2IntFunction;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.world.level.block.DoubleBlockCombiner;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class BrightnessCombiner<S extends BlockEntity> implements DoubleBlockCombiner.Combiner<S, Int2IntFunction> {
   public Int2IntFunction acceptNone() {
      return arg0_m26cdc8390f4082c5 -> arg0_m26cdc8390f4082c5;
   }

   public Int2IntFunction acceptSingle(S arg0_m3b85e21dd75e381e) {
      return arg0_medebd7e78e3ff9f8 -> arg0_medebd7e78e3ff9f8;
   }

   public Int2IntFunction acceptDouble(S arg0_m3cefb010a880b94c, S arg1_m3cefb010a880b94c) {
      return arg2_mbf10fc6bae9f65b4 -> {
         int local3_1_mbf10fc6bae9f65b4 = LevelRenderer.getLightColor(arg0_m3cefb010a880b94c.getLevel(), arg0_m3cefb010a880b94c.getBlockPos());
         int local4_2_mbf10fc6bae9f65b4 = LevelRenderer.getLightColor(arg1_m3cefb010a880b94c.getLevel(), arg1_m3cefb010a880b94c.getBlockPos());
         int local5_3_mbf10fc6bae9f65b4 = LightTexture.block(local3_1_mbf10fc6bae9f65b4);
         int local6_4_mbf10fc6bae9f65b4 = LightTexture.block(local4_2_mbf10fc6bae9f65b4);
         int local7_5_mbf10fc6bae9f65b4 = LightTexture.sky(local3_1_mbf10fc6bae9f65b4);
         int local8_6_mbf10fc6bae9f65b4 = LightTexture.sky(local4_2_mbf10fc6bae9f65b4);
         return LightTexture.pack(
            Math.max(local5_3_mbf10fc6bae9f65b4, local6_4_mbf10fc6bae9f65b4), Math.max(local7_5_mbf10fc6bae9f65b4, local8_6_mbf10fc6bae9f65b4)
         );
      };
   }
}
