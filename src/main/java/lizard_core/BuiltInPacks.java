package lizard_core;

import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.repository.BuiltInPackSource;
import net.minecraft.server.packs.repository.KnownPack;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import net.neoforged.neoforgespi.language.IModInfo;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

public final class BuiltInPacks {
    private BuiltInPacks() {}

    public static void register(AddPackFindersEvent event) {
        if (!Features.on("espresso_packs")) return;
        IModInfo info = ModList.get().getModContainerById(LizardCore.MOD_ID).orElseThrow().getModInfo();
        if (event.getPackType() == PackType.SERVER_DATA) {
            Path root = info.getOwningFile().getFile().findResource("datapacks");
            for (String name : list(root)) add(event, info, "datapacks/" + name, Component.literal("Espresso: " + name), PackType.SERVER_DATA);
        } else {
            add(event, info, "resourcepacks/espresso", Component.literal("Espresso"), PackType.CLIENT_RESOURCES);
        }
    }

    private static List<String> list(Path root) {
        try (Stream<Path> s = Files.list(root)) {
            return s.filter(Files::isDirectory).map(p -> p.getFileName().toString().replace("/", "")).sorted().toList();
        } catch (IOException e) {
            throw new RuntimeException("lizard_core: cant list built-in datapacks", e);
        }
    }

    private static void add(AddPackFindersEvent event, IModInfo info, String path, Component title, PackType type) {
        Path resources = info.getOwningFile().getFile().findResource(path);
        String id = "mod/" + LizardCore.MOD_ID + ":" + path;
        Pack pack = Pack.readMetaAndCreate(
                new PackLocationInfo(id, title, PackSource.BUILT_IN, Optional.of(new KnownPack("neoforge", id, info.getVersion().toString()))),
                BuiltInPackSource.fromName(p -> new PathPackResources(p, resources)),
                type,
                new PackSelectionConfig(false, Pack.Position.TOP, false));
        if (pack != null) event.addRepositorySource(c -> c.accept(pack));
    }
}
