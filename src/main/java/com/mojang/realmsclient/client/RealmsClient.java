package com.mojang.realmsclient.client;

import com.google.gson.JsonArray;
import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.RealmsMainScreen;
import com.mojang.realmsclient.dto.PendingInvite;
import com.mojang.realmsclient.dto.RealmsNews;
import com.mojang.realmsclient.dto.RealmsNotification;
import com.mojang.realmsclient.dto.RealmsServer;
import com.mojang.realmsclient.dto.RealmsServerAddress;
import com.mojang.realmsclient.dto.RealmsServerPlayerLists;
import com.mojang.realmsclient.dto.RealmsWorldOptions;
import com.mojang.realmsclient.dto.ServerActivityList;
import com.mojang.realmsclient.dto.Subscription;
import com.mojang.realmsclient.dto.UploadInfo;
import com.mojang.realmsclient.dto.WorldDownload;
import com.mojang.realmsclient.dto.WorldTemplatePaginatedList;
import com.mojang.realmsclient.exception.RealmsServiceException;
import com.mojang.util.UndashedUuid;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;
import com.mojang.realmsclient.dto.GuardedSerializer;
import com.mojang.realmsclient.dto.RealmsServerList;
import com.mojang.realmsclient.dto.PlayerInfo;
import com.mojang.realmsclient.exception.RealmsHttpException;
import com.mojang.realmsclient.dto.PendingInvitesList;
import com.mojang.realmsclient.dto.RealmsDescriptionDto;
import com.mojang.realmsclient.dto.PingResult;
import com.mojang.realmsclient.dto.RealmsWorldResetDto;
import com.mojang.realmsclient.dto.BackupList;
import com.mojang.realmsclient.client.RealmsClientConfig;
import com.mojang.realmsclient.util.UploadTokenCache;
import com.mojang.realmsclient.dto.Ops;
import com.mojang.realmsclient.exception.RetryCallException;

@OnlyIn(Dist.CLIENT)
public class RealmsClient {
   public static final RealmsClient.Environment ENVIRONMENT = Optional.ofNullable(System.getenv("realms.environment"))
      .or(() -> Optional.ofNullable(System.getProperty("realms.environment")))
      .flatMap(RealmsClient.Environment::byName)
      .orElse(RealmsClient.Environment.PRODUCTION);
   private static final Logger LOGGER = LogUtils.getLogger();
   private final String sessionId;
   private final String username;
   private final Minecraft minecraft;
   private static final String WORLDS_RESOURCE_PATH = "worlds";
   private static final String INVITES_RESOURCE_PATH = "invites";
   private static final String MCO_RESOURCE_PATH = "mco";
   private static final String SUBSCRIPTION_RESOURCE = "subscriptions";
   private static final String ACTIVITIES_RESOURCE = "activities";
   private static final String OPS_RESOURCE = "ops";
   private static final String REGIONS_RESOURCE = "regions/ping/stat";
   private static final String TRIALS_RESOURCE = "trial";
   private static final String NOTIFICATIONS_RESOURCE = "notifications";
   private static final String PATH_LIST_ALL_REALMS = "/listUserWorldsOfType/any";
   private static final String string = "/$PARENT_WORLD_ID/createPrereleaseRealm";
   private static final String PATH_SNAPSHOT_ELIGIBLE_REALMS = "/listPrereleaseEligibleWorlds";
   private static final String PATH_INITIALIZE = "/$WORLD_ID/initialize";
   private static final String о = "/$WORLD_ID";
   private static final String PATH_GET_LIVESTATS = "/liveplayerlist";
   private static final String и = "/$WORLD_ID";
   private static final String PATH_OP = "/$WORLD_ID/$PROFILE_UUID";
   private static final String string3 = "/minigames/$MINIGAME_ID/$WORLD_ID";
   private static final String PATH_AVAILABLE = "/available";
   private static final String PATH_TEMPLATES = "/templates/$WORLD_TYPE";
   private static final String PATH_WORLD_JOIN = "/v1/$ID/join/pc";
   private static final String PATH_WORLD_GET = "/$ID";
   private static final String ъ = "/$WORLD_ID";
   private static final String PATH_WORLD_UNINVITE = "/$WORLD_ID/invite/$UUID";
   private static final String PATH_PENDING_INVITES_COUNT = "/count/pending";
   private static final String PATH_PENDING_INVITES = "/pending";
   private static final String PATH_ACCEPT_INVITE = "/accept/$INVITATION_ID";
   private static final String PATH_REJECT_INVITE = "/reject/$INVITATION_ID";
   private static final String string4 = "/$WORLD_ID";
   private static final String щ = "/$WORLD_ID";
   private static final String PATH_SLOT = "/$WORLD_ID/slot/$SLOT_ID";
   private static final String PATH_WORLD_OPEN = "/$WORLD_ID/open";
   private static final String PATH_WORLD_CLOSE = "/$WORLD_ID/close";
   private static final String PATH_WORLD_RESET = "/$WORLD_ID/reset";
   private static final String string6 = "/$WORLD_ID";
   private static final String PATH_WORLD_BACKUPS = "/$WORLD_ID/backups";
   private static final String PATH_WORLD_DOWNLOAD = "/$WORLD_ID/slot/$SLOT_ID/download";
   private static final String PATH_WORLD_UPLOAD = "/$WORLD_ID/backups/upload";
   private static final String string5 = "/client/compatible";
   private static final String string2 = "/tos/agreed";
   private static final String PATH_NEWS = "/v1/news";
   private static final String PATH_MARK_NOTIFICATIONS_SEEN = "/seen";
   private static final String PATH_DISMISS_NOTIFICATIONS = "/dismiss";
   private static final com.mojang.realmsclient.dto.GuardedSerializer GSON = new com.mojang.realmsclient.dto.GuardedSerializer();

