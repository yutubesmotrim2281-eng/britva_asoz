package net.minecraft.server.players;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.io.Files;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.ProfileLookupCallback;
import com.mojang.authlib.yggdrasil.ProfileNotFoundException;
import com.mojang.logging.LogUtils;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.text.ParseException;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.dedicated.DedicatedServer;
import net.minecraft.util.StringUtil;
import net.minecraft.world.level.storage.LevelResource;
import org.slf4j.Logger;

public class OldUsersConverter {
   static final Logger LOGGER = LogUtils.getLogger();
   public static final File OLD_IPBANLIST = new File("banned-ips.txt");
   public static final File OLD_USERBANLIST = new File("banned-players.txt");
   public static final File OLD_OPLIST = new File("ops.txt");
   public static final File OLD_WHITELIST = new File("white-list.txt");

   public static boolean convertUserBanlist(final MinecraftServer arg0_m79e59b5e03815eb0) {
      final UserBanList local1_1_m79e59b5e03815eb0 = new UserBanList(PlayerList.USERBANLIST_FILE);
      if (OLD_USERBANLIST.exists() && OLD_USERBANLIST.isFile()) {
         if (local1_1_m79e59b5e03815eb0.getFile().exists()) {
            try {
               local1_1_m79e59b5e03815eb0.load();
            } catch (IOException local2_5_m79e59b5e03815eb0) {
               LOGGER.warn("Could not load existing file {}", local1_1_m79e59b5e03815eb0.getFile().getName(), local2_5_m79e59b5e03815eb0);
            }
         }

         try {
            final Map<String, String[]> local2_7_m79e59b5e03815eb0 = Maps.newHashMap();
            readOldListFormat(OLD_USERBANLIST, local2_7_m79e59b5e03815eb0);
            ProfileLookupCallback local3_8_m79e59b5e03815eb0 = new ProfileLookupCallback() {
               @Override
               public void onProfileLookupFailed(String var1, Exception var2) {
                  OldUsersConverter.LOGGER.warn("Could not lookup user banlist entry for {}", var1, var2);
                  if (!(var2 instanceof ProfileNotFoundException)) {
                     throw new OldUsersConverter.ConversionError("Could not request user " + var1 + " from backend systems", var2);
                  }
               }

               @Override
               public void onProfileLookupSucceeded(GameProfile var1) {
                  arg0_m79e59b5e03815eb0.getProfileCache().add(var1);
                  String[] var2 = local2_7_m79e59b5e03815eb0.get(var1.getName().toLowerCase(Locale.ROOT));
                  if (var2 == null) {
                     OldUsersConverter.LOGGER.warn("Could not convert user banlist entry for {}", var1.getName());
                     throw new OldUsersConverter.ConversionError("Profile not in the conversionlist");
                  }

                  Date var3 = var2.length > 1 ? OldUsersConverter.parseDate(var2[1], null) : null;
                  String var4 = var2.length > 2 ? var2[2] : null;
                  Date var5 = var2.length > 3 ? OldUsersConverter.parseDate(var2[3], null) : null;
                  String var6 = var2.length > 4 ? var2[4] : null;
                  local1_1_m79e59b5e03815eb0.add(new UserBanListEntry(var1, var3, var4, var5, var6));
               }
            };
            lookupPlayers(arg0_m79e59b5e03815eb0, local2_7_m79e59b5e03815eb0.keySet(), local3_8_m79e59b5e03815eb0);
            local1_1_m79e59b5e03815eb0.save();
            renameOldFile(OLD_USERBANLIST);
            return true;
         } catch (IOException local2_11_m79e59b5e03815eb0) {
            LOGGER.warn("Could not read old user banlist to convert it!", local2_11_m79e59b5e03815eb0);
            return false;
         } catch (OldUsersConverter.ConversionError local2_13_m79e59b5e03815eb0) {
            LOGGER.error("Conversion failed, please try again later", local2_13_m79e59b5e03815eb0);
            return false;
         }
      } else {
         return true;
      }
   }

