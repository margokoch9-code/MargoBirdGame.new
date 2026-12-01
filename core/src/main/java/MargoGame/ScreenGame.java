package MargoGame;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.ScreenUtils;

import java.util.Random;

public class ScreenGame implements Screen {

    final int MENU = 0;
    final int GAME = 1;
    final int RESTART = 2;
    int state = MENU;

    MyGdxGame myGdxGame;
    Bird bird;
    Tube[] tubes;
    int gamePoints;
    PointCounter pointCounter;
    MovingBackground background;
    MovingBackground restartBackground;

    BitmapFont font;
    Texture buttonTexture;

    Vector3 touch = new Vector3();
    float fade;
    float menuTime;

    // жизни
    final int MAX_LIVES = 3;
    int lives;
    float hurtTime;          // сколько секунд птица ещё неуязвима после удара
    Texture heartFull;
    Texture heartEmpty;

    // сердце, которое можно подобрать
    boolean heartActive;     // есть ли сейчас сердце на экране
    int heartX, heartY;
    final int HEART_CHANCE = 10;   // шанс в процентах, что в новой трубе будет сердце
    Random random = new Random();

    ScreenGame(MyGdxGame myGdxGame) {
        this.myGdxGame = myGdxGame;
        bird = new Bird(0, 360, 4, 75, 60);
        tubes = new Tube[10];
        for (int i = 0; i < tubes.length; i++) {
            tubes[i] = new Tube(0, 0);
        }
        resetTubes();

        pointCounter = new PointCounter(0, 680);
        background = new MovingBackground("game_bg.png");
        restartBackground = new MovingBackground("restart_bg.png");

        font = new BitmapFont(Gdx.files.internal("font.fnt"));
        buttonTexture = new Texture("button_bg.png");
        heartFull = new Texture("heart_full.png");
        heartEmpty = new Texture("heart_empty.png");
    }

    void resetTubes() {
        Random r = new Random();
        for (int i = 0; i < tubes.length; i++) {
            tubes[i].x = i * 250 + 500;
            tubes[i].y = -490 + r.nextInt(0, 250);
            tubes[i].isPointReceived = false;
        }
    }

    void startGame() {
        gamePoints = 0;
        bird.x = 0;
        bird.y = 360;
        bird.jump = false;
        resetTubes();
        lives = MAX_LIVES;
        hurtTime = 0;
        heartActive = false;
        state = GAME;
    }

    void loseLife() {
        lives--;
        hurtTime = 1.5f;
        if (lives == 0) {
            state = RESTART;
            fade = 0;
        }
    }

    void spawnHeart(Tube tube) {
        heartX = tube.x + Tube.WIDTH / 2 - 24;
        heartY = tube.y + Tube.HEIGHT + tube.gapHeight / 2 - 24;
        heartActive = true;
    }

    boolean isBirdTouchingHeart() {
        return bird.x < heartX + 48 && bird.x + bird.width > heartX
            && bird.y < heartY + 48 && bird.y + bird.height > heartY;
    }

    void drawLives() {
        for (int i = 0; i < MAX_LIVES; i++) {
            if (i < lives) {
                myGdxGame.batch.draw(heartFull, 20 + i * 60, 20, 48, 48);
            } else {
                myGdxGame.batch.draw(heartEmpty, 20 + i * 60, 20, 48, 48);
            }
        }
    }

    boolean isOverButton(int buttonY) {
        return touch.x > 475 && touch.x < 804 && touch.y > buttonY && touch.y < buttonY + 119;
    }

    void drawText(String text, int scale, float y, float alpha) {
        font.getData().setScale(scale);
        font.setColor(1, 1, 1, alpha);
        font.draw(myGdxGame.batch, text, 0, y, 1280, Align.center, false);
        font.setColor(1, 1, 1, 1);
    }

    void drawButton(String text, int buttonY, float alpha) {
        myGdxGame.batch.setColor(1, 1, 1, alpha);
        myGdxGame.batch.draw(buttonTexture, 475, buttonY, 329, 119);
        myGdxGame.batch.setColor(1, 1, 1, 1);
        drawText(text, 3, buttonY + 88, alpha);
    }

    void moveTubes() {
        for (Tube tube : tubes) {
            tube.move();
        }
    }

    void drawTubes() {
        for (Tube tube : tubes) {
            tube.draw(myGdxGame.batch);
        }
    }

