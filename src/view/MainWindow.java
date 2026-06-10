package view;

import javax.swing.JFrame;
import javax.swing.JMenuBar;
import javax.swing.JMenu;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JButton;
import javax.swing.BoxLayout;
import javax.swing.SwingUtilities;

import handler.SelectHandler;
import handler.CreateAssociationHandler;
import handler.CreateCompositionHandler;
import handler.CreateGeneralizationHandler;
import handler.CreateOvalHandler;
import handler.CreateRectHandler;
import handler.CreateObjectHandler;
import handler.Handler;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.AWTEvent;
import java.awt.Toolkit;
import java.awt.event.AWTEventListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import model.BasicObject;
import model.OvalObject;
import model.RectangleObject;
import model.UMLModel;
import model.UMLObject;

public class MainWindow extends JFrame{
	private UMLModel model;
	private CanvasPanel canvasPanel;
	private JButton activeButton = null;  // 記錄目前 active 的按鈕
	// 記錄上一個 handler（先前模式）
	private Handler previousHandler;
	private JButton previousButton;
	
	private void setActiveButton(JButton button) {
	    if (activeButton != null) {
	        activeButton.setBackground(null);       // 還原預設背景
	        activeButton.setForeground(null);       // 還原預設文字色
	    }
	    activeButton = button;
	    if (activeButton != null) {
	    	activeButton.setBackground(Color.DARK_GRAY);  // active 背景色
	    	activeButton.setForeground(Color.WHITE);       // active 文字色
	    }
	}
	
