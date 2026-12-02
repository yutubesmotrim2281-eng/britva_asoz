package net.minecraft.client.renderer.item;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class CompositeModel implements ItemModel {
   private final List<ItemModel> models;

   public CompositeModel(List<ItemModel> arg0_ma7c37e054f19cf8f) {
      this.models = arg0_ma7c37e054f19cf8f;
   }

   @Override
   public void update(
      ItemStackRenderState arg0_m5076e036f5528fc0,
      ItemStack arg1_m5076e036f5528fc0,
      ItemModelResolver arg2_m5076e036f5528fc0,
      ItemDisplayContext arg3_m5076e036f5528fc0,
      @Nullable ClientLevel arg4_m5076e036f5528fc0,
      @Nullable LivingEntity arg5_m5076e036f5528fc0,
      int arg6_m5076e036f5528fc0
   ) {
      arg0_m5076e036f5528fc0.ensureCapacity(this.models.size());

      for (ItemModel local9_2_m5076e036f5528fc0 : this.models) {
         local9_2_m5076e036f5528fc0.update(
            arg0_m5076e036f5528fc0,
            arg1_m5076e036f5528fc0,
            arg2_m5076e036f5528fc0,
            arg3_m5076e036f5528fc0,
            arg4_m5076e036f5528fc0,
            arg5_m5076e036f5528fc0,
            arg6_m5076e036f5528fc0
         );
      }
   }

   @OnlyIn(Dist.CLIENT)
   public record Unbaked(List<ItemModel.Unbaked> models) implements ItemModel.Unbaked {
      public static final MapCodec<CompositeModel.Unbaked> MAP_CODEC = RecordCodecBuilder.mapCodec(
         var0 -> var0.group(ItemModels.CODEC.listOf().fieldOf("models").forGetter(CompositeModel.Unbaked::models)).apply(var0, CompositeModel.Unbaked::new)
      );

      @Override
      public ItemModel bake(ItemModel.BakingContext var1) {
         return new CompositeModel(this.models.stream().map(var1x -> var1x.bake(var1)).toList());
      }

      @Override
      public void resolveDependencies(ResolvableModel.Resolver var1) {
         for (ItemModel.Unbaked var3 : this.models) {
            var3.resolveDependencies(var1);
         }
      }

      @Override
      public MapCodec<CompositeModel.Unbaked> type() {
         return MAP_CODEC;
      }
   }
}
