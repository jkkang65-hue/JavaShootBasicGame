
public class Main {

	public static void main(String[] args) {

		//System.out.println("Game is started...");
		
		// Method #1
//		Thread t = new Thread(new Shoot());
//		t.start();
		
		// Method #2
		(new Thread(new Shoot())).start();
	}
}