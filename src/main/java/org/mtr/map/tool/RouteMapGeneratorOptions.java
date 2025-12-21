package org.mtr.map.tool;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public final class RouteMapGeneratorOptions {

	@Builder.Default
	private boolean vertical = true;
}
