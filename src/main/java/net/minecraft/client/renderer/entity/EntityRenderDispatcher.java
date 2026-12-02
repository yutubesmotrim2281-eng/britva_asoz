package net.minecraft.client.renderer.entity;

import baritone.utils.accessor.IEntityRenderManager;
import com.google.common.collect.ImmutableMap;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.Map;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.Font;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MapRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShapeRenderer;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.debug.DebugRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.client.resources.model.EquipmentAssetManager;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.EnderDragonPart;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Quaternionf;
import org.joml.Vector3f;

@OnlyIn(Dist.CLIENT)
public class EntityRenderDispatcher implements IEntityRenderManager, ResourceManagerReloadListener {
   private static final RenderType SHADOW_RENDER_TYPE = RenderType.entityShadow(ResourceLocation.withDefaultNamespace("textures/misc/shadow.png"));
   private static final float MAX_SHADOW_RADIUS = 32.0F;
   private static final float SHADOW_POWER_FALLOFF_Y = 0.5F;
   private Map<EntityType<?>, EntityRenderer<?, ?>> renderers = ImmutableMap.of();
   private Map<PlayerSkin.Model, EntityRenderer<? extends Player, ?>> playerRenderers = Map.of();
   public final TextureManager textureManager;
   private Level level;
   public Camera camera;
   private Quaternionf cameraOrientation;
   public Entity crosshairPickEntity;
   private final ItemModelResolver itemModelResolver;
   private final MapRenderer mapRenderer;
   private final BlockRenderDispatcher blockRenderDispatcher;
   private final ItemInHandRenderer itemInHandRenderer;
   private final Font font;
   public final Options options;
   private final Supplier<EntityModelSet> entityModels;
   private final EquipmentAssetManager equipmentAssets;
   private boolean shouldRenderShadow = true;
   private boolean renderHitBoxes;

   @Override
   public double renderPosZ() {
      return this.camera.getPosition().z;
   }

   private void renderFlame(
      PoseStack arg0_m8dfb503bbd040ab0, MultiBufferSource arg1_m8dfb503bbd040ab0, EntityRenderState arg2_m8dfb503bbd040ab0, Quaternionf arg3_m8dfb503bbd040ab0
   ) {
      TextureAtlasSprite local5_1_m8dfb503bbd040ab0 = ModelBakery.FIRE_0.sprite();
      TextureAtlasSprite local6_2_m8dfb503bbd040ab0 = ModelBakery.FIRE_1.sprite();
      arg0_m8dfb503bbd040ab0.pushPose();
      float local7_3_m8dfb503bbd040ab0 = arg2_m8dfb503bbd040ab0.boundingBoxWidth * 1.4F;
      arg0_m8dfb503bbd040ab0.scale(local7_3_m8dfb503bbd040ab0, local7_3_m8dfb503bbd040ab0, local7_3_m8dfb503bbd040ab0);
      float local8_4_m8dfb503bbd040ab0 = 0.5F;
      float local9_5_m8dfb503bbd040ab0 = 0.0F;
      float local10_6_m8dfb503bbd040ab0 = arg2_m8dfb503bbd040ab0.boundingBoxHeight / local7_3_m8dfb503bbd040ab0;
      float local11_7_m8dfb503bbd040ab0 = 0.0F;
      arg0_m8dfb503bbd040ab0.mulPose(arg3_m8dfb503bbd040ab0);
      arg0_m8dfb503bbd040ab0.translate(0.0F, 0.0F, 0.3F - (int)local10_6_m8dfb503bbd040ab0 * 0.02F);
      float local12_8_m8dfb503bbd040ab0 = 0.0F;
      int local13_9_m8dfb503bbd040ab0 = 0;
      VertexConsumer local14_10_m8dfb503bbd040ab0 = arg1_m8dfb503bbd040ab0.getBuffer(Sheets.cutoutBlockSheet());
      PoseStack.Pose local15_11_m8dfb503bbd040ab0 = arg0_m8dfb503bbd040ab0.last();

      while (local10_6_m8dfb503bbd040ab0 > 0.0F) {
         TextureAtlasSprite local16_14_m8dfb503bbd040ab0 = local13_9_m8dfb503bbd040ab0 % 2 == 0 ? local5_1_m8dfb503bbd040ab0 : local6_2_m8dfb503bbd040ab0;
         float local17_15_m8dfb503bbd040ab0 = local16_14_m8dfb503bbd040ab0.getU0();
         float local18_16_m8dfb503bbd040ab0 = local16_14_m8dfb503bbd040ab0.getV0();
         float local19_17_m8dfb503bbd040ab0 = local16_14_m8dfb503bbd040ab0.getU1();
         float local20_18_m8dfb503bbd040ab0 = local16_14_m8dfb503bbd040ab0.getV1();
         if (local13_9_m8dfb503bbd040ab0 / 2 % 2 == 0) {
            float local21_19_m8dfb503bbd040ab0 = local19_17_m8dfb503bbd040ab0;
            local19_17_m8dfb503bbd040ab0 = local17_15_m8dfb503bbd040ab0;
            local17_15_m8dfb503bbd040ab0 = local21_19_m8dfb503bbd040ab0;
         }

         fireVertex(
            local15_11_m8dfb503bbd040ab0,
            local14_10_m8dfb503bbd040ab0,
            -local8_4_m8dfb503bbd040ab0 - 0.0F,
            0.0F - local11_7_m8dfb503bbd040ab0,
            local12_8_m8dfb503bbd040ab0,
            local19_17_m8dfb503bbd040ab0,
            local20_18_m8dfb503bbd040ab0
         );
         fireVertex(
            local15_11_m8dfb503bbd040ab0,
            local14_10_m8dfb503bbd040ab0,
            local8_4_m8dfb503bbd040ab0 - 0.0F,
            0.0F - local11_7_m8dfb503bbd040ab0,
            local12_8_m8dfb503bbd040ab0,
            local17_15_m8dfb503bbd040ab0,
            local20_18_m8dfb503bbd040ab0
         );
         fireVertex(
            local15_11_m8dfb503bbd040ab0,
            local14_10_m8dfb503bbd040ab0,
            local8_4_m8dfb503bbd040ab0 - 0.0F,
            1.4F - local11_7_m8dfb503bbd040ab0,
            local12_8_m8dfb503bbd040ab0,
            local17_15_m8dfb503bbd040ab0,
            local18_16_m8dfb503bbd040ab0
         );
         fireVertex(
            local15_11_m8dfb503bbd040ab0,
            local14_10_m8dfb503bbd040ab0,
            -local8_4_m8dfb503bbd040ab0 - 0.0F,
            1.4F - local11_7_m8dfb503bbd040ab0,
            local12_8_m8dfb503bbd040ab0,
            local19_17_m8dfb503bbd040ab0,
            local18_16_m8dfb503bbd040ab0
         );
         local10_6_m8dfb503bbd040ab0 -= 0.45F;
         local11_7_m8dfb503bbd040ab0 -= 0.45F;
         local8_4_m8dfb503bbd040ab0 *= 0.9F;
         local12_8_m8dfb503bbd040ab0 -= 0.03F;
         local13_9_m8dfb503bbd040ab0++;
      }

      arg0_m8dfb503bbd040ab0.popPose();
   }

