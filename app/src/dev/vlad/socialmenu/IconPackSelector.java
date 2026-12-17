package dev.vlad.socialmenu;

import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
import java.util.Map;

/** Always expose pack browsing, even while the background scan is running. */
final class IconPackSelector {
    private static final String BROWSE="?", ALL="*";
    private final MenuPanel owner;
    private final LinearLayout results,choices;
    private final ScrollView packs;
    private final TextView allButton,packButton,empty;
    private final EditText search;
    private final ListView list;
    private IconPacks.Catalog catalog;
    private Runnable filter;
    private String prefix="";

    IconPackSelector(MenuPanel owner,LinearLayout content,LinearLayout results,EditText search,ListView list){
        this.owner=owner;
        this.results=results;
        this.search=search;
        this.list=list;
        LinearLayout tabs=new LinearLayout(owner);
        allButton=owner.control("All icons",()->select(""));
        packButton=owner.control("Icon packs",()->select(BROWSE));
        tabs.addView(allButton,new LinearLayout.LayoutParams(0,owner.dp(48),1));
        tabs.addView(packButton,new LinearLayout.LayoutParams(0,owner.dp(48),1.4f));
        content.addView(tabs);
        packs=new ScrollView(owner);
        packs.setFillViewport(true);
        choices=new LinearLayout(owner);
        choices.setOrientation(LinearLayout.VERTICAL);
        packs.addView(choices);
        content.addView(packs,new LinearLayout.LayoutParams(-1,0,1));
        choices.addView(message("Looking for icon packs…"));
        empty=message("No matching icons");
        results.addView(empty,new LinearLayout.LayoutParams(-1,0,1));
        list.setEmptyView(empty);
        update();
    }

    private TextView message(String label){
        TextView text=owner.appLabel(label);
        text.setSingleLine(false);
        text.setTextSize(15);
        text.setPadding(owner.dp(8),owner.dp(16),owner.dp(8),owner.dp(16));
        return text;
    }

    private void style(TextView button,boolean active){
        GradientDrawable shape=new GradientDrawable();
        shape.setCornerRadius(owner.dp(12));
        shape.setColor(active?0xff99ddd1:0xff252e35);
        button.setBackground(shape);
        button.setSelected(active);
        button.setTextColor(active?0xff102124:0xffeeeeee);
        button.setPadding(owner.dp(4),0,owner.dp(4),0);
        button.setFocusable(true);
    }

    private void update(){
        String source=owner.iconSource;
        prefix=source.isEmpty()?"":ALL.equals(source)?"pack:":"pack:"+source+":";
        boolean browsing=BROWSE.equals(source);
        results.setVisibility(browsing?View.GONE:View.VISIBLE);
        packs.setVisibility(browsing?View.VISIBLE:View.GONE);
        style(allButton,source.isEmpty());
        style(packButton,!source.isEmpty());
        String name=catalog==null?null:catalog.names.get(source);
        String label=name==null?"Icon packs":"‹ "+name;
        packButton.setText(label);
        packButton.setContentDescription(name==null?"Icon packs":"Choose icon pack, "+name);
        String hint=source.isEmpty()?"Search icons, apps and packs":"Search icons";
        search.setHint(hint);
        String status=catalog==null&&!source.isEmpty()?"Loading icons…":"No matching icons";
        empty.setText(status);
    }

    private void select(String source){
        owner.iconSource=source;
        if(BROWSE.equals(source)){
            WindowInsetsController keyboard=search.getWindowInsetsController();
            if(keyboard!=null)keyboard.hide(WindowInsets.Type.ime());
            search.clearFocus();
        }
        update();
        filter.run();
        list.setSelection(0);
    }

    boolean includes(String id){
        return id.startsWith(prefix);
    }

    String label(AppCatalog.Entry entry){
        if(!owner.iconSource.isEmpty()&&!ALL.equals(owner.iconSource)&&entry.pkg.startsWith("pack:"))
            return entry.pkg.substring(entry.pkg.lastIndexOf(':')+1).replace('_',' ');
        return entry.label;
    }

    private void option(String source,String name,int count){
        TextView row=owner.control(name,()->select(source));
        row.setTextSize(16);
        row.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);
        row.setPadding(owner.dp(12),0,owner.dp(8),0);
        row.setBackgroundResource(android.R.drawable.list_selector_background);
        row.setFocusable(true);
        String label=name+"  ·  "+count;
        row.setText(label);
        choices.addView(row,new LinearLayout.LayoutParams(-1,owner.dp(56)));
    }

    void bind(Runnable filter){
        this.filter=filter;
        filter.run();
    }

    void loaded(IconPacks.Catalog catalog){
        this.catalog=catalog;
        choices.removeAllViews();
        if(catalog.entries.isEmpty()){
            choices.addView(message("No compatible icon packs found. Install a pack such as Lawnicons on this device, then reopen the picker."));
        }else{
            for(Map.Entry<String,String> pack:catalog.names.entrySet())
                option(pack.getKey(),pack.getValue(),catalog.counts.get(pack.getKey()));
            if(catalog.names.size()>1)option(ALL,"All icon packs",catalog.entries.size());
        }
        String source=owner.iconSource;
        if(!source.isEmpty()&&!catalog.names.containsKey(source)&&!(ALL.equals(source)&&!catalog.entries.isEmpty()))
            owner.iconSource=BROWSE;
        update();
        filter.run();
    }
}
