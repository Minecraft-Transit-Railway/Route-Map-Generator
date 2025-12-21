package org.mtr.map.data.intermediate;

import it.unimi.dsi.fastutil.ints.IntArraySet;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongArraySet;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;

import javax.annotation.Nullable;

public final class RouteGroup {

	private final LongArrayList stationIds;
	private final IntArraySet routeColors;
	private final LongArraySet tempRouteIds;
	private final ObjectArrayList<RouteGroup> nextRouteGroups;

	public RouteGroup(long stationId1, long stationId2, int routeColor, long tempRouteId) {
		stationIds = LongArrayList.of(stationId1, stationId2);
		routeColors = IntArraySet.of(routeColor);
		tempRouteIds = LongArraySet.of(tempRouteId);
		nextRouteGroups = new ObjectArrayList<>();
	}

	@Nullable
	public RouteGroup getOverlapping(long stationId1, long stationId2) {
		if (stationIds.size() == 2 && stationIds.contains(stationId1) && stationIds.contains(stationId2)) {
			return this;
		}

		for (final RouteGroup nextRouteGroup : nextRouteGroups) {
			final RouteGroup routeGroup = nextRouteGroup.getOverlapping(stationId1, stationId2);
			if (routeGroup != null) {
				return routeGroup;
			}
		}

		return null;
	}

	@Nullable
	public RouteGroup getContaining(long stationId, long tempRouteId) {
		if (stationIds.size() == 2 && stationIds.contains(stationId) && tempRouteIds.contains(tempRouteId)) {
			return this;
		}

		for (final RouteGroup nextRouteGroup : nextRouteGroups) {
			final RouteGroup routeGroup = nextRouteGroup.getContaining(stationId, tempRouteId);
			if (routeGroup != null) {
				return routeGroup;
			}
		}

		return null;
	}

	public void addRoute(int color, long tempRouteId) {
		routeColors.add(color);
		tempRouteIds.add(tempRouteId);
	}

	public void addNextRouteGroup(RouteGroup nextRouteGroup) {
		nextRouteGroups.add(nextRouteGroup);
	}

	public void merge() {
		if (nextRouteGroups.size() == 1) {
			final RouteGroup nextRouteGroup = nextRouteGroups.getFirst();
			if (nextRouteGroup.routeColors.equals(routeColors) && nextRouteGroup.tempRouteIds.equals(tempRouteIds)) {
				nextRouteGroups.clear();
				nextRouteGroups.addAll(nextRouteGroup.nextRouteGroups);
			}
		}
		nextRouteGroups.forEach(RouteGroup::merge);
	}
}
