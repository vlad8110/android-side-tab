package dev.vlad.socialmenu;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.Uri;
import android.util.JsonReader;
import android.util.JsonToken;
import android.util.JsonWriter;
import java.io.*;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** Versioned, allowlisted settings only. Never enumerate files or accept preference paths. */
final class SettingsBackup {
    private static final String VERSION = "side-tab-settings";
    private static final int LIMIT = 1024 * 1024;
    private static final Map<String,List<String>> KEYS = new LinkedHashMap<>();
    static {
        List<String> folders = ShortcutOrder.groups(null);
        KEYS.put("card-names", folders);
        KEYS.put("card-apps", folders);
        KEYS.put("folder-icons", folders);
        KEYS.put("favorite-apps", Arrays.asList("slot-0", "slot-1", "slot-2", "slot-3"));
        KEYS.put("group-order", Collections.singletonList("ids"));
        KEYS.put("appearance", Arrays.asList("solid-dark", "match-wallpaper", "monochrome", "keep-app-visible", EdgeTabService.ALERTS_FIRST, TabletAppearance.E_INK));
        KEYS.put("edge-tab", Collections.singletonList("position"));
    }
    private final Map<String,Map<String,Object>> sections = new LinkedHashMap<>();

    private static boolean folderSection(String section) {
        return section.equals("card-names") || section.equals("folder-icons") || section.equals("card-apps");
    }

    private static SettingsBackup capture(Context app) {
        WallpaperSource.mode(app); // Repair conflicting legacy settings before export or rollback.
        SettingsBackup backup = new SettingsBackup();
        List<String> folders=ShortcutOrder.groups(app.getSharedPreferences("group-order",0).getString("ids",null));
        KEYS.forEach((section, keys) -> {
            Map<String,?> saved = app.getSharedPreferences(section, 0).getAll();
            Map<String,Object> values = new LinkedHashMap<>();
            for (String key : folderSection(section) ? folders : keys) values.put(key, saved.get(key));
            backup.sections.put(section, values);
        });
        return backup;
    }

    static void export(Context app, Uri uri) throws IOException {
        StringWriter text = new StringWriter();
        try (JsonWriter writer = new JsonWriter(text)) {
            writer.setIndent("  ");
            writer.beginObject().name(VERSION).value(5);
            for (Map.Entry<String,Map<String,Object>> section : capture(app).sections.entrySet()) {
                writer.name(section.getKey()).beginObject();
                for (Map.Entry<String,Object> item : section.getValue().entrySet()) {
                    writer.name(item.getKey());
                    Object value = item.getValue();
                    if (value == null) writer.nullValue();
                    else if (value instanceof Boolean) writer.value((Boolean)value);
                    else if (value instanceof Number) writer.value((Number)value);
                    else writer.value((String)value);
                }
                writer.endObject();
            }
            writer.endObject();
        }
        byte[] data = text.toString().getBytes(StandardCharsets.UTF_8);
        require(data.length <= LIMIT);
        parse(data); // Never report success for a file we cannot restore.
        try (OutputStream out = app.getContentResolver().openOutputStream(uri,"wt")) {
            require(out != null);
            out.write(data);
        }
    }

    static SettingsBackup read(Context app, Uri uri) throws IOException {
        try (InputStream in = app.getContentResolver().openInputStream(uri)) {
            require(in != null);
            ByteArrayOutputStream data = new ByteArrayOutputStream();
            byte[] buffer = new byte[8192];
            for (int n; (n = in.read(buffer)) != -1;) {
                require(data.size() + n <= LIMIT);
                data.write(buffer, 0, n);
            }
            return parse(data.toByteArray());
        }
    }

