package handler;


import java.awt.event.MouseEvent;

import model.BasicObject;
import model.CompositeObject;
import model.UMLModel;
import model.UMLObject;
import model.link.LinkObject;
import view.CanvasPanel;

public abstract class CreateLinkHandler implements Handler {

    protected UMLModel model;
    protected CanvasPanel canvasPanel;

    private BasicObject sourceObject;
    private int sourcePortIndex = -1;

    public CreateLinkHandler(UMLModel model, CanvasPanel canvasPanel) {
        this.model       = model;
        this.canvasPanel = canvasPanel;
    }

    protected abstract LinkObject createLink(
        BasicObject source, int sourcePort,
        BasicObject target, int targetPort
    );
    
    @Override
    public void mousePressed(MouseEvent e) {
    	//重置狀態
        sourceObject = null;
        sourcePortIndex = -1;
        for (UMLObject obj : model.getAll()) {
            if (obj instanceof BasicObject && !(obj instanceof CompositeObject)) {
                BasicObject bo = (BasicObject) obj;
             // 判斷滑鼠是否點在此物件的某個 port 上
                int portIndex = bo.getPortAt(e.getX(), e.getY());  
                if (portIndex != -1) {
                    sourceObject = bo;
                    sourcePortIndex = portIndex;
                    break;
                }
            }
        }
    }
    
    @Override
    public void mouseReleased(MouseEvent e) {
    	// 起點無效（pressed 時未點到任何 port），放棄本次連線
        if (sourceObject == null) return;
        for (UMLObject obj : model.getAll()) {
            if (obj instanceof BasicObject && !(obj instanceof CompositeObject)) {
                BasicObject bo = (BasicObject) obj;
                // 終點不能與起點是同一個物件
                if (bo == sourceObject) continue;
                int portIndex = bo.getPortAt(e.getX(), e.getY()); // 改用 getPortAt
                if (portIndex != -1) {
                	// 交由子類別決定連線型別並建立
                    LinkObject link = createLink(sourceObject, sourcePortIndex, bo, portIndex);
                    model.add(link);
                    canvasPanel.repaint();
                    break;
                }
            }
        }
        sourceObject = null;
        sourcePortIndex = -1;
    }

    @Override public void mouseDragged(MouseEvent e) {}
    
    @Override public void mouseMoved(MouseEvent e) {}
}