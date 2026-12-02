package net.minecraft.world.level.block.entity.vault;

import com.google.common.annotations.VisibleForTesting;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.VaultBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;

public class VaultBlockEntity extends BlockEntity {
   private static final Logger LOGGER = LogUtils.getLogger();
   private final VaultServerData serverData = new VaultServerData();
   private final VaultSharedData sharedData = new VaultSharedData();
   private final VaultClientData clientData = new VaultClientData();
   private VaultConfig config = VaultConfig.DEFAULT;

   @VisibleForTesting
   public void setConfig(VaultConfig var1) {
      this.config = var1;
   }

   @Override
   protected void loadAdditional(CompoundTag var1, HolderLookup.Provider var2) {
      super.loadAdditional(var1, var2);
      net.minecraft.resources.RegistryOps<net.minecraft.nbt.Tag> var3 = var2.createSerializationContext(NbtOps.INSTANCE);
      if (var1.contains("server_data")) {
         VaultServerData.CODEC.parse(var3, var1.get("server_data")).resultOrPartial(LOGGER::error).ifPresent(this.serverData::set);
      }

      if (var1.contains("config")) {
         VaultConfig.CODEC.parse(var3, var1.get("config")).resultOrPartial(LOGGER::error).ifPresent(var1x -> this.config = var1x);
      }

      if (var1.contains("shared_data")) {
         VaultSharedData.CODEC.parse(var3, var1.get("shared_data")).resultOrPartial(LOGGER::error).ifPresent(this.sharedData::set);
      }
   }

   @Nullable
   public VaultServerData getServerData() {
      return this.level != null && !this.level.isClientSide ? this.serverData : null;
   }

   public VaultSharedData getSharedData() {
      return this.sharedData;
   }

   public VaultClientData getClientData() {
      return this.clientData;
   }

   @Override
   protected void saveAdditional(CompoundTag var1, HolderLookup.Provider var2) {
      super.saveAdditional(var1, var2);
      var1.put("config", encode(VaultConfig.CODEC, this.config, var2));
      var1.put("shared_data", encode(VaultSharedData.CODEC, this.sharedData, var2));
      var1.put("server_data", encode(VaultServerData.CODEC, this.serverData, var2));
   }

   public VaultConfig getConfig() {
      return this.config;
   }

   private static <T> Tag encode(Codec<T> var0, T var1, HolderLookup.Provider var2) {
      return var0.encodeStart(var2.createSerializationContext(NbtOps.INSTANCE), var1).getOrThrow();
   }

   public VaultBlockEntity(BlockPos var1, BlockState var2) {
      super(BlockEntityType.VAULT, var1, var2);
   }

   @Override
   public CompoundTag getUpdateTag(HolderLookup.Provider var1) {
      return Util.make(new CompoundTag(), var2 -> var2.put("shared_data", encode(VaultSharedData.CODEC, this.sharedData, var1)));
   }

   @Nullable
   @Override
   public Packet<ClientGamePacketListener> getUpdatePacket() {
      return ClientboundBlockEntityDataPacket.create(this);
   }

   public static final class Client {
      private static final int PARTICLE_TICK_RATE = 20;
      private static final float IDLE_PARTICLE_CHANCE = 0.5F;
      private static final float AMBIENT_SOUND_CHANCE = 0.02F;
      private static final int ACTIVATION_PARTICLE_COUNT = 20;
      private static final int DEACTIVATION_PARTICLE_COUNT = 20;

      private static void emitConnectionParticlesForNearbyPlayers(
         Level arg0_maaa9a7c2c2216413, BlockPos arg1_maaa9a7c2c2216413, BlockState arg2_maaa9a7c2c2216413, VaultSharedData arg3_maaa9a7c2c2216413
      ) {
         Set<UUID> local4_1_maaa9a7c2c2216413 = arg3_maaa9a7c2c2216413.getConnectedPlayers();
         if (!local4_1_maaa9a7c2c2216413.isEmpty()) {
            Vec3 local5_2_maaa9a7c2c2216413 = keyholePos(arg1_maaa9a7c2c2216413, arg2_maaa9a7c2c2216413.getValue(VaultBlock.FACING));

            for (UUID local7_4_maaa9a7c2c2216413 : local4_1_maaa9a7c2c2216413) {
               Player local8_5_maaa9a7c2c2216413 = arg0_maaa9a7c2c2216413.getPlayerByUUID(local7_4_maaa9a7c2c2216413);
               if (local8_5_maaa9a7c2c2216413 != null && isWithinConnectionRange(arg1_maaa9a7c2c2216413, arg3_maaa9a7c2c2216413, local8_5_maaa9a7c2c2216413)) {
                  emitConnectionParticlesForPlayer(arg0_maaa9a7c2c2216413, local5_2_maaa9a7c2c2216413, local8_5_maaa9a7c2c2216413);
               }
            }
         }
      }

