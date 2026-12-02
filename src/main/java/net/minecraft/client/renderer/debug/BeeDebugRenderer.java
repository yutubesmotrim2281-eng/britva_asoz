package net.minecraft.client.renderer.debug;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.network.protocol.common.custom.BeeDebugPayload;
import net.minecraft.network.protocol.common.custom.HiveDebugPayload;
import net.minecraft.network.protocol.game.DebugEntityNameGenerator;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class BeeDebugRenderer implements DebugRenderer.SimpleDebugRenderer {
   private static final boolean SHOW_GOAL_FOR_ALL_BEES = true;
   private static final boolean SHOW_NAME_FOR_ALL_BEES = true;
   private static final boolean SHOW_HIVE_FOR_ALL_BEES = true;
   private static final boolean SHOW_FLOWER_POS_FOR_ALL_BEES = true;
   private static final boolean SHOW_TRAVEL_TICKS_FOR_ALL_BEES = true;
   private static final boolean SHOW_PATH_FOR_ALL_BEES = false;
   private static final boolean SHOW_GOAL_FOR_SELECTED_BEE = true;
   private static final boolean SHOW_NAME_FOR_SELECTED_BEE = true;
   private static final boolean SHOW_HIVE_FOR_SELECTED_BEE = true;
   private static final boolean SHOW_FLOWER_POS_FOR_SELECTED_BEE = true;
   private static final boolean SHOW_TRAVEL_TICKS_FOR_SELECTED_BEE = true;
   private static final boolean SHOW_PATH_FOR_SELECTED_BEE = true;
   private static final boolean SHOW_HIVE_MEMBERS = true;
   private static final boolean SHOW_BLACKLISTS = true;
   private static final int MAX_RENDER_DIST_FOR_HIVE_OVERLAY = 30;
   private static final int MAX_RENDER_DIST_FOR_BEE_OVERLAY = 30;
   private static final int MAX_TARGETING_DIST = 8;
   private static final int HIVE_TIMEOUT = 20;
   private static final float TEXT_SCALE = 0.02F;
   private static final int ORANGE = -23296;
   private static final int GRAY = -3355444;
   private static final int PINK = -98404;
   private final Minecraft minecraft;
   private final Map<BlockPos, BeeDebugRenderer.HiveDebugInfo> hives = new HashMap<>();
   private final Map<UUID, BeeDebugPayload.BeeInfo> beeInfosPerEntity = new HashMap<>();
   @Nullable
   private UUID lastLookedAtUuid;

   private Map<BlockPos, List<String>> getGhostHives() {
      Map<BlockPos, List<String>> local1_1_mcd56ec94eaf8b4b8 = Maps.newHashMap();

      for (BeeDebugPayload.BeeInfo local3_3_mcd56ec94eaf8b4b8 : this.beeInfosPerEntity.values()) {
         if (local3_3_mcd56ec94eaf8b4b8.hivePos() != null && !this.hives.containsKey(local3_3_mcd56ec94eaf8b4b8.hivePos())) {
            local1_1_mcd56ec94eaf8b4b8.computeIfAbsent(local3_3_mcd56ec94eaf8b4b8.hivePos(), arg0_m0c1c6adb034e3968 -> Lists.newArrayList())
               .add(local3_3_mcd56ec94eaf8b4b8.generateName());
         }
      }

      return local1_1_mcd56ec94eaf8b4b8;
   }

   public BeeDebugRenderer(Minecraft arg0_m510e71e9d6692537) {
      this.minecraft = arg0_m510e71e9d6692537;
   }

   private void renderHiveInfo(
      PoseStack arg0_m2a78ef15272e60da,
      MultiBufferSource arg1_m2a78ef15272e60da,
      HiveDebugPayload.HiveInfo arg2_m2a78ef15272e60da,
      Collection<UUID> arg3_m2a78ef15272e60da
   ) {
      int local5_1_m2a78ef15272e60da = 0;
      if (!arg3_m2a78ef15272e60da.isEmpty()) {
         renderTextOverHive(
            arg0_m2a78ef15272e60da,
            arg1_m2a78ef15272e60da,
            "Blacklisted by " + getBeeUuidsAsString(arg3_m2a78ef15272e60da),
            arg2_m2a78ef15272e60da,
            local5_1_m2a78ef15272e60da++,
            -65536
         );
      }

      renderTextOverHive(
         arg0_m2a78ef15272e60da,
         arg1_m2a78ef15272e60da,
         "Out: " + getBeeUuidsAsString(this.getHiveMembers(arg2_m2a78ef15272e60da.pos())),
         arg2_m2a78ef15272e60da,
         local5_1_m2a78ef15272e60da++,
         -3355444
      );
      if (arg2_m2a78ef15272e60da.occupantCount() == 0) {
         renderTextOverHive(arg0_m2a78ef15272e60da, arg1_m2a78ef15272e60da, "In: -", arg2_m2a78ef15272e60da, local5_1_m2a78ef15272e60da++, -256);
      } else if (arg2_m2a78ef15272e60da.occupantCount() == 1) {
         renderTextOverHive(arg0_m2a78ef15272e60da, arg1_m2a78ef15272e60da, "In: 1 bee", arg2_m2a78ef15272e60da, local5_1_m2a78ef15272e60da++, -256);
      } else {
         renderTextOverHive(
            arg0_m2a78ef15272e60da,
            arg1_m2a78ef15272e60da,
            "In: " + arg2_m2a78ef15272e60da.occupantCount() + " bees",
            arg2_m2a78ef15272e60da,
            local5_1_m2a78ef15272e60da++,
            -256
         );
      }

      renderTextOverHive(
         arg0_m2a78ef15272e60da,
         arg1_m2a78ef15272e60da,
         "Honey: " + arg2_m2a78ef15272e60da.honeyLevel(),
         arg2_m2a78ef15272e60da,
         local5_1_m2a78ef15272e60da++,
         -23296
      );
      renderTextOverHive(
         arg0_m2a78ef15272e60da,
         arg1_m2a78ef15272e60da,
         arg2_m2a78ef15272e60da.hiveType() + (arg2_m2a78ef15272e60da.sedated() ? " (sedated)" : ""),
         arg2_m2a78ef15272e60da,
         local5_1_m2a78ef15272e60da++,
         -1
      );
   }

   private static String getBeeUuidsAsString(Collection<UUID> arg0_m0564698b33195ea7) {
      if (arg0_m0564698b33195ea7.isEmpty()) {
         return "-";
      } else {
         return arg0_m0564698b33195ea7.size() > 3
            ? arg0_m0564698b33195ea7.size() + " bees"
            : arg0_m0564698b33195ea7.stream().map(DebugEntityNameGenerator::getEntityName).collect(Collectors.toSet()).toString();
      }
   }

   private boolean isPlayerCloseEnoughToMob(BeeDebugPayload.BeeInfo arg0_mb1cb570022c26324) {
      Player local2_1_mb1cb570022c26324 = this.minecraft.player;
      BlockPos local3_2_mb1cb570022c26324 = BlockPos.containing(
         local2_1_mb1cb570022c26324.getX(), arg0_mb1cb570022c26324.pos().y(), local2_1_mb1cb570022c26324.getZ()
      );
      BlockPos local4_3_mb1cb570022c26324 = BlockPos.containing(arg0_mb1cb570022c26324.pos());
      return local3_2_mb1cb570022c26324.closerThan(local4_3_mb1cb570022c26324, 30.0);
   }

   private static void renderTextOverMob(
      PoseStack arg0_m38fede6ab1c70204,
      MultiBufferSource arg1_m38fede6ab1c70204,
      Position arg2_m38fede6ab1c70204,
      int arg3_m38fede6ab1c70204,
      String arg4_m38fede6ab1c70204,
      int arg5_m38fede6ab1c70204,
      float arg6_m38fede6ab1c70204
   ) {
      double local7_1_m38fede6ab1c70204 = 2.4;
      double local9_2_m38fede6ab1c70204 = 0.25;
      BlockPos local11_3_m38fede6ab1c70204 = BlockPos.containing(arg2_m38fede6ab1c70204);
      double local12_4_m38fede6ab1c70204 = local11_3_m38fede6ab1c70204.getX() + 0.5;
      double local14_5_m38fede6ab1c70204 = arg2_m38fede6ab1c70204.y() + 2.4 + arg3_m38fede6ab1c70204 * 0.25;
      double local16_6_m38fede6ab1c70204 = local11_3_m38fede6ab1c70204.getZ() + 0.5;
      float local18_7_m38fede6ab1c70204 = 0.5F;
      DebugRenderer.renderFloatingText(
         arg0_m38fede6ab1c70204,
         arg1_m38fede6ab1c70204,
         arg4_m38fede6ab1c70204,
         local12_4_m38fede6ab1c70204,
         local14_5_m38fede6ab1c70204,
         local16_6_m38fede6ab1c70204,
         arg5_m38fede6ab1c70204,
         arg6_m38fede6ab1c70204,
         false,
         0.5F,
         true
      );
   }

   private boolean isBeeSelected(BeeDebugPayload.BeeInfo arg0_me1bd4d9808e757a2) {
      return Objects.equals(this.lastLookedAtUuid, arg0_me1bd4d9808e757a2.uuid());
   }

   private Set<String> getHiveMemberNames(HiveDebugPayload.HiveInfo arg0_m0c756b4baba7d678) {
      return this.getHiveMembers(arg0_m0c756b4baba7d678.pos()).stream().map(DebugEntityNameGenerator::getEntityName).collect(Collectors.toSet());
   }

   public void removeBeeInfo(int arg0_m2717328da768a97f) {
      this.beeInfosPerEntity.values().removeIf(arg1_m6115b200903420c7 -> arg1_m6115b200903420c7.id() == arg0_m2717328da768a97f);
   }

   private static void renderTextOverHive(
      PoseStack arg0_m0e4ff1c6f6b21954,
      MultiBufferSource arg1_m0e4ff1c6f6b21954,
      String arg2_m0e4ff1c6f6b21954,
      HiveDebugPayload.HiveInfo arg3_m0e4ff1c6f6b21954,
      int arg4_m0e4ff1c6f6b21954,
      int arg5_m0e4ff1c6f6b21954
   ) {
      renderTextOverPos(
         arg0_m0e4ff1c6f6b21954, arg1_m0e4ff1c6f6b21954, arg2_m0e4ff1c6f6b21954, arg3_m0e4ff1c6f6b21954.pos(), arg4_m0e4ff1c6f6b21954, arg5_m0e4ff1c6f6b21954
      );
   }

   private void doRender(PoseStack arg0_ma02fa3f6637d2565, MultiBufferSource arg1_ma02fa3f6637d2565) {
      BlockPos local3_1_ma02fa3f6637d2565 = this.getCamera().getBlockPosition();
      this.beeInfosPerEntity.values().forEach(arg2_md1e37a0907cb635e -> {
         if (this.isPlayerCloseEnoughToMob(arg2_md1e37a0907cb635e)) {
            this.renderBeeInfo(arg0_ma02fa3f6637d2565, arg1_ma02fa3f6637d2565, arg2_md1e37a0907cb635e);
         }
      });
      this.renderFlowerInfos(arg0_ma02fa3f6637d2565, arg1_ma02fa3f6637d2565);

      for (BlockPos local5_3_ma02fa3f6637d2565 : this.hives.keySet()) {
         if (local3_1_ma02fa3f6637d2565.closerThan(local5_3_ma02fa3f6637d2565, 30.0)) {
            highlightHive(arg0_ma02fa3f6637d2565, arg1_ma02fa3f6637d2565, local5_3_ma02fa3f6637d2565);
         }
      }

      Map<BlockPos, Set<UUID>> local4_6_ma02fa3f6637d2565 = this.createHiveBlacklistMap();
      this.hives
         .values()
         .forEach(
            arg4_m84131afc176dde1c -> {
               if (local3_1_ma02fa3f6637d2565.closerThan(arg4_m84131afc176dde1c.info.pos(), 30.0)) {
                  Set<UUID> local6_1_m84131afc176dde1c = local4_6_ma02fa3f6637d2565.get(arg4_m84131afc176dde1c.info.pos());
                  this.renderHiveInfo(
                     arg0_ma02fa3f6637d2565,
                     arg1_ma02fa3f6637d2565,
                     arg4_m84131afc176dde1c.info,
                     local6_1_m84131afc176dde1c == null ? Sets.newHashSet() : local6_1_m84131afc176dde1c
                  );
               }
            }
         );
      this.getGhostHives().forEach((arg3_m99ef6a9638a81db5, arg4_m99ef6a9638a81db5) -> {
         if (local3_1_ma02fa3f6637d2565.closerThan(arg3_m99ef6a9638a81db5, 30.0)) {
            this.renderGhostHive(arg0_ma02fa3f6637d2565, arg1_ma02fa3f6637d2565, arg3_m99ef6a9638a81db5, (List<String>)arg4_m99ef6a9638a81db5);
         }
      });
   }

   private Collection<UUID> getHiveMembers(BlockPos arg0_m660a6363ff7e805b) {
      return this.beeInfosPerEntity
         .values()
         .stream()
         .filter(arg1_m472af356165875a4 -> arg1_m472af356165875a4.hasHive(arg0_m660a6363ff7e805b))
         .map(BeeDebugPayload.BeeInfo::uuid)
         .collect(Collectors.toSet());
   }

   private static void renderTextOverPos(
      PoseStack arg0_mbed895c974fa38f5,
      MultiBufferSource arg1_mbed895c974fa38f5,
      String arg2_mbed895c974fa38f5,
      BlockPos arg3_mbed895c974fa38f5,
      int arg4_mbed895c974fa38f5,
      int arg5_mbed895c974fa38f5
   ) {
      double local6_1_mbed895c974fa38f5 = 1.3;
      double local8_2_mbed895c974fa38f5 = 0.2;
      double local10_3_mbed895c974fa38f5 = arg3_mbed895c974fa38f5.getX() + 0.5;
      double local12_4_mbed895c974fa38f5 = arg3_mbed895c974fa38f5.getY() + 1.3 + arg4_mbed895c974fa38f5 * 0.2;
      double local14_5_mbed895c974fa38f5 = arg3_mbed895c974fa38f5.getZ() + 0.5;
      DebugRenderer.renderFloatingText(
         arg0_mbed895c974fa38f5,
         arg1_mbed895c974fa38f5,
         arg2_mbed895c974fa38f5,
         local10_3_mbed895c974fa38f5,
         local12_4_mbed895c974fa38f5,
         local14_5_mbed895c974fa38f5,
         arg5_mbed895c974fa38f5,
         0.02F,
         true,
         0.0F,
         true
      );
   }

   @Override
   public void render(
      PoseStack arg0_m6458a78da30288ad,
      MultiBufferSource arg1_m6458a78da30288ad,
      double arg2_m6458a78da30288ad,
      double arg3_m6458a78da30288ad,
      double arg4_m6458a78da30288ad
   ) {
      this.clearRemovedHives();
      this.clearRemovedBees();
      this.doRender(arg0_m6458a78da30288ad, arg1_m6458a78da30288ad);
      if (!this.minecraft.player.isSpectator()) {
         this.updateLastLookedAtUuid();
      }
   }

   private static void highlightHive(PoseStack arg0_mea23035e54543a77, MultiBufferSource arg1_mea23035e54543a77, BlockPos arg2_mea23035e54543a77) {
      float local3_1_mea23035e54543a77 = 0.05F;
      DebugRenderer.renderFilledBox(arg0_mea23035e54543a77, arg1_mea23035e54543a77, arg2_mea23035e54543a77, 0.05F, 0.2F, 0.2F, 1.0F, 0.3F);
   }

   @Override
   public void clear() {
      this.hives.clear();
      this.beeInfosPerEntity.clear();
      this.lastLookedAtUuid = null;
   }

   public void addOrUpdateBeeInfo(BeeDebugPayload.BeeInfo arg0_m33ba61e4e37121ed) {
      this.beeInfosPerEntity.put(arg0_m33ba61e4e37121ed.uuid(), arg0_m33ba61e4e37121ed);
   }

   private Map<BlockPos, Set<UUID>> createHiveBlacklistMap() {
      Map<BlockPos, Set<UUID>> local1_1_m2b0cd675e8ac06f7 = Maps.newHashMap();
      this.beeInfosPerEntity
         .values()
         .forEach(
            arg1_m1ffb805e988e344b -> arg1_m1ffb805e988e344b.blacklistedHives()
               .forEach(
                  arg2_mdbac8a100cd05d3d -> local1_1_m2b0cd675e8ac06f7.computeIfAbsent(arg2_mdbac8a100cd05d3d, arg0_m3d806b542543d038 -> Sets.newHashSet())
                     .add(arg1_m1ffb805e988e344b.uuid())
               )
         );
      return local1_1_m2b0cd675e8ac06f7;
   }

   private void clearRemovedHives() {
      long local1_1_med3c50d895084fc7 = this.minecraft.level.getGameTime() - 20L;
      this.hives.entrySet().removeIf(arg1_m4f5ca169e3e085ae -> arg1_m4f5ca169e3e085ae.getValue().lastSeen() < local1_1_med3c50d895084fc7);
   }

   private Camera getCamera() {
      return this.minecraft.gameRenderer.getMainCamera();
   }

   public void addOrUpdateHiveInfo(HiveDebugPayload.HiveInfo arg0_mf5e148518f21142b, long arg1_mf5e148518f21142b) {
      this.hives.put(arg0_mf5e148518f21142b.pos(), new BeeDebugRenderer.HiveDebugInfo(arg0_mf5e148518f21142b, arg1_mf5e148518f21142b));
   }

   private void renderPath(PoseStack arg0_mffdad50c03bef64a, MultiBufferSource arg1_mffdad50c03bef64a, BeeDebugPayload.BeeInfo arg2_mffdad50c03bef64a) {
      if (arg2_mffdad50c03bef64a.path() != null) {
         PathfindingRenderer.renderPath(
            arg0_mffdad50c03bef64a,
            arg1_mffdad50c03bef64a,
            arg2_mffdad50c03bef64a.path(),
            0.5F,
            false,
            false,
            this.getCamera().getPosition().x(),
            this.getCamera().getPosition().y(),
            this.getCamera().getPosition().z()
         );
      }
   }

   private void renderFlowerInfos(PoseStack arg0_m0caeed759b90a5f7, MultiBufferSource arg1_m0caeed759b90a5f7) {
      Map<BlockPos, Set<UUID>> local3_1_m0caeed759b90a5f7 = Maps.newHashMap();
      this.beeInfosPerEntity
         .values()
         .forEach(
            arg1_md49e533a91e3a9d7 -> {
               if (arg1_md49e533a91e3a9d7.flowerPos() != null) {
                  local3_1_m0caeed759b90a5f7.computeIfAbsent(arg1_md49e533a91e3a9d7.flowerPos(), arg0_m3f942c5268bf2a7a -> new HashSet<>())
                     .add(arg1_md49e533a91e3a9d7.uuid());
               }
            }
         );
      local3_1_m0caeed759b90a5f7.forEach(
         (arg2_mece068725c130bde, arg3_mece068725c130bde) -> {
            Set<String> local4_1_mece068725c130bde = arg3_mece068725c130bde.stream().map(DebugEntityNameGenerator::getEntityName).collect(Collectors.toSet());
            int local5_2_mece068725c130bde = 1;
            renderTextOverPos(
               arg0_m0caeed759b90a5f7,
               arg1_m0caeed759b90a5f7,
               local4_1_mece068725c130bde.toString(),
               arg2_mece068725c130bde,
               local5_2_mece068725c130bde++,
               -256
            );
            renderTextOverPos(arg0_m0caeed759b90a5f7, arg1_m0caeed759b90a5f7, "Flower", arg2_mece068725c130bde, local5_2_mece068725c130bde++, -1);
            float local6_3_mece068725c130bde = 0.05F;
            DebugRenderer.renderFilledBox(arg0_m0caeed759b90a5f7, arg1_m0caeed759b90a5f7, arg2_mece068725c130bde, 0.05F, 0.8F, 0.8F, 0.0F, 0.3F);
         }
      );
   }

   private void renderBeeInfo(PoseStack arg0_m2a2b7cec2bbf53d1, MultiBufferSource arg1_m2a2b7cec2bbf53d1, BeeDebugPayload.BeeInfo arg2_m2a2b7cec2bbf53d1) {
      boolean local4_1_m2a2b7cec2bbf53d1 = this.isBeeSelected(arg2_m2a2b7cec2bbf53d1);
      int local5_2_m2a2b7cec2bbf53d1 = 0;
      renderTextOverMob(
         arg0_m2a2b7cec2bbf53d1,
         arg1_m2a2b7cec2bbf53d1,
         arg2_m2a2b7cec2bbf53d1.pos(),
         local5_2_m2a2b7cec2bbf53d1++,
         arg2_m2a2b7cec2bbf53d1.toString(),
         -1,
         0.03F
      );
      if (arg2_m2a2b7cec2bbf53d1.hivePos() == null) {
         renderTextOverMob(arg0_m2a2b7cec2bbf53d1, arg1_m2a2b7cec2bbf53d1, arg2_m2a2b7cec2bbf53d1.pos(), local5_2_m2a2b7cec2bbf53d1++, "No hive", -98404, 0.02F);
      } else {
         renderTextOverMob(
            arg0_m2a2b7cec2bbf53d1,
            arg1_m2a2b7cec2bbf53d1,
            arg2_m2a2b7cec2bbf53d1.pos(),
            local5_2_m2a2b7cec2bbf53d1++,
            "Hive: " + this.getPosDescription(arg2_m2a2b7cec2bbf53d1, arg2_m2a2b7cec2bbf53d1.hivePos()),
            -256,
            0.02F
         );
      }

      if (arg2_m2a2b7cec2bbf53d1.flowerPos() == null) {
         renderTextOverMob(
            arg0_m2a2b7cec2bbf53d1, arg1_m2a2b7cec2bbf53d1, arg2_m2a2b7cec2bbf53d1.pos(), local5_2_m2a2b7cec2bbf53d1++, "No flower", -98404, 0.02F
         );
      } else {
         renderTextOverMob(
            arg0_m2a2b7cec2bbf53d1,
            arg1_m2a2b7cec2bbf53d1,
            arg2_m2a2b7cec2bbf53d1.pos(),
            local5_2_m2a2b7cec2bbf53d1++,
            "Flower: " + this.getPosDescription(arg2_m2a2b7cec2bbf53d1, arg2_m2a2b7cec2bbf53d1.flowerPos()),
            -256,
            0.02F
         );
      }

      for (String local7_8_m2a2b7cec2bbf53d1 : arg2_m2a2b7cec2bbf53d1.goals()) {
         renderTextOverMob(
            arg0_m2a2b7cec2bbf53d1,
            arg1_m2a2b7cec2bbf53d1,
            arg2_m2a2b7cec2bbf53d1.pos(),
            local5_2_m2a2b7cec2bbf53d1++,
            local7_8_m2a2b7cec2bbf53d1,
            -16711936,
            0.02F
         );
      }

      if (local4_1_m2a2b7cec2bbf53d1) {
         this.renderPath(arg0_m2a2b7cec2bbf53d1, arg1_m2a2b7cec2bbf53d1, arg2_m2a2b7cec2bbf53d1);
      }

      if (arg2_m2a2b7cec2bbf53d1.travelTicks() > 0) {
         int local6_14_m2a2b7cec2bbf53d1 = arg2_m2a2b7cec2bbf53d1.travelTicks() < 2400 ? -3355444 : -23296;
         renderTextOverMob(
            arg0_m2a2b7cec2bbf53d1,
            arg1_m2a2b7cec2bbf53d1,
            arg2_m2a2b7cec2bbf53d1.pos(),
            local5_2_m2a2b7cec2bbf53d1++,
            "Travelling: " + arg2_m2a2b7cec2bbf53d1.travelTicks() + " ticks",
            local6_14_m2a2b7cec2bbf53d1,
            0.02F
         );
      }
   }

   private String getPosDescription(BeeDebugPayload.BeeInfo arg0_m8ead781ff3029e87, BlockPos arg1_m8ead781ff3029e87) {
      double local3_1_m8ead781ff3029e87 = Math.sqrt(arg1_m8ead781ff3029e87.distToCenterSqr(arg0_m8ead781ff3029e87.pos()));
      double local5_2_m8ead781ff3029e87 = Math.round(local3_1_m8ead781ff3029e87 * 10.0) / 10.0;
      return arg1_m8ead781ff3029e87.toShortString() + " (dist " + local5_2_m8ead781ff3029e87 + ")";
   }

   private void updateLastLookedAtUuid() {
      DebugRenderer.getTargetedEntity(this.minecraft.getCameraEntity(), 8)
         .ifPresent(arg0_ma25749c3c0d10c3d -> this.lastLookedAtUuid = arg0_ma25749c3c0d10c3d.getUUID());
   }

   private void clearRemovedBees() {
      this.beeInfosPerEntity.entrySet().removeIf(arg0_m6afd8f4b75197088 -> this.minecraft.level.getEntity(arg0_m6afd8f4b75197088.getValue().id()) == null);
   }

   private void renderGhostHive(
      PoseStack arg0_m82533956e4269013, MultiBufferSource arg1_m82533956e4269013, BlockPos arg2_m82533956e4269013, List<String> arg3_m82533956e4269013
   ) {
      float local5_1_m82533956e4269013 = 0.05F;
      DebugRenderer.renderFilledBox(arg0_m82533956e4269013, arg1_m82533956e4269013, arg2_m82533956e4269013, 0.05F, 0.2F, 0.2F, 1.0F, 0.3F);
      renderTextOverPos(arg0_m82533956e4269013, arg1_m82533956e4269013, arg3_m82533956e4269013 + "", arg2_m82533956e4269013, 0, -256);
      renderTextOverPos(arg0_m82533956e4269013, arg1_m82533956e4269013, "Ghost Hive", arg2_m82533956e4269013, 1, -65536);
   }

   @OnlyIn(Dist.CLIENT)
   record HiveDebugInfo(HiveDebugPayload.HiveInfo info, long lastSeen) {
   }
}
