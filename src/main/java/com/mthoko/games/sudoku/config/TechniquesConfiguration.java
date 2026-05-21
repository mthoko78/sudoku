package com.mthoko.games.sudoku.config;

import com.mthoko.games.sudoku.service.Technique;
import com.mthoko.games.sudoku.service.impl.technique.BaseTechnique;
import com.mthoko.games.sudoku.service.impl.technique.ForcingChainsTechnique;
import com.mthoko.games.sudoku.service.impl.technique.NishioTechnique;
import com.mthoko.games.sudoku.service.impl.technique.SwordFishTechnique;
import com.mthoko.games.sudoku.service.impl.technique.XWingTechnique;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class TechniquesConfiguration {

    @Bean
    public List<Technique> techniques() {
        BaseTechnique baseTechnique = new BaseTechnique();
        return List.of(
                baseTechnique,
                new XWingTechnique(),
                new SwordFishTechnique(),
                new ForcingChainsTechnique(baseTechnique),
                new NishioTechnique()
        );
    }

}