   public Quaternionf cameraOrientation() {
      return this.cameraOrientation;
   }

   public <E extends Entity> void render(
      E arg0_mc3651fe9e54539c4,
      double arg1_mc3651fe9e54539c4,
      double arg2_mc3651fe9e54539c4,
      double arg3_mc3651fe9e54539c4,
      float arg4_mc3651fe9e54539c4,
      PoseStack arg5_mc3651fe9e54539c4,
      MultiBufferSource arg6_mc3651fe9e54539c4,
      int arg7_mc3651fe9e54539c4
   ) {
      EntityRenderer<? super E, ?> local12_1_mc3651fe9e54539c4 = this.getRenderer(arg0_mc3651fe9e54539c4);
      this.render(
         arg0_mc3651fe9e54539c4,
         arg1_mc3651fe9e54539c4,
         arg2_mc3651fe9e54539c4,
         arg3_mc3651fe9e54539c4,
         arg4_mc3651fe9e54539c4,
         arg5_mc3651fe9e54539c4,
         arg6_mc3651fe9e54539c4,
         arg7_mc3651fe9e54539c4,
         local12_1_mc3651fe9e54539c4
      );
   }

   public void setRenderHitBoxes(boolean arg0_m1294252703f70399) {
      this.renderHitBoxes = arg0_m1294252703f70399;
   }

