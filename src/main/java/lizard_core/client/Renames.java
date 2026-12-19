package lizard_core.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import lizard_core.FeatureConfig;
import lizard_core.Features;

public final class Renames {
    private record Rule(String token, String from, String to) {}

    private Renames() {}

    private static List<Rule> rules() {
        List<Rule> out = new ArrayList<>();
        for (String line : FeatureConfig.RENAME_RULES.get()) {
            String[] p = line.split("\\|", -1);
            if (p.length == 3 && !p[0].isBlank() && !p[1].isEmpty()) out.add(new Rule("_" + p[0].trim(), p[1], p[2]));
        }
        return out;
    }

    public static Map<String, String> apply(Map<String, String> lang) {
        if (!Features.on("renames")) return lang;
        List<Rule> rules = rules();
        if (rules.isEmpty()) return lang;
        for (Map.Entry<String, String> e : lang.entrySet()) {
            String key = e.getKey();
            if (!key.startsWith("block.") && !key.startsWith("item.") && !key.startsWith("entity.") && !key.startsWith("tag.")) continue;
            String[] parts = key.split("\\.", 3);
            if (parts.length < 3) continue;
            String body = "_" + parts[2].replace('.', '_') + "_";
            String value = e.getValue();
            for (Rule r : rules) if (body.contains(r.token())) value = value.replace(r.from(), r.to());
            if (!value.equals(e.getValue())) e.setValue(value);
        }
        return lang;
    }
}
