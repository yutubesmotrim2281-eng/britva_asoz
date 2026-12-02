package com.mojang.realmsclient.client;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.Proxy;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import javax.annotation.Nullable;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.mojang.realmsclient.exception.RealmsHttpException;
import com.mojang.realmsclient.client.RealmsClientConfig;

@OnlyIn(Dist.CLIENT)
public abstract class Request<T extends Request<T>> {
   protected HttpURLConnection connection;
   private boolean connected;
   protected String url;
   private static final int DEFAULT_READ_TIMEOUT = 60000;
   private static final int DEFAULT_CONNECT_TIMEOUT = 5000;
   private static final String IS_SNAPSHOT_KEY = "Is-Prerelease";
   private static final String COOKIE_KEY = "Cookie";

   protected abstract T doConnect();

   private void dispose() {
      byte[] local1_1_m216a7c8df7431210 = new byte[1024];

      try {
         try {
            InputStream local2_2_m216a7c8df7431210 = this.connection.getInputStream();

            while (local2_2_m216a7c8df7431210.read(local1_1_m216a7c8df7431210) > 0) {
            }

            local2_2_m216a7c8df7431210.close();
            return;
         } catch (Exception local2_7_m216a7c8df7431210) {
         }

         try {
            InputStream local3_8_m216a7c8df7431210 = this.connection.getErrorStream();
            if (local3_8_m216a7c8df7431210 == null) {
               return;
            }

            while (local3_8_m216a7c8df7431210.read(local1_1_m216a7c8df7431210) > 0) {
            }

            local3_8_m216a7c8df7431210.close();
         } catch (IOException local3_15_m216a7c8df7431210) {
            return;
         }
      } finally {
         if (this.connection != null) {
            this.connection.disconnect();
         }
      }
   }

   public String text() {
      try {
         this.connect();
         String local1_1_m8eb9be9197bee518;
         if (this.responseCode() >= 400) {
            local1_1_m8eb9be9197bee518 = this.read(this.connection.getErrorStream());
         } else {
            local1_1_m8eb9be9197bee518 = this.read(this.connection.getInputStream());
         }

         this.dispose();
         return local1_1_m8eb9be9197bee518;
      } catch (IOException local1_6_m8eb9be9197bee518) {
         throw new com.mojang.realmsclient.exception.RealmsHttpException(local1_6_m8eb9be9197bee518.getMessage(), local1_6_m8eb9be9197bee518);
      }
   }

   public static Request<?> post(String arg0_m9f949b15bd630786, String arg1_m9f949b15bd630786, int arg2_m9f949b15bd630786, int arg3_m9f949b15bd630786) {
      return new Request.Post(arg0_m9f949b15bd630786, arg1_m9f949b15bd630786, arg2_m9f949b15bd630786, arg3_m9f949b15bd630786);
   }

   public void addSnapshotHeader(boolean arg0_m6fe5070cbcb48e70) {
      this.connection.addRequestProperty("Is-Prerelease", String.valueOf(arg0_m6fe5070cbcb48e70));
   }

   private String read(@Nullable InputStream arg0_md6d61c069ed4493f) throws IOException {
      if (arg0_md6d61c069ed4493f == null) {
         return "";
      }

      InputStreamReader local2_2_md6d61c069ed4493f = new InputStreamReader(arg0_md6d61c069ed4493f, StandardCharsets.UTF_8);
      StringBuilder local3_3_md6d61c069ed4493f = new StringBuilder();

      for (int local4_4_md6d61c069ed4493f = local2_2_md6d61c069ed4493f.read();
         local4_4_md6d61c069ed4493f != -1;
         local4_4_md6d61c069ed4493f = local2_2_md6d61c069ed4493f.read()
      ) {
         local3_3_md6d61c069ed4493f.append((char)local4_4_md6d61c069ed4493f);
      }

      return local3_3_md6d61c069ed4493f.toString();
   }

   public static Request<?> get(String arg0_m85fca8fa101a1ce4) {
      return new Request.Get(arg0_m85fca8fa101a1ce4, 5000, 60000);
   }

   protected T connect() {
      if (this.connected) {
         return (T)this;
      }

      T local1_2_m173019a4eaa90e9c = this.doConnect();
      this.connected = true;
      return local1_2_m173019a4eaa90e9c;
   }

   public String getHeader(String arg0_m26150145f44489e7) {
      return getHeader(this.connection, arg0_m26150145f44489e7);
   }

   public static Request<?> put(String arg0_me4412395c518c867, String arg1_me4412395c518c867) {
      return new Request.Put(arg0_me4412395c518c867, arg1_me4412395c518c867, 5000, 60000);
   }

