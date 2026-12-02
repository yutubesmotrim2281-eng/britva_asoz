package net.minecraft.world.level.block.entity.vault;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectLinkedOpenHashSet;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;

public class VaultSharedData {
   static final String TAG_NAME = "shared_data";
   static Codec<VaultSharedData> CODEC = RecordCodecBuilder.create(
      arg0_mde3558ff91f22cef -> arg0_mde3558ff91f22cef.group(
            ItemStack.lenientOptionalFieldOf("display_item").forGetter(arg0_m0d08ab7fdc855f4f -> arg0_m0d08ab7fdc855f4f.displayItem),
            UUIDUtil.CODEC_LINKED_SET
               .lenientOptionalFieldOf("connected_players", Set.of())
               .forGetter(arg0_m2ab02e755e1f6074 -> arg0_m2ab02e755e1f6074.connectedPlayers),
            Codec.DOUBLE
               .lenientOptionalFieldOf("connected_particles_range", VaultConfig.DEFAULT.deactivationRange())
               .forGetter(arg0_mca6d6d88cc6e6319 -> arg0_mca6d6d88cc6e6319.connectedParticlesRange)
         )
         .apply(arg0_mde3558ff91f22cef, VaultSharedData::new)
   );
   private ItemStack displayItem = ItemStack.EMPTY;
   private Set<UUID> connectedPlayers = new ObjectLinkedOpenHashSet<>();
   private double connectedParticlesRange = VaultConfig.DEFAULT.deactivationRange();
   boolean isDirty;

   void set(VaultSharedData arg0_m713128f46600d2b5) {
      this.displayItem = arg0_m713128f46600d2b5.displayItem;
      this.connectedPlayers = arg0_m713128f46600d2b5.connectedPlayers;
      this.connectedParticlesRange = arg0_m713128f46600d2b5.connectedParticlesRange;
   }

   public ItemStack getDisplayItem() {
      return this.displayItem;
   }

   VaultSharedData(ItemStack arg0_ma6b677a967ee42b9, Set<UUID> arg1_ma6b677a967ee42b9, double arg2_ma6b677a967ee42b9) {
      this.displayItem = arg0_ma6b677a967ee42b9;
      this.connectedPlayers.addAll(arg1_ma6b677a967ee42b9);
      this.connectedParticlesRange = arg2_ma6b677a967ee42b9;
   }

   Set<UUID> getConnectedPlayers() {
      return this.connectedPlayers;
   }

   public void setDisplayItem(ItemStack arg0_m1a8a637b675c9a18) {
      if (!ItemStack.matches(this.displayItem, arg0_m1a8a637b675c9a18)) {
         this.displayItem = arg0_m1a8a637b675c9a18.copy();
         this.markDirty();
      }
   }

   double connectedParticlesRange() {
      return this.connectedParticlesRange;
   }

   VaultSharedData() {
   }

   boolean hasConnectedPlayers() {
      return !this.connectedPlayers.isEmpty();
   }

   void updateConnectedPlayersWithinRange(
      ServerLevel arg0_m13864484915de1c2,
      BlockPos arg1_m13864484915de1c2,
      VaultServerData arg2_m13864484915de1c2,
      VaultConfig arg3_m13864484915de1c2,
      double arg4_m13864484915de1c2
   ) {
      Set<UUID> local7_1_m13864484915de1c2 = arg3_m13864484915de1c2.playerDetector()
         .detect(arg0_m13864484915de1c2, arg3_m13864484915de1c2.entitySelector(), arg1_m13864484915de1c2, arg4_m13864484915de1c2, false)
         .stream()
         .filter(arg1_m6b7a3942a3f775ce -> !arg2_m13864484915de1c2.getRewardedPlayers().contains(arg1_m6b7a3942a3f775ce))
         .collect(Collectors.toSet());
      if (!this.connectedPlayers.equals(local7_1_m13864484915de1c2)) {
         this.connectedPlayers = local7_1_m13864484915de1c2;
         this.markDirty();
      }
   }

   public boolean hasDisplayItem() {
      return !this.displayItem.isEmpty();
   }

   private void markDirty() {
      this.isDirty = true;
   }
}
