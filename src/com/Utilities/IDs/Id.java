package com.Utilities.IDs;

import java.util.UUID;

public class Id {
    private String random = UUID.randomUUID().toString().substring(0, 10);
    IdPrefixes prefix;
    IdAuthors author;
    int index;

    public Id(IdPrefixes prefix, IdAuthors author, int index) {
        this.prefix = prefix;
        this.author = author;
        this.index = index;
    }

    @Override
    public String toString() {
        return prefix + "-" + author + "-INDX:" + index + "-RNDM:" + random;
    }
}
