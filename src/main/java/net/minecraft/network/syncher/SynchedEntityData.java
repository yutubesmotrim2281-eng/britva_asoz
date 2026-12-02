package net.minecraft.network.syncher;

import com.mojang.logging.LogUtils;
import io.netty.handler.codec.DecoderException;
import io.netty.handler.codec.EncoderException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import javax.annotation.Nullable;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.util.ClassTreeIdRegistry;
import org.apache.commons.lang3.ObjectUtils;
import org.slf4j.Logger;

public class SynchedEntityData {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final int MAX_ID_VALUE = 254;
   static final ClassTreeIdRegistry ID_REGISTRY = new ClassTreeIdRegistry();
   private final SyncedDataHolder entity;
   private final SynchedEntityData.DataItem<?>[] itemsById;
   private boolean isDirty;

   public <T> void set(EntityDataAccessor<T> arg0_m45dc99bdd3eff5cb, T arg1_m45dc99bdd3eff5cb) {
      this.set(arg0_m45dc99bdd3eff5cb, arg1_m45dc99bdd3eff5cb, false);
   }

   private <T> SynchedEntityData.DataItem<T> getItem(EntityDataAccessor<T> arg0_me13388acd1bd43ba) {
      return (SynchedEntityData.DataItem<T>)this.itemsById[arg0_me13388acd1bd43ba.id()];
   }

   public <T> void set(EntityDataAccessor<T> arg0_m9573ab4f8d64300f, T arg1_m9573ab4f8d64300f, boolean arg2_m9573ab4f8d64300f) {
      SynchedEntityData.DataItem<T> local4_1_m9573ab4f8d64300f = this.getItem(arg0_m9573ab4f8d64300f);
      if (arg2_m9573ab4f8d64300f || ObjectUtils.notEqual(arg1_m9573ab4f8d64300f, local4_1_m9573ab4f8d64300f.getValue())) {
         local4_1_m9573ab4f8d64300f.setValue(arg1_m9573ab4f8d64300f);
         this.entity.onSyncedDataUpdated(arg0_m9573ab4f8d64300f);
         local4_1_m9573ab4f8d64300f.setDirty(true);
         this.isDirty = true;
      }
   }

   @Nullable
   public List<SynchedEntityData.DataValue<?>> getNonDefaultValues() {
      List<SynchedEntityData.DataValue<?>> local1_1_m8960b2e42b9730b8 = null;

      for (SynchedEntityData.DataItem<?> local5_3_m8960b2e42b9730b8 : this.itemsById) {
         if (!local5_3_m8960b2e42b9730b8.isSetToDefault()) {
            if (local1_1_m8960b2e42b9730b8 == null) {
               local1_1_m8960b2e42b9730b8 = new ArrayList<>();
            }

            local1_1_m8960b2e42b9730b8.add(local5_3_m8960b2e42b9730b8.value());
         }
      }

      return local1_1_m8960b2e42b9730b8;
   }

   @Nullable
   public List<SynchedEntityData.DataValue<?>> packDirty() {
      if (!this.isDirty) {
         return null;
      }

      this.isDirty = false;
      List<SynchedEntityData.DataValue<?>> local1_2_mf4161a0b8511afa8 = new ArrayList<>();

      for (SynchedEntityData.DataItem<?> local5_4_mf4161a0b8511afa8 : this.itemsById) {
         if (local5_4_mf4161a0b8511afa8.isDirty()) {
            local5_4_mf4161a0b8511afa8.setDirty(false);
            local1_2_mf4161a0b8511afa8.add(local5_4_mf4161a0b8511afa8.value());
         }
      }

      return local1_2_mf4161a0b8511afa8;
   }

   public void assignValues(List<SynchedEntityData.DataValue<?>> arg0_m6720d4017e813e6d) {
      for (SynchedEntityData.DataValue<?> local3_2_m6720d4017e813e6d : arg0_m6720d4017e813e6d) {
         SynchedEntityData.DataItem<?> local4_3_m6720d4017e813e6d = this.itemsById[local3_2_m6720d4017e813e6d.id];
         this.assignValue(local4_3_m6720d4017e813e6d, local3_2_m6720d4017e813e6d);
         this.entity.onSyncedDataUpdated(local4_3_m6720d4017e813e6d.getAccessor());
      }

      this.entity.onSyncedDataUpdated(arg0_m6720d4017e813e6d);
   }

