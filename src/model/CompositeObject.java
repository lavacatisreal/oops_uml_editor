package model;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.Stroke;
import java.util.List;

public class CompositeObject extends UMLObject {
	private List<UMLObject> children;
	public CompositeObject(List<UMLObject> children) {
		super(0, 0, 0, 0); // ← 固定傳 (0,0,0,0)
		this.children = children;
	}
	
	public List<UMLObject> getChildren(){
		return children;
	}

	@Override
	public void draw(Graphics g) {
	    for (UMLObject child : children) child.draw(g);

	    if (isSelected() || isHovered() && !children.isEmpty()) {
	        Rectangle bounds = getBounds();
	        Graphics2D g2d = (Graphics2D) g;

	        // 儲存原本狀態
	        Stroke originalStroke = g2d.getStroke();
	        Color originalColor = g2d.getColor();

	        // 虛線 + 明顯橘色外框
	        g2d.setColor(new Color(255, 140, 0)); // 橘色
	        g2d.setStroke(new BasicStroke(2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER,
	                10f, new float[]{8f, 4f}, 0f));
	        g2d.drawRect(bounds.x - 4, bounds.y - 4, bounds.width + 8, bounds.height + 8);

	        // 還原
	        g2d.setStroke(originalStroke);
	        g2d.setColor(originalColor);
	    }
	}
	@Override
	public boolean contains(int x, int y) {
		return getBounds().contains(x, y);
	}
	@Override
	public Rectangle getBounds() {
	    if (children.isEmpty()) return new Rectangle(0, 0, 0, 0);

	    int minX = Integer.MAX_VALUE, minY = Integer.MAX_VALUE;
	    int maxX = Integer.MIN_VALUE, maxY = Integer.MIN_VALUE;
        // CompositeObject 子類別的 x/y 欄位固定為 0（super(0,0,0,0)），必須透過 getBounds() 才能取得實際的邊界座標。
	    for (UMLObject child : children) {
	        Rectangle b = child.getBounds(); 
	        minX = Math.min(minX, b.x);
	        minY = Math.min(minY, b.y);
	        maxX = Math.max(maxX, b.x + b.width);
	        maxY = Math.max(maxY, b.y + b.height);
	    }

	    return new Rectangle(minX, minY, maxX - minX, maxY - minY);
	}
	@Override
	public void move(int dx, int dy){
		for(UMLObject child: children) {
			child.move(dx, dy);
			child.updatePorts();
		}
	}
	@Override
	public void updatePorts() {
	    // CompositeObject 無自身 ports，children 已在 move() 中更新
	}
}
