import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import javax.swing.*;
import java.util.Queue;
import java.util.Scanner;
import java.util.LinkedList;   
import java.util.Iterator;
import java.util.Collections;                                                   


public class Game extends JPanel  implements Runnable, KeyListener, MouseListener, MouseMotionListener{
	
	
	private BufferedImage back;
	private ArrayList<Characters> displayChars;
	private String level;
	private Characters mainChar;
    private int key;
    private boolean W = false;
    private boolean A = false;
    private boolean S = false;
    private boolean D = false;
    private boolean win = false;
    private Background bg;
    private ImageIcon background;
    private File saveFile;
    private ImageIcon ogbg;
    private double zoom = 2.0;
	private int selected = 0;
	private ArrayList <Weapons> rangeAttack;
	private Queue<Enemy> enemies;
	private ArrayList<Weapons> enemyAttacks;
    private long lastEnemyShot = 0;
    private ArrayList<Question> questions = new ArrayList<Question>();
    private Question currentQuestion;
    private int questionIndex = 0;
    private int score = 0;
    private int highScore = 0;
    private String name = "Player";
		
		
private class Question {
    private String questionText;
    private String[] options;
    private int correctOptionIndex;

    public Question(String q, String[] a, int correct) {
        this.questionText = q;
        this.options = a;
        this.correctOptionIndex = correct;
        
    }
}

	
	public Game() {
		rangeAttack = new ArrayList<Weapons>();
		ogbg = new ImageIcon("ogbg.png");
		this.addKeyListener(this);
		this.addMouseListener(this);
		this.addMouseMotionListener(this);
        this.setFocusable(true);
        SwingUtilities.invokeLater(() -> this.requestFocusInWindow());
		new Thread(this).start();
        saveFile = new File("savegame.txt");
        createFile();
        readFile();
        loadQuestions();
		enemies = setEs();
		rangeAttack = new ArrayList<Weapons>();
        enemyAttacks = new ArrayList<Weapons>();
		
		
		displayChars = setupChars();
		for(Characters c: displayChars) {
			System.out.println(c.toString());
		}
		level="start";
		mainChar = displayChars.get(0);
	}
	public ArrayList<Characters> setupChars(){
		ArrayList<Characters> temp = new ArrayList<Characters>();
		temp.add(new Santa(25,450,400,400));
		temp.add(new MrsClaus(450,450,400,400));
        temp.add(new Elf(850,450,400,400));
		temp.add(new Kid(1250,450,400,400));



    return temp; 

	}

    public void createFile() {

        try {
if(saveFile.createNewFile()){
    System.out.println("File created.");
}
else {
    System.out.println("File already exists.");
        }
    }

        catch(IOException e) {
            System.out.println("Error creating file:");
            e.printStackTrace();
        }
    }

    public void readFile() {
        try {
            Scanner scanner = new Scanner(saveFile);
            while (scanner.hasNextLine()) {
                if(scanner.hasNextInt())
                highScore = Integer.parseInt(scanner.nextLine());
            else
                name=scanner.nextLine();
            }
            scanner.close();
        } catch (IOException e) {
           highScore=0;
        }
    }

    public void writeFile() {
        try {
            FileWriter writer = new FileWriter(saveFile);
            System.out.println("score: " + score + " highScore: " + highScore);
           if(score>highScore){
writer.write(""+score);
           } else{
            writer.write(""+highScore);
           }
          
            writer.close();
            System.out.println("Data written to file.");
        } catch (IOException e) {
            System.out.println("Error writing to file:");
            e.printStackTrace();
        }
    }

//AI helped me debug old loadQuestions
private void loadQuestions() {
    System.out.println("TEST: LOADQUESTIONS METHOD RUNNING");
    try {
        File questionFile = new File("questions.txt");

        System.out.println("QUESTIONS FILE PATH: " + questionFile.getAbsolutePath());
        System.out.println("QUESTIONS FILE EXISTS: " + questionFile.exists());

        Scanner scanner = new Scanner(questionFile);
        ArrayList<String> lines = new ArrayList<String>();

        while (scanner.hasNextLine()) {
            String line = scanner.nextLine().trim();

            if (!line.isEmpty()) {
                lines.add(line);
            }
        }

        scanner.close();

        System.out.println("NONBLANK LINES FOUND: " + lines.size());

        for (int i = 0; i + 5 < lines.size(); i += 6) {
            String q = lines.get(i);

            String[] answers = {
                lines.get(i + 1),
                lines.get(i + 2),
                lines.get(i + 3),
                lines.get(i + 4)
            };

            int correct = Integer.parseInt(lines.get(i + 5));

            questions.add(new Question(q, answers, correct));
        }

        System.out.println("QUESTIONS SUCCESSFULLY LOADED: " + questions.size());

        Collections.shuffle(questions);

    } catch (Exception e) {
        e.printStackTrace();
    }
}

private void showNextQuestion() {
    if (questions.isEmpty()) {
        System.out.println("No questions available.");
        return;
    }

if (questionIndex >= questions.size()) {
    Collections.shuffle(questions);
    questionIndex = 0;
}

currentQuestion = questions.get(questionIndex);
questionIndex++;

level = "question";

requestFocusInWindow();

}



public Queue<Enemy> setEs() {
		// TODO Auto-generated method stub
		Queue<Enemy> temp = new LinkedList<Enemy>();
		
	temp.add(new Scrooge(800, 200));
	temp.add(new Grinch(1200, 500));
    temp.add(new Scrooge(1000, 800));
    temp.add(new Grinch(1500, 100));
		return temp;
	}

