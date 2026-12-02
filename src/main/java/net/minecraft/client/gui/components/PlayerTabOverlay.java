package net.minecraft.client.gui.components;

import britva.client.module.impl.utils.BetterMinecraft;
import com.mojang.authlib.GameProfile;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.Optionull;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.numbers.NumberFormat;
import net.minecraft.network.chat.numbers.StyledFormat;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.ReadOnlyScoreInfo;
import net.minecraft.world.scores.ScoreHolder;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import sg.DurationAnimation;
import sg.DurationEasings;

@OnlyIn(Dist.CLIENT)
public class PlayerTabOverlay {
   private static final ResourceLocation PING_UNKNOWN_SPRITE = ResourceLocation.withDefaultNamespace("icon/ping_unknown");
   private static final ResourceLocation PING_1_SPRITE = ResourceLocation.withDefaultNamespace("icon/ping_1");
   private static final ResourceLocation PING_2_SPRITE = ResourceLocation.withDefaultNamespace("icon/ping_2");
   private static final ResourceLocation PING_3_SPRITE = ResourceLocation.withDefaultNamespace("icon/ping_3");
   private static final ResourceLocation PING_4_SPRITE = ResourceLocation.withDefaultNamespace("icon/ping_4");
   private static final ResourceLocation PING_5_SPRITE = ResourceLocation.withDefaultNamespace("icon/ping_5");
   private static final ResourceLocation HEART_CONTAINER_BLINKING_SPRITE = ResourceLocation.withDefaultNamespace("hud/heart/container_blinking");
   private static final ResourceLocation HEART_CONTAINER_SPRITE = ResourceLocation.withDefaultNamespace("hud/heart/container");
   private static final ResourceLocation HEART_FULL_BLINKING_SPRITE = ResourceLocation.withDefaultNamespace("hud/heart/full_blinking");
   private static final ResourceLocation HEART_HALF_BLINKING_SPRITE = ResourceLocation.withDefaultNamespace("hud/heart/half_blinking");
   private static final ResourceLocation HEART_ABSORBING_FULL_BLINKING_SPRITE = ResourceLocation.withDefaultNamespace("hud/heart/absorbing_full_blinking");
   private static final ResourceLocation HEART_FULL_SPRITE = ResourceLocation.withDefaultNamespace("hud/heart/full");
   private static final ResourceLocation HEART_ABSORBING_HALF_BLINKING_SPRITE = ResourceLocation.withDefaultNamespace("hud/heart/absorbing_half_blinking");
   private static final ResourceLocation HEART_HALF_SPRITE = ResourceLocation.withDefaultNamespace("hud/heart/half");
   private static final Comparator<PlayerInfo> PLAYER_COMPARATOR = Comparator.<PlayerInfo>comparingInt(
         arg0_mdac750ac8f570c95 -> -arg0_mdac750ac8f570c95.getTabListOrder()
      )
      .thenComparingInt(arg0_m3d860d4b16b8f384 -> arg0_m3d860d4b16b8f384.getGameMode() == GameType.SPECTATOR ? 1 : 0)
      .thenComparing(arg0_m7ab970bb5c9a9f74 -> Optionull.mapOrDefault(arg0_m7ab970bb5c9a9f74.getTeam(), PlayerTeam::getName, ""))
      .thenComparing(arg0_m8d2e6486cc1d46dd -> arg0_m8d2e6486cc1d46dd.getProfile().getName(), String::compareToIgnoreCase);
   public static final int MAX_ROWS_PER_COL = 20;
   private final Minecraft minecraft;
   private final Gui gui;
   @Nullable
   private Component footer;
   @Nullable
   private Component header;
   private boolean visible;
   private final Map<UUID, PlayerTabOverlay.HealthState> healthStates = new Object2ObjectOpenHashMap<>();
   public final sg.DurationAnimation animation = new sg.DurationAnimation().setDuration(Duration.ofMillis(150L)).setEasing(sg.DurationEasings.SINE_OUT);

   private void renderTablistScore(
      Objective arg0_m65dcf6ec03dc0d54,
      int arg1_m65dcf6ec03dc0d54,
      PlayerTabOverlay.ScoreDisplayEntry arg2_m65dcf6ec03dc0d54,
      int arg3_m65dcf6ec03dc0d54,
      int arg4_m65dcf6ec03dc0d54,
      UUID arg5_m65dcf6ec03dc0d54,
      GuiGraphics arg6_m65dcf6ec03dc0d54
   ) {
      if (arg0_m65dcf6ec03dc0d54.getRenderType() == ObjectiveCriteria.RenderType.HEARTS) {
         this.renderTablistHearts(
            arg1_m65dcf6ec03dc0d54,
            arg3_m65dcf6ec03dc0d54,
            arg4_m65dcf6ec03dc0d54,
            arg5_m65dcf6ec03dc0d54,
            arg6_m65dcf6ec03dc0d54,
            arg2_m65dcf6ec03dc0d54.score
         );
      } else if (arg2_m65dcf6ec03dc0d54.formattedScore != null) {
         arg6_m65dcf6ec03dc0d54.drawString(
            this.minecraft.font,
            arg2_m65dcf6ec03dc0d54.formattedScore,
            arg4_m65dcf6ec03dc0d54 - arg2_m65dcf6ec03dc0d54.scoreWidth,
            arg1_m65dcf6ec03dc0d54,
            16777215
         );
      }
   }

