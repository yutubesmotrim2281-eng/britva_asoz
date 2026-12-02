package net.minecraft.world.level.block.entity;

import com.google.common.annotations.VisibleForTesting;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Container;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.JukeboxSong;
import net.minecraft.world.item.JukeboxSongPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.JukeboxBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.ticks.ContainerSingleItem;

public class JukeboxBlockEntity extends BlockEntity implements ContainerSingleItem.BlockContainerSingleItem {
   public static final String SONG_ITEM_TAG_ID = "RecordItem";
   public static final String TICKS_SINCE_SONG_STARTED_TAG_ID = "ticks_since_song_started";
   private ItemStack item = ItemStack.EMPTY;
   private final JukeboxSongPlayer jukeboxSongPlayer = new JukeboxSongPlayer(this::onSongChanged, this.getBlockPos());

   @Override
   public boolean canTakeItem(Container arg0_m44796e37e68599d3, int arg1_m44796e37e68599d3, ItemStack arg2_m44796e37e68599d3) {
      return arg0_m44796e37e68599d3.hasAnyMatching(ItemStack::isEmpty);
   }

   public JukeboxBlockEntity(BlockPos arg0_m3c87abcae9ab509f, BlockState arg1_m3c87abcae9ab509f) {
      super(BlockEntityType.JUKEBOX, arg0_m3c87abcae9ab509f, arg1_m3c87abcae9ab509f);
   }

   public void onSongChanged() {
      this.level.updateNeighborsAt(this.getBlockPos(), this.getBlockState().getBlock());
      this.setChanged();
   }

   @VisibleForTesting
   public void tryForcePlaySong() {
      JukeboxSong.fromStack(this.level.registryAccess(), this.getTheItem())
         .ifPresent(arg0_mdefd13be9da24cd0 -> this.jukeboxSongPlayer.play(this.level, (Holder<JukeboxSong>)arg0_mdefd13be9da24cd0));
   }

   @Override
   public BlockEntity getContainerBlockEntity() {
      return this;
   }

   @Override
   public int getMaxStackSize() {
      return 1;
   }

   @Override
   protected void saveAdditional(CompoundTag arg0_m143705ec3dd049d2, HolderLookup.Provider arg1_m143705ec3dd049d2) {
      super.saveAdditional(arg0_m143705ec3dd049d2, arg1_m143705ec3dd049d2);
      if (!this.getTheItem().isEmpty()) {
         arg0_m143705ec3dd049d2.put("RecordItem", this.getTheItem().save(arg1_m143705ec3dd049d2));
      }

      if (this.jukeboxSongPlayer.getSong() != null) {
         arg0_m143705ec3dd049d2.putLong("ticks_since_song_started", this.jukeboxSongPlayer.getTicksSinceSongStarted());
      }
   }

   public JukeboxSongPlayer getSongPlayer() {
      return this.jukeboxSongPlayer;
   }

   @VisibleForTesting
   public void setSongItemWithoutPlaying(ItemStack arg0_maccda9e5b31ce349) {
      this.item = arg0_maccda9e5b31ce349;
      JukeboxSong.fromStack(this.level.registryAccess(), arg0_maccda9e5b31ce349)
         .ifPresent(arg0_m1e6a6c15e82e6b80 -> this.jukeboxSongPlayer.setSongWithoutPlaying((Holder<JukeboxSong>)arg0_m1e6a6c15e82e6b80, 0L));
      this.level.updateNeighborsAt(this.getBlockPos(), this.getBlockState().getBlock());
      this.setChanged();
   }

   private void notifyItemChangedInJukebox(boolean arg0_m4a051bb27d672fac) {
      if (this.level != null && this.level.getBlockState(this.getBlockPos()) == this.getBlockState()) {
         this.level.setBlock(this.getBlockPos(), this.getBlockState().setValue(JukeboxBlock.HAS_RECORD, arg0_m4a051bb27d672fac), 2);
         this.level.gameEvent(GameEvent.BLOCK_CHANGE, this.getBlockPos(), GameEvent.Context.of(this.getBlockState()));
      }
   }

