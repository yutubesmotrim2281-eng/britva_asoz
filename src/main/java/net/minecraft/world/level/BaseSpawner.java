package net.minecraft.world.level;

import com.mojang.logging.LogUtils;
import java.util.Optional;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.util.random.SimpleWeightedRandomList;
import net.minecraft.util.random.WeightedEntry;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import org.slf4j.Logger;

public abstract class BaseSpawner {
   public static final String SPAWN_DATA_TAG = "SpawnData";
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final int EVENT_SPAWN = 1;
   private int spawnDelay = 20;
   private SimpleWeightedRandomList<SpawnData> spawnPotentials = SimpleWeightedRandomList.empty();
   @Nullable
   private SpawnData nextSpawnData;
   private double spin;
   private double oSpin;
   private int minSpawnDelay = 200;
   private int maxSpawnDelay = 800;
   private int spawnCount = 4;
   @Nullable
   private Entity displayEntity;
   private int maxNearbyEntities = 6;
   private int requiredPlayerRange = 16;
   private int spawnRange = 4;

   private void delay(Level arg0_m4d7b20efb01d89df, BlockPos arg1_m4d7b20efb01d89df) {
      RandomSource local3_1_m4d7b20efb01d89df = arg0_m4d7b20efb01d89df.random;
      if (this.maxSpawnDelay <= this.minSpawnDelay) {
         this.spawnDelay = this.minSpawnDelay;
      } else {
         this.spawnDelay = this.minSpawnDelay + local3_1_m4d7b20efb01d89df.nextInt(this.maxSpawnDelay - this.minSpawnDelay);
      }

      this.spawnPotentials
         .getRandom(local3_1_m4d7b20efb01d89df)
         .ifPresent(arg2_m82aa0805f92ca3f6 -> this.setNextSpawnData(arg0_m4d7b20efb01d89df, arg1_m4d7b20efb01d89df, arg2_m82aa0805f92ca3f6.data()));
      this.broadcastEvent(arg0_m4d7b20efb01d89df, arg1_m4d7b20efb01d89df, 1);
   }

   public CompoundTag save(CompoundTag arg0_m7a66f3a0b0b7f0a3) {
      arg0_m7a66f3a0b0b7f0a3.putShort("Delay", (short)this.spawnDelay);
      arg0_m7a66f3a0b0b7f0a3.putShort("MinSpawnDelay", (short)this.minSpawnDelay);
      arg0_m7a66f3a0b0b7f0a3.putShort("MaxSpawnDelay", (short)this.maxSpawnDelay);
      arg0_m7a66f3a0b0b7f0a3.putShort("SpawnCount", (short)this.spawnCount);
      arg0_m7a66f3a0b0b7f0a3.putShort("MaxNearbyEntities", (short)this.maxNearbyEntities);
      arg0_m7a66f3a0b0b7f0a3.putShort("RequiredPlayerRange", (short)this.requiredPlayerRange);
      arg0_m7a66f3a0b0b7f0a3.putShort("SpawnRange", (short)this.spawnRange);
      if (this.nextSpawnData != null) {
         arg0_m7a66f3a0b0b7f0a3.put(
            "SpawnData",
            SpawnData.CODEC
               .encodeStart(NbtOps.INSTANCE, this.nextSpawnData)
               .getOrThrow(arg0_macccdb0a587fdfa7 -> new IllegalStateException("Invalid SpawnData: " + arg0_macccdb0a587fdfa7))
         );
      }

      arg0_m7a66f3a0b0b7f0a3.put("SpawnPotentials", SpawnData.LIST_CODEC.encodeStart(NbtOps.INSTANCE, this.spawnPotentials).getOrThrow());
      return arg0_m7a66f3a0b0b7f0a3;
   }

   private boolean isNearPlayer(Level arg0_mf369aabdd68bb4b0, BlockPos arg1_mf369aabdd68bb4b0) {
      return arg0_mf369aabdd68bb4b0.hasNearbyAlivePlayer(
         arg1_mf369aabdd68bb4b0.getX() + 0.5, arg1_mf369aabdd68bb4b0.getY() + 0.5, arg1_mf369aabdd68bb4b0.getZ() + 0.5, this.requiredPlayerRange
      );
   }

