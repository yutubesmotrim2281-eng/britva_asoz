package net.minecraft.world.entity.ai.attributes;

import com.google.common.collect.Multimap;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import java.util.Collection;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;

public class AttributeMap {
   private static final Logger LOGGER = LogUtils.getLogger();
   private final Map<Holder<Attribute>, AttributeInstance> attributes = new Object2ObjectOpenHashMap<>();
   private final Set<AttributeInstance> attributesToSync = new ObjectOpenHashSet<>();
   private final Set<AttributeInstance> attributesToUpdate = new ObjectOpenHashSet<>();
   private final AttributeSupplier supplier;

   public double getModifierValue(Holder<Attribute> arg0_m31143144b6e3ee32, ResourceLocation arg1_m31143144b6e3ee32) {
      AttributeInstance local3_1_m31143144b6e3ee32 = this.attributes.get(arg0_m31143144b6e3ee32);
      return local3_1_m31143144b6e3ee32 != null
         ? local3_1_m31143144b6e3ee32.getModifier(arg1_m31143144b6e3ee32).amount()
         : this.supplier.getModifierValue(arg0_m31143144b6e3ee32, arg1_m31143144b6e3ee32);
   }

   public void assignBaseValues(AttributeMap arg0_m82a99fa69bf07fd0) {
      arg0_m82a99fa69bf07fd0.attributes.values().forEach(arg0_me70a240c1875bf66 -> {
         AttributeInstance local2_1_me70a240c1875bf66 = this.getInstance(arg0_me70a240c1875bf66.getAttribute());
         if (local2_1_me70a240c1875bf66 != null) {
            local2_1_me70a240c1875bf66.setBaseValue(arg0_me70a240c1875bf66.getBaseValue());
         }
      });
   }

   public void removeAttributeModifiers(Multimap<Holder<Attribute>, AttributeModifier> arg0_m81536bedb82359fe) {
      arg0_m81536bedb82359fe.asMap().forEach((arg0_m1b0636cd555f73f2, arg1_m1b0636cd555f73f2) -> {
         AttributeInstance local3_1_m1b0636cd555f73f2 = this.attributes.get(arg0_m1b0636cd555f73f2);
         if (local3_1_m1b0636cd555f73f2 != null) {
            arg1_m1b0636cd555f73f2.forEach(arg1_m43f717aa2bc97071 -> local3_1_m1b0636cd555f73f2.removeModifier(arg1_m43f717aa2bc97071.id()));
         }
      });
   }

   public void assignAllValues(AttributeMap arg0_m681e9c50c54e5696) {
      arg0_m681e9c50c54e5696.attributes.values().forEach(arg0_m06543719f7767188 -> {
         AttributeInstance local2_1_m06543719f7767188 = this.getInstance(arg0_m06543719f7767188.getAttribute());
         if (local2_1_m06543719f7767188 != null) {
            local2_1_m06543719f7767188.replaceFrom(arg0_m06543719f7767188);
         }
      });
   }

   public Set<AttributeInstance> getAttributesToUpdate() {
      return this.attributesToUpdate;
   }

   public double getBaseValue(Holder<Attribute> arg0_ma35ec20d7543cf9f) {
      AttributeInstance local2_1_ma35ec20d7543cf9f = this.attributes.get(arg0_ma35ec20d7543cf9f);
      return local2_1_ma35ec20d7543cf9f != null ? local2_1_ma35ec20d7543cf9f.getBaseValue() : this.supplier.getBaseValue(arg0_ma35ec20d7543cf9f);
   }

   public void addTransientAttributeModifiers(Multimap<Holder<Attribute>, AttributeModifier> arg0_m6aa213488635a501) {
      arg0_m6aa213488635a501.forEach((arg0_md98543be7e98c574, arg1_md98543be7e98c574) -> {
         AttributeInstance local3_1_md98543be7e98c574 = this.getInstance((Holder<Attribute>)arg0_md98543be7e98c574);
         if (local3_1_md98543be7e98c574 != null) {
            local3_1_md98543be7e98c574.removeModifier(arg1_md98543be7e98c574.id());
            local3_1_md98543be7e98c574.addTransientModifier(arg1_md98543be7e98c574);
         }
      });
   }

   public boolean hasAttribute(Holder<Attribute> arg0_mfc28b80d4974f21d) {
      return this.attributes.get(arg0_mfc28b80d4974f21d) != null || this.supplier.hasAttribute(arg0_mfc28b80d4974f21d);
   }