      public static void emitActivationParticles(
         Level arg0_me0dd3c256ca0c8e8,
         BlockPos arg1_me0dd3c256ca0c8e8,
         BlockState arg2_me0dd3c256ca0c8e8,
         VaultSharedData arg3_me0dd3c256ca0c8e8,
         ParticleOptions arg4_me0dd3c256ca0c8e8
      ) {
         emitConnectionParticlesForNearbyPlayers(arg0_me0dd3c256ca0c8e8, arg1_me0dd3c256ca0c8e8, arg2_me0dd3c256ca0c8e8, arg3_me0dd3c256ca0c8e8);
         RandomSource local5_1_me0dd3c256ca0c8e8 = arg0_me0dd3c256ca0c8e8.random;

         for (int local6_2_me0dd3c256ca0c8e8 = 0; local6_2_me0dd3c256ca0c8e8 < 20; local6_2_me0dd3c256ca0c8e8++) {
            Vec3 local7_3_me0dd3c256ca0c8e8 = randomPosInsideCage(arg1_me0dd3c256ca0c8e8, local5_1_me0dd3c256ca0c8e8);
            arg0_me0dd3c256ca0c8e8.addParticle(
               ParticleTypes.SMOKE, local7_3_me0dd3c256ca0c8e8.x(), local7_3_me0dd3c256ca0c8e8.y(), local7_3_me0dd3c256ca0c8e8.z(), 0.0, 0.0, 0.0
            );
            arg0_me0dd3c256ca0c8e8.addParticle(
               arg4_me0dd3c256ca0c8e8, local7_3_me0dd3c256ca0c8e8.x(), local7_3_me0dd3c256ca0c8e8.y(), local7_3_me0dd3c256ca0c8e8.z(), 0.0, 0.0, 0.0
            );
         }
      }

      private static void emitConnectionParticlesForPlayer(Level arg0_m6ec60f45404d1878, Vec3 arg1_m6ec60f45404d1878, Player arg2_m6ec60f45404d1878) {
         RandomSource local3_1_m6ec60f45404d1878 = arg0_m6ec60f45404d1878.random;
         Vec3 local4_2_m6ec60f45404d1878 = arg1_m6ec60f45404d1878.vectorTo(
            arg2_m6ec60f45404d1878.position().add(0.0, arg2_m6ec60f45404d1878.getBbHeight() / 2.0F, 0.0)
         );
         int local5_3_m6ec60f45404d1878 = Mth.nextInt(local3_1_m6ec60f45404d1878, 2, 5);

         for (int local6_4_m6ec60f45404d1878 = 0; local6_4_m6ec60f45404d1878 < local5_3_m6ec60f45404d1878; local6_4_m6ec60f45404d1878++) {
            Vec3 local7_5_m6ec60f45404d1878 = local4_2_m6ec60f45404d1878.offsetRandom(local3_1_m6ec60f45404d1878, 1.0F);
            arg0_m6ec60f45404d1878.addParticle(
               ParticleTypes.VAULT_CONNECTION,
               arg1_m6ec60f45404d1878.x(),
               arg1_m6ec60f45404d1878.y(),
               arg1_m6ec60f45404d1878.z(),
               local7_5_m6ec60f45404d1878.x(),
               local7_5_m6ec60f45404d1878.y(),
               local7_5_m6ec60f45404d1878.z()
            );
         }
      }

