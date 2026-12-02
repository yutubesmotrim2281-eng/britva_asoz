package net.minecraft.world.level.levelgen.structure.pieces;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import com.mojang.logging.LogUtils;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import org.slf4j.Logger;

public record PiecesContainer(List<StructurePiece> pieces) {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final ResourceLocation JIGSAW_RENAME = ResourceLocation.withDefaultNamespace("jigsaw");
   private static final Map<ResourceLocation, ResourceLocation> RENAMES = ImmutableMap.<ResourceLocation, ResourceLocation>builder()
      .put(ResourceLocation.withDefaultNamespace("nvi"), JIGSAW_RENAME)
      .put(ResourceLocation.withDefaultNamespace("pcp"), JIGSAW_RENAME)
      .put(ResourceLocation.withDefaultNamespace("bastionremnant"), JIGSAW_RENAME)
      .put(ResourceLocation.withDefaultNamespace("runtime"), JIGSAW_RENAME)
      .build();

   public boolean isInsidePiece(BlockPos arg0_ma88cb38a210c7469) {
      for (StructurePiece local3_2_ma88cb38a210c7469 : this.pieces) {
         if (local3_2_ma88cb38a210c7469.getBoundingBox().isInside(arg0_ma88cb38a210c7469)) {
            return true;
         }
      }

      return false;
   }

   public PiecesContainer(List<StructurePiece> pieces) {
      this.pieces = List.copyOf(pieces);
   }

   public BoundingBox calculateBoundingBox() {
      return StructurePiece.createBoundingBox(this.pieces.stream());
   }

   public static PiecesContainer load(ListTag arg0_md5d68494f74b9ef9, StructurePieceSerializationContext arg1_md5d68494f74b9ef9) {
      List<StructurePiece> local2_1_md5d68494f74b9ef9 = Lists.newArrayList();

      for (int local3_2_md5d68494f74b9ef9 = 0; local3_2_md5d68494f74b9ef9 < arg0_md5d68494f74b9ef9.size(); local3_2_md5d68494f74b9ef9++) {
         CompoundTag local4_3_md5d68494f74b9ef9 = arg0_md5d68494f74b9ef9.getCompound(local3_2_md5d68494f74b9ef9);
         String local5_4_md5d68494f74b9ef9 = local4_3_md5d68494f74b9ef9.getString("id").toLowerCase(Locale.ROOT);
         ResourceLocation local6_5_md5d68494f74b9ef9 = ResourceLocation.parse(local5_4_md5d68494f74b9ef9);
         ResourceLocation local7_6_md5d68494f74b9ef9 = RENAMES.getOrDefault(local6_5_md5d68494f74b9ef9, local6_5_md5d68494f74b9ef9);
         StructurePieceType local8_7_md5d68494f74b9ef9 = BuiltInRegistries.STRUCTURE_PIECE.getValue(local7_6_md5d68494f74b9ef9);
         if (local8_7_md5d68494f74b9ef9 == null) {
            LOGGER.error("Unknown structure piece id: {}", local7_6_md5d68494f74b9ef9);
         } else {
            try {
               StructurePiece local9_9_md5d68494f74b9ef9 = local8_7_md5d68494f74b9ef9.load(arg1_md5d68494f74b9ef9, local4_3_md5d68494f74b9ef9);
               local2_1_md5d68494f74b9ef9.add(local9_9_md5d68494f74b9ef9);
            } catch (Exception local9_12_md5d68494f74b9ef9) {
               LOGGER.error("Exception loading structure piece with id {}", local7_6_md5d68494f74b9ef9, local9_12_md5d68494f74b9ef9);
            }
         }
      }

      return new PiecesContainer(local2_1_md5d68494f74b9ef9);
   }

   public Tag save(StructurePieceSerializationContext arg0_m95de4a91813647e6) {
      ListTag local2_1_m95de4a91813647e6 = new ListTag();

      for (StructurePiece local4_3_m95de4a91813647e6 : this.pieces) {
         local2_1_m95de4a91813647e6.add(local4_3_m95de4a91813647e6.createTag(arg0_m95de4a91813647e6));
      }

      return local2_1_m95de4a91813647e6;
   }

   public boolean isEmpty() {
      return this.pieces.isEmpty();
   }
}
