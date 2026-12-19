package edu.itc.shop.service;

import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.RepetitionInfo;

import static org.junit.jupiter.api.Assertions.assertTrue;

class IdGeneratorTest {

    private static final Set<String> seen = new HashSet<>();
    private static final IdGenerator generator = new IdGenerator();

    @BeforeAll
    static void clearSeen() {
        seen.clear();
    }

    @RepeatedTest(value = 200, name = "id {currentRepetition}/{totalRepetitions}")
    void generatesUniqueWellFormedOrderIds(RepetitionInfo info) {
        String id = generator.nextOrderId();

        assertTrue(id.matches("ORD-[0-9A-Z]{8}"),
                () -> "Invalid id format '" + id + "' at repetition "
                        + info.getCurrentRepetition() + "/" + info.getTotalRepetitions());
        assertTrue(seen.add(id),
                () -> "Duplicate id '" + id + "' at repetition "
                        + info.getCurrentRepetition() + "/" + info.getTotalRepetitions());
    }
}
