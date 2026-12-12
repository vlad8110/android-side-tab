package dev.vlad.socialmenu;
final class EdgeTouch {
 static boolean isDrag(float dx,float dy,float threshold){return Math.abs(dy)>=threshold&&Math.abs(dy)>Math.abs(dx)*1.2f;}
 static boolean isTap(float dx,float dy,float dragThreshold,float tapTolerance){return Math.abs(dx)<=tapTolerance&&Math.abs(dy)<dragThreshold;}
}