   @Nullable
   public Component getHeader() {
      return this.header;
   }

   public void setHeader(@Nullable Component arg0_mfe8174a7ad301c68) {
      this.header = arg0_mfe8174a7ad301c68;
   }

   public Component getNameForDisplay(PlayerInfo arg0_mddfa788d9a02d1bb) {
      return arg0_mddfa788d9a02d1bb.getTabListDisplayName() != null
         ? this.decorateName(arg0_mddfa788d9a02d1bb, arg0_mddfa788d9a02d1bb.getTabListDisplayName().copy())
         : this.decorateName(
            arg0_mddfa788d9a02d1bb,
            PlayerTeam.formatNameForTeam(arg0_mddfa788d9a02d1bb.getTeam(), Component.literal(arg0_mddfa788d9a02d1bb.getProfile().getName()))
         );
   }

   public void setVisible(boolean arg0_m3c93f26b0eae26e9) {
      if (this.visible != arg0_m3c93f26b0eae26e9) {
         this.visible = arg0_m3c93f26b0eae26e9;
         if (arg0_m3c93f26b0eae26e9) {
            this.healthStates.clear();
            this.animation.reset(0.0).animate(1.0, Duration.ofMillis(250L), sg.DurationEasings.CUBIC_OUT);
            Component local2_1_m3c93f26b0eae26e9 = ComponentUtils.formatList(this.getPlayerInfos(), Component.literal(", "), this::getNameForDisplay);
            this.minecraft.getNarrator().sayNow(Component.translatable("multiplayer.player.list.narration", local2_1_m3c93f26b0eae26e9));
         } else {
            this.animation.animate(0.0, Duration.ofMillis(250L), sg.DurationEasings.CUBIC_OUT);
         }
      }
   }

   @Nullable
   public Component getFooter() {
      return this.footer;
   }

   private Component decorateName(PlayerInfo arg0_ma1f9eb70b1fd5fb7, MutableComponent arg1_ma1f9eb70b1fd5fb7) {
      return arg0_ma1f9eb70b1fd5fb7.getGameMode() == GameType.SPECTATOR ? arg1_ma1f9eb70b1fd5fb7.withStyle(ChatFormatting.ITALIC) : arg1_ma1f9eb70b1fd5fb7;
   }

   public void setFooter(@Nullable Component arg0_m62d3128b6a534516) {
      this.footer = arg0_m62d3128b6a534516;
   }

   public void reset() {
      this.header = null;
      this.footer = null;
   }

