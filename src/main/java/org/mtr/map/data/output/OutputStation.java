package org.mtr.map.data.output;

public record OutputStation(long stationId, boolean inactive, double blobX, double blobZ, int blobWidth, int blobHeight, TextAlignment textAlignment) {
}
