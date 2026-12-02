package net.minecraft.world.item;

import com.google.common.collect.Lists;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.component.ChargedProjectiles;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class CrossbowItem extends ProjectileWeaponItem {
   private static final float MAX_CHARGE_DURATION = 1.25F;
   public static final int DEFAULT_RANGE = 8;
   private boolean startSoundPlayed = false;
   private boolean midLoadSoundPlayed = false;
   private static final float START_SOUND_PERCENT = 0.2F;
   private static final float MID_SOUND_PERCENT = 0.5F;
   private static final float ARROW_POWER = 3.15F;
   private static final float FIREWORK_POWER = 1.6F;
   public static final float MOB_ARROW_POWER = 1.6F;
   private static final CrossbowItem.ChargingSounds DEFAULT_SOUNDS = new CrossbowItem.ChargingSounds(
      Optional.of(SoundEvents.CROSSBOW_LOADING_START), Optional.of(SoundEvents.CROSSBOW_LOADING_MIDDLE), Optional.of(SoundEvents.CROSSBOW_LOADING_END)
   );

   @Override
   public InteractionResult use(Level arg0_ma63b1e4aed21ebda, Player arg1_ma63b1e4aed21ebda, InteractionHand arg2_ma63b1e4aed21ebda) {
      ItemStack local4_1_ma63b1e4aed21ebda = arg1_ma63b1e4aed21ebda.getItemInHand(arg2_ma63b1e4aed21ebda);
      ChargedProjectiles local5_2_ma63b1e4aed21ebda = local4_1_ma63b1e4aed21ebda.get(DataComponents.CHARGED_PROJECTILES);
      if (local5_2_ma63b1e4aed21ebda != null && !local5_2_ma63b1e4aed21ebda.isEmpty()) {
         this.performShooting(
            arg0_ma63b1e4aed21ebda,
            arg1_ma63b1e4aed21ebda,
            arg2_ma63b1e4aed21ebda,
            local4_1_ma63b1e4aed21ebda,
            getShootingPower(local5_2_ma63b1e4aed21ebda),
            1.0F,
            null
         );
         return InteractionResult.CONSUME;
      } else if (!arg1_ma63b1e4aed21ebda.getProjectile(local4_1_ma63b1e4aed21ebda).isEmpty()) {
         this.startSoundPlayed = false;
         this.midLoadSoundPlayed = false;
         arg1_ma63b1e4aed21ebda.startUsingItem(arg2_ma63b1e4aed21ebda);
         return InteractionResult.CONSUME;
      } else {
         return InteractionResult.FAIL;
      }
   }

   private static Vector3f getProjectileShotVector(LivingEntity arg0_m4036361e341a1218, Vec3 arg1_m4036361e341a1218, float arg2_m4036361e341a1218) {
      Vector3f local3_1_m4036361e341a1218 = arg1_m4036361e341a1218.toVector3f().normalize();
      Vector3f local4_2_m4036361e341a1218 = new Vector3f(local3_1_m4036361e341a1218).cross(new Vector3f(0.0F, 1.0F, 0.0F));
      if (local4_2_m4036361e341a1218.lengthSquared() <= 1.0E-7) {
         Vec3 local5_3_m4036361e341a1218 = arg0_m4036361e341a1218.getUpVector(1.0F);
         local4_2_m4036361e341a1218 = new Vector3f(local3_1_m4036361e341a1218).cross(local5_3_m4036361e341a1218.toVector3f());
      }

      Vector3f local5_5_m4036361e341a1218 = new Vector3f(local3_1_m4036361e341a1218)
         .rotateAxis((float) (Math.PI / 2), local4_2_m4036361e341a1218.x, local4_2_m4036361e341a1218.y, local4_2_m4036361e341a1218.z);
      return new Vector3f(local3_1_m4036361e341a1218)
         .rotateAxis(
            arg2_m4036361e341a1218 * (float) (Math.PI / 180.0), local5_5_m4036361e341a1218.x, local5_5_m4036361e341a1218.y, local5_5_m4036361e341a1218.z
         );
   }

   public CrossbowItem(Item.Properties arg0_m7b5c1689bd87ca7c) {
      super(arg0_m7b5c1689bd87ca7c);
   }

   @Override
   public ItemUseAnimation getUseAnimation(ItemStack arg0_m1cb70cfd4b5f1969) {
      return ItemUseAnimation.CROSSBOW;
   }

   @Override
   public int getUseDuration(ItemStack arg0_mfacdf9651945562d, LivingEntity arg1_mfacdf9651945562d) {
      return getChargeDuration(arg0_mfacdf9651945562d, arg1_mfacdf9651945562d) + 3;
   }

   private static float getShootingPower(ChargedProjectiles arg0_m0645910e8c5b7b93) {
      return arg0_m0645910e8c5b7b93.contains(Items.FIREWORK_ROCKET) ? 1.6F : 3.15F;
   }

   @Override
   public Predicate<ItemStack> getSupportedHeldProjectiles() {
      return ARROW_OR_FIREWORK;
   }

   @Override
   protected int getDurabilityUse(ItemStack arg0_m9febee0a0bf0e6bf) {
      return arg0_m9febee0a0bf0e6bf.is(Items.FIREWORK_ROCKET) ? 3 : 1;
   }

   @Override
   public void appendHoverText(
      ItemStack arg0_m9aa99b7c167067c5, Item.TooltipContext arg1_m9aa99b7c167067c5, List<Component> arg2_m9aa99b7c167067c5, TooltipFlag arg3_m9aa99b7c167067c5
   ) {
      ChargedProjectiles local5_1_m9aa99b7c167067c5 = arg0_m9aa99b7c167067c5.get(DataComponents.CHARGED_PROJECTILES);
      if (local5_1_m9aa99b7c167067c5 != null && !local5_1_m9aa99b7c167067c5.isEmpty()) {
         ItemStack local6_2_m9aa99b7c167067c5 = local5_1_m9aa99b7c167067c5.getItems().get(0);
         arg2_m9aa99b7c167067c5.add(
            Component.translatable("item.minecraft.crossbow.projectile").append(CommonComponents.SPACE).append(local6_2_m9aa99b7c167067c5.getDisplayName())
         );
         if (arg3_m9aa99b7c167067c5.isAdvanced() && local6_2_m9aa99b7c167067c5.is(Items.FIREWORK_ROCKET)) {
            List<Component> local7_3_m9aa99b7c167067c5 = Lists.newArrayList();
            Items.FIREWORK_ROCKET.appendHoverText(local6_2_m9aa99b7c167067c5, arg1_m9aa99b7c167067c5, local7_3_m9aa99b7c167067c5, arg3_m9aa99b7c167067c5);
            if (!local7_3_m9aa99b7c167067c5.isEmpty()) {
               for (int local8_4_m9aa99b7c167067c5 = 0; local8_4_m9aa99b7c167067c5 < local7_3_m9aa99b7c167067c5.size(); local8_4_m9aa99b7c167067c5++) {
                  local7_3_m9aa99b7c167067c5.set(
                     local8_4_m9aa99b7c167067c5,
                     Component.literal("  ").append(local7_3_m9aa99b7c167067c5.get(local8_4_m9aa99b7c167067c5)).withStyle(ChatFormatting.GRAY)
                  );
               }

               arg2_m9aa99b7c167067c5.addAll(local7_3_m9aa99b7c167067c5);
            }
         }
      }
   }

   public void performShooting(
      Level arg0_m6860138982b6694b,
      LivingEntity arg1_m6860138982b6694b,
      InteractionHand arg2_m6860138982b6694b,
      ItemStack arg3_m6860138982b6694b,
      float arg4_m6860138982b6694b,
      float arg5_m6860138982b6694b,
      @Nullable LivingEntity arg6_m6860138982b6694b
   ) {
      if (arg0_m6860138982b6694b instanceof ServerLevel local8_1_m6860138982b6694b) {
         ChargedProjectiles local9_2_m6860138982b6694b = arg3_m6860138982b6694b.set(DataComponents.CHARGED_PROJECTILES, ChargedProjectiles.EMPTY);
         if (local9_2_m6860138982b6694b != null && !local9_2_m6860138982b6694b.isEmpty()) {
            this.shoot(
               local8_1_m6860138982b6694b,
               arg1_m6860138982b6694b,
               arg2_m6860138982b6694b,
               arg3_m6860138982b6694b,
               local9_2_m6860138982b6694b.getItems(),
               arg4_m6860138982b6694b,
               arg5_m6860138982b6694b,
               arg1_m6860138982b6694b instanceof Player,
               arg6_m6860138982b6694b
            );
            if (arg1_m6860138982b6694b instanceof ServerPlayer local10_3_m6860138982b6694b) {
               CriteriaTriggers.SHOT_CROSSBOW.trigger(local10_3_m6860138982b6694b, arg3_m6860138982b6694b);
               local10_3_m6860138982b6694b.awardStat(Stats.ITEM_USED.get(arg3_m6860138982b6694b.getItem()));
            }
         }
      }
   }

   private static boolean tryLoadProjectiles(LivingEntity arg0_m15a5021b73292180, ItemStack arg1_m15a5021b73292180) {
      List<ItemStack> local2_1_m15a5021b73292180 = draw(
         arg1_m15a5021b73292180, arg0_m15a5021b73292180.getProjectile(arg1_m15a5021b73292180), arg0_m15a5021b73292180
      );
      if (!local2_1_m15a5021b73292180.isEmpty()) {
         arg1_m15a5021b73292180.set(DataComponents.CHARGED_PROJECTILES, ChargedProjectiles.of(local2_1_m15a5021b73292180));
         return true;
      } else {
         return false;
      }
   }

   public static int getChargeDuration(ItemStack arg0_mef7c972f876f8e6d, LivingEntity arg1_mef7c972f876f8e6d) {
      float local2_1_mef7c972f876f8e6d = EnchantmentHelper.modifyCrossbowChargingTime(arg0_mef7c972f876f8e6d, arg1_mef7c972f876f8e6d, 1.25F);
      return Mth.floor(local2_1_mef7c972f876f8e6d * 20.0F);
   }

   private static float getPowerForTime(int arg0_m4c3733e180a61505, ItemStack arg1_m4c3733e180a61505, LivingEntity arg2_m4c3733e180a61505) {
      float local3_1_m4c3733e180a61505 = (float)arg0_m4c3733e180a61505 / getChargeDuration(arg1_m4c3733e180a61505, arg2_m4c3733e180a61505);
      if (local3_1_m4c3733e180a61505 > 1.0F) {
         local3_1_m4c3733e180a61505 = 1.0F;
      }

      return local3_1_m4c3733e180a61505;
   }

   private static float getShotPitch(RandomSource arg0_m1cda81ecba987553, int arg1_m1cda81ecba987553) {
      return arg1_m1cda81ecba987553 == 0 ? 1.0F : getRandomShotPitch((arg1_m1cda81ecba987553 & 1) == 1, arg0_m1cda81ecba987553);
   }

   @Override
   public int getDefaultProjectileRange() {
      return 8;
   }

   @Override
   protected void shootProjectile(
      LivingEntity arg0_m2b61ab04e146ed25,
      Projectile arg1_m2b61ab04e146ed25,
      int arg2_m2b61ab04e146ed25,
      float arg3_m2b61ab04e146ed25,
      float arg4_m2b61ab04e146ed25,
      float arg5_m2b61ab04e146ed25,
      @Nullable LivingEntity arg6_m2b61ab04e146ed25
   ) {
      Vector3f local8_5_m2b61ab04e146ed25;
      if (arg6_m2b61ab04e146ed25 != null) {
         double local9_1_m2b61ab04e146ed25 = arg6_m2b61ab04e146ed25.getX() - arg0_m2b61ab04e146ed25.getX();
         double local11_2_m2b61ab04e146ed25 = arg6_m2b61ab04e146ed25.getZ() - arg0_m2b61ab04e146ed25.getZ();
         double local13_3_m2b61ab04e146ed25 = Math.sqrt(
            local9_1_m2b61ab04e146ed25 * local9_1_m2b61ab04e146ed25 + local11_2_m2b61ab04e146ed25 * local11_2_m2b61ab04e146ed25
         );
         double local15_4_m2b61ab04e146ed25 = arg6_m2b61ab04e146ed25.getY(0.3333333333333333)
            - arg1_m2b61ab04e146ed25.getY()
            + local13_3_m2b61ab04e146ed25 * 0.2F;
         local8_5_m2b61ab04e146ed25 = getProjectileShotVector(
            arg0_m2b61ab04e146ed25, new Vec3(local9_1_m2b61ab04e146ed25, local15_4_m2b61ab04e146ed25, local11_2_m2b61ab04e146ed25), arg5_m2b61ab04e146ed25
         );
      } else {
         Vec3 local9_7_m2b61ab04e146ed25 = arg0_m2b61ab04e146ed25.getUpVector(1.0F);
         Quaternionf local10_8_m2b61ab04e146ed25 = new Quaternionf()
            .setAngleAxis(
               arg5_m2b61ab04e146ed25 * (float) (Math.PI / 180.0), local9_7_m2b61ab04e146ed25.x, local9_7_m2b61ab04e146ed25.y, local9_7_m2b61ab04e146ed25.z
            );
         Vec3 local11_9_m2b61ab04e146ed25 = arg0_m2b61ab04e146ed25.getViewVector(1.0F);
         local8_5_m2b61ab04e146ed25 = local11_9_m2b61ab04e146ed25.toVector3f().rotate(local10_8_m2b61ab04e146ed25);
      }

      arg1_m2b61ab04e146ed25.shoot(
         local8_5_m2b61ab04e146ed25.x(), local8_5_m2b61ab04e146ed25.y(), local8_5_m2b61ab04e146ed25.z(), arg3_m2b61ab04e146ed25, arg4_m2b61ab04e146ed25
      );
      float local9_11_m2b61ab04e146ed25 = getShotPitch(arg0_m2b61ab04e146ed25.getRandom(), arg2_m2b61ab04e146ed25);
      arg0_m2b61ab04e146ed25.level()
         .playSound(
            null,
            arg0_m2b61ab04e146ed25.getX(),
            arg0_m2b61ab04e146ed25.getY(),
            arg0_m2b61ab04e146ed25.getZ(),
            SoundEvents.CROSSBOW_SHOOT,
            arg0_m2b61ab04e146ed25.getSoundSource(),
            1.0F,
            local9_11_m2b61ab04e146ed25
         );
   }

   @Override
   protected Projectile createProjectile(
      Level arg0_m74747065eeded465,
      LivingEntity arg1_m74747065eeded465,
      ItemStack arg2_m74747065eeded465,
      ItemStack arg3_m74747065eeded465,
      boolean arg4_m74747065eeded465
   ) {
      if (arg3_m74747065eeded465.is(Items.FIREWORK_ROCKET)) {
         return new FireworkRocketEntity(
            arg0_m74747065eeded465,
            arg3_m74747065eeded465,
            arg1_m74747065eeded465,
            arg1_m74747065eeded465.getX(),
            arg1_m74747065eeded465.getEyeY() - 0.15F,
            arg1_m74747065eeded465.getZ(),
            true
         );
      }

      Projectile local6_2_m74747065eeded465 = super.createProjectile(
         arg0_m74747065eeded465, arg1_m74747065eeded465, arg2_m74747065eeded465, arg3_m74747065eeded465, arg4_m74747065eeded465
      );
      if (local6_2_m74747065eeded465 instanceof AbstractArrow local7_3_m74747065eeded465) {
         local7_3_m74747065eeded465.setSoundEvent(SoundEvents.CROSSBOW_HIT);
      }

      return local6_2_m74747065eeded465;
   }

   @Override
   public Predicate<ItemStack> getAllSupportedProjectiles() {
      return ARROW_ONLY;
   }

   @Override
   public boolean releaseUsing(ItemStack arg0_m8f18ba6f7750bf89, Level arg1_m8f18ba6f7750bf89, LivingEntity arg2_m8f18ba6f7750bf89, int arg3_m8f18ba6f7750bf89) {
      int local5_1_m8f18ba6f7750bf89 = this.getUseDuration(arg0_m8f18ba6f7750bf89, arg2_m8f18ba6f7750bf89) - arg3_m8f18ba6f7750bf89;
      float local6_2_m8f18ba6f7750bf89 = getPowerForTime(local5_1_m8f18ba6f7750bf89, arg0_m8f18ba6f7750bf89, arg2_m8f18ba6f7750bf89);
      if (local6_2_m8f18ba6f7750bf89 >= 1.0F && !isCharged(arg0_m8f18ba6f7750bf89) && tryLoadProjectiles(arg2_m8f18ba6f7750bf89, arg0_m8f18ba6f7750bf89)) {
         CrossbowItem.ChargingSounds local7_3_m8f18ba6f7750bf89 = this.getChargingSounds(arg0_m8f18ba6f7750bf89);
         local7_3_m8f18ba6f7750bf89.end()
            .ifPresent(
               arg2_mda0f39a2b4b5f1a0 -> arg1_m8f18ba6f7750bf89.playSound(
                  null,
                  arg2_m8f18ba6f7750bf89.getX(),
                  arg2_m8f18ba6f7750bf89.getY(),
                  arg2_m8f18ba6f7750bf89.getZ(),
                  arg2_mda0f39a2b4b5f1a0.value(),
                  arg2_m8f18ba6f7750bf89.getSoundSource(),
                  1.0F,
                  1.0F / (arg1_m8f18ba6f7750bf89.getRandom().nextFloat() * 0.5F + 1.0F) + 0.2F
               )
            );
         return true;
      } else {
         return false;
      }
   }

   CrossbowItem.ChargingSounds getChargingSounds(ItemStack arg0_m7880c8fd690e1ab8) {
      return EnchantmentHelper.pickHighestLevel(arg0_m7880c8fd690e1ab8, EnchantmentEffectComponents.CROSSBOW_CHARGING_SOUNDS).orElse(DEFAULT_SOUNDS);
   }

   public static boolean isCharged(ItemStack arg0_m6c5f300eb397df9d) {
      ChargedProjectiles local1_1_m6c5f300eb397df9d = arg0_m6c5f300eb397df9d.getOrDefault(DataComponents.CHARGED_PROJECTILES, ChargedProjectiles.EMPTY);
      return !local1_1_m6c5f300eb397df9d.isEmpty();
   }

   @Override
   public void onUseTick(Level arg0_m6e9449e7e21bc6f8, LivingEntity arg1_m6e9449e7e21bc6f8, ItemStack arg2_m6e9449e7e21bc6f8, int arg3_m6e9449e7e21bc6f8) {
      if (!arg0_m6e9449e7e21bc6f8.isClientSide) {
         CrossbowItem.ChargingSounds local5_1_m6e9449e7e21bc6f8 = this.getChargingSounds(arg2_m6e9449e7e21bc6f8);
         float local6_2_m6e9449e7e21bc6f8 = (float)(arg2_m6e9449e7e21bc6f8.getUseDuration(arg1_m6e9449e7e21bc6f8) - arg3_m6e9449e7e21bc6f8)
            / getChargeDuration(arg2_m6e9449e7e21bc6f8, arg1_m6e9449e7e21bc6f8);
         if (local6_2_m6e9449e7e21bc6f8 < 0.2F) {
            this.startSoundPlayed = false;
            this.midLoadSoundPlayed = false;
         }

         if (local6_2_m6e9449e7e21bc6f8 >= 0.2F && !this.startSoundPlayed) {
            this.startSoundPlayed = true;
            local5_1_m6e9449e7e21bc6f8.start()
               .ifPresent(
                  arg2_m6f056d95adb0d501 -> arg0_m6e9449e7e21bc6f8.playSound(
                     null,
                     arg1_m6e9449e7e21bc6f8.getX(),
                     arg1_m6e9449e7e21bc6f8.getY(),
                     arg1_m6e9449e7e21bc6f8.getZ(),
                     arg2_m6f056d95adb0d501.value(),
                     SoundSource.PLAYERS,
                     0.5F,
                     1.0F
                  )
               );
         }

         if (local6_2_m6e9449e7e21bc6f8 >= 0.5F && !this.midLoadSoundPlayed) {
            this.midLoadSoundPlayed = true;
            local5_1_m6e9449e7e21bc6f8.mid()
               .ifPresent(
                  arg2_m00c70f6e40483c2c -> arg0_m6e9449e7e21bc6f8.playSound(
                     null,
                     arg1_m6e9449e7e21bc6f8.getX(),
                     arg1_m6e9449e7e21bc6f8.getY(),
                     arg1_m6e9449e7e21bc6f8.getZ(),
                     arg2_m00c70f6e40483c2c.value(),
                     SoundSource.PLAYERS,
                     0.5F,
                     1.0F
                  )
               );
         }
      }
   }

   private static float getRandomShotPitch(boolean arg0_m6c22a939897b6de7, RandomSource arg1_m6c22a939897b6de7) {
      float local2_3_m6c22a939897b6de7 = arg0_m6c22a939897b6de7 ? 0.63F : 0.43F;
      return 1.0F / (arg1_m6c22a939897b6de7.nextFloat() * 0.5F + 1.8F) + local2_3_m6c22a939897b6de7;
   }

   @Override
   public boolean useOnRelease(ItemStack arg0_m05e60b6a5757576d) {
      return arg0_m05e60b6a5757576d.is(this);
   }

   public enum ChargeType implements StringRepresentable {
      NONE("none"),
      ARROW("arrow"),
      ROCKET("rocket");

      public static final Codec<CrossbowItem.ChargeType> CODEC = StringRepresentable.fromEnum(CrossbowItem.ChargeType::values);
      private final String name;

      ChargeType(String var3) {
         this.name = var3;
      }

      @Override
      public String getSerializedName() {
         return this.name;
      }
   }

   public record ChargingSounds(Optional<Holder<SoundEvent>> start, Optional<Holder<SoundEvent>> mid, Optional<Holder<SoundEvent>> end) {
      public static final Codec<CrossbowItem.ChargingSounds> CODEC = RecordCodecBuilder.create(
         var0 -> var0.group(
               SoundEvent.CODEC.optionalFieldOf("start").forGetter(CrossbowItem.ChargingSounds::start),
               SoundEvent.CODEC.optionalFieldOf("mid").forGetter(CrossbowItem.ChargingSounds::mid),
               SoundEvent.CODEC.optionalFieldOf("end").forGetter(CrossbowItem.ChargingSounds::end)
            )
            .apply(var0, CrossbowItem.ChargingSounds::new)
      );
   }
}
