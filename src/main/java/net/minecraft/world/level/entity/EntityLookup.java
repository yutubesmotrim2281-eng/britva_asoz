package net.minecraft.world.level.entity;

import com.google.common.collect.Iterables;
import com.google.common.collect.Maps;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.ints.Int2ObjectLinkedOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import java.util.Map;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.util.AbortableIterationConsumer;
import org.slf4j.Logger;

public class EntityLookup<T extends EntityAccess> {
   private static final Logger LOGGER = LogUtils.getLogger();
   private final Int2ObjectMap<T> byId = new Int2ObjectLinkedOpenHashMap<>();
   private final Map<UUID, T> byUuid = Maps.newHashMap();

   public Iterable<T> getAllEntities() {
      return Iterables.unmodifiableIterable(this.byId.values());
   }

   @Nullable
   public T getEntity(UUID arg0_m80032d7b2e02bc77) {
      return this.byUuid.get(arg0_m80032d7b2e02bc77);
   }

   public void remove(T arg0_mb5d49c2ef16f0ea4) {
      this.byUuid.remove(arg0_mb5d49c2ef16f0ea4.getUUID());
      this.byId.remove(arg0_mb5d49c2ef16f0ea4.getId());
   }

   @Nullable
   public T getEntity(int arg0_mbbcf0eafe8c77341) {
      return this.byId.get(arg0_mbbcf0eafe8c77341);
   }

   public void add(T arg0_me9c5c0546ba1114f) {
      UUID local2_1_me9c5c0546ba1114f = arg0_me9c5c0546ba1114f.getUUID();
      if (this.byUuid.containsKey(local2_1_me9c5c0546ba1114f)) {
         LOGGER.warn("Duplicate entity UUID {}: {}", local2_1_me9c5c0546ba1114f, arg0_me9c5c0546ba1114f);
      } else {
         this.byUuid.put(local2_1_me9c5c0546ba1114f, arg0_me9c5c0546ba1114f);
         this.byId.put(arg0_me9c5c0546ba1114f.getId(), arg0_me9c5c0546ba1114f);
      }
   }

   public <U extends T> void getEntities(EntityTypeTest<T, U> arg0_m18c555b1822a9f26, AbortableIterationConsumer<U> arg1_m18c555b1822a9f26) {
      for (T local4_2_m18c555b1822a9f26 : this.byId.values()) {
         U local5_3_m18c555b1822a9f26 = (U)arg0_m18c555b1822a9f26.tryCast(local4_2_m18c555b1822a9f26);
         if (local5_3_m18c555b1822a9f26 != null && arg1_m18c555b1822a9f26.accept(local5_3_m18c555b1822a9f26).shouldAbort()) {
            return;
         }
      }
   }

   public int count() {
      return this.byUuid.size();
   }
}
