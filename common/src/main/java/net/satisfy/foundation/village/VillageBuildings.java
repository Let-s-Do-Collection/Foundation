package net.satisfy.foundation.village;

import dev.architectury.event.events.common.LifecycleEvent;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public final class VillageBuildings {
    public static final List<String> VILLAGES = List.of("plains", "desert", "savanna", "snowy", "taiga");
    private static final List<Building> BUILDINGS = new CopyOnWriteArrayList<>();
    private static final Map<StructurePoolElement, Building> ELEMENTS = new ConcurrentHashMap<>();

    private VillageBuildings() {
    }

    public record Building(ResourceLocation pool, ResourceLocation template, int weight, int maxPerVillage) {
    }

    public static void init() {
        LifecycleEvent.SERVER_BEFORE_START.register(VillageBuildings::addToPools);
        LifecycleEvent.SERVER_STOPPED.register(server -> ELEMENTS.clear());
    }

    public static Building register(String village, ResourceLocation template, int weight, int maxPerVillage) {
        return register(ResourceLocation.withDefaultNamespace("village/" + village + "/houses"), template, weight, maxPerVillage);
    }

    public static Building register(ResourceLocation pool, ResourceLocation template, int weight, int maxPerVillage) {
        Building building = new Building(pool, template, weight, maxPerVillage);
        BUILDINGS.add(building);
        return building;
    }

    private static void addToPools(MinecraftServer server) {
        Registry<StructureTemplatePool> pools = server.registryAccess().registryOrThrow(Registries.TEMPLATE_POOL);
        for (Building building : BUILDINGS) {
            StructureTemplatePool pool = pools.get(building.pool());
            if (pool == null) {
                continue;
            }
            StructurePoolElement element = StructurePoolElement.single(building.template().toString()).apply(StructureTemplatePool.Projection.RIGID);
            ELEMENTS.put(element, building);
            for (int i = 0; i < building.weight(); i++) {
                pool.templates.add(element);
            }
        }
    }

    public static boolean isBuilding(StructurePiece piece, Building building) {
        return building(piece) == building;
    }

    public static Building building(StructurePiece piece) {
        return piece instanceof PoolElementStructurePiece pooled ? ELEMENTS.get(pooled.getElement()) : null;
    }

    public static boolean isFull(StructurePiece piece, List<StructurePiece> placed) {
        Building building = building(piece);
        if (building == null || building.maxPerVillage() <= 0) {
            return false;
        }
        return placed.stream().filter(other -> building(other) == building).count() >= building.maxPerVillage();
    }
}
