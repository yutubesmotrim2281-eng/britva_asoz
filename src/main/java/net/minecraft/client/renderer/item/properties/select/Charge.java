package net.minecraft.client.renderer.item.properties.select;

import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ChargedProjectiles;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public record Charge() implements SelectItemModelProperty<CrossbowItem.ChargeType> {
   public static final SelectItemModelProperty.Type<Charge, CrossbowItem.ChargeType> TYPE = SelectItemModelProperty.Type.create(
      MapCodec.unit(new Charge()), CrossbowItem.ChargeType.CODEC
   );

   @Override
   public SelectItemModelProperty.Type<Charge, CrossbowItem.ChargeType> type() {
      return TYPE;
   }

   public CrossbowItem.ChargeType get(
      ItemStack arg0_m026c8d9eb90ca545,
      @Nullable ClientLevel arg1_m026c8d9eb90ca545,
      @Nullable LivingEntity arg2_m026c8d9eb90ca545,
      int arg3_m026c8d9eb90ca545,
      ItemDisplayContext arg4_m026c8d9eb90ca545
   ) {
      ChargedProjectiles local6_1_m026c8d9eb90ca545 = arg0_m026c8d9eb90ca545.get(DataComponents.CHARGED_PROJECTILES);
      if (local6_1_m026c8d9eb90ca545 != null && !local6_1_m026c8d9eb90ca545.isEmpty()) {
         return local6_1_m026c8d9eb90ca545.contains(Items.FIREWORK_ROCKET) ? CrossbowItem.ChargeType.ROCKET : CrossbowItem.ChargeType.ARROW;
      } else {
         return CrossbowItem.ChargeType.NONE;
      }
   }
}
