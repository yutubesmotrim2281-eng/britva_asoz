package net.minecraft.commands;

import com.google.common.collect.Lists;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.Message;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandExceptionType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Collection;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.function.BinaryOperator;
import java.util.function.Supplier;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.commands.execution.TraceCallbacks;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.OutgoingChatMessage;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.util.TaskChainer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;

public class CommandSourceStack implements SharedSuggestionProvider, ExecutionCommandSource<CommandSourceStack> {
   public static final SimpleCommandExceptionType ERROR_NOT_PLAYER = new SimpleCommandExceptionType(Component.translatable("permissions.requires.player"));
   public static final SimpleCommandExceptionType ERROR_NOT_ENTITY = new SimpleCommandExceptionType(Component.translatable("permissions.requires.entity"));
   private final CommandSource source;
   private final Vec3 worldPosition;
   private final ServerLevel level;
   private final int permissionLevel;
   private final String textName;
   private final Component displayName;
   private final MinecraftServer server;
   private final boolean silent;
   @Nullable
   private final Entity entity;
   private final CommandResultCallback resultCallback;
   private final EntityAnchorArgument.Anchor anchor;
   private final Vec2 rotation;
   private final CommandSigningContext signingContext;
   private final TaskChainer chatMessageChainer;

   public CommandSourceStack withEntity(Entity arg0_m29d9a77b8edd34c8) {
      return this.entity == arg0_m29d9a77b8edd34c8
         ? this
         : new CommandSourceStack(
            this.source,
            this.worldPosition,
            this.rotation,
            this.level,
            this.permissionLevel,
            arg0_m29d9a77b8edd34c8.getName().getString(),
            arg0_m29d9a77b8edd34c8.getDisplayName(),
            this.server,
            arg0_m29d9a77b8edd34c8,
            this.silent,
            this.resultCallback,
            this.anchor,
            this.signingContext,
            this.chatMessageChainer
         );
   }

   @Override
   public CommandResultCallback callback() {
      return this.resultCallback;
   }

   public CommandSourceStack withMaximumPermission(int arg0_me494ac4bb7e4052c) {
      return arg0_me494ac4bb7e4052c <= this.permissionLevel
         ? this
         : new CommandSourceStack(
            this.source,
            this.worldPosition,
            this.rotation,
            this.level,
            arg0_me494ac4bb7e4052c,
            this.textName,
            this.displayName,
            this.server,
            this.entity,
            this.silent,
            this.resultCallback,
            this.anchor,
            this.signingContext,
            this.chatMessageChainer
         );
   }

   public ServerPlayer getPlayerOrException() throws CommandSyntaxException {
      Entity local1_1_mafee3c6bfaf5fa24 = this.entity;
      if (local1_1_mafee3c6bfaf5fa24 instanceof ServerPlayer) {
         return (ServerPlayer)local1_1_mafee3c6bfaf5fa24;
      } else {
         throw ERROR_NOT_PLAYER.create();
      }
   }

   public String getTextName() {
      return this.textName;
   }

   @Override
   public Stream<ResourceLocation> getAvailableSounds() {
      return BuiltInRegistries.SOUND_EVENT.stream().map(SoundEvent::location);
   }

   @Override
   public boolean hasPermission(int arg0_mdbc56df2242c4e87) {
      return this.permissionLevel >= arg0_mdbc56df2242c4e87;
   }

   @Override
   public Collection<String> getAllTeams() {
      return this.server.getScoreboard().getTeamNames();
   }

   public void sendSystemMessage(Component arg0_ma608ec74e29e8217) {
      if (!this.silent) {
         ServerPlayer local2_1_ma608ec74e29e8217 = this.getPlayer();
         if (local2_1_ma608ec74e29e8217 != null) {
            local2_1_ma608ec74e29e8217.sendSystemMessage(arg0_ma608ec74e29e8217);
         } else {
            this.source.sendSystemMessage(arg0_ma608ec74e29e8217);
         }
      }
   }

   public void sendSuccess(Supplier<Component> arg0_m3b29c1ff7a1e5657, boolean arg1_m3b29c1ff7a1e5657) {
      boolean local3_3_m3b29c1ff7a1e5657 = this.source.acceptsSuccess() && !this.silent;
      boolean local4_6_m3b29c1ff7a1e5657 = arg1_m3b29c1ff7a1e5657 && this.source.shouldInformAdmins() && !this.silent;
      if (local3_3_m3b29c1ff7a1e5657 || local4_6_m3b29c1ff7a1e5657) {
         Component local5_8_m3b29c1ff7a1e5657 = arg0_m3b29c1ff7a1e5657.get();
         if (local3_3_m3b29c1ff7a1e5657) {
            this.source.sendSystemMessage(local5_8_m3b29c1ff7a1e5657);
         }

         if (local4_6_m3b29c1ff7a1e5657) {
            this.broadcastToAdmins(local5_8_m3b29c1ff7a1e5657);
         }
      }
   }

