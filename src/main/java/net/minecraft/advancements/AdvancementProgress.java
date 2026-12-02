package net.minecraft.advancements;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.Map.Entry;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ExtraCodecs;

public class AdvancementProgress implements Comparable<AdvancementProgress> {
   private static final DateTimeFormatter OBTAINED_TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss Z", Locale.ROOT);
   private static final Codec<Instant> OBTAINED_TIME_CODEC = ExtraCodecs.temporalCodec(OBTAINED_TIME_FORMAT)
      .xmap(Instant::from, arg0_mb862ed7bd088e225 -> arg0_mb862ed7bd088e225.atZone(ZoneId.systemDefault()));
   private static final Codec<Map<String, CriterionProgress>> CRITERIA_CODEC = Codec.unboundedMap(Codec.STRING, OBTAINED_TIME_CODEC)
      .xmap(
         arg0_m676a463d8d8c404b -> arg0_m676a463d8d8c404b.entrySet()
            .stream()
            .collect(Collectors.toMap(Entry::getKey, arg0_m27f835b13732d452 -> new CriterionProgress(arg0_m27f835b13732d452.getValue()))),
         arg0_m5c37162466644ef9 -> arg0_m5c37162466644ef9.entrySet()
            .stream()
            .filter(arg0_mcf07d89b5e12bafe -> arg0_mcf07d89b5e12bafe.getValue().isDone())
            .collect(Collectors.toMap(Entry::getKey, arg0_m63a2dc9289557546 -> Objects.requireNonNull(arg0_m63a2dc9289557546.getValue().getObtained())))
      );
   public static final Codec<AdvancementProgress> CODEC = RecordCodecBuilder.create(
      arg0_mc967e3d8634b9e6b -> arg0_mc967e3d8634b9e6b.group(
            CRITERIA_CODEC.optionalFieldOf("criteria", Map.of()).forGetter(arg0_m893e99b2c27d7cbe -> arg0_m893e99b2c27d7cbe.criteria),
            Codec.BOOL.fieldOf("done").orElse(true).forGetter(AdvancementProgress::isDone)
         )
         .apply(arg0_mc967e3d8634b9e6b, (arg0_m60ad37c8c09a206e, arg1_m60ad37c8c09a206e) -> new AdvancementProgress(new HashMap<>(arg0_m60ad37c8c09a206e)))
   );
   private final Map<String, CriterionProgress> criteria;
   private AdvancementRequirements requirements = AdvancementRequirements.EMPTY;

   public void update(AdvancementRequirements arg0_m98440b71f4b2fc92) {
      Set<String> local2_1_m98440b71f4b2fc92 = arg0_m98440b71f4b2fc92.names();
      this.criteria.entrySet().removeIf(arg1_ma390edd3555a6431 -> !local2_1_m98440b71f4b2fc92.contains(arg1_ma390edd3555a6431.getKey()));

      for (String local4_3_m98440b71f4b2fc92 : local2_1_m98440b71f4b2fc92) {
         this.criteria.putIfAbsent(local4_3_m98440b71f4b2fc92, new CriterionProgress());
      }

      this.requirements = arg0_m98440b71f4b2fc92;
   }

   public Iterable<String> getRemainingCriteria() {
      List<String> local1_1_mb352d63132606785 = Lists.newArrayList();

      for (Entry<String, CriterionProgress> local3_3_mb352d63132606785 : this.criteria.entrySet()) {
         if (!local3_3_mb352d63132606785.getValue().isDone()) {
            local1_1_mb352d63132606785.add(local3_3_mb352d63132606785.getKey());
         }
      }

      return local1_1_mb352d63132606785;
   }

   public AdvancementProgress() {
      this.criteria = Maps.newHashMap();
   }

   @Nullable
   public Instant getFirstProgressDate() {
      return this.criteria.values().stream().map(CriterionProgress::getObtained).filter(Objects::nonNull).min(Comparator.naturalOrder()).orElse(null);
   }

   public int compareTo(AdvancementProgress arg0_meaba040858f0958d) {
      Instant local2_1_meaba040858f0958d = this.getFirstProgressDate();
      Instant local3_2_meaba040858f0958d = arg0_meaba040858f0958d.getFirstProgressDate();
      if (local2_1_meaba040858f0958d == null && local3_2_meaba040858f0958d != null) {
         return 1;
      } else if (local2_1_meaba040858f0958d != null && local3_2_meaba040858f0958d == null) {
         return -1;
      } else {
         return local2_1_meaba040858f0958d == null && local3_2_meaba040858f0958d == null ? 0 : local2_1_meaba040858f0958d.compareTo(local3_2_meaba040858f0958d);
      }
   }

