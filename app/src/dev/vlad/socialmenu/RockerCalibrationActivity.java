package dev.vlad.socialmenu;

import android.app.Activity;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.*;

/** Fine adjustment is local to the physical panel currently in use. */
public final class RockerCalibrationActivity extends Activity {
    private final TriggerPulse preview = new TriggerPulse();
    private RockerMap map;
    private SeekBar slider;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        map = new RockerMap(this);
        int padding = Math.round(24 * getResources().getDisplayMetrics().density);
        LinearLayout controls = new LinearLayout(this);
        controls.setOrientation(LinearLayout.VERTICAL);
        controls.setGravity(Gravity.CENTER_VERTICAL);
        controls.setPadding(padding,padding,padding,padding);
        TextView title = new TextView(this);
        title.setText(R.string.align_rocker);
        title.setTextSize(24);
        controls.addView(title);
        TextView instructions = new TextView(this);
        instructions.setText(R.string.rocker_instructions);
        controls.addView(instructions);
        slider = new SeekBar(this);
        slider.setMax(1000);
        int initial = Math.round(map.position() * 1000);
        if (state != null && map.profile.equals(state.getString("panel"))) initial = state.getInt("progress",initial);
        slider.setProgress(initial);
        slider.setContentDescription(getString(R.string.marker_position));
        controls.addView(slider,new LinearLayout.LayoutParams(-1,2*padding));
        slider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar bar,int value,boolean user){updateMarker();}
            public void onStartTrackingTouch(SeekBar bar){}
            public void onStopTrackingTouch(SeekBar bar){}
        });
        Button save = new Button(this);
        save.setText(R.string.save_marker_position);
        save.setOnClickListener(v->{map.save(slider.getProgress()/1000f);finish();});
        controls.addView(save);
        Button reset = new Button(this);
        reset.setText(R.string.use_device_layout);
        reset.setOnClickListener(v->slider.setProgress(Math.round(map.suggested*1000)));
        controls.addView(reset);
        ScrollView scroll=new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setOnApplyWindowInsetsListener((v,insets)->{
            android.graphics.Insets safe=insets.getInsetsIgnoringVisibility(PanelBackdrop.SAFE_AREA);
            v.setPadding(safe.left,safe.top,safe.right,safe.bottom);return insets;
        });
        scroll.addView(controls);
        setContentView(scroll);
    }

    private void updateMarker() {
        if(hasWindowFocus() && !isFinishing())preview.preview(getWindow(),slider.getProgress()/1000f);
    }
    @Override public void onWindowFocusChanged(boolean focused){
        super.onWindowFocusChanged(focused);
        if(focused)updateMarker();else preview.clear();
    }
    @Override protected void onStop(){preview.clear();super.onStop();}
    @Override protected void onSaveInstanceState(Bundle out){
        super.onSaveInstanceState(out);out.putString("panel",map.profile);out.putInt("progress",slider.getProgress());
    }
}
