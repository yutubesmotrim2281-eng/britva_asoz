package net.minecraft.world.level.block.entity;

import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.Objects;
import javax.annotation.Nullable;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BrushableBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;

public class BrushableBlockEntity extends BlockEntity {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final String LOOT_TABLE_TAG = "LootTable";
   private static final String LOOT_TABLE_SEED_TAG = "LootTableSeed";
   private static final String HIT_DIRECTION_TAG = "hit_direction";
   private static final String ITEM_TAG = "item";
   private static final int BRUSH_COOLDOWN_TICKS = 10;
   private static final int BRUSH_RESET_TICKS = 40;
   private static final int REQUIRED_BRUSHES_TO_BREAK = 10;
   private int brushCount;
   private long brushCountResetsAtTick;
   private long coolDownEndsAtTick;
   private ItemStack item = ItemStack.EMPTY;
   @Nullable
   private Direction hitDirection;
   @Nullable
   private ResourceKey<LootTable> lootTable;
   private long lootTableSeed;

   public void checkReset(ServerLevel arg0_m575f83f7db9c999b) {
      if (this.brushCount != 0 && arg0_m575f83f7db9c999b.getGameTime() >= this.brushCountResetsAtTick) {
         int local2_1_m575f83f7db9c999b = this.getCompletionState();
         this.brushCount = Math.max(0, this.brushCount - 2);
         int local3_2_m575f83f7db9c999b = this.getCompletionState();
         if (local2_1_m575f83f7db9c999b != local3_2_m575f83f7db9c999b) {
            arg0_m575f83f7db9c999b.setBlock(this.getBlockPos(), this.getBlockState().setValue(BlockStateProperties.DUSTED, local3_2_m575f83f7db9c999b), 3);
         }

         int local4_4_m575f83f7db9c999b = 4;
         this.brushCountResetsAtTick = arg0_m575f83f7db9c999b.getGameTime() + 4L;
      }

      if (this.brushCount == 0) {
         this.hitDirection = null;
         this.brushCountResetsAtTick = 0L;
         this.coolDownEndsAtTick = 0L;
      } else {
         arg0_m575f83f7db9c999b.scheduleTick(this.getBlockPos(), this.getBlockState().getBlock(), 2);
      }
   }

   @Override
   protected void saveAdditional(CompoundTag arg0_m6de2b4e5f34eea21, HolderLookup.Provider arg1_m6de2b4e5f34eea21) {
      super.saveAdditional(arg0_m6de2b4e5f34eea21, arg1_m6de2b4e5f34eea21);
      if (!this.trySaveLootTable(arg0_m6de2b4e5f34eea21) && !this.item.isEmpty()) {
         arg0_m6de2b4e5f34eea21.put("item", this.item.save(arg1_m6de2b4e5f34eea21));
      }
   }

   public ItemStack getItem() {
      return this.item;
   }

   private void dropContent(ServerLevel arg0_m6d89c2f309830b00, Player arg1_m6d89c2f309830b00, ItemStack arg2_m6d89c2f309830b00) {
      this.unpackLootTable(arg0_m6d89c2f309830b00, arg1_m6d89c2f309830b00, arg2_m6d89c2f309830b00);
      if (!this.item.isEmpty()) {
         double local4_1_m6d89c2f309830b00 = EntityType.ITEM.getWidth();
         double local6_2_m6d89c2f309830b00 = 1.0 - local4_1_m6d89c2f309830b00;
         double local8_3_m6d89c2f309830b00 = local4_1_m6d89c2f309830b00 / 2.0;
         Direction local10_4_m6d89c2f309830b00 = Objects.requireNonNullElse(this.hitDirection, Direction.UP);
         BlockPos local11_5_m6d89c2f309830b00 = this.worldPosition.relative(local10_4_m6d89c2f309830b00, 1);
         double local12_6_m6d89c2f309830b00 = local11_5_m6d89c2f309830b00.getX() + 0.5 * local6_2_m6d89c2f309830b00 + local8_3_m6d89c2f309830b00;
         double local14_7_m6d89c2f309830b00 = local11_5_m6d89c2f309830b00.getY() + 0.5 + EntityType.ITEM.getHeight() / 2.0F;
         double local16_8_m6d89c2f309830b00 = local11_5_m6d89c2f309830b00.getZ() + 0.5 * local6_2_m6d89c2f309830b00 + local8_3_m6d89c2f309830b00;
         ItemEntity local18_9_m6d89c2f309830b00 = new ItemEntity(
            arg0_m6d89c2f309830b00,
            local12_6_m6d89c2f309830b00,
            local14_7_m6d89c2f309830b00,
            local16_8_m6d89c2f309830b00,
            this.item.split(arg0_m6d89c2f309830b00.random.nextInt(21) + 10)
         );
         local18_9_m6d89c2f309830b00.setDeltaMovement(Vec3.ZERO);
         arg0_m6d89c2f309830b00.addFreshEntity(local18_9_m6d89c2f309830b00);
         this.item = ItemStack.EMPTY;
      }
   }

