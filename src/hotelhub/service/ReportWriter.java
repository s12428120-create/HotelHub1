package hotelhub.service;

import hotelhub.model.value.MonthlyReport;

import java.nio.file.Path;

public interface ReportWriter {

    void write(MonthlyReport report, Path target);
}
