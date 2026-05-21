package com.mthoko.games.sudoku.service.impl.technique;

import com.mthoko.games.sudoku.exception.NoSolutionException;
import com.mthoko.games.sudoku.model.Cell;
import com.mthoko.games.sudoku.model.SudokuBoard;
import com.mthoko.games.sudoku.service.SudokuService;
import com.mthoko.games.sudoku.service.impl.SudokuServiceImpl;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.ArrayList;
import java.util.List;

import static com.mthoko.games.sudoku.util.SudokuUtil.createFromFile;
import static com.mthoko.games.sudoku.util.SudokuUtil.printBoard;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@RequiredArgsConstructor(onConstructor_ = @Autowired)
class ForcingChainsTechniqueTest {

    private final ForcingChainsTechnique forcingChainsTechnique;
    private final BaseTechnique baseTechnique;
    private SudokuService sudokuService;

    @PostConstruct
    private void init() {
        sudokuService = new SudokuServiceImpl(new ArrayList<>(List.of(baseTechnique)));
    }

    @Test
    void attemptToSolveCellByForcingChainsTechnique() {
        SudokuBoard board = createFromFile("strategy-candidates/forcing-chains/forcing-chains-candidate.txt");
        Cell cell = board.getCellAt(0, 2);
        printBoard(board, "BEFORE");
        assertThrows(NoSolutionException.class, () -> sudokuService.solve(board));
        printBoard(board, "AFTER BASIC SOLVE");
        assertFalse(board.isSolved());

        sudokuService.getTechniques().add(forcingChainsTechnique);
        assertDoesNotThrow(() -> sudokuService.solve(board));
        assertTrue(board.isSolved());
        printBoard(board, "AFTER FORCING-CHAINS SOLVE");
    }
}