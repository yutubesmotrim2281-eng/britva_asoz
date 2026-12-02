package net.minecraft.client.renderer.item.properties.select;

import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public record MainHand() implements SelectItemModelProperty<HumanoidArm> {
   public static final SelectItemModelProperty.Type<MainHand, HumanoidArm> TYPE = SelectItemModelProperty.Type.create(
      MapCodec.unit(new MainHand()), HumanoidArm.CODEC
   );

   @Nullable
   public HumanoidArm get(
      ItemStack arg0_mc4b8b9016a17c0a0,
      @Nullable ClientLevel arg1_mc4b8b9016a17c0a0,
      @Nullable LivingEntity arg2_mc4b8b9016a17c0a0,
      int arg3_mc4b8b9016a17c0a0,
      ItemDisplayContext arg4_mc4b8b9016a17c0a0
   ) {
      return arg2_mc4b8b9016a17c0a0 == null ? null : arg2_mc4b8b9016a17c0a0.getMainArm();
   }

   @Override
   public SelectItemModelProperty.Type<MainHand, HumanoidArm> type() {
      return TYPE;
   }
}
