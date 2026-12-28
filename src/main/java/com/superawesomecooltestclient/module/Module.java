package com.superawesomecooltestclient.module;

public class Module {
	public final String id;
	public final String name;
	public boolean enabled;

	public Module(String id, String name) {
		this.id = id;
		this.name = name;
	}

	/** Override to return true if the module has a settings screen. */
	public boolean hasSettings() {
		return false;
	}
}
