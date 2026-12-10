package hotelhub.app;

import hotelhub.payment.ProviderId;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Properties;

public final class AppConfig {

    private final ProviderId paymentProvider;
    private final BigDecimal vatMultiplier;
    private final String merchantKey;
    private final String apiToken;
    private final Path roomsFile;
    private final Path reportFile;

    private AppConfig(
            ProviderId paymentProvider,
            BigDecimal vatMultiplier,
            String merchantKey,
            String apiToken,
            Path roomsFile,
            Path reportFile) {

        this.paymentProvider = paymentProvider;
        this.vatMultiplier = vatMultiplier;
        this.merchantKey = merchantKey;
        this.apiToken = apiToken;
        this.roomsFile = roomsFile;
        this.reportFile = reportFile;
    }

    public static AppConfig load(Path file) {

        Properties properties = new Properties();

        try (InputStream input =
                     Files.newInputStream(file)) {

            properties.load(input);

        } catch (IOException e) {

            throw new UncheckedIOException(
                    "Cannot load application configuration: " + file,
                    e
            );
        }

        try {

            ProviderId provider = ProviderId.valueOf(
                    required(properties, "paymentProvider")
                            .toUpperCase(Locale.ROOT)
            );

            BigDecimal vat = new BigDecimal(
                    required(properties, "vatMultiplier")
            );

            if (vat.signum() <= 0) {
                throw new IllegalArgumentException(
                        "VAT multiplier must be positive"
                );
            }

            return new AppConfig(
                    provider,
                    vat,
                    required(properties, "merchantKey"),
                    required(properties, "apiToken"),
                    Path.of(required(properties, "roomsFile")),
                    Path.of(required(properties, "reportFile"))
            );

        } catch (RuntimeException e) {

            throw new IllegalArgumentException(
                    "Invalid configuration: " + e.getMessage(),
                    e
            );
        }
    }

    private static String required(
            Properties properties,
            String key) {

        String value = properties.getProperty(key);

        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    "Missing configuration property: " + key
            );
        }

        return value.trim();
    }

    public ProviderId paymentProvider() {
        return paymentProvider;
    }

    public BigDecimal vatMultiplier() {
        return vatMultiplier;
    }

    public String merchantKey() {
        return merchantKey;
    }

    public String apiToken() {
        return apiToken;
    }

    public Path roomsFile() {
        return roomsFile;
    }

    public Path reportFile() {
        return reportFile;
    }
}
