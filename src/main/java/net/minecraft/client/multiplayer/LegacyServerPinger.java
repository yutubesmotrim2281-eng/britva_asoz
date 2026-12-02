package net.minecraft.client.multiplayer;

import com.google.common.base.Splitter;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import java.util.List;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.server.network.LegacyProtocolUtils;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class LegacyServerPinger extends SimpleChannelInboundHandler<ByteBuf> {
   private static final Splitter SPLITTER = Splitter.on('\u0000').limit(6);
   private final ServerAddress address;
   private final LegacyServerPinger.Output output;

   public LegacyServerPinger(ServerAddress arg0_m957b8071aa9871f4, LegacyServerPinger.Output arg1_m957b8071aa9871f4) {
      this.address = arg0_m957b8071aa9871f4;
      this.output = arg1_m957b8071aa9871f4;
   }

   protected void channelRead0(ChannelHandlerContext arg0_m3b9d29e2d5b543ef, ByteBuf arg1_m3b9d29e2d5b543ef) {
      short local3_1_m3b9d29e2d5b543ef = arg1_m3b9d29e2d5b543ef.readUnsignedByte();
      if (local3_1_m3b9d29e2d5b543ef == 255) {
         String local4_2_m3b9d29e2d5b543ef = LegacyProtocolUtils.readLegacyString(arg1_m3b9d29e2d5b543ef);
         List<String> local5_3_m3b9d29e2d5b543ef = SPLITTER.splitToList(local4_2_m3b9d29e2d5b543ef);
         if ("§1".equals(local5_3_m3b9d29e2d5b543ef.get(0))) {
            int local6_4_m3b9d29e2d5b543ef = Mth.getInt(local5_3_m3b9d29e2d5b543ef.get(1), 0);
            String local7_5_m3b9d29e2d5b543ef = local5_3_m3b9d29e2d5b543ef.get(2);
            String local8_6_m3b9d29e2d5b543ef = local5_3_m3b9d29e2d5b543ef.get(3);
            int local9_7_m3b9d29e2d5b543ef = Mth.getInt(local5_3_m3b9d29e2d5b543ef.get(4), -1);
            int local10_8_m3b9d29e2d5b543ef = Mth.getInt(local5_3_m3b9d29e2d5b543ef.get(5), -1);
            this.output
               .handleResponse(
                  local6_4_m3b9d29e2d5b543ef, local7_5_m3b9d29e2d5b543ef, local8_6_m3b9d29e2d5b543ef, local9_7_m3b9d29e2d5b543ef, local10_8_m3b9d29e2d5b543ef
               );
         }
      }

      arg0_m3b9d29e2d5b543ef.close();
   }

   @Override
   public void channelActive(ChannelHandlerContext arg0_m1a448dd01d3edfe9) throws Exception {
      super.channelActive(arg0_m1a448dd01d3edfe9);
      ByteBuf local2_1_m1a448dd01d3edfe9 = arg0_m1a448dd01d3edfe9.alloc().buffer();

      try {
         local2_1_m1a448dd01d3edfe9.writeByte(254);
         local2_1_m1a448dd01d3edfe9.writeByte(1);
         local2_1_m1a448dd01d3edfe9.writeByte(250);
         LegacyProtocolUtils.writeLegacyString(local2_1_m1a448dd01d3edfe9, "MC|PingHost");
         int local3_2_m1a448dd01d3edfe9 = local2_1_m1a448dd01d3edfe9.writerIndex();
         local2_1_m1a448dd01d3edfe9.writeShort(0);
         int local4_3_m1a448dd01d3edfe9 = local2_1_m1a448dd01d3edfe9.writerIndex();
         local2_1_m1a448dd01d3edfe9.writeByte(127);
         LegacyProtocolUtils.writeLegacyString(local2_1_m1a448dd01d3edfe9, this.address.getHost());
         local2_1_m1a448dd01d3edfe9.writeInt(this.address.getPort());
         int local5_4_m1a448dd01d3edfe9 = local2_1_m1a448dd01d3edfe9.writerIndex() - local4_3_m1a448dd01d3edfe9;
         local2_1_m1a448dd01d3edfe9.setShort(local3_2_m1a448dd01d3edfe9, local5_4_m1a448dd01d3edfe9);
         arg0_m1a448dd01d3edfe9.channel().writeAndFlush(local2_1_m1a448dd01d3edfe9).addListener(ChannelFutureListener.CLOSE_ON_FAILURE);
      } catch (Exception local3_7_m1a448dd01d3edfe9) {
         local2_1_m1a448dd01d3edfe9.release();
         throw local3_7_m1a448dd01d3edfe9;
      }
   }

   @Override
   public void exceptionCaught(ChannelHandlerContext arg0_m23513bd26baec1d8, Throwable arg1_m23513bd26baec1d8) {
      arg0_m23513bd26baec1d8.close();
   }

   @OnlyIn(Dist.CLIENT)
   @FunctionalInterface
   public interface Output {
      void handleResponse(int var1, String var2, String var3, int var4, int var5);
   }
}
