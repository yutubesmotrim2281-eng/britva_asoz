package net.minecraft.world.level.block.entity;

import java.util.Iterator;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringUtil;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.StructureBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.StructureMode;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockRotProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.minecraft.ResourceLocationException;

public class StructureBlockEntity extends BlockEntity {
   private static final int SCAN_CORNER_BLOCKS_RANGE = 5;
   public static final int MAX_OFFSET_PER_AXIS = 48;
   public static final int MAX_SIZE_PER_AXIS = 48;
   public static final String AUTHOR_TAG = "author";
   @Nullable
   private ResourceLocation structureName;
   private String author = "";
   private String metaData = "";
   private BlockPos structurePos = new BlockPos(0, 1, 0);
   private Vec3i structureSize = Vec3i.ZERO;
   private Mirror mirror = Mirror.NONE;
   private Rotation rotation = Rotation.NONE;
   private StructureMode mode;
   private boolean ignoreEntities = true;
   private boolean powered;
   private boolean showAir;
   private boolean showBoundingBox = true;
   private float integrity = 1.0F;
   private long seed;

   public boolean saveStructure(boolean arg0_m01f03431fad8274b) {
      if (this.structureName == null) {
         return false;
      }

      BlockPos local2_2_m01f03431fad8274b = this.getBlockPos().offset(this.structurePos);
      ServerLevel local3_3_m01f03431fad8274b = (ServerLevel)this.level;
      StructureTemplateManager local4_4_m01f03431fad8274b = local3_3_m01f03431fad8274b.getStructureManager();

      StructureTemplate local5_5_m01f03431fad8274b;
      try {
         local5_5_m01f03431fad8274b = local4_4_m01f03431fad8274b.getOrCreate(this.structureName);
      } catch (net.minecraft.ResourceLocationException local6_7_m01f03431fad8274b) {
         return false;
      }

      local5_5_m01f03431fad8274b.fillFromWorld(this.level, local2_2_m01f03431fad8274b, this.structureSize, !this.ignoreEntities, Blocks.STRUCTURE_VOID);
      local5_5_m01f03431fad8274b.setAuthor(this.author);
      if (arg0_m01f03431fad8274b) {
         try {
            return local4_4_m01f03431fad8274b.save(this.structureName);
         } catch (net.minecraft.ResourceLocationException local6_14_m01f03431fad8274b) {
            return false;
         }
      } else {
         return true;
      }
   }

   public void setShowBoundingBox(boolean arg0_m88698d3c6556436c) {
      this.showBoundingBox = arg0_m88698d3c6556436c;
   }

   @Override
   public CompoundTag getUpdateTag(HolderLookup.Provider arg0_me9f330fe96a573a7) {
      return this.saveCustomOnly(arg0_me9f330fe96a573a7);
   }

   public String getMetaData() {
      return this.metaData;
   }

   public void setStructureName(@Nullable ResourceLocation arg0_m4e4c05e85824005b) {
      this.structureName = arg0_m4e4c05e85824005b;
   }

   public boolean placeStructureIfSameSize(ServerLevel arg0_mdd48dd75270bcc8b) {
      if (this.mode == StructureMode.LOAD && this.structureName != null) {
         StructureTemplate local2_1_mdd48dd75270bcc8b = arg0_mdd48dd75270bcc8b.getStructureManager().get(this.structureName).orElse(null);
         if (local2_1_mdd48dd75270bcc8b == null) {
            return false;
         } else if (local2_1_mdd48dd75270bcc8b.getSize().equals(this.structureSize)) {
            this.placeStructure(arg0_mdd48dd75270bcc8b, local2_1_mdd48dd75270bcc8b);
            return true;
         } else {
            this.loadStructureInfo(local2_1_mdd48dd75270bcc8b);
            return false;
         }
      } else {
         return false;
      }
   }

   public Rotation getRotation() {
      return this.rotation;
   }

   private void placeStructure(ServerLevel arg0_m53b991f08e623ab7, StructureTemplate arg1_m53b991f08e623ab7) {
      this.loadStructureInfo(arg1_m53b991f08e623ab7);
      StructurePlaceSettings local3_1_m53b991f08e623ab7 = new StructurePlaceSettings()
         .setMirror(this.mirror)
         .setRotation(this.rotation)
         .setIgnoreEntities(this.ignoreEntities);
      if (this.integrity < 1.0F) {
         local3_1_m53b991f08e623ab7.clearProcessors()
            .addProcessor(new BlockRotProcessor(Mth.clamp(this.integrity, 0.0F, 1.0F)))
            .setRandom(createRandom(this.seed));
      }

      BlockPos local4_3_m53b991f08e623ab7 = this.getBlockPos().offset(this.structurePos);
      arg1_m53b991f08e623ab7.placeInWorld(
         arg0_m53b991f08e623ab7, local4_3_m53b991f08e623ab7, local4_3_m53b991f08e623ab7, local3_1_m53b991f08e623ab7, createRandom(this.seed), 2
      );
   }

