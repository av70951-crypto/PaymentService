
package com.example.payment.bloomfilter;

import java.util.BitSet;

public class BloomFilter {

    private final BitSet bitSet;
    private final int bitArraySize;
    private final int numberOfHashFunctions;

    public BloomFilter(int bitArraySize, int numberOfHashFunctions) {

        if (bitArraySize <= 0) {
            throw new IllegalArgumentException(
                    "Bit array size must be greater than zero");
        }

        if (numberOfHashFunctions <= 0) {
            throw new IllegalArgumentException(
                    "Number of hash functions must be greater than zero");
        }

        this.bitArraySize = bitArraySize;
        this.numberOfHashFunctions = numberOfHashFunctions;
        this.bitSet = new BitSet(bitArraySize);
    }

    // Add transaction ID to Bloom Filter
    public synchronized void add(String value) {

        validateInput(value);

        for (int i = 0; i < numberOfHashFunctions; i++) {

            int index = getIndex(value, i);

            bitSet.set(index);
        }
    }

    // Check whether transaction ID might exist
    public synchronized boolean mightContain(String value) {

        validateInput(value);

        for (int i = 0; i < numberOfHashFunctions; i++) {

            int index = getIndex(value, i);

            if (!bitSet.get(index)) {
                return false;
            }
        }

        return true;
    }

    // Generate index using two hash functions
    private int getIndex(String value, int iteration) {

        long hash1 = hashFunction1(value);
        long hash2 = hashFunction2(value);

        int firstHash = (int) Math.floorMod(
                hash1, (long) bitArraySize);

        int secondHash = (int) Math.floorMod(
                hash2, (long) bitArraySize);

        // Avoid zero step
        if (secondHash == 0) {
            secondHash = 1;
        }

        return (int) ((firstHash +
                (long) iteration * secondHash) % bitArraySize);
    }

    // First hash function: FNV-1a
    private long hashFunction1(String value) {

        long hash = 0xcbf29ce484222325L;

        for (int i = 0; i < value.length(); i++) {

            hash ^= value.charAt(i);

            hash *= 0x100000001b3L;
        }

        return hash;
    }

    // Second hash function: Polynomial rolling hash
    private long hashFunction2(String value) {

        long hash = 7;

        for (int i = 0; i < value.length(); i++) {

            hash = hash * 31 + value.charAt(i);
        }

        return hash;
    }

    // Validate transaction ID
    private void validateInput(String value) {

        if (value == null || value.trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Transaction ID cannot be null or empty");
        }
    }

    // Get number of bits currently set
    public synchronized int getSetBitCount() {
        return bitSet.cardinality();
    }

    public int getBitArraySize() {
        return bitArraySize;
    }

    public int getNumberOfHashFunctions() {
        return numberOfHashFunctions;
    }
}
