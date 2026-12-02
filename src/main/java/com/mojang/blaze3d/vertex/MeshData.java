package com.mojang.blaze3d.vertex;

import it.unimi.dsi.fastutil.ints.IntConsumer;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import javax.annotation.Nullable;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.apache.commons.lang3.mutable.MutableLong;
import org.joml.Vector3f;
import org.lwjgl.system.MemoryUtil;

@OnlyIn(Dist.CLIENT)
public class MeshData implements AutoCloseable {
   private final ByteBufferBuilder.Result vertexBuffer;
   @Nullable
   private ByteBufferBuilder.Result indexBuffer;
   private final MeshData.DrawState drawState;

   public ByteBuffer vertexBuffer() {
      return this.vertexBuffer.byteBuffer();
   }

   private static Vector3f[] unpackQuadCentroids(ByteBuffer arg0_mcb198f5dcce80a38, int arg1_mcb198f5dcce80a38, VertexFormat arg2_mcb198f5dcce80a38) {
      int local3_1_mcb198f5dcce80a38 = arg2_mcb198f5dcce80a38.getOffset(VertexFormatElement.POSITION);
      if (local3_1_mcb198f5dcce80a38 == -1) {
         throw new IllegalArgumentException("Cannot identify quad centers with no position element");
      }

      FloatBuffer local4_3_mcb198f5dcce80a38 = arg0_mcb198f5dcce80a38.asFloatBuffer();
      int local5_4_mcb198f5dcce80a38 = arg2_mcb198f5dcce80a38.getVertexSize() / 4;
      int local6_5_mcb198f5dcce80a38 = local5_4_mcb198f5dcce80a38 * 4;
      int local7_6_mcb198f5dcce80a38 = arg1_mcb198f5dcce80a38 / 4;
      Vector3f[] local8_7_mcb198f5dcce80a38 = new Vector3f[local7_6_mcb198f5dcce80a38];

      for (int local9_8_mcb198f5dcce80a38 = 0; local9_8_mcb198f5dcce80a38 < local7_6_mcb198f5dcce80a38; local9_8_mcb198f5dcce80a38++) {
         int local10_9_mcb198f5dcce80a38 = local9_8_mcb198f5dcce80a38 * local6_5_mcb198f5dcce80a38 + local3_1_mcb198f5dcce80a38;
         int local11_10_mcb198f5dcce80a38 = local10_9_mcb198f5dcce80a38 + local5_4_mcb198f5dcce80a38 * 2;
         float local12_11_mcb198f5dcce80a38 = local4_3_mcb198f5dcce80a38.get(local10_9_mcb198f5dcce80a38 + 0);
         float local13_12_mcb198f5dcce80a38 = local4_3_mcb198f5dcce80a38.get(local10_9_mcb198f5dcce80a38 + 1);
         float local14_13_mcb198f5dcce80a38 = local4_3_mcb198f5dcce80a38.get(local10_9_mcb198f5dcce80a38 + 2);
         float local15_14_mcb198f5dcce80a38 = local4_3_mcb198f5dcce80a38.get(local11_10_mcb198f5dcce80a38 + 0);
         float local16_15_mcb198f5dcce80a38 = local4_3_mcb198f5dcce80a38.get(local11_10_mcb198f5dcce80a38 + 1);
         float local17_16_mcb198f5dcce80a38 = local4_3_mcb198f5dcce80a38.get(local11_10_mcb198f5dcce80a38 + 2);
         local8_7_mcb198f5dcce80a38[local9_8_mcb198f5dcce80a38] = new Vector3f(
            (local12_11_mcb198f5dcce80a38 + local15_14_mcb198f5dcce80a38) / 2.0F,
            (local13_12_mcb198f5dcce80a38 + local16_15_mcb198f5dcce80a38) / 2.0F,
            (local14_13_mcb198f5dcce80a38 + local17_16_mcb198f5dcce80a38) / 2.0F
         );
      }

      return local8_7_mcb198f5dcce80a38;
   }