	private void checkProjectileHits() {
    if (enemies == null || enemies.isEmpty()) {
        return;
    }

    Enemy enemy = enemies.peek();

    Iterator<Weapons> iterator = rangeAttack.iterator();

    while (iterator.hasNext()) {
        Weapons projectile = iterator.next();

        Rectangle projectileRect = new Rectangle(
            projectile.getX(),
            projectile.getY(),
            projectile.getW(),
            projectile.getH()
        );

        Rectangle enemyRect = new Rectangle(
            enemy.getX(),
            enemy.getY(),
            enemy.getW(),
            enemy.getH()
        );

        if (projectileRect.intersects(enemyRect)) {

         
            enemy.takeDamage(projectile.getDamage());

            iterator.remove();

            if (enemy.getHealth() <= 0) {
                enemies.remove();
            }

            return;
        }
    }
}
	

public void run() {
    try {
        while (true) {
            Thread.sleep(16);

            moveSanta();

            repaint();
        }
    } catch (Exception e) {
        e.printStackTrace();
    }
}

	  
	  public  void paint(Graphics g){
	  
		  Graphics2D  twoDgraph= (Graphics2D)g;
		
		if(back==null)
		   back = (BufferedImage)(createImage(getWidth(),getHeight()));


		Graphics g2d = back.createGraphics();
	
		
		g2d.clearRect(0,0,getSize().width, getSize().height);
		//start coding here
		
		switch(level) {
			case "start":
				drawStart(g2d);
                drawStats(g2d);
                g2d.drawString("High Score: " + highScore,20, 260);
				g2d.setFont(new Font("Broadway", Font.BOLD, 120));
				g2d.setColor(Color.RED);
				g2d.drawString("Christmas RPG!", 20, 200);
			break;
			case "explore":

    if (ogbg != null && mainChar != null) {

        Graphics2D exploreG = (Graphics2D) g2d.create();

        double cameraX =
            getWidth() / 2.0
            - (mainChar.getX() + mainChar.getW() / 2.0) * zoom;

        double cameraY =
            getHeight() / 2.0
            - (mainChar.getY() + mainChar.getH() / 2.0) * zoom;

        exploreG.translate(cameraX, cameraY);
        exploreG.scale(zoom, zoom);

        exploreG.drawImage(
            ogbg.getImage(),
            0,
            0,
            this
        );

        mainChar.drawChar(exploreG);

        exploreG.dispose();
    }

    g2d.setColor(Color.WHITE);
    g2d.setFont(new Font("Arial", Font.BOLD, 24));
    g2d.drawString("Explore the Christmas Village!", 20, 35);
    g2d.drawString("WASD: Move   Q: Questions", 20, 70);
    g2d.drawString("Score: " + score, 20, 110);
    g2d.drawString("High Score: " + highScore,20, 150);

    break;

    case "question":
        drawQuestion(g2d);
        g2d.drawString("High Score: " + highScore,50, 100);
        break;


			case "game":
                g2d.setColor(Color.WHITE);
    g2d.setFont(new Font("Arial", Font.BOLD, 30));
    
    Image backgroundImage = background.getImage();
    g2d.drawImage(backgroundImage, bg.getX(), 0, getWidth(), getHeight(), this);
    g2d.drawImage(backgroundImage, bg.getX() + getWidth(), 0,
            getWidth(), getHeight(), this);
bg.move();

		if(!enemies.isEmpty()){
			enemies.peek().drawCharAndWeap(g2d);
	}
		else{
			g2d.setColor(Color.GREEN);
    g2d.setFont(new Font("Arial", Font.BOLD, 20));
			g2d.drawString("Monster defeated! Press space to return to question screen.", 100, 500);
		}	

if (mainChar != null) {
        mainChar.drawChar(g2d);
    }
	Iterator<Weapons> iterator = rangeAttack.iterator();

while (iterator.hasNext()) {
    Weapons w = iterator.next();

    w.drawMove(g2d);
    w.move();
}

checkProjectileHits();

fireEnemyWeapons();

Iterator<Weapons> enemyIterator = enemyAttacks.iterator();

while (enemyIterator.hasNext()) {

    Weapons projectile = enemyIterator.next();

    projectile.drawMove(g2d);
    projectile.move();

    if (projectile.getX() + projectile.getW() < 0) {
        enemyIterator.remove();
        continue;
    }

    if (mainChar != null) {

        Rectangle projectileRect = new Rectangle(
            projectile.getX(),
            projectile.getY(),
            projectile.getW(),
            projectile.getH()
        );

        Rectangle playerRect = new Rectangle(
            mainChar.getX(),
            mainChar.getY(),
            mainChar.getW(),
            mainChar.getH()
        );

        if (projectileRect.intersects(playerRect)) {

            mainChar.takeDamage(projectile.getDamage());

            enemyIterator.remove();
        }
    }
	
if (mainChar != null && mainChar.getHealth() <= 0) {
    g2d.setColor(Color.RED);
    g2d.setFont(new Font("Arial", Font.BOLD, 60));
    g2d.drawString("GAME OVER! Press T to reset.", 300, 250);
}
}

if (mainChar != null) {
    g2d.setColor(Color.WHITE);
    g2d.setFont(new Font("Arial", Font.BOLD, 24));

    g2d.drawString(
        "Health: " + mainChar.getHealth(),
        20,
        40
    );
    g2d.drawString("Uh oh! You answered incorrectly. Defeat the bad guys to return to the question screen!", 100, 100);
    g2d.drawString("This puts you in a vulnerable position... lose all your health and you lose the game :(", 130, 140);
}
	
				break;
		}

		twoDgraph.drawImage(back, null, 0, 0);
	
	}


//AI told me how to do draw the rectangles!

private Rectangle getAnswerBounds(int i) {

    int boxW = getWidth() / 2 - 60;
    int boxH = 70;

    int x = 40 + (i % 2) * (boxW + 40);
    int y = 300 + (i / 2) * 100;

    return new Rectangle(x, y, boxW, boxH);
}


private void drawQuestion(Graphics g2d) {

    if (currentQuestion == null) return;

    g2d.setColor(new Color(138, 154, 91));
    g2d.fillRect(0, 0, getWidth(), getHeight());

    g2d.setColor(Color.WHITE);
    g2d.setFont(new Font("Arial", Font.BOLD, 35));

    g2d.drawString(currentQuestion.questionText, 50, 150);

    g2d.setFont(new Font("Arial", Font.BOLD, 25));

    for (int i = 0; i < 4; i++) {

        Rectangle r = getAnswerBounds(i);

        g2d.setColor((Color.RED));
        g2d.fillRoundRect(
            r.x, r.y, r.width, r.height, 20, 20
        );

        g2d.setColor(Color.WHITE);

        g2d.drawString(
            (i + 1) + ". " + currentQuestion.options[i],
            r.x + 15,
            r.y + 43
        );
    }

    g2d.setColor(Color.YELLOW);
    g2d.setFont(new Font("Arial", Font.BOLD, 25));
    g2d.drawString("Score: " + score, 50, 50);
}