   public CommandSourceStack withCallback(CommandResultCallback arg0_mdfdec6b2bff37bbc) {
      return Objects.equals(this.resultCallback, arg0_mdfdec6b2bff37bbc)
         ? this
         : new CommandSourceStack(
            this.source,
            this.worldPosition,
            this.rotation,
            this.level,
            this.permissionLevel,
            this.textName,
            this.displayName,
            this.server,
            this.entity,
            this.silent,
            arg0_mdfdec6b2bff37bbc,
            this.anchor,
            this.signingContext,
            this.chatMessageChainer
         );
   }

   public MinecraftServer getServer() {
      return this.server;
   }

   public CommandSourceStack(
      CommandSource arg0_mb48c0967f403a598,
      Vec3 arg1_mb48c0967f403a598,
      Vec2 arg2_mb48c0967f403a598,
      ServerLevel arg3_mb48c0967f403a598,
      int arg4_mb48c0967f403a598,
      String arg5_mb48c0967f403a598,
      Component arg6_mb48c0967f403a598,
      MinecraftServer arg7_mb48c0967f403a598,
      @Nullable Entity arg8_mb48c0967f403a598
   ) {
      this(
         arg0_mb48c0967f403a598,
         arg1_mb48c0967f403a598,
         arg2_mb48c0967f403a598,
         arg3_mb48c0967f403a598,
         arg4_mb48c0967f403a598,
         arg5_mb48c0967f403a598,
         arg6_mb48c0967f403a598,
         arg7_mb48c0967f403a598,
         arg8_mb48c0967f403a598,
         false,
         CommandResultCallback.EMPTY,
         EntityAnchorArgument.Anchor.FEET,
         CommandSigningContext.ANONYMOUS,
         TaskChainer.immediate(arg7_mb48c0967f403a598)
      );
   }

   @Nullable
   public Entity getEntity() {
      return this.entity;
   }

   @Override
   public void handleError(
      CommandExceptionType arg0_m1291bdb83325d704,
      Message arg1_m1291bdb83325d704,
      boolean arg2_m1291bdb83325d704,
      @Nullable TraceCallbacks arg3_m1291bdb83325d704
   ) {
      if (arg3_m1291bdb83325d704 != null) {
         arg3_m1291bdb83325d704.onError(arg1_m1291bdb83325d704.getString());
      }

      if (!arg2_m1291bdb83325d704) {
         this.sendFailure(ComponentUtils.fromMessage(arg1_m1291bdb83325d704));
      }
   }

   @Override
   public RegistryAccess registryAccess() {
      return this.server.registryAccess();
   }

   protected CommandSourceStack(
      CommandSource arg0_m7dcda4626e8e1a0b,
      Vec3 arg1_m7dcda4626e8e1a0b,
      Vec2 arg2_m7dcda4626e8e1a0b,
      ServerLevel arg3_m7dcda4626e8e1a0b,
      int arg4_m7dcda4626e8e1a0b,
      String arg5_m7dcda4626e8e1a0b,
      Component arg6_m7dcda4626e8e1a0b,
      MinecraftServer arg7_m7dcda4626e8e1a0b,
      @Nullable Entity arg8_m7dcda4626e8e1a0b,
      boolean arg9_m7dcda4626e8e1a0b,
      CommandResultCallback arg10_m7dcda4626e8e1a0b,
      EntityAnchorArgument.Anchor arg11_m7dcda4626e8e1a0b,
      CommandSigningContext arg12_m7dcda4626e8e1a0b,
      TaskChainer arg13_m7dcda4626e8e1a0b
   ) {
      this.source = arg0_m7dcda4626e8e1a0b;
      this.worldPosition = arg1_m7dcda4626e8e1a0b;
      this.level = arg3_m7dcda4626e8e1a0b;
      this.silent = arg9_m7dcda4626e8e1a0b;
      this.entity = arg8_m7dcda4626e8e1a0b;
      this.permissionLevel = arg4_m7dcda4626e8e1a0b;
      this.textName = arg5_m7dcda4626e8e1a0b;
      this.displayName = arg6_m7dcda4626e8e1a0b;
      this.server = arg7_m7dcda4626e8e1a0b;
      this.resultCallback = arg10_m7dcda4626e8e1a0b;
      this.anchor = arg11_m7dcda4626e8e1a0b;
      this.rotation = arg2_m7dcda4626e8e1a0b;
      this.signingContext = arg12_m7dcda4626e8e1a0b;
      this.chatMessageChainer = arg13_m7dcda4626e8e1a0b;
   }

