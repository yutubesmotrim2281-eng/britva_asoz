package net.minecraft.client.gui.screens.multiplayer;

import com.google.common.collect.Lists;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.logging.LogUtils;
import java.net.UnknownHostException;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.ThreadPoolExecutor;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.SharedConstants;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.screens.FaviconTexture;
import net.minecraft.client.gui.screens.LoadingDotsText;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.ServerList;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.server.LanServer;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;
import net.minecraft.DefaultUncaughtExceptionHandler;

@OnlyIn(Dist.CLIENT)
public class ServerSelectionList extends ObjectSelectionList<ServerSelectionList.Entry> {
   static final ResourceLocation INCOMPATIBLE_SPRITE = ResourceLocation.withDefaultNamespace("server_list/incompatible");
   static final ResourceLocation UNREACHABLE_SPRITE = ResourceLocation.withDefaultNamespace("server_list/unreachable");
   static final ResourceLocation PING_1_SPRITE = ResourceLocation.withDefaultNamespace("server_list/ping_1");
   static final ResourceLocation PING_2_SPRITE = ResourceLocation.withDefaultNamespace("server_list/ping_2");
   static final ResourceLocation PING_3_SPRITE = ResourceLocation.withDefaultNamespace("server_list/ping_3");
   static final ResourceLocation PING_4_SPRITE = ResourceLocation.withDefaultNamespace("server_list/ping_4");
   static final ResourceLocation PING_5_SPRITE = ResourceLocation.withDefaultNamespace("server_list/ping_5");
   static final ResourceLocation PINGING_1_SPRITE = ResourceLocation.withDefaultNamespace("server_list/pinging_1");
   static final ResourceLocation PINGING_2_SPRITE = ResourceLocation.withDefaultNamespace("server_list/pinging_2");
   static final ResourceLocation PINGING_3_SPRITE = ResourceLocation.withDefaultNamespace("server_list/pinging_3");
   static final ResourceLocation PINGING_4_SPRITE = ResourceLocation.withDefaultNamespace("server_list/pinging_4");
   static final ResourceLocation PINGING_5_SPRITE = ResourceLocation.withDefaultNamespace("server_list/pinging_5");
   static final ResourceLocation JOIN_HIGHLIGHTED_SPRITE = ResourceLocation.withDefaultNamespace("server_list/join_highlighted");
   static final ResourceLocation JOIN_SPRITE = ResourceLocation.withDefaultNamespace("server_list/join");
   static final ResourceLocation MOVE_UP_HIGHLIGHTED_SPRITE = ResourceLocation.withDefaultNamespace("server_list/move_up_highlighted");
   static final ResourceLocation MOVE_UP_SPRITE = ResourceLocation.withDefaultNamespace("server_list/move_up");
   static final ResourceLocation MOVE_DOWN_HIGHLIGHTED_SPRITE = ResourceLocation.withDefaultNamespace("server_list/move_down_highlighted");
   static final ResourceLocation MOVE_DOWN_SPRITE = ResourceLocation.withDefaultNamespace("server_list/move_down");
   static final Logger LOGGER = LogUtils.getLogger();
   static final ThreadPoolExecutor THREAD_POOL = new ScheduledThreadPoolExecutor(
      5, new ThreadFactoryBuilder().setNameFormat("Server Pinger #%d").setDaemon(true).setUncaughtExceptionHandler(new net.minecraft.DefaultUncaughtExceptionHandler(LOGGER)).build()
   );
   static final Component SCANNING_LABEL = Component.translatable("lanServer.scanning");
   static final Component CANT_RESOLVE_TEXT = Component.translatable("multiplayer.status.cannot_resolve").withColor(-65536);
   static final Component CANT_CONNECT_TEXT = Component.translatable("multiplayer.status.cannot_connect").withColor(-65536);
   static final Component INCOMPATIBLE_STATUS = Component.translatable("multiplayer.status.incompatible");
   static final Component NO_CONNECTION_STATUS = Component.translatable("multiplayer.status.no_connection");
   static final Component PINGING_STATUS = Component.translatable("multiplayer.status.pinging");
   static final Component ONLINE_STATUS = Component.translatable("multiplayer.status.online");
   private final JoinMultiplayerScreen screen;
   private final List<ServerSelectionList.OnlineServerEntry> onlineServers = Lists.newArrayList();
   private final ServerSelectionList.Entry lanHeader = new ServerSelectionList.LANHeader();
   private final List<ServerSelectionList.NetworkServerEntry> networkServers = Lists.newArrayList();

