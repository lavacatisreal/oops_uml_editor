package model;

public interface PortConnectable {
	int getPortAt(int x, int y);
	Port getPort(int index);
	int getPortCount();
	void updatePorts();
}