   public TaskChainer getChatMessageChainer() {
      return this.chatMessageChainer;
   }

   public Entity getEntityOrException() throws CommandSyntaxException {
      if (this.entity == null) {
         throw ERROR_NOT_ENTITY.create();
      } else {
         return this.entity;
      }
   }

   public void sendFailure(Component arg0_m61761728eb351f3f) {
      if (this.source.acceptsFailure() && !this.silent) {
         this.source.sendSystemMessage(Component.empty().append(arg0_m61761728eb351f3f).withStyle(ChatFormatting.RED));
      }
   }

   public CommandSourceStack withSuppressedOutput() {
      return !this.silent && !this.source.alwaysAccepts()
         ? new CommandSourceStack(
            this.source,
            this.worldPosition,
            this.rotation,
            this.level,
            this.permissionLevel,
            this.textName,
            this.displayName,
            this.server,
            this.entity,
            true,
            this.resultCallback,
            this.anchor,
            this.signingContext,
            this.chatMessageChainer
         )
         : this;
   }

   public Vec2 getRotation() {
      return this.rotation;
   }

   @Nullable
   public ServerPlayer getPlayer() {
      return this.entity instanceof ServerPlayer local1_1_mb0b5016966923b4b ? local1_1_mb0b5016966923b4b : null;
   }

   public CommandSourceStack withLevel(ServerLevel arg0_m243f3ccd94aa750d) {
      if (arg0_m243f3ccd94aa750d == this.level) {
         return this;
      }

      double local2_2_m243f3ccd94aa750d = DimensionType.getTeleportationScale(this.level.dimensionType(), arg0_m243f3ccd94aa750d.dimensionType());
      Vec3 local4_3_m243f3ccd94aa750d = new Vec3(
         this.worldPosition.x * local2_2_m243f3ccd94aa750d, this.worldPosition.y, this.worldPosition.z * local2_2_m243f3ccd94aa750d
      );
      return new CommandSourceStack(
         this.source,
         local4_3_m243f3ccd94aa750d,
         this.rotation,
         arg0_m243f3ccd94aa750d,
         this.permissionLevel,
         this.textName,
         this.displayName,
         this.server,
         this.entity,
         this.silent,
         this.resultCallback,
         this.anchor,
         this.signingContext,
         this.chatMessageChainer
      );
   }

   public CommandSourceStack withPermission(int arg0_m660796898c152772) {
      return arg0_m660796898c152772 == this.permissionLevel
         ? this
         : new CommandSourceStack(
            this.source,
            this.worldPosition,
            this.rotation,
            this.level,
            arg0_m660796898c152772,
            this.textName,
            this.displayName,
            this.server,
            this.entity,
            this.silent,
            this.resultCallback,
            this.anchor,
            this.signingContext,
            this.chatMessageChainer
         );
   }

   public Component getDisplayName() {
      return this.displayName;
   }

   @Override
   public CommandDispatcher<CommandSourceStack> dispatcher() {
      return this.getServer().getFunctions().getDispatcher();
   }

   public CommandSourceStack withCallback(CommandResultCallback arg0_m39d1422c0a9c8aa9, BinaryOperator<CommandResultCallback> arg1_m39d1422c0a9c8aa9) {
      CommandResultCallback local3_1_m39d1422c0a9c8aa9 = arg1_m39d1422c0a9c8aa9.apply(this.resultCallback, arg0_m39d1422c0a9c8aa9);
      return this.withCallback(local3_1_m39d1422c0a9c8aa9);
   }

   public CommandSourceStack withRotation(Vec2 arg0_mc14dbaf241788a26) {
      return this.rotation.equals(arg0_mc14dbaf241788a26)
         ? this
         : new CommandSourceStack(
            this.source,
            this.worldPosition,
            arg0_mc14dbaf241788a26,
            this.level,
            this.permissionLevel,
            this.textName,
            this.displayName,
            this.server,
            this.entity,
            this.silent,
            this.resultCallback,
            this.anchor,
            this.signingContext,
            this.chatMessageChainer
         );
   }

   public EntityAnchorArgument.Anchor getAnchor() {
      return this.anchor;
   }

