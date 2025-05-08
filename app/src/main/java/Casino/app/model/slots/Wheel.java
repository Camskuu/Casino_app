package Casino.app.model.slots;

import java.util.Random;

import Casino.app.R;
/**
 * Creates and handles the spinning image 'wheel' called by Slots
 * Handles image cycling and delay
 *
 * @author Ryan Vick
 */
public class Wheel extends Thread{
    public interface WheelListener {
        /**
         * called when a new image is selected during spinning
         *
         * @param img ID of the newly selected image
         */
        void NewImage(int img);
    }

    private static int[] imgs = {R.drawable.slot1,R.drawable.slot2,R.drawable.slot3,R.drawable.slot4,R.drawable.slot5,R.drawable.slot6};
    public int currentIndex;
    private WheelListener wheelListener;
    private long frameDuration;
    private long start;
    private boolean isStarted;
    private int previousIndex = -1;
    public int finalImageIndex;
    public boolean isStopped;
    private Random random = new Random();

    /**
     * Constructs a new Wheel instance.
     *
     * @param wheelListener listener to receive image updates.
     * @param frameDuration duration between image frames.
     * @param start delay before spinning begins
     */
    public Wheel(WheelListener wheelListener, long frameDuration, long start){
        this.wheelListener = wheelListener;
        this.frameDuration = frameDuration;
        this.start = start;
        currentIndex = 0;
        isStarted = true;
    }

    //randomly selects next img and checks to make sure its not the same as prior
    public void nextImg(){
        int newIndex;
        do {
            newIndex = random.nextInt(imgs.length);
        } while (newIndex == previousIndex);

        previousIndex = newIndex;
        currentIndex = newIndex;
    }

    //starts the wheels after delay and cycles image after frameDuration
    public void run(){
        try{
            Thread.sleep(start);
        } catch (InterruptedException e){

        }

        while(isStarted){
            try {
                Thread.sleep(frameDuration);
            } catch (InterruptedException e) {

            }
            nextImg();
            if(wheelListener != null){
                wheelListener.NewImage(imgs[currentIndex]);
                finalImageIndex = currentIndex;
            }
        }
        isStopped = true;
    }

    //stops wheel
    public void stopWheel(){
        isStarted = false;
    }
}
