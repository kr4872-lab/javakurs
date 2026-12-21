package org.example.repository;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.example.model.HighScoreRecord;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import java.util.Optional;

public class FileHighScoreRepository implements HighScoreRepository {
    private static final Logger LOG = LogManager.getLogger(FileHighScoreRepository.class);

    private final Path filePath;

    public FileHighScoreRepository(Path filePath) {
        this.filePath = filePath;
    }

    @Override
    public Optional<HighScoreRecord> load() throws IOException {
        if (!Files.exists(filePath)) {
            LOG.debug("Файл рекордов {} пока не существует", filePath.toAbsolutePath());
            return Optional.empty();
        }

        String raw = Files.readString(filePath, StandardCharsets.UTF_8).trim();
        if (raw.isEmpty()) {
            return Optional.empty();
        }

        String[] parts = raw.split("\\|", -1);
        if (parts.length != 6) {
            LOG.warn("Некорректный формат файла рекордов {}, запись проигнорирована: {}", filePath, raw);
            return Optional.empty();
        }

        try {
            int correct = Integer.parseInt(parts[0].trim());
            int total = Integer.parseInt(parts[1].trim());
            double scorePoints = Double.parseDouble(parts[2].trim());
            double percentage = Double.parseDouble(parts[3].trim());
            String playerName = parts[4].trim();
            LocalDateTime achievedAt = LocalDateTime.parse(parts[5].trim());

            HighScoreRecord record = new HighScoreRecord(correct, total, scorePoints, percentage, playerName, achievedAt);
            LOG.debug("Загружен рекорд: {} ({}/{}, {}%)", record.playerName(), correct, total, percentage);
            return Optional.of(record);
        } catch (IllegalArgumentException | DateTimeParseException e) {
            LOG.warn("Не удалось разобрать рекорд из {}: {}", filePath, e.getMessage());
            return Optional.empty();
        }
    }

    @Override
    public void save(HighScoreRecord record) throws IOException {
        Path parent = filePath.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        String line = String.format(
                Locale.ROOT,
                "%d|%d|%.2f|%.2f|%s|%s",
                record.correctAnswers(),
                record.totalQuestions(),
                record.scorePoints(),
                record.percentage(),
                record.playerName().replace("|", " "),
                record.achievedAt()
        );
        Files.writeString(filePath, line, StandardCharsets.UTF_8);
        LOG.info("Новый рекорд сохранён в {}: {} ({}%, {}/{})",
                filePath.toAbsolutePath(), record.playerName(),
                String.format(Locale.ROOT, "%.1f", record.percentage()),
                record.correctAnswers(), record.totalQuestions());
    }
}