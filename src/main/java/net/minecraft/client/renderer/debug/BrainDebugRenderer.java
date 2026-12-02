package net.minecraft.client.renderer.debug;

import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.logging.LogUtils;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.network.protocol.common.custom.BrainDebugPayload;
import net.minecraft.network.protocol.game.DebugEntityNameGenerator;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;

@OnlyIn(Dist.CLIENT)
public class BrainDebugRenderer implements DebugRenderer.SimpleDebugRenderer {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final boolean SHOW_NAME_FOR_ALL = true;
   private static final boolean SHOW_PROFESSION_FOR_ALL = false;
   private static final boolean SHOW_BEHAVIORS_FOR_ALL = false;
   private static final boolean SHOW_ACTIVITIES_FOR_ALL = false;
   private static final boolean SHOW_INVENTORY_FOR_ALL = false;
   private static final boolean SHOW_GOSSIPS_FOR_ALL = false;
   private static final boolean SHOW_PATH_FOR_ALL = false;
   private static final boolean SHOW_HEALTH_FOR_ALL = false;
   private static final boolean SHOW_WANTS_GOLEM_FOR_ALL = true;
   private static final boolean SHOW_ANGER_LEVEL_FOR_ALL = false;
   private static final boolean SHOW_NAME_FOR_SELECTED = true;
   private static final boolean SHOW_PROFESSION_FOR_SELECTED = true;
   private static final boolean SHOW_BEHAVIORS_FOR_SELECTED = true;
   private static final boolean SHOW_ACTIVITIES_FOR_SELECTED = true;
   private static final boolean SHOW_MEMORIES_FOR_SELECTED = true;
   private static final boolean SHOW_INVENTORY_FOR_SELECTED = true;
   private static final boolean SHOW_GOSSIPS_FOR_SELECTED = true;
   private static final boolean SHOW_PATH_FOR_SELECTED = true;
   private static final boolean SHOW_HEALTH_FOR_SELECTED = true;
   private static final boolean SHOW_WANTS_GOLEM_FOR_SELECTED = true;
   private static final boolean SHOW_ANGER_LEVEL_FOR_SELECTED = true;
   private static final boolean SHOW_POI_INFO = true;
   private static final int MAX_RENDER_DIST_FOR_BRAIN_INFO = 30;
   private static final int MAX_RENDER_DIST_FOR_POI_INFO = 30;
   private static final int MAX_TARGETING_DIST = 8;
   private static final float TEXT_SCALE = 0.02F;
   private static final int CYAN = -16711681;
   private static final int GRAY = -3355444;
   private static final int PINK = -98404;
   private static final int ORANGE = -23296;
   private final Minecraft minecraft;
   private final Map<BlockPos, BrainDebugRenderer.PoiInfo> pois = Maps.newHashMap();
   private final Map<UUID, BrainDebugPayload.BrainDump> brainDumpsPerEntity = Maps.newHashMap();
   @Nullable
   private UUID lastLookedAtUuid;

   public void removeBrainDump(int arg0_m8acfca246a2fc9f2) {
      this.brainDumpsPerEntity.values().removeIf(arg1_m65a3d3f3de49bf11 -> arg1_m65a3d3f3de49bf11.id() == arg0_m8acfca246a2fc9f2);
   }

   private Collection<UUID> getTicketHolders(BlockPos arg0_m2f546d7eb46ff0d4) {
      return this.brainDumpsPerEntity
         .values()
         .stream()
         .filter(arg1_m4809935d450366c1 -> arg1_m4809935d450366c1.hasPoi(arg0_m2f546d7eb46ff0d4))
         .map(BrainDebugPayload.BrainDump::uuid)
         .collect(Collectors.toSet());
   }

