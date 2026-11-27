import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.util.Arrays;
import java.util.Random;

public class Fish {
	int size;
	double velX;
	double velY;
	Color color;
	int maxX;
	int maxY;
	boolean player;
	Ellipse2D.Double shape;

	private enum Side{
		TOP,RIGHT,BOTTOM,LEFT
	}

	public Fish(int size, Dimension dimension, boolean player, double speed){
		this.player=player;
		final Color[] colors={Color.RED,Color.BLUE,Color.GRAY,Color.ORANGE,Color.GREEN,Color.MAGENTA};
		this.maxX=dimension.width;
		this.maxY=dimension.height;
		Random rand=new Random();
		this.size=size;
		this.color=colors[rand.nextInt(colors.length)];

		if (player){
			int x=maxX/2,y=maxY/2;
			shape=new Ellipse2D.Double(x,y,size*10,size*10);
			return;
		}
		int x=rand.nextInt(dimension.width-size*10);
		int y=rand.nextInt(dimension.height-size*10);

		Side side=switch (rand.nextInt(4)){
			case 0->Side.TOP;
			case 1->Side.BOTTOM;
			case 2->Side.LEFT;
			case 3->Side.RIGHT;
			default -> throw new IllegalStateException("Unexpected value");
		};
		double maxMin=-speed;
		double maxMax=-maxMin;
		switch (side){
			case TOP -> {
				y=0;
				velX= rand.nextDouble(maxMin,maxMax);
				velY=rand.nextDouble(1,maxMax);
			}
			case LEFT -> {
				x=0;
				velX= rand.nextDouble(1,maxMax);
				velY=rand.nextDouble(maxMin,maxMax);
			}
			case RIGHT -> {
				x=maxX-size*10;
				velX= rand.nextDouble(maxMin,-1);
				velY=rand.nextDouble(maxMin,maxMax);

			}
			case BOTTOM -> {
				y=maxY-size*10;
				velX= rand.nextDouble(maxMin,maxMax);
				velY=rand.nextDouble(maxMin,-1);

			}
		}

		shape=new Ellipse2D.Double(x,y,size*10,size*10);

	}

	public void incSize(){
		size++;
		shape.width=shape.height=size*10;
	}

	public double radius(){
		return (size*10)/2d;
	}

	public boolean move(){
		shape.x+=velX;
		shape.y+=velY;

		return shape.x >= maxX || shape.y >= maxY || shape.x+size*10<0 || shape.y+size*10<0;
	}

	public void draw(Graphics g){
		Graphics2D g2d=(Graphics2D) g;
		g2d.setColor(this.color);
		g2d.fill(shape);
		if (player) {
			g2d.setColor(Color.BLACK);
			g2d.draw(shape);
		}
	}
}