      public static void emitDeactivationParticles(Level arg0_m13d6634315f7b3cf, BlockPos arg1_m13d6634315f7b3cf, ParticleOptions arg2_m13d6634315f7b3cf) {
         RandomSource local3_1_m13d6634315f7b3cf = arg0_m13d6634315f7b3cf.random;

         for (int local4_2_m13d6634315f7b3cf = 0; local4_2_m13d6634315f7b3cf < 20; local4_2_m13d6634315f7b3cf++) {
            Vec3 local5_3_m13d6634315f7b3cf = randomPosCenterOfCage(arg1_m13d6634315f7b3cf, local3_1_m13d6634315f7b3cf);
            Vec3 local6_4_m13d6634315f7b3cf = new Vec3(
               local3_1_m13d6634315f7b3cf.nextGaussian() * 0.02,
               local3_1_m13d6634315f7b3cf.nextGaussian() * 0.02,
               local3_1_m13d6634315f7b3cf.nextGaussian() * 0.02
            );
            arg0_m13d6634315f7b3cf.addParticle(
               arg2_m13d6634315f7b3cf,
               local5_3_m13d6634315f7b3cf.x(),
               local5_3_m13d6634315f7b3cf.y(),
               local5_3_m13d6634315f7b3cf.z(),
               local6_4_m13d6634315f7b3cf.x(),
               local6_4_m13d6634315f7b3cf.y(),
               local6_4_m13d6634315f7b3cf.z()
            );
         }
      }

      public static boolean shouldDisplayActiveEffects(VaultSharedData arg0_m6b0dae7b20b6acc4) {
         return arg0_m6b0dae7b20b6acc4.hasDisplayItem();
      }

      private static Vec3 keyholePos(BlockPos arg0_m2ea4738503bb2049, Direction arg1_m2ea4738503bb2049) {
         return Vec3.atBottomCenterOf(arg0_m2ea4738503bb2049).add(arg1_m2ea4738503bb2049.getStepX() * 0.5, 1.75, arg1_m2ea4738503bb2049.getStepZ() * 0.5);
      }

      private static Vec3 randomPosCenterOfCage(BlockPos arg0_m86b55e056244ef22, RandomSource arg1_m86b55e056244ef22) {
         return Vec3.atLowerCornerOf(arg0_m86b55e056244ef22)
            .add(
               Mth.nextDouble(arg1_m86b55e056244ef22, 0.4, 0.6),
               Mth.nextDouble(arg1_m86b55e056244ef22, 0.4, 0.6),
               Mth.nextDouble(arg1_m86b55e056244ef22, 0.4, 0.6)
            );
      }

      private static boolean isWithinConnectionRange(BlockPos arg0_m7f38e0f36c345c85, VaultSharedData arg1_m7f38e0f36c345c85, Player arg2_m7f38e0f36c345c85) {
         return arg2_m7f38e0f36c345c85.blockPosition().distSqr(arg0_m7f38e0f36c345c85) <= Mth.square(arg1_m7f38e0f36c345c85.connectedParticlesRange());
      }

      private static Vec3 randomPosInsideCage(BlockPos arg0_m084191b8d087a5ff, RandomSource arg1_m084191b8d087a5ff) {
         return Vec3.atLowerCornerOf(arg0_m084191b8d087a5ff)
            .add(
               Mth.nextDouble(arg1_m084191b8d087a5ff, 0.1, 0.9),
               Mth.nextDouble(arg1_m084191b8d087a5ff, 0.25, 0.75),
               Mth.nextDouble(arg1_m084191b8d087a5ff, 0.1, 0.9)
            );
      }

      private static void emitIdleParticles(
         Level arg0_m17ca8f760c95acbc, BlockPos arg1_m17ca8f760c95acbc, VaultSharedData arg2_m17ca8f760c95acbc, ParticleOptions arg3_m17ca8f760c95acbc
      ) {
         RandomSource local4_1_m17ca8f760c95acbc = arg0_m17ca8f760c95acbc.getRandom();
         if (local4_1_m17ca8f760c95acbc.nextFloat() <= 0.5F) {
            Vec3 local5_2_m17ca8f760c95acbc = randomPosInsideCage(arg1_m17ca8f760c95acbc, local4_1_m17ca8f760c95acbc);
            arg0_m17ca8f760c95acbc.addParticle(
               ParticleTypes.SMOKE, local5_2_m17ca8f760c95acbc.x(), local5_2_m17ca8f760c95acbc.y(), local5_2_m17ca8f760c95acbc.z(), 0.0, 0.0, 0.0
            );
            if (shouldDisplayActiveEffects(arg2_m17ca8f760c95acbc)) {
               arg0_m17ca8f760c95acbc.addParticle(
                  arg3_m17ca8f760c95acbc, local5_2_m17ca8f760c95acbc.x(), local5_2_m17ca8f760c95acbc.y(), local5_2_m17ca8f760c95acbc.z(), 0.0, 0.0, 0.0
               );
            }
         }
      }