   protected void renderPingIcon(
      GuiGraphics arg0_m3fe70d35f5eb641e, int arg1_m3fe70d35f5eb641e, int arg2_m3fe70d35f5eb641e, int arg3_m3fe70d35f5eb641e, PlayerInfo arg4_m3fe70d35f5eb641e
   ) {
      boolean var12;
      label56: {
         if (BetterMinecraft.INSTANCE.get().isActiveForPrimarySession()) {
            BetterMinecraft var10000 = BetterMinecraft.INSTANCE.get();
            if (BetterMinecraft.enhancementOptions.isSelected("Таб")) {
               var12 = true;
               break label56;
            }
         }

         var12 = false;
      }

      boolean local6_3_m3fe70d35f5eb641e = var12;
      if (local6_3_m3fe70d35f5eb641e) {
         int local7_4_m3fe70d35f5eb641e = arg4_m3fe70d35f5eb641e.getLatency();
         int local8_5_m3fe70d35f5eb641e;
         if (local7_4_m3fe70d35f5eb641e < 0) {
            local8_5_m3fe70d35f5eb641e = 11184810;
         } else if (local7_4_m3fe70d35f5eb641e < 150) {
            local8_5_m3fe70d35f5eb641e = 5635925;
         } else if (local7_4_m3fe70d35f5eb641e < 300) {
            local8_5_m3fe70d35f5eb641e = 11206400;
         } else if (local7_4_m3fe70d35f5eb641e < 600) {
            local8_5_m3fe70d35f5eb641e = 16755200;
         } else if (local7_4_m3fe70d35f5eb641e < 1000) {
            local8_5_m3fe70d35f5eb641e = 16733525;
         } else {
            local8_5_m3fe70d35f5eb641e = 11141120;
         }

         String local9_18_m3fe70d35f5eb641e = local7_4_m3fe70d35f5eb641e < 0 ? "???" : local7_4_m3fe70d35f5eb641e + "ms";
         int local10_19_m3fe70d35f5eb641e = this.minecraft.font.width(local9_18_m3fe70d35f5eb641e);
         arg0_m3fe70d35f5eb641e.drawString(
            this.minecraft.font,
            local9_18_m3fe70d35f5eb641e,
            arg2_m3fe70d35f5eb641e + arg1_m3fe70d35f5eb641e - local10_19_m3fe70d35f5eb641e,
            arg3_m3fe70d35f5eb641e,
            local8_5_m3fe70d35f5eb641e
         );
      } else {
         ResourceLocation local7_22_m3fe70d35f5eb641e;
         if (arg4_m3fe70d35f5eb641e.getLatency() < 0) {
            local7_22_m3fe70d35f5eb641e = PING_UNKNOWN_SPRITE;
         } else if (arg4_m3fe70d35f5eb641e.getLatency() < 150) {
            local7_22_m3fe70d35f5eb641e = PING_5_SPRITE;
         } else if (arg4_m3fe70d35f5eb641e.getLatency() < 300) {
            local7_22_m3fe70d35f5eb641e = PING_4_SPRITE;
         } else if (arg4_m3fe70d35f5eb641e.getLatency() < 600) {
            local7_22_m3fe70d35f5eb641e = PING_3_SPRITE;
         } else if (arg4_m3fe70d35f5eb641e.getLatency() < 1000) {
            local7_22_m3fe70d35f5eb641e = PING_2_SPRITE;
         } else {
            local7_22_m3fe70d35f5eb641e = PING_1_SPRITE;
         }

         arg0_m3fe70d35f5eb641e.pose().pushPose();
         arg0_m3fe70d35f5eb641e.pose().translate(0.0F, 0.0F, 100.0F);
         arg0_m3fe70d35f5eb641e.blitSprite(
            RenderType::guiTextured, local7_22_m3fe70d35f5eb641e, arg2_m3fe70d35f5eb641e + arg1_m3fe70d35f5eb641e - 11, arg3_m3fe70d35f5eb641e, 10, 8
         );
         arg0_m3fe70d35f5eb641e.pose().popPose();
      }
   }

