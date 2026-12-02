package com.mojang.realmsclient.gui.screens;

import com.google.common.collect.Lists;
import com.mojang.datafixers.util.Either;
import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.client.RealmsClient;
import com.mojang.realmsclient.dto.RealmsServer;
import com.mojang.realmsclient.dto.WorldTemplate;
import com.mojang.realmsclient.dto.WorldTemplatePaginatedList;
import com.mojang.realmsclient.exception.RealmsServiceException;
import com.mojang.realmsclient.util.RealmsTextureManager;
import com.mojang.realmsclient.util.TextRenderingUtils;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.realms.RealmsScreen;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.CommonLinks;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;

@OnlyIn(Dist.CLIENT)
public class RealmsSelectWorldTemplateScreen extends RealmsScreen {
   static final Logger LOGGER = LogUtils.getLogger();
   static final ResourceLocation SLOT_FRAME_SPRITE = ResourceLocation.withDefaultNamespace("widget/slot_frame");
   private static final Component SELECT_BUTTON_NAME = Component.translatable("mco.template.button.select");
   private static final Component TRAILER_BUTTON_NAME = Component.translatable("mco.template.button.trailer");
   private static final Component PUBLISHER_BUTTON_NAME = Component.translatable("mco.template.button.publisher");
   private static final int BUTTON_WIDTH = 100;
   private static final int BUTTON_SPACING = 10;
   private final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this);
   final Consumer<WorldTemplate> callback;
   RealmsSelectWorldTemplateScreen.WorldTemplateList worldTemplateList;
   private final RealmsServer.WorldType worldType;
   private Button button;
   private Button trailerButton;
   private Button publisherButton;
   @Nullable
   WorldTemplate selectedTemplate = null;
   @Nullable
   String currentLink;
   @Nullable
   private Component[] warning;
   @Nullable
   List<TextRenderingUtils.Line> noTemplatesMessage;

   @Override
   public void onClose() {
      this.callback.accept(null);
   }

   int getHeaderHeight() {
      return this.warning != null ? row(1) : 33;
   }

   Either<WorldTemplatePaginatedList, Exception> fetchTemplates(WorldTemplatePaginatedList arg0_m187b9ee93a10a3da, RealmsClient arg1_m187b9ee93a10a3da) {
      try {
         return Either.left(arg1_m187b9ee93a10a3da.fetchWorldTemplates(arg0_m187b9ee93a10a3da.page + 1, arg0_m187b9ee93a10a3da.size, this.worldType));
      } catch (RealmsServiceException local3_3_m187b9ee93a10a3da) {
         return Either.right(local3_3_m187b9ee93a10a3da);
      }
   }

   void updateButtonStates() {
      this.publisherButton.visible = this.selectedTemplate != null && !this.selectedTemplate.link.isEmpty();
      this.trailerButton.visible = this.selectedTemplate != null && !this.selectedTemplate.trailer.isEmpty();
      this.button.active = this.selectedTemplate != null;
   }

   private void selectTemplate() {
      if (this.selectedTemplate != null) {
         this.callback.accept(this.selectedTemplate);
      }
   }

   private void renderMultilineMessage(
      GuiGraphics arg0_m423ad75f8f984c11, int arg1_m423ad75f8f984c11, int arg2_m423ad75f8f984c11, List<TextRenderingUtils.Line> arg3_m423ad75f8f984c11
   ) {
      for (int local5_1_m423ad75f8f984c11 = 0; local5_1_m423ad75f8f984c11 < arg3_m423ad75f8f984c11.size(); local5_1_m423ad75f8f984c11++) {
         TextRenderingUtils.Line local6_2_m423ad75f8f984c11 = arg3_m423ad75f8f984c11.get(local5_1_m423ad75f8f984c11);
         int local7_3_m423ad75f8f984c11 = row(4 + local5_1_m423ad75f8f984c11);
         int local8_4_m423ad75f8f984c11 = local6_2_m423ad75f8f984c11.segments
            .stream()
            .mapToInt(arg0_md5fbfdb970535372 -> this.font.width(arg0_md5fbfdb970535372.renderedText()))
            .sum();
         int local9_5_m423ad75f8f984c11 = this.width / 2 - local8_4_m423ad75f8f984c11 / 2;

         for (TextRenderingUtils.LineSegment local11_7_m423ad75f8f984c11 : local6_2_m423ad75f8f984c11.segments) {
            int local12_10_m423ad75f8f984c11 = local11_7_m423ad75f8f984c11.isLink() ? 3368635 : -1;
            int local13_11_m423ad75f8f984c11 = arg0_m423ad75f8f984c11.drawString(
               this.font, local11_7_m423ad75f8f984c11.renderedText(), local9_5_m423ad75f8f984c11, local7_3_m423ad75f8f984c11, local12_10_m423ad75f8f984c11
            );
            if (local11_7_m423ad75f8f984c11.isLink()
               && arg1_m423ad75f8f984c11 > local9_5_m423ad75f8f984c11
               && arg1_m423ad75f8f984c11 < local13_11_m423ad75f8f984c11
               && arg2_m423ad75f8f984c11 > local7_3_m423ad75f8f984c11 - 3
               && arg2_m423ad75f8f984c11 < local7_3_m423ad75f8f984c11 + 8) {
               this.setTooltipForNextRenderPass(Component.literal(local11_7_m423ad75f8f984c11.getLinkUrl()));
               this.currentLink = local11_7_m423ad75f8f984c11.getLinkUrl();
            }

            local9_5_m423ad75f8f984c11 = local13_11_m423ad75f8f984c11;
         }
      }
   }

   private void onPublish() {
      if (this.selectedTemplate != null && !this.selectedTemplate.link.isBlank()) {
         ConfirmLinkScreen.confirmLinkNow(this, this.selectedTemplate.link);
      }
   }

   private void fetchTemplatesAsync(final WorldTemplatePaginatedList arg0_madda487920295041) {
      (new Thread("realms-template-fetcher") {
            @Override
            public void run() {
               WorldTemplatePaginatedList local1_1_m40910bad4fc23635 = arg0_madda487920295041;
               RealmsClient local2_2_m40910bad4fc23635 = RealmsClient.create();

               while (local1_1_m40910bad4fc23635 != null) {
                  Either<WorldTemplatePaginatedList, Exception> local3_3_m40910bad4fc23635 = RealmsSelectWorldTemplateScreen.this.fetchTemplates(
                     local1_1_m40910bad4fc23635, local2_2_m40910bad4fc23635
                  );
                  local1_1_m40910bad4fc23635 = RealmsSelectWorldTemplateScreen.this.minecraft
                     .submit(
                        () -> {
                           if (local3_3_m40910bad4fc23635.right().isPresent()) {
                              RealmsSelectWorldTemplateScreen.LOGGER.error("Couldn't fetch templates", local3_3_m40910bad4fc23635.right().get());
                              if (RealmsSelectWorldTemplateScreen.this.worldTemplateList.isEmpty()) {
                                 RealmsSelectWorldTemplateScreen.this.noTemplatesMessage = TextRenderingUtils.decompose(I18n.get("mco.template.select.failure"));
                              }

                              return null;
                           } else {
                              WorldTemplatePaginatedList local2_3_m723b62e5ac60b2bc = local3_3_m40910bad4fc23635.left().get();

                              for (WorldTemplate local4_5_m723b62e5ac60b2bc : local2_3_m723b62e5ac60b2bc.templates) {
                                 RealmsSelectWorldTemplateScreen.this.worldTemplateList.addEntry(local4_5_m723b62e5ac60b2bc);
                              }

                              if (local2_3_m723b62e5ac60b2bc.templates.isEmpty()) {
                                 if (RealmsSelectWorldTemplateScreen.this.worldTemplateList.isEmpty()) {
                                    String local3_8_m723b62e5ac60b2bc = I18n.get("mco.template.select.none", "%link");
                                    TextRenderingUtils.LineSegment local4_9_m723b62e5ac60b2bc = TextRenderingUtils.LineSegment.link(
                                       I18n.get("mco.template.select.none.linkTitle"), CommonLinks.REALMS_CONTENT_CREATION.toString()
                                    );
                                    RealmsSelectWorldTemplateScreen.this.noTemplatesMessage = TextRenderingUtils.decompose(
                                       local3_8_m723b62e5ac60b2bc, local4_9_m723b62e5ac60b2bc
                                    );
                                 }

                                 return null;
                              } else {
                                 return local2_3_m723b62e5ac60b2bc;
                              }
                           }
                        }
                     )
                     .join();
               }
            }
         })
         .start();
   }

   @Override
   public void render(GuiGraphics arg0_m0558811c9d93ad04, int arg1_m0558811c9d93ad04, int arg2_m0558811c9d93ad04, float arg3_m0558811c9d93ad04) {
      super.render(arg0_m0558811c9d93ad04, arg1_m0558811c9d93ad04, arg2_m0558811c9d93ad04, arg3_m0558811c9d93ad04);
      this.currentLink = null;
      if (this.noTemplatesMessage != null) {
         this.renderMultilineMessage(arg0_m0558811c9d93ad04, arg1_m0558811c9d93ad04, arg2_m0558811c9d93ad04, this.noTemplatesMessage);
      }

      if (this.warning != null) {
         for (int local5_2_m0558811c9d93ad04 = 0; local5_2_m0558811c9d93ad04 < this.warning.length; local5_2_m0558811c9d93ad04++) {
            Component local6_3_m0558811c9d93ad04 = this.warning[local5_2_m0558811c9d93ad04];
            arg0_m0558811c9d93ad04.drawCenteredString(this.font, local6_3_m0558811c9d93ad04, this.width / 2, row(-1 + local5_2_m0558811c9d93ad04), -6250336);
         }
      }
   }

   public void setWarning(Component... arg0_m6e9a4918264f6772) {
      this.warning = arg0_m6e9a4918264f6772;
   }

   @Override
   public Component getNarrationMessage() {
      List<Component> local1_1_m01629aa05baf42ec = Lists.newArrayListWithCapacity(2);
      local1_1_m01629aa05baf42ec.add(this.title);
      if (this.warning != null) {
         local1_1_m01629aa05baf42ec.addAll(Arrays.asList(this.warning));
      }

      return CommonComponents.joinLines(local1_1_m01629aa05baf42ec);
   }

   public RealmsSelectWorldTemplateScreen(
      Component arg0_mbf50befe9e91214d, Consumer<WorldTemplate> arg1_mbf50befe9e91214d, RealmsServer.WorldType arg2_mbf50befe9e91214d
   ) {
      this(arg0_mbf50befe9e91214d, arg1_mbf50befe9e91214d, arg2_mbf50befe9e91214d, null);
   }

   public RealmsSelectWorldTemplateScreen(
      Component arg0_mf603f87ab59c1b70,
      Consumer<WorldTemplate> arg1_mf603f87ab59c1b70,
      RealmsServer.WorldType arg2_mf603f87ab59c1b70,
      @Nullable WorldTemplatePaginatedList arg3_mf603f87ab59c1b70
   ) {
      super(arg0_mf603f87ab59c1b70);
      this.callback = arg1_mf603f87ab59c1b70;
      this.worldType = arg2_mf603f87ab59c1b70;
      if (arg3_mf603f87ab59c1b70 == null) {
         this.worldTemplateList = new RealmsSelectWorldTemplateScreen.WorldTemplateList();
         this.fetchTemplatesAsync(new WorldTemplatePaginatedList(10));
      } else {
         this.worldTemplateList = new RealmsSelectWorldTemplateScreen.WorldTemplateList(Lists.newArrayList(arg3_mf603f87ab59c1b70.templates));
         this.fetchTemplatesAsync(arg3_mf603f87ab59c1b70);
      }
   }

   private void onTrailer() {
      if (this.selectedTemplate != null && !this.selectedTemplate.trailer.isBlank()) {
         ConfirmLinkScreen.confirmLinkNow(this, this.selectedTemplate.trailer);
      }
   }

   @Override
   public void init() {
      this.layout.addTitleHeader(this.title, this.font);
      this.worldTemplateList = this.layout.addToContents(new RealmsSelectWorldTemplateScreen.WorldTemplateList(this.worldTemplateList.getTemplates()));
      LinearLayout local1_1_mad8b52aa94ab8a27 = this.layout.addToFooter(LinearLayout.horizontal().spacing(10));
      local1_1_mad8b52aa94ab8a27.defaultCellSetting().alignHorizontallyCenter();
      this.trailerButton = local1_1_mad8b52aa94ab8a27.addChild(Button.builder(TRAILER_BUTTON_NAME, arg0_mbe04a292f297d1da -> this.onTrailer()).width(100).build());
      this.button = local1_1_mad8b52aa94ab8a27.addChild(Button.builder(SELECT_BUTTON_NAME, arg0_m0a523d78c4f6bc49 -> this.selectTemplate()).width(100).build());
      local1_1_mad8b52aa94ab8a27.addChild(Button.builder(CommonComponents.GUI_CANCEL, arg0_mebb74ea8d6aa7b23 -> this.onClose()).width(100).build());
      this.publisherButton = local1_1_mad8b52aa94ab8a27.addChild(Button.builder(PUBLISHER_BUTTON_NAME, arg0_m05a6753184622cf1 -> this.onPublish()).width(100).build());
      this.updateButtonStates();
      this.layout.visitWidgets(arg0_m6e7a927a8a2f3ff6 -> {
         AbstractWidget local2_1_m6e7a927a8a2f3ff6 = this.addRenderableWidget(arg0_m6e7a927a8a2f3ff6);
      });
      this.repositionElements();
   }

   @Override
   protected void repositionElements() {
      this.worldTemplateList.setSize(this.width, this.height - this.layout.getFooterHeight() - this.getHeaderHeight());
      this.layout.arrangeElements();
   }

   @OnlyIn(Dist.CLIENT)
   class Entry extends ObjectSelectionList.Entry<RealmsSelectWorldTemplateScreen.Entry> {
      private static final WidgetSprites WEBSITE_LINK_SPRITES = new WidgetSprites(
         ResourceLocation.withDefaultNamespace("icon/link"), ResourceLocation.withDefaultNamespace("icon/link_highlighted")
      );
      private static final WidgetSprites TRAILER_LINK_SPRITES = new WidgetSprites(
         ResourceLocation.withDefaultNamespace("icon/video_link"), ResourceLocation.withDefaultNamespace("icon/video_link_highlighted")
      );
      private static final Component PUBLISHER_LINK_TOOLTIP = Component.translatable("mco.template.info.tooltip");
      private static final Component TRAILER_LINK_TOOLTIP = Component.translatable("mco.template.trailer.tooltip");
      public final WorldTemplate template;
      private long lastClickTime;
      @Nullable
      private ImageButton websiteButton;
      @Nullable
      private ImageButton trailerButton;

      @Override
      public Component getNarration() {
         Component local1_1_m11b7ea3c77e0765d = CommonComponents.joinLines(
            Component.literal(this.template.name),
            Component.translatable("mco.template.select.narrate.authors", this.template.author),
            Component.literal(this.template.recommendedPlayers),
            Component.translatable("mco.template.select.narrate.version", this.template.version)
         );
         return Component.translatable("narrator.select", local1_1_m11b7ea3c77e0765d);
      }

      @Override
      public void render(
         GuiGraphics arg0_m14e9813338c0faf2,
         int arg1_m14e9813338c0faf2,
         int arg2_m14e9813338c0faf2,
         int arg3_m14e9813338c0faf2,
         int arg4_m14e9813338c0faf2,
         int arg5_m14e9813338c0faf2,
         int arg6_m14e9813338c0faf2,
         int arg7_m14e9813338c0faf2,
         boolean arg8_m14e9813338c0faf2,
         float arg9_m14e9813338c0faf2
      ) {
         arg0_m14e9813338c0faf2.blit(
            RenderType::guiTextured,
            RealmsTextureManager.worldTemplate(this.template.id, this.template.image),
            arg3_m14e9813338c0faf2 + 1,
            arg2_m14e9813338c0faf2 + 1 + 1,
            0.0F,
            0.0F,
            38,
            38,
            38,
            38
         );
         arg0_m14e9813338c0faf2.blitSprite(
            RenderType::guiTextured, RealmsSelectWorldTemplateScreen.SLOT_FRAME_SPRITE, arg3_m14e9813338c0faf2, arg2_m14e9813338c0faf2 + 1, 40, 40
         );
         int local11_1_m14e9813338c0faf2 = 5;
         int local12_2_m14e9813338c0faf2 = RealmsSelectWorldTemplateScreen.this.font.width(this.template.version);
         if (this.websiteButton != null) {
            this.websiteButton.setPosition(arg3_m14e9813338c0faf2 + arg4_m14e9813338c0faf2 - local12_2_m14e9813338c0faf2 - this.websiteButton.getWidth() - 10, arg2_m14e9813338c0faf2);
            this.websiteButton.render(arg0_m14e9813338c0faf2, arg6_m14e9813338c0faf2, arg7_m14e9813338c0faf2, arg9_m14e9813338c0faf2);
         }

         if (this.trailerButton != null) {
            this.trailerButton
               .setPosition(arg3_m14e9813338c0faf2 + arg4_m14e9813338c0faf2 - local12_2_m14e9813338c0faf2 - this.trailerButton.getWidth() * 2 - 15, arg2_m14e9813338c0faf2);
            this.trailerButton.render(arg0_m14e9813338c0faf2, arg6_m14e9813338c0faf2, arg7_m14e9813338c0faf2, arg9_m14e9813338c0faf2);
         }

         int local13_5_m14e9813338c0faf2 = arg3_m14e9813338c0faf2 + 45 + 20;
         int local14_6_m14e9813338c0faf2 = arg2_m14e9813338c0faf2 + 5;
         arg0_m14e9813338c0faf2.drawString(
            RealmsSelectWorldTemplateScreen.this.font, this.template.name, local13_5_m14e9813338c0faf2, local14_6_m14e9813338c0faf2, -1
         );
         arg0_m14e9813338c0faf2.drawString(
            RealmsSelectWorldTemplateScreen.this.font,
            this.template.version,
            arg3_m14e9813338c0faf2 + arg4_m14e9813338c0faf2 - local12_2_m14e9813338c0faf2 - 5,
            local14_6_m14e9813338c0faf2,
            7105644
         );
         arg0_m14e9813338c0faf2.drawString(
            RealmsSelectWorldTemplateScreen.this.font, this.template.author, local13_5_m14e9813338c0faf2, local14_6_m14e9813338c0faf2 + 9 + 5, -6250336
         );
         if (!this.template.recommendedPlayers.isBlank()) {
            arg0_m14e9813338c0faf2.drawString(
               RealmsSelectWorldTemplateScreen.this.font,
               this.template.recommendedPlayers,
               local13_5_m14e9813338c0faf2,
               arg2_m14e9813338c0faf2 + arg5_m14e9813338c0faf2 - 4 - 5,
               5000268
            );
         }
      }

      @Override
      public boolean mouseClicked(double arg0_m0ed3faf186483770, double arg1_m0ed3faf186483770, int arg2_m0ed3faf186483770) {
         RealmsSelectWorldTemplateScreen.this.selectedTemplate = this.template;
         RealmsSelectWorldTemplateScreen.this.updateButtonStates();
         if (Util.getMillis() - this.lastClickTime < 250L && this.isFocused()) {
            RealmsSelectWorldTemplateScreen.this.callback.accept(this.template);
         }

         this.lastClickTime = Util.getMillis();
         if (this.websiteButton != null) {
            this.websiteButton.mouseClicked(arg0_m0ed3faf186483770, arg1_m0ed3faf186483770, arg2_m0ed3faf186483770);
         }

         if (this.trailerButton != null) {
            this.trailerButton.mouseClicked(arg0_m0ed3faf186483770, arg1_m0ed3faf186483770, arg2_m0ed3faf186483770);
         }

         return super.mouseClicked(arg0_m0ed3faf186483770, arg1_m0ed3faf186483770, arg2_m0ed3faf186483770);
      }

      public Entry(WorldTemplate arg1_m73bd9ebdea162c5e) {
         this.template = arg1_m73bd9ebdea162c5e;
         if (!arg1_m73bd9ebdea162c5e.link.isBlank()) {
            this.websiteButton = new ImageButton(
               15,
               15,
               WEBSITE_LINK_SPRITES,
               ConfirmLinkScreen.confirmLink(RealmsSelectWorldTemplateScreen.this, arg1_m73bd9ebdea162c5e.link),
               PUBLISHER_LINK_TOOLTIP
            );
            this.websiteButton.setTooltip(Tooltip.create(PUBLISHER_LINK_TOOLTIP));
         }

         if (!arg1_m73bd9ebdea162c5e.trailer.isBlank()) {
            this.trailerButton = new ImageButton(
               15,
               15,
               TRAILER_LINK_SPRITES,
               ConfirmLinkScreen.confirmLink(RealmsSelectWorldTemplateScreen.this, arg1_m73bd9ebdea162c5e.trailer),
               TRAILER_LINK_TOOLTIP
            );
            this.trailerButton.setTooltip(Tooltip.create(TRAILER_LINK_TOOLTIP));
         }
      }
   }

   @OnlyIn(Dist.CLIENT)
   class WorldTemplateList extends ObjectSelectionList<RealmsSelectWorldTemplateScreen.Entry> {
      @Override
      public int getRowWidth() {
         return 300;
      }

      public boolean isEmpty() {
         return this.getItemCount() == 0;
      }

      public void setSelected(@Nullable RealmsSelectWorldTemplateScreen.Entry arg0_mf162f8900aa39fcb) {
         super.setSelected(arg0_mf162f8900aa39fcb);
         RealmsSelectWorldTemplateScreen.this.selectedTemplate = arg0_mf162f8900aa39fcb == null ? null : arg0_mf162f8900aa39fcb.template;
         RealmsSelectWorldTemplateScreen.this.updateButtonStates();
      }

      @Override
      public boolean mouseClicked(double arg0_ma0b23992d8ba3984, double arg1_ma0b23992d8ba3984, int arg2_ma0b23992d8ba3984) {
         if (RealmsSelectWorldTemplateScreen.this.currentLink != null) {
            ConfirmLinkScreen.confirmLinkNow(RealmsSelectWorldTemplateScreen.this, RealmsSelectWorldTemplateScreen.this.currentLink);
            return true;
         } else {
            return super.mouseClicked(arg0_ma0b23992d8ba3984, arg1_ma0b23992d8ba3984, arg2_ma0b23992d8ba3984);
         }
      }

      public List<WorldTemplate> getTemplates() {
         return this.children().stream().map(arg0_meea487ca49d726bd -> arg0_meea487ca49d726bd.template).collect(Collectors.toList());
      }

      public WorldTemplateList(Iterable<WorldTemplate> arg1_m9832a599c9719e78) {
         super(
            Minecraft.getInstance(),
            RealmsSelectWorldTemplateScreen.this.width,
            RealmsSelectWorldTemplateScreen.this.height - 33 - RealmsSelectWorldTemplateScreen.this.getHeaderHeight(),
            RealmsSelectWorldTemplateScreen.this.getHeaderHeight(),
            46
         );
         arg1_m9832a599c9719e78.forEach(this::addEntry);
      }

      public void addEntry(WorldTemplate arg0_m22c12f20622b41fa) {
         this.addEntry(RealmsSelectWorldTemplateScreen.this.new Entry(arg0_m22c12f20622b41fa));
      }

      public WorldTemplateList() {
         this(Collections.emptyList());
      }
   }
}
