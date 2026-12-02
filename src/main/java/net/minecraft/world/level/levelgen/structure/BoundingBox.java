package net.minecraft.world.level.levelgen.structure;

import com.google.common.base.MoreObjects;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import java.util.Iterator;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.ChunkPos;
import org.slf4j.Logger;

public class BoundingBox {
   private static final Logger LOGGER = LogUtils.getLogger();
   public static final Codec<BoundingBox> CODEC = Codec.INT_STREAM
      .<BoundingBox>comapFlatMap(
         arg0_m8ce9141f8a7bf5ea -> Util.fixedSize(arg0_m8ce9141f8a7bf5ea, 6)
            .map(
               arg0_mcd947798dcdb1326 -> new BoundingBox(
                  arg0_mcd947798dcdb1326[0],
                  arg0_mcd947798dcdb1326[1],
                  arg0_mcd947798dcdb1326[2],
                  arg0_mcd947798dcdb1326[3],
                  arg0_mcd947798dcdb1326[4],
                  arg0_mcd947798dcdb1326[5]
               )
            ),
         arg0_m02c86e286dd8507f -> IntStream.of(
            arg0_m02c86e286dd8507f.minX,
            arg0_m02c86e286dd8507f.minY,
            arg0_m02c86e286dd8507f.minZ,
            arg0_m02c86e286dd8507f.maxX,
            arg0_m02c86e286dd8507f.maxY,
            arg0_m02c86e286dd8507f.maxZ
         )
      )
      .stable();
   private int minX;
   private int minY;
   private int minZ;
   private int maxX;
   private int maxY;
   private int maxZ;

   @Deprecated
   public BoundingBox encapsulate(BlockPos arg0_m325bcc68b1ce3724) {
      this.minX = Math.min(this.minX, arg0_m325bcc68b1ce3724.getX());
      this.minY = Math.min(this.minY, arg0_m325bcc68b1ce3724.getY());
      this.minZ = Math.min(this.minZ, arg0_m325bcc68b1ce3724.getZ());
      this.maxX = Math.max(this.maxX, arg0_m325bcc68b1ce3724.getX());
      this.maxY = Math.max(this.maxY, arg0_m325bcc68b1ce3724.getY());
      this.maxZ = Math.max(this.maxZ, arg0_m325bcc68b1ce3724.getZ());
      return this;
   }

