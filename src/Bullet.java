
public class Bullet {
	int x, y;
	int WIDTH = 5, HEIGHT = 5;
	
	public Bullet(int x, int y) {
		this.x = x;
		this.y = y;
	}
	
	public void moveBullet() {
		this.y--;
	}
}