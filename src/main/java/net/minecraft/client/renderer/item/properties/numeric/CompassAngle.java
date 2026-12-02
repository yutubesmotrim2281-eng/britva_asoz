package net.minecraft.client.renderer.item.properties.numeric;

import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class CompassAngle implements RangeSelectItemModelProperty {
   public static final MapCodec<CompassAngle> MAP_CODEC = CompassAngleState.MAP_CODEC
      .xmap(CompassAngle::new, arg0_m59936a7f0799ccf2 -> arg0_m59936a7f0799ccf2.state);
   private final CompassAngleState state;

   public CompassAngle(boolean arg0_mc1f97f2203b2244a, CompassAngleState.CompassTarget arg1_mc1f97f2203b2244a) {
      this(new CompassAngleState(arg0_mc1f97f2203b2244a, arg1_mc1f97f2203b2244a));
   }

   private CompassAngle(CompassAngleState arg0_m6cc534d048b55d6b) {
      this.state = arg0_m6cc534d048b55d6b;
   }

   @Override
   public MapCodec<CompassAngle> type() {
      return MAP_CODEC;
   }

   @Override
   public float get(
      ItemStack arg0_m238b77f83b4a100f, @Nullable ClientLevel arg1_m238b77f83b4a100f, @Nullable LivingEntity arg2_m238b77f83b4a100f, int arg3_m238b77f83b4a100f
   ) {
      return this.state.get(arg0_m238b77f83b4a100f, arg1_m238b77f83b4a100f, arg2_m238b77f83b4a100f, arg3_m238b77f83b4a100f);
   }
}