   public static BoundingBox orientBox(
      int arg0_m5f5de14db362f47b,
      int arg1_m5f5de14db362f47b,
      int arg2_m5f5de14db362f47b,
      int arg3_m5f5de14db362f47b,
      int arg4_m5f5de14db362f47b,
      int arg5_m5f5de14db362f47b,
      int arg6_m5f5de14db362f47b,
      int arg7_m5f5de14db362f47b,
      int arg8_m5f5de14db362f47b,
      Direction arg9_m5f5de14db362f47b
   ) {
      switch (arg9_m5f5de14db362f47b) {
         case SOUTH:
         default:
            return new BoundingBox(
               arg0_m5f5de14db362f47b + arg3_m5f5de14db362f47b,
               arg1_m5f5de14db362f47b + arg4_m5f5de14db362f47b,
               arg2_m5f5de14db362f47b + arg5_m5f5de14db362f47b,
               arg0_m5f5de14db362f47b + arg6_m5f5de14db362f47b - 1 + arg3_m5f5de14db362f47b,
               arg1_m5f5de14db362f47b + arg7_m5f5de14db362f47b - 1 + arg4_m5f5de14db362f47b,
               arg2_m5f5de14db362f47b + arg8_m5f5de14db362f47b - 1 + arg5_m5f5de14db362f47b
            );
         case NORTH:
            return new BoundingBox(
               arg0_m5f5de14db362f47b + arg3_m5f5de14db362f47b,
               arg1_m5f5de14db362f47b + arg4_m5f5de14db362f47b,
               arg2_m5f5de14db362f47b - arg8_m5f5de14db362f47b + 1 + arg5_m5f5de14db362f47b,
               arg0_m5f5de14db362f47b + arg6_m5f5de14db362f47b - 1 + arg3_m5f5de14db362f47b,
               arg1_m5f5de14db362f47b + arg7_m5f5de14db362f47b - 1 + arg4_m5f5de14db362f47b,
               arg2_m5f5de14db362f47b + arg5_m5f5de14db362f47b
            );
         case WEST:
            return new BoundingBox(
               arg0_m5f5de14db362f47b - arg8_m5f5de14db362f47b + 1 + arg5_m5f5de14db362f47b,
               arg1_m5f5de14db362f47b + arg4_m5f5de14db362f47b,
               arg2_m5f5de14db362f47b + arg3_m5f5de14db362f47b,
               arg0_m5f5de14db362f47b + arg5_m5f5de14db362f47b,
               arg1_m5f5de14db362f47b + arg7_m5f5de14db362f47b - 1 + arg4_m5f5de14db362f47b,
               arg2_m5f5de14db362f47b + arg6_m5f5de14db362f47b - 1 + arg3_m5f5de14db362f47b
            );
         case EAST:
            return new BoundingBox(
               arg0_m5f5de14db362f47b + arg5_m5f5de14db362f47b,
               arg1_m5f5de14db362f47b + arg4_m5f5de14db362f47b,
               arg2_m5f5de14db362f47b + arg3_m5f5de14db362f47b,
               arg0_m5f5de14db362f47b + arg8_m5f5de14db362f47b - 1 + arg5_m5f5de14db362f47b,
               arg1_m5f5de14db362f47b + arg7_m5f5de14db362f47b - 1 + arg4_m5f5de14db362f47b,
               arg2_m5f5de14db362f47b + arg6_m5f5de14db362f47b - 1 + arg3_m5f5de14db362f47b
            );
      }
   }

   public int getXSpan() {
      return this.maxX - this.minX + 1;
   }

   public boolean isInside(int arg0_mc602671b336af299, int arg1_mc602671b336af299, int arg2_mc602671b336af299) {
      return arg0_mc602671b336af299 >= this.minX
         && arg0_mc602671b336af299 <= this.maxX
         && arg2_mc602671b336af299 >= this.minZ
         && arg2_mc602671b336af299 <= this.maxZ
         && arg1_mc602671b336af299 >= this.minY
         && arg1_mc602671b336af299 <= this.maxY;
   }

   public static Optional<BoundingBox> encapsulatingPositions(Iterable<BlockPos> arg0_mc3d630c732cf7000) {
      Iterator<BlockPos> local1_1_mc3d630c732cf7000 = arg0_mc3d630c732cf7000.iterator();
      if (!local1_1_mc3d630c732cf7000.hasNext()) {
         return Optional.empty();
      }

      BoundingBox local2_3_mc3d630c732cf7000 = new BoundingBox(local1_1_mc3d630c732cf7000.next());
      local1_1_mc3d630c732cf7000.forEachRemaining(local2_3_mc3d630c732cf7000::encapsulate);
      return Optional.of(local2_3_mc3d630c732cf7000);
   }

   public Stream<ChunkPos> intersectingChunks() {
      int local1_1_me338b6e539d3c8ca = SectionPos.blockToSectionCoord(this.minX());
      int local2_2_me338b6e539d3c8ca = SectionPos.blockToSectionCoord(this.minZ());
      int local3_3_me338b6e539d3c8ca = SectionPos.blockToSectionCoord(this.maxX());
      int local4_4_me338b6e539d3c8ca = SectionPos.blockToSectionCoord(this.maxZ());
      return ChunkPos.rangeClosed(
         new ChunkPos(local1_1_me338b6e539d3c8ca, local2_2_me338b6e539d3c8ca), new ChunkPos(local3_3_me338b6e539d3c8ca, local4_4_me338b6e539d3c8ca)
      );
   }

