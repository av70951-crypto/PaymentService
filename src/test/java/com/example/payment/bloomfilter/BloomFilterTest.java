
package com.example.payment.bloomfilter;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class BloomFilterTest {

    private BloomFilter bloomFilter;

    @BeforeEach
    void setUp() {
        bloomFilter = new BloomFilter(10000, 5);
    }

    @Test
    void testAddTransaction() {

        bloomFilter.add("TXN10001");

        assertTrue(bloomFilter.mightContain("TXN10001"));
    }

    @Test
    void testSearchAbsentTransaction() {

        assertFalse(bloomFilter.mightContain("TXN99999"));
    }

    @Test
    void testDuplicateInsertion() {

        bloomFilter.add("TXN10001");
        bloomFilter.add("TXN10001");

        assertTrue(bloomFilter.mightContain("TXN10001"));
    }

    @Test
    void testNullInput() {

        assertThrows(
                IllegalArgumentException.class,
                () -> bloomFilter.add(null)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> bloomFilter.mightContain(null)
        );
    }

    @Test
    void testEmptyInput() {

        assertThrows(
                IllegalArgumentException.class,
                () -> bloomFilter.add("")
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> bloomFilter.mightContain("")
        );
    }

    @Test
    void testMultipleTransactions() {

        bloomFilter.add("TXN10001");
        bloomFilter.add("TXN10002");
        bloomFilter.add("TXN10003");

        assertTrue(bloomFilter.mightContain("TXN10001"));
        assertTrue(bloomFilter.mightContain("TXN10002"));
        assertTrue(bloomFilter.mightContain("TXN10003"));
    }

    @Test
    void testFalsePositiveScenario() {

        BloomFilter smallFilter = new BloomFilter(1, 3);

        smallFilter.add("TXN10001");

        // Different transaction, but all positions are occupied.
        assertTrue(smallFilter.mightContain("TXN20002"));
    }

    @Test
    void testInvalidConfiguration() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new BloomFilter(0, 5)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new BloomFilter(100, 0)
        );
    }

    @Test
    void testSetBitCount() {

        bloomFilter.add("TXN10001");

        assertTrue(bloomFilter.getSetBitCount() > 0);
    }
}
