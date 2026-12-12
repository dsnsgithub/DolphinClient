/*
 * Copyright © 2024 moehreag <moehreag@gmail.com> & Contributors
 * Copyright © 2026 DSNS <dominic@seung.dev>
 *
 * This file is part of DolphinClient, a fork of AxolotlClient.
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

package io.github.dolphinclient.util;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

import io.github.dolphinclient.DolphinClient;
import io.github.dolphinclient.config.value.Color;
import io.github.dolphinclient.modules.hud.util.Rectangle;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.HitResult;
import org.lwjgl.opengl.GL11;

/**
 * This implementation of Hud modules is based on KronHUD.
 * <a href="https://github.com/DarkKronicle/KronHUD">Github Link.</a>
 *
 * <p>License: GPL-3.0</p>
 */

public class DrawUtil extends GuiElement {

	public static void fillRect(Rectangle rectangle, Color color) {
		fillRect(rectangle.x, rectangle.y, rectangle.width, rectangle.height, color.toInt());
	}

	public static void fillRect(int x, int y, int width, int height, int color) {
		GuiElement.fill(x, y, x + width, y + height, color);
	}

	public static void outlineRect(Rectangle rectangle, Color color) {
		outlineRect(rectangle.x, rectangle.y, rectangle.width, rectangle.height, color.toInt());
	}

	public static void outlineRect(int x, int y, int width, int height, int color) {
		fillRect(x, y, 1, height - 1, color);
		fillRect(x + width - 1, y + 1, 1, height - 1, color);
		fillRect(x + 1, y, width - 1, 1, color);
		fillRect(x, y + height - 1, width - 1, 1, color);
	}

	// ------------------------------------------------------------------
	// Rounded primitives
	// ------------------------------------------------------------------

	private static final int ROUND_SEGMENTS = 8;

	public static void fillRoundedRect(int x0, int y0, int x1, int y1, int color, float rounding) {
		fillRoundedRect(x0, y0, x1, y1, color, rounding, rounding, rounding, rounding);
	}

	public static void fillRoundedRect(int x0, int y0, int x1, int y1, int color, float roundingTopLeft,
	                                   float roundingBottomLeft, float roundingBottomRight, float roundingTopRight) {
		fillRoundedRectGradient(x0, y0, x1, y1, color, color, color, color,
			roundingTopLeft, roundingBottomLeft, roundingBottomRight, roundingTopRight);
	}

	public static void fillRoundedRectGradient(int x0, int y0, int x1, int y1, int colorTopLeft,
	                                           int colorBottomLeft, int colorBottomRight, int colorTopRight,
	                                           float rounding) {
		fillRoundedRectGradient(x0, y0, x1, y1, colorTopLeft, colorBottomLeft, colorBottomRight, colorTopRight,
			rounding, rounding, rounding, rounding);
	}

	public static void fillRoundedRectGradient(int x0, int y0, int x1, int y1, int colorTopLeft,
	                                           int colorBottomLeft, int colorBottomRight, int colorTopRight,
	                                           float roundingTopLeft, float roundingBottomLeft,
	                                           float roundingBottomRight, float roundingTopRight) {
		float minX = Math.min(x0, x1);
		float minY = Math.min(y0, y1);
		float maxX = Math.max(x0, x1);
		float maxY = Math.max(y0, y1);
		float width = maxX - minX;
		float height = maxY - minY;
		if (width <= 0.0F || height <= 0.0F) {
			return;
		}

		float maxRounding = Math.min(width, height) / 2.0F;
		roundingTopLeft = clamp(roundingTopLeft, 0.0F, maxRounding);
		roundingBottomLeft = clamp(roundingBottomLeft, 0.0F, maxRounding);
		roundingBottomRight = clamp(roundingBottomRight, 0.0F, maxRounding);
		roundingTopRight = clamp(roundingTopRight, 0.0F, maxRounding);

		List<float[]> points = roundedRectPoints(minX, minY, maxX, maxY,
			roundingTopLeft, roundingBottomLeft, roundingBottomRight, roundingTopRight);

		beginColorDraw();
		colorTopLeft = scaleARGB(colorTopLeft);
		colorBottomLeft = scaleARGB(colorBottomLeft);
		colorBottomRight = scaleARGB(colorBottomRight);
		colorTopRight = scaleARGB(colorTopRight);

		Tesselator tesselator = Tesselator.getInstance();
		BufferBuilder buffer = tesselator.getBuffer();
		buffer.begin(GL11.GL_TRIANGLE_FAN, DefaultVertexFormat.POSITION_COLOR);
		addColorVertex(buffer, (minX + maxX) / 2.0F, (minY + maxY) / 2.0F,
			lerpColor(lerpColor(colorTopLeft, colorTopRight, 0.5F),
				lerpColor(colorBottomLeft, colorBottomRight, 0.5F), 0.5F));
		for (float[] point : points) {
			addColorVertex(buffer, point[0], point[1],
				interpolateColor(point[0], point[1], minX, minY, maxX, maxY,
					colorTopLeft, colorBottomLeft, colorBottomRight, colorTopRight));
		}
		// A triangle fan does not close automatically; repeat the first boundary point so the
		// seam along the last edge is filled too.
		float[] first = points.get(0);
		addColorVertex(buffer, first[0], first[1],
			interpolateColor(first[0], first[1], minX, minY, maxX, maxY,
				colorTopLeft, colorBottomLeft, colorBottomRight, colorTopRight));
		tesselator.end();
		endColorDraw();
	}

