package dev.vlad.socialmenu;

import android.app.AlertDialog;
import android.content.*;
import android.content.pm.*;
import android.text.*;
import android.view.*;
import android.widget.*;
import java.util.*;
import java.util.function.Consumer;

/** Resolve only the selected package. Never restore or forward an arbitrary Intent. */
final class ActivityTargets {
    private ActivityTargets(){}

    private static boolean allowed(Context context,String pkg,ActivityInfo info){
        return pkg.equals(info.packageName) && info.exported && info.enabled && info.applicationInfo.enabled
                && (info.permission==null || context.checkSelfPermission(info.permission)==PackageManager.PERMISSION_GRANTED);
    }

    private static ActivityInfo resolve(Context context,AppCatalog.Entry app){
        try{
            ActivityInfo info=context.getPackageManager().getActivityInfo(
                    new ComponentName(app.pkg,app.activity),PackageManager.ComponentInfoFlags.of(0));
            if(allowed(context,app.pkg,info))return info;
        }catch(PackageManager.NameNotFoundException|SecurityException ignored){}
        return null;
    }

    static Intent intent(Context context,AppCatalog.Entry app){
        if(app.activity==null)return context.getPackageManager().getLaunchIntentForPackage(app.pkg);
        if(resolve(context,app)==null)return null;
        return new Intent().setClassName(app.pkg,app.activity);
    }

    private static String name(Context context,ActivityInfo info,String appName){
        String label=info.loadLabel(context.getPackageManager()).toString().trim();
        if(!label.isEmpty()&&!label.equals(appName))return label;
        String simple=info.name.substring(info.name.lastIndexOf('.')+1);
        return simple.endsWith("Activity")&&simple.length()>8?simple.substring(0,simple.length()-8):simple;
    }

    static String title(Context context,AppCatalog.Entry app){
        if(app.activity==null)return app.label;
        ActivityInfo info=resolve(context,app);
        return info==null?"Unavailable":name(context,info,app.label);
    }

    static void choose(MenuPanel host,AppCatalog.Entry app,Consumer<AppCatalog.Entry> save){
        choose(host,app,false,save);
    }

    static void choose(MenuPanel host,AppCatalog.Entry app,boolean editing,Consumer<AppCatalog.Entry> save){
        if(ScriptShortcuts.macro(app.pkg)!=null){save.accept(app);return;}
        PackageManager pm=host.getPackageManager();
        List<ActivityInfo> targets=new ArrayList<>();
        try{
            Intent launch=pm.getLaunchIntentForPackage(app.pkg);
            if(launch==null)throw new PackageManager.NameNotFoundException();
            ActivityInfo[] infos=pm.getPackageInfo(app.pkg,PackageManager.PackageInfoFlags.of(PackageManager.GET_ACTIVITIES)).activities;
            if(infos!=null)for(ActivityInfo info:infos){
                if(allowed(host,app.pkg,info)&&!new ComponentName(app.pkg,info.name).equals(launch.getComponent()))
                    targets.add(info);
            }
        }catch(PackageManager.NameNotFoundException|SecurityException unavailable){
            Toast.makeText(host,"App unavailable",Toast.LENGTH_SHORT).show();
            return;
        }
        AppCatalog.Entry normal=new AppCatalog.Entry(app.label,app.pkg);
        if(targets.isEmpty()){
            if(!editing){save.accept(normal);return;}
            host.showEditor(new AlertDialog.Builder(host).setTitle(app.label)
                    .setMessage("This app has no other activities available to Side Tab.")
                    .setPositiveButton("Open app",(d,w)->save.accept(normal))
                    .setNegativeButton("Cancel",null).create());
            return;
        }

        LinearLayout body=new LinearLayout(host);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(host.dp(20),0,host.dp(20),0);
        EditText search=new EditText(host);
        search.setSingleLine(true);
        search.setTag("activity-search");
        search.setHint("Search activities");
        search.setImeOptions(android.view.inputmethod.EditorInfo.IME_FLAG_NO_EXTRACT_UI);
        body.addView(search,new LinearLayout.LayoutParams(-1,host.dp(48)));
        ListView list=new ListView(host);
        list.setTag("activity-choices");
        list.setContentDescription("Choose activity");
        TextView empty=host.appLabel("No available activities");
        body.addView(empty,new LinearLayout.LayoutParams(-1,host.dp(48)));
        list.setEmptyView(empty);
        body.addView(list,new LinearLayout.LayoutParams(-1,Math.min(host.dp(320),Math.max(host.dp(96),host.safeHeight-host.dp(192)))));
        Map<String,String> titles=new HashMap<>();
        for(ActivityInfo info:targets)titles.put(info.name,name(host,info,app.label));
        targets.sort(Comparator.comparing(info->titles.get(info.name),String.CASE_INSENSITIVE_ORDER));
        List<ActivityInfo> visible=new ArrayList<>(targets);
        BaseAdapter adapter=new BaseAdapter(){
            public int getCount(){return visible.size();}
            public ActivityInfo getItem(int index){return visible.get(index);}
            public long getItemId(int index){return index;}
            public View getView(int index,View recycled,ViewGroup parent){
                ActivityInfo info=getItem(index);
                View row=recycled!=null?recycled:LayoutInflater.from(host).inflate(android.R.layout.simple_list_item_2,parent,false);
                TextView label=row.findViewById(android.R.id.text1),component=row.findViewById(android.R.id.text2);
                label.setText(titles.get(info.name));
                component.setText(info.name);
                component.setTextSize(12);
                component.setAlpha(.74f);
                component.setSingleLine(true);
                component.setEllipsize(TextUtils.TruncateAt.START);
                row.setMinimumHeight(host.dp(56));
                return row;
            }
        };
        list.setAdapter(adapter);
        search.addTextChangedListener(new TextWatcher(){
            public void beforeTextChanged(CharSequence s,int start,int count,int after){}
            public void afterTextChanged(Editable s){}
            public void onTextChanged(CharSequence s,int start,int before,int count){
                String query=s.toString().trim().toLowerCase(Locale.ROOT);
                visible.clear();
                for(ActivityInfo info:targets)if(info.name.toLowerCase(Locale.ROOT).contains(query)
                        ||titles.get(info.name).toLowerCase(Locale.ROOT).contains(query))visible.add(info);
                adapter.notifyDataSetChanged();
            }
        });
        AlertDialog dialog=new AlertDialog.Builder(host).setTitle(app.label).setView(body)
                .setPositiveButton("Open app",(d,w)->save.accept(normal))
                .setNegativeButton("Cancel",null).create();
        list.setOnItemClickListener((parent,row,index,id)->{
            AppCatalog.Entry picked=new AppCatalog.Entry(app.label,app.pkg,visible.get(index).name);
            if(resolve(host,picked)==null){Toast.makeText(host,"Activity unavailable",Toast.LENGTH_SHORT).show();return;}
            dialog.dismiss();
            save.accept(picked);
        });
        dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);
        host.showEditor(dialog);
    }
}