   private <E extends Entity, S extends EntityRenderState> void render(
      E arg0_m6ef697080dfa82f1,
      double arg1_m6ef697080dfa82f1,
      double arg2_m6ef697080dfa82f1,
      double arg3_m6ef697080dfa82f1,
      float arg4_m6ef697080dfa82f1,
      PoseStack arg5_m6ef697080dfa82f1,
      MultiBufferSource arg6_m6ef697080dfa82f1,
      int arg7_m6ef697080dfa82f1,
      EntityRenderer<? super E, S> arg8_m6ef697080dfa82f1
   ) {
      try {
         S local13_1_m6ef697080dfa82f1 = arg8_m6ef697080dfa82f1.createRenderState(arg0_m6ef697080dfa82f1, arg4_m6ef697080dfa82f1);
         Vec3 local14_2_m6ef697080dfa82f1 = arg8_m6ef697080dfa82f1.getRenderOffset(local13_1_m6ef697080dfa82f1);
         double local15_3_m6ef697080dfa82f1 = arg1_m6ef697080dfa82f1 + local14_2_m6ef697080dfa82f1.x();
         double local17_4_m6ef697080dfa82f1 = arg2_m6ef697080dfa82f1 + local14_2_m6ef697080dfa82f1.y();
         double local19_5_m6ef697080dfa82f1 = arg3_m6ef697080dfa82f1 + local14_2_m6ef697080dfa82f1.z();
         arg5_m6ef697080dfa82f1.pushPose();
         arg5_m6ef697080dfa82f1.translate(local15_3_m6ef697080dfa82f1, local17_4_m6ef697080dfa82f1, local19_5_m6ef697080dfa82f1);
         arg8_m6ef697080dfa82f1.render(local13_1_m6ef697080dfa82f1, arg5_m6ef697080dfa82f1, arg6_m6ef697080dfa82f1, arg7_m6ef697080dfa82f1);
         if (local13_1_m6ef697080dfa82f1.displayFireAnimation) {
            this.renderFlame(
               arg5_m6ef697080dfa82f1,
               arg6_m6ef697080dfa82f1,
               local13_1_m6ef697080dfa82f1,
               Mth.rotationAroundAxis(Mth.Y_AXIS, this.cameraOrientation, new Quaternionf())
            );
         }

         if (arg0_m6ef697080dfa82f1 instanceof Player) {
            arg5_m6ef697080dfa82f1.translate(-local14_2_m6ef697080dfa82f1.x(), -local14_2_m6ef697080dfa82f1.y(), -local14_2_m6ef697080dfa82f1.z());
         }

         if (this.options.entityShadows().get() && this.shouldRenderShadow && !local13_1_m6ef697080dfa82f1.isInvisible) {
            float local21_8_m6ef697080dfa82f1 = arg8_m6ef697080dfa82f1.getShadowRadius(local13_1_m6ef697080dfa82f1);
            if (local21_8_m6ef697080dfa82f1 > 0.0F) {
               double local22_9_m6ef697080dfa82f1 = local13_1_m6ef697080dfa82f1.distanceToCameraSq;
               float local24_10_m6ef697080dfa82f1 = (float)(
                  (1.0 - local22_9_m6ef697080dfa82f1 / 256.0) * arg8_m6ef697080dfa82f1.getShadowStrength(local13_1_m6ef697080dfa82f1)
               );
               if (local24_10_m6ef697080dfa82f1 > 0.0F) {
                  renderShadow(
                     arg5_m6ef697080dfa82f1,
                     arg6_m6ef697080dfa82f1,
                     local13_1_m6ef697080dfa82f1,
                     local24_10_m6ef697080dfa82f1,
                     arg4_m6ef697080dfa82f1,
                     this.level,
                     Math.min(local21_8_m6ef697080dfa82f1, 32.0F)
                  );
               }
            }
         }

         if (!(arg0_m6ef697080dfa82f1 instanceof Player)) {
            arg5_m6ef697080dfa82f1.translate(-local14_2_m6ef697080dfa82f1.x(), -local14_2_m6ef697080dfa82f1.y(), -local14_2_m6ef697080dfa82f1.z());
         }

         if (this.renderHitBoxes && !local13_1_m6ef697080dfa82f1.isInvisible && !Minecraft.getInstance().showOnlyReducedInfo()) {
            renderHitbox(
               arg5_m6ef697080dfa82f1, arg6_m6ef697080dfa82f1.getBuffer(RenderType.lines()), arg0_m6ef697080dfa82f1, arg4_m6ef697080dfa82f1, 1.0F, 1.0F, 1.0F
            );
         }

         arg5_m6ef697080dfa82f1.popPose();
      } catch (Throwable local13_16_m6ef697080dfa82f1) {
         CrashReport local14_17_m6ef697080dfa82f1 = CrashReport.forThrowable(local13_16_m6ef697080dfa82f1, "Rendering entity in world");
         CrashReportCategory local15_18_m6ef697080dfa82f1 = local14_17_m6ef697080dfa82f1.addCategory("Entity being rendered");
         arg0_m6ef697080dfa82f1.fillCrashReportCategory(local15_18_m6ef697080dfa82f1);
         CrashReportCategory local16_19_m6ef697080dfa82f1 = local14_17_m6ef697080dfa82f1.addCategory("Renderer details");
         local16_19_m6ef697080dfa82f1.setDetail("Assigned renderer", arg8_m6ef697080dfa82f1);
         local16_19_m6ef697080dfa82f1.setDetail(
            "Location", CrashReportCategory.formatLocation(this.level, arg1_m6ef697080dfa82f1, arg2_m6ef697080dfa82f1, arg3_m6ef697080dfa82f1)
         );
         local16_19_m6ef697080dfa82f1.setDetail("Delta", arg4_m6ef697080dfa82f1);
         throw new ReportedException(local14_17_m6ef697080dfa82f1);
      }
   }

   public double distanceToSqr(Entity arg0_mb4e4c0b6bbf52b57) {
      return this.camera.getPosition().distanceToSqr(arg0_mb4e4c0b6bbf52b57.position());
   }

   public double distanceToSqr(double arg0_m3a1ca6891b98fe12, double arg1_m3a1ca6891b98fe12, double arg2_m3a1ca6891b98fe12) {
      return this.camera.getPosition().distanceToSqr(arg0_m3a1ca6891b98fe12, arg1_m3a1ca6891b98fe12, arg2_m3a1ca6891b98fe12);
   }

