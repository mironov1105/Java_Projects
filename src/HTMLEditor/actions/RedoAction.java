package HTMLEditor.actions;

import HTMLEditor.View;

import javax.swing.*;
import java.awt.event.ActionEvent;

public class RedoAction extends AbstractAction {
    private View view;

    public RedoAction(View view){
        this.view = view;
    }

    @Override
    public void actionPerformed(ActionEvent actionEvent) {
        view.redo();
    }

    @Override
    public boolean accept(Object sender) {
        return super.accept(sender);
    }
}