	public static void outlineRoundedRect(int x0, int y0, int x1, int y1, int color, float rounding,
	                                      float outlineWidth) {
		outlineRoundedRectVarying(x0, y0, x1, y1, color, rounding, rounding, rounding, rounding, outlineWidth);
	}

	public static void outlineRoundedRectVarying(int x0, int y0, int x1, int y1, int color,
	                                             float roundingTopLeft, float roundingBottomLeft,
	                                             float roundingBottomRight, float roundingTopRight,
	                                             float outlineWidth) {
		float minX = Math.min(x0, x1);
		float minY = Math.min(y0, y1);
		float maxX = Math.max(x0, x1);
		float maxY = Math.max(y0, y1);
		float width = maxX - minX;
		float height = maxY - minY;
		if (width <= 0.0F || height <= 0.0F || outlineWidth <= 0.0F) {
			return;
		}

		float maxRounding = Math.min(width, height) / 2.0F;
		roundingTopLeft = clamp(roundingTopLeft, 0.0F, maxRounding);
		roundingBottomLeft = clamp(roundingBottomLeft, 0.0F, maxRounding);
		roundingBottomRight = clamp(roundingBottomRight, 0.0F, maxRounding);
		roundingTopRight = clamp(roundingTopRight, 0.0F, maxRounding);

		float inset = Math.min(outlineWidth, Math.min(width, height) / 2.0F);
		List<float[]> outer = roundedRectPoints(minX, minY, maxX, maxY,
			roundingTopLeft, roundingBottomLeft, roundingBottomRight, roundingTopRight);
		List<float[]> inner = roundedRectPoints(minX + inset, minY + inset, maxX - inset, maxY - inset,
			Math.max(0.0F, roundingTopLeft - inset), Math.max(0.0F, roundingBottomLeft - inset),
			Math.max(0.0F, roundingBottomRight - inset), Math.max(0.0F, roundingTopRight - inset));

		beginColorDraw();
		int scaledColor = scaleARGB(color);

		Tesselator tesselator = Tesselator.getInstance();
		BufferBuilder buffer = tesselator.getBuffer();
		buffer.begin(GL11.GL_TRIANGLE_STRIP, DefaultVertexFormat.POSITION_COLOR);
		for (int i = 0; i < outer.size(); i++) {
			addColorVertex(buffer, outer.get(i)[0], outer.get(i)[1], scaledColor);
			addColorVertex(buffer, inner.get(i)[0], inner.get(i)[1], scaledColor);
		}
		addColorVertex(buffer, outer.get(0)[0], outer.get(0)[1], scaledColor);
		addColorVertex(buffer, inner.get(0)[0], inner.get(0)[1], scaledColor);
		tesselator.end();
		endColorDraw();
	}

	public static void outlineCircle(int centerX, int centerY, int color, int radius, float outlineWidth) {
		outlineRoundedRect(centerX - radius, centerY - radius, centerX + radius, centerY + radius,
			color, radius, outlineWidth);
	}