   @Deprecated
   public BoundingBox move(Vec3i arg0_maac4cb0a37b51d90) {
      return this.move(arg0_maac4cb0a37b51d90.getX(), arg0_maac4cb0a37b51d90.getY(), arg0_maac4cb0a37b51d90.getZ());
   }

   public void forAllCorners(Consumer<BlockPos> arg0_m42bf6fe647a95ec6) {
      BlockPos.MutableBlockPos local2_1_m42bf6fe647a95ec6 = new BlockPos.MutableBlockPos();
      arg0_m42bf6fe647a95ec6.accept(local2_1_m42bf6fe647a95ec6.set(this.maxX, this.maxY, this.maxZ));
      arg0_m42bf6fe647a95ec6.accept(local2_1_m42bf6fe647a95ec6.set(this.minX, this.maxY, this.maxZ));
      arg0_m42bf6fe647a95ec6.accept(local2_1_m42bf6fe647a95ec6.set(this.maxX, this.minY, this.maxZ));
      arg0_m42bf6fe647a95ec6.accept(local2_1_m42bf6fe647a95ec6.set(this.minX, this.minY, this.maxZ));
      arg0_m42bf6fe647a95ec6.accept(local2_1_m42bf6fe647a95ec6.set(this.maxX, this.maxY, this.minZ));
      arg0_m42bf6fe647a95ec6.accept(local2_1_m42bf6fe647a95ec6.set(this.minX, this.maxY, this.minZ));
      arg0_m42bf6fe647a95ec6.accept(local2_1_m42bf6fe647a95ec6.set(this.maxX, this.minY, this.minZ));
      arg0_m42bf6fe647a95ec6.accept(local2_1_m42bf6fe647a95ec6.set(this.minX, this.minY, this.minZ));
   }

   public static BoundingBox fromCorners(Vec3i arg0_m6e862b5661af395f, Vec3i arg1_m6e862b5661af395f) {
      return new BoundingBox(
         Math.min(arg0_m6e862b5661af395f.getX(), arg1_m6e862b5661af395f.getX()),
         Math.min(arg0_m6e862b5661af395f.getY(), arg1_m6e862b5661af395f.getY()),
         Math.min(arg0_m6e862b5661af395f.getZ(), arg1_m6e862b5661af395f.getZ()),
         Math.max(arg0_m6e862b5661af395f.getX(), arg1_m6e862b5661af395f.getX()),
         Math.max(arg0_m6e862b5661af395f.getY(), arg1_m6e862b5661af395f.getY()),
         Math.max(arg0_m6e862b5661af395f.getZ(), arg1_m6e862b5661af395f.getZ())
      );
   }

   public BoundingBox inflatedBy(int arg0_m98c57bfd6f287184, int arg1_m98c57bfd6f287184, int arg2_m98c57bfd6f287184) {
      return new BoundingBox(
         this.minX() - arg0_m98c57bfd6f287184,
         this.minY() - arg1_m98c57bfd6f287184,
         this.minZ() - arg2_m98c57bfd6f287184,
         this.maxX() + arg0_m98c57bfd6f287184,
         this.maxY() + arg1_m98c57bfd6f287184,
         this.maxZ() + arg2_m98c57bfd6f287184
      );
   }

   @Deprecated
   public BoundingBox encapsulate(BoundingBox arg0_m1f8ae61a4921a2df) {
      this.minX = Math.min(this.minX, arg0_m1f8ae61a4921a2df.minX);
      this.minY = Math.min(this.minY, arg0_m1f8ae61a4921a2df.minY);
      this.minZ = Math.min(this.minZ, arg0_m1f8ae61a4921a2df.minZ);
      this.maxX = Math.max(this.maxX, arg0_m1f8ae61a4921a2df.maxX);
      this.maxY = Math.max(this.maxY, arg0_m1f8ae61a4921a2df.maxY);
      this.maxZ = Math.max(this.maxZ, arg0_m1f8ae61a4921a2df.maxZ);
      return this;
   }

