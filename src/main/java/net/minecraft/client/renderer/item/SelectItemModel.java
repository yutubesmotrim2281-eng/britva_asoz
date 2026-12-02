package net.minecraft.client.renderer.item;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.select.SelectItemModelProperties;
import net.minecraft.client.renderer.item.properties.select.SelectItemModelProperty;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class SelectItemModel<T> implements ItemModel {
   private final SelectItemModelProperty<T> property;
   private final Object2ObjectMap<T, ItemModel> models;

   public SelectItemModel(SelectItemModelProperty<T> arg0_m207eec757809f17b, Object2ObjectMap<T, ItemModel> arg1_m207eec757809f17b) {
      this.property = arg0_m207eec757809f17b;
      this.models = arg1_m207eec757809f17b;
   }

   @Override
   public void update(
      ItemStackRenderState arg0_m405c4b3b3a4ce033,
      ItemStack arg1_m405c4b3b3a4ce033,
      ItemModelResolver arg2_m405c4b3b3a4ce033,
      ItemDisplayContext arg3_m405c4b3b3a4ce033,
      @Nullable ClientLevel arg4_m405c4b3b3a4ce033,
      @Nullable LivingEntity arg5_m405c4b3b3a4ce033,
      int arg6_m405c4b3b3a4ce033
   ) {
      T local8_1_m405c4b3b3a4ce033 = this.property
         .get(arg1_m405c4b3b3a4ce033, arg4_m405c4b3b3a4ce033, arg5_m405c4b3b3a4ce033, arg6_m405c4b3b3a4ce033, arg3_m405c4b3b3a4ce033);
      ItemModel local9_2_m405c4b3b3a4ce033 = this.models.get(local8_1_m405c4b3b3a4ce033);
      if (local9_2_m405c4b3b3a4ce033 != null) {
         local9_2_m405c4b3b3a4ce033.update(
            arg0_m405c4b3b3a4ce033,
            arg1_m405c4b3b3a4ce033,
            arg2_m405c4b3b3a4ce033,
            arg3_m405c4b3b3a4ce033,
            arg4_m405c4b3b3a4ce033,
            arg5_m405c4b3b3a4ce033,
            arg6_m405c4b3b3a4ce033
         );
      }
   }

   @OnlyIn(Dist.CLIENT)
   public record SwitchCase<T>(List<T> values, ItemModel.Unbaked model) {
      public static <T> Codec<SelectItemModel.SwitchCase<T>> codec(Codec<T> var0) {
         return RecordCodecBuilder.create(
            var1 -> var1.group(
                  ExtraCodecs.nonEmptyList(ExtraCodecs.compactListCodec(var0)).fieldOf("when").forGetter(SelectItemModel.SwitchCase::values),
                  ItemModels.CODEC.fieldOf("model").forGetter(SelectItemModel.SwitchCase::model)
               )
               .apply(var1, SelectItemModel.SwitchCase::new)
         );
      }
   }

   @OnlyIn(Dist.CLIENT)
   public record Unbaked(SelectItemModel.UnbakedSwitch<?, ?> unbakedSwitch, Optional<ItemModel.Unbaked> fallback) implements ItemModel.Unbaked {
      public static final MapCodec<SelectItemModel.Unbaked> MAP_CODEC = RecordCodecBuilder.mapCodec(
         var0 -> var0.group(
               SelectItemModel.UnbakedSwitch.MAP_CODEC.forGetter(SelectItemModel.Unbaked::unbakedSwitch),
               ItemModels.CODEC.optionalFieldOf("fallback").forGetter(SelectItemModel.Unbaked::fallback)
            )
            .apply(var0, SelectItemModel.Unbaked::new)
      );

      @Override
      public MapCodec<SelectItemModel.Unbaked> type() {
         return MAP_CODEC;
      }

      @Override
      public void resolveDependencies(ResolvableModel.Resolver var1) {
         this.unbakedSwitch.resolveDependencies(var1);
         this.fallback.ifPresent(var1x -> var1x.resolveDependencies(var1));
      }

      @Override
      public ItemModel bake(ItemModel.BakingContext var1) {
         ItemModel var2 = this.fallback.<ItemModel>map(var1x -> var1x.bake(var1)).orElse(var1.missingItemModel());
         return this.unbakedSwitch.bake(var1, var2);
      }
   }

   @OnlyIn(Dist.CLIENT)
   public record UnbakedSwitch<P extends SelectItemModelProperty<T>, T>(P property, List<SelectItemModel.SwitchCase<T>> cases) {
      public static final MapCodec<SelectItemModel.UnbakedSwitch<?, ?>> MAP_CODEC = SelectItemModelProperties.CODEC
         .dispatchMap("property", var0 -> var0.property().type(), SelectItemModelProperty.Type::switchCodec);

      public void resolveDependencies(ResolvableModel.Resolver var1) {
         for (net.minecraft.client.renderer.item.SelectItemModel.SwitchCase<T> var3 : this.cases) {
            var3.model.resolveDependencies(var1);
         }
      }

      public ItemModel bake(ItemModel.BakingContext var1, ItemModel var2) {
         Object2ObjectOpenHashMap var3 = new Object2ObjectOpenHashMap();

         for (net.minecraft.client.renderer.item.SelectItemModel.SwitchCase<T> var5 : this.cases) {
            ItemModel.Unbaked var6 = var5.model;
            ItemModel var7 = var6.bake(var1);

            for (Object var9 : var5.values) {
               var3.put(var9, var7);
            }
         }

         var3.defaultReturnValue(var2);
         return new SelectItemModel(this.property, var3);
      }
   }
}
