package com.sacvarg.neonrush;

import org.junit.Test;
import static org.junit.Assert.*;

public class GameRulesTest {
    @Test public void difficultyRampsWithSurvivalTime() {
        assertEquals(1f, GameRules.difficulty(0), 0.0001f);
        assertTrue(GameRules.difficulty(38) > GameRules.difficulty(0));
        assertEquals(2f, GameRules.difficulty(38), 0.0001f);
    }
    @Test public void orbComboPointsAreCapped() {
        assertEquals(12, GameRules.orbPoints(1));
        assertEquals(30, GameRules.orbPoints(10));
        assertEquals(30, GameRules.orbPoints(99));
    }
    @Test public void collisionUsesCombinedRadii() {
        assertTrue(GameRules.overlaps(0, 0, 5, 9, 0, 5));
        assertFalse(GameRules.overlaps(0, 0, 5, 11, 0, 5));
    }
    @Test public void missionCompletesAtTarget() {
        assertFalse(GameRules.missionComplete(4, 5));
        assertTrue(GameRules.missionComplete(5, 5));
        assertFalse(GameRules.missionComplete(5, 0));
    }
}
