package io.github.JavaGame2D.Dialogue;

public class DialogueSession{
    public Dialogue dialogue;
    public int entityID; // id of the entity with this dialogue
    public String currentNodeID;

    public DialogueSession(Dialogue dialogue, int entityID){
        this.dialogue = dialogue;
        this.entityID = entityID;
        this.currentNodeID = null;
    }
}
