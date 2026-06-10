package model;

import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.Point;

public class OvalObject extends BasicObject {

	public OvalObject(int x, int y, int width, int height) {
		super(x, y, width, height);
	}

	@Override
	public void updatePorts() {
		int x=getX(), y=getY(), w=getWidth(), h=getHeight();
		setPorts(new Point[] {	
				new Point(x + w/2, y),
				new Point(x, y + h/2),
				new Point(x + w/2, y + h),
				new Point(x + w, y + h/2)
		});
	}

	@Override
	public void draw(Graphics g) {
		 // 用 fillColor 填滿整個橢圓
	    g.setColor(getFillColor());
	    g.fillOval(getX(), getY(), getWidth(), getHeight());

	    g.setColor(Color.BLACK);
	    g.drawOval(getX(), getY(), getWidth(), getHeight());
	    
		//檢查是否有 label 需要繪製
		String label = getLabelName();
		if (label != null && !label.isEmpty()) {
			//計算置中位置
			FontMetrics fm = g.getFontMetrics();
			int tw = fm.stringWidth(label);   // 文字寬度
			int th = fm.getHeight();          // 文字高度
			int cx = getX() + getWidth() / 2; // 物件中心 x
			int cy = getY() + getHeight() / 2;// 物件中心 y
			
			// 黑色文字
			g.setColor(Color.BLACK);
			g.drawString(label, cx - tw/2, cy - th/2 + fm.getAscent());
		}
	}

	@Override
	public boolean contains(int x, int y) {
		double cx=getX() + getWidth()/2.0, cy=getY() + getHeight()/2.0; 
		double a=getWidth()/2.0, b=getHeight()/2.0;
		double result = ((x-cx)*(x-cx)) / (a*a) + ((y-cy)*(y-cy)) / (b*b);
		return result <= 1.0;
	}

	@Override
	public Rectangle getBounds() {
		return new Rectangle(getX(), getY(), getWidth(), getHeight());
	}
	
	@Override
	protected boolean affectsHorizontal(int portIndex) {
	    // port 1（左）、3（右）影響水平
	    return portIndex == 1 || portIndex == 3;
	}

	@Override
	protected boolean affectsVertical(int portIndex) {
	    // port 0（上）、2（下）影響垂直
	    return portIndex == 0 || portIndex == 2;
	}
}
