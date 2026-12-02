package net.minecraft.client.multiplayer;

import com.google.common.collect.Lists;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.protocol.game.ClientboundCustomChatCompletionsPacket;
import net.minecraft.network.protocol.game.ServerboundCommandSuggestionPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ClientSuggestionProvider implements SharedSuggestionProvider {
   private final ClientPacketListener connection;
   private final Minecraft minecraft;
   private int pendingSuggestionsId = -1;
   @Nullable
   private CompletableFuture<Suggestions> pendingSuggestionsFuture;
   private final Set<String> customCompletionSuggestions = new HashSet<>();

   private static String prettyPrint(double arg0_md7645f7bc1e9eb92) {
      return String.format(Locale.ROOT, "%.2f", arg0_md7645f7bc1e9eb92);
   }

   @Override
   public Collection<String> getCustomTabSugggestions() {
      if (this.customCompletionSuggestions.isEmpty()) {
         return this.getOnlinePlayerNames();
      }

      Set<String> local1_2_m080d195a5d94acbb = new HashSet<>(this.getOnlinePlayerNames());
      local1_2_m080d195a5d94acbb.addAll(this.customCompletionSuggestions);
      return local1_2_m080d195a5d94acbb;
   }

   @Override
   public Stream<ResourceLocation> getAvailableSounds() {
      return this.minecraft.getSoundManager().getAvailableSounds().stream();
   }

   @Override
   public RegistryAccess registryAccess() {
      return this.connection.registryAccess();
   }

   @Override
   public Collection<SharedSuggestionProvider.TextCoordinates> getRelevantCoordinates() {
      HitResult local1_1_mce0d412ae4e3e698 = this.minecraft.hitResult;
      if (local1_1_mce0d412ae4e3e698 != null && local1_1_mce0d412ae4e3e698.getType() == HitResult.Type.BLOCK) {
         BlockPos local2_2_mce0d412ae4e3e698 = ((BlockHitResult)local1_1_mce0d412ae4e3e698).getBlockPos();
         return Collections.singleton(
            new SharedSuggestionProvider.TextCoordinates(
               prettyPrint(local2_2_mce0d412ae4e3e698.getX()), prettyPrint(local2_2_mce0d412ae4e3e698.getY()), prettyPrint(local2_2_mce0d412ae4e3e698.getZ())
            )
         );
      } else {
         return SharedSuggestionProvider.super.getRelevantCoordinates();
      }
   }

   private static String prettyPrint(int arg0_m4e56ea90e6e12edd) {
      return Integer.toString(arg0_m4e56ea90e6e12edd);
   }

   @Override
   public Collection<String> getSelectedEntities() {
      return this.minecraft.hitResult != null && this.minecraft.hitResult.getType() == HitResult.Type.ENTITY
         ? Collections.singleton(((EntityHitResult)this.minecraft.hitResult).getEntity().getStringUUID())
         : Collections.emptyList();
   }

   @Override
   public boolean hasPermission(int arg0_m2fd586e2e0e3d933) {
      LocalPlayer local2_1_m2fd586e2e0e3d933 = this.minecraft.player;
      return local2_1_m2fd586e2e0e3d933 != null ? local2_1_m2fd586e2e0e3d933.hasPermissions(arg0_m2fd586e2e0e3d933) : arg0_m2fd586e2e0e3d933 == 0;
   }

   @Override
   public Set<ResourceKey<Level>> levels() {
      return this.connection.levels();
   }

   @Override
   public Collection<String> getAllTeams() {
      return this.connection.scoreboard().getTeamNames();
   }

   @Override
   public Collection<String> getOnlinePlayerNames() {
      List<String> local1_1_m547b6fa4b08a2512 = Lists.newArrayList();

      for (PlayerInfo local3_3_m547b6fa4b08a2512 : this.connection.getOnlinePlayers()) {
         local1_1_m547b6fa4b08a2512.add(local3_3_m547b6fa4b08a2512.getProfile().getName());
      }

      return local1_1_m547b6fa4b08a2512;
   }

   public void completeCustomSuggestions(int arg0_m051278f4f5731359, Suggestions arg1_m051278f4f5731359) {
      if (arg0_m051278f4f5731359 == this.pendingSuggestionsId) {
         this.pendingSuggestionsFuture.complete(arg1_m051278f4f5731359);
         this.pendingSuggestionsFuture = null;
         this.pendingSuggestionsId = -1;
      }
   }

   public ClientSuggestionProvider(ClientPacketListener arg0_m9083e42e68267d79, Minecraft arg1_m9083e42e68267d79) {
      this.connection = arg0_m9083e42e68267d79;
      this.minecraft = arg1_m9083e42e68267d79;
   }

   @Override
   public FeatureFlagSet enabledFeatures() {
      return this.connection.enabledFeatures();
   }

   @Override
   public Collection<SharedSuggestionProvider.TextCoordinates> getAbsoluteCoordinates() {
      HitResult local1_1_m77c7bfd82d5764f4 = this.minecraft.hitResult;
      if (local1_1_m77c7bfd82d5764f4 != null && local1_1_m77c7bfd82d5764f4.getType() == HitResult.Type.BLOCK) {
         Vec3 local2_2_m77c7bfd82d5764f4 = local1_1_m77c7bfd82d5764f4.getLocation();
         return Collections.singleton(
            new SharedSuggestionProvider.TextCoordinates(
               prettyPrint(local2_2_m77c7bfd82d5764f4.x), prettyPrint(local2_2_m77c7bfd82d5764f4.y), prettyPrint(local2_2_m77c7bfd82d5764f4.z)
            )
         );
      } else {
         return SharedSuggestionProvider.super.getAbsoluteCoordinates();
      }
   }

   public void modifyCustomCompletions(ClientboundCustomChatCompletionsPacket.Action arg0_m9b15cb39f88c4d82, List<String> arg1_m9b15cb39f88c4d82) {
      switch (arg0_m9b15cb39f88c4d82) {
         case ADD:
            this.customCompletionSuggestions.addAll(arg1_m9b15cb39f88c4d82);
            break;
         case REMOVE:
            arg1_m9b15cb39f88c4d82.forEach(this.customCompletionSuggestions::remove);
            break;
         case SET:
            this.customCompletionSuggestions.clear();
            this.customCompletionSuggestions.addAll(arg1_m9b15cb39f88c4d82);
      }
   }

   @Override
   public CompletableFuture<Suggestions> customSuggestion(CommandContext<?> arg0_m6796cfcab0656e98) {
      if (this.pendingSuggestionsFuture != null) {
         this.pendingSuggestionsFuture.cancel(false);
      }

      this.pendingSuggestionsFuture = new CompletableFuture<>();
      int local2_2_m6796cfcab0656e98 = ++this.pendingSuggestionsId;
      this.connection.send(new ServerboundCommandSuggestionPacket(local2_2_m6796cfcab0656e98, arg0_m6796cfcab0656e98.getInput()));
      return this.pendingSuggestionsFuture;
   }

   @Override
   public CompletableFuture<Suggestions> suggestRegistryElements(
      ResourceKey<? extends Registry<?>> arg0_med15a882390efb3e,
      SharedSuggestionProvider.ElementSuggestionType arg1_med15a882390efb3e,
      SuggestionsBuilder arg2_med15a882390efb3e,
      CommandContext<?> arg3_med15a882390efb3e
   ) {
      return this.registryAccess().lookup(arg0_med15a882390efb3e).map(arg2_m52c3b506a7ee7e29 -> {
         this.suggestRegistryElements((Registry<?>)arg2_m52c3b506a7ee7e29, arg1_med15a882390efb3e, arg2_med15a882390efb3e);
         return arg2_med15a882390efb3e.buildFuture();
      }).orElseGet(() -> this.customSuggestion(arg3_med15a882390efb3e));
   }
}
