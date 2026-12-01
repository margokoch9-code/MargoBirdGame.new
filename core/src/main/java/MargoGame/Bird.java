package MargoGame;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;

public class Bird {

    int x, y;
    int width, height;

    int speed;
    int jumpHeight;
    final int maxHeightOfJump = 70;
    final int fallSpeed = 3;
    boolean jump;

    int frameCounter;
    Texture[] framesArray;

    public Bird(int x, int y, int speed, int width, int height) {
        this.x = x;
        this.y = y;
        this.speed = speed;
        this.width = width;
        this.height = height;
        frameCounter = 0;

        framesArray = new Texture[]{
            new Texture("bird0.png"),
            new Texture("bird1.png"),
            new Texture("bird2.png"),
            new Texture("bird1.png"),
        };
    }

    void onClick() {
        jump = true;
        jumpHeight = maxHeightOfJump + y;
    }

    void fly() {
        if (y >= jumpHeight) {
            jump = false;
        }

        if (jump) {
            y += speed;
        } else {
            y -= fallSpeed;
        }

        if (y < -height)
            y = -height;

    }

    void draw(Batch batch) {
        int frameMultiplier = 10;
        batch.draw(framesArray[frameCounter / frameMultiplier], x, y, width, height);
        if (frameCounter++ == framesArray.length * frameMultiplier - 1) frameCounter = 0;
    }

    void dispose() {
        for (Texture texture : framesArray) {
            texture.dispose();
        }
    }

}
