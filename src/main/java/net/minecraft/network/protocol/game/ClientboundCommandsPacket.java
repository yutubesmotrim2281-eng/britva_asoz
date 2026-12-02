package net.minecraft.network.protocol.game;

import com.google.common.collect.Queues;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.tree.ArgumentCommandNode;
import com.mojang.brigadier.tree.CommandNode;
import com.mojang.brigadier.tree.LiteralCommandNode;
import com.mojang.brigadier.tree.RootCommandNode;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import it.unimi.dsi.fastutil.ints.IntSets;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntMaps;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.List;
import java.util.Queue;
import java.util.function.BiPredicate;
import javax.annotation.Nullable;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.synchronization.ArgumentTypeInfo;
import net.minecraft.commands.synchronization.ArgumentTypeInfos;
import net.minecraft.commands.synchronization.SuggestionProviders;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.resources.ResourceLocation;

public class ClientboundCommandsPacket implements Packet<ClientGamePacketListener> {
   public static final StreamCodec<FriendlyByteBuf, ClientboundCommandsPacket> STREAM_CODEC = Packet.codec(
      ClientboundCommandsPacket::write, ClientboundCommandsPacket::new
   );
   private static final byte MASK_TYPE = 3;
   private static final byte FLAG_EXECUTABLE = 4;
   private static final byte FLAG_REDIRECT = 8;
   private static final byte FLAG_CUSTOM_SUGGESTIONS = 16;
   private static final byte TYPE_ROOT = 0;
   private static final byte TYPE_LITERAL = 1;
   private static final byte TYPE_ARGUMENT = 2;
   private final int rootIndex;
   private final List<ClientboundCommandsPacket.Entry> entries;

   private static List<ClientboundCommandsPacket.Entry> createEntries(Object2IntMap<CommandNode<SharedSuggestionProvider>> arg0_madc292cc2d51bf1a) {
      ObjectArrayList<ClientboundCommandsPacket.Entry> local1_1_madc292cc2d51bf1a = new ObjectArrayList<>(arg0_madc292cc2d51bf1a.size());
      local1_1_madc292cc2d51bf1a.size(arg0_madc292cc2d51bf1a.size());

      for (Object2IntMap.Entry<CommandNode<SharedSuggestionProvider>> local3_3_madc292cc2d51bf1a : Object2IntMaps.fastIterable(arg0_madc292cc2d51bf1a)) {
         local1_1_madc292cc2d51bf1a.set(local3_3_madc292cc2d51bf1a.getIntValue(), createEntry(local3_3_madc292cc2d51bf1a.getKey(), arg0_madc292cc2d51bf1a));
      }

      return local1_1_madc292cc2d51bf1a;
   }

   @Override
   public PacketType<ClientboundCommandsPacket> type() {
      return GamePacketTypes.CLIENTBOUND_COMMANDS;
   }

   @Nullable
   private static ClientboundCommandsPacket.NodeStub read(FriendlyByteBuf arg0_m0f4425f1c94fbe4a, byte arg1_m0f4425f1c94fbe4a) {
      int local2_1_m0f4425f1c94fbe4a = arg1_m0f4425f1c94fbe4a & 3;
      if (local2_1_m0f4425f1c94fbe4a == 2) {
         String local3_2_m0f4425f1c94fbe4a = arg0_m0f4425f1c94fbe4a.readUtf();
         int local4_3_m0f4425f1c94fbe4a = arg0_m0f4425f1c94fbe4a.readVarInt();
         ArgumentTypeInfo<?, ?> local5_4_m0f4425f1c94fbe4a = BuiltInRegistries.COMMAND_ARGUMENT_TYPE.byId(local4_3_m0f4425f1c94fbe4a);
         if (local5_4_m0f4425f1c94fbe4a == null) {
            return null;
         }

         ArgumentTypeInfo.Template<?> local6_6_m0f4425f1c94fbe4a = local5_4_m0f4425f1c94fbe4a.deserializeFromNetwork(arg0_m0f4425f1c94fbe4a);
         ResourceLocation local7_9_m0f4425f1c94fbe4a = (arg1_m0f4425f1c94fbe4a & 16) != 0 ? arg0_m0f4425f1c94fbe4a.readResourceLocation() : null;
         return new ClientboundCommandsPacket.ArgumentNodeStub(local3_2_m0f4425f1c94fbe4a, local6_6_m0f4425f1c94fbe4a, local7_9_m0f4425f1c94fbe4a);
      } else if (local2_1_m0f4425f1c94fbe4a == 1) {
         String local3_11_m0f4425f1c94fbe4a = arg0_m0f4425f1c94fbe4a.readUtf();
         return new ClientboundCommandsPacket.LiteralNodeStub(local3_11_m0f4425f1c94fbe4a);
      } else {
         return null;
      }
   }

