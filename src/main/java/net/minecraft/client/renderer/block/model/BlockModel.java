package net.minecraft.client.renderer.block.model;

import com.google.common.annotations.VisibleForTesting;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.io.Reader;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.client.resources.model.SimpleBakedModel;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class BlockModel implements UnbakedModel {
   @VisibleForTesting
   static final Gson GSON = new GsonBuilder()
      .registerTypeAdapter(BlockModel.class, new BlockModel.Deserializer())
      .registerTypeAdapter(BlockElement.class, new BlockElement.Deserializer())
      .registerTypeAdapter(BlockElementFace.class, new BlockElementFace.Deserializer())
      .registerTypeAdapter(BlockFaceUV.class, new BlockFaceUV.Deserializer())
      .registerTypeAdapter(ItemTransform.class, new ItemTransform.Deserializer())
      .registerTypeAdapter(ItemTransforms.class, new ItemTransforms.Deserializer())
      .create();
   private final List<BlockElement> elements;
   @Nullable
   private final UnbakedModel.GuiLight guiLight;
   @Nullable
   private final Boolean hasAmbientOcclusion;
   @Nullable
   private final ItemTransforms transforms;
   @VisibleForTesting
   private final TextureSlots.Data textureSlots;
   @Nullable
   private UnbakedModel parent;
   @Nullable
   private final ResourceLocation parentLocation;

   @Override
   public TextureSlots.Data getTextureSlots() {
      return this.textureSlots;
   }

   @Nullable
   @Override
   public Boolean getAmbientOcclusion() {
      return this.hasAmbientOcclusion;
   }

   public static BlockModel fromStream(Reader arg0_m8d32f4437321be2d) {
      return GsonHelper.fromJson(GSON, arg0_m8d32f4437321be2d, BlockModel.class);
   }

   @Override
   public BakedModel bake(
      TextureSlots arg0_maed633215e1fac19,
      ModelBaker arg1_maed633215e1fac19,
      ModelState arg2_maed633215e1fac19,
      boolean arg3_maed633215e1fac19,
      boolean arg4_maed633215e1fac19,
      ItemTransforms arg5_maed633215e1fac19
   ) {
      return this.elements.isEmpty() && this.parent != null
         ? this.parent
            .bake(
               arg0_maed633215e1fac19, arg1_maed633215e1fac19, arg2_maed633215e1fac19, arg3_maed633215e1fac19, arg4_maed633215e1fac19, arg5_maed633215e1fac19
            )
         : SimpleBakedModel.bakeElements(
            this.elements,
            arg0_maed633215e1fac19,
            arg1_maed633215e1fac19.sprites(),
            arg2_maed633215e1fac19,
            arg3_maed633215e1fac19,
            arg4_maed633215e1fac19,
            true,
            arg5_maed633215e1fac19
         );
   }

   @Override
   public void resolveDependencies(ResolvableModel.Resolver arg0_me7454c800a173e6e) {
      if (this.parentLocation != null) {
         this.parent = arg0_me7454c800a173e6e.resolve(this.parentLocation);
      }
   }

   @Nullable
   @Override
   public UnbakedModel.GuiLight getGuiLight() {
      return this.guiLight;
   }

   @Nullable
   @Override
   public UnbakedModel getParent() {
      return this.parent;
   }

   @Nullable
   @VisibleForTesting
   List<BlockElement> getElements() {
      return this.elements;
   }

   public BlockModel(
      @Nullable ResourceLocation arg0_ma1b94ac207ef7421,
      List<BlockElement> arg1_ma1b94ac207ef7421,
      TextureSlots.Data arg2_ma1b94ac207ef7421,
      @Nullable Boolean arg3_ma1b94ac207ef7421,
      @Nullable UnbakedModel.GuiLight arg4_ma1b94ac207ef7421,
      @Nullable ItemTransforms arg5_ma1b94ac207ef7421
   ) {
      this.elements = arg1_ma1b94ac207ef7421;
      this.hasAmbientOcclusion = arg3_ma1b94ac207ef7421;
      this.guiLight = arg4_ma1b94ac207ef7421;
      this.textureSlots = arg2_ma1b94ac207ef7421;
      this.parentLocation = arg0_ma1b94ac207ef7421;
      this.transforms = arg5_ma1b94ac207ef7421;
   }

   @Nullable
   @Override
   public ItemTransforms getTransforms() {
      return this.transforms;
   }

   @Nullable
   @VisibleForTesting
   ResourceLocation getParentLocation() {
      return this.parentLocation;
   }

   @OnlyIn(Dist.CLIENT)
   public static class Deserializer implements JsonDeserializer<BlockModel> {
      private TextureSlots.Data getTextureMap(JsonObject var1) {
         if (var1.has("textures")) {
            JsonObject var2 = GsonHelper.getAsJsonObject(var1, "textures");
            return TextureSlots.parseTextureMap(var2, TextureAtlas.LOCATION_BLOCKS);
         } else {
            return TextureSlots.Data.EMPTY;
         }
      }

      @Nullable
      protected Boolean getAmbientOcclusion(JsonObject var1) {
         return var1.has("ambientocclusion") ? GsonHelper.getAsBoolean(var1, "ambientocclusion") : null;
      }

      private String getParentName(JsonObject var1) {
         return GsonHelper.getAsString(var1, "parent", "");
      }

      protected List<BlockElement> getElements(JsonDeserializationContext var1, JsonObject var2) {
         if (!var2.has("elements")) {
            return List.of();
         }

         ArrayList var3 = new ArrayList();

         for (JsonElement var5 : GsonHelper.getAsJsonArray(var2, "elements")) {
            var3.add((BlockElement)var1.deserialize(var5, BlockElement.class));
         }

         return var3;
      }

      public BlockModel deserialize(JsonElement var1, Type var2, JsonDeserializationContext var3) throws JsonParseException {
         JsonObject var4 = var1.getAsJsonObject();
         java.util.List<net.minecraft.client.renderer.block.model.BlockElement> var5 = this.getElements(var3, var4);
         String var6 = this.getParentName(var4);
         TextureSlots.Data var7 = this.getTextureMap(var4);
         Boolean var8 = this.getAmbientOcclusion(var4);
         ItemTransforms var9 = null;
         if (var4.has("display")) {
            JsonObject var10 = GsonHelper.getAsJsonObject(var4, "display");
            var9 = var3.deserialize(var10, ItemTransforms.class);
         }

         UnbakedModel.GuiLight var12 = null;
         if (var4.has("gui_light")) {
            var12 = UnbakedModel.GuiLight.getByName(GsonHelper.getAsString(var4, "gui_light"));
         }

         ResourceLocation var11 = var6.isEmpty() ? null : ResourceLocation.parse(var6);
         return new BlockModel(var11, var5, var7, var8, var12, var9);
      }
   }
}
