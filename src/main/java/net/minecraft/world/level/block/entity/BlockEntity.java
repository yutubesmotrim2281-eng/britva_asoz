package net.minecraft.world.level.block.entity;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import java.util.HashSet;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.CrashReportCategory;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.PatchedDataComponentMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.slf4j.Logger;

public abstract class BlockEntity {
   private static final Logger LOGGER = LogUtils.getLogger();
   private final BlockEntityType<?> type;
   @Nullable
   protected Level level;
   protected final BlockPos worldPosition;
   protected boolean remove;
   private BlockState blockState;
   private DataComponentMap components = DataComponentMap.EMPTY;

   public final void applyComponents(DataComponentMap arg0_mdd1ed3b20eca0971, DataComponentPatch arg1_mdd1ed3b20eca0971) {
      final Set<DataComponentType<?>> local3_1_mdd1ed3b20eca0971 = new HashSet<>();
      local3_1_mdd1ed3b20eca0971.add(DataComponents.BLOCK_ENTITY_DATA);
      local3_1_mdd1ed3b20eca0971.add(DataComponents.BLOCK_STATE);
      final DataComponentMap local4_2_mdd1ed3b20eca0971 = PatchedDataComponentMap.fromPatch(arg0_mdd1ed3b20eca0971, arg1_mdd1ed3b20eca0971);
      this.applyImplicitComponents(new BlockEntity.DataComponentInput() {
         @Nullable
         @Override
         public <T> T get(DataComponentType<T> var1) {
            local3_1_mdd1ed3b20eca0971.add(var1);
            return local4_2_mdd1ed3b20eca0971.get(var1);
         }

         @Override
         public <T> T getOrDefault(DataComponentType<? extends T> var1, T var2) {
            local3_1_mdd1ed3b20eca0971.add(var1);
            return local4_2_mdd1ed3b20eca0971.getOrDefault(var1, (T)var2);
         }
      });
      DataComponentPatch local5_3_mdd1ed3b20eca0971 = arg1_mdd1ed3b20eca0971.forget(local3_1_mdd1ed3b20eca0971::contains);
      this.components = local5_3_mdd1ed3b20eca0971.split().added();
   }

   @Deprecated
   public void removeComponentsFromTag(CompoundTag arg0_meb691737ca703bf6) {
   }

   public boolean triggerEvent(int arg0_me2dc1f071d31623b, int arg1_me2dc1f071d31623b) {
      return false;
   }

   public final CompoundTag saveCustomOnly(HolderLookup.Provider arg0_m8d07c7b0837007cd) {
      CompoundTag local2_1_m8d07c7b0837007cd = new CompoundTag();
      this.saveAdditional(local2_1_m8d07c7b0837007cd, arg0_m8d07c7b0837007cd);
      return local2_1_m8d07c7b0837007cd;
   }

   public void setChanged() {
      if (this.level != null) {
         setChanged(this.level, this.worldPosition, this.blockState);
      }
   }

   public final CompoundTag saveWithFullMetadata(HolderLookup.Provider arg0_mea004137300c6247) {
      CompoundTag local2_1_mea004137300c6247 = this.saveWithoutMetadata(arg0_mea004137300c6247);
      this.saveMetadata(local2_1_mea004137300c6247);
      return local2_1_mea004137300c6247;
   }

   public BlockEntityType<?> getType() {
      return this.type;
   }

   public final CompoundTag saveWithoutMetadata(HolderLookup.Provider arg0_mdcb91fdadfb5ce15) {
      CompoundTag local2_1_mdcb91fdadfb5ce15 = new CompoundTag();
      this.saveAdditional(local2_1_mdcb91fdadfb5ce15, arg0_mdcb91fdadfb5ce15);
      BlockEntity.ComponentHelper.COMPONENTS_CODEC
         .encodeStart(arg0_mdcb91fdadfb5ce15.createSerializationContext(NbtOps.INSTANCE), this.components)
         .resultOrPartial(arg0_m620c6bfaaa0b8fe3 -> LOGGER.warn("Failed to save components: {}", arg0_m620c6bfaaa0b8fe3))
         .ifPresent(arg1_m69b8daed452fc001 -> local2_1_mdcb91fdadfb5ce15.merge((CompoundTag)arg1_m69b8daed452fc001));
      return local2_1_mdcb91fdadfb5ce15;
   }

   public final void loadWithComponents(CompoundTag arg0_mcfd1143772c5489e, HolderLookup.Provider arg1_mcfd1143772c5489e) {
      this.loadAdditional(arg0_mcfd1143772c5489e, arg1_mcfd1143772c5489e);
      BlockEntity.ComponentHelper.COMPONENTS_CODEC
         .parse(arg1_mcfd1143772c5489e.createSerializationContext(NbtOps.INSTANCE), arg0_mcfd1143772c5489e)
         .resultOrPartial(arg0_m4d15c6d094c0b01b -> LOGGER.warn("Failed to load components: {}", arg0_m4d15c6d094c0b01b))
         .ifPresent(arg0_m007632b2ded15d6e -> this.components = arg0_m007632b2ded15d6e);
   }

