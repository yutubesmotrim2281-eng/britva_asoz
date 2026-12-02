package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.EquipmentAssetManager;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.ARGB;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.equipment.trim.ArmorTrim;
import net.minecraft.world.item.equipment.trim.TrimMaterial;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.world.item.equipment.EquipmentAsset;

@OnlyIn(Dist.CLIENT)
public class EquipmentLayerRenderer {
   private static final int NO_LAYER_COLOR = 0;
   private final EquipmentAssetManager equipmentAssets;
   private final Function<EquipmentLayerRenderer.LayerTextureKey, ResourceLocation> layerTextureLookup;
   private final Function<EquipmentLayerRenderer.TrimSpriteKey, TextureAtlasSprite> trimSpriteLookup;

   public void renderLayers(
      EquipmentClientInfo.LayerType arg0_m603adbb37310989b,
      ResourceKey<net.minecraft.world.item.equipment.EquipmentAsset> arg1_m603adbb37310989b,
      Model arg2_m603adbb37310989b,
      ItemStack arg3_m603adbb37310989b,
      PoseStack arg4_m603adbb37310989b,
      MultiBufferSource arg5_m603adbb37310989b,
      int arg6_m603adbb37310989b,
      @Nullable ResourceLocation arg7_m603adbb37310989b
   ) {
      List<EquipmentClientInfo.Layer> local9_1_m603adbb37310989b = this.equipmentAssets.get(arg1_m603adbb37310989b).getLayers(arg0_m603adbb37310989b);
      if (!local9_1_m603adbb37310989b.isEmpty()) {
         int local10_4_m603adbb37310989b = arg3_m603adbb37310989b.is(ItemTags.DYEABLE) ? DyedItemColor.getOrDefault(arg3_m603adbb37310989b, 0) : 0;
         boolean local11_5_m603adbb37310989b = arg3_m603adbb37310989b.hasFoil();

         for (EquipmentClientInfo.Layer local13_7_m603adbb37310989b : local9_1_m603adbb37310989b) {
            int local14_8_m603adbb37310989b = getColorForLayer(local13_7_m603adbb37310989b, local10_4_m603adbb37310989b);
            if (local14_8_m603adbb37310989b != 0) {
               ResourceLocation local15_11_m603adbb37310989b = local13_7_m603adbb37310989b.usePlayerTexture() && arg7_m603adbb37310989b != null
                  ? arg7_m603adbb37310989b
                  : this.layerTextureLookup.apply(new EquipmentLayerRenderer.LayerTextureKey(arg0_m603adbb37310989b, local13_7_m603adbb37310989b));
               VertexConsumer local16_12_m603adbb37310989b = ItemRenderer.getArmorFoilBuffer(
                  arg5_m603adbb37310989b, RenderType.armorCutoutNoCull(local15_11_m603adbb37310989b), local11_5_m603adbb37310989b
               );
               arg2_m603adbb37310989b.renderToBuffer(
                  arg4_m603adbb37310989b, local16_12_m603adbb37310989b, arg6_m603adbb37310989b, OverlayTexture.NO_OVERLAY, local14_8_m603adbb37310989b
               );
               local11_5_m603adbb37310989b = false;
            }
         }

         ArmorTrim local12_15_m603adbb37310989b = arg3_m603adbb37310989b.get(DataComponents.TRIM);
         if (local12_15_m603adbb37310989b != null) {
            TextureAtlasSprite local13_16_m603adbb37310989b = this.trimSpriteLookup
               .apply(new EquipmentLayerRenderer.TrimSpriteKey(local12_15_m603adbb37310989b, arg0_m603adbb37310989b, arg1_m603adbb37310989b));
            VertexConsumer local14_17_m603adbb37310989b = local13_16_m603adbb37310989b.wrap(
               arg5_m603adbb37310989b.getBuffer(Sheets.armorTrimsSheet(local12_15_m603adbb37310989b.pattern().value().decal()))
            );
            arg2_m603adbb37310989b.renderToBuffer(arg4_m603adbb37310989b, local14_17_m603adbb37310989b, arg6_m603adbb37310989b, OverlayTexture.NO_OVERLAY);
         }
      }
   }

   private static int getColorForLayer(EquipmentClientInfo.Layer arg0_mcecf066bcbf72bce, int arg1_mcecf066bcbf72bce) {
      Optional<EquipmentClientInfo.Dyeable> local2_1_mcecf066bcbf72bce = arg0_mcecf066bcbf72bce.dyeable();
      if (local2_1_mcecf066bcbf72bce.isPresent()) {
         int local3_2_mcecf066bcbf72bce = local2_1_mcecf066bcbf72bce.get().colorWhenUndyed().map(ARGB::opaque).orElse(0);
         return arg1_mcecf066bcbf72bce != 0 ? arg1_mcecf066bcbf72bce : local3_2_mcecf066bcbf72bce;
      } else {
         return -1;
      }
   }

   public EquipmentLayerRenderer(EquipmentAssetManager arg0_mc6417c51a698141c, TextureAtlas arg1_mc6417c51a698141c) {
      this.equipmentAssets = arg0_mc6417c51a698141c;
      this.layerTextureLookup = Util.memoize(arg0_m0c10f17ebb6f734a -> arg0_m0c10f17ebb6f734a.layer.getTextureLocation(arg0_m0c10f17ebb6f734a.layerType));
      this.trimSpriteLookup = Util.memoize(arg1_m560e5bb79499163d -> arg1_mc6417c51a698141c.getSprite(arg1_m560e5bb79499163d.textureId()));
   }

   public void renderLayers(
      EquipmentClientInfo.LayerType arg0_m6b44e4b45ff17ea4,
      ResourceKey<net.minecraft.world.item.equipment.EquipmentAsset> arg1_m6b44e4b45ff17ea4,
      Model arg2_m6b44e4b45ff17ea4,
      ItemStack arg3_m6b44e4b45ff17ea4,
      PoseStack arg4_m6b44e4b45ff17ea4,
      MultiBufferSource arg5_m6b44e4b45ff17ea4,
      int arg6_m6b44e4b45ff17ea4
   ) {
      this.renderLayers(
         arg0_m6b44e4b45ff17ea4,
         arg1_m6b44e4b45ff17ea4,
         arg2_m6b44e4b45ff17ea4,
         arg3_m6b44e4b45ff17ea4,
         arg4_m6b44e4b45ff17ea4,
         arg5_m6b44e4b45ff17ea4,
         arg6_m6b44e4b45ff17ea4,
         null
      );
   }

   @OnlyIn(Dist.CLIENT)
   record LayerTextureKey(EquipmentClientInfo.LayerType layerType, EquipmentClientInfo.Layer layer) {
   }

   @OnlyIn(Dist.CLIENT)
   record TrimSpriteKey(ArmorTrim trim, EquipmentClientInfo.LayerType layerType, ResourceKey<net.minecraft.world.item.equipment.EquipmentAsset> equipmentAssetId) {
      private static String getColorPaletteSuffix(Holder<TrimMaterial> var0, ResourceKey<net.minecraft.world.item.equipment.EquipmentAsset> var1) {
         String var2 = ((TrimMaterial)var0.value()).overrideArmorAssets().get(var1);
         return var2 != null ? var2 : ((TrimMaterial)var0.value()).assetName();
      }

      public ResourceLocation textureId() {
         ResourceLocation var1 = this.trim.pattern().value().assetId();
         String var2 = getColorPaletteSuffix(this.trim.material(), this.equipmentAssetId);
         return var1.withPath(var2x -> "trims/entity/" + this.layerType.getSerializedName() + "/" + var2x + "_" + var2);
      }
   }
}
