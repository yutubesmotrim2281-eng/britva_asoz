package net.minecraft.world.level.block.entity;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.ARGB;
import net.minecraft.world.LockCode;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.Nameable;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.BeaconMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BeaconBeamBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;

public class BeaconBlockEntity extends BlockEntity implements MenuProvider, Nameable {
   private static final int MAX_LEVELS = 4;
   public static final List<List<Holder<MobEffect>>> BEACON_EFFECTS = List.of(
      List.of(MobEffects.MOVEMENT_SPEED, MobEffects.DIG_SPEED),
      List.of(MobEffects.DAMAGE_RESISTANCE, MobEffects.JUMP),
      List.of(MobEffects.DAMAGE_BOOST),
      List.of(MobEffects.REGENERATION)
   );
   private static final Set<Holder<MobEffect>> VALID_EFFECTS = BEACON_EFFECTS.stream().flatMap(Collection::stream).collect(Collectors.toSet());
   public static final int DATA_LEVELS = 0;
   public static final int DATA_PRIMARY = 1;
   public static final int DATA_SECONDARY = 2;
   public static final int NUM_DATA_VALUES = 3;
   private static final int BLOCKS_CHECK_PER_TICK = 10;
   private static final Component DEFAULT_NAME = Component.translatable("container.beacon");
   private static final String TAG_PRIMARY = "primary_effect";
   private static final String TAG_SECONDARY = "secondary_effect";
   List<BeaconBlockEntity.BeaconBeamSection> beamSections = Lists.newArrayList();
   private List<BeaconBlockEntity.BeaconBeamSection> checkingBeamSections = Lists.newArrayList();
   int levels;
   private int lastCheckY;
   @Nullable
   Holder<MobEffect> primaryPower;
   @Nullable
   Holder<MobEffect> secondaryPower;
   @Nullable
   private Component name;
   private LockCode lockKey = LockCode.NO_LOCK;
   private final ContainerData dataAccess = new ContainerData() {
      @Override
      public int getCount() {
         return 3;
      }

      @Override
      public int get(int arg0_mec92c1afc0b3678a) {
         return switch (arg0_mec92c1afc0b3678a) {
            case 0 -> BeaconBlockEntity.this.levels;
            case 1 -> BeaconMenu.encodeEffect(BeaconBlockEntity.this.primaryPower);
            case 2 -> BeaconMenu.encodeEffect(BeaconBlockEntity.this.secondaryPower);
            default -> 0;
         };
      }

      @Override
      public void set(int arg0_mfbd6ffe96ce3e1cf, int arg1_mfbd6ffe96ce3e1cf) {
         switch (arg0_mfbd6ffe96ce3e1cf) {
            case 0:
               BeaconBlockEntity.this.levels = arg1_mfbd6ffe96ce3e1cf;
               break;
            case 1:
               if (!BeaconBlockEntity.this.level.isClientSide && !BeaconBlockEntity.this.beamSections.isEmpty()) {
                  BeaconBlockEntity.playSound(BeaconBlockEntity.this.level, BeaconBlockEntity.this.worldPosition, SoundEvents.BEACON_POWER_SELECT);
               }

               BeaconBlockEntity.this.primaryPower = BeaconBlockEntity.filterEffect(BeaconMenu.decodeEffect(arg1_mfbd6ffe96ce3e1cf));
               break;
            case 2:
               BeaconBlockEntity.this.secondaryPower = BeaconBlockEntity.filterEffect(BeaconMenu.decodeEffect(arg1_mfbd6ffe96ce3e1cf));
         }
      }
   };

