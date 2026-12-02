package net.minecraft.world.level.block.entity;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.yggdrasil.ProfileResult;
import com.mojang.logging.LogUtils;
import java.time.Duration;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.BooleanSupplier;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.Services;
import net.minecraft.util.StringUtil;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SkullBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.slf4j.Logger;

public class SkullBlockEntity extends BlockEntity {
   private static final String TAG_PROFILE = "profile";
   private static final String TAG_NOTE_BLOCK_SOUND = "note_block_sound";
   private static final String TAG_CUSTOM_NAME = "custom_name";
   private static final Logger LOGGER = LogUtils.getLogger();
   @Nullable
   private static Executor mainThreadExecutor;
   @Nullable
   private static LoadingCache<String, CompletableFuture<Optional<GameProfile>>> profileCacheByName;
   @Nullable
   private static LoadingCache<UUID, CompletableFuture<Optional<GameProfile>>> profileCacheById;
   public static final Executor CHECKED_MAIN_THREAD_EXECUTOR = arg0_m86f39d0cbb8d15b8 -> {
      Executor local1_1_m86f39d0cbb8d15b8 = mainThreadExecutor;
      if (local1_1_m86f39d0cbb8d15b8 != null) {
         local1_1_m86f39d0cbb8d15b8.execute(arg0_m86f39d0cbb8d15b8);
      }
   };
   @Nullable
   private ResolvableProfile owner;
   @Nullable
   private ResourceLocation noteBlockSound;
   private int animationTickCount;
   private boolean isAnimating;
   @Nullable
   private Component customName;

   private void updateOwnerProfile() {
      if (this.owner != null && !this.owner.isResolved()) {
         this.owner.resolve().thenAcceptAsync(arg0_m862b7266523a91bf -> {
            this.owner = arg0_m862b7266523a91bf;
            this.setChanged();
         }, CHECKED_MAIN_THREAD_EXECUTOR);
      } else {
         this.setChanged();
      }
   }

   public SkullBlockEntity(BlockPos arg0_m238432d323e98c62, BlockState arg1_m238432d323e98c62) {
      super(BlockEntityType.SKULL, arg0_m238432d323e98c62, arg1_m238432d323e98c62);
   }

   public static CompletableFuture<Optional<GameProfile>> fetchGameProfile(UUID arg0_m10c7194b14ab2540) {
      LoadingCache<UUID, CompletableFuture<Optional<GameProfile>>> local1_1_m10c7194b14ab2540 = profileCacheById;
      return local1_1_m10c7194b14ab2540 != null
         ? local1_1_m10c7194b14ab2540.getUnchecked(arg0_m10c7194b14ab2540)
         : CompletableFuture.completedFuture(Optional.empty());
   }

   static CompletableFuture<Optional<GameProfile>> fetchProfileById(
      UUID arg0_m4bd9e1d5153a5e38, Services arg1_m4bd9e1d5153a5e38, BooleanSupplier arg2_m4bd9e1d5153a5e38
   ) {
      return CompletableFuture.supplyAsync(() -> {
         if (arg2_m4bd9e1d5153a5e38.getAsBoolean()) {
            return Optional.empty();
         }

         ProfileResult local3_2_m6059c53d7bfc5fb4 = arg1_m4bd9e1d5153a5e38.sessionService().fetchProfile(arg0_m4bd9e1d5153a5e38, true);
         return Optional.ofNullable(local3_2_m6059c53d7bfc5fb4).map(ProfileResult::profile);
      }, Util.backgroundExecutor().forName("fetchProfile"));
   }