   @Nullable
   public static UUID convertMobOwnerIfNecessary(final MinecraftServer arg0_ma11ffedf917fcd52, String arg1_ma11ffedf917fcd52) {
      if (!StringUtil.isNullOrEmpty(arg1_ma11ffedf917fcd52) && arg1_ma11ffedf917fcd52.length() <= 16) {
         Optional<UUID> local2_1_ma11ffedf917fcd52 = arg0_ma11ffedf917fcd52.getProfileCache().get(arg1_ma11ffedf917fcd52).map(GameProfile::getId);
         if (local2_1_ma11ffedf917fcd52.isPresent()) {
            return local2_1_ma11ffedf917fcd52.get();
         } else if (!arg0_ma11ffedf917fcd52.isSingleplayer() && arg0_ma11ffedf917fcd52.usesAuthentication()) {
            final List<GameProfile> local3_3_ma11ffedf917fcd52 = Lists.newArrayList();
            ProfileLookupCallback local4_4_ma11ffedf917fcd52 = new ProfileLookupCallback() {
               @Override
               public void onProfileLookupFailed(String var1, Exception var2) {
                  OldUsersConverter.LOGGER.warn("Could not lookup user whitelist entry for {}", var1, var2);
               }

               @Override
               public void onProfileLookupSucceeded(GameProfile var1) {
                  arg0_ma11ffedf917fcd52.getProfileCache().add(var1);
                  local3_3_ma11ffedf917fcd52.add(var1);
               }
            };
            lookupPlayers(arg0_ma11ffedf917fcd52, Lists.newArrayList(arg1_ma11ffedf917fcd52), local4_4_ma11ffedf917fcd52);
            return !local3_3_ma11ffedf917fcd52.isEmpty() ? local3_3_ma11ffedf917fcd52.get(0).getId() : null;
         } else {
            return UUIDUtil.createOfflinePlayerUUID(arg1_ma11ffedf917fcd52);
         }
      } else {
         try {
            return UUID.fromString(arg1_ma11ffedf917fcd52);
         } catch (IllegalArgumentException local2_11_ma11ffedf917fcd52) {
            return null;
         }
      }
   }

   public static boolean serverReadyAfterUserconversion(MinecraftServer arg0_mbe6ca79fe307f364) {
      boolean local1_1_mbe6ca79fe307f364 = areOldUserlistsRemoved();
      return local1_1_mbe6ca79fe307f364 && areOldPlayersConverted(arg0_mbe6ca79fe307f364);
   }

   static Date parseDate(String arg0_m1d628199f7fc2b75, Date arg1_m1d628199f7fc2b75) {
      Date local2_1_m1d628199f7fc2b75;
      try {
         local2_1_m1d628199f7fc2b75 = BanListEntry.DATE_FORMAT.parse(arg0_m1d628199f7fc2b75);
      } catch (ParseException local3_3_m1d628199f7fc2b75) {
         local2_1_m1d628199f7fc2b75 = arg1_m1d628199f7fc2b75;
      }

      return local2_1_m1d628199f7fc2b75;
   }

   public static boolean convertWhiteList(final MinecraftServer arg0_m4c16d7f969fa1bde) {
      final UserWhiteList local1_1_m4c16d7f969fa1bde = new UserWhiteList(PlayerList.WHITELIST_FILE);
      if (OLD_WHITELIST.exists() && OLD_WHITELIST.isFile()) {
         if (local1_1_m4c16d7f969fa1bde.getFile().exists()) {
            try {
               local1_1_m4c16d7f969fa1bde.load();
            } catch (IOException local2_5_m4c16d7f969fa1bde) {
               LOGGER.warn("Could not load existing file {}", local1_1_m4c16d7f969fa1bde.getFile().getName(), local2_5_m4c16d7f969fa1bde);
            }
         }

         try {
            List<String> local2_7_m4c16d7f969fa1bde = Files.readLines(OLD_WHITELIST, StandardCharsets.UTF_8);
            ProfileLookupCallback local3_8_m4c16d7f969fa1bde = new ProfileLookupCallback() {
               @Override
               public void onProfileLookupSucceeded(GameProfile var1) {
                  arg0_m4c16d7f969fa1bde.getProfileCache().add(var1);
                  local1_1_m4c16d7f969fa1bde.add(new UserWhiteListEntry(var1));
               }

               @Override
               public void onProfileLookupFailed(String var1, Exception var2) {
                  OldUsersConverter.LOGGER.warn("Could not lookup user whitelist entry for {}", var1, var2);
                  if (!(var2 instanceof ProfileNotFoundException)) {
                     throw new OldUsersConverter.ConversionError("Could not request user " + var1 + " from backend systems", var2);
                  }
               }
            };
            lookupPlayers(arg0_m4c16d7f969fa1bde, local2_7_m4c16d7f969fa1bde, local3_8_m4c16d7f969fa1bde);
            local1_1_m4c16d7f969fa1bde.save();
            renameOldFile(OLD_WHITELIST);
            return true;
         } catch (IOException local2_11_m4c16d7f969fa1bde) {
            LOGGER.warn("Could not read old whitelist to convert it!", local2_11_m4c16d7f969fa1bde);
            return false;
         } catch (OldUsersConverter.ConversionError local2_13_m4c16d7f969fa1bde) {
            LOGGER.error("Conversion failed, please try again later", local2_13_m4c16d7f969fa1bde);
            return false;
         }
      } else {
         return true;
      }
   }

