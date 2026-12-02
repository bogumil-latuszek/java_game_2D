package io.github.JavaGame2D.Dialogue;

import java.util.HashMap;
import java.util.Map;

public class DialogueEffect {
    public String type;
    public HashMap<String, Object> params;       // type-specific data

    // empty constructor for jackson
    public DialogueEffect() {
        this.type = "";
        this.params = new HashMap<>();
    }
}