   private static void renderBlockShadow(
      PoseStack.Pose arg0_m8cbd93036dda6ce2,
      VertexConsumer arg1_m8cbd93036dda6ce2,
      ChunkAccess arg2_m8cbd93036dda6ce2,
      LevelReader arg3_m8cbd93036dda6ce2,
      BlockPos arg4_m8cbd93036dda6ce2,
      double arg5_m8cbd93036dda6ce2,
      double arg6_m8cbd93036dda6ce2,
      double arg7_m8cbd93036dda6ce2,
      float arg8_m8cbd93036dda6ce2,
      float arg9_m8cbd93036dda6ce2
   ) {
      BlockPos local13_1_m8cbd93036dda6ce2 = arg4_m8cbd93036dda6ce2.below();
      BlockState local14_2_m8cbd93036dda6ce2 = arg2_m8cbd93036dda6ce2.getBlockState(local13_1_m8cbd93036dda6ce2);
      if (local14_2_m8cbd93036dda6ce2.getRenderShape() != RenderShape.INVISIBLE
         && arg3_m8cbd93036dda6ce2.getMaxLocalRawBrightness(arg4_m8cbd93036dda6ce2) > 3
         && local14_2_m8cbd93036dda6ce2.isCollisionShapeFullBlock(arg2_m8cbd93036dda6ce2, local13_1_m8cbd93036dda6ce2)) {
         VoxelShape local15_3_m8cbd93036dda6ce2 = local14_2_m8cbd93036dda6ce2.getShape(arg2_m8cbd93036dda6ce2, local13_1_m8cbd93036dda6ce2);
         if (!local15_3_m8cbd93036dda6ce2.isEmpty()) {
            float local16_4_m8cbd93036dda6ce2 = LightTexture.getBrightness(
               arg3_m8cbd93036dda6ce2.dimensionType(), arg3_m8cbd93036dda6ce2.getMaxLocalRawBrightness(arg4_m8cbd93036dda6ce2)
            );
            float local17_5_m8cbd93036dda6ce2 = arg9_m8cbd93036dda6ce2 * 0.5F * local16_4_m8cbd93036dda6ce2;
            if (local17_5_m8cbd93036dda6ce2 >= 0.0F) {
               if (local17_5_m8cbd93036dda6ce2 > 1.0F) {
                  local17_5_m8cbd93036dda6ce2 = 1.0F;
               }

               int local18_7_m8cbd93036dda6ce2 = ARGB.color(Mth.floor(local17_5_m8cbd93036dda6ce2 * 255.0F), 255, 255, 255);
               AABB local19_8_m8cbd93036dda6ce2 = local15_3_m8cbd93036dda6ce2.bounds();
               double local20_9_m8cbd93036dda6ce2 = arg4_m8cbd93036dda6ce2.getX() + local19_8_m8cbd93036dda6ce2.minX;
               double local22_10_m8cbd93036dda6ce2 = arg4_m8cbd93036dda6ce2.getX() + local19_8_m8cbd93036dda6ce2.maxX;
               double local24_11_m8cbd93036dda6ce2 = arg4_m8cbd93036dda6ce2.getY() + local19_8_m8cbd93036dda6ce2.minY;
               double local26_12_m8cbd93036dda6ce2 = arg4_m8cbd93036dda6ce2.getZ() + local19_8_m8cbd93036dda6ce2.minZ;
               double local28_13_m8cbd93036dda6ce2 = arg4_m8cbd93036dda6ce2.getZ() + local19_8_m8cbd93036dda6ce2.maxZ;
               float local30_14_m8cbd93036dda6ce2 = (float)(local20_9_m8cbd93036dda6ce2 - arg5_m8cbd93036dda6ce2);
               float local31_15_m8cbd93036dda6ce2 = (float)(local22_10_m8cbd93036dda6ce2 - arg5_m8cbd93036dda6ce2);
               float local32_16_m8cbd93036dda6ce2 = (float)(local24_11_m8cbd93036dda6ce2 - arg6_m8cbd93036dda6ce2);
               float local33_17_m8cbd93036dda6ce2 = (float)(local26_12_m8cbd93036dda6ce2 - arg7_m8cbd93036dda6ce2);
               float local34_18_m8cbd93036dda6ce2 = (float)(local28_13_m8cbd93036dda6ce2 - arg7_m8cbd93036dda6ce2);
               float local35_19_m8cbd93036dda6ce2 = -local30_14_m8cbd93036dda6ce2 / 2.0F / arg8_m8cbd93036dda6ce2 + 0.5F;
               float local36_20_m8cbd93036dda6ce2 = -local31_15_m8cbd93036dda6ce2 / 2.0F / arg8_m8cbd93036dda6ce2 + 0.5F;
               float local37_21_m8cbd93036dda6ce2 = -local33_17_m8cbd93036dda6ce2 / 2.0F / arg8_m8cbd93036dda6ce2 + 0.5F;
               float local38_22_m8cbd93036dda6ce2 = -local34_18_m8cbd93036dda6ce2 / 2.0F / arg8_m8cbd93036dda6ce2 + 0.5F;
               shadowVertex(
                  arg0_m8cbd93036dda6ce2,
                  arg1_m8cbd93036dda6ce2,
                  local18_7_m8cbd93036dda6ce2,
                  local30_14_m8cbd93036dda6ce2,
                  local32_16_m8cbd93036dda6ce2,
                  local33_17_m8cbd93036dda6ce2,
                  local35_19_m8cbd93036dda6ce2,
                  local37_21_m8cbd93036dda6ce2
               );
               shadowVertex(
                  arg0_m8cbd93036dda6ce2,
                  arg1_m8cbd93036dda6ce2,
                  local18_7_m8cbd93036dda6ce2,
                  local30_14_m8cbd93036dda6ce2,
                  local32_16_m8cbd93036dda6ce2,
                  local34_18_m8cbd93036dda6ce2,
                  local35_19_m8cbd93036dda6ce2,
                  local38_22_m8cbd93036dda6ce2
               );
               shadowVertex(
                  arg0_m8cbd93036dda6ce2,
                  arg1_m8cbd93036dda6ce2,
                  local18_7_m8cbd93036dda6ce2,
                  local31_15_m8cbd93036dda6ce2,
                  local32_16_m8cbd93036dda6ce2,
                  local34_18_m8cbd93036dda6ce2,
                  local36_20_m8cbd93036dda6ce2,
                  local38_22_m8cbd93036dda6ce2
               );
               shadowVertex(
                  arg0_m8cbd93036dda6ce2,
                  arg1_m8cbd93036dda6ce2,
                  local18_7_m8cbd93036dda6ce2,
                  local31_15_m8cbd93036dda6ce2,
                  local32_16_m8cbd93036dda6ce2,
                  local33_17_m8cbd93036dda6ce2,
                  local36_20_m8cbd93036dda6ce2,
                  local37_21_m8cbd93036dda6ce2
               );
            }
         }
      }
   }

