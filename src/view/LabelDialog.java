package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Frame;
import java.awt.GridLayout;

import javax.swing.JButton;
import javax.swing.JColorChooser;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

import model.BasicObject;

public class LabelDialog extends JDialog{
	private BasicObject target;
	private Color currentColor;   // 記錄顏色選擇器目前的選擇
	public LabelDialog(Frame parent, BasicObject target) {
		super(parent, "Customize Label Style", true);
		// 1. 初始化：從物件取得目前 labelColor 作為預設色
		this.target = target;
		this.currentColor = target.getFillColor();
		// 2. 建立所有元件
		// 點擊顏色按鈕 → 跳出 JColorChooser 選色面板
		JLabel nameLabel = new JLabel("Name");
		JTextField nameField = new JTextField(target.getLabelName(), 15);

		JLabel colorLabel = new JLabel("Color");
		JButton colorButton = new JButton();
		colorButton.setBackground(currentColor);   // 按鈕背景色 = 目前顏色
		colorButton.setOpaque(true);
		
		JButton okButton = new JButton("OK");
		JButton cancelButton = new JButton("Cancel");
		// 3. 設定 colorButton 點擊行為
	    colorButton.addActionListener(e -> {
	        Color chosen = JColorChooser.showDialog(this, "Choose Color", currentColor);
	        if (chosen != null) {
	            currentColor = chosen;
	            colorButton.setBackground(chosen);
	        }
	    });

	    // 4. 設定 OK / Cancel 行為
	    okButton.addActionListener(e -> {
	        target.setLabelName(nameField.getText());
	        target.setFillColor(currentColor);
	        dispose();
	    });
	    cancelButton.addActionListener(e -> dispose());

	    // 5. 組裝版面
	    JPanel inputPanel = new JPanel(new GridLayout(2, 2, 5, 5));
	    inputPanel.add(nameLabel);
	    inputPanel.add(nameField);
	    inputPanel.add(colorLabel);
	    inputPanel.add(colorButton);

	    JPanel buttonPanel = new JPanel();
	    buttonPanel.add(okButton);
	    buttonPanel.add(cancelButton);

	    add(inputPanel, BorderLayout.CENTER);
	    add(buttonPanel, BorderLayout.SOUTH);

	    // 6. 顯示
	    pack();
	    setLocationRelativeTo(parent);
	    setVisible(true);   // ← 阻塞在這裡，直到 dispose() 被呼叫
	}
}
