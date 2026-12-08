package io.github.some_example_name;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;

import java.util.List;

public class Trajectory {
    private Vector2 pos;
    private Vector2 vel;
    private List<RealPlanet> planets;
    private ShapeRenderer sr;
    private Vector2[] markers;
    private Vector2 mouseForce;
    private int leng;
    private int rad;
    private Vector2 wind;

    public Trajectory(Vector2 vel, Vector2 pos, List<RealPlanet> planets, ShapeRenderer sr, Vector2 mouseForce, int rad, Vector2 wind) {
        this.vel = vel.cpy();
        this.pos = pos.cpy();
        this.sr = sr;
        this.planets = planets;
        this.mouseForce = mouseForce;
        this.rad = rad;
        this.wind = wind;
        leng = 2500;
        markers = new Vector2[leng];
    }

    public void generate() {
        vel.add(mouseForce);
        for(int i=0;i<markers.length;i++) {
            markers[i] = new Vector2();
            vel.add(wind);

            for (RealPlanet planet : planets) {
                if (planet == null) {
                    continue;
                }
                if(checkColPlanet(planet)) {
                    moveCol(planet);
                }
                Vector2 planetDir = planet.getPosition().cpy()
                    .sub(pos);

                float distance = planetDir.len();
                float gravityRadius = planet.getSize() * 100f;

                if(distance < gravityRadius && distance > 1) {
                    planetDir.nor();
                    float strength = (planet.getDens() * planet.getSize() * 15)
                        / (distance * distance);

                    strength = Math.min(strength, 5f);

                    vel.add(planetDir.scl(strength));
                }
            }
            pos.add(vel);
            markers[i].set(pos.cpy());
        }
        dropmarkers(markers);
    }

    public void dropmarkers(Vector2[] marks) {
        for(int i = 0; i < marks.length; i++) {
            if (2f / (i/300f + 1) > 0.3) {
                sr.setColor(Color.BLUE);
                sr.circle(marks[i].x, marks[i].y, 2f / (i / 300f + 1));
            }
        }
    }

    public boolean checkColPlanet(RealPlanet target){
        Vector2 targetPos;
        targetPos = target.getPosition();
        float difference;
        difference = pos.dst(targetPos);
        if(difference>rad+target.getRad()){
            return false;
        }else{
            return true;
        }
    }

    public void moveCol(RealPlanet target) {

        Vector2 delta = new Vector2(pos).sub(target.getPosition());
        float dist = delta.len();
        if(dist == 0) return;

        float overlap = (rad + target.getRad()) - dist;

        if(overlap > 0) {
            delta.nor();
            pos.add(delta.cpy().scl(overlap));

            float velocityIntoSurface = vel.dot(delta);

            if(velocityIntoSurface < 0) {
                vel.sub(delta.cpy().scl(velocityIntoSurface));
            }

            vel.scl(0.9f);

            vel.add(delta.cpy().scl(0.1f));
        }
    }

    public void setLength(int leng){
        this.leng = leng;
    }
}