   public boolean intersects(BoundingBox arg0_mbf1154573cdb699e) {
      return this.maxX >= arg0_mbf1154573cdb699e.minX
         && this.minX <= arg0_mbf1154573cdb699e.maxX
         && this.maxZ >= arg0_mbf1154573cdb699e.minZ
         && this.minZ <= arg0_mbf1154573cdb699e.maxZ
         && this.maxY >= arg0_mbf1154573cdb699e.minY
         && this.minY <= arg0_mbf1154573cdb699e.maxY;
   }

   @Deprecated
   public BoundingBox move(int arg0_mb7b02ce9afa44c5d, int arg1_mb7b02ce9afa44c5d, int arg2_mb7b02ce9afa44c5d) {
      this.minX += arg0_mb7b02ce9afa44c5d;
      this.minY += arg1_mb7b02ce9afa44c5d;
      this.minZ += arg2_mb7b02ce9afa44c5d;
      this.maxX += arg0_mb7b02ce9afa44c5d;
      this.maxY += arg1_mb7b02ce9afa44c5d;
      this.maxZ += arg2_mb7b02ce9afa44c5d;
      return this;
   }

   public boolean isInside(Vec3i arg0_m508264efea3482cf) {
      return this.isInside(arg0_m508264efea3482cf.getX(), arg0_m508264efea3482cf.getY(), arg0_m508264efea3482cf.getZ());
   }

   public static BoundingBox infinite() {
      return new BoundingBox(Integer.MIN_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE, Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MAX_VALUE);
   }

   public boolean intersects(int arg0_me35033d16603e602, int arg1_me35033d16603e602, int arg2_me35033d16603e602, int arg3_me35033d16603e602) {
      return this.maxX >= arg0_me35033d16603e602
         && this.minX <= arg2_me35033d16603e602
         && this.maxZ >= arg1_me35033d16603e602
         && this.minZ <= arg3_me35033d16603e602;
   }

   public int getYSpan() {
      return this.maxY - this.minY + 1;
   }

   @Override
   public int hashCode() {
      return Objects.hash(this.minX, this.minY, this.minZ, this.maxX, this.maxY, this.maxZ);
   }

   public static Optional<BoundingBox> encapsulatingBoxes(Iterable<BoundingBox> arg0_m78eade4ac565219d) {
      Iterator<BoundingBox> local1_1_m78eade4ac565219d = arg0_m78eade4ac565219d.iterator();
      if (!local1_1_m78eade4ac565219d.hasNext()) {
         return Optional.empty();
      }

      BoundingBox local2_3_m78eade4ac565219d = local1_1_m78eade4ac565219d.next();
      BoundingBox local3_4_m78eade4ac565219d = new BoundingBox(
         local2_3_m78eade4ac565219d.minX,
         local2_3_m78eade4ac565219d.minY,
         local2_3_m78eade4ac565219d.minZ,
         local2_3_m78eade4ac565219d.maxX,
         local2_3_m78eade4ac565219d.maxY,
         local2_3_m78eade4ac565219d.maxZ
      );
      local1_1_m78eade4ac565219d.forEachRemaining(local3_4_m78eade4ac565219d::encapsulate);
      return Optional.of(local3_4_m78eade4ac565219d);
   }

   public BlockPos getCenter() {
      return new BlockPos(this.minX + (this.maxX - this.minX + 1) / 2, this.minY + (this.maxY - this.minY + 1) / 2, this.minZ + (this.maxZ - this.minZ + 1) / 2);
   }

   @Override
   public String toString() {
      return MoreObjects.toStringHelper(this)
         .add("minX", this.minX)
         .add("minY", this.minY)
         .add("minZ", this.minZ)
         .add("maxX", this.maxX)
         .add("maxY", this.maxY)
         .add("maxZ", this.maxZ)
         .toString();
   }

