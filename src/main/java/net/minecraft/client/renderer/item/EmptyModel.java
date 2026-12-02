package net.minecraft.client.renderer.item;

import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class EmptyModel implements ItemModel {
   public static final ItemModel INSTANCE = new EmptyModel();

   @Override
   public void update(
      ItemStackRenderState arg0_m893d1be8650b6236,
      ItemStack arg1_m893d1be8650b6236,
      ItemModelResolver arg2_m893d1be8650b6236,
      ItemDisplayContext arg3_m893d1be8650b6236,
      @Nullable ClientLevel arg4_m893d1be8650b6236,
      @Nullable LivingEntity arg5_m893d1be8650b6236,
      int arg6_m893d1be8650b6236
   ) {
   }

   @OnlyIn(Dist.CLIENT)
   public record Unbaked() implements ItemModel.Unbaked {
      public static final MapCodec<EmptyModel.Unbaked> MAP_CODEC = MapCodec.unit(EmptyModel.Unbaked::new);

      @Override
      public void resolveDependencies(ResolvableModel.Resolver var1) {
      }

      @Override
      public ItemModel bake(ItemModel.BakingContext var1) {
         return EmptyModel.INSTANCE;
      }

      @Override
      public MapCodec<EmptyModel.Unbaked> type() {
         return MAP_CODEC;
      }
   }
}