   public void setMirror(Mirror arg0_m2c3ebc45ad2f60ae) {
      this.mirror = arg0_m2c3ebc45ad2f60ae;
   }

   public void setMode(StructureMode arg0_m168212471e03410d) {
      this.mode = arg0_m168212471e03410d;
      BlockState local2_1_m168212471e03410d = this.level.getBlockState(this.getBlockPos());
      if (local2_1_m168212471e03410d.is(Blocks.STRUCTURE_BLOCK)) {
         this.level.setBlock(this.getBlockPos(), local2_1_m168212471e03410d.setValue(StructureBlock.MODE, arg0_m168212471e03410d), 2);
      }
   }

   public String getStructureName() {
      return this.structureName == null ? "" : this.structureName.toString();
   }

   public StructureMode getMode() {
      return this.mode;
   }

   public ClientboundBlockEntityDataPacket getUpdatePacket() {
      return ClientboundBlockEntityDataPacket.create(this);
   }

   public boolean detectSize() {
      if (this.mode != StructureMode.SAVE) {
         return false;
      }

      BlockPos local1_2_m38e924dd32ee320d = this.getBlockPos();
      int local2_3_m38e924dd32ee320d = 80;
      BlockPos local3_4_m38e924dd32ee320d = new BlockPos(local1_2_m38e924dd32ee320d.getX() - 80, this.level.getMinY(), local1_2_m38e924dd32ee320d.getZ() - 80);
      BlockPos local4_5_m38e924dd32ee320d = new BlockPos(local1_2_m38e924dd32ee320d.getX() + 80, this.level.getMaxY(), local1_2_m38e924dd32ee320d.getZ() + 80);
      Stream<BlockPos> local5_6_m38e924dd32ee320d = this.getRelatedCorners(local3_4_m38e924dd32ee320d, local4_5_m38e924dd32ee320d);
      return calculateEnclosingBoundingBox(local1_2_m38e924dd32ee320d, local5_6_m38e924dd32ee320d)
         .filter(
            arg1_m2c97cfb4ed7c3bd8 -> {
               int local3_1_m2c97cfb4ed7c3bd8 = arg1_m2c97cfb4ed7c3bd8.maxX() - arg1_m2c97cfb4ed7c3bd8.minX();
               int local4_2_m2c97cfb4ed7c3bd8 = arg1_m2c97cfb4ed7c3bd8.maxY() - arg1_m2c97cfb4ed7c3bd8.minY();
               int local5_3_m2c97cfb4ed7c3bd8 = arg1_m2c97cfb4ed7c3bd8.maxZ() - arg1_m2c97cfb4ed7c3bd8.minZ();
               if (local3_1_m2c97cfb4ed7c3bd8 > 1 && local4_2_m2c97cfb4ed7c3bd8 > 1 && local5_3_m2c97cfb4ed7c3bd8 > 1) {
                  this.structurePos = new BlockPos(
                     arg1_m2c97cfb4ed7c3bd8.minX() - local1_2_m38e924dd32ee320d.getX() + 1,
                     arg1_m2c97cfb4ed7c3bd8.minY() - local1_2_m38e924dd32ee320d.getY() + 1,
                     arg1_m2c97cfb4ed7c3bd8.minZ() - local1_2_m38e924dd32ee320d.getZ() + 1
                  );
                  this.structureSize = new Vec3i(local3_1_m2c97cfb4ed7c3bd8 - 1, local4_2_m2c97cfb4ed7c3bd8 - 1, local5_3_m2c97cfb4ed7c3bd8 - 1);
                  this.setChanged();
                  BlockState local6_4_m2c97cfb4ed7c3bd8 = this.level.getBlockState(local1_2_m38e924dd32ee320d);
                  this.level.sendBlockUpdated(local1_2_m38e924dd32ee320d, local6_4_m2c97cfb4ed7c3bd8, local6_4_m2c97cfb4ed7c3bd8, 3);
                  return true;
               } else {
                  return false;
               }
            }
         )
         .isPresent();
   }

   public void setIntegrity(float arg0_ma6b91c1a1a19ed27) {
      this.integrity = arg0_ma6b91c1a1a19ed27;
   }

   public void setPowered(boolean arg0_m0eaad19a7f2f563c) {
      this.powered = arg0_m0eaad19a7f2f563c;
   }

