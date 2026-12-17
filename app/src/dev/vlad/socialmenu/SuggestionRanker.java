package dev.vlad.socialmenu;

import java.time.*;
import java.util.*;

/** Scores foreground sessions in local clock time, including across midnight. */
final class SuggestionRanker {
    static final long DAY=86400000L;
    static final int LIMIT=12;
    private final long now;
    private final ZoneId zone;
    private final ZonedDateTime local;
    private final Map<String,Double> scores=new HashMap<>();
    private final Map<String,Long> last=new HashMap<>();
    private final Map<String,Set<Long>> sessions=new HashMap<>();
    private static final long WINDOW=10*60000L;

    SuggestionRanker(long now,ZoneId zone){
        this.now=now;
        this.zone=zone;
        local=Instant.ofEpochMilli(now).atZone(zone);
    }

    // Android reports each resumed activity, even while navigating inside one app.
    void opened(String pkg,long time){
        if(time>now||time<now-7*DAY||!RecentAppOrder.visible(pkg))return;
        last.merge(pkg,time,Math::max);
        long window=time/WINDOW;
        if(!sessions.computeIfAbsent(pkg,key->new HashSet<>()).add(window))return;
        long midpoint=Math.min(now,window*WINDOW+WINDOW/2);
        ZonedDateTime past=Instant.ofEpochMilli(midpoint).atZone(zone);
        int delta=Math.abs(past.toLocalTime().toSecondOfDay()-local.toLocalTime().toSecondOfDay());
        double hours=Math.min(delta,86400-delta)/3600.0;
        boolean sameRoutine=(local.getDayOfWeek().getValue()<=5)==(past.getDayOfWeek().getValue()<=5);
        double age=(now-midpoint)/(double)DAY;
        double match=Math.exp(-hours*hours/3.0)*(sameRoutine?1.4:1);
        // A just-opened app is weaker evidence than a repeated daily habit.
        double weight=(0.05+match)*Math.pow(0.91,age)*(age<0.02?0.25:1);
        scores.merge(pkg,weight,Double::sum);
    }

    List<String> rank(Set<String> available,Map<String,Integer> nearby,List<String> favorites){
        Map<String,Double> ranked=new HashMap<>(scores);
        for(Map.Entry<String,Integer> pair:nearby.entrySet()){
            if(pair.getValue()>0)ranked.merge(pair.getKey(),1.6*Math.log1p(pair.getValue()),Double::sum);
        }
        List<String> order=new ArrayList<>(ranked.keySet());
        order.sort((a,b)->{
            int byScore=Double.compare(ranked.get(b),ranked.get(a));
            if(byScore!=0)return byScore;
            int recent=Long.compare(last.getOrDefault(b,0L),last.getOrDefault(a,0L));
            return recent==0?a.compareTo(b):recent;
        });
        order.addAll(favorites);
        List<String> result=new ArrayList<>();
        for(String pkg:order){
            if(available.contains(pkg)&&RecentAppOrder.visible(pkg)&&!result.contains(pkg))result.add(pkg);
            if(result.size()==LIMIT)break;
        }
        return result;
    }

    boolean hasHistory(){return !scores.isEmpty();}
}