   private static File getWorldPlayersDirectory(MinecraftServer arg0_m3a9ad1dd6e4f1610) {
      return arg0_m3a9ad1dd6e4f1610.getWorldPath(LevelResource.PLAYER_OLD_DATA_DIR).toFile();
   }

   private static boolean areOldUserlistsRemoved() {
      boolean local0_0_m36ad753a3b4389e3 = false;
      if (OLD_USERBANLIST.exists() && OLD_USERBANLIST.isFile()) {
         local0_0_m36ad753a3b4389e3 = true;
      }

      boolean local1_2_m36ad753a3b4389e3 = false;
      if (OLD_IPBANLIST.exists() && OLD_IPBANLIST.isFile()) {
         local1_2_m36ad753a3b4389e3 = true;
      }

      boolean local2_4_m36ad753a3b4389e3 = false;
      if (OLD_OPLIST.exists() && OLD_OPLIST.isFile()) {
         local2_4_m36ad753a3b4389e3 = true;
      }

      boolean local3_6_m36ad753a3b4389e3 = false;
      if (OLD_WHITELIST.exists() && OLD_WHITELIST.isFile()) {
         local3_6_m36ad753a3b4389e3 = true;
      }

      if (!local0_0_m36ad753a3b4389e3 && !local1_2_m36ad753a3b4389e3 && !local2_4_m36ad753a3b4389e3 && !local3_6_m36ad753a3b4389e3) {
         return true;
      }

      LOGGER.warn("**** FAILED TO START THE SERVER AFTER ACCOUNT CONVERSION!");
      LOGGER.warn("** please remove the following files and restart the server:");
      if (local0_0_m36ad753a3b4389e3) {
         LOGGER.warn("* {}", OLD_USERBANLIST.getName());
      }

      if (local1_2_m36ad753a3b4389e3) {
         LOGGER.warn("* {}", OLD_IPBANLIST.getName());
      }

      if (local2_4_m36ad753a3b4389e3) {
         LOGGER.warn("* {}", OLD_OPLIST.getName());
      }

      if (local3_6_m36ad753a3b4389e3) {
         LOGGER.warn("* {}", OLD_WHITELIST.getName());
      }

      return false;
   }

   static List<String> readOldListFormat(File arg0_m75891802bc77a5c6, Map<String, String[]> arg1_m75891802bc77a5c6) throws IOException {
      List<String> local2_1_m75891802bc77a5c6 = Files.readLines(arg0_m75891802bc77a5c6, StandardCharsets.UTF_8);

      for (String local4_3_m75891802bc77a5c6 : local2_1_m75891802bc77a5c6) {
         local4_3_m75891802bc77a5c6 = local4_3_m75891802bc77a5c6.trim();
         if (!local4_3_m75891802bc77a5c6.startsWith("#") && local4_3_m75891802bc77a5c6.length() >= 1) {
            String[] local5_4_m75891802bc77a5c6 = local4_3_m75891802bc77a5c6.split("\\|");
            arg1_m75891802bc77a5c6.put(local5_4_m75891802bc77a5c6[0].toLowerCase(Locale.ROOT), local5_4_m75891802bc77a5c6);
         }
      }

      return local2_1_m75891802bc77a5c6;
   }

