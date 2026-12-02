package net.minecraft.world.level.entity;

import it.unimi.dsi.fastutil.longs.Long2ObjectFunction;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongAVLTreeSet;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.longs.LongSortedSet;
import java.util.Objects;
import java.util.Spliterators;
import java.util.PrimitiveIterator.OfLong;
import java.util.stream.LongStream;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import javax.annotation.Nullable;
import net.minecraft.core.SectionPos;
import net.minecraft.util.AbortableIterationConsumer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.util.VisibleForDebug;

public class EntitySectionStorage<T extends EntityAccess> {
   public static final int CHONKY_ENTITY_SEARCH_GRACE = 2;
   public static final int MAX_NON_CHONKY_ENTITY_SIZE = 4;
   private final Class<T> entityClass;
   private final Long2ObjectFunction<Visibility> intialSectionVisibility;
   private final Long2ObjectMap<EntitySection<T>> sections = new Long2ObjectOpenHashMap<>();
   private final LongSortedSet sectionIds = new LongAVLTreeSet();

   public <U extends T> void getEntities(
      EntityTypeTest<T, U> arg0_m61c13f979c816318, AABB arg1_m61c13f979c816318, AbortableIterationConsumer<U> arg2_m61c13f979c816318
   ) {
      this.forEachAccessibleNonEmptySection(
         arg1_m61c13f979c816318,
         arg3_m63897b436f985379 -> arg3_m63897b436f985379.getEntities(arg0_m61c13f979c816318, arg1_m61c13f979c816318, arg2_m61c13f979c816318)
      );
   }

   public EntitySectionStorage(Class<T> arg0_m71a38d97ffef884e, Long2ObjectFunction<Visibility> arg1_m71a38d97ffef884e) {
      this.entityClass = arg0_m71a38d97ffef884e;
      this.intialSectionVisibility = arg1_m71a38d97ffef884e;
   }

   private static long getChunkKeyFromSectionKey(long arg0_mf728410eb55a2ff4) {
      return ChunkPos.asLong(SectionPos.x(arg0_mf728410eb55a2ff4), SectionPos.z(arg0_mf728410eb55a2ff4));
   }

   @net.minecraft.util.VisibleForDebug
   public int count() {
      return this.sectionIds.size();
   }

   public Stream<EntitySection<T>> getExistingSectionsInChunk(long arg0_m31d0817282600ab7) {
      return this.getExistingSectionPositionsInChunk(arg0_m31d0817282600ab7).mapToObj(this.sections::get).filter(Objects::nonNull);
   }

   public void remove(long arg0_m73f001837c442b66) {
      this.sections.remove(arg0_m73f001837c442b66);
      this.sectionIds.remove(arg0_m73f001837c442b66);
   }

   @Nullable
   public EntitySection<T> getSection(long arg0_m8e807a95c25259b7) {
      return this.sections.get(arg0_m8e807a95c25259b7);
   }

   public void forEachAccessibleNonEmptySection(AABB arg0_m1a33c335881d0484, AbortableIterationConsumer<EntitySection<T>> arg1_m1a33c335881d0484) {
      int local3_1_m1a33c335881d0484 = SectionPos.posToSectionCoord(arg0_m1a33c335881d0484.minX - 2.0);
      int local4_2_m1a33c335881d0484 = SectionPos.posToSectionCoord(arg0_m1a33c335881d0484.minY - 4.0);
      int local5_3_m1a33c335881d0484 = SectionPos.posToSectionCoord(arg0_m1a33c335881d0484.minZ - 2.0);
      int local6_4_m1a33c335881d0484 = SectionPos.posToSectionCoord(arg0_m1a33c335881d0484.maxX + 2.0);
      int local7_5_m1a33c335881d0484 = SectionPos.posToSectionCoord(arg0_m1a33c335881d0484.maxY + 0.0);
      int local8_6_m1a33c335881d0484 = SectionPos.posToSectionCoord(arg0_m1a33c335881d0484.maxZ + 2.0);

      for (int local9_7_m1a33c335881d0484 = local3_1_m1a33c335881d0484; local9_7_m1a33c335881d0484 <= local6_4_m1a33c335881d0484; local9_7_m1a33c335881d0484++) {
         long local10_8_m1a33c335881d0484 = SectionPos.asLong(local9_7_m1a33c335881d0484, 0, 0);
         long local12_9_m1a33c335881d0484 = SectionPos.asLong(local9_7_m1a33c335881d0484, -1, -1);
         LongIterator local14_10_m1a33c335881d0484 = this.sectionIds.subSet(local10_8_m1a33c335881d0484, local12_9_m1a33c335881d0484 + 1L).iterator();

         while (local14_10_m1a33c335881d0484.hasNext()) {
            long local15_11_m1a33c335881d0484 = local14_10_m1a33c335881d0484.nextLong();
            int local17_12_m1a33c335881d0484 = SectionPos.y(local15_11_m1a33c335881d0484);
            int local18_13_m1a33c335881d0484 = SectionPos.z(local15_11_m1a33c335881d0484);
            if (local17_12_m1a33c335881d0484 >= local4_2_m1a33c335881d0484
               && local17_12_m1a33c335881d0484 <= local7_5_m1a33c335881d0484
               && local18_13_m1a33c335881d0484 >= local5_3_m1a33c335881d0484
               && local18_13_m1a33c335881d0484 <= local8_6_m1a33c335881d0484) {
               EntitySection<T> local19_14_m1a33c335881d0484 = this.sections.get(local15_11_m1a33c335881d0484);
               if (local19_14_m1a33c335881d0484 != null
                  && !local19_14_m1a33c335881d0484.isEmpty()
                  && local19_14_m1a33c335881d0484.getStatus().isAccessible()
                  && arg1_m1a33c335881d0484.accept(local19_14_m1a33c335881d0484).shouldAbort()) {
                  return;
               }
            }
         }
      }
   }

