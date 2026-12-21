package org.example.repository;

import org.example.model.Question;

import java.io.IOException;
import java.util.List;

public interface QuestionRepository {
    List<Question> loadAll() throws IOException;

    void saveAll(List<Question> questions) throws IOException;
}