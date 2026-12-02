package com.mojang.realmsclient.client;

import com.google.common.collect.Lists;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.SocketAddress;
import java.util.Comparator;
import java.util.List;
import net.minecraft.Util;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.apache.commons.io.IOUtils;
import com.mojang.realmsclient.dto.RegionPingResult;

@OnlyIn(Dist.CLIENT)
public class Ping {
   public static List<com.mojang.realmsclient.dto.RegionPingResult> ping(Ping.Region... arg0_m4d8b85840df1d2f3) {
      for (Ping.Region local4_2_m4d8b85840df1d2f3 : arg0_m4d8b85840df1d2f3) {
         ping(local4_2_m4d8b85840df1d2f3.endpoint);
      }

      List<com.mojang.realmsclient.dto.RegionPingResult> local1_5_m4d8b85840df1d2f3 = Lists.newArrayList();

      for (Ping.Region local5_7_m4d8b85840df1d2f3 : arg0_m4d8b85840df1d2f3) {
         local1_5_m4d8b85840df1d2f3.add(new com.mojang.realmsclient.dto.RegionPingResult(local5_7_m4d8b85840df1d2f3.name, ping(local5_7_m4d8b85840df1d2f3.endpoint)));
      }

      local1_5_m4d8b85840df1d2f3.sort(Comparator.comparingInt(com.mojang.realmsclient.dto.RegionPingResult::ping));
      return local1_5_m4d8b85840df1d2f3;
   }

   private static long now() {
      return Util.getMillis();
   }

   public static List<com.mojang.realmsclient.dto.RegionPingResult> pingAllRegions() {
      return ping(Ping.Region.values());
   }

   private static int ping(String arg0_mfbbdb4dd70bb240f) {
      int local1_1_mfbbdb4dd70bb240f = 700;
      long local2_2_mfbbdb4dd70bb240f = 0L;
      Socket local4_3_mfbbdb4dd70bb240f = null;

      for (int local5_4_mfbbdb4dd70bb240f = 0; local5_4_mfbbdb4dd70bb240f < 5; local5_4_mfbbdb4dd70bb240f++) {
         try {
            SocketAddress local6_6_mfbbdb4dd70bb240f = new InetSocketAddress(arg0_mfbbdb4dd70bb240f, 80);
            local4_3_mfbbdb4dd70bb240f = new Socket();
            long local7_7_mfbbdb4dd70bb240f = now();
            local4_3_mfbbdb4dd70bb240f.connect(local6_6_mfbbdb4dd70bb240f, 700);
            local2_2_mfbbdb4dd70bb240f += now() - local7_7_mfbbdb4dd70bb240f;
         } catch (Exception local6_10_mfbbdb4dd70bb240f) {
            local2_2_mfbbdb4dd70bb240f += 700L;
         } finally {
            IOUtils.closeQuietly(local4_3_mfbbdb4dd70bb240f);
         }
      }

      return (int)(local2_2_mfbbdb4dd70bb240f / 5.0);
   }

   @OnlyIn(Dist.CLIENT)
   enum Region {
      US_EAST_1("us-east-1", "ec2.us-east-1.amazonaws.com"),
      US_WEST_2("us-west-2", "ec2.us-west-2.amazonaws.com"),
      US_WEST_1("us-west-1", "ec2.us-west-1.amazonaws.com"),
      EU_WEST_1("eu-west-1", "ec2.eu-west-1.amazonaws.com"),
      AP_SOUTHEAST_1("ap-southeast-1", "ec2.ap-southeast-1.amazonaws.com"),
      AP_SOUTHEAST_2("ap-southeast-2", "ec2.ap-southeast-2.amazonaws.com"),
      AP_NORTHEAST_1("ap-northeast-1", "ec2.ap-northeast-1.amazonaws.com"),
      SA_EAST_1("sa-east-1", "ec2.sa-east-1.amazonaws.com");

      final String name;
      final String endpoint;

      Region(String arg2_m196af20ab5d806e5, String arg3_m196af20ab5d806e5) {
         this.name = arg2_m196af20ab5d806e5;
         this.endpoint = arg3_m196af20ab5d806e5;
      }
   }
}
