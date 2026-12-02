package io.github.JavaGame2D.Dialogue;

import java.util.ArrayList;
import java.util.List;

public class DialogueBranch {
    public List<Condition> conditions;          // all must be true to enter next node
    public String nextNodeID;

    // empty constructor for jackson
    public DialogueBranch() {
        this.conditions = new ArrayList<>();
        this.nextNodeID = "";
    }
}