	public static void fillSegment(int x0, int y0, int x1, int y1, int colorX0Y0, int colorX0Y1,
	                               int colorX1Y1, int colorX1Y0, float radius) {
		if (radius <= 0.0F) {
			beginColorDraw();
			int c00 = scaleARGB(colorX0Y0);
			int c01 = scaleARGB(colorX0Y1);
			int c11 = scaleARGB(colorX1Y1);
			int c10 = scaleARGB(colorX1Y0);
			Tesselator tesselator = Tesselator.getInstance();
			BufferBuilder buffer = tesselator.getBuffer();
			buffer.begin(GL11.GL_QUADS, DefaultVertexFormat.POSITION_COLOR);
			addColorVertex(buffer, x0, y0, c00);
			addColorVertex(buffer, x0, y1, c01);
			addColorVertex(buffer, x1, y1, c11);
			addColorVertex(buffer, x1, y0, c10);
			tesselator.end();
			endColorDraw();
			return;
		}

		float dx = x1 - x0;
		float dy = y1 - y0;
		float length = (float) Math.sqrt(dx * dx + dy * dy);
		if (length < 0.001F) {
			fillRoundedRect(Math.round(x0 - radius), Math.round(y0 - radius),
				Math.round(x0 + radius), Math.round(y0 + radius), colorX0Y0, radius);
			return;
		}

		float ux = dx / length;
		float uy = dy / length;
		float x0f = x0 <= x1 ? x0 - radius : x0 + radius;
		float y0f = y0 <= y1 ? y0 - radius : y0 + radius;
		float x1f = x0 <= x1 ? x1 + radius : x1 - radius;
		float y1f = y0 <= y1 ? y1 + radius : y1 - radius;
		float angle = (float) Math.atan2(uy, ux);

		List<float[]> points = new ArrayList<>(2 * (ROUND_SEGMENTS + 1));
		for (int i = 0; i <= ROUND_SEGMENTS; i++) {
			double a = angle + Math.PI / 2.0 + Math.PI * i / ROUND_SEGMENTS;
			points.add(new float[]{
				x0 + (float) Math.cos(a) * radius,
				y0 + (float) Math.sin(a) * radius
			});
		}
		for (int i = 0; i <= ROUND_SEGMENTS; i++) {
			double a = angle - Math.PI / 2.0 + Math.PI * i / ROUND_SEGMENTS;
			points.add(new float[]{
				x1 + (float) Math.cos(a) * radius,
				y1 + (float) Math.sin(a) * radius
			});
		}
		java.util.Collections.reverse(points);

		beginColorDraw();
		int c00 = scaleARGB(colorX0Y0);
		int c01 = scaleARGB(colorX0Y1);
		int c11 = scaleARGB(colorX1Y1);
		int c10 = scaleARGB(colorX1Y0);

		Tesselator tesselator = Tesselator.getInstance();
		BufferBuilder buffer = tesselator.getBuffer();
		buffer.begin(GL11.GL_TRIANGLE_FAN, DefaultVertexFormat.POSITION_COLOR);
		float centerX = (x0 + x1) / 2.0F;
		float centerY = (y0 + y1) / 2.0F;
		addColorVertex(buffer, centerX, centerY,
			interpolateColor(centerX, centerY, x0f, y0f, x1f, y1f, c00, c01, c11, c10));
		for (float[] point : points) {
			addColorVertex(buffer, point[0], point[1],
				interpolateColor(point[0], point[1], x0f, y0f, x1f, y1f, c00, c01, c11, c10));
		}
		// Close the fan across the seam at the start cap.
		float[] first = points.get(0);
		addColorVertex(buffer, first[0], first[1],
			interpolateColor(first[0], first[1], x0f, y0f, x1f, y1f, c00, c01, c11, c10));
		tesselator.end();
		endColorDraw();
	}

	public static void blitTexture(Identifier texture, int x0, int y0, int x1, int y1,
	                               float u0, float u1, float v0, float v1, int color) {
		Minecraft.getInstance().getTextureManager().bind(texture);
		int red = (color >> 16) & 0xFF;
		int green = (color >> 8) & 0xFF;
		int blue = color & 0xFF;
		int alpha = (color >>> 24) & 0xFF;
		GlStateManager.color4f(red / 255.0F, green / 255.0F, blue / 255.0F, alpha / 255.0F);
		GlStateManager.enableBlend();

		Tesselator tesselator = Tesselator.getInstance();
		BufferBuilder buffer = tesselator.getBuffer();
		buffer.begin(GL11.GL_QUADS, DefaultVertexFormat.POSITION_TEX);
		buffer.vertex(x0, y1, 0.0).texture(u0, v1).nextVertex();
		buffer.vertex(x1, y1, 0.0).texture(u1, v1).nextVertex();
		buffer.vertex(x1, y0, 0.0).texture(u1, v0).nextVertex();
		buffer.vertex(x0, y0, 0.0).texture(u0, v0).nextVertex();
		tesselator.end();
		GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
	}