   private boolean isCriterionDone(String arg0_m529890ee604dc88b) {
      CriterionProgress local2_1_m529890ee604dc88b = this.getCriterion(arg0_m529890ee604dc88b);
      return local2_1_m529890ee604dc88b != null && local2_1_m529890ee604dc88b.isDone();
   }

   public float getPercent() {
      if (this.criteria.isEmpty()) {
         return 0.0F;
      }

      float local1_2_m779796fb8cc568cf = this.requirements.size();
      float local2_3_m779796fb8cc568cf = this.countCompletedRequirements();
      return local2_3_m779796fb8cc568cf / local1_2_m779796fb8cc568cf;
   }

   public static AdvancementProgress fromNetwork(FriendlyByteBuf arg0_m6131dfbf8735b45d) {
      Map<String, CriterionProgress> local1_1_m6131dfbf8735b45d = arg0_m6131dfbf8735b45d.readMap(FriendlyByteBuf::readUtf, CriterionProgress::fromNetwork);
      return new AdvancementProgress(local1_1_m6131dfbf8735b45d);
   }

   public boolean revokeProgress(String arg0_mebbc2163d9fae972) {
      CriterionProgress local2_1_mebbc2163d9fae972 = this.criteria.get(arg0_mebbc2163d9fae972);
      if (local2_1_mebbc2163d9fae972 != null && local2_1_mebbc2163d9fae972.isDone()) {
         local2_1_mebbc2163d9fae972.revoke();
         return true;
      } else {
         return false;
      }
   }

   public void serializeToNetwork(FriendlyByteBuf arg0_me63049ac96e42bb7) {
      arg0_me63049ac96e42bb7.writeMap(
         this.criteria,
         FriendlyByteBuf::writeUtf,
         (arg0_m92a106a8e40ad46b, arg1_m92a106a8e40ad46b) -> arg1_m92a106a8e40ad46b.serializeToNetwork(arg0_m92a106a8e40ad46b)
      );
   }

   public boolean grantProgress(String arg0_mc23a18efd487a6c8) {
      CriterionProgress local2_1_mc23a18efd487a6c8 = this.criteria.get(arg0_mc23a18efd487a6c8);
      if (local2_1_mc23a18efd487a6c8 != null && !local2_1_mc23a18efd487a6c8.isDone()) {
         local2_1_mc23a18efd487a6c8.grant();
         return true;
      } else {
         return false;
      }
   }

   public Iterable<String> getCompletedCriteria() {
      List<String> local1_1_mab0fcb7c126481de = Lists.newArrayList();

      for (Entry<String, CriterionProgress> local3_3_mab0fcb7c126481de : this.criteria.entrySet()) {
         if (local3_3_mab0fcb7c126481de.getValue().isDone()) {
            local1_1_mab0fcb7c126481de.add(local3_3_mab0fcb7c126481de.getKey());
         }
      }

      return local1_1_mab0fcb7c126481de;
   }

   public boolean hasProgress() {
      for (CriterionProgress local2_2_me6452536628500fc : this.criteria.values()) {
         if (local2_2_me6452536628500fc.isDone()) {
            return true;
         }
      }

      return false;
   }

   @Nullable
   public Component getProgressText() {
      if (this.criteria.isEmpty()) {
         return null;
      }

      int local1_2_m3e6d36eb202404a9 = this.requirements.size();
      if (local1_2_m3e6d36eb202404a9 <= 1) {
         return null;
      }

      int local2_4_m3e6d36eb202404a9 = this.countCompletedRequirements();
      return Component.translatable("advancements.progress", local2_4_m3e6d36eb202404a9, local1_2_m3e6d36eb202404a9);
   }

   @Nullable
   public CriterionProgress getCriterion(String arg0_mf65dba2485449ad6) {
      return this.criteria.get(arg0_mf65dba2485449ad6);
   }

   private int countCompletedRequirements() {
      return this.requirements.count(this::isCriterionDone);
   }

   public boolean isDone() {
      return this.requirements.test(this::isCriterionDone);
   }

   @Override
   public String toString() {
      return "AdvancementProgress{criteria=" + this.criteria + ", requirements=" + this.requirements + "}";
   }

   private AdvancementProgress(Map<String, CriterionProgress> arg0_m112594bacb876419) {
      this.criteria = arg0_m112594bacb876419;
   }
}
