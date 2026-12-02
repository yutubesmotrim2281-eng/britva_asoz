package net.minecraft.world.level.saveddata.maps;

import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;

public class MapFrame {
   private final BlockPos pos;
   private final int rotation;
   private final int entityId;

   public BlockPos getPos() {
      return this.pos;
   }

   public CompoundTag save() {
      CompoundTag local1_1_m2f82dff91cc3e08d = new CompoundTag();
      local1_1_m2f82dff91cc3e08d.put("pos", NbtUtils.writeBlockPos(this.pos));
      local1_1_m2f82dff91cc3e08d.putInt("rotation", this.rotation);
      local1_1_m2f82dff91cc3e08d.putInt("entity_id", this.entityId);
      return local1_1_m2f82dff91cc3e08d;
   }

   public MapFrame(BlockPos arg0_mf3006ddcc0d1cceb, int arg1_mf3006ddcc0d1cceb, int arg2_mf3006ddcc0d1cceb) {
      this.pos = arg0_mf3006ddcc0d1cceb;
      this.rotation = arg1_mf3006ddcc0d1cceb;
      this.entityId = arg2_mf3006ddcc0d1cceb;
   }

   public int getRotation() {
      return this.rotation;
   }

   @Nullable
   public static MapFrame load(CompoundTag arg0_m077864c032f8e399) {
      Optional<BlockPos> local1_1_m077864c032f8e399 = NbtUtils.readBlockPos(arg0_m077864c032f8e399, "pos");
      if (local1_1_m077864c032f8e399.isEmpty()) {
         return null;
      }

      int local2_3_m077864c032f8e399 = arg0_m077864c032f8e399.getInt("rotation");
      int local3_4_m077864c032f8e399 = arg0_m077864c032f8e399.getInt("entity_id");
      return new MapFrame(local1_1_m077864c032f8e399.get(), local2_3_m077864c032f8e399, local3_4_m077864c032f8e399);
   }

   public String getId() {
      return frameId(this.pos);
   }

   public int getEntityId() {
      return this.entityId;
   }

   public static String frameId(BlockPos arg0_m7092e3665b9d145a) {
      return "frame-" + arg0_m7092e3665b9d145a.getX() + "," + arg0_m7092e3665b9d145a.getY() + "," + arg0_m7092e3665b9d145a.getZ();
   }
}