	private static List<float[]> roundedRectPoints(float x0, float y0, float x1, float y1,
	                                               float roundingTopLeft, float roundingBottomLeft,
	                                               float roundingBottomRight, float roundingTopRight) {
		List<float[]> points = new ArrayList<>(4 * (ROUND_SEGMENTS + 1));
		addArc(points, x0 + roundingTopLeft, y0 + roundingTopLeft, roundingTopLeft,
			Math.PI, Math.PI * 1.5);
		addArc(points, x1 - roundingTopRight, y0 + roundingTopRight, roundingTopRight,
			Math.PI * 1.5, Math.PI * 2.0);
		addArc(points, x1 - roundingBottomRight, y1 - roundingBottomRight, roundingBottomRight,
			0.0, Math.PI * 0.5);
		addArc(points, x0 + roundingBottomLeft, y1 - roundingBottomLeft, roundingBottomLeft,
			Math.PI * 0.5, Math.PI);
		// Vanilla GUI quads wind counter-clockwise on screen; match that so culling
		// does not discard the geometry.
		java.util.Collections.reverse(points);
		return points;
	}

	private static void addArc(List<float[]> points, float centerX, float centerY, float radius,
	                           double startAngle, double endAngle) {
		for (int i = 0; i <= ROUND_SEGMENTS; i++) {
			double angle = startAngle + (endAngle - startAngle) * i / ROUND_SEGMENTS;
			points.add(new float[]{
				centerX + (float) Math.cos(angle) * radius,
				centerY + (float) Math.sin(angle) * radius
			});
		}
	}

	private static void addColorVertex(BufferBuilder buffer, float x, float y, int color) {
		buffer.vertex(x, y, 0.0)
			.color((color >> 16) & 0xFF, (color >> 8) & 0xFF, color & 0xFF, (color >>> 24) & 0xFF)
			.nextVertex();
	}

	private static int interpolateColor(float x, float y, float x0, float y0, float x1, float y1,
	                                    int colorTopLeft, int colorBottomLeft, int colorBottomRight,
	                                    int colorTopRight) {
		float fx = x1 == x0 ? 0.5F : (x - x0) / (x1 - x0);
		float fy = y1 == y0 ? 0.5F : (y - y0) / (y1 - y0);
		int top = lerpColor(colorTopLeft, colorTopRight, fx);
		int bottom = lerpColor(colorBottomLeft, colorBottomRight, fx);
		return lerpColor(top, bottom, fy);
	}

	private static int lerpColor(int from, int to, float delta) {
		delta = clamp(delta, 0.0F, 1.0F);
		int alpha = (int) (((from >>> 24) & 0xFF)
			+ (((to >>> 24) & 0xFF) - ((from >>> 24) & 0xFF)) * delta);
		int red = (int) (((from >> 16) & 0xFF)
			+ (((to >> 16) & 0xFF) - ((from >> 16) & 0xFF)) * delta);
		int green = (int) (((from >> 8) & 0xFF)
			+ (((to >> 8) & 0xFF) - ((from >> 8) & 0xFF)) * delta);
		int blue = (int) ((from & 0xFF) + ((to & 0xFF) - (from & 0xFF)) * delta);
		return (alpha << 24) | (red << 16) | (green << 8) | blue;
	}

	private static int scaleARGB(int color) {
		int alpha = clamp(Math.round(((color >>> 24) & 0xFF) * ColorState.alpha), 0, 255);
		int red = clamp(Math.round(((color >> 16) & 0xFF) * ColorState.red), 0, 255);
		int green = clamp(Math.round(((color >> 8) & 0xFF) * ColorState.green), 0, 255);
		int blue = clamp(Math.round((color & 0xFF) * ColorState.blue), 0, 255);
		return (alpha << 24) | (red << 16) | (green << 8) | blue;
	}

