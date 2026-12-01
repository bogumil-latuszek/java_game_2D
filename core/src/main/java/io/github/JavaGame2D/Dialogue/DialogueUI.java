package io.github.JavaGame2D.Dialogue;

import com.badlogic.gdx.math.Vector2;

public class DialogueUI {
    private Vector2 position = new Vector2();

    public void update(String nodeID) {
        //re-generate dialogue window
    }

    public void close(){
        // close dialogue window
    }

    public void moveTo(Vector2 position){
        //TODO: transform it so that it sits above the speaker
        this.position = position.cpy();
    }

    public boolean isTypewriterRunning() {
        return false;
    }

    public void completeTypewriter() {
    }
}
