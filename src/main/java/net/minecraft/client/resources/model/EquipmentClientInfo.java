package net.minecraft.client.resources.model;

import com.google.common.collect.ImmutableMap;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Map.Entry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.StringRepresentable;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public record EquipmentClientInfo(Map<EquipmentClientInfo.LayerType, List<EquipmentClientInfo.Layer>> layers) {
   private static final Codec<List<EquipmentClientInfo.Layer>> LAYER_LIST_CODEC = ExtraCodecs.nonEmptyList(EquipmentClientInfo.Layer.CODEC.listOf());
   public static final Codec<EquipmentClientInfo> CODEC = RecordCodecBuilder.create(
      var0 -> var0.group(
            ExtraCodecs.nonEmptyMap(Codec.unboundedMap(EquipmentClientInfo.LayerType.CODEC, LAYER_LIST_CODEC))
               .fieldOf("layers")
               .forGetter(EquipmentClientInfo::layers)
         )
         .apply(var0, EquipmentClientInfo::new)
   );

   public List<EquipmentClientInfo.Layer> getLayers(EquipmentClientInfo.LayerType var1) {
      return this.layers.getOrDefault(var1, List.of());
   }

   public static EquipmentClientInfo.Builder builder() {
      return new EquipmentClientInfo.Builder();
   }

   @OnlyIn(Dist.CLIENT)
   public static class Builder {
      private final Map<EquipmentClientInfo.LayerType, List<EquipmentClientInfo.Layer>> layersByType = new EnumMap<>(EquipmentClientInfo.LayerType.class);

      public EquipmentClientInfo.Builder addMainHumanoidLayer(ResourceLocation arg0_m5c540b21e64a3bc0, boolean arg1_m5c540b21e64a3bc0) {
         return this.addLayers(EquipmentClientInfo.LayerType.HUMANOID, EquipmentClientInfo.Layer.leatherDyeable(arg0_m5c540b21e64a3bc0, arg1_m5c540b21e64a3bc0));
      }

      public EquipmentClientInfo.Builder addHumanoidLayers(ResourceLocation arg0_m6dd34966272d5f5a, boolean arg1_m6dd34966272d5f5a) {
         this.addLayers(
            EquipmentClientInfo.LayerType.HUMANOID_LEGGINGS, EquipmentClientInfo.Layer.leatherDyeable(arg0_m6dd34966272d5f5a, arg1_m6dd34966272d5f5a)
         );
         this.addMainHumanoidLayer(arg0_m6dd34966272d5f5a, arg1_m6dd34966272d5f5a);
         return this;
      }

      public EquipmentClientInfo build() {
         return new EquipmentClientInfo(
            this.layersByType
               .entrySet()
               .stream()
               .collect(ImmutableMap.toImmutableMap(Entry::getKey, arg0_m827282f6bb20442f -> List.copyOf(arg0_m827282f6bb20442f.getValue())))
         );
      }

      public EquipmentClientInfo.Builder addLayers(EquipmentClientInfo.LayerType arg0_m5dad87a0f03fa3c6, EquipmentClientInfo.Layer... arg1_m5dad87a0f03fa3c6) {
         Collections.addAll(this.layersByType.computeIfAbsent(arg0_m5dad87a0f03fa3c6, arg0_m189b107eb270bdc0 -> new ArrayList<>()), arg1_m5dad87a0f03fa3c6);
         return this;
      }

      Builder() {
      }

      public EquipmentClientInfo.Builder addHumanoidLayers(ResourceLocation arg0_m11bca2e5156029b7) {
         return this.addHumanoidLayers(arg0_m11bca2e5156029b7, false);
      }
   }

   @OnlyIn(Dist.CLIENT)
   public record Dyeable(Optional<Integer> colorWhenUndyed) {
      public static final Codec<EquipmentClientInfo.Dyeable> CODEC = RecordCodecBuilder.create(
         var0 -> var0.group(ExtraCodecs.RGB_COLOR_CODEC.optionalFieldOf("color_when_undyed").forGetter(EquipmentClientInfo.Dyeable::colorWhenUndyed))
            .apply(var0, EquipmentClientInfo.Dyeable::new)
      );
   }

   @OnlyIn(Dist.CLIENT)
   public record Layer(ResourceLocation textureId, Optional<EquipmentClientInfo.Dyeable> dyeable, boolean usePlayerTexture) {
      public static final Codec<EquipmentClientInfo.Layer> CODEC = RecordCodecBuilder.create(
         arg0_m48b7e00d53df169e -> arg0_m48b7e00d53df169e.group(
               ResourceLocation.CODEC.fieldOf("texture").forGetter(EquipmentClientInfo.Layer::textureId),
               EquipmentClientInfo.Dyeable.CODEC.optionalFieldOf("dyeable").forGetter(EquipmentClientInfo.Layer::dyeable),
               Codec.BOOL.optionalFieldOf("use_player_texture", false).forGetter(EquipmentClientInfo.Layer::usePlayerTexture)
            )
            .apply(arg0_m48b7e00d53df169e, EquipmentClientInfo.Layer::new)
      );

      public Layer(ResourceLocation arg0_me9cca8d7c9126045) {
         this(arg0_me9cca8d7c9126045, Optional.empty(), false);
      }

      public static EquipmentClientInfo.Layer onlyIfDyed(ResourceLocation arg0_ma8f15cdaf36a8a0f, boolean arg1_ma8f15cdaf36a8a0f) {
         return new EquipmentClientInfo.Layer(
            arg0_ma8f15cdaf36a8a0f, arg1_ma8f15cdaf36a8a0f ? Optional.of(new EquipmentClientInfo.Dyeable(Optional.empty())) : Optional.empty(), false
         );
      }

      public ResourceLocation getTextureLocation(EquipmentClientInfo.LayerType arg0_m6bf3f7d9270a019e) {
         return this.textureId
            .withPath(
               arg1_mf25727f9e61e23ad -> "textures/entity/equipment/" + arg0_m6bf3f7d9270a019e.getSerializedName() + "/" + arg1_mf25727f9e61e23ad + ".png"
            );
      }

      public static EquipmentClientInfo.Layer leatherDyeable(ResourceLocation arg0_ma8cb573f932b824f, boolean arg1_ma8cb573f932b824f) {
         return new EquipmentClientInfo.Layer(
            arg0_ma8cb573f932b824f, arg1_ma8cb573f932b824f ? Optional.of(new EquipmentClientInfo.Dyeable(Optional.of(-6265536))) : Optional.empty(), false
         );
      }
   }

   @OnlyIn(Dist.CLIENT)
   public enum LayerType implements StringRepresentable {
      HUMANOID("humanoid"),
      HUMANOID_LEGGINGS("humanoid_leggings"),
      WINGS("wings"),
      WOLF_BODY("wolf_body"),
      HORSE_BODY("horse_body"),
      LLAMA_BODY("llama_body");

      public static final Codec<EquipmentClientInfo.LayerType> CODEC = StringRepresentable.fromEnum(EquipmentClientInfo.LayerType::values);
      private final String id;

      LayerType(String var3) {
         this.id = var3;
      }

      @Override
      public String getSerializedName() {
         return this.id;
      }
   }
}
