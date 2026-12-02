package net.minecraft.world.entity.animal.horse;

import javax.annotation.Nullable;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.Skeleton;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.item.enchantment.providers.VanillaEnchantmentProviders;

public class SkeletonTrapGoal extends Goal {
   private final SkeletonHorse horse;

   @Override
   public boolean canUse() {
      return this.horse.level().hasNearbyAlivePlayer(this.horse.getX(), this.horse.getY(), this.horse.getZ(), 10.0);
   }

   @Nullable
   private Skeleton createSkeleton(DifficultyInstance arg0_m47e71058ab1ff0c6, AbstractHorse arg1_m47e71058ab1ff0c6) {
      Skeleton local3_1_m47e71058ab1ff0c6 = EntityType.SKELETON.create(arg1_m47e71058ab1ff0c6.level(), EntitySpawnReason.TRIGGERED);
      if (local3_1_m47e71058ab1ff0c6 != null) {
         local3_1_m47e71058ab1ff0c6.finalizeSpawn((ServerLevel)arg1_m47e71058ab1ff0c6.level(), arg0_m47e71058ab1ff0c6, EntitySpawnReason.TRIGGERED, null);
         local3_1_m47e71058ab1ff0c6.setPos(arg1_m47e71058ab1ff0c6.getX(), arg1_m47e71058ab1ff0c6.getY(), arg1_m47e71058ab1ff0c6.getZ());
         local3_1_m47e71058ab1ff0c6.invulnerableTime = 60;
         local3_1_m47e71058ab1ff0c6.setPersistenceRequired();
         if (local3_1_m47e71058ab1ff0c6.getItemBySlot(EquipmentSlot.HEAD).isEmpty()) {
            local3_1_m47e71058ab1ff0c6.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET));
         }

         this.enchant(local3_1_m47e71058ab1ff0c6, EquipmentSlot.MAINHAND, arg0_m47e71058ab1ff0c6);
         this.enchant(local3_1_m47e71058ab1ff0c6, EquipmentSlot.HEAD, arg0_m47e71058ab1ff0c6);
      }

      return local3_1_m47e71058ab1ff0c6;
   }

   private void enchant(Skeleton arg0_m9f9989d7f799717b, EquipmentSlot arg1_m9f9989d7f799717b, DifficultyInstance arg2_m9f9989d7f799717b) {
      ItemStack local4_1_m9f9989d7f799717b = arg0_m9f9989d7f799717b.getItemBySlot(arg1_m9f9989d7f799717b);
      local4_1_m9f9989d7f799717b.set(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
      EnchantmentHelper.enchantItemFromProvider(
         local4_1_m9f9989d7f799717b,
         arg0_m9f9989d7f799717b.level().registryAccess(),
         VanillaEnchantmentProviders.MOB_SPAWN_EQUIPMENT,
         arg2_m9f9989d7f799717b,
         arg0_m9f9989d7f799717b.getRandom()
      );
      arg0_m9f9989d7f799717b.setItemSlot(arg1_m9f9989d7f799717b, local4_1_m9f9989d7f799717b);
   }

   public SkeletonTrapGoal(SkeletonHorse arg0_mf3fa0b9a2a58e9f8) {
      this.horse = arg0_mf3fa0b9a2a58e9f8;
   }

   @Nullable
   private AbstractHorse createHorse(DifficultyInstance arg0_ma61e3a388de9539b) {
      SkeletonHorse local2_1_ma61e3a388de9539b = EntityType.SKELETON_HORSE.create(this.horse.level(), EntitySpawnReason.TRIGGERED);
      if (local2_1_ma61e3a388de9539b != null) {
         local2_1_ma61e3a388de9539b.finalizeSpawn((ServerLevel)this.horse.level(), arg0_ma61e3a388de9539b, EntitySpawnReason.TRIGGERED, null);
         local2_1_ma61e3a388de9539b.setPos(this.horse.getX(), this.horse.getY(), this.horse.getZ());
         local2_1_ma61e3a388de9539b.invulnerableTime = 60;
         local2_1_ma61e3a388de9539b.setPersistenceRequired();
         local2_1_ma61e3a388de9539b.setTamed(true);
         local2_1_ma61e3a388de9539b.setAge(0);
      }

      return local2_1_ma61e3a388de9539b;
   }

   @Override
   public void tick() {
      ServerLevel local1_1_md1f0f484434dece6 = (ServerLevel)this.horse.level();
      DifficultyInstance local2_2_md1f0f484434dece6 = local1_1_md1f0f484434dece6.getCurrentDifficultyAt(this.horse.blockPosition());
      this.horse.setTrap(false);
      this.horse.setTamed(true);
      this.horse.setAge(0);
      LightningBolt local3_3_md1f0f484434dece6 = EntityType.LIGHTNING_BOLT.create(local1_1_md1f0f484434dece6, EntitySpawnReason.TRIGGERED);
      if (local3_3_md1f0f484434dece6 != null) {
         local3_3_md1f0f484434dece6.moveTo(this.horse.getX(), this.horse.getY(), this.horse.getZ());
         local3_3_md1f0f484434dece6.setVisualOnly(true);
         local1_1_md1f0f484434dece6.addFreshEntity(local3_3_md1f0f484434dece6);
         Skeleton local4_4_md1f0f484434dece6 = this.createSkeleton(local2_2_md1f0f484434dece6, this.horse);
         if (local4_4_md1f0f484434dece6 != null) {
            local4_4_md1f0f484434dece6.startRiding(this.horse);
            local1_1_md1f0f484434dece6.addFreshEntityWithPassengers(local4_4_md1f0f484434dece6);

            for (int local5_5_md1f0f484434dece6 = 0; local5_5_md1f0f484434dece6 < 3; local5_5_md1f0f484434dece6++) {
               AbstractHorse local6_6_md1f0f484434dece6 = this.createHorse(local2_2_md1f0f484434dece6);
               if (local6_6_md1f0f484434dece6 != null) {
                  Skeleton local7_7_md1f0f484434dece6 = this.createSkeleton(local2_2_md1f0f484434dece6, local6_6_md1f0f484434dece6);
                  if (local7_7_md1f0f484434dece6 != null) {
                     local7_7_md1f0f484434dece6.startRiding(local6_6_md1f0f484434dece6);
                     local6_6_md1f0f484434dece6.push(this.horse.getRandom().triangle(0.0, 1.1485), 0.0, this.horse.getRandom().triangle(0.0, 1.1485));
                     local1_1_md1f0f484434dece6.addFreshEntityWithPassengers(local6_6_md1f0f484434dece6);
                  }
               }
            }
         }
      }
   }
}