   private void renderTablistHearts(
      int arg0_mc7c7d16311377670,
      int arg1_mc7c7d16311377670,
      int arg2_mc7c7d16311377670,
      UUID arg3_mc7c7d16311377670,
      GuiGraphics arg4_mc7c7d16311377670,
      int arg5_mc7c7d16311377670
   ) {
      PlayerTabOverlay.HealthState local7_1_mc7c7d16311377670 = this.healthStates
         .computeIfAbsent(arg3_mc7c7d16311377670, arg1_m9bfbcec4c3550b9d -> new PlayerTabOverlay.HealthState(arg5_mc7c7d16311377670));
      local7_1_mc7c7d16311377670.update(arg5_mc7c7d16311377670, this.gui.getGuiTicks());
      int local8_2_mc7c7d16311377670 = Mth.positiveCeilDiv(Math.max(arg5_mc7c7d16311377670, local7_1_mc7c7d16311377670.displayedValue()), 2);
      int local9_3_mc7c7d16311377670 = Math.max(arg5_mc7c7d16311377670, Math.max(local7_1_mc7c7d16311377670.displayedValue(), 20)) / 2;
      boolean local10_4_mc7c7d16311377670 = local7_1_mc7c7d16311377670.isBlinking(this.gui.getGuiTicks());
      if (local8_2_mc7c7d16311377670 > 0) {
         int local11_5_mc7c7d16311377670 = Mth.floor(Math.min((float)(arg2_mc7c7d16311377670 - arg1_mc7c7d16311377670 - 4) / local9_3_mc7c7d16311377670, 9.0F));
         if (local11_5_mc7c7d16311377670 <= 3) {
            float local12_6_mc7c7d16311377670 = Mth.clamp(arg5_mc7c7d16311377670 / 20.0F, 0.0F, 1.0F);
            int local13_7_mc7c7d16311377670 = (int)((1.0F - local12_6_mc7c7d16311377670) * 255.0F) << 16 | (int)(local12_6_mc7c7d16311377670 * 255.0F) << 8;
            float local14_8_mc7c7d16311377670 = arg5_mc7c7d16311377670 / 2.0F;
            Component local15_9_mc7c7d16311377670 = Component.translatable("multiplayer.player.list.hp", local14_8_mc7c7d16311377670);
            Component local16_10_mc7c7d16311377670;
            if (arg2_mc7c7d16311377670 - this.minecraft.font.width(local15_9_mc7c7d16311377670) >= arg1_mc7c7d16311377670) {
               local16_10_mc7c7d16311377670 = local15_9_mc7c7d16311377670;
            } else {
               local16_10_mc7c7d16311377670 = Component.literal(Float.toString(local14_8_mc7c7d16311377670));
            }

            arg4_mc7c7d16311377670.drawString(
               this.minecraft.font,
               local16_10_mc7c7d16311377670,
               (arg2_mc7c7d16311377670 + arg1_mc7c7d16311377670 - this.minecraft.font.width(local16_10_mc7c7d16311377670)) / 2,
               arg0_mc7c7d16311377670,
               local13_7_mc7c7d16311377670
            );
         } else {
            ResourceLocation local12_17_mc7c7d16311377670 = local10_4_mc7c7d16311377670 ? HEART_CONTAINER_BLINKING_SPRITE : HEART_CONTAINER_SPRITE;

            for (int local13_18_mc7c7d16311377670 = local8_2_mc7c7d16311377670;
               local13_18_mc7c7d16311377670 < local9_3_mc7c7d16311377670;
               local13_18_mc7c7d16311377670++
            ) {
               arg4_mc7c7d16311377670.blitSprite(
                  RenderType::guiTextured,
                  local12_17_mc7c7d16311377670,
                  arg1_mc7c7d16311377670 + local13_18_mc7c7d16311377670 * local11_5_mc7c7d16311377670,
                  arg0_mc7c7d16311377670,
                  9,
                  9
               );
            }

            for (int local13_20_mc7c7d16311377670 = 0; local13_20_mc7c7d16311377670 < local8_2_mc7c7d16311377670; local13_20_mc7c7d16311377670++) {
               arg4_mc7c7d16311377670.blitSprite(
                  RenderType::guiTextured,
                  local12_17_mc7c7d16311377670,
                  arg1_mc7c7d16311377670 + local13_20_mc7c7d16311377670 * local11_5_mc7c7d16311377670,
                  arg0_mc7c7d16311377670,
                  9,
                  9
               );
               if (local10_4_mc7c7d16311377670) {
                  if (local13_20_mc7c7d16311377670 * 2 + 1 < local7_1_mc7c7d16311377670.displayedValue()) {
                     arg4_mc7c7d16311377670.blitSprite(
                        RenderType::guiTextured,
                        HEART_FULL_BLINKING_SPRITE,
                        arg1_mc7c7d16311377670 + local13_20_mc7c7d16311377670 * local11_5_mc7c7d16311377670,
                        arg0_mc7c7d16311377670,
                        9,
                        9
                     );
                  }

                  if (local13_20_mc7c7d16311377670 * 2 + 1 == local7_1_mc7c7d16311377670.displayedValue()) {
                     arg4_mc7c7d16311377670.blitSprite(
                        RenderType::guiTextured,
                        HEART_HALF_BLINKING_SPRITE,
                        arg1_mc7c7d16311377670 + local13_20_mc7c7d16311377670 * local11_5_mc7c7d16311377670,
                        arg0_mc7c7d16311377670,
                        9,
                        9
                     );
                  }
               }

               if (local13_20_mc7c7d16311377670 * 2 + 1 < arg5_mc7c7d16311377670) {
                  arg4_mc7c7d16311377670.blitSprite(
                     RenderType::guiTextured,
                     local13_20_mc7c7d16311377670 >= 10 ? HEART_ABSORBING_FULL_BLINKING_SPRITE : HEART_FULL_SPRITE,
                     arg1_mc7c7d16311377670 + local13_20_mc7c7d16311377670 * local11_5_mc7c7d16311377670,
                     arg0_mc7c7d16311377670,
                     9,
                     9
                  );
               }

               if (local13_20_mc7c7d16311377670 * 2 + 1 == arg5_mc7c7d16311377670) {
                  arg4_mc7c7d16311377670.blitSprite(
                     RenderType::guiTextured,
                     local13_20_mc7c7d16311377670 >= 10 ? HEART_ABSORBING_HALF_BLINKING_SPRITE : HEART_HALF_SPRITE,
                     arg1_mc7c7d16311377670 + local13_20_mc7c7d16311377670 * local11_5_mc7c7d16311377670,
                     arg0_mc7c7d16311377670,
                     9,
                     9
                  );
               }
            }
         }
      }
   }

   public List<PlayerInfo> getPlayerInfos() {
      return this.minecraft.player.connection.getListedOnlinePlayers().stream().sorted(PLAYER_COMPARATOR).limit(80L).toList();
   }

