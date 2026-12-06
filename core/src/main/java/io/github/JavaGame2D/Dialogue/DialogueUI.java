package io.github.JavaGame2D.Dialogue;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import io.github.JavaGame2D.Systems.DialogueSystem;

import java.util.List;

public class DialogueUI {
    private Vector2 position = new Vector2();

    // Dependencies
    OrthographicCamera camera;
    Skin uiskin;
    DialogueSystem dialogueSystem;

    // ---- Configuration ----
    private static final float CHARS_PER_SECOND = 40f;
    private static final float BOX_MAX_WIDTH = 500f;
    private static final float BOX_MARGIN_ABOVE_NPC = 100f;
    private static final float SCREEN_EDGE_PADDING = 8f;

    // widgets
    private Table dialogueBox;
    private final Label speakerLabel;
    private final Label textLabel;
    private final Table choicesTable;

    // state
    private boolean visible = false;

    // Typewriter
    private String fullText = "";
    private int revealedChars = 0;
    private float revealTimer = 0f;

    public DialogueUI(Stage hudStage, OrthographicCamera camera, Skin uiskin) {
        this.camera = camera; // used only for projecting npc position, never for rendering (Stage renders ui)
        this.uiskin = uiskin;

        dialogueBox = new Table(uiskin);
        dialogueBox.setBackground(uiskin.newDrawable("default-pane"));
        dialogueBox.pad(12);
        dialogueBox.setVisible(false);

        speakerLabel = new Label("", uiskin);
        speakerLabel.setColor(new Color(0.9f, 0.9f, 0.5f, 1f)); // warm gold

        textLabel = new Label("", uiskin);
        textLabel.setWrap(true);

        choicesTable = new Table(uiskin);

        dialogueBox.add(speakerLabel).left().row();
        dialogueBox.add(textLabel)
            .width(BOX_MAX_WIDTH)
            .left()
            .padTop(6f)
            .row();
        dialogueBox.add(choicesTable)
            .left()
            .padTop(10f)
            .row();

        hudStage.addActor(dialogueBox);
    }

    public void registerDialogueSystem(DialogueSystem dialogueSystem){
        this.dialogueSystem = dialogueSystem;
    }

    public void update(float deltaTime) {
        //re-generate dialogue window
        updateTypewriter(deltaTime);
    }

    public void close(){
        // close dialogue window
        visible = false;
        dialogueBox.setVisible(false);
        fullText = "";
        revealedChars = 0;
        revealTimer = 0f;
        choicesTable.clearChildren();
    }

    /** Enter a node: show speaker + text (with typewriter), then choices. */
    public void renderNode(String speaker, String text, List<DialogueChoice> visibleChoices) {
        visible = true;
        dialogueBox.setVisible(true);

        speakerLabel.setText(speaker != null ? speaker : "");
        fullText = text != null ? text : "";
        revealedChars = 0;
        revealTimer = 0f;
        textLabel.setText("");

        choicesTable.clearChildren();
        choicesTable.setVisible(false);   // hidden until typewriter finishes

        // Build choice buttons now, but keep them hidden.
        for (int i = 0; i < visibleChoices.size(); i++) {
            final int choiceIndex = i;
            TextButton btn = new TextButton(visibleChoices.get(i).text, uiskin);
            btn.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    if (dialogueSystem != null) dialogueSystem.choose(choiceIndex);
                }
            });
            choicesTable.add(btn).left().padBottom(2f).row();
        }
        // If this node has no choices, nothing to reveal later.
        // If it has choices, they'll be shown when typing completes.
        System.out.println("rendered dialogue node: "+ fullText);
    }

    public void moveTo(Vector2 npcWorldPos){
        // World → screen
        Vector3 screen = new Vector3(npcWorldPos.x, npcWorldPos.y, 0);
        camera.project(screen);

        // HUD Stage's y is top-down; game world's y is bottom-up. Flip.
        float screenY = Gdx.graphics.getHeight() - screen.y;
        float screenX = screen.x;

        dialogueBox.pack();
        float boxW = dialogueBox.getWidth();
        float boxH = dialogueBox.getHeight();

        // Position the box centered above the NPC.
        float boxX = screenX - dialogueBox.getWidth() / 2f;
        float boxY = screenY + BOX_MARGIN_ABOVE_NPC;  // 40 px above NPC

        // Clamp to screen edges.
        float maxX = Gdx.graphics.getWidth()  - boxW - SCREEN_EDGE_PADDING;
        float maxY = Gdx.graphics.getHeight() - boxH - SCREEN_EDGE_PADDING;
        float boxXClamped = MathUtils.clamp(boxX, SCREEN_EDGE_PADDING, Math.max(SCREEN_EDGE_PADDING, maxX));
        float boxYClamped = MathUtils.clamp(boxY, SCREEN_EDGE_PADDING, Math.max(SCREEN_EDGE_PADDING, maxY));

        dialogueBox.setPosition(boxXClamped, boxYClamped);
    }

    public boolean isTypewriterRunning() {
        if (revealedChars < fullText.length()){
            return true;
        }
        return false;
    }

    private void updateTypewriter(float delta) {
        if (revealedChars >= fullText.length()) return;

        revealTimer += delta;
        int target = Math.min(fullText.length(),
            (int) (revealTimer * CHARS_PER_SECOND));

        if (target != revealedChars) {
            revealedChars = target;
            textLabel.setText(fullText.substring(0, revealedChars));

            if (revealedChars >= fullText.length()
                && choicesTable.getChildren().size > 0) {
                choicesTable.setVisible(true);
            }
        }
    }

    public void completeTypewriter() {
        revealedChars = fullText.length();
        textLabel.setText(fullText);
        revealTimer = CHARS_PER_SECOND; // so update() won't re-trigger
        if (choicesTable.getChildren().size > 0) {
            choicesTable.setVisible(true);
        }
    }

    /** System sets this each frame for fade-out during proximity transitions. */
//    public void setAlpha(float alpha) {
//        dialogueBox.getColor().a = MathUtils.clamp(alpha, 0f, 1f);
//    }

}
