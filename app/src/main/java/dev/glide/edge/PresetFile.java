package dev.glide.edge;

import android.util.JsonReader;
import android.util.JsonToken;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

import static dev.glide.edge.Look.*;

/** A portable file contains only named presets. Android access and live levels stay local. */
final class PresetFile {
    static final String MIME = "application/json";
    static final int NAME_LIMIT = 48;
    private static final int BYTE_LIMIT = 1024 * 1024;
    private static final int COUNT_LIMIT = 500;
    private static final String FORMAT = "glide-presets";
    private static final int VERSION = 1;

    static byte[] encode(Map<String, ?> saved) throws JSONException, IOException {
        if (saved.isEmpty()) throw new IOException("No saved presets");
        if (saved.size() > COUNT_LIMIT) throw new IOException("Too many presets");
        JSONObject presets = new JSONObject();
        for (String name : new TreeSet<>(saved.keySet())) {
            presets.put(name, new JSONObject((String) saved.get(name)));
        }
        JSONObject root = new JSONObject().put("format", FORMAT).put("version", VERSION)
                .put("presets", presets);
        byte[] bytes = root.toString(2).getBytes(StandardCharsets.UTF_8);
        // Require every exported file to pass the same checks as a received file.
        decode(new ByteArrayInputStream(bytes));
        return bytes;
    }

    static Map<String, String> decode(InputStream input) throws IOException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        byte[] block = new byte[8192];
        int count;
        while ((count = input.read(block)) != -1) {
            if (buffer.size() + count > BYTE_LIMIT) throw new IOException("File too large");
            buffer.write(block, 0, count);
        }
        Map<String, String> presets = new LinkedHashMap<>();
        Set<String> fields = new HashSet<>();
        try (JsonReader reader = new JsonReader(new InputStreamReader(
                new ByteArrayInputStream(buffer.toByteArray()), StandardCharsets.UTF_8.newDecoder()))) {
            reader.beginObject();
            while (reader.hasNext()) {
                String field = reader.nextName();
                require(fields.add(field));
                switch (field) {
                    case "format" -> require(FORMAT.equals(reader.nextString()));
                    case "version" -> require(integer(reader) == VERSION);
                    case "presets" -> {
                        reader.beginObject();
                        while (reader.hasNext()) {
                            String name = reader.nextName();
                            require(validName(name) && !presets.containsKey(name) && presets.size() < COUNT_LIMIT);
                            presets.put(name, new JSONObject(readSettings(reader)).toString());
                        }
                        reader.endObject();
                    }
                    default -> throw new IOException("Unknown file format");
                }
            }
            reader.endObject();
            require(fields.size() == 3 && !presets.isEmpty() && reader.peek() == JsonToken.END_DOCUMENT);
        } catch (IllegalStateException | IllegalArgumentException e) {
            throw new IOException("Invalid preset file", e);
        }
        return presets;
    }

    private static void require(boolean valid) throws IOException {
        if (!valid) throw new IOException("Unsupported preset data");
    }

    static boolean validName(String name) {
        if (name.isBlank() || name.length() > NAME_LIMIT || !name.equals(name.trim())) return false;
        return name.codePoints().noneMatch(cp -> Character.isISOControl(cp)
                || Character.getType(cp) == Character.SURROGATE
                || (cp >= 0x202a && cp <= 0x202e) || (cp >= 0x2066 && cp <= 0x2069));
    }

    private static int integer(JsonReader reader) throws IOException {
        require(reader.peek() == JsonToken.NUMBER);
        return Integer.parseInt(reader.nextString());
    }

    private static Map<String, Object> readSettings(JsonReader reader) throws IOException {
        Map<String, Object> settings = new TreeMap<>();
        reader.beginObject();
        while (reader.hasNext()) {
            String key = reader.nextName();
            require(!settings.containsKey(key));
            switch (key) {
                case DAY, FOLLOW_SYSTEM, HAPTICS, TRANSFER, NUMBERS, AUDIO, DISPLAY, MUTE, PLAY, SKIP, PIN, EdgeService.RIGHT -> {
                    require(reader.peek() == JsonToken.BOOLEAN);
                    settings.put(key, reader.nextBoolean());
                }
                default -> {
                    int value = integer(reader);
                    require(inRange(key, value));
                    settings.put(key, value);
                }
            }
        }
        reader.endObject();
        require(!Boolean.FALSE.equals(settings.get(AUDIO)) || !Boolean.FALSE.equals(settings.get(DISPLAY)));
        return settings;
    }

    private static boolean inRange(String key, int value) {
        if (value >>> 24 == 255) return switch(key) {
            case BACK, KEY, PAINT, VOLUME_INK, LIGHT_INK -> true;
            default -> false;
        };
        if (value < 0) return false;
        return switch (key) {
            case STYLE -> value < STYLES.length;
            case PALETTE -> value < COLORS.length;
            case CASE -> value < CASES.length;
            case BACK, KEY, PAINT -> value < PAINTS.length;
            case BUTTON -> value < BUTTONS.length;
            case KEY_SCALE -> value>=MIN_BUTTON && value<=MAX_BUTTON;
            case POSITION, "previousSize" -> value <= 2;
            case TOP, BOTTOM -> value < SWIPES.length;
            case SIZE -> value <= CUSTOM;
            case LENGTH -> value < HANDLE.length;
            case SCALE -> value >= MIN_SCALE && value <= MAX_SCALE;
            case SPEED -> value >= 50 && value <= 200;
            case ALPHA -> value >= 15 && value <= 100;
            case RAIL_ALPHA -> value >= 10 && value <= 100;
            case EdgeService.OPACITY -> value >= 12 && value <= 100;
            case EdgeService.TIME -> value == 2 || value == 3 || value == 5;
            case SHELL, EdgeService.HEIGHT, "landHeight", "widePanelX", "widePanelY",
                    "tallPanelX", "tallPanelY" -> value <= 100;
            default -> false;
        };
    }

    record ImportPlan(Map<String, String> additions, int duplicates, int renamed) {}

    static ImportPlan plan(Map<String, ?> existing, Map<String, String> incoming) throws JSONException {
        Map<String, String> additions = new LinkedHashMap<>();
        int duplicates = 0, renamed = 0;
        for (var entry : incoming.entrySet()) {
            String name = entry.getKey();
            String target = name;
            int copy = 1;
            while (existing.containsKey(target) || additions.containsKey(target)) {
                Object saved = existing.containsKey(target) ? existing.get(target) : additions.get(target);
                if (sameSettings((String) saved, entry.getValue())) break;
                String suffix = " (" + (++copy) + ")";
                int end = Math.min(name.length(), NAME_LIMIT - suffix.length());
                if (Character.isHighSurrogate(name.charAt(end - 1))) end--;
                target = name.substring(0, end).trim() + suffix;
            }
            if (existing.containsKey(target) || additions.containsKey(target)) {
                duplicates++;
            } else {
                if (!target.equals(name)) renamed++;
                additions.put(target, entry.getValue());
            }
        }
        return new ImportPlan(additions, duplicates, renamed);
    }

    private static boolean sameSettings(String saved, String received) throws JSONException {
        JSONObject a = new JSONObject(saved);
        JSONObject b = new JSONObject(received);
        if (a.length() != b.length()) return false;
        for (Iterator<String> keys = a.keys(); keys.hasNext();) {
            String key = keys.next();
            if (!Objects.equals(a.opt(key), b.opt(key))) return false;
        }
        return true;
    }
}