   public void setLootTable(ResourceKey<LootTable> arg0_mdfa79463abf714dd, long arg1_mdfa79463abf714dd) {
      this.lootTable = arg0_mdfa79463abf714dd;
      this.lootTableSeed = arg1_mdfa79463abf714dd;
   }

   private void brushingCompleted(ServerLevel arg0_mfca84a08e11917c5, Player arg1_mfca84a08e11917c5, ItemStack arg2_mfca84a08e11917c5) {
      this.dropContent(arg0_mfca84a08e11917c5, arg1_mfca84a08e11917c5, arg2_mfca84a08e11917c5);
      BlockState local4_1_mfca84a08e11917c5 = this.getBlockState();
      arg0_mfca84a08e11917c5.levelEvent(3008, this.getBlockPos(), Block.getId(local4_1_mfca84a08e11917c5));
      Block local5_3_mfca84a08e11917c5;
      if (this.getBlockState().getBlock() instanceof BrushableBlock local6_2_mfca84a08e11917c5) {
         local5_3_mfca84a08e11917c5 = local6_2_mfca84a08e11917c5.getTurnsInto();
      } else {
         local5_3_mfca84a08e11917c5 = Blocks.AIR;
      }

      arg0_mfca84a08e11917c5.setBlock(this.worldPosition, local5_3_mfca84a08e11917c5.defaultBlockState(), 3);
   }

   private boolean tryLoadLootTable(CompoundTag arg0_m04094529306b7dac) {
      if (arg0_m04094529306b7dac.contains("LootTable", 8)) {
         this.lootTable = ResourceKey.create(Registries.LOOT_TABLE, ResourceLocation.parse(arg0_m04094529306b7dac.getString("LootTable")));
         this.lootTableSeed = arg0_m04094529306b7dac.getLong("LootTableSeed");
         return true;
      } else {
         return false;
      }
   }

   private boolean trySaveLootTable(CompoundTag arg0_md8e741555232fdb2) {
      if (this.lootTable == null) {
         return false;
      }

      arg0_md8e741555232fdb2.putString("LootTable", this.lootTable.location().toString());
      if (this.lootTableSeed != 0L) {
         arg0_md8e741555232fdb2.putLong("LootTableSeed", this.lootTableSeed);
      }

      return true;
   }

   @Override
   protected void loadAdditional(CompoundTag arg0_m2dfa234868d2a454, HolderLookup.Provider arg1_m2dfa234868d2a454) {
      super.loadAdditional(arg0_m2dfa234868d2a454, arg1_m2dfa234868d2a454);
      if (!this.tryLoadLootTable(arg0_m2dfa234868d2a454) && arg0_m2dfa234868d2a454.contains("item")) {
         this.item = ItemStack.parse(arg1_m2dfa234868d2a454, arg0_m2dfa234868d2a454.getCompound("item")).orElse(ItemStack.EMPTY);
      } else {
         this.item = ItemStack.EMPTY;
      }

      if (arg0_m2dfa234868d2a454.contains("hit_direction")) {
         this.hitDirection = Direction.values()[arg0_m2dfa234868d2a454.getInt("hit_direction")];
      }
   }

   @Override
   public CompoundTag getUpdateTag(HolderLookup.Provider arg0_me3db8b0d2728bd4c) {
      CompoundTag local2_1_me3db8b0d2728bd4c = super.getUpdateTag(arg0_me3db8b0d2728bd4c);
      if (this.hitDirection != null) {
         local2_1_me3db8b0d2728bd4c.putInt("hit_direction", this.hitDirection.ordinal());
      }

      if (!this.item.isEmpty()) {
         local2_1_me3db8b0d2728bd4c.put("item", this.item.save(arg0_me3db8b0d2728bd4c));
      }

      return local2_1_me3db8b0d2728bd4c;
   }

