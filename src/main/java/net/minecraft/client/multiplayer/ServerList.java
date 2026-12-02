package net.minecraft.client.multiplayer;

import com.google.common.collect.Lists;
import com.mojang.logging.LogUtils;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.util.thread.ConsecutiveExecutor;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;

@OnlyIn(Dist.CLIENT)
public class ServerList {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final ConsecutiveExecutor IO_EXECUTOR = new ConsecutiveExecutor(Util.backgroundExecutor(), "server-list-io");
   private static final int MAX_HIDDEN_SERVERS = 16;
   private final Minecraft minecraft;
   private final List<ServerData> serverList = Lists.newArrayList();
   private final List<ServerData> hiddenServerList = Lists.newArrayList();

   @Nullable
   public ServerData unhide(String arg0_m22f0875383a838f6) {
      for (int local2_1_m22f0875383a838f6 = 0; local2_1_m22f0875383a838f6 < this.hiddenServerList.size(); local2_1_m22f0875383a838f6++) {
         ServerData local3_2_m22f0875383a838f6 = this.hiddenServerList.get(local2_1_m22f0875383a838f6);
         if (local3_2_m22f0875383a838f6.ip.equals(arg0_m22f0875383a838f6)) {
            this.hiddenServerList.remove(local2_1_m22f0875383a838f6);
            this.serverList.add(local3_2_m22f0875383a838f6);
            return local3_2_m22f0875383a838f6;
         }
      }

      return null;
   }

   public ServerList(Minecraft arg0_m39bcdcd65f15c532) {
      this.minecraft = arg0_m39bcdcd65f15c532;
   }

   public void load() {
      try {
         this.serverList.clear();
         this.hiddenServerList.clear();
         CompoundTag local1_1_m9db3928924bf16f1 = NbtIo.read(this.minecraft.gameDirectory.toPath().resolve("servers.dat"));
         if (local1_1_m9db3928924bf16f1 == null) {
            return;
         }

         ListTag local2_4_m9db3928924bf16f1 = local1_1_m9db3928924bf16f1.getList("servers", 10);

         for (int local3_5_m9db3928924bf16f1 = 0; local3_5_m9db3928924bf16f1 < local2_4_m9db3928924bf16f1.size(); local3_5_m9db3928924bf16f1++) {
            CompoundTag local4_6_m9db3928924bf16f1 = local2_4_m9db3928924bf16f1.getCompound(local3_5_m9db3928924bf16f1);
            ServerData local5_7_m9db3928924bf16f1 = ServerData.read(local4_6_m9db3928924bf16f1);
            if (local4_6_m9db3928924bf16f1.getBoolean("hidden")) {
               this.hiddenServerList.add(local5_7_m9db3928924bf16f1);
            } else {
               this.serverList.add(local5_7_m9db3928924bf16f1);
            }
         }
      } catch (Exception local1_12_m9db3928924bf16f1) {
         LOGGER.error("Couldn't load server list", local1_12_m9db3928924bf16f1);
      }
   }

   public void remove(ServerData arg0_mc36fcac08c8b346e) {
      if (!this.serverList.remove(arg0_mc36fcac08c8b346e)) {
         this.hiddenServerList.remove(arg0_mc36fcac08c8b346e);
      }
   }

   public ServerData get(int arg0_m54217b487f941410) {
      return this.serverList.get(arg0_m54217b487f941410);
   }

   private static boolean set(ServerData arg0_mcf769071309b5b46, List<ServerData> arg1_mcf769071309b5b46) {
      for (int local2_1_mcf769071309b5b46 = 0; local2_1_mcf769071309b5b46 < arg1_mcf769071309b5b46.size(); local2_1_mcf769071309b5b46++) {
         ServerData local3_2_mcf769071309b5b46 = arg1_mcf769071309b5b46.get(local2_1_mcf769071309b5b46);
         if (Objects.equals(local3_2_mcf769071309b5b46.name, arg0_mcf769071309b5b46.name) && local3_2_mcf769071309b5b46.ip.equals(arg0_mcf769071309b5b46.ip)) {
            arg1_mcf769071309b5b46.set(local2_1_mcf769071309b5b46, arg0_mcf769071309b5b46);
            return true;
         }
      }

      return false;
   }

