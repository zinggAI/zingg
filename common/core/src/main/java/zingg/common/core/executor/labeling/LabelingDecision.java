
package zingg.common.core.executor.labeling;

import zingg.common.client.util.ColValues;

public enum LabelingDecision {

    MATCH(ColValues.MATCH_TYPE_MATCH),
    NO_MATCH(ColValues.MATCH_TYPE_NOT_A_MATCH),
    NOT_SURE(ColValues.MATCH_TYPE_NOT_SURE),
    QUIT(9);

    private final int value;

    LabelingDecision(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }

    public static LabelingDecision fromValue(int value) {
        for (LabelingDecision decision : values()) {
            if (decision.value == value) {
                return decision;
            }
        }

        throw new IllegalArgumentException(
            "Invalid labeling decision: " + value
        );
    }
}
