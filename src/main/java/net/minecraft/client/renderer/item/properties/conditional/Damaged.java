package net.minecraft.client.renderer.item.properties.conditional;

import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperty;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public record Damaged() implements ConditionalItemModelProperty {
   public static final MapCodec<net.minecraft.client.renderer.item.properties.conditional.Damaged> MAP_CODEC = MapCodec.unit(new net.minecraft.client.renderer.item.properties.conditional.Damaged());

   @Override
   public MapCodec<net.minecraft.client.renderer.item.properties.conditional.Damaged> type() {
      return MAP_CODEC;
   }

   @Override
   public boolean get(
      ItemStack arg0_ma07d37bcdfc1c547,
      @Nullable ClientLevel arg1_ma07d37bcdfc1c547,
      @Nullable LivingEntity arg2_ma07d37bcdfc1c547,
      int arg3_ma07d37bcdfc1c547,
      ItemDisplayContext arg4_ma07d37bcdfc1c547
   ) {
      return arg0_ma07d37bcdfc1c547.isDamaged();
   }
}