   public boolean shouldRenderHitBoxes() {
      return this.renderHitBoxes;
   }

   @Override
   public double renderPosY() {
      return this.camera.getPosition().y;
   }

   public void setRenderShadow(boolean arg0_mb11e7b10e41af65e) {
      this.shouldRenderShadow = arg0_mb11e7b10e41af65e;
   }

   public ItemInHandRenderer getItemInHandRenderer() {
      return this.itemInHandRenderer;
   }

   private static void renderServerSideHitbox(PoseStack arg0_m072d9a5524de4bf2, Entity arg1_m072d9a5524de4bf2, MultiBufferSource arg2_m072d9a5524de4bf2) {
      Entity local3_1_m072d9a5524de4bf2 = getServerSideEntity(arg1_m072d9a5524de4bf2);
      if (local3_1_m072d9a5524de4bf2 == null) {
         DebugRenderer.renderFloatingText(
            arg0_m072d9a5524de4bf2,
            arg2_m072d9a5524de4bf2,
            "Missing",
            arg1_m072d9a5524de4bf2.getX(),
            arg1_m072d9a5524de4bf2.getBoundingBox().maxY + 1.5,
            arg1_m072d9a5524de4bf2.getZ(),
            -65536
         );
      } else {
         arg0_m072d9a5524de4bf2.pushPose();
         arg0_m072d9a5524de4bf2.translate(
            local3_1_m072d9a5524de4bf2.getX() - arg1_m072d9a5524de4bf2.getX(),
            local3_1_m072d9a5524de4bf2.getY() - arg1_m072d9a5524de4bf2.getY(),
            local3_1_m072d9a5524de4bf2.getZ() - arg1_m072d9a5524de4bf2.getZ()
         );
         renderHitbox(arg0_m072d9a5524de4bf2, arg2_m072d9a5524de4bf2.getBuffer(RenderType.lines()), local3_1_m072d9a5524de4bf2, 1.0F, 0.0F, 1.0F, 0.0F);
         ShapeRenderer.renderVector(
            arg0_m072d9a5524de4bf2, arg2_m072d9a5524de4bf2.getBuffer(RenderType.lines()), new Vector3f(), local3_1_m072d9a5524de4bf2.getDeltaMovement(), -256
         );
         arg0_m072d9a5524de4bf2.popPose();
      }
   }

   public <E extends Entity> int getPackedLightCoords(E arg0_m1085d9778e0b7f02, float arg1_m1085d9778e0b7f02) {
      return this.getRenderer(arg0_m1085d9778e0b7f02).getPackedLightCoords(arg0_m1085d9778e0b7f02, arg1_m1085d9778e0b7f02);
   }

   public void setLevel(@Nullable Level arg0_m2ea509b05d0f1b27) {
      this.level = arg0_m2ea509b05d0f1b27;
      if (arg0_m2ea509b05d0f1b27 == null) {
         this.camera = null;
      }
   }

   public <E extends Entity> boolean shouldRender(
      E arg0_m1f3fd54ebecd498b, Frustum arg1_m1f3fd54ebecd498b, double arg2_m1f3fd54ebecd498b, double arg3_m1f3fd54ebecd498b, double arg4_m1f3fd54ebecd498b
   ) {
      EntityRenderer<? super E, ?> local9_1_m1f3fd54ebecd498b = this.getRenderer(arg0_m1f3fd54ebecd498b);
      return local9_1_m1f3fd54ebecd498b.shouldRender(
         arg0_m1f3fd54ebecd498b, arg1_m1f3fd54ebecd498b, arg2_m1f3fd54ebecd498b, arg3_m1f3fd54ebecd498b, arg4_m1f3fd54ebecd498b
      );
   }

   @Override
   public double renderPosX() {
      return this.camera.getPosition().x;
   }

   public void prepare(Level arg0_m027d84c8ac989a1b, Camera arg1_m027d84c8ac989a1b, Entity arg2_m027d84c8ac989a1b) {
      this.level = arg0_m027d84c8ac989a1b;
      this.camera = arg1_m027d84c8ac989a1b;
      this.cameraOrientation = arg1_m027d84c8ac989a1b.rotation();
      this.crosshairPickEntity = arg2_m027d84c8ac989a1b;
   }

