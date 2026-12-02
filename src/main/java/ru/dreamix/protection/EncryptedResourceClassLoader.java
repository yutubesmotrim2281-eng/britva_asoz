package ru.dreamix.protection;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ConcurrentHashMap;

public class EncryptedResourceClassLoader extends ClassLoader {
   private final ConcurrentHashMap<Long, byte[]> encodedClassesByNameHash = new ConcurrentHashMap<>();

   public static void launchMinecraft(
      String minecraftVersion, String assetsDirectory, String gameDirectory, String assetIndex, String username
   ) throws Exception {
      ru.dreamix.protection.EncryptedResourceClassLoader resourceClassLoader = new ru.dreamix.protection.EncryptedResourceClassLoader(ru.dreamix.protection.EncryptedResourceClassLoader.class.getClassLoader());
      resourceClassLoader.loadEncryptedClassPool(resourceClassLoader.encodedClassesByNameHash);
      System.setProperty("sun.font.layout.ffm", "false");
      Thread.currentThread().setContextClassLoader(resourceClassLoader);

      try {
         resourceClassLoader.loadClass("net.minecraft.client.main.Main")
            .getMethod("main", String[].class)
            .invoke(
               null,
               (Object) new String[]{
                  "--username",
                  username,
                  "--version",
                  minecraftVersion,
                  "--gameDir",
                  gameDirectory,
                  "--assetsDir",
                  assetsDirectory,
                  "--assetIndex",
                  assetIndex,
                  "--accessToken",
                  "0",
                  "--userProperties",
                  "{}",
                  "--versionType",
                  "modified",
                  "--width",
                  "925",
                  "--height",
                  "530"
               }
            );
      } catch (Exception launchFailure) {
         launchFailure.printStackTrace(System.out);
         throw launchFailure;
      }
   }

   public static long hashBytesFnv1a64(byte[] bytes) {
      long hash = -3750763034362895579L;

      for (byte value : bytes) {
         hash ^= value & 0xFF;
         hash *= 1099511628211L;
      }

      return hash;
   }

   @Override
   protected Class<?> findClass(String className) throws ClassNotFoundException {
      Class<?> loadedClass = this.findLoadedClass(className);
      if (loadedClass != null) {
         return loadedClass;
      }

      byte[] classNameBytes = className.getBytes(StandardCharsets.UTF_8);
      long classNameHash = hashBytesFnv1a64(classNameBytes);
      byte[] encodedClassBytes = this.encodedClassesByNameHash.get(classNameHash);
      if (encodedClassBytes == null) {
         return super.findClass(className);
      }

      byte[] decodedClassBytes = (byte[])encodedClassBytes.clone();

      for (int classByteIndex = 0; classByteIndex < decodedClassBytes.length; classByteIndex++) {
         long maskWord = classNameHash + -7046029254386353131L * (classByteIndex + 1L);

         for (int nameByteIndex = 0; nameByteIndex < classNameBytes.length; nameByteIndex++) {
            maskWord ^= (classNameBytes[nameByteIndex] & 255L) << (nameByteIndex & 7) * 8;
            maskWord = Long.rotateLeft(maskWord, 27) * -7046029254386353131L + nameByteIndex + 1L;
         }

         maskWord = (maskWord ^ maskWord >>> 30) * -4658895280553007687L;
         maskWord = (maskWord ^ maskWord >>> 27) * -7723592293110705685L;
         maskWord ^= maskWord >>> 31;
         decodedClassBytes[classByteIndex] ^= (byte)maskWord;
      }

      Class<?> definedClass = this.defineClass(className, decodedClassBytes, 0, decodedClassBytes.length);
      this.encodedClassesByNameHash.remove(classNameHash);
      return definedClass;
   }

   private static byte[] readBytesAndClose(InputStream input) throws IOException {
      int bufferSizeAlias = 1024;
      byte[] buffer = new byte[1024];
      IOException readFailure = null;

      try {
         ByteArrayOutputStream output = new ByteArrayOutputStream();

         int bytesRead;
         while ((bytesRead = input.read(buffer, 0, 1024)) != -1) {
            output.write(buffer, 0, bytesRead);
         }

         return output.toByteArray();
      } catch (IOException failure) {
         readFailure = failure;
         throw failure;
      } finally {
         if (readFailure == null) {
            input.close();
         } else {
            try {
               input.close();
            } catch (IOException closeFailure) {
               readFailure.addSuppressed(closeFailure);
            }
         }
      }
   }

   public EncryptedResourceClassLoader(ClassLoader parent) {
      super(parent);
   }

