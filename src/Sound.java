public class Sound {
	public enum SoundType{
		chomp,
		death,
		level_up;
	}
	public static void play(SoundType type){
		try {
			new ProcessBuilder("pw-play", String.format("%s.wav",type.toString())).start();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

}