   @Nullable
   public Entity getOrCreateDisplayEntity(Level arg0_mb0bc894221b97cc9, BlockPos arg1_mb0bc894221b97cc9) {
      if (this.displayEntity == null) {
         CompoundTag local3_1_mb0bc894221b97cc9 = this.getOrCreateNextSpawnData(
               arg0_mb0bc894221b97cc9, arg0_mb0bc894221b97cc9.getRandom(), arg1_mb0bc894221b97cc9
            )
            .getEntityToSpawn();
         if (!local3_1_mb0bc894221b97cc9.contains("id", 8)) {
            return null;
         }

         this.displayEntity = EntityType.loadEntityRecursive(local3_1_mb0bc894221b97cc9, arg0_mb0bc894221b97cc9, EntitySpawnReason.SPAWNER, Function.identity());
         if (local3_1_mb0bc894221b97cc9.size() == 1 && this.displayEntity instanceof Mob) {
         }
      }

      return this.displayEntity;
   }

   public boolean onEventTriggered(Level arg0_m8b75bc416ad603e5, int arg1_m8b75bc416ad603e5) {
      if (arg1_m8b75bc416ad603e5 == 1) {
         if (arg0_m8b75bc416ad603e5.isClientSide) {
            this.spawnDelay = this.minSpawnDelay;
         }

         return true;
      } else {
         return false;
      }
   }

   public void load(@Nullable Level arg0_m54f497762eb8702e, BlockPos arg1_m54f497762eb8702e, CompoundTag arg2_m54f497762eb8702e) {
      this.spawnDelay = arg2_m54f497762eb8702e.getShort("Delay");
      boolean local4_1_m54f497762eb8702e = arg2_m54f497762eb8702e.contains("SpawnData", 10);
      if (local4_1_m54f497762eb8702e) {
         SpawnData local5_2_m54f497762eb8702e = SpawnData.CODEC
            .parse(NbtOps.INSTANCE, arg2_m54f497762eb8702e.getCompound("SpawnData"))
            .resultOrPartial(arg0_mc14aa08b70d60029 -> LOGGER.warn("Invalid SpawnData: {}", arg0_mc14aa08b70d60029))
            .orElseGet(SpawnData::new);
         this.setNextSpawnData(arg0_m54f497762eb8702e, arg1_m54f497762eb8702e, local5_2_m54f497762eb8702e);
      }

      boolean local5_4_m54f497762eb8702e = arg2_m54f497762eb8702e.contains("SpawnPotentials", 9);
      if (local5_4_m54f497762eb8702e) {
         ListTag local6_5_m54f497762eb8702e = arg2_m54f497762eb8702e.getList("SpawnPotentials", 10);
         this.spawnPotentials = SpawnData.LIST_CODEC
            .parse(NbtOps.INSTANCE, local6_5_m54f497762eb8702e)
            .resultOrPartial(arg0_mab45088e228e090a -> LOGGER.warn("Invalid SpawnPotentials list: {}", arg0_mab45088e228e090a))
            .orElseGet(SimpleWeightedRandomList::empty);
      } else {
         this.spawnPotentials = SimpleWeightedRandomList.single(this.nextSpawnData != null ? this.nextSpawnData : new SpawnData());
      }

      if (arg2_m54f497762eb8702e.contains("MinSpawnDelay", 99)) {
         this.minSpawnDelay = arg2_m54f497762eb8702e.getShort("MinSpawnDelay");
         this.maxSpawnDelay = arg2_m54f497762eb8702e.getShort("MaxSpawnDelay");
         this.spawnCount = arg2_m54f497762eb8702e.getShort("SpawnCount");
      }

      if (arg2_m54f497762eb8702e.contains("MaxNearbyEntities", 99)) {
         this.maxNearbyEntities = arg2_m54f497762eb8702e.getShort("MaxNearbyEntities");
         this.requiredPlayerRange = arg2_m54f497762eb8702e.getShort("RequiredPlayerRange");
      }

      if (arg2_m54f497762eb8702e.contains("SpawnRange", 99)) {
         this.spawnRange = arg2_m54f497762eb8702e.getShort("SpawnRange");
      }

      this.displayEntity = null;
   }

