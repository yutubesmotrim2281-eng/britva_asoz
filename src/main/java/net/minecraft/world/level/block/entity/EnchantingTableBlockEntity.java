package net.minecraft.world.level.block.entity;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Nameable;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class EnchantingTableBlockEntity extends BlockEntity implements Nameable {
   public int time;
   public float flip;
   public float oFlip;
   public float flipT;
   public float flipA;
   public float open;
   public float oOpen;
   public float rot;
   public float oRot;
   public float tRot;
   private static final RandomSource RANDOM = RandomSource.create();
   @Nullable
   private Component name;

   @Override
   public void removeComponentsFromTag(CompoundTag arg0_m70dc598867839756) {
      arg0_m70dc598867839756.remove("CustomName");
   }

   @Override
   protected void loadAdditional(CompoundTag arg0_m62b8c9e037db16ea, HolderLookup.Provider arg1_m62b8c9e037db16ea) {
      super.loadAdditional(arg0_m62b8c9e037db16ea, arg1_m62b8c9e037db16ea);
      if (arg0_m62b8c9e037db16ea.contains("CustomName", 8)) {
         this.name = parseCustomNameSafe(arg0_m62b8c9e037db16ea.getString("CustomName"), arg1_m62b8c9e037db16ea);
      }
   }

   public static void bookAnimationTick(
      Level arg0_m2541d9f8add927de, BlockPos arg1_m2541d9f8add927de, BlockState arg2_m2541d9f8add927de, EnchantingTableBlockEntity arg3_m2541d9f8add927de
   ) {
      arg3_m2541d9f8add927de.oOpen = arg3_m2541d9f8add927de.open;
      arg3_m2541d9f8add927de.oRot = arg3_m2541d9f8add927de.rot;
      Player local4_1_m2541d9f8add927de = arg0_m2541d9f8add927de.getNearestPlayer(
         arg1_m2541d9f8add927de.getX() + 0.5, arg1_m2541d9f8add927de.getY() + 0.5, arg1_m2541d9f8add927de.getZ() + 0.5, 3.0, false
      );
      if (local4_1_m2541d9f8add927de != null) {
         double local5_2_m2541d9f8add927de = local4_1_m2541d9f8add927de.getX() - (arg1_m2541d9f8add927de.getX() + 0.5);
         double local7_3_m2541d9f8add927de = local4_1_m2541d9f8add927de.getZ() - (arg1_m2541d9f8add927de.getZ() + 0.5);
         arg3_m2541d9f8add927de.tRot = (float)Mth.atan2(local7_3_m2541d9f8add927de, local5_2_m2541d9f8add927de);
         arg3_m2541d9f8add927de.open += 0.1F;
         if (arg3_m2541d9f8add927de.open < 0.5F || RANDOM.nextInt(40) == 0) {
            float local9_5_m2541d9f8add927de = arg3_m2541d9f8add927de.flipT;

            do {
               arg3_m2541d9f8add927de.flipT = arg3_m2541d9f8add927de.flipT + (RANDOM.nextInt(4) - RANDOM.nextInt(4));
            } while (local9_5_m2541d9f8add927de == arg3_m2541d9f8add927de.flipT);
         }
      } else {
         arg3_m2541d9f8add927de.tRot += 0.02F;
         arg3_m2541d9f8add927de.open -= 0.1F;
      }

      while (arg3_m2541d9f8add927de.rot >= (float) Math.PI) {
         arg3_m2541d9f8add927de.rot -= (float) (Math.PI * 2);
      }

      while (arg3_m2541d9f8add927de.rot < (float) -Math.PI) {
         arg3_m2541d9f8add927de.rot += (float) (Math.PI * 2);
      }

      while (arg3_m2541d9f8add927de.tRot >= (float) Math.PI) {
         arg3_m2541d9f8add927de.tRot -= (float) (Math.PI * 2);
      }

      while (arg3_m2541d9f8add927de.tRot < (float) -Math.PI) {
         arg3_m2541d9f8add927de.tRot += (float) (Math.PI * 2);
      }

      float local5_13_m2541d9f8add927de = arg3_m2541d9f8add927de.tRot - arg3_m2541d9f8add927de.rot;

      while (local5_13_m2541d9f8add927de >= (float) Math.PI) {
         local5_13_m2541d9f8add927de -= (float) (Math.PI * 2);
      }

      while (local5_13_m2541d9f8add927de < (float) -Math.PI) {
         local5_13_m2541d9f8add927de += (float) (Math.PI * 2);
      }

      arg3_m2541d9f8add927de.rot += local5_13_m2541d9f8add927de * 0.4F;
      arg3_m2541d9f8add927de.open = Mth.clamp(arg3_m2541d9f8add927de.open, 0.0F, 1.0F);
      arg3_m2541d9f8add927de.time++;
      arg3_m2541d9f8add927de.oFlip = arg3_m2541d9f8add927de.flip;
      float local6_16_m2541d9f8add927de = (arg3_m2541d9f8add927de.flipT - arg3_m2541d9f8add927de.flip) * 0.4F;
      float local7_17_m2541d9f8add927de = 0.2F;
      local6_16_m2541d9f8add927de = Mth.clamp(local6_16_m2541d9f8add927de, -0.2F, 0.2F);
      arg3_m2541d9f8add927de.flipA = arg3_m2541d9f8add927de.flipA + (local6_16_m2541d9f8add927de - arg3_m2541d9f8add927de.flipA) * 0.9F;
      arg3_m2541d9f8add927de.flip = arg3_m2541d9f8add927de.flip + arg3_m2541d9f8add927de.flipA;
   }

   @Override
   protected void saveAdditional(CompoundTag arg0_m50f5f7c33ca7c021, HolderLookup.Provider arg1_m50f5f7c33ca7c021) {
      super.saveAdditional(arg0_m50f5f7c33ca7c021, arg1_m50f5f7c33ca7c021);
      if (this.hasCustomName()) {
         arg0_m50f5f7c33ca7c021.putString("CustomName", Component.Serializer.toJson(this.name, arg1_m50f5f7c33ca7c021));
      }
   }

   public void setCustomName(@Nullable Component arg0_mb56e44d96346ffcd) {
      this.name = arg0_mb56e44d96346ffcd;
   }

   @Nullable
   @Override
   public Component getCustomName() {
      return this.name;
   }

   @Override
   protected void collectImplicitComponents(DataComponentMap.Builder arg0_mcaa2d0566aa1a7f5) {
      super.collectImplicitComponents(arg0_mcaa2d0566aa1a7f5);
      arg0_mcaa2d0566aa1a7f5.set(DataComponents.CUSTOM_NAME, this.name);
   }

   public EnchantingTableBlockEntity(BlockPos arg0_m603238aa87abb889, BlockState arg1_m603238aa87abb889) {
      super(BlockEntityType.ENCHANTING_TABLE, arg0_m603238aa87abb889, arg1_m603238aa87abb889);
   }

   @Override
   protected void applyImplicitComponents(BlockEntity.DataComponentInput arg0_me13fb52dbdfba6e1) {
      super.applyImplicitComponents(arg0_me13fb52dbdfba6e1);
      this.name = arg0_me13fb52dbdfba6e1.get(DataComponents.CUSTOM_NAME);
   }

   @Override
   public Component getName() {
      return this.name != null ? this.name : Component.translatable("container.enchant");
   }
}