   public void load(ListTag arg0_m848526232dddf1b6) {
      for (int local2_1_m848526232dddf1b6 = 0; local2_1_m848526232dddf1b6 < arg0_m848526232dddf1b6.size(); local2_1_m848526232dddf1b6++) {
         CompoundTag local3_2_m848526232dddf1b6 = arg0_m848526232dddf1b6.getCompound(local2_1_m848526232dddf1b6);
         String local4_3_m848526232dddf1b6 = local3_2_m848526232dddf1b6.getString("id");
         ResourceLocation local5_4_m848526232dddf1b6 = ResourceLocation.tryParse(local4_3_m848526232dddf1b6);
         if (local5_4_m848526232dddf1b6 != null) {
            Util.ifElse(BuiltInRegistries.ATTRIBUTE.get(local5_4_m848526232dddf1b6), arg1_mdf58e1cf6a9ef52c -> {
               AttributeInstance local3_1_mdf58e1cf6a9ef52c = this.getInstance(arg1_mdf58e1cf6a9ef52c);
               if (local3_1_mdf58e1cf6a9ef52c != null) {
                  local3_1_mdf58e1cf6a9ef52c.load(local3_2_m848526232dddf1b6);
               }
            }, () -> LOGGER.warn("Ignoring unknown attribute '{}'", local5_4_m848526232dddf1b6));
         } else {
            LOGGER.warn("Ignoring malformed attribute '{}'", local4_3_m848526232dddf1b6);
         }
      }
   }

   public Set<AttributeInstance> getAttributesToSync() {
      return this.attributesToSync;
   }

   public ListTag save() {
      ListTag local1_1_mf1bee90b7efdcb66 = new ListTag();

      for (AttributeInstance local3_3_mf1bee90b7efdcb66 : this.attributes.values()) {
         local1_1_mf1bee90b7efdcb66.add(local3_3_mf1bee90b7efdcb66.save());
      }

      return local1_1_mf1bee90b7efdcb66;
   }

   public void assignPermanentModifiers(AttributeMap arg0_mc163672318c3f516) {
      arg0_mc163672318c3f516.attributes.values().forEach(arg0_m973240110a368e70 -> {
         AttributeInstance local2_1_m973240110a368e70 = this.getInstance(arg0_m973240110a368e70.getAttribute());
         if (local2_1_m973240110a368e70 != null) {
            local2_1_m973240110a368e70.addPermanentModifiers(arg0_m973240110a368e70.getPermanentModifiers());
         }
      });
   }

   public double getValue(Holder<Attribute> arg0_m88a222b995e3d9b2) {
      AttributeInstance local2_1_m88a222b995e3d9b2 = this.attributes.get(arg0_m88a222b995e3d9b2);
      return local2_1_m88a222b995e3d9b2 != null ? local2_1_m88a222b995e3d9b2.getValue() : this.supplier.getValue(arg0_m88a222b995e3d9b2);
   }

   @Nullable
   public AttributeInstance getInstance(Holder<Attribute> arg0_m02a421b27b409a6f) {
      return this.attributes
         .computeIfAbsent(
            arg0_m02a421b27b409a6f,
            arg0_m753e2e5d75baa251 -> this.supplier.createInstance(this::onAttributeModified, (Holder<Attribute>)arg0_m753e2e5d75baa251)
         );
   }

   public boolean hasModifier(Holder<Attribute> arg0_m8e18d672dc334ba9, ResourceLocation arg1_m8e18d672dc334ba9) {
      AttributeInstance local3_1_m8e18d672dc334ba9 = this.attributes.get(arg0_m8e18d672dc334ba9);
      return local3_1_m8e18d672dc334ba9 != null
         ? local3_1_m8e18d672dc334ba9.getModifier(arg1_m8e18d672dc334ba9) != null
         : this.supplier.hasModifier(arg0_m8e18d672dc334ba9, arg1_m8e18d672dc334ba9);
   }

   public AttributeMap(AttributeSupplier arg0_m8aaa134844e637f8) {
      this.supplier = arg0_m8aaa134844e637f8;
   }

   public Collection<AttributeInstance> getSyncableAttributes() {
      return this.attributes
         .values()
         .stream()
         .filter(arg0_mdd13e153b6413c4c -> arg0_mdd13e153b6413c4c.getAttribute().value().isClientSyncable())
         .collect(Collectors.toList());
   }

   public boolean resetBaseValue(Holder<Attribute> arg0_m539a6b464ad85e8e) {
      if (!this.supplier.hasAttribute(arg0_m539a6b464ad85e8e)) {
         return false;
      }

      AttributeInstance local2_2_m539a6b464ad85e8e = this.attributes.get(arg0_m539a6b464ad85e8e);
      if (local2_2_m539a6b464ad85e8e != null) {
         local2_2_m539a6b464ad85e8e.setBaseValue(this.supplier.getBaseValue(arg0_m539a6b464ad85e8e));
      }

      return true;
   }

   private void onAttributeModified(AttributeInstance arg0_m41a042b7cb101f69) {
      this.attributesToUpdate.add(arg0_m41a042b7cb101f69);
      if (arg0_m41a042b7cb101f69.getAttribute().value().isClientSyncable()) {
         this.attributesToSync.add(arg0_m41a042b7cb101f69);
      }
   }
}
