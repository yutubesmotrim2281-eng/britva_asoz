package net.minecraft.world.entity.ai.attributes;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Maps;
import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.util.Collection;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

public class AttributeInstance {
   private static final String BASE_FIELD = "base";
   private static final String MODIFIERS_FIELD = "modifiers";
   public static final String ID_FIELD = "id";
   private final Holder<Attribute> attribute;
   private final Map<AttributeModifier.Operation, Map<ResourceLocation, AttributeModifier>> modifiersByOperation = Maps.newEnumMap(
      AttributeModifier.Operation.class
   );
   private final Map<ResourceLocation, AttributeModifier> modifierById = new Object2ObjectArrayMap<>();
   private final Map<ResourceLocation, AttributeModifier> permanentModifiers = new Object2ObjectArrayMap<>();
   private double baseValue;
   private boolean dirty = true;
   private double cachedValue;
   private final Consumer<AttributeInstance> onDirty;

   public void addOrReplacePermanentModifier(AttributeModifier arg0_m2690634b6a032399) {
      this.removeModifier(arg0_m2690634b6a032399.id());
      this.addModifier(arg0_m2690634b6a032399);
      this.permanentModifiers.put(arg0_m2690634b6a032399.id(), arg0_m2690634b6a032399);
   }

   public void removeModifier(AttributeModifier arg0_mdabb79b17cd0f600) {
      this.removeModifier(arg0_mdabb79b17cd0f600.id());
   }

   public AttributeInstance(Holder<Attribute> arg0_m444c364347a89da5, Consumer<AttributeInstance> arg1_m444c364347a89da5) {
      this.attribute = arg0_m444c364347a89da5;
      this.onDirty = arg1_m444c364347a89da5;
      this.baseValue = arg0_m444c364347a89da5.value().getDefaultValue();
   }

   public boolean removeModifier(ResourceLocation arg0_m866d0226f21f5d55) {
      AttributeModifier local2_1_m866d0226f21f5d55 = this.modifierById.remove(arg0_m866d0226f21f5d55);
      if (local2_1_m866d0226f21f5d55 == null) {
         return false;
      }

      this.getModifiers(local2_1_m866d0226f21f5d55.operation()).remove(arg0_m866d0226f21f5d55);
      this.permanentModifiers.remove(arg0_m866d0226f21f5d55);
      this.setDirty();
      return true;
   }

   public void addPermanentModifiers(Collection<AttributeModifier> arg0_m5fd5913068d11896) {
      for (AttributeModifier local3_2_m5fd5913068d11896 : arg0_m5fd5913068d11896) {
         this.addPermanentModifier(local3_2_m5fd5913068d11896);
      }
   }

   public void replaceFrom(AttributeInstance arg0_m3c0c2bb87d08d4d7) {
      this.baseValue = arg0_m3c0c2bb87d08d4d7.baseValue;
      this.modifierById.clear();
      this.modifierById.putAll(arg0_m3c0c2bb87d08d4d7.modifierById);
      this.permanentModifiers.clear();
      this.permanentModifiers.putAll(arg0_m3c0c2bb87d08d4d7.permanentModifiers);
      this.modifiersByOperation.clear();
      arg0_m3c0c2bb87d08d4d7.modifiersByOperation
         .forEach(
            (arg0_mb9b9a55892557166, arg1_mb9b9a55892557166) -> this.getModifiers(arg0_mb9b9a55892557166)
               .putAll((Map<? extends ResourceLocation, ? extends AttributeModifier>)arg1_mb9b9a55892557166)
         );
      this.setDirty();
   }

   public void load(CompoundTag arg0_mdcc8c47f4c6f553c) {
      this.baseValue = arg0_mdcc8c47f4c6f553c.getDouble("base");
      if (arg0_mdcc8c47f4c6f553c.contains("modifiers", 9)) {
         ListTag local2_1_mdcc8c47f4c6f553c = arg0_mdcc8c47f4c6f553c.getList("modifiers", 10);

         for (int local3_2_mdcc8c47f4c6f553c = 0; local3_2_mdcc8c47f4c6f553c < local2_1_mdcc8c47f4c6f553c.size(); local3_2_mdcc8c47f4c6f553c++) {
            AttributeModifier local4_3_mdcc8c47f4c6f553c = AttributeModifier.load(local2_1_mdcc8c47f4c6f553c.getCompound(local3_2_mdcc8c47f4c6f553c));
            if (local4_3_mdcc8c47f4c6f553c != null) {
               this.modifierById.put(local4_3_mdcc8c47f4c6f553c.id(), local4_3_mdcc8c47f4c6f553c);
               this.getModifiers(local4_3_mdcc8c47f4c6f553c.operation()).put(local4_3_mdcc8c47f4c6f553c.id(), local4_3_mdcc8c47f4c6f553c);
               this.permanentModifiers.put(local4_3_mdcc8c47f4c6f553c.id(), local4_3_mdcc8c47f4c6f553c);
            }
         }
      }

      this.setDirty();
   }

   private Collection<AttributeModifier> getModifiersOrEmpty(AttributeModifier.Operation arg0_m6aa4f3330a661ffb) {
      return this.modifiersByOperation.getOrDefault(arg0_m6aa4f3330a661ffb, Map.of()).values();
   }

   public void addTransientModifier(AttributeModifier arg0_m91b7aa62f8028efc) {
      this.addModifier(arg0_m91b7aa62f8028efc);
   }

   public boolean hasModifier(ResourceLocation arg0_m1c0d30dac1ca1891) {
      return this.modifierById.get(arg0_m1c0d30dac1ca1891) != null;
   }

