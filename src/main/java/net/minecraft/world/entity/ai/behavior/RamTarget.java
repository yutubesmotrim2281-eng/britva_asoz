package net.minecraft.world.entity.ai.behavior;

import com.google.common.collect.ImmutableMap;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.ToDoubleFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.animal.goat.Goat;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.phys.Vec3;

public class RamTarget extends Behavior<Goat> {
   public static final int TIME_OUT_DURATION = 200;
   public static final float RAM_SPEED_FORCE_FACTOR = 1.65F;
   private final Function<Goat, UniformInt> getTimeBetweenRams;
   private final TargetingConditions ramTargeting;
   private final float speed;
   private final ToDoubleFunction<Goat> getKnockbackForce;
   private Vec3 ramDirection;
   private final Function<Goat, SoundEvent> getImpactSound;
   private final Function<Goat, SoundEvent> getHornBreakSound;

   protected void tick(ServerLevel arg0_ma79a4add71daafba, Goat arg1_ma79a4add71daafba, long arg2_ma79a4add71daafba) {
      List<LivingEntity> local5_1_ma79a4add71daafba = arg0_ma79a4add71daafba.getNearbyEntities(
         LivingEntity.class, this.ramTargeting, arg1_ma79a4add71daafba, arg1_ma79a4add71daafba.getBoundingBox()
      );
      Brain<?> local6_2_ma79a4add71daafba = arg1_ma79a4add71daafba.getBrain();
      if (!local5_1_ma79a4add71daafba.isEmpty()) {
         LivingEntity local7_3_ma79a4add71daafba = local5_1_ma79a4add71daafba.get(0);
         DamageSource local8_4_ma79a4add71daafba = arg0_ma79a4add71daafba.damageSources().noAggroMobAttack(arg1_ma79a4add71daafba);
         if (local7_3_ma79a4add71daafba.hurtServer(
            arg0_ma79a4add71daafba, local8_4_ma79a4add71daafba, (float)arg1_ma79a4add71daafba.getAttributeValue(Attributes.ATTACK_DAMAGE)
         )) {
            EnchantmentHelper.doPostAttackEffects(arg0_ma79a4add71daafba, local7_3_ma79a4add71daafba, local8_4_ma79a4add71daafba);
         }

         int local9_8_ma79a4add71daafba = arg1_ma79a4add71daafba.hasEffect(MobEffects.MOVEMENT_SPEED)
            ? arg1_ma79a4add71daafba.getEffect(MobEffects.MOVEMENT_SPEED).getAmplifier() + 1
            : 0;
         int local10_11_ma79a4add71daafba = arg1_ma79a4add71daafba.hasEffect(MobEffects.MOVEMENT_SLOWDOWN)
            ? arg1_ma79a4add71daafba.getEffect(MobEffects.MOVEMENT_SLOWDOWN).getAmplifier() + 1
            : 0;
         float local11_12_ma79a4add71daafba = 0.25F * (local9_8_ma79a4add71daafba - local10_11_ma79a4add71daafba);
         float local12_13_ma79a4add71daafba = Mth.clamp(arg1_ma79a4add71daafba.getSpeed() * 1.65F, 0.2F, 3.0F) + local11_12_ma79a4add71daafba;
         float local13_16_ma79a4add71daafba = local7_3_ma79a4add71daafba.isDamageSourceBlocked(
               arg0_ma79a4add71daafba.damageSources().mobAttack(arg1_ma79a4add71daafba)
            )
            ? 0.5F
            : 1.0F;
         local7_3_ma79a4add71daafba.knockback(
            local13_16_ma79a4add71daafba * local12_13_ma79a4add71daafba * this.getKnockbackForce.applyAsDouble(arg1_ma79a4add71daafba),
            this.ramDirection.x(),
            this.ramDirection.z()
         );
         this.finishRam(arg0_ma79a4add71daafba, arg1_ma79a4add71daafba);
         arg0_ma79a4add71daafba.playSound(null, arg1_ma79a4add71daafba, this.getImpactSound.apply(arg1_ma79a4add71daafba), SoundSource.NEUTRAL, 1.0F, 1.0F);
      } else if (this.hasRammedHornBreakingBlock(arg0_ma79a4add71daafba, arg1_ma79a4add71daafba)) {
         arg0_ma79a4add71daafba.playSound(null, arg1_ma79a4add71daafba, this.getImpactSound.apply(arg1_ma79a4add71daafba), SoundSource.NEUTRAL, 1.0F, 1.0F);
         boolean local7_19_ma79a4add71daafba = arg1_ma79a4add71daafba.dropHorn();
         if (local7_19_ma79a4add71daafba) {
            arg0_ma79a4add71daafba.playSound(
               null, arg1_ma79a4add71daafba, this.getHornBreakSound.apply(arg1_ma79a4add71daafba), SoundSource.NEUTRAL, 1.0F, 1.0F
            );
         }

         this.finishRam(arg0_ma79a4add71daafba, arg1_ma79a4add71daafba);
      } else {
         Optional<WalkTarget> local7_23_ma79a4add71daafba = local6_2_ma79a4add71daafba.getMemory(MemoryModuleType.WALK_TARGET);
         Optional<Vec3> local8_24_ma79a4add71daafba = local6_2_ma79a4add71daafba.getMemory(MemoryModuleType.RAM_TARGET);
         boolean local9_28_ma79a4add71daafba = local7_23_ma79a4add71daafba.isEmpty()
            || local8_24_ma79a4add71daafba.isEmpty()
            || local7_23_ma79a4add71daafba.get().getTarget().currentPosition().closerThan(local8_24_ma79a4add71daafba.get(), 0.25);
         if (local9_28_ma79a4add71daafba) {
            this.finishRam(arg0_ma79a4add71daafba, arg1_ma79a4add71daafba);
         }
      }
   }

