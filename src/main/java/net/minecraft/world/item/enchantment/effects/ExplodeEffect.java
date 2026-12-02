package net.minecraft.world.item.enchantment.effects;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.SimpleExplosionDamageCalculator;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.Vec3;

public record ExplodeEffect(
   boolean attributeToUser,
   Optional<Holder<DamageType>> damageType,
   Optional<LevelBasedValue> knockbackMultiplier,
   Optional<HolderSet<Block>> immuneBlocks,
   Vec3 offset,
   LevelBasedValue radius,
   boolean createFire,
   Level.ExplosionInteraction blockInteraction,
   ParticleOptions smallParticle,
   ParticleOptions largeParticle,
   Holder<SoundEvent> sound
) implements EnchantmentEntityEffect {
   public static final MapCodec<ExplodeEffect> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m2de9306635fbb8e1 -> arg0_m2de9306635fbb8e1.group(
            Codec.BOOL.optionalFieldOf("attribute_to_user", false).forGetter(ExplodeEffect::attributeToUser),
            DamageType.CODEC.optionalFieldOf("damage_type").forGetter(ExplodeEffect::damageType),
            LevelBasedValue.CODEC.optionalFieldOf("knockback_multiplier").forGetter(ExplodeEffect::knockbackMultiplier),
            RegistryCodecs.homogeneousList(Registries.BLOCK).optionalFieldOf("immune_blocks").forGetter(ExplodeEffect::immuneBlocks),
            Vec3.CODEC.optionalFieldOf("offset", Vec3.ZERO).forGetter(ExplodeEffect::offset),
            LevelBasedValue.CODEC.fieldOf("radius").forGetter(ExplodeEffect::radius),
            Codec.BOOL.optionalFieldOf("create_fire", false).forGetter(ExplodeEffect::createFire),
            Level.ExplosionInteraction.CODEC.fieldOf("block_interaction").forGetter(ExplodeEffect::blockInteraction),
            ParticleTypes.CODEC.fieldOf("small_particle").forGetter(ExplodeEffect::smallParticle),
            ParticleTypes.CODEC.fieldOf("large_particle").forGetter(ExplodeEffect::largeParticle),
            SoundEvent.CODEC.fieldOf("sound").forGetter(ExplodeEffect::sound)
         )
         .apply(arg0_m2de9306635fbb8e1, ExplodeEffect::new)
   );

   @Override
   public MapCodec<ExplodeEffect> codec() {
      return CODEC;
   }

   @Override
   public void apply(
      ServerLevel arg0_mf8b647fd0e9c4555,
      int arg1_mf8b647fd0e9c4555,
      EnchantedItemInUse arg2_mf8b647fd0e9c4555,
      Entity arg3_mf8b647fd0e9c4555,
      Vec3 arg4_mf8b647fd0e9c4555
   ) {
      Vec3 local6_1_mf8b647fd0e9c4555 = arg4_mf8b647fd0e9c4555.add(this.offset);
      arg0_mf8b647fd0e9c4555.explode(
         this.attributeToUser ? arg3_mf8b647fd0e9c4555 : null,
         this.getDamageSource(arg3_mf8b647fd0e9c4555, local6_1_mf8b647fd0e9c4555),
         new SimpleExplosionDamageCalculator(
            this.blockInteraction != Level.ExplosionInteraction.NONE,
            this.damageType.isPresent(),
            this.knockbackMultiplier.map(arg1_mad264a9d5d68cc93 -> arg1_mad264a9d5d68cc93.calculate(arg1_mf8b647fd0e9c4555)),
            this.immuneBlocks
         ),
         local6_1_mf8b647fd0e9c4555.x(),
         local6_1_mf8b647fd0e9c4555.y(),
         local6_1_mf8b647fd0e9c4555.z(),
         Math.max(this.radius.calculate(arg1_mf8b647fd0e9c4555), 0.0F),
         this.createFire,
         this.blockInteraction,
         this.smallParticle,
         this.largeParticle,
         this.sound
      );
   }

   @Nullable
   private DamageSource getDamageSource(Entity arg0_me8192936366bfcae, Vec3 arg1_me8192936366bfcae) {
      if (this.damageType.isEmpty()) {
         return null;
      } else {
         return this.attributeToUser
            ? new DamageSource(this.damageType.get(), arg0_me8192936366bfcae)
            : new DamageSource(this.damageType.get(), arg1_me8192936366bfcae);
      }
   }
}
