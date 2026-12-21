package org.example.repository;

import org.example.model.HighScoreRecord;

import java.io.IOException;
import java.util.Optional;

public interface HighScoreRepository {
    Optional<HighScoreRecord> load() throws IOException;

    void save(HighScoreRecord record) throws IOException;
}