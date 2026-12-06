package io.github.JavaGame2D.Systems;

import com.badlogic.gdx.math.Vector2;
import io.github.JavaGame2D.Components.ComponentSignatures;
import io.github.JavaGame2D.Components.DialogueComponent;
import io.github.JavaGame2D.Components.TransformComponent;
import io.github.JavaGame2D.Dialogue.*;
import io.github.JavaGame2D.EventBus;
import io.github.JavaGame2D.Events.PlayerIDChanged;

import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;

public class DialogueSystem {
    private DialogueSession dialogueSession;
    private DialogueUI dialogueUI;
    private EntityComponentManager ecm;
    private FileSystem fileSystem;
    private OptionalInt playerEntityID;
    private float dialogueEndDistance= 4;

    public DialogueSystem(EntityComponentManager ecm, FileSystem fileSystem, DialogueUI dialogueUI) {
        this.dialogueSession = null;
        this.dialogueUI = dialogueUI;
        this.ecm = ecm;
        this.fileSystem = fileSystem;
        playerEntityID = OptionalInt.empty();
        EventBus.getInstance().subscribe(PlayerIDChanged.class, this::handlePlayerIDChanged);
        dialogueUI.registerDialogueSystem(this); // cross-reference
    }

    public void handlePlayerIDChanged(PlayerIDChanged event){
        this.playerEntityID = OptionalInt.of(event.playerEntityID);
    }

    public void advanceDialogueWith(int entityID){
        if(this.dialogueSession != null && this.dialogueSession.entityID == entityID){
            advanceCurrentDialogue();
        }
        else{
            startDialogueSession(entityID);
        }
    }

    public void advanceCurrentDialogue(){
        // if dialogue text is still being typed, this "push" is used up to autocomplete it instead of advancing to next node
        if(dialogueUI.isTypewriterRunning()){
            dialogueUI.completeTypewriter();
            return;
        }
        // if current node has no choices, advance to next node automatically

        String currentNodeID = dialogueSession.currentNodeID;
        DialogueNode currentNode = dialogueSession.dialogue.nodes.get(currentNodeID);
        if(!currentNode.choices.isEmpty()){
            // if choices exist, the player can't just advance dialogue without choosing one
            // so we break the execution here
            return;
        }

        // evaluate entry conditions and pick first potential next branch with conditions satisfied
        String nextNodeID = this.autoChooseNextNode(currentNode);

        // if no next node available, return
//        if( nextNodeID.equals(dialogueSession.currentNodeID) ){
//            return;
//        }
        if (nextNodeID == null){
            this.endDialogueSession();
            return;
        }
        // enter new node
        this.enterNode(nextNodeID);
    }

    private Optional<String> autoChooseEntryNode(Dialogue dialogue){
        //TODO: evaluate conditions to find starting node
        return Optional.empty();
    }

    private String autoChooseNextNode(DialogueNode currentNode) {
        if (currentNode.branches.isEmpty()){
            return currentNode.defaultNextNodeID;
        }
        for (DialogueBranch branch : currentNode.branches){
            // find first viable node and return it
            boolean conditionsSatisfied = evaluateConditions(branch.conditions);
            if (conditionsSatisfied){
                return branch.nextNodeID;
            }
        }
        return  currentNode.defaultNextNodeID;
    }

    private boolean evaluateConditions(List<Condition> conditions){
        boolean conditionsSatisfied = true;
        for (Condition condition : conditions){
            conditionsSatisfied = evaluateCondition(condition);
        }
        return conditionsSatisfied;
    }

    private boolean evaluateCondition(Condition condition){
        // TODO: evaluate condition
        return true;
    }

    public void startDialogueSession(int entityID){
        // find DialogueComponent attached to entityID
        DialogueComponent dialogueComponent = ecm.getComponent(DialogueComponent.class, entityID);
        if (dialogueComponent.dialogueID == null){
            // no dialogue assigned => stop function
            return;
        }
        // find Dialogue that DialogueComponent points to
        Optional<Dialogue> dialogueOptional = fileSystem.loadDialogue(dialogueComponent.dialogueID);
        if (!dialogueOptional.isPresent()){
            // dialogue could not be loaded => stop function
            return;
        }
        this.dialogueSession = new DialogueSession(dialogueOptional.get(), entityID);

        Optional<String> startNodeID = autoChooseEntryNode(this.dialogueSession.dialogue);
        if (!startNodeID.isPresent()){
            startNodeID = Optional.of(this.dialogueSession.dialogue.defaultStartNodeID);
        }
        if(startNodeID.isPresent()){
            // update DialogueUI
            this.dialogueSession.currentNodeID = startNodeID.get();
            DialogueNode startNode = this.dialogueSession.dialogue.nodes.get(startNodeID.get());
            String speaker = dialogueSession.dialogue.id;
            String text = startNode.text;
            List<DialogueChoice> choices = startNode.choices;
            this.dialogueUI.renderNode(speaker, text, choices);
        }
        else{
            //TODO: log that no dialogue could be found
        }
    }

