package net.minecraft.client.gui.screens.multiplayer;

import com.mojang.logging.LogUtils;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.layouts.EqualSpacingLayout;
import net.minecraft.client.gui.layouts.FrameLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.layouts.SpacerElement;
import net.minecraft.client.gui.navigation.CommonInputs;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.DirectJoinServerScreen;
import net.minecraft.client.gui.screens.EditServerScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.ServerList;
import net.minecraft.client.multiplayer.ServerStatusPinger;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.client.server.LanServer;
import net.minecraft.client.server.LanServerDetection;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;
import sg.ProxyState;
import sg.ProxyConfigStore;
import sg.LegacyProxySettingsScreen;

@OnlyIn(Dist.CLIENT)
public class JoinMultiplayerScreen extends Screen {
   public static final int BUTTON_ROW_WIDTH = 308;
   public static final int TOP_ROW_BUTTON_WIDTH = 100;
   public static final int LOWER_ROW_BUTTON_WIDTH = 74;
   public static final int FOOTER_HEIGHT = 64;
   private static final Logger LOGGER = LogUtils.getLogger();
   private final ServerStatusPinger pinger = new ServerStatusPinger();
   private final Screen lastScreen;
   protected ServerSelectionList serverSelectionList;
   private ServerList servers;
   private Button editButton;
   private Button selectButton;
   private Button deleteButton;
   private ServerData editingServer;
   private LanServerDetection.LanServerList lanServerList;
   @Nullable
   private LanServerDetection.LanServerDetector lanServerDetector;
   private boolean initedOnce;

   private void addServerCallback(boolean arg0_m5e69c5dccc5c791e) {
      if (arg0_m5e69c5dccc5c791e) {
         ServerData local2_1_m5e69c5dccc5c791e = this.servers.unhide(this.editingServer.ip);
         if (local2_1_m5e69c5dccc5c791e != null) {
            local2_1_m5e69c5dccc5c791e.copyNameIconFrom(this.editingServer);
            this.servers.save();
         } else {
            this.servers.add(this.editingServer, false);
            this.servers.save();
         }

         this.serverSelectionList.setSelected((ServerSelectionList.Entry)null);
         this.serverSelectionList.updateOnlineServers(this.servers);
      }

      this.minecraft.setScreen(this);
   }

   public JoinMultiplayerScreen(Screen arg0_m714545ec0ea6fae0) {
      super(Component.translatable("multiplayer.title"));
      this.lastScreen = arg0_m714545ec0ea6fae0;
   }

   public void joinSelectedServer() {
      ServerSelectionList.Entry local1_1_m35947f8105dd1d3e = this.serverSelectionList.getSelected();
      if (local1_1_m35947f8105dd1d3e instanceof ServerSelectionList.OnlineServerEntry) {
         this.join(((ServerSelectionList.OnlineServerEntry)local1_1_m35947f8105dd1d3e).getServerData());
      } else if (local1_1_m35947f8105dd1d3e instanceof ServerSelectionList.NetworkServerEntry) {
         LanServer local2_3_m35947f8105dd1d3e = ((ServerSelectionList.NetworkServerEntry)local1_1_m35947f8105dd1d3e).getServerData();
         this.join(new ServerData(local2_3_m35947f8105dd1d3e.getMotd(), local2_3_m35947f8105dd1d3e.getAddress(), ServerData.Type.LAN));
      }
   }

   private void deleteCallback(boolean arg0_m164aeb24555c58b5) {
      ServerSelectionList.Entry local2_1_m164aeb24555c58b5 = this.serverSelectionList.getSelected();
      if (arg0_m164aeb24555c58b5 && local2_1_m164aeb24555c58b5 instanceof ServerSelectionList.OnlineServerEntry) {
         this.servers.remove(((ServerSelectionList.OnlineServerEntry)local2_1_m164aeb24555c58b5).getServerData());
         this.servers.save();
         this.serverSelectionList.setSelected((ServerSelectionList.Entry)null);
         this.serverSelectionList.updateOnlineServers(this.servers);
      }

      this.minecraft.setScreen(this);
   }

