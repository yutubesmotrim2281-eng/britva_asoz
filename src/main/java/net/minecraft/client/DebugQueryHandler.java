package net.minecraft.client;

import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ServerboundBlockEntityTagQueryPacket;
import net.minecraft.network.protocol.game.ServerboundEntityTagQueryPacket;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class DebugQueryHandler {
   private final ClientPacketListener connection;
   private int transactionId = -1;
   @Nullable
   private Consumer<CompoundTag> callback;

   public void queryEntityTag(int arg0_ma3e68db8be324372, Consumer<CompoundTag> arg1_ma3e68db8be324372) {
      int local3_1_ma3e68db8be324372 = this.startTransaction(arg1_ma3e68db8be324372);
      this.connection.send(new ServerboundEntityTagQueryPacket(local3_1_ma3e68db8be324372, arg0_ma3e68db8be324372));
   }

   public DebugQueryHandler(ClientPacketListener arg0_m31cfea72e60cc990) {
      this.connection = arg0_m31cfea72e60cc990;
   }

   public void queryBlockEntityTag(BlockPos arg0_m05df391788f02f0b, Consumer<CompoundTag> arg1_m05df391788f02f0b) {
      int local3_1_m05df391788f02f0b = this.startTransaction(arg1_m05df391788f02f0b);
      this.connection.send(new ServerboundBlockEntityTagQueryPacket(local3_1_m05df391788f02f0b, arg0_m05df391788f02f0b));
   }

   public boolean handleResponse(int arg0_m3d9de288fd1f726c, @Nullable CompoundTag arg1_m3d9de288fd1f726c) {
      if (this.transactionId == arg0_m3d9de288fd1f726c && this.callback != null) {
         this.callback.accept(arg1_m3d9de288fd1f726c);
         this.callback = null;
         return true;
      } else {
         return false;
      }
   }

   private int startTransaction(Consumer<CompoundTag> arg0_m52655bbed22c2a8c) {
      this.callback = arg0_m52655bbed22c2a8c;
      return ++this.transactionId;
   }
}