   private void unpackLootTable(ServerLevel arg0_m79020483942ffc09, Player arg1_m79020483942ffc09, ItemStack arg2_m79020483942ffc09) {
      if (this.lootTable != null) {
         LootTable local4_1_m79020483942ffc09 = arg0_m79020483942ffc09.getServer().reloadableRegistries().getLootTable(this.lootTable);
         if (arg1_m79020483942ffc09 instanceof ServerPlayer local5_2_m79020483942ffc09) {
            CriteriaTriggers.GENERATE_LOOT.trigger(local5_2_m79020483942ffc09, this.lootTable);
         }

         LootParams local5_4_m79020483942ffc09 = new LootParams.Builder(arg0_m79020483942ffc09)
            .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(this.worldPosition))
            .withLuck(arg1_m79020483942ffc09.getLuck())
            .withParameter(LootContextParams.THIS_ENTITY, arg1_m79020483942ffc09)
            .withParameter(LootContextParams.TOOL, arg2_m79020483942ffc09)
            .create(LootContextParamSets.ARCHAEOLOGY);
         ObjectArrayList<ItemStack> local6_5_m79020483942ffc09 = local4_1_m79020483942ffc09.getRandomItems(local5_4_m79020483942ffc09, this.lootTableSeed);

         this.item = switch (local6_5_m79020483942ffc09.size()) {
            case 0 -> ItemStack.EMPTY;
            case 1 -> (ItemStack)local6_5_m79020483942ffc09.getFirst();
            default -> {
               LOGGER.warn("Expected max 1 loot from loot table {}, but got {}", this.lootTable.location(), local6_5_m79020483942ffc09.size());
               yield local6_5_m79020483942ffc09.getFirst();
            }
         };
         this.lootTable = null;
         this.setChanged();
      }
   }

   public ClientboundBlockEntityDataPacket getUpdatePacket() {
      return ClientboundBlockEntityDataPacket.create(this);
   }

   public BrushableBlockEntity(BlockPos arg0_m975d5acb25a3c753, BlockState arg1_m975d5acb25a3c753) {
      super(BlockEntityType.BRUSHABLE_BLOCK, arg0_m975d5acb25a3c753, arg1_m975d5acb25a3c753);
   }

   @Nullable
   public Direction getHitDirection() {
      return this.hitDirection;
   }

   public boolean brush(
      long arg0_m4a4805b357b8fa9e,
      ServerLevel arg1_m4a4805b357b8fa9e,
      Player arg2_m4a4805b357b8fa9e,
      Direction arg3_m4a4805b357b8fa9e,
      ItemStack arg4_m4a4805b357b8fa9e
   ) {
      if (this.hitDirection == null) {
         this.hitDirection = arg3_m4a4805b357b8fa9e;
      }

      this.brushCountResetsAtTick = arg0_m4a4805b357b8fa9e + 40L;
      if (arg0_m4a4805b357b8fa9e < this.coolDownEndsAtTick) {
         return false;
      }

      this.coolDownEndsAtTick = arg0_m4a4805b357b8fa9e + 10L;
      this.unpackLootTable(arg1_m4a4805b357b8fa9e, arg2_m4a4805b357b8fa9e, arg4_m4a4805b357b8fa9e);
      int local7_3_m4a4805b357b8fa9e = this.getCompletionState();
      if (++this.brushCount >= 10) {
         this.brushingCompleted(arg1_m4a4805b357b8fa9e, arg2_m4a4805b357b8fa9e, arg4_m4a4805b357b8fa9e);
         return true;
      }

      arg1_m4a4805b357b8fa9e.scheduleTick(this.getBlockPos(), this.getBlockState().getBlock(), 2);
      int local8_5_m4a4805b357b8fa9e = this.getCompletionState();
      if (local7_3_m4a4805b357b8fa9e != local8_5_m4a4805b357b8fa9e) {
         BlockState local9_6_m4a4805b357b8fa9e = this.getBlockState();
         BlockState local10_7_m4a4805b357b8fa9e = local9_6_m4a4805b357b8fa9e.setValue(BlockStateProperties.DUSTED, local8_5_m4a4805b357b8fa9e);
         arg1_m4a4805b357b8fa9e.setBlock(this.getBlockPos(), local10_7_m4a4805b357b8fa9e, 3);
      }

      return false;
   }

   private int getCompletionState() {
      if (this.brushCount == 0) {
         return 0;
      } else if (this.brushCount < 3) {
         return 1;
      } else {
         return this.brushCount < 6 ? 2 : 3;
      }
   }
}