   protected boolean checkExtraStartConditions(ServerLevel arg0_m88df14b93a2d8152, Goat arg1_m88df14b93a2d8152) {
      return arg1_m88df14b93a2d8152.getBrain().hasMemoryValue(MemoryModuleType.RAM_TARGET);
   }

   public RamTarget(
      Function<Goat, UniformInt> arg0_m585b2bd49a7f4116,
      TargetingConditions arg1_m585b2bd49a7f4116,
      float arg2_m585b2bd49a7f4116,
      ToDoubleFunction<Goat> arg3_m585b2bd49a7f4116,
      Function<Goat, SoundEvent> arg4_m585b2bd49a7f4116,
      Function<Goat, SoundEvent> arg5_m585b2bd49a7f4116
   ) {
      super(ImmutableMap.of(MemoryModuleType.RAM_COOLDOWN_TICKS, MemoryStatus.VALUE_ABSENT, MemoryModuleType.RAM_TARGET, MemoryStatus.VALUE_PRESENT), 200);
      this.getTimeBetweenRams = arg0_m585b2bd49a7f4116;
      this.ramTargeting = arg1_m585b2bd49a7f4116;
      this.speed = arg2_m585b2bd49a7f4116;
      this.getKnockbackForce = arg3_m585b2bd49a7f4116;
      this.getImpactSound = arg4_m585b2bd49a7f4116;
      this.getHornBreakSound = arg5_m585b2bd49a7f4116;
      this.ramDirection = Vec3.ZERO;
   }

   protected void finishRam(ServerLevel arg0_m6dd3f26ef2be5c01, Goat arg1_m6dd3f26ef2be5c01) {
      arg0_m6dd3f26ef2be5c01.broadcastEntityEvent(arg1_m6dd3f26ef2be5c01, (byte)59);
      arg1_m6dd3f26ef2be5c01.getBrain()
         .setMemory(MemoryModuleType.RAM_COOLDOWN_TICKS, this.getTimeBetweenRams.apply(arg1_m6dd3f26ef2be5c01).sample(arg0_m6dd3f26ef2be5c01.random));
      arg1_m6dd3f26ef2be5c01.getBrain().eraseMemory(MemoryModuleType.RAM_TARGET);
   }

   private boolean hasRammedHornBreakingBlock(ServerLevel arg0_m95c6026413bf8026, Goat arg1_m95c6026413bf8026) {
      Vec3 local3_1_m95c6026413bf8026 = arg1_m95c6026413bf8026.getDeltaMovement().multiply(1.0, 0.0, 1.0).normalize();
      BlockPos local4_2_m95c6026413bf8026 = BlockPos.containing(arg1_m95c6026413bf8026.position().add(local3_1_m95c6026413bf8026));
      return arg0_m95c6026413bf8026.getBlockState(local4_2_m95c6026413bf8026).is(BlockTags.SNAPS_GOAT_HORN)
         || arg0_m95c6026413bf8026.getBlockState(local4_2_m95c6026413bf8026.above()).is(BlockTags.SNAPS_GOAT_HORN);
   }

   protected boolean canStillUse(ServerLevel arg0_m1739645843a8181a, Goat arg1_m1739645843a8181a, long arg2_m1739645843a8181a) {
      return arg1_m1739645843a8181a.getBrain().hasMemoryValue(MemoryModuleType.RAM_TARGET);
   }

   protected void start(ServerLevel arg0_m9c1a57caeb368b1f, Goat arg1_m9c1a57caeb368b1f, long arg2_m9c1a57caeb368b1f) {
      BlockPos local5_1_m9c1a57caeb368b1f = arg1_m9c1a57caeb368b1f.blockPosition();
      Brain<?> local6_2_m9c1a57caeb368b1f = arg1_m9c1a57caeb368b1f.getBrain();
      Vec3 local7_3_m9c1a57caeb368b1f = local6_2_m9c1a57caeb368b1f.getMemory(MemoryModuleType.RAM_TARGET).get();
      this.ramDirection = new Vec3(
            local5_1_m9c1a57caeb368b1f.getX() - local7_3_m9c1a57caeb368b1f.x(), 0.0, local5_1_m9c1a57caeb368b1f.getZ() - local7_3_m9c1a57caeb368b1f.z()
         )
         .normalize();
      local6_2_m9c1a57caeb368b1f.setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(local7_3_m9c1a57caeb368b1f, this.speed, 0));
   }
}
