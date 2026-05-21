package com.mthoko.games.sudoku.service.impl.technique;

import com.mthoko.games.sudoku.model.Cell;
import com.mthoko.games.sudoku.model.SudokuBoard;
import com.mthoko.games.sudoku.service.SudokuService;
import com.mthoko.games.sudoku.service.impl.SudokuServiceImpl;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.ArrayList;
import java.util.List;

import static com.mthoko.games.sudoku.util.SudokuUtil.getBoardsInDirectory;
import static com.mthoko.games.sudoku.util.SudokuUtil.printBoard;
import static java.util.List.of;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@RequiredArgsConstructor(onConstructor_ = @Autowired)
class SwordFishTechniqueTest {

    private final SwordFishTechnique swordFishTechnique;
    private final BaseTechnique baseTechnique;
    private SudokuService sudokuService;

    @PostConstruct
    private void init() {
        sudokuService = new SudokuServiceImpl(new ArrayList<>(of(baseTechnique)));
    }

    @Test
    @SneakyThrows
    void solveBySwordFishTechnique() {
        String directory = "strategy-candidates/sword-fish/";
        getBoardsInDirectory(directory)
                .forEach(this::solveBySwordFishTechnique);
    }

    private void solveBySwordFishTechnique(SudokuBoard board) {
        printBoard(board, "BEFORE");
        attemptToSolve(board);
        printBoard(board, "AFTER BASIC SOLVE");

        sudokuService.getTechniques().add(swordFishTechnique);
        attemptToSolve(board);
        printBoard(board, "AFTER SWORD-FISH SOLVE");

        List<Integer> indexes = List.of(18, 27, 33);
        List<Cell> cells = board.getCells().stream()
                .filter(cell -> indexes.contains(cell.getIndex()))
                .toList();

        boolean noneMatch = cells.stream().noneMatch(cell -> cell.getPossibleValues().contains(1));
        assertTrue(noneMatch);
    }

    private void attemptToSolve(SudokuBoard board) {
        try {
            sudokuService.solve(board);
        } catch (Exception ignored) {

        }
    }

}