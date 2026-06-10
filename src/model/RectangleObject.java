package model;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Point;
import java.awt.Rectangle;

public class RectangleObject extends BasicObject {

	public RectangleObject(int x, int y, int width, int height) {
		super(x, y, width, height);
	}

	@Override
	public void updatePorts() {
		int x = getX(), y = getY(), w = getWidth(), h = getHeight();
		setPorts(new Point[] {
				new Point(x, y),
				new Point(x, y + h / 2),
				new Point(x, y + h),
				new Point(x + w / 2, y + h),
				new Point(x + w, y + h),
				new Point(x + w, y + h / 2),
				new Point(x + w, y),
				new Point(x + w / 2, y)
		});
	}

	@Override
	public void draw(Graphics g) {
		g.setColor(getFillColor());
		g.fillRect(getX(), getY(), getWidth(), getHeight());

		g.setColor(Color.BLACK);
		g.drawRect(getX(), getY(), getWidth(), getHeight());
		drawCenteredLabel(g);
	}

	@Override
	public boolean contains(int x, int y) {
		return getBounds().contains(x, y);
	}

	@Override
	public Rectangle getBounds() {
		return new Rectangle(getX(), getY(), getWidth(), getHeight());
	}

	@Override
	protected boolean affectsHorizontal(int portIndex) {
		return portIndex != 3 && portIndex != 7;
	}

	@Override
	protected boolean affectsVertical(int portIndex) {
		return portIndex != 1 && portIndex != 5;
	}
}