   public void setBaseValue(double arg0_mce6004e5e39969cb) {
      if (arg0_mce6004e5e39969cb != this.baseValue) {
         this.baseValue = arg0_mce6004e5e39969cb;
         this.setDirty();
      }
   }

   public void addOrUpdateTransientModifier(AttributeModifier arg0_m52543ad41aa4a0c4) {
      AttributeModifier local2_1_m52543ad41aa4a0c4 = this.modifierById.put(arg0_m52543ad41aa4a0c4.id(), arg0_m52543ad41aa4a0c4);
      if (arg0_m52543ad41aa4a0c4 != local2_1_m52543ad41aa4a0c4) {
         this.getModifiers(arg0_m52543ad41aa4a0c4.operation()).put(arg0_m52543ad41aa4a0c4.id(), arg0_m52543ad41aa4a0c4);
         this.setDirty();
      }
   }

   public void addPermanentModifier(AttributeModifier arg0_ma1b62498c18f3259) {
      this.addModifier(arg0_ma1b62498c18f3259);
      this.permanentModifiers.put(arg0_ma1b62498c18f3259.id(), arg0_ma1b62498c18f3259);
   }

   public double getValue() {
      if (this.dirty) {
         this.cachedValue = this.calculateValue();
         this.dirty = false;
      }

      return this.cachedValue;
   }

   public void removeModifiers() {
      for (AttributeModifier local2_2_mee99e0a14b4b4d16 : this.getModifiers()) {
         this.removeModifier(local2_2_mee99e0a14b4b4d16);
      }
   }

   public CompoundTag save() {
      CompoundTag local1_1_m3d2ddcaf17467c7d = new CompoundTag();
      ResourceKey<Attribute> local2_2_m3d2ddcaf17467c7d = this.attribute
         .unwrapKey()
         .orElseThrow(() -> new IllegalStateException("Tried to serialize unregistered attribute"));
      local1_1_m3d2ddcaf17467c7d.putString("id", local2_2_m3d2ddcaf17467c7d.location().toString());
      local1_1_m3d2ddcaf17467c7d.putDouble("base", this.baseValue);
      if (!this.permanentModifiers.isEmpty()) {
         ListTag local3_3_m3d2ddcaf17467c7d = new ListTag();

         for (AttributeModifier local5_5_m3d2ddcaf17467c7d : this.permanentModifiers.values()) {
            local3_3_m3d2ddcaf17467c7d.add(local5_5_m3d2ddcaf17467c7d.save());
         }

         local1_1_m3d2ddcaf17467c7d.put("modifiers", local3_3_m3d2ddcaf17467c7d);
      }

      return local1_1_m3d2ddcaf17467c7d;
   }

   private double calculateValue() {
      double local1_1_mfeccc0f9f0b4f207 = this.getBaseValue();

      for (AttributeModifier local4_3_mfeccc0f9f0b4f207 : this.getModifiersOrEmpty(AttributeModifier.Operation.ADD_VALUE)) {
         local1_1_mfeccc0f9f0b4f207 += local4_3_mfeccc0f9f0b4f207.amount();
      }

      double local3_6_mfeccc0f9f0b4f207 = local1_1_mfeccc0f9f0b4f207;

      for (AttributeModifier local6_8_mfeccc0f9f0b4f207 : this.getModifiersOrEmpty(AttributeModifier.Operation.ADD_MULTIPLIED_BASE)) {
         local3_6_mfeccc0f9f0b4f207 += local1_1_mfeccc0f9f0b4f207 * local6_8_mfeccc0f9f0b4f207.amount();
      }

      for (AttributeModifier local6_12_mfeccc0f9f0b4f207 : this.getModifiersOrEmpty(AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)) {
         local3_6_mfeccc0f9f0b4f207 *= 1.0 + local6_12_mfeccc0f9f0b4f207.amount();
      }

      return this.attribute.value().sanitizeValue(local3_6_mfeccc0f9f0b4f207);
   }

   private void addModifier(AttributeModifier arg0_m34b662915d400a5c) {
      AttributeModifier local2_1_m34b662915d400a5c = this.modifierById.putIfAbsent(arg0_m34b662915d400a5c.id(), arg0_m34b662915d400a5c);
      if (local2_1_m34b662915d400a5c != null) {
         throw new IllegalArgumentException("Modifier is already applied on this attribute!");
      }

      this.getModifiers(arg0_m34b662915d400a5c.operation()).put(arg0_m34b662915d400a5c.id(), arg0_m34b662915d400a5c);
      this.setDirty();
   }

   protected void setDirty() {
      this.dirty = true;
      this.onDirty.accept(this);
   }

   public Holder<Attribute> getAttribute() {
      return this.attribute;
   }

   public Set<AttributeModifier> getModifiers() {
      return ImmutableSet.copyOf(this.modifierById.values());
   }

   public double getBaseValue() {
      return this.baseValue;
   }

   @Nullable
   public AttributeModifier getModifier(ResourceLocation arg0_m5ef17637b88bef21) {
      return this.modifierById.get(arg0_m5ef17637b88bef21);
   }

   public Set<AttributeModifier> getPermanentModifiers() {
      return ImmutableSet.copyOf(this.permanentModifiers.values());
   }

   @VisibleForTesting
   Map<ResourceLocation, AttributeModifier> getModifiers(AttributeModifier.Operation arg0_m2358245790f29f5c) {
      return this.modifiersByOperation.computeIfAbsent(arg0_m2358245790f29f5c, arg0_m510c0e86c0916dce -> new Object2ObjectOpenHashMap<>());
   }
}
