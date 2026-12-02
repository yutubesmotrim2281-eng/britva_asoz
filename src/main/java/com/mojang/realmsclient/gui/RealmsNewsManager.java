package com.mojang.realmsclient.gui;

import com.mojang.realmsclient.dto.RealmsNews;
import com.mojang.realmsclient.util.RealmsPersistence;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class RealmsNewsManager {
   private final RealmsPersistence newsLocalStorage;
   private boolean hasUnreadNews;
   private String newsLink;

   public String newsLink() {
      return this.newsLink;
   }

   public void updateUnreadNews(RealmsNews arg0_me562fc462f64dc1c) {
      RealmsPersistence.RealmsPersistenceData local2_1_me562fc462f64dc1c = this.updateNewsStorage(arg0_me562fc462f64dc1c);
      this.hasUnreadNews = local2_1_me562fc462f64dc1c.hasUnreadNews;
      this.newsLink = local2_1_me562fc462f64dc1c.newsLink;
   }

   public RealmsNewsManager(RealmsPersistence arg0_me2582decaaeab752) {
      this.newsLocalStorage = arg0_me2582decaaeab752;
      RealmsPersistence.RealmsPersistenceData local2_1_me2582decaaeab752 = arg0_me2582decaaeab752.read();
      this.hasUnreadNews = local2_1_me2582decaaeab752.hasUnreadNews;
      this.newsLink = local2_1_me2582decaaeab752.newsLink;
   }

   private RealmsPersistence.RealmsPersistenceData updateNewsStorage(RealmsNews arg0_m90d52fb75ddbaf9b) {
      RealmsPersistence.RealmsPersistenceData local2_1_m90d52fb75ddbaf9b = this.newsLocalStorage.read();
      if (arg0_m90d52fb75ddbaf9b.newsLink != null && !arg0_m90d52fb75ddbaf9b.newsLink.equals(local2_1_m90d52fb75ddbaf9b.newsLink)) {
         RealmsPersistence.RealmsPersistenceData local3_2_m90d52fb75ddbaf9b = new RealmsPersistence.RealmsPersistenceData();
         local3_2_m90d52fb75ddbaf9b.newsLink = arg0_m90d52fb75ddbaf9b.newsLink;
         local3_2_m90d52fb75ddbaf9b.hasUnreadNews = true;
         this.newsLocalStorage.save(local3_2_m90d52fb75ddbaf9b);
         return local3_2_m90d52fb75ddbaf9b;
      } else {
         return local2_1_m90d52fb75ddbaf9b;
      }
   }

   public boolean hasUnreadNews() {
      return this.hasUnreadNews;
   }
}