	private void drawStart(Graphics g2d) {
		 g2d.setColor(Color.WHITE);

    for(int i = 0; i < displayChars.size(); i++) {
        Characters c = displayChars.get(i);

        c.drawChar(g2d);
        if(i == selected) {
            g2d.setColor(Color.YELLOW);
            g2d.drawRect(
                c.getX() - 5,
                c.getY() - 5,
                c.getW() + 10,
                c.getH() + 10
            );
           
            g2d.setColor(Color.WHITE);
        }

	}
}

public void initializeBackground() {
    bg= new Background(getWidth());
    background = new ImageIcon(bg.getBackground());
}

private void fireEnemyWeapons() {

    if (enemies == null || enemies.isEmpty()) {
        return;
    }

    Enemy enemy = enemies.peek();

    if (enemy.getWeapon() == null) {
        return;
    }

    long currentTime = System.currentTimeMillis();

    if (currentTime - lastEnemyShot >= 1500) {

        Weapons enemyWeapon = enemy.getWeapon();

        Weapons projectile = new Weapons(
            enemyWeapon.getDamage(),
            enemyWeapon.getAttackSpeed(),
            enemyWeapon.getPic(),
            enemy.getX() +enemyWeapon.getW() / 2,
            enemy.getY() + enemyWeapon.getH() / 2,
            enemyWeapon.getW(),
            enemyWeapon.getH()
        );

        double targetX = mainChar.getX() + mainChar.getW() / 2.0;
        double targetY = mainChar.getY() + mainChar.getH() / 2.0;

        double startX = enemy.getX() + enemy.getW() / 2.0;
        double startY = enemy.getY() + enemy.getH() / 2.0;

        double distance = Math.hypot(targetX - startX, targetY - startY);

        if (distance > 0) {
            projectile.setDx((int) Math.round(
                (targetX - startX) / distance * 7
            ));

            projectile.setDy((int) Math.round(
                (targetY - startY) / distance * 7
            ));
        }

        enemyAttacks.add(projectile);

        lastEnemyShot = currentTime;
    }
}



private void drawStats(Graphics g2d) { 
	
	Characters selectedChar = displayChars.get(selected); 
	g2d.setFont(new Font("Broadway", Font.BOLD, 50));
    g2d.setColor(Color.WHITE); 
    g2d.drawString("Range: " + selectedChar.getRange(), 1150, 100); 
    g2d.drawString("Attack: " + selectedChar.getAttack(), 1150, 150); 
    g2d.drawString("Health: " + selectedChar.getHealth(), 1150, 200);
 g2d.drawString("Defense: " + selectedChar.getDefense(), 1150, 250);
  g2d.drawString("Speed: " + selectedChar.getSpeed(), 1150, 300);
g2d.drawString("Weapon: " + selectedChar.getWeapon().toString(), 1150, 350); 
}


