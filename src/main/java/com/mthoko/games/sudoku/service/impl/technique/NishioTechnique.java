package com.mthoko.games.sudoku.service.impl.technique;

import com.mthoko.games.sudoku.exception.ValueNotApplicableInCellException;
import com.mthoko.games.sudoku.model.Action;
import com.mthoko.games.sudoku.model.Cell;
import com.mthoko.games.sudoku.model.SudokuBoard;
import org.springframework.stereotype.Component;

import java.util.ArrayList;

import static com.mthoko.games.sudoku.util.SudokuUtil.getActionsPerformedAfter;
import static com.mthoko.games.sudoku.util.SudokuUtil.getPeek;

@Component
public class NishioTechnique extends AbstractTechnique {

    @Override
    public void applyLogic(SudokuBoard board) {
        board.getCells().stream()
                .filter(cell -> !cell.isFilled())
                .forEach(cell -> new ArrayList<>(cell.getPossibleValues())
                        .forEach(possibleValue -> attemptPuttingPossibleValue(board, cell, possibleValue))
                );
    }

    private void attemptPuttingPossibleValue(SudokuBoard board, Cell cell, Integer possibleValue) {
        if (!cell.isFilled()) {
            Action peek = getPeek(board);
            try {
                setCellValue(cell, possibleValue, board);
                apply(board);
                if (!board.isSolved()) {
                    undoActions(getActionsPerformedAfter(peek, board), board);
                }
            } catch (ValueNotApplicableInCellException exception) {
                undoActions(getActionsPerformedAfter(peek, board), board);
                removePossibleValue(board, cell, possibleValue);
                if (cell.getPossibleValues().size() == 1) {
                    Integer value = cell.getPossibleValues().iterator().next();
                    setCellValue(cell, value, board);
//                    apply(board);
                }
            }
        }
    }

}
