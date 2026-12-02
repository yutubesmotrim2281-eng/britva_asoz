package britva.client.profile;

import ru.dreamix.protection.api.impl.profile.ProfileAPI;
import ru.dreamix.protection.api.impl.profile.models.ProfileInformationModel;
import ru.dreamix.protection.api.impl.profile.objects.RoleObject;

public final class ProfileRoleChecks {
   private ProfileRoleChecks() {
   }

   public static boolean hasAdminRole() {
      try {
         ProfileAPI profileApi = ProfileAPI.get();
         ProfileInformationModel profile = profileApi == null ? null : profileApi.getModel();
         return profile != null && profile.getRole() == RoleObject.ADMIN;
      } catch (Throwable unavailableProfile) {
         return false;
      }
   }

   public static boolean isAdmin() {
      return hasAdminRole();
   }
}