   @Override
   public int getRowWidth() {
      return 305;
   }

   public ServerSelectionList(
      JoinMultiplayerScreen arg0_m8aecd58ed9ddd771,
      Minecraft arg1_m8aecd58ed9ddd771,
      int arg2_m8aecd58ed9ddd771,
      int arg3_m8aecd58ed9ddd771,
      int arg4_m8aecd58ed9ddd771,
      int arg5_m8aecd58ed9ddd771
   ) {
      super(arg1_m8aecd58ed9ddd771, arg2_m8aecd58ed9ddd771, arg3_m8aecd58ed9ddd771, arg4_m8aecd58ed9ddd771, arg5_m8aecd58ed9ddd771);
      this.screen = arg0_m8aecd58ed9ddd771;
   }

   private void refreshEntries() {
      this.clearEntries();
      this.onlineServers.forEach(arg0_m9700a4c87ded2948 -> this.addEntry(arg0_m9700a4c87ded2948));
      this.addEntry(this.lanHeader);
      this.networkServers.forEach(arg0_m3a143605b9218b0a -> this.addEntry(arg0_m3a143605b9218b0a));
   }

   public void updateNetworkServers(List<LanServer> arg0_m0757c835f33e126f) {
      int local2_1_m0757c835f33e126f = arg0_m0757c835f33e126f.size() - this.networkServers.size();
      this.networkServers.clear();

      for (LanServer local4_3_m0757c835f33e126f : arg0_m0757c835f33e126f) {
         this.networkServers.add(new ServerSelectionList.NetworkServerEntry(this.screen, local4_3_m0757c835f33e126f));
      }

      this.refreshEntries();

      for (int local3_6_m0757c835f33e126f = this.networkServers.size() - local2_1_m0757c835f33e126f;
         local3_6_m0757c835f33e126f < this.networkServers.size();
         local3_6_m0757c835f33e126f++
      ) {
         ServerSelectionList.NetworkServerEntry local4_7_m0757c835f33e126f = this.networkServers.get(local3_6_m0757c835f33e126f);
         int local5_8_m0757c835f33e126f = local3_6_m0757c835f33e126f - this.networkServers.size() + this.children().size();
         int local6_9_m0757c835f33e126f = this.getRowTop(local5_8_m0757c835f33e126f);
         int local7_10_m0757c835f33e126f = this.getRowBottom(local5_8_m0757c835f33e126f);
         if (local7_10_m0757c835f33e126f >= this.getY() && local6_9_m0757c835f33e126f <= this.getBottom()) {
            this.minecraft.getNarrator().say(Component.translatable("multiplayer.lan.server_found", local4_7_m0757c835f33e126f.getServerNarration()));
         }
      }
   }

   public void updateOnlineServers(ServerList arg0_mc7413be2376ec53a) {
      this.onlineServers.clear();

      for (int local2_1_mc7413be2376ec53a = 0; local2_1_mc7413be2376ec53a < arg0_mc7413be2376ec53a.size(); local2_1_mc7413be2376ec53a++) {
         this.onlineServers.add(new ServerSelectionList.OnlineServerEntry(this.screen, arg0_mc7413be2376ec53a.get(local2_1_mc7413be2376ec53a)));
      }

      this.refreshEntries();
   }

   public void setSelected(@Nullable ServerSelectionList.Entry arg0_m145fde1bda011af6) {
      super.setSelected(arg0_m145fde1bda011af6);
      this.screen.onSelectedChange();
   }

   @Override
   public boolean keyPressed(int arg0_mdfdc9e8e75be5bb5, int arg1_mdfdc9e8e75be5bb5, int arg2_mdfdc9e8e75be5bb5) {
      ServerSelectionList.Entry local4_1_mdfdc9e8e75be5bb5 = this.getSelected();
      return local4_1_mdfdc9e8e75be5bb5 != null
            && local4_1_mdfdc9e8e75be5bb5.keyPressed(arg0_mdfdc9e8e75be5bb5, arg1_mdfdc9e8e75be5bb5, arg2_mdfdc9e8e75be5bb5)
         || super.keyPressed(arg0_mdfdc9e8e75be5bb5, arg1_mdfdc9e8e75be5bb5, arg2_mdfdc9e8e75be5bb5);
   }

