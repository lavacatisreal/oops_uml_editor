package model.link;

import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.geom.Line2D;

import model.BasicObject;
import model.UMLObject;

public abstract class LinkObject extends UMLObject {
	private BasicObject sourceObject;
	private int sourcePortIndex;
	private BasicObject targetObject;
	private int targetPortIndex;
	
	public LinkObject(BasicObject sourceObject, int sourcePortIndex, 
			BasicObject targetObject, int targetPortIndex) {
		super(0, 0, 0, 0);// ← 同 CompositeObject，不使用繼承的 x/y/w/h
		this.sourceObject = sourceObject;
		this.sourcePortIndex = sourcePortIndex;
		this.targetObject = targetObject;
		this.targetPortIndex = targetPortIndex;
	}
	protected abstract void drawArrow(Graphics g, int x1, int y1, int x2, int y2, int leftX, int leftY, int rightX, int rightY);
	
	public BasicObject getSourceObject() {return sourceObject;}
	public int getSourcePortIndex() {return sourcePortIndex;}
	public BasicObject getTargetObject() {return targetObject;}
	public int getTargetPortIndex() {return targetPortIndex;}
	
	@Override
	public void draw(Graphics g) {
		int x1=sourceObject.getPorts()[sourcePortIndex].x, y1=sourceObject.getPorts()[sourcePortIndex].y;
		int x2=targetObject.getPorts()[targetPortIndex].x, y2=targetObject.getPorts()[targetPortIndex].y;
		// 計算連線的方向角（弧度），用於決定箭頭翼片的偏轉方向
		double angle = Math.atan2(y2 - y1, x2 - x1);
		int arrowLen = 15;
		// 箭頭左翼端點：從終點沿反方向退 arrowLen，再向左偏轉 30°（π/6）
		int leftX = (int)(x2 - arrowLen*Math.cos(angle - Math.PI/6));
		int leftY = (int)(y2 - arrowLen*Math.sin(angle - Math.PI/6));
		 // 箭頭右翼端點：從終點沿反方向退 arrowLen，再向右偏轉 30°（π/6）
		int rightX = (int)(x2 - arrowLen*Math.cos(angle + Math.PI/6));
		int rightY = (int)(y2 - arrowLen*Math.sin(angle + Math.PI/6));
		
		g.drawLine(x1, y1, x2, y2); 
		drawArrow(g, x1, y1, x2, y2, leftX, leftY, rightX, rightY);
	}

	@Override
	public boolean contains(int x, int y) {
		//計算點到線段的最短距離，距離 ≤ 5px 視為命中
		int x1 = sourceObject.getPorts()[sourcePortIndex].x;
		int y1 = sourceObject.getPorts()[sourcePortIndex].y;
		int x2 = targetObject.getPorts()[targetPortIndex].x;
		int y2 = targetObject.getPorts()[targetPortIndex].y;
		
		return Line2D.ptSegDist(x1, y1, x2, y2, x, y) <= 5.0;
	}

	@Override
	public Rectangle getBounds() {
		int x1 = sourceObject.getPorts()[sourcePortIndex].x;
		int y1 = sourceObject.getPorts()[sourcePortIndex].y;
		int x2 = targetObject.getPorts()[targetPortIndex].x;
		int y2 = targetObject.getPorts()[targetPortIndex].y;
		return new Rectangle(Math.min(x1, x2), Math.min(y1, y2), Math.abs(x2 - x1), Math.abs(y2 - y1));
	}
}
