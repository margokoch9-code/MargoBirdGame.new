package MargoGame;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.utils.Align;

public class PointCounter {

    int x, y;
    BitmapFont font;

    PointCounter(int x, int y) {
        this.x = x;
        this.y = y;

        font = new BitmapFont(Gdx.files.internal("font.fnt"));
        font.getData().setScale(4);
    }

    void draw(Batch batch, int countOfPoints) {
        font.draw(batch, "" + countOfPoints, x, y, MyGdxGame.SCR_WIDTH, Align.center, false);
    }

    void dispose() {
        font.dispose();
    }
}
