package net.minecraft.client.renderer.item;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.color.item.ItemTintSources;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class BlockModelWrapper implements ItemModel {
   private final BakedModel model;
   private final List<ItemTintSource> tints;

   BlockModelWrapper(BakedModel arg0_md15b4b8d0fe9addc, List<ItemTintSource> arg1_md15b4b8d0fe9addc) {
      this.model = arg0_md15b4b8d0fe9addc;
      this.tints = arg1_md15b4b8d0fe9addc;
   }

   private static boolean hasSpecialAnimatedTexture(ItemStack arg0_m6f81d8adbe841a1b) {
      return arg0_m6f81d8adbe841a1b.is(ItemTags.COMPASSES) || arg0_m6f81d8adbe841a1b.is(Items.CLOCK);
   }

   @Override
   public void update(
      ItemStackRenderState arg0_m2e43efb3568f10bb,
      ItemStack arg1_m2e43efb3568f10bb,
      ItemModelResolver arg2_m2e43efb3568f10bb,
      ItemDisplayContext arg3_m2e43efb3568f10bb,
      @Nullable ClientLevel arg4_m2e43efb3568f10bb,
      @Nullable LivingEntity arg5_m2e43efb3568f10bb,
      int arg6_m2e43efb3568f10bb
   ) {
      ItemStackRenderState.LayerRenderState local8_1_m2e43efb3568f10bb = arg0_m2e43efb3568f10bb.newLayer();
      if (arg1_m2e43efb3568f10bb.hasFoil()) {
         local8_1_m2e43efb3568f10bb.setFoilType(
            hasSpecialAnimatedTexture(arg1_m2e43efb3568f10bb) ? ItemStackRenderState.FoilType.SPECIAL : ItemStackRenderState.FoilType.STANDARD
         );
      }

      int local9_5_m2e43efb3568f10bb = this.tints.size();
      int[] local10_6_m2e43efb3568f10bb = local8_1_m2e43efb3568f10bb.prepareTintLayers(local9_5_m2e43efb3568f10bb);

      for (int local11_7_m2e43efb3568f10bb = 0; local11_7_m2e43efb3568f10bb < local9_5_m2e43efb3568f10bb; local11_7_m2e43efb3568f10bb++) {
         local10_6_m2e43efb3568f10bb[local11_7_m2e43efb3568f10bb] = this.tints
            .get(local11_7_m2e43efb3568f10bb)
            .calculate(arg1_m2e43efb3568f10bb, arg4_m2e43efb3568f10bb, arg5_m2e43efb3568f10bb);
      }

      RenderType local11_9_m2e43efb3568f10bb = ItemBlockRenderTypes.getRenderType(arg1_m2e43efb3568f10bb);
      local8_1_m2e43efb3568f10bb.setupBlockModel(this.model, local11_9_m2e43efb3568f10bb);
   }

   @OnlyIn(Dist.CLIENT)
   public record Unbaked(ResourceLocation model, List<ItemTintSource> tints) implements ItemModel.Unbaked {
      public static final MapCodec<BlockModelWrapper.Unbaked> MAP_CODEC = RecordCodecBuilder.mapCodec(
         var0 -> var0.group(
               ResourceLocation.CODEC.fieldOf("model").forGetter(BlockModelWrapper.Unbaked::model),
               ItemTintSources.CODEC.listOf().optionalFieldOf("tints", List.of()).forGetter(BlockModelWrapper.Unbaked::tints)
            )
            .apply(var0, BlockModelWrapper.Unbaked::new)
      );

      @Override
      public ItemModel bake(ItemModel.BakingContext var1) {
         BakedModel var2 = var1.bake(this.model);
         return new BlockModelWrapper(var2, this.tints);
      }

      @Override
      public MapCodec<BlockModelWrapper.Unbaked> type() {
         return MAP_CODEC;
      }

      @Override
      public void resolveDependencies(ResolvableModel.Resolver var1) {
         var1.resolve(this.model);
      }
   }
}