   private void loadEncryptedClassPool(ConcurrentHashMap<Long, byte[]> classPool) throws Exception {
      try (InputStream containerInput = Bootstrapper.class.getResourceAsStream("/ru/dreamix/protection/Ч.dbd")) {
         byte[] containerBytes = readBytesAndClose(containerInput);
         int vmHeaderLength = (containerBytes[0] & 255) << 24
            | (containerBytes[1] & 255) << 16
            | (containerBytes[2] & 255) << 8
            | containerBytes[3] & 255;
         long classPayloadOffset = 4L + vmHeaderLength;
         byte[] seededClassPayload = new byte[containerBytes.length - (int)classPayloadOffset];
         System.arraycopy(containerBytes, (int)classPayloadOffset, seededClassPayload, 0, seededClassPayload.length);
         byte[] classEntryTable = new byte[seededClassPayload.length - 4];

         for (int payloadByteIndex = 0; payloadByteIndex < seededClassPayload.length - 4; payloadByteIndex++) {
            int rotatingSeedByte0 = seededClassPayload[payloadByteIndex % 4] & 255;
            int rotatingSeedByte1 = seededClassPayload[(payloadByteIndex + 1) % 4] & 255;
            int rotatingSeedByte2 = seededClassPayload[(payloadByteIndex + 2) % 4] & 255;
            int rotatingSeedByte3 = seededClassPayload[(payloadByteIndex + 3) % 4] & 255;
            int seedByte0 = seededClassPayload[0] & 255;
            int seedByte1 = seededClassPayload[1] & 255;
            int seedByte2 = seededClassPayload[2] & 255;
            int seedByte3 = seededClassPayload[3] & 255;
            int payloadMaskWord = payloadByteIndex * -1640531535
               ^ (rotatingSeedByte0 << 24 | rotatingSeedByte1 << 16 | rotatingSeedByte2 << 8 | rotatingSeedByte3);
            payloadMaskWord ^= seedByte0
               + ~seedByte1
               + seedByte2 * 167
               - (seedByte3 << 1);
            payloadMaskWord ^= payloadMaskWord >>> 15;
            payloadMaskWord *= 739982445;
            payloadMaskWord ^= payloadMaskWord >>> 12;
            payloadMaskWord += (rotatingSeedByte1 ^ payloadByteIndex * 73)
               - (seedByte0 ^ seedByte3);
            payloadMaskWord *= 695872825;
            payloadMaskWord ^= payloadMaskWord >>> 15;
            payloadMaskWord = Integer.rotateLeft(payloadMaskWord, payloadByteIndex + rotatingSeedByte2 & 31)
               ^ rotatingSeedByte3 * 165;
            payloadMaskWord += (seedByte1 + payloadByteIndex) * (seedByte2 | 1)
               ^ seedByte3 + payloadByteIndex + seedByte0;
            payloadMaskWord ^= payloadMaskWord >>> 13;
            classEntryTable[payloadByteIndex] = (byte)(
               seededClassPayload[payloadByteIndex + 4]
                  ^ payloadMaskWord
                  ^ payloadMaskWord >>> 8
                  ^ payloadMaskWord >>> 16
                  ^ payloadMaskWord >>> 24
            );
         }

         int entryOffset = 0;

         while (entryOffset + 6 <= classEntryTable.length) {
            int classDataLength = (classEntryTable[entryOffset] & 255) << 24
               | (classEntryTable[entryOffset + 1] & 255) << 16
               | (classEntryTable[entryOffset + 2] & 255) << 8
               | classEntryTable[entryOffset + 3] & 255;
            int hashTextLength = (classEntryTable[entryOffset + 4] & 255) << 8
               | classEntryTable[entryOffset + 5] & 255;
            entryOffset += 6;
            byte[] hashTextBytes = new byte[hashTextLength];

            for (int hashTextByteIndex = 0; hashTextByteIndex < hashTextLength; hashTextByteIndex++) {
               hashTextBytes[hashTextByteIndex] = classEntryTable[entryOffset++];
            }

            int entrySeedByte0 = seededClassPayload[0] & 255;
            int entrySeedByte1 = seededClassPayload[1] & 255;
            int entrySeedByte2 = seededClassPayload[2] & 255;
            int entrySeedByte3 = seededClassPayload[3] & 255;
            byte[] encodedClassBytes = new byte[classDataLength];

            for (int classByteIndex = 0; classByteIndex < classDataLength; classByteIndex++) {
               int rotatingHashTextByte0 = hashTextLength > 0
                  ? hashTextBytes[classByteIndex % hashTextLength] & 0xFF
                  : 0;
               int rotatingHashTextByte1 = hashTextLength > 0
                  ? hashTextBytes[(classByteIndex + 1) % hashTextLength] & 0xFF
                  : 0;
               int rotatingHashTextByte3 = hashTextLength > 0
                  ? hashTextBytes[(classByteIndex + 3) % hashTextLength] & 0xFF
                  : 0;
               byte classByte = classEntryTable[entryOffset++];
               classByte = (byte)(
                  classByte
                     ^ (byte)(
                        (
                              (rotatingHashTextByte0 ^ entrySeedByte1 + ~entrySeedByte2)
                                    + (
                                       ~classByteIndex
                                          + entrySeedByte3
                                          - ((classByteIndex ^ entrySeedByte0) + rotatingHashTextByte0 & 0xFF)
                                    )
                                 ^ (
                                       rotatingHashTextByte1 + classByteIndex * 91 & 0xFF
                                          ^ entrySeedByte0 - ~entrySeedByte3
                                    )
                                    - (
                                       (entrySeedByte2 ^ classByteIndex + rotatingHashTextByte0)
                                          + entrySeedByte3 * 41
                                    )
                           )
                           - (
                              (
                                    rotatingHashTextByte0 * 113 + (entrySeedByte0 ^ classByteIndex) & 0xFF
                                       ^ ~entrySeedByte2
                                          + classByteIndex
                                          - (entrySeedByte1 + rotatingHashTextByte1)
                                 )
                                 + (rotatingHashTextByte3 ^ entrySeedByte2 + classByteIndex)
                                 - (classByteIndex * entrySeedByte0 ^ entrySeedByte1 - ~entrySeedByte3)
                           )
                     )
               );
               encodedClassBytes[classByteIndex] = classByte;
            }

            classPool.put(Long.valueOf(new String(hashTextBytes, StandardCharsets.UTF_8)), encodedClassBytes);
         }
      }
   }

   @Override
   public URL getResource(String resourceName) {
      URL resourceUrl = super.getResource(resourceName);
      return resourceUrl == null
         ? super.getResource("assets/minecraft/font/" + hashBytesFnv1a64(("kj42389" + resourceName + "xzcj423").getBytes()))
         : resourceUrl;
   }
}
