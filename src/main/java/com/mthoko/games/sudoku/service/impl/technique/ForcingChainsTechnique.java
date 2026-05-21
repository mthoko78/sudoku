package com.mthoko.games.sudoku.service.impl.technique;

import com.mthoko.games.sudoku.model.Action;
import com.mthoko.games.sudoku.model.Cell;
import com.mthoko.games.sudoku.model.SudokuBoard;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Stack;
import java.util.stream.Collectors;

import static com.mthoko.games.sudoku.util.SudokuUtil.distinct;
import static com.mthoko.games.sudoku.util.SudokuUtil.getActionsPerformedAfter;
import static com.mthoko.games.sudoku.util.SudokuUtil.getPeek;
import static java.util.Collections.emptyList;
import static java.util.List.copyOf;

@Component
@RequiredArgsConstructor
public class ForcingChainsTechnique extends AbstractTechnique {

    private final BaseTechnique basicTechnique;

    @Override
    public void applyLogic(SudokuBoard board) {
        List<Cell> modifiableCells = board.getCells().stream()
                .filter(cell -> cell.getPossibleValues().size() == 2)
                .collect(Collectors.toList());
        new ArrayList<>(modifiableCells)
                .forEach(cell -> attemptToSolveCellByForcingChains(cell, modifiableCells, board));
    }

    private void attemptToSolveCellByForcingChains(Cell cell, List<Cell> modifiableCells, SudokuBoard board) {
        if (!board.isSolved()) {
            List<Cell> finalModifiableCells = modifiableCells.stream().filter(modifiableCell -> modifiableCell != cell).collect(Collectors.toList());
            Action peek = getPeek(board);
            attemptPuttingPossibleValues(cell, finalModifiableCells, board);
            Stack<Action> actionsPerformedAfter = getActionsPerformedAfter(peek, board);
            if (!actionsPerformedAfter.empty()) {
                basicTechnique.apply(board);
                apply(board);
            }
        }

    }

    private void attemptPuttingPossibleValues(Cell cell, List<Cell> modifiableCells, SudokuBoard board) {
        List<Integer> possibleValues = copyOf(cell.getPossibleValues());
        List<Action> actionsWithUpdatedCells = new ArrayList<>();
        possibleValues
                .forEach(value -> {
                    if (cell.getPossibleValues().contains(value)) {
                        try {
                            actionsWithUpdatedCells.addAll(attemptPuttingPossibleValue(cell, value, modifiableCells, board));
                        } catch (Exception exception) {
//                            TODO: use the alternate value
                            exception.printStackTrace();
                        }
                    }
                });
        List<Action> duplicates = duplicates(actionsWithUpdatedCells);
        duplicates.forEach(action -> performAction(action, board));

    }

    private List<Action> duplicates(List<Action> actionsWithUpdatedCells) {
        return distinct(actionsWithUpdatedCells.stream()
                .filter(action ->
                        actionsWithUpdatedCells.stream().filter(filtered -> filtered != action).anyMatch(match -> match.equals(action))
                )
                .toList()
        );
    }

    private List<Action> attemptPuttingPossibleValue(Cell cell, Integer value, List<Cell> modifiableCells, SudokuBoard board) {
        if (!cell.isFilled() && cell.getPossibleValues().contains(value)) {
            Action peek = getPeek(board);
            setCellValue(cell, value, board);
            basicTechnique.apply(board);
            if (!board.isSolved()) {
                return undoAllActionsPerformedAfter(peek, board).stream()
                        .filter(action -> modifiableCells.contains(action.getTargetCell()))
                        .toList();
            }
        }
        return emptyList();
    }
}
