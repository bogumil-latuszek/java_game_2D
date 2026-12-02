package io.github.JavaGame2D.Dialogue;

import java.util.HashMap;
import java.util.Map;

public class Condition {
    public String type;              // "flagSet", "playerHasItem", etc.
    public HashMap<String, Object> params;  // type-specific

    // empty constructor for jackson
    public Condition() {
        this.type = "";
        this.params = new HashMap<>();
    }
}
