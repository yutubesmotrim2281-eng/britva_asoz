package net.minecraft.world.level.block.entity;

import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Clearable;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.item.crafting.CampfireCookingRecipe;

public class CampfireBlockEntity extends BlockEntity implements Clearable {
   private static final int BURN_COOL_SPEED = 2;
   private static final int NUM_SLOTS = 4;
   private final NonNullList<ItemStack> items = NonNullList.withSize(4, ItemStack.EMPTY);
   private final int[] cookingProgress = new int[4];
   private final int[] cookingTime = new int[4];

   public ClientboundBlockEntityDataPacket getUpdatePacket() {
      return ClientboundBlockEntityDataPacket.create(this);
   }

   public static void cooldownTick(
      Level arg0_m54c36473ae7244e0, BlockPos arg1_m54c36473ae7244e0, BlockState arg2_m54c36473ae7244e0, CampfireBlockEntity arg3_m54c36473ae7244e0
   ) {
      boolean local4_1_m54c36473ae7244e0 = false;

      for (int local5_2_m54c36473ae7244e0 = 0; local5_2_m54c36473ae7244e0 < arg3_m54c36473ae7244e0.items.size(); local5_2_m54c36473ae7244e0++) {
         if (arg3_m54c36473ae7244e0.cookingProgress[local5_2_m54c36473ae7244e0] > 0) {
            local4_1_m54c36473ae7244e0 = true;
            arg3_m54c36473ae7244e0.cookingProgress[local5_2_m54c36473ae7244e0] = Mth.clamp(
               arg3_m54c36473ae7244e0.cookingProgress[local5_2_m54c36473ae7244e0] - 2, 0, arg3_m54c36473ae7244e0.cookingTime[local5_2_m54c36473ae7244e0]
            );
         }
      }

      if (local4_1_m54c36473ae7244e0) {
         setChanged(arg0_m54c36473ae7244e0, arg1_m54c36473ae7244e0, arg2_m54c36473ae7244e0);
      }
   }

   public static void cookTick(
      ServerLevel arg0_m64031cc80a883460,
      BlockPos arg1_m64031cc80a883460,
      BlockState arg2_m64031cc80a883460,
      CampfireBlockEntity arg3_m64031cc80a883460,
      RecipeManager.CachedCheck<SingleRecipeInput, net.minecraft.world.item.crafting.CampfireCookingRecipe> arg4_m64031cc80a883460
   ) {
      boolean local5_1_m64031cc80a883460 = false;

      for (int local6_2_m64031cc80a883460 = 0; local6_2_m64031cc80a883460 < arg3_m64031cc80a883460.items.size(); local6_2_m64031cc80a883460++) {
         ItemStack local7_3_m64031cc80a883460 = arg3_m64031cc80a883460.items.get(local6_2_m64031cc80a883460);
         if (!local7_3_m64031cc80a883460.isEmpty()) {
            local5_1_m64031cc80a883460 = true;
            arg3_m64031cc80a883460.cookingProgress[local6_2_m64031cc80a883460]++;
            if (arg3_m64031cc80a883460.cookingProgress[local6_2_m64031cc80a883460] >= arg3_m64031cc80a883460.cookingTime[local6_2_m64031cc80a883460]) {
               SingleRecipeInput local8_4_m64031cc80a883460 = new SingleRecipeInput(local7_3_m64031cc80a883460);
               ItemStack local9_5_m64031cc80a883460 = arg4_m64031cc80a883460.getRecipeFor(local8_4_m64031cc80a883460, arg0_m64031cc80a883460)
                  .map(arg2_mab16bc5d2541f39c -> arg2_mab16bc5d2541f39c.value().assemble(local8_4_m64031cc80a883460, arg0_m64031cc80a883460.registryAccess()))
                  .orElse(local7_3_m64031cc80a883460);
               if (local9_5_m64031cc80a883460.isItemEnabled(arg0_m64031cc80a883460.enabledFeatures())) {
                  Containers.dropItemStack(
                     arg0_m64031cc80a883460,
                     arg1_m64031cc80a883460.getX(),
                     arg1_m64031cc80a883460.getY(),
                     arg1_m64031cc80a883460.getZ(),
                     local9_5_m64031cc80a883460
                  );
                  arg3_m64031cc80a883460.items.set(local6_2_m64031cc80a883460, ItemStack.EMPTY);
                  arg0_m64031cc80a883460.sendBlockUpdated(arg1_m64031cc80a883460, arg2_m64031cc80a883460, arg2_m64031cc80a883460, 3);
                  arg0_m64031cc80a883460.gameEvent(GameEvent.BLOCK_CHANGE, arg1_m64031cc80a883460, GameEvent.Context.of(arg2_m64031cc80a883460));
               }
            }
         }
      }

      if (local5_1_m64031cc80a883460) {
         setChanged(arg0_m64031cc80a883460, arg1_m64031cc80a883460, arg2_m64031cc80a883460);
      }
   }

