package com.mojang.realmsclient.gui.screens;

import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.RealmsMainScreen;
import com.mojang.realmsclient.client.RealmsClient;
import com.mojang.realmsclient.client.worldupload.RealmsCreateWorldFlow;
import com.mojang.realmsclient.dto.RealmsServer;
import com.mojang.realmsclient.dto.WorldTemplate;
import com.mojang.realmsclient.dto.WorldTemplatePaginatedList;
import com.mojang.realmsclient.exception.RealmsServiceException;
import com.mojang.realmsclient.util.task.LongRunningTask;
import com.mojang.realmsclient.util.task.RealmCreationTask;
import com.mojang.realmsclient.util.task.SwitchSlotTask;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LayoutSettings;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.layouts.SpacerElement;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.realms.RealmsScreen;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ARGB;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;
import com.mojang.realmsclient.util.task.ResettingTemplateWorldTask;

@OnlyIn(Dist.CLIENT)
public class RealmsResetWorldScreen extends RealmsScreen {
   static final Logger LOGGER = LogUtils.getLogger();
   private static final Component CREATE_REALM_TITLE = Component.translatable("mco.selectServer.create");
   private static final Component CREATE_REALM_SUBTITLE = Component.translatable("mco.selectServer.create.subtitle");
   private static final Component CREATE_WORLD_TITLE = Component.translatable("mco.configure.world.switch.slot");
   private static final Component CREATE_WORLD_SUBTITLE = Component.translatable("mco.configure.world.switch.slot.subtitle");
   private static final Component GENERATE_NEW_WORLD = Component.translatable("mco.reset.world.generate");
   private static final Component RESET_WORLD_TITLE = Component.translatable("mco.reset.world.title");
   private static final Component RESET_WORLD_SUBTITLE = Component.translatable("mco.reset.world.warning");
   public static final Component CREATE_WORLD_RESET_TASK_TITLE = Component.translatable("mco.create.world.reset.title");
   private static final Component RESET_WORLD_RESET_TASK_TITLE = Component.translatable("mco.reset.world.resetting.screen.title");
   private static final Component WORLD_TEMPLATES_TITLE = Component.translatable("mco.reset.world.template");
   private static final Component ADVENTURES_TITLE = Component.translatable("mco.reset.world.adventure");
   private static final Component EXPERIENCES_TITLE = Component.translatable("mco.reset.world.experience");
   private static final Component INSPIRATION_TITLE = Component.translatable("mco.reset.world.inspiration");
   private final Screen lastScreen;
   private final RealmsServer serverData;
   private final Component subtitle;
   private final int subtitleColor;
   private final Component resetTaskTitle;
   private static final ResourceLocation UPLOAD_LOCATION = ResourceLocation.withDefaultNamespace("textures/gui/realms/upload.png");
   private static final ResourceLocation ADVENTURE_MAP_LOCATION = ResourceLocation.withDefaultNamespace("textures/gui/realms/adventure.png");
   private static final ResourceLocation SURVIVAL_SPAWN_LOCATION = ResourceLocation.withDefaultNamespace("textures/gui/realms/survival_spawn.png");
   private static final ResourceLocation NEW_WORLD_LOCATION = ResourceLocation.withDefaultNamespace("textures/gui/realms/new_world.png");
   private static final ResourceLocation EXPERIENCE_LOCATION = ResourceLocation.withDefaultNamespace("textures/gui/realms/experience.png");
   private static final ResourceLocation INSPIRATION_LOCATION = ResourceLocation.withDefaultNamespace("textures/gui/realms/inspiration.png");
   WorldTemplatePaginatedList templates;
   WorldTemplatePaginatedList worldTemplatePaginatedList;
   WorldTemplatePaginatedList experiences;
   WorldTemplatePaginatedList inspirations;
   public final int slot;
   @Nullable
   private final RealmCreationTask realmCreationTask;
   private final Runnable resetWorldRunnable;
   private final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this);

   private void runResetTasks(LongRunningTask arg0_m59c7da38c037dc5f) {
      List<LongRunningTask> local2_1_m59c7da38c037dc5f = new ArrayList<>();
      if (this.realmCreationTask != null) {
         local2_1_m59c7da38c037dc5f.add(this.realmCreationTask);
      }

      if (this.slot != this.serverData.activeSlot) {
         local2_1_m59c7da38c037dc5f.add(new SwitchSlotTask(this.serverData.id, this.slot, () -> {}));
      }

      local2_1_m59c7da38c037dc5f.add(arg0_m59c7da38c037dc5f);
      this.minecraft.setScreen(new RealmsLongRunningMcoTaskScreen(this.lastScreen, local2_1_m59c7da38c037dc5f.toArray(new LongRunningTask[0])));
   }

   @Override
   public void onClose() {
      this.minecraft.setScreen(this.lastScreen);
   }

   private void templateSelectionCallback(@Nullable WorldTemplate arg0_m71f1e15af2edaeca) {
      this.minecraft.setScreen(this);
      if (arg0_m71f1e15af2edaeca != null) {
         this.runResetTasks(new com.mojang.realmsclient.util.task.ResettingTemplateWorldTask(arg0_m71f1e15af2edaeca, this.serverData.id, this.resetTaskTitle, this.resetWorldRunnable));
      }

      RealmsMainScreen.refreshServerList();
   }

   public static RealmsResetWorldScreen forNewRealm(
      Screen arg0_m1f3235411360be78, RealmsServer arg1_m1f3235411360be78, RealmCreationTask arg2_m1f3235411360be78, Runnable arg3_m1f3235411360be78
   ) {
      return new RealmsResetWorldScreen(
         arg0_m1f3235411360be78,
         arg1_m1f3235411360be78,
         arg1_m1f3235411360be78.activeSlot,
         CREATE_REALM_TITLE,
         CREATE_REALM_SUBTITLE,
         -6250336,
         CREATE_WORLD_RESET_TASK_TITLE,
         arg2_m1f3235411360be78,
         arg3_m1f3235411360be78
      );
   }

   public static RealmsResetWorldScreen forEmptySlot(
      Screen arg0_mb2c3558e916519f9, int arg1_mb2c3558e916519f9, RealmsServer arg2_mb2c3558e916519f9, Runnable arg3_mb2c3558e916519f9
   ) {
      return new RealmsResetWorldScreen(
         arg0_mb2c3558e916519f9,
         arg2_mb2c3558e916519f9,
         arg1_mb2c3558e916519f9,
         CREATE_WORLD_TITLE,
         CREATE_WORLD_SUBTITLE,
         -6250336,
         CREATE_WORLD_RESET_TASK_TITLE,
         arg3_mb2c3558e916519f9
      );
   }

   public static RealmsResetWorldScreen forResetSlot(Screen arg0_m871dcf074f9d49c3, RealmsServer arg1_m871dcf074f9d49c3, Runnable arg2_m871dcf074f9d49c3) {
      return new RealmsResetWorldScreen(
         arg0_m871dcf074f9d49c3,
         arg1_m871dcf074f9d49c3,
         arg1_m871dcf074f9d49c3.activeSlot,
         RESET_WORLD_TITLE,
         RESET_WORLD_SUBTITLE,
         -65536,
         RESET_WORLD_RESET_TASK_TITLE,
         arg2_m871dcf074f9d49c3
      );
   }

   public RealmsResetWorldScreen(
      Screen arg0_m3a86d240c242cc0e,
      RealmsServer arg1_m3a86d240c242cc0e,
      int arg2_m3a86d240c242cc0e,
      Component arg3_m3a86d240c242cc0e,
      Component arg4_m3a86d240c242cc0e,
      int arg5_m3a86d240c242cc0e,
      Component arg6_m3a86d240c242cc0e,
      @Nullable RealmCreationTask arg7_m3a86d240c242cc0e,
      Runnable arg8_m3a86d240c242cc0e
   ) {
      super(arg3_m3a86d240c242cc0e);
      this.lastScreen = arg0_m3a86d240c242cc0e;
      this.serverData = arg1_m3a86d240c242cc0e;
      this.slot = arg2_m3a86d240c242cc0e;
      this.subtitle = arg4_m3a86d240c242cc0e;
      this.subtitleColor = arg5_m3a86d240c242cc0e;
      this.resetTaskTitle = arg6_m3a86d240c242cc0e;
      this.realmCreationTask = arg7_m3a86d240c242cc0e;
      this.resetWorldRunnable = arg8_m3a86d240c242cc0e;
   }

   @Override
   public Component getNarrationMessage() {
      return CommonComponents.joinForNarration(this.getTitle(), this.subtitle);
   }

   private RealmsResetWorldScreen(
      Screen arg0_me254c5d6c9ca05d6,
      RealmsServer arg1_me254c5d6c9ca05d6,
      int arg2_me254c5d6c9ca05d6,
      Component arg3_me254c5d6c9ca05d6,
      Component arg4_me254c5d6c9ca05d6,
      int arg5_me254c5d6c9ca05d6,
      Component arg6_me254c5d6c9ca05d6,
      Runnable arg7_me254c5d6c9ca05d6
   ) {
      this(
         arg0_me254c5d6c9ca05d6,
         arg1_me254c5d6c9ca05d6,
         arg2_me254c5d6c9ca05d6,
         arg3_me254c5d6c9ca05d6,
         arg4_me254c5d6c9ca05d6,
         arg5_me254c5d6c9ca05d6,
         arg6_me254c5d6c9ca05d6,
         null,
         arg7_me254c5d6c9ca05d6
      );
   }

   @Override
   protected void repositionElements() {
      this.layout.arrangeElements();
   }

   @Override
   public void init() {
      LinearLayout local1_1_m1f021103a4b32ab4 = this.layout.addToHeader(LinearLayout.vertical());
      local1_1_m1f021103a4b32ab4.defaultCellSetting().padding(3);
      local1_1_m1f021103a4b32ab4.addChild(new StringWidget(this.title, this.font), LayoutSettings::alignHorizontallyCenter);
      local1_1_m1f021103a4b32ab4.addChild(new StringWidget(this.subtitle, this.font).setColor(this.subtitleColor), LayoutSettings::alignHorizontallyCenter);
      (new Thread("Realms-reset-world-fetcher") {
            @Override
            public void run() {
               RealmsClient local1_1_m09f0a3bdeb0ed65f = RealmsClient.create();

               try {
                  WorldTemplatePaginatedList local2_2_m09f0a3bdeb0ed65f = local1_1_m09f0a3bdeb0ed65f.fetchWorldTemplates(1, 10, RealmsServer.WorldType.NORMAL);
                  WorldTemplatePaginatedList local3_3_m09f0a3bdeb0ed65f = local1_1_m09f0a3bdeb0ed65f.fetchWorldTemplates(
                     1, 10, RealmsServer.WorldType.ADVENTUREMAP
                  );
                  WorldTemplatePaginatedList local4_4_m09f0a3bdeb0ed65f = local1_1_m09f0a3bdeb0ed65f.fetchWorldTemplates(
                     1, 10, RealmsServer.WorldType.EXPERIENCE
                  );
                  WorldTemplatePaginatedList local5_5_m09f0a3bdeb0ed65f = local1_1_m09f0a3bdeb0ed65f.fetchWorldTemplates(
                     1, 10, RealmsServer.WorldType.INSPIRATION
                  );
                  RealmsResetWorldScreen.this.minecraft.execute(() -> {
                     RealmsResetWorldScreen.this.templates = local2_2_m09f0a3bdeb0ed65f;
                     RealmsResetWorldScreen.this.worldTemplatePaginatedList = local3_3_m09f0a3bdeb0ed65f;
                     RealmsResetWorldScreen.this.experiences = local4_4_m09f0a3bdeb0ed65f;
                     RealmsResetWorldScreen.this.inspirations = local5_5_m09f0a3bdeb0ed65f;
                  });
               } catch (RealmsServiceException local2_8_m09f0a3bdeb0ed65f) {
                  RealmsResetWorldScreen.LOGGER.error("Couldn't fetch templates in reset world", local2_8_m09f0a3bdeb0ed65f);
               }
            }
         })
         .start();
      GridLayout local2_2_m1f021103a4b32ab4 = this.layout.addToContents(new GridLayout());
      GridLayout.RowHelper local3_3_m1f021103a4b32ab4 = local2_2_m1f021103a4b32ab4.createRowHelper(3);
      local3_3_m1f021103a4b32ab4.defaultCellSetting().paddingHorizontal(16);
      local3_3_m1f021103a4b32ab4.addChild(
         new RealmsResetWorldScreen.FrameButton(
            this.minecraft.font,
            GENERATE_NEW_WORLD,
            NEW_WORLD_LOCATION,
            arg0_m838461486e69352b -> RealmsCreateWorldFlow.createWorld(
               this.minecraft, this.lastScreen, this, this.slot, this.serverData, this.realmCreationTask
            )
         )
      );
      local3_3_m1f021103a4b32ab4.addChild(
         new RealmsResetWorldScreen.FrameButton(
            this.minecraft.font,
            RealmsSelectFileToUploadScreen.TITLE,
            UPLOAD_LOCATION,
            arg0_m4549c2aab9b8231c -> this.minecraft.setScreen(new RealmsSelectFileToUploadScreen(this.realmCreationTask, this.serverData.id, this.slot, this))
         )
      );
      local3_3_m1f021103a4b32ab4.addChild(
         new RealmsResetWorldScreen.FrameButton(
            this.minecraft.font,
            WORLD_TEMPLATES_TITLE,
            SURVIVAL_SPAWN_LOCATION,
            arg0_mb037dd94751d9d0e -> this.minecraft
               .setScreen(new RealmsSelectWorldTemplateScreen(WORLD_TEMPLATES_TITLE, this::templateSelectionCallback, RealmsServer.WorldType.NORMAL, this.templates))
         )
      );
      local3_3_m1f021103a4b32ab4.addChild(SpacerElement.height(16), 3);
      local3_3_m1f021103a4b32ab4.addChild(
         new RealmsResetWorldScreen.FrameButton(
            this.minecraft.font,
            ADVENTURES_TITLE,
            ADVENTURE_MAP_LOCATION,
            arg0_mb4e39dc655e02224 -> this.minecraft
               .setScreen(
                  new RealmsSelectWorldTemplateScreen(
                     ADVENTURES_TITLE, this::templateSelectionCallback, RealmsServer.WorldType.ADVENTUREMAP, this.worldTemplatePaginatedList
                  )
               )
         )
      );
      local3_3_m1f021103a4b32ab4.addChild(
         new RealmsResetWorldScreen.FrameButton(
            this.minecraft.font,
            EXPERIENCES_TITLE,
            EXPERIENCE_LOCATION,
            arg0_m70a3402e58cf00de -> this.minecraft
               .setScreen(new RealmsSelectWorldTemplateScreen(EXPERIENCES_TITLE, this::templateSelectionCallback, RealmsServer.WorldType.EXPERIENCE, this.experiences))
         )
      );
      local3_3_m1f021103a4b32ab4.addChild(
         new RealmsResetWorldScreen.FrameButton(
            this.minecraft.font,
            INSPIRATION_TITLE,
            INSPIRATION_LOCATION,
            arg0_me86b55ab9e49fe27 -> this.minecraft
               .setScreen(new RealmsSelectWorldTemplateScreen(INSPIRATION_TITLE, this::templateSelectionCallback, RealmsServer.WorldType.INSPIRATION, this.inspirations))
         )
      );
      this.layout.addToFooter(Button.builder(CommonComponents.GUI_BACK, arg0_m70747d01d649c3aa -> this.onClose()).build());
      this.layout.visitWidgets(arg0_m4aad821e0360d6a9 -> {
         AbstractWidget local2_1_m4aad821e0360d6a9 = this.addRenderableWidget(arg0_m4aad821e0360d6a9);
      });
      this.repositionElements();
   }

   @OnlyIn(Dist.CLIENT)
   class FrameButton extends Button {
      private static final ResourceLocation SLOT_FRAME_SPRITE = ResourceLocation.withDefaultNamespace("widget/slot_frame");
      private static final int FRAME_SIZE = 60;
      private static final int FRAME_WIDTH = 2;
      private static final int IMAGE_SIZE = 56;
      private final ResourceLocation image;

      FrameButton(Font arg1_mb947a932f3679949, Component arg2_mb947a932f3679949, ResourceLocation arg3_mb947a932f3679949, Button.OnPress arg4_mb947a932f3679949) {
         super(0, 0, 60, 69, arg2_mb947a932f3679949, arg4_mb947a932f3679949, DEFAULT_NARRATION);
         this.image = arg3_mb947a932f3679949;
      }

      @Override
      public void renderWidget(GuiGraphics arg0_me2a471b763900440, int arg1_me2a471b763900440, int arg2_me2a471b763900440, float arg3_me2a471b763900440) {
         boolean local5_1_me2a471b763900440 = this.isHoveredOrFocused();
         int local6_2_me2a471b763900440 = -1;
         if (local5_1_me2a471b763900440) {
            local6_2_me2a471b763900440 = ARGB.colorFromFloat(1.0F, 0.56F, 0.56F, 0.56F);
         }

         int local7_4_me2a471b763900440 = this.getX();
         int local8_5_me2a471b763900440 = this.getY();
         arg0_me2a471b763900440.blit(
            RenderType::guiTextured,
            this.image,
            local7_4_me2a471b763900440 + 2,
            local8_5_me2a471b763900440 + 2,
            0.0F,
            0.0F,
            56,
            56,
            56,
            56,
            56,
            56,
            local6_2_me2a471b763900440
         );
         arg0_me2a471b763900440.blitSprite(
            RenderType::guiTextured, SLOT_FRAME_SPRITE, local7_4_me2a471b763900440, local8_5_me2a471b763900440, 60, 60, local6_2_me2a471b763900440
         );
         int local9_8_me2a471b763900440 = local5_1_me2a471b763900440 ? -6250336 : -1;
         arg0_me2a471b763900440.drawCenteredString(
            RealmsResetWorldScreen.this.font, this.getMessage(), local7_4_me2a471b763900440 + 28, local8_5_me2a471b763900440 - 14, local9_8_me2a471b763900440
         );
      }
   }
}
