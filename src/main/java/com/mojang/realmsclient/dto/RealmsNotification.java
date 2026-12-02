package com.mojang.realmsclient.dto;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.util.JsonUtils;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.PopupScreen;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;

@OnlyIn(Dist.CLIENT)
public class RealmsNotification {
   static final Logger LOGGER = LogUtils.getLogger();
   private static final String NOTIFICATION_UUID = "notificationUuid";
   private static final String DISMISSABLE = "dismissable";
   private static final String SEEN = "seen";
   private static final String TYPE = "type";
   private static final String VISIT_URL = "visitUrl";
   private static final String INFO_POPUP = "infoPopup";
   static final Component BUTTON_TEXT_FALLBACK = Component.translatable("mco.notification.visitUrl.buttonText.default");
   final UUID uuid;
   final boolean dismissable;
   final boolean seen;
   final String type;

   RealmsNotification(UUID arg0_m3cf151dd0ae088f3, boolean arg1_m3cf151dd0ae088f3, boolean arg2_m3cf151dd0ae088f3, String arg3_m3cf151dd0ae088f3) {
      this.uuid = arg0_m3cf151dd0ae088f3;
      this.dismissable = arg1_m3cf151dd0ae088f3;
      this.seen = arg2_m3cf151dd0ae088f3;
      this.type = arg3_m3cf151dd0ae088f3;
   }

   private static RealmsNotification parse(JsonObject arg0_m72431687caf17d4a) {
      UUID local1_1_m72431687caf17d4a = JsonUtils.getUuidOr("notificationUuid", arg0_m72431687caf17d4a, null);
      if (local1_1_m72431687caf17d4a == null) {
         throw new IllegalStateException("Missing required property notificationUuid");
      }

      boolean local2_3_m72431687caf17d4a = JsonUtils.getBooleanOr("dismissable", arg0_m72431687caf17d4a, true);
      boolean local3_4_m72431687caf17d4a = JsonUtils.getBooleanOr("seen", arg0_m72431687caf17d4a, false);
      String local4_5_m72431687caf17d4a = JsonUtils.getRequiredString("type", arg0_m72431687caf17d4a);
      RealmsNotification local5_6_m72431687caf17d4a = new RealmsNotification(
         local1_1_m72431687caf17d4a, local2_3_m72431687caf17d4a, local3_4_m72431687caf17d4a, local4_5_m72431687caf17d4a
      );

      return switch (local4_5_m72431687caf17d4a) {
         case "visitUrl" -> RealmsNotification.VisitUrl.parse(local5_6_m72431687caf17d4a, arg0_m72431687caf17d4a);
         case "infoPopup" -> RealmsNotification.InfoPopup.parse(local5_6_m72431687caf17d4a, arg0_m72431687caf17d4a);
         default -> local5_6_m72431687caf17d4a;
      };
   }

   public static List<RealmsNotification> parseList(String arg0_m1e896ef69b410b34) {
      List<RealmsNotification> local1_1_m1e896ef69b410b34 = new ArrayList<>();

      try {
         for (JsonElement local3_3_m1e896ef69b410b34 : JsonParser.parseString(arg0_m1e896ef69b410b34).getAsJsonObject().get("notifications").getAsJsonArray()) {
            local1_1_m1e896ef69b410b34.add(parse(local3_3_m1e896ef69b410b34.getAsJsonObject()));
         }
      } catch (Exception local2_7_m1e896ef69b410b34) {
         LOGGER.error("Could not parse list of RealmsNotifications", local2_7_m1e896ef69b410b34);
      }

      return local1_1_m1e896ef69b410b34;
   }

   public boolean seen() {
      return this.seen;
   }

   public boolean dismissable() {
      return this.dismissable;
   }

   public UUID uuid() {
      return this.uuid;
   }

   @OnlyIn(Dist.CLIENT)
   public static class InfoPopup extends RealmsNotification {
      private static final String TITLE = "title";
      private static final String MESSAGE = "message";
      private static final String IMAGE = "image";
      private static final String URL_BUTTON = "urlButton";
      private final RealmsText title;
      private final RealmsText message;
      private final ResourceLocation image;
      @Nullable
      private final RealmsNotification.UrlButton urlButton;

      private InfoPopup(
         RealmsNotification arg0_m0f117be093355437,
         RealmsText arg1_m0f117be093355437,
         RealmsText arg2_m0f117be093355437,
         ResourceLocation arg3_m0f117be093355437,
         @Nullable RealmsNotification.UrlButton arg4_m0f117be093355437
      ) {
         super(arg0_m0f117be093355437.uuid, arg0_m0f117be093355437.dismissable, arg0_m0f117be093355437.seen, arg0_m0f117be093355437.type);
         this.title = arg1_m0f117be093355437;
         this.message = arg2_m0f117be093355437;
         this.image = arg3_m0f117be093355437;
         this.urlButton = arg4_m0f117be093355437;
      }

      public static RealmsNotification.InfoPopup parse(RealmsNotification arg0_m079f2105bcb94d98, JsonObject arg1_m079f2105bcb94d98) {
         RealmsText local2_1_m079f2105bcb94d98 = JsonUtils.getRequired("title", arg1_m079f2105bcb94d98, RealmsText::parse);
         RealmsText local3_2_m079f2105bcb94d98 = JsonUtils.getRequired("message", arg1_m079f2105bcb94d98, RealmsText::parse);
         ResourceLocation local4_3_m079f2105bcb94d98 = ResourceLocation.parse(JsonUtils.getRequiredString("image", arg1_m079f2105bcb94d98));
         RealmsNotification.UrlButton local5_4_m079f2105bcb94d98 = JsonUtils.getOptional(
            "urlButton", arg1_m079f2105bcb94d98, RealmsNotification.UrlButton::parse
         );
         return new RealmsNotification.InfoPopup(
            arg0_m079f2105bcb94d98, local2_1_m079f2105bcb94d98, local3_2_m079f2105bcb94d98, local4_3_m079f2105bcb94d98, local5_4_m079f2105bcb94d98
         );
      }

