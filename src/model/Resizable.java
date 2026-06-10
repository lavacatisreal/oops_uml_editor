package model;

public interface Resizable extends PortConnectable {
	void resizeByAnchor(int anchorX, int anchorY, int mouseX, int mouseY, int portIndex);
	int getAnchorIndex(int portIndex);
}