   public void render(
      GuiGraphics arg0_m9176bdc0734d6fea, int arg1_m9176bdc0734d6fea, Scoreboard arg2_m9176bdc0734d6fea, @Nullable Objective arg3_m9176bdc0734d6fea
   ) {
      boolean var63;
      label184: {
         if (BetterMinecraft.INSTANCE.get().isActiveForPrimarySession()) {
            BetterMinecraft var10000 = BetterMinecraft.INSTANCE.get();
            if (BetterMinecraft.enhancementOptions.isSelected("Таб")) {
               var63 = true;
               break label184;
            }
         }

         var63 = false;
      }

      boolean local5_3_m9176bdc0734d6fea = var63;
      this.animation.update();
      if (local5_3_m9176bdc0734d6fea) {
         float local6_4_m9176bdc0734d6fea = this.animation.floatValue();
         float local7_5_m9176bdc0734d6fea = this.minecraft.getWindow().getGuiScaledHeight();
         float local8_6_m9176bdc0734d6fea = (1.0F - local6_4_m9176bdc0734d6fea) * -local7_5_m9176bdc0734d6fea;
         arg0_m9176bdc0734d6fea.pose().pushPose();
         arg0_m9176bdc0734d6fea.pose().translate(0.0F, local8_6_m9176bdc0734d6fea, 0.0F);
      }

      List<PlayerInfo> local6_8_m9176bdc0734d6fea = this.getPlayerInfos();
      List<PlayerTabOverlay.ScoreDisplayEntry> local7_9_m9176bdc0734d6fea = new ArrayList<>(local6_8_m9176bdc0734d6fea.size());
      int local8_10_m9176bdc0734d6fea = this.minecraft.font.width(" ");
      int local9_11_m9176bdc0734d6fea = 0;
      int local10_12_m9176bdc0734d6fea = 0;
      int local11_13_m9176bdc0734d6fea = 0;

      for (PlayerInfo local13_15_m9176bdc0734d6fea : local6_8_m9176bdc0734d6fea) {
         Component local14_16_m9176bdc0734d6fea = this.getNameForDisplay(local13_15_m9176bdc0734d6fea);
         local9_11_m9176bdc0734d6fea = Math.max(local9_11_m9176bdc0734d6fea, this.minecraft.font.width(local14_16_m9176bdc0734d6fea));
         int local15_17_m9176bdc0734d6fea = 0;
         Component local16_18_m9176bdc0734d6fea = null;
         int local17_19_m9176bdc0734d6fea = 0;
         if (arg3_m9176bdc0734d6fea != null) {
            ScoreHolder local18_20_m9176bdc0734d6fea = ScoreHolder.fromGameProfile(local13_15_m9176bdc0734d6fea.getProfile());
            ReadOnlyScoreInfo local19_21_m9176bdc0734d6fea = arg2_m9176bdc0734d6fea.getPlayerScoreInfo(local18_20_m9176bdc0734d6fea, arg3_m9176bdc0734d6fea);
            if (local19_21_m9176bdc0734d6fea != null) {
               local15_17_m9176bdc0734d6fea = local19_21_m9176bdc0734d6fea.value();
            }

            if (arg3_m9176bdc0734d6fea.getRenderType() != ObjectiveCriteria.RenderType.HEARTS) {
               NumberFormat local20_23_m9176bdc0734d6fea = arg3_m9176bdc0734d6fea.numberFormatOrDefault(StyledFormat.PLAYER_LIST_DEFAULT);
               local16_18_m9176bdc0734d6fea = ReadOnlyScoreInfo.safeFormatValue(local19_21_m9176bdc0734d6fea, local20_23_m9176bdc0734d6fea);
               local17_19_m9176bdc0734d6fea = this.minecraft.font.width(local16_18_m9176bdc0734d6fea);
               local10_12_m9176bdc0734d6fea = Math.max(
                  local10_12_m9176bdc0734d6fea, local17_19_m9176bdc0734d6fea > 0 ? local8_10_m9176bdc0734d6fea + local17_19_m9176bdc0734d6fea : 0
               );
            }
         }

         if (local5_3_m9176bdc0734d6fea) {
            int local18_27_m9176bdc0734d6fea = local13_15_m9176bdc0734d6fea.getLatency();
            String local19_30_m9176bdc0734d6fea = local18_27_m9176bdc0734d6fea < 0 ? "???" : local18_27_m9176bdc0734d6fea + "ms";
            local11_13_m9176bdc0734d6fea = Math.max(local11_13_m9176bdc0734d6fea, this.minecraft.font.width(local19_30_m9176bdc0734d6fea));
         }

         local7_9_m9176bdc0734d6fea.add(
            new PlayerTabOverlay.ScoreDisplayEntry(
               local14_16_m9176bdc0734d6fea, local15_17_m9176bdc0734d6fea, local16_18_m9176bdc0734d6fea, local17_19_m9176bdc0734d6fea
            )
         );
      }

      if (!this.healthStates.isEmpty()) {
         Set<UUID> local12_34_m9176bdc0734d6fea = local6_8_m9176bdc0734d6fea.stream()
            .map(arg0_m3b72db4c2c6687b6 -> arg0_m3b72db4c2c6687b6.getProfile().getId())
            .collect(Collectors.toSet());
         this.healthStates.keySet().removeIf(arg1_md3892635f85f51dd -> !local12_34_m9176bdc0734d6fea.contains(arg1_md3892635f85f51dd));
      }

      int local12_36_m9176bdc0734d6fea = local6_8_m9176bdc0734d6fea.size();
      int local13_37_m9176bdc0734d6fea = local12_36_m9176bdc0734d6fea;

      int local14_38_m9176bdc0734d6fea;
      for (local14_38_m9176bdc0734d6fea = 1;
         local13_37_m9176bdc0734d6fea > 20;
         local13_37_m9176bdc0734d6fea = (local12_36_m9176bdc0734d6fea + local14_38_m9176bdc0734d6fea - 1) / local14_38_m9176bdc0734d6fea
      ) {
         local14_38_m9176bdc0734d6fea++;
      }

      boolean local15_43_m9176bdc0734d6fea = this.minecraft.isLocalServer() || this.minecraft.getConnection().getConnection().isEncrypted();
      int local16_44_m9176bdc0734d6fea;
      if (arg3_m9176bdc0734d6fea != null) {
         if (arg3_m9176bdc0734d6fea.getRenderType() == ObjectiveCriteria.RenderType.HEARTS) {
            local16_44_m9176bdc0734d6fea = 90;
         } else {
            local16_44_m9176bdc0734d6fea = local10_12_m9176bdc0734d6fea;
         }
      } else {
         local16_44_m9176bdc0734d6fea = 0;
      }

      int local17_51_m9176bdc0734d6fea = local5_3_m9176bdc0734d6fea ? local11_13_m9176bdc0734d6fea + 4 : 13;
      int local18_54_m9176bdc0734d6fea = Math.min(
            local14_38_m9176bdc0734d6fea
               * ((local15_43_m9176bdc0734d6fea ? 9 : 0) + local9_11_m9176bdc0734d6fea + local16_44_m9176bdc0734d6fea + local17_51_m9176bdc0734d6fea),
            arg1_m9176bdc0734d6fea - 50
         )
         / local14_38_m9176bdc0734d6fea;
      int local19_55_m9176bdc0734d6fea = arg1_m9176bdc0734d6fea / 2
         - (local18_54_m9176bdc0734d6fea * local14_38_m9176bdc0734d6fea + (local14_38_m9176bdc0734d6fea - 1) * 5) / 2;
      int local20_56_m9176bdc0734d6fea = 10;
      int local21_57_m9176bdc0734d6fea = local18_54_m9176bdc0734d6fea * local14_38_m9176bdc0734d6fea + (local14_38_m9176bdc0734d6fea - 1) * 5;
      List<FormattedCharSequence> local22_58_m9176bdc0734d6fea = null;
      if (this.header != null) {
         local22_58_m9176bdc0734d6fea = this.minecraft.font.split(this.header, arg1_m9176bdc0734d6fea - 50);

         for (FormattedCharSequence local24_60_m9176bdc0734d6fea : local22_58_m9176bdc0734d6fea) {
            local21_57_m9176bdc0734d6fea = Math.max(local21_57_m9176bdc0734d6fea, this.minecraft.font.width(local24_60_m9176bdc0734d6fea));
         }
      }

      List<FormattedCharSequence> local23_63_m9176bdc0734d6fea = null;
      if (this.footer != null) {
         local23_63_m9176bdc0734d6fea = this.minecraft.font.split(this.footer, arg1_m9176bdc0734d6fea - 50);

         for (FormattedCharSequence local25_65_m9176bdc0734d6fea : local23_63_m9176bdc0734d6fea) {
            local21_57_m9176bdc0734d6fea = Math.max(local21_57_m9176bdc0734d6fea, this.minecraft.font.width(local25_65_m9176bdc0734d6fea));
         }
      }

      if (local22_58_m9176bdc0734d6fea != null) {
         arg0_m9176bdc0734d6fea.fill(
            arg1_m9176bdc0734d6fea / 2 - local21_57_m9176bdc0734d6fea / 2 - 1,
            local20_56_m9176bdc0734d6fea - 1,
            arg1_m9176bdc0734d6fea / 2 + local21_57_m9176bdc0734d6fea / 2 + 1,
            local20_56_m9176bdc0734d6fea + local22_58_m9176bdc0734d6fea.size() * 9,
            Integer.MIN_VALUE
         );

         for (FormattedCharSequence local25_69_m9176bdc0734d6fea : local22_58_m9176bdc0734d6fea) {
            int local26_70_m9176bdc0734d6fea = this.minecraft.font.width(local25_69_m9176bdc0734d6fea);
            arg0_m9176bdc0734d6fea.drawString(
               this.minecraft.font,
               local25_69_m9176bdc0734d6fea,
               arg1_m9176bdc0734d6fea / 2 - local26_70_m9176bdc0734d6fea / 2,
               local20_56_m9176bdc0734d6fea,
               -1
            );
            local20_56_m9176bdc0734d6fea += 9;
         }

         local20_56_m9176bdc0734d6fea++;
      }

      arg0_m9176bdc0734d6fea.fill(
         arg1_m9176bdc0734d6fea / 2 - local21_57_m9176bdc0734d6fea / 2 - 1,
         local20_56_m9176bdc0734d6fea - 1,
         arg1_m9176bdc0734d6fea / 2 + local21_57_m9176bdc0734d6fea / 2 + 1,
         local20_56_m9176bdc0734d6fea + local13_37_m9176bdc0734d6fea * 9,
         Integer.MIN_VALUE
      );
      int local24_74_m9176bdc0734d6fea = this.minecraft.options.getBackgroundColor(553648127);

      for (int local25_75_m9176bdc0734d6fea = 0; local25_75_m9176bdc0734d6fea < local12_36_m9176bdc0734d6fea; local25_75_m9176bdc0734d6fea++) {
         int local26_76_m9176bdc0734d6fea = local25_75_m9176bdc0734d6fea / local13_37_m9176bdc0734d6fea;
         int local27_77_m9176bdc0734d6fea = local25_75_m9176bdc0734d6fea % local13_37_m9176bdc0734d6fea;
         int local28_78_m9176bdc0734d6fea = local19_55_m9176bdc0734d6fea
            + local26_76_m9176bdc0734d6fea * local18_54_m9176bdc0734d6fea
            + local26_76_m9176bdc0734d6fea * 5;
         int local29_79_m9176bdc0734d6fea = local20_56_m9176bdc0734d6fea + local27_77_m9176bdc0734d6fea * 9;
         arg0_m9176bdc0734d6fea.fill(
            local28_78_m9176bdc0734d6fea,
            local29_79_m9176bdc0734d6fea,
            local28_78_m9176bdc0734d6fea + local18_54_m9176bdc0734d6fea,
            local29_79_m9176bdc0734d6fea + 8,
            local24_74_m9176bdc0734d6fea
         );
         if (local25_75_m9176bdc0734d6fea < local6_8_m9176bdc0734d6fea.size()) {
            PlayerInfo local30_80_m9176bdc0734d6fea = local6_8_m9176bdc0734d6fea.get(local25_75_m9176bdc0734d6fea);
            PlayerTabOverlay.ScoreDisplayEntry local31_81_m9176bdc0734d6fea = local7_9_m9176bdc0734d6fea.get(local25_75_m9176bdc0734d6fea);
            GameProfile local32_82_m9176bdc0734d6fea = local30_80_m9176bdc0734d6fea.getProfile();
            if (local15_43_m9176bdc0734d6fea) {
               Player local33_83_m9176bdc0734d6fea = this.minecraft.level.getPlayerByUUID(local32_82_m9176bdc0734d6fea.getId());
               boolean local34_86_m9176bdc0734d6fea = local33_83_m9176bdc0734d6fea != null
                  && LivingEntityRenderer.isEntityUpsideDown(local33_83_m9176bdc0734d6fea);
               PlayerFaceRenderer.draw(
                  arg0_m9176bdc0734d6fea,
                  local30_80_m9176bdc0734d6fea.getSkin().texture(),
                  local28_78_m9176bdc0734d6fea,
                  local29_79_m9176bdc0734d6fea,
                  8,
                  local30_80_m9176bdc0734d6fea.showHat(),
                  local34_86_m9176bdc0734d6fea,
                  -1
               );
               local28_78_m9176bdc0734d6fea += 9;
            }

            arg0_m9176bdc0734d6fea.drawString(
               this.minecraft.font,
               local31_81_m9176bdc0734d6fea.name,
               local28_78_m9176bdc0734d6fea,
               local29_79_m9176bdc0734d6fea,
               local30_80_m9176bdc0734d6fea.getGameMode() == GameType.SPECTATOR ? -1862270977 : -1
            );
            if (arg3_m9176bdc0734d6fea != null && local30_80_m9176bdc0734d6fea.getGameMode() != GameType.SPECTATOR) {
               int local33_90_m9176bdc0734d6fea = local28_78_m9176bdc0734d6fea + local9_11_m9176bdc0734d6fea + 1;
               int local34_91_m9176bdc0734d6fea = local33_90_m9176bdc0734d6fea + local16_44_m9176bdc0734d6fea;
               if (local34_91_m9176bdc0734d6fea - local33_90_m9176bdc0734d6fea > 5) {
                  this.renderTablistScore(
                     arg3_m9176bdc0734d6fea,
                     local29_79_m9176bdc0734d6fea,
                     local31_81_m9176bdc0734d6fea,
                     local33_90_m9176bdc0734d6fea,
                     local34_91_m9176bdc0734d6fea,
                     local32_82_m9176bdc0734d6fea.getId(),
                     arg0_m9176bdc0734d6fea
                  );
               }
            }

            this.renderPingIcon(
               arg0_m9176bdc0734d6fea,
               local18_54_m9176bdc0734d6fea,
               local28_78_m9176bdc0734d6fea - (local15_43_m9176bdc0734d6fea ? 9 : 0),
               local29_79_m9176bdc0734d6fea,
               local30_80_m9176bdc0734d6fea
            );
         }
      }

      if (local23_63_m9176bdc0734d6fea != null) {
         local20_56_m9176bdc0734d6fea += local13_37_m9176bdc0734d6fea * 9 + 1;
         arg0_m9176bdc0734d6fea.fill(
            arg1_m9176bdc0734d6fea / 2 - local21_57_m9176bdc0734d6fea / 2 - 1,
            local20_56_m9176bdc0734d6fea - 1,
            arg1_m9176bdc0734d6fea / 2 + local21_57_m9176bdc0734d6fea / 2 + 1,
            local20_56_m9176bdc0734d6fea + local23_63_m9176bdc0734d6fea.size() * 9,
            Integer.MIN_VALUE
         );

         for (FormattedCharSequence local26_98_m9176bdc0734d6fea : local23_63_m9176bdc0734d6fea) {
            int local27_99_m9176bdc0734d6fea = this.minecraft.font.width(local26_98_m9176bdc0734d6fea);
            arg0_m9176bdc0734d6fea.drawString(
               this.minecraft.font,
               local26_98_m9176bdc0734d6fea,
               arg1_m9176bdc0734d6fea / 2 - local27_99_m9176bdc0734d6fea / 2,
               local20_56_m9176bdc0734d6fea,
               -1
            );
            local20_56_m9176bdc0734d6fea += 9;
         }
      }

      if (local5_3_m9176bdc0734d6fea) {
         arg0_m9176bdc0734d6fea.pose().popPose();
      }
   }

