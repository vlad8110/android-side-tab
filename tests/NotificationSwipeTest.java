package dev.vlad.socialmenu;
public final class NotificationSwipeTest {
 static void check(boolean value,String message){if(!value)throw new AssertionError(message);}
 public static void main(String[] args){
  check(NotificationSwipe.direction(-90,5,72)==-1,"Left swipe must dismiss");
  check(NotificationSwipe.direction(90,5,72)==1,"Right swipe must snooze");
  check(NotificationSwipe.direction(10,120,72)==0,"Vertical scroll dismissed a notification");
  check(NotificationSwipe.direction(-90,100,72)==0,"Diagonal vertical scroll dismissed a notification");
  check(NotificationSwipe.direction(20,0,72)==0,"Short thumb motion snoozed a notification");
  System.out.println("PASS left dismiss, right snooze, vertical/diagonal scrolling and thumb jitter");
 }
}
