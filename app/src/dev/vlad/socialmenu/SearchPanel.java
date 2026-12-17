package dev.vlad.socialmenu;

import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.provider.Settings;
import android.text.*;
import android.view.*;
import android.widget.*;
import java.util.*;

/** A keyboard-free first view with ranked suggestions and an explicit app search. */
final class SearchPanel extends MenuPanel {
    private AppSuggestions data;
    private SuggestionArea area;
    private String query="";
    private int generation;
    private boolean loading,compact,singleLine;
    private TextView heading,detail;
    private GridView grid;
    private final List<AppCatalog.Entry> shown=new ArrayList<>();

    SearchPanel(Host host){super(host,SearchMenuActivity.class);}
    @Override String cardTitle(){return "Search apps";}
    @Override boolean editable(){return false;}
    @Override void save(Bundle state){super.save(state);state.putString("search-query",query);}
    @Override void restore(Bundle state){super.restore(state);if(state!=null)query=state.getString("search-query","");}
    @Override void dispose(){stopUpdates();super.dispose();}
    void stopUpdates(){
        generation++;
        if(area!=null)area.cancel();
    }
    @Override void showMenu(){
        stopUpdates();
        int round=generation;
        data=null;
        loading=true;
        area=new SuggestionArea(this);
        LinearLayout card=cardShell();
        compact=panelHeight()<dp(440);
        if(compact){
            int inset=dp(panelHeight()<dp(320)?2:6);
            card.setPadding(dp(18),inset,dp(18),inset);
        }
        LinearLayout header=cardHeader();
        EditText field=new EditText(this);
        field.setTag("app-search");
        field.setSingleLine(true);
        field.setTextSize(16);
        field.setTextColor(0xfff2f2f2);
        field.setHintTextColor(0xffbac5cd);
        field.setHint(R.string.search_apps);
        field.setPadding(dp(12),0,dp(10),0);
        field.setText(query);
        field.setSelection(query.length());
        field.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH);
        GradientDrawable fill=new GradientDrawable();
        fill.setColor(0xff20262b);fill.setCornerRadius(dp(14));fill.setStroke(dp(1),0xff626d74);
        field.setBackground(fill);
        header.addView(field,new LinearLayout.LayoutParams(0,dp(48),1));
        card.addView(header);
        header.setFocusableInTouchMode(true);header.requestFocus();
        host.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);

        heading=appLabel("");heading.setTextSize(compact?16:18);heading.setGravity(Gravity.START);
        heading.setAccessibilityHeading(true);heading.setPadding(dp(4),dp(compact?4:12),0,dp(4));
        card.addView(heading,new LinearLayout.LayoutParams(-1,-2));
        grid=new GridView(this);
        grid.setTag("suggestion-grid");
        grid.setNumColumns(4);grid.setVerticalSpacing(dp(compact?2:4));grid.setStretchMode(GridView.STRETCH_COLUMN_WIDTH);
        grid.setAdapter(new Results());
        grid.setOnItemClickListener((parent,view,index,id)->launch(shown.get(index)));
        card.addView(grid,new LinearLayout.LayoutParams(-1,0,1));
        detail=appLabel("");detail.setTextSize(12);detail.setTextColor(0xffbac5cd);
        detail.setSingleLine(false);detail.setMaxLines(2);
        detail.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);
        detail.setPadding(dp(4),0,dp(4),0);
        card.addView(detail,new LinearLayout.LayoutParams(-1,dp(compact&&RecentApps.permitted(this)?32:48)));
        // Use one label line when larger system text would push the last suggestions off screen.
        int row=appIconSize(44,56)+dp(2)+appLabelHeight(12,5);
        int fixed=card.getPaddingTop()+card.getPaddingBottom()+dp(HEADER_HEIGHT)
                +appLabelHeight(18,16,1)+detail.getLayoutParams().height;
        singleLine=compact || fixed+3*row+2*grid.getVerticalSpacing()>panelHeight();
        field.addTextChangedListener(new TextWatcher(){
            public void beforeTextChanged(CharSequence s,int start,int count,int after){}
            public void onTextChanged(CharSequence s,int start,int before,int count){query=s.toString();render();}
            public void afterTextChanged(Editable s){}
        });
        field.setOnEditorActionListener((v,action,event)->{
            if(action!=android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH)return false;
            if(!query.trim().isEmpty()&&!shown.isEmpty())launch(shown.get(0));
            return true;
        });
        displayPanel(card);
        render();
        AppSuggestions.load(this,result->{
            if(disposed||round!=generation)return;
            data=result;loading=false;render();
        });
        area.request(()->{if(!disposed&&round==generation&&query.trim().isEmpty())render();});
    }

    // Reclaim the outer margins before letting the last row scroll off a short screen.
    @Override int panelHeight(){
        return Math.max(super.panelHeight(),Math.min(dp(330),safeHeight));
    }

    private void render(){
        shown.clear();
        boolean access=RecentApps.permitted(this);
        boolean typed=!query.trim().isEmpty();
        String title=typed?"Search results":"Suggested now";
        String explanation="";
        if(data==null)title=loading?"Finding apps…":"Apps unavailable";
        else if(typed){
            shown.addAll(data.search(query));
            if(shown.isEmpty())title="No matching apps";
        }else{
            Map<String,Integer> nearby=area.counts();
            SuggestionRanker ranker=access?data.history:new SuggestionRanker(System.currentTimeMillis(),java.time.ZoneId.systemDefault());
            Set<String> eligible=new LinkedHashSet<>(data.apps.keySet());
            eligible.removeAll(getSharedPreferences(AppSuggestions.EXCLUDED,0).getAll().keySet());
            for(String pkg:ranker.rank(eligible,nearby,data.favorites))shown.add(data.apps.get(pkg));
            if(shown.isEmpty()){
                title="All apps";
                for(String pkg:eligible)if(RecentAppOrder.visible(pkg))shown.add(data.apps.get(pkg));
                if(shown.isEmpty())title="Type to search all apps";
            }else if(!ranker.hasHistory()&&nearby.isEmpty())title="Favorites";
            if(!access)explanation="Enable Usage Access for time-based suggestions ›";
            else if(!nearby.isEmpty())explanation="Based on your routine and apps you open nearby";
            else if(ranker.hasHistory())explanation="Based on what you use around this time";
            else explanation="Suggestions appear as you use more apps.";
        }
        heading.setText(title);
        detail.setText(explanation);
        detail.setVisibility(explanation.isEmpty()?View.GONE:View.VISIBLE);
        detail.setOnClickListener(access?null:v->openSettings(new Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)));
        detail.setClickable(!access);
        ((Results)grid.getAdapter()).notifyDataSetChanged();
        grid.setSelection(0);
    }

    @Override void launched(AppCatalog.Entry app){area.record(app.pkg);}

    private final class Results extends BaseAdapter {
        public int getCount(){return shown.size();}
        public AppCatalog.Entry getItem(int index){return shown.get(index);}
        public long getItemId(int index){return index;}
        public View getView(int index,View recycled,ViewGroup parent){
            AppCatalog.Entry app=getItem(index);
            LinearLayout cell=new LinearLayout(SearchPanel.this);
            cell.setOrientation(LinearLayout.VERTICAL);cell.setGravity(Gravity.CENTER_HORIZONTAL);
            cell.setContentDescription("Open "+app.label);
            int inset=dp(hideLabels()?6:1);
            cell.setPadding(dp(2),inset,dp(2),inset);
            ImageView icon=new ImageView(SearchPanel.this);
            int size=compact?appIconSize(34,40):appIconSize(44,56);
            FolderIcons.renderApp(SearchPanel.this,icon,app.pkg,size);
            cell.addView(icon,new LinearLayout.LayoutParams(size,size));
            if(hideLabels())return cell;
            TextView label=appLabel(app.label);
            if(!singleLine){label.setSingleLine(false);label.setMaxLines(2);}
            label.setGravity(Gravity.TOP|Gravity.CENTER_HORIZONTAL);label.setPadding(0,dp(singleLine?2:5),0,0);
            cell.addView(label,new LinearLayout.LayoutParams(-1,singleLine?ViewGroup.LayoutParams.WRAP_CONTENT:appLabelHeight(12,5)));
            return cell;
        }
    }
}