   @Override
   protected void loadAdditional(CompoundTag arg0_mc3a1a24facf53264, HolderLookup.Provider arg1_mc3a1a24facf53264) {
      super.loadAdditional(arg0_mc3a1a24facf53264, arg1_mc3a1a24facf53264);
      this.primaryPower = loadEffect(arg0_mc3a1a24facf53264, "primary_effect");
      this.secondaryPower = loadEffect(arg0_mc3a1a24facf53264, "secondary_effect");
      if (arg0_mc3a1a24facf53264.contains("CustomName", 8)) {
         this.name = parseCustomNameSafe(arg0_mc3a1a24facf53264.getString("CustomName"), arg1_mc3a1a24facf53264);
      }

      this.lockKey = LockCode.fromTag(arg0_mc3a1a24facf53264, arg1_mc3a1a24facf53264);
   }

   @Nullable
   @Override
   public Component getCustomName() {
      return this.name;
   }

   @Nullable
   private static Holder<MobEffect> loadEffect(CompoundTag arg0_m9e036d2504ca8cce, String arg1_m9e036d2504ca8cce) {
      if (arg0_m9e036d2504ca8cce.contains(arg1_m9e036d2504ca8cce, 8)) {
         ResourceLocation local2_1_m9e036d2504ca8cce = ResourceLocation.tryParse(arg0_m9e036d2504ca8cce.getString(arg1_m9e036d2504ca8cce));
         return local2_1_m9e036d2504ca8cce == null
            ? null
            : BuiltInRegistries.MOB_EFFECT.get(local2_1_m9e036d2504ca8cce).map(BeaconBlockEntity::filterEffect).orElse(null);
      } else {
         return null;
      }
   }

   @Override
   public CompoundTag getUpdateTag(HolderLookup.Provider arg0_m070aa4bcf3d6dacd) {
      return this.saveCustomOnly(arg0_m070aa4bcf3d6dacd);
   }

   @Override
   protected void collectImplicitComponents(DataComponentMap.Builder arg0_mf779165839e48e65) {
      super.collectImplicitComponents(arg0_mf779165839e48e65);
      arg0_mf779165839e48e65.set(DataComponents.CUSTOM_NAME, this.name);
      if (!this.lockKey.equals(LockCode.NO_LOCK)) {
         arg0_mf779165839e48e65.set(DataComponents.LOCK, this.lockKey);
      }
   }

   public void setCustomName(@Nullable Component arg0_m58aefb5c9ac9540e) {
      this.name = arg0_m58aefb5c9ac9540e;
   }

   @Nullable
   @Override
   public AbstractContainerMenu createMenu(int arg0_m1b565ee90c6f5716, Inventory arg1_m1b565ee90c6f5716, Player arg2_m1b565ee90c6f5716) {
      return BaseContainerBlockEntity.canUnlock(arg2_m1b565ee90c6f5716, this.lockKey, this.getDisplayName())
         ? new BeaconMenu(arg0_m1b565ee90c6f5716, arg1_m1b565ee90c6f5716, this.dataAccess, ContainerLevelAccess.create(this.level, this.getBlockPos()))
         : null;
   }

   @Override
   public void setRemoved() {
      playSound(this.level, this.worldPosition, SoundEvents.BEACON_DEACTIVATE);
      super.setRemoved();
   }

   @Override
   public Component getDisplayName() {
      return this.getName();
   }

   @Override
   public void setLevel(Level arg0_m0c83059fb660211f) {
      super.setLevel(arg0_m0c83059fb660211f);
      this.lastCheckY = arg0_m0c83059fb660211f.getMinY() - 1;
   }

   private static void storeEffect(CompoundTag arg0_mf998a73b02f0bfd4, String arg1_mf998a73b02f0bfd4, @Nullable Holder<MobEffect> arg2_mf998a73b02f0bfd4) {
      if (arg2_mf998a73b02f0bfd4 != null) {
         arg2_mf998a73b02f0bfd4.unwrapKey()
            .ifPresent(arg2_m41cdefc7bed109d2 -> arg0_mf998a73b02f0bfd4.putString(arg1_mf998a73b02f0bfd4, arg2_m41cdefc7bed109d2.location().toString()));
      }
   }