	public MainWindow() {
		// 建立核心元件
		model = new UMLModel();
		canvasPanel = new CanvasPanel(model);
		canvasPanel.setBorder(javax.swing.BorderFactory.createLineBorder(Color.GRAY, 1));
		//設定視窗基本屬性
		setTitle("Oops UML Editor");
		setSize(800, 600);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		//建立工具列面板
		JPanel toolPanel = new JPanel();
		toolPanel.setLayout(new BoxLayout(toolPanel, BoxLayout.Y_AXIS));


		//建立工具按鈕並設定事件
		JButton btnSelect = new JButton("select");
		JButton btnAssociation = new JButton("association");
		JButton btnGeneralization = new JButton("generalization");
		JButton btnComposition = new JButton("composition");
		JButton btnRect = new JButton("rect");
		JButton btnOval = new JButton("oval");
		
		// 一般工具：ActionListener，點擊後永久切換 Handler
		btnSelect.addActionListener(e -> {
			canvasPanel.setHandler(new SelectHandler(model, canvasPanel));
			setActiveButton(btnSelect);
		});
		
		btnAssociation.addActionListener(e -> {
			canvasPanel.setHandler(new CreateAssociationHandler(model, canvasPanel));
			setActiveButton(btnAssociation);
		});
	    
		btnGeneralization.addActionListener(e -> {
			canvasPanel.setHandler(new CreateGeneralizationHandler(model, canvasPanel));
			setActiveButton(btnGeneralization);
		});
		btnComposition.addActionListener(e -> {
			canvasPanel.setHandler(new CreateCompositionHandler(model, canvasPanel));
			setActiveButton(btnComposition);
		});
		// 建立物件工具：MouseListener，按下後一次性建立，自動切回先前模式
		// 流程：
	    //   mousePressed（在按鈕上）→ 記錄先前模式，掛上全域監聽器
	    //   mouseReleased（在任何元件上）→ 全域監聽器觸發，建立物件後切回先前模式
		btnRect.addMouseListener(new MouseAdapter() {
		    @Override
		    public void mousePressed(MouseEvent e) {
		    	// 記錄目前 handler 和 active 按鈕，操作完成後還原
		        previousHandler = canvasPanel.getCurrentHandler(); 
		        previousButton = activeButton;
		        setActiveButton(btnRect);

		        // 掛上全域一次性監聽器，等待 mouseReleased
		        Toolkit.getDefaultToolkit().addAWTEventListener(new AWTEventListener() {
		            @Override
		            public void eventDispatched(AWTEvent event) {
		                if (event.getID() == MouseEvent.MOUSE_RELEASED) {
		                    MouseEvent me = (MouseEvent) event;
		                    // 將放開座標從事件來源元件轉換為 CanvasPanel 的相對座標
		                    java.awt.Point p = SwingUtilities.convertPoint(
		                        (java.awt.Component) me.getSource(),
		                        me.getPoint(),
		                        canvasPanel
		                    );
		                 // 放開在畫布內：在該位置建立 RectangleObject
		                    if (canvasPanel.contains(p)) {
		                        BasicObject obj = new RectangleObject(
		                            p.x, p.y,
		                            CreateObjectHandler.DEFAULT_WIDTH,
		                            CreateObjectHandler.DEFAULT_HEIGHT
		                        );
		                        model.add(obj);
		                        canvasPanel.repaint();
		                        // 切回先前模式
		                        canvasPanel.setHandler(previousHandler);
		                        setActiveButton(previousButton);
		                    } else {
		                        // released 不在畫布上，切回先前模式
		                        canvasPanel.setHandler(previousHandler);
		                        setActiveButton(previousButton);
		                    }
		                    // 移除一次性監聽器，避免持續攔截後續事件
		                    Toolkit.getDefaultToolkit().removeAWTEventListener(this);
		                }
		            }
		        }, AWTEvent.MOUSE_EVENT_MASK);
		    }
		});
		btnOval.addMouseListener(new MouseAdapter() {
		    @Override
		    public void mousePressed(MouseEvent e) {
		        previousHandler = canvasPanel.getCurrentHandler();
		        previousButton = activeButton;
		        setActiveButton(btnOval);

		        // 全域監聽 mouseReleased
		        Toolkit.getDefaultToolkit().addAWTEventListener(new AWTEventListener() {
		            @Override
		            public void eventDispatched(AWTEvent event) {
		                if (event.getID() == MouseEvent.MOUSE_RELEASED) {
		                    MouseEvent me = (MouseEvent) event;
		                    // 轉換座標到 CanvasPanel
		                    java.awt.Point p = SwingUtilities.convertPoint(
		                        (java.awt.Component) me.getSource(),
		                        me.getPoint(),
		                        canvasPanel
		                    );
		                    // 判斷是否在 CanvasPanel 範圍內
		                    if (canvasPanel.contains(p)) {
		                        BasicObject obj = new OvalObject(
		                            p.x, p.y,
		                            CreateObjectHandler.DEFAULT_WIDTH,
		                            CreateObjectHandler.DEFAULT_HEIGHT
		                        );
		                        model.add(obj);
		                        canvasPanel.repaint();
		                        // 切回先前模式
		                        canvasPanel.setHandler(previousHandler);
		                        setActiveButton(previousButton);
		                    } else {
		                        // released 不在畫布上，切回先前模式
		                        canvasPanel.setHandler(previousHandler);
		                        setActiveButton(previousButton);
		                    }
		                    // 移除這個一次性監聽器
		                    Toolkit.getDefaultToolkit().removeAWTEventListener(this);
		                }
		            }
		        }, AWTEvent.MOUSE_EVENT_MASK);
		    }
		});
		
		// ── 統一設定按鈕尺寸
		Dimension btnSize = new Dimension(120, 35);
		for (JButton btn : new JButton[]{
		        btnSelect, btnAssociation, btnGeneralization,
		        btnComposition, btnRect, btnOval}) {
		        btn.setPreferredSize(btnSize);
		        btn.setMaximumSize(btnSize);
		}
		
		toolPanel.add(btnSelect);
		toolPanel.add(btnAssociation);
		toolPanel.add(btnGeneralization);
		toolPanel.add(btnComposition);
		toolPanel.add(btnRect);
		toolPanel.add(btnOval);
		// Edit 選單
		JMenuBar menuBar = new JMenuBar();
		JMenu editMenu = new JMenu("Edit");
		JMenuItem groupItem = new JMenuItem("Group");
		JMenuItem ungroupItem = new JMenuItem("Ungroup");
		JMenuItem labelItem = new JMenuItem("Label");
		
		groupItem.addActionListener(e -> {
		    model.groupSelected();
		    canvasPanel.repaint();
		});

		ungroupItem.addActionListener(e -> {
		    model.ungroupSelected();
		    canvasPanel.repaint();
		});
		// Label：對第一個 selected BasicObject 開啟 LabelDialog
	    // LabelDialog 是 modal，new 完後阻塞直到關閉，關閉後才 repaint
		labelItem.addActionListener(e -> {
		    for (UMLObject obj : model.getAll()) {
		        if (obj.isSelected() && obj instanceof BasicObject) {
		            new LabelDialog(this, (BasicObject) obj);
		            canvasPanel.repaint();
		            break;
		        }
		    }
		});
		
		editMenu.add(groupItem);
		editMenu.add(ungroupItem);
		editMenu.add(labelItem);
		menuBar.add(editMenu);
		setJMenuBar(menuBar);
		//組裝版面並顯示
		add(toolPanel, BorderLayout.WEST);
		add(canvasPanel, BorderLayout.CENTER);
		
		// 預設啟動時選中 select 模式
		canvasPanel.setHandler(new SelectHandler(model, canvasPanel));
		setActiveButton(btnSelect);
		
		setVisible(true);
	}
	public static void main(String[] args) {
	    SwingUtilities.invokeLater(() -> {
	        new MainWindow();
	    });
	}
}
