package com.spellcorrector.model;

import java.util.List;

public interface ITrie {
    void insert(String word);

    List<String> search(String word);
}