   public RootCommandNode<SharedSuggestionProvider> getRoot(CommandBuildContext arg0_m73d0f0e23c0ed396) {
      return (RootCommandNode<SharedSuggestionProvider>)new ClientboundCommandsPacket.NodeResolver(arg0_m73d0f0e23c0ed396, this.entries)
         .resolve(this.rootIndex);
   }

   private static void validateEntries(List<ClientboundCommandsPacket.Entry> arg0_m96d1fce5b74fe35c) {
      validateEntries(arg0_m96d1fce5b74fe35c, ClientboundCommandsPacket.Entry::canBuild);
      validateEntries(arg0_m96d1fce5b74fe35c, ClientboundCommandsPacket.Entry::canResolve);
   }

   private ClientboundCommandsPacket(FriendlyByteBuf arg0_m21df7bd9990add71) {
      this.entries = arg0_m21df7bd9990add71.readList(ClientboundCommandsPacket::readNode);
      this.rootIndex = arg0_m21df7bd9990add71.readVarInt();
      validateEntries(this.entries);
   }

   private static ClientboundCommandsPacket.Entry readNode(FriendlyByteBuf arg0_mac064db2d357e703) {
      byte local1_1_mac064db2d357e703 = arg0_mac064db2d357e703.readByte();
      int[] local2_2_mac064db2d357e703 = arg0_mac064db2d357e703.readVarIntArray();
      int local3_5_mac064db2d357e703 = (local1_1_mac064db2d357e703 & 8) != 0 ? arg0_mac064db2d357e703.readVarInt() : 0;
      ClientboundCommandsPacket.NodeStub local4_6_mac064db2d357e703 = read(arg0_mac064db2d357e703, local1_1_mac064db2d357e703);
      return new ClientboundCommandsPacket.Entry(local4_6_mac064db2d357e703, local1_1_mac064db2d357e703, local3_5_mac064db2d357e703, local2_2_mac064db2d357e703);
   }

   public ClientboundCommandsPacket(RootCommandNode<SharedSuggestionProvider> arg0_m38d2a867e009cff9) {
      Object2IntMap<CommandNode<SharedSuggestionProvider>> local2_1_m38d2a867e009cff9 = enumerateNodes(arg0_m38d2a867e009cff9);
      this.entries = createEntries(local2_1_m38d2a867e009cff9);
      this.rootIndex = local2_1_m38d2a867e009cff9.getInt(arg0_m38d2a867e009cff9);
   }

