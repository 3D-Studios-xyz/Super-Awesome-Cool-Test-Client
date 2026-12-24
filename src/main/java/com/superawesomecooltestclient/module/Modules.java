package com.superawesomecooltestclient.module;

import java.util.List;

public final class Modules {
	public static final HighlighterModule HIGHLIGHTER = new HighlighterModule();
	public static final NpcSwingModule NPC_SWING = new NpcSwingModule();

	// Add new modules here and they show up in the GUI and get saved automatically.
	public static final List<Module> ALL = List.of(HIGHLIGHTER, NPC_SWING);

	private Modules() {}
}
