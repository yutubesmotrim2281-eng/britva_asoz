package net.minecraft.client.quickplay;

import com.mojang.realmsclient.RealmsMainScreen;
import com.mojang.realmsclient.client.RealmsClient;
import com.mojang.realmsclient.dto.RealmsServer;
import com.mojang.realmsclient.exception.RealmsServiceException;
import com.mojang.realmsclient.gui.screens.RealmsLongRunningMcoTaskScreen;
import com.mojang.realmsclient.util.task.GetServerDetailsTask;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.main.GameConfig;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.ServerList;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringUtil;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.mojang.realmsclient.dto.RealmsServerList;
import sg.ServerBrowserScreen;

@OnlyIn(Dist.CLIENT)
public class QuickPlay {
   public static final Component ERROR_TITLE = Component.translatable("quickplay.error.title");
   private static final Component INVALID_IDENTIFIER = Component.translatable("quickplay.error.invalid_identifier");
   private static final Component REALM_CONNECT = Component.translatable("quickplay.error.realm_connect");
   private static final Component REALM_PERMISSION = Component.translatable("quickplay.error.realm_permission");
   private static final Component TO_TITLE = Component.translatable("gui.toTitle");
   private static final Component TO_WORLD_LIST = Component.translatable("gui.toWorld");
   private static final Component TO_REALMS_LIST = Component.translatable("gui.toRealms");

   private static void joinMultiplayerWorld(Minecraft arg0_m491a4c538d7abdc0, String arg1_m491a4c538d7abdc0) {
      ServerList local2_1_m491a4c538d7abdc0 = new ServerList(arg0_m491a4c538d7abdc0);
      local2_1_m491a4c538d7abdc0.load();
      ServerData local3_2_m491a4c538d7abdc0 = local2_1_m491a4c538d7abdc0.get(arg1_m491a4c538d7abdc0);
      if (local3_2_m491a4c538d7abdc0 == null) {
         local3_2_m491a4c538d7abdc0 = new ServerData(I18n.get("selectServer.defaultName"), arg1_m491a4c538d7abdc0, ServerData.Type.OTHER);
         local2_1_m491a4c538d7abdc0.add(local3_2_m491a4c538d7abdc0, true);
         local2_1_m491a4c538d7abdc0.save();
      }

      ServerAddress local4_4_m491a4c538d7abdc0 = ServerAddress.parseString(arg1_m491a4c538d7abdc0);
      ConnectScreen.startConnecting(
         new sg.ServerBrowserScreen(new TitleScreen()), arg0_m491a4c538d7abdc0, local4_4_m491a4c538d7abdc0, local3_2_m491a4c538d7abdc0, true, null
      );
   }

   public static void connect(Minecraft arg0_mabcdfdd962ff02cd, GameConfig.QuickPlayData arg1_mabcdfdd962ff02cd, RealmsClient arg2_mabcdfdd962ff02cd) {
      String local3_1_mabcdfdd962ff02cd = arg1_mabcdfdd962ff02cd.singleplayer();
      String local4_2_mabcdfdd962ff02cd = arg1_mabcdfdd962ff02cd.multiplayer();
      String local5_3_mabcdfdd962ff02cd = arg1_mabcdfdd962ff02cd.realms();
      if (!StringUtil.isBlank(local3_1_mabcdfdd962ff02cd)) {
         joinSingleplayerWorld(arg0_mabcdfdd962ff02cd, local3_1_mabcdfdd962ff02cd);
      } else if (!StringUtil.isBlank(local4_2_mabcdfdd962ff02cd)) {
         joinMultiplayerWorld(arg0_mabcdfdd962ff02cd, local4_2_mabcdfdd962ff02cd);
      } else if (!StringUtil.isBlank(local5_3_mabcdfdd962ff02cd)) {
         joinRealmsWorld(arg0_mabcdfdd962ff02cd, arg2_mabcdfdd962ff02cd, local5_3_mabcdfdd962ff02cd);
      }
   }

   private static void joinRealmsWorld(Minecraft arg0_m0ab0df5d499e9a26, RealmsClient arg1_m0ab0df5d499e9a26, String arg2_m0ab0df5d499e9a26) {
      long local3_1_m0ab0df5d499e9a26;
      com.mojang.realmsclient.dto.RealmsServerList local5_2_m0ab0df5d499e9a26;
      try {
         local3_1_m0ab0df5d499e9a26 = Long.parseLong(arg2_m0ab0df5d499e9a26);
         local5_2_m0ab0df5d499e9a26 = arg1_m0ab0df5d499e9a26.listRealms();
      } catch (NumberFormatException local6_4_m0ab0df5d499e9a26) {
         Screen local7_5_m0ab0df5d499e9a26 = new RealmsMainScreen(new TitleScreen());
         arg0_m0ab0df5d499e9a26.setScreen(new DisconnectedScreen(local7_5_m0ab0df5d499e9a26, ERROR_TITLE, INVALID_IDENTIFIER, TO_REALMS_LIST));
         return;
      } catch (RealmsServiceException local6_7_m0ab0df5d499e9a26) {
         Screen local7_8_m0ab0df5d499e9a26 = new TitleScreen();
         arg0_m0ab0df5d499e9a26.setScreen(new DisconnectedScreen(local7_8_m0ab0df5d499e9a26, ERROR_TITLE, REALM_CONNECT, TO_TITLE));
         return;
      }

      RealmsServer local6_10_m0ab0df5d499e9a26 = local5_2_m0ab0df5d499e9a26.servers
         .stream()
         .filter(arg1_m635bb44bc763e3f8 -> arg1_m635bb44bc763e3f8.id == local3_1_m0ab0df5d499e9a26)
         .findFirst()
         .orElse(null);
      if (local6_10_m0ab0df5d499e9a26 == null) {
         Screen local7_11_m0ab0df5d499e9a26 = new RealmsMainScreen(new TitleScreen());
         arg0_m0ab0df5d499e9a26.setScreen(new DisconnectedScreen(local7_11_m0ab0df5d499e9a26, ERROR_TITLE, REALM_PERMISSION, TO_REALMS_LIST));
      } else {
         TitleScreen local7_14_m0ab0df5d499e9a26 = new TitleScreen();
         GetServerDetailsTask local8_15_m0ab0df5d499e9a26 = new GetServerDetailsTask(local7_14_m0ab0df5d499e9a26, local6_10_m0ab0df5d499e9a26);
         arg0_m0ab0df5d499e9a26.setScreen(new RealmsLongRunningMcoTaskScreen(local7_14_m0ab0df5d499e9a26, local8_15_m0ab0df5d499e9a26));
      }
   }

   private static void joinSingleplayerWorld(Minecraft arg0_mc0d52f5e8811b9a2, String arg1_mc0d52f5e8811b9a2) {
      if (!arg0_mc0d52f5e8811b9a2.getLevelSource().levelExists(arg1_mc0d52f5e8811b9a2)) {
         Screen local2_1_mc0d52f5e8811b9a2 = new SelectWorldScreen(new TitleScreen());
         arg0_mc0d52f5e8811b9a2.setScreen(new DisconnectedScreen(local2_1_mc0d52f5e8811b9a2, ERROR_TITLE, INVALID_IDENTIFIER, TO_WORLD_LIST));
      } else {
         arg0_mc0d52f5e8811b9a2.createWorldOpenFlows().openWorld(arg1_mc0d52f5e8811b9a2, () -> arg0_mc0d52f5e8811b9a2.setScreen(new TitleScreen()));
      }
   }
}
