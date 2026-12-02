package ru.dreamix.protection;

import dvm.internal.misc.VM;
import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.InputStream;

public class Bootstrapper {
   private static boolean initializeClientData() {
      try (InputStream clientDataResource = Bootstrapper.class.getResourceAsStream("/ru/dreamix/protection/Ч.dbd")) {
         DataInputStream clientDataInput = new DataInputStream(new ByteArrayInputStream(clientDataResource.readAllBytes()));
         int clientDataLength = clientDataInput.readInt();
         byte[] clientDataBytes = new byte[clientDataLength];
         clientDataInput.readFully(clientDataBytes);
         return VM.initialize(clientDataBytes);
      } catch (Exception initializationFailure) {
         initializationFailure.printStackTrace();
         return false;
      }
   }

   static {
      if (!initializeClientData()) {
         throw new RuntimeException("Error while initializing client data.");
      }
   }

   public static void startMCP(
      String version, String assetsDirectory, String gameDirectory, String assetIndex, String username
   ) throws Exception {
      try {
         ru.dreamix.protection.EncryptedResourceClassLoader.launchMinecraft(version, assetsDirectory, gameDirectory, assetIndex, username);
      } catch (Exception launchFailure) {
         launchFailure.printStackTrace(System.out);
         throw launchFailure;
      }
   }
}