   public LongSet getAllChunksWithExistingSections() {
      LongSet local1_1_meca4ed2c5dc3729f = new LongOpenHashSet();
      this.sections.keySet().forEach(arg1_md88c5b14fcbd8d9d -> local1_1_meca4ed2c5dc3729f.add(getChunkKeyFromSectionKey(arg1_md88c5b14fcbd8d9d)));
      return local1_1_meca4ed2c5dc3729f;
   }

   private LongSortedSet getChunkSections(int arg0_m474119f2717363ad, int arg1_m474119f2717363ad) {
      long local3_1_m474119f2717363ad = SectionPos.asLong(arg0_m474119f2717363ad, 0, arg1_m474119f2717363ad);
      long local5_2_m474119f2717363ad = SectionPos.asLong(arg0_m474119f2717363ad, -1, arg1_m474119f2717363ad);
      return this.sectionIds.subSet(local3_1_m474119f2717363ad, local5_2_m474119f2717363ad + 1L);
   }

   public void getEntities(AABB arg0_m0a940b0004ac43ee, AbortableIterationConsumer<T> arg1_m0a940b0004ac43ee) {
      this.forEachAccessibleNonEmptySection(
         arg0_m0a940b0004ac43ee, arg2_mb8eec86cdee4ac62 -> arg2_mb8eec86cdee4ac62.getEntities(arg0_m0a940b0004ac43ee, arg1_m0a940b0004ac43ee)
      );
   }

   public LongStream getExistingSectionPositionsInChunk(long arg0_mf312b3bfabe4a4ee) {
      int local3_1_mf312b3bfabe4a4ee = ChunkPos.getX(arg0_mf312b3bfabe4a4ee);
      int local4_2_mf312b3bfabe4a4ee = ChunkPos.getZ(arg0_mf312b3bfabe4a4ee);
      LongSortedSet local5_3_mf312b3bfabe4a4ee = this.getChunkSections(local3_1_mf312b3bfabe4a4ee, local4_2_mf312b3bfabe4a4ee);
      if (local5_3_mf312b3bfabe4a4ee.isEmpty()) {
         return LongStream.empty();
      }

      OfLong local6_5_mf312b3bfabe4a4ee = local5_3_mf312b3bfabe4a4ee.iterator();
      return StreamSupport.longStream(Spliterators.spliteratorUnknownSize(local6_5_mf312b3bfabe4a4ee, 1301), false);
   }

   private EntitySection<T> createSection(long arg0_mb7cea996176c3246) {
      long local3_1_mb7cea996176c3246 = getChunkKeyFromSectionKey(arg0_mb7cea996176c3246);
      Visibility local5_2_mb7cea996176c3246 = this.intialSectionVisibility.get(local3_1_mb7cea996176c3246);
      this.sectionIds.add(arg0_mb7cea996176c3246);
      return new EntitySection<>(this.entityClass, local5_2_mb7cea996176c3246);
   }

   public EntitySection<T> getOrCreateSection(long arg0_m35e6c2416957d506) {
      return this.sections.computeIfAbsent(arg0_m35e6c2416957d506, this::createSection);
   }
}