      public static void tick(
         Level arg0_ma5644542baf12afd,
         BlockPos arg1_ma5644542baf12afd,
         BlockState arg2_ma5644542baf12afd,
         VaultClientData arg3_ma5644542baf12afd,
         VaultSharedData arg4_ma5644542baf12afd
      ) {
         arg3_ma5644542baf12afd.updateDisplayItemSpin();
         if (arg0_ma5644542baf12afd.getGameTime() % 20L == 0L) {
            emitConnectionParticlesForNearbyPlayers(arg0_ma5644542baf12afd, arg1_ma5644542baf12afd, arg2_ma5644542baf12afd, arg4_ma5644542baf12afd);
         }

         emitIdleParticles(
            arg0_ma5644542baf12afd,
            arg1_ma5644542baf12afd,
            arg4_ma5644542baf12afd,
            arg2_ma5644542baf12afd.getValue(VaultBlock.OMINOUS) ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.SMALL_FLAME
         );
         playIdleSounds(arg0_ma5644542baf12afd, arg1_ma5644542baf12afd, arg4_ma5644542baf12afd);
      }

      private static void playIdleSounds(Level arg0_md4f96914e3246819, BlockPos arg1_md4f96914e3246819, VaultSharedData arg2_md4f96914e3246819) {
         if (shouldDisplayActiveEffects(arg2_md4f96914e3246819)) {
            RandomSource local3_1_md4f96914e3246819 = arg0_md4f96914e3246819.getRandom();
            if (local3_1_md4f96914e3246819.nextFloat() <= 0.02F) {
               arg0_md4f96914e3246819.playLocalSound(
                  arg1_md4f96914e3246819,
                  SoundEvents.VAULT_AMBIENT,
                  SoundSource.BLOCKS,
                  local3_1_md4f96914e3246819.nextFloat() * 0.25F + 0.75F,
                  local3_1_md4f96914e3246819.nextFloat() + 0.5F,
                  false
               );
            }
         }
      }
   }

   public static final class Server {
      private static final int UNLOCKING_DELAY_TICKS = 14;
      private static final int DISPLAY_CYCLE_TICK_RATE = 20;
      private static final int INSERT_FAIL_SOUND_BUFFER_TICKS = 15;

      static void setVaultState(
         ServerLevel arg0_m1f1c55b24f01c7b4,
         BlockPos arg1_m1f1c55b24f01c7b4,
         BlockState arg2_m1f1c55b24f01c7b4,
         BlockState arg3_m1f1c55b24f01c7b4,
         VaultConfig arg4_m1f1c55b24f01c7b4,
         VaultSharedData arg5_m1f1c55b24f01c7b4
      ) {
         VaultState local6_1_m1f1c55b24f01c7b4 = arg2_m1f1c55b24f01c7b4.getValue(VaultBlock.STATE);
         VaultState local7_2_m1f1c55b24f01c7b4 = arg3_m1f1c55b24f01c7b4.getValue(VaultBlock.STATE);
         arg0_m1f1c55b24f01c7b4.setBlock(arg1_m1f1c55b24f01c7b4, arg3_m1f1c55b24f01c7b4, 3);
         local6_1_m1f1c55b24f01c7b4.onTransition(
            arg0_m1f1c55b24f01c7b4,
            arg1_m1f1c55b24f01c7b4,
            local7_2_m1f1c55b24f01c7b4,
            arg4_m1f1c55b24f01c7b4,
            arg5_m1f1c55b24f01c7b4,
            arg3_m1f1c55b24f01c7b4.getValue(VaultBlock.OMINOUS)
         );
      }