   private static void renderTextOverMob(
      PoseStack arg0_m94d9bc3942e61f46,
      MultiBufferSource arg1_m94d9bc3942e61f46,
      Position arg2_m94d9bc3942e61f46,
      int arg3_m94d9bc3942e61f46,
      String arg4_m94d9bc3942e61f46,
      int arg5_m94d9bc3942e61f46,
      float arg6_m94d9bc3942e61f46
   ) {
      double local7_1_m94d9bc3942e61f46 = 2.4;
      double local9_2_m94d9bc3942e61f46 = 0.25;
      BlockPos local11_3_m94d9bc3942e61f46 = BlockPos.containing(arg2_m94d9bc3942e61f46);
      double local12_4_m94d9bc3942e61f46 = local11_3_m94d9bc3942e61f46.getX() + 0.5;
      double local14_5_m94d9bc3942e61f46 = arg2_m94d9bc3942e61f46.y() + 2.4 + arg3_m94d9bc3942e61f46 * 0.25;
      double local16_6_m94d9bc3942e61f46 = local11_3_m94d9bc3942e61f46.getZ() + 0.5;
      float local18_7_m94d9bc3942e61f46 = 0.5F;
      DebugRenderer.renderFloatingText(
         arg0_m94d9bc3942e61f46,
         arg1_m94d9bc3942e61f46,
         arg4_m94d9bc3942e61f46,
         local12_4_m94d9bc3942e61f46,
         local14_5_m94d9bc3942e61f46,
         local16_6_m94d9bc3942e61f46,
         arg5_m94d9bc3942e61f46,
         arg6_m94d9bc3942e61f46,
         false,
         0.5F,
         true
      );
   }

   private boolean isMobSelected(BrainDebugPayload.BrainDump arg0_maa64b68831b73a23) {
      return Objects.equals(this.lastLookedAtUuid, arg0_maa64b68831b73a23.uuid());
   }

   private void renderPoiInfo(PoseStack arg0_m702230190c11fe1c, MultiBufferSource arg1_m702230190c11fe1c, BrainDebugRenderer.PoiInfo arg2_m702230190c11fe1c) {
      int local4_1_m702230190c11fe1c = 0;
      Set<String> local5_2_m702230190c11fe1c = this.getTicketHolderNames(arg2_m702230190c11fe1c);
      if (local5_2_m702230190c11fe1c.size() < 4) {
         renderTextOverPoi(
            arg0_m702230190c11fe1c, arg1_m702230190c11fe1c, "Owners: " + local5_2_m702230190c11fe1c, arg2_m702230190c11fe1c, local4_1_m702230190c11fe1c, -256
         );
      } else {
         renderTextOverPoi(
            arg0_m702230190c11fe1c,
            arg1_m702230190c11fe1c,
            local5_2_m702230190c11fe1c.size() + " ticket holders",
            arg2_m702230190c11fe1c,
            local4_1_m702230190c11fe1c,
            -256
         );
      }

      local4_1_m702230190c11fe1c++;
      Set<String> local6_5_m702230190c11fe1c = this.getPotentialTicketHolderNames(arg2_m702230190c11fe1c);
      if (local6_5_m702230190c11fe1c.size() < 4) {
         renderTextOverPoi(
            arg0_m702230190c11fe1c,
            arg1_m702230190c11fe1c,
            "Candidates: " + local6_5_m702230190c11fe1c,
            arg2_m702230190c11fe1c,
            local4_1_m702230190c11fe1c,
            -23296
         );
      } else {
         renderTextOverPoi(
            arg0_m702230190c11fe1c,
            arg1_m702230190c11fe1c,
            local6_5_m702230190c11fe1c.size() + " potential owners",
            arg2_m702230190c11fe1c,
            local4_1_m702230190c11fe1c,
            -23296
         );
      }

      renderTextOverPoi(
         arg0_m702230190c11fe1c,
         arg1_m702230190c11fe1c,
         "Free tickets: " + arg2_m702230190c11fe1c.freeTicketCount,
         arg2_m702230190c11fe1c,
         ++local4_1_m702230190c11fe1c,
         -256
      );
      renderTextOverPoi(arg0_m702230190c11fe1c, arg1_m702230190c11fe1c, arg2_m702230190c11fe1c.type, arg2_m702230190c11fe1c, ++local4_1_m702230190c11fe1c, -1);
   }