	private static void beginColorDraw() {
		GlStateManager.disableTexture();
		GlStateManager.enableBlend();
		GlStateManager.blendFuncSeparate(770, 771, 1, 0);
		GlStateManager.shadeModel(7425);
		GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
	}

	private static void endColorDraw() {
		GlStateManager.shadeModel(7424);
		GlStateManager.disableBlend();
		GlStateManager.enableTexture();
	}

	private static float clamp(float value, float min, float max) {
		return Math.max(min, Math.min(max, value));
	}

	private static int clamp(int value, int min, int max) {
		return Math.max(min, Math.min(max, value));
	}

	public static void drawCenteredString(TextRenderer renderer, String text, int x, int y, Color color,
	                                      boolean shadow) {
		drawCenteredString(renderer, text, x, y, color.toInt(), shadow);
	}

	public static void drawCenteredString(TextRenderer renderer, String text, int x, int y, int color, boolean shadow) {
		drawString(text, (float) (x - renderer.getWidth(text) / 2), (float) y, color, shadow);
	}

	public static int drawString(String text, float x, float y, int color, boolean shadow) {
		GlStateManager.enableTexture();
		return Minecraft.getInstance().textRenderer.draw(text, x, y, color, shadow);
	}

	public static int drawString(String text, float x, float y, Color color, boolean shadow) {
		return drawString(text, x, y, color.toInt(), shadow);
	}

	public static void drawScrollableText(TextRenderer textRenderer, String text, int left, int top, int right, int bottom, int color) {
		int i = textRenderer.getWidth(text);
		int j = (top + bottom - 9) / 2 + 1;
		int k = right - left;
		if (i > k) {
			int l = i - k;
			double d = (double) Minecraft.getTime() / 1000.0;
			double e = Math.max((double) l * 0.5, 3.0);
			double f = Math.sin((Math.PI / 2) * Math.cos((Math.PI * 2) * d / e)) / 2.0 + 0.5;
			double g = f * l;
			enableScissor(left, top, right, bottom);
			textRenderer.drawWithShadow(text, left - (int) g, j, color);
			disableScissor();
		} else {
			drawCenteredString(textRenderer, text, (left + right) / 2, j, color, true);
		}
	}

	private record Scissor(int left, int top, int right, int bottom) {}
	private static final Deque<Scissor> scissors = new ArrayDeque<>();

	public static void enableScissor(int x1, int y1, int x2, int y2) {
		var parent = scissors.peek();
		var region = parent == null ? new Scissor(x1, y1, x2, y2)
			: new Scissor(Math.max(x1, parent.left), Math.max(y1, parent.top),
				Math.min(x2, parent.right), Math.min(y2, parent.bottom));
		scissors.push(region);
		GL11.glEnable(GL11.GL_SCISSOR_TEST);
		applyScissor(region);
	}

	private static void applyScissor(Scissor region) {
		int scale = Util.getWindow().getScale();
		GL11.glScissor(region.left * scale, Minecraft.getInstance().height - region.bottom * scale,
			Math.max(0, region.right - region.left) * scale, Math.max(0, region.bottom - region.top) * scale);
	}

	public static void disableScissor() {
		scissors.pop();
		if (scissors.isEmpty()) {
			GL11.glDisable(GL11.GL_SCISSOR_TEST);
		} else {
			applyScissor(scissors.peek());
		}
	}

	public sealed interface GuiSpriteScaling {
	}

	public record Stretch() implements GuiSpriteScaling {

	}

	public record Tile(int width, int height) implements GuiSpriteScaling {

	}

	public record NineSlice(int width, int height, Border border, boolean stretchInner) implements GuiSpriteScaling {
		public NineSlice(int width, int height, Border border) {
			this(width, height, border, false);
		}

		public NineSlice(int width, int height, int borderSize) {
			this(width, height, new Border(borderSize));
		}
	}

	public record Border(int left, int right, int top, int bottom) {
		public Border(int size) {
			this(size, size, size, size);
		}
	}

	public static void blitSprite(Identifier texture, int x, int y, int width, int height, GuiSpriteScaling guiSpriteScaling) {
		blitSprite(texture, x, y, width, height, -1, guiSpriteScaling);
	}