   private static void renderHitbox(
      PoseStack arg0_mf8c3f87711285130,
      VertexConsumer arg1_mf8c3f87711285130,
      Entity arg2_mf8c3f87711285130,
      float arg3_mf8c3f87711285130,
      float arg4_mf8c3f87711285130,
      float arg5_mf8c3f87711285130,
      float arg6_mf8c3f87711285130
   ) {
      AABB local7_1_mf8c3f87711285130 = arg2_mf8c3f87711285130.getBoundingBox()
         .move(-arg2_mf8c3f87711285130.getX(), -arg2_mf8c3f87711285130.getY(), -arg2_mf8c3f87711285130.getZ());
      ShapeRenderer.renderLineBox(
         arg0_mf8c3f87711285130,
         arg1_mf8c3f87711285130,
         local7_1_mf8c3f87711285130,
         arg4_mf8c3f87711285130,
         arg5_mf8c3f87711285130,
         arg6_mf8c3f87711285130,
         1.0F
      );
      if (arg2_mf8c3f87711285130 instanceof EnderDragon) {
         double local8_2_mf8c3f87711285130 = -Mth.lerp(arg3_mf8c3f87711285130, arg2_mf8c3f87711285130.xOld, arg2_mf8c3f87711285130.getX());
         double local10_3_mf8c3f87711285130 = -Mth.lerp(arg3_mf8c3f87711285130, arg2_mf8c3f87711285130.yOld, arg2_mf8c3f87711285130.getY());
         double local12_4_mf8c3f87711285130 = -Mth.lerp(arg3_mf8c3f87711285130, arg2_mf8c3f87711285130.zOld, arg2_mf8c3f87711285130.getZ());

         for (EnderDragonPart local17_6_mf8c3f87711285130 : ((EnderDragon)arg2_mf8c3f87711285130).getSubEntities()) {
            arg0_mf8c3f87711285130.pushPose();
            double local18_7_mf8c3f87711285130 = local8_2_mf8c3f87711285130
               + Mth.lerp(arg3_mf8c3f87711285130, local17_6_mf8c3f87711285130.xOld, local17_6_mf8c3f87711285130.getX());
            double local20_8_mf8c3f87711285130 = local10_3_mf8c3f87711285130
               + Mth.lerp(arg3_mf8c3f87711285130, local17_6_mf8c3f87711285130.yOld, local17_6_mf8c3f87711285130.getY());
            double local22_9_mf8c3f87711285130 = local12_4_mf8c3f87711285130
               + Mth.lerp(arg3_mf8c3f87711285130, local17_6_mf8c3f87711285130.zOld, local17_6_mf8c3f87711285130.getZ());
            arg0_mf8c3f87711285130.translate(local18_7_mf8c3f87711285130, local20_8_mf8c3f87711285130, local22_9_mf8c3f87711285130);
            ShapeRenderer.renderLineBox(
               arg0_mf8c3f87711285130,
               arg1_mf8c3f87711285130,
               local17_6_mf8c3f87711285130.getBoundingBox()
                  .move(-local17_6_mf8c3f87711285130.getX(), -local17_6_mf8c3f87711285130.getY(), -local17_6_mf8c3f87711285130.getZ()),
               0.25F,
               1.0F,
               0.0F,
               1.0F
            );
            arg0_mf8c3f87711285130.popPose();
         }
      }

      if (arg2_mf8c3f87711285130 instanceof LivingEntity) {
         float local8_12_mf8c3f87711285130 = 0.01F;
         ShapeRenderer.renderLineBox(
            arg0_mf8c3f87711285130,
            arg1_mf8c3f87711285130,
            local7_1_mf8c3f87711285130.minX,
            arg2_mf8c3f87711285130.getEyeHeight() - 0.01F,
            local7_1_mf8c3f87711285130.minZ,
            local7_1_mf8c3f87711285130.maxX,
            arg2_mf8c3f87711285130.getEyeHeight() + 0.01F,
            local7_1_mf8c3f87711285130.maxZ,
            1.0F,
            0.0F,
            0.0F,
            1.0F
         );
      }

      Entity local8_14_mf8c3f87711285130 = arg2_mf8c3f87711285130.getVehicle();
      if (local8_14_mf8c3f87711285130 != null) {
         float local9_15_mf8c3f87711285130 = Math.min(local8_14_mf8c3f87711285130.getBbWidth(), arg2_mf8c3f87711285130.getBbWidth()) / 2.0F;
         float local10_16_mf8c3f87711285130 = 0.0625F;
         Vec3 local11_17_mf8c3f87711285130 = local8_14_mf8c3f87711285130.getPassengerRidingPosition(arg2_mf8c3f87711285130)
            .subtract(arg2_mf8c3f87711285130.position());
         ShapeRenderer.renderLineBox(
            arg0_mf8c3f87711285130,
            arg1_mf8c3f87711285130,
            local11_17_mf8c3f87711285130.x - local9_15_mf8c3f87711285130,
            local11_17_mf8c3f87711285130.y,
            local11_17_mf8c3f87711285130.z - local9_15_mf8c3f87711285130,
            local11_17_mf8c3f87711285130.x + local9_15_mf8c3f87711285130,
            local11_17_mf8c3f87711285130.y + 0.0625,
            local11_17_mf8c3f87711285130.z + local9_15_mf8c3f87711285130,
            1.0F,
            1.0F,
            0.0F,
            1.0F
         );
      }

      ShapeRenderer.renderVector(
         arg0_mf8c3f87711285130,
         arg1_mf8c3f87711285130,
         new Vector3f(0.0F, arg2_mf8c3f87711285130.getEyeHeight(), 0.0F),
         arg2_mf8c3f87711285130.getViewVector(arg3_mf8c3f87711285130).scale(2.0),
         -16776961
      );
   }

