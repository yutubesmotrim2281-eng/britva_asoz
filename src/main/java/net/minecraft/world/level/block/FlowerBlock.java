package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.component.SuspiciousStewEffects;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class FlowerBlock extends BushBlock implements SuspiciousEffectHolder {
   protected static final MapCodec<SuspiciousStewEffects> EFFECTS_FIELD = SuspiciousStewEffects.CODEC.fieldOf("suspicious_stew_effects");
   public static final MapCodec<FlowerBlock> CODEC = RecordCodecBuilder.mapCodec(
      arg0_me31491e96a727e4d -> arg0_me31491e96a727e4d.group(EFFECTS_FIELD.forGetter(FlowerBlock::getSuspiciousEffects), propertiesCodec())
         .apply(arg0_me31491e96a727e4d, FlowerBlock::new)
   );
   protected static final float AABB_OFFSET = 3.0F;
   protected static final VoxelShape SHAPE = Block.box(5.0, 0.0, 5.0, 11.0, 10.0, 11.0);
   private final SuspiciousStewEffects suspiciousStewEffects;

   public FlowerBlock(Holder<MobEffect> arg0_ma4fa98c9be7012c1, float arg1_ma4fa98c9be7012c1, BlockBehaviour.Properties arg2_ma4fa98c9be7012c1) {
      this(makeEffectList(arg0_ma4fa98c9be7012c1, arg1_ma4fa98c9be7012c1), arg2_ma4fa98c9be7012c1);
   }

   @Override
   public MapCodec<? extends FlowerBlock> codec() {
      return CODEC;
   }

   @Override
   public SuspiciousStewEffects getSuspiciousEffects() {
      return this.suspiciousStewEffects;
   }

   @Nullable
   public MobEffectInstance getBeeInteractionEffect() {
      return null;
   }

   @Override
   protected VoxelShape getShape(
      BlockState arg0_me44b65ae71fe81cb, BlockGetter arg1_me44b65ae71fe81cb, BlockPos arg2_me44b65ae71fe81cb, CollisionContext arg3_me44b65ae71fe81cb
   ) {
      Vec3 local5_1_me44b65ae71fe81cb = arg0_me44b65ae71fe81cb.getOffset(arg2_me44b65ae71fe81cb);
      return SHAPE.move(local5_1_me44b65ae71fe81cb.x, local5_1_me44b65ae71fe81cb.y, local5_1_me44b65ae71fe81cb.z);
   }

   protected static SuspiciousStewEffects makeEffectList(Holder<MobEffect> arg0_me2d3bda80fdf0a6d, float arg1_me2d3bda80fdf0a6d) {
      return new SuspiciousStewEffects(List.of(new SuspiciousStewEffects.Entry(arg0_me2d3bda80fdf0a6d, Mth.floor(arg1_me2d3bda80fdf0a6d * 20.0F))));
   }

   public FlowerBlock(SuspiciousStewEffects arg0_m3560bd1dcaadc788, BlockBehaviour.Properties arg1_m3560bd1dcaadc788) {
      super(arg1_m3560bd1dcaadc788);
      this.suspiciousStewEffects = arg0_m3560bd1dcaadc788;
   }
}