   private static ClientboundCommandsPacket.Entry createEntry(
      CommandNode<SharedSuggestionProvider> arg0_m2f1a01bf73f95841, Object2IntMap<CommandNode<SharedSuggestionProvider>> arg1_m2f1a01bf73f95841
   ) {
      int local2_1_m2f1a01bf73f95841 = 0;
      int local3_2_m2f1a01bf73f95841;
      if (arg0_m2f1a01bf73f95841.getRedirect() != null) {
         local2_1_m2f1a01bf73f95841 |= 8;
         local3_2_m2f1a01bf73f95841 = arg1_m2f1a01bf73f95841.getInt(arg0_m2f1a01bf73f95841.getRedirect());
      } else {
         local3_2_m2f1a01bf73f95841 = 0;
      }

      if (arg0_m2f1a01bf73f95841.getCommand() != null) {
         local2_1_m2f1a01bf73f95841 |= 4;
      }

      ClientboundCommandsPacket.NodeStub local4_6_m2f1a01bf73f95841;
      if (arg0_m2f1a01bf73f95841 instanceof RootCommandNode) {
         local2_1_m2f1a01bf73f95841 |= 0;
         local4_6_m2f1a01bf73f95841 = null;
      } else if (arg0_m2f1a01bf73f95841 instanceof ArgumentCommandNode<SharedSuggestionProvider, ?> local5_8_m2f1a01bf73f95841) {
         local4_6_m2f1a01bf73f95841 = new ClientboundCommandsPacket.ArgumentNodeStub(local5_8_m2f1a01bf73f95841);
         local2_1_m2f1a01bf73f95841 |= 2;
         if (local5_8_m2f1a01bf73f95841.getCustomSuggestions() != null) {
            local2_1_m2f1a01bf73f95841 |= 16;
         }
      } else {
         if (!(arg0_m2f1a01bf73f95841 instanceof LiteralCommandNode local6_11_m2f1a01bf73f95841)) {
            throw new UnsupportedOperationException("Unknown node type " + arg0_m2f1a01bf73f95841);
         }

         local4_6_m2f1a01bf73f95841 = new ClientboundCommandsPacket.LiteralNodeStub(local6_11_m2f1a01bf73f95841.getLiteral());
         local2_1_m2f1a01bf73f95841 |= 1;
      }

      int[] local5_16_m2f1a01bf73f95841 = arg0_m2f1a01bf73f95841.getChildren().stream().mapToInt(arg1_m2f1a01bf73f95841::getInt).toArray();
      return new ClientboundCommandsPacket.Entry(
         local4_6_m2f1a01bf73f95841, local2_1_m2f1a01bf73f95841, local3_2_m2f1a01bf73f95841, local5_16_m2f1a01bf73f95841
      );
   }

   public void handle(ClientGamePacketListener arg0_m08f769eca1b61232) {
      arg0_m08f769eca1b61232.handleCommands(this);
   }

   private void write(FriendlyByteBuf arg0_m3d4f19c4875565cc) {
      arg0_m3d4f19c4875565cc.writeCollection(
         this.entries, (arg0_mb3dceeea7cfa2dfb, arg1_mb3dceeea7cfa2dfb) -> arg1_mb3dceeea7cfa2dfb.write(arg0_mb3dceeea7cfa2dfb)
      );
      arg0_m3d4f19c4875565cc.writeVarInt(this.rootIndex);
   }

   private static void validateEntries(
      List<ClientboundCommandsPacket.Entry> arg0_md7197c923614b797, BiPredicate<ClientboundCommandsPacket.Entry, IntSet> arg1_md7197c923614b797
   ) {
      IntSet local2_1_md7197c923614b797 = new IntOpenHashSet(IntSets.fromTo(0, arg0_md7197c923614b797.size()));

      while (!local2_1_md7197c923614b797.isEmpty()) {
         boolean local3_2_md7197c923614b797 = local2_1_md7197c923614b797.removeIf(
            arg3_m2eeefd3a645a0e60 -> arg1_md7197c923614b797.test(arg0_md7197c923614b797.get(arg3_m2eeefd3a645a0e60), local2_1_md7197c923614b797)
         );
         if (!local3_2_md7197c923614b797) {
            throw new IllegalStateException("Server sent an impossible command tree");
         }
      }
   }

   private static Object2IntMap<CommandNode<SharedSuggestionProvider>> enumerateNodes(RootCommandNode<SharedSuggestionProvider> arg0_mfa23a89c3516dd10) {
      Object2IntMap<CommandNode<SharedSuggestionProvider>> local1_1_mfa23a89c3516dd10 = new Object2IntOpenHashMap<>();
      Queue<CommandNode<SharedSuggestionProvider>> local2_2_mfa23a89c3516dd10 = Queues.newArrayDeque();
      local2_2_mfa23a89c3516dd10.add(arg0_mfa23a89c3516dd10);

      CommandNode<SharedSuggestionProvider> local3_4_mfa23a89c3516dd10;
      while ((local3_4_mfa23a89c3516dd10 = local2_2_mfa23a89c3516dd10.poll()) != null) {
         if (!local1_1_mfa23a89c3516dd10.containsKey(local3_4_mfa23a89c3516dd10)) {
            int local4_5_mfa23a89c3516dd10 = local1_1_mfa23a89c3516dd10.size();
            local1_1_mfa23a89c3516dd10.put(local3_4_mfa23a89c3516dd10, local4_5_mfa23a89c3516dd10);
            local2_2_mfa23a89c3516dd10.addAll(local3_4_mfa23a89c3516dd10.getChildren());
            if (local3_4_mfa23a89c3516dd10.getRedirect() != null) {
               local2_2_mfa23a89c3516dd10.add(local3_4_mfa23a89c3516dd10.getRedirect());
            }
         }
      }

      return local1_1_mfa23a89c3516dd10;
   }

