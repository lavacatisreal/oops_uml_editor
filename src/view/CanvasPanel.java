package view;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.Stroke;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import java.util.List;

import javax.swing.JPanel;

import handler.Handler;
import handler.SelectHandler;
import model.BasicObject;
import model.UMLModel;
import model.UMLObject;

public class CanvasPanel extends JPanel implements MouseListener, MouseMotionListener{
	private UMLModel model;
	private Handler currentHandler;
	
	public CanvasPanel(UMLModel model) {
		this.model=model;
		setFocusable(true); 
		addMouseListener(this);
		addMouseMotionListener(this);
	}
	@Override
	public void paintComponent(Graphics g){
		super.paintComponent(g); // 清除畫面，避免殘影

		// 取得目前是否正在 resize （SelectHandler）
	    boolean isResizing = false;
	    UMLObject resizeTarget = null;
	    if (currentHandler instanceof SelectHandler) {
	        SelectHandler sh = (SelectHandler) currentHandler;
	        isResizing = sh.isResizing();
	        resizeTarget = sh.getResizeTarget();
	    }
	    //繪製所有物件 
	    for (UMLObject obj : model.getAll()) {
	        obj.draw(g);
	        
	        if (obj instanceof BasicObject) {
	            BasicObject bo = (BasicObject) obj;
	            if (isResizing) {
	            	// resize 進行中：只畫 resizeTarget 的 ports
	                if (obj == resizeTarget) bo.drawPorts(g);
	            } else {
	            	// 一般狀態：被選取或 hover 的物件才顯示 ports
	                if (obj.isSelected() || obj.isHovered()) bo.drawPorts(g);
	            }
	        }
	    }
	    // 繪製框選矩形（SelectHandler ）
		if(currentHandler instanceof SelectHandler) {
			SelectHandler sh = (SelectHandler) currentHandler;
			Rectangle selectionRect = sh.getSelectionRect();
			if(selectionRect != null) {
				//用 Graphics2D 繪製虛線矩形
				Graphics2D g2d = (Graphics2D) g;
				Stroke originalStroke = g2d.getStroke();
				// 設定虛線筆觸
				g2d.setStroke(new BasicStroke(
						1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 
						10f, new float[] {4f, 4f}, 0f
				));
				// 半透明藍色填色（alpha=30），模擬 Windows 框選效果
				g2d.setColor(new Color(0, 120, 215, 30));
				g2d.fillRect(selectionRect.x, selectionRect.y, selectionRect.width, selectionRect.height);
				 // 不透明藍色虛線外框
				g2d.setColor(new Color(0, 120, 215));
				g2d.drawRect(selectionRect.x, selectionRect.y, selectionRect.width, selectionRect.height);
				
				g2d.setStroke(originalStroke);
			}
		}
	}
	@Override
	public void mouseDragged(MouseEvent e) {
		if(currentHandler != null) {
			currentHandler.mouseDragged(e);
		}
	}
	@Override
	public void mouseMoved(MouseEvent e) {
		if(currentHandler != null) {
			currentHandler.mouseMoved(e);
		}
	}
	@Override
	public void mouseClicked(MouseEvent e) {}
	@Override
	public void mousePressed(MouseEvent e) {
		requestFocusInWindow();
		
		if(currentHandler != null) {
			currentHandler.mousePressed(e);
		}
	}
	@Override
	public void mouseReleased(MouseEvent e) {
		if(currentHandler != null) {
			currentHandler.mouseReleased(e);
		}
	}
	@Override
	public void mouseEntered(MouseEvent e) {}
	@Override
	public void mouseExited(MouseEvent e) {}
	
	public Handler getCurrentHandler() {
	    return currentHandler;
	}
	
	public void setHandler(Handler h) {
		// 切換 handler 前，清除所有 hover 狀態
	    List<UMLObject> list = model.getAll();
	    for (UMLObject obj : list) {
	        obj.setHovered(false);
	    }
		currentHandler = h;
		repaint();
	}
}