   public static boolean convertIpBanlist(MinecraftServer arg0_mc1c6f79706ecc39d) {
      IpBanList local1_1_mc1c6f79706ecc39d = new IpBanList(PlayerList.IPBANLIST_FILE);
      if (OLD_IPBANLIST.exists() && OLD_IPBANLIST.isFile()) {
         if (local1_1_mc1c6f79706ecc39d.getFile().exists()) {
            try {
               local1_1_mc1c6f79706ecc39d.load();
            } catch (IOException local2_5_mc1c6f79706ecc39d) {
               LOGGER.warn("Could not load existing file {}", local1_1_mc1c6f79706ecc39d.getFile().getName(), local2_5_mc1c6f79706ecc39d);
            }
         }

         try {
            Map<String, String[]> local2_7_mc1c6f79706ecc39d = Maps.newHashMap();
            readOldListFormat(OLD_IPBANLIST, local2_7_mc1c6f79706ecc39d);

            for (String local4_9_mc1c6f79706ecc39d : local2_7_mc1c6f79706ecc39d.keySet()) {
               String[] local5_10_mc1c6f79706ecc39d = local2_7_mc1c6f79706ecc39d.get(local4_9_mc1c6f79706ecc39d);
               Date local6_13_mc1c6f79706ecc39d = local5_10_mc1c6f79706ecc39d.length > 1 ? parseDate(local5_10_mc1c6f79706ecc39d[1], null) : null;
               String local7_16_mc1c6f79706ecc39d = local5_10_mc1c6f79706ecc39d.length > 2 ? local5_10_mc1c6f79706ecc39d[2] : null;
               Date local8_19_mc1c6f79706ecc39d = local5_10_mc1c6f79706ecc39d.length > 3 ? parseDate(local5_10_mc1c6f79706ecc39d[3], null) : null;
               String local9_22_mc1c6f79706ecc39d = local5_10_mc1c6f79706ecc39d.length > 4 ? local5_10_mc1c6f79706ecc39d[4] : null;
               local1_1_mc1c6f79706ecc39d.add(
                  new IpBanListEntry(
                     local4_9_mc1c6f79706ecc39d,
                     local6_13_mc1c6f79706ecc39d,
                     local7_16_mc1c6f79706ecc39d,
                     local8_19_mc1c6f79706ecc39d,
                     local9_22_mc1c6f79706ecc39d
                  )
               );
            }

            local1_1_mc1c6f79706ecc39d.save();
            renameOldFile(OLD_IPBANLIST);
            return true;
         } catch (IOException local2_27_mc1c6f79706ecc39d) {
            LOGGER.warn("Could not parse old ip banlist to convert it!", local2_27_mc1c6f79706ecc39d);
            return false;
         }
      } else {
         return true;
      }
   }

   private static boolean areOldPlayersConverted(MinecraftServer arg0_m3b91a8df6dab6703) {
      File local1_1_m3b91a8df6dab6703 = getWorldPlayersDirectory(arg0_m3b91a8df6dab6703);
      if (local1_1_m3b91a8df6dab6703.exists()
         && local1_1_m3b91a8df6dab6703.isDirectory()
         && (local1_1_m3b91a8df6dab6703.list().length > 0 || !local1_1_m3b91a8df6dab6703.delete())) {
         LOGGER.warn("**** DETECTED OLD PLAYER DIRECTORY IN THE WORLD SAVE");
         LOGGER.warn("**** THIS USUALLY HAPPENS WHEN THE AUTOMATIC CONVERSION FAILED IN SOME WAY");
         LOGGER.warn("** please restart the server and if the problem persists, remove the directory '{}'", local1_1_m3b91a8df6dab6703.getPath());
         return false;
      } else {
         return true;
      }
   }