   static class ArgumentNodeStub implements ClientboundCommandsPacket.NodeStub {
      private final String id;
      private final ArgumentTypeInfo.Template<?> argumentType;
      @Nullable
      private final ResourceLocation suggestionId;

      public ArgumentNodeStub(ArgumentCommandNode<SharedSuggestionProvider, ?> var1) {
         this(var1.getName(), ArgumentTypeInfos.unpack(var1.getType()), getSuggestionId(var1.getCustomSuggestions()));
      }

      private static <A extends ArgumentType<?>> void serializeCap(FriendlyByteBuf var0, ArgumentTypeInfo.Template<A> var1) {
         serializeCap(var0, var1.type(), var1);
      }

      private static <A extends ArgumentType<?>, T extends ArgumentTypeInfo.Template<A>> void serializeCap(
         FriendlyByteBuf var0, ArgumentTypeInfo<A, T> var1, ArgumentTypeInfo.Template<A> var2
      ) {
         var0.writeVarInt(BuiltInRegistries.COMMAND_ARGUMENT_TYPE.getId(var1));
         var1.serializeToNetwork((T)var2, var0);
      }

      @Nullable
      private static ResourceLocation getSuggestionId(@Nullable SuggestionProvider<SharedSuggestionProvider> var0) {
         return var0 != null ? SuggestionProviders.getName(var0) : null;
      }

      ArgumentNodeStub(String var1, ArgumentTypeInfo.Template<?> var2, @Nullable ResourceLocation var3) {
         this.id = var1;
         this.argumentType = var2;
         this.suggestionId = var3;
      }

      @Override
      public void write(FriendlyByteBuf var1) {
         var1.writeUtf(this.id);
         serializeCap(var1, this.argumentType);
         if (this.suggestionId != null) {
            var1.writeResourceLocation(this.suggestionId);
         }
      }

      @Override
      public ArgumentBuilder<SharedSuggestionProvider, ?> build(CommandBuildContext var1) {
         ArgumentType var2 = this.argumentType.instantiate(var1);
         RequiredArgumentBuilder var3 = RequiredArgumentBuilder.argument(this.id, var2);
         if (this.suggestionId != null) {
            var3.suggests(SuggestionProviders.getProvider(this.suggestionId));
         }

         return var3;
      }
   }

   static class Entry {
      @Nullable
      final ClientboundCommandsPacket.NodeStub stub;
      final int flags;
      final int redirect;
      final int[] children;

      public void write(FriendlyByteBuf arg0_mb296dce8386e85d4) {
         arg0_mb296dce8386e85d4.writeByte(this.flags);
         arg0_mb296dce8386e85d4.writeVarIntArray(this.children);
         if ((this.flags & 8) != 0) {
            arg0_mb296dce8386e85d4.writeVarInt(this.redirect);
         }

         if (this.stub != null) {
            this.stub.write(arg0_mb296dce8386e85d4);
         }
      }

      Entry(
         @Nullable ClientboundCommandsPacket.NodeStub arg0_m168bd633d54be157,
         int arg1_m168bd633d54be157,
         int arg2_m168bd633d54be157,
         int[] arg3_m168bd633d54be157
      ) {
         this.stub = arg0_m168bd633d54be157;
         this.flags = arg1_m168bd633d54be157;
         this.redirect = arg2_m168bd633d54be157;
         this.children = arg3_m168bd633d54be157;
      }

