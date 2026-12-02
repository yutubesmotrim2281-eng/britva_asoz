package net.minecraft.client.renderer.item;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperties;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class RangeSelectItemModel implements ItemModel {
   private static final int LINEAR_SEARCH_THRESHOLD = 16;
   private final RangeSelectItemModelProperty property;
   private final float scale;
   private final float[] thresholds;
   private final ItemModel[] models;
   private final ItemModel fallback;

   @Override
   public void update(
      ItemStackRenderState arg0_md9164b1f22f4a699,
      ItemStack arg1_md9164b1f22f4a699,
      ItemModelResolver arg2_md9164b1f22f4a699,
      ItemDisplayContext arg3_md9164b1f22f4a699,
      @Nullable ClientLevel arg4_md9164b1f22f4a699,
      @Nullable LivingEntity arg5_md9164b1f22f4a699,
      int arg6_md9164b1f22f4a699
   ) {
      float local8_1_md9164b1f22f4a699 = this.property.get(arg1_md9164b1f22f4a699, arg4_md9164b1f22f4a699, arg5_md9164b1f22f4a699, arg6_md9164b1f22f4a699)
         * this.scale;
      ItemModel local9_2_md9164b1f22f4a699;
      if (Float.isNaN(local8_1_md9164b1f22f4a699)) {
         local9_2_md9164b1f22f4a699 = this.fallback;
      } else {
         int local10_4_md9164b1f22f4a699 = lastIndexLessOrEqual(this.thresholds, local8_1_md9164b1f22f4a699);
         local9_2_md9164b1f22f4a699 = local10_4_md9164b1f22f4a699 == -1 ? this.fallback : this.models[local10_4_md9164b1f22f4a699];
      }

      local9_2_md9164b1f22f4a699.update(
         arg0_md9164b1f22f4a699,
         arg1_md9164b1f22f4a699,
         arg2_md9164b1f22f4a699,
         arg3_md9164b1f22f4a699,
         arg4_md9164b1f22f4a699,
         arg5_md9164b1f22f4a699,
         arg6_md9164b1f22f4a699
      );
   }

   RangeSelectItemModel(
      RangeSelectItemModelProperty arg0_m2e4d0898e54664e9,
      float arg1_m2e4d0898e54664e9,
      float[] arg2_m2e4d0898e54664e9,
      ItemModel[] arg3_m2e4d0898e54664e9,
      ItemModel arg4_m2e4d0898e54664e9
   ) {
      this.property = arg0_m2e4d0898e54664e9;
      this.thresholds = arg2_m2e4d0898e54664e9;
      this.models = arg3_m2e4d0898e54664e9;
      this.fallback = arg4_m2e4d0898e54664e9;
      this.scale = arg1_m2e4d0898e54664e9;
   }

   private static int lastIndexLessOrEqual(float[] arg0_m7d66b2bbd1f906a4, float arg1_m7d66b2bbd1f906a4) {
      if (arg0_m7d66b2bbd1f906a4.length < 16) {
         for (int local2_1_m7d66b2bbd1f906a4 = 0; local2_1_m7d66b2bbd1f906a4 < arg0_m7d66b2bbd1f906a4.length; local2_1_m7d66b2bbd1f906a4++) {
            if (arg0_m7d66b2bbd1f906a4[local2_1_m7d66b2bbd1f906a4] > arg1_m7d66b2bbd1f906a4) {
               return local2_1_m7d66b2bbd1f906a4 - 1;
            }
         }

         return arg0_m7d66b2bbd1f906a4.length - 1;
      } else {
         int local2_5_m7d66b2bbd1f906a4 = Arrays.binarySearch(arg0_m7d66b2bbd1f906a4, arg1_m7d66b2bbd1f906a4);
         if (local2_5_m7d66b2bbd1f906a4 < 0) {
            int local3_6_m7d66b2bbd1f906a4 = ~local2_5_m7d66b2bbd1f906a4;
            return local3_6_m7d66b2bbd1f906a4 - 1;
         } else {
            return local2_5_m7d66b2bbd1f906a4;
         }
      }
   }

   @OnlyIn(Dist.CLIENT)
   public record Entry(float threshold, ItemModel.Unbaked model) {
      public static final Codec<RangeSelectItemModel.Entry> CODEC = RecordCodecBuilder.create(
         arg0_me12d5ef269c30ed4 -> arg0_me12d5ef269c30ed4.group(
               Codec.FLOAT.fieldOf("threshold").forGetter(RangeSelectItemModel.Entry::threshold),
               ItemModels.CODEC.fieldOf("model").forGetter(RangeSelectItemModel.Entry::model)
            )
            .apply(arg0_me12d5ef269c30ed4, RangeSelectItemModel.Entry::new)
      );
      public static final Comparator<RangeSelectItemModel.Entry> BY_THRESHOLD = Comparator.comparingDouble(RangeSelectItemModel.Entry::threshold);
   }

   @OnlyIn(Dist.CLIENT)
   public record Unbaked(RangeSelectItemModelProperty property, float scale, List<RangeSelectItemModel.Entry> entries, Optional<ItemModel.Unbaked> fallback)
      implements ItemModel.Unbaked {
      public static final MapCodec<RangeSelectItemModel.Unbaked> MAP_CODEC = RecordCodecBuilder.mapCodec(
         arg0_m28e56016cfb0b9a7 -> arg0_m28e56016cfb0b9a7.group(
               RangeSelectItemModelProperties.MAP_CODEC.forGetter(RangeSelectItemModel.Unbaked::property),
               Codec.FLOAT.optionalFieldOf("scale", 1.0F).forGetter(RangeSelectItemModel.Unbaked::scale),
               RangeSelectItemModel.Entry.CODEC.listOf().fieldOf("entries").forGetter(RangeSelectItemModel.Unbaked::entries),
               ItemModels.CODEC.optionalFieldOf("fallback").forGetter(RangeSelectItemModel.Unbaked::fallback)
            )
            .apply(arg0_m28e56016cfb0b9a7, RangeSelectItemModel.Unbaked::new)
      );

      @Override
      public ItemModel bake(ItemModel.BakingContext arg0_m4d8b48998fa7a1da) {
         float[] local2_1_m4d8b48998fa7a1da = new float[this.entries.size()];
         ItemModel[] local3_2_m4d8b48998fa7a1da = new ItemModel[this.entries.size()];
         List<RangeSelectItemModel.Entry> local4_3_m4d8b48998fa7a1da = new ArrayList<>(this.entries);
         local4_3_m4d8b48998fa7a1da.sort(RangeSelectItemModel.Entry.BY_THRESHOLD);

         for (int local5_4_m4d8b48998fa7a1da = 0; local5_4_m4d8b48998fa7a1da < local4_3_m4d8b48998fa7a1da.size(); local5_4_m4d8b48998fa7a1da++) {
            RangeSelectItemModel.Entry local6_5_m4d8b48998fa7a1da = local4_3_m4d8b48998fa7a1da.get(local5_4_m4d8b48998fa7a1da);
            local2_1_m4d8b48998fa7a1da[local5_4_m4d8b48998fa7a1da] = local6_5_m4d8b48998fa7a1da.threshold;
            local3_2_m4d8b48998fa7a1da[local5_4_m4d8b48998fa7a1da] = local6_5_m4d8b48998fa7a1da.model.bake(arg0_m4d8b48998fa7a1da);
         }

         ItemModel local5_8_m4d8b48998fa7a1da = this.fallback
            .<ItemModel>map(arg1_m6ba5acb7c8b7ae4c -> arg1_m6ba5acb7c8b7ae4c.bake(arg0_m4d8b48998fa7a1da))
            .orElse(arg0_m4d8b48998fa7a1da.missingItemModel());
         return new RangeSelectItemModel(this.property, this.scale, local2_1_m4d8b48998fa7a1da, local3_2_m4d8b48998fa7a1da, local5_8_m4d8b48998fa7a1da);
      }

      @Override
      public MapCodec<RangeSelectItemModel.Unbaked> type() {
         return MAP_CODEC;
      }

      @Override
      public void resolveDependencies(ResolvableModel.Resolver arg0_maabc0ddd13dbf6f8) {
         this.fallback.ifPresent(arg1_m0d2965911337a813 -> arg1_m0d2965911337a813.resolveDependencies(arg0_maabc0ddd13dbf6f8));
         this.entries.forEach(arg1_m93b6bca42d5bc299 -> arg1_m93b6bca42d5bc299.model.resolveDependencies(arg0_maabc0ddd13dbf6f8));
      }
   }
}