   private <T> void assignValue(SynchedEntityData.DataItem<T> arg0_m65e79a2b466c82b7, SynchedEntityData.DataValue<?> arg1_m65e79a2b466c82b7) {
      if (!Objects.equals(arg1_m65e79a2b466c82b7.serializer(), arg0_m65e79a2b466c82b7.accessor.serializer())) {
         throw new IllegalStateException(
            String.format(
               Locale.ROOT,
               "Invalid entity data item type for field %d on entity %s: old=%s(%s), new=%s(%s)",
               arg0_m65e79a2b466c82b7.accessor.id(),
               this.entity,
               arg0_m65e79a2b466c82b7.value,
               arg0_m65e79a2b466c82b7.value.getClass(),
               arg1_m65e79a2b466c82b7.value,
               arg1_m65e79a2b466c82b7.value.getClass()
            )
         );
      }

      arg0_m65e79a2b466c82b7.setValue((T)arg1_m65e79a2b466c82b7.value);
   }

   public static <T> EntityDataAccessor<T> defineId(Class<? extends SyncedDataHolder> arg0_mec4bff4f69336f45, EntityDataSerializer<T> arg1_mec4bff4f69336f45) {
      if (LOGGER.isDebugEnabled()) {
         try {
            Class<?> local2_2_mec4bff4f69336f45 = Class.forName(Thread.currentThread().getStackTrace()[2].getClassName());
            if (!local2_2_mec4bff4f69336f45.equals(arg0_mec4bff4f69336f45)) {
               LOGGER.debug("defineId called for: {} from {}", arg0_mec4bff4f69336f45, local2_2_mec4bff4f69336f45, new RuntimeException());
            }
         } catch (ClassNotFoundException var3) {
         }
      }

      int local2_6_mec4bff4f69336f45 = ID_REGISTRY.define(arg0_mec4bff4f69336f45);
      if (local2_6_mec4bff4f69336f45 > 254) {
         throw new IllegalArgumentException("Data value id is too big with " + local2_6_mec4bff4f69336f45 + "! (Max is 254)");
      } else {
         return arg1_mec4bff4f69336f45.createAccessor(local2_6_mec4bff4f69336f45);
      }
   }

   SynchedEntityData(SyncedDataHolder arg0_m3c7c9c7948f90df2, SynchedEntityData.DataItem<?>[] arg1_m3c7c9c7948f90df2) {
      this.entity = arg0_m3c7c9c7948f90df2;
      this.itemsById = arg1_m3c7c9c7948f90df2;
   }

   public boolean isDirty() {
      return this.isDirty;
   }

   public <T> T get(EntityDataAccessor<T> arg0_md33db0f846b097c9) {
      return this.getItem(arg0_md33db0f846b097c9).getValue();
   }

   public static class Builder {
      private final SyncedDataHolder entity;
      private final SynchedEntityData.DataItem<?>[] itemsById;

      public Builder(SyncedDataHolder arg0_mdb74cf6876b90b78) {
         this.entity = arg0_mdb74cf6876b90b78;
         this.itemsById = new SynchedEntityData.DataItem[SynchedEntityData.ID_REGISTRY.getCount(arg0_mdb74cf6876b90b78.getClass())];
      }

      public <T> SynchedEntityData.Builder define(EntityDataAccessor<T> arg0_mfff5b54bfe5bcc03, T arg1_mfff5b54bfe5bcc03) {
         int local3_1_mfff5b54bfe5bcc03 = arg0_mfff5b54bfe5bcc03.id();
         if (local3_1_mfff5b54bfe5bcc03 > this.itemsById.length) {
            throw new IllegalArgumentException("Data value id is too big with " + local3_1_mfff5b54bfe5bcc03 + "! (Max is " + this.itemsById.length + ")");
         }

         if (this.itemsById[local3_1_mfff5b54bfe5bcc03] != null) {
            throw new IllegalArgumentException("Duplicate id value for " + local3_1_mfff5b54bfe5bcc03 + "!");
         }

         if (EntityDataSerializers.getSerializedId(arg0_mfff5b54bfe5bcc03.serializer()) < 0) {
            throw new IllegalArgumentException("Unregistered serializer " + arg0_mfff5b54bfe5bcc03.serializer() + " for " + local3_1_mfff5b54bfe5bcc03 + "!");
         }

         this.itemsById[arg0_mfff5b54bfe5bcc03.id()] = new SynchedEntityData.DataItem<>(arg0_mfff5b54bfe5bcc03, arg1_mfff5b54bfe5bcc03);
         return this;
      }