      public boolean canBuild(IntSet arg0_md953181842516b9a) {
         return (this.flags & 8) != 0 ? !arg0_md953181842516b9a.contains(this.redirect) : true;
      }

      public boolean canResolve(IntSet arg0_me95146bb4c4ece7f) {
         for (int local5_2_me95146bb4c4ece7f : this.children) {
            if (arg0_me95146bb4c4ece7f.contains(local5_2_me95146bb4c4ece7f)) {
               return false;
            }
         }

         return true;
      }
   }

   static class LiteralNodeStub implements ClientboundCommandsPacket.NodeStub {
      private final String id;

      @Override
      public ArgumentBuilder<SharedSuggestionProvider, ?> build(CommandBuildContext var1) {
         return LiteralArgumentBuilder.literal(this.id);
      }

      LiteralNodeStub(String var1) {
         this.id = var1;
      }

      @Override
      public void write(FriendlyByteBuf var1) {
         var1.writeUtf(this.id);
      }
   }

   static class NodeResolver {
      private final CommandBuildContext context;
      private final List<ClientboundCommandsPacket.Entry> entries;
      private final List<CommandNode<SharedSuggestionProvider>> nodes;

      public CommandNode<SharedSuggestionProvider> resolve(int arg0_m626d956b13c8b0b4) {
         CommandNode<SharedSuggestionProvider> local2_1_m626d956b13c8b0b4 = this.nodes.get(arg0_m626d956b13c8b0b4);
         if (local2_1_m626d956b13c8b0b4 != null) {
            return local2_1_m626d956b13c8b0b4;
         }

         ClientboundCommandsPacket.Entry local3_3_m626d956b13c8b0b4 = this.entries.get(arg0_m626d956b13c8b0b4);
         CommandNode<SharedSuggestionProvider> local4_4_m626d956b13c8b0b4;
         if (local3_3_m626d956b13c8b0b4.stub == null) {
            local4_4_m626d956b13c8b0b4 = new RootCommandNode<>();
         } else {
            ArgumentBuilder<SharedSuggestionProvider, ?> local5_6_m626d956b13c8b0b4 = local3_3_m626d956b13c8b0b4.stub.build(this.context);
            if ((local3_3_m626d956b13c8b0b4.flags & 8) != 0) {
               local5_6_m626d956b13c8b0b4.redirect(this.resolve(local3_3_m626d956b13c8b0b4.redirect));
            }

            if ((local3_3_m626d956b13c8b0b4.flags & 4) != 0) {
               local5_6_m626d956b13c8b0b4.executes(arg0_m76ddaf9f31eb7b55 -> 0);
            }

            local4_4_m626d956b13c8b0b4 = local5_6_m626d956b13c8b0b4.build();
         }

         this.nodes.set(arg0_m626d956b13c8b0b4, local4_4_m626d956b13c8b0b4);

         for (int local8_11_m626d956b13c8b0b4 : local3_3_m626d956b13c8b0b4.children) {
            CommandNode<SharedSuggestionProvider> local9_12_m626d956b13c8b0b4 = this.resolve(local8_11_m626d956b13c8b0b4);
            if (!(local9_12_m626d956b13c8b0b4 instanceof RootCommandNode)) {
               local4_4_m626d956b13c8b0b4.addChild(local9_12_m626d956b13c8b0b4);
            }
         }

         return local4_4_m626d956b13c8b0b4;
      }

      NodeResolver(CommandBuildContext arg0_mf1936057c6adcdfe, List<ClientboundCommandsPacket.Entry> arg1_mf1936057c6adcdfe) {
         this.context = arg0_mf1936057c6adcdfe;
         this.entries = arg1_mf1936057c6adcdfe;
         ObjectArrayList<CommandNode<SharedSuggestionProvider>> local3_1_mf1936057c6adcdfe = new ObjectArrayList<>();
         local3_1_mf1936057c6adcdfe.size(arg1_mf1936057c6adcdfe.size());
         this.nodes = local3_1_mf1936057c6adcdfe;
      }
   }

   interface NodeStub {
      void write(FriendlyByteBuf var1);

      ArgumentBuilder<SharedSuggestionProvider, ?> build(CommandBuildContext var1);
   }
}
