package britva.client.util.input;

public interface KeyNameLookup {
   String getDisplayName(int keyCode);

   int getCode(String keyName);

   String getName(int keyCode);
}