   public void uninviteMyselfFrom(long arg0_m0a35043fb5141443) throws RealmsServiceException {
      String local3_1_m0a35043fb5141443 = this.url("invites" + "/$WORLD_ID".replace("$WORLD_ID", String.valueOf(arg0_m0a35043fb5141443)));
      this.execute(Request.delete(local3_1_m0a35043fb5141443));
   }

   public void uninvite(long arg0_m16ac9db53a8ec0ac, UUID arg1_m16ac9db53a8ec0ac) throws RealmsServiceException {
      String local4_1_m16ac9db53a8ec0ac = this.url(
         "invites"
            + "/$WORLD_ID/invite/$UUID"
               .replace("$WORLD_ID", String.valueOf(arg0_m16ac9db53a8ec0ac))
               .replace("$UUID", UndashedUuid.toString(arg1_m16ac9db53a8ec0ac))
      );
      this.execute(Request.delete(local4_1_m16ac9db53a8ec0ac));
   }

   public int pendingInvitesCount() throws RealmsServiceException {
      return this.pendingInvites().pendingInvites.size();
   }

   public boolean switchSlot(long arg0_mce1ac80e6d3107e3, int arg1_mce1ac80e6d3107e3) throws RealmsServiceException {
      String local4_1_mce1ac80e6d3107e3 = this.url(
         "worlds"
            + "/$WORLD_ID/slot/$SLOT_ID"
               .replace("$WORLD_ID", String.valueOf(arg0_mce1ac80e6d3107e3))
               .replace("$SLOT_ID", String.valueOf(arg1_mce1ac80e6d3107e3))
      );
      String local5_2_mce1ac80e6d3107e3 = this.execute(Request.put(local4_1_mce1ac80e6d3107e3, ""));
      return Boolean.valueOf(local5_2_mce1ac80e6d3107e3);
   }

   public void initializeRealm(long arg0_me23d3d91328e372b, String arg1_me23d3d91328e372b, String arg2_me23d3d91328e372b) throws RealmsServiceException {
      com.mojang.realmsclient.dto.RealmsDescriptionDto local5_1_me23d3d91328e372b = new com.mojang.realmsclient.dto.RealmsDescriptionDto(arg1_me23d3d91328e372b, arg2_me23d3d91328e372b);
      String local6_2_me23d3d91328e372b = this.url("worlds" + "/$WORLD_ID/initialize".replace("$WORLD_ID", String.valueOf(arg0_me23d3d91328e372b)));
      String local7_3_me23d3d91328e372b = GSON.toJson(local5_1_me23d3d91328e372b);
      this.execute(Request.post(local6_2_me23d3d91328e372b, local7_3_me23d3d91328e372b, 5000, 10000));
   }

