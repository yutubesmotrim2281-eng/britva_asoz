package net.minecraft.client.gui.components.toasts;

import com.google.common.collect.ImmutableList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.level.ChunkPos;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class SystemToast implements Toast {
   private static final ResourceLocation BACKGROUND_SPRITE = ResourceLocation.withDefaultNamespace("toast/system");
   private static final int MAX_LINE_SIZE = 200;
   private static final int LINE_SPACING = 12;
   private static final int MARGIN = 10;
   private final SystemToast.SystemToastId id;
   private Component title;
   private List<FormattedCharSequence> messageLines;
   private long lastChanged;
   private boolean changed;
   private final int width;
   private boolean forceHide;
   private Toast.Visibility wantedVisibility = Toast.Visibility.HIDE;

   public static void onWorldAccessFailure(Minecraft arg0_mc79b67154ad91742, String arg1_mc79b67154ad91742) {
      add(
         arg0_mc79b67154ad91742.getToastManager(),
         SystemToast.SystemToastId.WORLD_ACCESS_FAILURE,
         Component.translatable("selectWorld.access_failure"),
         Component.literal(arg1_mc79b67154ad91742)
      );
   }

   @Override
   public int width() {
      return this.width;
   }

   public static void onWorldDeleteFailure(Minecraft arg0_ma543afd6e10f58ad, String arg1_ma543afd6e10f58ad) {
      add(
         arg0_ma543afd6e10f58ad.getToastManager(),
         SystemToast.SystemToastId.WORLD_ACCESS_FAILURE,
         Component.translatable("selectWorld.delete_failure"),
         Component.literal(arg1_ma543afd6e10f58ad)
      );
   }

   public static void add(
      ToastManager arg0_m0398827fc8540169,
      SystemToast.SystemToastId arg1_m0398827fc8540169,
      Component arg2_m0398827fc8540169,
      @Nullable Component arg3_m0398827fc8540169
   ) {
      arg0_m0398827fc8540169.addToast(new SystemToast(arg1_m0398827fc8540169, arg2_m0398827fc8540169, arg3_m0398827fc8540169));
   }

   public static SystemToast multiline(
      Minecraft arg0_m51be94a6d7aa1f33, SystemToast.SystemToastId arg1_m51be94a6d7aa1f33, Component arg2_m51be94a6d7aa1f33, Component arg3_m51be94a6d7aa1f33
   ) {
      Font local4_1_m51be94a6d7aa1f33 = arg0_m51be94a6d7aa1f33.font;
      List<FormattedCharSequence> local5_2_m51be94a6d7aa1f33 = local4_1_m51be94a6d7aa1f33.split(arg3_m51be94a6d7aa1f33, 200);
      int local6_3_m51be94a6d7aa1f33 = Math.max(200, local5_2_m51be94a6d7aa1f33.stream().mapToInt(local4_1_m51be94a6d7aa1f33::width).max().orElse(200));
      return new SystemToast(arg1_m51be94a6d7aa1f33, arg2_m51be94a6d7aa1f33, local5_2_m51be94a6d7aa1f33, local6_3_m51be94a6d7aa1f33 + 30);
   }

   public SystemToast.SystemToastId getToken() {
      return this.id;
   }

   private SystemToast(
      SystemToast.SystemToastId arg0_mc5b37f03019b8a58,
      Component arg1_mc5b37f03019b8a58,
      List<FormattedCharSequence> arg2_mc5b37f03019b8a58,
      int arg3_mc5b37f03019b8a58
   ) {
      this.id = arg0_mc5b37f03019b8a58;
      this.title = arg1_mc5b37f03019b8a58;
      this.messageLines = arg2_mc5b37f03019b8a58;
      this.width = arg3_mc5b37f03019b8a58;
   }

   public static void onPackCopyFailure(Minecraft arg0_m560b5f8860d396ef, String arg1_m560b5f8860d396ef) {
      add(
         arg0_m560b5f8860d396ef.getToastManager(),
         SystemToast.SystemToastId.PACK_COPY_FAILURE,
         Component.translatable("pack.copyFailure"),
         Component.literal(arg1_m560b5f8860d396ef)
      );
   }

   public static void onFileDropFailure(Minecraft arg0_mf4410ecc5c4d27d0, int arg1_mf4410ecc5c4d27d0) {
      add(
         arg0_mf4410ecc5c4d27d0.getToastManager(),
         SystemToast.SystemToastId.FILE_DROP_FAILURE,
         Component.translatable("gui.fileDropFailure.title"),
         Component.translatable("gui.fileDropFailure.detail", arg1_mf4410ecc5c4d27d0)
      );
   }

   public void forceHide() {
      this.forceHide = true;
   }

   public static void onChunkLoadFailure(Minecraft arg0_m532db1c2a36112d3, ChunkPos arg1_m532db1c2a36112d3) {
      addOrUpdate(
         arg0_m532db1c2a36112d3.getToastManager(),
         SystemToast.SystemToastId.CHUNK_LOAD_FAILURE,
         Component.translatable("chunk.toast.loadFailure", Component.translationArg(arg1_m532db1c2a36112d3)).withStyle(ChatFormatting.RED),
         Component.translatable("chunk.toast.checkLog")
      );
   }

   @Override
   public Toast.Visibility getWantedVisibility() {
      return this.wantedVisibility;
   }

   public static void forceHide(ToastManager arg0_ma9aaac51460b7071, SystemToast.SystemToastId arg1_ma9aaac51460b7071) {
      SystemToast local2_1_ma9aaac51460b7071 = arg0_ma9aaac51460b7071.getToast(SystemToast.class, arg1_ma9aaac51460b7071);
      if (local2_1_ma9aaac51460b7071 != null) {
         local2_1_ma9aaac51460b7071.forceHide();
      }
   }

   @Override
   public void update(ToastManager arg0_m08618d435164bf29, long arg1_m08618d435164bf29) {
      if (this.changed) {
         this.lastChanged = arg1_m08618d435164bf29;
         this.changed = false;
      }

      double local4_2_m08618d435164bf29 = this.id.displayTime * arg0_m08618d435164bf29.getNotificationDisplayTimeMultiplier();
      long local6_3_m08618d435164bf29 = arg1_m08618d435164bf29 - this.lastChanged;
      this.wantedVisibility = !this.forceHide && local6_3_m08618d435164bf29 < local4_2_m08618d435164bf29 ? Toast.Visibility.SHOW : Toast.Visibility.HIDE;
   }

   public SystemToast(SystemToast.SystemToastId arg0_mb8fd7e8e9013556b, Component arg1_mb8fd7e8e9013556b, @Nullable Component arg2_mb8fd7e8e9013556b) {
      this(
         arg0_mb8fd7e8e9013556b,
         arg1_mb8fd7e8e9013556b,
         nullToEmpty(arg2_mb8fd7e8e9013556b),
         Math.max(
            160,
            30
               + Math.max(
                  Minecraft.getInstance().font.width(arg1_mb8fd7e8e9013556b),
                  arg2_mb8fd7e8e9013556b == null ? 0 : Minecraft.getInstance().font.width(arg2_mb8fd7e8e9013556b)
               )
         )
      );
   }

   public static void onLowDiskSpace(Minecraft arg0_ma13dc43780b361fc) {
      addOrUpdate(
         arg0_ma13dc43780b361fc.getToastManager(),
         SystemToast.SystemToastId.LOW_DISK_SPACE,
         Component.translatable("chunk.toast.lowDiskSpace"),
         Component.translatable("chunk.toast.lowDiskSpace.description")
      );
   }

   @Override
   public int height() {
      return 20 + Math.max(this.messageLines.size(), 1) * 12;
   }

   public void reset(Component arg0_m4bf144b4a7f9d1b8, @Nullable Component arg1_m4bf144b4a7f9d1b8) {
      this.title = arg0_m4bf144b4a7f9d1b8;
      this.messageLines = nullToEmpty(arg1_m4bf144b4a7f9d1b8);
      this.changed = true;
   }

   public static void addOrUpdate(
      ToastManager arg0_m2d43fe30335fb50e,
      SystemToast.SystemToastId arg1_m2d43fe30335fb50e,
      Component arg2_m2d43fe30335fb50e,
      @Nullable Component arg3_m2d43fe30335fb50e
   ) {
      SystemToast local4_1_m2d43fe30335fb50e = arg0_m2d43fe30335fb50e.getToast(SystemToast.class, arg1_m2d43fe30335fb50e);
      if (local4_1_m2d43fe30335fb50e == null) {
         add(arg0_m2d43fe30335fb50e, arg1_m2d43fe30335fb50e, arg2_m2d43fe30335fb50e, arg3_m2d43fe30335fb50e);
      } else {
         local4_1_m2d43fe30335fb50e.reset(arg2_m2d43fe30335fb50e, arg3_m2d43fe30335fb50e);
      }
   }

   private static ImmutableList<FormattedCharSequence> nullToEmpty(@Nullable Component arg0_m9578decededff146) {
      return arg0_m9578decededff146 == null ? ImmutableList.of() : ImmutableList.of(arg0_m9578decededff146.getVisualOrderText());
   }

   public static void onChunkSaveFailure(Minecraft arg0_m3db5d93bfabf0dff, ChunkPos arg1_m3db5d93bfabf0dff) {
      addOrUpdate(
         arg0_m3db5d93bfabf0dff.getToastManager(),
         SystemToast.SystemToastId.CHUNK_SAVE_FAILURE,
         Component.translatable("chunk.toast.saveFailure", Component.translationArg(arg1_m3db5d93bfabf0dff)).withStyle(ChatFormatting.RED),
         Component.translatable("chunk.toast.checkLog")
      );
   }

   @Override
   public void render(GuiGraphics arg0_mff8f63d19e39e202, Font arg1_mff8f63d19e39e202, long arg2_mff8f63d19e39e202) {
      arg0_mff8f63d19e39e202.blitSprite(RenderType::guiTextured, BACKGROUND_SPRITE, 0, 0, this.width(), this.height());
      if (this.messageLines.isEmpty()) {
         arg0_mff8f63d19e39e202.drawString(arg1_mff8f63d19e39e202, this.title, 18, 12, -256, false);
      } else {
         arg0_mff8f63d19e39e202.drawString(arg1_mff8f63d19e39e202, this.title, 18, 7, -256, false);

         for (int local5_2_mff8f63d19e39e202 = 0; local5_2_mff8f63d19e39e202 < this.messageLines.size(); local5_2_mff8f63d19e39e202++) {
            arg0_mff8f63d19e39e202.drawString(
               arg1_mff8f63d19e39e202, this.messageLines.get(local5_2_mff8f63d19e39e202), 18, 18 + local5_2_mff8f63d19e39e202 * 12, -1, false
            );
         }
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static class SystemToastId {
      public static final SystemToast.SystemToastId NARRATOR_TOGGLE = new SystemToast.SystemToastId();
      public static final SystemToast.SystemToastId WORLD_BACKUP = new SystemToast.SystemToastId();
      public static final SystemToast.SystemToastId PACK_LOAD_FAILURE = new SystemToast.SystemToastId();
      public static final SystemToast.SystemToastId WORLD_ACCESS_FAILURE = new SystemToast.SystemToastId();
      public static final SystemToast.SystemToastId PACK_COPY_FAILURE = new SystemToast.SystemToastId();
      public static final SystemToast.SystemToastId FILE_DROP_FAILURE = new SystemToast.SystemToastId();
      public static final SystemToast.SystemToastId PERIODIC_NOTIFICATION = new SystemToast.SystemToastId();
      public static final SystemToast.SystemToastId LOW_DISK_SPACE = new SystemToast.SystemToastId(10000L);
      public static final SystemToast.SystemToastId CHUNK_LOAD_FAILURE = new SystemToast.SystemToastId();
      public static final SystemToast.SystemToastId CHUNK_SAVE_FAILURE = new SystemToast.SystemToastId();
      public static final SystemToast.SystemToastId UNSECURE_SERVER_WARNING = new SystemToast.SystemToastId(10000L);
      final long displayTime;

      public SystemToastId() {
         this(5000L);
      }

      public SystemToastId(long arg0_m36451560b453bfd0) {
         this.displayTime = arg0_m36451560b453bfd0;
      }
   }
}
