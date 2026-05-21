package com.mthoko.games.sudoku.service.impl.technique;

import com.mthoko.games.sudoku.exception.NoSolutionException;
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
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@RequiredArgsConstructor(onConstructor_ = @Autowired)
class BaseTechniqueTest {
    private final XWingTechnique xWingTechnique;
    private final BaseTechnique baseTechnique;
    private SudokuService sudokuService;

    @PostConstruct
    private void init() {
        sudokuService = new SudokuServiceImpl(new ArrayList<>(List.of(baseTechnique)));
    }

    @Test
    void undoRecentAction() {
        SudokuBoard board = createFromFile("strategy-candidates/x-wing/x-wing-candidate.txt");
        SudokuBoard original = board.clone();

        assertTrue(board.getActions().isEmpty());
        assertEquals(board, original);
        assertThrows(NoSolutionException.class, () -> sudokuService.solve(board));
        assertFalse(board.getActions().isEmpty());

        while (!board.getActions().isEmpty()) {
            xWingTechnique.undoRecentAction(board);
        }

        assertEquals(board, original);
    }
}