      @Nullable
      public PopupScreen buildScreen(Screen arg0_m80e0384045bc8f09, Consumer<UUID> arg1_m80e0384045bc8f09) {
         Component local3_1_m80e0384045bc8f09 = this.title.createComponent();
         if (local3_1_m80e0384045bc8f09 == null) {
            RealmsNotification.LOGGER.warn("Realms info popup had title with no available translation: {}", this.title);
            return null;
         }

         PopupScreen.Builder local4_3_m80e0384045bc8f09 = new PopupScreen.Builder(arg0_m80e0384045bc8f09, local3_1_m80e0384045bc8f09)
            .setImage(this.image)
            .setMessage(this.message.createComponent(CommonComponents.EMPTY));
         if (this.urlButton != null) {
            local4_3_m80e0384045bc8f09.addButton(this.urlButton.urlText.createComponent(RealmsNotification.BUTTON_TEXT_FALLBACK), arg2_m67fd7f5539dc7173 -> {
               Minecraft local4_1_m67fd7f5539dc7173 = Minecraft.getInstance();
               local4_1_m67fd7f5539dc7173.setScreen(new ConfirmLinkScreen(arg3_ma240d2e985c30c0e -> {
                  if (arg3_ma240d2e985c30c0e) {
                     Util.getPlatform().openUri(this.urlButton.url);
                     local4_1_m67fd7f5539dc7173.setScreen(arg0_m80e0384045bc8f09);
                  } else {
                     local4_1_m67fd7f5539dc7173.setScreen(arg2_m67fd7f5539dc7173);
                  }
               }, this.urlButton.url, true));
               arg1_m80e0384045bc8f09.accept(this.uuid());
            });
         }

         local4_3_m80e0384045bc8f09.addButton(CommonComponents.GUI_OK, arg1_md368c37c7fc30a59 -> {
            arg1_md368c37c7fc30a59.onClose();
            arg1_m80e0384045bc8f09.accept(this.uuid());
         });
         local4_3_m80e0384045bc8f09.onClose(() -> arg1_m80e0384045bc8f09.accept(this.uuid()));
         return local4_3_m80e0384045bc8f09.build();
      }
   }

   @OnlyIn(Dist.CLIENT)
   record UrlButton(String url, RealmsText urlText) {
      private static final String URL = "url";
      private static final String URL_TEXT = "urlText";

      public static RealmsNotification.UrlButton parse(JsonObject arg0_mc8494462003f34d7) {
         String local1_1_mc8494462003f34d7 = JsonUtils.getRequiredString("url", arg0_mc8494462003f34d7);
         RealmsText local2_2_mc8494462003f34d7 = JsonUtils.getRequired("urlText", arg0_mc8494462003f34d7, RealmsText::parse);
         return new RealmsNotification.UrlButton(local1_1_mc8494462003f34d7, local2_2_mc8494462003f34d7);
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static class VisitUrl extends RealmsNotification {
      private static final String URL = "url";
      private static final String BUTTON_TEXT = "buttonText";
      private static final String MESSAGE = "message";
      private final String url;
      private final RealmsText buttonText;
      private final RealmsText message;

      private VisitUrl(
         RealmsNotification arg0_m94da2351fe458ded, String arg1_m94da2351fe458ded, RealmsText arg2_m94da2351fe458ded, RealmsText arg3_m94da2351fe458ded
      ) {
         super(arg0_m94da2351fe458ded.uuid, arg0_m94da2351fe458ded.dismissable, arg0_m94da2351fe458ded.seen, arg0_m94da2351fe458ded.type);
         this.url = arg1_m94da2351fe458ded;
         this.buttonText = arg2_m94da2351fe458ded;
         this.message = arg3_m94da2351fe458ded;
      }

      public Button buildOpenLinkButton(Screen arg0_ma1981b6c1a2e51e4) {
         Component local2_1_ma1981b6c1a2e51e4 = this.buttonText.createComponent(RealmsNotification.BUTTON_TEXT_FALLBACK);
         return Button.builder(local2_1_ma1981b6c1a2e51e4, ConfirmLinkScreen.confirmLink(arg0_ma1981b6c1a2e51e4, this.url)).build();
      }

      public static RealmsNotification.VisitUrl parse(RealmsNotification arg0_m7355114333109cfb, JsonObject arg1_m7355114333109cfb) {
         String local2_1_m7355114333109cfb = JsonUtils.getRequiredString("url", arg1_m7355114333109cfb);
         RealmsText local3_2_m7355114333109cfb = JsonUtils.getRequired("buttonText", arg1_m7355114333109cfb, RealmsText::parse);
         RealmsText local4_3_m7355114333109cfb = JsonUtils.getRequired("message", arg1_m7355114333109cfb, RealmsText::parse);
         return new RealmsNotification.VisitUrl(arg0_m7355114333109cfb, local2_1_m7355114333109cfb, local3_2_m7355114333109cfb, local4_3_m7355114333109cfb);
      }

      public Component getMessage() {
         return this.message.createComponent(Component.translatable("mco.notification.visitUrl.message.default"));
      }
   }
}