    private static SettingsBackup parse(byte[] bytes) throws IOException {
        String text = StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(bytes)).toString();
        SettingsBackup backup = new SettingsBackup();
        int version = 0;
        try (JsonReader reader = new JsonReader(new StringReader(text))) {
            reader.beginObject();
            while (reader.hasNext()) {
                String section = reader.nextName();
                if (VERSION.equals(section)) {
                    require(version == 0 && reader.peek() == JsonToken.NUMBER);
                    version = reader.nextInt();
                    require(version >= 1 && version <= 5);
                    continue;
                }
                List<String> keys = KEYS.get(section);
                require(keys != null && !backup.sections.containsKey(section));
                Map<String,Object> values = new LinkedHashMap<>();
                reader.beginObject();
                while (reader.hasNext()) {
                    String key = reader.nextName();
                    require((keys.contains(key) || (folderSection(section) && ShortcutOrder.custom(key))) && !values.containsKey(key));
                    values.put(key, readValue(reader, section));
                }
                reader.endObject();
                backup.sections.put(section, values);
            }
            reader.endObject();
            require(reader.peek() == JsonToken.END_DOCUMENT && version > 0 && backup.sections.size() == KEYS.size());
        }
        if (version == 1) {
            Map<String,Object> appearance = backup.sections.get("appearance");
            require(!appearance.containsKey("keep-app-visible"));
            appearance.put("keep-app-visible", null); // Older backups get the floating default.
        }
        if (version < 5) {
            Map<String,Object> appearance = backup.sections.get("appearance");
            require(!appearance.containsKey(TabletAppearance.E_INK));
            appearance.put(TabletAppearance.E_INK, null);
        }
        if (version < 4) {
            Map<String,Object> appearance = backup.sections.get("appearance");
            require(!appearance.containsKey(EdgeTabService.ALERTS_FIRST));
            appearance.put(EdgeTabService.ALERTS_FIRST, null);
        }
        List<String> folders = ShortcutOrder.groups((String)backup.sections.get("group-order").get("ids"));
        require(version >= 3 || folders.size()==3);
        for (String section : KEYS.keySet()) {
            List<String> expected=folderSection(section)?folders:KEYS.get(section);
            require(backup.sections.get(section).keySet().equals(new HashSet<>(expected)));
        }
        Map<String,Object> appearance = backup.sections.get("appearance");
        if (Boolean.TRUE.equals(appearance.get("solid-dark")) && Boolean.TRUE.equals(appearance.get("match-wallpaper")))
            appearance.put("match-wallpaper", false);
        return backup;
    }

    private static Object readValue(JsonReader reader, String section) throws IOException {
        if (reader.peek() == JsonToken.NULL) { reader.nextNull(); return null; }
        if ("appearance".equals(section)) return reader.nextBoolean();
        if ("edge-tab".equals(section)) {
            require(reader.peek() == JsonToken.NUMBER);
            double position = reader.nextDouble();
            require(position >= 0 && position <= 1);
            return (float) position;
        }
        require(reader.peek() == JsonToken.STRING);
        String value = reader.nextString();
        require(StandardCharsets.UTF_8.newEncoder().canEncode(value));
        switch (section) {
            case "card-names": require(!value.trim().isEmpty() && value.length() <= 32); break;
            case "group-order": require(String.join(",", ShortcutOrder.groups(value)).equals(value)); break;
            case "card-apps": validateApps(value); break;
            case "folder-icons": require(FolderIcons.isPreset(value) || isPackage(value)); break;
            case "favorite-apps": require(isPackage(value) || ScriptShortcuts.macro(value) != null); break;
            default: throw new IOException();
        }
        return value;
    }

    private static boolean isPackage(String name) {
        return name.length() <= 255 && name.matches("[A-Za-z0-9_]+([.][A-Za-z0-9_]+)*");
    }

    private static void validateApps(String json) throws IOException {
        Set<String> apps = new HashSet<>();
        try (JsonReader reader = new JsonReader(new StringReader(json))) {
            reader.beginArray();
            while (reader.hasNext()) {
                reader.beginObject();
                String pkg = null, label = null;
                while (reader.hasNext()) {
                    String key = reader.nextName();
                    require(reader.peek() == JsonToken.STRING);
                    if ("package".equals(key) && pkg == null) pkg = reader.nextString();
                    else if ("label".equals(key) && label == null) label = reader.nextString();
                    else throw new IOException();
                }
                reader.endObject();
                require(pkg != null && (isPackage(pkg) || ScriptShortcuts.macro(pkg) != null)
                        && apps.add(pkg) && apps.size() <= 1024 && label != null && label.length() <= 512);
            }
            reader.endArray();
            require(reader.peek() == JsonToken.END_DOCUMENT);
        }
    }

    private static void require(boolean valid) throws IOException {
        if (!valid) throw new IOException("Invalid Side Tab settings");
    }

    void restore(Context app) throws IOException {
        SettingsBackup previous = capture(app);
        try { write(app); }
        catch (IOException | RuntimeException failure) {
            previous.write(app);
            throw failure;
        }
    }

    private void write(Context app) throws IOException {
        for (String section : KEYS.keySet()) {
            SharedPreferences prefs=app.getSharedPreferences(section,0);
            SharedPreferences.Editor edit=prefs.edit();
            if(folderSection(section)) {
                for(String key:prefs.getAll().keySet()) {
                    if(ShortcutOrder.custom(key) && !sections.get(section).containsKey(key))edit.remove(key);
                }
            }
            sections.get(section).forEach((key, value) -> {
                if (value == null) edit.remove(key);
                else if (value instanceof Boolean) edit.putBoolean(key, (Boolean)value);
                else if (value instanceof Float) edit.putFloat(key, (Float)value);
                else edit.putString(key, (String)value);
            });
            if (!edit.commit()) throw new IOException("Could not save settings");
        }
    }
}
