package net.minecraft.client.renderer.item;

import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.BlockModelRotation;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public interface ItemModel {
   void update(
      ItemStackRenderState var1,
      ItemStack var2,
      ItemModelResolver var3,
      ItemDisplayContext var4,
      @Nullable ClientLevel var5,
      @Nullable LivingEntity var6,
      int var7
   );

   @OnlyIn(Dist.CLIENT)
   record BakingContext(ModelBaker blockModelBaker, EntityModelSet entityModelSet, ItemModel missingItemModel) {
      public BakedModel bake(ResourceLocation var1) {
         return this.blockModelBaker().bake(var1, BlockModelRotation.X0_Y0);
      }
   }

   @OnlyIn(Dist.CLIENT)
   interface Unbaked extends ResolvableModel {
      MapCodec<? extends ItemModel.Unbaked> type();

      ItemModel bake(ItemModel.BakingContext var1);
   }
}