	  @Override
	  public void mouseDragged(MouseEvent e) {
		// TODO Auto-generated method stub
	//	throw new UnsupportedOperationException("Unimplemented method 'mouseDragged'");
	  }

	  @Override
	  public void mouseMoved(MouseEvent e) {
		// TODO Auto-generated method stub
		//throw new UnsupportedOperationException("Unimplemented method 'mouseMoved'");
	  }

	  @Override
public void mouseClicked(MouseEvent e) {

    if (level.equals("question")) {
       for (int i = 0; i <4; i++){
        Rectangle r = getAnswerBounds(i);
        if (r.contains(e.getPoint())) {

            if (i + 1 == currentQuestion.correctOptionIndex) {
                score+=10;
                if(score>highScore){
                    //highScore=score;
                    //writeFile();
                }
                level = "explore";
            }
       
       else {
    enemies = setEs();

    enemyAttacks.clear();
    rangeAttack.clear();

    level = "game";
    initializeBackground();
    lastEnemyShot = 0;
}

              //  requestFocusInWindow();
               // repaint();

                break;
       }
       }
    }
}


	  @Override
	  public void mousePressed(MouseEvent e) {
		// TODO Auto-generated method stub
		//throw new UnsupportedOperationException("Unimplemented method 'mousePressed'");
	  }

	  @Override
	  public void mouseReleased(MouseEvent e) {
		// TODO Auto-generated method stub
		//throw new UnsupportedOperationException("Unimplemented method 'mouseReleased'");
	  }

	  @Override
	  public void mouseEntered(MouseEvent e) {
		// TODO Auto-generated method stub
		////throw new UnsupportedOperationException("Unimplemented method 'mouseEntered'");
	  }

	  @Override
	  public void mouseExited(MouseEvent e) {
		// TODO Auto-generated method stub
		//throw new UnsupportedOperationException("Unimplemented method 'mouseExited'");
	  }

	  @Override
	  public void keyTyped(KeyEvent e) {
		// TODO Auto-generated method stub
		//throw new UnsupportedOperationException("Unimplemented method 'keyTyped'");
	  }

