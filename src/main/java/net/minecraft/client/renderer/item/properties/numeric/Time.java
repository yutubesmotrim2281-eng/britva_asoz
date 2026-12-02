package net.minecraft.client.renderer.item.properties.numeric;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class Time extends NeedleDirectionHelper implements RangeSelectItemModelProperty {
   public static final MapCodec<Time> MAP_CODEC = RecordCodecBuilder.mapCodec(
      arg0_m7c06f34a75a27c3a -> arg0_m7c06f34a75a27c3a.group(
            Codec.BOOL.optionalFieldOf("wobble", true).forGetter(NeedleDirectionHelper::wobble),
            Time.TimeSource.CODEC.fieldOf("source").forGetter(arg0_m29392aaaad6ddb1d -> arg0_m29392aaaad6ddb1d.source)
         )
         .apply(arg0_m7c06f34a75a27c3a, Time::new)
   );
   private final Time.TimeSource source;
   private final RandomSource randomSource = RandomSource.create();
   private final NeedleDirectionHelper.Wobbler wobbler;

   @Override
   public MapCodec<Time> type() {
      return MAP_CODEC;
   }

   @Override
   protected float calculate(ItemStack arg0_maf6b12523bd3372f, ClientLevel arg1_maf6b12523bd3372f, int arg2_maf6b12523bd3372f, Entity arg3_maf6b12523bd3372f) {
      float local5_1_maf6b12523bd3372f = this.source.get(arg1_maf6b12523bd3372f, arg0_maf6b12523bd3372f, arg3_maf6b12523bd3372f, this.randomSource);
      long local6_2_maf6b12523bd3372f = arg1_maf6b12523bd3372f.getGameTime();
      if (this.wobbler.shouldUpdate(local6_2_maf6b12523bd3372f)) {
         this.wobbler.update(local6_2_maf6b12523bd3372f, local5_1_maf6b12523bd3372f);
      }

      return this.wobbler.rotation();
   }

   public Time(boolean arg0_mb0a3fd3b96cadeb0, Time.TimeSource arg1_mb0a3fd3b96cadeb0) {
      super(arg0_mb0a3fd3b96cadeb0);
      this.source = arg1_mb0a3fd3b96cadeb0;
      this.wobbler = this.newWobbler(0.9F);
   }

   @OnlyIn(Dist.CLIENT)
   public enum TimeSource implements StringRepresentable {
      RANDOM("random") {
         @Override
         public float get(ClientLevel var1, ItemStack var2, Entity var3, RandomSource var4) {
            return var4.nextFloat();
         }
      },
      DAYTIME("daytime") {
         @Override
         public float get(ClientLevel var1, ItemStack var2, Entity var3, RandomSource var4) {
            return var1.getTimeOfDay(1.0F);
         }
      },
      MOON_PHASE("moon_phase") {
         @Override
         public float get(ClientLevel var1, ItemStack var2, Entity var3, RandomSource var4) {
            return var1.getMoonPhase() / 8.0F;
         }
      };

      public static final Codec<Time.TimeSource> CODEC = StringRepresentable.fromEnum(Time.TimeSource::values);
      private final String name;

      TimeSource(String var3) {
         this.name = var3;
      }

      @Override
      public String getSerializedName() {
         return this.name;
      }

      abstract float get(ClientLevel var1, ItemStack var2, Entity var3, RandomSource var4);
   }
}