   public void createdBy(LivingEntity arg0_m973618f78730acee) {
      this.author = arg0_m973618f78730acee.getName().getString();
   }

   public void setSeed(long arg0_m1a3e587b0893a649) {
      this.seed = arg0_m1a3e587b0893a649;
   }

   public Mirror getMirror() {
      return this.mirror;
   }

   public boolean isStructureLoadable() {
      if (this.mode == StructureMode.LOAD && !this.level.isClientSide && this.structureName != null) {
         ServerLevel local1_1_m8f4c87bc44ca8951 = (ServerLevel)this.level;
         StructureTemplateManager local2_2_m8f4c87bc44ca8951 = local1_1_m8f4c87bc44ca8951.getStructureManager();

         try {
            return local2_2_m8f4c87bc44ca8951.get(this.structureName).isPresent();
         } catch (net.minecraft.ResourceLocationException local3_5_m8f4c87bc44ca8951) {
            return false;
         }
      } else {
         return false;
      }
   }

   public static RandomSource createRandom(long arg0_m2aecb46d605cc302) {
      return arg0_m2aecb46d605cc302 == 0L ? RandomSource.create(Util.getMillis()) : RandomSource.create(arg0_m2aecb46d605cc302);
   }

   public StructureBlockEntity(BlockPos arg0_m17fcbcbf1cec4ee8, BlockState arg1_m17fcbcbf1cec4ee8) {
      super(BlockEntityType.STRUCTURE_BLOCK, arg0_m17fcbcbf1cec4ee8, arg1_m17fcbcbf1cec4ee8);
      this.mode = arg1_m17fcbcbf1cec4ee8.getValue(StructureBlock.MODE);
   }

   public void setRotation(Rotation arg0_me563b26620253956) {
      this.rotation = arg0_me563b26620253956;
   }

   public void unloadStructure() {
      if (this.structureName != null) {
         ServerLevel local1_1_mec34909dbc728e79 = (ServerLevel)this.level;
         StructureTemplateManager local2_2_mec34909dbc728e79 = local1_1_mec34909dbc728e79.getStructureManager();
         local2_2_mec34909dbc728e79.remove(this.structureName);
      }
   }

   private Stream<BlockPos> getRelatedCorners(BlockPos arg0_mf026b8dcc0153a8d, BlockPos arg1_mf026b8dcc0153a8d) {
      return BlockPos.betweenClosedStream(arg0_mf026b8dcc0153a8d, arg1_mf026b8dcc0153a8d)
         .filter(arg0_m9da7ac2276f49f61 -> this.level.getBlockState(arg0_m9da7ac2276f49f61).is(Blocks.STRUCTURE_BLOCK))
         .map(this.level::getBlockEntity)
         .filter(arg0_mb859c6de9161d069 -> arg0_mb859c6de9161d069 instanceof StructureBlockEntity)
         .map(arg0_mb2e9308eaeae410e -> (StructureBlockEntity)arg0_mb2e9308eaeae410e)
         .filter(
            arg0_m0ed738dca3c5e41e -> arg0_m0ed738dca3c5e41e.mode == StructureMode.CORNER
               && Objects.equals(this.structureName, arg0_m0ed738dca3c5e41e.structureName)
         )
         .map(BlockEntity::getBlockPos);
   }

   public float getIntegrity() {
      return this.integrity;
   }

   public boolean isPowered() {
      return this.powered;
   }