   @Override
   protected void loadAdditional(CompoundTag arg0_m0cbd27d009ce1edd, HolderLookup.Provider arg1_m0cbd27d009ce1edd) {
      super.loadAdditional(arg0_m0cbd27d009ce1edd, arg1_m0cbd27d009ce1edd);
      if (arg0_m0cbd27d009ce1edd.contains("RecordItem", 10)) {
         this.item = ItemStack.parse(arg1_m0cbd27d009ce1edd, arg0_m0cbd27d009ce1edd.getCompound("RecordItem")).orElse(ItemStack.EMPTY);
      } else {
         if (!this.item.isEmpty()) {
            this.jukeboxSongPlayer.stop(this.level, this.getBlockState());
         }

         this.item = ItemStack.EMPTY;
      }

      if (arg0_m0cbd27d009ce1edd.contains("ticks_since_song_started", 4)) {
         JukeboxSong.fromStack(arg1_m0cbd27d009ce1edd, this.item)
            .ifPresent(
               arg1_m3e4cabd07c3791ec -> this.jukeboxSongPlayer
                  .setSongWithoutPlaying((Holder<JukeboxSong>)arg1_m3e4cabd07c3791ec, arg0_m0cbd27d009ce1edd.getLong("ticks_since_song_started"))
            );
      }
   }

   @Override
   public void setTheItem(ItemStack arg0_mba2c84558c91de56) {
      this.item = arg0_mba2c84558c91de56;
      boolean local2_3_mba2c84558c91de56 = !this.item.isEmpty();
      Optional<Holder<JukeboxSong>> local3_4_mba2c84558c91de56 = JukeboxSong.fromStack(this.level.registryAccess(), this.item);
      this.notifyItemChangedInJukebox(local2_3_mba2c84558c91de56);
      if (local2_3_mba2c84558c91de56 && local3_4_mba2c84558c91de56.isPresent()) {
         this.jukeboxSongPlayer.play(this.level, local3_4_mba2c84558c91de56.get());
      } else {
         this.jukeboxSongPlayer.stop(this.level, this.getBlockState());
      }
   }

   @Override
   public boolean canPlaceItem(int arg0_m7ee504636d185478, ItemStack arg1_m7ee504636d185478) {
      return arg1_m7ee504636d185478.has(DataComponents.JUKEBOX_PLAYABLE) && this.getItem(arg0_m7ee504636d185478).isEmpty();
   }

   public void popOutTheItem() {
      if (this.level != null && !this.level.isClientSide) {
         BlockPos local1_1_m5908517009d5c2d0 = this.getBlockPos();
         ItemStack local2_2_m5908517009d5c2d0 = this.getTheItem();
         if (!local2_2_m5908517009d5c2d0.isEmpty()) {
            this.removeTheItem();
            Vec3 local3_3_m5908517009d5c2d0 = Vec3.atLowerCornerWithOffset(local1_1_m5908517009d5c2d0, 0.5, 1.01, 0.5).offsetRandom(this.level.random, 0.7F);
            ItemStack local4_4_m5908517009d5c2d0 = local2_2_m5908517009d5c2d0.copy();
            ItemEntity local5_5_m5908517009d5c2d0 = new ItemEntity(
               this.level, local3_3_m5908517009d5c2d0.x(), local3_3_m5908517009d5c2d0.y(), local3_3_m5908517009d5c2d0.z(), local4_4_m5908517009d5c2d0
            );
            local5_5_m5908517009d5c2d0.setDefaultPickUpDelay();
            this.level.addFreshEntity(local5_5_m5908517009d5c2d0);
         }
      }
   }

   @Override
   public ItemStack splitTheItem(int arg0_m8eef81eff4bb3600) {
      ItemStack local2_1_m8eef81eff4bb3600 = this.item;
      this.setTheItem(ItemStack.EMPTY);
      return local2_1_m8eef81eff4bb3600;
   }

   public int getComparatorOutput() {
      return JukeboxSong.fromStack(this.level.registryAccess(), this.item).map(Holder::value).map(JukeboxSong::comparatorOutput).orElse(0);
   }

   @Override
   public ItemStack getTheItem() {
      return this.item;
   }

   public static void tick(
      Level arg0_md57bd47c6a439450, BlockPos arg1_md57bd47c6a439450, BlockState arg2_md57bd47c6a439450, JukeboxBlockEntity arg3_md57bd47c6a439450
   ) {
      arg3_md57bd47c6a439450.jukeboxSongPlayer.tick(arg0_md57bd47c6a439450, arg2_md57bd47c6a439450);
   }
}
