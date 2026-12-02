package net.minecraft.world.level.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.JigsawBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.pools.JigsawPlacement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

public class JigsawBlockEntity extends BlockEntity {
   public static final String TARGET = "target";
   public static final String POOL = "pool";
   public static final String JOINT = "joint";
   public static final String PLACEMENT_PRIORITY = "placement_priority";
   public static final String SELECTION_PRIORITY = "selection_priority";
   public static final String NAME = "name";
   public static final String FINAL_STATE = "final_state";
   private ResourceLocation name = ResourceLocation.withDefaultNamespace("empty");
   private ResourceLocation target = ResourceLocation.withDefaultNamespace("empty");
   private ResourceKey<StructureTemplatePool> pool = ResourceKey.create(Registries.TEMPLATE_POOL, ResourceLocation.withDefaultNamespace("empty"));
   private JigsawBlockEntity.JointType joint = JigsawBlockEntity.JointType.ROLLABLE;
   private String finalState = "minecraft:air";
   private int placementPriority;
   private int selectionPriority;

   public int getPlacementPriority() {
      return this.placementPriority;
   }

   public void generate(ServerLevel arg0_mdbf9eefa4bdfe4e1, int arg1_mdbf9eefa4bdfe4e1, boolean arg2_mdbf9eefa4bdfe4e1) {
      BlockPos local4_1_mdbf9eefa4bdfe4e1 = this.getBlockPos().relative(this.getBlockState().getValue(JigsawBlock.ORIENTATION).front());
      Registry<StructureTemplatePool> local5_2_mdbf9eefa4bdfe4e1 = arg0_mdbf9eefa4bdfe4e1.registryAccess().lookupOrThrow(Registries.TEMPLATE_POOL);
      Holder<StructureTemplatePool> local6_3_mdbf9eefa4bdfe4e1 = local5_2_mdbf9eefa4bdfe4e1.getOrThrow(this.pool);
      JigsawPlacement.generateJigsaw(
         arg0_mdbf9eefa4bdfe4e1, local6_3_mdbf9eefa4bdfe4e1, this.target, arg1_mdbf9eefa4bdfe4e1, local4_1_mdbf9eefa4bdfe4e1, arg2_mdbf9eefa4bdfe4e1
      );
   }

   public String getFinalState() {
      return this.finalState;
   }

   public int getSelectionPriority() {
      return this.selectionPriority;
   }

   public void setPlacementPriority(int arg0_mcf9bed557bca66ac) {
      this.placementPriority = arg0_mcf9bed557bca66ac;
   }

   public ResourceKey<StructureTemplatePool> getPool() {
      return this.pool;
   }

   public void setFinalState(String arg0_m3f6dedd700e3322b) {
      this.finalState = arg0_m3f6dedd700e3322b;
   }

   public JigsawBlockEntity(BlockPos arg0_m29a253c2d16829c6, BlockState arg1_m29a253c2d16829c6) {
      super(BlockEntityType.JIGSAW, arg0_m29a253c2d16829c6, arg1_m29a253c2d16829c6);
   }

   public ResourceLocation getTarget() {
      return this.target;
   }

   public void setSelectionPriority(int arg0_m288bf278ecbdf74e) {
      this.selectionPriority = arg0_m288bf278ecbdf74e;
   }

   @Override
   public CompoundTag getUpdateTag(HolderLookup.Provider arg0_m24290809cc4c241f) {
      return this.saveCustomOnly(arg0_m24290809cc4c241f);
   }

   public void setName(ResourceLocation arg0_mcbc292a64f92ac2f) {
      this.name = arg0_mcbc292a64f92ac2f;
   }

   public void setTarget(ResourceLocation arg0_m12afe90831978c7b) {
      this.target = arg0_m12afe90831978c7b;
   }

   public void setJoint(JigsawBlockEntity.JointType arg0_mbc963d607d5744c4) {
      this.joint = arg0_mbc963d607d5744c4;
   }

   @Override
   protected void loadAdditional(CompoundTag arg0_m357ae9d08dad4160, HolderLookup.Provider arg1_m357ae9d08dad4160) {
      super.loadAdditional(arg0_m357ae9d08dad4160, arg1_m357ae9d08dad4160);
      this.name = ResourceLocation.parse(arg0_m357ae9d08dad4160.getString("name"));
      this.target = ResourceLocation.parse(arg0_m357ae9d08dad4160.getString("target"));
      this.pool = ResourceKey.create(Registries.TEMPLATE_POOL, ResourceLocation.parse(arg0_m357ae9d08dad4160.getString("pool")));
      this.finalState = arg0_m357ae9d08dad4160.getString("final_state");
      this.joint = StructureTemplate.getJointType(arg0_m357ae9d08dad4160, this.getBlockState());
      this.placementPriority = arg0_m357ae9d08dad4160.getInt("placement_priority");
      this.selectionPriority = arg0_m357ae9d08dad4160.getInt("selection_priority");
   }

   public ResourceLocation getName() {
      return this.name;
   }

   @Override
   protected void saveAdditional(CompoundTag arg0_m1ad6b920db9b4feb, HolderLookup.Provider arg1_m1ad6b920db9b4feb) {
      super.saveAdditional(arg0_m1ad6b920db9b4feb, arg1_m1ad6b920db9b4feb);
      arg0_m1ad6b920db9b4feb.putString("name", this.name.toString());
      arg0_m1ad6b920db9b4feb.putString("target", this.target.toString());
      arg0_m1ad6b920db9b4feb.putString("pool", this.pool.location().toString());
      arg0_m1ad6b920db9b4feb.putString("final_state", this.finalState);
      arg0_m1ad6b920db9b4feb.putString("joint", this.joint.getSerializedName());
      arg0_m1ad6b920db9b4feb.putInt("placement_priority", this.placementPriority);
      arg0_m1ad6b920db9b4feb.putInt("selection_priority", this.selectionPriority);
   }

   public void setPool(ResourceKey<StructureTemplatePool> arg0_m3040012228ee1929) {
      this.pool = arg0_m3040012228ee1929;
   }

   public ClientboundBlockEntityDataPacket getUpdatePacket() {
      return ClientboundBlockEntityDataPacket.create(this);
   }

   public JigsawBlockEntity.JointType getJoint() {
      return this.joint;
   }

   public enum JointType implements StringRepresentable {
      ROLLABLE("rollable"),
      ALIGNED("aligned");

      public static final StringRepresentable.EnumCodec<JigsawBlockEntity.JointType> CODEC = StringRepresentable.fromEnum(JigsawBlockEntity.JointType::values);
      private final String name;

      JointType(String var3) {
         this.name = var3;
      }

      @Override
      public String getSerializedName() {
         return this.name;
      }

      public Component getTranslatedName() {
         return Component.translatable("jigsaw_block.joint." + this.name);
      }
   }
}
