package com.mthoko.games.sudoku.service.impl.technique;

import com.mthoko.games.sudoku.exception.ValueNotApplicableInCellException;
import com.mthoko.games.sudoku.model.Action;
import com.mthoko.games.sudoku.model.Cell;
import com.mthoko.games.sudoku.model.SudokuBoard;
import com.mthoko.games.sudoku.service.Technique;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static com.mthoko.games.sudoku.enums.ActionType.POSSIBLE_VALUE_REMOVAL;
import static com.mthoko.games.sudoku.enums.ActionType.VALUE_PLACEMENT;
import static com.mthoko.games.sudoku.util.SudokuUtil.getActionsPerformedAfter;
import static com.mthoko.games.sudoku.util.SudokuUtil.getReachableCellsFrom;

@Component
public abstract class AbstractTechnique implements Technique {

    public void setCellValue(final Cell cell, final Integer value, SudokuBoard board) throws ValueNotApplicableInCellException {
        if (cellAlreadyFilledWithValue(cell, value)) {
            return;
        }
        if (!isApplicableValueInCell(cell, value, board)) {
            throw new ValueNotApplicableInCellException(cell, value, board);
        }
        new ArrayList<>(cell.getPossibleValues())
                .forEach(possibleValue -> removePossibleValue(board, cell, possibleValue));

        Set<Cell> reachableCells = getReachableCellsFrom(board, cell);

        reachableCells
                .stream()
                .filter(reachable -> reachable.getPossibleValues().contains(value))
                .forEach(reachable -> removePossibleValue(board, reachable, value));
        performAction(
                new Action(cell, VALUE_PLACEMENT, value),
                board
        );
    }

    public boolean cellAlreadyFilledWithValue(Cell cell, Integer value) {
        return cell.getValue() == value;
    }

    public boolean isApplicableValueInCell(Cell targetCell, Integer value, SudokuBoard board) {
        Set<Cell> reachableCells = getReachableCellsFrom(board, targetCell);
        return !targetCell.isFilled()
               && reachableCells.stream().noneMatch(cell1 -> cell1.getValue() == value);
    }

    public void removePossibleValue(SudokuBoard board, Cell cell, Integer value) {
        performAction(
                new Action(cell, POSSIBLE_VALUE_REMOVAL, value),
                board
        );
    }

    public void performAction(Action action, SudokuBoard board) {
        board.getActions().push(action);
        if (POSSIBLE_VALUE_REMOVAL == action.getActionType()) {
            action.getTargetCell().getPossibleValues().remove(action.getValue());
        } else {
            action.getTargetCell().setValue(action.getValue());
            board.setSolved(isSolved(board));
        }
    }

    public boolean isSolved(SudokuBoard board) {
        List<Cell> cells = board.getCells();
        return cells.stream().allMatch(Cell::isFilled)
               && cells.stream().allMatch(cell -> cell.getPossibleValues().isEmpty());
    }

    public void undoActions(List<Action> actions, SudokuBoard board) {
        actions.forEach(action -> undoAction(action, board));
    }

    public void undoAction(Action action, SudokuBoard board) {
        if (VALUE_PLACEMENT == action.getActionType()) {
            action.getTargetCell().setValue(0);
        } else {
            action.getTargetCell().getPossibleValues().add(action.getValue());
        }
        board.getActions().remove(action);
    }

    public Action undoRecentAction(SudokuBoard board) {
        if (board.getActions().isEmpty()) {
            return null;
        }
        Action recentAction = board.getActions().pop();
        undoAction(recentAction, board);
        return recentAction;
    }

    public void undoAllActions(SudokuBoard board) {
        while (!board.getActions().isEmpty()) {
            undoRecentAction(board);
        }
    }

    public List<Action> undoAllActionsPerformedAfter(Action action, SudokuBoard board) {
        List<Action> actionsPerformed = getActionsPerformedAfter(action, board);
        actionsPerformed.forEach(newAction -> {
            undoAction(action, board);
        });
        return actionsPerformed;
    }
}