   public final DataComponentMap collectComponents() {
      DataComponentMap.Builder local1_1_m19e37a58a6743ae0 = DataComponentMap.builder();
      local1_1_m19e37a58a6743ae0.addAll(this.components);
      this.collectImplicitComponents(local1_1_m19e37a58a6743ae0);
      return local1_1_m19e37a58a6743ae0.build();
   }

   public void setLevel(Level arg0_mc173e5055de32c3c) {
      this.level = arg0_mc173e5055de32c3c;
   }

   public boolean isValidBlockState(BlockState arg0_m3854faaf44cfe623) {
      return this.type.isValid(arg0_m3854faaf44cfe623);
   }

   public boolean hasLevel() {
      return this.level != null;
   }

   public DataComponentMap components() {
      return this.components;
   }

   public final void applyComponentsFromItemStack(ItemStack arg0_m1756e64ba3b05d48) {
      this.applyComponents(arg0_m1756e64ba3b05d48.getPrototype(), arg0_m1756e64ba3b05d48.getComponentsPatch());
   }

   private void saveId(CompoundTag arg0_m2b649e338038638b) {
      ResourceLocation local2_1_m2b649e338038638b = BlockEntityType.getKey(this.getType());
      if (local2_1_m2b649e338038638b == null) {
         throw new RuntimeException(this.getClass() + " is missing a mapping! This is a bug!");
      }

      arg0_m2b649e338038638b.putString("id", local2_1_m2b649e338038638b.toString());
   }

   public void clearRemoved() {
      this.remove = false;
   }

   @Nullable
   public Level getLevel() {
      return this.level;
   }

   public BlockEntity(BlockEntityType<?> arg0_m2dc8c58bf5759e58, BlockPos arg1_m2dc8c58bf5759e58, BlockState arg2_m2dc8c58bf5759e58) {
      this.type = arg0_m2dc8c58bf5759e58;
      this.worldPosition = arg1_m2dc8c58bf5759e58.immutable();
      this.validateBlockState(arg2_m2dc8c58bf5759e58);
      this.blockState = arg2_m2dc8c58bf5759e58;
   }

   protected void applyImplicitComponents(BlockEntity.DataComponentInput arg0_me3c99fada359212b) {
   }

   public BlockPos getBlockPos() {
      return this.worldPosition;
   }

   public BlockState getBlockState() {
      return this.blockState;
   }

   private void saveMetadata(CompoundTag arg0_m7563bbe5120565d3) {
      this.saveId(arg0_m7563bbe5120565d3);
      arg0_m7563bbe5120565d3.putInt("x", this.worldPosition.getX());
      arg0_m7563bbe5120565d3.putInt("y", this.worldPosition.getY());
      arg0_m7563bbe5120565d3.putInt("z", this.worldPosition.getZ());
   }

   protected void saveAdditional(CompoundTag arg0_m07e8c6f26e4211d5, HolderLookup.Provider arg1_m07e8c6f26e4211d5) {
   }

   public void setComponents(DataComponentMap arg0_mdbc491927c06ea79) {
      this.components = arg0_mdbc491927c06ea79;
   }

   public final CompoundTag saveWithId(HolderLookup.Provider arg0_m8ffd1359def5990d) {
      CompoundTag local2_1_m8ffd1359def5990d = this.saveWithoutMetadata(arg0_m8ffd1359def5990d);
      this.saveId(local2_1_m8ffd1359def5990d);
      return local2_1_m8ffd1359def5990d;
   }

   public final void loadCustomOnly(CompoundTag arg0_mdef119f8c854fdd2, HolderLookup.Provider arg1_mdef119f8c854fdd2) {
      this.loadAdditional(arg0_mdef119f8c854fdd2, arg1_mdef119f8c854fdd2);
   }

   @Nullable
   public static Component parseCustomNameSafe(String arg0_m965279b6317cf96d, HolderLookup.Provider arg1_m965279b6317cf96d) {
      try {
         return Component.Serializer.fromJson(arg0_m965279b6317cf96d, arg1_m965279b6317cf96d);
      } catch (Exception local2_3_m965279b6317cf96d) {
         LOGGER.warn("Failed to parse custom name from string '{}', discarding", arg0_m965279b6317cf96d, local2_3_m965279b6317cf96d);
         return null;
      }
   }

   public void setRemoved() {
      this.remove = true;
   }

   private void validateBlockState(BlockState arg0_m834b3e4c67aace8e) {
      if (!this.isValidBlockState(arg0_m834b3e4c67aace8e)) {
         throw new IllegalStateException(
            "Invalid block entity " + this.getNameForReporting() + " state at " + this.worldPosition + ", got " + arg0_m834b3e4c67aace8e
         );
      }
   }

   public final CompoundTag saveCustomAndMetadata(HolderLookup.Provider arg0_m257db475de866029) {
      CompoundTag local2_1_m257db475de866029 = this.saveCustomOnly(arg0_m257db475de866029);
      this.saveMetadata(local2_1_m257db475de866029);
      return local2_1_m257db475de866029;
   }