      private static boolean shouldCycleDisplayItem(long arg0_mc863db13bda0afbd, VaultState arg1_mc863db13bda0afbd) {
         return arg0_mc863db13bda0afbd % 20L == 0L && arg1_mc863db13bda0afbd == VaultState.ACTIVE;
      }

      private static boolean canEjectReward(VaultConfig arg0_ma40f89cb94824ee6, VaultState arg1_ma40f89cb94824ee6) {
         return !arg0_ma40f89cb94824ee6.keyItem().isEmpty() && arg1_ma40f89cb94824ee6 != VaultState.INACTIVE;
      }

      private static void unlock(
         ServerLevel arg0_m70ba4eb86f18446b,
         BlockState arg1_m70ba4eb86f18446b,
         BlockPos arg2_m70ba4eb86f18446b,
         VaultConfig arg3_m70ba4eb86f18446b,
         VaultServerData arg4_m70ba4eb86f18446b,
         VaultSharedData arg5_m70ba4eb86f18446b,
         List<ItemStack> arg6_m70ba4eb86f18446b
      ) {
         arg4_m70ba4eb86f18446b.setItemsToEject(arg6_m70ba4eb86f18446b);
         arg5_m70ba4eb86f18446b.setDisplayItem(arg4_m70ba4eb86f18446b.getNextItemToEject());
         arg4_m70ba4eb86f18446b.pauseStateUpdatingUntil(arg0_m70ba4eb86f18446b.getGameTime() + 14L);
         setVaultState(
            arg0_m70ba4eb86f18446b,
            arg2_m70ba4eb86f18446b,
            arg1_m70ba4eb86f18446b,
            arg1_m70ba4eb86f18446b.setValue(VaultBlock.STATE, VaultState.UNLOCKING),
            arg3_m70ba4eb86f18446b,
            arg5_m70ba4eb86f18446b
         );
      }

      private static boolean isValidToInsert(VaultConfig arg0_me462ff66142dcb1b, ItemStack arg1_me462ff66142dcb1b) {
         return ItemStack.isSameItemSameComponents(arg1_me462ff66142dcb1b, arg0_me462ff66142dcb1b.keyItem())
            && arg1_me462ff66142dcb1b.getCount() >= arg0_me462ff66142dcb1b.keyItem().getCount();
      }

      static void cycleDisplayItemFromLootTable(
         ServerLevel arg0_md1ebee6f2e477b2c,
         VaultState arg1_md1ebee6f2e477b2c,
         VaultConfig arg2_md1ebee6f2e477b2c,
         VaultSharedData arg3_md1ebee6f2e477b2c,
         BlockPos arg4_md1ebee6f2e477b2c
      ) {
         if (!canEjectReward(arg2_md1ebee6f2e477b2c, arg1_md1ebee6f2e477b2c)) {
            arg3_md1ebee6f2e477b2c.setDisplayItem(ItemStack.EMPTY);
         } else {
            ItemStack local5_2_md1ebee6f2e477b2c = getRandomDisplayItemFromLootTable(
               arg0_md1ebee6f2e477b2c, arg4_md1ebee6f2e477b2c, arg2_md1ebee6f2e477b2c.overrideLootTableToDisplay().orElse(arg2_md1ebee6f2e477b2c.lootTable())
            );
            arg3_md1ebee6f2e477b2c.setDisplayItem(local5_2_md1ebee6f2e477b2c);
         }
      }

      private static void playInsertFailSound(
         ServerLevel arg0_m4a32d882fc798a6f, VaultServerData arg1_m4a32d882fc798a6f, BlockPos arg2_m4a32d882fc798a6f, SoundEvent arg3_m4a32d882fc798a6f
      ) {
         if (arg0_m4a32d882fc798a6f.getGameTime() >= arg1_m4a32d882fc798a6f.getLastInsertFailTimestamp() + 15L) {
            arg0_m4a32d882fc798a6f.playSound(null, arg2_m4a32d882fc798a6f, arg3_m4a32d882fc798a6f, SoundSource.BLOCKS);
            arg1_m4a32d882fc798a6f.setLastInsertFailTimestamp(arg0_m4a32d882fc798a6f.getGameTime());
         }
      }

