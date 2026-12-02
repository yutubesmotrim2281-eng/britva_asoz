package net.minecraft.world.item.enchantment.effects;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public record SummonEntityEffect(HolderSet<EntityType<?>> entityTypes, boolean joinTeam) implements EnchantmentEntityEffect {
   public static final MapCodec<SummonEntityEffect> CODEC = RecordCodecBuilder.mapCodec(
      arg0_mebda596f3042cad0 -> arg0_mebda596f3042cad0.group(
            RegistryCodecs.homogeneousList(Registries.ENTITY_TYPE).fieldOf("entity").forGetter(SummonEntityEffect::entityTypes),
            Codec.BOOL.optionalFieldOf("join_team", false).forGetter(SummonEntityEffect::joinTeam)
         )
         .apply(arg0_mebda596f3042cad0, SummonEntityEffect::new)
   );

   @Override
   public void apply(
      ServerLevel arg0_mf700c1e051f79101,
      int arg1_mf700c1e051f79101,
      EnchantedItemInUse arg2_mf700c1e051f79101,
      Entity arg3_mf700c1e051f79101,
      Vec3 arg4_mf700c1e051f79101
   ) {
      BlockPos local6_1_mf700c1e051f79101 = BlockPos.containing(arg4_mf700c1e051f79101);
      if (Level.isInSpawnableBounds(local6_1_mf700c1e051f79101)) {
         Optional<Holder<EntityType<?>>> local7_2_mf700c1e051f79101 = this.entityTypes().getRandomElement(arg0_mf700c1e051f79101.getRandom());
         if (!local7_2_mf700c1e051f79101.isEmpty()) {
            Entity local8_3_mf700c1e051f79101 = local7_2_mf700c1e051f79101.get()
               .value()
               .spawn(arg0_mf700c1e051f79101, local6_1_mf700c1e051f79101, EntitySpawnReason.TRIGGERED);
            if (local8_3_mf700c1e051f79101 != null) {
               if (local8_3_mf700c1e051f79101 instanceof LightningBolt local9_4_mf700c1e051f79101
                  && arg2_mf700c1e051f79101.owner() instanceof ServerPlayer local10_5_mf700c1e051f79101) {
                  local9_4_mf700c1e051f79101.setCause(local10_5_mf700c1e051f79101);
               }

               if (this.joinTeam && arg3_mf700c1e051f79101.getTeam() != null) {
                  arg0_mf700c1e051f79101.getScoreboard().addPlayerToTeam(local8_3_mf700c1e051f79101.getScoreboardName(), arg3_mf700c1e051f79101.getTeam());
               }

               local8_3_mf700c1e051f79101.moveTo(
                  arg4_mf700c1e051f79101.x,
                  arg4_mf700c1e051f79101.y,
                  arg4_mf700c1e051f79101.z,
                  local8_3_mf700c1e051f79101.getYRot(),
                  local8_3_mf700c1e051f79101.getXRot()
               );
            }
         }
      }
   }

   @Override
   public MapCodec<SummonEntityEffect> codec() {
      return CODEC;
   }
}
