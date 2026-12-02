package net.minecraft.client.resources.model;

import com.mojang.logging.LogUtils;
import com.mojang.math.Transformation;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.block.model.UnbakedBlockStateModel;
import net.minecraft.client.renderer.item.ClientItem;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.MissingItemModel;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;

@OnlyIn(Dist.CLIENT)
public class ModelBakery {
   public static final Material FIRE_0 = new Material(TextureAtlas.LOCATION_BLOCKS, ResourceLocation.withDefaultNamespace("block/fire_0"));
   public static final Material FIRE_1 = new Material(TextureAtlas.LOCATION_BLOCKS, ResourceLocation.withDefaultNamespace("block/fire_1"));
   public static final Material LAVA_FLOW = new Material(TextureAtlas.LOCATION_BLOCKS, ResourceLocation.withDefaultNamespace("block/lava_flow"));
   public static final Material WATER_FLOW = new Material(TextureAtlas.LOCATION_BLOCKS, ResourceLocation.withDefaultNamespace("block/water_flow"));
   public static final Material WATER_OVERLAY = new Material(TextureAtlas.LOCATION_BLOCKS, ResourceLocation.withDefaultNamespace("block/water_overlay"));
   public static final Material BANNER_BASE = new Material(Sheets.BANNER_SHEET, ResourceLocation.withDefaultNamespace("entity/banner_base"));
   public static final Material SHIELD_BASE = new Material(Sheets.SHIELD_SHEET, ResourceLocation.withDefaultNamespace("entity/shield_base"));
   public static final Material NO_PATTERN_SHIELD = new Material(Sheets.SHIELD_SHEET, ResourceLocation.withDefaultNamespace("entity/shield_base_nopattern"));
   public static final int DESTROY_STAGE_COUNT = 10;
   public static final List<ResourceLocation> DESTROY_STAGES = IntStream.range(0, 10)
      .mapToObj(arg0_m7c7d8e6b32149526 -> ResourceLocation.withDefaultNamespace("block/destroy_stage_" + arg0_m7c7d8e6b32149526))
      .collect(Collectors.toList());
   public static final List<ResourceLocation> BREAKING_LOCATIONS = DESTROY_STAGES.stream()
      .map(arg0_mcd67b90edd033258 -> arg0_mcd67b90edd033258.withPath(arg0_m919da33fdb15e1e8 -> "textures/" + arg0_m919da33fdb15e1e8 + ".png"))
      .collect(Collectors.toList());
   public static final List<RenderType> DESTROY_TYPES = BREAKING_LOCATIONS.stream().map(RenderType::crumbling).collect(Collectors.toList());
   static final Logger LOGGER = LogUtils.getLogger();
   private final EntityModelSet entityModelSet;
   final Map<ModelBakery.BakedCacheKey, BakedModel> bakedCache = new HashMap<>();
   private final Map<ModelResourceLocation, UnbakedBlockStateModel> unbakedBlockStateModels;
   private final Map<ResourceLocation, ClientItem> clientInfos;
   final Map<ResourceLocation, UnbakedModel> unbakedPlainModels;
   final UnbakedModel missingModel;

   public ModelBakery(
      EntityModelSet arg0_m5ca84df81da0a2cb,
      Map<ModelResourceLocation, UnbakedBlockStateModel> arg1_m5ca84df81da0a2cb,
      Map<ResourceLocation, ClientItem> arg2_m5ca84df81da0a2cb,
      Map<ResourceLocation, UnbakedModel> arg3_m5ca84df81da0a2cb,
      UnbakedModel arg4_m5ca84df81da0a2cb
   ) {
      this.entityModelSet = arg0_m5ca84df81da0a2cb;
      this.unbakedBlockStateModels = arg1_m5ca84df81da0a2cb;
      this.clientInfos = arg2_m5ca84df81da0a2cb;
      this.unbakedPlainModels = arg3_m5ca84df81da0a2cb;
      this.missingModel = arg4_m5ca84df81da0a2cb;
   }

