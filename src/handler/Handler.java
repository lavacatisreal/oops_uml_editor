package handler;

import java.awt.event.MouseEvent;

/**
 * 滑鼠事件處理策略介面（Strategy Pattern）。
 *
 * CanvasPanel 持有一個 currentHandler，所有滑鼠事件皆委派給它，
 * 切換工具時只需替換 currentHandler 實作，CanvasPanel 無需修改。
 *
 * 實作類別：
 *   SelectHandler          — 選取、移動、resize、框選
 *   CreateRectHandler      — 建立矩形物件
 *   CreateOvalHandler      — 建立橢圓物件
 *   CreateAssociationHandler   — 建立關聯連線
 *   CreateGeneralizationHandler — 建立繼承連線
 *   CreateCompositionHandler   — 建立組合連線
 */
public interface Handler {
	void mousePressed(MouseEvent e);
	void mouseReleased(MouseEvent e);
	void mouseDragged(MouseEvent e);
	default void mouseMoved(MouseEvent e) {};
}