   static void ensureDirectoryExists(File arg0_m72e7a124acb85205) {
      if (arg0_m72e7a124acb85205.exists()) {
         if (!arg0_m72e7a124acb85205.isDirectory()) {
            throw new OldUsersConverter.ConversionError("Can't create directory " + arg0_m72e7a124acb85205.getName() + " in world save directory.");
         }
      } else if (!arg0_m72e7a124acb85205.mkdirs()) {
         throw new OldUsersConverter.ConversionError("Can't create directory " + arg0_m72e7a124acb85205.getName() + " in world save directory.");
      }
   }

   public static boolean convertOpsList(final MinecraftServer arg0_m969d8eb8ab00783f) {
      final ServerOpList local1_1_m969d8eb8ab00783f = new ServerOpList(PlayerList.OPLIST_FILE);
      if (OLD_OPLIST.exists() && OLD_OPLIST.isFile()) {
         if (local1_1_m969d8eb8ab00783f.getFile().exists()) {
            try {
               local1_1_m969d8eb8ab00783f.load();
            } catch (IOException local2_5_m969d8eb8ab00783f) {
               LOGGER.warn("Could not load existing file {}", local1_1_m969d8eb8ab00783f.getFile().getName(), local2_5_m969d8eb8ab00783f);
            }
         }

         try {
            List<String> local2_7_m969d8eb8ab00783f = Files.readLines(OLD_OPLIST, StandardCharsets.UTF_8);
            ProfileLookupCallback local3_8_m969d8eb8ab00783f = new ProfileLookupCallback() {
               @Override
               public void onProfileLookupSucceeded(GameProfile var1) {
                  arg0_m969d8eb8ab00783f.getProfileCache().add(var1);
                  local1_1_m969d8eb8ab00783f.add(new ServerOpListEntry(var1, arg0_m969d8eb8ab00783f.getOperatorUserPermissionLevel(), false));
               }

               @Override
               public void onProfileLookupFailed(String var1, Exception var2) {
                  OldUsersConverter.LOGGER.warn("Could not lookup oplist entry for {}", var1, var2);
                  if (!(var2 instanceof ProfileNotFoundException)) {
                     throw new OldUsersConverter.ConversionError("Could not request user " + var1 + " from backend systems", var2);
                  }
               }
            };
            lookupPlayers(arg0_m969d8eb8ab00783f, local2_7_m969d8eb8ab00783f, local3_8_m969d8eb8ab00783f);
            local1_1_m969d8eb8ab00783f.save();
            renameOldFile(OLD_OPLIST);
            return true;
         } catch (IOException local2_11_m969d8eb8ab00783f) {
            LOGGER.warn("Could not read old oplist to convert it!", local2_11_m969d8eb8ab00783f);
            return false;
         } catch (OldUsersConverter.ConversionError local2_13_m969d8eb8ab00783f) {
            LOGGER.error("Conversion failed, please try again later", local2_13_m969d8eb8ab00783f);
            return false;
         }
      } else {
         return true;
      }
   }