   @Nullable
   private static Entity getServerSideEntity(Entity arg0_m3a419aa25030607e) {
      IntegratedServer local1_1_m3a419aa25030607e = Minecraft.getInstance().getSingleplayerServer();
      if (local1_1_m3a419aa25030607e != null) {
         ServerLevel local2_2_m3a419aa25030607e = local1_1_m3a419aa25030607e.getLevel(arg0_m3a419aa25030607e.level().dimension());
         if (local2_2_m3a419aa25030607e != null) {
            return local2_2_m3a419aa25030607e.getEntity(arg0_m3a419aa25030607e.getId());
         }
      }

      return null;
   }

   private static void shadowVertex(
      PoseStack.Pose arg0_m0a3d604f72fa593a,
      VertexConsumer arg1_m0a3d604f72fa593a,
      int arg2_m0a3d604f72fa593a,
      float arg3_m0a3d604f72fa593a,
      float arg4_m0a3d604f72fa593a,
      float arg5_m0a3d604f72fa593a,
      float arg6_m0a3d604f72fa593a,
      float arg7_m0a3d604f72fa593a
   ) {
      Vector3f local8_1_m0a3d604f72fa593a = arg0_m0a3d604f72fa593a.pose()
         .transformPosition(arg3_m0a3d604f72fa593a, arg4_m0a3d604f72fa593a, arg5_m0a3d604f72fa593a, new Vector3f());
      arg1_m0a3d604f72fa593a.addVertex(
         local8_1_m0a3d604f72fa593a.x(),
         local8_1_m0a3d604f72fa593a.y(),
         local8_1_m0a3d604f72fa593a.z(),
         arg2_m0a3d604f72fa593a,
         arg6_m0a3d604f72fa593a,
         arg7_m0a3d604f72fa593a,
         OverlayTexture.NO_OVERLAY,
         15728880,
         0.0F,
         1.0F,
         0.0F
      );
   }

   private static void renderShadow(
      PoseStack arg0_mc2369f98459aad7e,
      MultiBufferSource arg1_mc2369f98459aad7e,
      EntityRenderState arg2_mc2369f98459aad7e,
      float arg3_mc2369f98459aad7e,
      float arg4_mc2369f98459aad7e,
      LevelReader arg5_mc2369f98459aad7e,
      float arg6_mc2369f98459aad7e
   ) {
      float local7_1_mc2369f98459aad7e = Math.min(arg3_mc2369f98459aad7e / 0.5F, arg6_mc2369f98459aad7e);
      int local8_2_mc2369f98459aad7e = Mth.floor(arg2_mc2369f98459aad7e.x - arg6_mc2369f98459aad7e);
      int local9_3_mc2369f98459aad7e = Mth.floor(arg2_mc2369f98459aad7e.x + arg6_mc2369f98459aad7e);
      int local10_4_mc2369f98459aad7e = Mth.floor(arg2_mc2369f98459aad7e.y - local7_1_mc2369f98459aad7e);
      int local11_5_mc2369f98459aad7e = Mth.floor(arg2_mc2369f98459aad7e.y);
      int local12_6_mc2369f98459aad7e = Mth.floor(arg2_mc2369f98459aad7e.z - arg6_mc2369f98459aad7e);
      int local13_7_mc2369f98459aad7e = Mth.floor(arg2_mc2369f98459aad7e.z + arg6_mc2369f98459aad7e);
      PoseStack.Pose local14_8_mc2369f98459aad7e = arg0_mc2369f98459aad7e.last();
      VertexConsumer local15_9_mc2369f98459aad7e = arg1_mc2369f98459aad7e.getBuffer(SHADOW_RENDER_TYPE);
      BlockPos.MutableBlockPos local16_10_mc2369f98459aad7e = new BlockPos.MutableBlockPos();

      for (int local17_11_mc2369f98459aad7e = local12_6_mc2369f98459aad7e;
         local17_11_mc2369f98459aad7e <= local13_7_mc2369f98459aad7e;
         local17_11_mc2369f98459aad7e++
      ) {
         for (int local18_12_mc2369f98459aad7e = local8_2_mc2369f98459aad7e;
            local18_12_mc2369f98459aad7e <= local9_3_mc2369f98459aad7e;
            local18_12_mc2369f98459aad7e++
         ) {
            local16_10_mc2369f98459aad7e.set(local18_12_mc2369f98459aad7e, 0, local17_11_mc2369f98459aad7e);
            ChunkAccess local19_13_mc2369f98459aad7e = arg5_mc2369f98459aad7e.getChunk(local16_10_mc2369f98459aad7e);

            for (int local20_14_mc2369f98459aad7e = local10_4_mc2369f98459aad7e;
               local20_14_mc2369f98459aad7e <= local11_5_mc2369f98459aad7e;
               local20_14_mc2369f98459aad7e++
            ) {
               local16_10_mc2369f98459aad7e.setY(local20_14_mc2369f98459aad7e);
               float local21_15_mc2369f98459aad7e = arg3_mc2369f98459aad7e - (float)(arg2_mc2369f98459aad7e.y - local16_10_mc2369f98459aad7e.getY()) * 0.5F;
               renderBlockShadow(
                  local14_8_mc2369f98459aad7e,
                  local15_9_mc2369f98459aad7e,
                  local19_13_mc2369f98459aad7e,
                  arg5_mc2369f98459aad7e,
                  local16_10_mc2369f98459aad7e,
                  arg2_mc2369f98459aad7e.x,
                  arg2_mc2369f98459aad7e.y,
                  arg2_mc2369f98459aad7e.z,
                  arg6_mc2369f98459aad7e,
                  local21_15_mc2369f98459aad7e
               );
            }
         }
      }
   }

