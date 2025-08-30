package logic.label;

public enum FixedLabel implements Label {

    EXIT {
        @Override
        public String getLabelName() {
            return "EXIT";
        }
    },
    EMPTY {
        @Override
        public String getLabelName() {
            return "";
        }
    };

    @Override
    public abstract String getLabelName();
}
