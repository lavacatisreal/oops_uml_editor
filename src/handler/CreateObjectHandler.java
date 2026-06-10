package handler;

import java.awt.event.MouseEvent;

import model.BasicObject;
import model.UMLModel;
import view.CanvasPanel;

public abstract class CreateObjectHandler implements Handler {

    public static final int DEFAULT_WIDTH  = 100;
    public static final int DEFAULT_HEIGHT = 60;

    protected UMLModel model;
    protected CanvasPanel canvasPanel;
    
    //private int pressX, pressY; // 記錄按下座標

    public CreateObjectHandler(UMLModel model, CanvasPanel canvasPanel) {
        this.model       = model;
        this.canvasPanel = canvasPanel;
    }

    protected abstract BasicObject createObject(int x, int y);
    
	 // TODO: 目前建立物件邏輯由 MainWindow 的 AWTEventListener 處理，
	//  若未來改用標準 Handler 流程，可在此恢復 pressX/pressY 邏輯。
    @Override
    public void mousePressed(MouseEvent e) {}
    @Override
    public void mouseReleased(MouseEvent e) {}
    @Override public void mouseDragged(MouseEvent e) {}
}