   @Override
   public CompletableFuture<Suggestions> suggestRegistryElements(
      ResourceKey<? extends Registry<?>> arg0_m8a15e3fbd4d54c67,
      SharedSuggestionProvider.ElementSuggestionType arg1_m8a15e3fbd4d54c67,
      SuggestionsBuilder arg2_m8a15e3fbd4d54c67,
      CommandContext<?> arg3_m8a15e3fbd4d54c67
   ) {
      if (arg0_m8a15e3fbd4d54c67 == Registries.RECIPE) {
         return SharedSuggestionProvider.suggestResource(
            this.server.getRecipeManager().getRecipes().stream().map(arg0_mef1ce9b8aabc732f -> arg0_mef1ce9b8aabc732f.id().location()), arg2_m8a15e3fbd4d54c67
         );
      } else if (arg0_m8a15e3fbd4d54c67 == Registries.ADVANCEMENT) {
         Collection<AdvancementHolder> local5_2_m8a15e3fbd4d54c67 = this.server.getAdvancements().getAllAdvancements();
         return SharedSuggestionProvider.suggestResource(local5_2_m8a15e3fbd4d54c67.stream().map(AdvancementHolder::id), arg2_m8a15e3fbd4d54c67);
      } else {
         return this.registryAccess().lookup(arg0_m8a15e3fbd4d54c67).map(arg2_m63ecdbdaadab340b -> {
            this.suggestRegistryElements((Registry<?>)arg2_m63ecdbdaadab340b, arg1_m8a15e3fbd4d54c67, arg2_m8a15e3fbd4d54c67);
            return arg2_m8a15e3fbd4d54c67.buildFuture();
         }).orElseGet(Suggestions::empty);
      }
   }

   public CommandSourceStack withSigningContext(CommandSigningContext arg0_m81c689f9c4bf8394, TaskChainer arg1_m81c689f9c4bf8394) {
      return arg0_m81c689f9c4bf8394 == this.signingContext && arg1_m81c689f9c4bf8394 == this.chatMessageChainer
         ? this
         : new CommandSourceStack(
            this.source,
            this.worldPosition,
            this.rotation,
            this.level,
            this.permissionLevel,
            this.textName,
            this.displayName,
            this.server,
            this.entity,
            this.silent,
            this.resultCallback,
            this.anchor,
            arg0_m81c689f9c4bf8394,
            arg1_m81c689f9c4bf8394
         );
   }

   public boolean isPlayer() {
      return this.entity instanceof ServerPlayer;
   }

   public void sendChatMessage(OutgoingChatMessage arg0_m5da5f4478e06b2b2, boolean arg1_m5da5f4478e06b2b2, ChatType.Bound arg2_m5da5f4478e06b2b2) {
      if (!this.silent) {
         ServerPlayer local4_1_m5da5f4478e06b2b2 = this.getPlayer();
         if (local4_1_m5da5f4478e06b2b2 != null) {
            local4_1_m5da5f4478e06b2b2.sendChatMessage(arg0_m5da5f4478e06b2b2, arg1_m5da5f4478e06b2b2, arg2_m5da5f4478e06b2b2);
         } else {
            this.source.sendSystemMessage(arg2_m5da5f4478e06b2b2.decorate(arg0_m5da5f4478e06b2b2.content()));
         }
      }
   }

   @Override
   public boolean isSilent() {
      return this.silent;
   }

   private void broadcastToAdmins(Component arg0_mf3c43d4a3d866dfd) {
      Component local2_1_mf3c43d4a3d866dfd = Component.translatable("chat.type.admin", this.getDisplayName(), arg0_mf3c43d4a3d866dfd)
         .withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC);
      if (this.server.getGameRules().getBoolean(GameRules.RULE_SENDCOMMANDFEEDBACK)) {
         for (ServerPlayer local4_3_mf3c43d4a3d866dfd : this.server.getPlayerList().getPlayers()) {
            if (local4_3_mf3c43d4a3d866dfd.commandSource() != this.source && this.server.getPlayerList().isOp(local4_3_mf3c43d4a3d866dfd.getGameProfile())) {
               local4_3_mf3c43d4a3d866dfd.sendSystemMessage(local2_1_mf3c43d4a3d866dfd);
            }
         }
      }

