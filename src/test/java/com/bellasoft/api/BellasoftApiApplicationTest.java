package com.bellasoft.api;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;

class BellasoftApiApplicationTest {

    @Test
    void claseDeArranqueExiste() {
        assertNotNull(new BellasoftApiApplication());
    }
}
