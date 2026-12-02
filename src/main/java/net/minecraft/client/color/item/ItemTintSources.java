package net.minecraft.client.color.item;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ExtraCodecs;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.client.color.item.TeamColor;
import net.minecraft.client.color.item.Firework;
import net.minecraft.client.color.item.MapColor;
import net.minecraft.client.color.item.Potion;
import net.minecraft.client.color.item.Dye;

@OnlyIn(Dist.CLIENT)
public class ItemTintSources {
   private static final ExtraCodecs.LateBoundIdMapper<ResourceLocation, MapCodec<? extends ItemTintSource>> ID_MAPPER = new ExtraCodecs.LateBoundIdMapper<>();
   public static final Codec<ItemTintSource> CODEC = ID_MAPPER.codec(ResourceLocation.CODEC).dispatch(ItemTintSource::type, var0 -> var0);

   public static void bootstrap() {
      ID_MAPPER.put(ResourceLocation.withDefaultNamespace("custom_model_data"), CustomModelDataSource.MAP_CODEC);
      ID_MAPPER.put(ResourceLocation.withDefaultNamespace("constant"), Constant.MAP_CODEC);
      ID_MAPPER.put(ResourceLocation.withDefaultNamespace("dye"), net.minecraft.client.color.item.Dye.MAP_CODEC);
      ID_MAPPER.put(ResourceLocation.withDefaultNamespace("grass"), GrassColorSource.MAP_CODEC);
      ID_MAPPER.put(ResourceLocation.withDefaultNamespace("firework"), net.minecraft.client.color.item.Firework.MAP_CODEC);
      ID_MAPPER.put(ResourceLocation.withDefaultNamespace("potion"), net.minecraft.client.color.item.Potion.MAP_CODEC);
      ID_MAPPER.put(ResourceLocation.withDefaultNamespace("map_color"), net.minecraft.client.color.item.MapColor.MAP_CODEC);
      ID_MAPPER.put(ResourceLocation.withDefaultNamespace("team"), net.minecraft.client.color.item.TeamColor.MAP_CODEC);
   }
}
