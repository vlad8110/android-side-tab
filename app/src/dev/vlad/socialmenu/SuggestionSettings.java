package dev.vlad.socialmenu;

import android.content.SharedPreferences;
import android.graphics.Color;
import android.text.*;
import android.view.*;
import android.widget.*;
import java.util.*;

/** Explicit exclusions apply to every source of automatic suggestions, never typed search. */
final class SuggestionSettings extends BaseAdapter {
    private final TabletSetupActivity setup;
    private final SharedPreferences prefs;
    private final List<AppCatalog.Entry> visible=new ArrayList<>();
    private final TextView summary;
    private final EditText filter;
    private AppSuggestions catalog;

    static void add(TabletSetupActivity setup,LinearLayout body){
        new SuggestionSettings(setup,body);
    }

    private SuggestionSettings(TabletSetupActivity setup,LinearLayout body){
        this.setup=setup;
        prefs=setup.getSharedPreferences(AppSuggestions.EXCLUDED,0);
        int margin=setup.dp(20);
        LinearLayout content=new LinearLayout(setup);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(margin,0,margin,0);
        body.addView(content,new LinearLayout.LayoutParams(-1,0,1));
        content.addView(setup.text("Check apps to hide them from suggestions. You can still search for them by name.",14,0xffbac5cd));
        filter=new EditText(setup);
        filter.setTag("suggestion-filter");filter.setSingleLine(true);
        filter.setHint("Find an app");filter.setTextColor(Color.WHITE);filter.setHintTextColor(0xffbac5cd);
        content.addView(filter,new LinearLayout.LayoutParams(-1,setup.dp(48)));
        summary=setup.text("Loading apps…",14,0xff99ddd1);
        content.addView(summary);
        ListView list=new ListView(setup);
        list.setAdapter(this);
        content.addView(list,new LinearLayout.LayoutParams(-1,0,1));
        content.setFocusableInTouchMode(true);content.requestFocus();
        filter.addTextChangedListener(new TextWatcher(){
            public void beforeTextChanged(CharSequence s,int start,int count,int after){}
            public void onTextChanged(CharSequence s,int start,int before,int count){refresh();}
            public void afterTextChanged(Editable s){}
        });
        AppSuggestions.load(setup,false,result->{
            if(!content.isAttachedToWindow())return;
            if(result==null){summary.setText(R.string.suggestion_load_error);return;}
            catalog=result;
            refresh();
        });
    }
    private void refresh(){
        if(catalog==null)return;
        visible.clear();
        for(AppCatalog.Entry entry:catalog.search(filter.getText().toString()))
            if(RecentAppOrder.visible(entry.pkg))visible.add(entry);
        visible.sort(Comparator.comparing(entry->!prefs.getBoolean(entry.pkg,false)));
        count();
        notifyDataSetChanged();
    }
    private void count(){
        int hidden=0;
        for(String pkg:catalog.apps.keySet())if(prefs.getBoolean(pkg,false))hidden++;
        summary.setText(visible.isEmpty()?"No matching apps":hidden+(hidden==1?" app excluded":" apps excluded"));
    }
    @Override public int getCount(){return visible.size();}
    @Override public AppCatalog.Entry getItem(int position){return visible.get(position);}
    @Override public long getItemId(int position){return position;}
    @Override public View getView(int position,View recycled,ViewGroup parent){
        AppCatalog.Entry entry=getItem(position);
        CheckBox row=recycled instanceof CheckBox?(CheckBox)recycled:new CheckBox(setup);
        row.setTag(entry.pkg);row.setText(entry.label);row.setTextColor(Color.WHITE);
        row.setMinHeight(setup.dp(56));row.setTextSize(16);row.setPadding(setup.dp(10),0,0,0);
        row.setChecked(prefs.getBoolean(entry.pkg,false));
        row.setOnClickListener(v->{
            if(row.isChecked())prefs.edit().putBoolean(entry.pkg,true).apply();
            else prefs.edit().remove(entry.pkg).apply();
            count();
            EdgeTabService service=EdgeTabService.running.get();
            if(service!=null)service.refreshAppearance();
        });
        return row;
    }
}
