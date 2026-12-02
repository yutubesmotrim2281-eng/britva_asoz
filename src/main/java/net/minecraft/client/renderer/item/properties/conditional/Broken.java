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
public record Broken() implements ConditionalItemModelProperty {
   public static final MapCodec<net.minecraft.client.renderer.item.properties.conditional.Broken> MAP_CODEC = MapCodec.unit(new net.minecraft.client.renderer.item.properties.conditional.Broken());

   @Override
   public boolean get(
      ItemStack arg0_m95c181cbbae3bd3d,
      @Nullable ClientLevel arg1_m95c181cbbae3bd3d,
      @Nullable LivingEntity arg2_m95c181cbbae3bd3d,
      int arg3_m95c181cbbae3bd3d,
      ItemDisplayContext arg4_m95c181cbbae3bd3d
   ) {
      return arg0_m95c181cbbae3bd3d.nextDamageWillBreak();
   }

   @Override
   public MapCodec<net.minecraft.client.renderer.item.properties.conditional.Broken> type() {
      return MAP_CODEC;
   }
}
