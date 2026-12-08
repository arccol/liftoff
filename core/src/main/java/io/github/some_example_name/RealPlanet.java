package io.github.some_example_name;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;

import java.util.List;
import java.util.Random;

public class RealPlanet {
    private Vector2 position;
    private int rad;
    private int dens;
    private Vector2 tempvec;
    private CoinSpawner coinSpawner;
    private boolean overlap;
    private Vector2 randomVec;
    private Random rand;
    private int offset = 30;
    private List<Coin> coinList;
    private Texture planetTexture;
    private boolean finish;
    private Texture goalFlagTexture;

    public RealPlanet(int x, int y, int rad, int dens, List<Coin> coinList, Texture planetTexture, boolean finish, Texture goalFlagTexture){
        position = new Vector2(x,y);
        tempvec = new Vector2(x,y);
        this.rad = rad;
        this.dens = dens;
        overlap = false;
        randomVec = new Vector2();
        rand = new Random();
        randomVec.set(0,0);
        this.coinList = coinList;
        this.planetTexture = planetTexture;
        this.finish = finish;
        this.goalFlagTexture = goalFlagTexture;
    }

    public int getRad(){return rad;}

    public int getOffset(){return offset;}

    public void draw(SpriteBatch batch){
        batch.begin();
        batch.setColor(1f-(float) dens/10, 1f-(float) dens/10, 1f-(float) dens/10, 1f);
        batch.draw(planetTexture,position.x-rad-5,position.y-rad-5, rad*2+10, rad*2+10);
        if(finish){
            batch.draw(goalFlagTexture, position.x-5,position.y+rad-5, 25f, 50f);
        }
        batch.end();
    }

    public boolean getFinish(){
        return finish;
    }

    public int getDens(){
        return dens;
    }

    public Vector2 getPosition(){
        return position;
    }

    public int getSize() {
        return rad;
    }

    public void attachToMouse(Vector2 mousePos){
        position = mousePos;
    }

    public void generateCoins(){
        for (int i = 0; i < 3; i++) {

            Vector2 coinPos = new Vector2();

            float angle = rand.nextFloat() * 360;
            coinPos.set(
                (float)Math.cos(Math.toRadians(angle)),
                (float)Math.sin(Math.toRadians(angle))
            );

            coinPos.setLength(rad + offset);
            coinPos.add(position);

            boolean overlap = false;

            for (Coin coin : coinList) {
                if (coin.getPos().dst(coinPos) < coin.getSize() + 10) {
                    overlap = true;
                    break;
                }
            }

            if (!overlap) {
                coinList.add(new Coin((int)coinPos.x, (int)coinPos.y, 5));
            }
        }
    }
}
