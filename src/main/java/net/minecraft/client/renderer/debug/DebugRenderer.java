package net.minecraft.client.renderer.debug;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShapeRenderer;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.client.renderer.debug.SolidFaceRenderer;
import net.minecraft.client.renderer.debug.WaterDebugRenderer;

@OnlyIn(Dist.CLIENT)
public class DebugRenderer {
   public final PathfindingRenderer pathfindingRenderer = new PathfindingRenderer();
   public final DebugRenderer.SimpleDebugRenderer waterDebugRenderer;
   public final DebugRenderer.SimpleDebugRenderer chunkBorderRenderer;
   public final DebugRenderer.SimpleDebugRenderer heightMapRenderer;
   public final DebugRenderer.SimpleDebugRenderer collisionBoxRenderer;
   public final DebugRenderer.SimpleDebugRenderer supportBlockRenderer;
   public final NeighborsUpdateRenderer neighborsUpdateRenderer;
   public final RedstoneWireOrientationsRenderer redstoneWireOrientationsRenderer;
   public final StructureRenderer structureRenderer;
   public final DebugRenderer.SimpleDebugRenderer lightDebugRenderer;
   public final DebugRenderer.SimpleDebugRenderer worldGenAttemptRenderer;
   public final DebugRenderer.SimpleDebugRenderer solidFaceRenderer;
   public final DebugRenderer.SimpleDebugRenderer chunkRenderer;
   public final BrainDebugRenderer brainDebugRenderer;
   public final VillageSectionsDebugRenderer villageSectionsDebugRenderer;
   public final BeeDebugRenderer beeDebugRenderer;
   public final RaidDebugRenderer raidDebugRenderer;
   public final GoalSelectorDebugRenderer goalSelectorRenderer;
   public final GameTestDebugRenderer gameTestDebugRenderer;
   public final GameEventListenerRenderer gameEventListenerRenderer;
   public final LightSectionDebugRenderer skyLightSectionDebugRenderer;
   public final BreezeDebugRenderer breezeDebugRenderer;
   public final ChunkCullingDebugRenderer chunkCullingDebugRenderer;
   public final OctreeDebugRenderer octreeDebugRenderer;
   private boolean renderChunkborder;
   private boolean renderOctree;

   public static void renderFloatingText(
      PoseStack arg0_m780bffab2de28efa,
      MultiBufferSource arg1_m780bffab2de28efa,
      String arg2_m780bffab2de28efa,
      double arg3_m780bffab2de28efa,
      double arg4_m780bffab2de28efa,
      double arg5_m780bffab2de28efa,
      int arg6_m780bffab2de28efa
   ) {
      renderFloatingText(
         arg0_m780bffab2de28efa,
         arg1_m780bffab2de28efa,
         arg2_m780bffab2de28efa,
         arg3_m780bffab2de28efa,
         arg4_m780bffab2de28efa,
         arg5_m780bffab2de28efa,
         arg6_m780bffab2de28efa,
         0.02F
      );
   }