	public static void blitSprite(Identifier resourceLocation, int x, int y, int width, int height, int color, GuiSpriteScaling guiSpriteScaling) {
		if (guiSpriteScaling instanceof Stretch) {
			blitSprite(resourceLocation, x, y, width, height, color);
		} else if (guiSpriteScaling instanceof Tile tile) {
			blitTiledSprite(resourceLocation, x, y, width, height, 0, 0, tile.width(), tile.height(), tile.width(), tile.height(), color);
		} else if (guiSpriteScaling instanceof NineSlice nineSlice) {
			blitNineSlicedSprite(resourceLocation, nineSlice, x, y, width, height, color);
		}
	}

	public static void blitSprite(
		Identifier resourceLocation, int texWidth, int texHeight, int u, int v, int x, int y, int width, int height, GuiSpriteScaling guiSpriteScaling
	) {
		if (guiSpriteScaling instanceof Stretch) {
			blitSprite(resourceLocation, texWidth, texHeight, u, v, x, y, width, height, -1);
		} else {
			enableScissor(x, y, x + width, y + height);
			blitSprite(resourceLocation, x - u, y - v, texWidth, texHeight, -1);
			disableScissor();
		}
	}

	public static void blitSprite(Identifier texture, int x, int y, int width, int height) {
		blitSprite(texture, x, y, width, height, -1);
	}

	public static void blitSprite(Identifier texture, int x, int y, int width, int height, int color) {
		if (width != 0 && height != 0) {
			innerBlit(
				texture,
				x,
				x + width,
				y,
				y + height,
				0, 1, 0, 1,
				color
			);
		}
	}

	private static void blitSprite(
		Identifier texture, int texWidth, int texHeight, int u, int v, int x, int y, int width, int height, int color
	) {
		if (width != 0 && height != 0) {
			innerBlit(
				texture,
				x,
				x + width,
				y,
				y + height,
				(float) u / texWidth, (float) (u + width) / texWidth, (float) v / texHeight, (float) (v + height) / texHeight,
				color
			);
		}
	}

	private static void blitNineSlicedSprite(
		Identifier texture, NineSlice nineSlice, int x, int y, int width, int height, int color
	) {
		Border border = nineSlice.border();
		int borderLeft = Math.min(border.left(), width / 2);
		int borderRight = Math.min(border.right(), width / 2);
		int borderTop = Math.min(border.top(), height / 2);
		int borderBottom = Math.min(border.bottom(), height / 2);
		if (width == nineSlice.width() && height == nineSlice.height()) {
			blitSprite(texture, nineSlice.width(), nineSlice.height(), 0, 0, x, y, width, height, color);
		} else if (height == nineSlice.height()) {
			blitSprite(texture, nineSlice.width(), nineSlice.height(), 0, 0, x, y, borderLeft, height, color);
			blitNineSliceInnerSegment(
				texture,
				nineSlice,
				x + borderLeft,
				y,
				width - borderRight - borderLeft,
				height,
				borderLeft,
				0,
				nineSlice.width() - borderRight - borderLeft,
				nineSlice.height(),
				nineSlice.width(),
				nineSlice.height(),
				color
			);
			blitSprite(texture, nineSlice.width(), nineSlice.height(), nineSlice.width() - borderRight, 0, x + width - borderRight, y, borderRight, height, color);
		} else if (width == nineSlice.width()) {
			blitSprite(texture, nineSlice.width(), nineSlice.height(), 0, 0, x, y, width, borderTop, color);
			blitNineSliceInnerSegment(
				texture,
				nineSlice,
				x,
				y + borderTop,
				width,
				height - borderBottom - borderTop,
				0,
				borderTop,
				nineSlice.width(),
				nineSlice.height() - borderBottom - borderTop,
				nineSlice.width(),
				nineSlice.height(),
				color
			);
			blitSprite(texture, nineSlice.width(), nineSlice.height(), 0, nineSlice.height() - borderBottom, x, y + height - borderBottom, width, borderBottom, color);
		} else {
			blitSprite(texture, nineSlice.width(), nineSlice.height(), 0, 0, x, y, borderLeft, borderTop, color);
			blitNineSliceInnerSegment(
				texture, nineSlice, x + borderLeft, y, width - borderRight - borderLeft, borderTop, borderLeft, 0, nineSlice.width() - borderRight - borderLeft, borderTop, nineSlice.width(), nineSlice.height(), color
			);
			blitSprite(texture, nineSlice.width(), nineSlice.height(), nineSlice.width() - borderRight, 0, x + width - borderRight, y, borderRight, borderTop, color);
			blitSprite(texture, nineSlice.width(), nineSlice.height(), 0, nineSlice.height() - borderBottom, x, y + height - borderBottom, borderLeft, borderBottom, color);
			blitNineSliceInnerSegment(
				texture,
				nineSlice,
				x + borderLeft,
				y + height - borderBottom,
				width - borderRight - borderLeft,
				borderBottom,
				borderLeft,
				nineSlice.height() - borderBottom,
				nineSlice.width() - borderRight - borderLeft,
				borderBottom,
				nineSlice.width(),
				nineSlice.height(),
				color
			);
			blitSprite(
				texture, nineSlice.width(), nineSlice.height(), nineSlice.width() - borderRight, nineSlice.height() - borderBottom, x + width - borderRight, y + height - borderBottom, borderRight, borderBottom, color
			);
			blitNineSliceInnerSegment(
				texture, nineSlice, x, y + borderTop, borderLeft, height - borderBottom - borderTop, 0, borderTop, borderLeft, nineSlice.height() - borderBottom - borderTop, nineSlice.width(), nineSlice.height(), color
			);
			blitNineSliceInnerSegment(
				texture,
				nineSlice,
				x + borderLeft,
				y + borderTop,
				width - borderRight - borderLeft,
				height - borderBottom - borderTop,
				borderLeft,
				borderTop,
				nineSlice.width() - borderRight - borderLeft,
				nineSlice.height() - borderBottom - borderTop,
				nineSlice.width(),
				nineSlice.height(),
				color
			);
			blitNineSliceInnerSegment(
				texture,
				nineSlice,
				x + width - borderRight,
				y + borderTop,
				borderRight,
				height - borderBottom - borderTop,
				nineSlice.width() - borderRight,
				borderTop,
				borderRight,
				nineSlice.height() - borderBottom - borderTop,
				nineSlice.width(),
				nineSlice.height(),
				color
			);
		}
	}