   @Override
   public boolean equals(Object arg0_m35aa67bdd430c759) {
      if (this == arg0_m35aa67bdd430c759) {
         return true;
      } else {
         return arg0_m35aa67bdd430c759 instanceof BoundingBox local2_2_m35aa67bdd430c759
            ? this.minX == local2_2_m35aa67bdd430c759.minX
               && this.minY == local2_2_m35aa67bdd430c759.minY
               && this.minZ == local2_2_m35aa67bdd430c759.minZ
               && this.maxX == local2_2_m35aa67bdd430c759.maxX
               && this.maxY == local2_2_m35aa67bdd430c759.maxY
               && this.maxZ == local2_2_m35aa67bdd430c759.maxZ
            : false;
      }
   }

   public BoundingBox(BlockPos arg0_m6c903d62dd9828fe) {
      this(
         arg0_m6c903d62dd9828fe.getX(),
         arg0_m6c903d62dd9828fe.getY(),
         arg0_m6c903d62dd9828fe.getZ(),
         arg0_m6c903d62dd9828fe.getX(),
         arg0_m6c903d62dd9828fe.getY(),
         arg0_m6c903d62dd9828fe.getZ()
      );
   }

   public int maxZ() {
      return this.maxZ;
   }

   public int minZ() {
      return this.minZ;
   }

   public int maxY() {
      return this.maxY;
   }

   public Vec3i getLength() {
      return new Vec3i(this.maxX - this.minX, this.maxY - this.minY, this.maxZ - this.minZ);
   }

   public BoundingBox inflatedBy(int arg0_ma7c148f7809f8170) {
      return this.inflatedBy(arg0_ma7c148f7809f8170, arg0_ma7c148f7809f8170, arg0_ma7c148f7809f8170);
   }

   public BoundingBox(
      int arg0_m86e148c6520082fd,
      int arg1_m86e148c6520082fd,
      int arg2_m86e148c6520082fd,
      int arg3_m86e148c6520082fd,
      int arg4_m86e148c6520082fd,
      int arg5_m86e148c6520082fd
   ) {
      this.minX = arg0_m86e148c6520082fd;
      this.minY = arg1_m86e148c6520082fd;
      this.minZ = arg2_m86e148c6520082fd;
      this.maxX = arg3_m86e148c6520082fd;
      this.maxY = arg4_m86e148c6520082fd;
      this.maxZ = arg5_m86e148c6520082fd;
      if (arg3_m86e148c6520082fd < arg0_m86e148c6520082fd || arg4_m86e148c6520082fd < arg1_m86e148c6520082fd || arg5_m86e148c6520082fd < arg2_m86e148c6520082fd
         )
       {
         Util.logAndPauseIfInIde("Invalid bounding box data, inverted bounds for: " + this);
         this.minX = Math.min(arg0_m86e148c6520082fd, arg3_m86e148c6520082fd);
         this.minY = Math.min(arg1_m86e148c6520082fd, arg4_m86e148c6520082fd);
         this.minZ = Math.min(arg2_m86e148c6520082fd, arg5_m86e148c6520082fd);
         this.maxX = Math.max(arg0_m86e148c6520082fd, arg3_m86e148c6520082fd);
         this.maxY = Math.max(arg1_m86e148c6520082fd, arg4_m86e148c6520082fd);
         this.maxZ = Math.max(arg2_m86e148c6520082fd, arg5_m86e148c6520082fd);
      }
   }

   public int maxX() {
      return this.maxX;
   }

   public int minX() {
      return this.minX;
   }

   public int getZSpan() {
      return this.maxZ - this.minZ + 1;
   }

   public int minY() {
      return this.minY;
   }

   public BoundingBox moved(int arg0_m6835f28b60b8a5f1, int arg1_m6835f28b60b8a5f1, int arg2_m6835f28b60b8a5f1) {
      return new BoundingBox(
         this.minX + arg0_m6835f28b60b8a5f1,
         this.minY + arg1_m6835f28b60b8a5f1,
         this.minZ + arg2_m6835f28b60b8a5f1,
         this.maxX + arg0_m6835f28b60b8a5f1,
         this.maxY + arg1_m6835f28b60b8a5f1,
         this.maxZ + arg2_m6835f28b60b8a5f1
      );
   }
}