   public static void renderFloatingText(
      PoseStack arg0_mcca4c1ce5c09787b,
      MultiBufferSource arg1_mcca4c1ce5c09787b,
      String arg2_mcca4c1ce5c09787b,
      double arg3_mcca4c1ce5c09787b,
      double arg4_mcca4c1ce5c09787b,
      double arg5_mcca4c1ce5c09787b,
      int arg6_mcca4c1ce5c09787b,
      float arg7_mcca4c1ce5c09787b,
      boolean arg8_mcca4c1ce5c09787b,
      float arg9_mcca4c1ce5c09787b,
      boolean arg10_mcca4c1ce5c09787b
   ) {
      Minecraft local14_1_mcca4c1ce5c09787b = Minecraft.getInstance();
      Camera local15_2_mcca4c1ce5c09787b = local14_1_mcca4c1ce5c09787b.gameRenderer.getMainCamera();
      if (local15_2_mcca4c1ce5c09787b.isInitialized() && local14_1_mcca4c1ce5c09787b.getEntityRenderDispatcher().options != null) {
         Font local16_3_mcca4c1ce5c09787b = local14_1_mcca4c1ce5c09787b.font;
         double local17_4_mcca4c1ce5c09787b = local15_2_mcca4c1ce5c09787b.getPosition().x;
         double local19_5_mcca4c1ce5c09787b = local15_2_mcca4c1ce5c09787b.getPosition().y;
         double local21_6_mcca4c1ce5c09787b = local15_2_mcca4c1ce5c09787b.getPosition().z;
         arg0_mcca4c1ce5c09787b.pushPose();
         arg0_mcca4c1ce5c09787b.translate(
            (float)(arg3_mcca4c1ce5c09787b - local17_4_mcca4c1ce5c09787b),
            (float)(arg4_mcca4c1ce5c09787b - local19_5_mcca4c1ce5c09787b) + 0.07F,
            (float)(arg5_mcca4c1ce5c09787b - local21_6_mcca4c1ce5c09787b)
         );
         arg0_mcca4c1ce5c09787b.mulPose(local15_2_mcca4c1ce5c09787b.rotation());
         arg0_mcca4c1ce5c09787b.scale(arg7_mcca4c1ce5c09787b, -arg7_mcca4c1ce5c09787b, arg7_mcca4c1ce5c09787b);
         float local23_9_mcca4c1ce5c09787b = arg8_mcca4c1ce5c09787b ? -local16_3_mcca4c1ce5c09787b.width(arg2_mcca4c1ce5c09787b) / 2.0F : 0.0F;
         local23_9_mcca4c1ce5c09787b -= arg9_mcca4c1ce5c09787b / arg7_mcca4c1ce5c09787b;
         local16_3_mcca4c1ce5c09787b.drawInBatch(
            arg2_mcca4c1ce5c09787b,
            local23_9_mcca4c1ce5c09787b,
            0.0F,
            arg6_mcca4c1ce5c09787b,
            false,
            arg0_mcca4c1ce5c09787b.last().pose(),
            arg1_mcca4c1ce5c09787b,
            arg10_mcca4c1ce5c09787b ? Font.DisplayMode.SEE_THROUGH : Font.DisplayMode.NORMAL,
            0,
            15728880
         );
         arg0_mcca4c1ce5c09787b.popPose();
      }
   }

   private static Vec3 shiftHue(float arg0_m8c872ec0bba30be8, float arg1_m8c872ec0bba30be8, float arg2_m8c872ec0bba30be8, float arg3_m8c872ec0bba30be8) {
      Vec3 local4_1_m8c872ec0bba30be8 = mixColor(arg3_m8c872ec0bba30be8).scale(arg0_m8c872ec0bba30be8);
      Vec3 local5_2_m8c872ec0bba30be8 = mixColor((arg3_m8c872ec0bba30be8 + 0.33333334F) % 1.0F).scale(arg1_m8c872ec0bba30be8);
      Vec3 local6_3_m8c872ec0bba30be8 = mixColor((arg3_m8c872ec0bba30be8 + 0.6666667F) % 1.0F).scale(arg2_m8c872ec0bba30be8);
      Vec3 local7_4_m8c872ec0bba30be8 = local4_1_m8c872ec0bba30be8.add(local5_2_m8c872ec0bba30be8).add(local6_3_m8c872ec0bba30be8);
      double local8_5_m8c872ec0bba30be8 = Math.max(
         Math.max(1.0, local7_4_m8c872ec0bba30be8.x), Math.max(local7_4_m8c872ec0bba30be8.y, local7_4_m8c872ec0bba30be8.z)
      );
      return new Vec3(
         local7_4_m8c872ec0bba30be8.x / local8_5_m8c872ec0bba30be8,
         local7_4_m8c872ec0bba30be8.y / local8_5_m8c872ec0bba30be8,
         local7_4_m8c872ec0bba30be8.z / local8_5_m8c872ec0bba30be8
      );
   }

