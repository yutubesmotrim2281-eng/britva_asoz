package net.minecraft.world.entity.ai.attributes;

import com.google.common.collect.ImmutableMap;
import java.util.Map;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;

public class AttributeSupplier {
   private final Map<Holder<Attribute>, AttributeInstance> instances;

   public boolean hasAttribute(Holder<Attribute> var1) {
      return this.instances.containsKey(var1);
   }

   public static AttributeSupplier.Builder builder() {
      return new AttributeSupplier.Builder();
   }

   public double getBaseValue(Holder<Attribute> var1) {
      return this.getAttributeInstance(var1).getBaseValue();
   }

   private AttributeInstance getAttributeInstance(Holder<Attribute> var1) {
      AttributeInstance var2 = this.instances.get(var1);
      if (var2 == null) {
         throw new IllegalArgumentException("Can't find attribute " + var1.getRegisteredName());
      } else {
         return var2;
      }
   }

   @Nullable
   public AttributeInstance createInstance(Consumer<AttributeInstance> var1, Holder<Attribute> var2) {
      AttributeInstance var3 = this.instances.get(var2);
      if (var3 == null) {
         return null;
      }

      AttributeInstance var4 = new AttributeInstance(var2, var1);
      var4.replaceFrom(var3);
      return var4;
   }

   public double getModifierValue(Holder<Attribute> var1, ResourceLocation var2) {
      AttributeModifier var3 = this.getAttributeInstance(var1).getModifier(var2);
      if (var3 == null) {
         throw new IllegalArgumentException("Can't find modifier " + var2 + " on attribute " + var1.getRegisteredName());
      } else {
         return var3.amount();
      }
   }

   public double getValue(Holder<Attribute> var1) {
      return this.getAttributeInstance(var1).getValue();
   }

   AttributeSupplier(Map<Holder<Attribute>, AttributeInstance> var1) {
      this.instances = var1;
   }

   public boolean hasModifier(Holder<Attribute> var1, ResourceLocation var2) {
      AttributeInstance var3 = this.instances.get(var1);
      return var3 != null && var3.getModifier(var2) != null;
   }

   public static class Builder {
      private final ImmutableMap.Builder<Holder<Attribute>, AttributeInstance> builder = ImmutableMap.builder();
      private boolean instanceFrozen;

      public AttributeSupplier build() {
         this.instanceFrozen = true;
         return new AttributeSupplier(this.builder.buildKeepingLast());
      }

      public AttributeSupplier.Builder add(Holder<Attribute> arg0_ma6e0a04bf9e788ee, double arg1_ma6e0a04bf9e788ee) {
         AttributeInstance local4_1_ma6e0a04bf9e788ee = this.create(arg0_ma6e0a04bf9e788ee);
         local4_1_ma6e0a04bf9e788ee.setBaseValue(arg1_ma6e0a04bf9e788ee);
         return this;
      }

      public AttributeSupplier.Builder add(Holder<Attribute> arg0_mf42dc3f4376b323c) {
         this.create(arg0_mf42dc3f4376b323c);
         return this;
      }

      private AttributeInstance create(Holder<Attribute> arg0_m260b9a37ceae2dc1) {
         AttributeInstance local2_1_m260b9a37ceae2dc1 = new AttributeInstance(arg0_m260b9a37ceae2dc1, arg1_med27565bd39ff1ff -> {
            if (this.instanceFrozen) {
               throw new UnsupportedOperationException("Tried to change value for default attribute instance: " + arg0_m260b9a37ceae2dc1.getRegisteredName());
            }
         });
         this.builder.put(arg0_m260b9a37ceae2dc1, local2_1_m260b9a37ceae2dc1);
         return local2_1_m260b9a37ceae2dc1;
      }
   }
}