   public ModelBakery.BakingResult bakeModels(ModelBakery.TextureGetter arg0_mde4d1161076ec1e8) {
      BakedModel local2_1_mde4d1161076ec1e8 = UnbakedModel.bakeWithTopModelValues(
         this.missingModel, new ModelBakery.ModelBakerImpl(arg0_mde4d1161076ec1e8, () -> "missing"), BlockModelRotation.X0_Y0
      );
      Map<ModelResourceLocation, BakedModel> local3_2_mde4d1161076ec1e8 = new HashMap<>(this.unbakedBlockStateModels.size());
      this.unbakedBlockStateModels
         .forEach(
            (arg2_m66045cc71d622e1d, arg3_m66045cc71d622e1d) -> {
               try {
                  BakedModel local5_1_m66045cc71d622e1d = arg3_m66045cc71d622e1d.bake(
                     new ModelBakery.ModelBakerImpl(arg0_mde4d1161076ec1e8, arg2_m66045cc71d622e1d::toString)
                  );
                  local3_2_mde4d1161076ec1e8.put(arg2_m66045cc71d622e1d, local5_1_m66045cc71d622e1d);
               } catch (Exception local5_4_m66045cc71d622e1d) {
                  LOGGER.warn("Unable to bake model: '{}': {}", arg2_m66045cc71d622e1d, local5_4_m66045cc71d622e1d);
               }
            }
         );
      ItemModel local4_3_mde4d1161076ec1e8 = new MissingItemModel(local2_1_mde4d1161076ec1e8);
      Map<ResourceLocation, ItemModel> local5_4_mde4d1161076ec1e8 = new HashMap<>(this.clientInfos.size());
      Map<ResourceLocation, ClientItem.Properties> local6_5_mde4d1161076ec1e8 = new HashMap<>(this.clientInfos.size());
      this.clientInfos
         .forEach(
            (arg4_mdf0c4d3d20235c1d, arg5_mdf0c4d3d20235c1d) -> {
               ModelDebugName local7_1_mdf0c4d3d20235c1d = () -> arg4_mdf0c4d3d20235c1d + "#inventory";
               ModelBakery.ModelBakerImpl local8_2_mdf0c4d3d20235c1d = new ModelBakery.ModelBakerImpl(arg0_mde4d1161076ec1e8, local7_1_mdf0c4d3d20235c1d);
               ItemModel.BakingContext local9_3_mdf0c4d3d20235c1d = new ItemModel.BakingContext(
                  local8_2_mdf0c4d3d20235c1d, this.entityModelSet, local4_3_mde4d1161076ec1e8
               );

               try {
                  ItemModel local10_4_mdf0c4d3d20235c1d = arg5_mdf0c4d3d20235c1d.model().bake(local9_3_mdf0c4d3d20235c1d);
                  local5_4_mde4d1161076ec1e8.put(arg4_mdf0c4d3d20235c1d, local10_4_mdf0c4d3d20235c1d);
                  if (!arg5_mdf0c4d3d20235c1d.properties().equals(ClientItem.Properties.DEFAULT)) {
                     local6_5_mde4d1161076ec1e8.put(arg4_mdf0c4d3d20235c1d, arg5_mdf0c4d3d20235c1d.properties());
                  }
               } catch (Exception local10_7_mdf0c4d3d20235c1d) {
                  LOGGER.warn("Unable to bake item model: '{}'", arg4_mdf0c4d3d20235c1d, local10_7_mdf0c4d3d20235c1d);
               }
            }
         );
      return new ModelBakery.BakingResult(
         local2_1_mde4d1161076ec1e8, local3_2_mde4d1161076ec1e8, local4_3_mde4d1161076ec1e8, local5_4_mde4d1161076ec1e8, local6_5_mde4d1161076ec1e8
      );
   }

   @OnlyIn(Dist.CLIENT)
   record BakedCacheKey(ResourceLocation id, Transformation transformation, boolean isUvLocked) {
   }

   @OnlyIn(Dist.CLIENT)
   public record BakingResult(
      BakedModel missingModel,
      Map<ModelResourceLocation, BakedModel> blockStateModels,
      ItemModel missingItemModel,
      Map<ResourceLocation, ItemModel> itemStackModels,
      Map<ResourceLocation, ClientItem.Properties> itemProperties
   ) {
   }

   @OnlyIn(Dist.CLIENT)
   class ModelBakerImpl implements ModelBaker {
      private final ModelDebugName rootName;
      private final SpriteGetter modelTextureGetter;

      @Override
      public SpriteGetter sprites() {
         return this.modelTextureGetter;
      }

      @Override
      public ModelDebugName rootName() {
         return this.rootName;
      }

      @Override
      public BakedModel bake(ResourceLocation var1, ModelState var2) {
         ModelBakery.BakedCacheKey var3 = new ModelBakery.BakedCacheKey(var1, var2.getRotation(), var2.isUvLocked());
         BakedModel var4 = ModelBakery.this.bakedCache.get(var3);
         if (var4 != null) {
            return var4;
         }

         UnbakedModel var5 = this.getModel(var1);
         BakedModel var6 = UnbakedModel.bakeWithTopModelValues(var5, this, var2);
         ModelBakery.this.bakedCache.put(var3, var6);
         return var6;
      }

      private UnbakedModel getModel(ResourceLocation var1) {
         UnbakedModel var2 = ModelBakery.this.unbakedPlainModels.get(var1);
         if (var2 == null) {
            ModelBakery.LOGGER.warn("Requested a model that was not discovered previously: {}", var1);
            return ModelBakery.this.missingModel;
         } else {
            return var2;
         }
      }

      ModelBakerImpl(ModelBakery.TextureGetter var2, ModelDebugName var3) {
         this.modelTextureGetter = var2.bind(var3);
         this.rootName = var3;
      }
   }

   @OnlyIn(Dist.CLIENT)
   public interface TextureGetter {
      TextureAtlasSprite reportMissingReference(ModelDebugName var1, String var2);

      TextureAtlasSprite get(ModelDebugName var1, Material var2);

      default SpriteGetter bind(final ModelDebugName var1) {
         return new SpriteGetter() {
            @Override
            public TextureAtlasSprite reportMissingReference(String var1x) {
               return TextureGetter.this.reportMissingReference(var1, var1x);
            }

            @Override
            public TextureAtlasSprite get(Material var1x) {
               return TextureGetter.this.get(var1, var1x);
            }
         };
      }
   }
}
