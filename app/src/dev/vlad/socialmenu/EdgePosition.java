package dev.vlad.socialmenu;
final class EdgePosition {
 static int clamp(int value,int min,int max){return Math.max(min,Math.min(Math.max(min,max),value));}
 static int y(float fraction,int min,int max){return clamp(Math.round(min+Math.max(0,Math.min(1,fraction))*(max-min)),min,max);}
 static float fraction(int value,int min,int max){return max<=min?.5f:(clamp(value,min,max)-min)/(float)(max-min);}
}
