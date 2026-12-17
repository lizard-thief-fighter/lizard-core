package lizard_core.client.options;

@FunctionalInterface
public interface SnapSink {

    void accept(int x, int y, int range);
}