   @Override
   public Component getName() {
      return this.name != null ? this.name : DEFAULT_NAME;
   }

   private static void applyEffects(
      Level arg0_m2b7fa88e7355a79a,
      BlockPos arg1_m2b7fa88e7355a79a,
      int arg2_m2b7fa88e7355a79a,
      @Nullable Holder<MobEffect> arg3_m2b7fa88e7355a79a,
      @Nullable Holder<MobEffect> arg4_m2b7fa88e7355a79a
   ) {
      if (!arg0_m2b7fa88e7355a79a.isClientSide && arg3_m2b7fa88e7355a79a != null) {
         double local5_1_m2b7fa88e7355a79a = arg2_m2b7fa88e7355a79a * 10 + 10;
         int local7_2_m2b7fa88e7355a79a = 0;
         if (arg2_m2b7fa88e7355a79a >= 4 && Objects.equals(arg3_m2b7fa88e7355a79a, arg4_m2b7fa88e7355a79a)) {
            local7_2_m2b7fa88e7355a79a = 1;
         }

         int local8_4_m2b7fa88e7355a79a = (9 + arg2_m2b7fa88e7355a79a * 2) * 20;
         AABB local9_5_m2b7fa88e7355a79a = new AABB(arg1_m2b7fa88e7355a79a)
            .inflate(local5_1_m2b7fa88e7355a79a)
            .expandTowards(0.0, arg0_m2b7fa88e7355a79a.getHeight(), 0.0);
         List<Player> local10_6_m2b7fa88e7355a79a = arg0_m2b7fa88e7355a79a.getEntitiesOfClass(Player.class, local9_5_m2b7fa88e7355a79a);

         for (Player local12_8_m2b7fa88e7355a79a : local10_6_m2b7fa88e7355a79a) {
            local12_8_m2b7fa88e7355a79a.addEffect(
               new MobEffectInstance(arg3_m2b7fa88e7355a79a, local8_4_m2b7fa88e7355a79a, local7_2_m2b7fa88e7355a79a, true, true)
            );
         }

         if (arg2_m2b7fa88e7355a79a >= 4 && !Objects.equals(arg3_m2b7fa88e7355a79a, arg4_m2b7fa88e7355a79a) && arg4_m2b7fa88e7355a79a != null) {
            for (Player local12_12_m2b7fa88e7355a79a : local10_6_m2b7fa88e7355a79a) {
               local12_12_m2b7fa88e7355a79a.addEffect(new MobEffectInstance(arg4_m2b7fa88e7355a79a, local8_4_m2b7fa88e7355a79a, 0, true, true));
            }
         }
      }
   }

   @Override
   protected void applyImplicitComponents(BlockEntity.DataComponentInput arg0_m7356508fc5099529) {
      super.applyImplicitComponents(arg0_m7356508fc5099529);
      this.name = arg0_m7356508fc5099529.get(DataComponents.CUSTOM_NAME);
      this.lockKey = arg0_m7356508fc5099529.getOrDefault(DataComponents.LOCK, LockCode.NO_LOCK);
   }

   @Nullable
   static Holder<MobEffect> filterEffect(@Nullable Holder<MobEffect> arg0_m8f068e16407356d3) {
      return VALID_EFFECTS.contains(arg0_m8f068e16407356d3) ? arg0_m8f068e16407356d3 : null;
   }