   @Override
   protected void init() {
      if (this.initedOnce) {
         this.serverSelectionList.setRectangle(this.width, this.height - 64 - 32, 0, 32);
      } else {
         this.initedOnce = true;
         this.servers = new ServerList(this.minecraft);
         this.servers.load();
         this.lanServerList = new LanServerDetection.LanServerList();

         try {
            this.lanServerDetector = new LanServerDetection.LanServerDetector(this.lanServerList);
            this.lanServerDetector.start();
         } catch (Exception local1_5_mc738224a89a7e955) {
            LOGGER.warn("Unable to start LAN server detection: {}", local1_5_mc738224a89a7e955.getMessage());
         }

         this.serverSelectionList = new ServerSelectionList(this, this.minecraft, this.width, this.height - 64 - 32, 32, 36);
         this.serverSelectionList.updateOnlineServers(this.servers);
      }

      this.addRenderableWidget(this.serverSelectionList);
      this.selectButton = this.addRenderableWidget(
         Button.builder(Component.translatable("selectServer.select"), arg0_m1752151fd7408c3c -> this.joinSelectedServer()).width(100).build()
      );
      Button local1_8_mc738224a89a7e955 = this.addRenderableWidget(Button.builder(Component.translatable("selectServer.direct"), arg0_m225af6211e5cd19c -> {
         this.editingServer = new ServerData(I18n.get("selectServer.defaultName"), "", ServerData.Type.OTHER);
         this.minecraft.setScreen(new DirectJoinServerScreen(this, this::directJoinCallback, this.editingServer));
      }).width(100).build());
      Button local2_9_mc738224a89a7e955 = this.addRenderableWidget(Button.builder(Component.translatable("selectServer.add"), arg0_m47e1ec9535f9b1ff -> {
         this.editingServer = new ServerData(I18n.get("selectServer.defaultName"), "", ServerData.Type.OTHER);
         this.minecraft.setScreen(new EditServerScreen(this, this::addServerCallback, this.editingServer));
      }).width(100).build());
      this.editButton = this.addRenderableWidget(Button.builder(Component.translatable("selectServer.edit"), arg0_m892b65e4a070dff0 -> {
         ServerSelectionList.Entry local2_1_m892b65e4a070dff0 = this.serverSelectionList.getSelected();
         if (local2_1_m892b65e4a070dff0 instanceof ServerSelectionList.OnlineServerEntry) {
            ServerData local3_2_m892b65e4a070dff0 = ((ServerSelectionList.OnlineServerEntry)local2_1_m892b65e4a070dff0).getServerData();
            this.editingServer = new ServerData(local3_2_m892b65e4a070dff0.name, local3_2_m892b65e4a070dff0.ip, ServerData.Type.OTHER);
            this.editingServer.copyFrom(local3_2_m892b65e4a070dff0);
            this.minecraft.setScreen(new EditServerScreen(this, this::editServerCallback, this.editingServer));
         }
      }).width(74).build());
      this.deleteButton = this.addRenderableWidget(
         Button.builder(
               Component.translatable("selectServer.delete"),
               arg0_m94bb4ac570e41e20 -> {
                  ServerSelectionList.Entry local2_1_m94bb4ac570e41e20 = this.serverSelectionList.getSelected();
                  if (local2_1_m94bb4ac570e41e20 instanceof ServerSelectionList.OnlineServerEntry) {
                     String local3_2_m94bb4ac570e41e20 = ((ServerSelectionList.OnlineServerEntry)local2_1_m94bb4ac570e41e20).getServerData().name;
                     if (local3_2_m94bb4ac570e41e20 != null) {
                        Component local4_3_m94bb4ac570e41e20 = Component.translatable("selectServer.deleteQuestion");
                        Component local5_4_m94bb4ac570e41e20 = Component.translatable("selectServer.deleteWarning", local3_2_m94bb4ac570e41e20);
                        Component local6_5_m94bb4ac570e41e20 = Component.translatable("selectServer.deleteButton");
                        Component local7_6_m94bb4ac570e41e20 = CommonComponents.GUI_CANCEL;
                        this.minecraft
                           .setScreen(
                              new ConfirmScreen(
                                 this::deleteCallback,
                                 local4_3_m94bb4ac570e41e20,
                                 local5_4_m94bb4ac570e41e20,
                                 local6_5_m94bb4ac570e41e20,
                                 local7_6_m94bb4ac570e41e20
                              )
                           );
                     }
                  }
               }
            )
            .width(74)
            .build()
      );
      Button local3_10_mc738224a89a7e955 = this.addRenderableWidget(
         Button.builder(Component.translatable("selectServer.refresh"), arg0_mb04710d50b1fd053 -> this.refreshServerList()).width(74).build()
      );
      Button local4_11_mc738224a89a7e955 = this.addRenderableWidget(
         Button.builder(CommonComponents.GUI_BACK, arg0_m81654b12cdfe61e9 -> this.onClose()).width(74).build()
      );
      LinearLayout local5_12_mc738224a89a7e955 = LinearLayout.vertical();
      EqualSpacingLayout local6_13_mc738224a89a7e955 = local5_12_mc738224a89a7e955.addChild(
         new EqualSpacingLayout(308, 20, EqualSpacingLayout.Orientation.HORIZONTAL)
      );
      local6_13_mc738224a89a7e955.addChild(this.selectButton);
      local6_13_mc738224a89a7e955.addChild(local1_8_mc738224a89a7e955);
      local6_13_mc738224a89a7e955.addChild(local2_9_mc738224a89a7e955);
      local5_12_mc738224a89a7e955.addChild(SpacerElement.height(4));
      EqualSpacingLayout local7_14_mc738224a89a7e955 = local5_12_mc738224a89a7e955.addChild(
         new EqualSpacingLayout(308, 20, EqualSpacingLayout.Orientation.HORIZONTAL)
      );
      local7_14_mc738224a89a7e955.addChild(this.editButton);
      local7_14_mc738224a89a7e955.addChild(this.deleteButton);
      local7_14_mc738224a89a7e955.addChild(local3_10_mc738224a89a7e955);
      local7_14_mc738224a89a7e955.addChild(local4_11_mc738224a89a7e955);
      local5_12_mc738224a89a7e955.arrangeElements();
      FrameLayout.centerInRectangle(local5_12_mc738224a89a7e955, 0, this.height - 64, this.width, 64);
      String local8_15_mc738224a89a7e955 = this.minecraft.getUser().getName();
      if (!local8_15_mc738224a89a7e955.equals(sg.ProxyConfigStore.selectedAccount)) {
         sg.ProxyConfigStore.selectedAccount = local8_15_mc738224a89a7e955;
         if (sg.ProxyConfigStore.proxiesByAccount.containsKey(local8_15_mc738224a89a7e955)) {
            sg.ProxyState.selectedProxy = sg.ProxyConfigStore.proxiesByAccount.get(local8_15_mc738224a89a7e955);
         } else if (sg.ProxyConfigStore.proxiesByAccount.containsKey("")) {
            sg.ProxyState.selectedProxy = sg.ProxyConfigStore.proxiesByAccount.get("");
         }
      }

      sg.ProxyState.proxyButton = Button.builder(
            Component.literal("Proxy: " + sg.ProxyState.getConnectedHostLabel()), arg0_m29ec693192cca494 -> this.minecraft.setScreen(new sg.LegacyProxySettingsScreen(this))
         )
         .bounds(this.width - 125, 5, 120, 20)
         .build();
      this.addRenderableWidget(sg.ProxyState.proxyButton);
      this.onSelectedChange();
   }