   @Nullable
   public UploadInfo requestUploadInfo(long arg0_mf4952b4a501bea62) throws RealmsServiceException {
      String local3_1_mf4952b4a501bea62 = this.url("worlds" + "/$WORLD_ID/backups/upload".replace("$WORLD_ID", String.valueOf(arg0_mf4952b4a501bea62)));
      String local4_2_mf4952b4a501bea62 = com.mojang.realmsclient.util.UploadTokenCache.get(arg0_mf4952b4a501bea62);
      UploadInfo local5_3_mf4952b4a501bea62 = UploadInfo.parse(
         this.execute(Request.put(local3_1_mf4952b4a501bea62, UploadInfo.createRequest(local4_2_mf4952b4a501bea62)))
      );
      if (local5_3_mf4952b4a501bea62 != null) {
         com.mojang.realmsclient.util.UploadTokenCache.put(arg0_mf4952b4a501bea62, local5_3_mf4952b4a501bea62.getToken());
      }

      return local5_3_mf4952b4a501bea62;
   }

   public void deleteRealm(long arg0_m2d7af16acd2b3559) throws RealmsServiceException {
      String local3_1_m2d7af16acd2b3559 = this.url("worlds" + "/$WORLD_ID".replace("$WORLD_ID", String.valueOf(arg0_m2d7af16acd2b3559)));
      this.execute(Request.delete(local3_1_m2d7af16acd2b3559));
   }

   public boolean hasParentalConsent() throws RealmsServiceException {
      String local1_1_m327191011550751e = this.url("mco/available");
      String local2_2_m327191011550751e = this.execute(Request.get(local1_1_m327191011550751e));
      return Boolean.parseBoolean(local2_2_m327191011550751e);
   }

   public RealmsClient(String arg0_m3cdcb35eadefe48f, String arg1_m3cdcb35eadefe48f, Minecraft arg2_m3cdcb35eadefe48f) {
      this.sessionId = arg0_m3cdcb35eadefe48f;
      this.username = arg1_m3cdcb35eadefe48f;
      this.minecraft = arg2_m3cdcb35eadefe48f;
      com.mojang.realmsclient.client.RealmsClientConfig.setProxy(arg2_m3cdcb35eadefe48f.getProxy());
   }

   public Boolean trialAvailable() throws RealmsServiceException {
      String local1_1_me4b6f2c28562361c = this.url("trial");
      String local2_2_me4b6f2c28562361c = this.execute(Request.get(local1_1_me4b6f2c28562361c));
      return Boolean.valueOf(local2_2_me4b6f2c28562361c);
   }

   public void update(long arg0_m1d5c8bc8818297d4, String arg1_m1d5c8bc8818297d4, String arg2_m1d5c8bc8818297d4) throws RealmsServiceException {
      com.mojang.realmsclient.dto.RealmsDescriptionDto local5_1_m1d5c8bc8818297d4 = new com.mojang.realmsclient.dto.RealmsDescriptionDto(arg1_m1d5c8bc8818297d4, arg2_m1d5c8bc8818297d4);
      String local6_2_m1d5c8bc8818297d4 = this.url("worlds" + "/$WORLD_ID".replace("$WORLD_ID", String.valueOf(arg0_m1d5c8bc8818297d4)));
      this.execute(Request.post(local6_2_m1d5c8bc8818297d4, GSON.toJson(local5_1_m1d5c8bc8818297d4)));
   }

   public RealmsServer getOwnRealm(long arg0_m069dba4b2dd16b92) throws RealmsServiceException {
      String local3_1_m069dba4b2dd16b92 = this.url("worlds" + "/$ID".replace("$ID", String.valueOf(arg0_m069dba4b2dd16b92)));
      String local4_2_m069dba4b2dd16b92 = this.execute(Request.get(local3_1_m069dba4b2dd16b92));
      return RealmsServer.parse(local4_2_m069dba4b2dd16b92);
   }

   public List<RealmsServer> listSnapshotEligibleRealms() throws RealmsServiceException {
      String local1_1_m00d005e1cfd33f24 = this.url("worlds/listPrereleaseEligibleWorlds");
      String local2_2_m00d005e1cfd33f24 = this.execute(Request.get(local1_1_m00d005e1cfd33f24));
      return com.mojang.realmsclient.dto.RealmsServerList.parse(local2_2_m00d005e1cfd33f24).servers;
   }

