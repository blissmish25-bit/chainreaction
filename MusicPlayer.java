import javax.sound.sampled.*;
import java.io.File;

public class MusicPlayer {

    private Clip clip;

        public void play(String filename) {
        try {
            AudioInputStream audio = AudioSystem.getAudioInputStream(new File(filename));
            clip = AudioSystem.getClip();
            clip.open(audio);
            // Loop forever until you call stop()
            clip.loop(Clip.LOOP_CONTINUOUSLY);
            clip.start();
        } catch (Exception e) {
            System.out.println("Could not load music: " + e.getMessage());
        }
    }

    public void stop() {
        if (clip != null && clip.isRunning()) clip.stop();
    }

    public void toggleMute() {
        if (clip == null) return;
        BooleanControl mute = (BooleanControl) clip.getControl(BooleanControl.Type.MUTE);
        mute.setValue(!mute.getValue());
    }
}