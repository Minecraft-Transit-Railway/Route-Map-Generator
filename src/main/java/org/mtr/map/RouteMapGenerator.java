package org.mtr.map;

import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectArraySet;
import it.unimi.dsi.fastutil.objects.ObjectCollection;
import it.unimi.dsi.fastutil.objects.ObjectObjectImmutablePair;
import org.mtr.map.data.input.InputRoute;
import org.mtr.map.data.input.InputStation;
import org.mtr.map.data.intermediate.RouteGroup;
import org.mtr.map.tool.RouteMapGeneratorOptions;

import javax.annotation.Nullable;
import java.util.Random;
import java.util.function.Function;

public final class RouteMapGenerator {

	private final Long2ObjectOpenHashMap<InputStation> inputStationIdMap = new Long2ObjectOpenHashMap<>();
	private final Int2ObjectOpenHashMap<ObjectArrayList<InputRoute>> inputRouteColorMap = new Int2ObjectOpenHashMap<>();

	public void addStation(InputStation inputStation) {
		inputStationIdMap.put(inputStation.stationId(), inputStation);
	}

	public boolean addRoute(InputRoute inputRoute) {
		if (!inputRoute.stationIds().isEmpty() && inputRoute.stationIds().longStream().allMatch(inputStationIdMap::containsKey)) {
			inputRouteColorMap.computeIfAbsent(inputRoute.color(), key -> new ObjectArrayList<>()).add(inputRoute);
			return true;
		} else {
			return false;
		}
	}

	public ObjectObjectImmutablePair<ObjectArraySet<InputStation>, ObjectArraySet<InputRoute>> generate(long currentStationId, RouteMapGeneratorOptions routeMapGeneratorOptions) {
		final Int2ObjectOpenHashMap<RouteGroup> startingRouteGroups = new Int2ObjectOpenHashMap<>();

		for (final ObjectArrayList<InputRoute> inputRoutes : inputRouteColorMap.values()) {
			for (final InputRoute inputRoute : inputRoutes) {
				final long tempRouteId = new Random().nextLong();

				for (int i = 1; i < inputRoute.stationIds().size(); i++) {
					final long stationId1 = inputRoute.stationIds().getLong(i - 1);
					final long stationId2 = inputRoute.stationIds().getLong(i);
					final ObjectArrayList<RouteGroup> previousRouteGroups = findAll(startingRouteGroups.values(), routeGroup -> routeGroup.getContaining(stationId1, tempRouteId));
					final RouteGroup overlappingRouteGroup = findFirst(startingRouteGroups.values(), routeGroup -> routeGroup.getOverlapping(stationId1, stationId2)); // TODO backwards connections?
					final RouteGroup newRouteGroup;

					if (overlappingRouteGroup != null) {
						overlappingRouteGroup.addRoute(inputRoute.color(), tempRouteId);
						newRouteGroup = overlappingRouteGroup;
					} else {
						newRouteGroup = new RouteGroup(stationId1, stationId2, inputRoute.color(), tempRouteId);
					}

					previousRouteGroups.forEach(previousRouteGroup -> previousRouteGroup.addNextRouteGroup(newRouteGroup));
					startingRouteGroups.putIfAbsent(inputRoute.color(), newRouteGroup);
				}
			}
		}

		return new ObjectObjectImmutablePair<>(null, null); // TODO
	}

	@Nullable
	private static RouteGroup findFirst(ObjectCollection<RouteGroup> routeGroups, Function<RouteGroup, RouteGroup> function) {
		for (final RouteGroup routeGroup : routeGroups) {
			final RouteGroup newRouteGroup = function.apply(routeGroup);
			if (newRouteGroup != null) {
				return newRouteGroup;
			}
		}
		return null;
	}

	private static ObjectArrayList<RouteGroup> findAll(ObjectCollection<RouteGroup> routeGroups, Function<RouteGroup, RouteGroup> function) {
		final ObjectArrayList<RouteGroup> newRouteGroups = new ObjectArrayList<>();
		for (final RouteGroup routeGroup : routeGroups) {
			final RouteGroup newRouteGroup = function.apply(routeGroup);
			if (newRouteGroup != null) {
				newRouteGroups.add(newRouteGroup);
			}
		}
		return newRouteGroups;
	}
}