   public void restoreWorld(long arg0_mb836895d974335a0, String arg1_mb836895d974335a0) throws RealmsServiceException {
      String local4_1_mb836895d974335a0 = this.url(
         "worlds" + "/$WORLD_ID/backups".replace("$WORLD_ID", String.valueOf(arg0_mb836895d974335a0)), "backupId=" + arg1_mb836895d974335a0
      );
      this.execute(Request.put(local4_1_mb836895d974335a0, "", 40000, 600000));
   }

   public Boolean resetWorldWithTemplate(long arg0_md93e0202b58a1341, String arg1_md93e0202b58a1341) throws RealmsServiceException {
      com.mojang.realmsclient.dto.RealmsWorldResetDto local4_1_md93e0202b58a1341 = new com.mojang.realmsclient.dto.RealmsWorldResetDto(null, Long.valueOf(arg1_md93e0202b58a1341), -1, false, Set.of());
      String local5_2_md93e0202b58a1341 = this.url("worlds" + "/$WORLD_ID/reset".replace("$WORLD_ID", String.valueOf(arg0_md93e0202b58a1341)));
      String local6_3_md93e0202b58a1341 = this.execute(Request.post(local5_2_md93e0202b58a1341, GSON.toJson(local4_1_md93e0202b58a1341), 30000, 80000));
      return Boolean.valueOf(local6_3_md93e0202b58a1341);
   }

   private static JsonArray uuidListToJsonArray(List<UUID> arg0_m8cbcd8d8bf90fe1b) {
      JsonArray local1_1_m8cbcd8d8bf90fe1b = new JsonArray();

      for (UUID local3_3_m8cbcd8d8bf90fe1b : arg0_m8cbcd8d8bf90fe1b) {
         if (local3_3_m8cbcd8d8bf90fe1b != null) {
            local1_1_m8cbcd8d8bf90fe1b.add(local3_3_m8cbcd8d8bf90fe1b.toString());
         }
      }

      return local1_1_m8cbcd8d8bf90fe1b;
   }

   public Boolean close(long arg0_m0b0acd0dfb499f76) throws RealmsServiceException {
      String local3_1_m0b0acd0dfb499f76 = this.url("worlds" + "/$WORLD_ID/close".replace("$WORLD_ID", String.valueOf(arg0_m0b0acd0dfb499f76)));
      String local4_2_m0b0acd0dfb499f76 = this.execute(Request.put(local3_1_m0b0acd0dfb499f76, ""));
      return Boolean.valueOf(local4_2_m0b0acd0dfb499f76);
   }

   public static RealmsClient create(Minecraft arg0_mfaf4a87590685e3c) {
      String local1_1_mfaf4a87590685e3c = arg0_mfaf4a87590685e3c.getUser().getName();
      String local2_2_mfaf4a87590685e3c = arg0_mfaf4a87590685e3c.getUser().getSessionId();
      return new RealmsClient(local2_2_mfaf4a87590685e3c, local1_1_mfaf4a87590685e3c, arg0_mfaf4a87590685e3c);
   }

   public Subscription subscriptionFor(long arg0_md3911e5f1254f0b0) throws RealmsServiceException {
      String local3_1_md3911e5f1254f0b0 = this.url("subscriptions" + "/$WORLD_ID".replace("$WORLD_ID", String.valueOf(arg0_md3911e5f1254f0b0)));
      String local4_2_md3911e5f1254f0b0 = this.execute(Request.get(local3_1_md3911e5f1254f0b0));
      return Subscription.parse(local4_2_md3911e5f1254f0b0);
   }

