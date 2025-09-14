import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.geom.Line2D;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.border.Border;

@SuppressWarnings("serial")
public class OscilloScope extends JFrame implements Runnable, KeyListener, ActionListener {

	final int WINDOW_WIDTH = 400, WINDOW_HEIGHT = 220;
	BufferedImage bi;
	
	JButton btnRunStop, btnCancel;
	JPanel menuP, oscP;
	
	Rectangle panelArea;
	Rectangle2D plotArea;
	
	Color plotColor = new Color(0, 0, 64);				// Plot 배경색 : 곤색
	
	//Color gridColor = new Color(  0, 255, 255);
	Color gridColor = new Color(192, 192, 255);			// Grid Color
	//Color plotColor = new Color(255, 255, 255);		// White 
	
	boolean start = false;
	List<Scope> scopeList = new ArrayList<Scope>(); 
	
	public OscilloScope() {

		btnRunStop = new JButton("Run");
		
		menuP = new JPanel();
		menuP.setLayout(new FlowLayout());
		menuP.add(btnRunStop);
		btnRunStop.addActionListener(this);
		
		oscP = new JPanel();
		
		//oscP.setBorder(new EtchedBorder(EtchedBorder.LOWERED));
		Border etch = BorderFactory.createEtchedBorder();
		oscP.setBorder(BorderFactory.createTitledBorder(etch, "OscilloScope Ver 1.01"));
		
		this.setLayout(new BorderLayout());
		this.add("South", menuP);
		this.add("Center", oscP);
		
		this.addKeyListener(this);
		this.setSize(WINDOW_WIDTH, WINDOW_HEIGHT);
		this.setTitle("Hello Ver1.01");
		this.setResizable(false);
		this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		this.setVisible(true);
		
		Dimension d = new Dimension();
		oscP.getSize(d);
		System.out.printf("d.width = %d, d.height = %d\n", (int)d.getWidth(), (int)d.getHeight());
		
		setPanelArea(d);
		setPlotArea();
		
		// 메모리에 이미지 공간 생성
		bi = new BufferedImage((int)panelArea.getWidth(), (int)panelArea.getHeight(), BufferedImage.TYPE_INT_RGB);		
		//bi = new BufferedImage(WINDOW_WIDTH, WINDOW_HEIGHT, BufferedImage.TYPE_INT_RGB);
	}

	@Override
	public void keyTyped(KeyEvent e) {
		// TODO Auto-generated method stub

	}

	@Override
	public void keyPressed(KeyEvent e) {
		// TODO Auto-generated method stub

	}

	@Override
	public void keyReleased(KeyEvent e) {
		// TODO Auto-generated method stub

	}

	@Override
	public void run() {
	
		while (true) {
		
			try {
				Thread.sleep(100);
			} catch (InterruptedException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			
			if (start) {
				double nRandom = -5.0d + (Math.random() * 10);

				System.out.printf("nRandom = %f\n", nRandom);
				Scope s = new Scope(nRandom);
				scopeList.add(s);
				System.out.printf("scopeList.zie() = %d\n", scopeList.size());
			}
			
			Draw();
		
			//System.out.println("Hello");
		}

	}
	
	public void Draw() {
		
		float dash0[] = { 1, 0f };
		float dash1[] = { 1, 1f };
//		float dash2[] = { 1, 2f };
//		float dash3[] = { 1, 3f };
//		float dash4[] = { 1, 4f };
//		float dash5[] = { 1, 5f };

		//Graphics2D g2 = (Graphics2D)oscP.getGraphics();
		Graphics2D g2 = bi.createGraphics();
		
		g2.setColor(plotColor);
		//g2.fillRect(panelArea.x, panelArea.y, panelArea.width, panelArea.height);
		g2.fillRect(0, 0, panelArea.width, panelArea.height);
		
		//System.out.printf("r.x = %d, r.y = %d, r.width = %d, r.height = %d\n",
		//						r.x, r.y, r.width, r.height);
		
		g2.setColor(gridColor);
		g2.translate(plotArea.getX()-10, plotArea.getY()-20);		// 원점을 이동하다.
		g2.draw(new Rectangle2D.Float(0, 0, (float)plotArea.getWidth(), (float)plotArea.getHeight()));
		
		g2.setColor(gridColor);
		g2.setStroke(new BasicStroke(1, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 1.0f, dash1, 0));
		
		for (int i=1; i<4; i++)
			g2.draw(new Line2D.Float(0, i*20, (float)plotArea.getWidth(), i*20));
		
		g2.drawString("0", 0, (int)plotArea.getHeight()+15);
		g2.drawString("10.0", -27, 10);
		g2.drawString("-10.0", -32, (int)plotArea.getHeight());
		
		g2.setStroke(new BasicStroke(1, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 1.0f, dash0, 0));
		g2.translate(plotArea.getWidth(), plotArea.getHeight() / 2);
		g2.setColor(new Color(255, 255, 255));

		 double x1 = 0, y1 = 0, x2 = 0, y2 = 0;
		
		 for (int i=scopeList.size()-1; i>=0; i--) {
			 Scope s = (Scope) scopeList.get(i);
			
			 x2 = x1 - 3;
			 y2 = s.getY() * 4;
			// System.out.printf("%d. (%f, %f, %f, %f)\n", i, x1, y1, x2, y2);
			 g2.draw(new Line2D.Double(x1, y1, x2, y2));
			
			 if (x2 <= -320)
				 scopeList.remove(i);
			 else {
				 x1 = x2;
				 y1 = y2;
			 }
		 }
		
		g2.dispose();
		
		Graphics2D g2d = (Graphics2D)oscP.getGraphics();
		g2d.drawImage(bi, (int)panelArea.getX(), (int)panelArea.getY(), this);
	}
	
	public void setPanelArea(Dimension d) {
		panelArea = new Rectangle(10, 20, (int)d.getWidth()-20, (int)d.getHeight()-30);	
		
		System.out.printf("panelArea.x = %d, panelArea.y = %d, panelArea.width = %d, panelArea.height = %d\n",
				(int)panelArea.getX(), (int)panelArea.getY(), (int)panelArea.getWidth(), (int)panelArea.getHeight());

	}
	
	public void setPlotArea() {
	
		plotArea = new Rectangle2D.Float(panelArea.x+44,
										 panelArea.y+10,
										 panelArea.width-54,
										 panelArea.height-45);
		
		System.out.printf("plotArea.x = %d, plotArea.y = %d, plotArea.width = %d, plotArea.height = %d\n",
				(int)plotArea.getX(), (int)plotArea.getY(), (int)plotArea.getWidth(), (int)plotArea.getHeight());
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		
		if (e.getSource().equals(btnRunStop)) {
			//JOptionPane.showMessageDialog(this, "Run");
			if (start) {
				btnRunStop.setText("run");
				start = false;
			}
			else {
				btnRunStop.setText("Stop");
				start = true;
			}
		}		
	}
}
