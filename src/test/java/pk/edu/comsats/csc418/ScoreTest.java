package pk.edu.comsats.csc418;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

class ScoreTest {

    @Test
    void scoreForOne() {
        assertEquals(10, App.calculateScore(1));
    }

    @Test
    void scoreForFive() {
        assertEquals(31, App.calculateScore(5));
    }

    @Test
    void scoreForTen() {
        assertEquals(55, App.calculateScore(10));
    }
}
