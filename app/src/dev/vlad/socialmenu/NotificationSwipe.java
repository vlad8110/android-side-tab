package dev.vlad.socialmenu;
final class NotificationSwipe {static int direction(float x,float y,float threshold){if(Math.abs(x)<threshold||Math.abs(x)<=Math.abs(y)*1.4f)return 0;return x<0?-1:1;}}
