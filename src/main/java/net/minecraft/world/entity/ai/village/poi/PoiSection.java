package net.minecraft.world.entity.ai.village.poi;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.shorts.Short2ObjectMap;
import it.unimi.dsi.fastutil.shorts.Short2ObjectOpenHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.SectionPos;
import org.slf4j.Logger;
import net.minecraft.util.VisibleForDebug;

public class PoiSection {
   private static final Logger LOGGER = LogUtils.getLogger();
   private final Short2ObjectMap<PoiRecord> records = new Short2ObjectOpenHashMap<>();
   private final Map<Holder<PoiType>, Set<PoiRecord>> byType = Maps.newHashMap();
   private final Runnable setDirty;
   private boolean isValid;

   public void refresh(Consumer<BiConsumer<BlockPos, Holder<PoiType>>> arg0_mf0e51a1360f6f580) {
      if (!this.isValid) {
         Short2ObjectMap<PoiRecord> local2_1_mf0e51a1360f6f580 = new Short2ObjectOpenHashMap<>(this.records);
         this.clear();
         arg0_mf0e51a1360f6f580.accept(
            (arg1_m397ff5fa295ca8d4, arg2_m397ff5fa295ca8d4) -> {
               short local4_1_m397ff5fa295ca8d4 = SectionPos.sectionRelativePos(arg1_m397ff5fa295ca8d4);
               PoiRecord local5_2_m397ff5fa295ca8d4 = local2_1_mf0e51a1360f6f580.computeIfAbsent(
                  local4_1_m397ff5fa295ca8d4, arg2_mb4cba06537c536fe -> new PoiRecord(arg1_m397ff5fa295ca8d4, arg2_m397ff5fa295ca8d4, this.setDirty)
               );
               this.add(local5_2_m397ff5fa295ca8d4);
            }
         );
         this.isValid = true;
         this.setDirty.run();
      }
   }

   public PoiSection.Packed pack() {
      return new PoiSection.Packed(this.isValid, this.records.values().stream().map(PoiRecord::pack).toList());
   }

   @Deprecated
   @net.minecraft.util.VisibleForDebug
   public int getFreeTickets(BlockPos arg0_m634883838fd07c53) {
      return this.getPoiRecord(arg0_m634883838fd07c53).map(PoiRecord::getFreeTickets).orElse(0);
   }

   private boolean add(PoiRecord arg0_m5aa9c5b4470329df) {
      BlockPos local2_1_m5aa9c5b4470329df = arg0_m5aa9c5b4470329df.getPos();
      Holder<PoiType> local3_2_m5aa9c5b4470329df = arg0_m5aa9c5b4470329df.getPoiType();
      short local4_3_m5aa9c5b4470329df = SectionPos.sectionRelativePos(local2_1_m5aa9c5b4470329df);
      PoiRecord local5_4_m5aa9c5b4470329df = this.records.get(local4_3_m5aa9c5b4470329df);
      if (local5_4_m5aa9c5b4470329df != null) {
         if (local3_2_m5aa9c5b4470329df.equals(local5_4_m5aa9c5b4470329df.getPoiType())) {
            return false;
         }

         Util.logAndPauseIfInIde("POI data mismatch: already registered at " + local2_1_m5aa9c5b4470329df);
      }

      this.records.put(local4_3_m5aa9c5b4470329df, arg0_m5aa9c5b4470329df);
      this.byType.computeIfAbsent(local3_2_m5aa9c5b4470329df, arg0_m155290756b08188f -> Sets.newHashSet()).add(arg0_m5aa9c5b4470329df);
      return true;
   }

   public Stream<PoiRecord> getRecords(Predicate<Holder<PoiType>> arg0_m869d9e1bc96bcc54, PoiManager.Occupancy arg1_m869d9e1bc96bcc54) {
      return this.byType
         .entrySet()
         .stream()
         .filter(arg1_md33a9aeeec684af0 -> arg0_m869d9e1bc96bcc54.test(arg1_md33a9aeeec684af0.getKey()))
         .flatMap(arg0_m005612aacf351b8b -> arg0_m005612aacf351b8b.getValue().stream())
         .filter(arg1_m869d9e1bc96bcc54.getTest());
   }