   public static void cookie(HttpURLConnection arg0_md8e89d6ff6aeb7b8, String arg1_md8e89d6ff6aeb7b8, String arg2_md8e89d6ff6aeb7b8) {
      String local3_1_md8e89d6ff6aeb7b8 = arg0_md8e89d6ff6aeb7b8.getRequestProperty("Cookie");
      if (local3_1_md8e89d6ff6aeb7b8 == null) {
         arg0_md8e89d6ff6aeb7b8.setRequestProperty("Cookie", arg1_md8e89d6ff6aeb7b8 + "=" + arg2_md8e89d6ff6aeb7b8);
      } else {
         arg0_md8e89d6ff6aeb7b8.setRequestProperty("Cookie", local3_1_md8e89d6ff6aeb7b8 + ";" + arg1_md8e89d6ff6aeb7b8 + "=" + arg2_md8e89d6ff6aeb7b8);
      }
   }

   public static Request<?> delete(String arg0_m89ac62cb8f3a4815) {
      return new Request.Delete(arg0_m89ac62cb8f3a4815, 5000, 60000);
   }

   public int responseCode() {
      try {
         this.connect();
         return this.connection.getResponseCode();
      } catch (Exception local1_3_m930fa25e9b9fb335) {
         throw new com.mojang.realmsclient.exception.RealmsHttpException(local1_3_m930fa25e9b9fb335.getMessage(), local1_3_m930fa25e9b9fb335);
      }
   }

   public static Request<?> put(String arg0_m2a994c96303e18e1, String arg1_m2a994c96303e18e1, int arg2_m2a994c96303e18e1, int arg3_m2a994c96303e18e1) {
      return new Request.Put(arg0_m2a994c96303e18e1, arg1_m2a994c96303e18e1, arg2_m2a994c96303e18e1, arg3_m2a994c96303e18e1);
   }

   public void cookie(String arg0_ma9dad55e201ba428, String arg1_ma9dad55e201ba428) {
      cookie(this.connection, arg0_ma9dad55e201ba428, arg1_ma9dad55e201ba428);
   }

   public Request(String arg0_mece93d793d561ae9, int arg1_mece93d793d561ae9, int arg2_mece93d793d561ae9) {
      try {
         this.url = arg0_mece93d793d561ae9;
         Proxy local4_2_mece93d793d561ae9 = com.mojang.realmsclient.client.RealmsClientConfig.getProxy();
         if (local4_2_mece93d793d561ae9 != null) {
            this.connection = (HttpURLConnection)new URL(arg0_mece93d793d561ae9).openConnection(local4_2_mece93d793d561ae9);
         } else {
            this.connection = (HttpURLConnection)new URL(arg0_mece93d793d561ae9).openConnection();
         }

         this.connection.setConnectTimeout(arg1_mece93d793d561ae9);
         this.connection.setReadTimeout(arg2_mece93d793d561ae9);
      } catch (MalformedURLException local4_7_mece93d793d561ae9) {
         throw new com.mojang.realmsclient.exception.RealmsHttpException(local4_7_mece93d793d561ae9.getMessage(), local4_7_mece93d793d561ae9);
      } catch (IOException local4_9_mece93d793d561ae9) {
         throw new com.mojang.realmsclient.exception.RealmsHttpException(local4_9_mece93d793d561ae9.getMessage(), local4_9_mece93d793d561ae9);
      }
   }

   public int getRetryAfterHeader() {
      return getRetryAfterHeader(this.connection);
   }

   public static Request<?> get(String arg0_m0ac8ff8c579aae20, int arg1_m0ac8ff8c579aae20, int arg2_m0ac8ff8c579aae20) {
      return new Request.Get(arg0_m0ac8ff8c579aae20, arg1_m0ac8ff8c579aae20, arg2_m0ac8ff8c579aae20);
   }

   public static int getRetryAfterHeader(HttpURLConnection arg0_mca87cf571a7e205b) {
      String local1_1_mca87cf571a7e205b = arg0_mca87cf571a7e205b.getHeaderField("Retry-After");

      try {
         return Integer.valueOf(local1_1_mca87cf571a7e205b);
      } catch (Exception local2_4_mca87cf571a7e205b) {
         return 5;
      }
   }

   public static Request<?> post(String arg0_m9e67f95c914899fe, String arg1_m9e67f95c914899fe) {
      return new Request.Post(arg0_m9e67f95c914899fe, arg1_m9e67f95c914899fe, 5000, 60000);
   }

