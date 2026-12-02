package io.github.JavaGame2D.Dialogue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Dialogue {
    public String id;
    public List<DialogueBranch> entryBranches;
    public String defaultStartNodeID;
    public HashMap<String, DialogueNode> nodes;

    // empty constructor for jackson
    public Dialogue() {
        this.id = "";
        this.entryBranches = new ArrayList<>();
        this.defaultStartNodeID = "";
        this.nodes = new HashMap<>();
    }
}