   public static BlockPos getPosFromTag(CompoundTag arg0_mf2e77c5d9b70cb00) {
      return new BlockPos(arg0_mf2e77c5d9b70cb00.getInt("x"), arg0_mf2e77c5d9b70cb00.getInt("y"), arg0_mf2e77c5d9b70cb00.getInt("z"));
   }

   @Nullable
   public Packet<ClientGamePacketListener> getUpdatePacket() {
      return null;
   }

   private String getNameForReporting() {
      return BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(this.getType()) + " // " + this.getClass().getCanonicalName();
   }

   @Deprecated
   public void setBlockState(BlockState arg0_mabd35e2f52cc72b5) {
      this.validateBlockState(arg0_mabd35e2f52cc72b5);
      this.blockState = arg0_mabd35e2f52cc72b5;
   }

   protected void collectImplicitComponents(DataComponentMap.Builder arg0_mb95232feebeafc5c) {
   }

   protected void loadAdditional(CompoundTag arg0_mf80fcc0b36b87663, HolderLookup.Provider arg1_mf80fcc0b36b87663) {
   }

   public boolean isRemoved() {
      return this.remove;
   }

   @Nullable
   public static BlockEntity loadStatic(
      BlockPos arg0_m7cbe4f00dc4a53cd, BlockState arg1_m7cbe4f00dc4a53cd, CompoundTag arg2_m7cbe4f00dc4a53cd, HolderLookup.Provider arg3_m7cbe4f00dc4a53cd
   ) {
      String local4_1_m7cbe4f00dc4a53cd = arg2_m7cbe4f00dc4a53cd.getString("id");
      ResourceLocation local5_2_m7cbe4f00dc4a53cd = ResourceLocation.tryParse(local4_1_m7cbe4f00dc4a53cd);
      if (local5_2_m7cbe4f00dc4a53cd == null) {
         LOGGER.error("Block entity has invalid type: {}", local4_1_m7cbe4f00dc4a53cd);
         return null;
      } else {
         return BuiltInRegistries.BLOCK_ENTITY_TYPE.getOptional(local5_2_m7cbe4f00dc4a53cd).map(arg3_m58fd000adc906390 -> {
            try {
               return arg3_m58fd000adc906390.create(arg0_m7cbe4f00dc4a53cd, arg1_m7cbe4f00dc4a53cd);
            } catch (Throwable local4_3_m58fd000adc906390) {
               LOGGER.error("Failed to create block entity {}", local4_1_m7cbe4f00dc4a53cd, local4_3_m58fd000adc906390);
               return null;
            }
         }).map(arg3_mf08d2884461b2f3e -> {
            try {
               arg3_mf08d2884461b2f3e.loadWithComponents(arg2_m7cbe4f00dc4a53cd, arg3_m7cbe4f00dc4a53cd);
               return (BlockEntity)arg3_mf08d2884461b2f3e;
            } catch (Throwable local4_3_mf08d2884461b2f3e) {
               LOGGER.error("Failed to load data for block entity {}", local4_1_m7cbe4f00dc4a53cd, local4_3_mf08d2884461b2f3e);
               return null;
            }
         }).orElseGet(() -> {
            LOGGER.warn("Skipping BlockEntity with id {}", local4_1_m7cbe4f00dc4a53cd);
            return null;
         });
      }
   }

   public CompoundTag getUpdateTag(HolderLookup.Provider arg0_m0ad8c5c67faf34cf) {
      return new CompoundTag();
   }

   public void fillCrashReportCategory(CrashReportCategory arg0_m55be1e034721fb7a) {
      arg0_m55be1e034721fb7a.setDetail("Name", this::getNameForReporting);
      if (this.level != null) {
         CrashReportCategory.populateBlockDetails(arg0_m55be1e034721fb7a, this.level, this.worldPosition, this.getBlockState());
         CrashReportCategory.populateBlockDetails(arg0_m55be1e034721fb7a, this.level, this.worldPosition, this.level.getBlockState(this.worldPosition));
      }
   }

   public static void addEntityType(CompoundTag arg0_medf809b551a7d017, BlockEntityType<?> arg1_medf809b551a7d017) {
      arg0_medf809b551a7d017.putString("id", BlockEntityType.getKey(arg1_medf809b551a7d017).toString());
   }

   protected static void setChanged(Level arg0_mba9a59cbbc560916, BlockPos arg1_mba9a59cbbc560916, BlockState arg2_mba9a59cbbc560916) {
      arg0_mba9a59cbbc560916.blockEntityChanged(arg1_mba9a59cbbc560916);
      if (!arg2_mba9a59cbbc560916.isAir()) {
         arg0_mba9a59cbbc560916.updateNeighbourForOutputSignal(arg1_mba9a59cbbc560916, arg2_mba9a59cbbc560916.getBlock());
      }
   }

   static class ComponentHelper {
      public static final Codec<DataComponentMap> COMPONENTS_CODEC = DataComponentMap.CODEC.optionalFieldOf("components", DataComponentMap.EMPTY).codec();

      private ComponentHelper() {
      }
   }

   protected interface DataComponentInput {
      @Nullable
      <T> T get(DataComponentType<T> var1);

      <T> T getOrDefault(DataComponentType<? extends T> var1, T var2);
   }
}
