package io.github.some_example_name;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;

public class InvenPlanet {
    private float x;
    private float y;
    private int rad;
    private int dens;
    private Vector2 position = new Vector2();
    private Vector2 vel = new Vector2();
    private Vector2 grav = new Vector2();
    private Texture planetTexture;

    public InvenPlanet(int x, int y, int r, int dens, Texture planetTexture){
        this.x = x;
        this.y = y;
        this.rad = r;
        this.dens = dens;
        this.planetTexture = planetTexture;
        position.set(x,y);
        vel.set(0,0);
        grav.set(0,-0.1f);
    }

    public int getRad(){return rad;}

    public Vector2 getPosition(){return position;}

    public int getDens(){
        return dens;
    }

    public int getSize(){
        return rad;
    }

    public void applyGrav(){
        vel.add(grav);
    }

    public boolean checkLost(){
        if(position.y<-rad){
            return true;
        }else{
            return false;
        }
    }

    public void updatePos(){
        position.add(vel);
        vel.scl(0.99f);
    }

    public void draw(ShapeRenderer sr, boolean selected, SpriteBatch batch){
        batch.begin();
        batch.setColor(1f-(float) dens/10, 1f-(float) dens/10, 1f-(float) dens/10, 1f);
        batch.draw(planetTexture,position.x- rad,position.y- rad, rad *2, rad *2);
        batch.end();

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        if(selected){
            sr.setColor(new Color(1f,0.6f,0.1f,0.3f));
            sr.circle(position.x, position.y, rad + 4);
        }
    }

    public boolean checkColPlanet(InvenPlanet target){
        Vector2 targetPos;
        targetPos = target.position;
        float difference;
        difference = position.dst(targetPos);
        if(difference> rad +target.rad){
            return false;
        }else{
            return true;
        }
    }

    public void hitCirc(InvenPlanet target) {
        Vector2 delta = new Vector2(position).sub(target.position);
        float dist = delta.len();

        if (dist < 0.0001f) {
            delta.set(1, 0);
            dist = 0.0001f;
        }

        float overlap = (rad + target.rad) - dist;

        if (overlap > 0) {
            delta.nor();

            Vector2 correction = delta.cpy().scl(overlap * 0.5f);
            position.add(correction);
            target.position.sub(correction);

            Vector2 relativeVel = new Vector2(vel).sub(target.vel);
            float approachSpeed = relativeVel.dot(delta);

            if (approachSpeed < 0) {
                Vector2 impulse = delta.cpy().scl(approachSpeed * 0.5f);
                vel.sub(impulse);
                target.vel.add(impulse);
            }
        }
    }

    public void constrainToPot(Vector2 potCenter, float potRadius, float openingHalfWidthDeg){
        Vector2 delta = new Vector2(position).sub(potCenter);
        float dist = delta.len();

        if(dist + rad <= potRadius){
            return;
        }

        if(dist < 0.0001f){
            delta.set(0,1);
        }

        float angleDeg = (float) Math.toDegrees(Math.atan2(delta.y, delta.x));
        float diffFromTop = Math.abs(angleDeg - 90f);
        if(diffFromTop < openingHalfWidthDeg){
            return;
        }

        delta.nor();

        position.set(
            potCenter.x + delta.x * (potRadius - rad),
            potCenter.y + delta.y * (potRadius - rad)
        );

        float outward = vel.dot(delta);
        if(outward > 0){
            vel.sub(delta.cpy().scl(outward));
        }
    }

    public boolean overlap(float x, float y) {
        float dx = position.x - x;
        float dy = position.y - y;
        return (dx * dx + dy * dy) <= (rad * rad);
    }

}
