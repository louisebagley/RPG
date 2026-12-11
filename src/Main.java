import java.awt.*;
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;
import javax.swing.*;

public class Main extends JFrame{
	private static final int WIDTH =1800;
	private static final int HEIGHT=1600;
	
	public Main () {
		super("KeyListener Demo");
		setSize(WIDTH, HEIGHT);
		Game play = new Game();
		((Component) play).setFocusable(true);
		
		Color RoyalBlue = new Color(138,154,91);
		
		
		setBackground(RoyalBlue);
		
		
		getContentPane().add(play);
		
		setVisible(true);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		addWindowListener(new WindowListener(){   
			public void windowClosing(WindowEvent e) {   
				
				play.writeFile();
			}   
			public void windowClosed(WindowEvent e) {
				
			}   
			public void windowOpened(WindowEvent e) {
				play.createFile();
				play.readFile();
			}   
			public void windowIconified(WindowEvent e) {}   
			public void windowDeiconified(WindowEvent e) {}   
			public void windowActivated(WindowEvent e) {}   
			public void windowDeactivated(WindowEvent e) {}   
		});
	}

	public static void main(String[] args) {
		Main run = new Main();
	



	}

	


}