package net.minecraft.client.renderer.debug;

import com.google.common.collect.Lists;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.List;
import java.util.Optional;
import net.minecraft.Util;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShapeRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.GameEventListener;
import net.minecraft.world.level.gameevent.PositionSource;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class GameEventListenerRenderer implements DebugRenderer.SimpleDebugRenderer {
   private final Minecraft minecraft;
   private static final int LISTENER_RENDER_DIST = 32;
   private static final float BOX_HEIGHT = 1.0F;
   private final List<GameEventListenerRenderer.TrackedGameEvent> trackedGameEvents = Lists.newArrayList();
   private final List<GameEventListenerRenderer.TrackedListener> trackedListeners = Lists.newArrayList();

   public void trackListener(PositionSource arg0_mcf42b39bba24a882, int arg1_mcf42b39bba24a882) {
      this.trackedListeners.add(new GameEventListenerRenderer.TrackedListener(arg0_mcf42b39bba24a882, arg1_mcf42b39bba24a882));
   }

   private static void renderFilledBox(
      PoseStack arg0_m57fa127ff357ec47,
      MultiBufferSource arg1_m57fa127ff357ec47,
      AABB arg2_m57fa127ff357ec47,
      float arg3_m57fa127ff357ec47,
      float arg4_m57fa127ff357ec47,
      float arg5_m57fa127ff357ec47,
      float arg6_m57fa127ff357ec47
   ) {
      Camera local7_1_m57fa127ff357ec47 = Minecraft.getInstance().gameRenderer.getMainCamera();
      if (local7_1_m57fa127ff357ec47.isInitialized()) {
         Vec3 local8_2_m57fa127ff357ec47 = local7_1_m57fa127ff357ec47.getPosition().reverse();
         DebugRenderer.renderFilledBox(
            arg0_m57fa127ff357ec47,
            arg1_m57fa127ff357ec47,
            arg2_m57fa127ff357ec47.move(local8_2_m57fa127ff357ec47),
            arg3_m57fa127ff357ec47,
            arg4_m57fa127ff357ec47,
            arg5_m57fa127ff357ec47,
            arg6_m57fa127ff357ec47
         );
      }
   }

   @Override
   public void render(
      PoseStack arg0_mfc577e49ddd446ee,
      MultiBufferSource arg1_mfc577e49ddd446ee,
      double arg2_mfc577e49ddd446ee,
      double arg3_mfc577e49ddd446ee,
      double arg4_mfc577e49ddd446ee
   ) {
      Level local9_1_mfc577e49ddd446ee = this.minecraft.level;
      if (local9_1_mfc577e49ddd446ee == null) {
         this.trackedGameEvents.clear();
         this.trackedListeners.clear();
      } else {
         Vec3 local10_3_mfc577e49ddd446ee = new Vec3(arg2_mfc577e49ddd446ee, 0.0, arg4_mfc577e49ddd446ee);
         this.trackedGameEvents.removeIf(GameEventListenerRenderer.TrackedGameEvent::isExpired);
         this.trackedListeners.removeIf(arg2_mab4bb246eafdbe0d -> arg2_mab4bb246eafdbe0d.isExpired(local9_1_mfc577e49ddd446ee, local10_3_mfc577e49ddd446ee));
         VertexConsumer local11_4_mfc577e49ddd446ee = arg1_mfc577e49ddd446ee.getBuffer(RenderType.lines());

         for (GameEventListenerRenderer.TrackedListener local13_6_mfc577e49ddd446ee : this.trackedListeners) {
            local13_6_mfc577e49ddd446ee.getPosition(local9_1_mfc577e49ddd446ee)
               .ifPresent(
                  arg6_m34903f02b422657f -> {
                     double local10_1_m34903f02b422657f = arg6_m34903f02b422657f.x() - local13_6_mfc577e49ddd446ee.getListenerRadius();
                     double local12_2_m34903f02b422657f = arg6_m34903f02b422657f.y() - local13_6_mfc577e49ddd446ee.getListenerRadius();
                     double local14_3_m34903f02b422657f = arg6_m34903f02b422657f.z() - local13_6_mfc577e49ddd446ee.getListenerRadius();
                     double local16_4_m34903f02b422657f = arg6_m34903f02b422657f.x() + local13_6_mfc577e49ddd446ee.getListenerRadius();
                     double local18_5_m34903f02b422657f = arg6_m34903f02b422657f.y() + local13_6_mfc577e49ddd446ee.getListenerRadius();
                     double local20_6_m34903f02b422657f = arg6_m34903f02b422657f.z() + local13_6_mfc577e49ddd446ee.getListenerRadius();
                     DebugRenderer.renderVoxelShape(
                        arg0_mfc577e49ddd446ee,
                        local11_4_mfc577e49ddd446ee,
                        Shapes.create(
                           new AABB(
                              local10_1_m34903f02b422657f,
                              local12_2_m34903f02b422657f,
                              local14_3_m34903f02b422657f,
                              local16_4_m34903f02b422657f,
                              local18_5_m34903f02b422657f,
                              local20_6_m34903f02b422657f
                           )
                        ),
                        -arg2_mfc577e49ddd446ee,
                        -arg3_mfc577e49ddd446ee,
                        -arg4_mfc577e49ddd446ee,
                        1.0F,
                        1.0F,
                        0.0F,
                        0.35F,
                        true
                     );
                  }
               );
         }

         VertexConsumer local12_9_mfc577e49ddd446ee = arg1_mfc577e49ddd446ee.getBuffer(RenderType.debugFilledBox());

         for (GameEventListenerRenderer.TrackedListener local14_11_mfc577e49ddd446ee : this.trackedListeners) {
            local14_11_mfc577e49ddd446ee.getPosition(local9_1_mfc577e49ddd446ee)
               .ifPresent(
                  arg5_mccebc4e6a2de26c9 -> ShapeRenderer.addChainedFilledBoxVertices(
                     arg0_mfc577e49ddd446ee,
                     local12_9_mfc577e49ddd446ee,
                     arg5_mccebc4e6a2de26c9.x() - 0.25 - arg2_mfc577e49ddd446ee,
                     arg5_mccebc4e6a2de26c9.y() - arg3_mfc577e49ddd446ee,
                     arg5_mccebc4e6a2de26c9.z() - 0.25 - arg4_mfc577e49ddd446ee,
                     arg5_mccebc4e6a2de26c9.x() + 0.25 - arg2_mfc577e49ddd446ee,
                     arg5_mccebc4e6a2de26c9.y() - arg3_mfc577e49ddd446ee + 1.0,
                     arg5_mccebc4e6a2de26c9.z() + 0.25 - arg4_mfc577e49ddd446ee,
                     1.0F,
                     1.0F,
                     0.0F,
                     0.35F
                  )
               );
         }

         for (GameEventListenerRenderer.TrackedListener local14_15_mfc577e49ddd446ee : this.trackedListeners) {
            local14_15_mfc577e49ddd446ee.getPosition(local9_1_mfc577e49ddd446ee)
               .ifPresent(
                  arg2_m0279d184d605e6ce -> {
                     DebugRenderer.renderFloatingText(
                        arg0_mfc577e49ddd446ee,
                        arg1_mfc577e49ddd446ee,
                        "Listener Origin",
                        arg2_m0279d184d605e6ce.x(),
                        arg2_m0279d184d605e6ce.y() + 1.8F,
                        arg2_m0279d184d605e6ce.z(),
                        -1,
                        0.025F
                     );
                     DebugRenderer.renderFloatingText(
                        arg0_mfc577e49ddd446ee,
                        arg1_mfc577e49ddd446ee,
                        BlockPos.containing(arg2_m0279d184d605e6ce).toString(),
                        arg2_m0279d184d605e6ce.x(),
                        arg2_m0279d184d605e6ce.y() + 1.5,
                        arg2_m0279d184d605e6ce.z(),
                        -6959665,
                        0.025F
                     );
                  }
               );
         }

         for (GameEventListenerRenderer.TrackedGameEvent local14_19_mfc577e49ddd446ee : this.trackedGameEvents) {
            Vec3 local15_20_mfc577e49ddd446ee = local14_19_mfc577e49ddd446ee.position;
            double local16_21_mfc577e49ddd446ee = 0.2F;
            double local18_22_mfc577e49ddd446ee = local15_20_mfc577e49ddd446ee.x - 0.2F;
            double local20_23_mfc577e49ddd446ee = local15_20_mfc577e49ddd446ee.y - 0.2F;
            double local22_24_mfc577e49ddd446ee = local15_20_mfc577e49ddd446ee.z - 0.2F;
            double local24_25_mfc577e49ddd446ee = local15_20_mfc577e49ddd446ee.x + 0.2F;
            double local26_26_mfc577e49ddd446ee = local15_20_mfc577e49ddd446ee.y + 0.2F + 0.5;
            double local28_27_mfc577e49ddd446ee = local15_20_mfc577e49ddd446ee.z + 0.2F;
            renderFilledBox(
               arg0_mfc577e49ddd446ee,
               arg1_mfc577e49ddd446ee,
               new AABB(
                  local18_22_mfc577e49ddd446ee,
                  local20_23_mfc577e49ddd446ee,
                  local22_24_mfc577e49ddd446ee,
                  local24_25_mfc577e49ddd446ee,
                  local26_26_mfc577e49ddd446ee,
                  local28_27_mfc577e49ddd446ee
               ),
               1.0F,
               1.0F,
               1.0F,
               0.2F
            );
            DebugRenderer.renderFloatingText(
               arg0_mfc577e49ddd446ee,
               arg1_mfc577e49ddd446ee,
               local14_19_mfc577e49ddd446ee.gameEvent.location().toString(),
               local15_20_mfc577e49ddd446ee.x,
               local15_20_mfc577e49ddd446ee.y + 0.85F,
               local15_20_mfc577e49ddd446ee.z,
               -7564911,
               0.0075F
            );
         }
      }
   }

   public void trackGameEvent(ResourceKey<GameEvent> arg0_mfe1fe1bb0ec7f4ec, Vec3 arg1_mfe1fe1bb0ec7f4ec) {
      this.trackedGameEvents.add(new GameEventListenerRenderer.TrackedGameEvent(Util.getMillis(), arg0_mfe1fe1bb0ec7f4ec, arg1_mfe1fe1bb0ec7f4ec));
   }

   public GameEventListenerRenderer(Minecraft arg0_m6e52a51744df8da2) {
      this.minecraft = arg0_m6e52a51744df8da2;
   }

   @OnlyIn(Dist.CLIENT)
   record TrackedGameEvent(long timeStamp, ResourceKey<GameEvent> gameEvent, Vec3 position) {
      public boolean isExpired() {
         return Util.getMillis() - this.timeStamp > 3000L;
      }
   }

   @OnlyIn(Dist.CLIENT)
   static class TrackedListener implements GameEventListener {
      public final PositionSource listenerSource;
      public final int listenerRange;

      public TrackedListener(PositionSource arg0_me23b80a1d96385af, int arg1_me23b80a1d96385af) {
         this.listenerSource = arg0_me23b80a1d96385af;
         this.listenerRange = arg1_me23b80a1d96385af;
      }

      @Override
      public boolean handleGameEvent(
         ServerLevel arg0_m09bf9dce204532e3, Holder<GameEvent> arg1_m09bf9dce204532e3, GameEvent.Context arg2_m09bf9dce204532e3, Vec3 arg3_m09bf9dce204532e3
      ) {
         return false;
      }

      @Override
      public PositionSource getListenerSource() {
         return this.listenerSource;
      }

      public Optional<Vec3> getPosition(Level arg0_mc445995b6c68e2ee) {
         return this.listenerSource.getPosition(arg0_mc445995b6c68e2ee);
      }

      @Override
      public int getListenerRadius() {
         return this.listenerRange;
      }

      public boolean isExpired(Level arg0_m72d72cfb8ded4273, Vec3 arg1_m72d72cfb8ded4273) {
         return this.listenerSource
            .getPosition(arg0_m72d72cfb8ded4273)
            .filter(arg1_m84e0a245614ff82c -> arg1_m84e0a245614ff82c.distanceToSqr(arg1_m72d72cfb8ded4273) <= 1024.0)
            .isPresent();
      }
   }
}
