import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Area;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;

public class Game extends JPanel implements MouseMotionListener, KeyListener {
	final int maxFishSize=13;
	final double fishSpeedIncrement=0.20;
	final int maxFishCount=70;
	double fishSpeed;
	int fishCount;
	int counter;
	int score;
	int ticks;
	int level;
	ArrayList<Fish> fishes=new ArrayList<>();
	Fish player;
	JFrame frame=new JFrame("Small Fish");
	Timer timer=new Timer(1000/60,null);
	boolean gamePause=false;
	boolean autoRestart=false;

	public Game(int level,int score){
		this.fishSpeed=1+fishSpeedIncrement*level;
		this.fishCount=Math.min(maxFishCount,30+level*2);
		this.level=level;
		this.score=score;
		addMouseMotionListener(this);
		addKeyListener(this);
	}

	@Override
	public void paintComponent(Graphics g){
		super.paintComponent(g);
		for (Fish fish:fishes){
			fish.draw(g);
		}
		player.draw(g);

		g.setFont(new Font("Free Sans",0,48));
		g.drawString(String.format("Score: %d",score),frame.getWidth()-String.valueOf(score).length()*75,100);
		g.drawString(formatTime(),frame.getWidth()/2-50,100);
		g.drawString(String.format("Level: %d",level),100,100);
		g.drawString(String.format("Fish Count: %d",fishCount),frame.getWidth()/2-75,frame.getHeight()-100);

	}

	private String formatTime() {
		long h = ticks / 3600;
		long m = (ticks % 3600) / 60;
		long s = ticks % 60;

		return h > 0
				? String.format("%d:%02d:%02d", h, m, s)
				: String.format("%d:%02d", m, s);
	}
	private void init(){
		gamePause=false;
		counter=0;
		ticks=0;
//		frame=new JFrame();
		Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
		frame.setSize(screen.width, screen.height);
		frame.add(this);
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		frame.setVisible(true);
		setFocusable(true);
		requestFocusInWindow();

		fishes.clear();
		player=new Fish(1,frame.getSize(),true,fishSpeed);
		player.shape.x=frame.getWidth()/2d;
		player.shape.y=frame.getHeight()/2d;

		Random random=new Random();

		for (int i=0;i<fishCount;i++){
			fishes.add(new Fish(random.nextInt(1,maxFishSize),frame.getSize(),false,fishSpeed));
		}

	}

	public boolean playerIntersects(Fish fish){
		Area area1=new Area(fish.shape);
		Area area2=new Area(player.shape);
		area1.intersect(area2);

		return !area1.isEmpty();

	}

	public void start(){
		init();

		Random rand=new Random();
		timer=new Timer(1000/60,null);
		AtomicInteger counter= new AtomicInteger();
		timer.addActionListener(e->{
			repaint();
			ArrayList<Integer> toRemove=new ArrayList<>();

			for (int i=0;i<fishes.size();i++){
				boolean remove=fishes.get(i).move();
				if (remove)toRemove.add(i);
			}

			for (int i=0;i<toRemove.size();i++){
				fishes.remove((int)toRemove.get(i));
				fishes.add(new Fish(rand.nextInt(1,maxFishSize),frame.getSize(),false,fishSpeed));
			}

			checkIntersects();
			checkWin();

			counter.getAndIncrement();
			if (counter.get()%60==0){
				score+=level;
			}
			ticks++;

		});timer.start();

	}

	public void die(){
		pauseGame();
		Sound.play(Sound.SoundType.death);
		if (autoRestart){
			try {
				Thread.sleep(750);
			} catch (InterruptedException e) {
				e.printStackTrace();
			}

			start();
			return;
		}
		JDialog dialog=new JDialog(frame,"dialog",false);
		dialog.setVisible(true);
		dialog.setTitle("You got eaten!");
		dialog.setSize(new Dimension(500,350));
		dialog.setLocationRelativeTo(frame);
		dialog.setLocation(new Point(frame.getWidth()/2-dialog.getWidth()/2,frame.getHeight()/2-dialog.getHeight()/2));
		JPanel main=new JPanel();
		main.setLayout(new GridLayout(2,1));
		JPanel top=new JPanel();
		JLabel label=new JLabel(String.format("<html>You got eaten! Keep going?</html>",score));
		label.setFont(new Font("Free Sans",0,32));
		top.add(label);
		main.add(top);
		JPanel bottom=new JPanel(new GridLayout(1,3));
		JButton yes=new JButton("yes"),no=new JButton("no (quit)"),autoRestartButton=new JButton("<html>Yes, and enable auto-restart (don't show this again)</html>");
		yes.setFont(new Font("Free Sans",0,18));
		no.setFont(new Font("Free Sans",0,18));
		yes.setBackground(Color.GREEN);
		no.setBackground(Color.RED);
		autoRestartButton.setFont(new Font("Free Sans",0,18));
		autoRestartButton.setBackground(Color.YELLOW);

		yes.addActionListener(e->{
			dialog.dispose();

			start();
		});

		no.addActionListener(e->{
			dialog.dispose();
			frame.dispose();
		});

		autoRestartButton.addActionListener(e->{
			dialog.dispose();

			autoRestart=true;
			start();
		});

		bottom.add(yes);
		bottom.add(no);
		bottom.add(autoRestartButton);
		main.add(bottom);
		dialog.add(main);
	}

	public void checkIntersects(){
		Fish toRemove=null;
		for (int i=0;i<fishes.size();i++){
			Fish cur=fishes.get(i);
			if (playerIntersects(cur)){
				if (cur.size>player.size){
					die();
					return;

				}
				else{
					player.incSize();
					toRemove=cur;
					score+=cur.size;
					Sound.play(Sound.SoundType.chomp);
					break;

				}

			}
		}
		if (toRemove!=null)fishes.remove(toRemove);

	}

	public void checkWin(){
		if (fishes.isEmpty()){
			try{
				FileWriter writer=new FileWriter(System.getProperty("user.home")+"/.small-fish/info.txt");
				writer.write(String.valueOf(level+1)+"\n"+String.valueOf(score));
				writer.close();

			} catch (Exception e) {
				e.printStackTrace();
			}
			pauseGame();
			Sound.play(Sound.SoundType.level_up);
			try{
				Thread.sleep(1000);
			}catch (InterruptedException e){
				e.printStackTrace();
			}
			fishSpeed+=fishSpeedIncrement;
			level++;
			if (fishCount<maxFishCount) {
				fishCount += 2;
			}
			frame.dispose();
			start();


		}
	}

	public void pauseGame(){
		gamePause=true;
		timer.stop();
	}

	@Override
	public void mouseDragged(MouseEvent mouseEvent) {

	}

	@Override
	public void mouseMoved(MouseEvent mouseEvent) {
		if (gamePause)return;
		Point p=new Point(mouseEvent.getX(),mouseEvent.getY());
		int factor=(player.size*10)/2;
		if (p.x>=factor && p.x<frame.getWidth()-factor && p.y>=factor && p.y<frame.getHeight()-factor){
			player.shape.x=p.x-factor;
			player.shape.y=p.y-factor;
			repaint();

		}
	}

	@Override
	public void keyTyped(KeyEvent keyEvent) {

	}

	@Override
	public void keyPressed(KeyEvent keyEvent) {
		if (keyEvent.getKeyCode()==KeyEvent.VK_ESCAPE){
			if (gamePause){
				gamePause=false;
				timer.start();
			}
			else{
				pauseGame();
			}
		}
	}

	@Override
	public void keyReleased(KeyEvent keyEvent) {

	}
}