      public static void tryInsertKey(
         ServerLevel arg0_mc769ed883f37613f,
         BlockPos arg1_mc769ed883f37613f,
         BlockState arg2_mc769ed883f37613f,
         VaultConfig arg3_mc769ed883f37613f,
         VaultServerData arg4_mc769ed883f37613f,
         VaultSharedData arg5_mc769ed883f37613f,
         Player arg6_mc769ed883f37613f,
         ItemStack arg7_mc769ed883f37613f
      ) {
         VaultState local8_1_mc769ed883f37613f = arg2_mc769ed883f37613f.getValue(VaultBlock.STATE);
         if (canEjectReward(arg3_mc769ed883f37613f, local8_1_mc769ed883f37613f)) {
            if (!isValidToInsert(arg3_mc769ed883f37613f, arg7_mc769ed883f37613f)) {
               playInsertFailSound(arg0_mc769ed883f37613f, arg4_mc769ed883f37613f, arg1_mc769ed883f37613f, SoundEvents.VAULT_INSERT_ITEM_FAIL);
            } else if (arg4_mc769ed883f37613f.hasRewardedPlayer(arg6_mc769ed883f37613f)) {
               playInsertFailSound(arg0_mc769ed883f37613f, arg4_mc769ed883f37613f, arg1_mc769ed883f37613f, SoundEvents.VAULT_REJECT_REWARDED_PLAYER);
            } else {
               List<ItemStack> local9_4_mc769ed883f37613f = resolveItemsToEject(
                  arg0_mc769ed883f37613f, arg3_mc769ed883f37613f, arg1_mc769ed883f37613f, arg6_mc769ed883f37613f, arg7_mc769ed883f37613f
               );
               if (!local9_4_mc769ed883f37613f.isEmpty()) {
                  arg6_mc769ed883f37613f.awardStat(Stats.ITEM_USED.get(arg7_mc769ed883f37613f.getItem()));
                  arg7_mc769ed883f37613f.consume(arg3_mc769ed883f37613f.keyItem().getCount(), arg6_mc769ed883f37613f);
                  unlock(
                     arg0_mc769ed883f37613f,
                     arg2_mc769ed883f37613f,
                     arg1_mc769ed883f37613f,
                     arg3_mc769ed883f37613f,
                     arg4_mc769ed883f37613f,
                     arg5_mc769ed883f37613f,
                     local9_4_mc769ed883f37613f
                  );
                  arg4_mc769ed883f37613f.addToRewardedPlayers(arg6_mc769ed883f37613f);
                  arg5_mc769ed883f37613f.updateConnectedPlayersWithinRange(
                     arg0_mc769ed883f37613f, arg1_mc769ed883f37613f, arg4_mc769ed883f37613f, arg3_mc769ed883f37613f, arg3_mc769ed883f37613f.deactivationRange()
                  );
               }
            }
         }
      }