   @Override
   protected void loadAdditional(CompoundTag arg0_mc14bfa6cf71879f2, HolderLookup.Provider arg1_mc14bfa6cf71879f2) {
      super.loadAdditional(arg0_mc14bfa6cf71879f2, arg1_mc14bfa6cf71879f2);
      this.setStructureName(arg0_mc14bfa6cf71879f2.getString("name"));
      this.author = arg0_mc14bfa6cf71879f2.getString("author");
      this.metaData = arg0_mc14bfa6cf71879f2.getString("metadata");
      int local3_1_mc14bfa6cf71879f2 = Mth.clamp(arg0_mc14bfa6cf71879f2.getInt("posX"), -48, 48);
      int local4_2_mc14bfa6cf71879f2 = Mth.clamp(arg0_mc14bfa6cf71879f2.getInt("posY"), -48, 48);
      int local5_3_mc14bfa6cf71879f2 = Mth.clamp(arg0_mc14bfa6cf71879f2.getInt("posZ"), -48, 48);
      this.structurePos = new BlockPos(local3_1_mc14bfa6cf71879f2, local4_2_mc14bfa6cf71879f2, local5_3_mc14bfa6cf71879f2);
      int local6_4_mc14bfa6cf71879f2 = Mth.clamp(arg0_mc14bfa6cf71879f2.getInt("sizeX"), 0, 48);
      int local7_5_mc14bfa6cf71879f2 = Mth.clamp(arg0_mc14bfa6cf71879f2.getInt("sizeY"), 0, 48);
      int local8_6_mc14bfa6cf71879f2 = Mth.clamp(arg0_mc14bfa6cf71879f2.getInt("sizeZ"), 0, 48);
      this.structureSize = new Vec3i(local6_4_mc14bfa6cf71879f2, local7_5_mc14bfa6cf71879f2, local8_6_mc14bfa6cf71879f2);

      try {
         this.rotation = Rotation.valueOf(arg0_mc14bfa6cf71879f2.getString("rotation"));
      } catch (IllegalArgumentException local9_10_mc14bfa6cf71879f2) {
         this.rotation = Rotation.NONE;
      }

      try {
         this.mirror = Mirror.valueOf(arg0_mc14bfa6cf71879f2.getString("mirror"));
      } catch (IllegalArgumentException local9_14_mc14bfa6cf71879f2) {
         this.mirror = Mirror.NONE;
      }

      try {
         this.mode = StructureMode.valueOf(arg0_mc14bfa6cf71879f2.getString("mode"));
      } catch (IllegalArgumentException local9_18_mc14bfa6cf71879f2) {
         this.mode = StructureMode.DATA;
      }

      this.ignoreEntities = arg0_mc14bfa6cf71879f2.getBoolean("ignoreEntities");
      this.powered = arg0_mc14bfa6cf71879f2.getBoolean("powered");
      this.showAir = arg0_mc14bfa6cf71879f2.getBoolean("showair");
      this.showBoundingBox = arg0_mc14bfa6cf71879f2.getBoolean("showboundingbox");
      if (arg0_mc14bfa6cf71879f2.contains("integrity")) {
         this.integrity = arg0_mc14bfa6cf71879f2.getFloat("integrity");
      } else {
         this.integrity = 1.0F;
      }

      this.seed = arg0_mc14bfa6cf71879f2.getLong("seed");
      this.updateBlockState();
   }

   public void setStructureName(@Nullable String arg0_m7240d7e7e1619c52) {
      this.setStructureName(StringUtil.isNullOrEmpty(arg0_m7240d7e7e1619c52) ? null : ResourceLocation.tryParse(arg0_m7240d7e7e1619c52));
   }

   public void placeStructure(ServerLevel arg0_mc104cbdf693ccf8a) {
      StructureTemplate local2_1_mc104cbdf693ccf8a = this.getStructureTemplate(arg0_mc104cbdf693ccf8a);
      if (local2_1_mc104cbdf693ccf8a != null) {
         this.placeStructure(arg0_mc104cbdf693ccf8a, local2_1_mc104cbdf693ccf8a);
      }
   }

   public void setIgnoreEntities(boolean arg0_mf4d7b56eec2df4cb) {
      this.ignoreEntities = arg0_mf4d7b56eec2df4cb;
   }

   private static Optional<BoundingBox> calculateEnclosingBoundingBox(BlockPos arg0_ma2ef74ff438637d4, Stream<BlockPos> arg1_ma2ef74ff438637d4) {
      Iterator<BlockPos> local2_1_ma2ef74ff438637d4 = arg1_ma2ef74ff438637d4.iterator();
      if (!local2_1_ma2ef74ff438637d4.hasNext()) {
         return Optional.empty();
      }

      BlockPos local3_3_ma2ef74ff438637d4 = local2_1_ma2ef74ff438637d4.next();
      BoundingBox local4_4_ma2ef74ff438637d4 = new BoundingBox(local3_3_ma2ef74ff438637d4);
      if (local2_1_ma2ef74ff438637d4.hasNext()) {
         local2_1_ma2ef74ff438637d4.forEachRemaining(local4_4_ma2ef74ff438637d4::encapsulate);
      } else {
         local4_4_ma2ef74ff438637d4.encapsulate(arg0_ma2ef74ff438637d4);
      }

      return Optional.of(local4_4_ma2ef74ff438637d4);
   }

   public void setStructurePos(BlockPos arg0_m9f3fc9c4dac2fde6) {
      this.structurePos = arg0_m9f3fc9c4dac2fde6;
   }

   public boolean usedBy(Player arg0_m014110f001d84d93) {
      if (!arg0_m014110f001d84d93.canUseGameMasterBlocks()) {
         return false;
      }

      if (arg0_m014110f001d84d93.getCommandSenderWorld().isClientSide) {
         arg0_m014110f001d84d93.openStructureBlock(this);
      }

      return true;
   }