   public void swap(int arg0_mcfd34fa6b66fa7e7, int arg1_mcfd34fa6b66fa7e7) {
      ServerData local3_1_mcfd34fa6b66fa7e7 = this.get(arg0_mcfd34fa6b66fa7e7);
      this.serverList.set(arg0_mcfd34fa6b66fa7e7, this.get(arg1_mcfd34fa6b66fa7e7));
      this.serverList.set(arg1_mcfd34fa6b66fa7e7, local3_1_mcfd34fa6b66fa7e7);
      this.save();
   }

   public void add(ServerData arg0_mfd8288d120b9edce, boolean arg1_mfd8288d120b9edce) {
      if (arg1_mfd8288d120b9edce) {
         this.hiddenServerList.add(0, arg0_mfd8288d120b9edce);

         while (this.hiddenServerList.size() > 16) {
            this.hiddenServerList.remove(this.hiddenServerList.size() - 1);
         }
      } else {
         this.serverList.add(arg0_mfd8288d120b9edce);
      }
   }

   public void replace(int arg0_mb08cdf8d7cbf0963, ServerData arg1_mb08cdf8d7cbf0963) {
      this.serverList.set(arg0_mb08cdf8d7cbf0963, arg1_mb08cdf8d7cbf0963);
   }

   public void save() {
      try {
         ListTag local1_1_m53eafb4847a836bc = new ListTag();

         for (ServerData local3_3_m53eafb4847a836bc : this.serverList) {
            CompoundTag local4_4_m53eafb4847a836bc = local3_3_m53eafb4847a836bc.write();
            local4_4_m53eafb4847a836bc.putBoolean("hidden", false);
            local1_1_m53eafb4847a836bc.add(local4_4_m53eafb4847a836bc);
         }

         for (ServerData local3_8_m53eafb4847a836bc : this.hiddenServerList) {
            CompoundTag local4_9_m53eafb4847a836bc = local3_8_m53eafb4847a836bc.write();
            local4_9_m53eafb4847a836bc.putBoolean("hidden", true);
            local1_1_m53eafb4847a836bc.add(local4_9_m53eafb4847a836bc);
         }

         CompoundTag local2_12_m53eafb4847a836bc = new CompoundTag();
         local2_12_m53eafb4847a836bc.put("servers", local1_1_m53eafb4847a836bc);
         Path local3_13_m53eafb4847a836bc = this.minecraft.gameDirectory.toPath();
         Path local4_14_m53eafb4847a836bc = Files.createTempFile(local3_13_m53eafb4847a836bc, "servers", ".dat");
         NbtIo.write(local2_12_m53eafb4847a836bc, local4_14_m53eafb4847a836bc);
         Path local5_15_m53eafb4847a836bc = local3_13_m53eafb4847a836bc.resolve("servers.dat_old");
         Path local6_16_m53eafb4847a836bc = local3_13_m53eafb4847a836bc.resolve("servers.dat");
         Util.safeReplaceFile(local6_16_m53eafb4847a836bc, local4_14_m53eafb4847a836bc, local5_15_m53eafb4847a836bc);
      } catch (Exception local1_19_m53eafb4847a836bc) {
         LOGGER.error("Couldn't save server list", local1_19_m53eafb4847a836bc);
      }
   }

   @Nullable
   public ServerData get(String arg0_mf0eae4cf13679831) {
      for (ServerData local3_2_mf0eae4cf13679831 : this.serverList) {
         if (local3_2_mf0eae4cf13679831.ip.equals(arg0_mf0eae4cf13679831)) {
            return local3_2_mf0eae4cf13679831;
         }
      }

      for (ServerData local3_6_mf0eae4cf13679831 : this.hiddenServerList) {
         if (local3_6_mf0eae4cf13679831.ip.equals(arg0_mf0eae4cf13679831)) {
            return local3_6_mf0eae4cf13679831;
         }
      }

      return null;
   }

   public static void saveSingleServer(ServerData arg0_m0dd51a85a65e3b00) {
      IO_EXECUTOR.schedule(() -> {
         ServerList local1_1_me8013865cbb0254d = new ServerList(Minecraft.getInstance());
         local1_1_me8013865cbb0254d.load();
         if (!set(arg0_m0dd51a85a65e3b00, local1_1_me8013865cbb0254d.serverList)) {
            set(arg0_m0dd51a85a65e3b00, local1_1_me8013865cbb0254d.hiddenServerList);
         }

         local1_1_me8013865cbb0254d.save();
      });
   }

   public int size() {
      return this.serverList.size();
   }
}
