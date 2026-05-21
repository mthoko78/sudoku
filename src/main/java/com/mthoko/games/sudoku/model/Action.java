package com.mthoko.games.sudoku.model;

import com.mthoko.games.sudoku.enums.ActionType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class Action implements Cloneable {
    private Cell targetCell;
    private ActionType actionType;
    private int value;

    @Override
    public Action clone() {
        Action clone = new Action(
                targetCell.clone(),
                actionType,
                value);
        return clone;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj instanceof Action action) {
            return targetCell.equals(action.targetCell)
                   && actionType == action.actionType
                   && value == action.value;
        }
        return false;
    }
}
