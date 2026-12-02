package net.minecraft.world.entity;

import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddExperienceOrbPacket;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class ExperienceOrb extends Entity {
   private static final int LIFETIME = 6000;
   private static final int ENTITY_SCAN_PERIOD = 20;
   private static final int MAX_FOLLOW_DIST = 8;
   private static final int ORB_GROUPS_PER_AREA = 40;
   private static final double ORB_MERGE_DISTANCE = 0.5;
   private int age;
   private int health = 5;
   private int value;
   private int count = 1;
   private Player followingPlayer;

   @Override
   public final boolean hurtClient(DamageSource arg0_m53a71429b6266e7d) {
      return !this.isInvulnerableToBase(arg0_m53a71429b6266e7d);
   }

   @Override
   protected double getDefaultGravity() {
      return 0.03;
   }

   private static boolean tryMergeToExisting(ServerLevel arg0_m763b22ee42fb63ab, Vec3 arg1_m763b22ee42fb63ab, int arg2_m763b22ee42fb63ab) {
      AABB local3_1_m763b22ee42fb63ab = AABB.ofSize(arg1_m763b22ee42fb63ab, 1.0, 1.0, 1.0);
      int local4_2_m763b22ee42fb63ab = arg0_m763b22ee42fb63ab.getRandom().nextInt(40);
      List<ExperienceOrb> local5_3_m763b22ee42fb63ab = arg0_m763b22ee42fb63ab.getEntities(
         EntityTypeTest.forClass(ExperienceOrb.class),
         local3_1_m763b22ee42fb63ab,
         arg2_m74ed5586d5d910a7 -> canMerge(arg2_m74ed5586d5d910a7, local4_2_m763b22ee42fb63ab, arg2_m763b22ee42fb63ab)
      );
      if (!local5_3_m763b22ee42fb63ab.isEmpty()) {
         ExperienceOrb local6_4_m763b22ee42fb63ab = local5_3_m763b22ee42fb63ab.get(0);
         local6_4_m763b22ee42fb63ab.count++;
         local6_4_m763b22ee42fb63ab.age = 0;
         return true;
      } else {
         return false;
      }
   }

   private boolean canMerge(ExperienceOrb arg0_m7d2359cde9913d90) {
      return arg0_m7d2359cde9913d90 != this && canMerge(arg0_m7d2359cde9913d90, this.getId(), this.value);
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_m9dfdd8e6e7f5fef4) {
   }

   @Override
   public SoundSource getSoundSource() {
      return SoundSource.AMBIENT;
   }

   @Override
   public void playerTouch(Player arg0_md50358aa1e310e6b) {
      if (arg0_md50358aa1e310e6b instanceof ServerPlayer local2_1_md50358aa1e310e6b && arg0_md50358aa1e310e6b.takeXpDelay == 0) {
         arg0_md50358aa1e310e6b.takeXpDelay = 2;
         arg0_md50358aa1e310e6b.take(this, 1);
         int local3_2_md50358aa1e310e6b = this.repairPlayerItems(local2_1_md50358aa1e310e6b, this.value);
         if (local3_2_md50358aa1e310e6b > 0) {
            arg0_md50358aa1e310e6b.giveExperiencePoints(local3_2_md50358aa1e310e6b);
         }

         this.count--;
         if (this.count == 0) {
            this.discard();
         }
      }
   }

   @Override
   public void addAdditionalSaveData(CompoundTag arg0_m94e22e5a874d5c0e) {
      arg0_m94e22e5a874d5c0e.putShort("Health", (short)this.health);
      arg0_m94e22e5a874d5c0e.putShort("Age", (short)this.age);
      arg0_m94e22e5a874d5c0e.putShort("Value", (short)this.value);
      arg0_m94e22e5a874d5c0e.putInt("Count", this.count);
   }

   @Override
   public Packet<ClientGamePacketListener> getAddEntityPacket(ServerEntity arg0_mde82e9c238b62024) {
      return new ClientboundAddExperienceOrbPacket(this, arg0_mde82e9c238b62024);
   }

   @Override
   public final boolean hurtServer(ServerLevel arg0_m7fecf322125facbd, DamageSource arg1_m7fecf322125facbd, float arg2_m7fecf322125facbd) {
      if (this.isInvulnerableToBase(arg1_m7fecf322125facbd)) {
         return false;
      }

      this.markHurt();
      this.health = (int)(this.health - arg2_m7fecf322125facbd);
      if (this.health <= 0) {
         this.discard();
      }

      return true;
   }

   @Override
   protected Entity.MovementEmission getMovementEmission() {
      return Entity.MovementEmission.NONE;
   }

   public int getValue() {
      return this.value;
   }

   public static void award(ServerLevel arg0_mc8cae52d9cda88e9, Vec3 arg1_mc8cae52d9cda88e9, int arg2_mc8cae52d9cda88e9) {
      while (arg2_mc8cae52d9cda88e9 > 0) {
         int local3_1_mc8cae52d9cda88e9 = getExperienceValue(arg2_mc8cae52d9cda88e9);
         arg2_mc8cae52d9cda88e9 -= local3_1_mc8cae52d9cda88e9;
         if (!tryMergeToExisting(arg0_mc8cae52d9cda88e9, arg1_mc8cae52d9cda88e9, local3_1_mc8cae52d9cda88e9)) {
            arg0_mc8cae52d9cda88e9.addFreshEntity(
               new ExperienceOrb(
                  arg0_mc8cae52d9cda88e9, arg1_mc8cae52d9cda88e9.x(), arg1_mc8cae52d9cda88e9.y(), arg1_mc8cae52d9cda88e9.z(), local3_1_mc8cae52d9cda88e9
               )
            );
         }
      }
   }

   public int getIcon() {
      if (this.value >= 2477) {
         return 10;
      } else if (this.value >= 1237) {
         return 9;
      } else if (this.value >= 617) {
         return 8;
      } else if (this.value >= 307) {
         return 7;
      } else if (this.value >= 149) {
         return 6;
      } else if (this.value >= 73) {
         return 5;
      } else if (this.value >= 37) {
         return 4;
      } else if (this.value >= 17) {
         return 3;
      } else if (this.value >= 7) {
         return 2;
      } else {
         return this.value >= 3 ? 1 : 0;
      }
   }

   public ExperienceOrb(
      Level arg0_m808ff250fd02f31b, double arg1_m808ff250fd02f31b, double arg2_m808ff250fd02f31b, double arg3_m808ff250fd02f31b, int arg4_m808ff250fd02f31b
   ) {
      this(EntityType.EXPERIENCE_ORB, arg0_m808ff250fd02f31b);
      this.setPos(arg1_m808ff250fd02f31b, arg2_m808ff250fd02f31b, arg3_m808ff250fd02f31b);
      this.setYRot((float)(this.random.nextDouble() * 360.0));
      this.setDeltaMovement(
         (this.random.nextDouble() * 0.2F - 0.1F) * 2.0, this.random.nextDouble() * 0.2 * 2.0, (this.random.nextDouble() * 0.2F - 0.1F) * 2.0
      );
      this.value = arg4_m808ff250fd02f31b;
   }

   private void scanForEntities() {
      if (this.followingPlayer == null || this.followingPlayer.distanceToSqr(this) > 64.0) {
         this.followingPlayer = this.level().getNearestPlayer(this, 8.0);
      }

      if (this.level() instanceof ServerLevel) {
         for (ExperienceOrb local2_4_md39fd9221ad1bc70 : this.level()
            .getEntities(EntityTypeTest.forClass(ExperienceOrb.class), this.getBoundingBox().inflate(0.5), this::canMerge)) {
            this.merge(local2_4_md39fd9221ad1bc70);
         }
      }
   }

   private void merge(ExperienceOrb arg0_m19efd5ce72381d8f) {
      this.count = this.count + arg0_m19efd5ce72381d8f.count;
      this.age = Math.min(this.age, arg0_m19efd5ce72381d8f.age);
      arg0_m19efd5ce72381d8f.discard();
   }

   public static int getExperienceValue(int arg0_m785926eae8c1741d) {
      if (arg0_m785926eae8c1741d >= 2477) {
         return 2477;
      } else if (arg0_m785926eae8c1741d >= 1237) {
         return 1237;
      } else if (arg0_m785926eae8c1741d >= 617) {
         return 617;
      } else if (arg0_m785926eae8c1741d >= 307) {
         return 307;
      } else if (arg0_m785926eae8c1741d >= 149) {
         return 149;
      } else if (arg0_m785926eae8c1741d >= 73) {
         return 73;
      } else if (arg0_m785926eae8c1741d >= 37) {
         return 37;
      } else if (arg0_m785926eae8c1741d >= 17) {
         return 17;
      } else if (arg0_m785926eae8c1741d >= 7) {
         return 7;
      } else {
         return arg0_m785926eae8c1741d >= 3 ? 3 : 1;
      }
   }

   @Override
   public void readAdditionalSaveData(CompoundTag arg0_m8fc854692ab4ad9b) {
      this.health = arg0_m8fc854692ab4ad9b.getShort("Health");
      this.age = arg0_m8fc854692ab4ad9b.getShort("Age");
      this.value = arg0_m8fc854692ab4ad9b.getShort("Value");
      this.count = Math.max(arg0_m8fc854692ab4ad9b.getInt("Count"), 1);
   }

   @Override
   public BlockPos getBlockPosBelowThatAffectsMyMovement() {
      return this.getOnPos(0.999999F);
   }

   @Override
   public boolean isAttackable() {
      return false;
   }

   private void setUnderwaterMovement() {
      Vec3 local1_1_m7364ea1891a45fbd = this.getDeltaMovement();
      this.setDeltaMovement(local1_1_m7364ea1891a45fbd.x * 0.99F, Math.min(local1_1_m7364ea1891a45fbd.y + 5.0E-4F, 0.06F), local1_1_m7364ea1891a45fbd.z * 0.99F);
   }

   public ExperienceOrb(EntityType<? extends ExperienceOrb> arg0_mc3e20b4f409d7757, Level arg1_mc3e20b4f409d7757) {
      super(arg0_mc3e20b4f409d7757, arg1_mc3e20b4f409d7757);
   }

   @Override
   public void tick() {
      super.tick();
      this.xo = this.getX();
      this.yo = this.getY();
      this.zo = this.getZ();
      if (this.isEyeInFluid(FluidTags.WATER)) {
         this.setUnderwaterMovement();
      } else {
         this.applyGravity();
      }

      if (this.level().getFluidState(this.blockPosition()).is(FluidTags.LAVA)) {
         this.setDeltaMovement((this.random.nextFloat() - this.random.nextFloat()) * 0.2F, 0.2F, (this.random.nextFloat() - this.random.nextFloat()) * 0.2F);
      }

      if (!this.level().noCollision(this.getBoundingBox())) {
         this.moveTowardsClosestSpace(this.getX(), (this.getBoundingBox().minY + this.getBoundingBox().maxY) / 2.0, this.getZ());
      }

      if (this.tickCount % 20 == 1) {
         this.scanForEntities();
      }

      if (this.followingPlayer != null && (this.followingPlayer.isSpectator() || this.followingPlayer.isDeadOrDying())) {
         this.followingPlayer = null;
      }

      if (this.followingPlayer != null) {
         Vec3 local1_8_m1ebb36b49e81d079 = new Vec3(
            this.followingPlayer.getX() - this.getX(),
            this.followingPlayer.getY() + this.followingPlayer.getEyeHeight() / 2.0 - this.getY(),
            this.followingPlayer.getZ() - this.getZ()
         );
         double local2_9_m1ebb36b49e81d079 = local1_8_m1ebb36b49e81d079.lengthSqr();
         if (local2_9_m1ebb36b49e81d079 < 64.0) {
            double local4_10_m1ebb36b49e81d079 = 1.0 - Math.sqrt(local2_9_m1ebb36b49e81d079) / 8.0;
            this.setDeltaMovement(
               this.getDeltaMovement().add(local1_8_m1ebb36b49e81d079.normalize().scale(local4_10_m1ebb36b49e81d079 * local4_10_m1ebb36b49e81d079 * 0.1))
            );
         }
      }

      double local1_12_m1ebb36b49e81d079 = this.getDeltaMovement().y;
      this.move(MoverType.SELF, this.getDeltaMovement());
      this.applyEffectsFromBlocks();
      float local3_13_m1ebb36b49e81d079 = 0.98F;
      if (this.onGround()) {
         local3_13_m1ebb36b49e81d079 = this.level().getBlockState(this.getBlockPosBelowThatAffectsMyMovement()).getBlock().getFriction() * 0.98F;
      }

      this.setDeltaMovement(this.getDeltaMovement().multiply(local3_13_m1ebb36b49e81d079, 0.98, local3_13_m1ebb36b49e81d079));
      if (this.onGround()) {
         this.setDeltaMovement(new Vec3(this.getDeltaMovement().x, -local1_12_m1ebb36b49e81d079 * 0.4, this.getDeltaMovement().z));
      }

      this.age++;
      if (this.age >= 6000) {
         this.discard();
      }
   }

   @Override
   protected void doWaterSplashEffect() {
   }

   private int repairPlayerItems(ServerPlayer arg0_m371b9b34d2561986, int arg1_m371b9b34d2561986) {
      Optional<EnchantedItemInUse> local3_1_m371b9b34d2561986 = EnchantmentHelper.getRandomItemWith(
         EnchantmentEffectComponents.REPAIR_WITH_XP, arg0_m371b9b34d2561986, ItemStack::isDamaged
      );
      if (local3_1_m371b9b34d2561986.isPresent()) {
         ItemStack local4_2_m371b9b34d2561986 = local3_1_m371b9b34d2561986.get().itemStack();
         int local5_3_m371b9b34d2561986 = EnchantmentHelper.modifyDurabilityToRepairFromXp(
            arg0_m371b9b34d2561986.serverLevel(), local4_2_m371b9b34d2561986, arg1_m371b9b34d2561986
         );
         int local6_4_m371b9b34d2561986 = Math.min(local5_3_m371b9b34d2561986, local4_2_m371b9b34d2561986.getDamageValue());
         local4_2_m371b9b34d2561986.setDamageValue(local4_2_m371b9b34d2561986.getDamageValue() - local6_4_m371b9b34d2561986);
         if (local6_4_m371b9b34d2561986 > 0) {
            int local7_5_m371b9b34d2561986 = arg1_m371b9b34d2561986 - local6_4_m371b9b34d2561986 * arg1_m371b9b34d2561986 / local5_3_m371b9b34d2561986;
            if (local7_5_m371b9b34d2561986 > 0) {
               return this.repairPlayerItems(arg0_m371b9b34d2561986, local7_5_m371b9b34d2561986);
            }
         }

         return 0;
      } else {
         return arg1_m371b9b34d2561986;
      }
   }

   private static boolean canMerge(ExperienceOrb arg0_m61ab2805dac503d5, int arg1_m61ab2805dac503d5, int arg2_m61ab2805dac503d5) {
      return !arg0_m61ab2805dac503d5.isRemoved()
         && (arg0_m61ab2805dac503d5.getId() - arg1_m61ab2805dac503d5) % 40 == 0
         && arg0_m61ab2805dac503d5.value == arg2_m61ab2805dac503d5;
   }
}
