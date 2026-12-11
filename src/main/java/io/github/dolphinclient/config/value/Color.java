/*
 * Copyright © 2026 DSNS <dominic@seung.dev>
 *
 * This file is part of DolphinClient.
 *
 * This program is free software; you can redistribute it and/or
 * modify it under the terms of the GNU Lesser General Public
 * License as published by the Free Software Foundation; either
 * version 3 of the License, or (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
 * Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with this program; if not, write to the Free Software Foundation,
 * Inc., 51 Franklin Street, Fifth Floor, Boston, MA  02110-1301, USA.
 *
 * For more information, see the LICENSE file.
 */

package io.github.dolphinclient.config.value;

import java.util.Locale;
import java.util.Objects;

import lombok.Getter;

public final class Color {
	@Getter private int red;
	@Getter private int green;
	@Getter private int blue;
	@Getter private int alpha;
	@Getter private boolean chroma;
	@Getter private float chromaSpeed = 1;
	private boolean frozen;

	public Color(int argb) {
		this(argb >>> 16 & 255, argb >>> 8 & 255, argb & 255, argb >>> 24);
	}

	public Color(int red, int green, int blue) {
		this(red, green, blue, 255);
	}

	public Color(int red, int green, int blue, int alpha) {
		this.red = red;
		this.green = green;
		this.blue = blue;
		this.alpha = alpha;
	}

	public static Color parse(String text) {
		String[] parts = text.split(";", -1);
		String hex = parts[0];
		boolean hexPrefix = hex.startsWith("#") || hex.startsWith("0x");
		if (!hexPrefix && parts.length == 1) {
			try {
				return new Color(Integer.parseInt(hex));
			} catch (NumberFormatException ignored) {
				// Accept unprefixed hexadecimal values too.
			}
		}
		if (hexPrefix) hex = hex.substring(hex.startsWith("#") ? 1 : 2);
		if (hex.length() == 6) hex = "FF" + hex;
		if (hex.length() != 8 || (parts.length != 1 && parts.length != 3)) {
			throw new IllegalArgumentException("Invalid color");
		}
		Color color = new Color(Integer.parseUnsignedInt(hex, 16));
		if (parts.length == 3) {
			color.setChroma(Boolean.parseBoolean(parts[1]));
			color.setChromaSpeed(Float.parseFloat(parts[2]));
		}
		return color;
	}

	private int argb() {
		return (alpha & 255) << 24 | (red & 255) << 16 | (green & 255) << 8 | blue & 255;
	}

	public int toInt() {
		return get().argb();
	}

	public Color get() {
		if (!chroma) return this;
		float[] hsb = java.awt.Color.RGBtoHSB(red, green, blue, null);
		double turns = System.nanoTime() * 1.256637e-10 * chromaSpeed;
		int rgb = java.awt.Color.HSBtoRGB(hsb[0] + (float) (turns % 1), hsb[1], hsb[2]);
		return new Color(alpha << 24 | rgb & 0xFFFFFF);
	}

	public Color withAlpha(int alpha) {
		Color copy = mutable();
		copy.setAlpha(alpha);
		return copy;
	}

	public Color withBrightness(float brightness) {
		float[] hsb = java.awt.Color.RGBtoHSB(red, green, blue, null);
		Color copy = mutable();
		int rgb = java.awt.Color.HSBtoRGB(hsb[0], hsb[1], brightness);
		copy.red = rgb >> 16 & 255;
		copy.green = rgb >> 8 & 255;
		copy.blue = rgb & 255;
		return copy;
	}

	public Color mutable() {
		Color copy = new Color(red, green, blue, alpha);
		copy.chroma = chroma;
		copy.chromaSpeed = chromaSpeed;
		return copy;
	}

	public Color immutable() {
		Color copy = mutable();
		copy.frozen = true;
		return copy;
	}

	private void checkMutable() {
		if (frozen) throw new UnsupportedOperationException("Immutable color");
	}

	public void setRed(int red) {
		checkMutable();
		this.red = red;
	}

	public void setGreen(int green) {
		checkMutable();
		this.green = green;
	}

	public void setBlue(int blue) {
		checkMutable();
		this.blue = blue;
	}

	public void setAlpha(int alpha) {
		checkMutable();
		this.alpha = alpha;
	}

	public void setChroma(boolean chroma) {
		checkMutable();
		this.chroma = chroma;
	}

	public void setChromaSpeed(float speed) {
		checkMutable();
		if (!Float.isFinite(speed)) throw new IllegalArgumentException("Invalid chroma speed");
		chromaSpeed = speed;
	}

	@Override
	public String toString() {
		return String.format(Locale.ROOT, "#%08X;%s;%s", argb(), chroma, chromaSpeed);
	}

	@Override
	public boolean equals(Object other) {
		return other instanceof Color color && argb() == color.argb()
			&& chroma == color.chroma && Float.compare(chromaSpeed, color.chromaSpeed) == 0;
	}

	@Override
	public int hashCode() {
		return Objects.hash(argb(), chroma, chromaSpeed);
	}
}
