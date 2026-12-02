package net.minecraft.world.item;

import com.google.common.collect.Maps;
import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.component.UseCooldown;

public class ItemCooldowns {
   private final Map<ResourceLocation, ItemCooldowns.CooldownInstance> cooldowns = Maps.newHashMap();
   private int tickCount;

   public ResourceLocation getCooldownGroup(ItemStack arg0_m7500788f6e5bdf57) {
      UseCooldown local2_1_m7500788f6e5bdf57 = arg0_m7500788f6e5bdf57.get(DataComponents.USE_COOLDOWN);
      ResourceLocation local3_2_m7500788f6e5bdf57 = BuiltInRegistries.ITEM.getKey(arg0_m7500788f6e5bdf57.getItem());
      return local2_1_m7500788f6e5bdf57 == null ? local3_2_m7500788f6e5bdf57 : local2_1_m7500788f6e5bdf57.cooldownGroup().orElse(local3_2_m7500788f6e5bdf57);
   }

   public float getCooldownPercent(ItemStack arg0_m33706d04c0dcfd28, float arg1_m33706d04c0dcfd28) {
      ResourceLocation local3_1_m33706d04c0dcfd28 = this.getCooldownGroup(arg0_m33706d04c0dcfd28);
      ItemCooldowns.CooldownInstance local4_2_m33706d04c0dcfd28 = this.cooldowns.get(local3_1_m33706d04c0dcfd28);
      if (local4_2_m33706d04c0dcfd28 != null) {
         float local5_3_m33706d04c0dcfd28 = local4_2_m33706d04c0dcfd28.endTime - local4_2_m33706d04c0dcfd28.startTime;
         float local6_4_m33706d04c0dcfd28 = local4_2_m33706d04c0dcfd28.endTime - (this.tickCount + arg1_m33706d04c0dcfd28);
         return Mth.clamp(local6_4_m33706d04c0dcfd28 / local5_3_m33706d04c0dcfd28, 0.0F, 1.0F);
      } else {
         return 0.0F;
      }
   }

   protected void onCooldownStarted(ResourceLocation arg0_ma2df16749f38b4bc, int arg1_ma2df16749f38b4bc) {
   }

   public boolean isOnCooldown(ItemStack arg0_m5e1fe54c58d872ce) {
      return this.getCooldownPercent(arg0_m5e1fe54c58d872ce, 0.0F) > 0.0F;
   }

   public void removeCooldown(ResourceLocation arg0_m00fdc08ac590150b) {
      this.cooldowns.remove(arg0_m00fdc08ac590150b);
      this.onCooldownEnded(arg0_m00fdc08ac590150b);
   }

   public void addCooldown(ItemStack arg0_m8acdb5b28badb213, int arg1_m8acdb5b28badb213) {
      this.addCooldown(this.getCooldownGroup(arg0_m8acdb5b28badb213), arg1_m8acdb5b28badb213);
   }

   public int getCooldownTicks(ItemStack arg0_mbfac076d58a63570, float arg1_mbfac076d58a63570) {
      ItemCooldowns.CooldownInstance local3_1_mbfac076d58a63570 = this.cooldowns.get(this.getCooldownGroup(arg0_mbfac076d58a63570));
      return local3_1_mbfac076d58a63570 == null ? 0 : Mth.ceil(Math.max(0.0F, local3_1_mbfac076d58a63570.endTime - (this.tickCount + arg1_mbfac076d58a63570)));
   }

   protected void onCooldownEnded(ResourceLocation arg0_m2fbfa4670bb9eefe) {
   }

   public void addCooldown(ResourceLocation arg0_m7fd7b9b41bd4aa34, int arg1_m7fd7b9b41bd4aa34) {
      this.cooldowns.put(arg0_m7fd7b9b41bd4aa34, new ItemCooldowns.CooldownInstance(this.tickCount, this.tickCount + arg1_m7fd7b9b41bd4aa34));
      this.onCooldownStarted(arg0_m7fd7b9b41bd4aa34, arg1_m7fd7b9b41bd4aa34);
   }

   public void tick() {
      this.tickCount++;
      if (!this.cooldowns.isEmpty()) {
         Iterator<Entry<ResourceLocation, ItemCooldowns.CooldownInstance>> local1_1_mc0705b76ae1ba847 = this.cooldowns.entrySet().iterator();

         while (local1_1_mc0705b76ae1ba847.hasNext()) {
            Entry<ResourceLocation, ItemCooldowns.CooldownInstance> local2_2_mc0705b76ae1ba847 = local1_1_mc0705b76ae1ba847.next();
            if (local2_2_mc0705b76ae1ba847.getValue().endTime <= this.tickCount) {
               local1_1_mc0705b76ae1ba847.remove();
               this.onCooldownEnded(local2_2_mc0705b76ae1ba847.getKey());
            }
         }
      }
   }

   record CooldownInstance(int startTime, int endTime) {
   }
}
