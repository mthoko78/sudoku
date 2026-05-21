package com.mthoko.games.sudoku.controller;

import com.mthoko.games.sudoku.exception.NoSolutionException;
import com.mthoko.games.sudoku.exception.ValueNotApplicableInCellException;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Log4j2
@RestControllerAdvice
public class SudokuControllerAdvice {

    @ExceptionHandler(NoSolutionException.class)
    public ResponseEntity<?> handleNoSolutionException(NoSolutionException noSolutionException) {
        logException(noSolutionException);
        return ResponseEntity.unprocessableEntity().body(noSolutionException.getBoard().toString());
    }

    @ExceptionHandler(ValueNotApplicableInCellException.class)
    public ResponseEntity<?> handleValueNotApplicableInCellException(ValueNotApplicableInCellException exception) {
        logException(exception);
        return ResponseEntity.unprocessableEntity().body(exception.getBoard().toString());
    }

    private void logException(Exception exception) {
        log.error("Error occurred: {}", exception.getMessage(), exception);
    }
}
