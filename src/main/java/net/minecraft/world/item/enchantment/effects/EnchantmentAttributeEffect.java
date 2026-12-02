package net.minecraft.world.item.enchantment.effects;

import com.google.common.collect.HashMultimap;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.phys.Vec3;

public record EnchantmentAttributeEffect(ResourceLocation id, Holder<Attribute> attribute, LevelBasedValue amount, AttributeModifier.Operation operation)
   implements EnchantmentLocationBasedEffect {
   public static final MapCodec<EnchantmentAttributeEffect> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m4404d22f139040bb -> arg0_m4404d22f139040bb.group(
            ResourceLocation.CODEC.fieldOf("id").forGetter(EnchantmentAttributeEffect::id),
            Attribute.CODEC.fieldOf("attribute").forGetter(EnchantmentAttributeEffect::attribute),
            LevelBasedValue.CODEC.fieldOf("amount").forGetter(EnchantmentAttributeEffect::amount),
            AttributeModifier.Operation.CODEC.fieldOf("operation").forGetter(EnchantmentAttributeEffect::operation)
         )
         .apply(arg0_m4404d22f139040bb, EnchantmentAttributeEffect::new)
   );

   public AttributeModifier getModifier(int arg0_mcc9e29f4e239a2da, StringRepresentable arg1_mcc9e29f4e239a2da) {
      return new AttributeModifier(this.idForSlot(arg1_mcc9e29f4e239a2da), this.amount().calculate(arg0_mcc9e29f4e239a2da), this.operation());
   }

   private ResourceLocation idForSlot(StringRepresentable arg0_m9b1ea0f44b978edb) {
      return this.id.withSuffix("/" + arg0_m9b1ea0f44b978edb.getSerializedName());
   }

   @Override
   public void onDeactivated(EnchantedItemInUse arg0_m509b994673e0d3b5, Entity arg1_m509b994673e0d3b5, Vec3 arg2_m509b994673e0d3b5, int arg3_m509b994673e0d3b5) {
      if (arg1_m509b994673e0d3b5 instanceof LivingEntity local5_1_m509b994673e0d3b5) {
         local5_1_m509b994673e0d3b5.getAttributes().removeAttributeModifiers(this.makeAttributeMap(arg3_m509b994673e0d3b5, arg0_m509b994673e0d3b5.inSlot()));
      }
   }

   @Override
   public void onChangedBlock(
      ServerLevel arg0_ma1b61ace343cdaee,
      int arg1_ma1b61ace343cdaee,
      EnchantedItemInUse arg2_ma1b61ace343cdaee,
      Entity arg3_ma1b61ace343cdaee,
      Vec3 arg4_ma1b61ace343cdaee,
      boolean arg5_ma1b61ace343cdaee
   ) {
      if (arg5_ma1b61ace343cdaee && arg3_ma1b61ace343cdaee instanceof LivingEntity local7_1_ma1b61ace343cdaee) {
         local7_1_ma1b61ace343cdaee.getAttributes()
            .addTransientAttributeModifiers(this.makeAttributeMap(arg1_ma1b61ace343cdaee, arg2_ma1b61ace343cdaee.inSlot()));
      }
   }

   @Override
   public MapCodec<EnchantmentAttributeEffect> codec() {
      return CODEC;
   }

   private HashMultimap<Holder<Attribute>, AttributeModifier> makeAttributeMap(int arg0_m7d6eaa497ca0ecc6, EquipmentSlot arg1_m7d6eaa497ca0ecc6) {
      HashMultimap<Holder<Attribute>, AttributeModifier> local3_1_m7d6eaa497ca0ecc6 = HashMultimap.create();
      local3_1_m7d6eaa497ca0ecc6.put(this.attribute, this.getModifier(arg0_m7d6eaa497ca0ecc6, arg1_m7d6eaa497ca0ecc6));
      return local3_1_m7d6eaa497ca0ecc6;
   }
}
