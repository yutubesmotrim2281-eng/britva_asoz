package net.minecraft.server.bossevents;

import com.google.common.collect.Sets;
import java.util.Collection;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;

public class CustomBossEvent extends ServerBossEvent {
   private final ResourceLocation id;
   private final Set<UUID> players = Sets.newHashSet();
   private int value;
   private int max = 100;
   private static final String SAVE_NAME_KEY = "Name";
   private static final String SAVE_VISIBLE_KEY = "Visible";
   private static final String SAVE_VALUE_KEY = "Value";
   private static final String SAVE_MAX_KEY = "Max";
   private static final String SAVE_COLOR_KEY = "Color";
   private static final String SAVE_OVERLAY_KEY = "Overlay";
   private static final String SAVE_DARKEN_SCREEN_KEY = "DarkenScreen";
   private static final String SAVE_PLAY_BOSS_MUSIC_KEY = "PlayBossMusic";
   private static final String SAVE_CREATE_WORLD_FOG_KEY = "CreateWorldFog";
   private static final String SAVE_PLAYERS_KEY = "Players";
   private static final String LOAD_NAME_KEY = "Name";
   private static final String LOAD_VISIBLE_KEY = "Visible";
   private static final String LOAD_VALUE_KEY = "Value";
   private static final String LOAD_MAX_KEY = "Max";
   private static final String LOAD_COLOR_KEY = "Color";
   private static final String LOAD_OVERLAY_KEY = "Overlay";
   private static final String LOAD_DARKEN_SCREEN_KEY = "DarkenScreen";
   private static final String LOAD_PLAY_BOSS_MUSIC_KEY = "PlayBossMusic";
   private static final String LOAD_CREATE_WORLD_FOG_KEY = "CreateWorldFog";
   private static final String LOAD_PLAYERS_KEY = "Players";

   public int getMax() {
      return this.max;
   }

   public void setValue(int arg0_m2523aacbf1332e0b) {
      this.value = arg0_m2523aacbf1332e0b;
      this.setProgress(Mth.clamp((float)arg0_m2523aacbf1332e0b / this.max, 0.0F, 1.0F));
   }

   public void onPlayerConnect(ServerPlayer arg0_m7b95379fa7969e33) {
      if (this.players.contains(arg0_m7b95379fa7969e33.getUUID())) {
         this.addPlayer(arg0_m7b95379fa7969e33);
      }
   }