   private SpawnData getOrCreateNextSpawnData(@Nullable Level arg0_me5d7fd223b8fb0f1, RandomSource arg1_me5d7fd223b8fb0f1, BlockPos arg2_me5d7fd223b8fb0f1) {
      if (this.nextSpawnData != null) {
         return this.nextSpawnData;
      }

      this.setNextSpawnData(
         arg0_me5d7fd223b8fb0f1,
         arg2_me5d7fd223b8fb0f1,
         this.spawnPotentials.getRandom(arg1_me5d7fd223b8fb0f1).map(WeightedEntry.Wrapper::data).orElseGet(SpawnData::new)
      );
      return this.nextSpawnData;
   }

   public double getSpin() {
      return this.spin;
   }

   public abstract void broadcastEvent(Level var1, BlockPos var2, int var3);

   public void setEntityId(
      EntityType<?> arg0_m0b093c9979036dce, @Nullable Level arg1_m0b093c9979036dce, RandomSource arg2_m0b093c9979036dce, BlockPos arg3_m0b093c9979036dce
   ) {
      this.getOrCreateNextSpawnData(arg1_m0b093c9979036dce, arg2_m0b093c9979036dce, arg3_m0b093c9979036dce)
         .getEntityToSpawn()
         .putString("id", BuiltInRegistries.ENTITY_TYPE.getKey(arg0_m0b093c9979036dce).toString());
   }

