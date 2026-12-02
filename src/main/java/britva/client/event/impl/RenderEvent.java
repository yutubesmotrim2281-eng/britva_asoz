package britva.client.event.impl;

import britva.client.event.CancellableEvent;
import com.mojang.blaze3d.platform.Window;
import lombok.Generated;
import net.minecraft.client.gui.GuiGraphics;

public class RenderEvent extends CancellableEvent {
   public abstract static class HudRenderEvent extends CancellableEvent {
      private final float partialTick;
      private final GuiGraphics graphics;
      private final Window window;

      protected HudRenderEvent(float partialTick, GuiGraphics graphics, Window window) {
         this.partialTick = partialTick;
         this.graphics = graphics;
         this.window = window;
      }

      @Generated
      public GuiGraphics getGraphics() {
         return this.graphics;
      }

      @Generated
      public Window getWindow() {
         return this.window;
      }

      @Generated
      public float getPartialTick() {
         return this.partialTick;
      }

      public static class GuiOverlayRenderEvent extends RenderEvent.HudRenderEvent {
         private final GuiGraphics graphics;
         private final boolean screenOpen;

         public GuiOverlayRenderEvent(
            float partialTick, GuiGraphics graphics, boolean screenOpen, Window window
         ) {
            super(partialTick, graphics, window);
            this.graphics = graphics;
            this.screenOpen = screenOpen;
         }

         @Override
         public GuiGraphics getGraphics() {
            return this.graphics;
         }

         public boolean isScreenOpen() {
            return this.screenOpen;
         }
      }

      public static class HudElementsRenderEvent extends RenderEvent.HudRenderEvent {
         private final GuiGraphics graphics;
         private final boolean chatOpen;

         @Generated
         public boolean isChatOpen() {
            return this.chatOpen;
         }

         public HudElementsRenderEvent(
            float partialTick, GuiGraphics graphics, boolean chatOpen, Window window
         ) {
            super(partialTick, graphics, window);
            this.graphics = graphics;
            this.chatOpen = chatOpen;
         }

         public HudElementsRenderEvent(float partialTick, GuiGraphics graphics, Window window) {
            this(partialTick, graphics, false, window);
         }

         @Generated
         @Override
         public GuiGraphics getGraphics() {
            return this.graphics;
         }
      }

      public static class PostBossOverlayRenderEvent extends RenderEvent.HudRenderEvent {
         private final GuiGraphics graphics;

         public PostBossOverlayRenderEvent(float partialTick, GuiGraphics graphics, Window window) {
            super(partialTick, graphics, window);
            this.graphics = graphics;
         }

         @Generated
         @Override
         public GuiGraphics getGraphics() {
            return this.graphics;
         }
      }

      public static class PostCameraOverlayRenderEvent extends RenderEvent.HudRenderEvent {
         private final GuiGraphics graphics;
         private final boolean screenOpen;

         @Generated
         public boolean isScreenOpen() {
            return this.screenOpen;
         }

         public PostCameraOverlayRenderEvent(
            float partialTick, GuiGraphics graphics, boolean screenOpen, Window window
         ) {
            super(partialTick, graphics, window);
            this.graphics = graphics;
            this.screenOpen = screenOpen;
         }

         public PostCameraOverlayRenderEvent(float partialTick, GuiGraphics graphics, Window window) {
            this(partialTick, graphics, false, window);
         }

         @Generated
         @Override
         public GuiGraphics getGraphics() {
            return this.graphics;
         }
      }

      public static class PostSleepOverlayRenderEvent extends RenderEvent.HudRenderEvent {
         private final GuiGraphics graphics;

         @Generated
         @Override
         public GuiGraphics getGraphics() {
            return this.graphics;
         }

         public PostSleepOverlayRenderEvent(float partialTick, GuiGraphics graphics, Window window) {
            super(partialTick, graphics, window);
            this.graphics = graphics;
         }
      }

      public static class PreCameraOverlayRenderEvent extends RenderEvent.HudRenderEvent {
         public PreCameraOverlayRenderEvent(float partialTick, GuiGraphics graphics, Window window) {
            super(partialTick, graphics, window);
         }
      }

      public static class TopGuiRenderEvent extends RenderEvent.HudRenderEvent {
         private final GuiGraphics graphics;
         private final boolean chatOpen;

         public TopGuiRenderEvent(float partialTick, GuiGraphics graphics, Window window) {
            this(partialTick, graphics, false, window);
         }

         @Generated
         public boolean isChatOpen() {
            return this.chatOpen;
         }

         @Generated
         @Override
         public GuiGraphics getGraphics() {
            return this.graphics;
         }

         public TopGuiRenderEvent(
            float partialTick, GuiGraphics graphics, boolean chatOpen, Window window
         ) {
            super(partialTick, graphics, window);
            this.graphics = graphics;
            this.chatOpen = chatOpen;
         }
      }
   }

   public abstract static class WorldRenderStageEvent extends CancellableEvent {
      private final float partialTick;

      @Generated
      public float getPartialTick() {
         return this.partialTick;
      }

      protected WorldRenderStageEvent(float partialTick) {
         this.partialTick = partialTick;
      }

      public static class PostEntitiesRenderEvent extends RenderEvent.WorldRenderStageEvent {
         public PostEntitiesRenderEvent(float partialTick) {
            super(partialTick);
         }
      }

      public static class PostHand extends RenderEvent.WorldRenderStageEvent {
         public PostHand(float partialTick) {
            super(partialTick);
         }
      }

      public static class PostWorldRenderEvent extends RenderEvent.WorldRenderStageEvent {
         public PostWorldRenderEvent(float partialTick) {
            super(partialTick);
         }
      }

      public static class PreEntitiesRenderEvent extends RenderEvent.WorldRenderStageEvent {
         public PreEntitiesRenderEvent(float partialTick) {
            super(partialTick);
         }
      }

      public static class PreHand extends RenderEvent.WorldRenderStageEvent {
         public PreHand(float partialTick) {
            super(partialTick);
         }
      }
   }
}
