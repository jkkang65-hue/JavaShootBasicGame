public class Enemy {

	int x, y;
	int WIDTH = 10, HEIGHT = 10;
	
	public Enemy(int x, int y) {
		this.x = x;
		this.y = y;
	}

	public void moveEnemy() {
		y++;
	}
}