	private static void blitNineSliceInnerSegment(
		Identifier texture,
		NineSlice nineSlice,
		int x,
		int y,
		int width,
		int height,
		int u,
		int v,
		int regionWidth,
		int regionHeight,
		int texWidth,
		int texHeight,
		int color
	) {
		if (width > 0 && height > 0) {
			if (nineSlice.stretchInner()) {
				innerBlit(
					texture,
					x,
					x + width,
					y,
					y + height,
					(float) u / texWidth, (float) (u + regionWidth) / texWidth, (float) v / texHeight, (float) (v + regionHeight) / texHeight,
					color
				);
			} else {
				blitTiledSprite(texture, x, y, width, height, u, v, regionWidth, regionHeight, texWidth, texHeight, color);
			}
		}
	}

	private static void blitTiledSprite(
		Identifier texture,
		int x,
		int y,
		int width,
		int height,
		int u,
		int v,
		int spriteWidth,
		int spriteHeight,
		int nineSliceWidth,
		int nineSliceHeight,
		int color
	) {
		if (width > 0 && height > 0) {
			if (spriteWidth > 0 && spriteHeight > 0) {
				for (int xStep = 0; xStep < width; xStep += spriteWidth) {
					int i = Math.min(spriteWidth, width - xStep);

					for (int yStep = 0; yStep < height; yStep += spriteHeight) {
						int w = Math.min(spriteHeight, height - yStep);
						blitSprite(texture, nineSliceWidth, nineSliceHeight, u, v, x + xStep, y + yStep, i, w, color);
					}
				}
			} else {
				throw new IllegalArgumentException("Tiled sprite texture size must be positive, got " + spriteWidth + "x" + spriteHeight);
			}
		}
	}

