package io.github.JavaGame2D.Dialogue;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class DialogueNode {
    public String id;
    public String text;
    public List<DialogueEffect> effects; // executed when entering this node

    // next node routing
    public List<DialogueChoice> choices;     // null/empty = auto pathing
    public List<DialogueBranch> branches;     // potential next nodes
    public String defaultNextNodeID;         // null for terminal node

    // empty constructor for jackson
    public DialogueNode() {
        this.id = "";
        this.text = "";
        this.effects = new ArrayList<>();
        this.choices = new ArrayList<>();
        this.branches = new ArrayList<>();
        this.defaultNextNodeID = "";
    }
}