   private String execute(Request<?> arg0_m46901aca09c2ce3f) throws RealmsServiceException {
      arg0_m46901aca09c2ce3f.cookie("sid", this.sessionId);
      arg0_m46901aca09c2ce3f.cookie("user", this.username);
      arg0_m46901aca09c2ce3f.cookie("version", SharedConstants.getCurrentVersion().getName());
      arg0_m46901aca09c2ce3f.addSnapshotHeader(RealmsMainScreen.isSnapshot());

      try {
         int local2_2_m46901aca09c2ce3f = arg0_m46901aca09c2ce3f.responseCode();
         if (local2_2_m46901aca09c2ce3f != 503 && local2_2_m46901aca09c2ce3f != 277) {
            String local3_3_m46901aca09c2ce3f = arg0_m46901aca09c2ce3f.text();
            if (local2_2_m46901aca09c2ce3f >= 200 && local2_2_m46901aca09c2ce3f < 300) {
               return local3_3_m46901aca09c2ce3f;
            } else if (local2_2_m46901aca09c2ce3f == 401) {
               String local4_6_m46901aca09c2ce3f = arg0_m46901aca09c2ce3f.getHeader("WWW-Authenticate");
               LOGGER.info("Could not authorize you against Realms server: {}", local4_6_m46901aca09c2ce3f);
               throw new RealmsServiceException(new RealmsError.AuthenticationError(local4_6_m46901aca09c2ce3f));
            } else {
               RealmsError local4_8_m46901aca09c2ce3f = RealmsError.parse(local2_2_m46901aca09c2ce3f, local3_3_m46901aca09c2ce3f);
               throw new RealmsServiceException(local4_8_m46901aca09c2ce3f);
            }
         } else {
            int local3_10_m46901aca09c2ce3f = arg0_m46901aca09c2ce3f.getRetryAfterHeader();
            throw new com.mojang.realmsclient.exception.RetryCallException(local3_10_m46901aca09c2ce3f, local2_2_m46901aca09c2ce3f);
         }
      } catch (com.mojang.realmsclient.exception.RealmsHttpException local2_12_m46901aca09c2ce3f) {
         throw new RealmsServiceException(RealmsError.CustomError.connectivityError(local2_12_m46901aca09c2ce3f));
      }
   }

   public static RealmsClient create() {
      Minecraft local0_0_m2a426d6ba4db798f = Minecraft.getInstance();
      return create(local0_0_m2a426d6ba4db798f);
   }

   public void acceptInvitation(String arg0_m9a3ae75f4508863c) throws RealmsServiceException {
      String local2_1_m9a3ae75f4508863c = this.url("invites" + "/accept/$INVITATION_ID".replace("$INVITATION_ID", arg0_m9a3ae75f4508863c));
      this.execute(Request.put(local2_1_m9a3ae75f4508863c, ""));
   }

   public Boolean open(long arg0_mfe5ec034079be3f9) throws RealmsServiceException {
      String local3_1_mfe5ec034079be3f9 = this.url("worlds" + "/$WORLD_ID/open".replace("$WORLD_ID", String.valueOf(arg0_mfe5ec034079be3f9)));
      String local4_2_mfe5ec034079be3f9 = this.execute(Request.put(local3_1_mfe5ec034079be3f9, ""));
      return Boolean.valueOf(local4_2_mfe5ec034079be3f9);
   }

   public RealmsServer createSnapshotRealm(Long arg0_mcc4c19b09ff64282) throws RealmsServiceException {
      String local2_1_mcc4c19b09ff64282 = String.valueOf(arg0_mcc4c19b09ff64282);
      String local3_2_mcc4c19b09ff64282 = this.url("worlds" + "/$PARENT_WORLD_ID/createPrereleaseRealm".replace("$PARENT_WORLD_ID", local2_1_mcc4c19b09ff64282));
      return RealmsServer.parse(this.execute(Request.post(local3_2_mcc4c19b09ff64282, local2_1_mcc4c19b09ff64282)));
   }

   public void agreeToTos() throws RealmsServiceException {
      String local1_1_mcd8ca37ce29198c7 = this.url("mco/tos/agreed");
      this.execute(Request.post(local1_1_mcd8ca37ce29198c7, ""));
   }

   public com.mojang.realmsclient.dto.Ops op(long arg0_m2073b6c6e434cec7, UUID arg1_m2073b6c6e434cec7) throws RealmsServiceException {
      String local4_1_m2073b6c6e434cec7 = "/$WORLD_ID/$PROFILE_UUID"
         .replace("$WORLD_ID", String.valueOf(arg0_m2073b6c6e434cec7))
         .replace("$PROFILE_UUID", UndashedUuid.toString(arg1_m2073b6c6e434cec7));
      String local5_2_m2073b6c6e434cec7 = this.url("ops" + local4_1_m2073b6c6e434cec7);
      return com.mojang.realmsclient.dto.Ops.parse(this.execute(Request.post(local5_2_m2073b6c6e434cec7, "")));
   }

