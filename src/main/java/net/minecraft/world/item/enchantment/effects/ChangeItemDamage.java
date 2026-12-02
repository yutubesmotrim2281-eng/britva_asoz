package net.minecraft.world.item.enchantment.effects;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.phys.Vec3;

public record ChangeItemDamage(LevelBasedValue amount) implements EnchantmentEntityEffect {
   public static final MapCodec<ChangeItemDamage> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m6468c0180356be97 -> arg0_m6468c0180356be97.group(
            LevelBasedValue.CODEC.fieldOf("amount").forGetter(arg0_m709e16f627642f0d -> arg0_m709e16f627642f0d.amount)
         )
         .apply(arg0_m6468c0180356be97, ChangeItemDamage::new)
   );

   @Override
   public MapCodec<ChangeItemDamage> codec() {
      return CODEC;
   }

   @Override
   public void apply(
      ServerLevel arg0_md1faf72406d5ce51,
      int arg1_md1faf72406d5ce51,
      EnchantedItemInUse arg2_md1faf72406d5ce51,
      Entity arg3_md1faf72406d5ce51,
      Vec3 arg4_md1faf72406d5ce51
   ) {
      ItemStack local6_1_md1faf72406d5ce51 = arg2_md1faf72406d5ce51.itemStack();
      if (local6_1_md1faf72406d5ce51.has(DataComponents.MAX_DAMAGE) && local6_1_md1faf72406d5ce51.has(DataComponents.DAMAGE)) {
         ServerPlayer local7_5_md1faf72406d5ce51 = arg2_md1faf72406d5ce51.owner() instanceof ServerPlayer local8_2_md1faf72406d5ce51
            ? local8_2_md1faf72406d5ce51
            : null;
         int local8_6_md1faf72406d5ce51 = (int)this.amount.calculate(arg1_md1faf72406d5ce51);
         local6_1_md1faf72406d5ce51.hurtAndBreak(
            local8_6_md1faf72406d5ce51, arg0_md1faf72406d5ce51, local7_5_md1faf72406d5ce51, arg2_md1faf72406d5ce51.onBreak()
         );
      }
   }
}
