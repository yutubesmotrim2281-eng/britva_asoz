package net.minecraft.world.damagesource;

import javax.annotation.Nullable;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public class DamageSource {
   private final Holder<DamageType> type;
   @Nullable
   private final Entity causingEntity;
   @Nullable
   private final Entity directEntity;
   @Nullable
   private final Vec3 damageSourcePosition;

   @Nullable
   public Entity getDirectEntity() {
      return this.directEntity;
   }

   public boolean is(TagKey<DamageType> var1) {
      return this.type.is(var1);
   }

   public DamageSource(Holder<DamageType> var1) {
      this(var1, null, null, null);
   }

   public Holder<DamageType> typeHolder() {
      return this.type;
   }

   public boolean is(ResourceKey<DamageType> var1) {
      return this.type.is(var1);
   }

   public boolean isCreativePlayer() {
      return this.getEntity() instanceof Player var1 && var1.getAbilities().instabuild;
   }

   public DamageSource(Holder<DamageType> var1, Vec3 var2) {
      this(var1, null, null, var2);
   }

   public Component getLocalizedDeathMessage(LivingEntity var1) {
      String var2 = "death.attack." + this.type().msgId();
      if (this.causingEntity == null && this.directEntity == null) {
         LivingEntity var7 = var1.getKillCredit();
         String var8 = var2 + ".player";
         return var7 != null ? Component.translatable(var8, var1.getDisplayName(), var7.getDisplayName()) : Component.translatable(var2, var1.getDisplayName());
      } else {
         Component var3 = this.causingEntity == null ? this.directEntity.getDisplayName() : this.causingEntity.getDisplayName();
         ItemStack var4 = this.causingEntity instanceof LivingEntity var5 ? var5.getMainHandItem() : ItemStack.EMPTY;
         return !var4.isEmpty() && var4.has(DataComponents.CUSTOM_NAME)
            ? Component.translatable(var2 + ".item", var1.getDisplayName(), var3, var4.getDisplayName())
            : Component.translatable(var2, var1.getDisplayName(), var3);
      }
   }

   @Nullable
   public Vec3 sourcePositionRaw() {
      return this.damageSourcePosition;
   }

   @Nullable
   public Entity getEntity() {
      return this.causingEntity;
   }

   @Override
   public String toString() {
      return "DamageSource (" + this.type().msgId() + ")";
   }

   public boolean scalesWithDifficulty() {
      return switch (this.type().scaling()) {
         case NEVER -> false;
         case WHEN_CAUSED_BY_LIVING_NON_PLAYER -> this.causingEntity instanceof LivingEntity && !(this.causingEntity instanceof Player);
         case ALWAYS -> true;
      };
   }

   public DamageSource(Holder<DamageType> var1, @Nullable Entity var2, @Nullable Entity var3) {
      this(var1, var2, var3, null);
   }

   public DamageType type() {
      return this.type.value();
   }

   public String getMsgId() {
      return this.type().msgId();
   }

   public boolean isDirect() {
      return this.causingEntity == this.directEntity;
   }

   private DamageSource(Holder<DamageType> var1, @Nullable Entity var2, @Nullable Entity var3, @Nullable Vec3 var4) {
      this.type = var1;
      this.causingEntity = var3;
      this.directEntity = var2;
      this.damageSourcePosition = var4;
   }

   public DamageSource(Holder<DamageType> var1, @Nullable Entity var2) {
      this(var1, var2, var2);
   }

   @Nullable
   public Vec3 getSourcePosition() {
      if (this.damageSourcePosition != null) {
         return this.damageSourcePosition;
      } else {
         return this.directEntity != null ? this.directEntity.position() : null;
      }
   }

   public float getFoodExhaustion() {
      return this.type().exhaustion();
   }

   @Nullable
   public ItemStack getWeaponItem() {
      return this.directEntity != null ? this.directEntity.getWeaponItem() : null;
   }
}