   public static String getHeader(HttpURLConnection arg0_mb259850fcdb7d051, String arg1_mb259850fcdb7d051) {
      try {
         return arg0_mb259850fcdb7d051.getHeaderField(arg1_mb259850fcdb7d051);
      } catch (Exception local2_3_mb259850fcdb7d051) {
         return "";
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static class Delete extends Request<Request.Delete> {
      public Delete(String arg0_m1e0c4c387efae960, int arg1_m1e0c4c387efae960, int arg2_m1e0c4c387efae960) {
         super(arg0_m1e0c4c387efae960, arg1_m1e0c4c387efae960, arg2_m1e0c4c387efae960);
      }

      public Request.Delete doConnect() {
         try {
            this.connection.setDoOutput(true);
            this.connection.setRequestMethod("DELETE");
            this.connection.connect();
            return this;
         } catch (Exception local1_3_m8ee8405dcee97b53) {
            throw new com.mojang.realmsclient.exception.RealmsHttpException(local1_3_m8ee8405dcee97b53.getMessage(), local1_3_m8ee8405dcee97b53);
         }
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static class Get extends Request<Request.Get> {
      public Get(String arg0_ma861180b635b803d, int arg1_ma861180b635b803d, int arg2_ma861180b635b803d) {
         super(arg0_ma861180b635b803d, arg1_ma861180b635b803d, arg2_ma861180b635b803d);
      }

      public Request.Get doConnect() {
         try {
            this.connection.setDoInput(true);
            this.connection.setDoOutput(true);
            this.connection.setUseCaches(false);
            this.connection.setRequestMethod("GET");
            return this;
         } catch (Exception local1_3_m92b97d99dabbbce4) {
            throw new com.mojang.realmsclient.exception.RealmsHttpException(local1_3_m92b97d99dabbbce4.getMessage(), local1_3_m92b97d99dabbbce4);
         }
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static class Post extends Request<Request.Post> {
      private final String content;

      public Post(String arg0_md57a018dba10343c, String arg1_md57a018dba10343c, int arg2_md57a018dba10343c, int arg3_md57a018dba10343c) {
         super(arg0_md57a018dba10343c, arg2_md57a018dba10343c, arg3_md57a018dba10343c);
         this.content = arg1_md57a018dba10343c;
      }

      public Request.Post doConnect() {
         try {
            if (this.content != null) {
               this.connection.setRequestProperty("Content-Type", "application/json; charset=utf-8");
            }

            this.connection.setDoInput(true);
            this.connection.setDoOutput(true);
            this.connection.setUseCaches(false);
            this.connection.setRequestMethod("POST");
            OutputStream local1_2_m8645e3c0921e59f0 = this.connection.getOutputStream();
            OutputStreamWriter local2_3_m8645e3c0921e59f0 = new OutputStreamWriter(local1_2_m8645e3c0921e59f0, "UTF-8");
            local2_3_m8645e3c0921e59f0.write(this.content);
            local2_3_m8645e3c0921e59f0.close();
            local1_2_m8645e3c0921e59f0.flush();
            return this;
         } catch (Exception local1_6_m8645e3c0921e59f0) {
            throw new com.mojang.realmsclient.exception.RealmsHttpException(local1_6_m8645e3c0921e59f0.getMessage(), local1_6_m8645e3c0921e59f0);
         }
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static class Put extends Request<Request.Put> {
      private final String content;

      public Request.Put doConnect() {
         try {
            if (this.content != null) {
               this.connection.setRequestProperty("Content-Type", "application/json; charset=utf-8");
            }

            this.connection.setDoOutput(true);
            this.connection.setDoInput(true);
            this.connection.setRequestMethod("PUT");
            OutputStream local1_2_mefde5a7b578313af = this.connection.getOutputStream();
            OutputStreamWriter local2_3_mefde5a7b578313af = new OutputStreamWriter(local1_2_mefde5a7b578313af, "UTF-8");
            local2_3_mefde5a7b578313af.write(this.content);
            local2_3_mefde5a7b578313af.close();
            local1_2_mefde5a7b578313af.flush();
            return this;
         } catch (Exception local1_6_mefde5a7b578313af) {
            throw new com.mojang.realmsclient.exception.RealmsHttpException(local1_6_mefde5a7b578313af.getMessage(), local1_6_mefde5a7b578313af);
         }
      }

      public Put(String arg0_m94b059f9f965801e, String arg1_m94b059f9f965801e, int arg2_m94b059f9f965801e, int arg3_m94b059f9f965801e) {
         super(arg0_m94b059f9f965801e, arg2_m94b059f9f965801e, arg3_m94b059f9f965801e);
         this.content = arg1_m94b059f9f965801e;
      }
   }
}
