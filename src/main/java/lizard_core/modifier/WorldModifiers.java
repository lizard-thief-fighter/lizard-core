package lizard_core.modifier;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.Locale;

public final class WorldModifiers extends SavedData {
    public interface Option {
        String category();

        String id();

        default Component displayName() {
            return Component.translatable("lizard_core.modifier." + category() + "." + id());
        }

        default Component info() {
            return Component.translatable("lizard_core.modifier." + category() + "." + id() + ".info");
        }
    }

    public enum Automation implements Option {
        ARTISAN, TECHNICIAN, MECHANIST;

        public String category() { return "automation"; }

        public String id() { return name().toLowerCase(Locale.ROOT); }
    }

    public enum Villages implements Option {
        LONELY, PACIFIST, BUSTLING;

        public String category() { return "villages"; }

        public String id() { return name().toLowerCase(Locale.ROOT); }
    }

    public enum Difficulty implements Option {
        PEACEFUL(net.minecraft.world.Difficulty.EASY),
        NORMAL(net.minecraft.world.Difficulty.HARD),
        HARDCORE(net.minecraft.world.Difficulty.HARD);

        public final net.minecraft.world.Difficulty vanilla;

        Difficulty(net.minecraft.world.Difficulty vanilla) { this.vanilla = vanilla; }

        public String category() { return "difficulty"; }

        public String id() { return name().toLowerCase(Locale.ROOT); }
    }

    public record Choice(Automation automation, Villages villages, Difficulty difficulty) {
        public static final Choice DEFAULT = new Choice(Automation.MECHANIST, Villages.BUSTLING, Difficulty.NORMAL);
    }

    private static final String FILE = "lizard_core_world_modifiers";

    private static volatile Choice pending;

    private static volatile WorldModifiers active;

    private Automation automation;
    private Villages villages;
    private Difficulty difficulty;

    private WorldModifiers(Choice c) {
        automation = c.automation();
        villages = c.villages();
        difficulty = c.difficulty();
    }

    public static void setPending(Choice choice) { pending = choice; }

    public static void clearPending() { pending = null; }

    public static Villages activeVillages() {
        WorldModifiers m = active;
        return m == null ? Choice.DEFAULT.villages() : m.villages;
    }

    public static WorldModifiers get(MinecraftServer server) {
        return get(server.overworld());
    }

    public static WorldModifiers get(ServerLevel overworld) {
        MinecraftServer server = overworld.getServer();
        WorldModifiers m = overworld.getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(() -> create(server), WorldModifiers::load, null), FILE);
        active = m;
        return m;
    }

    public static void unload() {
        active = null;
        pending = null;
    }

    private static WorldModifiers create(MinecraftServer server) {
        Choice c = pending != null ? pending : Choice.DEFAULT;
        pending = null;

        if (server.isHardcore()) c = new Choice(c.automation(), c.villages(), Difficulty.HARDCORE);
        else if (c.difficulty() == Difficulty.HARDCORE) c = new Choice(c.automation(), c.villages(), Difficulty.NORMAL);
        WorldModifiers m = new WorldModifiers(c);
        server.getWorldData().setDifficulty(m.difficulty.vanilla);
        server.getWorldData().setDifficultyLocked(true);
        m.applyVillageRules(server);
        m.setDirty();
        return m;
    }

    private static WorldModifiers load(CompoundTag tag, HolderLookup.Provider registries) {
        Choice d = Choice.DEFAULT;
        return new WorldModifiers(new Choice(
                parse(Automation.class, tag.getString("automation"), d.automation()),
                parse(Villages.class, tag.getString("villages"), d.villages()),
                parse(Difficulty.class, tag.getString("difficulty"), d.difficulty())));
    }

    private static <E extends Enum<E>> E parse(Class<E> type, String s, E fallback) {
        if (s.equals("redstoner")) s = "technician";
        else if (s.equals("engineer")) s = "mechanist";
        try {
            return Enum.valueOf(type, s.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            return fallback;
        }
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putString("automation", automation.id());
        tag.putString("villages", villages.id());
        tag.putString("difficulty", difficulty.id());
        return tag;
    }

    public Automation automation() { return automation; }

    public Villages villages() { return villages; }

    public Difficulty difficulty() { return difficulty; }

    public void setAutomation(Automation a) { automation = a; setDirty(); }

    public void setVillages(MinecraftServer server, Villages v) {
        villages = v;
        applyVillageRules(server);
        setDirty();
    }

    private void applyVillageRules(MinecraftServer server) {
        GameRules rules = server.getGameRules();
        rules.getRule(GameRules.RULE_DO_TRADER_SPAWNING).set(villages != Villages.LONELY, server);
        rules.getRule(GameRules.RULE_DO_PATROL_SPAWNING).set(villages == Villages.BUSTLING, server);
        rules.getRule(GameRules.RULE_DISABLE_RAIDS).set(villages != Villages.BUSTLING, server);
    }

    public void setDifficulty(MinecraftServer server, Difficulty d) {
        difficulty = d;
        server.setDifficulty(d.vanilla, true);
        setDirty();
    }
}