   public static void tick(
      Level arg0_mc43b28ed88cd9d90, BlockPos arg1_mc43b28ed88cd9d90, BlockState arg2_mc43b28ed88cd9d90, BeaconBlockEntity arg3_mc43b28ed88cd9d90
   ) {
      int local4_1_mc43b28ed88cd9d90 = arg1_mc43b28ed88cd9d90.getX();
      int local5_2_mc43b28ed88cd9d90 = arg1_mc43b28ed88cd9d90.getY();
      int local6_3_mc43b28ed88cd9d90 = arg1_mc43b28ed88cd9d90.getZ();
      BlockPos local7_4_mc43b28ed88cd9d90;
      if (arg3_mc43b28ed88cd9d90.lastCheckY < local5_2_mc43b28ed88cd9d90) {
         local7_4_mc43b28ed88cd9d90 = arg1_mc43b28ed88cd9d90;
         arg3_mc43b28ed88cd9d90.checkingBeamSections = Lists.newArrayList();
         arg3_mc43b28ed88cd9d90.lastCheckY = arg1_mc43b28ed88cd9d90.getY() - 1;
      } else {
         local7_4_mc43b28ed88cd9d90 = new BlockPos(local4_1_mc43b28ed88cd9d90, arg3_mc43b28ed88cd9d90.lastCheckY + 1, local6_3_mc43b28ed88cd9d90);
      }

      BeaconBlockEntity.BeaconBeamSection local8_9_mc43b28ed88cd9d90 = arg3_mc43b28ed88cd9d90.checkingBeamSections.isEmpty()
         ? null
         : arg3_mc43b28ed88cd9d90.checkingBeamSections.get(arg3_mc43b28ed88cd9d90.checkingBeamSections.size() - 1);
      int local9_10_mc43b28ed88cd9d90 = arg0_mc43b28ed88cd9d90.getHeight(Heightmap.Types.WORLD_SURFACE, local4_1_mc43b28ed88cd9d90, local6_3_mc43b28ed88cd9d90);

      for (int local10_11_mc43b28ed88cd9d90 = 0;
         local10_11_mc43b28ed88cd9d90 < 10 && local7_4_mc43b28ed88cd9d90.getY() <= local9_10_mc43b28ed88cd9d90;
         local10_11_mc43b28ed88cd9d90++
      ) {
         BlockState local11_12_mc43b28ed88cd9d90 = arg0_mc43b28ed88cd9d90.getBlockState(local7_4_mc43b28ed88cd9d90);
         if (local11_12_mc43b28ed88cd9d90.getBlock() instanceof BeaconBeamBlock local12_13_mc43b28ed88cd9d90) {
            int local13_14_mc43b28ed88cd9d90 = local12_13_mc43b28ed88cd9d90.getColor().getTextureDiffuseColor();
            if (arg3_mc43b28ed88cd9d90.checkingBeamSections.size() <= 1) {
               local8_9_mc43b28ed88cd9d90 = new BeaconBlockEntity.BeaconBeamSection(local13_14_mc43b28ed88cd9d90);
               arg3_mc43b28ed88cd9d90.checkingBeamSections.add(local8_9_mc43b28ed88cd9d90);
            } else if (local8_9_mc43b28ed88cd9d90 != null) {
               if (local13_14_mc43b28ed88cd9d90 == local8_9_mc43b28ed88cd9d90.color) {
                  local8_9_mc43b28ed88cd9d90.increaseHeight();
               } else {
                  local8_9_mc43b28ed88cd9d90 = new BeaconBlockEntity.BeaconBeamSection(
                     ARGB.average(local8_9_mc43b28ed88cd9d90.color, local13_14_mc43b28ed88cd9d90)
                  );
                  arg3_mc43b28ed88cd9d90.checkingBeamSections.add(local8_9_mc43b28ed88cd9d90);
               }
            }
         } else {
            if (local8_9_mc43b28ed88cd9d90 == null || local11_12_mc43b28ed88cd9d90.getLightBlock() >= 15 && !local11_12_mc43b28ed88cd9d90.is(Blocks.BEDROCK)) {
               arg3_mc43b28ed88cd9d90.checkingBeamSections.clear();
               arg3_mc43b28ed88cd9d90.lastCheckY = local9_10_mc43b28ed88cd9d90;
               break;
            }

            local8_9_mc43b28ed88cd9d90.increaseHeight();
         }

         local7_4_mc43b28ed88cd9d90 = local7_4_mc43b28ed88cd9d90.above();
         arg3_mc43b28ed88cd9d90.lastCheckY++;
      }

      int local10_24_mc43b28ed88cd9d90 = arg3_mc43b28ed88cd9d90.levels;
      if (arg0_mc43b28ed88cd9d90.getGameTime() % 80L == 0L) {
         if (!arg3_mc43b28ed88cd9d90.beamSections.isEmpty()) {
            arg3_mc43b28ed88cd9d90.levels = updateBase(
               arg0_mc43b28ed88cd9d90, local4_1_mc43b28ed88cd9d90, local5_2_mc43b28ed88cd9d90, local6_3_mc43b28ed88cd9d90
            );
         }

         if (arg3_mc43b28ed88cd9d90.levels > 0 && !arg3_mc43b28ed88cd9d90.beamSections.isEmpty()) {
            applyEffects(
               arg0_mc43b28ed88cd9d90,
               arg1_mc43b28ed88cd9d90,
               arg3_mc43b28ed88cd9d90.levels,
               arg3_mc43b28ed88cd9d90.primaryPower,
               arg3_mc43b28ed88cd9d90.secondaryPower
            );
            playSound(arg0_mc43b28ed88cd9d90, arg1_mc43b28ed88cd9d90, SoundEvents.BEACON_AMBIENT);
         }
      }

      if (arg3_mc43b28ed88cd9d90.lastCheckY >= local9_10_mc43b28ed88cd9d90) {
         arg3_mc43b28ed88cd9d90.lastCheckY = arg0_mc43b28ed88cd9d90.getMinY() - 1;
         boolean local11_29_mc43b28ed88cd9d90 = local10_24_mc43b28ed88cd9d90 > 0;
         arg3_mc43b28ed88cd9d90.beamSections = arg3_mc43b28ed88cd9d90.checkingBeamSections;
         if (!arg0_mc43b28ed88cd9d90.isClientSide) {
            boolean local12_32_mc43b28ed88cd9d90 = arg3_mc43b28ed88cd9d90.levels > 0;
            if (!local11_29_mc43b28ed88cd9d90 && local12_32_mc43b28ed88cd9d90) {
               playSound(arg0_mc43b28ed88cd9d90, arg1_mc43b28ed88cd9d90, SoundEvents.BEACON_ACTIVATE);

               for (ServerPlayer local14_34_mc43b28ed88cd9d90 : arg0_mc43b28ed88cd9d90.getEntitiesOfClass(
                  ServerPlayer.class,
                  new AABB(
                        local4_1_mc43b28ed88cd9d90,
                        local5_2_mc43b28ed88cd9d90,
                        local6_3_mc43b28ed88cd9d90,
                        local4_1_mc43b28ed88cd9d90,
                        local5_2_mc43b28ed88cd9d90 - 4,
                        local6_3_mc43b28ed88cd9d90
                     )
                     .inflate(10.0, 5.0, 10.0)
               )) {
                  CriteriaTriggers.CONSTRUCT_BEACON.trigger(local14_34_mc43b28ed88cd9d90, arg3_mc43b28ed88cd9d90.levels);
               }
            } else if (local11_29_mc43b28ed88cd9d90 && !local12_32_mc43b28ed88cd9d90) {
               playSound(arg0_mc43b28ed88cd9d90, arg1_mc43b28ed88cd9d90, SoundEvents.BEACON_DEACTIVATE);
            }
         }
      }
   }

