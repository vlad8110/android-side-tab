package dev.vlad.socialmenu;
import java.util.*;
/** Capacity must refuse new captures, so the caller leaves those alerts in Android. */
public final class NotificationCapacityTest {
 public static void main(String[] args){NotificationLedger ledger=new NotificationLedger();ledger.manageAll();
  for(int i=0;i<256;i++)if(!ledger.post(new NotificationCounter.Item("n"+i,"chat",null,1,false,false),i+1))throw new AssertionError("Capacity rejected too early");
  if(ledger.post(new NotificationCounter.Item("overflow","chat",null,1,false,false),300))throw new AssertionError("Overflow must stay in Android instead of being dismissed");
  if(ledger.entries().size()!=256||ledger.counts().get("chat")!=256)throw new AssertionError("Existing alerts lost at capacity");
  if(!ledger.post(new NotificationCounter.Item("n1","chat",null,2,false,false),301)||ledger.counts().get("chat")!=257)throw new AssertionError("Existing-key updates must work at capacity");
  ledger.opened("chat",400);if(!ledger.post(new NotificationCounter.Item("after-open","chat",null,1,false,false),401))throw new AssertionError("Opening must free capacity");
  System.out.println("PASS bounded new captures leave overflow in Android, preserve existing alerts/updates and resume after app opening");
 }
}
