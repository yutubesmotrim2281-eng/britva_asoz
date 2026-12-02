package net.minecraft.client.multiplayer;

import com.google.common.base.Suppliers;
import com.mojang.authlib.GameProfile;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.client.resources.SkinManager;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.RemoteChatSession;
import net.minecraft.network.chat.SignedMessageValidator;
import net.minecraft.world.entity.player.ProfilePublicKey;
import net.minecraft.world.level.GameType;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class PlayerInfo {
   private final GameProfile profile;
   private final Supplier<PlayerSkin> skinLookup;
   private GameType gameMode = GameType.DEFAULT_MODE;
   private int latency;
   @Nullable
   private Component tabListDisplayName;
   private boolean showHat = true;
   @Nullable
   private RemoteChatSession chatSession;
   private SignedMessageValidator messageValidator;
   private int tabListOrder;

   public void setTabListOrder(int arg0_m09d3c303766d0646) {
      this.tabListOrder = arg0_m09d3c303766d0646;
   }

   public boolean showHat() {
      return this.showHat;
   }

   private static SignedMessageValidator fallbackMessageValidator(boolean arg0_m596b35bf93644c32) {
      return arg0_m596b35bf93644c32 ? SignedMessageValidator.REJECT_ALL : SignedMessageValidator.ACCEPT_UNSIGNED;
   }

   protected void setGameMode(GameType arg0_me839c67b97648088) {
      this.gameMode = arg0_me839c67b97648088;
   }

   public GameType getGameMode() {
      return this.gameMode;
   }

   @Nullable
   public Component getTabListDisplayName() {
      return this.tabListDisplayName;
   }

   protected void setLatency(int arg0_m983a7fbf827eb4fe) {
      this.latency = arg0_m983a7fbf827eb4fe;
   }

   @Nullable
   public RemoteChatSession getChatSession() {
      return this.chatSession;
   }

   protected void clearChatSession(boolean arg0_mb048cdb2fd877adc) {
      this.chatSession = null;
      this.messageValidator = fallbackMessageValidator(arg0_mb048cdb2fd877adc);
   }

   @Nullable
   public PlayerTeam getTeam() {
      return Minecraft.getInstance().level.getScoreboard().getPlayersTeam(this.getProfile().getName());
   }

   public SignedMessageValidator getMessageValidator() {
      return this.messageValidator;
   }

   public int getTabListOrder() {
      return this.tabListOrder;
   }

   public void setTabListDisplayName(@Nullable Component arg0_mbf148d93f86a5f4b) {
      this.tabListDisplayName = arg0_mbf148d93f86a5f4b;
   }

   public int getLatency() {
      return this.latency;
   }

   public PlayerInfo(GameProfile arg0_m46d82b21c818aefc, boolean arg1_m46d82b21c818aefc) {
      this.profile = arg0_m46d82b21c818aefc;
      this.messageValidator = fallbackMessageValidator(arg1_m46d82b21c818aefc);
      Supplier<Supplier<PlayerSkin>> local3_1_m46d82b21c818aefc = Suppliers.memoize(() -> createSkinLookup(arg0_m46d82b21c818aefc));
      this.skinLookup = () -> local3_1_m46d82b21c818aefc.get().get();
   }

   public void setShowHat(boolean arg0_mac8f4059e1dcb4f1) {
      this.showHat = arg0_mac8f4059e1dcb4f1;
   }

   public boolean hasVerifiableChat() {
      return this.chatSession != null;
   }

   protected void setChatSession(RemoteChatSession arg0_m0f09e464dbcb6eb7) {
      this.chatSession = arg0_m0f09e464dbcb6eb7;
      this.messageValidator = arg0_m0f09e464dbcb6eb7.createMessageValidator(ProfilePublicKey.EXPIRY_GRACE_PERIOD);
   }

   public GameProfile getProfile() {
      return this.profile;
   }

   public PlayerSkin getSkin() {
      return this.skinLookup.get();
   }

   private static Supplier<PlayerSkin> createSkinLookup(GameProfile arg0_m9cb5052c4258a57a) {
      Minecraft local1_1_m9cb5052c4258a57a = Minecraft.getInstance();
      SkinManager local2_2_m9cb5052c4258a57a = local1_1_m9cb5052c4258a57a.getSkinManager();
      CompletableFuture<Optional<PlayerSkin>> local3_3_m9cb5052c4258a57a = local2_2_m9cb5052c4258a57a.getOrLoad(arg0_m9cb5052c4258a57a);
      boolean local4_6_m9cb5052c4258a57a = !local1_1_m9cb5052c4258a57a.isLocalPlayer(arg0_m9cb5052c4258a57a.getId());
      PlayerSkin local5_7_m9cb5052c4258a57a = DefaultPlayerSkin.get(arg0_m9cb5052c4258a57a);
      return () -> {
         PlayerSkin local3_1_m166d95cd8224501d = local3_3_m9cb5052c4258a57a.getNow(Optional.empty()).orElse(local5_7_m9cb5052c4258a57a);
         return local4_6_m9cb5052c4258a57a && !local3_1_m166d95cd8224501d.secure() ? local5_7_m9cb5052c4258a57a : local3_1_m166d95cd8224501d;
      };
   }
}
