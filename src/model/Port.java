package model;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Point;

public class Port {
	private static final int HIT_RADIUS = 16;
	private static final int DRAW_SIZE = 16;

	private int index;
	private Point position;

	public Port(int index, int x, int y) {
		this.index = index;
		this.position = new Point(x, y);
	}

	public int getIndex() {
		return index;
	}

	public Point getPosition() {
		return new Point(position);
	}

	public int getX() {
		return position.x;
	}

	public int getY() {
		return position.y;
	}

	public boolean contains(int x, int y) {
		return position.distance(x, y) < HIT_RADIUS;
	}

	public void draw(Graphics g) {
		Color original = g.getColor();
		g.setColor(Color.BLACK);
		g.fillRect(position.x - DRAW_SIZE / 2, position.y - DRAW_SIZE / 2, DRAW_SIZE, DRAW_SIZE);
		g.setColor(original);
	}
}