   private Set<String> getPotentialTicketHolderNames(BrainDebugRenderer.PoiInfo arg0_m9ed2d620dd7df9cd) {
      return this.getPotentialTicketHolders(arg0_m9ed2d620dd7df9cd.pos).stream().map(DebugEntityNameGenerator::getEntityName).collect(Collectors.toSet());
   }

   public void setFreeTicketCount(BlockPos arg0_ma8087fde0472d8d3, int arg1_ma8087fde0472d8d3) {
      BrainDebugRenderer.PoiInfo local3_1_ma8087fde0472d8d3 = this.pois.get(arg0_ma8087fde0472d8d3);
      if (local3_1_ma8087fde0472d8d3 == null) {
         LOGGER.warn("Strange, setFreeTicketCount was called for an unknown POI: {}", arg0_ma8087fde0472d8d3);
      } else {
         local3_1_ma8087fde0472d8d3.freeTicketCount = arg1_ma8087fde0472d8d3;
      }
   }

   private static void renderTextOverPos(
      PoseStack arg0_m78193af2bb272692,
      MultiBufferSource arg1_m78193af2bb272692,
      String arg2_m78193af2bb272692,
      BlockPos arg3_m78193af2bb272692,
      int arg4_m78193af2bb272692,
      int arg5_m78193af2bb272692
   ) {
      double local6_1_m78193af2bb272692 = 1.3;
      double local8_2_m78193af2bb272692 = 0.2;
      double local10_3_m78193af2bb272692 = arg3_m78193af2bb272692.getX() + 0.5;
      double local12_4_m78193af2bb272692 = arg3_m78193af2bb272692.getY() + 1.3 + arg4_m78193af2bb272692 * 0.2;
      double local14_5_m78193af2bb272692 = arg3_m78193af2bb272692.getZ() + 0.5;
      DebugRenderer.renderFloatingText(
         arg0_m78193af2bb272692,
         arg1_m78193af2bb272692,
         arg2_m78193af2bb272692,
         local10_3_m78193af2bb272692,
         local12_4_m78193af2bb272692,
         local14_5_m78193af2bb272692,
         arg5_m78193af2bb272692,
         0.02F,
         true,
         0.0F,
         true
      );
   }

   @Override
   public void clear() {
      this.pois.clear();
      this.brainDumpsPerEntity.clear();
      this.lastLookedAtUuid = null;
   }