   public void setSelected(ServerSelectionList.Entry arg0_m3d9e77169595ec47) {
      this.serverSelectionList.setSelected(arg0_m3d9e77169595ec47);
      this.onSelectedChange();
   }

   @Override
   public void removed() {
      if (this.lanServerDetector != null) {
         this.lanServerDetector.interrupt();
         this.lanServerDetector = null;
      }

      this.pinger.removeAll();
      this.serverSelectionList.removed();
   }

   public ServerStatusPinger getPinger() {
      return this.pinger;
   }

   @Override
   public void tick() {
      super.tick();
      List<LanServer> local1_1_mbc826d29903c8186 = this.lanServerList.takeDirtyServers();
      if (local1_1_mbc826d29903c8186 != null) {
         this.serverSelectionList.updateNetworkServers(local1_1_mbc826d29903c8186);
      }

      this.pinger.tick();
   }

   @Override
   public void onClose() {
      this.minecraft.setScreen(this.lastScreen);
   }

   private void directJoinCallback(boolean arg0_m6848bc2b942f5509) {
      if (arg0_m6848bc2b942f5509) {
         ServerData local2_1_m6848bc2b942f5509 = this.servers.get(this.editingServer.ip);
         if (local2_1_m6848bc2b942f5509 == null) {
            this.servers.add(this.editingServer, true);
            this.servers.save();
            this.join(this.editingServer);
         } else {
            this.join(local2_1_m6848bc2b942f5509);
         }
      } else {
         this.minecraft.setScreen(this);
      }
   }

