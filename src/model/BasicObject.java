package model;
import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.Point;

public abstract class BasicObject extends UMLObject {	
	private static final int PORT_RADIUS = 16;
	private static final int PORT_DRAW_SIZE = 16;
	private Point[] ports;
	
	public BasicObject(int x, int y, int width, int height) {
		super(x, y, width, height);
		updatePorts();
	}
	
	public abstract void draw(Graphics g);
	public abstract boolean contains(int x, int y);
	public abstract Rectangle getBounds();
	public abstract void updatePorts();
	
	public Point[] getPorts() {
		return ports;
	}
	
	protected  void setPorts(Point[] ports) {
		this.ports = ports;
	}
	//判斷點是否在某 port 的感應範圍內
	public int getPortAt(int x, int y) {
		for(int i=0;i<ports.length;i++) {
			double distance = ports[i].distance(x, y);
			if(distance < PORT_RADIUS) {
				return i;
			}
		}
		return -1;
	}
	//繪製黑色小方塊
	public void drawPorts(Graphics g) {
		Color original = g.getColor(); 
		g.setColor(Color.BLACK);
		for(Point p: getPorts()) {
			g.fillRect(p.x-PORT_DRAW_SIZE/2, p.y-PORT_DRAW_SIZE/2, PORT_DRAW_SIZE, PORT_DRAW_SIZE);
		}
		g.setColor(original);
	}
	//以固定 anchor 點計算 resize 後的新位置與尺寸
	protected void drawCenteredLabel(Graphics g) {
		String label = getLabelName();
		if (label == null || label.isEmpty()) return;

		FontMetrics fm = g.getFontMetrics();
		int textWidth = fm.stringWidth(label);
		int textHeight = fm.getHeight();
		int centerX = getX() + getWidth() / 2;
		int centerY = getY() + getHeight() / 2;

		Color original = g.getColor();
		g.setColor(Color.BLACK);
		g.drawString(label, centerX - textWidth / 2, centerY - textHeight / 2 + fm.getAscent());
		g.setColor(original);
	}

	public void resizeByAnchor(int anchorX, int anchorY, int mouseX, int mouseY, int portIndex) {
		final int MIN_SIZE = 20;
		
		// 判斷此 port 是否影響水平（X 軸）或垂直（Y 軸）方向
		boolean movesX = affectsHorizontal(portIndex);
		boolean movesY = affectsVertical(portIndex);
		
		// 以目前值作為預設，僅在對應軸向有影響時才更新
		int newX = getX(), newY = getY();
		int newW = getWidth(), newH = getHeight();
		
		if (movesX) {
			newW = Math.abs(mouseX - anchorX);
			if (newW < MIN_SIZE) {
				// 強制最小寬度，並將左上角 X 固定在 anchor 側
				newW = MIN_SIZE;
				newX = (anchorX < mouseX) ? anchorX : anchorX - MIN_SIZE;
			} else {
				// 正常情況：左上角取 anchor 與 mouse 中較小的 X
				newX = Math.min(anchorX, mouseX);
			}
		}
		
		if (movesY) {
			newH = Math.abs(mouseY - anchorY);
			if (newH < MIN_SIZE) {
				// 強制最小高度，並將左上角 Y 固定在 anchor 側
				newH = MIN_SIZE;
				newY = (anchorY < mouseY) ? anchorY : anchorY - MIN_SIZE;
			} else {
				// 正常情況：左上角取 anchor 與 mouse 中較小的 Y
				newY = Math.min(anchorY, mouseY);
			}
		}
		
		setX(newX);
		setY(newY);
		setWidth(newW);
		setHeight(newH);
		// 注意：呼叫端（SelectHandler）在呼叫本方法後，
		// 須自行呼叫 updatePorts() 同步 port 座標
		}
	// 預設：對角 = (portIndex + ports數量一半) % 總數
	public int getAnchorIndex(int portIndex) {
	    return (portIndex + getPorts().length / 2) % getPorts().length;
	}

	protected abstract boolean affectsHorizontal(int portIndex);

	protected abstract boolean affectsVertical(int portIndex);
}
