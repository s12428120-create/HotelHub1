package hotelhub.model.value;

public record ScenarioResult(
        String id,
        String expected,
        String actual,
        boolean passed) {
}
