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

public interface EnchantmentEntityEffect extends EnchantmentLocationBasedEffect {
   Codec<EnchantmentEntityEffect> CODEC = BuiltInRegistries.ENCHANTMENT_ENTITY_EFFECT_TYPE
      .byNameCodec()
      .dispatch(EnchantmentEntityEffect::codec, Function.identity());

   @Override
   MapCodec<? extends EnchantmentEntityEffect> codec();

   void apply(ServerLevel var1, int var2, EnchantedItemInUse var3, Entity var4, Vec3 var5);

   @Override
   default void onChangedBlock(
      ServerLevel arg0_mea7cc8ac185d717f,
      int arg1_mea7cc8ac185d717f,
      EnchantedItemInUse arg2_mea7cc8ac185d717f,
      Entity arg3_mea7cc8ac185d717f,
      Vec3 arg4_mea7cc8ac185d717f,
      boolean arg5_mea7cc8ac185d717f
   ) {
      this.apply(arg0_mea7cc8ac185d717f, arg1_mea7cc8ac185d717f, arg2_mea7cc8ac185d717f, arg3_mea7cc8ac185d717f, arg4_mea7cc8ac185d717f);
   }

   static MapCodec<? extends EnchantmentEntityEffect> bootstrap(Registry<MapCodec<? extends EnchantmentEntityEffect>> arg0_m55ffdd676b955758) {
      Registry.register(arg0_m55ffdd676b955758, "all_of", AllOf.EntityEffects.CODEC);
      Registry.register(arg0_m55ffdd676b955758, "apply_mob_effect", ApplyMobEffect.CODEC);
      Registry.register(arg0_m55ffdd676b955758, "change_item_damage", ChangeItemDamage.CODEC);
      Registry.register(arg0_m55ffdd676b955758, "damage_entity", DamageEntity.CODEC);
      Registry.register(arg0_m55ffdd676b955758, "explode", ExplodeEffect.CODEC);
      Registry.register(arg0_m55ffdd676b955758, "ignite", Ignite.CODEC);
      Registry.register(arg0_m55ffdd676b955758, "play_sound", PlaySoundEffect.CODEC);
      Registry.register(arg0_m55ffdd676b955758, "replace_block", ReplaceBlock.CODEC);
      Registry.register(arg0_m55ffdd676b955758, "replace_disk", ReplaceDisk.CODEC);
      Registry.register(arg0_m55ffdd676b955758, "run_function", RunFunction.CODEC);
      Registry.register(arg0_m55ffdd676b955758, "set_block_properties", SetBlockProperties.CODEC);
      Registry.register(arg0_m55ffdd676b955758, "spawn_particles", SpawnParticlesEffect.CODEC);
      return Registry.register(arg0_m55ffdd676b955758, "summon_entity", SummonEntityEffect.CODEC);
   }
}