    public void endDialogueSession(){
        this.dialogueSession = null;
        // update DialogueUI
        this.dialogueUI.close();
    }

    private void enterNode(String nodeID) {
        DialogueNode node = dialogueSession.dialogue.nodes.get(nodeID);
        // filter choices, update currentNodeID, update UI
        this.dialogueSession.currentNodeID = nodeID;
        // do effects
        this.doEffects(node.effects);
        //update DialogueUI
        String speaker = dialogueSession.dialogue.id;
        String text = node.text;
        List<DialogueChoice> choices = node.choices;
        this.dialogueUI.renderNode(speaker, text, choices);
    }

    public void choose(int choiceNumber){
        String currentNodeID = this.dialogueSession.currentNodeID;
        DialogueNode currentNode = dialogueSession.dialogue.nodes.get(currentNodeID);
        DialogueChoice choice = currentNode.choices.get(choiceNumber);
        // do  effects
        this.doEffects(choice.effects);
        // proceed to next node
        this.enterNode(choice.nextNodeID);
    }

    public void update(){
        if ( this.dialogueSession == null || !this.playerEntityID.isPresent() ){
            return;
        }
        // move dialogue box to speaker position
        TransformComponent npcTransform = ecm.getComponent(TransformComponent.class, this.dialogueSession.entityID);
        Vector2 npcPosition = npcTransform.position;
        this.dialogueUI.moveTo(npcPosition);

        // end dialogue session if player is too far
        TransformComponent playerTransform = ecm.getComponent(TransformComponent.class, this.playerEntityID.getAsInt());
        Vector2 playerPosition = playerTransform.position;
        boolean isCloseEnough = this.arePointsCloserThanDistance(playerPosition, npcPosition, this.dialogueEndDistance);
        if (!isCloseEnough){
            this.endDialogueSession();
        }
    }

    public void doEffects(List<DialogueEffect> effects){
        // do effects
    }

    public boolean arePointsCloserThanDistance(Vector2 point1, Vector2 point2, float maxDistance){
        float maxDistanceSquared = maxDistance * maxDistance;
        float deltaX = point1.x - point2.x;
        float deltaY = point1.y - point2.y;
        float distanceSq = deltaX * deltaX + deltaY * deltaY;
        return distanceSq <= maxDistanceSquared;
    }


    public OptionalInt findNearestInteractableNpc(){
        // TODO: replace this function with proper Collision detection
        if (!this.playerEntityID.isPresent()){
            return OptionalInt.empty();
        }
        TransformComponent playerTransform = ecm.getComponent(TransformComponent.class, playerEntityID.getAsInt());
        if (playerTransform == null){
            // log error
            return OptionalInt.empty();
        }
        Vector2 playerPosition = playerTransform.position;

        long singature = ComponentSignatures.get(TransformComponent.class) | ComponentSignatures.get(DialogueComponent.class);
        int[] candidates = ecm.getEntitiesMatchingSignature(singature);

        int minDistance = 3; // game world units
        int minDistSq = minDistance * minDistance;
        float bestDistanceSq = minDistSq + 1 ; // starting value slightly out of bounds
        int bestCandidateID = -1;
        for (int id : candidates) {
            TransformComponent candidateTransform = ecm.getComponent(TransformComponent.class, id);
            Vector2 candidatePosition = candidateTransform.position;
            float deltaX = playerPosition.x - candidatePosition.x;
            float deltaY = playerPosition.y - candidatePosition.y;
            float distanceSq = deltaX * deltaX + deltaY * deltaY;
            if (distanceSq < bestDistanceSq) {
                bestDistanceSq = distanceSq;
                bestCandidateID = id;
            }
        }
        if (bestDistanceSq < minDistSq && bestCandidateID != -1){
            return OptionalInt.of(bestCandidateID);
        }
        return OptionalInt.empty();
    }
}