   public com.mojang.realmsclient.dto.BackupList backupsFor(long arg0_m1720e2c00fc64f37) throws RealmsServiceException {
      String local3_1_m1720e2c00fc64f37 = this.url("worlds" + "/$WORLD_ID/backups".replace("$WORLD_ID", String.valueOf(arg0_m1720e2c00fc64f37)));
      String local4_2_m1720e2c00fc64f37 = this.execute(Request.get(local3_1_m1720e2c00fc64f37));
      return com.mojang.realmsclient.dto.BackupList.parse(local4_2_m1720e2c00fc64f37);
   }

   public RealmsClient.CompatibleVersionResponse clientCompatible() throws RealmsServiceException {
      String local1_1_m787ad6d53f761f55 = this.url("mco/client/compatible");
      String local2_2_m787ad6d53f761f55 = this.execute(Request.get(local1_1_m787ad6d53f761f55));

      try {
         return RealmsClient.CompatibleVersionResponse.valueOf(local2_2_m787ad6d53f761f55);
      } catch (IllegalArgumentException local3_5_m787ad6d53f761f55) {
         throw new RealmsServiceException(RealmsError.CustomError.unknownCompatibilityResponse(local2_2_m787ad6d53f761f55));
      }
   }

   public void rejectInvitation(String arg0_me27d0bfee4ff4ddc) throws RealmsServiceException {
      String local2_1_me27d0bfee4ff4ddc = this.url("invites" + "/reject/$INVITATION_ID".replace("$INVITATION_ID", arg0_me27d0bfee4ff4ddc));
      this.execute(Request.put(local2_1_me27d0bfee4ff4ddc, ""));
   }

   public ServerActivityList getActivity(long arg0_m96b0d9854ff41638) throws RealmsServiceException {
      String local3_1_m96b0d9854ff41638 = this.url("activities" + "/$WORLD_ID".replace("$WORLD_ID", String.valueOf(arg0_m96b0d9854ff41638)));
      String local4_2_m96b0d9854ff41638 = this.execute(Request.get(local3_1_m96b0d9854ff41638));
      return ServerActivityList.parse(local4_2_m96b0d9854ff41638);
   }

   private String url(String arg0_m5ded1dfd38213f0f, @Nullable String arg1_m5ded1dfd38213f0f) {
      try {
         return new URI(ENVIRONMENT.protocol, ENVIRONMENT.baseUrl, "/" + arg0_m5ded1dfd38213f0f, arg1_m5ded1dfd38213f0f, null).toASCIIString();
      } catch (URISyntaxException local3_3_m5ded1dfd38213f0f) {
         throw new IllegalArgumentException(arg0_m5ded1dfd38213f0f, local3_3_m5ded1dfd38213f0f);
      }
   }

   private boolean isBlocked(PendingInvite arg0_maa4cea0d1044d5ae) {
      return this.minecraft.getPlayerSocialManager().isBlocked(arg0_maa4cea0d1044d5ae.realmOwnerUuid);
   }

   public void updateSlot(long arg0_m082772f8d1b80973, int arg1_m082772f8d1b80973, RealmsWorldOptions arg2_m082772f8d1b80973) throws RealmsServiceException {
      String local5_1_m082772f8d1b80973 = this.url(
         "worlds"
            + "/$WORLD_ID/slot/$SLOT_ID"
               .replace("$WORLD_ID", String.valueOf(arg0_m082772f8d1b80973))
               .replace("$SLOT_ID", String.valueOf(arg1_m082772f8d1b80973))
      );
      String local6_2_m082772f8d1b80973 = arg2_m082772f8d1b80973.toJson();
      this.execute(Request.post(local5_1_m082772f8d1b80973, local6_2_m082772f8d1b80973));
   }

   public RealmsServerPlayerLists getLiveStats() throws RealmsServiceException {
      String local1_1_maf32c035219704e3 = this.url("activities/liveplayerlist");
      String local2_2_maf32c035219704e3 = this.execute(Request.get(local1_1_maf32c035219704e3));
      return RealmsServerPlayerLists.parse(local2_2_maf32c035219704e3);
   }