   public final Component getDisplayName() {
      return ComponentUtils.wrapInSquareBrackets(this.getName())
         .withStyle(
            arg0_m71a15ba952e59233 -> arg0_m71a15ba952e59233.withColor(this.getColor().getFormatting())
               .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.literal(this.getTextId().toString())))
               .withInsertion(this.getTextId().toString())
         );
   }

   public void setMax(int arg0_m6a05d297757c9cfc) {
      this.max = arg0_m6a05d297757c9cfc;
      this.setProgress(Mth.clamp((float)this.value / arg0_m6a05d297757c9cfc, 0.0F, 1.0F));
   }

   public CompoundTag save(HolderLookup.Provider arg0_m5e3da6942c0c9ccd) {
      CompoundTag local2_1_m5e3da6942c0c9ccd = new CompoundTag();
      local2_1_m5e3da6942c0c9ccd.putString(SAVE_NAME_KEY, Component.Serializer.toJson(this.name, arg0_m5e3da6942c0c9ccd));
      local2_1_m5e3da6942c0c9ccd.putBoolean(SAVE_VISIBLE_KEY, this.isVisible());
      local2_1_m5e3da6942c0c9ccd.putInt(SAVE_VALUE_KEY, this.value);
      local2_1_m5e3da6942c0c9ccd.putInt(SAVE_MAX_KEY, this.max);
      local2_1_m5e3da6942c0c9ccd.putString(SAVE_COLOR_KEY, this.getColor().getName());
      local2_1_m5e3da6942c0c9ccd.putString(SAVE_OVERLAY_KEY, this.getOverlay().getName());
      local2_1_m5e3da6942c0c9ccd.putBoolean(SAVE_DARKEN_SCREEN_KEY, this.shouldDarkenScreen());
      local2_1_m5e3da6942c0c9ccd.putBoolean(SAVE_PLAY_BOSS_MUSIC_KEY, this.shouldPlayBossMusic());
      local2_1_m5e3da6942c0c9ccd.putBoolean(SAVE_CREATE_WORLD_FOG_KEY, this.shouldCreateWorldFog());
      ListTag local3_2_m5e3da6942c0c9ccd = new ListTag();

      for (UUID local5_4_m5e3da6942c0c9ccd : this.players) {
         local3_2_m5e3da6942c0c9ccd.add(NbtUtils.createUUID(local5_4_m5e3da6942c0c9ccd));
      }

      local2_1_m5e3da6942c0c9ccd.put(SAVE_PLAYERS_KEY, local3_2_m5e3da6942c0c9ccd);
      return local2_1_m5e3da6942c0c9ccd;
   }

   public void onPlayerDisconnect(ServerPlayer arg0_m89ad592a902b1c9b) {
      super.removePlayer(arg0_m89ad592a902b1c9b);
   }

   public boolean setPlayers(Collection<ServerPlayer> arg0_m32a5e24de364be68) {
      Set<UUID> local2_1_m32a5e24de364be68 = Sets.newHashSet();
      Set<ServerPlayer> local3_2_m32a5e24de364be68 = Sets.newHashSet();

      for (UUID local5_4_m32a5e24de364be68 : this.players) {
         boolean local6_5_m32a5e24de364be68 = false;

         for (ServerPlayer local8_7_m32a5e24de364be68 : arg0_m32a5e24de364be68) {
            if (local8_7_m32a5e24de364be68.getUUID().equals(local5_4_m32a5e24de364be68)) {
               local6_5_m32a5e24de364be68 = true;
               break;
            }
         }

         if (!local6_5_m32a5e24de364be68) {
            local2_1_m32a5e24de364be68.add(local5_4_m32a5e24de364be68);
         }
      }

      for (ServerPlayer local5_13_m32a5e24de364be68 : arg0_m32a5e24de364be68) {
         boolean local6_14_m32a5e24de364be68 = false;

         for (UUID local8_16_m32a5e24de364be68 : this.players) {
            if (local5_13_m32a5e24de364be68.getUUID().equals(local8_16_m32a5e24de364be68)) {
               local6_14_m32a5e24de364be68 = true;
               break;
            }
         }

         if (!local6_14_m32a5e24de364be68) {
            local3_2_m32a5e24de364be68.add(local5_13_m32a5e24de364be68);
         }
      }

      for (UUID local5_22_m32a5e24de364be68 : local2_1_m32a5e24de364be68) {
         for (ServerPlayer local7_24_m32a5e24de364be68 : this.getPlayers()) {
            if (local7_24_m32a5e24de364be68.getUUID().equals(local5_22_m32a5e24de364be68)) {
               this.removePlayer(local7_24_m32a5e24de364be68);
               break;
            }
         }

         this.players.remove(local5_22_m32a5e24de364be68);
      }

      for (ServerPlayer local5_30_m32a5e24de364be68 : local3_2_m32a5e24de364be68) {
         this.addPlayer(local5_30_m32a5e24de364be68);
      }

      return !local2_1_m32a5e24de364be68.isEmpty() || !local3_2_m32a5e24de364be68.isEmpty();
   }

   @Override
   public void removeAllPlayers() {
      super.removeAllPlayers();
      this.players.clear();
   }

   public static CustomBossEvent load(CompoundTag arg0_md81849f21a4e99ff, ResourceLocation arg1_md81849f21a4e99ff, HolderLookup.Provider arg2_md81849f21a4e99ff) {
      CustomBossEvent local3_1_md81849f21a4e99ff = new CustomBossEvent(
         arg1_md81849f21a4e99ff, Component.Serializer.fromJson(arg0_md81849f21a4e99ff.getString(LOAD_NAME_KEY), arg2_md81849f21a4e99ff)
      );
      local3_1_md81849f21a4e99ff.setVisible(arg0_md81849f21a4e99ff.getBoolean(LOAD_VISIBLE_KEY));
      local3_1_md81849f21a4e99ff.setValue(arg0_md81849f21a4e99ff.getInt(LOAD_VALUE_KEY));
      local3_1_md81849f21a4e99ff.setMax(arg0_md81849f21a4e99ff.getInt(LOAD_MAX_KEY));
      local3_1_md81849f21a4e99ff.setColor(BossEvent.BossBarColor.byName(arg0_md81849f21a4e99ff.getString(LOAD_COLOR_KEY)));
      local3_1_md81849f21a4e99ff.setOverlay(BossEvent.BossBarOverlay.byName(arg0_md81849f21a4e99ff.getString(LOAD_OVERLAY_KEY)));
      local3_1_md81849f21a4e99ff.setDarkenScreen(arg0_md81849f21a4e99ff.getBoolean(LOAD_DARKEN_SCREEN_KEY));
      local3_1_md81849f21a4e99ff.setPlayBossMusic(arg0_md81849f21a4e99ff.getBoolean(LOAD_PLAY_BOSS_MUSIC_KEY));
      local3_1_md81849f21a4e99ff.setCreateWorldFog(arg0_md81849f21a4e99ff.getBoolean(LOAD_CREATE_WORLD_FOG_KEY));

      for (Tag local5_3_md81849f21a4e99ff : arg0_md81849f21a4e99ff.getList(LOAD_PLAYERS_KEY, 11)) {
         local3_1_md81849f21a4e99ff.addOfflinePlayer(NbtUtils.loadUUID(local5_3_md81849f21a4e99ff));
      }

      return local3_1_md81849f21a4e99ff;
   }

   public int getValue() {
      return this.value;
   }

   public ResourceLocation getTextId() {
      return this.id;
   }

   @Override
   public void removePlayer(ServerPlayer arg0_md875ef9c6714390b) {
      super.removePlayer(arg0_md875ef9c6714390b);
      this.players.remove(arg0_md875ef9c6714390b.getUUID());
   }

   public void addOfflinePlayer(UUID arg0_ma9b81f50c23f32cd) {
      this.players.add(arg0_ma9b81f50c23f32cd);
   }

   @Override
   public void addPlayer(ServerPlayer arg0_m8157184043eaa173) {
      super.addPlayer(arg0_m8157184043eaa173);
      this.players.add(arg0_m8157184043eaa173.getUUID());
   }

   public CustomBossEvent(ResourceLocation arg0_m8823054c485538a3, Component arg1_m8823054c485538a3) {
      super(arg1_m8823054c485538a3, BossEvent.BossBarColor.WHITE, BossEvent.BossBarOverlay.PROGRESS);
      this.id = arg0_m8823054c485538a3;
      this.setProgress(0.0F);
   }
}