   private void renderBrainInfo(
      PoseStack arg0_m2b92419074d948d4,
      MultiBufferSource arg1_m2b92419074d948d4,
      BrainDebugPayload.BrainDump arg2_m2b92419074d948d4,
      double arg3_m2b92419074d948d4,
      double arg4_m2b92419074d948d4,
      double arg5_m2b92419074d948d4
   ) {
      boolean local10_1_m2b92419074d948d4 = this.isMobSelected(arg2_m2b92419074d948d4);
      int local11_2_m2b92419074d948d4 = 0;
      renderTextOverMob(
         arg0_m2b92419074d948d4, arg1_m2b92419074d948d4, arg2_m2b92419074d948d4.pos(), local11_2_m2b92419074d948d4, arg2_m2b92419074d948d4.name(), -1, 0.03F
      );
      local11_2_m2b92419074d948d4++;
      if (local10_1_m2b92419074d948d4) {
         renderTextOverMob(
            arg0_m2b92419074d948d4,
            arg1_m2b92419074d948d4,
            arg2_m2b92419074d948d4.pos(),
            local11_2_m2b92419074d948d4,
            arg2_m2b92419074d948d4.profession() + " " + arg2_m2b92419074d948d4.xp() + " xp",
            -1,
            0.02F
         );
         local11_2_m2b92419074d948d4++;
      }

      if (local10_1_m2b92419074d948d4) {
         int local12_6_m2b92419074d948d4 = arg2_m2b92419074d948d4.health() < arg2_m2b92419074d948d4.maxHealth() ? -23296 : -1;
         renderTextOverMob(
            arg0_m2b92419074d948d4,
            arg1_m2b92419074d948d4,
            arg2_m2b92419074d948d4.pos(),
            local11_2_m2b92419074d948d4,
            "health: "
               + String.format(Locale.ROOT, "%.1f", arg2_m2b92419074d948d4.health())
               + " / "
               + String.format(Locale.ROOT, "%.1f", arg2_m2b92419074d948d4.maxHealth()),
            local12_6_m2b92419074d948d4,
            0.02F
         );
         local11_2_m2b92419074d948d4++;
      }

      if (local10_1_m2b92419074d948d4 && !arg2_m2b92419074d948d4.inventory().equals("")) {
         renderTextOverMob(
            arg0_m2b92419074d948d4,
            arg1_m2b92419074d948d4,
            arg2_m2b92419074d948d4.pos(),
            local11_2_m2b92419074d948d4,
            arg2_m2b92419074d948d4.inventory(),
            -98404,
            0.02F
         );
         local11_2_m2b92419074d948d4++;
      }

      if (local10_1_m2b92419074d948d4) {
         for (String local13_10_m2b92419074d948d4 : arg2_m2b92419074d948d4.behaviors()) {
            renderTextOverMob(
               arg0_m2b92419074d948d4,
               arg1_m2b92419074d948d4,
               arg2_m2b92419074d948d4.pos(),
               local11_2_m2b92419074d948d4,
               local13_10_m2b92419074d948d4,
               -16711681,
               0.02F
            );
            local11_2_m2b92419074d948d4++;
         }
      }

      if (local10_1_m2b92419074d948d4) {
         for (String local13_14_m2b92419074d948d4 : arg2_m2b92419074d948d4.activities()) {
            renderTextOverMob(
               arg0_m2b92419074d948d4,
               arg1_m2b92419074d948d4,
               arg2_m2b92419074d948d4.pos(),
               local11_2_m2b92419074d948d4,
               local13_14_m2b92419074d948d4,
               -16711936,
               0.02F
            );
            local11_2_m2b92419074d948d4++;
         }
      }

      if (arg2_m2b92419074d948d4.wantsGolem()) {
         renderTextOverMob(
            arg0_m2b92419074d948d4, arg1_m2b92419074d948d4, arg2_m2b92419074d948d4.pos(), local11_2_m2b92419074d948d4, "Wants Golem", -23296, 0.02F
         );
         local11_2_m2b92419074d948d4++;
      }

      if (local10_1_m2b92419074d948d4 && arg2_m2b92419074d948d4.angerLevel() != -1) {
         renderTextOverMob(
            arg0_m2b92419074d948d4,
            arg1_m2b92419074d948d4,
            arg2_m2b92419074d948d4.pos(),
            local11_2_m2b92419074d948d4,
            "Anger Level: " + arg2_m2b92419074d948d4.angerLevel(),
            -98404,
            0.02F
         );
         local11_2_m2b92419074d948d4++;
      }

      if (local10_1_m2b92419074d948d4) {
         for (String local13_20_m2b92419074d948d4 : arg2_m2b92419074d948d4.gossips()) {
            if (local13_20_m2b92419074d948d4.startsWith(arg2_m2b92419074d948d4.name())) {
               renderTextOverMob(
                  arg0_m2b92419074d948d4,
                  arg1_m2b92419074d948d4,
                  arg2_m2b92419074d948d4.pos(),
                  local11_2_m2b92419074d948d4,
                  local13_20_m2b92419074d948d4,
                  -1,
                  0.02F
               );
            } else {
               renderTextOverMob(
                  arg0_m2b92419074d948d4,
                  arg1_m2b92419074d948d4,
                  arg2_m2b92419074d948d4.pos(),
                  local11_2_m2b92419074d948d4,
                  local13_20_m2b92419074d948d4,
                  -23296,
                  0.02F
               );
            }

            local11_2_m2b92419074d948d4++;
         }
      }

      if (local10_1_m2b92419074d948d4) {
         for (String local13_26_m2b92419074d948d4 : Lists.reverse(arg2_m2b92419074d948d4.memories())) {
            renderTextOverMob(
               arg0_m2b92419074d948d4,
               arg1_m2b92419074d948d4,
               arg2_m2b92419074d948d4.pos(),
               local11_2_m2b92419074d948d4,
               local13_26_m2b92419074d948d4,
               -3355444,
               0.02F
            );
            local11_2_m2b92419074d948d4++;
         }
      }

      if (local10_1_m2b92419074d948d4) {
         this.renderPath(
            arg0_m2b92419074d948d4, arg1_m2b92419074d948d4, arg2_m2b92419074d948d4, arg3_m2b92419074d948d4, arg4_m2b92419074d948d4, arg5_m2b92419074d948d4
         );
      }
   }

