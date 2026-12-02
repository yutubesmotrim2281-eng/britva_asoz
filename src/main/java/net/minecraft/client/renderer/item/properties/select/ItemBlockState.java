package net.minecraft.client.renderer.item.properties.select;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import javax.annotation.Nullable;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public record ItemBlockState(String property) implements SelectItemModelProperty<String> {
   public static final SelectItemModelProperty.Type<ItemBlockState, String> TYPE = SelectItemModelProperty.Type.create(
      RecordCodecBuilder.mapCodec(
         arg0_m0cdcb2b590adeda4 -> arg0_m0cdcb2b590adeda4.group(Codec.STRING.fieldOf("block_state_property").forGetter(ItemBlockState::property))
            .apply(arg0_m0cdcb2b590adeda4, ItemBlockState::new)
      ),
      Codec.STRING
   );

   @Override
   public SelectItemModelProperty.Type<ItemBlockState, String> type() {
      return TYPE;
   }

   @Nullable
   public String get(
      ItemStack arg0_m788259ac0090e436,
      @Nullable ClientLevel arg1_m788259ac0090e436,
      @Nullable LivingEntity arg2_m788259ac0090e436,
      int arg3_m788259ac0090e436,
      ItemDisplayContext arg4_m788259ac0090e436
   ) {
      BlockItemStateProperties local6_1_m788259ac0090e436 = arg0_m788259ac0090e436.get(DataComponents.BLOCK_STATE);
      return local6_1_m788259ac0090e436 == null ? null : local6_1_m788259ac0090e436.properties().get(this.property);
   }
}