   public void removed() {
   }

   @OnlyIn(Dist.CLIENT)
   public abstract static class Entry extends ObjectSelectionList.Entry<ServerSelectionList.Entry> implements AutoCloseable {
      @Override
      public void close() {
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static class LANHeader extends ServerSelectionList.Entry {
      private final Minecraft minecraft = Minecraft.getInstance();

      @Override
      public Component getNarration() {
         return ServerSelectionList.SCANNING_LABEL;
      }

      @Override
      public void render(
         GuiGraphics arg0_m5447c38b171ae3ee,
         int arg1_m5447c38b171ae3ee,
         int arg2_m5447c38b171ae3ee,
         int arg3_m5447c38b171ae3ee,
         int arg4_m5447c38b171ae3ee,
         int arg5_m5447c38b171ae3ee,
         int arg6_m5447c38b171ae3ee,
         int arg7_m5447c38b171ae3ee,
         boolean arg8_m5447c38b171ae3ee,
         float arg9_m5447c38b171ae3ee
      ) {
         int local11_1_m5447c38b171ae3ee = arg2_m5447c38b171ae3ee + arg5_m5447c38b171ae3ee / 2 - 4;
         arg0_m5447c38b171ae3ee.drawString(
            this.minecraft.font,
            ServerSelectionList.SCANNING_LABEL,
            this.minecraft.screen.width / 2 - this.minecraft.font.width(ServerSelectionList.SCANNING_LABEL) / 2,
            local11_1_m5447c38b171ae3ee,
            -1
         );
         String local12_2_m5447c38b171ae3ee = LoadingDotsText.get(Util.getMillis());
         arg0_m5447c38b171ae3ee.drawString(
            this.minecraft.font,
            local12_2_m5447c38b171ae3ee,
            this.minecraft.screen.width / 2 - this.minecraft.font.width(local12_2_m5447c38b171ae3ee) / 2,
            local11_1_m5447c38b171ae3ee + 9,
            -8355712
         );
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static class NetworkServerEntry extends ServerSelectionList.Entry {
      private static final int ICON_WIDTH = 32;
      private static final Component LAN_SERVER_HEADER = Component.translatable("lanServer.title");
      private static final Component HIDDEN_ADDRESS_TEXT = Component.translatable("selectServer.hiddenAddress");
      private final JoinMultiplayerScreen screen;
      protected final Minecraft minecraft;
      protected final LanServer serverData;
      private long lastClickTime;

      @Override
      public void render(
         GuiGraphics arg0_m9b5d79782aea3619,
         int arg1_m9b5d79782aea3619,
         int arg2_m9b5d79782aea3619,
         int arg3_m9b5d79782aea3619,
         int arg4_m9b5d79782aea3619,
         int arg5_m9b5d79782aea3619,
         int arg6_m9b5d79782aea3619,
         int arg7_m9b5d79782aea3619,
         boolean arg8_m9b5d79782aea3619,
         float arg9_m9b5d79782aea3619
      ) {
         arg0_m9b5d79782aea3619.drawString(this.minecraft.font, LAN_SERVER_HEADER, arg3_m9b5d79782aea3619 + 32 + 3, arg2_m9b5d79782aea3619 + 1, -1);
         arg0_m9b5d79782aea3619.drawString(
            this.minecraft.font, this.serverData.getMotd(), arg3_m9b5d79782aea3619 + 32 + 3, arg2_m9b5d79782aea3619 + 12, -8355712
         );
         if (this.minecraft.options.hideServerAddress) {
            arg0_m9b5d79782aea3619.drawString(
               this.minecraft.font, HIDDEN_ADDRESS_TEXT, arg3_m9b5d79782aea3619 + 32 + 3, arg2_m9b5d79782aea3619 + 12 + 11, 3158064
            );
         } else {
            arg0_m9b5d79782aea3619.drawString(
               this.minecraft.font, this.serverData.getAddress(), arg3_m9b5d79782aea3619 + 32 + 3, arg2_m9b5d79782aea3619 + 12 + 11, 3158064
            );
         }
      }

      protected NetworkServerEntry(JoinMultiplayerScreen arg0_mf4d580c929129e52, LanServer arg1_mf4d580c929129e52) {
         this.screen = arg0_mf4d580c929129e52;
         this.serverData = arg1_mf4d580c929129e52;
         this.minecraft = Minecraft.getInstance();
      }

      @Override
      public boolean mouseClicked(double arg0_m7fd13c89659dea63, double arg1_m7fd13c89659dea63, int arg2_m7fd13c89659dea63) {
         this.screen.setSelected(this);
         if (Util.getMillis() - this.lastClickTime < 250L) {
            this.screen.joinSelectedServer();
         }

         this.lastClickTime = Util.getMillis();
         return super.mouseClicked(arg0_m7fd13c89659dea63, arg1_m7fd13c89659dea63, arg2_m7fd13c89659dea63);
      }

      @Override
      public Component getNarration() {
         return Component.translatable("narrator.select", this.getServerNarration());
      }

      public LanServer getServerData() {
         return this.serverData;
      }

      public Component getServerNarration() {
         return Component.empty().append(LAN_SERVER_HEADER).append(CommonComponents.SPACE).append(this.serverData.getMotd());
      }
   }

   @OnlyIn(Dist.CLIENT)
   public class OnlineServerEntry extends ServerSelectionList.Entry {
      private static final int ICON_WIDTH = 32;
      private static final int ICON_HEIGHT = 32;
      private static final int SPACING = 5;
      private static final int STATUS_ICON_WIDTH = 10;
      private static final int STATUS_ICON_HEIGHT = 8;
      private final JoinMultiplayerScreen screen;
      private final Minecraft minecraft;
      private final ServerData serverData;
      private final FaviconTexture icon;
      @Nullable
      private byte[] lastIconBytes;
      private long lastClickTime;
      @Nullable
      private List<Component> onlinePlayersTooltip;
      @Nullable
      private ResourceLocation statusIcon;
      @Nullable
      private Component statusIconTooltip;

      @Override
      public boolean keyPressed(int arg0_mf26aa987b2b18f36, int arg1_mf26aa987b2b18f36, int arg2_mf26aa987b2b18f36) {
         if (Screen.hasShiftDown()) {
            ServerSelectionList local4_1_mf26aa987b2b18f36 = this.screen.serverSelectionList;
            int local5_2_mf26aa987b2b18f36 = local4_1_mf26aa987b2b18f36.children().indexOf(this);
            if (local5_2_mf26aa987b2b18f36 == -1) {
               return true;
            }

            if (arg0_mf26aa987b2b18f36 == 264 && local5_2_mf26aa987b2b18f36 < this.screen.getServers().size() - 1
               || arg0_mf26aa987b2b18f36 == 265 && local5_2_mf26aa987b2b18f36 > 0) {
               this.swap(local5_2_mf26aa987b2b18f36, arg0_mf26aa987b2b18f36 == 264 ? local5_2_mf26aa987b2b18f36 + 1 : local5_2_mf26aa987b2b18f36 - 1);
               return true;
            }
         }

         return super.keyPressed(arg0_mf26aa987b2b18f36, arg1_mf26aa987b2b18f36, arg2_mf26aa987b2b18f36);
      }

      @Override
      public boolean mouseClicked(double arg0_m3af2f81aa477a7b9, double arg1_m3af2f81aa477a7b9, int arg2_m3af2f81aa477a7b9) {
         double local6_1_m3af2f81aa477a7b9 = arg0_m3af2f81aa477a7b9 - ServerSelectionList.this.getRowLeft();
         double local8_2_m3af2f81aa477a7b9 = arg1_m3af2f81aa477a7b9 - ServerSelectionList.this.getRowTop(ServerSelectionList.this.children().indexOf(this));
         if (local6_1_m3af2f81aa477a7b9 <= 32.0) {
            if (local6_1_m3af2f81aa477a7b9 < 32.0 && local6_1_m3af2f81aa477a7b9 > 16.0 && this.canJoin()) {
               this.screen.setSelected(this);
               this.screen.joinSelectedServer();
               return true;
            }

            int local10_4_m3af2f81aa477a7b9 = this.screen.serverSelectionList.children().indexOf(this);
            if (local6_1_m3af2f81aa477a7b9 < 16.0 && local8_2_m3af2f81aa477a7b9 < 16.0 && local10_4_m3af2f81aa477a7b9 > 0) {
               this.swap(local10_4_m3af2f81aa477a7b9, local10_4_m3af2f81aa477a7b9 - 1);
               return true;
            }

            if (local6_1_m3af2f81aa477a7b9 < 16.0 && local8_2_m3af2f81aa477a7b9 > 16.0 && local10_4_m3af2f81aa477a7b9 < this.screen.getServers().size() - 1) {
               this.swap(local10_4_m3af2f81aa477a7b9, local10_4_m3af2f81aa477a7b9 + 1);
               return true;
            }
         }

         this.screen.setSelected(this);
         if (Util.getMillis() - this.lastClickTime < 250L) {
            this.screen.joinSelectedServer();
         }

         this.lastClickTime = Util.getMillis();
         return super.mouseClicked(arg0_m3af2f81aa477a7b9, arg1_m3af2f81aa477a7b9, arg2_m3af2f81aa477a7b9);
      }

      public ServerData getServerData() {
         return this.serverData;
      }

      protected void drawIcon(
         GuiGraphics arg0_mb8c3889e760460de, int arg1_mb8c3889e760460de, int arg2_mb8c3889e760460de, ResourceLocation arg3_mb8c3889e760460de
      ) {
         arg0_mb8c3889e760460de.blit(
            RenderType::guiTextured, arg3_mb8c3889e760460de, arg1_mb8c3889e760460de, arg2_mb8c3889e760460de, 0.0F, 0.0F, 32, 32, 32, 32
         );
      }

      private void swap(int arg0_m474ed74ccdecabc2, int arg1_m474ed74ccdecabc2) {
         this.screen.getServers().swap(arg0_m474ed74ccdecabc2, arg1_m474ed74ccdecabc2);
         this.screen.serverSelectionList.updateOnlineServers(this.screen.getServers());
         ServerSelectionList.Entry local3_1_m474ed74ccdecabc2 = this.screen.serverSelectionList.children().get(arg1_m474ed74ccdecabc2);
         this.screen.serverSelectionList.setSelected(local3_1_m474ed74ccdecabc2);
         ServerSelectionList.this.ensureVisible(local3_1_m474ed74ccdecabc2);
      }

      private boolean canJoin() {
         return true;
      }

      @Override
      public void close() {
         this.icon.close();
      }

      private boolean uploadServerIcon(@Nullable byte[] arg0_m922ad93799bbfb7a) {
         if (arg0_m922ad93799bbfb7a == null) {
            this.icon.clear();
         } else {
            try {
               this.icon.upload(NativeImage.read(arg0_m922ad93799bbfb7a));
            } catch (Throwable local2_4_m922ad93799bbfb7a) {
               ServerSelectionList.LOGGER.error("Invalid icon for server {} ({})", this.serverData.name, this.serverData.ip, local2_4_m922ad93799bbfb7a);
               return false;
            }
         }

         return true;
      }

      public void updateServerList() {
         this.screen.getServers().save();
      }

      @Override
      public void render(
         GuiGraphics arg0_m4e00668eacd95b53,
         int arg1_m4e00668eacd95b53,
         int arg2_m4e00668eacd95b53,
         int arg3_m4e00668eacd95b53,
         int arg4_m4e00668eacd95b53,
         int arg5_m4e00668eacd95b53,
         int arg6_m4e00668eacd95b53,
         int arg7_m4e00668eacd95b53,
         boolean arg8_m4e00668eacd95b53,
         float arg9_m4e00668eacd95b53
      ) {
         if (this.serverData.state() == ServerData.State.INITIAL) {
            this.serverData.setState(ServerData.State.PINGING);
            this.serverData.motd = CommonComponents.EMPTY;
            this.serverData.status = CommonComponents.EMPTY;
            ServerSelectionList.THREAD_POOL
               .submit(
                  () -> {
                     try {
                        this.screen
                           .getPinger()
                           .pingServer(
                              this.serverData,
                              () -> this.minecraft.execute(this::updateServerList),
                              () -> {
                                 this.serverData
                                    .setState(
                                       this.serverData.protocol == SharedConstants.getCurrentVersion().getProtocolVersion()
                                          ? ServerData.State.SUCCESSFUL
                                          : ServerData.State.INCOMPATIBLE
                                    );
                                 this.minecraft.execute(this::refreshStatus);
                              }
                           );
                     } catch (UnknownHostException local1_3_me5d04a0331164073) {
                        this.serverData.setState(ServerData.State.UNREACHABLE);
                        this.serverData.motd = ServerSelectionList.CANT_RESOLVE_TEXT;
                        this.minecraft.execute(this::refreshStatus);
                     } catch (Exception local1_6_me5d04a0331164073) {
                        this.serverData.setState(ServerData.State.UNREACHABLE);
                        this.serverData.motd = ServerSelectionList.CANT_CONNECT_TEXT;
                        this.minecraft.execute(this::refreshStatus);
                     }
                  }
               );
         }

         arg0_m4e00668eacd95b53.drawString(this.minecraft.font, this.serverData.name, arg3_m4e00668eacd95b53 + 32 + 3, arg2_m4e00668eacd95b53 + 1, -1);
         List<FormattedCharSequence> local11_2_m4e00668eacd95b53 = this.minecraft.font.split(this.serverData.motd, arg4_m4e00668eacd95b53 - 32 - 2);

         for (int local12_3_m4e00668eacd95b53 = 0; local12_3_m4e00668eacd95b53 < Math.min(local11_2_m4e00668eacd95b53.size(), 2); local12_3_m4e00668eacd95b53++) {
            arg0_m4e00668eacd95b53.drawString(
               this.minecraft.font,
               local11_2_m4e00668eacd95b53.get(local12_3_m4e00668eacd95b53),
               arg3_m4e00668eacd95b53 + 32 + 3,
               arg2_m4e00668eacd95b53 + 12 + 9 * local12_3_m4e00668eacd95b53,
               -8355712
            );
         }

         this.drawIcon(arg0_m4e00668eacd95b53, arg3_m4e00668eacd95b53, arg2_m4e00668eacd95b53, this.icon.textureLocation());
         if (this.serverData.state() == ServerData.State.PINGING) {
            int local12_5_m4e00668eacd95b53 = (int)(Util.getMillis() / 100L + arg1_m4e00668eacd95b53 * 2 & 7L);
            if (local12_5_m4e00668eacd95b53 > 4) {
               local12_5_m4e00668eacd95b53 = 8 - local12_5_m4e00668eacd95b53;
            }
            this.statusIcon = switch (local12_5_m4e00668eacd95b53) {
               case 1 -> ServerSelectionList.PINGING_2_SPRITE;
               case 2 -> ServerSelectionList.PINGING_3_SPRITE;
               case 3 -> ServerSelectionList.PINGING_4_SPRITE;
               case 4 -> ServerSelectionList.PINGING_5_SPRITE;
               default -> ServerSelectionList.PINGING_1_SPRITE;
            };
         }

         int local12_14_m4e00668eacd95b53 = arg3_m4e00668eacd95b53 + arg4_m4e00668eacd95b53 - 10 - 5;
         if (this.statusIcon != null) {
            arg0_m4e00668eacd95b53.blitSprite(RenderType::guiTextured, this.statusIcon, local12_14_m4e00668eacd95b53, arg2_m4e00668eacd95b53, 10, 8);
         }

         byte[] local13_16_m4e00668eacd95b53 = this.serverData.getIconBytes();
         if (!Arrays.equals(local13_16_m4e00668eacd95b53, this.lastIconBytes)) {
            if (this.uploadServerIcon(local13_16_m4e00668eacd95b53)) {
               this.lastIconBytes = local13_16_m4e00668eacd95b53;
            } else {
               this.serverData.setIconBytes(null);
               this.updateServerList();
            }
         }

         Component local14_21_m4e00668eacd95b53 = this.serverData.state() == ServerData.State.INCOMPATIBLE
            ? this.serverData.version.copy().withStyle(ChatFormatting.RED)
            : this.serverData.status;
         int local15_22_m4e00668eacd95b53 = this.minecraft.font.width(local14_21_m4e00668eacd95b53);
         int local16_23_m4e00668eacd95b53 = local12_14_m4e00668eacd95b53 - local15_22_m4e00668eacd95b53 - 5;
         arg0_m4e00668eacd95b53.drawString(
            this.minecraft.font, local14_21_m4e00668eacd95b53, local16_23_m4e00668eacd95b53, arg2_m4e00668eacd95b53 + 1, -8355712
         );
         if (this.statusIconTooltip != null
            && arg6_m4e00668eacd95b53 >= local12_14_m4e00668eacd95b53
            && arg6_m4e00668eacd95b53 <= local12_14_m4e00668eacd95b53 + 10
            && arg7_m4e00668eacd95b53 >= arg2_m4e00668eacd95b53
            && arg7_m4e00668eacd95b53 <= arg2_m4e00668eacd95b53 + 8) {
            this.screen.setTooltipForNextRenderPass(this.statusIconTooltip);
         } else if (this.onlinePlayersTooltip != null
            && arg6_m4e00668eacd95b53 >= local16_23_m4e00668eacd95b53
            && arg6_m4e00668eacd95b53 <= local16_23_m4e00668eacd95b53 + local15_22_m4e00668eacd95b53
            && arg7_m4e00668eacd95b53 >= arg2_m4e00668eacd95b53
            && arg7_m4e00668eacd95b53 <= arg2_m4e00668eacd95b53 - 1 + 9) {
            this.screen.setTooltipForNextRenderPass(Lists.transform(this.onlinePlayersTooltip, Component::getVisualOrderText));
         }

         if (this.minecraft.options.touchscreen().get() || arg8_m4e00668eacd95b53) {
            arg0_m4e00668eacd95b53.fill(arg3_m4e00668eacd95b53, arg2_m4e00668eacd95b53, arg3_m4e00668eacd95b53 + 32, arg2_m4e00668eacd95b53 + 32, -1601138544);
            int local17_27_m4e00668eacd95b53 = arg6_m4e00668eacd95b53 - arg3_m4e00668eacd95b53;
            int local18_28_m4e00668eacd95b53 = arg7_m4e00668eacd95b53 - arg2_m4e00668eacd95b53;
            if (this.canJoin()) {
               if (local17_27_m4e00668eacd95b53 < 32 && local17_27_m4e00668eacd95b53 > 16) {
                  arg0_m4e00668eacd95b53.blitSprite(
                     RenderType::guiTextured, ServerSelectionList.JOIN_HIGHLIGHTED_SPRITE, arg3_m4e00668eacd95b53, arg2_m4e00668eacd95b53, 32, 32
                  );
               } else {
                  arg0_m4e00668eacd95b53.blitSprite(
                     RenderType::guiTextured, ServerSelectionList.JOIN_SPRITE, arg3_m4e00668eacd95b53, arg2_m4e00668eacd95b53, 32, 32
                  );
               }
            }

            if (arg1_m4e00668eacd95b53 > 0) {
               if (local17_27_m4e00668eacd95b53 < 16 && local18_28_m4e00668eacd95b53 < 16) {
                  arg0_m4e00668eacd95b53.blitSprite(
                     RenderType::guiTextured, ServerSelectionList.MOVE_UP_HIGHLIGHTED_SPRITE, arg3_m4e00668eacd95b53, arg2_m4e00668eacd95b53, 32, 32
                  );
               } else {
                  arg0_m4e00668eacd95b53.blitSprite(
                     RenderType::guiTextured, ServerSelectionList.MOVE_UP_SPRITE, arg3_m4e00668eacd95b53, arg2_m4e00668eacd95b53, 32, 32
                  );
               }
            }

            if (arg1_m4e00668eacd95b53 < this.screen.getServers().size() - 1) {
               if (local17_27_m4e00668eacd95b53 < 16 && local18_28_m4e00668eacd95b53 > 16) {
                  arg0_m4e00668eacd95b53.blitSprite(
                     RenderType::guiTextured, ServerSelectionList.MOVE_DOWN_HIGHLIGHTED_SPRITE, arg3_m4e00668eacd95b53, arg2_m4e00668eacd95b53, 32, 32
                  );
               } else {
                  arg0_m4e00668eacd95b53.blitSprite(
                     RenderType::guiTextured, ServerSelectionList.MOVE_DOWN_SPRITE, arg3_m4e00668eacd95b53, arg2_m4e00668eacd95b53, 32, 32
                  );
               }
            }
         }
      }

      protected OnlineServerEntry(JoinMultiplayerScreen arg1_mbdeb6a1c0ccae817, ServerData arg2_mbdeb6a1c0ccae817) {
         this.screen = arg1_mbdeb6a1c0ccae817;
         this.serverData = arg2_mbdeb6a1c0ccae817;
         this.minecraft = Minecraft.getInstance();
         this.icon = FaviconTexture.forServer(this.minecraft.getTextureManager(), arg2_mbdeb6a1c0ccae817.ip);
         this.refreshStatus();
      }

      @Override
      public Component getNarration() {
         MutableComponent local1_1_m6bd202b5d3e73327 = Component.empty();
         local1_1_m6bd202b5d3e73327.append(Component.translatable("narrator.select", this.serverData.name));
         local1_1_m6bd202b5d3e73327.append(CommonComponents.NARRATION_SEPARATOR);
         switch (this.serverData.state()) {
            case PINGING:
               local1_1_m6bd202b5d3e73327.append(ServerSelectionList.PINGING_STATUS);
               break;
            case INCOMPATIBLE:
               local1_1_m6bd202b5d3e73327.append(ServerSelectionList.INCOMPATIBLE_STATUS);
               local1_1_m6bd202b5d3e73327.append(CommonComponents.NARRATION_SEPARATOR);
               local1_1_m6bd202b5d3e73327.append(Component.translatable("multiplayer.status.version.narration", this.serverData.version));
               local1_1_m6bd202b5d3e73327.append(CommonComponents.NARRATION_SEPARATOR);
               local1_1_m6bd202b5d3e73327.append(Component.translatable("multiplayer.status.motd.narration", this.serverData.motd));
               break;
            case UNREACHABLE:
               local1_1_m6bd202b5d3e73327.append(ServerSelectionList.NO_CONNECTION_STATUS);
               break;
            default:
               local1_1_m6bd202b5d3e73327.append(ServerSelectionList.ONLINE_STATUS);
               local1_1_m6bd202b5d3e73327.append(CommonComponents.NARRATION_SEPARATOR);
               local1_1_m6bd202b5d3e73327.append(Component.translatable("multiplayer.status.ping.narration", this.serverData.ping));
               local1_1_m6bd202b5d3e73327.append(CommonComponents.NARRATION_SEPARATOR);
               local1_1_m6bd202b5d3e73327.append(Component.translatable("multiplayer.status.motd.narration", this.serverData.motd));
               if (this.serverData.players != null) {
                  local1_1_m6bd202b5d3e73327.append(CommonComponents.NARRATION_SEPARATOR);
                  local1_1_m6bd202b5d3e73327.append(
                     Component.translatable("multiplayer.status.player_count.narration", this.serverData.players.online(), this.serverData.players.max())
                  );
                  local1_1_m6bd202b5d3e73327.append(CommonComponents.NARRATION_SEPARATOR);
                  local1_1_m6bd202b5d3e73327.append(ComponentUtils.formatList(this.serverData.playerList, Component.literal(", ")));
               }
         }

         return local1_1_m6bd202b5d3e73327;
      }

      private void refreshStatus() {
         this.onlinePlayersTooltip = null;
         switch (this.serverData.state()) {
            case INITIAL:
            case PINGING:
               this.statusIcon = ServerSelectionList.PING_1_SPRITE;
               this.statusIconTooltip = ServerSelectionList.PINGING_STATUS;
               break;
            case INCOMPATIBLE:
               this.statusIcon = ServerSelectionList.INCOMPATIBLE_SPRITE;
               this.statusIconTooltip = ServerSelectionList.INCOMPATIBLE_STATUS;
               this.onlinePlayersTooltip = this.serverData.playerList;
               break;
            case UNREACHABLE:
               this.statusIcon = ServerSelectionList.UNREACHABLE_SPRITE;
               this.statusIconTooltip = ServerSelectionList.NO_CONNECTION_STATUS;
               break;
            case SUCCESSFUL:
               if (this.serverData.ping < 150L) {
                  this.statusIcon = ServerSelectionList.PING_5_SPRITE;
               } else if (this.serverData.ping < 300L) {
                  this.statusIcon = ServerSelectionList.PING_4_SPRITE;
               } else if (this.serverData.ping < 600L) {
                  this.statusIcon = ServerSelectionList.PING_3_SPRITE;
               } else if (this.serverData.ping < 1000L) {
                  this.statusIcon = ServerSelectionList.PING_2_SPRITE;
               } else {
                  this.statusIcon = ServerSelectionList.PING_1_SPRITE;
               }

               this.statusIconTooltip = Component.translatable("multiplayer.status.ping", this.serverData.ping);
               this.onlinePlayersTooltip = this.serverData.playerList;
         }
      }
   }
}
