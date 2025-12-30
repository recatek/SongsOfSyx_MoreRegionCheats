package com.github.recatek.more_region_cheats;


import lombok.NoArgsConstructor;
import script.SCRIPT;
import util.info.INFO;

@NoArgsConstructor
@SuppressWarnings("unused") // used by the game via reflection
public final class MainScript implements SCRIPT {
	private final INFO info = new INFO(
			"More Region Cheats",
			"Adds additional buttons to the dev menu for editing regions (moisture, area, prospects, etc.).");

	@Override
	public CharSequence name() {
		return info.name;
	}

	@Override
	public CharSequence desc() {
		return info.desc;
	}

	@Override
	public boolean isSelectable() {
		return SCRIPT.super.isSelectable();
	}

	@Override
	public boolean forceInit() {
		return SCRIPT.super.forceInit();
	}

	@Override
	public SCRIPT_INSTANCE createInstance() {
		return new InstanceScript();
	}
}