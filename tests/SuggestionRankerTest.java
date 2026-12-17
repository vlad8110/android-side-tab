package dev.vlad.socialmenu;

import java.time.*;
import java.util.*;

public final class SuggestionRankerTest {
    static void check(boolean ok,String message){if(!ok)throw new AssertionError(message);}
    public static void main(String[] args){
        long now=Instant.parse("2026-12-17T00:05:00Z").toEpochMilli();
        long day=SuggestionRanker.DAY;
        SuggestionRanker model=new SuggestionRanker(now,ZoneOffset.UTC);
        Set<String> installed=new HashSet<>(Arrays.asList("morning","midnight","late","places","com.tinder","weekday","weekend"));
        List<String> pinned=Arrays.asList("missing","com.tinder","morning","morning");
        check(model.rank(installed,Collections.emptyMap(),pinned).equals(Collections.singletonList("morning")),"Cold start");
        model.opened("late",now-8*day);
        model.opened("late",now+1);
        check(!model.hasHistory(),"Ignored old and future events");
        for(int i=1;i<5;i++){
            model.opened("morning",now-i*day+8*3600000L);
            model.opened("midnight",now-i*day-12*60000L);
        }
        for(int i=0;i<50;i++)model.opened("late",now-day+i*1000L);
        model.opened("weekday",now-2*day);
        model.opened("weekend",now-4*day);
        List<String> ranked=model.rank(installed,Collections.emptyMap(),pinned);
        check("midnight".equals(ranked.get(0)),"Midnight wrap and duplicate sessions "+ranked);
        check(ranked.indexOf("weekday")<ranked.indexOf("weekend"),"Weekday");
        check(model.rank(installed,Collections.singletonMap("places",28),pinned).get(0).equals("places"),"Place signal");
        installed.remove("midnight");
        for(int i=0;i<12;i++){installed.add("pkg"+i);model.opened("pkg"+i,now-day-i);}
        ranked=model.rank(installed,Collections.singletonMap("com.tinder",1000),pinned);
        check(!ranked.contains("midnight")&&!ranked.contains("com.tinder")&&ranked.size()==12&&new HashSet<>(ranked).size()==12,"Bounded and private");
        System.out.println("PASS local time, weekdays, deduplication, location, exclusions and Favorites fallback");
    }
}