   public com.mojang.realmsclient.dto.Ops deop(long arg0_m3d3085358825974d, UUID arg1_m3d3085358825974d) throws RealmsServiceException {
      String local4_1_m3d3085358825974d = "/$WORLD_ID/$PROFILE_UUID"
         .replace("$WORLD_ID", String.valueOf(arg0_m3d3085358825974d))
         .replace("$PROFILE_UUID", UndashedUuid.toString(arg1_m3d3085358825974d));
      String local5_2_m3d3085358825974d = this.url("ops" + local4_1_m3d3085358825974d);
      return com.mojang.realmsclient.dto.Ops.parse(this.execute(Request.delete(local5_2_m3d3085358825974d)));
   }

   public WorldDownload requestDownloadInfo(long arg0_m778eec9472cd5dc4, int arg1_m778eec9472cd5dc4) throws RealmsServiceException {
      String local4_1_m778eec9472cd5dc4 = this.url(
         "worlds"
            + "/$WORLD_ID/slot/$SLOT_ID/download"
               .replace("$WORLD_ID", String.valueOf(arg0_m778eec9472cd5dc4))
               .replace("$SLOT_ID", String.valueOf(arg1_m778eec9472cd5dc4))
      );
      String local5_2_m778eec9472cd5dc4 = this.execute(Request.get(local4_1_m778eec9472cd5dc4));
      return WorldDownload.parse(local5_2_m778eec9472cd5dc4);
   }

   public void notificationsSeen(List<UUID> arg0_me923dc0213de1521) throws RealmsServiceException {
      String local2_1_me923dc0213de1521 = this.url("notifications/seen");
      this.execute(Request.post(local2_1_me923dc0213de1521, GSON.toJson(uuidListToJsonArray(arg0_me923dc0213de1521))));
   }

   public List<RealmsNotification> getNotifications() throws RealmsServiceException {
      String local1_1_mb93726dd47caf5c0 = this.url("notifications");
      String local2_2_mb93726dd47caf5c0 = this.execute(Request.get(local1_1_mb93726dd47caf5c0));
      return RealmsNotification.parseList(local2_2_mb93726dd47caf5c0);
   }

   public com.mojang.realmsclient.dto.PendingInvitesList pendingInvites() throws RealmsServiceException {
      String local1_1_m6ab657470c933982 = this.url("invites/pending");
      String local2_2_m6ab657470c933982 = this.execute(Request.get(local1_1_m6ab657470c933982));
      com.mojang.realmsclient.dto.PendingInvitesList local3_3_m6ab657470c933982 = com.mojang.realmsclient.dto.PendingInvitesList.parse(local2_2_m6ab657470c933982);
      local3_3_m6ab657470c933982.pendingInvites.removeIf(this::isBlocked);
      return local3_3_m6ab657470c933982;
   }

   private String url(String arg0_me82b615c2df9b29c) {
      return this.url(arg0_me82b615c2df9b29c, null);
   }

   public WorldTemplatePaginatedList fetchWorldTemplates(int arg0_m0177f02884445c7f, int arg1_m0177f02884445c7f, RealmsServer.WorldType arg2_m0177f02884445c7f) throws RealmsServiceException {
      String local4_1_m0177f02884445c7f = this.url(
         "worlds" + "/templates/$WORLD_TYPE".replace("$WORLD_TYPE", arg2_m0177f02884445c7f.toString()),
         String.format(Locale.ROOT, "page=%d&pageSize=%d", arg0_m0177f02884445c7f, arg1_m0177f02884445c7f)
      );
      String local5_2_m0177f02884445c7f = this.execute(Request.get(local4_1_m0177f02884445c7f));
      return WorldTemplatePaginatedList.parse(local5_2_m0177f02884445c7f);
   }

   public void notificationsDismiss(List<UUID> arg0_mf449c7a5f06de62e) throws RealmsServiceException {
      String local2_1_mf449c7a5f06de62e = this.url("notifications/dismiss");
      this.execute(Request.post(local2_1_mf449c7a5f06de62e, GSON.toJson(uuidListToJsonArray(arg0_mf449c7a5f06de62e))));
   }

   public com.mojang.realmsclient.dto.RealmsServerList listRealms() throws RealmsServiceException {
      String local1_1_mcbdac4e61365482a = this.url("worlds");
      if (RealmsMainScreen.isSnapshot()) {
         local1_1_mcbdac4e61365482a = local1_1_mcbdac4e61365482a + "/listUserWorldsOfType/any";
      }

      String local2_3_mcbdac4e61365482a = this.execute(Request.get(local1_1_mcbdac4e61365482a));
      return com.mojang.realmsclient.dto.RealmsServerList.parse(local2_3_mcbdac4e61365482a);
   }