   private static void renderTextOverPoi(
      PoseStack arg0_m7eedcd4317d97019,
      MultiBufferSource arg1_m7eedcd4317d97019,
      String arg2_m7eedcd4317d97019,
      BrainDebugRenderer.PoiInfo arg3_m7eedcd4317d97019,
      int arg4_m7eedcd4317d97019,
      int arg5_m7eedcd4317d97019
   ) {
      renderTextOverPos(
         arg0_m7eedcd4317d97019, arg1_m7eedcd4317d97019, arg2_m7eedcd4317d97019, arg3_m7eedcd4317d97019.pos, arg4_m7eedcd4317d97019, arg5_m7eedcd4317d97019
      );
   }

   public void removePoi(BlockPos arg0_m62e3a493b6d0f6fb) {
      this.pois.remove(arg0_m62e3a493b6d0f6fb);
   }

   private void renderGhostPoi(
      PoseStack arg0_mdd8ec8c1e6eec3f4, MultiBufferSource arg1_mdd8ec8c1e6eec3f4, BlockPos arg2_mdd8ec8c1e6eec3f4, List<String> arg3_mdd8ec8c1e6eec3f4
   ) {
      float local5_1_mdd8ec8c1e6eec3f4 = 0.05F;
      DebugRenderer.renderFilledBox(arg0_mdd8ec8c1e6eec3f4, arg1_mdd8ec8c1e6eec3f4, arg2_mdd8ec8c1e6eec3f4, 0.05F, 0.2F, 0.2F, 1.0F, 0.3F);
      renderTextOverPos(arg0_mdd8ec8c1e6eec3f4, arg1_mdd8ec8c1e6eec3f4, arg3_mdd8ec8c1e6eec3f4 + "", arg2_mdd8ec8c1e6eec3f4, 0, -256);
      renderTextOverPos(arg0_mdd8ec8c1e6eec3f4, arg1_mdd8ec8c1e6eec3f4, "Ghost POI", arg2_mdd8ec8c1e6eec3f4, 1, -65536);
   }

   private void clearRemovedEntities() {
      this.brainDumpsPerEntity.entrySet().removeIf(arg0_ma7c3234d58bf7d72 -> {
         Entity local2_1_ma7c3234d58bf7d72 = this.minecraft.level.getEntity(arg0_ma7c3234d58bf7d72.getValue().id());
         return local2_1_ma7c3234d58bf7d72 == null || local2_1_ma7c3234d58bf7d72.isRemoved();
      });
   }

   public void addPoi(BrainDebugRenderer.PoiInfo arg0_m1fcf598d61a9e746) {
      this.pois.put(arg0_m1fcf598d61a9e746.pos, arg0_m1fcf598d61a9e746);
   }