   public boolean toggleRenderOctree() {
      return this.renderOctree = !this.renderOctree;
   }

   public static Optional<Entity> getTargetedEntity(@Nullable Entity arg0_m96169673ed9b734a, int arg1_m96169673ed9b734a) {
      if (arg0_m96169673ed9b734a == null) {
         return Optional.empty();
      } else {
         Vec3 local2_2_m96169673ed9b734a = arg0_m96169673ed9b734a.getEyePosition();
         Vec3 local3_3_m96169673ed9b734a = arg0_m96169673ed9b734a.getViewVector(1.0F).scale(arg1_m96169673ed9b734a);
         Vec3 local4_4_m96169673ed9b734a = local2_2_m96169673ed9b734a.add(local3_3_m96169673ed9b734a);
         AABB local5_5_m96169673ed9b734a = arg0_m96169673ed9b734a.getBoundingBox().expandTowards(local3_3_m96169673ed9b734a).inflate(1.0);
         int local6_6_m96169673ed9b734a = arg1_m96169673ed9b734a * arg1_m96169673ed9b734a;
         EntityHitResult local7_7_m96169673ed9b734a = ProjectileUtil.getEntityHitResult(
            arg0_m96169673ed9b734a,
            local2_2_m96169673ed9b734a,
            local4_4_m96169673ed9b734a,
            local5_5_m96169673ed9b734a,
            EntitySelector.CAN_BE_PICKED,
            local6_6_m96169673ed9b734a
         );
         if (local7_7_m96169673ed9b734a == null) {
            return Optional.empty();
         } else {
            return local2_2_m96169673ed9b734a.distanceToSqr(local7_7_m96169673ed9b734a.getLocation()) > local6_6_m96169673ed9b734a
               ? Optional.empty()
               : Optional.of(local7_7_m96169673ed9b734a.getEntity());
         }
      }
   }

   private static Vec3 mixColor(float arg0_mf4dc036da7432305) {
      float local1_1_mf4dc036da7432305 = 5.99999F;
      int local2_2_mf4dc036da7432305 = (int)(Mth.clamp(arg0_mf4dc036da7432305, 0.0F, 1.0F) * 5.99999F);
      float local3_3_mf4dc036da7432305 = arg0_mf4dc036da7432305 * 5.99999F - local2_2_mf4dc036da7432305;

      return switch (local2_2_mf4dc036da7432305) {
         case 0 -> new Vec3(1.0, local3_3_mf4dc036da7432305, 0.0);
         case 1 -> new Vec3(1.0F - local3_3_mf4dc036da7432305, 1.0, 0.0);
         case 2 -> new Vec3(0.0, 1.0, local3_3_mf4dc036da7432305);
         case 3 -> new Vec3(0.0, 1.0 - local3_3_mf4dc036da7432305, 1.0);
         case 4 -> new Vec3(local3_3_mf4dc036da7432305, 0.0, 1.0);
         case 5 -> new Vec3(1.0, 0.0, 1.0 - local3_3_mf4dc036da7432305);
         default -> throw new IllegalStateException("Unexpected value: " + local2_2_mf4dc036da7432305);
      };
   }

   public static void renderFilledUnitCube(
      PoseStack arg0_m7223fcc864170ab7,
      MultiBufferSource arg1_m7223fcc864170ab7,
      BlockPos arg2_m7223fcc864170ab7,
      float arg3_m7223fcc864170ab7,
      float arg4_m7223fcc864170ab7,
      float arg5_m7223fcc864170ab7,
      float arg6_m7223fcc864170ab7
   ) {
      renderFilledBox(
         arg0_m7223fcc864170ab7,
         arg1_m7223fcc864170ab7,
         arg2_m7223fcc864170ab7,
         arg2_m7223fcc864170ab7.offset(1, 1, 1),
         arg3_m7223fcc864170ab7,
         arg4_m7223fcc864170ab7,
         arg5_m7223fcc864170ab7,
         arg6_m7223fcc864170ab7
      );
   }

