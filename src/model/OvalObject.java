package model;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Point;
import java.awt.Rectangle;

public class OvalObject extends BasicObject {

	public OvalObject(int x, int y, int width, int height) {
		super(x, y, width, height);
	}

	@Override
	public void updatePorts() {
		int x = getX(), y = getY(), w = getWidth(), h = getHeight();
		setPorts(new Point[] {
				new Point(x + w / 2, y),
				new Point(x, y + h / 2),
				new Point(x + w / 2, y + h),
				new Point(x + w, y + h / 2)
		});
	}

	@Override
	public void draw(Graphics g) {
		g.setColor(getFillColor());
		g.fillOval(getX(), getY(), getWidth(), getHeight());

		g.setColor(Color.BLACK);
		g.drawOval(getX(), getY(), getWidth(), getHeight());
		drawCenteredLabel(g);
	}

	@Override
	public boolean contains(int x, int y) {
		double cx = getX() + getWidth() / 2.0;
		double cy = getY() + getHeight() / 2.0;
		double a = getWidth() / 2.0;
		double b = getHeight() / 2.0;
		double result = ((x - cx) * (x - cx)) / (a * a) + ((y - cy) * (y - cy)) / (b * b);
		return result <= 1.0;
	}

	@Override
	public Rectangle getBounds() {
		return new Rectangle(getX(), getY(), getWidth(), getHeight());
	}

	@Override
	protected boolean affectsHorizontal(int portIndex) {
		return portIndex == 1 || portIndex == 3;
	}

	@Override
	protected boolean affectsVertical(int portIndex) {
		return portIndex == 0 || portIndex == 2;
	}
}