   @Override
   protected void saveAdditional(CompoundTag arg0_m006a7a349ca54150, HolderLookup.Provider arg1_m006a7a349ca54150) {
      super.saveAdditional(arg0_m006a7a349ca54150, arg1_m006a7a349ca54150);
      if (this.owner != null) {
         arg0_m006a7a349ca54150.put("profile", ResolvableProfile.CODEC.encodeStart(NbtOps.INSTANCE, this.owner).getOrThrow());
      }

      if (this.noteBlockSound != null) {
         arg0_m006a7a349ca54150.putString("note_block_sound", this.noteBlockSound.toString());
      }

      if (this.customName != null) {
         arg0_m006a7a349ca54150.putString("custom_name", Component.Serializer.toJson(this.customName, arg1_m006a7a349ca54150));
      }
   }

   public void setOwner(@Nullable ResolvableProfile arg0_m5066c71166ed108e) {
      synchronized (this) {
         this.owner = arg0_m5066c71166ed108e;
      }

      this.updateOwnerProfile();
   }

   @Override
   protected void applyImplicitComponents(BlockEntity.DataComponentInput arg0_mffc5e5c876267ea7) {
      super.applyImplicitComponents(arg0_mffc5e5c876267ea7);
      this.setOwner(arg0_mffc5e5c876267ea7.get(DataComponents.PROFILE));
      this.noteBlockSound = arg0_mffc5e5c876267ea7.get(DataComponents.NOTE_BLOCK_SOUND);
      this.customName = arg0_mffc5e5c876267ea7.get(DataComponents.CUSTOM_NAME);
   }

   public float getAnimation(float arg0_maa0ea8ea639d90e3) {
      return this.isAnimating ? this.animationTickCount + arg0_maa0ea8ea639d90e3 : this.animationTickCount;
   }

   @Nullable
   public ResolvableProfile getOwnerProfile() {
      return this.owner;
   }

   public static void animation(
      Level arg0_m6baad8c5408c67b7, BlockPos arg1_m6baad8c5408c67b7, BlockState arg2_m6baad8c5408c67b7, SkullBlockEntity arg3_m6baad8c5408c67b7
   ) {
      if (arg2_m6baad8c5408c67b7.hasProperty(SkullBlock.POWERED) && arg2_m6baad8c5408c67b7.getValue(SkullBlock.POWERED)) {
         arg3_m6baad8c5408c67b7.isAnimating = true;
         arg3_m6baad8c5408c67b7.animationTickCount++;
      } else {
         arg3_m6baad8c5408c67b7.isAnimating = false;
      }
   }

   public static CompletableFuture<Optional<GameProfile>> fetchGameProfile(String arg0_md3fa586cc244da9a) {
      LoadingCache<String, CompletableFuture<Optional<GameProfile>>> local1_1_md3fa586cc244da9a = profileCacheByName;
      return local1_1_md3fa586cc244da9a != null && StringUtil.isValidPlayerName(arg0_md3fa586cc244da9a)
         ? local1_1_md3fa586cc244da9a.getUnchecked(arg0_md3fa586cc244da9a)
         : CompletableFuture.completedFuture(Optional.empty());
   }

   public ClientboundBlockEntityDataPacket getUpdatePacket() {
      return ClientboundBlockEntityDataPacket.create(this);
   }

   @Nullable
   public ResourceLocation getNoteBlockSound() {
      return this.noteBlockSound;
   }

   @Override
   public void removeComponentsFromTag(CompoundTag arg0_m2596085b07c4a778) {
      super.removeComponentsFromTag(arg0_m2596085b07c4a778);
      arg0_m2596085b07c4a778.remove("profile");
      arg0_m2596085b07c4a778.remove("note_block_sound");
      arg0_m2596085b07c4a778.remove("custom_name");
   }