   public void render(
      PoseStack arg0_m423631863bca03ae,
      Frustum arg1_m423631863bca03ae,
      MultiBufferSource.BufferSource arg2_m423631863bca03ae,
      double arg3_m423631863bca03ae,
      double arg4_m423631863bca03ae,
      double arg5_m423631863bca03ae
   ) {
      if (this.renderChunkborder && !Minecraft.getInstance().showOnlyReducedInfo()) {
         this.chunkBorderRenderer
            .render(arg0_m423631863bca03ae, arg2_m423631863bca03ae, arg3_m423631863bca03ae, arg4_m423631863bca03ae, arg5_m423631863bca03ae);
      }

      if (this.renderOctree) {
         this.octreeDebugRenderer
            .render(
               arg0_m423631863bca03ae, arg1_m423631863bca03ae, arg2_m423631863bca03ae, arg3_m423631863bca03ae, arg4_m423631863bca03ae, arg5_m423631863bca03ae
            );
      }

      this.gameTestDebugRenderer.render(arg0_m423631863bca03ae, arg2_m423631863bca03ae, arg3_m423631863bca03ae, arg4_m423631863bca03ae, arg5_m423631863bca03ae);
   }

   public static void renderFilledBox(
      PoseStack arg0_m85b7b135aa8f68c1,
      MultiBufferSource arg1_m85b7b135aa8f68c1,
      AABB arg2_m85b7b135aa8f68c1,
      float arg3_m85b7b135aa8f68c1,
      float arg4_m85b7b135aa8f68c1,
      float arg5_m85b7b135aa8f68c1,
      float arg6_m85b7b135aa8f68c1
   ) {
      renderFilledBox(
         arg0_m85b7b135aa8f68c1,
         arg1_m85b7b135aa8f68c1,
         arg2_m85b7b135aa8f68c1.minX,
         arg2_m85b7b135aa8f68c1.minY,
         arg2_m85b7b135aa8f68c1.minZ,
         arg2_m85b7b135aa8f68c1.maxX,
         arg2_m85b7b135aa8f68c1.maxY,
         arg2_m85b7b135aa8f68c1.maxZ,
         arg3_m85b7b135aa8f68c1,
         arg4_m85b7b135aa8f68c1,
         arg5_m85b7b135aa8f68c1,
         arg6_m85b7b135aa8f68c1
      );
   }

   public static void renderFloatingText(
      PoseStack arg0_me3772e6f82195da8,
      MultiBufferSource arg1_me3772e6f82195da8,
      String arg2_me3772e6f82195da8,
      int arg3_me3772e6f82195da8,
      int arg4_me3772e6f82195da8,
      int arg5_me3772e6f82195da8,
      int arg6_me3772e6f82195da8
   ) {
      renderFloatingText(
         arg0_me3772e6f82195da8,
         arg1_me3772e6f82195da8,
         arg2_me3772e6f82195da8,
         arg3_me3772e6f82195da8 + 0.5,
         arg4_me3772e6f82195da8 + 0.5,
         arg5_me3772e6f82195da8 + 0.5,
         arg6_me3772e6f82195da8
      );
   }

   public static void renderFilledBox(
      PoseStack arg0_mc882b8f51d1f6cb0,
      MultiBufferSource arg1_mc882b8f51d1f6cb0,
      double arg2_mc882b8f51d1f6cb0,
      double arg3_mc882b8f51d1f6cb0,
      double arg4_mc882b8f51d1f6cb0,
      double arg5_mc882b8f51d1f6cb0,
      double arg6_mc882b8f51d1f6cb0,
      double arg7_mc882b8f51d1f6cb0,
      float arg8_mc882b8f51d1f6cb0,
      float arg9_mc882b8f51d1f6cb0,
      float arg10_mc882b8f51d1f6cb0,
      float arg11_mc882b8f51d1f6cb0
   ) {
      VertexConsumer local18_1_mc882b8f51d1f6cb0 = arg1_mc882b8f51d1f6cb0.getBuffer(RenderType.debugFilledBox());
      ShapeRenderer.addChainedFilledBoxVertices(
         arg0_mc882b8f51d1f6cb0,
         local18_1_mc882b8f51d1f6cb0,
         arg2_mc882b8f51d1f6cb0,
         arg3_mc882b8f51d1f6cb0,
         arg4_mc882b8f51d1f6cb0,
         arg5_mc882b8f51d1f6cb0,
         arg6_mc882b8f51d1f6cb0,
         arg7_mc882b8f51d1f6cb0,
         arg8_mc882b8f51d1f6cb0,
         arg9_mc882b8f51d1f6cb0,
         arg10_mc882b8f51d1f6cb0,
         arg11_mc882b8f51d1f6cb0
      );
   }