   public RealmsServer invite(long arg0_m762e1db07990f219, String arg1_m762e1db07990f219) throws RealmsServiceException {
      com.mojang.realmsclient.dto.PlayerInfo local4_1_m762e1db07990f219 = new com.mojang.realmsclient.dto.PlayerInfo();
      local4_1_m762e1db07990f219.setName(arg1_m762e1db07990f219);
      String local5_2_m762e1db07990f219 = this.url("invites" + "/$WORLD_ID".replace("$WORLD_ID", String.valueOf(arg0_m762e1db07990f219)));
      String local6_3_m762e1db07990f219 = this.execute(Request.post(local5_2_m762e1db07990f219, GSON.toJson(local4_1_m762e1db07990f219)));
      return RealmsServer.parse(local6_3_m762e1db07990f219);
   }

   public RealmsNews getNews() throws RealmsServiceException {
      String local1_1_mcddb650b6d865375 = this.url("mco/v1/news");
      String local2_2_mcddb650b6d865375 = this.execute(Request.get(local1_1_mcddb650b6d865375, 5000, 10000));
      return RealmsNews.parse(local2_2_mcddb650b6d865375);
   }

   public void sendPingResults(com.mojang.realmsclient.dto.PingResult arg0_mcfdd62d511522d08) throws RealmsServiceException {
      String local2_1_mcfdd62d511522d08 = this.url("regions/ping/stat");
      this.execute(Request.post(local2_1_mcfdd62d511522d08, GSON.toJson(arg0_mcfdd62d511522d08)));
   }

   public Boolean putIntoMinigameMode(long arg0_m8b18bf3505bde47f, String arg1_m8b18bf3505bde47f) throws RealmsServiceException {
      String local4_1_m8b18bf3505bde47f = "/minigames/$MINIGAME_ID/$WORLD_ID"
         .replace("$MINIGAME_ID", arg1_m8b18bf3505bde47f)
         .replace("$WORLD_ID", String.valueOf(arg0_m8b18bf3505bde47f));
      String local5_2_m8b18bf3505bde47f = this.url("worlds" + local4_1_m8b18bf3505bde47f);
      return Boolean.valueOf(this.execute(Request.put(local5_2_m8b18bf3505bde47f, "")));
   }

   public RealmsServerAddress join(long arg0_m969130e22923b595) throws RealmsServiceException {
      String local3_1_m969130e22923b595 = this.url("worlds" + "/v1/$ID/join/pc".replace("$ID", arg0_m969130e22923b595 + ""));
      String local4_2_m969130e22923b595 = this.execute(Request.get(local3_1_m969130e22923b595, 5000, 30000));
      return RealmsServerAddress.parse(local4_2_m969130e22923b595);
   }

   @OnlyIn(Dist.CLIENT)
   public enum CompatibleVersionResponse {
      COMPATIBLE,
      OUTDATED,
      OTHER;
   }

   @OnlyIn(Dist.CLIENT)
   public enum Environment {
      PRODUCTION("pc.realms.minecraft.net", "https"),
      STAGE("pc-stage.realms.minecraft.net", "https"),
      LOCAL("localhost:8080", "http");

      public final String baseUrl;
      public final String protocol;

      Environment(String arg2_m2e6addb47e4d2da6, String arg3_m2e6addb47e4d2da6) {
         this.baseUrl = arg2_m2e6addb47e4d2da6;
         this.protocol = arg3_m2e6addb47e4d2da6;
      }

      public static Optional<RealmsClient.Environment> byName(String arg0_mf4af835c4b8cfcc9) {
         String local1_1_mf4af835c4b8cfcc9 = arg0_mf4af835c4b8cfcc9.toLowerCase(Locale.ROOT);

         return switch (local1_1_mf4af835c4b8cfcc9) {
            case "production" -> Optional.of(PRODUCTION);
            case "local" -> Optional.of(LOCAL);
            case "stage", "staging" -> Optional.of(STAGE);
            default -> Optional.empty();
         };
      }
   }
}
