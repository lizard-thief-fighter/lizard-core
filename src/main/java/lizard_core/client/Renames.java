package lizard_core.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import lizard_core.FeatureConfig;
import lizard_core.Features;

public final class Renames {
    private record Rule(String token, List<String> excludes, String from, String to) {}

    private Renames() {}

    private static List<Rule> rules() {
        List<Rule> out = new ArrayList<>();
        if (Features.on("adzes")) {
            out.add(new Rule("_hoe", List.of(), "Hoe", "Adze"));
            out.add(new Rule("=subtitles.item.hoe.till", List.of(), "Hoe", "Adze"));
        }
        if (!Features.on("renames")) return out;
        for (String line : FeatureConfig.RENAME_RULES.get()) {
            String[] p = line.split("\\|", -1);
            if (p.length != 3 || p[0].isBlank() || p[1].isEmpty()) continue;
            String[] t = p[0].trim().split("!");
            if (t[0].startsWith("=")) {
                out.add(new Rule(t[0], List.of(), p[1], p[2]));
                continue;
            }
            List<String> excludes = new ArrayList<>();
            for (int i = 1; i < t.length; i++) if (!t[i].isBlank()) excludes.add("_" + t[i].trim());
            out.add(new Rule("_" + t[0], excludes, p[1], p[2]));
        }
        return out;
    }

    public static Map<String, String> apply(Map<String, String> lang) {
        if (Features.on("smithing_table_cleanup") && lang.containsKey("container.upgrade")) lang.put("container.upgrade", "Smithing");
        List<Rule> rules = rules();
        if (rules.isEmpty()) return lang;
        for (Rule r : rules) {
            if (!r.token().startsWith("=")) continue;
            String v = lang.get(r.token().substring(1));
            if (v != null) lang.put(r.token().substring(1), v.replace(r.from(), r.to()));
        }
        for (Map.Entry<String, String> e : lang.entrySet()) {
            String key = e.getKey();
            if (!key.startsWith("block.") && !key.startsWith("item.") && !key.startsWith("entity.") && !key.startsWith("tag.")) continue;
            String[] parts = key.split("\\.", 3);
            if (parts.length < 3) continue;
            String body = "_" + parts[2].replace('.', '_') + "_";
            String value = e.getValue();
            for (Rule r : rules) {
                if (r.token().startsWith("=") || !body.contains(r.token())) continue;
                if (r.excludes().stream().anyMatch(body::contains)) continue;
                value = value.replace(r.from(), r.to());
            }
            if (!value.equals(e.getValue())) e.setValue(value);
        }
        return lang;
    }
}