   public boolean switchRenderChunkborder() {
      this.renderChunkborder = !this.renderChunkborder;
      return this.renderChunkborder;
   }

   public static void renderVoxelShape(
      PoseStack arg0_m1b737a7f93dd4b08,
      VertexConsumer arg1_m1b737a7f93dd4b08,
      VoxelShape arg2_m1b737a7f93dd4b08,
      double arg3_m1b737a7f93dd4b08,
      double arg4_m1b737a7f93dd4b08,
      double arg5_m1b737a7f93dd4b08,
      float arg6_m1b737a7f93dd4b08,
      float arg7_m1b737a7f93dd4b08,
      float arg8_m1b737a7f93dd4b08,
      float arg9_m1b737a7f93dd4b08,
      boolean arg10_m1b737a7f93dd4b08
   ) {
      List<AABB> local14_1_m1b737a7f93dd4b08 = arg2_m1b737a7f93dd4b08.toAabbs();
      if (!local14_1_m1b737a7f93dd4b08.isEmpty()) {
         int local15_4_m1b737a7f93dd4b08 = arg10_m1b737a7f93dd4b08 ? local14_1_m1b737a7f93dd4b08.size() : local14_1_m1b737a7f93dd4b08.size() * 8;
         ShapeRenderer.renderShape(
            arg0_m1b737a7f93dd4b08,
            arg1_m1b737a7f93dd4b08,
            Shapes.create(local14_1_m1b737a7f93dd4b08.get(0)),
            arg3_m1b737a7f93dd4b08,
            arg4_m1b737a7f93dd4b08,
            arg5_m1b737a7f93dd4b08,
            ARGB.colorFromFloat(arg9_m1b737a7f93dd4b08, arg6_m1b737a7f93dd4b08, arg7_m1b737a7f93dd4b08, arg8_m1b737a7f93dd4b08)
         );

         for (int local16_5_m1b737a7f93dd4b08 = 1; local16_5_m1b737a7f93dd4b08 < local14_1_m1b737a7f93dd4b08.size(); local16_5_m1b737a7f93dd4b08++) {
            AABB local17_6_m1b737a7f93dd4b08 = local14_1_m1b737a7f93dd4b08.get(local16_5_m1b737a7f93dd4b08);
            float local18_7_m1b737a7f93dd4b08 = (float)local16_5_m1b737a7f93dd4b08 / local15_4_m1b737a7f93dd4b08;
            Vec3 local19_8_m1b737a7f93dd4b08 = shiftHue(arg6_m1b737a7f93dd4b08, arg7_m1b737a7f93dd4b08, arg8_m1b737a7f93dd4b08, local18_7_m1b737a7f93dd4b08);
            ShapeRenderer.renderShape(
               arg0_m1b737a7f93dd4b08,
               arg1_m1b737a7f93dd4b08,
               Shapes.create(local17_6_m1b737a7f93dd4b08),
               arg3_m1b737a7f93dd4b08,
               arg4_m1b737a7f93dd4b08,
               arg5_m1b737a7f93dd4b08,
               ARGB.colorFromFloat(
                  arg9_m1b737a7f93dd4b08, (float)local19_8_m1b737a7f93dd4b08.x, (float)local19_8_m1b737a7f93dd4b08.y, (float)local19_8_m1b737a7f93dd4b08.z
               )
            );
         }
      }
   }

