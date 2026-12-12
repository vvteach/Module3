package ru.samsung.gamestudio;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.physics.box2d.Box2D;
import com.badlogic.gdx.physics.box2d.World;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import ru.samsung.gamestudio.objects.ShipObject;
import ru.samsung.gamestudio.objects.TrashObject;

import java.util.ArrayList;

public class Main extends ApplicationAdapter {
    private SpriteBatch batch;
    private World world;
    private ShipObject ship, ship2;
    private FitViewport viewport;
    private float accumulator;
    ArrayList<TrashObject> trashArray;
    GameSession gameSession;
    ContactManager contactManager;


    @Override
    public void create() {
        Box2D.init();
        world = new World(new Vector2(0, 0), true);
        batch = new SpriteBatch();
        viewport = new FitViewport(GameSettings.SCREEN_WIDTH, GameSettings.SCREEN_HEIGHT, new OrthographicCamera());
        viewport.apply(true);
        ship = new ShipObject(GameSettings.SCREEN_WIDTH / 2, 150, GameSettings.SHIP_WIDTH, GameSettings.SHIP_HEIGHT, "textures/ship.png", world);
        //ship2 = new ShipObject(GameSettings.SCREEN_WIDTH / 2, 150 + ship.height, GameSettings.SHIP_WIDTH, GameSettings.SHIP_HEIGHT, "textures/ship.png", world);
        gameSession = new GameSession();
        trashArray = new ArrayList<TrashObject>();
        contactManager = new ContactManager(world);
    }

    @Override
    public void render() {
        if (Gdx.input.isTouched()) ship.move(viewport.unproject(new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0)));
        accumulator += Math.min(Gdx.graphics.getDeltaTime(), 0.25f);
        while (accumulator >= GameSettings.STEP_TIME) {
            world.step(GameSettings.STEP_TIME, GameSettings.VELOCITY_ITERATIONS, GameSettings.POSITION_ITERATIONS);
            accumulator -= GameSettings.STEP_TIME;
        }
        if (gameSession.shouldSpawnTrash()) {
            TrashObject trashObject = new TrashObject(
                GameSettings.TRASH_WIDTH, GameSettings.TRASH_HEIGHT,
                "textures/trash.png",
                world
            );
            trashArray.add(trashObject);
        }

        // ДВИЖЕНИЕ МУСОРА
        updateTrash();




        // РИСОВАНИЕ
        ScreenUtils.clear(0.15f, 0.15f, 0.2f, 1f);
        viewport.apply();
        batch.setProjectionMatrix(viewport.getCamera().combined);
        batch.begin();
        // КОРАБЛЬ
        ship.draw(batch);
        //ship2.draw(batch);
        // МУСОР
        for (TrashObject trash : trashArray) trash.draw(batch);
        batch.end();

    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override
    public void dispose() {
       // ship.dispose();
        world.dispose();
        batch.dispose();
    }

    private void updateTrash() {
        for (int i = 0; i < trashArray.size(); i++) {
            if (!trashArray.get(i).isInFrame() || !trashArray.get(i).isAlive() ) {
                world.destroyBody(trashArray.get(i).body);
                trashArray.remove(i--);
            }
        }
    }

}
