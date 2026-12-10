
package zingg.common.core.executor.labeling;

import java.util.Scanner;

public class CliInputReader {

    private final Scanner scanner;

    public CliInputReader(Scanner scanner) {
        this.scanner = scanner;
    }
    public String readToken() {
        if (!scanner.hasNext()) {
            throw new IllegalStateException("No more input available.");
        }

        return scanner.next();
    }

    public LabelingDecision readDecision() {

        while (scanner.hasNext()) {
            String input = scanner.next();

            if (input.matches("[0129]")) {
                return LabelingDecision.fromValue(
                        Integer.parseInt(input));
            }

            System.out.println(
                    "Nope, please enter one of the allowed options!");
        }

        throw new IllegalStateException(
            "Input stream has been closed or reached its end.");
    }
}