   private void refreshServerList() {
      this.minecraft.setScreen(new JoinMultiplayerScreen(this.lastScreen));
   }

   private void editServerCallback(boolean arg0_mdd45f1ca7849f75f) {
      ServerSelectionList.Entry local2_1_mdd45f1ca7849f75f = this.serverSelectionList.getSelected();
      if (arg0_mdd45f1ca7849f75f && local2_1_mdd45f1ca7849f75f instanceof ServerSelectionList.OnlineServerEntry) {
         ServerData local3_2_mdd45f1ca7849f75f = ((ServerSelectionList.OnlineServerEntry)local2_1_mdd45f1ca7849f75f).getServerData();
         local3_2_mdd45f1ca7849f75f.name = this.editingServer.name;
         local3_2_mdd45f1ca7849f75f.ip = this.editingServer.ip;
         local3_2_mdd45f1ca7849f75f.copyFrom(this.editingServer);
         this.servers.save();
         this.serverSelectionList.updateOnlineServers(this.servers);
      }

      this.minecraft.setScreen(this);
   }

   @Override
   public boolean keyPressed(int arg0_m4a8fbcf8ba9c4ed3, int arg1_m4a8fbcf8ba9c4ed3, int arg2_m4a8fbcf8ba9c4ed3) {
      if (super.keyPressed(arg0_m4a8fbcf8ba9c4ed3, arg1_m4a8fbcf8ba9c4ed3, arg2_m4a8fbcf8ba9c4ed3)) {
         return true;
      }

      if (arg0_m4a8fbcf8ba9c4ed3 == 294) {
         this.refreshServerList();
         return true;
      }

      if (this.serverSelectionList.getSelected() != null) {
         if (CommonInputs.selected(arg0_m4a8fbcf8ba9c4ed3)) {
            this.joinSelectedServer();
            return true;
         } else {
            return this.serverSelectionList.keyPressed(arg0_m4a8fbcf8ba9c4ed3, arg1_m4a8fbcf8ba9c4ed3, arg2_m4a8fbcf8ba9c4ed3);
         }
      } else {
         return false;
      }
   }

   protected void onSelectedChange() {
      this.selectButton.active = false;
      this.editButton.active = false;
      this.deleteButton.active = false;
      ServerSelectionList.Entry local1_1_m5e133649e9acb8ce = this.serverSelectionList.getSelected();
      if (local1_1_m5e133649e9acb8ce != null && !(local1_1_m5e133649e9acb8ce instanceof ServerSelectionList.LANHeader)) {
         this.selectButton.active = true;
         if (local1_1_m5e133649e9acb8ce instanceof ServerSelectionList.OnlineServerEntry) {
            this.editButton.active = true;
            this.deleteButton.active = true;
         }
      }
   }

   @Override
   public void render(GuiGraphics arg0_mee1d5495531e29e4, int arg1_mee1d5495531e29e4, int arg2_mee1d5495531e29e4, float arg3_mee1d5495531e29e4) {
      super.render(arg0_mee1d5495531e29e4, arg1_mee1d5495531e29e4, arg2_mee1d5495531e29e4, arg3_mee1d5495531e29e4);
      arg0_mee1d5495531e29e4.drawCenteredString(this.font, this.title, this.width / 2, 20, 16777215);
   }

   private void join(ServerData arg0_md365dac1289d2237) {
      ConnectScreen.startConnecting(this, this.minecraft, ServerAddress.parseString(arg0_md365dac1289d2237.ip), arg0_md365dac1289d2237, false, null);
   }

   public ServerList getServers() {
      return this.servers;
   }
}
