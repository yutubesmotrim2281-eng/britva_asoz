package net.minecraft.client.renderer.item.properties.conditional;

import com.mojang.serialization.MapCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ExtraCodecs;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.client.renderer.item.properties.conditional.Damaged;
import net.minecraft.client.renderer.item.properties.conditional.IsCarried;
import net.minecraft.client.renderer.item.properties.conditional.IsUsingItem;
import net.minecraft.client.renderer.item.properties.conditional.BundleHasSelectedItem;
import net.minecraft.client.renderer.item.properties.conditional.IsSelected;
import net.minecraft.client.renderer.item.properties.conditional.Broken;

@OnlyIn(Dist.CLIENT)
public class ConditionalItemModelProperties {
   private static final ExtraCodecs.LateBoundIdMapper<ResourceLocation, MapCodec<? extends ConditionalItemModelProperty>> ID_MAPPER = new ExtraCodecs.LateBoundIdMapper<>();
   public static final MapCodec<ConditionalItemModelProperty> MAP_CODEC = ID_MAPPER.codec(ResourceLocation.CODEC)
      .dispatchMap("property", ConditionalItemModelProperty::type, var0 -> var0);

   public static void bootstrap() {
      ID_MAPPER.put(ResourceLocation.withDefaultNamespace("custom_model_data"), CustomModelDataProperty.MAP_CODEC);
      ID_MAPPER.put(ResourceLocation.withDefaultNamespace("using_item"), net.minecraft.client.renderer.item.properties.conditional.IsUsingItem.MAP_CODEC);
      ID_MAPPER.put(ResourceLocation.withDefaultNamespace("broken"), net.minecraft.client.renderer.item.properties.conditional.Broken.MAP_CODEC);
      ID_MAPPER.put(ResourceLocation.withDefaultNamespace("damaged"), net.minecraft.client.renderer.item.properties.conditional.Damaged.MAP_CODEC);
      ID_MAPPER.put(ResourceLocation.withDefaultNamespace("fishing_rod/cast"), FishingRodCast.MAP_CODEC);
      ID_MAPPER.put(ResourceLocation.withDefaultNamespace("has_component"), HasComponent.MAP_CODEC);
      ID_MAPPER.put(ResourceLocation.withDefaultNamespace("bundle/has_selected_item"), net.minecraft.client.renderer.item.properties.conditional.BundleHasSelectedItem.MAP_CODEC);
      ID_MAPPER.put(ResourceLocation.withDefaultNamespace("selected"), net.minecraft.client.renderer.item.properties.conditional.IsSelected.MAP_CODEC);
      ID_MAPPER.put(ResourceLocation.withDefaultNamespace("carried"), net.minecraft.client.renderer.item.properties.conditional.IsCarried.MAP_CODEC);
      ID_MAPPER.put(ResourceLocation.withDefaultNamespace("extended_view"), ExtendedView.MAP_CODEC);
      ID_MAPPER.put(ResourceLocation.withDefaultNamespace("keybind_down"), IsKeybindDown.MAP_CODEC);
      ID_MAPPER.put(ResourceLocation.withDefaultNamespace("view_entity"), IsViewEntity.MAP_CODEC);
   }
}
