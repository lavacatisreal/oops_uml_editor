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

import javax.swing.JPanel;

import handler.Handler;
import handler.SelectHandler;
import model.UMLModel;
import model.UMLObject;

public class CanvasPanel extends JPanel implements MouseListener, MouseMotionListener {
	private UMLModel model;
	private Handler currentHandler;

	public CanvasPanel(UMLModel model) {
		this.model = model;
		setFocusable(true);
		addMouseListener(this);
		addMouseMotionListener(this);
	}

	@Override
	public void paintComponent(Graphics g) {
		super.paintComponent(g);

		boolean isResizing = false;
		UMLObject resizeTarget = null;
		if (currentHandler instanceof SelectHandler) {
			SelectHandler sh = (SelectHandler) currentHandler;
			isResizing = sh.isResizing();
			resizeTarget = sh.getResizeTarget();
		}

		for (UMLObject obj : model.getAll()) {
			obj.draw(g);

			if (isResizing) {
				if (obj == resizeTarget) {
					obj.drawPorts(g);
				}
			} else if (obj.isSelected() || obj.isHovered()) {
				obj.drawPorts(g);
			}
		}

		if (currentHandler instanceof SelectHandler) {
			SelectHandler sh = (SelectHandler) currentHandler;
			Rectangle selectionRect = sh.getSelectionRect();
			if (selectionRect != null) {
				Graphics2D g2d = (Graphics2D) g;
				Stroke originalStroke = g2d.getStroke();

				g2d.setStroke(new BasicStroke(
						1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER,
						10f, new float[] { 4f, 4f }, 0f
				));
				g2d.setColor(new Color(0, 120, 215, 30));
				g2d.fillRect(selectionRect.x, selectionRect.y, selectionRect.width, selectionRect.height);
				g2d.setColor(new Color(0, 120, 215));
				g2d.drawRect(selectionRect.x, selectionRect.y, selectionRect.width, selectionRect.height);

				g2d.setStroke(originalStroke);
			}
		}
	}

	@Override
	public void mouseDragged(MouseEvent e) {
		if (currentHandler != null) {
			currentHandler.mouseDragged(e);
		}
	}

	@Override
	public void mouseMoved(MouseEvent e) {
		if (currentHandler != null) {
			currentHandler.mouseMoved(e);
		}
	}

	@Override
	public void mouseClicked(MouseEvent e) {}

	@Override
	public void mousePressed(MouseEvent e) {
		requestFocusInWindow();

		if (currentHandler != null) {
			currentHandler.mousePressed(e);
		}
	}

	@Override
	public void mouseReleased(MouseEvent e) {
		if (currentHandler != null) {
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
		model.clearHover();
		currentHandler = h;
		repaint();
	}
}