   public static boolean convertPlayers(final DedicatedServer arg0_m14d1d061eac98e1b) {
      final File local1_1_m14d1d061eac98e1b = getWorldPlayersDirectory(arg0_m14d1d061eac98e1b);
      final File local2_2_m14d1d061eac98e1b = new File(local1_1_m14d1d061eac98e1b.getParentFile(), "playerdata");
      final File local3_3_m14d1d061eac98e1b = new File(local1_1_m14d1d061eac98e1b.getParentFile(), "unknownplayers");
      if (local1_1_m14d1d061eac98e1b.exists() && local1_1_m14d1d061eac98e1b.isDirectory()) {
         File[] local4_4_m14d1d061eac98e1b = local1_1_m14d1d061eac98e1b.listFiles();
         List<String> local5_5_m14d1d061eac98e1b = Lists.newArrayList();

         for (File local9_7_m14d1d061eac98e1b : local4_4_m14d1d061eac98e1b) {
            String local10_8_m14d1d061eac98e1b = local9_7_m14d1d061eac98e1b.getName();
            if (local10_8_m14d1d061eac98e1b.toLowerCase(Locale.ROOT).endsWith(".dat")) {
               String local11_9_m14d1d061eac98e1b = local10_8_m14d1d061eac98e1b.substring(0, local10_8_m14d1d061eac98e1b.length() - ".dat".length());
               if (!local11_9_m14d1d061eac98e1b.isEmpty()) {
                  local5_5_m14d1d061eac98e1b.add(local11_9_m14d1d061eac98e1b);
               }
            }
         }

         try {
            final String[] local6_12_m14d1d061eac98e1b = local5_5_m14d1d061eac98e1b.toArray(new String[local5_5_m14d1d061eac98e1b.size()]);
            ProfileLookupCallback local7_13_m14d1d061eac98e1b = new ProfileLookupCallback() {
               private String getFileNameForProfile(String var1) {
                  String var2 = null;

                  for (String var6 : local6_12_m14d1d061eac98e1b) {
                     if (var6 != null && var6.equalsIgnoreCase(var1)) {
                        var2 = var6;
                        break;
                     }
                  }

                  if (var2 == null) {
                     throw new OldUsersConverter.ConversionError("Could not find the filename for " + var1 + " anymore");
                  } else {
                     return var2;
                  }
               }

               private void movePlayerFile(File var1, String var2, String var3) {
                  File var4 = new File(local1_1_m14d1d061eac98e1b, var2 + ".dat");
                  File var5 = new File(var1, var3 + ".dat");
                  OldUsersConverter.ensureDirectoryExists(var1);
                  if (!var4.renameTo(var5)) {
                     throw new OldUsersConverter.ConversionError("Could not convert file for " + var2);
                  }
               }

               @Override
               public void onProfileLookupFailed(String var1, Exception var2) {
                  OldUsersConverter.LOGGER.warn("Could not lookup user uuid for {}", var1, var2);
                  if (var2 instanceof ProfileNotFoundException) {
                     String var3 = this.getFileNameForProfile(var1);
                     this.movePlayerFile(local3_3_m14d1d061eac98e1b, var3, var3);
                  } else {
                     throw new OldUsersConverter.ConversionError("Could not request user " + var1 + " from backend systems", var2);
                  }
               }

               @Override
               public void onProfileLookupSucceeded(GameProfile var1) {
                  arg0_m14d1d061eac98e1b.getProfileCache().add(var1);
                  UUID var2 = var1.getId();
                  this.movePlayerFile(local2_2_m14d1d061eac98e1b, this.getFileNameForProfile(var1.getName()), var2.toString());
               }
            };
            lookupPlayers(arg0_m14d1d061eac98e1b, Lists.newArrayList(local6_12_m14d1d061eac98e1b), local7_13_m14d1d061eac98e1b);
            return true;
         } catch (OldUsersConverter.ConversionError local6_16_m14d1d061eac98e1b) {
            LOGGER.error("Conversion failed, please try again later", local6_16_m14d1d061eac98e1b);
            return false;
         }
      } else {
         return true;
      }
   }

   private static void lookupPlayers(
      MinecraftServer arg0_m519491824c534b87, Collection<String> arg1_m519491824c534b87, ProfileLookupCallback arg2_m519491824c534b87
   ) {
      String[] local3_1_m519491824c534b87 = arg1_m519491824c534b87.stream()
         .filter(arg0_m035cb9d6ddb58038 -> !StringUtil.isNullOrEmpty(arg0_m035cb9d6ddb58038))
         .toArray(String[]::new);
      if (arg0_m519491824c534b87.usesAuthentication()) {
         arg0_m519491824c534b87.getProfileRepository().findProfilesByNames(local3_1_m519491824c534b87, arg2_m519491824c534b87);
      } else {
         for (String local7_4_m519491824c534b87 : local3_1_m519491824c534b87) {
            arg2_m519491824c534b87.onProfileLookupSucceeded(UUIDUtil.createOfflineProfile(local7_4_m519491824c534b87));
         }
      }
   }

   private static void renameOldFile(File arg0_mbb435477263722d3) {
      File local1_1_mbb435477263722d3 = new File(arg0_mbb435477263722d3.getName() + ".converted");
      arg0_mbb435477263722d3.renameTo(local1_1_mbb435477263722d3);
   }

   static class ConversionError extends RuntimeException {
      ConversionError(String var1) {
         super(var1);
      }

      ConversionError(String var1, Throwable var2) {
         super(var1, var2);
      }
   }
}