   public static void renderFilledBox(
      PoseStack arg0_maad073727e093a7e,
      MultiBufferSource arg1_maad073727e093a7e,
      BlockPos arg2_maad073727e093a7e,
      float arg3_maad073727e093a7e,
      float arg4_maad073727e093a7e,
      float arg5_maad073727e093a7e,
      float arg6_maad073727e093a7e,
      float arg7_maad073727e093a7e
   ) {
      Camera local8_1_maad073727e093a7e = Minecraft.getInstance().gameRenderer.getMainCamera();
      if (local8_1_maad073727e093a7e.isInitialized()) {
         Vec3 local9_2_maad073727e093a7e = local8_1_maad073727e093a7e.getPosition().reverse();
         AABB local10_3_maad073727e093a7e = new AABB(arg2_maad073727e093a7e).move(local9_2_maad073727e093a7e).inflate(arg3_maad073727e093a7e);
         renderFilledBox(
            arg0_maad073727e093a7e,
            arg1_maad073727e093a7e,
            local10_3_maad073727e093a7e,
            arg4_maad073727e093a7e,
            arg5_maad073727e093a7e,
            arg6_maad073727e093a7e,
            arg7_maad073727e093a7e
         );
      }
   }

   public void clear() {
      this.pathfindingRenderer.clear();
      this.waterDebugRenderer.clear();
      this.chunkBorderRenderer.clear();
      this.heightMapRenderer.clear();
      this.collisionBoxRenderer.clear();
      this.supportBlockRenderer.clear();
      this.neighborsUpdateRenderer.clear();
      this.structureRenderer.clear();
      this.lightDebugRenderer.clear();
      this.worldGenAttemptRenderer.clear();
      this.solidFaceRenderer.clear();
      this.chunkRenderer.clear();
      this.brainDebugRenderer.clear();
      this.villageSectionsDebugRenderer.clear();
      this.beeDebugRenderer.clear();
      this.raidDebugRenderer.clear();
      this.goalSelectorRenderer.clear();
      this.gameTestDebugRenderer.clear();
      this.gameEventListenerRenderer.clear();
      this.skyLightSectionDebugRenderer.clear();
      this.breezeDebugRenderer.clear();
      this.chunkCullingDebugRenderer.clear();
   }

   public DebugRenderer(Minecraft arg0_m5553420f4bebb320) {
      this.waterDebugRenderer = new net.minecraft.client.renderer.debug.WaterDebugRenderer(arg0_m5553420f4bebb320);
      this.chunkBorderRenderer = new ChunkBorderRenderer(arg0_m5553420f4bebb320);
      this.heightMapRenderer = new HeightMapRenderer(arg0_m5553420f4bebb320);
      this.collisionBoxRenderer = new CollisionBoxRenderer(arg0_m5553420f4bebb320);
      this.supportBlockRenderer = new SupportBlockRenderer(arg0_m5553420f4bebb320);
      this.neighborsUpdateRenderer = new NeighborsUpdateRenderer(arg0_m5553420f4bebb320);
      this.redstoneWireOrientationsRenderer = new RedstoneWireOrientationsRenderer(arg0_m5553420f4bebb320);
      this.structureRenderer = new StructureRenderer(arg0_m5553420f4bebb320);
      this.lightDebugRenderer = new LightDebugRenderer(arg0_m5553420f4bebb320);
      this.worldGenAttemptRenderer = new WorldGenAttemptRenderer();
      this.solidFaceRenderer = new net.minecraft.client.renderer.debug.SolidFaceRenderer(arg0_m5553420f4bebb320);
      this.chunkRenderer = new ChunkDebugRenderer(arg0_m5553420f4bebb320);
      this.brainDebugRenderer = new BrainDebugRenderer(arg0_m5553420f4bebb320);
      this.villageSectionsDebugRenderer = new VillageSectionsDebugRenderer();
      this.beeDebugRenderer = new BeeDebugRenderer(arg0_m5553420f4bebb320);
      this.raidDebugRenderer = new RaidDebugRenderer(arg0_m5553420f4bebb320);
      this.goalSelectorRenderer = new GoalSelectorDebugRenderer(arg0_m5553420f4bebb320);
      this.gameTestDebugRenderer = new GameTestDebugRenderer();
      this.gameEventListenerRenderer = new GameEventListenerRenderer(arg0_m5553420f4bebb320);
      this.skyLightSectionDebugRenderer = new LightSectionDebugRenderer(arg0_m5553420f4bebb320, LightLayer.SKY);
      this.breezeDebugRenderer = new BreezeDebugRenderer(arg0_m5553420f4bebb320);
      this.chunkCullingDebugRenderer = new ChunkCullingDebugRenderer(arg0_m5553420f4bebb320);
      this.octreeDebugRenderer = new OctreeDebugRenderer(arg0_m5553420f4bebb320);
   }

