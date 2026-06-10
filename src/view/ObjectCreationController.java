package view;

import java.awt.AWTEvent;
import java.awt.Component;
import java.awt.MouseInfo;
import java.awt.Point;
import java.awt.Toolkit;
import java.awt.event.AWTEventListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.Consumer;
import java.util.function.Supplier;

import javax.swing.JButton;
import javax.swing.SwingUtilities;

import handler.CreateObjectHandler;
import handler.Handler;

public class ObjectCreationController {
	private CanvasPanel canvasPanel;
	private Supplier<JButton> activeButtonSupplier;
	private Consumer<JButton> activeButtonSetter;

	public ObjectCreationController(
			CanvasPanel canvasPanel,
			Supplier<JButton> activeButtonSupplier,
			Consumer<JButton> activeButtonSetter) {
		this.canvasPanel = canvasPanel;
		this.activeButtonSupplier = activeButtonSupplier;
		this.activeButtonSetter = activeButtonSetter;
	}

	public MouseAdapter createMouseAdapter(JButton button, CreateObjectHandler handler) {
		return new MouseAdapter() {
			@Override
			public void mousePressed(MouseEvent e) {
				startObjectCreation(button, handler);
			}
		};
	}

	private void startObjectCreation(JButton button, CreateObjectHandler handler) {
		Handler previousHandler = canvasPanel.getCurrentHandler();
		JButton previousButton = activeButtonSupplier.get();

		canvasPanel.setHandler(handler);
		activeButtonSetter.accept(button);

		AWTEventListener releaseListener = new AWTEventListener() {
			@Override
			public void eventDispatched(AWTEvent event) {
				if (event.getID() != MouseEvent.MOUSE_RELEASED) return;

				MouseEvent mouseEvent = (MouseEvent) event;
				createObjectIfReleasedOnCanvas(mouseEvent, handler);
				canvasPanel.setHandler(previousHandler);
				activeButtonSetter.accept(previousButton);
				Toolkit.getDefaultToolkit().removeAWTEventListener(this);
			}
		};
		Toolkit.getDefaultToolkit().addAWTEventListener(releaseListener, AWTEvent.MOUSE_EVENT_MASK);
	}

	private void createObjectIfReleasedOnCanvas(MouseEvent event, CreateObjectHandler handler) {
		Point point = getReleasePointOnCanvas(event);
		if (canvasPanel.contains(point)) {
			handler.createAt(point.x, point.y);
		}
	}
	
	private Point getReleasePointOnCanvas(MouseEvent event) {
		if (event.getSource() instanceof Component) {
			Component source = (Component) event.getSource();
			Point point = SwingUtilities.convertPoint(source, event.getPoint(), canvasPanel);
			if (canvasPanel.contains(point)) {
				return point;
			}
		}
		
		if (MouseInfo.getPointerInfo() != null) {
			Point point = MouseInfo.getPointerInfo().getLocation();
			SwingUtilities.convertPointFromScreen(point, canvasPanel);
			return point;
		}
		
		return new Point(-1, -1);
	}
}
