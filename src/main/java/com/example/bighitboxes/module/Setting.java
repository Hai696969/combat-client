package com.example.bighitboxes.module;

/** A single toggle or number option belonging to a module. */
public class Setting {
	public final String name;
	public final boolean isBool;
	public final double min;
	public final double max;

	private boolean b;
	private double n;

	private Setting(String name, boolean isBool, boolean b, double n, double min, double max) {
		this.name = name;
		this.isBool = isBool;
		this.b = b;
		this.n = n;
		this.min = min;
		this.max = max;
	}

	public static Setting bool(String name, boolean def) {
		return new Setting(name, true, def, 0, 0, 0);
	}

	public static Setting num(String name, double def, double min, double max) {
		return new Setting(name, false, false, def, min, max);
	}

	public boolean getBool() {
		return b;
	}

	public double getNum() {
		return n;
	}

	public void setBool(boolean v) {
		this.b = v;
	}

	public void setNum(double v) {
		this.n = Math.max(min, Math.min(max, v));
	}
}
