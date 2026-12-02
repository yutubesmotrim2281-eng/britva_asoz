package net.minecraft.world.level.storage.loot.functions;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BannerPattern;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

public class SetBannerPatternFunction extends LootItemConditionalFunction {
   public static final MapCodec<SetBannerPatternFunction> CODEC = RecordCodecBuilder.mapCodec(
      arg0_ma79751beaaf344c0 -> commonFields(arg0_ma79751beaaf344c0)
         .and(
            arg0_ma79751beaaf344c0.group(
               BannerPatternLayers.CODEC.fieldOf("patterns").forGetter(arg0_mbb59013d10f160b2 -> arg0_mbb59013d10f160b2.patterns),
               Codec.BOOL.fieldOf("append").forGetter(arg0_m9fc37cf12e1419c7 -> arg0_m9fc37cf12e1419c7.append)
            )
         )
         .apply(arg0_ma79751beaaf344c0, SetBannerPatternFunction::new)
   );
   private final BannerPatternLayers patterns;
   private final boolean append;

   @Override
   public LootItemFunctionType<SetBannerPatternFunction> getType() {
      return LootItemFunctions.SET_BANNER_PATTERN;
   }

   public static SetBannerPatternFunction.Builder setBannerPattern(boolean arg0_m2367f5bd555d01f5) {
      return new SetBannerPatternFunction.Builder(arg0_m2367f5bd555d01f5);
   }

   SetBannerPatternFunction(List<LootItemCondition> arg0_mcfa209f6b4e57bcc, BannerPatternLayers arg1_mcfa209f6b4e57bcc, boolean arg2_mcfa209f6b4e57bcc) {
      super(arg0_mcfa209f6b4e57bcc);
      this.patterns = arg1_mcfa209f6b4e57bcc;
      this.append = arg2_mcfa209f6b4e57bcc;
   }

   @Override
   protected ItemStack run(ItemStack arg0_mfc253b7bb80dc561, LootContext arg1_mfc253b7bb80dc561) {
      if (this.append) {
         arg0_mfc253b7bb80dc561.update(
            DataComponents.BANNER_PATTERNS,
            BannerPatternLayers.EMPTY,
            this.patterns,
            (arg0_m41a21c3818694d78, arg1_m41a21c3818694d78) -> new BannerPatternLayers.Builder()
               .addAll(arg0_m41a21c3818694d78)
               .addAll(arg1_m41a21c3818694d78)
               .build()
         );
      } else {
         arg0_mfc253b7bb80dc561.set(DataComponents.BANNER_PATTERNS, this.patterns);
      }

      return arg0_mfc253b7bb80dc561;
   }

   public static class Builder extends LootItemConditionalFunction.Builder<SetBannerPatternFunction.Builder> {
      private final BannerPatternLayers.Builder patterns = new BannerPatternLayers.Builder();
      private final boolean append;

      public SetBannerPatternFunction.Builder addPattern(Holder<BannerPattern> arg0_m8e85910cd09c23ab, DyeColor arg1_m8e85910cd09c23ab) {
         this.patterns.add(arg0_m8e85910cd09c23ab, arg1_m8e85910cd09c23ab);
         return this;
      }

      protected SetBannerPatternFunction.Builder getThis() {
         return this;
      }

      Builder(boolean arg0_mdbf53c8f1703550d) {
         this.append = arg0_mdbf53c8f1703550d;
      }

      @Override
      public LootItemFunction build() {
         return new SetBannerPatternFunction(this.getConditions(), this.patterns.build(), this.append);
      }
   }
}
