package net.minecraft.world.item.enchantment.effects;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import java.util.function.Function;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.phys.Vec3;

public interface EnchantmentLocationBasedEffect {
   Codec<EnchantmentLocationBasedEffect> CODEC = BuiltInRegistries.ENCHANTMENT_LOCATION_BASED_EFFECT_TYPE
      .byNameCodec()
      .dispatch(EnchantmentLocationBasedEffect::codec, Function.identity());

   void onChangedBlock(ServerLevel var1, int var2, EnchantedItemInUse var3, Entity var4, Vec3 var5, boolean var6);

   default void onDeactivated(EnchantedItemInUse arg0_m5251d480cd5e5236, Entity arg1_m5251d480cd5e5236, Vec3 arg2_m5251d480cd5e5236, int arg3_m5251d480cd5e5236) {
   }

   MapCodec<? extends EnchantmentLocationBasedEffect> codec();

   static MapCodec<? extends EnchantmentLocationBasedEffect> bootstrap(Registry<MapCodec<? extends EnchantmentLocationBasedEffect>> arg0_md0e0580e787c47db) {
      Registry.register(arg0_md0e0580e787c47db, "all_of", AllOf.LocationBasedEffects.CODEC);
      Registry.register(arg0_md0e0580e787c47db, "apply_mob_effect", ApplyMobEffect.CODEC);
      Registry.register(arg0_md0e0580e787c47db, "attribute", EnchantmentAttributeEffect.CODEC);
      Registry.register(arg0_md0e0580e787c47db, "change_item_damage", ChangeItemDamage.CODEC);
      Registry.register(arg0_md0e0580e787c47db, "damage_entity", DamageEntity.CODEC);
      Registry.register(arg0_md0e0580e787c47db, "explode", ExplodeEffect.CODEC);
      Registry.register(arg0_md0e0580e787c47db, "ignite", Ignite.CODEC);
      Registry.register(arg0_md0e0580e787c47db, "play_sound", PlaySoundEffect.CODEC);
      Registry.register(arg0_md0e0580e787c47db, "replace_block", ReplaceBlock.CODEC);
      Registry.register(arg0_md0e0580e787c47db, "replace_disk", ReplaceDisk.CODEC);
      Registry.register(arg0_md0e0580e787c47db, "run_function", RunFunction.CODEC);
      Registry.register(arg0_md0e0580e787c47db, "set_block_properties", SetBlockProperties.CODEC);
      Registry.register(arg0_md0e0580e787c47db, "spawn_particles", SpawnParticlesEffect.CODEC);
      return Registry.register(arg0_md0e0580e787c47db, "summon_entity", SummonEntityEffect.CODEC);
   }
}
