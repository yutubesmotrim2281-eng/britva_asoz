package net.minecraft.client.renderer.item;

import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.BundleItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class BundleSelectedItemSpecialRenderer implements ItemModel {
   static final ItemModel INSTANCE = new BundleSelectedItemSpecialRenderer();

   @Override
   public void update(
      ItemStackRenderState arg0_m899babf58c4dfb77,
      ItemStack arg1_m899babf58c4dfb77,
      ItemModelResolver arg2_m899babf58c4dfb77,
      ItemDisplayContext arg3_m899babf58c4dfb77,
      @Nullable ClientLevel arg4_m899babf58c4dfb77,
      @Nullable LivingEntity arg5_m899babf58c4dfb77,
      int arg6_m899babf58c4dfb77
   ) {
      ItemStack local8_1_m899babf58c4dfb77 = BundleItem.getSelectedItemStack(arg1_m899babf58c4dfb77);
      if (!local8_1_m899babf58c4dfb77.isEmpty()) {
         arg2_m899babf58c4dfb77.appendItemLayers(
            arg0_m899babf58c4dfb77, local8_1_m899babf58c4dfb77, arg3_m899babf58c4dfb77, arg4_m899babf58c4dfb77, arg5_m899babf58c4dfb77, arg6_m899babf58c4dfb77
         );
      }
   }

   @OnlyIn(Dist.CLIENT)
   public record Unbaked() implements ItemModel.Unbaked {
      public static final MapCodec<BundleSelectedItemSpecialRenderer.Unbaked> MAP_CODEC = MapCodec.unit(new BundleSelectedItemSpecialRenderer.Unbaked());

      @Override
      public void resolveDependencies(ResolvableModel.Resolver var1) {
      }

      @Override
      public ItemModel bake(ItemModel.BakingContext var1) {
         return BundleSelectedItemSpecialRenderer.INSTANCE;
      }

      @Override
      public MapCodec<BundleSelectedItemSpecialRenderer.Unbaked> type() {
         return MAP_CODEC;
      }
   }
}
