package net.minecraft.world.level.entity;

import java.util.UUID;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.util.AbortableIterationConsumer;
import net.minecraft.world.phys.AABB;

public class LevelEntityGetterAdapter<T extends EntityAccess> implements LevelEntityGetter<T> {
   private final EntityLookup<T> visibleEntities;
   private final EntitySectionStorage<T> sectionStorage;

   @Override
   public <U extends T> void get(EntityTypeTest<T, U> arg0_mf0d8acb9b431cfec, AbortableIterationConsumer<U> arg1_mf0d8acb9b431cfec) {
      this.visibleEntities.getEntities(arg0_mf0d8acb9b431cfec, arg1_mf0d8acb9b431cfec);
   }

   @Override
   public Iterable<T> getAll() {
      return this.visibleEntities.getAllEntities();
   }

   public LevelEntityGetterAdapter(EntityLookup<T> arg0_mf2cfea9f81ff3f39, EntitySectionStorage<T> arg1_mf2cfea9f81ff3f39) {
      this.visibleEntities = arg0_mf2cfea9f81ff3f39;
      this.sectionStorage = arg1_mf2cfea9f81ff3f39;
   }

   @Override
   public <U extends T> void get(EntityTypeTest<T, U> arg0_mb741ed433fdb2c5b, AABB arg1_mb741ed433fdb2c5b, AbortableIterationConsumer<U> arg2_mb741ed433fdb2c5b) {
      this.sectionStorage.getEntities(arg0_mb741ed433fdb2c5b, arg1_mb741ed433fdb2c5b, arg2_mb741ed433fdb2c5b);
   }

   @Nullable
   @Override
   public T get(int arg0_m319d9f9ab376d2a3) {
      return this.visibleEntities.getEntity(arg0_m319d9f9ab376d2a3);
   }

   @Nullable
   @Override
   public T get(UUID arg0_m922b98599a6c20bf) {
      return this.visibleEntities.getEntity(arg0_m922b98599a6c20bf);
   }

   @Override
   public void get(AABB arg0_mb7c14343822755bd, Consumer<T> arg1_mb7c14343822755bd) {
      this.sectionStorage.getEntities(arg0_mb7c14343822755bd, AbortableIterationConsumer.forConsumer(arg1_mb7c14343822755bd));
   }
}
