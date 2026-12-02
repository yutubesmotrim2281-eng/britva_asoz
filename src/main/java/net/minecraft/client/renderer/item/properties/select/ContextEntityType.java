package net.minecraft.client.renderer.item.properties.select;

import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.select.SelectItemModelProperty;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public record ContextEntityType() implements SelectItemModelProperty<ResourceKey<EntityType<?>>> {
   public static final SelectItemModelProperty.Type<net.minecraft.client.renderer.item.properties.select.ContextEntityType, ResourceKey<EntityType<?>>> TYPE = SelectItemModelProperty.Type.create(
      MapCodec.unit(new net.minecraft.client.renderer.item.properties.select.ContextEntityType()), ResourceKey.codec(Registries.ENTITY_TYPE)
   );

   @Override
   public SelectItemModelProperty.Type<net.minecraft.client.renderer.item.properties.select.ContextEntityType, ResourceKey<EntityType<?>>> type() {
      return TYPE;
   }

   @Nullable
   public ResourceKey<EntityType<?>> get(
      ItemStack arg0_m6eeff1a661fad353,
      @Nullable ClientLevel arg1_m6eeff1a661fad353,
      @Nullable LivingEntity arg2_m6eeff1a661fad353,
      int arg3_m6eeff1a661fad353,
      ItemDisplayContext arg4_m6eeff1a661fad353
   ) {
      return arg2_m6eeff1a661fad353 == null ? null : arg2_m6eeff1a661fad353.getType().builtInRegistryHolder().key();
   }
}
