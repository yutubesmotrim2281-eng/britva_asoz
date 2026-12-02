package net.minecraft.client.renderer.item.properties.select;

import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.select.SelectItemModelProperty;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public record ContextDimension() implements SelectItemModelProperty<ResourceKey<Level>> {
   public static final SelectItemModelProperty.Type<net.minecraft.client.renderer.item.properties.select.ContextDimension, ResourceKey<Level>> TYPE = SelectItemModelProperty.Type.create(
      MapCodec.unit(new net.minecraft.client.renderer.item.properties.select.ContextDimension()), ResourceKey.codec(Registries.DIMENSION)
   );

   @Nullable
   public ResourceKey<Level> get(
      ItemStack arg0_m30006bc2ae1de6b3,
      @Nullable ClientLevel arg1_m30006bc2ae1de6b3,
      @Nullable LivingEntity arg2_m30006bc2ae1de6b3,
      int arg3_m30006bc2ae1de6b3,
      ItemDisplayContext arg4_m30006bc2ae1de6b3
   ) {
      return arg1_m30006bc2ae1de6b3 != null ? arg1_m30006bc2ae1de6b3.dimension() : null;
   }

   @Override
   public SelectItemModelProperty.Type<net.minecraft.client.renderer.item.properties.select.ContextDimension, ResourceKey<Level>> type() {
      return TYPE;
   }
}
