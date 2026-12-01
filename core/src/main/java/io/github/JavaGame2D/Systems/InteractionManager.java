package io.github.JavaGame2D.Systems;

import java.util.OptionalInt;

public class InteractionManager {

    private DialogueSystem dialogueSystem;

    public InteractionManager(DialogueSystem dialogueSystem) {
        this.dialogueSystem = dialogueSystem;
    }


    public void playerInteract() {
        // check if new dialogue can be activated

        OptionalInt dialogueEntity = dialogueSystem.findNearestInteractableNpc();
        if (dialogueEntity.isPresent()){
            dialogueSystem.advanceDialogueWith(dialogueEntity.getAsInt());
            return;
        }

        // if not, check if teleporter can be used

        // if not, check if lever can be pulled

        // if not, check if item can be picked up
    }

}