      if (this.source != this.server && this.server.getGameRules().getBoolean(GameRules.RULE_LOGADMINCOMMANDS)) {
         this.server.sendSystemMessage(local2_1_mf3c43d4a3d866dfd);
      }
   }

   @Override
   public FeatureFlagSet enabledFeatures() {
      return this.level.enabledFeatures();
   }

   public CommandSigningContext getSigningContext() {
      return this.signingContext;
   }

   @Override
   public Set<ResourceKey<Level>> levels() {
      return this.server.levelKeys();
   }

   public Vec3 getPosition() {
      return this.worldPosition;
   }

   public ServerLevel getLevel() {
      return this.level;
   }

   @Override
   public CompletableFuture<Suggestions> customSuggestion(CommandContext<?> arg0_m0eb62dd2638e3315) {
      return Suggestions.empty();
   }

   public CommandSourceStack withPosition(Vec3 arg0_mc9253494a724ea18) {
      return this.worldPosition.equals(arg0_mc9253494a724ea18)
         ? this
         : new CommandSourceStack(
            this.source,
            arg0_mc9253494a724ea18,
            this.rotation,
            this.level,
            this.permissionLevel,
            this.textName,
            this.displayName,
            this.server,
            this.entity,
            this.silent,
            this.resultCallback,
            this.anchor,
            this.signingContext,
            this.chatMessageChainer
         );
   }

   public CommandSourceStack withAnchor(EntityAnchorArgument.Anchor arg0_m3376a6dab5eee721) {
      return arg0_m3376a6dab5eee721 == this.anchor
         ? this
         : new CommandSourceStack(
            this.source,
            this.worldPosition,
            this.rotation,
            this.level,
            this.permissionLevel,
            this.textName,
            this.displayName,
            this.server,
            this.entity,
            this.silent,
            this.resultCallback,
            arg0_m3376a6dab5eee721,
            this.signingContext,
            this.chatMessageChainer
         );
   }

   @Override
   public Collection<String> getOnlinePlayerNames() {
      return Lists.newArrayList(this.server.getPlayerNames());
   }

   public CommandSourceStack facing(Vec3 arg0_m7bfae3fff9dabf8c) {
      Vec3 local2_1_m7bfae3fff9dabf8c = this.anchor.apply(this);
      double local3_2_m7bfae3fff9dabf8c = arg0_m7bfae3fff9dabf8c.x - local2_1_m7bfae3fff9dabf8c.x;
      double local5_3_m7bfae3fff9dabf8c = arg0_m7bfae3fff9dabf8c.y - local2_1_m7bfae3fff9dabf8c.y;
      double local7_4_m7bfae3fff9dabf8c = arg0_m7bfae3fff9dabf8c.z - local2_1_m7bfae3fff9dabf8c.z;
      double local9_5_m7bfae3fff9dabf8c = Math.sqrt(
         local3_2_m7bfae3fff9dabf8c * local3_2_m7bfae3fff9dabf8c + local7_4_m7bfae3fff9dabf8c * local7_4_m7bfae3fff9dabf8c
      );
      float local11_6_m7bfae3fff9dabf8c = Mth.wrapDegrees(
         (float)(-(Mth.atan2(local5_3_m7bfae3fff9dabf8c, local9_5_m7bfae3fff9dabf8c) * 180.0 / (float) Math.PI))
      );
      float local12_7_m7bfae3fff9dabf8c = Mth.wrapDegrees(
         (float)(Mth.atan2(local7_4_m7bfae3fff9dabf8c, local3_2_m7bfae3fff9dabf8c) * 180.0 / (float) Math.PI) - 90.0F
      );
      return this.withRotation(new Vec2(local11_6_m7bfae3fff9dabf8c, local12_7_m7bfae3fff9dabf8c));
   }

   public CommandSourceStack withSource(CommandSource arg0_m3833016c9a7f68e1) {
      return this.source == arg0_m3833016c9a7f68e1
         ? this
         : new CommandSourceStack(
            arg0_m3833016c9a7f68e1,
            this.worldPosition,
            this.rotation,
            this.level,
            this.permissionLevel,
            this.textName,
            this.displayName,
            this.server,
            this.entity,
            this.silent,
            this.resultCallback,
            this.anchor,
            this.signingContext,
            this.chatMessageChainer
         );
   }

   public boolean shouldFilterMessageTo(ServerPlayer arg0_m84fa7e47741610a4) {
      ServerPlayer local2_1_m84fa7e47741610a4 = this.getPlayer();
      return arg0_m84fa7e47741610a4 == local2_1_m84fa7e47741610a4
         ? false
         : local2_1_m84fa7e47741610a4 != null && local2_1_m84fa7e47741610a4.isTextFilteringEnabled() || arg0_m84fa7e47741610a4.isTextFilteringEnabled();
   }

   public CommandSourceStack facing(Entity arg0_m17301185ec9c31bb, EntityAnchorArgument.Anchor arg1_m17301185ec9c31bb) {
      return this.facing(arg1_m17301185ec9c31bb.apply(arg0_m17301185ec9c31bb));
   }
}
