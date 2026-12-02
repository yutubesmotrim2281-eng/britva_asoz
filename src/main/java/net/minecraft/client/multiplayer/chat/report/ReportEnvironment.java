package net.minecraft.client.multiplayer.chat.report;

import com.mojang.authlib.yggdrasil.request.AbuseReportRequest.ClientInfo;
import com.mojang.authlib.yggdrasil.request.AbuseReportRequest.RealmInfo;
import com.mojang.authlib.yggdrasil.request.AbuseReportRequest.ThirdPartyServerInfo;
import com.mojang.realmsclient.dto.RealmsServer;
import java.util.Locale;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public record ReportEnvironment(String clientVersion, @Nullable ReportEnvironment.Server server) {
   @Nullable
   public RealmInfo realmInfo() {
      return this.server instanceof ReportEnvironment.Server.Realm var1 ? new RealmInfo(String.valueOf(var1.realmId()), var1.slotId()) : null;
   }

   public static ReportEnvironment realm(RealmsServer var0) {
      return create(new ReportEnvironment.Server.Realm(var0));
   }

   @Nullable
   public ThirdPartyServerInfo thirdPartyServerInfo() {
      return this.server instanceof ReportEnvironment.Server.ThirdParty var1 ? new ThirdPartyServerInfo(var1.ip) : null;
   }

   public static ReportEnvironment local() {
      return create(null);
   }

   public ClientInfo clientInfo() {
      return new ClientInfo(this.clientVersion, Locale.getDefault().toLanguageTag());
   }

   public static ReportEnvironment create(@Nullable ReportEnvironment.Server var0) {
      return new ReportEnvironment(getClientVersion(), var0);
   }

   private static String getClientVersion() {
      StringBuilder var0 = new StringBuilder();
      var0.append("1.21.4");
      if (Minecraft.checkModStatus().shouldReportAsModified()) {
         var0.append(" (modded)");
      }

      return var0.toString();
   }

   public static ReportEnvironment thirdParty(String var0) {
      return create(new ReportEnvironment.Server.ThirdParty(var0));
   }

   @OnlyIn(Dist.CLIENT)
   public interface Server {
      @OnlyIn(Dist.CLIENT)
      record Realm(long realmId, int slotId) implements ReportEnvironment.Server {
         public Realm(RealmsServer arg0_m3aa4208166674a8f) {
            this(arg0_m3aa4208166674a8f.id, arg0_m3aa4208166674a8f.activeSlot);
         }
      }

      @OnlyIn(Dist.CLIENT)
      record ThirdParty(String ip) implements ReportEnvironment.Server {
      }
   }
}