   @Override
   protected void applyImplicitComponents(BlockEntity.DataComponentInput arg0_m5da63b88b03ea560) {
      super.applyImplicitComponents(arg0_m5da63b88b03ea560);
      arg0_m5da63b88b03ea560.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyInto(this.getItems());
   }

   private void markUpdated() {
      this.setChanged();
      this.getLevel().sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), 3);
   }

   public void dowse() {
      if (this.level != null) {
         this.markUpdated();
      }
   }

   @Override
   public void removeComponentsFromTag(CompoundTag arg0_m4cb982e00e086d4d) {
      arg0_m4cb982e00e086d4d.remove("Items");
   }

   @Override
   protected void loadAdditional(CompoundTag arg0_mcfb295bc3cfd6598, HolderLookup.Provider arg1_mcfb295bc3cfd6598) {
      super.loadAdditional(arg0_mcfb295bc3cfd6598, arg1_mcfb295bc3cfd6598);
      this.items.clear();
      ContainerHelper.loadAllItems(arg0_mcfb295bc3cfd6598, this.items, arg1_mcfb295bc3cfd6598);
      if (arg0_mcfb295bc3cfd6598.contains("CookingTimes", 11)) {
         int[] local3_1_mcfb295bc3cfd6598 = arg0_mcfb295bc3cfd6598.getIntArray("CookingTimes");
         System.arraycopy(local3_1_mcfb295bc3cfd6598, 0, this.cookingProgress, 0, Math.min(this.cookingTime.length, local3_1_mcfb295bc3cfd6598.length));
      }

      if (arg0_mcfb295bc3cfd6598.contains("CookingTotalTimes", 11)) {
         int[] local3_3_mcfb295bc3cfd6598 = arg0_mcfb295bc3cfd6598.getIntArray("CookingTotalTimes");
         System.arraycopy(local3_3_mcfb295bc3cfd6598, 0, this.cookingTime, 0, Math.min(this.cookingTime.length, local3_3_mcfb295bc3cfd6598.length));
      }
   }

   @Override
   protected void saveAdditional(CompoundTag arg0_m441314067bb49144, HolderLookup.Provider arg1_m441314067bb49144) {
      super.saveAdditional(arg0_m441314067bb49144, arg1_m441314067bb49144);
      ContainerHelper.saveAllItems(arg0_m441314067bb49144, this.items, true, arg1_m441314067bb49144);
      arg0_m441314067bb49144.putIntArray("CookingTimes", this.cookingProgress);
      arg0_m441314067bb49144.putIntArray("CookingTotalTimes", this.cookingTime);
   }

   public CampfireBlockEntity(BlockPos arg0_m20191efebaa1fc50, BlockState arg1_m20191efebaa1fc50) {
      super(BlockEntityType.CAMPFIRE, arg0_m20191efebaa1fc50, arg1_m20191efebaa1fc50);
   }

   @Override
   protected void collectImplicitComponents(DataComponentMap.Builder arg0_meddfc84f4aacc66e) {
      super.collectImplicitComponents(arg0_meddfc84f4aacc66e);
      arg0_meddfc84f4aacc66e.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(this.getItems()));
   }

   @Override
   public CompoundTag getUpdateTag(HolderLookup.Provider arg0_m72f40172a8b828a1) {
      CompoundTag local2_1_m72f40172a8b828a1 = new CompoundTag();
      ContainerHelper.saveAllItems(local2_1_m72f40172a8b828a1, this.items, true, arg0_m72f40172a8b828a1);
      return local2_1_m72f40172a8b828a1;
   }

   public static void particleTick(
      Level arg0_m4363cda3343ce28b, BlockPos arg1_m4363cda3343ce28b, BlockState arg2_m4363cda3343ce28b, CampfireBlockEntity arg3_m4363cda3343ce28b
   ) {
      RandomSource local4_1_m4363cda3343ce28b = arg0_m4363cda3343ce28b.random;
      if (local4_1_m4363cda3343ce28b.nextFloat() < 0.11F) {
         for (int local5_2_m4363cda3343ce28b = 0; local5_2_m4363cda3343ce28b < local4_1_m4363cda3343ce28b.nextInt(2) + 2; local5_2_m4363cda3343ce28b++) {
            CampfireBlock.makeParticles(arg0_m4363cda3343ce28b, arg1_m4363cda3343ce28b, arg2_m4363cda3343ce28b.getValue(CampfireBlock.SIGNAL_FIRE), false);
         }
      }

      int local5_4_m4363cda3343ce28b = arg2_m4363cda3343ce28b.getValue(CampfireBlock.FACING).get2DDataValue();

      for (int local6_5_m4363cda3343ce28b = 0; local6_5_m4363cda3343ce28b < arg3_m4363cda3343ce28b.items.size(); local6_5_m4363cda3343ce28b++) {
         if (!arg3_m4363cda3343ce28b.items.get(local6_5_m4363cda3343ce28b).isEmpty() && local4_1_m4363cda3343ce28b.nextFloat() < 0.2F) {
            Direction local7_6_m4363cda3343ce28b = Direction.from2DDataValue(Math.floorMod(local6_5_m4363cda3343ce28b + local5_4_m4363cda3343ce28b, 4));
            float local8_7_m4363cda3343ce28b = 0.3125F;
            double local9_8_m4363cda3343ce28b = arg1_m4363cda3343ce28b.getX()
               + 0.5
               - local7_6_m4363cda3343ce28b.getStepX() * 0.3125F
               + local7_6_m4363cda3343ce28b.getClockWise().getStepX() * 0.3125F;
            double local11_9_m4363cda3343ce28b = arg1_m4363cda3343ce28b.getY() + 0.5;
            double local13_10_m4363cda3343ce28b = arg1_m4363cda3343ce28b.getZ()
               + 0.5
               - local7_6_m4363cda3343ce28b.getStepZ() * 0.3125F
               + local7_6_m4363cda3343ce28b.getClockWise().getStepZ() * 0.3125F;

            for (int local15_11_m4363cda3343ce28b = 0; local15_11_m4363cda3343ce28b < 4; local15_11_m4363cda3343ce28b++) {
               arg0_m4363cda3343ce28b.addParticle(
                  ParticleTypes.SMOKE, local9_8_m4363cda3343ce28b, local11_9_m4363cda3343ce28b, local13_10_m4363cda3343ce28b, 0.0, 5.0E-4, 0.0
               );
            }
         }
      }
   }

   public NonNullList<ItemStack> getItems() {
      return this.items;
   }

   @Override
   public void clearContent() {
      this.items.clear();
   }

   public boolean placeFood(ServerLevel arg0_m18e2b5495d7b8d19, @Nullable LivingEntity arg1_m18e2b5495d7b8d19, ItemStack arg2_m18e2b5495d7b8d19) {
      for (int local4_1_m18e2b5495d7b8d19 = 0; local4_1_m18e2b5495d7b8d19 < this.items.size(); local4_1_m18e2b5495d7b8d19++) {
         ItemStack local5_2_m18e2b5495d7b8d19 = this.items.get(local4_1_m18e2b5495d7b8d19);
         if (local5_2_m18e2b5495d7b8d19.isEmpty()) {
            Optional<RecipeHolder<net.minecraft.world.item.crafting.CampfireCookingRecipe>> local6_3_m18e2b5495d7b8d19 = arg0_m18e2b5495d7b8d19.recipeAccess()
               .getRecipeFor(RecipeType.CAMPFIRE_COOKING, new SingleRecipeInput(arg2_m18e2b5495d7b8d19), arg0_m18e2b5495d7b8d19);
            if (local6_3_m18e2b5495d7b8d19.isEmpty()) {
               return false;
            }

            this.cookingTime[local4_1_m18e2b5495d7b8d19] = local6_3_m18e2b5495d7b8d19.get().value().cookingTime();
            this.cookingProgress[local4_1_m18e2b5495d7b8d19] = 0;
            this.items.set(local4_1_m18e2b5495d7b8d19, arg2_m18e2b5495d7b8d19.consumeAndReturn(1, arg1_m18e2b5495d7b8d19));
            arg0_m18e2b5495d7b8d19.gameEvent(GameEvent.BLOCK_CHANGE, this.getBlockPos(), GameEvent.Context.of(arg1_m18e2b5495d7b8d19, this.getBlockState()));
            this.markUpdated();
            return true;
         }
      }

      return false;
   }
}