   private Set<String> getTicketHolderNames(BrainDebugRenderer.PoiInfo arg0_m1ec55d8e4d5edd68) {
      return this.getTicketHolders(arg0_m1ec55d8e4d5edd68.pos).stream().map(DebugEntityNameGenerator::getEntityName).collect(Collectors.toSet());
   }

   public void addOrUpdateBrainDump(BrainDebugPayload.BrainDump arg0_m4a7676223df798b8) {
      this.brainDumpsPerEntity.put(arg0_m4a7676223df798b8.uuid(), arg0_m4a7676223df798b8);
   }

   private static void highlightPoi(PoseStack arg0_mb03c785c6899495e, MultiBufferSource arg1_mb03c785c6899495e, BlockPos arg2_mb03c785c6899495e) {
      float local3_1_mb03c785c6899495e = 0.05F;
      DebugRenderer.renderFilledBox(arg0_mb03c785c6899495e, arg1_mb03c785c6899495e, arg2_mb03c785c6899495e, 0.05F, 0.2F, 0.2F, 1.0F, 0.3F);
   }

   private boolean isPlayerCloseEnoughToMob(BrainDebugPayload.BrainDump arg0_m2bc45992f42d3f24) {
      Player local2_1_m2bc45992f42d3f24 = this.minecraft.player;
      BlockPos local3_2_m2bc45992f42d3f24 = BlockPos.containing(
         local2_1_m2bc45992f42d3f24.getX(), arg0_m2bc45992f42d3f24.pos().y(), local2_1_m2bc45992f42d3f24.getZ()
      );
      BlockPos local4_3_m2bc45992f42d3f24 = BlockPos.containing(arg0_m2bc45992f42d3f24.pos());
      return local3_2_m2bc45992f42d3f24.closerThan(local4_3_m2bc45992f42d3f24, 30.0);
   }

   @Override
   public void render(
      PoseStack arg0_m9b805122031182d7,
      MultiBufferSource arg1_m9b805122031182d7,
      double arg2_m9b805122031182d7,
      double arg3_m9b805122031182d7,
      double arg4_m9b805122031182d7
   ) {
      this.clearRemovedEntities();
      this.doRender(arg0_m9b805122031182d7, arg1_m9b805122031182d7, arg2_m9b805122031182d7, arg3_m9b805122031182d7, arg4_m9b805122031182d7);
      if (!this.minecraft.player.isSpectator()) {
         this.updateLastLookedAtUuid();
      }
   }

   private Collection<UUID> getPotentialTicketHolders(BlockPos arg0_mbdc0d8c98c4159e3) {
      return this.brainDumpsPerEntity
         .values()
         .stream()
         .filter(arg1_mae4c3bddd53fbd4c -> arg1_mae4c3bddd53fbd4c.hasPotentialPoi(arg0_mbdc0d8c98c4159e3))
         .map(BrainDebugPayload.BrainDump::uuid)
         .collect(Collectors.toSet());
   }

   private void renderPath(
      PoseStack arg0_m647000c4ce715a58,
      MultiBufferSource arg1_m647000c4ce715a58,
      BrainDebugPayload.BrainDump arg2_m647000c4ce715a58,
      double arg3_m647000c4ce715a58,
      double arg4_m647000c4ce715a58,
      double arg5_m647000c4ce715a58
   ) {
      if (arg2_m647000c4ce715a58.path() != null) {
         PathfindingRenderer.renderPath(
            arg0_m647000c4ce715a58,
            arg1_m647000c4ce715a58,
            arg2_m647000c4ce715a58.path(),
            0.5F,
            false,
            false,
            arg3_m647000c4ce715a58,
            arg4_m647000c4ce715a58,
            arg5_m647000c4ce715a58
         );
      }
   }

   public BrainDebugRenderer(Minecraft arg0_mb4b17a7fa0a627ad) {
      this.minecraft = arg0_mb4b17a7fa0a627ad;
   }

