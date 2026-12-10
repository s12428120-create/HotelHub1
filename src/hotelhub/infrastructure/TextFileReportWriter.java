package hotelhub.infrastructure;

import hotelhub.model.value.MonthlyReport;
import hotelhub.service.ReportWriter;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

public class TextFileReportWriter implements ReportWriter {

    @Override
    public void write(MonthlyReport report, Path target) {

        Objects.requireNonNull(report);
        Objects.requireNonNull(target);

        try {

            Path parent = target.toAbsolutePath().getParent();

            if (parent != null) {
                Files.createDirectories(parent);
            }

            Files.writeString(
                    target,
                    report.toString() + System.lineSeparator(),
                    StandardCharsets.UTF_8
            );

        } catch (IOException e) {

            throw new UncheckedIOException(
                    "Failed to export monthly report",
                    e
            );
        }
    }
}