   public PlayerTabOverlay(Minecraft arg0_m76607bdcaded3631, Gui arg1_m76607bdcaded3631) {
      this.minecraft = arg0_m76607bdcaded3631;
      this.gui = arg1_m76607bdcaded3631;
   }

   @OnlyIn(Dist.CLIENT)
   static class HealthState {
      private static final long DISPLAY_UPDATE_DELAY = 20L;
      private static final long DECREASE_BLINK_DURATION = 20L;
      private static final long INCREASE_BLINK_DURATION = 10L;
      private int lastValue;
      private int displayedValue;
      private long lastUpdateTick;
      private long blinkUntilTick;

      public void update(int arg0_m07c5d5d4f6c44c63, long arg1_m07c5d5d4f6c44c63) {
         if (arg0_m07c5d5d4f6c44c63 != this.lastValue) {
            long local4_3_m07c5d5d4f6c44c63 = arg0_m07c5d5d4f6c44c63 < this.lastValue ? 20L : 10L;
            this.blinkUntilTick = arg1_m07c5d5d4f6c44c63 + local4_3_m07c5d5d4f6c44c63;
            this.lastValue = arg0_m07c5d5d4f6c44c63;
            this.lastUpdateTick = arg1_m07c5d5d4f6c44c63;
         }

         if (arg1_m07c5d5d4f6c44c63 - this.lastUpdateTick > 20L) {
            this.displayedValue = arg0_m07c5d5d4f6c44c63;
         }
      }

      public int displayedValue() {
         return this.displayedValue;
      }

      public boolean isBlinking(long arg0_m059f41b4e7c37bc0) {
         return this.blinkUntilTick > arg0_m059f41b4e7c37bc0 && (this.blinkUntilTick - arg0_m059f41b4e7c37bc0) % 6L >= 3L;
      }

      public HealthState(int arg0_m65b76f55a538237f) {
         this.displayedValue = arg0_m65b76f55a538237f;
         this.lastValue = arg0_m65b76f55a538237f;
      }
   }

   @OnlyIn(Dist.CLIENT)
   record ScoreDisplayEntry(Component name, int score, @Nullable Component formattedScore, int scoreWidth) {
   }
}
