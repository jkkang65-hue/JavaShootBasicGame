import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.image.BufferedImage;
import java.util.ArrayList;

import javax.swing.JFrame;

@SuppressWarnings("serial")
public class Shoot extends JFrame implements Runnable, KeyListener {

	int WIDTH = 300, HEIGHT = 500;
	int x = 140, y = 450;
	int xw = 20, xh = 20;
	boolean start = false, end = false;
	boolean left = false, right = false, up = false,
			down = false, fire = false;
	int score = 0;

	BufferedImage bi;
	ArrayList<Enemy> enList;
	ArrayList<Bullet> blList;
	
	public Shoot() {

		// 메모리에 이미지 공간 생성
		bi = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
		
		enList = new ArrayList<Enemy>();
		blList = new ArrayList<Bullet>();

		this.addKeyListener(this);
		this.setSize(WIDTH, HEIGHT);
		this.setTitle("Java Shooting Game Ver 1.01");
		this.setResizable(false);
		this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		this.setVisible(true);
	}

	@Override
	public void keyTyped(KeyEvent e) {
		// TODO Auto-generated method stub

	}

	@Override
	public void keyPressed(KeyEvent e) {

		switch (e.getKeyCode()) {
			case KeyEvent.VK_LEFT:
				left = true;
				break;
			case KeyEvent.VK_RIGHT:
				right = true;
				break;
			case KeyEvent.VK_DOWN:
				down = true;
				break;
			case KeyEvent.VK_A:
				fire = true;
				break;
			case KeyEvent.VK_ENTER:
				start = true;
				end = false;
				score = 0;
		}
	}

	@Override
	public void keyReleased(KeyEvent e) {
		switch (e.getKeyCode()) {
			case KeyEvent.VK_LEFT:
				left = false;
				break;
			case KeyEvent.VK_RIGHT:
				right = false;
				break;
			case KeyEvent.VK_UP:
				up = false;
				break;
			case KeyEvent.VK_DOWN:
				down = false;
				break;
			case KeyEvent.VK_A:
				fire = false;
				break;
		}
	}

	@Override
	public void run() {
		try {
			int enCnt = 0;
			int blCnt = 0;
			
			while (true) {

				Thread.sleep(10);
				
				if (start) {
					if (enCnt > 2000) {
						enCreate();
						enCnt = 0;
					}
					
					if (blCnt >= 100) {
						fireBullet();
						blCnt = 0;
					}
					
					enCnt += 10;
					blCnt += 10;
					
					keyControl();
					crashChk();
										
					System.out.print("start(" + start + ")");
					System.out.print(" end(" + end + ")");
					System.out.println(" fire(" + fire + ")");
					System.out.printf("enCnt = %d, blCnt = %d\n", enCnt, blCnt);
				}
				
				if (end) {
					enRemove();
					blRemove();
				}								
				
				draw();
			}
		} catch (InterruptedException e) {
			e.printStackTrace();
		}
	}

	public void blRemove() {
		for (int i=0; i<blList.size(); i++)
			blList.remove(i);		
	}

	public void enRemove() {
		for (int i=0; i<enList.size(); i++)
			enList.remove(i);		
	}

	public void crashChk() {
		Polygon p;
		
		for (int i=0; i<blList.size(); i++) {
			Bullet b = (Bullet) blList.get(i);
			
			for (int j=0; j<enList.size(); j++) {
				Enemy e = (Enemy) enList.get(j);
				
				int[] xpoints = { b.x, b.x+b.WIDTH, b.x+b.WIDTH, b.x };
				int[] ypoints = { b.y, b.y, b.y+b.HEIGHT, b.y+b.HEIGHT };
				
				p = new Polygon(xpoints, ypoints, 4);
				
				if (p.intersects(e.x, e.y, e.WIDTH, e.HEIGHT)) {
					blList.remove(i);
					enList.remove(j);
					score += 10;
					
					break;
				}
			}
		}		
		
		for (int i=0; i<enList.size(); i++) {
			Enemy e = (Enemy) enList.get(i);
			
			int[] xpoints = { x, x+xw, x+xw, x };
			int[] ypoints = { y, y, y+xh, y+xh };
			
			p = new Polygon(xpoints, ypoints, 4);
			
			if (p.intersects(e.x, e.y, e.WIDTH, e.HEIGHT)) {
				enList.remove(i);
				start = false;
				end = true;
			}
		}		
	}

	public void keyControl() {
		
		System.out.printf("x = %d, y = %d\n", x, y);
		
		if (x > 1)
			if (left)
				x -= 1;
		
		if (x+xw < WIDTH-3)
			if (right)
				x += 1;		
	}

	public void fireBullet() {
		if (fire) {
			if (blList.size() < 100) {
				Bullet b = new Bullet(this.x+(xw/2)-1, this.y);
				blList.add(b);
			}
		}	
	}

	public void enCreate() {
		for (int i=0; i<5; i++) {
			double x = Math.random() * (WIDTH - xw);
			double y = Math.random() * 50;
			Enemy en = new Enemy((int)x, (int)y);
			
			//System.out.println("x = " + x + ", y = " + y);
			enList.add(en);
		}		
	}

	public void draw() {
		//Graphics gi = bi.getGraphics();
		Graphics2D g2d = bi.createGraphics();
		
		g2d.setColor(Color.WHITE);
		g2d.fillRect(0, 0, WIDTH, HEIGHT);
		g2d.setColor(Color.black);
		g2d.drawString("Enemy 객체수 : " + enList.size(), 180, 50);
		g2d.drawString("Bullet객체수 : " + blList.size(), 180, 70);
		g2d.drawString("게임 점수    : " + score, 180, 90);
		
		if (!this.start)
			g2d.drawString("게임시작 : Enter", 180, 110);
		
		if (this.end)
			g2d.drawString("G a m e   O V E R", 100, 250);
		
		g2d.fillRect(x, y, xw, xh);
		
		for (int i=0; i<blList.size(); i++) {
			Bullet b = (Bullet) blList.get(i);
			g2d.setColor(Color.BLUE);
			g2d.drawOval(b.x, b.y, b.WIDTH, b.HEIGHT);
	
			if (b.y < 0)
				blList.remove(i);
			
			b.moveBullet();			
		}		
		
		for (int i=0; i<enList.size(); i++) {
			Enemy e = (Enemy) enList.get(i);
			g2d.fillRect(e.x, e.y, e.WIDTH, e.HEIGHT);
			
			if (e.y > HEIGHT)
				enList.remove(i);
			
			e.moveEnemy();
		}
		
		// 자원해제
		g2d.dispose();
		
		Graphics gs = this.getGraphics();
		gs.drawImage(bi, 0, 0, WIDTH, HEIGHT, this);
	}
}