      private void santaMovement() {

    boolean moving = (W || A || S || D);

    if (mainChar instanceof Santa) {
        ((Santa) mainChar).setWalking(
            moving && (level.equals("explore") || level.equals("game"))
        );
    }

    if (mainChar instanceof MrsClaus) {
        ((MrsClaus) mainChar).setWalking(
            moving && (level.equals("explore") || level.equals("game"))
        );
    }

    if (mainChar instanceof Kid) {
        ((Kid) mainChar).setWalking(
            moving && (level.equals("explore") || level.equals("game"))
        );
    }

    if (mainChar instanceof Elf) {
        ((Elf) mainChar).setWalking(
            moving && (level.equals("explore") || level.equals("game"))
        );
    }
}
      private void moveSanta() {
    if (mainChar == null) return;

    if (level.equals("explore") || level.equals("game")) {
        int moveSpeed = 2;

        if (W) mainChar.setY(mainChar.getY() - moveSpeed);
        if (S) mainChar.setY(mainChar.getY() + moveSpeed);
        if (A) mainChar.setX(mainChar.getX() - moveSpeed);
        if (D) mainChar.setX(mainChar.getX() + moveSpeed);

        if (level.equals("explore")) {
            int mapWidth = ogbg.getIconWidth();
            int mapHeight = ogbg.getIconHeight();
        

        if (mainChar.getX() < 0) mainChar.setX(0);
        if (mainChar.getY() < 0) mainChar.setY(0);

           if (mainChar.getX() + mainChar.getW() > mapWidth)
                mainChar.setX(mapWidth - mainChar.getW());

            if (mainChar.getY() + mainChar.getH() > mapHeight)
                mainChar.setY(mapHeight - mainChar.getH());
        }

        santaMovement();
    }
}

	@Override
public void keyPressed(KeyEvent e) {

    key = e.getKeyCode();
System.out.println(key);
    if(key== KeyEvent.VK_W)
        W = true;
   if (key== KeyEvent.VK_A) 
        A = true;
    if(key== KeyEvent.VK_S)
        S = true;
    if(key== KeyEvent.VK_D)
        D = true;

    
    

    

    if (level.equals("start")) {

        if (key == KeyEvent.VK_RIGHT) {
            selected = (selected + 1) % displayChars.size();
        }

        if (key == KeyEvent.VK_LEFT) {
            selected = (selected - 1 + displayChars.size()) % displayChars.size();
        }

        if (key == KeyEvent.VK_SPACE && level.equals("start")) {

            mainChar = displayChars.get(selected);

	    mainChar.setW(100);
    mainChar.setH(100);

    mainChar.setX(500);
    mainChar.setY(300);

 
    level = "explore";

    requestFocusInWindow();
        }
	}

 

if (level.equals("explore") && key == KeyEvent.VK_Q) {
    System.out.println("Q pressed!");
    System.out.println("Current question index: " + questions.size());
    showNextQuestion();
    repaint();
    requestFocusInWindow();
}
if (level.equals("explore") && key == KeyEvent.VK_B) {
    level = "game";
    initializeBackground();
    lastEnemyShot = 0;
    requestFocusInWindow();
}
	if (level.equals("game") && mainChar != null
        && key == KeyEvent.VK_R) {

    if (mainChar.getWeapon() instanceof range) {

        rangeAttack.add(new Weapons(
            mainChar.getWeapon().getDamage(),
            mainChar.getWeapon().getAttackSpeed(),
            mainChar.getWeapon().getPic(),
            mainChar.getX() + mainChar.getW(),
            mainChar.getY(),
            mainChar.getWeapon().getW(),
            mainChar.getWeapon().getH()
        ));

        System.out.println("Added projectile");
    }
}

if (level.equals("game")
        && key == KeyEvent.VK_SPACE
        && enemies.isEmpty()) {

    enemyAttacks.clear();
    rangeAttack.clear();

    showNextQuestion();

  //  repaint();
    requestFocusInWindow();
}
	
if ((level.equals("explore") || level.equals("game"))
        && mainChar != null) {

    int moveSpeed = 10;

  
santaMovement();
   
if (key == KeyEvent.VK_T) {
if(score>highScore){
                    highScore=score;
                    writeFile();
                }
    score = 0;
    questionIndex = 0;
    currentQuestion = null;

    selected = 0;
    displayChars = setupChars();
    mainChar = displayChars.get(0);

    W = false;
    A = false;
    S = false;
    D = false;

    rangeAttack.clear();
    enemyAttacks.clear();
    enemies = setEs();

    lastEnemyShot = 0;

  
    level = "start";

    background = null;
    bg = null;

   // repaint();
    requestFocusInWindow();
}
        }
}

	  @Override
	  public void keyReleased(KeyEvent e) {
		// TODO Auto-generated method stub
		//throw new UnsupportedOperationException("Unimplemented method 'keyReleased'");

        int releasedKey = e.getKeyCode();
        if (releasedKey == KeyEvent.VK_W)
            W = false;
   if (releasedKey == KeyEvent.VK_A)
            A = false;
    if (releasedKey == KeyEvent.VK_S)
            S = false;
 if (releasedKey == KeyEvent.VK_D)
            D = false;
        
 santaMovement();
	  }
}