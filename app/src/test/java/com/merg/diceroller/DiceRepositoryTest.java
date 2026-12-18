package com.merg.diceroller;

import com.merg.diceroller.model.DiceMode;
import com.merg.diceroller.model.DiceRoll;
import com.merg.diceroller.repository.DiceRepository;
import java.util.ArrayList;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class DiceRepositoryTest {
    @Test public void historyIsLimitedToTwentyRows() {
        List<DiceRoll> rolls = new ArrayList<>();
        for (int i = 0; i < 30; i++) rolls.add(new DiceRoll(DiceMode.SINGLE, 1, 0, i));
        List<DiceRoll> limited = DiceRepository.limitToTwenty(rolls);
        assertEquals(20, limited.size());
        assertEquals(0L, limited.get(0).timestamp);
        assertEquals(19L, limited.get(19).timestamp);
    }

    @Test public void doubleDiceTotalIsCalculated() {
        DiceRoll roll = new DiceRoll(DiceMode.DOUBLE, 3, 5, 1L);
        assertEquals(8, roll.total());
    }
}
