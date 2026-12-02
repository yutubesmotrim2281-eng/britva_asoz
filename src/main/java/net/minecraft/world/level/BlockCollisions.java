package net.minecraft.world.level;

import com.google.common.collect.AbstractIterator;
import java.util.function.BiFunction;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Cursor3D;
import net.minecraft.core.SectionPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class BlockCollisions<T> extends AbstractIterator<T> {
   private final AABB box;
   private final CollisionContext context;
   private final Cursor3D cursor;
   private final BlockPos.MutableBlockPos pos;
   private final VoxelShape entityShape;
   private final CollisionGetter collisionGetter;
   private final boolean onlySuffocatingBlocks;
   @Nullable
   private BlockGetter cachedBlockGetter;
   private long cachedBlockGetterPos;
   private final BiFunction<BlockPos.MutableBlockPos, VoxelShape, T> resultProvider;

   @Nullable
   private BlockGetter getChunk(int arg0_m9ecf18e5098d7921, int arg1_m9ecf18e5098d7921) {
      int local3_1_m9ecf18e5098d7921 = SectionPos.blockToSectionCoord(arg0_m9ecf18e5098d7921);
      int local4_2_m9ecf18e5098d7921 = SectionPos.blockToSectionCoord(arg1_m9ecf18e5098d7921);
      long local5_3_m9ecf18e5098d7921 = ChunkPos.asLong(local3_1_m9ecf18e5098d7921, local4_2_m9ecf18e5098d7921);
      if (this.cachedBlockGetter != null && this.cachedBlockGetterPos == local5_3_m9ecf18e5098d7921) {
         return this.cachedBlockGetter;
      }

      BlockGetter local7_5_m9ecf18e5098d7921 = this.collisionGetter.getChunkForCollisions(local3_1_m9ecf18e5098d7921, local4_2_m9ecf18e5098d7921);
      this.cachedBlockGetter = local7_5_m9ecf18e5098d7921;
      this.cachedBlockGetterPos = local5_3_m9ecf18e5098d7921;
      return local7_5_m9ecf18e5098d7921;
   }

   public BlockCollisions(
      CollisionGetter arg0_m1223656c8b954805,
      @Nullable Entity arg1_m1223656c8b954805,
      AABB arg2_m1223656c8b954805,
      boolean arg3_m1223656c8b954805,
      BiFunction<BlockPos.MutableBlockPos, VoxelShape, T> arg4_m1223656c8b954805
   ) {
      this(
         arg0_m1223656c8b954805,
         arg1_m1223656c8b954805 == null ? CollisionContext.empty() : CollisionContext.of(arg1_m1223656c8b954805),
         arg2_m1223656c8b954805,
         arg3_m1223656c8b954805,
         arg4_m1223656c8b954805
      );
   }

   @Override
   protected T computeNext() {
      while (this.cursor.advance()) {
         int local1_1_m9fe598fc07462207 = this.cursor.nextX();
         int local2_2_m9fe598fc07462207 = this.cursor.nextY();
         int local3_3_m9fe598fc07462207 = this.cursor.nextZ();
         int local4_4_m9fe598fc07462207 = this.cursor.getNextType();
         if (local4_4_m9fe598fc07462207 != 3) {
            BlockGetter local5_5_m9fe598fc07462207 = this.getChunk(local1_1_m9fe598fc07462207, local3_3_m9fe598fc07462207);
            if (local5_5_m9fe598fc07462207 != null) {
               this.pos.set(local1_1_m9fe598fc07462207, local2_2_m9fe598fc07462207, local3_3_m9fe598fc07462207);
               BlockState local6_6_m9fe598fc07462207 = local5_5_m9fe598fc07462207.getBlockState(this.pos);
               if ((!this.onlySuffocatingBlocks || local6_6_m9fe598fc07462207.isSuffocating(local5_5_m9fe598fc07462207, this.pos))
                  && (local4_4_m9fe598fc07462207 != 1 || local6_6_m9fe598fc07462207.hasLargeCollisionShape())
                  && (local4_4_m9fe598fc07462207 != 2 || local6_6_m9fe598fc07462207.is(Blocks.MOVING_PISTON))) {
                  VoxelShape local7_10_m9fe598fc07462207 = this.context.getCollisionShape(local6_6_m9fe598fc07462207, this.collisionGetter, this.pos);
                  if (local7_10_m9fe598fc07462207 == Shapes.block()) {
                     if (this.box
                        .intersects(
                           local1_1_m9fe598fc07462207,
                           local2_2_m9fe598fc07462207,
                           local3_3_m9fe598fc07462207,
                           local1_1_m9fe598fc07462207 + 1.0,
                           local2_2_m9fe598fc07462207 + 1.0,
                           local3_3_m9fe598fc07462207 + 1.0
                        )) {
                        return this.resultProvider
                           .apply(
                              this.pos, local7_10_m9fe598fc07462207.move(local1_1_m9fe598fc07462207, local2_2_m9fe598fc07462207, local3_3_m9fe598fc07462207)
                           );
                     }
                  } else {
                     VoxelShape local8_12_m9fe598fc07462207 = local7_10_m9fe598fc07462207.move(
                        local1_1_m9fe598fc07462207, local2_2_m9fe598fc07462207, local3_3_m9fe598fc07462207
                     );
                     if (!local8_12_m9fe598fc07462207.isEmpty() && Shapes.joinIsNotEmpty(local8_12_m9fe598fc07462207, this.entityShape, BooleanOp.AND)) {
                        return this.resultProvider.apply(this.pos, local8_12_m9fe598fc07462207);
                     }
                  }
               }
            }
         }
      }

      return this.endOfData();
   }

   public BlockCollisions(
      CollisionGetter arg0_md933ac9f77ef0f63,
      CollisionContext arg1_md933ac9f77ef0f63,
      AABB arg2_md933ac9f77ef0f63,
      boolean arg3_md933ac9f77ef0f63,
      BiFunction<BlockPos.MutableBlockPos, VoxelShape, T> arg4_md933ac9f77ef0f63
   ) {
      this.context = arg1_md933ac9f77ef0f63;
      this.pos = new BlockPos.MutableBlockPos();
      this.entityShape = Shapes.create(arg2_md933ac9f77ef0f63);
      this.collisionGetter = arg0_md933ac9f77ef0f63;
      this.box = arg2_md933ac9f77ef0f63;
      this.onlySuffocatingBlocks = arg3_md933ac9f77ef0f63;
      this.resultProvider = arg4_md933ac9f77ef0f63;
      int local6_1_md933ac9f77ef0f63 = Mth.floor(arg2_md933ac9f77ef0f63.minX - 1.0E-7) - 1;
      int local7_2_md933ac9f77ef0f63 = Mth.floor(arg2_md933ac9f77ef0f63.maxX + 1.0E-7) + 1;
      int local8_3_md933ac9f77ef0f63 = Mth.floor(arg2_md933ac9f77ef0f63.minY - 1.0E-7) - 1;
      int local9_4_md933ac9f77ef0f63 = Mth.floor(arg2_md933ac9f77ef0f63.maxY + 1.0E-7) + 1;
      int local10_5_md933ac9f77ef0f63 = Mth.floor(arg2_md933ac9f77ef0f63.minZ - 1.0E-7) - 1;
      int local11_6_md933ac9f77ef0f63 = Mth.floor(arg2_md933ac9f77ef0f63.maxZ + 1.0E-7) + 1;
      this.cursor = new Cursor3D(
         local6_1_md933ac9f77ef0f63,
         local8_3_md933ac9f77ef0f63,
         local10_5_md933ac9f77ef0f63,
         local7_2_md933ac9f77ef0f63,
         local9_4_md933ac9f77ef0f63,
         local11_6_md933ac9f77ef0f63
      );
   }
}