      public static void tick(
         ServerLevel arg0_m61c7ed1414086fb2,
         BlockPos arg1_m61c7ed1414086fb2,
         BlockState arg2_m61c7ed1414086fb2,
         VaultConfig arg3_m61c7ed1414086fb2,
         VaultServerData arg4_m61c7ed1414086fb2,
         VaultSharedData arg5_m61c7ed1414086fb2
      ) {
         VaultState local6_1_m61c7ed1414086fb2 = arg2_m61c7ed1414086fb2.getValue(VaultBlock.STATE);
         if (shouldCycleDisplayItem(arg0_m61c7ed1414086fb2.getGameTime(), local6_1_m61c7ed1414086fb2)) {
            cycleDisplayItemFromLootTable(
               arg0_m61c7ed1414086fb2, local6_1_m61c7ed1414086fb2, arg3_m61c7ed1414086fb2, arg5_m61c7ed1414086fb2, arg1_m61c7ed1414086fb2
            );
         }

         BlockState local7_3_m61c7ed1414086fb2 = arg2_m61c7ed1414086fb2;
         if (arg0_m61c7ed1414086fb2.getGameTime() >= arg4_m61c7ed1414086fb2.stateUpdatingResumesAt()) {
            local7_3_m61c7ed1414086fb2 = arg2_m61c7ed1414086fb2.setValue(
               VaultBlock.STATE,
               local6_1_m61c7ed1414086fb2.tickAndGetNext(
                  arg0_m61c7ed1414086fb2, arg1_m61c7ed1414086fb2, arg3_m61c7ed1414086fb2, arg4_m61c7ed1414086fb2, arg5_m61c7ed1414086fb2
               )
            );
            if (!arg2_m61c7ed1414086fb2.equals(local7_3_m61c7ed1414086fb2)) {
               setVaultState(
                  arg0_m61c7ed1414086fb2,
                  arg1_m61c7ed1414086fb2,
                  arg2_m61c7ed1414086fb2,
                  local7_3_m61c7ed1414086fb2,
                  arg3_m61c7ed1414086fb2,
                  arg5_m61c7ed1414086fb2
               );
            }
         }

         if (arg4_m61c7ed1414086fb2.isDirty || arg5_m61c7ed1414086fb2.isDirty) {
            VaultBlockEntity.setChanged(arg0_m61c7ed1414086fb2, arg1_m61c7ed1414086fb2, arg2_m61c7ed1414086fb2);
            if (arg5_m61c7ed1414086fb2.isDirty) {
               arg0_m61c7ed1414086fb2.sendBlockUpdated(arg1_m61c7ed1414086fb2, arg2_m61c7ed1414086fb2, local7_3_m61c7ed1414086fb2, 2);
            }

            arg4_m61c7ed1414086fb2.isDirty = false;
            arg5_m61c7ed1414086fb2.isDirty = false;
         }
      }

      private static List<ItemStack> resolveItemsToEject(
         ServerLevel arg0_m5d7d218fa4fb8cec,
         VaultConfig arg1_m5d7d218fa4fb8cec,
         BlockPos arg2_m5d7d218fa4fb8cec,
         Player arg3_m5d7d218fa4fb8cec,
         ItemStack arg4_m5d7d218fa4fb8cec
      ) {
         LootTable local5_1_m5d7d218fa4fb8cec = arg0_m5d7d218fa4fb8cec.getServer().reloadableRegistries().getLootTable(arg1_m5d7d218fa4fb8cec.lootTable());
         LootParams local6_2_m5d7d218fa4fb8cec = new LootParams.Builder(arg0_m5d7d218fa4fb8cec)
            .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(arg2_m5d7d218fa4fb8cec))
            .withLuck(arg3_m5d7d218fa4fb8cec.getLuck())
            .withParameter(LootContextParams.THIS_ENTITY, arg3_m5d7d218fa4fb8cec)
            .withParameter(LootContextParams.TOOL, arg4_m5d7d218fa4fb8cec)
            .create(LootContextParamSets.VAULT);
         return local5_1_m5d7d218fa4fb8cec.getRandomItems(local6_2_m5d7d218fa4fb8cec);
      }

      private static ItemStack getRandomDisplayItemFromLootTable(
         ServerLevel arg0_mcb7f2abdc7cb597e, BlockPos arg1_mcb7f2abdc7cb597e, ResourceKey<LootTable> arg2_mcb7f2abdc7cb597e
      ) {
         LootTable local3_1_mcb7f2abdc7cb597e = arg0_mcb7f2abdc7cb597e.getServer().reloadableRegistries().getLootTable(arg2_mcb7f2abdc7cb597e);
         LootParams local4_2_mcb7f2abdc7cb597e = new LootParams.Builder(arg0_mcb7f2abdc7cb597e)
            .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(arg1_mcb7f2abdc7cb597e))
            .create(LootContextParamSets.VAULT);
         List<ItemStack> local5_3_mcb7f2abdc7cb597e = local3_1_mcb7f2abdc7cb597e.getRandomItems(local4_2_mcb7f2abdc7cb597e, arg0_mcb7f2abdc7cb597e.getRandom());
         return local5_3_mcb7f2abdc7cb597e.isEmpty() ? ItemStack.EMPTY : Util.getRandom(local5_3_mcb7f2abdc7cb597e, arg0_mcb7f2abdc7cb597e.getRandom());
      }
   }
}