      public SynchedEntityData build() {
         for (int local1_1_m47ed18d2192e6f80 = 0; local1_1_m47ed18d2192e6f80 < this.itemsById.length; local1_1_m47ed18d2192e6f80++) {
            if (this.itemsById[local1_1_m47ed18d2192e6f80] == null) {
               throw new IllegalStateException("Entity " + this.entity.getClass() + " has not defined synched data value " + local1_1_m47ed18d2192e6f80);
            }
         }

         return new SynchedEntityData(this.entity, this.itemsById);
      }
   }

   public static class DataItem<T> {
      final EntityDataAccessor<T> accessor;
      T value;
      private final T initialValue;
      private boolean dirty;

      public DataItem(EntityDataAccessor<T> arg0_m4b19ea637357e60d, T arg1_m4b19ea637357e60d) {
         this.accessor = arg0_m4b19ea637357e60d;
         this.initialValue = arg1_m4b19ea637357e60d;
         this.value = arg1_m4b19ea637357e60d;
      }

      public boolean isSetToDefault() {
         return this.initialValue.equals(this.value);
      }

      public void setValue(T arg0_m64a2dda34d457734) {
         this.value = arg0_m64a2dda34d457734;
      }

      public T getValue() {
         return this.value;
      }

      public void setDirty(boolean arg0_m145390187be52321) {
         this.dirty = arg0_m145390187be52321;
      }

      public boolean isDirty() {
         return this.dirty;
      }

      public EntityDataAccessor<T> getAccessor() {
         return this.accessor;
      }

      public SynchedEntityData.DataValue<T> value() {
         return SynchedEntityData.DataValue.create(this.accessor, this.value);
      }
   }

   public record DataValue<T>(int id, EntityDataSerializer<T> serializer, T value) {
      public static <T> SynchedEntityData.DataValue<T> create(EntityDataAccessor<T> arg0_mfaa67fcfdac61295, T arg1_mfaa67fcfdac61295) {
         EntityDataSerializer<T> local2_1_mfaa67fcfdac61295 = arg0_mfaa67fcfdac61295.serializer();
         return new SynchedEntityData.DataValue<>(
            arg0_mfaa67fcfdac61295.id(), local2_1_mfaa67fcfdac61295, local2_1_mfaa67fcfdac61295.copy(arg1_mfaa67fcfdac61295)
         );
      }

      private static <T> SynchedEntityData.DataValue<T> read(
         RegistryFriendlyByteBuf arg0_mc4919fd88e94b586, int arg1_mc4919fd88e94b586, EntityDataSerializer<T> arg2_mc4919fd88e94b586
      ) {
         return new SynchedEntityData.DataValue<>(arg1_mc4919fd88e94b586, arg2_mc4919fd88e94b586, arg2_mc4919fd88e94b586.codec().decode(arg0_mc4919fd88e94b586));
      }

      public void write(RegistryFriendlyByteBuf arg0_m586300ee1ea68b32) {
         int local2_1_m586300ee1ea68b32 = EntityDataSerializers.getSerializedId(this.serializer);
         if (local2_1_m586300ee1ea68b32 < 0) {
            throw new EncoderException("Unknown serializer type " + this.serializer);
         }

         arg0_m586300ee1ea68b32.writeByte(this.id);
         arg0_m586300ee1ea68b32.writeVarInt(local2_1_m586300ee1ea68b32);
         this.serializer.codec().encode(arg0_m586300ee1ea68b32, this.value);
      }

      public static SynchedEntityData.DataValue<?> read(RegistryFriendlyByteBuf arg0_m6cb495ae7349a179, int arg1_m6cb495ae7349a179) {
         int local2_1_m6cb495ae7349a179 = arg0_m6cb495ae7349a179.readVarInt();
         EntityDataSerializer<?> local3_2_m6cb495ae7349a179 = EntityDataSerializers.getSerializer(local2_1_m6cb495ae7349a179);
         if (local3_2_m6cb495ae7349a179 == null) {
            throw new DecoderException("Unknown serializer type " + local2_1_m6cb495ae7349a179);
         } else {
            return read(arg0_m6cb495ae7349a179, arg1_m6cb495ae7349a179, local3_2_m6cb495ae7349a179);
         }
      }
   }
}