   public void serverTick(ServerLevel arg0_mbb88276d5446ce07, BlockPos arg1_mbb88276d5446ce07) {
      if (this.isNearPlayer(arg0_mbb88276d5446ce07, arg1_mbb88276d5446ce07)) {
         if (this.spawnDelay == -1) {
            this.delay(arg0_mbb88276d5446ce07, arg1_mbb88276d5446ce07);
         }

         if (this.spawnDelay > 0) {
            this.spawnDelay--;
         } else {
            boolean local3_3_mbb88276d5446ce07 = false;
            RandomSource local4_4_mbb88276d5446ce07 = arg0_mbb88276d5446ce07.getRandom();
            SpawnData local5_5_mbb88276d5446ce07 = this.getOrCreateNextSpawnData(arg0_mbb88276d5446ce07, local4_4_mbb88276d5446ce07, arg1_mbb88276d5446ce07);

            for (int local6_6_mbb88276d5446ce07 = 0; local6_6_mbb88276d5446ce07 < this.spawnCount; local6_6_mbb88276d5446ce07++) {
               CompoundTag local7_7_mbb88276d5446ce07 = local5_5_mbb88276d5446ce07.getEntityToSpawn();
               Optional<EntityType<?>> local8_8_mbb88276d5446ce07 = EntityType.by(local7_7_mbb88276d5446ce07);
               if (local8_8_mbb88276d5446ce07.isEmpty()) {
                  this.delay(arg0_mbb88276d5446ce07, arg1_mbb88276d5446ce07);
                  return;
               }

               ListTag local9_10_mbb88276d5446ce07 = local7_7_mbb88276d5446ce07.getList("Pos", 6);
               int local10_11_mbb88276d5446ce07 = local9_10_mbb88276d5446ce07.size();
               double local11_14_mbb88276d5446ce07 = local10_11_mbb88276d5446ce07 >= 1
                  ? local9_10_mbb88276d5446ce07.getDouble(0)
                  : arg1_mbb88276d5446ce07.getX() + (local4_4_mbb88276d5446ce07.nextDouble() - local4_4_mbb88276d5446ce07.nextDouble()) * this.spawnRange + 0.5;
               double local13_17_mbb88276d5446ce07 = local10_11_mbb88276d5446ce07 >= 2
                  ? local9_10_mbb88276d5446ce07.getDouble(1)
                  : arg1_mbb88276d5446ce07.getY() + local4_4_mbb88276d5446ce07.nextInt(3) - 1;
               double local15_20_mbb88276d5446ce07 = local10_11_mbb88276d5446ce07 >= 3
                  ? local9_10_mbb88276d5446ce07.getDouble(2)
                  : arg1_mbb88276d5446ce07.getZ() + (local4_4_mbb88276d5446ce07.nextDouble() - local4_4_mbb88276d5446ce07.nextDouble()) * this.spawnRange + 0.5;
               if (arg0_mbb88276d5446ce07.noCollision(
                  local8_8_mbb88276d5446ce07.get().getSpawnAABB(local11_14_mbb88276d5446ce07, local13_17_mbb88276d5446ce07, local15_20_mbb88276d5446ce07)
               )) {
                  BlockPos local17_21_mbb88276d5446ce07 = BlockPos.containing(
                     local11_14_mbb88276d5446ce07, local13_17_mbb88276d5446ce07, local15_20_mbb88276d5446ce07
                  );
                  if (local5_5_mbb88276d5446ce07.getCustomSpawnRules().isPresent()) {
                     if (!local8_8_mbb88276d5446ce07.get().getCategory().isFriendly() && arg0_mbb88276d5446ce07.getDifficulty() == Difficulty.PEACEFUL) {
                        continue;
                     }

                     SpawnData.CustomSpawnRules local18_23_mbb88276d5446ce07 = local5_5_mbb88276d5446ce07.getCustomSpawnRules().get();
                     if (!local18_23_mbb88276d5446ce07.isValidPosition(local17_21_mbb88276d5446ce07, arg0_mbb88276d5446ce07)) {
                        continue;
                     }
                  } else if (!SpawnPlacements.checkSpawnRules(
                     local8_8_mbb88276d5446ce07.get(),
                     arg0_mbb88276d5446ce07,
                     EntitySpawnReason.SPAWNER,
                     local17_21_mbb88276d5446ce07,
                     arg0_mbb88276d5446ce07.getRandom()
                  )) {
                     continue;
                  }

                  Entity local18_27_mbb88276d5446ce07 = EntityType.loadEntityRecursive(
                     local7_7_mbb88276d5446ce07,
                     arg0_mbb88276d5446ce07,
                     EntitySpawnReason.SPAWNER,
                     arg3_mff3364f002540e35 -> {
                        arg3_mff3364f002540e35.moveTo(
                           local11_14_mbb88276d5446ce07,
                           local13_17_mbb88276d5446ce07,
                           local15_20_mbb88276d5446ce07,
                           arg3_mff3364f002540e35.getYRot(),
                           arg3_mff3364f002540e35.getXRot()
                        );
                        return arg3_mff3364f002540e35;
                     }
                  );
                  if (local18_27_mbb88276d5446ce07 == null) {
                     this.delay(arg0_mbb88276d5446ce07, arg1_mbb88276d5446ce07);
                     return;
                  }

                  int local19_29_mbb88276d5446ce07 = arg0_mbb88276d5446ce07.getEntities(
                        EntityTypeTest.forExactClass(local18_27_mbb88276d5446ce07.getClass()),
                        new AABB(
                              arg1_mbb88276d5446ce07.getX(),
                              arg1_mbb88276d5446ce07.getY(),
                              arg1_mbb88276d5446ce07.getZ(),
                              arg1_mbb88276d5446ce07.getX() + 1,
                              arg1_mbb88276d5446ce07.getY() + 1,
                              arg1_mbb88276d5446ce07.getZ() + 1
                           )
                           .inflate(this.spawnRange),
                        EntitySelector.NO_SPECTATORS
                     )
                     .size();
                  if (local19_29_mbb88276d5446ce07 >= this.maxNearbyEntities) {
                     this.delay(arg0_mbb88276d5446ce07, arg1_mbb88276d5446ce07);
                     return;
                  }

                  local18_27_mbb88276d5446ce07.moveTo(
                     local18_27_mbb88276d5446ce07.getX(),
                     local18_27_mbb88276d5446ce07.getY(),
                     local18_27_mbb88276d5446ce07.getZ(),
                     local4_4_mbb88276d5446ce07.nextFloat() * 360.0F,
                     0.0F
                  );
                  if (local18_27_mbb88276d5446ce07 instanceof Mob local20_31_mbb88276d5446ce07) {
                     if (local5_5_mbb88276d5446ce07.getCustomSpawnRules().isEmpty()
                           && !local20_31_mbb88276d5446ce07.checkSpawnRules(arg0_mbb88276d5446ce07, EntitySpawnReason.SPAWNER)
                        || !local20_31_mbb88276d5446ce07.checkSpawnObstruction(arg0_mbb88276d5446ce07)) {
                        continue;
                     }

                     boolean local21_36_mbb88276d5446ce07 = local5_5_mbb88276d5446ce07.getEntityToSpawn().size() == 1
                        && local5_5_mbb88276d5446ce07.getEntityToSpawn().contains("id", 8);
                     if (local21_36_mbb88276d5446ce07) {
                        ((Mob)local18_27_mbb88276d5446ce07)
                           .finalizeSpawn(
                              arg0_mbb88276d5446ce07,
                              arg0_mbb88276d5446ce07.getCurrentDifficultyAt(local18_27_mbb88276d5446ce07.blockPosition()),
                              EntitySpawnReason.SPAWNER,
                              null
                           );
                     }

                     local5_5_mbb88276d5446ce07.getEquipment().ifPresent(local20_31_mbb88276d5446ce07::equip);
                  }

                  if (!arg0_mbb88276d5446ce07.tryAddFreshEntityWithPassengers(local18_27_mbb88276d5446ce07)) {
                     this.delay(arg0_mbb88276d5446ce07, arg1_mbb88276d5446ce07);
                     return;
                  }

                  arg0_mbb88276d5446ce07.levelEvent(2004, arg1_mbb88276d5446ce07, 0);
                  arg0_mbb88276d5446ce07.gameEvent(local18_27_mbb88276d5446ce07, GameEvent.ENTITY_PLACE, local17_21_mbb88276d5446ce07);
                  if (local18_27_mbb88276d5446ce07 instanceof Mob) {
                     ((Mob)local18_27_mbb88276d5446ce07).spawnAnim();
                  }

                  local3_3_mbb88276d5446ce07 = true;
               }
            }

            if (local3_3_mbb88276d5446ce07) {
               this.delay(arg0_mbb88276d5446ce07, arg1_mbb88276d5446ce07);
            }
         }
      }
   }

