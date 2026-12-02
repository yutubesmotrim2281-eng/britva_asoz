package net.minecraft.world.level.block.entity.vault;

import com.google.common.annotations.VisibleForTesting;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectLinkedOpenHashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class VaultServerData {
   static final String TAG_NAME = "server_data";
   static Codec<VaultServerData> CODEC = RecordCodecBuilder.create(
      arg0_m99f3766df78173c2 -> arg0_m99f3766df78173c2.group(
            UUIDUtil.CODEC_LINKED_SET
               .lenientOptionalFieldOf("rewarded_players", Set.of())
               .forGetter(arg0_m75551701822f9fd7 -> arg0_m75551701822f9fd7.rewardedPlayers),
            Codec.LONG
               .lenientOptionalFieldOf("state_updating_resumes_at", 0L)
               .forGetter(arg0_m2992867a265f9bfd -> arg0_m2992867a265f9bfd.stateUpdatingResumesAt),
            ItemStack.CODEC
               .listOf()
               .lenientOptionalFieldOf("items_to_eject", List.of())
               .forGetter(arg0_mf103c0b0fb1f1c6a -> arg0_mf103c0b0fb1f1c6a.itemsToEject),
            Codec.INT.lenientOptionalFieldOf("total_ejections_needed", 0).forGetter(arg0_mf89df7a0f6c23c83 -> arg0_mf89df7a0f6c23c83.totalEjectionsNeeded)
         )
         .apply(arg0_m99f3766df78173c2, VaultServerData::new)
   );
   private static final int MAX_REWARD_PLAYERS = 128;
   private final Set<UUID> rewardedPlayers = new ObjectLinkedOpenHashSet<>();
   private long stateUpdatingResumesAt;
   private final List<ItemStack> itemsToEject = new ObjectArrayList<>();
   private long lastInsertFailTimestamp;
   private int totalEjectionsNeeded;
   boolean isDirty;

   void setItemsToEject(List<ItemStack> arg0_ma2e7fd4c9297b935) {
      this.itemsToEject.clear();
      this.itemsToEject.addAll(arg0_ma2e7fd4c9297b935);
      this.totalEjectionsNeeded = this.itemsToEject.size();
      this.markChanged();
   }

   List<ItemStack> getItemsToEject() {
      return this.itemsToEject;
   }

   private void markChanged() {
      this.isDirty = true;
   }

   void markEjectionFinished() {
      this.totalEjectionsNeeded = 0;
      this.markChanged();
   }

   long stateUpdatingResumesAt() {
      return this.stateUpdatingResumesAt;
   }

   ItemStack popNextItemToEject() {
      if (this.itemsToEject.isEmpty()) {
         return ItemStack.EMPTY;
      }

      this.markChanged();
      return Objects.requireNonNullElse(this.itemsToEject.remove(this.itemsToEject.size() - 1), ItemStack.EMPTY);
   }

   Set<UUID> getRewardedPlayers() {
      return this.rewardedPlayers;
   }

   void setLastInsertFailTimestamp(long arg0_m5088cf1fe6d9167b) {
      this.lastInsertFailTimestamp = arg0_m5088cf1fe6d9167b;
   }

   VaultServerData(Set<UUID> arg0_m807b8389fa1c2607, long arg1_m807b8389fa1c2607, List<ItemStack> arg2_m807b8389fa1c2607, int arg3_m807b8389fa1c2607) {
      this.rewardedPlayers.addAll(arg0_m807b8389fa1c2607);
      this.stateUpdatingResumesAt = arg1_m807b8389fa1c2607;
      this.itemsToEject.addAll(arg2_m807b8389fa1c2607);
      this.totalEjectionsNeeded = arg3_m807b8389fa1c2607;
   }

   void pauseStateUpdatingUntil(long arg0_m57bbe38617193915) {
      this.stateUpdatingResumesAt = arg0_m57bbe38617193915;
      this.markChanged();
   }

   public float ejectionProgress() {
      return this.totalEjectionsNeeded == 1 ? 1.0F : 1.0F - Mth.inverseLerp(this.getItemsToEject().size(), 1.0F, this.totalEjectionsNeeded);
   }

   VaultServerData() {
   }

   ItemStack getNextItemToEject() {
      return this.itemsToEject.isEmpty() ? ItemStack.EMPTY : Objects.requireNonNullElse(this.itemsToEject.get(this.itemsToEject.size() - 1), ItemStack.EMPTY);
   }

   @VisibleForTesting
   public void addToRewardedPlayers(Player arg0_m9188dff847805abc) {
      this.rewardedPlayers.add(arg0_m9188dff847805abc.getUUID());
      if (this.rewardedPlayers.size() > 128) {
         Iterator<UUID> local2_1_m9188dff847805abc = this.rewardedPlayers.iterator();
         if (local2_1_m9188dff847805abc.hasNext()) {
            local2_1_m9188dff847805abc.next();
            local2_1_m9188dff847805abc.remove();
         }
      }

      this.markChanged();
   }

   void set(VaultServerData arg0_m65aa275daa051f2c) {
      this.stateUpdatingResumesAt = arg0_m65aa275daa051f2c.stateUpdatingResumesAt();
      this.itemsToEject.clear();
      this.itemsToEject.addAll(arg0_m65aa275daa051f2c.itemsToEject);
      this.rewardedPlayers.clear();
      this.rewardedPlayers.addAll(arg0_m65aa275daa051f2c.rewardedPlayers);
   }

   boolean hasRewardedPlayer(Player arg0_m21bb3e5147deef21) {
      return this.rewardedPlayers.contains(arg0_m21bb3e5147deef21.getUUID());
   }

   long getLastInsertFailTimestamp() {
      return this.lastInsertFailTimestamp;
   }
}