	private static void innerBlit(
		Identifier resourceLocation, int x, int x2, int y, int y2, float u, float u2, float v, float v2, int color
	) {
		Minecraft.getInstance().getTextureManager().bind(resourceLocation);
		int r = color >> 16 & 255;
		int g = color >> 8 & 255;
		int b = color & 255;
		int a = color >> 24 & 255;
		GlStateManager.color4f(r / 255f, g / 255f, b / 255f, a / 255f);
		Tesselator tesselator = Tesselator.getInstance();
		BufferBuilder bufferBuilder = tesselator.getBuffer();
		bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX);
		bufferBuilder.vertex(x, y2, 0.0F).texture(u, v2).nextVertex();
		bufferBuilder.vertex(x2, y2, 0.0F).texture(u2, v2).nextVertex();
		bufferBuilder.vertex(x2, y, 0.0F).texture(u2, v).nextVertex();
		bufferBuilder.vertex(x, y, 0.0F).texture(u, v).nextVertex();
		tesselator.end();
		GlStateManager.color4f(1, 1, 1, 1);
	}

	public static void drawOutlines(PlayerEntity camera, HitResult hitResult, double tickDelta, ClientWorld world) {
		if (DolphinClient.config().enableCustomOutlines.get() && DolphinClient.config().outlineFill.get()) {
			BlockPos blockPos = hitResult.getPos();
			Block block = world.getBlockState(blockPos).getBlock();
			if (block.getMaterial() != Material.AIR && world.getWorldBorder().contains(blockPos)) {
				block.updateShape(world, blockPos);

				double x = camera.prevX + (camera.x - camera.prevX) * tickDelta;
				double y = camera.prevY + (camera.y - camera.prevY) * tickDelta;
				double z = camera.prevZ + (camera.z - camera.prevZ) * tickDelta;
				Box box = block.getOutlineShape(world, blockPos);
				var color = DolphinClient.config().outlineFillColor.get();
				var r = color.getRed();
				var g = color.getGreen();
				var b = color.getBlue();
				var a = color.getAlpha();
				var tess = Tesselator.getInstance();
				var consumer = tess.getBuffer();

				GlStateManager.disableTexture();
				GlStateManager.depthMask(false);
				consumer.begin(GL11.GL_QUADS, DefaultVertexFormat.POSITION_COLOR);
				float expand = 0.002F;
				fillOutlineQuads(consumer, (float) (box.minX - expand - x), (float) (box.maxX + expand - x),
					(float) (box.minY - expand - y), (float) (box.maxY + expand - y),
					(float) (box.minZ - expand - z), (float) (box.maxZ + expand - z),
					a, r, g, b);
				tess.end();
				GlStateManager.depthMask(true);
				GlStateManager.enableTexture();
			}
		}
	}

	private static void fillOutlineQuads(BufferBuilder consumer, float x1, float x2, float y1, float y2, float z1, float z2, int a, int r, int g, int b) {
		consumer.vertex(x2, y1, z1).color(r, g, b, a).nextVertex();
		consumer.vertex(x1, y1, z1).color(r, g, b, a).nextVertex();
		consumer.vertex(x1, y2, z1).color(r, g, b, a).nextVertex();
		consumer.vertex(x2, y2, z1).color(r, g, b, a).nextVertex();

		consumer.vertex(x1, y1, z2).color(r, g, b, a).nextVertex();
		consumer.vertex(x2, y1, z2).color(r, g, b, a).nextVertex();
		consumer.vertex(x2, y2, z2).color(r, g, b, a).nextVertex();
		consumer.vertex(x1, y2, z2).color(r, g, b, a).nextVertex();

		consumer.vertex(x1, y2, z2).color(r, g, b, a).nextVertex();
		consumer.vertex(x1, y2, z1).color(r, g, b, a).nextVertex();
		consumer.vertex(x1, y1, z1).color(r, g, b, a).nextVertex();
		consumer.vertex(x1, y1, z2).color(r, g, b, a).nextVertex();

		consumer.vertex(x2, y2, z1).color(r, g, b, a).nextVertex();
		consumer.vertex(x2, y2, z2).color(r, g, b, a).nextVertex();
		consumer.vertex(x2, y1, z2).color(r, g, b, a).nextVertex();
		consumer.vertex(x2, y1, z1).color(r, g, b, a).nextVertex();

		consumer.vertex(x2, y1, z1).color(r, g, b, a).nextVertex();
		consumer.vertex(x2, y1, z2).color(r, g, b, a).nextVertex();
		consumer.vertex(x1, y1, z2).color(r, g, b, a).nextVertex();
		consumer.vertex(x1, y1, z1).color(r, g, b, a).nextVertex();

		consumer.vertex(x2, y2, z2).color(r, g, b, a).nextVertex();
		consumer.vertex(x2, y2, z1).color(r, g, b, a).nextVertex();
		consumer.vertex(x1, y2, z1).color(r, g, b, a).nextVertex();
		consumer.vertex(x1, y2, z2).color(r, g, b, a).nextVertex();
	}
}