   public EntityRenderDispatcher(
      Minecraft arg0_mad44f4587294aefd,
      TextureManager arg1_mad44f4587294aefd,
      ItemModelResolver arg2_mad44f4587294aefd,
      ItemRenderer arg3_mad44f4587294aefd,
      MapRenderer arg4_mad44f4587294aefd,
      BlockRenderDispatcher arg5_mad44f4587294aefd,
      Font arg6_mad44f4587294aefd,
      Options arg7_mad44f4587294aefd,
      Supplier<EntityModelSet> arg8_mad44f4587294aefd,
      EquipmentAssetManager arg9_mad44f4587294aefd
   ) {
      this.textureManager = arg1_mad44f4587294aefd;
      this.itemModelResolver = arg2_mad44f4587294aefd;
      this.mapRenderer = arg4_mad44f4587294aefd;
      this.itemInHandRenderer = new ItemInHandRenderer(arg0_mad44f4587294aefd, this, arg3_mad44f4587294aefd, arg2_mad44f4587294aefd);
      this.blockRenderDispatcher = arg5_mad44f4587294aefd;
      this.font = arg6_mad44f4587294aefd;
      this.options = arg7_mad44f4587294aefd;
      this.entityModels = arg8_mad44f4587294aefd;
      this.equipmentAssets = arg9_mad44f4587294aefd;
   }

   private static void fireVertex(
      PoseStack.Pose arg0_m35d82f72d6a2035f,
      VertexConsumer arg1_m35d82f72d6a2035f,
      float arg2_m35d82f72d6a2035f,
      float arg3_m35d82f72d6a2035f,
      float arg4_m35d82f72d6a2035f,
      float arg5_m35d82f72d6a2035f,
      float arg6_m35d82f72d6a2035f
   ) {
      arg1_m35d82f72d6a2035f.addVertex(arg0_m35d82f72d6a2035f, arg2_m35d82f72d6a2035f, arg3_m35d82f72d6a2035f, arg4_m35d82f72d6a2035f)
         .setColor(-1)
         .setUv(arg5_m35d82f72d6a2035f, arg6_m35d82f72d6a2035f)
         .setUv1(0, 10)
         .setLight(240)
         .setNormal(arg0_m35d82f72d6a2035f, 0.0F, 1.0F, 0.0F);
   }

   @Override
   public void onResourceManagerReload(ResourceManager arg0_me59c9533f82f330e) {
      EntityRendererProvider.Context local2_1_me59c9533f82f330e = new EntityRendererProvider.Context(
         this,
         this.itemModelResolver,
         this.mapRenderer,
         this.blockRenderDispatcher,
         arg0_me59c9533f82f330e,
         this.entityModels.get(),
         this.equipmentAssets,
         this.font
      );
      this.renderers = EntityRenderers.createEntityRenderers(local2_1_me59c9533f82f330e);
      this.playerRenderers = EntityRenderers.createPlayerRenderers(local2_1_me59c9533f82f330e);
   }

   public <T extends Entity> EntityRenderer<? super T, ?> getRenderer(T arg0_m6eac7e3e0f30956b) {
      if (arg0_m6eac7e3e0f30956b instanceof AbstractClientPlayer local2_1_m6eac7e3e0f30956b) {
         PlayerSkin.Model local3_2_m6eac7e3e0f30956b = local2_1_m6eac7e3e0f30956b.getSkin().model();
         EntityRenderer<? extends Player, ?> local4_3_m6eac7e3e0f30956b = this.playerRenderers.get(local3_2_m6eac7e3e0f30956b);
         return (EntityRenderer<? super T, ?>)(local4_3_m6eac7e3e0f30956b != null
            ? local4_3_m6eac7e3e0f30956b
            : this.playerRenderers.get(PlayerSkin.Model.WIDE));
      } else {
         return (EntityRenderer<? super T, ?>)this.renderers.get(arg0_m6eac7e3e0f30956b.getType());
      }
   }

   public void overrideCameraOrientation(Quaternionf arg0_m5a54ec2dad050bde) {
      this.cameraOrientation = arg0_m5a54ec2dad050bde;
   }
}
