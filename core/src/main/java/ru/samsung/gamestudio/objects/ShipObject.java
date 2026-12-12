package ru.samsung.gamestudio.objects;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.physics.box2d.World;
import ru.samsung.gamestudio.GameSettings;

public class ShipObject extends GameObject {
    public ShipObject(int x, int y, int width, int height, String texturePath, World world) {
        super(texturePath, x, y, width, height, GameSettings.SHIP_BIT, world);
        body.setLinearDamping(10);
    }
    public void move(Vector3 target) {
        body.applyForceToCenter(new Vector2((target.x - getX()) * GameSettings.SHIP_FORCE_RATIO, (target.y - getY()) * GameSettings.SHIP_FORCE_RATIO), true);
    }
    @Override public void draw(SpriteBatch batch) {
        //if (getY() > GameSettings.SCREEN_HEIGHT / 2f - height / 2f) setY((GameSettings.SCREEN_HEIGHT - height) / 2);
        if (getY() < height / 2f) setY(height / 2);
        if (getX() < -width / 2f) setX(GameSettings.SCREEN_WIDTH);
        if (getX() > GameSettings.SCREEN_WIDTH + width / 2f) setX(0);
        super.draw(batch);
    }
}
