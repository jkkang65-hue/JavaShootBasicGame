/*
 * OscilloScope Ver 1.01
 *
 * Updated in March 1st, 2020
 * 
 */

public class OscilloScopeMain {

	public static void main(String[] args) {

		(new Thread(new OscilloScope())).start();
	}
}