   @Override
   protected void loadAdditional(CompoundTag arg0_m9711b5f43a0865d6, HolderLookup.Provider arg1_m9711b5f43a0865d6) {
      super.loadAdditional(arg0_m9711b5f43a0865d6, arg1_m9711b5f43a0865d6);
      if (arg0_m9711b5f43a0865d6.contains("profile")) {
         ResolvableProfile.CODEC
            .parse(NbtOps.INSTANCE, arg0_m9711b5f43a0865d6.get("profile"))
            .resultOrPartial(arg0_m982e8c3bb77f6e0f -> LOGGER.error("Failed to load profile from player head: {}", arg0_m982e8c3bb77f6e0f))
            .ifPresent(this::setOwner);
      }

      if (arg0_m9711b5f43a0865d6.contains("note_block_sound", 8)) {
         this.noteBlockSound = ResourceLocation.tryParse(arg0_m9711b5f43a0865d6.getString("note_block_sound"));
      }

      if (arg0_m9711b5f43a0865d6.contains("custom_name", 8)) {
         this.customName = parseCustomNameSafe(arg0_m9711b5f43a0865d6.getString("custom_name"), arg1_m9711b5f43a0865d6);
      } else {
         this.customName = null;
      }
   }

   @Override
   protected void collectImplicitComponents(DataComponentMap.Builder arg0_m7a89774f1706a62a) {
      super.collectImplicitComponents(arg0_m7a89774f1706a62a);
      arg0_m7a89774f1706a62a.set(DataComponents.PROFILE, this.owner);
      arg0_m7a89774f1706a62a.set(DataComponents.NOTE_BLOCK_SOUND, this.noteBlockSound);
      arg0_m7a89774f1706a62a.set(DataComponents.CUSTOM_NAME, this.customName);
   }

   public static void setup(final Services arg0_m067a3f740892aefe, Executor arg1_m067a3f740892aefe) {
      mainThreadExecutor = arg1_m067a3f740892aefe;
      final BooleanSupplier local2_1_m067a3f740892aefe = () -> profileCacheById == null;
      profileCacheByName = CacheBuilder.newBuilder()
         .expireAfterAccess(Duration.ofMinutes(10L))
         .maximumSize(256L)
         .build(new CacheLoader<String, CompletableFuture<Optional<GameProfile>>>() {
            public CompletableFuture<Optional<GameProfile>> load(String var1) {
               return SkullBlockEntity.fetchProfileByName(var1, arg0_m067a3f740892aefe);
            }
         });
      profileCacheById = CacheBuilder.newBuilder()
         .expireAfterAccess(Duration.ofMinutes(10L))
         .maximumSize(256L)
         .build(new CacheLoader<UUID, CompletableFuture<Optional<GameProfile>>>() {
            public CompletableFuture<Optional<GameProfile>> load(UUID var1) {
               return SkullBlockEntity.fetchProfileById(var1, arg0_m067a3f740892aefe, local2_1_m067a3f740892aefe);
            }
         });
   }

   @Override
   public CompoundTag getUpdateTag(HolderLookup.Provider arg0_m60b82b529d104e90) {
      return this.saveCustomOnly(arg0_m60b82b529d104e90);
   }

   public static void clear() {
      mainThreadExecutor = null;
      profileCacheByName = null;
      profileCacheById = null;
   }

   static CompletableFuture<Optional<GameProfile>> fetchProfileByName(String arg0_m4737d34ba3fc3638, Services arg1_m4737d34ba3fc3638) {
      return arg1_m4737d34ba3fc3638.profileCache()
         .getAsync(arg0_m4737d34ba3fc3638)
         .thenCompose(
            arg0_m4caca837d4b63020 -> {
               LoadingCache<UUID, CompletableFuture<Optional<GameProfile>>> local1_1_m4caca837d4b63020 = profileCacheById;
               return local1_1_m4caca837d4b63020 != null && !arg0_m4caca837d4b63020.isEmpty()
                  ? local1_1_m4caca837d4b63020.getUnchecked(arg0_m4caca837d4b63020.get().getId())
                     .thenApply(arg1_m70cb1380c972b162 -> arg1_m70cb1380c972b162.or(() -> arg0_m4caca837d4b63020))
                  : CompletableFuture.completedFuture(Optional.empty());
            }
         );
   }
}