   public void renderAfterTranslucents(
      PoseStack arg0_m9120932b46566305,
      MultiBufferSource.BufferSource arg1_m9120932b46566305,
      double arg2_m9120932b46566305,
      double arg3_m9120932b46566305,
      double arg4_m9120932b46566305
   ) {
      this.chunkCullingDebugRenderer
         .render(arg0_m9120932b46566305, arg1_m9120932b46566305, arg2_m9120932b46566305, arg3_m9120932b46566305, arg4_m9120932b46566305);
   }

   public static void renderFloatingText(
      PoseStack arg0_mf6ac82be87205f05,
      MultiBufferSource arg1_mf6ac82be87205f05,
      String arg2_mf6ac82be87205f05,
      double arg3_mf6ac82be87205f05,
      double arg4_mf6ac82be87205f05,
      double arg5_mf6ac82be87205f05,
      int arg6_mf6ac82be87205f05,
      float arg7_mf6ac82be87205f05
   ) {
      renderFloatingText(
         arg0_mf6ac82be87205f05,
         arg1_mf6ac82be87205f05,
         arg2_mf6ac82be87205f05,
         arg3_mf6ac82be87205f05,
         arg4_mf6ac82be87205f05,
         arg5_mf6ac82be87205f05,
         arg6_mf6ac82be87205f05,
         arg7_mf6ac82be87205f05,
         true,
         0.0F,
         false
      );
   }

   public static void renderFilledBox(
      PoseStack arg0_m65bfd061ab57f327,
      MultiBufferSource arg1_m65bfd061ab57f327,
      BlockPos arg2_m65bfd061ab57f327,
      BlockPos arg3_m65bfd061ab57f327,
      float arg4_m65bfd061ab57f327,
      float arg5_m65bfd061ab57f327,
      float arg6_m65bfd061ab57f327,
      float arg7_m65bfd061ab57f327
   ) {
      Camera local8_1_m65bfd061ab57f327 = Minecraft.getInstance().gameRenderer.getMainCamera();
      if (local8_1_m65bfd061ab57f327.isInitialized()) {
         Vec3 local9_2_m65bfd061ab57f327 = local8_1_m65bfd061ab57f327.getPosition().reverse();
         AABB local10_3_m65bfd061ab57f327 = AABB.encapsulatingFullBlocks(arg2_m65bfd061ab57f327, arg3_m65bfd061ab57f327).move(local9_2_m65bfd061ab57f327);
         renderFilledBox(
            arg0_m65bfd061ab57f327,
            arg1_m65bfd061ab57f327,
            local10_3_m65bfd061ab57f327,
            arg4_m65bfd061ab57f327,
            arg5_m65bfd061ab57f327,
            arg6_m65bfd061ab57f327,
            arg7_m65bfd061ab57f327
         );
      }
   }

   @OnlyIn(Dist.CLIENT)
   public interface SimpleDebugRenderer {
      default void clear() {
      }

      void render(PoseStack var1, MultiBufferSource var2, double var3, double var5, double var7);
   }
}
