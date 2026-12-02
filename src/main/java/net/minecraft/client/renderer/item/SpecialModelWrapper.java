package net.minecraft.client.renderer.item;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import javax.annotation.Nullable;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.renderer.special.SpecialModelRenderers;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class SpecialModelWrapper<T> implements ItemModel {
   private final SpecialModelRenderer<T> specialRenderer;
   private final BakedModel baseModel;

   public SpecialModelWrapper(SpecialModelRenderer<T> arg0_mf57a50d77b5eeb48, BakedModel arg1_mf57a50d77b5eeb48) {
      this.specialRenderer = arg0_mf57a50d77b5eeb48;
      this.baseModel = arg1_mf57a50d77b5eeb48;
   }

   @Override
   public void update(
      ItemStackRenderState arg0_m1be60ef24e8a91ba,
      ItemStack arg1_m1be60ef24e8a91ba,
      ItemModelResolver arg2_m1be60ef24e8a91ba,
      ItemDisplayContext arg3_m1be60ef24e8a91ba,
      @Nullable ClientLevel arg4_m1be60ef24e8a91ba,
      @Nullable LivingEntity arg5_m1be60ef24e8a91ba,
      int arg6_m1be60ef24e8a91ba
   ) {
      ItemStackRenderState.LayerRenderState local8_1_m1be60ef24e8a91ba = arg0_m1be60ef24e8a91ba.newLayer();
      if (arg1_m1be60ef24e8a91ba.hasFoil()) {
         local8_1_m1be60ef24e8a91ba.setFoilType(ItemStackRenderState.FoilType.STANDARD);
      }

      local8_1_m1be60ef24e8a91ba.setupSpecialModel(this.specialRenderer, this.specialRenderer.extractArgument(arg1_m1be60ef24e8a91ba), this.baseModel);
   }

   @OnlyIn(Dist.CLIENT)
   public record Unbaked(ResourceLocation base, SpecialModelRenderer.Unbaked specialModel) implements ItemModel.Unbaked {
      public static final MapCodec<SpecialModelWrapper.Unbaked> MAP_CODEC = RecordCodecBuilder.mapCodec(
         var0 -> var0.group(
               ResourceLocation.CODEC.fieldOf("base").forGetter(SpecialModelWrapper.Unbaked::base),
               SpecialModelRenderers.CODEC.fieldOf("model").forGetter(SpecialModelWrapper.Unbaked::specialModel)
            )
            .apply(var0, SpecialModelWrapper.Unbaked::new)
      );

      @Override
      public void resolveDependencies(ResolvableModel.Resolver var1) {
         var1.resolve(this.base);
      }

      @Override
      public MapCodec<SpecialModelWrapper.Unbaked> type() {
         return MAP_CODEC;
      }

      @Override
      public ItemModel bake(ItemModel.BakingContext var1) {
         BakedModel var2 = var1.bake(this.base);
         SpecialModelRenderer var3 = this.specialModel.bake(var1.entityModelSet());
         return var3 == null ? var1.missingItemModel() : new SpecialModelWrapper(var3, var2);
      }
   }
}
