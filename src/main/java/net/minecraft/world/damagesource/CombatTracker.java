package net.minecraft.world.damagesource;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Objects;
import javax.annotation.Nullable;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.Style;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public class CombatTracker {
   public static final int RESET_DAMAGE_STATUS_TIME = 100;
   public static final int RESET_COMBAT_STATUS_TIME = 300;
   private static final Style INTENTIONAL_GAME_DESIGN_STYLE = Style.EMPTY
      .withClickEvent(new ClickEvent(ClickEvent.Action.OPEN_URL, "https://bugs.mojang.com/browse/MCPE-28723"))
      .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.literal("MCPE-28723")));
   private final List<CombatEntry> entries = Lists.newArrayList();
   private final LivingEntity mob;
   private int lastDamageTime;
   private int combatStartTime;
   private int combatEndTime;
   private boolean inCombat;
   private boolean takingDamage;

   private static boolean shouldEnterCombat(DamageSource arg0_m0410bd6fe8207fd6) {
      return arg0_m0410bd6fe8207fd6.getEntity() instanceof LivingEntity;
   }

   public int getCombatDuration() {
      return this.inCombat ? this.mob.tickCount - this.combatStartTime : this.combatEndTime - this.combatStartTime;
   }

   public void recheckStatus() {
      int local1_3_m03df009c6c26b91f = this.inCombat ? 300 : 100;
      if (this.takingDamage && (!this.mob.isAlive() || this.mob.tickCount - this.lastDamageTime > local1_3_m03df009c6c26b91f)) {
         boolean local2_5_m03df009c6c26b91f = this.inCombat;
         this.takingDamage = false;
         this.inCombat = false;
         this.combatEndTime = this.mob.tickCount;
         if (local2_5_m03df009c6c26b91f) {
            this.mob.onLeaveCombat();
         }

         this.entries.clear();
      }
   }

   public CombatTracker(LivingEntity arg0_mb28b2de7bc832f75) {
      this.mob = arg0_mb28b2de7bc832f75;
   }

   public void recordDamage(DamageSource arg0_md0a65671aa93d0e3, float arg1_md0a65671aa93d0e3) {
      this.recheckStatus();
      FallLocation local3_1_md0a65671aa93d0e3 = FallLocation.getCurrentFallLocation(this.mob);
      CombatEntry local4_2_md0a65671aa93d0e3 = new CombatEntry(
         arg0_md0a65671aa93d0e3, arg1_md0a65671aa93d0e3, local3_1_md0a65671aa93d0e3, this.mob.fallDistance
      );
      this.entries.add(local4_2_md0a65671aa93d0e3);
      this.lastDamageTime = this.mob.tickCount;
      this.takingDamage = true;
      if (!this.inCombat && this.mob.isAlive() && shouldEnterCombat(arg0_md0a65671aa93d0e3)) {
         this.inCombat = true;
         this.combatStartTime = this.mob.tickCount;
         this.combatEndTime = this.combatStartTime;
         this.mob.onEnterCombat();
      }
   }

   public Component getDeathMessage() {
      if (this.entries.isEmpty()) {
         return Component.translatable("death.attack.generic", this.mob.getDisplayName());
      } else {
         CombatEntry local1_2_m552897d7250875d2 = this.entries.get(this.entries.size() - 1);
         DamageSource local2_3_m552897d7250875d2 = local1_2_m552897d7250875d2.source();
         CombatEntry local3_4_m552897d7250875d2 = this.getMostSignificantFall();
         DeathMessageType local4_5_m552897d7250875d2 = local2_3_m552897d7250875d2.type().deathMessageType();
         if (local4_5_m552897d7250875d2 == DeathMessageType.FALL_VARIANTS && local3_4_m552897d7250875d2 != null) {
            return this.getFallMessage(local3_4_m552897d7250875d2, local2_3_m552897d7250875d2.getEntity());
         } else if (local4_5_m552897d7250875d2 == DeathMessageType.INTENTIONAL_GAME_DESIGN) {
            String local5_7_m552897d7250875d2 = "death.attack." + local2_3_m552897d7250875d2.getMsgId();
            Component local6_8_m552897d7250875d2 = ComponentUtils.wrapInSquareBrackets(Component.translatable(local5_7_m552897d7250875d2 + ".link"))
               .withStyle(INTENTIONAL_GAME_DESIGN_STYLE);
            return Component.translatable(local5_7_m552897d7250875d2 + ".message", this.mob.getDisplayName(), local6_8_m552897d7250875d2);
         } else {
            return local2_3_m552897d7250875d2.getLocalizedDeathMessage(this.mob);
         }
      }
   }

   private Component getMessageForAssistedFall(
      Entity arg0_mde53e99df20d2f22, Component arg1_mde53e99df20d2f22, String arg2_mde53e99df20d2f22, String arg3_mde53e99df20d2f22
   ) {
      ItemStack local5_4_mde53e99df20d2f22 = arg0_mde53e99df20d2f22 instanceof LivingEntity local6_1_mde53e99df20d2f22
         ? local6_1_mde53e99df20d2f22.getMainHandItem()
         : ItemStack.EMPTY;
      return !local5_4_mde53e99df20d2f22.isEmpty() && local5_4_mde53e99df20d2f22.has(DataComponents.CUSTOM_NAME)
         ? Component.translatable(arg2_mde53e99df20d2f22, this.mob.getDisplayName(), arg1_mde53e99df20d2f22, local5_4_mde53e99df20d2f22.getDisplayName())
         : Component.translatable(arg3_mde53e99df20d2f22, this.mob.getDisplayName(), arg1_mde53e99df20d2f22);
   }

   @Nullable
   private static Component getDisplayName(@Nullable Entity arg0_m306f01fe3b3ca933) {
      return arg0_m306f01fe3b3ca933 == null ? null : arg0_m306f01fe3b3ca933.getDisplayName();
   }

   @Nullable
   private CombatEntry getMostSignificantFall() {
      CombatEntry local1_1_mb79c24d7c5283654 = null;
      CombatEntry local2_2_mb79c24d7c5283654 = null;
      float local3_3_mb79c24d7c5283654 = 0.0F;
      float local4_4_mb79c24d7c5283654 = 0.0F;

      for (int local5_5_mb79c24d7c5283654 = 0; local5_5_mb79c24d7c5283654 < this.entries.size(); local5_5_mb79c24d7c5283654++) {
         CombatEntry local6_6_mb79c24d7c5283654 = this.entries.get(local5_5_mb79c24d7c5283654);
         CombatEntry local7_9_mb79c24d7c5283654 = local5_5_mb79c24d7c5283654 > 0 ? this.entries.get(local5_5_mb79c24d7c5283654 - 1) : null;
         DamageSource local8_10_mb79c24d7c5283654 = local6_6_mb79c24d7c5283654.source();
         boolean local9_11_mb79c24d7c5283654 = local8_10_mb79c24d7c5283654.is(DamageTypeTags.ALWAYS_MOST_SIGNIFICANT_FALL);
         float local10_14_mb79c24d7c5283654 = local9_11_mb79c24d7c5283654 ? Float.MAX_VALUE : local6_6_mb79c24d7c5283654.fallDistance();
         if ((local8_10_mb79c24d7c5283654.is(DamageTypeTags.IS_FALL) || local9_11_mb79c24d7c5283654)
            && local10_14_mb79c24d7c5283654 > 0.0F
            && (local1_1_mb79c24d7c5283654 == null || local10_14_mb79c24d7c5283654 > local4_4_mb79c24d7c5283654)) {
            if (local5_5_mb79c24d7c5283654 > 0) {
               local1_1_mb79c24d7c5283654 = local7_9_mb79c24d7c5283654;
            } else {
               local1_1_mb79c24d7c5283654 = local6_6_mb79c24d7c5283654;
            }

            local4_4_mb79c24d7c5283654 = local10_14_mb79c24d7c5283654;
         }

         if (local6_6_mb79c24d7c5283654.fallLocation() != null
            && (local2_2_mb79c24d7c5283654 == null || local6_6_mb79c24d7c5283654.damage() > local3_3_mb79c24d7c5283654)) {
            local2_2_mb79c24d7c5283654 = local6_6_mb79c24d7c5283654;
            local3_3_mb79c24d7c5283654 = local6_6_mb79c24d7c5283654.damage();
         }
      }

      if (local4_4_mb79c24d7c5283654 > 5.0F && local1_1_mb79c24d7c5283654 != null) {
         return local1_1_mb79c24d7c5283654;
      } else {
         return local3_3_mb79c24d7c5283654 > 5.0F && local2_2_mb79c24d7c5283654 != null ? local2_2_mb79c24d7c5283654 : null;
      }
   }

   private Component getFallMessage(CombatEntry arg0_m3d0524efffbb984f, @Nullable Entity arg1_m3d0524efffbb984f) {
      DamageSource local3_1_m3d0524efffbb984f = arg0_m3d0524efffbb984f.source();
      if (!local3_1_m3d0524efffbb984f.is(DamageTypeTags.IS_FALL) && !local3_1_m3d0524efffbb984f.is(DamageTypeTags.ALWAYS_MOST_SIGNIFICANT_FALL)) {
         Component local4_2_m3d0524efffbb984f = getDisplayName(arg1_m3d0524efffbb984f);
         Entity local5_3_m3d0524efffbb984f = local3_1_m3d0524efffbb984f.getEntity();
         Component local6_4_m3d0524efffbb984f = getDisplayName(local5_3_m3d0524efffbb984f);
         if (local6_4_m3d0524efffbb984f != null && !local6_4_m3d0524efffbb984f.equals(local4_2_m3d0524efffbb984f)) {
            return this.getMessageForAssistedFall(local5_3_m3d0524efffbb984f, local6_4_m3d0524efffbb984f, "death.fell.assist.item", "death.fell.assist");
         } else {
            return local4_2_m3d0524efffbb984f != null
               ? this.getMessageForAssistedFall(arg1_m3d0524efffbb984f, local4_2_m3d0524efffbb984f, "death.fell.finish.item", "death.fell.finish")
               : Component.translatable("death.fell.killer", this.mob.getDisplayName());
         }
      } else {
         FallLocation local4_9_m3d0524efffbb984f = Objects.requireNonNullElse(arg0_m3d0524efffbb984f.fallLocation(), FallLocation.GENERIC);
         return Component.translatable(local4_9_m3d0524efffbb984f.languageKey(), this.mob.getDisplayName());
      }
   }
}