   public Optional<Holder<PoiType>> getType(BlockPos arg0_m190b3dface1ecd3c) {
      return this.getPoiRecord(arg0_m190b3dface1ecd3c).map(PoiRecord::getPoiType);
   }

   private Optional<PoiRecord> getPoiRecord(BlockPos arg0_m4f6d8ddb27c9c1fc) {
      return Optional.ofNullable(this.records.get(SectionPos.sectionRelativePos(arg0_m4f6d8ddb27c9c1fc)));
   }

   public boolean exists(BlockPos arg0_m26ce1fac74ecda85, Predicate<Holder<PoiType>> arg1_m26ce1fac74ecda85) {
      return this.getType(arg0_m26ce1fac74ecda85).filter(arg1_m26ce1fac74ecda85).isPresent();
   }

   private void clear() {
      this.records.clear();
      this.byType.clear();
   }

   public void add(BlockPos arg0_meb9512861ed044f4, Holder<PoiType> arg1_meb9512861ed044f4) {
      if (this.add(new PoiRecord(arg0_meb9512861ed044f4, arg1_meb9512861ed044f4, this.setDirty))) {
         LOGGER.debug("Added POI of type {} @ {}", arg1_meb9512861ed044f4.getRegisteredName(), arg0_meb9512861ed044f4);
         this.setDirty.run();
      }
   }

   boolean isValid() {
      return this.isValid;
   }

   public boolean release(BlockPos arg0_m2191faedbffebcc7) {
      PoiRecord local2_1_m2191faedbffebcc7 = this.records.get(SectionPos.sectionRelativePos(arg0_m2191faedbffebcc7));
      if (local2_1_m2191faedbffebcc7 == null) {
         throw (IllegalStateException)Util.pauseInIde(new IllegalStateException("POI never registered at " + arg0_m2191faedbffebcc7));
      }

      boolean local3_3_m2191faedbffebcc7 = local2_1_m2191faedbffebcc7.releaseTicket();
      this.setDirty.run();
      return local3_3_m2191faedbffebcc7;
   }

   PoiSection(Runnable arg0_m9b3695d741b20612, boolean arg1_m9b3695d741b20612, List<PoiRecord> arg2_m9b3695d741b20612) {
      this.setDirty = arg0_m9b3695d741b20612;
      this.isValid = arg1_m9b3695d741b20612;
      arg2_m9b3695d741b20612.forEach(this::add);
   }

   public void remove(BlockPos arg0_m1d94bbcfa950c550) {
      PoiRecord local2_1_m1d94bbcfa950c550 = this.records.remove(SectionPos.sectionRelativePos(arg0_m1d94bbcfa950c550));
      if (local2_1_m1d94bbcfa950c550 == null) {
         LOGGER.error("POI data mismatch: never registered at {}", arg0_m1d94bbcfa950c550);
      } else {
         this.byType.get(local2_1_m1d94bbcfa950c550.getPoiType()).remove(local2_1_m1d94bbcfa950c550);
         LOGGER.debug("Removed POI of type {} @ {}", LogUtils.defer(local2_1_m1d94bbcfa950c550::getPoiType), LogUtils.defer(local2_1_m1d94bbcfa950c550::getPos));
         this.setDirty.run();
      }
   }

   public PoiSection(Runnable arg0_m817587557aaa7ffe) {
      this(arg0_m817587557aaa7ffe, true, ImmutableList.of());
   }

   public record Packed(boolean isValid, List<PoiRecord.Packed> records) {
      public static final Codec<PoiSection.Packed> CODEC = RecordCodecBuilder.create(
         arg0_md31efb6712817862 -> arg0_md31efb6712817862.group(
               Codec.BOOL.lenientOptionalFieldOf("Valid", false).forGetter(PoiSection.Packed::isValid),
               PoiRecord.Packed.CODEC.listOf().fieldOf("Records").forGetter(PoiSection.Packed::records)
            )
            .apply(arg0_md31efb6712817862, PoiSection.Packed::new)
      );

      public PoiSection unpack(Runnable arg0_m0baaea124ca084c2) {
         return new PoiSection(
            arg0_m0baaea124ca084c2,
            this.isValid,
            this.records.stream().map(arg1_m52163a2451d20549 -> arg1_m52163a2451d20549.unpack(arg0_m0baaea124ca084c2)).toList()
         );
      }
   }
}