   protected void setNextSpawnData(@Nullable Level arg0_me4831a10b7902a5f, BlockPos arg1_me4831a10b7902a5f, SpawnData arg2_me4831a10b7902a5f) {
      this.nextSpawnData = arg2_me4831a10b7902a5f;
   }

   public double getoSpin() {
      return this.oSpin;
   }

   public void clientTick(Level arg0_mdfde19c1c343434b, BlockPos arg1_mdfde19c1c343434b) {
      if (!this.isNearPlayer(arg0_mdfde19c1c343434b, arg1_mdfde19c1c343434b)) {
         this.oSpin = this.spin;
      } else if (this.displayEntity != null) {
         RandomSource local3_2_mdfde19c1c343434b = arg0_mdfde19c1c343434b.getRandom();
         double local4_3_mdfde19c1c343434b = arg1_mdfde19c1c343434b.getX() + local3_2_mdfde19c1c343434b.nextDouble();
         double local6_4_mdfde19c1c343434b = arg1_mdfde19c1c343434b.getY() + local3_2_mdfde19c1c343434b.nextDouble();
         double local8_5_mdfde19c1c343434b = arg1_mdfde19c1c343434b.getZ() + local3_2_mdfde19c1c343434b.nextDouble();
         arg0_mdfde19c1c343434b.addParticle(
            ParticleTypes.SMOKE, local4_3_mdfde19c1c343434b, local6_4_mdfde19c1c343434b, local8_5_mdfde19c1c343434b, 0.0, 0.0, 0.0
         );
         arg0_mdfde19c1c343434b.addParticle(
            ParticleTypes.FLAME, local4_3_mdfde19c1c343434b, local6_4_mdfde19c1c343434b, local8_5_mdfde19c1c343434b, 0.0, 0.0, 0.0
         );
         if (this.spawnDelay > 0) {
            this.spawnDelay--;
         }

         this.oSpin = this.spin;
         this.spin = (this.spin + 1000.0F / (this.spawnDelay + 200.0F)) % 360.0;
      }
   }
}
