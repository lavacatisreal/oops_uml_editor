package handler;

import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.MouseEvent;
import java.util.List;

import model.UMLModel;
import model.UMLObject;
import model.link.LinkObject;
import model.BasicObject;

import view.CanvasPanel;

public class SelectHandler implements Handler{
	private UMLModel model;
	private UMLObject selected; // 目前被點選的物件
	private UMLObject hovered;	// 目前滑鼠懸停的物件
	private CanvasPanel canvasPanel;
	private int pressX, pressY; // 按下的起點（框選用）
	private int lastX, lastY;  // 上一幀座標（計算 dx/dy 移動增量）
	private boolean draggingSelection; // 是否正在框選
	private Rectangle selectionRect; // 框選矩形（繪製用）
	private boolean resizing; // 是否正在 resize
	private BasicObject resizeTarget; // 被 resize 的目標物件
	private int resizePortIndex; // 被拖曳的 port 索引
	private int anchorX, anchorY; // anchor port 的固定座標
	
	public SelectHandler(UMLModel model, CanvasPanel canvasPanel) {
	    this.model = model;
	    this.canvasPanel = canvasPanel;
	}
	
	public boolean isResizing() {
	    return resizing;
	}

	public UMLObject getResizeTarget() {
	    return resizeTarget;
	}
	
	public Rectangle getSelectionRect() {
	    return selectionRect;
	}
	@Override
	public void mousePressed(MouseEvent e) {
	    int x = e.getX(), y = e.getY();
	    // 記錄按下座標：pressX/Y 供框選計算固定角；lastX/Y 供移動計算增量
	    pressX = x;	pressY = y;
	    lastX = x;	lastY = y;
	    // 重置所有狀態
	    draggingSelection = false;
	    resizing = false;
	    selectionRect = null;

	    // 1：點到 port → resize
	    List<UMLObject> list = model.getAll();
	    for (int i = list.size() - 1; i >= 0; i--) {
	        UMLObject obj = list.get(i);
	        if (obj instanceof BasicObject) {
	            BasicObject bo = (BasicObject) obj;
	            int portIndex = bo.getPortAt(x, y);
	            // 找到 resizeTarget 後，計算 anchor（對角的 port）
	            if (portIndex != -1) {
	                resizeTarget = bo;
	                resizePortIndex = portIndex;
	                resizing = true;
	                lastX = e.getX();
	                lastY = e.getY();
	                
	                // 計算 anchor：對角的 port 座標
	                Point[] ports = bo.getPorts();
	                int oppositeIndex = (resizePortIndex + ports.length / 2) % ports.length;
	                anchorX = ports[oppositeIndex].x;
	                anchorY = ports[oppositeIndex].y;
	                return;
	            }
	        }
	    }

	    // 2：點到物件 → 單選 + 移動
	    selected = null;
	    for (int i = list.size() - 1; i >= 0; i--) {
	        if (list.get(i).contains(x, y)) {
	            selected = list.get(i);
	            break;
	        }
	    }

	    if (selected != null) {
	    	// 點中物件：清除 hover、重設所有選取、選中目標、移到最前層
	        if (hovered != null) {
	            hovered.setHovered(false);
	            hovered = null;
	        }
	        // 清除所有 selection，再選中目標
	        for (UMLObject obj : list) obj.setSelected(false);
	        selected.setSelected(true);
	        model.bringToFront(selected);
	        draggingSelection = false;
	    } else {
	    	// 3：點到空白 → 進入框選模式
	    	for (UMLObject obj : list)
	            obj.setSelected(false);
	        draggingSelection = true;
	    }

	    canvasPanel.repaint();
	}
	@Override
	public void mouseReleased(MouseEvent e) {
		// 情況 1：結束 resize 
		if (resizing) {
			// 清除所有 resize 狀態，ports 已在 mouseDragged 中即時更新
	        resizing = false;
	        resizeTarget = null;
	        resizePortIndex = -1;
	        canvasPanel.repaint();
	        return;
	    }
		// 情況 2：結束框選
	    if (draggingSelection) {
	        if (selectionRect != null) {
	        	// 遍歷所有物件，判斷是否完全被框選矩形包住
	            for (UMLObject obj : model.getAll()) {
	                if (selectionRect.contains(obj.getBounds())) {
	                    obj.setSelected(true);
	                }
	            }
	        }
	        // 清除框選狀態
	        selectionRect = null;
	        draggingSelection = false;
	        canvasPanel.repaint();
	    }
	}
	@Override
	public void mouseDragged(MouseEvent e) {
	    if (resizing) {
	    	 // resize：以固定 anchor 計算新尺寸
	    	resizeTarget.resizeByAnchor(anchorX, anchorY, e.getX(), e.getY(), resizePortIndex);
	        resizeTarget.updatePorts();
	        lastX = e.getX();
	        lastY = e.getY();
	        canvasPanel.repaint();
	    } else if (draggingSelection) {
	    	// 框選：以 pressX/pressY 為固定角，動態計算矩形
	        int x = Math.min(pressX, e.getX());
	        int y = Math.min(pressY, e.getY());
	        int w = Math.abs(e.getX() - pressX);
	        int h = Math.abs(e.getY() - pressY);
	        selectionRect = new Rectangle(x, y, w, h);
	        canvasPanel.repaint();
	    } else if (selected != null) {
	    	// 移動：用增量 dx/dy 而非絕對座標
	        int dx = e.getX() - lastX;
	        int dy = e.getY() - lastY;
	        selected.move(dx, dy);
	        selected.updatePorts();
	        lastX = e.getX();
	        lastY = e.getY();
	        canvasPanel.repaint();
	    }
	}
	@Override
	public void mouseMoved(MouseEvent e) {
		// 重置狀態
		if (hovered != null) hovered.setHovered(false); 
	    hovered = null;
		List<UMLObject> list = model.getAll();
	    for (int i = list.size() - 1; i >= 0; i--) {
	        UMLObject obj = list.get(i);
	        if (obj instanceof LinkObject) continue; // 跳過連線
	        if (obj.contains(e.getX(), e.getY())) {
	            hovered = obj;
	            obj.setHovered(true);
	            break;
	        }
	    }
		canvasPanel.repaint();
	}
}
