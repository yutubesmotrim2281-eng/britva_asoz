package net.minecraft.client.renderer;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SculkChargeParticleOptions;
import net.minecraft.core.particles.ShriekParticleOption;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.ParticleUtils;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.JukeboxSong;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BrushableBlock;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.level.block.MultifaceBlock;
import net.minecraft.world.level.block.PointedDripstoneBlock;
import net.minecraft.world.level.block.SculkShriekerBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.trialspawner.TrialSpawner;
import net.minecraft.world.level.block.entity.vault.VaultBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class LevelEventHandler {
   private final Minecraft minecraft;
   private final Level level;
   private final LevelRenderer levelRenderer;
   private final Map<BlockPos, SoundInstance> playingJukeboxSongs = new HashMap<>();

   public void levelEvent(int arg0_m12aa6c99281311dd, BlockPos arg1_m12aa6c99281311dd, int arg2_m12aa6c99281311dd) {
      RandomSource local4_1_m12aa6c99281311dd = this.level.random;
      switch (arg0_m12aa6c99281311dd) {
         case 1000:
            this.level.playLocalSound(arg1_m12aa6c99281311dd, SoundEvents.DISPENSER_DISPENSE, SoundSource.BLOCKS, 1.0F, 1.0F, false);
            break;
         case 1001:
            this.level.playLocalSound(arg1_m12aa6c99281311dd, SoundEvents.DISPENSER_FAIL, SoundSource.BLOCKS, 1.0F, 1.2F, false);
            break;
         case 1002:
            this.level.playLocalSound(arg1_m12aa6c99281311dd, SoundEvents.DISPENSER_LAUNCH, SoundSource.BLOCKS, 1.0F, 1.2F, false);
            break;
         case 1004:
            this.level.playLocalSound(arg1_m12aa6c99281311dd, SoundEvents.FIREWORK_ROCKET_SHOOT, SoundSource.NEUTRAL, 1.0F, 1.2F, false);
            break;
         case 1009:
            if (arg2_m12aa6c99281311dd == 0) {
               this.level
                  .playLocalSound(
                     arg1_m12aa6c99281311dd,
                     SoundEvents.FIRE_EXTINGUISH,
                     SoundSource.BLOCKS,
                     0.5F,
                     2.6F + (local4_1_m12aa6c99281311dd.nextFloat() - local4_1_m12aa6c99281311dd.nextFloat()) * 0.8F,
                     false
                  );
            } else if (arg2_m12aa6c99281311dd == 1) {
               this.level
                  .playLocalSound(
                     arg1_m12aa6c99281311dd,
                     SoundEvents.GENERIC_EXTINGUISH_FIRE,
                     SoundSource.BLOCKS,
                     0.7F,
                     1.6F + (local4_1_m12aa6c99281311dd.nextFloat() - local4_1_m12aa6c99281311dd.nextFloat()) * 0.4F,
                     false
                  );
            }
            break;
         case 1010:
            this.level
               .registryAccess()
               .lookupOrThrow(Registries.JUKEBOX_SONG)
               .get(arg2_m12aa6c99281311dd)
               .ifPresent(arg1_m3f06ae1d8a812314 -> this.playJukeboxSong(arg1_m3f06ae1d8a812314, arg1_m12aa6c99281311dd));
            break;
         case 1011:
            this.stopJukeboxSongAndNotifyNearby(arg1_m12aa6c99281311dd);
            break;
         case 1015:
            this.level
               .playLocalSound(
                  arg1_m12aa6c99281311dd,
                  SoundEvents.GHAST_WARN,
                  SoundSource.HOSTILE,
                  10.0F,
                  (local4_1_m12aa6c99281311dd.nextFloat() - local4_1_m12aa6c99281311dd.nextFloat()) * 0.2F + 1.0F,
                  false
               );
            break;
         case 1016:
            this.level
               .playLocalSound(
                  arg1_m12aa6c99281311dd,
                  SoundEvents.GHAST_SHOOT,
                  SoundSource.HOSTILE,
                  10.0F,
                  (local4_1_m12aa6c99281311dd.nextFloat() - local4_1_m12aa6c99281311dd.nextFloat()) * 0.2F + 1.0F,
                  false
               );
            break;
         case 1017:
            this.level
               .playLocalSound(
                  arg1_m12aa6c99281311dd,
                  SoundEvents.ENDER_DRAGON_SHOOT,
                  SoundSource.HOSTILE,
                  10.0F,
                  (local4_1_m12aa6c99281311dd.nextFloat() - local4_1_m12aa6c99281311dd.nextFloat()) * 0.2F + 1.0F,
                  false
               );
            break;
         case 1018:
            this.level
               .playLocalSound(
                  arg1_m12aa6c99281311dd,
                  SoundEvents.BLAZE_SHOOT,
                  SoundSource.HOSTILE,
                  2.0F,
                  (local4_1_m12aa6c99281311dd.nextFloat() - local4_1_m12aa6c99281311dd.nextFloat()) * 0.2F + 1.0F,
                  false
               );
            break;
         case 1019:
            this.level
               .playLocalSound(
                  arg1_m12aa6c99281311dd,
                  SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR,
                  SoundSource.HOSTILE,
                  2.0F,
                  (local4_1_m12aa6c99281311dd.nextFloat() - local4_1_m12aa6c99281311dd.nextFloat()) * 0.2F + 1.0F,
                  false
               );
            break;
         case 1020:
            this.level
               .playLocalSound(
                  arg1_m12aa6c99281311dd,
                  SoundEvents.ZOMBIE_ATTACK_IRON_DOOR,
                  SoundSource.HOSTILE,
                  2.0F,
                  (local4_1_m12aa6c99281311dd.nextFloat() - local4_1_m12aa6c99281311dd.nextFloat()) * 0.2F + 1.0F,
                  false
               );
            break;
         case 1021:
            this.level
               .playLocalSound(
                  arg1_m12aa6c99281311dd,
                  SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR,
                  SoundSource.HOSTILE,
                  2.0F,
                  (local4_1_m12aa6c99281311dd.nextFloat() - local4_1_m12aa6c99281311dd.nextFloat()) * 0.2F + 1.0F,
                  false
               );
            break;
         case 1022:
            this.level
               .playLocalSound(
                  arg1_m12aa6c99281311dd,
                  SoundEvents.WITHER_BREAK_BLOCK,
                  SoundSource.HOSTILE,
                  2.0F,
                  (local4_1_m12aa6c99281311dd.nextFloat() - local4_1_m12aa6c99281311dd.nextFloat()) * 0.2F + 1.0F,
                  false
               );
            break;
         case 1024:
            this.level
               .playLocalSound(
                  arg1_m12aa6c99281311dd,
                  SoundEvents.WITHER_SHOOT,
                  SoundSource.HOSTILE,
                  2.0F,
                  (local4_1_m12aa6c99281311dd.nextFloat() - local4_1_m12aa6c99281311dd.nextFloat()) * 0.2F + 1.0F,
                  false
               );
            break;
         case 1025:
            this.level
               .playLocalSound(
                  arg1_m12aa6c99281311dd,
                  SoundEvents.BAT_TAKEOFF,
                  SoundSource.NEUTRAL,
                  0.05F,
                  (local4_1_m12aa6c99281311dd.nextFloat() - local4_1_m12aa6c99281311dd.nextFloat()) * 0.2F + 1.0F,
                  false
               );
            break;
         case 1026:
            this.level
               .playLocalSound(
                  arg1_m12aa6c99281311dd,
                  SoundEvents.ZOMBIE_INFECT,
                  SoundSource.HOSTILE,
                  2.0F,
                  (local4_1_m12aa6c99281311dd.nextFloat() - local4_1_m12aa6c99281311dd.nextFloat()) * 0.2F + 1.0F,
                  false
               );
            break;
         case 1027:
            this.level
               .playLocalSound(
                  arg1_m12aa6c99281311dd,
                  SoundEvents.ZOMBIE_VILLAGER_CONVERTED,
                  SoundSource.HOSTILE,
                  2.0F,
                  (local4_1_m12aa6c99281311dd.nextFloat() - local4_1_m12aa6c99281311dd.nextFloat()) * 0.2F + 1.0F,
                  false
               );
            break;
         case 1029:
            this.level
               .playLocalSound(
                  arg1_m12aa6c99281311dd, SoundEvents.ANVIL_DESTROY, SoundSource.BLOCKS, 1.0F, local4_1_m12aa6c99281311dd.nextFloat() * 0.1F + 0.9F, false
               );
            break;
         case 1030:
            this.level
               .playLocalSound(
                  arg1_m12aa6c99281311dd, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 1.0F, local4_1_m12aa6c99281311dd.nextFloat() * 0.1F + 0.9F, false
               );
            break;
         case 1031:
            this.level
               .playLocalSound(arg1_m12aa6c99281311dd, SoundEvents.ANVIL_LAND, SoundSource.BLOCKS, 0.3F, this.level.random.nextFloat() * 0.1F + 0.9F, false);
            break;
         case 1032:
            this.minecraft
               .getSoundManager()
               .play(SimpleSoundInstance.forLocalAmbience(SoundEvents.PORTAL_TRAVEL, local4_1_m12aa6c99281311dd.nextFloat() * 0.4F + 0.8F, 0.25F));
            break;
         case 1033:
            this.level.playLocalSound(arg1_m12aa6c99281311dd, SoundEvents.CHORUS_FLOWER_GROW, SoundSource.BLOCKS, 1.0F, 1.0F, false);
            break;
         case 1034:
            this.level.playLocalSound(arg1_m12aa6c99281311dd, SoundEvents.CHORUS_FLOWER_DEATH, SoundSource.BLOCKS, 1.0F, 1.0F, false);
            break;
         case 1035:
            this.level.playLocalSound(arg1_m12aa6c99281311dd, SoundEvents.BREWING_STAND_BREW, SoundSource.BLOCKS, 1.0F, 1.0F, false);
            break;
         case 1039:
            this.level
               .playLocalSound(arg1_m12aa6c99281311dd, SoundEvents.PHANTOM_BITE, SoundSource.HOSTILE, 0.3F, this.level.random.nextFloat() * 0.1F + 0.9F, false);
            break;
         case 1040:
            this.level
               .playLocalSound(
                  arg1_m12aa6c99281311dd,
                  SoundEvents.ZOMBIE_CONVERTED_TO_DROWNED,
                  SoundSource.HOSTILE,
                  2.0F,
                  (local4_1_m12aa6c99281311dd.nextFloat() - local4_1_m12aa6c99281311dd.nextFloat()) * 0.2F + 1.0F,
                  false
               );
            break;
         case 1041:
            this.level
               .playLocalSound(
                  arg1_m12aa6c99281311dd,
                  SoundEvents.HUSK_CONVERTED_TO_ZOMBIE,
                  SoundSource.HOSTILE,
                  2.0F,
                  (local4_1_m12aa6c99281311dd.nextFloat() - local4_1_m12aa6c99281311dd.nextFloat()) * 0.2F + 1.0F,
                  false
               );
            break;
         case 1042:
            this.level
               .playLocalSound(arg1_m12aa6c99281311dd, SoundEvents.GRINDSTONE_USE, SoundSource.BLOCKS, 1.0F, this.level.random.nextFloat() * 0.1F + 0.9F, false);
            break;
         case 1043:
            this.level
               .playLocalSound(arg1_m12aa6c99281311dd, SoundEvents.BOOK_PAGE_TURN, SoundSource.BLOCKS, 1.0F, this.level.random.nextFloat() * 0.1F + 0.9F, false);
            break;
         case 1044:
            this.level
               .playLocalSound(
                  arg1_m12aa6c99281311dd, SoundEvents.SMITHING_TABLE_USE, SoundSource.BLOCKS, 1.0F, this.level.random.nextFloat() * 0.1F + 0.9F, false
               );
            break;
         case 1045:
            this.level
               .playLocalSound(
                  arg1_m12aa6c99281311dd, SoundEvents.POINTED_DRIPSTONE_LAND, SoundSource.BLOCKS, 2.0F, this.level.random.nextFloat() * 0.1F + 0.9F, false
               );
            break;
         case 1046:
            this.level
               .playLocalSound(
                  arg1_m12aa6c99281311dd,
                  SoundEvents.POINTED_DRIPSTONE_DRIP_LAVA_INTO_CAULDRON,
                  SoundSource.BLOCKS,
                  2.0F,
                  this.level.random.nextFloat() * 0.1F + 0.9F,
                  false
               );
            break;
         case 1047:
            this.level
               .playLocalSound(
                  arg1_m12aa6c99281311dd,
                  SoundEvents.POINTED_DRIPSTONE_DRIP_WATER_INTO_CAULDRON,
                  SoundSource.BLOCKS,
                  2.0F,
                  this.level.random.nextFloat() * 0.1F + 0.9F,
                  false
               );
            break;
         case 1048:
            this.level
               .playLocalSound(
                  arg1_m12aa6c99281311dd,
                  SoundEvents.SKELETON_CONVERTED_TO_STRAY,
                  SoundSource.HOSTILE,
                  2.0F,
                  (local4_1_m12aa6c99281311dd.nextFloat() - local4_1_m12aa6c99281311dd.nextFloat()) * 0.2F + 1.0F,
                  false
               );
            break;
         case 1049:
            this.level.playLocalSound(arg1_m12aa6c99281311dd, SoundEvents.CRAFTER_CRAFT, SoundSource.BLOCKS, 1.0F, 1.0F, false);
            break;
         case 1050:
            this.level.playLocalSound(arg1_m12aa6c99281311dd, SoundEvents.CRAFTER_FAIL, SoundSource.BLOCKS, 1.0F, 1.0F, false);
            break;
         case 1051:
            this.level
               .playLocalSound(
                  arg1_m12aa6c99281311dd,
                  SoundEvents.WIND_CHARGE_THROW,
                  SoundSource.BLOCKS,
                  0.5F,
                  0.4F / (this.level.getRandom().nextFloat() * 0.4F + 0.8F),
                  false
               );
            break;
         case 1500:
            ComposterBlock.handleFill(this.level, arg1_m12aa6c99281311dd, arg2_m12aa6c99281311dd > 0);
            break;
         case 1501:
            this.level
               .playLocalSound(
                  arg1_m12aa6c99281311dd,
                  SoundEvents.LAVA_EXTINGUISH,
                  SoundSource.BLOCKS,
                  0.5F,
                  2.6F + (local4_1_m12aa6c99281311dd.nextFloat() - local4_1_m12aa6c99281311dd.nextFloat()) * 0.8F,
                  false
               );

            for (int local5_46_m12aa6c99281311dd = 0; local5_46_m12aa6c99281311dd < 8; local5_46_m12aa6c99281311dd++) {
               this.level
                  .addParticle(
                     ParticleTypes.LARGE_SMOKE,
                     arg1_m12aa6c99281311dd.getX() + local4_1_m12aa6c99281311dd.nextDouble(),
                     arg1_m12aa6c99281311dd.getY() + 1.2,
                     arg1_m12aa6c99281311dd.getZ() + local4_1_m12aa6c99281311dd.nextDouble(),
                     0.0,
                     0.0,
                     0.0
                  );
            }
            break;
         case 1502:
            this.level
               .playLocalSound(
                  arg1_m12aa6c99281311dd,
                  SoundEvents.REDSTONE_TORCH_BURNOUT,
                  SoundSource.BLOCKS,
                  0.5F,
                  2.6F + (local4_1_m12aa6c99281311dd.nextFloat() - local4_1_m12aa6c99281311dd.nextFloat()) * 0.8F,
                  false
               );

            for (int local5_49_m12aa6c99281311dd = 0; local5_49_m12aa6c99281311dd < 5; local5_49_m12aa6c99281311dd++) {
               double local6_50_m12aa6c99281311dd = arg1_m12aa6c99281311dd.getX() + local4_1_m12aa6c99281311dd.nextDouble() * 0.6 + 0.2;
               double local8_51_m12aa6c99281311dd = arg1_m12aa6c99281311dd.getY() + local4_1_m12aa6c99281311dd.nextDouble() * 0.6 + 0.2;
               double local10_52_m12aa6c99281311dd = arg1_m12aa6c99281311dd.getZ() + local4_1_m12aa6c99281311dd.nextDouble() * 0.6 + 0.2;
               this.level
                  .addParticle(ParticleTypes.SMOKE, local6_50_m12aa6c99281311dd, local8_51_m12aa6c99281311dd, local10_52_m12aa6c99281311dd, 0.0, 0.0, 0.0);
            }
            break;
         case 1503:
            this.level.playLocalSound(arg1_m12aa6c99281311dd, SoundEvents.END_PORTAL_FRAME_FILL, SoundSource.BLOCKS, 1.0F, 1.0F, false);

            for (int local5_56_m12aa6c99281311dd = 0; local5_56_m12aa6c99281311dd < 16; local5_56_m12aa6c99281311dd++) {
               double local6_57_m12aa6c99281311dd = arg1_m12aa6c99281311dd.getX() + (5.0 + local4_1_m12aa6c99281311dd.nextDouble() * 6.0) / 16.0;
               double local8_58_m12aa6c99281311dd = arg1_m12aa6c99281311dd.getY() + 0.8125;
               double local10_59_m12aa6c99281311dd = arg1_m12aa6c99281311dd.getZ() + (5.0 + local4_1_m12aa6c99281311dd.nextDouble() * 6.0) / 16.0;
               this.level
                  .addParticle(ParticleTypes.SMOKE, local6_57_m12aa6c99281311dd, local8_58_m12aa6c99281311dd, local10_59_m12aa6c99281311dd, 0.0, 0.0, 0.0);
            }
            break;
         case 1504:
            PointedDripstoneBlock.spawnDripParticle(this.level, arg1_m12aa6c99281311dd, this.level.getBlockState(arg1_m12aa6c99281311dd));
            break;
         case 1505:
            BoneMealItem.addGrowthParticles(this.level, arg1_m12aa6c99281311dd, arg2_m12aa6c99281311dd);
            this.level.playLocalSound(arg1_m12aa6c99281311dd, SoundEvents.BONE_MEAL_USE, SoundSource.BLOCKS, 1.0F, 1.0F, false);
            break;
         case 2000:
            this.shootParticles(arg2_m12aa6c99281311dd, arg1_m12aa6c99281311dd, local4_1_m12aa6c99281311dd, ParticleTypes.SMOKE);
            break;
         case 2001:
            BlockState local5_66_m12aa6c99281311dd = Block.stateById(arg2_m12aa6c99281311dd);
            if (!local5_66_m12aa6c99281311dd.isAir()) {
               SoundType local6_67_m12aa6c99281311dd = local5_66_m12aa6c99281311dd.getSoundType();
               this.level
                  .playLocalSound(
                     arg1_m12aa6c99281311dd,
                     local6_67_m12aa6c99281311dd.getBreakSound(),
                     SoundSource.BLOCKS,
                     (local6_67_m12aa6c99281311dd.getVolume() + 1.0F) / 2.0F,
                     local6_67_m12aa6c99281311dd.getPitch() * 0.8F,
                     false
                  );
            }

            this.level.addDestroyBlockEffect(arg1_m12aa6c99281311dd, local5_66_m12aa6c99281311dd);
            break;
         case 2002:
         case 2007:
            Vec3 local6_70_m12aa6c99281311dd = Vec3.atBottomCenterOf(arg1_m12aa6c99281311dd);

            for (int local7_71_m12aa6c99281311dd = 0; local7_71_m12aa6c99281311dd < 8; local7_71_m12aa6c99281311dd++) {
               this.levelRenderer
                  .addParticle(
                     new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.SPLASH_POTION)),
                     local6_70_m12aa6c99281311dd.x,
                     local6_70_m12aa6c99281311dd.y,
                     local6_70_m12aa6c99281311dd.z,
                     local4_1_m12aa6c99281311dd.nextGaussian() * 0.15,
                     local4_1_m12aa6c99281311dd.nextDouble() * 0.2,
                     local4_1_m12aa6c99281311dd.nextGaussian() * 0.15
                  );
            }

            float local7_73_m12aa6c99281311dd = (arg2_m12aa6c99281311dd >> 16 & 0xFF) / 255.0F;
            float local8_74_m12aa6c99281311dd = (arg2_m12aa6c99281311dd >> 8 & 0xFF) / 255.0F;
            float local9_75_m12aa6c99281311dd = (arg2_m12aa6c99281311dd >> 0 & 0xFF) / 255.0F;
            ParticleOptions local10_78_m12aa6c99281311dd = arg0_m12aa6c99281311dd == 2007 ? ParticleTypes.INSTANT_EFFECT : ParticleTypes.EFFECT;

            for (int local11_79_m12aa6c99281311dd = 0; local11_79_m12aa6c99281311dd < 100; local11_79_m12aa6c99281311dd++) {
               double local12_80_m12aa6c99281311dd = local4_1_m12aa6c99281311dd.nextDouble() * 4.0;
               double local14_81_m12aa6c99281311dd = local4_1_m12aa6c99281311dd.nextDouble() * Math.PI * 2.0;
               double local16_82_m12aa6c99281311dd = Math.cos(local14_81_m12aa6c99281311dd) * local12_80_m12aa6c99281311dd;
               double local18_83_m12aa6c99281311dd = 0.01 + local4_1_m12aa6c99281311dd.nextDouble() * 0.5;
               double local20_84_m12aa6c99281311dd = Math.sin(local14_81_m12aa6c99281311dd) * local12_80_m12aa6c99281311dd;
               Particle local22_85_m12aa6c99281311dd = this.levelRenderer
                  .addParticleInternal(
                     local10_78_m12aa6c99281311dd,
                     local10_78_m12aa6c99281311dd.getType().getOverrideLimiter(),
                     local6_70_m12aa6c99281311dd.x + local16_82_m12aa6c99281311dd * 0.1,
                     local6_70_m12aa6c99281311dd.y + 0.3,
                     local6_70_m12aa6c99281311dd.z + local20_84_m12aa6c99281311dd * 0.1,
                     local16_82_m12aa6c99281311dd,
                     local18_83_m12aa6c99281311dd,
                     local20_84_m12aa6c99281311dd
                  );
               if (local22_85_m12aa6c99281311dd != null) {
                  float local23_86_m12aa6c99281311dd = 0.75F + local4_1_m12aa6c99281311dd.nextFloat() * 0.25F;
                  local22_85_m12aa6c99281311dd.setColor(
                     local7_73_m12aa6c99281311dd * local23_86_m12aa6c99281311dd,
                     local8_74_m12aa6c99281311dd * local23_86_m12aa6c99281311dd,
                     local9_75_m12aa6c99281311dd * local23_86_m12aa6c99281311dd
                  );
                  local22_85_m12aa6c99281311dd.setPower((float)local12_80_m12aa6c99281311dd);
               }
            }

            this.level
               .playLocalSound(
                  arg1_m12aa6c99281311dd,
                  SoundEvents.SPLASH_POTION_BREAK,
                  SoundSource.NEUTRAL,
                  1.0F,
                  local4_1_m12aa6c99281311dd.nextFloat() * 0.1F + 0.9F,
                  false
               );
            break;
         case 2003:
            double local11_90_m12aa6c99281311dd = arg1_m12aa6c99281311dd.getX() + 0.5;
            double local13_91_m12aa6c99281311dd = arg1_m12aa6c99281311dd.getY();
            double local15_92_m12aa6c99281311dd = arg1_m12aa6c99281311dd.getZ() + 0.5;

            for (int local17_93_m12aa6c99281311dd = 0; local17_93_m12aa6c99281311dd < 8; local17_93_m12aa6c99281311dd++) {
               this.levelRenderer
                  .addParticle(
                     new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.ENDER_EYE)),
                     local11_90_m12aa6c99281311dd,
                     local13_91_m12aa6c99281311dd,
                     local15_92_m12aa6c99281311dd,
                     local4_1_m12aa6c99281311dd.nextGaussian() * 0.15,
                     local4_1_m12aa6c99281311dd.nextDouble() * 0.2,
                     local4_1_m12aa6c99281311dd.nextGaussian() * 0.15
                  );
            }

            for (double local17_95_m12aa6c99281311dd = 0.0; local17_95_m12aa6c99281311dd < Math.PI * 2; local17_95_m12aa6c99281311dd += Math.PI / 20) {
               this.levelRenderer
                  .addParticle(
                     ParticleTypes.PORTAL,
                     local11_90_m12aa6c99281311dd + Math.cos(local17_95_m12aa6c99281311dd) * 5.0,
                     local13_91_m12aa6c99281311dd - 0.4,
                     local15_92_m12aa6c99281311dd + Math.sin(local17_95_m12aa6c99281311dd) * 5.0,
                     Math.cos(local17_95_m12aa6c99281311dd) * -5.0,
                     0.0,
                     Math.sin(local17_95_m12aa6c99281311dd) * -5.0
                  );
               this.levelRenderer
                  .addParticle(
                     ParticleTypes.PORTAL,
                     local11_90_m12aa6c99281311dd + Math.cos(local17_95_m12aa6c99281311dd) * 5.0,
                     local13_91_m12aa6c99281311dd - 0.4,
                     local15_92_m12aa6c99281311dd + Math.sin(local17_95_m12aa6c99281311dd) * 5.0,
                     Math.cos(local17_95_m12aa6c99281311dd) * -7.0,
                     0.0,
                     Math.sin(local17_95_m12aa6c99281311dd) * -7.0
                  );
            }
            break;
         case 2004:
            for (int local17_98_m12aa6c99281311dd = 0; local17_98_m12aa6c99281311dd < 20; local17_98_m12aa6c99281311dd++) {
               double local18_99_m12aa6c99281311dd = arg1_m12aa6c99281311dd.getX() + 0.5 + (local4_1_m12aa6c99281311dd.nextDouble() - 0.5) * 2.0;
               double local20_100_m12aa6c99281311dd = arg1_m12aa6c99281311dd.getY() + 0.5 + (local4_1_m12aa6c99281311dd.nextDouble() - 0.5) * 2.0;
               double local22_101_m12aa6c99281311dd = arg1_m12aa6c99281311dd.getZ() + 0.5 + (local4_1_m12aa6c99281311dd.nextDouble() - 0.5) * 2.0;
               this.level
                  .addParticle(ParticleTypes.SMOKE, local18_99_m12aa6c99281311dd, local20_100_m12aa6c99281311dd, local22_101_m12aa6c99281311dd, 0.0, 0.0, 0.0);
               this.level
                  .addParticle(ParticleTypes.FLAME, local18_99_m12aa6c99281311dd, local20_100_m12aa6c99281311dd, local22_101_m12aa6c99281311dd, 0.0, 0.0, 0.0);
            }
            break;
         case 2006:
            for (int local17_105_m12aa6c99281311dd = 0; local17_105_m12aa6c99281311dd < 200; local17_105_m12aa6c99281311dd++) {
               float local18_106_m12aa6c99281311dd = local4_1_m12aa6c99281311dd.nextFloat() * 4.0F;
               float local19_107_m12aa6c99281311dd = local4_1_m12aa6c99281311dd.nextFloat() * (float) (Math.PI * 2);
               double local20_108_m12aa6c99281311dd = Mth.cos(local19_107_m12aa6c99281311dd) * local18_106_m12aa6c99281311dd;
               double local22_109_m12aa6c99281311dd = 0.01 + local4_1_m12aa6c99281311dd.nextDouble() * 0.5;
               double local24_110_m12aa6c99281311dd = Mth.sin(local19_107_m12aa6c99281311dd) * local18_106_m12aa6c99281311dd;
               Particle local26_111_m12aa6c99281311dd = this.levelRenderer
                  .addParticleInternal(
                     ParticleTypes.DRAGON_BREATH,
                     false,
                     arg1_m12aa6c99281311dd.getX() + local20_108_m12aa6c99281311dd * 0.1,
                     arg1_m12aa6c99281311dd.getY() + 0.3,
                     arg1_m12aa6c99281311dd.getZ() + local24_110_m12aa6c99281311dd * 0.1,
                     local20_108_m12aa6c99281311dd,
                     local22_109_m12aa6c99281311dd,
                     local24_110_m12aa6c99281311dd
                  );
               if (local26_111_m12aa6c99281311dd != null) {
                  local26_111_m12aa6c99281311dd.setPower(local18_106_m12aa6c99281311dd);
               }
            }

            if (arg2_m12aa6c99281311dd == 1) {
               this.level
                  .playLocalSound(
                     arg1_m12aa6c99281311dd,
                     SoundEvents.DRAGON_FIREBALL_EXPLODE,
                     SoundSource.HOSTILE,
                     1.0F,
                     local4_1_m12aa6c99281311dd.nextFloat() * 0.1F + 0.9F,
                     false
                  );
            }
            break;
         case 2008:
            this.level
               .addParticle(
                  ParticleTypes.EXPLOSION,
                  arg1_m12aa6c99281311dd.getX() + 0.5,
                  arg1_m12aa6c99281311dd.getY() + 0.5,
                  arg1_m12aa6c99281311dd.getZ() + 0.5,
                  0.0,
                  0.0,
                  0.0
               );
            break;
         case 2009:
            for (int local17_116_m12aa6c99281311dd = 0; local17_116_m12aa6c99281311dd < 8; local17_116_m12aa6c99281311dd++) {
               this.level
                  .addParticle(
                     ParticleTypes.CLOUD,
                     arg1_m12aa6c99281311dd.getX() + local4_1_m12aa6c99281311dd.nextDouble(),
                     arg1_m12aa6c99281311dd.getY() + 1.2,
                     arg1_m12aa6c99281311dd.getZ() + local4_1_m12aa6c99281311dd.nextDouble(),
                     0.0,
                     0.0,
                     0.0
                  );
            }
            break;
         case 2010:
            this.shootParticles(arg2_m12aa6c99281311dd, arg1_m12aa6c99281311dd, local4_1_m12aa6c99281311dd, ParticleTypes.WHITE_SMOKE);
            break;
         case 2011:
            ParticleUtils.spawnParticleInBlock(this.level, arg1_m12aa6c99281311dd, arg2_m12aa6c99281311dd, ParticleTypes.HAPPY_VILLAGER);
            break;
         case 2012:
            ParticleUtils.spawnParticleInBlock(this.level, arg1_m12aa6c99281311dd, arg2_m12aa6c99281311dd, ParticleTypes.HAPPY_VILLAGER);
            break;
         case 2013:
            ParticleUtils.spawnSmashAttackParticles(this.level, arg1_m12aa6c99281311dd, arg2_m12aa6c99281311dd);
            break;
         case 3000:
            this.level
               .addParticle(
                  ParticleTypes.EXPLOSION_EMITTER,
                  true,
                  true,
                  arg1_m12aa6c99281311dd.getX() + 0.5,
                  arg1_m12aa6c99281311dd.getY() + 0.5,
                  arg1_m12aa6c99281311dd.getZ() + 0.5,
                  0.0,
                  0.0,
                  0.0
               );
            this.level
               .playLocalSound(
                  arg1_m12aa6c99281311dd,
                  SoundEvents.END_GATEWAY_SPAWN,
                  SoundSource.BLOCKS,
                  10.0F,
                  (1.0F + (this.level.random.nextFloat() - this.level.random.nextFloat()) * 0.2F) * 0.7F,
                  false
               );
            break;
         case 3001:
            this.level
               .playLocalSound(
                  arg1_m12aa6c99281311dd, SoundEvents.ENDER_DRAGON_GROWL, SoundSource.HOSTILE, 64.0F, 0.8F + this.level.random.nextFloat() * 0.3F, false
               );
            break;
         case 3002:
            if (arg2_m12aa6c99281311dd >= 0 && arg2_m12aa6c99281311dd < Direction.Axis.VALUES.length) {
               ParticleUtils.spawnParticlesAlongAxis(
                  Direction.Axis.VALUES[arg2_m12aa6c99281311dd], this.level, arg1_m12aa6c99281311dd, 0.125, ParticleTypes.ELECTRIC_SPARK, UniformInt.of(10, 19)
               );
            } else {
               ParticleUtils.spawnParticlesOnBlockFaces(this.level, arg1_m12aa6c99281311dd, ParticleTypes.ELECTRIC_SPARK, UniformInt.of(3, 5));
            }
            break;
         case 3003:
            ParticleUtils.spawnParticlesOnBlockFaces(this.level, arg1_m12aa6c99281311dd, ParticleTypes.WAX_ON, UniformInt.of(3, 5));
            this.level.playLocalSound(arg1_m12aa6c99281311dd, SoundEvents.HONEYCOMB_WAX_ON, SoundSource.BLOCKS, 1.0F, 1.0F, false);
            break;
         case 3004:
            ParticleUtils.spawnParticlesOnBlockFaces(this.level, arg1_m12aa6c99281311dd, ParticleTypes.WAX_OFF, UniformInt.of(3, 5));
            break;
         case 3005:
            ParticleUtils.spawnParticlesOnBlockFaces(this.level, arg1_m12aa6c99281311dd, ParticleTypes.SCRAPE, UniformInt.of(3, 5));
            break;
         case 3006:
            int local17_130_m12aa6c99281311dd = arg2_m12aa6c99281311dd >> 6;
            if (local17_130_m12aa6c99281311dd > 0) {
               if (local4_1_m12aa6c99281311dd.nextFloat() < 0.3F + local17_130_m12aa6c99281311dd * 0.1F) {
                  float local18_131_m12aa6c99281311dd = 0.15F
                     + 0.02F * local17_130_m12aa6c99281311dd * local17_130_m12aa6c99281311dd * local4_1_m12aa6c99281311dd.nextFloat();
                  float local19_132_m12aa6c99281311dd = 0.4F + 0.3F * local17_130_m12aa6c99281311dd * local4_1_m12aa6c99281311dd.nextFloat();
                  this.level
                     .playLocalSound(
                        arg1_m12aa6c99281311dd,
                        SoundEvents.SCULK_BLOCK_CHARGE,
                        SoundSource.BLOCKS,
                        local18_131_m12aa6c99281311dd,
                        local19_132_m12aa6c99281311dd,
                        false
                     );
               }

               byte local18_134_m12aa6c99281311dd = (byte)(arg2_m12aa6c99281311dd & 63);
               IntProvider local19_135_m12aa6c99281311dd = UniformInt.of(0, local17_130_m12aa6c99281311dd);
               float local20_136_m12aa6c99281311dd = 0.005F;
               Supplier<Vec3> local21_137_m12aa6c99281311dd = () -> new Vec3(
                  Mth.nextDouble(local4_1_m12aa6c99281311dd, -0.005F, 0.005F),
                  Mth.nextDouble(local4_1_m12aa6c99281311dd, -0.005F, 0.005F),
                  Mth.nextDouble(local4_1_m12aa6c99281311dd, -0.005F, 0.005F)
               );
               if (local18_134_m12aa6c99281311dd == 0) {
                  for (Direction local25_139_m12aa6c99281311dd : Direction.values()) {
                     float local26_142_m12aa6c99281311dd = local25_139_m12aa6c99281311dd == Direction.DOWN ? (float) Math.PI : 0.0F;
                     double local27_145_m12aa6c99281311dd = local25_139_m12aa6c99281311dd.getAxis() == Direction.Axis.Y ? 0.65 : 0.57;
                     ParticleUtils.spawnParticlesOnBlockFace(
                        this.level,
                        arg1_m12aa6c99281311dd,
                        new SculkChargeParticleOptions(local26_142_m12aa6c99281311dd),
                        local19_135_m12aa6c99281311dd,
                        local25_139_m12aa6c99281311dd,
                        local21_137_m12aa6c99281311dd,
                        local27_145_m12aa6c99281311dd
                     );
                  }
               } else {
                  for (Direction local23_150_m12aa6c99281311dd : MultifaceBlock.unpack(local18_134_m12aa6c99281311dd)) {
                     float local24_153_m12aa6c99281311dd = local23_150_m12aa6c99281311dd == Direction.UP ? (float) Math.PI : 0.0F;
                     double local25_154_m12aa6c99281311dd = 0.35;
                     ParticleUtils.spawnParticlesOnBlockFace(
                        this.level,
                        arg1_m12aa6c99281311dd,
                        new SculkChargeParticleOptions(local24_153_m12aa6c99281311dd),
                        local19_135_m12aa6c99281311dd,
                        local23_150_m12aa6c99281311dd,
                        local21_137_m12aa6c99281311dd,
                        0.35
                     );
                  }
               }
            } else {
               this.level.playLocalSound(arg1_m12aa6c99281311dd, SoundEvents.SCULK_BLOCK_CHARGE, SoundSource.BLOCKS, 1.0F, 1.0F, false);
               boolean local18_158_m12aa6c99281311dd = this.level
                  .getBlockState(arg1_m12aa6c99281311dd)
                  .isCollisionShapeFullBlock(this.level, arg1_m12aa6c99281311dd);
               int local19_161_m12aa6c99281311dd = local18_158_m12aa6c99281311dd ? 40 : 20;
               float local20_164_m12aa6c99281311dd = local18_158_m12aa6c99281311dd ? 0.45F : 0.25F;
               float local21_165_m12aa6c99281311dd = 0.07F;

               for (int local22_166_m12aa6c99281311dd = 0; local22_166_m12aa6c99281311dd < local19_161_m12aa6c99281311dd; local22_166_m12aa6c99281311dd++) {
                  float local23_167_m12aa6c99281311dd = 2.0F * local4_1_m12aa6c99281311dd.nextFloat() - 1.0F;
                  float local24_168_m12aa6c99281311dd = 2.0F * local4_1_m12aa6c99281311dd.nextFloat() - 1.0F;
                  float local25_169_m12aa6c99281311dd = 2.0F * local4_1_m12aa6c99281311dd.nextFloat() - 1.0F;
                  this.level
                     .addParticle(
                        ParticleTypes.SCULK_CHARGE_POP,
                        arg1_m12aa6c99281311dd.getX() + 0.5 + local23_167_m12aa6c99281311dd * local20_164_m12aa6c99281311dd,
                        arg1_m12aa6c99281311dd.getY() + 0.5 + local24_168_m12aa6c99281311dd * local20_164_m12aa6c99281311dd,
                        arg1_m12aa6c99281311dd.getZ() + 0.5 + local25_169_m12aa6c99281311dd * local20_164_m12aa6c99281311dd,
                        local23_167_m12aa6c99281311dd * 0.07F,
                        local24_168_m12aa6c99281311dd * 0.07F,
                        local25_169_m12aa6c99281311dd * 0.07F
                     );
               }
            }
            break;
         case 3007:
            for (int local18_173_m12aa6c99281311dd = 0; local18_173_m12aa6c99281311dd < 10; local18_173_m12aa6c99281311dd++) {
               this.level
                  .addParticle(
                     new ShriekParticleOption(local18_173_m12aa6c99281311dd * 5),
                     arg1_m12aa6c99281311dd.getX() + 0.5,
                     arg1_m12aa6c99281311dd.getY() + SculkShriekerBlock.TOP_Y,
                     arg1_m12aa6c99281311dd.getZ() + 0.5,
                     0.0,
                     0.0,
                     0.0
                  );
            }

            BlockState local18_175_m12aa6c99281311dd = this.level.getBlockState(arg1_m12aa6c99281311dd);
            boolean local19_178_m12aa6c99281311dd = local18_175_m12aa6c99281311dd.hasProperty(BlockStateProperties.WATERLOGGED)
               && local18_175_m12aa6c99281311dd.getValue(BlockStateProperties.WATERLOGGED);
            if (!local19_178_m12aa6c99281311dd) {
               this.level
                  .playLocalSound(
                     arg1_m12aa6c99281311dd.getX() + 0.5,
                     arg1_m12aa6c99281311dd.getY() + SculkShriekerBlock.TOP_Y,
                     arg1_m12aa6c99281311dd.getZ() + 0.5,
                     SoundEvents.SCULK_SHRIEKER_SHRIEK,
                     SoundSource.BLOCKS,
                     2.0F,
                     0.6F + this.level.random.nextFloat() * 0.4F,
                     false
                  );
            }
            break;
         case 3008:
            BlockState local20_180_m12aa6c99281311dd = Block.stateById(arg2_m12aa6c99281311dd);
            if (local20_180_m12aa6c99281311dd.getBlock() instanceof BrushableBlock local21_181_m12aa6c99281311dd) {
               this.level
                  .playLocalSound(arg1_m12aa6c99281311dd, local21_181_m12aa6c99281311dd.getBrushCompletedSound(), SoundSource.PLAYERS, 1.0F, 1.0F, false);
            }

            this.level.addDestroyBlockEffect(arg1_m12aa6c99281311dd, local20_180_m12aa6c99281311dd);
            break;
         case 3009:
            ParticleUtils.spawnParticlesOnBlockFaces(this.level, arg1_m12aa6c99281311dd, ParticleTypes.EGG_CRACK, UniformInt.of(3, 6));
            break;
         case 3011:
            TrialSpawner.addSpawnParticles(
               this.level, arg1_m12aa6c99281311dd, local4_1_m12aa6c99281311dd, TrialSpawner.FlameParticle.decode(arg2_m12aa6c99281311dd).particleType
            );
            break;
         case 3012:
            this.level
               .playLocalSound(
                  arg1_m12aa6c99281311dd,
                  SoundEvents.TRIAL_SPAWNER_SPAWN_MOB,
                  SoundSource.BLOCKS,
                  1.0F,
                  (local4_1_m12aa6c99281311dd.nextFloat() - local4_1_m12aa6c99281311dd.nextFloat()) * 0.2F + 1.0F,
                  true
               );
            TrialSpawner.addSpawnParticles(
               this.level, arg1_m12aa6c99281311dd, local4_1_m12aa6c99281311dd, TrialSpawner.FlameParticle.decode(arg2_m12aa6c99281311dd).particleType
            );
            break;
         case 3013:
            this.level
               .playLocalSound(
                  arg1_m12aa6c99281311dd,
                  SoundEvents.TRIAL_SPAWNER_DETECT_PLAYER,
                  SoundSource.BLOCKS,
                  1.0F,
                  (local4_1_m12aa6c99281311dd.nextFloat() - local4_1_m12aa6c99281311dd.nextFloat()) * 0.2F + 1.0F,
                  true
               );
            TrialSpawner.addDetectPlayerParticles(
               this.level, arg1_m12aa6c99281311dd, local4_1_m12aa6c99281311dd, arg2_m12aa6c99281311dd, ParticleTypes.TRIAL_SPAWNER_DETECTED_PLAYER
            );
            break;
         case 3014:
            this.level
               .playLocalSound(
                  arg1_m12aa6c99281311dd,
                  SoundEvents.TRIAL_SPAWNER_EJECT_ITEM,
                  SoundSource.BLOCKS,
                  1.0F,
                  (local4_1_m12aa6c99281311dd.nextFloat() - local4_1_m12aa6c99281311dd.nextFloat()) * 0.2F + 1.0F,
                  true
               );
            TrialSpawner.addEjectItemParticles(this.level, arg1_m12aa6c99281311dd, local4_1_m12aa6c99281311dd);
            break;
         case 3015:
            if (this.level.getBlockEntity(arg1_m12aa6c99281311dd) instanceof VaultBlockEntity local21_189_m12aa6c99281311dd) {
               VaultBlockEntity.Client.emitActivationParticles(
                  this.level,
                  local21_189_m12aa6c99281311dd.getBlockPos(),
                  local21_189_m12aa6c99281311dd.getBlockState(),
                  local21_189_m12aa6c99281311dd.getSharedData(),
                  arg2_m12aa6c99281311dd == 0 ? ParticleTypes.SMALL_FLAME : ParticleTypes.SOUL_FIRE_FLAME
               );
               this.level
                  .playLocalSound(
                     arg1_m12aa6c99281311dd,
                     SoundEvents.VAULT_ACTIVATE,
                     SoundSource.BLOCKS,
                     1.0F,
                     (local4_1_m12aa6c99281311dd.nextFloat() - local4_1_m12aa6c99281311dd.nextFloat()) * 0.2F + 1.0F,
                     true
                  );
            }
            break;
         case 3016:
            VaultBlockEntity.Client.emitDeactivationParticles(
               this.level, arg1_m12aa6c99281311dd, arg2_m12aa6c99281311dd == 0 ? ParticleTypes.SMALL_FLAME : ParticleTypes.SOUL_FIRE_FLAME
            );
            this.level
               .playLocalSound(
                  arg1_m12aa6c99281311dd,
                  SoundEvents.VAULT_DEACTIVATE,
                  SoundSource.BLOCKS,
                  1.0F,
                  (local4_1_m12aa6c99281311dd.nextFloat() - local4_1_m12aa6c99281311dd.nextFloat()) * 0.2F + 1.0F,
                  true
               );
            break;
         case 3017:
            TrialSpawner.addEjectItemParticles(this.level, arg1_m12aa6c99281311dd, local4_1_m12aa6c99281311dd);
            break;
         case 3018:
            for (int local21_198_m12aa6c99281311dd = 0; local21_198_m12aa6c99281311dd < 10; local21_198_m12aa6c99281311dd++) {
               double local22_199_m12aa6c99281311dd = local4_1_m12aa6c99281311dd.nextGaussian() * 0.02;
               double local24_200_m12aa6c99281311dd = local4_1_m12aa6c99281311dd.nextGaussian() * 0.02;
               double local26_201_m12aa6c99281311dd = local4_1_m12aa6c99281311dd.nextGaussian() * 0.02;
               this.level
                  .addParticle(
                     ParticleTypes.POOF,
                     arg1_m12aa6c99281311dd.getX() + local4_1_m12aa6c99281311dd.nextDouble(),
                     arg1_m12aa6c99281311dd.getY() + local4_1_m12aa6c99281311dd.nextDouble(),
                     arg1_m12aa6c99281311dd.getZ() + local4_1_m12aa6c99281311dd.nextDouble(),
                     local22_199_m12aa6c99281311dd,
                     local24_200_m12aa6c99281311dd,
                     local26_201_m12aa6c99281311dd
                  );
            }

            this.level
               .playLocalSound(
                  arg1_m12aa6c99281311dd,
                  SoundEvents.COBWEB_PLACE,
                  SoundSource.BLOCKS,
                  1.0F,
                  (local4_1_m12aa6c99281311dd.nextFloat() - local4_1_m12aa6c99281311dd.nextFloat()) * 0.2F + 1.0F,
                  true
               );
            break;
         case 3019:
            this.level
               .playLocalSound(
                  arg1_m12aa6c99281311dd,
                  SoundEvents.TRIAL_SPAWNER_DETECT_PLAYER,
                  SoundSource.BLOCKS,
                  1.0F,
                  (local4_1_m12aa6c99281311dd.nextFloat() - local4_1_m12aa6c99281311dd.nextFloat()) * 0.2F + 1.0F,
                  true
               );
            TrialSpawner.addDetectPlayerParticles(
               this.level, arg1_m12aa6c99281311dd, local4_1_m12aa6c99281311dd, arg2_m12aa6c99281311dd, ParticleTypes.TRIAL_SPAWNER_DETECTED_PLAYER_OMINOUS
            );
            break;
         case 3020:
            this.level
               .playLocalSound(
                  arg1_m12aa6c99281311dd,
                  SoundEvents.TRIAL_SPAWNER_OMINOUS_ACTIVATE,
                  SoundSource.BLOCKS,
                  arg2_m12aa6c99281311dd == 0 ? 0.3F : 1.0F,
                  (local4_1_m12aa6c99281311dd.nextFloat() - local4_1_m12aa6c99281311dd.nextFloat()) * 0.2F + 1.0F,
                  true
               );
            TrialSpawner.addDetectPlayerParticles(
               this.level, arg1_m12aa6c99281311dd, local4_1_m12aa6c99281311dd, 0, ParticleTypes.TRIAL_SPAWNER_DETECTED_PLAYER_OMINOUS
            );
            TrialSpawner.addBecomeOminousParticles(this.level, arg1_m12aa6c99281311dd, local4_1_m12aa6c99281311dd);
            break;
         case 3021:
            this.level
               .playLocalSound(
                  arg1_m12aa6c99281311dd,
                  SoundEvents.TRIAL_SPAWNER_SPAWN_ITEM,
                  SoundSource.BLOCKS,
                  1.0F,
                  (local4_1_m12aa6c99281311dd.nextFloat() - local4_1_m12aa6c99281311dd.nextFloat()) * 0.2F + 1.0F,
                  true
               );
            TrialSpawner.addSpawnParticles(
               this.level, arg1_m12aa6c99281311dd, local4_1_m12aa6c99281311dd, TrialSpawner.FlameParticle.decode(arg2_m12aa6c99281311dd).particleType
            );
      }
   }

   public void globalLevelEvent(int arg0_m86ddede67ac28fd2, BlockPos arg1_m86ddede67ac28fd2, int arg2_m86ddede67ac28fd2) {
      switch (arg0_m86ddede67ac28fd2) {
         case 1023:
         case 1028:
         case 1038:
            Camera local4_2_m86ddede67ac28fd2 = this.minecraft.gameRenderer.getMainCamera();
            if (local4_2_m86ddede67ac28fd2.isInitialized()) {
               Vec3 local5_3_m86ddede67ac28fd2 = Vec3.atCenterOf(arg1_m86ddede67ac28fd2).subtract(local4_2_m86ddede67ac28fd2.getPosition()).normalize();
               Vec3 local6_4_m86ddede67ac28fd2 = local4_2_m86ddede67ac28fd2.getPosition().add(local5_3_m86ddede67ac28fd2.scale(2.0));
               if (arg0_m86ddede67ac28fd2 == 1023) {
                  this.level
                     .playLocalSound(
                        local6_4_m86ddede67ac28fd2.x,
                        local6_4_m86ddede67ac28fd2.y,
                        local6_4_m86ddede67ac28fd2.z,
                        SoundEvents.WITHER_SPAWN,
                        SoundSource.HOSTILE,
                        1.0F,
                        1.0F,
                        false
                     );
               } else if (arg0_m86ddede67ac28fd2 == 1038) {
                  this.level
                     .playLocalSound(
                        local6_4_m86ddede67ac28fd2.x,
                        local6_4_m86ddede67ac28fd2.y,
                        local6_4_m86ddede67ac28fd2.z,
                        SoundEvents.END_PORTAL_SPAWN,
                        SoundSource.HOSTILE,
                        1.0F,
                        1.0F,
                        false
                     );
               } else {
                  this.level
                     .playLocalSound(
                        local6_4_m86ddede67ac28fd2.x,
                        local6_4_m86ddede67ac28fd2.y,
                        local6_4_m86ddede67ac28fd2.z,
                        SoundEvents.ENDER_DRAGON_DEATH,
                        SoundSource.HOSTILE,
                        5.0F,
                        1.0F,
                        false
                     );
               }
            }
      }
   }

   private void stopJukeboxSong(BlockPos arg0_m416f4508e4b82b9f) {
      SoundInstance local2_1_m416f4508e4b82b9f = this.playingJukeboxSongs.remove(arg0_m416f4508e4b82b9f);
      if (local2_1_m416f4508e4b82b9f != null) {
         this.minecraft.getSoundManager().stop(local2_1_m416f4508e4b82b9f);
      }
   }

   public LevelEventHandler(Minecraft arg0_m968f95ef543d494c, Level arg1_m968f95ef543d494c, LevelRenderer arg2_m968f95ef543d494c) {
      this.minecraft = arg0_m968f95ef543d494c;
      this.level = arg1_m968f95ef543d494c;
      this.levelRenderer = arg2_m968f95ef543d494c;
   }

   private void notifyNearbyEntities(Level arg0_mffb91d1eb54c80b1, BlockPos arg1_mffb91d1eb54c80b1, boolean arg2_mffb91d1eb54c80b1) {
      for (LivingEntity local5_2_mffb91d1eb54c80b1 : arg0_mffb91d1eb54c80b1.getEntitiesOfClass(
         LivingEntity.class, new AABB(arg1_mffb91d1eb54c80b1).inflate(3.0)
      )) {
         local5_2_mffb91d1eb54c80b1.setRecordPlayingNearby(arg1_mffb91d1eb54c80b1, arg2_mffb91d1eb54c80b1);
      }
   }

   private void playJukeboxSong(Holder<JukeboxSong> arg0_med227cce1686ab5e, BlockPos arg1_med227cce1686ab5e) {
      this.stopJukeboxSong(arg1_med227cce1686ab5e);
      JukeboxSong local3_1_med227cce1686ab5e = arg0_med227cce1686ab5e.value();
      SoundEvent local4_2_med227cce1686ab5e = local3_1_med227cce1686ab5e.soundEvent().value();
      SoundInstance local5_3_med227cce1686ab5e = SimpleSoundInstance.forJukeboxSong(local4_2_med227cce1686ab5e, Vec3.atCenterOf(arg1_med227cce1686ab5e));
      this.playingJukeboxSongs.put(arg1_med227cce1686ab5e, local5_3_med227cce1686ab5e);
      this.minecraft.getSoundManager().play(local5_3_med227cce1686ab5e);
      this.minecraft.gui.setNowPlaying(local3_1_med227cce1686ab5e.description());
      this.notifyNearbyEntities(this.level, arg1_med227cce1686ab5e, true);
   }

   private void stopJukeboxSongAndNotifyNearby(BlockPos arg0_m52bfef63c28f33fb) {
      this.stopJukeboxSong(arg0_m52bfef63c28f33fb);
      this.notifyNearbyEntities(this.level, arg0_m52bfef63c28f33fb, false);
   }

   private void shootParticles(
      int arg0_m899077f03843fec7, BlockPos arg1_m899077f03843fec7, RandomSource arg2_m899077f03843fec7, SimpleParticleType arg3_m899077f03843fec7
   ) {
      Direction local5_1_m899077f03843fec7 = Direction.from3DDataValue(arg0_m899077f03843fec7);
      int local6_2_m899077f03843fec7 = local5_1_m899077f03843fec7.getStepX();
      int local7_3_m899077f03843fec7 = local5_1_m899077f03843fec7.getStepY();
      int local8_4_m899077f03843fec7 = local5_1_m899077f03843fec7.getStepZ();

      for (int local9_5_m899077f03843fec7 = 0; local9_5_m899077f03843fec7 < 10; local9_5_m899077f03843fec7++) {
         double local10_6_m899077f03843fec7 = arg2_m899077f03843fec7.nextDouble() * 0.2 + 0.01;
         double local12_7_m899077f03843fec7 = arg1_m899077f03843fec7.getX()
            + local6_2_m899077f03843fec7 * 0.6
            + 0.5
            + local6_2_m899077f03843fec7 * 0.01
            + (arg2_m899077f03843fec7.nextDouble() - 0.5) * local8_4_m899077f03843fec7 * 0.5;
         double local14_8_m899077f03843fec7 = arg1_m899077f03843fec7.getY()
            + local7_3_m899077f03843fec7 * 0.6
            + 0.5
            + local7_3_m899077f03843fec7 * 0.01
            + (arg2_m899077f03843fec7.nextDouble() - 0.5) * local7_3_m899077f03843fec7 * 0.5;
         double local16_9_m899077f03843fec7 = arg1_m899077f03843fec7.getZ()
            + local8_4_m899077f03843fec7 * 0.6
            + 0.5
            + local8_4_m899077f03843fec7 * 0.01
            + (arg2_m899077f03843fec7.nextDouble() - 0.5) * local6_2_m899077f03843fec7 * 0.5;
         double local18_10_m899077f03843fec7 = local6_2_m899077f03843fec7 * local10_6_m899077f03843fec7 + arg2_m899077f03843fec7.nextGaussian() * 0.01;
         double local20_11_m899077f03843fec7 = local7_3_m899077f03843fec7 * local10_6_m899077f03843fec7 + arg2_m899077f03843fec7.nextGaussian() * 0.01;
         double local22_12_m899077f03843fec7 = local8_4_m899077f03843fec7 * local10_6_m899077f03843fec7 + arg2_m899077f03843fec7.nextGaussian() * 0.01;
         this.levelRenderer
            .addParticle(
               arg3_m899077f03843fec7,
               local12_7_m899077f03843fec7,
               local14_8_m899077f03843fec7,
               local16_9_m899077f03843fec7,
               local18_10_m899077f03843fec7,
               local20_11_m899077f03843fec7,
               local22_12_m899077f03843fec7
            );
      }
   }
}
