import java.awt.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Scanner;
import java.io.*;

public class Main {
	public static void main(String args[]){
		Scanner sc=new Scanner(System.in);
		int level=1,score=0;

		String home=System.getProperty("user.home");

		Path filePath=Path.of(home,".small-fish","info.txt");
		try {
			Files.createDirectories(filePath.getParent());
		} catch (IOException e) {
			e.printStackTrace();
		}

		if (Files.notExists(filePath)){
			try{
				Files.createFile(filePath);
				FileWriter writer=new FileWriter(String.format("%s/.small-fish/info.txt",home));

				writer.write(String.valueOf(level)+"\n0");
				writer.close();

			} catch (Exception e) {
				e.printStackTrace();
			}
		}
		else{
			try {
				FileReader reader=new FileReader(String.format("%s/.small-fish/info.txt",home));
				String lines[]=reader.readAllAsString().split("\\r?\\n");
				level=Integer.parseInt(lines[0]);
				score=Integer.parseInt(lines[1]);

				reader.close();

			} catch (Exception e) {
				throw new RuntimeException(e);
			}
		}

		Game game=new Game(level,score);
		game.start();



	}
}
