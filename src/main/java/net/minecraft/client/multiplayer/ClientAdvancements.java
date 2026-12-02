package net.minecraft.client.multiplayer;

import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Map.Entry;
import javax.annotation.Nullable;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementNode;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.advancements.AdvancementTree;
import net.minecraft.advancements.DisplayInfo;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.toasts.AdvancementToast;
import net.minecraft.client.telemetry.WorldSessionTelemetryManager;
import net.minecraft.network.protocol.game.ClientboundUpdateAdvancementsPacket;
import net.minecraft.network.protocol.game.ServerboundSeenAdvancementsPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;

@OnlyIn(Dist.CLIENT)
public class ClientAdvancements {
   private static final Logger LOGGER = LogUtils.getLogger();
   private final Minecraft minecraft;
   private final WorldSessionTelemetryManager telemetryManager;
   private final AdvancementTree tree = new AdvancementTree();
   private final Map<AdvancementHolder, AdvancementProgress> progress = new Object2ObjectOpenHashMap<>();
   @Nullable
   private ClientAdvancements.Listener listener;
   @Nullable
   private AdvancementHolder selectedTab;

   public void update(ClientboundUpdateAdvancementsPacket arg0_m46372d776fc7f701) {
      if (arg0_m46372d776fc7f701.shouldReset()) {
         this.tree.clear();
         this.progress.clear();
      }

      this.tree.remove(arg0_m46372d776fc7f701.getRemoved());
      this.tree.addAll(arg0_m46372d776fc7f701.getAdded());

      for (Entry<ResourceLocation, AdvancementProgress> local3_3_m46372d776fc7f701 : arg0_m46372d776fc7f701.getProgress().entrySet()) {
         AdvancementNode local4_4_m46372d776fc7f701 = this.tree.get(local3_3_m46372d776fc7f701.getKey());
         if (local4_4_m46372d776fc7f701 != null) {
            AdvancementProgress local5_5_m46372d776fc7f701 = local3_3_m46372d776fc7f701.getValue();
            local5_5_m46372d776fc7f701.update(local4_4_m46372d776fc7f701.advancement().requirements());
            this.progress.put(local4_4_m46372d776fc7f701.holder(), local5_5_m46372d776fc7f701);
            if (this.listener != null) {
               this.listener.onUpdateAdvancementProgress(local4_4_m46372d776fc7f701, local5_5_m46372d776fc7f701);
            }

            if (!arg0_m46372d776fc7f701.shouldReset() && local5_5_m46372d776fc7f701.isDone()) {
               if (this.minecraft.level != null) {
                  this.telemetryManager.onAdvancementDone(this.minecraft.level, local4_4_m46372d776fc7f701.holder());
               }

               Optional<DisplayInfo> local6_8_m46372d776fc7f701 = local4_4_m46372d776fc7f701.advancement().display();
               if (local6_8_m46372d776fc7f701.isPresent() && local6_8_m46372d776fc7f701.get().shouldShowToast()) {
                  this.minecraft.getToastManager().addToast(new AdvancementToast(local4_4_m46372d776fc7f701.holder()));
               }
            }
         } else {
            LOGGER.warn("Server informed client about progress for unknown advancement {}", local3_3_m46372d776fc7f701.getKey());
         }
      }
   }

   public void setSelectedTab(@Nullable AdvancementHolder arg0_mead7f8ec5fad92cb, boolean arg1_mead7f8ec5fad92cb) {
      ClientPacketListener local3_1_mead7f8ec5fad92cb = this.minecraft.getConnection();
      if (local3_1_mead7f8ec5fad92cb != null && arg0_mead7f8ec5fad92cb != null && arg1_mead7f8ec5fad92cb) {
         local3_1_mead7f8ec5fad92cb.send(ServerboundSeenAdvancementsPacket.openedTab(arg0_mead7f8ec5fad92cb));
      }

      if (this.selectedTab != arg0_mead7f8ec5fad92cb) {
         this.selectedTab = arg0_mead7f8ec5fad92cb;
         if (this.listener != null) {
            this.listener.onSelectedTabChanged(arg0_mead7f8ec5fad92cb);
         }
      }
   }

   public AdvancementTree getTree() {
      return this.tree;
   }

   public ClientAdvancements(Minecraft arg0_m490e592b118eafdc, WorldSessionTelemetryManager arg1_m490e592b118eafdc) {
      this.minecraft = arg0_m490e592b118eafdc;
      this.telemetryManager = arg1_m490e592b118eafdc;
   }

   @Nullable
   public AdvancementHolder get(ResourceLocation arg0_mbff1e2298e0279fb) {
      AdvancementNode local2_1_mbff1e2298e0279fb = this.tree.get(arg0_mbff1e2298e0279fb);
      return local2_1_mbff1e2298e0279fb != null ? local2_1_mbff1e2298e0279fb.holder() : null;
   }

   public void setListener(@Nullable ClientAdvancements.Listener arg0_m910dea773a3448fb) {
      this.listener = arg0_m910dea773a3448fb;
      this.tree.setListener(arg0_m910dea773a3448fb);
      if (arg0_m910dea773a3448fb != null) {
         this.progress.forEach((arg1_m2ebea0400526b46b, arg2_m2ebea0400526b46b) -> {
            AdvancementNode local4_1_m2ebea0400526b46b = this.tree.get(arg1_m2ebea0400526b46b);
            if (local4_1_m2ebea0400526b46b != null) {
               arg0_m910dea773a3448fb.onUpdateAdvancementProgress(local4_1_m2ebea0400526b46b, arg2_m2ebea0400526b46b);
            }
         });
         arg0_m910dea773a3448fb.onSelectedTabChanged(this.selectedTab);
      }
   }

   @OnlyIn(Dist.CLIENT)
   public interface Listener extends AdvancementTree.Listener {
      void onUpdateAdvancementProgress(AdvancementNode var1, AdvancementProgress var2);

      void onSelectedTabChanged(@Nullable AdvancementHolder var1);
   }
}
