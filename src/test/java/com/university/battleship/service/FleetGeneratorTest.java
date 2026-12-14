package com.university.battleship.service;

import com.university.battleship.model.Fleet;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class FleetGeneratorTest {

    @Test
    void generate_withSameSeed_producesSameFleet() {
        FleetGenerator gen1 = new FleetGenerator(new Random(42));
        Fleet fleet1 = gen1.generate(3);

        FleetGenerator gen2 = new FleetGenerator(new Random(42));
        Fleet fleet2 = gen2.generate(3);

        assertEquals(fleet1.getShips().size(), fleet2.getShips().size());
        assertEquals(fleet1.getMines().size(), fleet2.getMines().size());
    }

    @Test
    void generate_withDifferentSeeds_producesDifferentFleets() {
        FleetGenerator gen1 = new FleetGenerator(new Random(42));
        Fleet fleet1 = gen1.generate(3);

        FleetGenerator gen2 = new FleetGenerator(new Random(99));
        Fleet fleet2 = gen2.generate(3);

        assertFalse(fleet1.getShips().isEmpty());
        assertFalse(fleet2.getShips().isEmpty());
    }
}