   private void updateLastLookedAtUuid() {
      DebugRenderer.getTargetedEntity(this.minecraft.getCameraEntity(), 8)
         .ifPresent(arg0_mea35246813aede88 -> this.lastLookedAtUuid = arg0_mea35246813aede88.getUUID());
   }

   private Map<BlockPos, List<String>> getGhostPois() {
      Map<BlockPos, List<String>> local1_1_mcbefddc15918813d = Maps.newHashMap();

      for (BrainDebugPayload.BrainDump local3_3_mcbefddc15918813d : this.brainDumpsPerEntity.values()) {
         for (BlockPos local5_5_mcbefddc15918813d : Iterables.concat(local3_3_mcbefddc15918813d.pois(), local3_3_mcbefddc15918813d.potentialPois())) {
            if (!this.pois.containsKey(local5_5_mcbefddc15918813d)) {
               local1_1_mcbefddc15918813d.computeIfAbsent(local5_5_mcbefddc15918813d, arg0_m97d0ae70c5202e15 -> Lists.newArrayList())
                  .add(local3_3_mcbefddc15918813d.name());
            }
         }
      }

      return local1_1_mcbefddc15918813d;
   }

   private void doRender(
      PoseStack arg0_m4eb613052471bef0,
      MultiBufferSource arg1_m4eb613052471bef0,
      double arg2_m4eb613052471bef0,
      double arg3_m4eb613052471bef0,
      double arg4_m4eb613052471bef0
   ) {
      BlockPos local9_1_m4eb613052471bef0 = BlockPos.containing(arg2_m4eb613052471bef0, arg3_m4eb613052471bef0, arg4_m4eb613052471bef0);
      this.brainDumpsPerEntity
         .values()
         .forEach(
            arg5_m4072c968cd63e9ca -> {
               if (this.isPlayerCloseEnoughToMob(arg5_m4072c968cd63e9ca)) {
                  this.renderBrainInfo(
                     arg0_m4eb613052471bef0,
                     arg1_m4eb613052471bef0,
                     arg5_m4072c968cd63e9ca,
                     arg2_m4eb613052471bef0,
                     arg3_m4eb613052471bef0,
                     arg4_m4eb613052471bef0
                  );
               }
            }
         );

      for (BlockPos local11_3_m4eb613052471bef0 : this.pois.keySet()) {
         if (local9_1_m4eb613052471bef0.closerThan(local11_3_m4eb613052471bef0, 30.0)) {
            highlightPoi(arg0_m4eb613052471bef0, arg1_m4eb613052471bef0, local11_3_m4eb613052471bef0);
         }
      }

      this.pois.values().forEach(arg3_m660b271e83dded98 -> {
         if (local9_1_m4eb613052471bef0.closerThan(arg3_m660b271e83dded98.pos, 30.0)) {
            this.renderPoiInfo(arg0_m4eb613052471bef0, arg1_m4eb613052471bef0, arg3_m660b271e83dded98);
         }
      });
      this.getGhostPois().forEach((arg3_m0a3954defc47f273, arg4_m0a3954defc47f273) -> {
         if (local9_1_m4eb613052471bef0.closerThan(arg3_m0a3954defc47f273, 30.0)) {
            this.renderGhostPoi(arg0_m4eb613052471bef0, arg1_m4eb613052471bef0, arg3_m0a3954defc47f273, (List<String>)arg4_m0a3954defc47f273);
         }
      });
   }

   @OnlyIn(Dist.CLIENT)
   public static class PoiInfo {
      public final BlockPos pos;
      public final String type;
      public int freeTicketCount;

      public PoiInfo(BlockPos arg0_m490fe655bfc1ddad, String arg1_m490fe655bfc1ddad, int arg2_m490fe655bfc1ddad) {
         this.pos = arg0_m490fe655bfc1ddad;
         this.type = arg1_m490fe655bfc1ddad;
         this.freeTicketCount = arg2_m490fe655bfc1ddad;
      }
   }
}