   public void setStructureSize(Vec3i arg0_mf53ec5533b200a00) {
      this.structureSize = arg0_mf53ec5533b200a00;
   }

   private void updateBlockState() {
      if (this.level != null) {
         BlockPos local1_1_m435da77b22256284 = this.getBlockPos();
         BlockState local2_2_m435da77b22256284 = this.level.getBlockState(local1_1_m435da77b22256284);
         if (local2_2_m435da77b22256284.is(Blocks.STRUCTURE_BLOCK)) {
            this.level.setBlock(local1_1_m435da77b22256284, local2_2_m435da77b22256284.setValue(StructureBlock.MODE, this.mode), 2);
         }
      }
   }

   public boolean saveStructure() {
      return this.mode != StructureMode.SAVE ? false : this.saveStructure(true);
   }

   public void setShowAir(boolean arg0_m8a4a04dbe99072ad) {
      this.showAir = arg0_m8a4a04dbe99072ad;
   }

   public boolean loadStructureInfo(ServerLevel arg0_mf1a81140eb019a57) {
      StructureTemplate local2_1_mf1a81140eb019a57 = this.getStructureTemplate(arg0_mf1a81140eb019a57);
      if (local2_1_mf1a81140eb019a57 == null) {
         return false;
      }

      this.loadStructureInfo(local2_1_mf1a81140eb019a57);
      return true;
   }

   private void loadStructureInfo(StructureTemplate arg0_mefd8505eea9dbabd) {
      this.author = !StringUtil.isNullOrEmpty(arg0_mefd8505eea9dbabd.getAuthor()) ? arg0_mefd8505eea9dbabd.getAuthor() : "";
      this.structureSize = arg0_mefd8505eea9dbabd.getSize();
      this.setChanged();
   }

   @Nullable
   private StructureTemplate getStructureTemplate(ServerLevel arg0_md34e8d57a7f0d426) {
      return this.structureName == null ? null : arg0_md34e8d57a7f0d426.getStructureManager().get(this.structureName).orElse(null);
   }

   public boolean hasStructureName() {
      return this.structureName != null;
   }

   public boolean isIgnoreEntities() {
      return this.ignoreEntities;
   }

   @Override
   protected void saveAdditional(CompoundTag arg0_md075d71e66025a14, HolderLookup.Provider arg1_md075d71e66025a14) {
      super.saveAdditional(arg0_md075d71e66025a14, arg1_md075d71e66025a14);
      arg0_md075d71e66025a14.putString("name", this.getStructureName());
      arg0_md075d71e66025a14.putString("author", this.author);
      arg0_md075d71e66025a14.putString("metadata", this.metaData);
      arg0_md075d71e66025a14.putInt("posX", this.structurePos.getX());
      arg0_md075d71e66025a14.putInt("posY", this.structurePos.getY());
      arg0_md075d71e66025a14.putInt("posZ", this.structurePos.getZ());
      arg0_md075d71e66025a14.putInt("sizeX", this.structureSize.getX());
      arg0_md075d71e66025a14.putInt("sizeY", this.structureSize.getY());
      arg0_md075d71e66025a14.putInt("sizeZ", this.structureSize.getZ());
      arg0_md075d71e66025a14.putString("rotation", this.rotation.toString());
      arg0_md075d71e66025a14.putString("mirror", this.mirror.toString());
      arg0_md075d71e66025a14.putString("mode", this.mode.toString());
      arg0_md075d71e66025a14.putBoolean("ignoreEntities", this.ignoreEntities);
      arg0_md075d71e66025a14.putBoolean("powered", this.powered);
      arg0_md075d71e66025a14.putBoolean("showair", this.showAir);
      arg0_md075d71e66025a14.putBoolean("showboundingbox", this.showBoundingBox);
      arg0_md075d71e66025a14.putFloat("integrity", this.integrity);
      arg0_md075d71e66025a14.putLong("seed", this.seed);
   }

   public boolean getShowBoundingBox() {
      return this.showBoundingBox;
   }

   public void setMetaData(String arg0_m56315cc39cd4ee69) {
      this.metaData = arg0_m56315cc39cd4ee69;
   }

   public BlockPos getStructurePos() {
      return this.structurePos;
   }

   public long getSeed() {
      return this.seed;
   }

   public Vec3i getStructureSize() {
      return this.structureSize;
   }

   public boolean getShowAir() {
      return this.showAir;
   }

   public enum UpdateType {
      UPDATE_DATA,
      SAVE_AREA,
      LOAD_AREA,
      SCAN_AREA;
   }
}