    @Override
    public void show() {
    }

    @Override
    public void render(float delta) {

        /////////////////// НАЖАТИЯ /////////////////////////////
        touch.set(Gdx.input.getX(), Gdx.input.getY(), 0);
        myGdxGame.camera.unproject(touch);

        if (Gdx.input.justTouched()) {
            if (state == MENU) {
                if (isOverButton(280)) startGame();
                else if (isOverButton(130)) Gdx.app.exit();
            } else if (state == GAME) {
                bird.onClick();
            } else if (state == RESTART) {
                if (isOverButton(220)) startGame();
                else if (isOverButton(70)) state = MENU;
            }
        }

        /////////////////// ЛОГИКА /////////////////////////////
        if (state == MENU) {
            background.move();
            moveTubes();
            menuTime += delta;
            bird.x = 602;
            bird.y = 450 + (int) (Math.sin(menuTime * 3) * 15);
        } else if (state == GAME) {
            bird.fly();
            background.move();
            moveTubes();
            hurtTime -= delta;

            for (Tube tube : tubes) {
                if (tube.needAddPoint(bird)) {
                    gamePoints += 10;
                }
                if (hurtTime <= 0 && tube.isHit(bird)) {
                    loseLife();
                }
            }
            if (bird.y < 0 || bird.y > MyGdxGame.SCR_HEIGHT - bird.height) {
                bird.y = 360;
                bird.jump = false;
                if (hurtTime <= 0) {
                    loseLife();
                }
            }

            for (Tube tube : tubes) {
                if (tube.x == 2400 && !heartActive && random.nextInt(0, 100) < HEART_CHANCE) {
                    spawnHeart(tube);
                }
            }
            if (heartActive) {
                heartX -= 5;
                if (heartX < -48) {
                    heartActive = false;
                }
                if (isBirdTouchingHeart()) {
                    heartActive = false;
                    if (lives < MAX_LIVES) {
                        lives++;
                    }
                }
            }
        } else if (state == RESTART) {
            background.move();
            restartBackground.move();
            moveTubes();
            if (bird.y > -bird.height) {
                bird.y -= 12;
            }
            fade += delta * 2;
            if (fade > 1) fade = 1;
        }

        ScreenUtils.clear(0, 0, 1, 1);

        myGdxGame.camera.update();
        myGdxGame.batch.setProjectionMatrix(myGdxGame.camera.combined);

        myGdxGame.batch.begin();
        /////////////////// ОТРИСОВКА ///////////////////////////
        background.draw(myGdxGame.batch);
        if (state == RESTART) {
            myGdxGame.batch.setColor(1, 1, 1, fade);
            restartBackground.draw(myGdxGame.batch);
            myGdxGame.batch.setColor(1, 1, 1, 1);
        }
        drawTubes();

        if (state == MENU) {
            drawText("MARGO BIRD", 5, 650, 1);
            bird.draw(myGdxGame.batch);
            drawButton("PLAY", 280, 1);
            drawButton("EXIT", 130, 1);
        } else if (state == GAME) {
            if (heartActive) {
                myGdxGame.batch.draw(heartFull, heartX, heartY, 48, 48);
            }
            if (hurtTime <= 0 || (int) (hurtTime * 10) % 2 == 0) {
                bird.draw(myGdxGame.batch);
            }
            pointCounter.draw(myGdxGame.batch, gamePoints);
            drawLives();
        } else if (state == RESTART) {
            if (bird.y > -bird.height) {
                bird.draw(myGdxGame.batch);
            }
            drawText("GAME OVER", 5, 650, fade);
            drawText("" + gamePoints, 4, 480, fade);
            drawButton("RESTART", 220, fade);
            drawButton("MENU", 70, fade);
        }
        /////////////////////////////////////////////////////////
        myGdxGame.batch.end();
    }

    @Override
    public void resize(int width, int height) {
    }

    @Override
    public void pause() {
    }

    @Override
    public void resume() {
    }

    @Override
    public void hide() {
    }

    @Override
    public void dispose() {
        bird.dispose();
        for (Tube tube : tubes) {
            tube.dispose();
        }
        background.dispose();
        restartBackground.dispose();
        pointCounter.dispose();
        font.dispose();
        buttonTexture.dispose();
        heartFull.dispose();
        heartEmpty.dispose();
    }
}
