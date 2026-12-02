package net.minecraft.client.renderer.item;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import javax.annotation.Nullable;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperties;
import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperty;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ConditionalItemModel implements ItemModel {
   private final ConditionalItemModelProperty property;
   private final ItemModel onTrue;
   private final ItemModel onFalse;

   @Override
   public void update(
      ItemStackRenderState arg0_mbd3e604aa3ea70b9,
      ItemStack arg1_mbd3e604aa3ea70b9,
      ItemModelResolver arg2_mbd3e604aa3ea70b9,
      ItemDisplayContext arg3_mbd3e604aa3ea70b9,
      @Nullable ClientLevel arg4_mbd3e604aa3ea70b9,
      @Nullable LivingEntity arg5_mbd3e604aa3ea70b9,
      int arg6_mbd3e604aa3ea70b9
   ) {
      (this.property.get(arg1_mbd3e604aa3ea70b9, arg4_mbd3e604aa3ea70b9, arg5_mbd3e604aa3ea70b9, arg6_mbd3e604aa3ea70b9, arg3_mbd3e604aa3ea70b9)
            ? this.onTrue
            : this.onFalse)
         .update(
            arg0_mbd3e604aa3ea70b9,
            arg1_mbd3e604aa3ea70b9,
            arg2_mbd3e604aa3ea70b9,
            arg3_mbd3e604aa3ea70b9,
            arg4_mbd3e604aa3ea70b9,
            arg5_mbd3e604aa3ea70b9,
            arg6_mbd3e604aa3ea70b9
         );
   }

   public ConditionalItemModel(ConditionalItemModelProperty arg0_m5a393f55ba330f60, ItemModel arg1_m5a393f55ba330f60, ItemModel arg2_m5a393f55ba330f60) {
      this.property = arg0_m5a393f55ba330f60;
      this.onTrue = arg1_m5a393f55ba330f60;
      this.onFalse = arg2_m5a393f55ba330f60;
   }

   @OnlyIn(Dist.CLIENT)
   public record Unbaked(ConditionalItemModelProperty property, ItemModel.Unbaked onTrue, ItemModel.Unbaked onFalse) implements ItemModel.Unbaked {
      public static final MapCodec<ConditionalItemModel.Unbaked> MAP_CODEC = RecordCodecBuilder.mapCodec(
         var0 -> var0.group(
               ConditionalItemModelProperties.MAP_CODEC.forGetter(ConditionalItemModel.Unbaked::property),
               ItemModels.CODEC.fieldOf("on_true").forGetter(ConditionalItemModel.Unbaked::onTrue),
               ItemModels.CODEC.fieldOf("on_false").forGetter(ConditionalItemModel.Unbaked::onFalse)
            )
            .apply(var0, ConditionalItemModel.Unbaked::new)
      );

      @Override
      public void resolveDependencies(ResolvableModel.Resolver var1) {
         this.onTrue.resolveDependencies(var1);
         this.onFalse.resolveDependencies(var1);
      }

      @Override
      public MapCodec<ConditionalItemModel.Unbaked> type() {
         return MAP_CODEC;
      }

      @Override
      public ItemModel bake(ItemModel.BakingContext var1) {
         return new ConditionalItemModel(this.property, this.onTrue.bake(var1), this.onFalse.bake(var1));
      }
   }
}
