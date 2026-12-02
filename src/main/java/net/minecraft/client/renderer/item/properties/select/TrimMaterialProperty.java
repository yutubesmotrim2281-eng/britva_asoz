package net.minecraft.client.renderer.item.properties.select;

import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.select.SelectItemModelProperty;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.trim.ArmorTrim;
import net.minecraft.world.item.equipment.trim.TrimMaterial;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public record TrimMaterialProperty() implements SelectItemModelProperty<ResourceKey<TrimMaterial>> {
   public static final SelectItemModelProperty.Type<net.minecraft.client.renderer.item.properties.select.TrimMaterialProperty, ResourceKey<TrimMaterial>> TYPE = SelectItemModelProperty.Type.create(
      MapCodec.unit(new net.minecraft.client.renderer.item.properties.select.TrimMaterialProperty()), ResourceKey.codec(Registries.TRIM_MATERIAL)
   );

   @Override
   public SelectItemModelProperty.Type<net.minecraft.client.renderer.item.properties.select.TrimMaterialProperty, ResourceKey<TrimMaterial>> type() {
      return TYPE;
   }

   @Nullable
   public ResourceKey<TrimMaterial> get(
      ItemStack arg0_m53f21f2f81777ae0,
      @Nullable ClientLevel arg1_m53f21f2f81777ae0,
      @Nullable LivingEntity arg2_m53f21f2f81777ae0,
      int arg3_m53f21f2f81777ae0,
      ItemDisplayContext arg4_m53f21f2f81777ae0
   ) {
      ArmorTrim local6_1_m53f21f2f81777ae0 = arg0_m53f21f2f81777ae0.get(DataComponents.TRIM);
      return local6_1_m53f21f2f81777ae0 == null ? null : local6_1_m53f21f2f81777ae0.material().unwrapKey().orElse(null);
   }
}