   public static void playSound(Level arg0_m6078d403305ccafa, BlockPos arg1_m6078d403305ccafa, SoundEvent arg2_m6078d403305ccafa) {
      arg0_m6078d403305ccafa.playSound((Player)null, arg1_m6078d403305ccafa, arg2_m6078d403305ccafa, SoundSource.BLOCKS, 1.0F, 1.0F);
   }

   private static int updateBase(Level arg0_md63959a4189606ba, int arg1_md63959a4189606ba, int arg2_md63959a4189606ba, int arg3_md63959a4189606ba) {
      int local4_1_md63959a4189606ba = 0;

      for (int local5_2_md63959a4189606ba = 1; local5_2_md63959a4189606ba <= 4; local4_1_md63959a4189606ba = local5_2_md63959a4189606ba++) {
         int local6_3_md63959a4189606ba = arg2_md63959a4189606ba - local5_2_md63959a4189606ba;
         if (local6_3_md63959a4189606ba < arg0_md63959a4189606ba.getMinY()) {
            break;
         }

         boolean local7_5_md63959a4189606ba = true;

         for (int local8_6_md63959a4189606ba = arg1_md63959a4189606ba - local5_2_md63959a4189606ba;
            local8_6_md63959a4189606ba <= arg1_md63959a4189606ba + local5_2_md63959a4189606ba && local7_5_md63959a4189606ba;
            local8_6_md63959a4189606ba++
         ) {
            for (int local9_7_md63959a4189606ba = arg3_md63959a4189606ba - local5_2_md63959a4189606ba;
               local9_7_md63959a4189606ba <= arg3_md63959a4189606ba + local5_2_md63959a4189606ba;
               local9_7_md63959a4189606ba++
            ) {
               if (!arg0_md63959a4189606ba.getBlockState(new BlockPos(local8_6_md63959a4189606ba, local6_3_md63959a4189606ba, local9_7_md63959a4189606ba))
                  .is(BlockTags.BEACON_BASE_BLOCKS)) {
                  local7_5_md63959a4189606ba = false;
                  break;
               }
            }
         }

         if (!local7_5_md63959a4189606ba) {
            break;
         }
      }

      return local4_1_md63959a4189606ba;
   }

