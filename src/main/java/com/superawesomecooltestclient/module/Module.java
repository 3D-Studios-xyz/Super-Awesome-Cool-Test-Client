package com.superawesomecooltestclient.module;

public class Module {
	public final String id;
	public final String name;
	public final String description;
	public boolean enabled;

	public Module(String id, String name, String description) {
		this.id = id;
		this.name = name;
		this.description = description;
	}

	/** Override to return true if the module has a settings screen. */
	public boolean hasSettings() {
		return false;
	}
}
