package io.github.JavaGame2D.Components;

public class DialogueComponent implements Component{
    public String dialogueID = null;

    @Override
    public Component makeCopy() {
        DialogueComponent copy = new DialogueComponent();
        copy.dialogueID = this.dialogueID;
        return copy;
    }
}