   public List<BeaconBlockEntity.BeaconBeamSection> getBeamSections() {
      return this.levels == 0 ? ImmutableList.of() : this.beamSections;
   }

   public ClientboundBlockEntityDataPacket getUpdatePacket() {
      return ClientboundBlockEntityDataPacket.create(this);
   }

   @Override
   public void removeComponentsFromTag(CompoundTag arg0_m8162fe30e26d7187) {
      arg0_m8162fe30e26d7187.remove("CustomName");
      arg0_m8162fe30e26d7187.remove("lock");
   }

   public BeaconBlockEntity(BlockPos arg0_m5f2c1ddd77f446a5, BlockState arg1_m5f2c1ddd77f446a5) {
      super(BlockEntityType.BEACON, arg0_m5f2c1ddd77f446a5, arg1_m5f2c1ddd77f446a5);
   }

   @Override
   protected void saveAdditional(CompoundTag arg0_m99170352da6b109b, HolderLookup.Provider arg1_m99170352da6b109b) {
      super.saveAdditional(arg0_m99170352da6b109b, arg1_m99170352da6b109b);
      storeEffect(arg0_m99170352da6b109b, "primary_effect", this.primaryPower);
      storeEffect(arg0_m99170352da6b109b, "secondary_effect", this.secondaryPower);
      arg0_m99170352da6b109b.putInt("Levels", this.levels);
      if (this.name != null) {
         arg0_m99170352da6b109b.putString("CustomName", Component.Serializer.toJson(this.name, arg1_m99170352da6b109b));
      }

      this.lockKey.addToTag(arg0_m99170352da6b109b, arg1_m99170352da6b109b);
   }

   public static class BeaconBeamSection {
      final int color;
      private int height;

      public int getColor() {
         return this.color;
      }

      protected void increaseHeight() {
         this.height++;
      }

      public BeaconBeamSection(int arg0_m8582cfa2c0774744) {
         this.color = arg0_m8582cfa2c0774744;
         this.height = 1;
      }

      public int getHeight() {
         return this.height;
      }
   }
}
