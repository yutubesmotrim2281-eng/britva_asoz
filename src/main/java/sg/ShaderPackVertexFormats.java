package sg;

import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormatElement;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public final class ShaderPackVertexFormats {
   public static final VertexFormatElement ENTITY_ID = VertexFormatElement.register(
      6, 0, VertexFormatElement.Type.SHORT, VertexFormatElement.Usage.GENERIC, 2
   );
   public static final VertexFormatElement MID_TEX_COORD = VertexFormatElement.register(7, 0, VertexFormatElement.Type.FLOAT, VertexFormatElement.Usage.GENERIC, 2);
   public static final VertexFormatElement TANGENT = VertexFormatElement.register(8, 0, VertexFormatElement.Type.FLOAT, VertexFormatElement.Usage.GENERIC, 4);
   public static final VertexFormatElement MID_BLOCK = VertexFormatElement.register(9, 0, VertexFormatElement.Type.BYTE, VertexFormatElement.Usage.GENERIC, 3);
   public static final VertexFormat TERRAIN = VertexFormat.builder()
      .add(sg.ShaderPackVertexFormats.TERRAIN_POSITION_ATTRIBUTE, VertexFormatElement.POSITION)
      .add(sg.ShaderPackVertexFormats.TERRAIN_COLOR_ATTRIBUTE, VertexFormatElement.COLOR)
      .add(sg.ShaderPackVertexFormats.TERRAIN_UV_ATTRIBUTE, VertexFormatElement.UV0)
      .add(sg.ShaderPackVertexFormats.TERRAIN_LIGHT_ATTRIBUTE, VertexFormatElement.UV2)
      .add(sg.ShaderPackVertexFormats.TERRAIN_NORMAL_ATTRIBUTE, VertexFormatElement.NORMAL)
      .padding(1)
      .add(sg.ShaderPackVertexFormats.TERRAIN_ENTITY_ID_ATTRIBUTE, ENTITY_ID)
      .add(sg.ShaderPackVertexFormats.TERRAIN_MID_UV_ATTRIBUTE, MID_TEX_COORD)
      .add(sg.ShaderPackVertexFormats.TERRAIN_TANGENT_ATTRIBUTE, TANGENT)
      .add(sg.ShaderPackVertexFormats.TERRAIN_MID_BLOCK_ATTRIBUTE, MID_BLOCK)
      .padding(1)
      .build();
   public static final VertexFormat ENTITY = VertexFormat.builder()
      .add(sg.ShaderPackVertexFormats.ENTITY_POSITION_ATTRIBUTE, VertexFormatElement.POSITION)
      .add(sg.ShaderPackVertexFormats.ENTITY_COLOR_ATTRIBUTE, VertexFormatElement.COLOR)
      .add(sg.ShaderPackVertexFormats.ENTITY_UV_ATTRIBUTE, VertexFormatElement.UV0)
      .add(sg.ShaderPackVertexFormats.ENTITY_OVERLAY_ATTRIBUTE, VertexFormatElement.UV1)
      .add(sg.ShaderPackVertexFormats.ENTITY_LIGHT_ATTRIBUTE, VertexFormatElement.UV2)
      .add(sg.ShaderPackVertexFormats.ENTITY_NORMAL_ATTRIBUTE, VertexFormatElement.NORMAL)
      .padding(1)
      .add(sg.ShaderPackVertexFormats.ENTITY_MID_UV_ATTRIBUTE, MID_TEX_COORD)
      .add(sg.ShaderPackVertexFormats.ENTITY_TANGENT_ATTRIBUTE, TANGENT)
      .build();
   private static final ThreadLocal<sg.ShaderPackVertexFormats.BlockContext> blockContext = ThreadLocal.withInitial(sg.ShaderPackVertexFormats.BlockContext::new);
   private static final float BLOCK_CENTER_X = 0.5F;
   private static final float BLOCK_CENTER_Y = 0.5F;
   private static final float BLOCK_CENTER_Z = 0.5F;
   private static final String TERRAIN_POSITION_ATTRIBUTE = "Position";
   private static final String TERRAIN_COLOR_ATTRIBUTE = "Color";
   private static final String TERRAIN_UV_ATTRIBUTE = "UV0";
   private static final String TERRAIN_LIGHT_ATTRIBUTE = "UV2";
   private static final String TERRAIN_NORMAL_ATTRIBUTE = "Normal";
   private static final String TERRAIN_ENTITY_ID_ATTRIBUTE = "mc_Entity";
   private static final String TERRAIN_MID_UV_ATTRIBUTE = "mc_midTexCoord";
   private static final String TERRAIN_TANGENT_ATTRIBUTE = "at_tangent";
   private static final String TERRAIN_MID_BLOCK_ATTRIBUTE = "at_midBlock";
   private static final String ENTITY_POSITION_ATTRIBUTE = "Position";
   private static final String ENTITY_COLOR_ATTRIBUTE = "Color";
   private static final String ENTITY_UV_ATTRIBUTE = "UV0";
   private static final String ENTITY_OVERLAY_ATTRIBUTE = "UV1";
   private static final String ENTITY_LIGHT_ATTRIBUTE = "UV2";
   private static final String ENTITY_NORMAL_ATTRIBUTE = "Normal";
   private static final String ENTITY_MID_UV_ATTRIBUTE = "mc_midTexCoord";
   private static final String ENTITY_TANGENT_ATTRIBUTE = "at_tangent";

   public static sg.ShaderPackVertexFormats.BlockContext getBlockContext() {
      return blockContext.get();
   }

   private ShaderPackVertexFormats() {
   }

   private static short fluidFlag(BlockState state) {
      return (short)(state.getFluidState().isEmpty() ? 0 : 1);
   }

   public static void setBlock(BlockState state, int x, int y, int z) {
      sg.ShaderPackVertexFormats.BlockContext context = blockContext.get();
      if (context.active) {
         context.blockId = sg.ShaderPackManager.blockId(state);
         context.fluidFlag = fluidFlag(state);
         context.centerX = x + BLOCK_CENTER_X;
         context.centerY = y + BLOCK_CENTER_Y;
         context.centerZ = z + BLOCK_CENTER_Z;
      }
   }

   public static void clearBlockContext() {
      sg.ShaderPackVertexFormats.BlockContext context = blockContext.get();
      context.active = false;
      context.blockId = 0;
   }

   public static VertexFormat adaptEntityFormat(VertexFormat format) {
      return format == com.mojang.blaze3d.vertex.DefaultVertexFormat.NEW_ENTITY && sg.ShaderPackManager.usesEntityTangents() ? ENTITY : format;
   }

   public static void beginTerrain(Level level) {
      blockContext.get().active = sg.ShaderPackManager.worldUsesPack(level);
   }

   public static VertexFormat getTerrainFormat() {
      return blockContext.get().active ? TERRAIN : com.mojang.blaze3d.vertex.DefaultVertexFormat.BLOCK;
   }

   public static final class BlockContext {
      boolean active;
      int blockId;
      short fluidFlag;
      float centerX;
      float centerY;
      float centerZ;

      public boolean isActive() {
         return this.active;
      }

      public short getBlockId() {
         return (short)this.blockId;
      }

      public float getCenterY() {
         return this.centerY;
      }

      public float getCenterZ() {
         return this.centerZ;
      }

      public short getFluidFlag() {
         return this.fluidFlag;
      }

      public float getCenterX() {
         return this.centerX;
      }
   }
}