   @Nullable
   public MeshData.SortState sortQuads(ByteBufferBuilder arg0_md14bba4a168851e2, VertexSorting arg1_md14bba4a168851e2) {
      if (this.drawState.mode() != VertexFormat.Mode.QUADS) {
         return null;
      }

      Vector3f[] local3_2_md14bba4a168851e2 = unpackQuadCentroids(this.vertexBuffer.byteBuffer(), this.drawState.vertexCount(), this.drawState.format());
      MeshData.SortState local4_3_md14bba4a168851e2 = new MeshData.SortState(local3_2_md14bba4a168851e2, this.drawState.indexType());
      this.indexBuffer = local4_3_md14bba4a168851e2.buildSortedIndexBuffer(arg0_md14bba4a168851e2, arg1_md14bba4a168851e2);
      return local4_3_md14bba4a168851e2;
   }

   @Override
   public void close() {
      this.vertexBuffer.close();
      if (this.indexBuffer != null) {
         this.indexBuffer.close();
      }
   }

   public MeshData.DrawState drawState() {
      return this.drawState;
   }

   @Nullable
   public ByteBuffer indexBuffer() {
      return this.indexBuffer != null ? this.indexBuffer.byteBuffer() : null;
   }

   public MeshData(ByteBufferBuilder.Result arg0_m565e308bd8fa1d6b, MeshData.DrawState arg1_m565e308bd8fa1d6b) {
      this.vertexBuffer = arg0_m565e308bd8fa1d6b;
      this.drawState = arg1_m565e308bd8fa1d6b;
   }

   @OnlyIn(Dist.CLIENT)
   public record DrawState(VertexFormat format, int vertexCount, int indexCount, VertexFormat.Mode mode, VertexFormat.IndexType indexType) {
   }

   @OnlyIn(Dist.CLIENT)
   public record SortState(Vector3f[] centroids, VertexFormat.IndexType indexType) {
      @Nullable
      public ByteBufferBuilder.Result buildSortedIndexBuffer(ByteBufferBuilder arg0_m9755b1fa052c55b4, VertexSorting arg1_m9755b1fa052c55b4) {
         int[] local3_1_m9755b1fa052c55b4 = arg1_m9755b1fa052c55b4.sort(this.centroids);
         long local4_2_m9755b1fa052c55b4 = arg0_m9755b1fa052c55b4.reserve(local3_1_m9755b1fa052c55b4.length * 6 * this.indexType.bytes);
         IntConsumer local6_3_m9755b1fa052c55b4 = this.indexWriter(local4_2_m9755b1fa052c55b4, this.indexType);

         for (int local10_5_m9755b1fa052c55b4 : local3_1_m9755b1fa052c55b4) {
            local6_3_m9755b1fa052c55b4.accept(local10_5_m9755b1fa052c55b4 * 4 + 0);
            local6_3_m9755b1fa052c55b4.accept(local10_5_m9755b1fa052c55b4 * 4 + 1);
            local6_3_m9755b1fa052c55b4.accept(local10_5_m9755b1fa052c55b4 * 4 + 2);
            local6_3_m9755b1fa052c55b4.accept(local10_5_m9755b1fa052c55b4 * 4 + 2);
            local6_3_m9755b1fa052c55b4.accept(local10_5_m9755b1fa052c55b4 * 4 + 3);
            local6_3_m9755b1fa052c55b4.accept(local10_5_m9755b1fa052c55b4 * 4 + 0);
         }

         return arg0_m9755b1fa052c55b4.build();
      }

      private IntConsumer indexWriter(long arg0_m8ec2bb314d779158, VertexFormat.IndexType arg1_m8ec2bb314d779158) {
         MutableLong local4_1_m8ec2bb314d779158 = new MutableLong(arg0_m8ec2bb314d779158);

         return switch (arg1_m8ec2bb314d779158) {
            case SHORT -> arg1_mc5ee495c138949cc -> MemoryUtil.memPutShort(local4_1_m8ec2bb314d779158.getAndAdd(2L), (short)arg1_mc5ee495c138949cc);
            case INT -> arg1_m4dcdde853ce4e063 -> MemoryUtil.memPutInt(local4_1_m8ec2bb314d779158.getAndAdd(4L), arg1_m4dcdde853ce4e063);
         };
      }
   }
}
